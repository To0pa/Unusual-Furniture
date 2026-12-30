package net.to0pa.unusual_furniture.client.renderer;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.to0pa.unusual_furniture.UnusualFurniture;
import org.jspecify.annotations.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

//? if <26.1 {
import net.minecraft.client.resources.model.BakedModel;
//?} else {
/*import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
*///?}

/**
 * Something drawn over blocks' own models, like frost or a cloth.
 * <p>
 * For each block model, a texture is painted pixel by pixel on the block's own texture pixels, then drawn over the
 * model's faces. So the overlay follows any shape (slabs, stairs, 3D models) and repeats instead of stretching on
 * faces bigger than a block. There are two kinds:
 * <ul>
 * <li>Covering, like frost: every face is painted, skipping the transparent pixels of the block's texture. Faces
 * looking up get the top texture, tiled on x and z. Faces looking sideways get the side texture hanging from the top
 * of the face; where the same flat side goes on higher up in the model (the back of stairs), it hangs from there, so
 * there is no line in the middle of a face. Sides shorter than the side texture's band show the bottom of the band,
 * and sides narrower than a block show the left half of the texture from their left edge and the right half from
 * their right edge.</li>
 * <li>Lying, like a cloth: only the highest top is covered (or every top, for some blocks), all of it, holes in the
 * block's texture included. Its edges always hang the whole band, even past the bottom of a short side. The side
 * texture is three pieces wide: left end, middle and right end, the ends going where the fall stops.</li>
 * </ul>
 * Blocks whose model is drawn by a block entity (chests, signs...) have no faces, so their hitbox is used instead.
 * The painted textures are shared by every block using the same model and the same {@link Surroundings}.
 */
public final class OverlayRenderer {

	private static final @Nullable Direction[] CULL_FACES = {Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, null};
	private static final int PIXELS = 16;
	private static final int MAX_TEXTURE_WIDTH = 256;
	private static final int MAX_PATCH_SIZE = 1024;
	private static final int MAX_MESHES = 512;
	private static final int LYING_SIDE_PIECES = 3;
	private static final float EPSILON = 1.0E-3F;
	private static final float INSET_EPSILON = EPSILON * 10;
	private static final float DET_EPSILON = 1.0E-6F;
	private static final float BARY_EPSILON = 1.0E-4F;
	/** World-space normal offset preventing Z-fighting without relying on VIEW_OFFSET_Z_LAYERING. */
	private static final float CLOTH_LIFT = 0.002F;
	private static final float FROST_LIFT = 0.0035F;
	//? if forge {
	/*private static final TagKey<Block> GLASS_BLOCKS = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("forge", "glass"));
	private static final TagKey<Block> GLASS_PANES = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("forge", "glass_panes"));
	*///?} else {
	private static final TagKey<Block> GLASS_BLOCKS = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", "glass_blocks"));
	private static final TagKey<Block> GLASS_PANES = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", "glass_panes"));
	//?}
	private static final RandomSource RANDOM = RandomSource.create();

	/**
	 * What is around a block, for lying overlays.
	 *
	 * @param occupied for each side ({@link Direction#get2DDataValue()} * 16 + pixel across the side, left to right
	 *                 when looking at it), the pixel rows of the block (bit 0 at the bottom) where the block next to
	 *                 that side fills the spot right against it
	 * @param ends     for each side ({@link Direction#get2DDataValue()} * 2), {@link #LEFT_END} and
	 *                 {@link #RIGHT_END}: the fall doesn't go on along the next block on that side
	 */
	public record Surroundings(short[] occupied, int ends) {

		public static final int LEFT_END = 1;
		public static final int RIGHT_END = 2;
		public static final Surroundings NONE = new Surroundings(new short[4 * PIXELS], 0);

		boolean isOccupied(Direction side, int pixel, int row) {
			if (pixel < 0 || pixel >= PIXELS || row < 0 || row >= PIXELS) {
				return false;
			}
			return (occupied[side.get2DDataValue() * PIXELS + pixel] >> row & 1) != 0;
		}

		int ends(Direction side) {
			return ends >> (side.get2DDataValue() * 2) & 3;
		}

		@Override
		public boolean equals(@Nullable Object other) {
			return other instanceof Surroundings that && ends == that.ends && Arrays.equals(occupied, that.occupied);
		}

		@Override
		public int hashCode() {
			return 31 * Arrays.hashCode(occupied) + ends;
		}
	}

	private final String name;
	private final OverlayLayer layer;
	private final ResourceLocation topTexture;
	private final ResourceLocation sideTexture;
	/** How many rows of the side texture make its band. */
	private final int sideBand;
	/** Set for lying overlays: the blocks covered on every top, not only the highest one. */
	private final @Nullable Predicate<BlockState> allTops;

	/** What each position looked like last frame. */
	private final Long2ObjectOpenHashMap<PosEntry> positions = new Long2ObjectOpenHashMap<>();
	/** Painted overlay per model variant, bounded LRU so dynamic models cannot leak GPU textures indefinitely. */
	private final Map<MeshKey, Mesh> meshes = new LinkedHashMap<>(64, 0.75F, true) {
		@Override
		protected boolean removeEldestEntry(Map.Entry<MeshKey, Mesh> eldest) {
			if (size() > MAX_MESHES) {
				eldest.getValue().release();
				return true;
			}
			return false;
		}
	};
	private @Nullable ClientLevel positionsLevel;
	private @Nullable NativeImage topImage;
	private @Nullable NativeImage sideImage;
	private boolean imagesLoadAttempted;
	private int textureCount;

	/**
	 * An overlay covering the whole model, like frost.
	 *
	 * @param name     names the painted textures ({@code unusual_furniture:<name>/<n>}) and the log messages
	 * @param layer    how far the overlay is from the block
	 * @param sideBand how many rows of the side texture make its band
	 */
	OverlayRenderer(String name, OverlayLayer layer, ResourceLocation topTexture, ResourceLocation sideTexture, int sideBand) {
		this(name, layer, topTexture, sideTexture, sideBand, null);
	}

	/**
	 * An overlay lying on the model like a cloth.
	 *
	 * @param allTops the blocks covered on every top that nothing rests on, not only on the highest one
	 */
	OverlayRenderer(String name, OverlayLayer layer, ResourceLocation topTexture, ResourceLocation sideTexture, int sideBand, @Nullable Predicate<BlockState> allTops) {
		if (sideBand <= 0 || sideBand > PIXELS) {
			throw new IllegalArgumentException("sideBand must be in 1.." + PIXELS + " for " + name + ", got " + sideBand);
		}
		this.name = name;
		this.layer = layer;
		this.topTexture = topTexture;
		this.sideTexture = sideTexture;
		this.sideBand = sideBand;
		this.allTops = allTops;
	}

	private boolean lies() {
		return allTops != null;
	}

	/** Forgets every position, for when everything was sent again. */
	public void forgetAll(ClientLevel level) {
		positions.clear();
		positionsLevel = level;
	}

	/** Forgets every position if they belong to another level. */
	public void forgetOtherLevel(ClientLevel level) {
		if (level != positionsLevel) {
			forgetAll(level);
		}
	}

	public void forget(long pos) {
		positions.remove(pos);
	}

	/** Clears cached per-position state so unloaded levels are not retained. */
	public void clearPositions() {
		positions.clear();
		positionsLevel = null;
	}

	/** Releases all GPU textures, native images, and cached meshes (e.g. on resource pack reload). */
	public void clearCache() {
		clearPositions();
		for (Mesh mesh : meshes.values()) {
			mesh.release();
		}
		meshes.clear();
		closeImages();
		imagesLoadAttempted = false;
	}

	private void closeImages() {
		if (topImage != null) {
			topImage.close();
			topImage = null;
		}
		if (sideImage != null) {
			sideImage.close();
			sideImage = null;
		}
	}

	/* ---------- Drawing ---------- */

	/** The face's real normal, from its corners (diagonal faces aren't on an axis), pointing the face's way. */
	private static float[] normalOf(Face face) {
		float[] vertices = face.xyz();
		// As vanilla bakes quads: (v2 - v1) x (v0 - v1)
		float ax = vertices[6] - vertices[3], ay = vertices[7] - vertices[4], az = vertices[8] - vertices[5];
		float bx = vertices[0] - vertices[3], by = vertices[1] - vertices[4], bz = vertices[2] - vertices[5];
		float nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx;
		float length = Mth.sqrt(nx * nx + ny * ny + nz * nz);
		Direction direction = face.direction();
		if (length < DET_EPSILON) {
			return new float[]{direction.getStepX(), direction.getStepY(), direction.getStepZ()};
		}
		nx /= length;
		ny /= length;
		nz /= length;
		if (nx * direction.getStepX() + ny * direction.getStepY() + nz * direction.getStepZ() < 0) {
			nx = -nx;
			ny = -ny;
			nz = -nz;
		}
		return new float[]{nx, ny, nz};
	}

	public void draw(VertexConsumer consumer, PoseStack poseStack, ClientLevel level, BlockPos pos, BlockState state, Mesh mesh, Vec3 cam) {
		Vec3 offset = offsetOf(level, pos, state);
		poseStack.pushPose();
		SubLevels.moveTo(poseStack, pos, new Vec3(pos.getX() + offset.x, pos.getY() + offset.y, pos.getZ() + offset.z), cam);
		// Faces and normals are in the block's own space, so the camera has to be too
		Vec3 eye = SubLevels.toBlockSpace(pos, cam);
		PoseStack.Pose pose = poseStack.last();
		BlockPos.MutableBlockPos neighbor = new BlockPos.MutableBlockPos();
		int coveredSides = coveredSides(level, pos, state, mesh, neighbor);
		float[][] corners = mesh.corners().get(coveredSides);
		for (int q = 0; q < corners.length; q++) {
			OverlayQuad quad = mesh.quads().get(q);
			Direction cullFace = quad.cullFace();
			if (cullFace != null && (coveredSides & LiftedCorners.sideBit(cullFace)) != 0) {
				continue;
			}
			float nx = quad.normal()[0];
			float ny = quad.normal()[1];
			float nz = quad.normal()[2];
			float[] xyz = corners[q];
			if (quad.backCulled()) {
				double viewX = pos.getX() - eye.x + offset.x + xyz[0];
				double viewY = pos.getY() - eye.y + offset.y + xyz[1];
				double viewZ = pos.getZ() - eye.z + offset.z + xyz[2];
				if (viewX * nx + viewY * ny + viewZ * nz >= 0) {
					continue;
				}
			}
			int light = lightFacing(level, pos, quad.face(), neighbor);
			float[] uv = quad.uv();
			for (int i = 0; i < 4; i++) {
				//? if >=1.21 {
				consumer.addVertex(pose, xyz[i * 3], xyz[i * 3 + 1], xyz[i * 3 + 2])
						.setColor(-1)
						.setUv(uv[i * 2], uv[i * 2 + 1])
						.setOverlay(OverlayTexture.NO_OVERLAY)
						.setLight(light)
						.setNormal(pose, nx, ny, nz);
				//?} else {
				/*consumer.vertex(pose.pose(), xyz[i * 3], xyz[i * 3 + 1], xyz[i * 3 + 2])
						.color(255, 255, 255, 255)
						.uv(uv[i * 2], uv[i * 2 + 1])
						.overlayCoords(OverlayTexture.NO_OVERLAY)
						.uv2(light)
						.normal(pose.normal(), nx, ny, nz)
						.endVertex();
				*///?}
			}
		}
		poseStack.popPose();
	}

	/** The sides of the block hidden by the blocks next to it, as {@link LiftedCorners#sideBit} flags. */
	private static int coveredSides(ClientLevel level, BlockPos pos, BlockState state, Mesh mesh, BlockPos.MutableBlockPos neighbor) {
		int checked = 0;
		int covered = 0;
		for (OverlayQuad quad : mesh.quads()) {
			Direction cullFace = quad.cullFace();
			if (cullFace == null || (checked & LiftedCorners.sideBit(cullFace)) != 0) {
				continue;
			}
			checked |= LiftedCorners.sideBit(cullFace);
			neighbor.setWithOffset(pos, cullFace);
			//? if <26.1 {
			boolean drawn = Block.shouldRenderFace(state, level, pos, cullFace, neighbor);
			//?} else {
			/*boolean drawn = Block.shouldRenderFace(state, level.getBlockState(neighbor), cullFace);
			*///?}
			if (!drawn) {
				covered |= LiftedCorners.sideBit(cullFace);
			}
		}
		return covered;
	}

	private static Vec3 offsetOf(ClientLevel level, BlockPos pos, BlockState state) {
		//? if <26.1 {
		return state.getOffset(level, pos);
		//?} else {
		/*return state.getOffset(pos);
		*///?}
	}

	/** The brightest of the block's own light and the light in front of the face, so overlays on solid blocks aren't black. */
	static int lightFacing(ClientLevel level, BlockPos pos, Direction face, BlockPos.MutableBlockPos scratch) {
		int own = LevelRenderer.getLightColor(level, pos);
		scratch.setWithOffset(pos, face);
		int front = LevelRenderer.getLightColor(level, scratch);
		return LightTexture.pack(
				Math.max(LightTexture.block(own), LightTexture.block(front)),
				Math.max(LightTexture.sky(own), LightTexture.sky(front)));
	}

	/* ---------- Meshes ---------- */

	/** The painted overlay for the block here. Covering overlays don't look at the surroundings. */
	public Mesh meshAt(ClientLevel level, BlockPos pos, long packed, BlockState state, Surroundings surroundings) {
		//? if <26.1 {
		BakedModel model = Minecraft.getInstance().getBlockRenderer().getBlockModel(state);
		//?} else {
		/*BlockStateModel model = Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(state);
		*///?}
		PosEntry entry = positions.get(packed);
		if (entry != null && entry.state() == state && entry.surroundings().equals(surroundings) && entry.mesh().model() == model) {
			return entry.mesh();
		}

		List<BakedQuad> quads = new ArrayList<>();
		List<@Nullable Direction> cullFaces = new ArrayList<>();
		if (state.getRenderShape() == RenderShape.MODEL) {
			long seed = state.getSeed(pos);
			//? if <26.1 {
			for (@Nullable Direction cullFace : CULL_FACES) {
				RANDOM.setSeed(seed);
				for (BakedQuad quad : model.getQuads(state, cullFace, RANDOM)) {
					quads.add(quad);
					cullFaces.add(cullFace);
				}
			}
			//?} else {
			/*RANDOM.setSeed(seed);
			List<BlockStateModelPart> parts = new ArrayList<>();
			//? if neoforge {
			/^model.collectParts(level, pos, state, RANDOM, parts);
			^///?} else {
			model.collectParts(RANDOM, parts);
			//?}
			for (BlockStateModelPart part : parts) {
				for (@Nullable Direction cullFace : CULL_FACES) {
					for (BakedQuad quad : part.getQuads(cullFace)) {
						quads.add(quad);
						cullFaces.add(cullFace);
					}
				}
			}
			*///?}
		}
		// Random variants (rotated models...) give different quads: one mesh per variant
		long hash = quads.size();
		for (BakedQuad quad : quads) {
			hash = hash * 31 + System.identityHashCode(quad);
		}
		MeshKey key = new MeshKey(state, hash, surroundings);
		Mesh mesh = meshes.get(key);
		if (mesh == null || mesh.model() != model) {
			if (mesh != null) {
				mesh.release();
			}
			mesh = build(level, pos, state, model, quads, cullFaces, surroundings);
			meshes.put(key, mesh);
		}
		positions.put(packed, new PosEntry(state, surroundings, mesh));
		return mesh;
	}

	private Mesh build(ClientLevel level, BlockPos pos, BlockState state, BakedModel model, List<BakedQuad> quads, List<@Nullable Direction> cullFaces, Surroundings surroundings) {
		List<Face> faces = new ArrayList<>();
		for (int i = 0; i < quads.size(); i++) {
			Face.ofQuad(quads.get(i), cullFaces.get(i)).ifPresent(faces::add);
		}
		if (faces.isEmpty() && quads.isEmpty()) {
			// Drawn by a block entity: follow the hitbox, without the block's offset since it is added when drawing
			Vec3 offset = offsetOf(level, pos, state);
			for (AABB box : state.getShape(level, pos).toAabbs()) {
				Face.addBox(box.move(-offset.x, -offset.y, -offset.z), faces);
			}
		}
		if (faces.isEmpty() || allDown(faces) || !loadImages()) {
			return Mesh.empty(model);
		}
		NativeImage topImg = topImage;
		NativeImage sideImg = sideImage;
		if (topImg == null || sideImg == null) {
			return Mesh.empty(model);
		}

		List<Face> undersides = restingUndersides(faces);
		List<Patch> patches = new ArrayList<>();
		Predicate<BlockState> allTopsPredicate = this.allTops;
		if (allTopsPredicate != null) {
			// Tops: faces looking up. Blocks covered on all their tops take only flat ones, so the slanted parts of a
			// model (open riser stair stringers) stay bare; others take the faces reaching the highest point, slanted
			// ones included (stair railings)
			boolean all = allTopsPredicate.test(state);
			List<Face> tops = new ArrayList<>();
			float highest = -Float.MAX_VALUE;
			for (Face face : faces) {
				if (face.direction() == Direction.UP && (!all || face.isFlat())) {
					tops.add(face);
					highest = Math.max(highest, face.maxY());
				}
			}
			if (!all) {
				float top = highest;
				tops.removeIf(face -> face.maxY() < top - EPSILON);
			}
			// Nothing to lie on, like cross models (flowers, grass)
			for (Face face : tops) {
				paint(face, faces, undersides, Coverage.ALL_PIXELS, topImg, sideImg).ifPresent(patches::add);
			}
			for (Face face : faces) {
				if (face.direction().getAxis().isHorizontal() && face.isInPlane()) {
					for (Edge edge : edgesUnder(face, tops)) {
						hang(face, edge, faces, undersides, surroundings, sideImg).ifPresent(patches::add);
					}
				}
			}
		} else {
			// Glass is covered all over, transparent parts included; other blocks only on their opaque pixels
			Coverage coverage = state.is(GLASS_BLOCKS) || state.is(GLASS_PANES) ? Coverage.ALL_PIXELS : Coverage.OPAQUE_PIXELS;
			for (Face face : faces) {
				if (face.direction() != Direction.DOWN) { // down faces are only kept to find parts resting on others
					paint(face, faces, undersides, coverage, topImg, sideImg).ifPresent(patches::add);
				}
			}
		}
		if (patches.isEmpty()) {
			return Mesh.empty(model);
		}

		// Pack the patches in rows into one texture
		int x = 0, y = 0, rowHeight = 0, width = 1;
		for (Patch patch : patches) {
			if (x > 0 && x + patch.width() > MAX_TEXTURE_WIDTH) {
				x = 0;
				y += rowHeight;
				rowHeight = 0;
			}
			patch.x = x;
			patch.y = y;
			x += patch.width();
			rowHeight = Math.max(rowHeight, patch.height());
			width = Math.max(width, x);
		}
		int height = Math.max(1, y + rowHeight);

		NativeImage image = new NativeImage(width, height, true);
		List<OverlayQuad> overlayQuads = new ArrayList<>();
		ResourceLocation location;
		try {
			for (Patch patch : patches) {
				for (int py = 0; py < patch.height(); py++) {
					for (int px = 0; px < patch.width(); px++) {
						image.setPixelRGBA(patch.x + px, patch.y + py, patch.pixels()[py * patch.width() + px]);
					}
				}
				Face face = patch.face();
				float[] uv = new float[8];
				float minU = patch.x / (float) width;
				float maxU = (patch.x + patch.width()) / (float) width;
				float minV = patch.y / (float) height;
				float maxV = (patch.y + patch.height()) / (float) height;
				for (int i = 0; i < 4; i++) {
					uv[i * 2] = Mth.clamp((face.px()[i] - patch.minX() + patch.x) / width, minU, maxU);
					uv[i * 2 + 1] = Mth.clamp((face.py()[i] - patch.minY() + patch.y) / height, minV, maxV);
				}
				overlayQuads.add(new OverlayQuad(face.xyz(), uv, face.direction(), face.cullFace(), normalOf(face), face.sprite() != null));
			}

			location = UnusualFurniture.id(name + "/" + textureCount++);
			//? if <26.1 {
			DynamicTexture texture = new DynamicTexture(image);
			//?} else {
			/*DynamicTexture texture = new DynamicTexture(location::toString, image);
			*///?}
			Minecraft.getInstance().getTextureManager().register(location, texture);
		} catch (RuntimeException e) {
			image.close();
			throw e;
		}
		return new Mesh(model, location, layer.renderType(location), List.copyOf(overlayQuads), new LiftedCorners(overlayQuads, lies() ? CLOTH_LIFT : FROST_LIFT));
	}

	private static boolean allDown(List<Face> faces) {
		for (Face face : faces) {
			if (face.direction() != Direction.DOWN) {
				return false;
			}
		}
		return true;
	}

	/** The overlay of one face, in the face's texture pixels. Empty when nothing of it gets painted. */
	private Optional<Patch> paint(Face face, List<Face> faces, List<Face> undersides, Coverage coverage, NativeImage topImg, NativeImage sideImg) {
		float minPx = Float.MAX_VALUE, maxPx = -Float.MAX_VALUE, minPy = Float.MAX_VALUE, maxPy = -Float.MAX_VALUE;
		for (int i = 0; i < 4; i++) {
			minPx = Math.min(minPx, face.px()[i]);
			maxPx = Math.max(maxPx, face.px()[i]);
			minPy = Math.min(minPy, face.py()[i]);
			maxPy = Math.max(maxPy, face.py()[i]);
		}
		int x0 = Mth.floor(minPx + EPSILON), x1 = Mth.ceil(maxPx - EPSILON);
		int y0 = Mth.floor(minPy + EPSILON), y1 = Mth.ceil(maxPy - EPSILON);
		int width = x1 - x0, height = y1 - y0;
		if (width <= 0 || height <= 0 || width > MAX_PATCH_SIZE || height > MAX_PATCH_SIZE) {
			return Optional.empty();
		}

		// Texture pixel -> point on the face, from three corners
		float du1 = face.px()[1] - face.px()[0], dv1 = face.py()[1] - face.py()[0];
		float du2 = face.px()[3] - face.px()[0], dv2 = face.py()[3] - face.py()[0];
		float det = du1 * dv2 - dv1 * du2;
		if (Math.abs(det) < DET_EPSILON) {
			return Optional.empty();
		}
		float[] vertices = face.xyz();
		int[] pixels = new int[width * height];
		boolean any = false;
		for (int ty = 0; ty < height; ty++) {
			for (int tx = 0; tx < width; tx++) {
				int texX = x0 + tx, texY = y0 + ty;
				if (coverage == Coverage.OPAQUE_PIXELS && !face.isOpaque(texX, texY)) {
					continue;
				}
				float ru = texX + 0.5F - face.px()[0], rv = texY + 0.5F - face.py()[0];
				float a = (ru * dv2 - rv * du2) / det;
				float b = (du1 * rv - dv1 * ru) / det;
				float x = vertices[0] + a * (vertices[3] - vertices[0]) + b * (vertices[9] - vertices[0]);
				float y = vertices[1] + a * (vertices[4] - vertices[1]) + b * (vertices[10] - vertices[1]);
				float z = vertices[2] + a * (vertices[5] - vertices[2]) + b * (vertices[11] - vertices[2]);
				int color = overlayColor(face, texX, texY, x, y, z, faces, undersides, topImg, sideImg);
				if ((color >>> 24) != 0) {
					pixels[ty * width + tx] = color;
					any = true;
				}
			}
		}
		return any ? Optional.of(new Patch(face, x0, y0, width, height, pixels)) : Optional.empty();
	}

	private int overlayColor(Face face, int texX, int texY, float x, float y, float z, List<Face> faces, List<Face> undersides, NativeImage topImg, NativeImage sideImg) {
		if (face.direction() == Direction.UP) {
			// Frost inside another part would come out of its sides as a thin line, since it is lifted
			if (underAnotherPart(x, y, z, undersides) || insideAnotherPart(x, y, z, faces)) {
				return 0;
			}
			if (lies()) {
				// A cloth stays out from under the other parts of the model, touching or not
				if (somethingAbove(x, y, z, faces)) {
					return 0;
				}
				if (!face.isFlat()) {
					// On a slope, follow the face's own pixels so the cloth isn't stretched
					return topImg.getPixelRGBA(Math.floorMod(texX, PIXELS), Math.floorMod(texY, PIXELS));
				}
			}
			return topImg.getPixelRGBA(Math.floorMod(Mth.floor(x * PIXELS), PIXELS), Math.floorMod(Mth.floor(z * PIXELS), PIXELS));
		}
		float along = alongSide(face.direction(), x, z);
		// The face's own plane, not the point's: on diagonal faces (cross models like grass) they differ
		float plane = face.plane();
		float top = reach(face.direction(), plane, along, y, faces, Vertical.UP);
		float bottom = reach(face.direction(), plane, along, y, faces, Vertical.DOWN);
		if (coveredFromAbove(face.direction(), x, top, z, undersides)) {
			return 0;
		}
		int sideHeight = Math.round((top - bottom) * PIXELS);
		int row = Mth.floor((top - y) * PIXELS) + Math.max(0, sideBand - sideHeight);
		if (row < 0 || row >= PIXELS || row >= sideImg.getHeight()) {
			return 0;
		}
		// A side narrower than a block shows the texture's left half from its left edge and its right half from its right edge
		// Only as wide as the part hanging from this same top: on a stair's side, the lower step's ledge is 8 pixels
		float left = ledgeEdge(face.direction(), plane, along, y, top, faces, Side.LEFT);
		float right = ledgeEdge(face.direction(), plane, along, y, top, faces, Side.RIGHT);
		int column;
		if (right - left < 1 - EPSILON) {
			int fromLeft = Mth.floor((along - left) * PIXELS);
			int fromRight = Mth.floor((right - along) * PIXELS);
			column = fromLeft <= fromRight ? Math.min(fromLeft, PIXELS / 2 - 1) : PIXELS - 1 - Math.min(fromRight, PIXELS / 2 - 1);
		} else {
			column = Math.floorMod(Mth.floor(along * PIXELS), PIXELS);
		}
		column = Mth.clamp(column, 0, sideImg.getWidth() - 1);
		return sideImg.getPixelRGBA(column, row);
	}

	/** How far up or down the flat side containing this point goes, following the model's faces in that plane. */
	private static float reach(Direction direction, float plane, float along, float y, List<Face> faces, Vertical toward) {
		float edge = y;
		boolean moved = true;
		while (moved) {
			moved = false;
			for (Face other : faces) {
				if (other.direction() != direction || Math.abs(other.plane() - plane) > EPSILON
						|| along < other.minAlong() - EPSILON || along > other.maxAlong() + EPSILON
						|| edge < other.minY() - EPSILON || edge > other.maxY() + EPSILON) {
					continue;
				}
				if (toward == Vertical.UP && other.maxY() > edge + EPSILON) {
					edge = other.maxY();
					moved = true;
				} else if (toward == Vertical.DOWN && other.minY() < edge - EPSILON) {
					edge = other.minY();
					moved = true;
				}
			}
		}
		return edge;
	}

	/**
	 * How far to the given side the side face goes from this point, pixel by pixel, while it stays on the model's faces in
	 * this plane and hangs from the same top. Where the side goes on higher up (the riser of a stair) it stops.
	 */
	private static float ledgeEdge(Direction direction, float plane, float along, float y, float top, List<Face> faces, Side toward) {
		float step = 1.0F / PIXELS;
		float last = (Mth.floor(along * PIXELS) + 0.5F) / PIXELS;
		for (int i = 0; i < 4 * PIXELS; i++) {
			float next = toward == Side.RIGHT ? last + step : last - step;
			if (!onSide(direction, plane, next, y, faces) || Math.abs(reach(direction, plane, next, y, faces, Vertical.UP) - top) > EPSILON) {
				break;
			}
			last = next;
		}
		return toward == Side.RIGHT ? last + step / 2 : last - step / 2;
	}

	private static boolean onSide(Direction direction, float plane, float along, float y, List<Face> faces) {
		for (Face other : faces) {
			if (other.direction() == direction && Math.abs(other.plane() - plane) <= EPSILON
					&& along >= other.minAlong() - EPSILON && along <= other.maxAlong() + EPSILON
					&& y >= other.minY() - EPSILON && y <= other.maxY() + EPSILON) {
				return true;
			}
		}
		return false;
	}

	/** How far to the given side the flat side containing this point goes at its height, following the model's faces in that plane. */
	private static float across(Direction direction, float plane, float along, float y, List<Face> faces, Side toward) {
		float edge = along;
		boolean moved = true;
		while (moved) {
			moved = false;
			for (Face other : faces) {
				if (other.direction() != direction || Math.abs(other.plane() - plane) > EPSILON
						|| y < other.minY() - EPSILON || y > other.maxY() + EPSILON
						|| edge < other.minAlong() - EPSILON || edge > other.maxAlong() + EPSILON) {
					continue;
				}
				if (toward == Side.RIGHT && other.maxAlong() > edge + EPSILON) {
					edge = other.maxAlong();
					moved = true;
				} else if (toward == Side.LEFT && other.minAlong() < edge - EPSILON) {
					edge = other.minAlong();
					moved = true;
				}
			}
		}
		return edge;
	}

	/** Which of a face's pixels get the overlay. */
	private enum Coverage {
		ALL_PIXELS,
		/** Only where the block's own texture isn't transparent. */
		OPAQUE_PIXELS
	}

	private enum Vertical {
		UP,
		DOWN
	}

	private enum Side {
		LEFT,
		RIGHT
	}

	/* ---------- Lying overlays ---------- */

	/** A top edge on a side face, from left to right when looking at the side: where it is across, and its height. */
	private record Edge(float a0, float y0, float a1, float y1) {
		boolean isFlat() {
			return Math.abs(y1 - y0) < EPSILON;
		}

		float yAt(float along) {
			return a1 - a0 < EPSILON ? y0 : y0 + (y1 - y0) * (along - a0) / (a1 - a0);
		}
	}

	/**
	 * The stretches of this side face's edges that are the outer edges of covered tops: the edge of a top runs along
	 * them, the top lies behind the side, the side goes down from there, and no other top goes on past it.
	 */
	private static List<Edge> edgesUnder(Face side, List<Face> tops) {
		Direction direction = side.direction();
		int step = direction.getStepX() + direction.getStepZ();
		List<Edge> edges = new ArrayList<>();
		for (Face top : tops) {
			if ((planeOf(direction, top.centerX(), top.centerZ()) - side.plane()) * step > -EPSILON) {
				continue; // the top must lie behind the side
			}
			for (int i = 0; i < 4; i++) {
				Optional<float[]> shared = side.overlapWith(top.vertex(i), top.vertex((i + 1) % 4));
				if (shared.isEmpty()) {
					continue;
				}
				float[] overlap = shared.get();
				float a0 = alongSide(direction, overlap[0], overlap[2]), a1 = alongSide(direction, overlap[3], overlap[5]);
				float y0 = overlap[1], y1 = overlap[4];
				if (a1 < a0) {
					float t = a0;
					a0 = a1;
					a1 = t;
					t = y0;
					y0 = y1;
					y1 = t;
				}
				if (a1 - a0 < EPSILON || side.minY() > Math.min(y0, y1) - EPSILON || goesOnPast(side, top, tops, overlap)) {
					continue;
				}
				edges.add(new Edge(a0, y0, a1, y1));
			}
		}
		return edges;
	}

	/** Whether another top in front of the side shares this edge: the surface goes on over the side, it's no edge. */
	private static boolean goesOnPast(Face side, Face top, List<Face> tops, float[] segment) {
		Direction direction = side.direction();
		int step = direction.getStepX() + direction.getStepZ();
		for (Face other : tops) {
			if (other == top || (planeOf(direction, other.centerX(), other.centerZ()) - side.plane()) * step < EPSILON) {
				continue;
			}
			for (int i = 0; i < 4; i++) {
				float[] p = other.vertex(i), q = other.vertex((i + 1) % 4);
				if (onLine(segment, 0, p, q) && onLine(segment, 3, p, q)) {
					return true;
				}
			}
		}
		return false;
	}

	/** Whether the point at {@code points[offset..offset+2]} is on the line through p and q. */
	private static boolean onLine(float[] points, int offset, float[] p, float[] q) {
		float dx = q[0] - p[0], dy = q[1] - p[1], dz = q[2] - p[2];
		float rx = points[offset] - p[0], ry = points[offset + 1] - p[1], rz = points[offset + 2] - p[2];
		float cx = ry * dz - rz * dy, cy = rz * dx - rx * dz, cz = rx * dy - ry * dx;
		float length = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
		return length > EPSILON && Math.sqrt(cx * cx + cy * cy + cz * cz) / length < EPSILON;
	}

	/** Whether any part of the model is above this point, touching it or not. */
	private static boolean somethingAbove(float x, float y, float z, List<Face> faces) {
		for (Face other : faces) {
			if (other.direction().getAxis().isHorizontal() || other.maxY() <= y + INSET_EPSILON) {
				continue;
			}
			float height = other.heightAt(x, z);
			if (!Float.isNaN(height) && height > y + INSET_EPSILON) {
				return true;
			}
		}
		return false;
	}

	/**
	 * The band hanging from a top edge of this side face: always the whole band from the top of the side texture,
	 * following the edge (slanted on slopes) and going below the face when it is shorter, a hair in front of it. It
	 * doesn't hang where the block next to it fills the spot right under the edge or where another part of the model
	 * is above the edge (the upper step of stairs on the lower one), and ends with an end piece wherever it stops.
	 */
	private Optional<Patch> hang(Face face, Edge edge, List<Face> faces, List<Face> undersides, Surroundings surroundings, NativeImage sideImg) {
		Direction direction = face.direction();
		float plane = face.plane();
		boolean onBlockSide = switch (direction) {
			case NORTH, WEST -> Math.abs(plane) < EPSILON;
			default -> Math.abs(plane - 1) < EPSILON;
		};
		int x0 = Mth.floor(edge.a0() * PIXELS + EPSILON), x1 = Mth.ceil(edge.a1() * PIXELS - EPSILON);
		int width = x1 - x0;
		if (width <= 0 || width > MAX_PATCH_SIZE) {
			return Optional.empty();
		}
		// Where the fall can go along this edge: the whole flat edge along this side, or the slanted edge itself
		int start, end;
		if (edge.isFlat()) {
			float middle = (edge.a0() + edge.a1()) / 2;
			float edgeY = edge.y0() - INSET_EPSILON;
			start = Math.min(x0, Math.round(across(direction, plane, middle, edgeY, faces, Side.LEFT) * PIXELS));
			end = Math.max(x1, Math.round(across(direction, plane, middle, edgeY, faces, Side.RIGHT) * PIXELS));
		} else {
			start = x0;
			end = x1;
		}
		if (end - start <= 0 || end - start > MAX_PATCH_SIZE) {
			return Optional.empty();
		}
		float inside = plane - (direction.getStepX() + direction.getStepZ()) * INSET_EPSILON;
		float[] point = new float[3];
		boolean[] hidden = new boolean[end - start];
		for (int p = start; p < end; p++) {
			float along = (p + 0.5F) / PIXELS;
			float top = edge.yAt(Mth.clamp(along, edge.a0(), edge.a1()));
			int row = Mth.clamp(Mth.ceil(top * PIXELS - EPSILON) - 1, 0, PIXELS - 1);
			putOnSide(point, 0, direction, inside, along, top);
			hidden[p - start] = (onBlockSide && surroundings.isOccupied(direction, p, row))
					|| underAnotherPart(point[0], top, point[2], undersides)
					|| somethingAbove(point[0], top, point[2], faces);
		}
		// Ends from the blocks around only count for level edges; a slanted one going on into the next block (a
		// railing) has no end there
		int ends = edge.isFlat() ? surroundings.ends(direction) : 0;
		int piece = sideImg.getWidth() / LYING_SIDE_PIECES;
		int[] pixels = new int[width * sideBand];
		boolean any = false;
		for (int tx = 0; tx < width; tx++) {
			int p = x0 + tx;
			if (p < start || p >= end || hidden[p - start]) {
				continue;
			}
			// The stretch of the fall this pixel is in, between the ends of the edge and the hidden pixels
			int runStart = p, runEnd = p + 1;
			while (runStart > start && !hidden[runStart - 1 - start]) {
				runStart--;
			}
			while (runEnd < end && !hidden[runEnd - start]) {
				runEnd++;
			}
			boolean leftEnd = runStart > 0 || (ends & Surroundings.LEFT_END) != 0;
			boolean rightEnd = runEnd < PIXELS || (ends & Surroundings.RIGHT_END) != 0;
			int fromLeft = p - runStart, fromRight = runEnd - 1 - p;
			int column;
			if (leftEnd && fromLeft < piece / 2 && (fromLeft <= fromRight || !rightEnd)) {
				column = fromLeft;
			} else if (rightEnd && fromRight < piece / 2) {
				column = LYING_SIDE_PIECES * piece - 1 - fromRight;
			} else {
				column = piece + Math.floorMod(p, piece);
			}
			column = Mth.clamp(column, 0, sideImg.getWidth() - 1);
			for (int r = 0; r < sideBand; r++) {
				int color = sideImg.getPixelRGBA(column, r);
				if ((color >>> 24) != 0) {
					pixels[r * width + tx] = color;
					any = true;
				}
			}
		}
		if (!any) {
			return Optional.empty();
		}
		float front = plane + (direction.getStepX() + direction.getStepZ()) * EPSILON;
		float band = sideBand / (float) PIXELS;
		float[] xyz = new float[12];
		putOnSide(xyz, 0, direction, front, edge.a0(), edge.y0());
		putOnSide(xyz, 1, direction, front, edge.a0(), edge.y0() - band);
		putOnSide(xyz, 2, direction, front, edge.a1(), edge.y1() - band);
		putOnSide(xyz, 3, direction, front, edge.a1(), edge.y1());
		float[] px = {edge.a0() * PIXELS, edge.a0() * PIXELS, edge.a1() * PIXELS, edge.a1() * PIXELS};
		float[] py = {0, sideBand, sideBand, 0};
		return Optional.of(new Patch(Face.create(direction, face.cullFace(), xyz, px, py, null), x0, 0, width, sideBand, pixels));
	}

	/** Puts the point {@code along} the side at height {@code y}, in the side's plane, as corner {@code i}. */
	private static void putOnSide(float[] xyz, int i, Direction direction, float plane, float along, float y) {
		float x, z;
		switch (direction) {
			case NORTH -> {
				x = 1 - along;
				z = plane;
			}
			case SOUTH -> {
				x = along;
				z = plane;
			}
			case WEST -> {
				x = plane;
				z = along;
			}
			default -> {
				x = plane;
				z = 1 - along;
			}
		}
		xyz[i * 3] = x;
		xyz[i * 3 + 1] = y;
		xyz[i * 3 + 2] = z;
	}

	/* ---------- Parts resting on others ---------- */

	/**
	 * Whether another part of the model rests on the top edge of this side, like a table top on a leg: the underside
	 * of that part covers the spot just inside the face, at the height where the side ends.
	 */
	private static boolean coveredFromAbove(Direction direction, float x, float top, float z, List<Face> faces) {
		float insideX = x - direction.getStepX() * INSET_EPSILON;
		float insideZ = z - direction.getStepZ() * INSET_EPSILON;
		return underAnotherPart(insideX, top, insideZ, faces);
	}

	/**
	 * The undersides of parts that stand on something: faces looking down with sides going up from them. Leaves out
	 * the down faces of inside-out elements (like a lamp shade's inner outline), which have nothing above them.
	 */
	private static List<Face> restingUndersides(List<Face> faces) {
		List<Face> undersides = new ArrayList<>();
		for (Face down : faces) {
			if (down.direction() != Direction.DOWN || down.maxY() - down.minY() > EPSILON) {
				continue;
			}
			float y = down.minY();
			float minX = down.minX(), maxX = down.maxX(), minZ = down.minZ(), maxZ = down.maxZ();
			for (Face side : faces) {
				if (!side.direction().getAxis().isHorizontal() || Math.abs(side.minY() - y) > EPSILON || side.maxY() <= y + EPSILON) {
					continue;
				}
				float sx = side.centerX();
				float sz = side.centerZ();
				boolean inside = sx >= minX - EPSILON && sx <= maxX + EPSILON && sz >= minZ - EPSILON && sz <= maxZ + EPSILON;
				// The side must be a wall of that part: on the edge of the underside, facing out
				boolean onEdge = switch (side.direction()) {
					case NORTH -> Math.abs(sz - minZ) < EPSILON;
					case SOUTH -> Math.abs(sz - maxZ) < EPSILON;
					case WEST -> Math.abs(sx - minX) < EPSILON;
					default -> Math.abs(sx - maxX) < EPSILON;
				};
				if (inside && onEdge) {
					undersides.add(down);
					break;
				}
			}
		}
		return undersides;
	}

	/** Whether another part of the model rests on this point of a top face (its underside touches it). */
	private static boolean underAnotherPart(float x, float y, float z, List<Face> faces) {
		for (Face other : faces) {
			if (other.direction() != Direction.DOWN || Math.abs(other.minY() - y) > EPSILON || other.maxY() - other.minY() > EPSILON) {
				continue;
			}
			if (x > other.minX() && x < other.maxX() && z > other.minZ() && z < other.maxZ()) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Whether another part of the model goes up all around this pixel of a top face, like the upper step of stairs
	 * around the back of the lower one: looking sideways from just above it, only the backs of that part's sides are
	 * seen. One side may be missing from the model.
	 */
	private static boolean insideAnotherPart(float x, float y, float z, List<Face> faces) {
		float above = y + INSET_EPSILON;
		int backs = 0;
		for (Direction toward : Direction.Plane.HORIZONTAL) {
			int step = toward.getStepX() + toward.getStepZ();
			float from = planeOf(toward, x, z);
			float nearest = Float.MAX_VALUE;
			boolean back = false;
			for (Face side : faces) {
				if (side.direction().getAxis() != toward.getAxis() || above < side.minY() || above > side.maxY() || !side.isInPlane()) {
					continue;
				}
				float along = alongSide(side.direction(), x, z);
				float distance = (side.plane() - from) * step;
				if (along < side.minAlong() || along > side.maxAlong() || distance < 0 || distance > nearest + EPSILON) {
					continue;
				}
				boolean sideBack = side.direction() == toward;
				// Both faces of a flat part: it is seen from the front
				back = Math.abs(distance - nearest) <= EPSILON ? back && sideBack : sideBack;
				nearest = Math.min(nearest, distance);
			}
			if (nearest == Float.MAX_VALUE) {
				continue;
			}
			// A pixel only partly inside keeps its frost
			if (!back || nearest < 0.5F / PIXELS - EPSILON) {
				return false;
			}
			backs++;
		}
		return backs >= 3;
	}

	/** Horizontal position across a side face, left to right when looking at it. */
	private static float alongSide(Direction direction, float x, float z) {
		return switch (direction) {
			case NORTH -> 1 - x;
			case SOUTH -> x;
			case WEST -> z;
			default -> 1 - z;
		};
	}

	private static float planeOf(Direction direction, float x, float z) {
		return direction.getAxis() == Direction.Axis.X ? x : z;
	}

	private boolean loadImages() {
		if (topImage != null && sideImage != null) {
			return true;
		}
		if (imagesLoadAttempted) {
			return false;
		}
		imagesLoadAttempted = true;
		NativeImage loadedTop = loadImage(topTexture).orElse(null);
		NativeImage loadedSide = loadImage(sideTexture).orElse(null);
		boolean validSide = loadedSide != null
				&& loadedSide.getHeight() >= sideBand
				&& (!lies() || loadedSide.getWidth() >= LYING_SIDE_PIECES * PIXELS);
		if (loadedTop == null || !validSide) {
			if (loadedSide != null && !validSide) {
				UnusualFurniture.LOGGER.error("The {} side texture {} is too small for its {}px band", name, sideTexture, sideBand);
			}
			if (loadedTop != null) {
				loadedTop.close();
			}
			if (loadedSide != null) {
				loadedSide.close();
			}
			return false;
		}
		topImage = loadedTop;
		sideImage = loadedSide;
		return true;
	}

	private Optional<NativeImage> loadImage(ResourceLocation location) {
		Optional<Resource> resource = Minecraft.getInstance().getResourceManager().getResource(location);
		if (resource.isEmpty()) {
			UnusualFurniture.LOGGER.error("Missing {} texture {}", name, location);
			return Optional.empty();
		}
		try (InputStream stream = resource.get().open()) {
			NativeImage image = NativeImage.read(stream);
			if (image.getWidth() < PIXELS || image.getHeight() < PIXELS) {
				UnusualFurniture.LOGGER.error("The {} texture {} must be at least 16x16", name, location);
				image.close();
				return Optional.empty();
			}
			return Optional.of(image);
		} catch (IOException e) {
			UnusualFurniture.LOGGER.error("Couldn't read the {} texture {}", name, location, e);
			return Optional.empty();
		}
	}

	/* ---------- Data ---------- */

	/**
	 * A face to cover: its corners, where each corner is in texture pixels, and which texture pixels are opaque.
	 * Model faces use their own sprite; hitbox faces use 16 pixels per block and are fully opaque.
	 */
	private record Face(Direction direction, @Nullable Direction cullFace, float[] xyz, float[] px, float[] py,
						@Nullable SpriteContents sprite,
						float plane, float minAlong, float maxAlong, float minY, float maxY,
						float minX, float maxX, float minZ, float maxZ) {
		static Optional<Face> ofQuad(BakedQuad quad, @Nullable Direction cullFace) {
			//? if <26.1 {
			Direction direction = quad.getDirection();
			int[] data = quad.getVertices();
			int stride = data.length / 4;
			TextureAtlasSprite sprite = quad.getSprite();
			if (stride < 6 || sprite == null) {
				return Optional.empty();
			}
			//?} else {
			/*Direction direction = quad.direction();
			TextureAtlasSprite sprite = quad.materialInfo().sprite();
			*///?}
			SpriteContents contents = sprite.contents();
			float uSpan = sprite.getU1() - sprite.getU0();
			float vSpan = sprite.getV1() - sprite.getV0();
			if (uSpan == 0 || vSpan == 0) {
				return Optional.empty();
			}
			float[] xyz = new float[12];
			float[] px = new float[4];
			float[] py = new float[4];
			for (int i = 0; i < 4; i++) {
				//? if <26.1 {
				int base = i * stride;
				xyz[i * 3] = Float.intBitsToFloat(data[base]);
				xyz[i * 3 + 1] = Float.intBitsToFloat(data[base + 1]);
				xyz[i * 3 + 2] = Float.intBitsToFloat(data[base + 2]);
				float u = Float.intBitsToFloat(data[base + 4]);
				float v = Float.intBitsToFloat(data[base + 5]);
				//?} else {
				/*xyz[i * 3] = quad.position(i).x();
				xyz[i * 3 + 1] = quad.position(i).y();
				xyz[i * 3 + 2] = quad.position(i).z();
				float u = UVPair.unpackU(quad.packedUV(i));
				float v = UVPair.unpackV(quad.packedUV(i));
				*///?}
				px[i] = (u - sprite.getU0()) / uSpan * contents.width();
				py[i] = (v - sprite.getV0()) / vSpan * contents.height();
			}
			return Optional.of(create(direction, cullFace, xyz, px, py, contents));
		}

		static void addBox(AABB box, List<Face> faces) {
			float x0 = (float) box.minX, y0 = (float) box.minY, z0 = (float) box.minZ;
			float x1 = (float) box.maxX, y1 = (float) box.maxY, z1 = (float) box.maxZ;
			addBoxFace(faces, Direction.DOWN, null,
					new float[]{x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1});
			addBoxFace(faces, Direction.UP, y1 >= 1 ? Direction.UP : null,
					new float[]{x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0});
			addBoxFace(faces, Direction.NORTH, z0 <= 0 ? Direction.NORTH : null,
					new float[]{x1, y1, z0, x1, y0, z0, x0, y0, z0, x0, y1, z0});
			addBoxFace(faces, Direction.SOUTH, z1 >= 1 ? Direction.SOUTH : null,
					new float[]{x0, y1, z1, x0, y0, z1, x1, y0, z1, x1, y1, z1});
			addBoxFace(faces, Direction.WEST, x0 <= 0 ? Direction.WEST : null,
					new float[]{x0, y1, z0, x0, y0, z0, x0, y0, z1, x0, y1, z1});
			addBoxFace(faces, Direction.EAST, x1 >= 1 ? Direction.EAST : null,
					new float[]{x1, y1, z1, x1, y0, z1, x1, y0, z0, x1, y1, z0});
		}

		private static void addBoxFace(List<Face> faces, Direction direction, @Nullable Direction cullFace, float[] xyz) {
			float[] px = new float[4];
			float[] py = new float[4];
			for (int i = 0; i < 4; i++) {
				float x = xyz[i * 3], y = xyz[i * 3 + 1], z = xyz[i * 3 + 2];
				if (direction == Direction.UP) {
					px[i] = x * PIXELS;
					py[i] = z * PIXELS;
				} else {
					px[i] = alongSide(direction, x, z) * PIXELS;
					py[i] = (1 - y) * PIXELS;
				}
			}
			faces.add(create(direction, cullFace, xyz, px, py, null));
		}

		private static Face create(Direction direction, @Nullable Direction cullFace, float[] xyz, float[] px, float[] py, @Nullable SpriteContents sprite) {
			float minAlong = Float.MAX_VALUE, maxAlong = -Float.MAX_VALUE, minY = Float.MAX_VALUE, maxY = -Float.MAX_VALUE, plane = 0;
			float minX = Float.MAX_VALUE, maxX = -Float.MAX_VALUE, minZ = Float.MAX_VALUE, maxZ = -Float.MAX_VALUE;
			for (int i = 0; i < 4; i++) {
				float x = xyz[i * 3], y = xyz[i * 3 + 1], z = xyz[i * 3 + 2];
				float along = alongSide(direction, x, z);
				minAlong = Math.min(minAlong, along);
				maxAlong = Math.max(maxAlong, along);
				minY = Math.min(minY, y);
				maxY = Math.max(maxY, y);
				minX = Math.min(minX, x);
				maxX = Math.max(maxX, x);
				minZ = Math.min(minZ, z);
				maxZ = Math.max(maxZ, z);
				plane += planeOf(direction, x, z) / 4;
			}
			return new Face(direction, cullFace, xyz, px, py, sprite, plane, minAlong, maxAlong, minY, maxY, minX, maxX, minZ, maxZ);
		}

		/** A side face lying in its plane: not tilted (it may still have a slanted top edge). */
		boolean isInPlane() {
			for (int i = 0; i < 4; i++) {
				if (Math.abs(planeOf(direction, xyz[i * 3], xyz[i * 3 + 2]) - plane) > EPSILON) {
					return false;
				}
			}
			return true;
		}

		/** A level face, not a slope. */
		boolean isFlat() {
			return maxY - minY < EPSILON;
		}

		float[] vertex(int i) {
			return new float[]{xyz[i * 3], xyz[i * 3 + 1], xyz[i * 3 + 2]};
		}

		float centerX() {
			return (xyz[0] + xyz[3] + xyz[6] + xyz[9]) / 4;
		}

		float centerZ() {
			return (xyz[2] + xyz[5] + xyz[8] + xyz[11]) / 4;
		}

		/**
		 * The part of the line from p to q that one of this face's edges covers too, as two points
		 * ({@code x0, y0, z0, x1, y1, z1}).
		 */
		Optional<float[]> overlapWith(float[] p, float[] q) {
			float dx = q[0] - p[0], dy = q[1] - p[1], dz = q[2] - p[2];
			float lengthSqr = dx * dx + dy * dy + dz * dz;
			if (lengthSqr < EPSILON * EPSILON) {
				return Optional.empty();
			}
			for (int i = 0; i < 4; i++) {
				float[] r = vertex(i), s = vertex((i + 1) % 4);
				float[] both = {r[0], r[1], r[2], s[0], s[1], s[2]};
				if (!onLine(both, 0, p, q) || !onLine(both, 3, p, q)) {
					continue;
				}
				float tr = ((r[0] - p[0]) * dx + (r[1] - p[1]) * dy + (r[2] - p[2]) * dz) / lengthSqr;
				float ts = ((s[0] - p[0]) * dx + (s[1] - p[1]) * dy + (s[2] - p[2]) * dz) / lengthSqr;
				float from = Math.max(0, Math.min(tr, ts)), to = Math.min(1, Math.max(tr, ts));
				if ((to - from) * Math.sqrt(lengthSqr) < EPSILON) {
					continue;
				}
				return Optional.of(new float[]{p[0] + dx * from, p[1] + dy * from, p[2] + dz * from, p[0] + dx * to, p[1] + dy * to, p[2] + dz * to});
			}
			return Optional.empty();
		}

		/** The height of this face right above or below (x, z), or NaN when it isn't there. */
		float heightAt(float x, float z) {
			if (x < minX - EPSILON || x > maxX + EPSILON || z < minZ - EPSILON || z > maxZ + EPSILON) {
				return Float.NaN;
			}
			float height = heightIn(0, 1, 2, x, z);
			return Float.isNaN(height) ? heightIn(0, 2, 3, x, z) : height;
		}

		private float heightIn(int a, int b, int c, float x, float z) {
			float ax = xyz[a * 3], az = xyz[a * 3 + 2];
			float bx = xyz[b * 3] - ax, bz = xyz[b * 3 + 2] - az;
			float cx = xyz[c * 3] - ax, cz = xyz[c * 3 + 2] - az;
			float det = bx * cz - bz * cx;
			if (Math.abs(det) < DET_EPSILON) {
				return Float.NaN;
			}
			float px = x - ax, pz = z - az;
			float u = (px * cz - pz * cx) / det;
			float v = (bx * pz - bz * px) / det;
			if (u < -BARY_EPSILON || v < -BARY_EPSILON || u + v > 1 + BARY_EPSILON) {
				return Float.NaN;
			}
			return xyz[a * 3 + 1] + u * (xyz[b * 3 + 1] - xyz[a * 3 + 1]) + v * (xyz[c * 3 + 1] - xyz[a * 3 + 1]);
		}

		boolean isOpaque(int texX, int texY) {
			if (sprite == null) {
				return true;
			}
			if (texX < 0 || texY < 0 || texX >= sprite.width() || texY >= sprite.height()) {
				return false;
			}
			return !sprite.isTransparent(0, texX, texY);
		}
	}

	private static final class Patch {
		private final Face face;
		private final int minX;
		private final int minY;
		private final int width;
		private final int height;
		private final int[] pixels;
		int x;
		int y;

		Patch(Face face, int minX, int minY, int width, int height, int[] pixels) {
			this.face = face;
			this.minX = minX;
			this.minY = minY;
			this.width = width;
			this.height = height;
			this.pixels = pixels;
		}

		Face face() {
			return face;
		}

		int minX() {
			return minX;
		}

		int minY() {
			return minY;
		}

		int width() {
			return width;
		}

		int height() {
			return height;
		}

		int[] pixels() {
			return pixels;
		}
	}

	/**
	 * {@code backCulled}: drawn only from the front, like the block's own faces. Without it, both faces of a
	 * two-sided cross model (grass, flowers) showed their frost, the back one mirrored through the front one.
	 */
	record OverlayQuad(float[] xyz, float[] uv, Direction face, @Nullable Direction cullFace, float[] normal, boolean backCulled) {
	}

	/** The painted overlay of one model variant. Without a render type there is nothing to draw. */
	public record Mesh(BakedModel model, @Nullable ResourceLocation texture, @Nullable RenderType renderType, List<OverlayQuad> quads, LiftedCorners corners) {
		static Mesh empty(BakedModel model) {
			return new Mesh(model, null, null, List.of(), new LiftedCorners(List.of(), 0));
		}

		void release() {
			if (texture != null) {
				Minecraft.getInstance().getTextureManager().release(texture);
			}
		}
	}

	private record MeshKey(BlockState state, long quadsHash, Surroundings surroundings) {
	}

	private record PosEntry(BlockState state, Surroundings surroundings, Mesh mesh) {
	}
}

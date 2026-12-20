package net.toopa.unusual_furniture.client.renderer;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.toopa.unusual_furniture.common.UnusualFurniture;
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
import net.minecraft.client.resources.model.BakedModel;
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

/**
 * Something drawn over blocks' own models, like frost or a tablecloth.
 * <p>
 * For each block model, a texture is painted pixel by pixel on the block's own texture pixels, then drawn over the
 * model's faces. So the overlay follows any shape (slabs, stairs, 3D models), skips the transparent pixels of the
 * block's texture, and repeats instead of stretching on faces bigger than a block.
 * <ul>
 * <li>Faces looking up get the top texture, tiled on x and z.</li>
 * <li>Faces looking sideways get the side texture hanging from the top of the face. Where the same flat side
 * goes on higher up in the model (the back of stairs), it hangs from there, so there is no line in the
 * middle of a face. Sides shorter than the side texture's band show the bottom of the band.</li>
 * </ul>
 * Blocks whose model is drawn by a block entity (chests, signs...) have no faces, so their hitbox is used instead.
 * The painted textures are shared by every block using the same model and the same {@code variant}.
 */
public final class OverlayRenderer {

	private static final int STRIDE = DefaultVertexFormat.BLOCK.getVertexSize() / 4;
	private static final @Nullable Direction[] CULL_FACES = {Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, null};
	private static final int PIXELS = 16;
	private static final int MAX_TEXTURE_WIDTH = 256;
	private static final float EPSILON = 1.0E-3F;
	private static final TagKey<Block> GLASS_BLOCKS = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", "glass_blocks"));
	private static final TagKey<Block> GLASS_PANES = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", "glass_panes"));
	private static final RandomSource RANDOM = RandomSource.create();

	/** Picks the side texture's column for a pixel of a side face. */
	@FunctionalInterface
	public interface SideColumns {
		/**
		 * @param direction where the side face looks
		 * @param pixel     the pixel across the side, 0 to 15, left to right when looking at the side
		 * @param variant   the variant given to {@link #meshAt}
		 * @return the column of the side texture, or -1 for nothing on this pixel
		 */
		int column(Direction direction, int pixel, int variant);
	}

	/** For overlays hanging from the top: what is around each side of the block, from the {@code variant}. */
	@FunctionalInterface
	public interface Edges {
		/** A block goes on next to this side at the same height: no fall where the top reaches that side. */
		int BLOCKED = 1;
		/** The fall doesn't go on along the next block on the left (looking at the side). */
		int LEFT_END = 2;
		/** The fall doesn't go on along the next block on the right. */
		int RIGHT_END = 4;

		/** {@link #BLOCKED}, {@link #LEFT_END} and {@link #RIGHT_END} for this side. */
		int bits(Direction direction, int variant);
	}

	private final String name;
	private final ResourceLocation topTexture;
	private final ResourceLocation sideTexture;
	/** The side texture's band ends here; shorter sides start this many rows up from it. */
	private final int sideBand;
	private final @Nullable SideColumns sideColumns;
	/** Set when the overlay covers only the highest top of the model and hangs the side band from its edges. */
	private final @Nullable Edges edges;

	/** What each position looked like last frame. */
	private final Long2ObjectOpenHashMap<PosEntry> positions = new Long2ObjectOpenHashMap<>();
	/** Painted overlay per model variant. */
	private final Map<MeshKey, Mesh> meshes = new HashMap<>();
	private @Nullable ClientLevel positionsLevel;
	private @Nullable NativeImage topImage;
	private @Nullable NativeImage sideImage;
	private int textureCount;

	/**
	 * An overlay covering the whole model, like frost.
	 *
	 * @param name     names the painted textures ({@code unusual_furniture:<name>/<n>}) and the log messages
	 * @param sideBand how many rows of the side texture make its band
	 */
	public OverlayRenderer(String name, ResourceLocation topTexture, ResourceLocation sideTexture, int sideBand, SideColumns sideColumns) {
		this(name, topTexture, sideTexture, sideBand, sideColumns, null);
	}

	/**
	 * An overlay lying on the model like a cloth: only the highest top is covered, all of it (holes in the block's
	 * texture included), and its edges always hang the whole band, even past the bottom of a short side. The side
	 * texture is three pieces wide: left end, middle, right end.
	 */
	public OverlayRenderer(String name, ResourceLocation topTexture, ResourceLocation sideTexture, int sideBand, Edges edges) {
		this(name, topTexture, sideTexture, sideBand, null, edges);
	}

	private OverlayRenderer(String name, ResourceLocation topTexture, ResourceLocation sideTexture, int sideBand,
							@Nullable SideColumns sideColumns, @Nullable Edges edges) {
		this.name = name;
		this.topTexture = topTexture;
		this.sideTexture = sideTexture;
		this.sideBand = sideBand;
		this.sideColumns = sideColumns;
		this.edges = edges;
	}

	/** Forgets every position when the level changed or everything was sent again. */
	public void reset(@Nullable ClientLevel level, boolean all) {
		if (all || level != positionsLevel) {
			positions.clear();
			positionsLevel = level;
		}
	}

	public void forget(long pos) {
		positions.remove(pos);
	}

	/* ---------- Drawing ---------- */

	public void draw(VertexConsumer consumer, PoseStack poseStack, ClientLevel level, BlockPos pos, BlockState state, Mesh mesh, Vec3 cam) {
		Vec3 offset = state.getOffset(level, pos);
		poseStack.pushPose();
		poseStack.translate(pos.getX() - cam.x + offset.x, pos.getY() - cam.y + offset.y, pos.getZ() - cam.z + offset.z);
		PoseStack.Pose pose = poseStack.last();
		for (OverlayQuad quad : mesh.quads()) {
			Direction cullFace = quad.cullFace();
			if (cullFace != null && !Block.shouldRenderFace(state, level, pos, cullFace, pos.relative(cullFace))) {
				continue;
			}
			int light = lightFacing(level, pos, quad.face());
			float nx = quad.face().getStepX();
			float ny = quad.face().getStepY();
			float nz = quad.face().getStepZ();
			float[] xyz = quad.xyz();
			float[] uv = quad.uv();
			for (int i = 0; i < 4; i++) {
				consumer.addVertex(pose, xyz[i * 3], xyz[i * 3 + 1], xyz[i * 3 + 2])
						.setColor(-1)
						.setUv(uv[i * 2], uv[i * 2 + 1])
						.setOverlay(OverlayTexture.NO_OVERLAY)
						.setLight(light)
						.setNormal(pose, nx, ny, nz);
			}
		}
		poseStack.popPose();
	}

	/** The brightest of the block's own light and the light in front of the face, so overlays on solid blocks aren't black. */
	private static int lightFacing(ClientLevel level, BlockPos pos, Direction face) {
		int own = LevelRenderer.getLightColor(level, pos);
		int front = LevelRenderer.getLightColor(level, pos.relative(face));
		return LightTexture.pack(
				Math.max(LightTexture.block(own), LightTexture.block(front)),
				Math.max(LightTexture.sky(own), LightTexture.sky(front)));
	}

	/* ---------- Meshes ---------- */

	/** The painted overlay for the block here. {@code variant} is passed on to the side columns. */
	public Mesh meshAt(ClientLevel level, BlockPos pos, long packed, BlockState state, int variant) {
		BakedModel model = Minecraft.getInstance().getBlockRenderer().getBlockModel(state);
		PosEntry entry = positions.get(packed);
		if (entry != null && entry.state() == state && entry.variant() == variant && entry.mesh().model() == model) {
			return entry.mesh();
		}

		List<BakedQuad> quads = new ArrayList<>();
		List<@Nullable Direction> cullFaces = new ArrayList<>();
		if (state.getRenderShape() == RenderShape.MODEL) {
			long seed = state.getSeed(pos);
			for (Direction cullFace : CULL_FACES) {
				RANDOM.setSeed(seed);
				for (BakedQuad quad : model.getQuads(state, cullFace, RANDOM)) {
					quads.add(quad);
					cullFaces.add(cullFace);
				}
			}
		}
		// Random variants (rotated models...) give different quads: one mesh per variant
		long hash = quads.size();
		for (BakedQuad quad : quads) {
			hash = hash * 31 + System.identityHashCode(quad);
		}
		MeshKey key = new MeshKey(state, hash, variant);
		Mesh mesh = meshes.get(key);
		if (mesh == null || mesh.model() != model) {
			if (mesh != null) {
				mesh.release();
			}
			mesh = build(level, pos, state, model, quads, cullFaces, variant);
			meshes.put(key, mesh);
		}
		positions.put(packed, new PosEntry(state, variant, mesh));
		return mesh;
	}

	private Mesh build(ClientLevel level, BlockPos pos, BlockState state, BakedModel model, List<BakedQuad> quads, List<@Nullable Direction> cullFaces, int variant) {
		List<Face> faces = new ArrayList<>();
		for (int i = 0; i < quads.size(); i++) {
			Face face = Face.ofQuad(quads.get(i), cullFaces.get(i));
			if (face != null) {
				faces.add(face);
			}
		}
		if (faces.isEmpty() && quads.isEmpty()) {
			// Drawn by a block entity: follow the hitbox, without the block's offset since it is added when drawing
			Vec3 offset = state.getOffset(level, pos);
			for (AABB box : state.getShape(level, pos).toAabbs()) {
				Face.addBox(box.move(-offset.x, -offset.y, -offset.z), faces);
			}
		}
		if (faces.stream().allMatch(face -> face.direction() == Direction.DOWN) || !loadImages()) {
			return new Mesh(model, null, null, List.of());
		}

		// Glass is covered all over, transparent parts included; other blocks only on their opaque pixels
		boolean full = state.is(GLASS_BLOCKS) || state.is(GLASS_PANES);
		List<Face> undersides = restingUndersides(faces);
		Outline outline = null;
		if (edges != null) {
			outline = Outline.of(faces);
			if (outline == null) {
				// Nothing looks up, like cross models (flowers, grass): nothing to lie on
				return new Mesh(model, null, null, List.of());
			}
		}
		// Paint every face, then pack them in rows into one texture
		List<Patch> patches = new ArrayList<>();
		for (Face face : faces) {
			if (face.direction() == Direction.DOWN) {
				continue; // kept to find parts resting on others
			}
			Patch patch;
			if (outline == null) {
				patch = paint(face, faces, undersides, full, variant);
			} else if (face.direction() == Direction.UP) {
				patch = face.maxY() < outline.top() - EPSILON ? null : paint(face, faces, undersides, true, variant);
			} else {
				patch = outline.hasEdge(face) ? hang(face, outline, variant) : null;
			}
			if (patch != null) {
				patches.add(patch);
			}
		}
		if (patches.isEmpty()) {
			return new Mesh(model, null, null, List.of());
		}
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
		for (Patch patch : patches) {
			for (int py = 0; py < patch.height(); py++) {
				for (int px = 0; px < patch.width(); px++) {
					image.setPixelRGBA(patch.x + px, patch.y + py, patch.pixels()[py * patch.width() + px]);
				}
			}
			Face face = patch.face();
			float[] uv = new float[8];
			for (int i = 0; i < 4; i++) {
				uv[i * 2] = (face.px()[i] - patch.minX() + patch.x) / width;
				uv[i * 2 + 1] = (face.py()[i] - patch.minY() + patch.y) / height;
			}
			overlayQuads.add(new OverlayQuad(face.xyz(), uv, face.direction(), face.cullFace()));
		}

		ResourceLocation location = UnusualFurniture.id(name + "/" + textureCount++);
		Minecraft.getInstance().getTextureManager().register(location, new DynamicTexture(image));
		return new Mesh(model, location, RenderType.entityCutoutNoCullZOffset(location), List.copyOf(overlayQuads));
	}

	/** The overlay of one face, in the face's texture pixels: only where the block's own texture isn't transparent. */
	private @Nullable Patch paint(Face face, List<Face> faces, List<Face> undersides, boolean full, int variant) {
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
		if (width <= 0 || height <= 0 || width > 1024 || height > 1024) {
			return null;
		}

		// Texture pixel -> point on the face, from three corners
		float du1 = face.px()[1] - face.px()[0], dv1 = face.py()[1] - face.py()[0];
		float du2 = face.px()[3] - face.px()[0], dv2 = face.py()[3] - face.py()[0];
		float det = du1 * dv2 - dv1 * du2;
		if (Math.abs(det) < 1.0E-6F) {
			return null;
		}
		float[] p = face.xyz();
		int[] pixels = new int[width * height];
		boolean any = false;
		for (int ty = 0; ty < height; ty++) {
			for (int tx = 0; tx < width; tx++) {
				int texX = x0 + tx, texY = y0 + ty;
				if (!full && !face.isOpaque(texX, texY)) {
					continue;
				}
				float ru = texX + 0.5F - face.px()[0], rv = texY + 0.5F - face.py()[0];
				float a = (ru * dv2 - rv * du2) / det;
				float b = (du1 * rv - dv1 * ru) / det;
				float x = p[0] + a * (p[3] - p[0]) + b * (p[9] - p[0]);
				float y = p[1] + a * (p[4] - p[1]) + b * (p[10] - p[1]);
				float z = p[2] + a * (p[5] - p[2]) + b * (p[11] - p[2]);
				int color = overlayColor(face, x, y, z, faces, undersides, variant);
				if ((color >>> 24) != 0) {
					pixels[ty * width + tx] = color;
					any = true;
				}
			}
		}
		return any ? new Patch(face, x0, y0, width, height, pixels) : null;
	}

	/**
	 * The band hanging from the top edge of this side face: always the whole band from the top of the side
	 * texture, going below the face when it is shorter, a hair in front of it.
	 */
	private @Nullable Patch hang(Face face, Outline outline, int variant) {
		Direction direction = face.direction();
		float top = outline.top();
		int bits = edges.bits(direction, variant);
		// A block next to it hides the fall only where the top reaches that side of the block
		float plane = face.plane();
		boolean onBlockSide = switch (direction) {
			case NORTH, WEST -> plane < EPSILON;
			default -> plane > 1 - EPSILON;
		};
		if ((bits & Edges.BLOCKED) != 0 && onBlockSide) {
			return null;
		}
		int x0 = Math.round(face.minAlong() * PIXELS), x1 = Math.round(face.maxAlong() * PIXELS);
		int width = x1 - x0;
		if (width <= 0) {
			return null;
		}
		// The whole edge of the top along this side; it ends where it doesn't reach the side of the block
		int start = Math.round(outline.minAlong(direction) * PIXELS), end = Math.round(outline.maxAlong(direction) * PIXELS);
		boolean leftEnd = start > 0 || (bits & Edges.LEFT_END) != 0;
		boolean rightEnd = end < PIXELS || (bits & Edges.RIGHT_END) != 0;
		int piece = sideImage.getWidth() / 3;
		int[] pixels = new int[width * sideBand];
		boolean any = false;
		for (int tx = 0; tx < width; tx++) {
			int p = x0 + tx;
			int fromLeft = p - start, fromRight = end - 1 - p;
			int column;
			if (leftEnd && fromLeft < piece / 2 && (fromLeft <= fromRight || !rightEnd)) {
				column = fromLeft;
			} else if (rightEnd && fromRight < piece / 2) {
				column = 3 * piece - 1 - fromRight;
			} else {
				column = piece + Math.floorMod(p, piece);
			}
			for (int row = 0; row < sideBand; row++) {
				int color = sideImage.getPixelRGBA(column, row);
				if ((color >>> 24) != 0) {
					pixels[row * width + tx] = color;
					any = true;
				}
			}
		}
		if (!any) {
			return null;
		}
		plane += (direction.getStepX() + direction.getStepZ()) * EPSILON;
		float a0 = x0 / (float) PIXELS, a1 = x1 / (float) PIXELS;
		float bottom = top - sideBand / (float) PIXELS;
		float[] xyz = new float[12];
		putOnSide(xyz, 0, direction, plane, a0, top);
		putOnSide(xyz, 1, direction, plane, a0, bottom);
		putOnSide(xyz, 2, direction, plane, a1, bottom);
		putOnSide(xyz, 3, direction, plane, a1, top);
		float[] px = {x0, x0, x1, x1};
		float[] py = {0, sideBand, sideBand, 0};
		return new Patch(Face.create(direction, face.cullFace(), xyz, px, py, null), x0, 0, width, sideBand, pixels);
	}

	/** Puts the point {@code along} the side at height {@code y}, in the side's plane, as corner {@code i}. */
	private static void putOnSide(float[] xyz, int i, Direction direction, float plane, float along, float y) {
		float x, z;
		switch (direction) {
			case NORTH -> { x = 1 - along; z = plane; }
			case SOUTH -> { x = along; z = plane; }
			case WEST -> { x = plane; z = along; }
			default -> { x = plane; z = 1 - along; }
		}
		xyz[i * 3] = x;
		xyz[i * 3 + 1] = y;
		xyz[i * 3 + 2] = z;
	}

	/** The highest top of a model and how far it goes, to find the sides along its edges. */
	private record Outline(float top, float minX, float maxX, float minZ, float maxZ) {

		static @Nullable Outline of(List<Face> faces) {
			float top = -Float.MAX_VALUE;
			for (Face face : faces) {
				if (face.direction() == Direction.UP) {
					top = Math.max(top, face.maxY());
				}
			}
			float minX = Float.MAX_VALUE, maxX = -Float.MAX_VALUE, minZ = Float.MAX_VALUE, maxZ = -Float.MAX_VALUE;
			for (Face face : faces) {
				if (face.direction() != Direction.UP || face.maxY() < top - EPSILON) {
					continue;
				}
				float[] p = face.xyz();
				for (int i = 0; i < 4; i++) {
					minX = Math.min(minX, p[i * 3]);
					maxX = Math.max(maxX, p[i * 3]);
					minZ = Math.min(minZ, p[i * 3 + 2]);
					maxZ = Math.max(maxZ, p[i * 3 + 2]);
				}
			}
			return top == -Float.MAX_VALUE ? null : new Outline(top, minX, maxX, minZ, maxZ);
		}

		/** Where the top starts across a side looking this way, left to right when looking at the side. */
		float minAlong(Direction direction) {
			return switch (direction) {
				case NORTH -> 1 - maxX;
				case SOUTH -> minX;
				case WEST -> minZ;
				default -> 1 - maxZ;
			};
		}

		float maxAlong(Direction direction) {
			return switch (direction) {
				case NORTH -> 1 - minX;
				case SOUTH -> maxX;
				case WEST -> maxZ;
				default -> 1 - minZ;
			};
		}

		/** Whether this side face goes down from the edge of the highest top, on the outside. */
		boolean hasEdge(Face face) {
			if (Math.abs(face.maxY() - top) > EPSILON) {
				return false;
			}
			return switch (face.direction()) {
				case NORTH -> Math.abs(face.plane() - minZ) < EPSILON;
				case SOUTH -> Math.abs(face.plane() - maxZ) < EPSILON;
				case WEST -> Math.abs(face.plane() - minX) < EPSILON;
				case EAST -> Math.abs(face.plane() - maxX) < EPSILON;
				default -> false;
			};
		}
	}

	private int overlayColor(Face face, float x, float y, float z, List<Face> faces, List<Face> undersides, int variant) {
		if (face.direction() == Direction.UP) {
			if (underAnotherPart(x, y, z, undersides)) {
				return 0;
			}
			return topImage.getPixelRGBA(Math.floorMod(Mth.floor(x * PIXELS), PIXELS), Math.floorMod(Mth.floor(z * PIXELS), PIXELS));
		}
		float along = alongSide(face.direction(), x, z);
		// The face's own plane, not the point's: on diagonal faces (cross models like grass) they differ
		float plane = face.plane();
		float top = reach(face.direction(), plane, along, y, faces, true);
		float bottom = reach(face.direction(), plane, along, y, faces, false);
		if (coveredFromAbove(face.direction(), x, top, z, undersides)) {
			return 0;
		}
		int sideHeight = Math.round((top - bottom) * PIXELS);
		int row = Mth.floor((top - y) * PIXELS) + Math.max(0, sideBand - sideHeight);
		if (row < 0 || row >= PIXELS) {
			return 0;
		}
		int column = sideColumns.column(face.direction(), Math.floorMod(Mth.floor(along * PIXELS), PIXELS), variant);
		if (column < 0 || column >= sideImage.getWidth()) {
			return 0;
		}
		return sideImage.getPixelRGBA(column, row);
	}

	/** How far up (or down) the flat side containing this point goes, following the model's faces in that plane. */
	private static float reach(Direction direction, float plane, float along, float y, List<Face> faces, boolean up) {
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
				if (up && other.maxY() > edge + EPSILON) {
					edge = other.maxY();
					moved = true;
				} else if (!up && other.minY() < edge - EPSILON) {
					edge = other.minY();
					moved = true;
				}
			}
		}
		return edge;
	}

	/**
	 * Whether another part of the model rests on the top edge of this side, like a table top on a leg: the underside
	 * of that part covers the spot just inside the face, at the height where the side ends.
	 */
	private static boolean coveredFromAbove(Direction direction, float x, float top, float z, List<Face> faces) {
		float insideX = x - direction.getStepX() * EPSILON * 10;
		float insideZ = z - direction.getStepZ() * EPSILON * 10;
		for (Face other : faces) {
			if (other.direction() != Direction.DOWN || Math.abs(other.minY() - top) > EPSILON || other.maxY() - other.minY() > EPSILON) {
				continue;
			}
			float[] p = other.xyz();
			float minX = Math.min(Math.min(p[0], p[3]), Math.min(p[6], p[9]));
			float maxX = Math.max(Math.max(p[0], p[3]), Math.max(p[6], p[9]));
			float minZ = Math.min(Math.min(p[2], p[5]), Math.min(p[8], p[11]));
			float maxZ = Math.max(Math.max(p[2], p[5]), Math.max(p[8], p[11]));
			if (insideX > minX && insideX < maxX && insideZ > minZ && insideZ < maxZ) {
				return true;
			}
		}
		return false;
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
			float[] p = down.xyz();
			float minX = Math.min(Math.min(p[0], p[3]), Math.min(p[6], p[9]));
			float maxX = Math.max(Math.max(p[0], p[3]), Math.max(p[6], p[9]));
			float minZ = Math.min(Math.min(p[2], p[5]), Math.min(p[8], p[11]));
			float maxZ = Math.max(Math.max(p[2], p[5]), Math.max(p[8], p[11]));
			for (Face side : faces) {
				if (!side.direction().getAxis().isHorizontal() || Math.abs(side.minY() - y) > EPSILON || side.maxY() <= y + EPSILON) {
					continue;
				}
				float[] q = side.xyz();
				float sx = (q[0] + q[3] + q[6] + q[9]) / 4, sz = (q[2] + q[5] + q[8] + q[11]) / 4;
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
			float[] p = other.xyz();
			float minX = Math.min(Math.min(p[0], p[3]), Math.min(p[6], p[9]));
			float maxX = Math.max(Math.max(p[0], p[3]), Math.max(p[6], p[9]));
			float minZ = Math.min(Math.min(p[2], p[5]), Math.min(p[8], p[11]));
			float maxZ = Math.max(Math.max(p[2], p[5]), Math.max(p[8], p[11]));
			if (x > minX && x < maxX && z > minZ && z < maxZ) {
				return true;
			}
		}
		return false;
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
		if (topImage == null) {
			topImage = loadImage(topTexture);
		}
		if (sideImage == null) {
			sideImage = loadImage(sideTexture);
		}
		return topImage != null && sideImage != null;
	}

	private @Nullable NativeImage loadImage(ResourceLocation location) {
		Optional<Resource> resource = Minecraft.getInstance().getResourceManager().getResource(location);
		if (resource.isEmpty()) {
			UnusualFurniture.LOGGER.error("Missing {} texture {}", name, location);
			return null;
		}
		try (InputStream stream = resource.get().open()) {
			NativeImage image = NativeImage.read(stream);
			if (image.getWidth() < PIXELS || image.getHeight() < PIXELS) {
				UnusualFurniture.LOGGER.error("The {} texture {} must be at least 16x16", name, location);
				image.close();
				return null;
			}
			return image;
		} catch (IOException e) {
			UnusualFurniture.LOGGER.error("Couldn't read the {} texture {}", name, location, e);
			return null;
		}
	}

	/* ---------- Data ---------- */

	/**
	 * A face to cover: its corners, where each corner is in texture pixels, and which texture pixels are opaque.
	 * Model faces use their own sprite; hitbox faces use 16 pixels per block and are fully opaque.
	 */
	private record Face(Direction direction, @Nullable Direction cullFace, float[] xyz, float[] px, float[] py,
						@Nullable SpriteContents sprite,
						float plane, float minAlong, float maxAlong, float minY, float maxY) {

		static @Nullable Face ofQuad(BakedQuad quad, @Nullable Direction cullFace) {
			Direction direction = quad.getDirection();
			int[] data = quad.getVertices();
			TextureAtlasSprite sprite = quad.getSprite();
			SpriteContents contents = sprite.contents();
			float uSpan = sprite.getU1() - sprite.getU0();
			float vSpan = sprite.getV1() - sprite.getV0();
			if (uSpan == 0 || vSpan == 0) {
				return null;
			}
			float[] xyz = new float[12];
			float[] px = new float[4];
			float[] py = new float[4];
			for (int i = 0; i < 4; i++) {
				int base = i * STRIDE;
				xyz[i * 3] = Float.intBitsToFloat(data[base]);
				xyz[i * 3 + 1] = Float.intBitsToFloat(data[base + 1]);
				xyz[i * 3 + 2] = Float.intBitsToFloat(data[base + 2]);
				px[i] = (Float.intBitsToFloat(data[base + 4]) - sprite.getU0()) / uSpan * contents.width();
				py[i] = (Float.intBitsToFloat(data[base + 5]) - sprite.getV0()) / vSpan * contents.height();
			}
			return create(direction, cullFace, xyz, px, py, contents);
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
			for (int i = 0; i < 4; i++) {
				float x = xyz[i * 3], y = xyz[i * 3 + 1], z = xyz[i * 3 + 2];
				float along = alongSide(direction, x, z);
				minAlong = Math.min(minAlong, along);
				maxAlong = Math.max(maxAlong, along);
				minY = Math.min(minY, y);
				maxY = Math.max(maxY, y);
				plane += planeOf(direction, x, z) / 4;
			}
			return new Face(direction, cullFace, xyz, px, py, sprite, plane, minAlong, maxAlong, minY, maxY);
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

		Face face() { return face; }
		int minX() { return minX; }
		int minY() { return minY; }
		int width() { return width; }
		int height() { return height; }
		int[] pixels() { return pixels; }
	}

	private record OverlayQuad(float[] xyz, float[] uv, Direction face, @Nullable Direction cullFace) {
	}

	/** The painted overlay of one model variant. Without a render type there is nothing to draw. */
	public record Mesh(BakedModel model, @Nullable ResourceLocation texture, @Nullable RenderType renderType, List<OverlayQuad> quads) {
		void release() {
			if (texture != null) {
				Minecraft.getInstance().getTextureManager().release(texture);
			}
		}
	}

	private record MeshKey(BlockState state, long quadsHash, int variant) {
	}

	private record PosEntry(BlockState state, int variant, Mesh mesh) {
	}
}

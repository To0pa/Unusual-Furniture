package net.to0pa.unusual_furniture.client.renderer;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.unimi.dsi.fastutil.longs.Long2ByteMap;
import net.to0pa.unusual_furniture.UnusualFurniture;
import net.to0pa.unusual_furniture.common.cloth.Cloth;
import net.to0pa.unusual_furniture.common.network.ClothSyncPayload;
import net.to0pa.unusual_furniture.common.reg.UFBlockTags;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Draws cloths, painted on the blocks' own models like frost ({@link OverlayRenderer}), but lying on them: the cloth
 * only covers the highest top of the block (every top nothing rests on, for blocks in
 * {@link UFBlockTags#CLOTH_COVERS_ALL_TOPS} like stairs), and its edges always hang the same 6 pixel band from those
 * tops, going past the bottom of the block's side when the side is shorter.
 * <p>
 * The cloth falls down the sides of the block except where the block next to it fills the spot right under the edge,
 * pixel by pixel, so it still falls beside a thinner block (a rail against a post). The side texture holds three
 * 16 pixel pieces: the left end, the middle and the right end. The ends go wherever the fall stops, and the middle
 * goes on where the fall goes on along the next block's cloth. All this is the {@link OverlayRenderer.Surroundings}
 * of the painted mesh.
 */
public final class ClothRenderer {

	/** Rows of the side texture the cloth hangs down, whatever the height of the block's side. */
	private static final int SIDE_BAND = 6;
	private static final int PIXELS = 16;
	private static final float EPSILON = 1.0E-4F;
	private static final Direction[] SIDES = {Direction.SOUTH, Direction.WEST, Direction.NORTH, Direction.EAST};
	private static final Map<DyeColor, OverlayRenderer> OVERLAYS = new EnumMap<>(DyeColor.class);

	static {
		for (DyeColor color : DyeColor.values()) {
			OVERLAYS.put(color, new OverlayRenderer("cloth/" + color.getName(),
					UnusualFurniture.id("textures/block/" + color.getName() + "_cloth_top.png"),
					UnusualFurniture.id("textures/block/" + color.getName() + "_cloth_side.png"),
					SIDE_BAND,
					state -> state.is(UFBlockTags.CLOTH_COVERS_ALL_TOPS)));
		}
	}

	private ClothRenderer() {
	}

	public static void handleSync(ClothSyncPayload payload) {
		ClientLevel level = Minecraft.getInstance().level;
		if (level == null) {
			return;
		}
		Cloth.applySync(level, payload);
		for (OverlayRenderer overlay : OVERLAYS.values()) {
			if (payload.reset()) {
				overlay.forgetAll(level);
			} else {
				overlay.forgetOtherLevel(level);
			}
			for (long pos : payload.removed()) {
				overlay.forget(pos);
			}
			// A cloth of another colour may have replaced one here
			for (long pos : payload.added()) {
				overlay.forget(pos);
			}
		}
	}

	public static void clearPositions() {
		for (OverlayRenderer overlay : OVERLAYS.values()) {
			overlay.clearPositions();
		}
	}

	public static void clearCache() {
		for (OverlayRenderer overlay : OVERLAYS.values()) {
			overlay.clearCache();
		}
	}

	/** @param poseStack the level's pose stack, empty when the camera rotation is in the model view matrix */
	public static void render(Camera camera, PoseStack poseStack) {
		Minecraft minecraft = Minecraft.getInstance();
		ClientLevel level = minecraft.level;
		if (level == null) {
			return;
		}
		Long2ByteMap cloths = Cloth.clientCloths(level);
		if (cloths.isEmpty()) {
			return;
		}

		Vec3 cam = camera.getPosition();
		double maxDistance = minecraft.options.getEffectiveRenderDistance() * 16.0;
		double maxDistanceSqr = maxDistance * maxDistance;
		Map<OverlayRenderer.Mesh, List<Visible>> visible = new IdentityHashMap<>();
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		BlockPos.MutableBlockPos scratch = new BlockPos.MutableBlockPos();
		for (Long2ByteMap.Entry entry : cloths.long2ByteEntrySet()) {
			long packed = entry.getLongKey();
			cursor.set(packed);
			if (SubLevels.toWorld(cursor, Vec3.atCenterOf(cursor)).distanceToSqr(cam) > maxDistanceSqr) {
				continue;
			}
			BlockState state = level.getBlockState(cursor);
			if (!Cloth.canCover(state)) {
				continue;
			}
			OverlayRenderer overlay = OVERLAYS.get(DyeColor.byId(entry.getByteValue()));
			if (overlay == null) {
				continue;
			}
			BlockPos pos = cursor.immutable();
			OverlayRenderer.Mesh mesh = overlay.meshAt(level, pos, packed, state, surroundings(level, pos, cloths, scratch));
			if (mesh.renderType() != null) {
				visible.computeIfAbsent(mesh, key -> new ArrayList<>()).add(new Visible(overlay, pos, state));
			}
		}
		if (visible.isEmpty()) {
			return;
		}

		MultiBufferSource.BufferSource buffers = minecraft.renderBuffers().bufferSource();
		// One texture at a time: the buffer source draws a batch as soon as another render type is asked for
		RenderSystem.polygonOffset(-1.0F, -10.0F);
		RenderSystem.enablePolygonOffset();
		try {
			visible.forEach((mesh, list) -> {
				RenderType renderType = mesh.renderType();
				if (renderType == null) {
					return;
				}
				VertexConsumer consumer = buffers.getBuffer(renderType);
				for (Visible entry : list) {
					entry.overlay().draw(consumer, poseStack, level, entry.pos(), entry.state(), mesh, cam);
				}
				buffers.endBatch(renderType);
			});
		} finally {
			RenderSystem.polygonOffset(0.0F, 0.0F);
			RenderSystem.disablePolygonOffset();
		}
	}

	/** Where the blocks around fill the spots against each side, and where the fall along each side stops. */
	private static OverlayRenderer.Surroundings surroundings(ClientLevel level, BlockPos pos, Long2ByteMap cloths, BlockPos.MutableBlockPos scratch) {
		short[] occupied = new short[SIDES.length * PIXELS];
		for (Direction side : SIDES) {
			fillOccupied(level, pos, side, occupied, scratch);
		}
		float top = topOf(level, pos);
		int ends = 0;
		for (Direction side : SIDES) {
			int bits = 0;
			// Left and right when looking at this side from outside the block
			scratch.setWithOffset(pos, side.getClockWise());
			if (!fallGoesOn(level, scratch, top, side, PIXELS - 1, cloths)) {
				bits |= OverlayRenderer.Surroundings.LEFT_END;
			}
			scratch.setWithOffset(pos, side.getCounterClockWise());
			if (!fallGoesOn(level, scratch, top, side, 0, cloths)) {
				bits |= OverlayRenderer.Surroundings.RIGHT_END;
			}
			ends |= bits << (side.get2DDataValue() * 2);
		}
		return new OverlayRenderer.Surroundings(occupied, ends);
	}

	/** Marks the pixels of this side of the block where the block next to it fills the spot right against it. */
	private static void fillOccupied(ClientLevel level, BlockPos pos, Direction side, short[] occupied, BlockPos.MutableBlockPos scratch) {
		scratch.setWithOffset(pos, side);
		VoxelShape shape = level.getBlockState(scratch).getShape(level, scratch);
		if (shape.isEmpty()) {
			return;
		}
		float reach = 1.0F / (PIXELS * 2);
		for (AABB box : shape.toAabbs()) {
			if (!touchesSide(box, side.getOpposite(), reach)) {
				continue;
			}
			float from = sideFrom(box, side);
			float to = sideTo(box, side);
			int rows = 0;
			for (int row = 0; row < PIXELS; row++) {
				float y = (row + 0.5F) / PIXELS;
				if (y > box.minY && y < box.maxY) {
					rows |= 1 << row;
				}
			}
			if (rows == 0) {
				continue;
			}
			for (int pixel = 0; pixel < PIXELS; pixel++) {
				float along = (pixel + 0.5F) / PIXELS;
				if (along > from && along < to) {
					occupied[side.get2DDataValue() * PIXELS + pixel] |= (short) rows;
				}
			}
		}
	}

	/**
	 * Whether the fall goes on along the block next to it: it has a cloth at the same height, falling on this side at
	 * the {@code pixel} touching this block.
	 */
	private static boolean fallGoesOn(ClientLevel level, BlockPos next, float top, Direction side, int pixel, Long2ByteMap cloths) {
		if (!cloths.containsKey(next.asLong()) || !Cloth.canCover(level.getBlockState(next)) || !sameHeight(topOf(level, next), top)
				|| !topReaches(level, next, side, pixel, top)) {
			return false;
		}
		int row = Math.min(PIXELS - 1, Math.max(0, (int) Math.ceil(top * PIXELS - EPSILON) - 1));
		return !isPixelOccupied(level, next.relative(side), side, pixel, row);
	}

	private static boolean isPixelOccupied(ClientLevel level, BlockPos neighbor, Direction side, int pixel, int row) {
		VoxelShape shape = level.getBlockState(neighbor).getShape(level, neighbor);
		if (shape.isEmpty()) {
			return false;
		}
		float reach = 1.0F / (PIXELS * 2);
		float y = (row + 0.5F) / PIXELS;
		float along = (pixel + 0.5F) / PIXELS;
		for (AABB box : shape.toAabbs()) {
			if (y > box.minY && y < box.maxY && touchesSide(box, side.getOpposite(), reach) && along > sideFrom(box, side) && along < sideTo(box, side)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Whether the top of the block here reaches this side of the block at that pixel: a thinner block set back from
	 * the side (a rail beside a post) has its own fall further in, so the fall beside it doesn't go on into it.
	 */
	private static boolean topReaches(ClientLevel level, BlockPos pos, Direction side, int pixel, float top) {
		float reach = 1.0F / (PIXELS * 2);
		float along = (pixel + 0.5F) / PIXELS;
		for (AABB box : level.getBlockState(pos).getShape(level, pos).toAabbs()) {
			if (Math.abs((float) box.maxY - top) > EPSILON) {
				continue;
			}
			if (touchesSide(box, side, reach) && along > sideFrom(box, side) && along < sideTo(box, side)) {
				return true;
			}
		}
		return false;
	}

	private static boolean touchesSide(AABB box, Direction side, float reach) {
		return switch (side) {
			case NORTH -> box.minZ < reach;
			case SOUTH -> box.maxZ > 1 - reach;
			case WEST -> box.minX < reach;
			default -> box.maxX > 1 - reach;
		};
	}

	private static float sideFrom(AABB box, Direction side) {
		return switch (side) {
			case NORTH -> 1 - (float) box.maxX;
			case SOUTH -> (float) box.minX;
			case WEST -> (float) box.minZ;
			default -> 1 - (float) box.maxZ;
		};
	}

	private static float sideTo(AABB box, Direction side) {
		return switch (side) {
			case NORTH -> 1 - (float) box.minX;
			case SOUTH -> (float) box.maxX;
			case WEST -> (float) box.maxZ;
			default -> 1 - (float) box.minZ;
		};
	}

	/** The height of the top of the block here, or NaN without a shape. */
	private static float topOf(ClientLevel level, BlockPos pos) {
		VoxelShape shape = level.getBlockState(pos).getShape(level, pos);
		return shape.isEmpty() ? Float.NaN : (float) shape.max(Direction.Axis.Y);
	}

	private static boolean sameHeight(float first, float second) {
		return !Float.isNaN(first) && !Float.isNaN(second) && Math.abs(first - second) < EPSILON;
	}

	private record Visible(OverlayRenderer overlay, BlockPos pos, BlockState state) {
	}
}

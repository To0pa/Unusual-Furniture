package net.toopa.unusual_furniture.client.renderer;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.unimi.dsi.fastutil.longs.Long2ByteMap;
import net.toopa.unusual_furniture.common.UnusualFurniture;
import net.toopa.unusual_furniture.common.network.TableclothSyncPayload;
import net.toopa.unusual_furniture.common.tablecloth.Tablecloth;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Draws tablecloths, painted on the blocks' own models like frost ({@link OverlayRenderer}), with two differences:
 * the cloth only covers the highest top of the block, and its edges always hang the same 6 pixel band from that top,
 * going past the bottom of the block's side when the side is shorter.
 * <p>
 * Where the top reaches a side of the block, the cloth only falls down it if no block goes on there at the same
 * height, with a cloth or without; where the top stops short of the block's side, it always falls. The side
 * texture holds three 16 pixel pieces: the left end, the middle and the right end. The left half of a side takes the
 * left end where the fall stops there and the middle where it goes on along the next block's cloth, and the same on
 * the right. These choices are the {@code variant} of the painted mesh.
 */
public final class TableclothRenderer {

	/** Rows of the side texture the cloth hangs down, whatever the height of the block's side. */
	private static final int SIDE_BAND = 6;
	private static final float EPSILON = 1.0E-4F;
	private static final Direction[] SIDES = {Direction.SOUTH, Direction.WEST, Direction.NORTH, Direction.EAST};
	private static final Map<DyeColor, OverlayRenderer> OVERLAYS = new EnumMap<>(DyeColor.class);

	static {
		for (DyeColor color : DyeColor.values()) {
			OVERLAYS.put(color, new OverlayRenderer("tablecloth/" + color.getName(),
					UnusualFurniture.id("textures/block/" + color.getName() + "_tablecloth_top.png"),
					UnusualFurniture.id("textures/block/" + color.getName() + "_tablecloth_side.png"),
					SIDE_BAND,
					(direction, variant) -> variant >> (direction.get2DDataValue() * 3)));
		}
	}

	private TableclothRenderer() {
	}

	public static void handleSync(TableclothSyncPayload payload) {
		ClientLevel level = Minecraft.getInstance().level;
		if (level == null) {
			return;
		}
		Tablecloth.applySync(level, payload);
		for (OverlayRenderer overlay : OVERLAYS.values()) {
			overlay.reset(level, payload.reset());
			for (long pos : payload.removed()) {
				overlay.forget(pos);
			}
			// A cloth of another colour may have replaced one here
			for (long pos : payload.added()) {
				overlay.forget(pos);
			}
		}
	}

	public static void render(Camera camera) {
		Minecraft minecraft = Minecraft.getInstance();
		ClientLevel level = minecraft.level;
		if (level == null) {
			return;
		}
		Long2ByteMap cloths = Tablecloth.clientCloths(level);
		if (cloths.isEmpty()) {
			return;
		}

		Vec3 cam = camera.getPosition();
		double maxDistance = minecraft.options.getEffectiveRenderDistance() * 16.0;
		double maxDistanceSqr = maxDistance * maxDistance;
		Map<OverlayRenderer.Mesh, List<Visible>> visible = new IdentityHashMap<>();
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		for (Long2ByteMap.Entry entry : cloths.long2ByteEntrySet()) {
			long packed = entry.getLongKey();
			cursor.set(packed);
			if (cursor.distToCenterSqr(cam) > maxDistanceSqr) {
				continue;
			}
			BlockState state = level.getBlockState(cursor);
			if (!Tablecloth.canCover(state)) {
				continue;
			}
			BlockPos pos = cursor.immutable();
			OverlayRenderer overlay = OVERLAYS.get(DyeColor.byId(entry.getByteValue()));
			OverlayRenderer.Mesh mesh = overlay.meshAt(level, pos, packed, state, variant(level, pos, cloths));
			if (mesh.renderType() != null) {
				visible.computeIfAbsent(mesh, m -> new ArrayList<>()).add(new Visible(overlay, pos, state));
			}
		}
		if (visible.isEmpty()) {
			return;
		}

		MultiBufferSource.BufferSource buffers = minecraft.renderBuffers().bufferSource();
		PoseStack poseStack = new PoseStack();
		// One texture at a time: the buffer source draws a batch as soon as another render type is asked for
		visible.forEach((mesh, list) -> {
			RenderType renderType = mesh.renderType();
			VertexConsumer consumer = buffers.getBuffer(renderType);
			for (Visible v : list) {
				v.overlay().draw(consumer, poseStack, level, v.pos(), v.state(), mesh, cam);
			}
			buffers.endBatch(renderType);
		});
	}

	/** For each side, three bits of {@link OverlayRenderer.Edges}: what is next to it and where its fall stops. */
	private static int variant(ClientLevel level, BlockPos pos, Long2ByteMap cloths) {
		float top = topOf(level, pos);
		int variant = 0;
		for (Direction side : SIDES) {
			int bits = 0;
			if (!falls(level, pos, top, side)) {
				bits |= OverlayRenderer.Edges.BLOCKED;
			}
			// Left and right when looking at this side from outside the block
			if (!fallGoesOn(level, pos.relative(side.getClockWise()), top, side, cloths)) {
				bits |= OverlayRenderer.Edges.LEFT_END;
			}
			if (!fallGoesOn(level, pos.relative(side.getCounterClockWise()), top, side, cloths)) {
				bits |= OverlayRenderer.Edges.RIGHT_END;
			}
			variant |= bits << (side.get2DDataValue() * 3);
		}
		return variant;
	}

	/** Whether the fall goes on along the block next to it: it has a cloth at the same height, falling on this side. */
	private static boolean fallGoesOn(ClientLevel level, BlockPos next, float top, Direction side, Long2ByteMap cloths) {
		return cloths.containsKey(next.asLong()) && Tablecloth.canCover(level.getBlockState(next))
				&& sameHeight(topOf(level, next), top) && falls(level, next, top, side);
	}

	/** Whether the cloth here falls down this side: no block goes on there at the same height. */
	private static boolean falls(ClientLevel level, BlockPos pos, float top, Direction side) {
		BlockPos next = pos.relative(side);
		return !Tablecloth.canCover(level.getBlockState(next)) || !sameHeight(topOf(level, next), top);
	}

	/** The height of the top of the block here, or NaN without a shape. */
	private static float topOf(ClientLevel level, BlockPos pos) {
		VoxelShape shape = level.getBlockState(pos).getShape(level, pos);
		return shape.isEmpty() ? Float.NaN : (float) shape.max(Direction.Axis.Y);
	}

	private static boolean sameHeight(float a, float b) {
		return !Float.isNaN(a) && !Float.isNaN(b) && Math.abs(a - b) < EPSILON;
	}

	private record Visible(OverlayRenderer overlay, BlockPos pos, BlockState state) {
	}
}

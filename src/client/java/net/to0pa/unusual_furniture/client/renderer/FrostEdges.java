package net.to0pa.unusual_furniture.client.renderer;

import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.to0pa.unusual_furniture.UnusualFurniture;
import net.to0pa.unusual_furniture.common.frost.Frost;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Frost spilling a few pixels over the edge of a frosted block's top onto the top of the block next to it, when that
 * block isn't frosted, touches it and is as high. {@code frost_edge} holds 4 pieces, each lying along its north edge;
 * every edge picks one of them at random (the same one each time) and turns it to face the frosted block.
 */
final class FrostEdges {

	private static final RenderType RENDER_TYPE = RenderType.entityCutoutNoCull(UnusualFurniture.id("textures/block/frost_edge.png"));
	private static final int PIECES = 4;
	/** How deep the pieces reach into the next block. */
	private static final double REACH = 3.0 / 16.0;
	private static final double EPSILON = 1.0E-4;
	/** Above the top, matching {@link OverlayRenderer}'s frost lift so it doesn't flicker with the block top. */
	private static final float LIFT = 0.0035F;
	/** Corners going around so the quad faces up. */
	private static final float[][] CORNERS = {{0, 0}, {0, 1}, {1, 1}, {1, 0}};

	private FrostEdges() {
	}

	static RenderType renderType() {
		return RENDER_TYPE;
	}

	/** Draws the frost spilling from the frosted block at {@code pos} onto its unfrosted neighbours. */
	static void draw(VertexConsumer consumer, PoseStack poseStack, ClientLevel level, BlockPos pos, BlockState state, Vec3 cam) {
		VoxelShape shape = state.getShape(level, pos);
		if (shape.isEmpty() || !solid(level, pos, state)) {
			return;
		}
		Vec3 eye = SubLevels.toBlockSpace(pos, cam);
		List<AABB> boxes = shape.toAabbs();
		double shapeMaxY = shape.max(Direction.Axis.Y);
		BlockPos.MutableBlockPos next = new BlockPos.MutableBlockPos();
		BlockPos.MutableBlockPos lightScratch = new BlockPos.MutableBlockPos();
		for (Direction direction : Direction.Plane.HORIZONTAL) {
			double top = edgeTop(boxes, shapeMaxY, direction, 0);
			if (Double.isNaN(top) || eye.y < pos.getY() + top) {
				continue;
			}
			next.setWithOffset(pos, direction);
			if (Frost.isFrosted(level, next)) {
				continue;
			}
			BlockState nextState = level.getBlockState(next);
			if (!Frost.canFrost(nextState) || !solid(level, next, nextState)) {
				continue;
			}
			VoxelShape nextShape = nextState.getShape(level, next);
			if (nextShape.isEmpty()) {
				continue;
			}
			double nextTop = edgeTop(nextShape.toAabbs(), nextShape.max(Direction.Axis.Y), direction.getOpposite(), REACH);
			if (Double.isNaN(nextTop) || Math.abs(nextTop - top) > EPSILON) {
				continue;
			}
			int piece = Math.floorMod(Mth.murmurHash3Mixer((int) (Mth.getSeed(pos) ^ direction.get2DDataValue())), PIECES);
			quad(consumer, poseStack, level, next, (float) top + LIFT, direction.getOpposite(), piece, cam, lightScratch);
		}
	}

	/**
	 * Only blocks you can stand on take part. Plants (grass, flowers) have an outline but nothing to stand on, and
	 * their outline is moved around with the plant: frost spilled from it or onto it floats in the air.
	 */
	private static boolean solid(ClientLevel level, BlockPos pos, BlockState state) {
		return !state.getCollisionShape(level, pos).isEmpty();
	}

	/**
	 * The height of the shape's top along its edge on this side, when the highest part there runs along the whole
	 * edge and at least {@code depth} into the block; NaN otherwise.
	 */
	private static double edgeTop(List<AABB> boxes, double shapeMaxY, Direction side, double depth) {
		double best = Double.NaN;
		boolean covers = false;
		for (AABB box : boxes) {
			boolean onEdge = side.getAxisDirection() == Direction.AxisDirection.POSITIVE ? box.max(side.getAxis()) >= 1 - EPSILON : box.min(side.getAxis()) <= EPSILON;
			if (!onEdge) {
				continue;
			}
			Direction.Axis across = side.getClockWise().getAxis();
			boolean full = box.min(across) <= EPSILON && box.max(across) >= 1 - EPSILON
					&& box.max(side.getAxis()) - box.min(side.getAxis()) >= depth - EPSILON;
			if (Double.isNaN(best) || box.maxY > best + EPSILON) {
				best = box.maxY;
				covers = full;
			} else if (Math.abs(box.maxY - best) <= EPSILON) {
				covers |= full;
			}
		}
		if (Double.isNaN(best) || !covers || shapeMaxY > best + EPSILON) {
			return Double.NaN;
		}
		return best;
	}

	/** A piece over the whole top of the block at {@code pos}, its frost against the {@code toward} edge. */
	private static void quad(VertexConsumer consumer, PoseStack poseStack, ClientLevel level, BlockPos pos, float y, Direction toward, int piece, Vec3 cam, BlockPos.MutableBlockPos lightScratch) {
		poseStack.pushPose();
		SubLevels.moveTo(poseStack, pos, Vec3.atLowerCornerOf(pos), cam);
		PoseStack.Pose pose = poseStack.last();
		int light = OverlayRenderer.lightFacing(level, pos, Direction.UP, lightScratch);
		for (float[] corner : CORNERS) {
			float x = corner[0], z = corner[1];
			// Turn the corner into the piece's own frame, where the frost lies along the north edge (v = 0)
			float u, v;
			switch (toward) {
				case SOUTH -> {
					u = 1 - x;
					v = 1 - z;
				}
				case EAST -> {
					u = z;
					v = 1 - x;
				}
				case WEST -> {
					u = 1 - z;
					v = x;
				}
				default -> {
					u = x;
					v = z;
				}
			}
			u = (piece + u) / PIECES;
			//? if >=1.21 {
			consumer.addVertex(pose, x, y, z)
					.setColor(-1)
					.setUv(u, v)
					.setOverlay(OverlayTexture.NO_OVERLAY)
					.setLight(light)
					.setNormal(pose, 0, 1, 0);
			//?} else {
			/*consumer.vertex(pose.pose(), x, y, z)
					.color(255, 255, 255, 255)
					.uv(u, v)
					.overlayCoords(OverlayTexture.NO_OVERLAY)
					.uv2(light)
					.normal(pose.normal(), 0, 1, 0)
					.endVertex();
			*///?}
		}
		poseStack.popPose();
	}
}

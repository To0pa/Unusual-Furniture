package net.toopa.unusual_furniture.client.renderer;

import java.util.ArrayList;
import java.util.EnumMap;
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
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Draws tablecloths on the blocks that have one.
 * <p>
 * The cloth lies on the block's top and joins the cloths of the blocks next to it at the same height, whatever their
 * colour, into one sheet. It falls down the sides where no block goes on at the same height, even one without a
 * cloth.
 * The side texture holds three 16 pixel pieces: the left end, the middle and the right end. Each side is
 * drawn in two halves, the outer half taking an end piece where the fall stops and the middle piece where it goes
 * on along the next block.
 */
public final class TableclothRenderer {

	/** Keeps the falling sides just off the block's own sides, so they don't flicker. */
	private static final float OVERHANG = 1.0E-3F;
	/** Lifts the cloth off the block's top. */
	private static final float LIFT = 1.0E-3F;
	private static final float EPSILON = 1.0E-4F;
	private static final Direction[] SIDES = {Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST};
	private static final Map<DyeColor, Textures> TEXTURES = new EnumMap<>(DyeColor.class);

	static {
		for (DyeColor color : DyeColor.values()) {
			ResourceLocation top = UnusualFurniture.id("textures/block/" + color.getName() + "_tablecloth_top.png");
			ResourceLocation side = UnusualFurniture.id("textures/block/" + color.getName() + "_tablecloth_side.png");
			TEXTURES.put(color, new Textures(RenderType.entityCutoutNoCullZOffset(top), RenderType.entityCutoutNoCull(side)));
		}
	}

	private TableclothRenderer() {
	}

	public static void handleSync(TableclothSyncPayload payload) {
		ClientLevel level = Minecraft.getInstance().level;
		if (level != null) {
			Tablecloth.applySync(level, payload);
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
		Map<DyeColor, List<Cloth>> visible = new EnumMap<>(DyeColor.class);
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		for (Long2ByteMap.Entry entry : cloths.long2ByteEntrySet()) {
			cursor.set(entry.getLongKey());
			if (cursor.distToCenterSqr(cam) > maxDistanceSqr) {
				continue;
			}
			float top = topOf(level, cursor, cloths);
			if (Float.isNaN(top)) {
				continue;
			}
			BlockPos pos = cursor.immutable();
			Map<Direction, Boolean> joined = new EnumMap<>(Direction.class);
			for (Direction side : SIDES) {
				joined.put(side, joins(level, pos, top, side, cloths));
			}
			visible.computeIfAbsent(DyeColor.byId(entry.getByteValue()), c -> new ArrayList<>()).add(new Cloth(pos, top, joined));
		}
		if (visible.isEmpty()) {
			return;
		}

		MultiBufferSource.BufferSource buffers = minecraft.renderBuffers().bufferSource();
		PoseStack poseStack = new PoseStack();
		visible.forEach((color, list) -> {
			Textures textures = TEXTURES.get(color);
			VertexConsumer consumer = buffers.getBuffer(textures.top());
			for (Cloth cloth : list) {
				drawTop(consumer, poseStack, level, cloth, cam);
			}
			buffers.endBatch(textures.top());
			consumer = buffers.getBuffer(textures.side());
			for (Cloth cloth : list) {
				drawSides(consumer, poseStack, level, cloth, cam);
			}
			buffers.endBatch(textures.side());
		});
	}

	/** The height of the top of the block here, or NaN if the block here can't hold a cloth (any more). */
	private static float topOf(ClientLevel level, BlockPos pos, Long2ByteMap cloths) {
		if (!cloths.containsKey(pos.asLong())) {
			return Float.NaN;
		}
		BlockState state = level.getBlockState(pos);
		if (!Tablecloth.canCover(state)) {
			return Float.NaN;
		}
		VoxelShape shape = state.getShape(level, pos);
		return shape.isEmpty() ? Float.NaN : (float) shape.max(Direction.Axis.Y);
	}

	/** Whether the cloth here goes on over the block next to it: that block has a cloth at the same height. */
	private static boolean joins(ClientLevel level, BlockPos pos, float top, Direction side, Long2ByteMap cloths) {
		float other = topOf(level, pos.relative(side), cloths);
		return !Float.isNaN(other) && Math.abs(other - top) < EPSILON;
	}

	/**
	 * Whether the cloth here falls down this side: only on the block's edge, where no block goes on at the same
	 * height, with a cloth or without.
	 */
	private static boolean falls(ClientLevel level, BlockPos pos, float top, Direction side) {
		BlockPos next = pos.relative(side);
		BlockState state = level.getBlockState(next);
		if (!Tablecloth.canCover(state)) {
			return true;
		}
		VoxelShape shape = state.getShape(level, next);
		return shape.isEmpty() || Math.abs((float) shape.max(Direction.Axis.Y) - top) >= EPSILON;
	}

	private static void drawTop(VertexConsumer consumer, PoseStack poseStack, ClientLevel level, Cloth cloth, Vec3 cam) {
		BlockPos pos = cloth.pos();
		float x0 = cloth.joins(Direction.WEST) ? 0 : -OVERHANG;
		float x1 = cloth.joins(Direction.EAST) ? 1 : 1 + OVERHANG;
		float z0 = cloth.joins(Direction.NORTH) ? 0 : -OVERHANG;
		float z1 = cloth.joins(Direction.SOUTH) ? 1 : 1 + OVERHANG;
		float y = cloth.top() + LIFT;
		int light = light(level, pos);
		poseStack.pushPose();
		poseStack.translate(pos.getX() - cam.x, pos.getY() - cam.y, pos.getZ() - cam.z);
		PoseStack.Pose pose = poseStack.last();
		// The texture repeats every block, so joined cloths line up
		vertex(consumer, pose, x0, y, z0, x0, z0, light, Direction.UP);
		vertex(consumer, pose, x0, y, z1, x0, z1, light, Direction.UP);
		vertex(consumer, pose, x1, y, z1, x1, z1, light, Direction.UP);
		vertex(consumer, pose, x1, y, z0, x1, z0, light, Direction.UP);
		poseStack.popPose();
	}

	private static void drawSides(VertexConsumer consumer, PoseStack poseStack, ClientLevel level, Cloth cloth, Vec3 cam) {
		BlockPos pos = cloth.pos();
		int light = light(level, pos);
		poseStack.pushPose();
		poseStack.translate(pos.getX() - cam.x, pos.getY() - cam.y, pos.getZ() - cam.z);
		PoseStack.Pose pose = poseStack.last();
		float yTop = cloth.top() + LIFT;
		float yBottom = yTop - 1;
		for (Direction side : SIDES) {
			if (!falls(level, pos, cloth.top(), side)) {
				continue;
			}
			// Left and right when looking at this side from outside the block
			Direction left = side.getClockWise();
			Direction right = side.getCounterClockWise();
			boolean leftJoined = cloth.joins(left);
			boolean rightJoined = cloth.joins(right);
			// The fall goes on along the next block if that cloth also falls on this side
			boolean leftEnd = !leftJoined || !falls(level, pos.relative(left), cloth.top(), side);
			boolean rightEnd = !rightJoined || !falls(level, pos.relative(right), cloth.top(), side);
			float start = leftJoined ? 0 : -OVERHANG;
			float end = rightJoined ? 1 : 1 + OVERHANG;
			// Pixel columns of the side texture: 0-15 left end, 16-31 middle, 32-47 right end
			drawFall(consumer, pose, side, start, 0.5F, leftEnd ? 0 : 16, yTop, yBottom, light);
			drawFall(consumer, pose, side, 0.5F, end, rightEnd ? 40 : 24, yTop, yBottom, light);
		}
		poseStack.popPose();
	}

	/** Half of a side's fall, from {@code a0} to {@code a1} across the side, with 8 columns of the side texture. */
	private static void drawFall(VertexConsumer consumer, PoseStack.Pose pose, Direction side, float a0, float a1, int column,
								 float yTop, float yBottom, int light) {
		float u0 = column / 48.0F;
		float u1 = (column + 8) / 48.0F;
		float[] p0 = onSide(side, a0);
		float[] p1 = onSide(side, a1);
		vertex(consumer, pose, p0[0], yTop, p0[1], u0, 0, light, side);
		vertex(consumer, pose, p0[0], yBottom, p0[1], u0, 1, light, side);
		vertex(consumer, pose, p1[0], yBottom, p1[1], u1, 1, light, side);
		vertex(consumer, pose, p1[0], yTop, p1[1], u1, 0, light, side);
	}

	/** x and z of the point {@code along} the side (0 at its left, 1 at its right), just past the block's edge. */
	private static float[] onSide(Direction side, float along) {
		return switch (side) {
			case NORTH -> new float[]{1 - along, -OVERHANG};
			case SOUTH -> new float[]{along, 1 + OVERHANG};
			case WEST -> new float[]{-OVERHANG, along};
			default -> new float[]{1 + OVERHANG, 1 - along};
		};
	}

	private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, float x, float y, float z, float u, float v, int light, Direction normal) {
		consumer.addVertex(pose, x, y, z)
				.setColor(-1)
				.setUv(u, v)
				.setOverlay(OverlayTexture.NO_OVERLAY)
				.setLight(light)
				.setNormal(pose, normal.getStepX(), normal.getStepY(), normal.getStepZ());
	}

	/** The brightest of the block's own light and the light above it, so the cloth isn't dark inside its block. */
	private static int light(ClientLevel level, BlockPos pos) {
		int own = LevelRenderer.getLightColor(level, pos);
		int above = LevelRenderer.getLightColor(level, pos.above());
		return LightTexture.pack(
				Math.max(LightTexture.block(own), LightTexture.block(above)),
				Math.max(LightTexture.sky(own), LightTexture.sky(above)));
	}

	private record Textures(RenderType top, RenderType side) {
	}

	private record Cloth(BlockPos pos, float top, Map<Direction, Boolean> joined) {
		boolean joins(Direction side) {
			return joined.get(side);
		}
	}
}

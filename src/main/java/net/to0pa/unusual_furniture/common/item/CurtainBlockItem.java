package net.to0pa.unusual_furniture.common.item;

import java.util.ArrayList;
import java.util.List;

import net.to0pa.unusual_furniture.common.block.CurtainBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

/** Two-click curtain: the crosshair sets the width and height (max {@link #MAX_SIZE}). One item per block. */
public class CurtainBlockItem extends TwoStepPlacementBlockItem {

	public static final int MAX_SIZE = 32;
	private static final double MAX_DISTANCE = 48.0;
	private static final int MAX_OFFSET = MAX_SIZE - 1;
	private static final int SILENT_UPDATE = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

	public CurtainBlockItem(Block block, Properties properties) {
		super(block, properties);
	}

	private static BlockPos cell(BlockPos origin, Direction right, int dx, int dy) {
		return origin.relative(right, dx).above(dy);
	}

	private boolean isPlacingBlock(BlockState state, Direction facing) {
		return isPlacingBlock(state) && state.getValue(CurtainBlock.FACING) == facing;
	}

	@Override
	protected List<BlockPos> getPlacingParts(Level level, BlockPos origin) {
		BlockState originState = level.getBlockState(origin);
		if (!isPlacingBlock(originState)) return List.of();
		Direction facing = originState.getValue(CurtainBlock.FACING);
		Direction right = facing.getClockWise();

		// Always a rectangle containing the origin
		int minX = 0, maxX = 0, minY = 0, maxY = 0;
		while (minX > -MAX_OFFSET && isPlacingBlock(level.getBlockState(cell(origin, right, minX - 1, 0)), facing)) minX--;
		while (maxX < MAX_OFFSET && isPlacingBlock(level.getBlockState(cell(origin, right, maxX + 1, 0)), facing)) maxX++;
		while (minY > -MAX_OFFSET && isPlacingBlock(level.getBlockState(cell(origin, right, 0, minY - 1)), facing)) minY--;
		while (maxY < MAX_OFFSET && isPlacingBlock(level.getBlockState(cell(origin, right, 0, maxY + 1)), facing)) maxY++;

		List<BlockPos> parts = new ArrayList<>();
		parts.add(origin);
		for (int dx = minX; dx <= maxX; dx++) {
			for (int dy = minY; dy <= maxY; dy++) {
				if (dx == 0 && dy == 0) continue;
				BlockPos pos = cell(origin, right, dx, dy);
				if (level.isLoaded(pos) && isPlacingBlock(level.getBlockState(pos), facing)) {
					parts.add(pos);
				}
			}
		}
		return parts;
	}

	@Override
	protected int getPlacingCost(Level level, BlockPos origin) {
		BlockState originState = level.getBlockState(origin);
		if (!isPlacingBlock(originState)) return 1;
		Direction facing = originState.getValue(CurtainBlock.FACING);
		Direction right = facing.getClockWise();

		int minX = 0, maxX = 0, minY = 0, maxY = 0;
		while (minX > -MAX_OFFSET && isPlacingBlock(level.getBlockState(cell(origin, right, minX - 1, 0)), facing)) minX--;
		while (maxX < MAX_OFFSET && isPlacingBlock(level.getBlockState(cell(origin, right, maxX + 1, 0)), facing)) maxX++;
		while (minY > -MAX_OFFSET && isPlacingBlock(level.getBlockState(cell(origin, right, 0, minY - 1)), facing)) minY--;
		while (maxY < MAX_OFFSET && isPlacingBlock(level.getBlockState(cell(origin, right, 0, maxY + 1)), facing)) maxY++;
		return Math.max(1, (maxX - minX + 1) * (maxY - minY + 1));
	}

	@Override
	public double getMaxPlacingDistance() {
		return MAX_DISTANCE;
	}

	@Override
	protected void whilePlacing(Level level, Entity entity, BlockPos origin) {
		if (!(entity instanceof Player player)) return;
		BlockState originState = level.getBlockState(origin);
		Direction facing = originState.getValue(CurtainBlock.FACING);
		Direction right = facing.getClockWise();

		int[] target = getTargetOffset(entity, origin, facing);
		int tx = target[0];
		int ty = target[1];

		while (!isFree(level, player, origin, originState, facing, right, tx, ty)) {
			if (Math.abs(tx) >= Math.abs(ty)) {
				tx -= Integer.signum(tx);
			} else {
				ty -= Integer.signum(ty);
			}
		}

		int minX = Math.min(0, tx), maxX = Math.max(0, tx);
		int minY = Math.min(0, ty), maxY = Math.max(0, ty);

		// Silent updates, then one shape refresh per touched curtain
		List<BlockPos> removed = new ArrayList<>();
		boolean changed = false;

		for (BlockPos part : getPlacingParts(level, origin)) {
			int dx = offsetAlong(part, origin, right);
			int dy = part.getY() - origin.getY();
			if (dx < minX || dx > maxX || dy < minY || dy > maxY) {
				level.setBlock(part, level.getFluidState(part).createLegacyBlock(), SILENT_UPDATE);
				removed.add(part);
			}
		}

		// Copy the origin state (facing, open or closed), computing waterlogging per cell
		for (int dx = minX; dx <= maxX; dx++) {
			for (int dy = minY; dy <= maxY; dy++) {
				BlockPos pos = cell(origin, right, dx, dy);
				if (!isPlacingBlock(level.getBlockState(pos), facing)) {
					boolean waterlogged = level.getFluidState(pos).getType() == Fluids.WATER;
					level.setBlock(pos, originState.setValue(CurtainBlock.WATERLOGGED, waterlogged), SILENT_UPDATE);
					changed = true;
				}
			}
		}

		if (!changed && removed.isEmpty()) return;
		CurtainBlock curtain = (CurtainBlock) getBlock();
		curtain.refreshShapes(level, origin);
		Direction[] neighbors = {Direction.UP, Direction.DOWN, right, right.getOpposite()};
		for (BlockPos pos : removed) {
			for (Direction dir : neighbors) {
				BlockPos neighbor = pos.relative(dir);
				BlockState neighborState = level.getBlockState(neighbor);
				// Other curtains next to removed blocks
				if (!isPlacingBlock(neighborState, facing) && neighborState.getBlock() instanceof CurtainBlock other) {
					other.refreshShapes(level, neighbor);
				}
			}
		}
	}

	private static int offsetAlong(BlockPos pos, BlockPos origin, Direction dir) {
		return (pos.getX() - origin.getX()) * dir.getStepX() + (pos.getZ() - origin.getZ()) * dir.getStepZ();
	}

	/** @return {dx, dy} where the crosshair meets the curtain's plane */
	private static int[] getTargetOffset(Entity entity, BlockPos origin, Direction facing) {
		Vec3 eye = entity.getEyePosition();
		Vec3 look = entity.getViewVector(1.0F);
		Vec3 center = origin.getCenter();
		Vec3 normal = new Vec3(facing.getStepX(), 0, facing.getStepZ());

		double towardPlane = look.dot(normal);
		if (Math.abs(towardPlane) < 1.0E-4) return new int[]{0, 0};
		double t = center.subtract(eye).dot(normal) / towardPlane;
		if (t <= 0) return new int[]{0, 0};

		Vec3 hit = eye.add(look.scale(t)).subtract(center);
		Direction right = facing.getClockWise();
		int dx = Mth.floor(hit.x * right.getStepX() + hit.z * right.getStepZ() + 0.5);
		int dy = Mth.floor(hit.y + 0.5);
		return new int[]{Mth.clamp(dx, -MAX_OFFSET, MAX_OFFSET), Mth.clamp(dy, -MAX_OFFSET, MAX_OFFSET)};
	}

	private boolean isFree(Level level, Player player, BlockPos origin, BlockState originState, Direction facing, Direction right, int tx, int ty) {
		for (int dx = Math.min(0, tx); dx <= Math.max(0, tx); dx++) {
			for (int dy = Math.min(0, ty); dy <= Math.max(0, ty); dy++) {
				if (dx == 0 && dy == 0) continue;
				BlockPos pos = cell(origin, right, dx, dy);
				if (!level.isLoaded(pos) || !level.isInWorldBounds(pos) || !level.getWorldBorder().isWithinBounds(pos)) {
					return false;
				}
				BlockState state = level.getBlockState(pos);
				if (isPlacingBlock(state, facing)) continue;
				if (!player.mayBuild()
						|| !level.mayInteract(player, pos)
						|| level.getFluidState(pos).is(FluidTags.LAVA)
						|| !state.canBeReplaced()
						|| !level.isUnobstructed(originState, pos, CollisionContext.empty())) {
					return false;
				}
			}
		}
		return true;
	}
}

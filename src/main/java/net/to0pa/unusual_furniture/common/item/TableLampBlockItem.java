package net.to0pa.unusual_furniture.common.item;

import java.util.ArrayList;
import java.util.List;

import net.to0pa.unusual_furniture.common.block.TableLampBlock;
import net.to0pa.unusual_furniture.common.block.properties.FloorLampProperty;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

/** Two-click table lamp: its top follows the crosshair (1 to {@link #MAX_HEIGHT} blocks). */
public class TableLampBlockItem extends TwoStepPlacementBlockItem {

	public static final int MAX_HEIGHT = 4;

	public TableLampBlockItem(Block block, Properties properties) {
		super(block, properties);
	}

	@Override
	protected boolean canPlace(BlockPlaceContext context, BlockState state) {
		// A new lamp never merges into an existing one
		BlockPos pos = context.getClickedPos();
		return super.canPlace(context, state)
				&& !context.getLevel().getBlockState(pos.below()).is(getBlock())
				&& !context.getLevel().getBlockState(pos.above()).is(getBlock());
	}

	@Override
	protected List<BlockPos> getPlacingParts(Level level, BlockPos origin) {
		List<BlockPos> parts = new ArrayList<>();
		for (int i = 0; i < MAX_HEIGHT && isPlacingBlock(level.getBlockState(origin.above(i))); i++) {
			parts.add(origin.above(i));
		}
		return parts;
	}

	@Override
	protected void whilePlacing(Level level, Entity entity, BlockPos origin) {
		if (!(entity instanceof Player player)) return;
		setHeight(level, player, origin, getTargetHeight(entity, origin));
	}

	/** Height putting the top where the look ray passes closest to the lamp axis. */
	private static int getTargetHeight(Entity entity, BlockPos base) {
		Vec3 eye = entity.getEyePosition();
		Vec3 look = entity.getViewVector(1.0F);
		double ax = base.getX() + 0.5;
		double az = base.getZ() + 0.5;
		double hor = look.x * look.x + look.z * look.z;
		if (hor < 1.0E-4) {
			// Looking straight up or down
			return look.y < 0 ? 1 : MAX_HEIGHT;
		}
		double t = ((ax - eye.x) * look.x + (az - eye.z) * look.z) / hor;
		if (t <= 0) return 1;
		double y = eye.y + look.y * t;
		return Mth.clamp(Mth.floor(y) - base.getY() + 1, 1, MAX_HEIGHT);
	}

	private void setHeight(Level level, Player player, BlockPos base, int height) {
		int current = getPlacingParts(level, base).size();
		if (current == 0 || current == height) {
			return;
		}

		while (current < height) {
			BlockPos next = base.above(current);
			BlockState below = level.getBlockState(next.below());
			boolean waterlogged = level.getFluidState(next).getType() == Fluids.WATER;
			BlockState part = below
					.setValue(TableLampBlock.SHAPE, FloorLampProperty.TOP)
					.setValue(TableLampBlock.WATERLOGGED, waterlogged);
			if (!canGrowInto(level, player, next, part)) break;
			level.setBlock(next, part, Block.UPDATE_ALL);
			current++;
		}

		while (current > height) {
			current--;
			BlockPos part = base.above(current);
			level.setBlock(part, level.getFluidState(part).createLegacyBlock(), Block.UPDATE_ALL);
		}
	}

	private boolean canGrowInto(Level level, Player player, BlockPos pos, BlockState state) {
		FluidState fluid = level.getFluidState(pos);
		return level.isLoaded(pos)
				&& level.isInWorldBounds(pos)
				&& level.getWorldBorder().isWithinBounds(pos)
				&& player.mayBuild()
				&& level.mayInteract(player, pos)
				&& (fluid.isEmpty() || fluid.getType() == Fluids.WATER)
				&& level.getBlockState(pos).canBeReplaced()
				&& !level.getBlockState(pos.above()).is(getBlock())
				&& level.isUnobstructed(state, pos, CollisionContext.empty());
	}
}

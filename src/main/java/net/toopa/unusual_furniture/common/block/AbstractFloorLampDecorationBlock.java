package net.toopa.unusual_furniture.common.block;

import java.util.List;

import net.toopa.unusual_furniture.common.reg.UFObjects;
import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
//? if >=1.20.5 {
import net.minecraft.world.item.Item;
//?}
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public abstract class AbstractFloorLampDecorationBlock extends HorizontalDirectionalBlock implements SimpleWaterloggedBlock, ITwoStepPlaceableBlock {

	public static final int MAX_NUMBER_OF_ARMS = 2;
	// 0 = 1 arm, 1 = 2 arms, 2 = 4 arms
	public static final IntegerProperty NUMBER_OF_ARMS = IntegerProperty.create("number_of_arms", 0, MAX_NUMBER_OF_ARMS);
	public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

	public AbstractFloorLampDecorationBlock(Properties properties) {
		super(properties);
		registerDefaultState(defaultBlockState()
				.setValue(FACING, Direction.NORTH)
				.setValue(NUMBER_OF_ARMS, 0)
				.setValue(WATERLOGGED, false)
				.setValue(PLACING, false));
	}

	@Override
	public void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(FACING, NUMBER_OF_ARMS, WATERLOGGED, PLACING);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return this.defaultBlockState()
				.setValue(FACING, context.getHorizontalDirection().getOpposite())
				.setValue(WATERLOGGED, context.getLevel().getFluidState(context.getClickedPos()).getType() == Fluids.WATER);
	}

	@Override
	public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity entity, ItemStack stack) {
		super.setPlacedBy(level, pos, state, entity, stack);

		if (!level.isClientSide) {
			int arms = state.getValue(NUMBER_OF_ARMS);
			Player player = entity instanceof Player p ? p : null;
			if (canPlaceArms(level, player, pos, state, arms)) {
				placeArms(level, pos, state, arms, Block.UPDATE_ALL);
			}
		}
	}

	@Override
	public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
		if (state.getBlock() != newState.getBlock()) {
			removeArms(level, pos, Block.UPDATE_ALL, -1, state.getValue(FACING));
		}
		super.onRemove(state, level, pos, newState, isMoving);
	}

	@Override
	//? if >=1.20.5 {
	public void appendHoverText(ItemStack itemstack, Item.TooltipContext context, List<Component> list, TooltipFlag flag) {
	//?} else {
	/*public void appendHoverText(ItemStack itemstack, @Nullable BlockGetter context, List<Component> list, TooltipFlag flag) {
	*///?}
		super.appendHoverText(itemstack, context, list, flag);
		list.add(Component.translatable(this.getDescriptionId() + ".description_0"));
	}

	/** 0 = 1 arm, 1 = 2 arms, 2 = 4 arms. Returns false if they do not fit. */
	public boolean setArms(Level level, @Nullable Player player, BlockPos pos, BlockState state, int arms) {
		if (!canPlaceArms(level, player, pos, state, arms)) return false;

		BlockState newState = state.setValue(NUMBER_OF_ARMS, arms);
		level.setBlock(pos, newState, Block.UPDATE_CLIENTS);
		placeArms(level, pos, newState, arms, Block.UPDATE_CLIENTS);
		removeArms(level, pos, Block.UPDATE_ALL, arms, newState.getValue(FACING));
		return true;
	}

	@Override
	public List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
		// Not paid for yet while placing
		if (state.getValue(PLACING)) return List.of();
		return super.getDrops(state, params);
	}

	@Override
	public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
		super.onPlace(state, level, pos, oldState, movedByPiston);
		schedulePlacingCheck(state, level, pos);
	}

	@Override
	public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		super.tick(state, level, pos, random);
		checkPlacing(state, level, pos);
	}

	@Override
	public void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos neighborPos, boolean isMoving) {
		super.neighborChanged(state, level, pos, neighborBlock, neighborPos, isMoving);

		if (level.isClientSide) return;

		int arms = state.getValue(NUMBER_OF_ARMS);
		if (!armsStillIntact(level, pos, state, arms)) {
			level.destroyBlock(pos, true);
		}
	}

	private boolean armsStillIntact(Level level, BlockPos pos, BlockState state, int arms) {
		Direction front = state.getValue(FACING);
		Direction left = front.getCounterClockWise();
		Direction right = front.getClockWise();
		Direction back = front.getOpposite();

		return switch (arms) {
			case 0 -> isSupport(level, pos.relative(front), front);
			case 1 -> isSupport(level, pos.relative(left), left) && isSupport(level, pos.relative(right), right);
			case 2 -> isSupport(level, pos.relative(front), front)
					&& isSupport(level, pos.relative(back), back)
					&& isSupport(level, pos.relative(left), left)
					&& isSupport(level, pos.relative(right), right);
			default -> true;
		};
	}

	private boolean isSupport(Level level, BlockPos pos, Direction expectedFacing) {
		var blockState = level.getBlockState(pos);
		return blockState.is(UFObjects.FLOOR_LAMP_SUPPORT)
				&& blockState.getValue(HorizontalDirectionalBlock.FACING) == expectedFacing;
	}

	private boolean canPlaceAt(Level level, @Nullable Player player, BlockPos pos, Direction expectedFacing) {
		if (!level.isLoaded(pos) || !level.isInWorldBounds(pos) || !level.getWorldBorder().isWithinBounds(pos)) {
			return false;
		}
		if (player != null && (!player.mayBuild() || !level.mayInteract(player, pos))) {
			return false;
		}
		BlockState blockState = level.getBlockState(pos);
		if (blockState.canBeReplaced()) {
			return true;
		}
		if (blockState.is(UFObjects.FLOOR_LAMP_SUPPORT)) {
			return blockState.getValue(HorizontalDirectionalBlock.FACING) == expectedFacing;
		}
		return false;
	}

	public boolean canPlaceArms(Level level, @Nullable Player player, BlockPos pos, BlockState state, int arms) {
		Direction front = state.getValue(FACING);
		Direction left = front.getCounterClockWise();
		Direction right = front.getClockWise();
		Direction back = front.getOpposite();

		return switch (arms) {
			case 0 -> canPlaceAt(level, player, pos.relative(front), front);

			case 1 -> canPlaceAt(level, player, pos.relative(left), left)
					&& canPlaceAt(level, player, pos.relative(right), right);

			case 2 -> canPlaceAt(level, player, pos.relative(front), front)
					&& canPlaceAt(level, player, pos.relative(back), back)
					&& canPlaceAt(level, player, pos.relative(left), left)
					&& canPlaceAt(level, player, pos.relative(right), right);

			default -> true;
		};
	}

	private void placeSupport(Level level, BlockPos targetPos, Direction facing, BlockState support, int flags) {
		BlockState blockState = level.getBlockState(targetPos);
		if (!blockState.canBeReplaced()
				&& !(blockState.is(UFObjects.FLOOR_LAMP_SUPPORT) && blockState.getValue(HorizontalDirectionalBlock.FACING) == facing)) {
			return;
		}
		boolean waterlogged = level.getFluidState(targetPos).getType() == Fluids.WATER;
		level.setBlock(targetPos, support
				.setValue(HorizontalDirectionalBlock.FACING, facing)
				.setValue(FloorLampSupportBlock.WATERLOGGED, waterlogged), flags);
	}

	private void placeArms(Level level, BlockPos pos, BlockState state, int arms, int flags) {
		Direction front = state.getValue(FACING);
		Direction left = front.getCounterClockWise();
		Direction right = front.getClockWise();
		Direction back = front.getOpposite();

		BlockState support = UFObjects.FLOOR_LAMP_SUPPORT.defaultBlockState();

		switch (arms) {
			case 0: // 1 arm
				placeSupport(level, pos.relative(front), front, support, flags);
				break;

			case 1: // 2 arms
				placeSupport(level, pos.relative(left), left, support, flags);
				placeSupport(level, pos.relative(right), right, support, flags);
				break;

			case 2: // 4 arms
				placeSupport(level, pos.relative(front), front, support, flags);
				placeSupport(level, pos.relative(back), back, support, flags);
				placeSupport(level, pos.relative(left), left, support, flags);
				placeSupport(level, pos.relative(right), right, support, flags);
				break;
		}
	}

	private static boolean keepsArm(int arms, Direction front, Direction dir) {
		return switch (arms) {
			case 0 -> dir == front;
			case 1 -> dir == front.getCounterClockWise() || dir == front.getClockWise();
			case 2 -> true;
			default -> false;
		};
	}

	private void removeArms(Level level, BlockPos pos, int flags, int keptArms, Direction front) {
		for (Direction dir : Direction.Plane.HORIZONTAL) {
			if (keepsArm(keptArms, front, dir)) {
				continue;
			}
			BlockPos target = pos.relative(dir);
			BlockState targetState = level.getBlockState(target);
			if (targetState.is(UFObjects.FLOOR_LAMP_SUPPORT) && targetState.getValue(HorizontalDirectionalBlock.FACING) == dir) {
				level.setBlock(target, level.getFluidState(target).createLegacyBlock(), flags);
			}
		}
	}

	@Override
	public BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor world, BlockPos currentPos, BlockPos facingPos) {
		if (state.getValue(WATERLOGGED)) {
			world.scheduleTick(currentPos, Fluids.WATER, Fluids.WATER.getTickDelay(world));
		}

		return super.updateShape(state, facing, facingState, world, currentPos, facingPos);
	}

	@Override
	public VoxelShape getVisualShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return Shapes.empty();
	}

	@Override
	public FluidState getFluidState(BlockState state) {
		return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
	}

	@Override
	//? if >=1.20.5 {
	public boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
	//?} else {
	/*public boolean isPathfindable(BlockState state, BlockGetter level, BlockPos pos, PathComputationType pathComputationType) {
	*///?}
		return false;
	}
}

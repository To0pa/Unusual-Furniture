package net.to0pa.unusual_furniture.common.block;

import org.jspecify.annotations.Nullable;
import net.to0pa.unusual_furniture.common.block.properties.RailingDirectionProperty;
import net.to0pa.unusual_furniture.common.reg.UFBlockTags;
import net.to0pa.unusual_furniture.common.util.VoxelShapeUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class RailingBlock extends Block implements SimpleWaterloggedBlock {

	public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;
	public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
	public static final EnumProperty<RailingDirectionProperty> RIGHT = EnumProperty.create("right", RailingDirectionProperty.class);
	public static final EnumProperty<RailingDirectionProperty> LEFT = EnumProperty.create("left", RailingDirectionProperty.class);
	private static final VoxelShape SHAPE = box(0.0F, 0.0F, 4.0F, 16.0F, 16.0F, 12.0F);
	private static final VoxelShape[] SHAPES = new VoxelShape[3];

	public RailingBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(WATERLOGGED, false).setValue(AXIS, Direction.Axis.X).setValue(RIGHT, RailingDirectionProperty.NONE).setValue(LEFT, RailingDirectionProperty.NONE));
	}

	public static BlockState rotatePillar(BlockState state, Rotation rotation) {
		return switch (rotation) {
			case COUNTERCLOCKWISE_90, CLOCKWISE_90 -> switch (state.getValue(AXIS)) {
				case X -> state.setValue(AXIS, Direction.Axis.Z);
				case Z -> state.setValue(AXIS, Direction.Axis.X);
				default -> state;
			};
			default -> state;
		};
	}

	private static Direction getLeft(BlockState state) {
		return state.getValue(AXIS) == Direction.Axis.Z ? Direction.WEST : Direction.NORTH;
	}

	private static Direction getRight(BlockState state) {
		return state.getValue(AXIS) == Direction.Axis.Z ? Direction.EAST : Direction.SOUTH;
	}

	private static RailingDirectionProperty getDiagonalConnection(LevelReader level, BlockPos pos, Direction side) {
		BlockPos up = pos.above().relative(side);
		if (level.getBlockState(up).is(UFBlockTags.RAILING)) {
			return RailingDirectionProperty.UP;
		}

		BlockPos down = pos.below().relative(side);
		if (level.getBlockState(down).is(UFBlockTags.RAILING)) {
			return RailingDirectionProperty.DOWN;
		}

		return RailingDirectionProperty.NONE;
	}

	private static RailingDirectionProperty[] resolveConflict(RailingDirectionProperty left, RailingDirectionProperty right) {
		if (left != RailingDirectionProperty.NONE && left == right) {
			return new RailingDirectionProperty[]{left, RailingDirectionProperty.NONE};
		}

		return new RailingDirectionProperty[]{left, right};
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		BlockState state = this.defaultBlockState().setValue(AXIS, context.getHorizontalDirection().getAxis()).setValue(WATERLOGGED, context.getLevel().getFluidState(context.getClickedPos()).getType() == Fluids.WATER);

		return updateConnections(context.getLevel(), context.getClickedPos(), state);
	}

	@Override
	public void setPlacedBy(Level world, BlockPos pos, BlockState blockstate, @Nullable LivingEntity entity, ItemStack itemstack) {
		super.setPlacedBy(world, pos, blockstate, entity, itemstack);

		updateDiagonals(world, pos, blockstate);
	}

	/** Diagonal railings are not neighbours, so they are told about the change here. */
	private static void updateDiagonals(LevelAccessor level, BlockPos pos, BlockState state) {
		for (Direction dir : new Direction[]{getLeft(state), getRight(state)}) {
			BlockPos upPos = pos.above().relative(dir);
			BlockPos downPos = pos.below().relative(dir);

			//? if >=1.21.2 {
			/*level.neighborShapeChanged(Direction.DOWN, upPos, pos, state, Block.UPDATE_ALL, 512);
			level.neighborShapeChanged(Direction.UP, downPos, pos, state, Block.UPDATE_ALL, 512);
			*///?} else {
			level.neighborShapeChanged(Direction.DOWN, state, upPos, pos, Block.UPDATE_ALL, 512);
			level.neighborShapeChanged(Direction.UP, state, downPos, pos, Block.UPDATE_ALL, 512);
			//?}
		}
	}

	@Override
	public BlockState rotate(BlockState state, Rotation rotation) {
		return rotatePillar(state, rotation);
	}

	@Override
	public BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor level, BlockPos pos, BlockPos facingPos) {
		if (state.getValue(WATERLOGGED)) {
			level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
		}

		BlockState newState = updateConnections(level, pos, state);

		if (newState != state) {
			//? if >=1.21.2 {
			/*if (level instanceof LevelAccessor accessor) {
				updateDiagonals(accessor, pos, newState);
			}
			*///?} else {
			updateDiagonals(level, pos, newState);
			//?}
		}

		return newState;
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

	@Override
	public void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(AXIS, LEFT, RIGHT, WATERLOGGED);
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPES[state.getValue(AXIS).ordinal()];
	}

	private BlockState updateConnections(LevelReader level, BlockPos pos, BlockState state) {
		Direction leftDir = getLeft(state);
		Direction rightDir = getRight(state);

		RailingDirectionProperty left = getDiagonalConnection(level, pos, leftDir);
		RailingDirectionProperty right = getDiagonalConnection(level, pos, rightDir);

		RailingDirectionProperty[] resolved = resolveConflict(left, right);

		return state.setValue(LEFT, resolved[0]).setValue(RIGHT, resolved[1]);
	}

	static {
		SHAPES[Direction.Axis.X.ordinal()] =
				VoxelShapeUtils.rotateVoxelShape(SHAPE, Direction.Axis.Y, 90);

		SHAPES[Direction.Axis.Y.ordinal()] =
				Shapes.block();

		SHAPES[Direction.Axis.Z.ordinal()] =
				SHAPE;
	}
}

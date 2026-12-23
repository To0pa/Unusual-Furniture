package net.to0pa.unusual_furniture.common.block;

import java.util.Map;

//? if >=1.20.3 {
import com.mojang.serialization.MapCodec;
//?}
import net.to0pa.unusual_furniture.common.block.properties.ModularBenchProperty;
import net.to0pa.unusual_furniture.common.reg.UFBlockTags;
import net.to0pa.unusual_furniture.common.reg.UFItemTags;
import net.to0pa.unusual_furniture.common.util.VoxelShapeUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
//? if <1.20.5 {
/*import net.to0pa.unusual_furniture.common.backport.LegacyBlockUse;
*///?}

public class BenchBlock extends HorizontalDirectionalBlock implements ISittableBlock, SimpleWaterloggedBlock {

	public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
	public static final EnumProperty<ModularBenchProperty> SHAPE = EnumProperty.create("shape", ModularBenchProperty.class);
	//? if >=1.20.3 {
	private static final MapCodec<BenchBlock> CODEC = simpleCodec(BenchBlock::new);
	//?}
	private static final AABB SEAT = new AABB(0.125, 0, 0.125, 0.875, 0.5, 0.875);
	private static final VoxelShape DEFAULT_SHAPE = Shapes.or(
			box(0.0F, 0.0F, 1.0F, 16.0F, 8.0F, 16.0F),
			box(0.0F, 0.0F, 14.0F, 16.0F, 18.0F, 16.0F)
	).optimize();
	private static final Map<Direction, VoxelShape> SHAPE_MAP = VoxelShapeUtils.createHorizontalShapeMap(DEFAULT_SHAPE);

	public BenchBlock(Properties properties) {
		super(properties);
		registerDefaultState(defaultBlockState()
				.setValue(FACING, Direction.NORTH)
				.setValue(SHAPE, ModularBenchProperty.SINGLE)
				.setValue(WATERLOGGED, false));
	}

	@Override
	public void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(FACING, SHAPE, WATERLOGGED);
	}

	@Override
	public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
		if (state.getValue(WATERLOGGED)) {
			level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
		}

		if (direction.getAxis().isHorizontal()) {
			return state.setValue(SHAPE, getShape(state, level, pos));
		}

		return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		BlockState state = defaultBlockState()
				.setValue(FACING, context.getHorizontalDirection().getOpposite())
				.setValue(WATERLOGGED, context.getLevel().getFluidState(context.getClickedPos()).getType() == Fluids.WATER);
		return state.setValue(SHAPE, getShape(state, context.getLevel(), context.getClickedPos()));
	}

	@Override
	public BlockState mirror(BlockState state, Mirror mirror) {
		if (mirror == Mirror.NONE) {
			return state;
		}
		ModularBenchProperty shape = state.getValue(SHAPE);
		ModularBenchProperty mirrored = switch (shape) {
			case LEFT -> ModularBenchProperty.RIGHT;
			case RIGHT -> ModularBenchProperty.LEFT;
			default -> shape;
		};
		return state.rotate(mirror.getRotation(state.getValue(FACING))).setValue(SHAPE, mirrored);
	}

	@Override
	public FluidState getFluidState(BlockState state) {
		return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
	}

	public ModularBenchProperty getShape(BlockState state, BlockGetter level, BlockPos pos) {
		Direction direction = state.getValue(FACING);

		BlockState leftState = level.getBlockState(pos.relative(direction.getCounterClockWise()));
		BlockState rightState = level.getBlockState(pos.relative(direction.getClockWise()));

		boolean connectLeft = leftState.is(UFBlockTags.BENCH) && leftState.hasProperty(FACING) && leftState.getValue(FACING) == direction;
		boolean connectRight = rightState.is(UFBlockTags.BENCH) && rightState.hasProperty(FACING) && rightState.getValue(FACING) == direction;

		if (!connectLeft && !connectRight) {
			return ModularBenchProperty.SINGLE;
		} else if (!connectLeft) {
			return ModularBenchProperty.RIGHT;
		} else if (!connectRight) {
			return ModularBenchProperty.LEFT;
		} else {
			return ModularBenchProperty.MIDDLE;
		}
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		return SHAPE_MAP.get(state.getValue(FACING));
	}

	@Override
	//? if >=1.20.5 {
	public boolean isPathfindable(BlockState state, PathComputationType type) {
	//?} else {
	/*public boolean isPathfindable(BlockState state, BlockGetter level, BlockPos pos, PathComputationType type) {
	*///?}
		return false;
	}

	//? if >=1.20.3 {
	@Override
	public MapCodec<? extends HorizontalDirectionalBlock> codec() {
		return CODEC;
	}
	//?}

	@Override
	public AABB getSeatSize(BlockState state) {
		return SEAT;
	}

	//? if <1.20.5 {
	/*@Override
	public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		return LegacyBlockUse.use(state, level, pos, player, hand, hit, this::useItemOn, this::useWithoutItem);
	}
	*///?}

	//? if >=1.20.5 {
	@Override
	//?}
	public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
		if (stack.is(Items.WATER_BUCKET) || stack.is(UFItemTags.COMMON_WATER_BUCKETS)) {
			return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
		}
		return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
	}

	//? if >=1.20.5 {
	@Override
	//?}
	public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}
		return this.sitOn(level, pos, player, state.getValue(FACING)) ? InteractionResult.CONSUME : InteractionResult.PASS;
	}
}

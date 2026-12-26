package net.to0pa.unusual_furniture.common.block;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

//? if >=1.20.3 {
import com.mojang.serialization.MapCodec;
//?}
import net.to0pa.unusual_furniture.common.block.properties.ModularSofaProperty;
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

public class SofaBlock extends HorizontalDirectionalBlock implements ISittableBlock, SimpleWaterloggedBlock {

	public static final EnumProperty<ModularSofaProperty> SHAPE = EnumProperty.create("shape", ModularSofaProperty.class);
	public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
	private static final AABB SEAT = new AABB(0.125, 0, 0.125, 0.875, 0.5, 0.875);
	//? if >=1.20.3 {
	private static final MapCodec<SofaBlock> CODEC = simpleCodec(SofaBlock::new);
	//?}
	private static final Map<ModularSofaProperty, Map<Direction, VoxelShape>> SHAPE_CACHE =
			new EnumMap<>(ModularSofaProperty.class);

	public SofaBlock(Properties properties) {
		super(properties);
		registerDefaultState(defaultBlockState()
				.setValue(SHAPE, ModularSofaProperty.SINGLE)
				.setValue(FACING, Direction.NORTH)
				.setValue(WATERLOGGED, false)
		);
	}

	@Override
	public void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(SHAPE, FACING, WATERLOGGED);
	}

	@Override
	public BlockState mirror(BlockState state, Mirror mirror) {
		if (mirror == Mirror.NONE) {
			return state;
		}
		ModularSofaProperty sofaShape = state.getValue(SHAPE);
		ModularSofaProperty mirrored = switch (sofaShape) {
			case LEFT -> ModularSofaProperty.RIGHT;
			case RIGHT -> ModularSofaProperty.LEFT;
			case OUTER_LEFT -> ModularSofaProperty.OUTER_RIGHT;
			case OUTER_RIGHT -> ModularSofaProperty.OUTER_LEFT;
			case INNER_LEFT -> ModularSofaProperty.INNER_RIGHT;
			case INNER_RIGHT -> ModularSofaProperty.INNER_LEFT;
			default -> sofaShape;
		};
		return state.rotate(mirror.getRotation(state.getValue(FACING))).setValue(SHAPE, mirrored);
	}

	@Override
	public FluidState getFluidState(BlockState state) {
		return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
	}

	@Override
	public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos currentPos, BlockPos neighborPos) {
		if (state.getValue(WATERLOGGED)) {
			level.scheduleTick(currentPos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
		}

		return direction.getAxis().isHorizontal() ? state.setValue(SHAPE, getShape(state, level, currentPos)) : super.updateShape(state, direction, neighborState, level, currentPos, neighborPos);
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		return SHAPE_CACHE
				.get(state.getValue(SHAPE))
				.get(state.getValue(FACING));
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

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		BlockState state = this.defaultBlockState()
				.setValue(FACING, context.getHorizontalDirection().getOpposite())
				.setValue(WATERLOGGED, context.getLevel().getFluidState(context.getClickedPos()).getType() == Fluids.WATER);
		return state.setValue(SHAPE, getShape(state, context.getLevel(), context.getClickedPos()));
	}

	public boolean canTakeShape(BlockState state, BlockGetter level, BlockPos pos, Direction face) {
		BlockState other = level.getBlockState(pos.relative(face));
		return !other.is(UFBlockTags.SOFA) || !other.hasProperty(FACING) || other.getValue(FACING) != state.getValue(FACING);
	}

	public ModularSofaProperty getShape(BlockState state, BlockGetter level, BlockPos pos) {
		return getCornerShape(state, level, pos).orElseGet(() -> getStraightShape(state, level, pos));
	}

	private Optional<ModularSofaProperty> getCornerShape(BlockState state, BlockGetter level, BlockPos pos) {
		Direction direction = state.getValue(FACING);

		BlockState backState = level.getBlockState(pos.relative(direction.getOpposite()));
		if (backState.is(UFBlockTags.SOFA) && backState.getBlock() instanceof SofaBlock) {
			Direction dir = backState.getValue(FACING);
			if (dir.getAxis() != direction.getAxis() && canTakeShape(state, level, pos, dir)) {
				return Optional.of(dir == direction.getCounterClockWise() ? ModularSofaProperty.OUTER_LEFT : ModularSofaProperty.OUTER_RIGHT);
			}
		}

		BlockState frontState = level.getBlockState(pos.relative(direction));
		if (frontState.is(UFBlockTags.SOFA) && frontState.getBlock() instanceof SofaBlock) {
			Direction dir = frontState.getValue(FACING);
			if (dir.getAxis() != direction.getAxis() && canTakeShape(state, level, pos, dir.getOpposite())) {
				return Optional.of(dir == direction.getCounterClockWise() ? ModularSofaProperty.INNER_LEFT : ModularSofaProperty.INNER_RIGHT);
			}
		}
		return Optional.empty();
	}

	private ModularSofaProperty getStraightShape(BlockState state, BlockGetter level, BlockPos pos) {
		Direction direction = state.getValue(FACING);
		boolean connectLeft = connectsTo(state, level, pos, direction.getCounterClockWise());
		boolean connectRight = connectsTo(state, level, pos, direction.getClockWise());
		if (!connectLeft && !connectRight) {
			return ModularSofaProperty.SINGLE;
		} else if (!connectLeft) {
			return ModularSofaProperty.RIGHT;
		} else if (!connectRight) {
			return ModularSofaProperty.LEFT;
		} else {
			return ModularSofaProperty.MIDDLE;
		}
	}

	private boolean connectsTo(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
		BlockPos otherPos = pos.relative(side);
		BlockState other = level.getBlockState(otherPos);
		if (!other.is(UFBlockTags.SOFA) || !other.hasProperty(FACING)) {
			return false;
		}
		Direction otherDirection = other.getValue(FACING);
		if (otherDirection == state.getValue(FACING)) {
			return true;
		}
		if (otherDirection.getAxis() != side.getAxis()) {
			return false;
		}
		// An outer corner turns to the sofa behind it, an inner one to the sofa in front of it
		boolean behindOther = otherDirection == side;
		return getCornerShape(other, level, otherPos)
				.filter(corner -> behindOther == (corner == ModularSofaProperty.OUTER_LEFT || corner == ModularSofaProperty.OUTER_RIGHT))
				.isPresent();
	}

	@Override
	//? if >=1.20.5 {
	public boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
	//?} else {
	/*public boolean isPathfindable(BlockState state, BlockGetter level, BlockPos pos, PathComputationType pathComputationType) {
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

	private static VoxelShape createBaseShape(ModularSofaProperty sofaType) {
		return switch (sofaType) {
			case SINGLE -> Shapes.or(
					box(13, 0, 13, 16, 2, 16),
					box(0, 0, 13, 3, 2, 16),
					box(13, 0, 0, 16, 2, 3),
					box(0, 0, 0, 3, 2, 3),
					box(0, 2, 0, 16, 8, 16),
					box(1, 8, 12, 15, 17, 16),
					box(-1, 8, 0, 3, 12, 16),
					box(13, 8, 0, 17, 12, 16)
			).optimize();

			case LEFT -> Shapes.or(
					box(13, 8, 0, 17, 12, 16),
					box(13, 0, 13, 16, 2, 16),
					box(13, 0, 0, 16, 2, 3),
					box(0, 2, 0, 16, 8, 16),
					box(0, 8, 12, 15, 17, 16)
			).optimize();

			case MIDDLE -> Shapes.or(
					box(0, 2, 0, 16, 8, 16),
					box(0, 8, 12, 16, 17, 16)
			).optimize();

			case RIGHT -> Shapes.or(
					box(-1, 8, 0, 3, 12, 16),
					box(0, 0, 13, 3, 2, 16),
					box(0, 0, 0, 3, 2, 3),
					box(0, 2, 0, 16, 8, 16),
					box(1, 8, 12, 16, 17, 16)
			).optimize();

			case INNER_LEFT -> Shapes.or(
					box(0, 0, 0, 3, 2, 3),
					box(0, 2, 0, 16, 8, 16),
					box(0, 8, 12, 12, 17, 16),
					box(12, 8, 0, 16, 17, 16),
					box(13, 0, 13, 16, 2, 16)
			).optimize();

			case INNER_RIGHT -> Shapes.or(
					box(0, 0, 13, 3, 2, 16),
					box(0, 2, 0, 16, 8, 16),
					box(0, 8, 0, 4, 17, 12),
					box(0, 8, 12, 16, 17, 16),
					box(13, 0, 0, 16, 2, 3)
			).optimize();

			case OUTER_LEFT -> Shapes.or(
					box(0, 0, 0, 3, 2, 3),
					box(0, 2, 14, 16, 8, 16),
					box(0, 2, 0, 16, 8, 14),
					box(12, 8, 12, 16, 17, 16)
			).optimize();

			case OUTER_RIGHT -> Shapes.or(
					box(13, 0, 0, 16, 2, 3),
					box(0, 2, 14, 16, 8, 16),
					box(0, 2, 0, 16, 8, 14),
					box(0, 8, 12, 4, 17, 16)
			).optimize();
		};
	}

	static {
		for (ModularSofaProperty type : ModularSofaProperty.values()) {
			VoxelShape base = createBaseShape(type);

			SHAPE_CACHE.put(type,
					VoxelShapeUtils.createHorizontalShapeMap(base)
			);
		}
	}
}

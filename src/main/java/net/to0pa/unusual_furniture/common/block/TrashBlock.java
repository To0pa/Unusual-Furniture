package net.to0pa.unusual_furniture.common.block;

import java.util.Map;

import net.to0pa.unusual_furniture.common.util.VoxelShapeUtils;
import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
//? if >=1.20.3 {
import com.mojang.serialization.MapCodec;
//?}

public class TrashBlock extends HorizontalDirectionalBlock implements SimpleWaterloggedBlock {

	public static final IntegerProperty SHAPE = IntegerProperty.create("shape", 0, 1);
	public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
	//? if >=1.20.3 {
	private static final MapCodec<TrashBlock> CODEC = simpleCodec(TrashBlock::new);
	//?}
	private static final VoxelShape TOP_SHAPE = Shapes.or(
			box(1, 0, 1, 15, 9, 15),
			box(3, 2, 1, 13, 8, 13)
	).optimize();
	private static final Map<Direction, VoxelShape> TOP_SHAPE_MAP = VoxelShapeUtils.createHorizontalShapeMap(TOP_SHAPE);
	private static final VoxelShape BOTTOM_SHAPE = box(1, 0, 1, 15, 16, 15);

	public TrashBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any()
				.setValue(FACING, Direction.NORTH)
				.setValue(SHAPE, 0)
				.setValue(WATERLOGGED, false));
	}

	@Override
	public void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(SHAPE, FACING, WATERLOGGED);
	}

	@Override
	public FluidState getFluidState(BlockState state) {
		return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
	}

	@Override
	public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
		if (state.getValue(WATERLOGGED)) {
			level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
		}
		int shape = state.getValue(SHAPE);
		if ((direction == Direction.UP && shape == 0 && (!neighborState.is(this) || neighborState.getValue(SHAPE) != 1))
				|| (direction == Direction.DOWN && shape == 1 && (!neighborState.is(this) || neighborState.getValue(SHAPE) != 0))) {
			return Blocks.AIR.defaultBlockState();
		}
		return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		if (state.getValue(SHAPE) == 1) {
			return TOP_SHAPE_MAP.get(state.getValue(FACING));
		}
		return BOTTOM_SHAPE;
	}

	@Override
	public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
		BlockPos pos = context.getClickedPos();
		Level level = context.getLevel();

		if (pos.getY() >= level.getMaxBuildHeight() - 1) return null;

		BlockPos above = pos.above();
		if (!level.getBlockState(above).canBeReplaced(context)) return null;

		boolean waterlogged = level.getFluidState(pos).getType() == Fluids.WATER;
		return this.defaultBlockState()
				.setValue(SHAPE, 0)
				.setValue(FACING, context.getHorizontalDirection().getOpposite())
				.setValue(WATERLOGGED, waterlogged);
	}

	@Override
	public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
		super.setPlacedBy(level, pos, state, placer, stack);
		BlockPos above = pos.above();
		boolean waterlogged = level.getFluidState(above).getType() == Fluids.WATER;
		level.setBlock(above, state.setValue(SHAPE, 1).setValue(WATERLOGGED, waterlogged), Block.UPDATE_ALL);
	}

	@Override
	//? if >=1.20.5 {
	public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
	//?} else {
	/*public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
	*///?}
		if (!level.isClientSide()) {
			BlockPos other = state.getValue(SHAPE) == 0 ? pos.above() : pos.below();
			BlockState otherState = level.getBlockState(other);

			if (otherState.is(this)) {
				if (state.getValue(SHAPE) == 1 && !player.isCreative()) {
					// Bottom half owns the drop; top half's loot table drops nothing
					level.destroyBlock(other, true, player);
				} else {
					level.setBlock(other, otherState.getFluidState().createLegacyBlock(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
					level.levelEvent(player, 2001, other, Block.getId(otherState));
				}
			}
		}

		//? if >=1.20.5 {
		return super.playerWillDestroy(level, pos, state, player);
		//?} else {
		/*super.playerWillDestroy(level, pos, state, player);
		*///?}
	}

	//? if >=1.20.3 {
	@Override
	public MapCodec<? extends HorizontalDirectionalBlock> codec() {
		return CODEC;
	}
	//?}
}

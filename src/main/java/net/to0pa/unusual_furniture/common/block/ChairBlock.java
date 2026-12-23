package net.to0pa.unusual_furniture.common.block;

import java.util.Map;

import com.mojang.serialization.MapCodec;
import net.to0pa.unusual_furniture.common.entity.SeatEntity;
import net.to0pa.unusual_furniture.common.reg.UFBlockTags;
import net.to0pa.unusual_furniture.common.util.VoxelShapeUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Sneaking and right-clicking tucks the chair under the table in front of it, where nobody can sit on it. */
public class ChairBlock extends SittableBlock {

	public static final BooleanProperty TUCKED = BooleanProperty.create("tucked");

	//? if >=1.20.3 {
	private static final MapCodec<ChairBlock> CODEC = simpleCodec(ChairBlock::new);
	//?}
	private static final VoxelShape DEFAULT_SHAPE = Shapes.or(
			box(2.0, 8.0, 2.0, 14.0, 11.0, 14.0),
			box(11.0, 0.0, 2.0, 14.0, 8.0, 5.0),
			box(11.0, 0.0, 11.0, 14.0, 8.0, 14.0),
			box(2.0, 11.0, 11.0, 5.0, 13.0, 14.0),
			box(11.0, 11.0, 11.0, 14.0, 13.0, 14.0),
			box(2.0, 0.0, 11.0, 5.0, 8.0, 14.0),
			box(2.0, 0.0, 2.0, 5.0, 8.0, 5.0),
			box(2.0, 13.0, 11.0, 14.0, 21.0, 14.0)
	).optimize();
	private static final Map<Direction, VoxelShape> SHAPE_MAP = VoxelShapeUtils.createHorizontalShapeMap(DEFAULT_SHAPE);
	/** Same distance as the custom/chair_tucked model. */
	private static final Map<Direction, VoxelShape> TUCKED_SHAPE_MAP = VoxelShapeUtils.createHorizontalShapeMap(DEFAULT_SHAPE.move(0.0, 0.0, -10.0 / 16.0));

	public ChairBlock(Properties properties) {
		super(properties);
		registerDefaultState(defaultBlockState().setValue(TUCKED, false));
	}

	@Override
	public void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(TUCKED);
	}

	//? if >=1.20.5 {
	@Override
	//?}
	public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		boolean tucked = state.getValue(TUCKED);
		if (player.isSecondaryUseActive() && (tucked || canTuckUnder(level.getBlockState(pos.relative(state.getValue(FACING)))))) {
			if (!level.isClientSide()) {
				if (SeatEntity.isSeatOccupied(level, pos)) {
					return InteractionResult.PASS;
				}
				level.setBlock(pos, state.setValue(TUCKED, !tucked), Block.UPDATE_ALL);
				level.playSound(null, pos, SoundEvents.WOOD_STEP, SoundSource.BLOCKS, 0.6F, tucked ? 0.9F : 0.7F);
				level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
			}
			return InteractionResult.sidedSuccess(level.isClientSide());
		}
		return tucked ? InteractionResult.PASS : super.useWithoutItem(state, level, pos, player, hit);
	}

	/** Without its table the chair goes back to its normal place. */
	@Override
	public BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor world, BlockPos currentPos, BlockPos facingPos) {
		BlockState updated = state.getValue(TUCKED) && facing == state.getValue(FACING) && !canTuckUnder(facingState)
				? state.setValue(TUCKED, false)
				: state;
		return super.updateShape(updated, facing, facingState, world, currentPos, facingPos);
	}

	private static boolean canTuckUnder(BlockState state) {
		return state.is(UFBlockTags.CHAIRS_TUCK_UNDER);
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return (state.getValue(TUCKED) ? TUCKED_SHAPE_MAP : SHAPE_MAP).get(state.getValue(FACING));
	}

	//? if >=1.20.3 {
	@Override
	public MapCodec<? extends HorizontalDirectionalBlock> codec() {
		return CODEC;
	}
	//?}
}

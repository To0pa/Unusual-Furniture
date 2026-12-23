package net.to0pa.unusual_furniture.common.block;

import java.util.Map;
import java.util.OptionalDouble;

//? if >=1.20.3 {
import com.mojang.serialization.MapCodec;
//?}
import net.to0pa.unusual_furniture.common.entity.PlushEntity;
import net.to0pa.unusual_furniture.common.reg.UFSoundEvents;
import net.to0pa.unusual_furniture.common.util.VoxelShapeUtils;
import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
//? if <1.20.5 {
/*import net.minecraft.world.InteractionHand;
import net.to0pa.unusual_furniture.common.backport.LegacyBlockUse;
*///?}

/**
 * Legacy plush block. Plushes are entities now ({@link PlushEntity}): the block stays registered so that
 * worlds keep loading, and turns itself into a plush entity as soon as it ticks or is used.
 */
public class PlushBlock extends HorizontalDirectionalBlock {

	private @Nullable Item item;

	//? if >=1.20.3 {
	private static final MapCodec<PlushBlock> CODEC = simpleCodec(PlushBlock::new);
	//?}
	private static final VoxelShape DEFAULT_SHAPE = box(3.0F, 0.0F, 2.0F, 14.0F, 12.0F, 15.0F);
	private static final Map<Direction, VoxelShape> SHAPE_MAP = VoxelShapeUtils.createHorizontalShapeMap(DEFAULT_SHAPE);

	public PlushBlock(Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any()
				.setValue(FACING, Direction.NORTH));
	}

	//? if >=1.20.3 {
	@Override
	public MapCodec<? extends HorizontalDirectionalBlock> codec() {
		return CODEC;
	}
	//?}

	@Override
	public void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(FACING);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return this.defaultBlockState()
				.setValue(FACING, context.getHorizontalDirection().getOpposite());
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE_MAP.get(state.getValue(FACING));
	}

	//? if <1.20.5 {
	/*@Override
	public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		return LegacyBlockUse.use(state, level, pos, player, hand, hit, null, this::useWithoutItem);
	}
	*///?}

	//? if >=1.20.5 {
	@Override
	//?}
	public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		if (level instanceof ServerLevel serverLevel) {
			serverLevel.playSound(null, pos, UFSoundEvents.SQUEAK, SoundSource.NEUTRAL, 0.2F, 1.0F);
			serverLevel.sendParticles(ParticleTypes.HEART, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 2, 0.2, 0.2, 0.2, 1.0F);
			convertToEntity(state, serverLevel, pos);
		}
		return InteractionResult.sidedSuccess(level.isClientSide());
	}

	/* --------------------------------------------------------------------- */
	/* Conversion to the plush entity                                        */
	/* --------------------------------------------------------------------- */

	@Override
	public boolean isRandomlyTicking(BlockState state) {
		return true;
	}

	@Override
	public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		convertToEntity(state, level, pos);
	}

	@Override
	public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		convertToEntity(state, level, pos);
	}

	@Override
	public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
		super.onPlace(state, level, pos, oldState, movedByPiston);
		// Placed by a command or a structure: convert right away
		if (!oldState.is(state.getBlock())) {
			level.scheduleTick(pos, this, 1);
		}
	}

	@Override
	public void attack(BlockState state, Level level, BlockPos pos, Player player) {
		if (level instanceof ServerLevel serverLevel) {
			convertToEntity(state, serverLevel, pos);
		}
	}

	/** Replaces the block with a plush entity holding the plush item, facing the same way. */
	public static void convertToEntity(BlockState state, ServerLevel level, BlockPos pos) {
		if (!(state.getBlock() instanceof PlushBlock block) || !level.getBlockState(pos).is(block)) {
			return;
		}
		ItemStack stack = new ItemStack(block.asItem());
		int rotation = PlushEntity.rotationFromFacing(state.getValue(FACING));

		level.removeBlock(pos, false);

		// Rest on what was under the block, so the plush does not float above slabs and the like
		OptionalDouble surface = PlushEntity.findSurface(level, pos);
		double y = surface.isPresent() && surface.getAsDouble() > pos.getY() - 1 ? surface.getAsDouble() : pos.getY();
		PlushEntity plush = new PlushEntity(level, pos.getX() + 0.5, y, pos.getZ() + 0.5, stack, rotation);
		level.addFreshEntity(plush);
	}

	/** The plush item has the id of the block, but is not a block item. */
	@Override
	public Item asItem() {
		if (item == null || item == Items.AIR) {
			//? if >=26.1 {
			/*Item found = BuiltInRegistries.ITEM.getValue(BuiltInRegistries.BLOCK.getKey(this));
			*///?} else {
			Item found = BuiltInRegistries.ITEM.get(BuiltInRegistries.BLOCK.getKey(this));
			//?}
			if (found != Items.AIR) {
				item = found;
			}
			return found;
		}
		return item;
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

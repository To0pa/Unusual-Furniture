package net.to0pa.unusual_furniture.common.block;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import net.to0pa.unusual_furniture.common.block.properties.FloorLampProperty;
import net.to0pa.unusual_furniture.common.item.TwoStepPlacementBlockItem;
import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
//? if <1.20.5 {
/*import net.to0pa.unusual_furniture.common.backport.LegacyBlockUse;
*///?}

/** Column lamp (base, pole, shade): switched from the shade, broken together, drops one lamp. */
public class TableLampBlock extends Block implements IToggleableLamp, ITwoStepPlaceableBlock, SimpleWaterloggedBlock {

	public static final EnumProperty<FloorLampProperty> SHAPE = EnumProperty.create("shape", FloorLampProperty.class);
	public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
	private static final Map<FloorLampProperty, VoxelShape> SHAPE_MAP = Map.of(
			FloorLampProperty.SINGLE, Shapes.or(
					box(5.0F, 0.0F, 5.0F, 11.0F, 1.0F, 11.0F),
					box(6.0F, 15.0F, 6.0F, 10.0F, 16.0F, 10.0F),
					box(7.0F, 1.0F, 7.0F, 9.0F, 10.0F, 9.0F),
					box(3.0F, 7.0F, 3.0F, 13.0F, 15.0F, 13.0F)
			).optimize(),
			FloorLampProperty.TOP, Shapes.or(
					box(6.0F, 15.0F, 6.0F, 10.0F, 16.0F, 10.0F),
					box(7.0F, 0.0F, 7.0F, 9.0F, 10.0F, 9.0F),
					box(3.0F, 7.0F, 3.0F, 13.0F, 15.0F, 13.0F)
			).optimize(),
			FloorLampProperty.BOTTOM, Shapes.or(
					box(7.0F, 0.0F, 7.0F, 9.0F, 16.0F, 9.0F),
					box(5.0F, 0.0F, 5.0F, 11.0F, 1.0F, 11.0F)
			).optimize(),
			FloorLampProperty.MIDDLE, box(7.0F, 0.0F, 7.0F, 9.0F, 16.0F, 9.0F)
	);

	public TableLampBlock(Properties properties) {
		super(properties.lightLevel(state ->
				state.getValue(LIT) && hasShade(state) ? 15 : 0
		));
		registerDefaultState(defaultBlockState()
				.setValue(SHAPE, FloorLampProperty.SINGLE)
				.setValue(LIT, false)
				.setValue(REDSTONE_MODE, false)
				.setValue(PLACING, false)
				.setValue(WATERLOGGED, false));
	}

	@Override
	public void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(SHAPE, LIT, REDSTONE_MODE, PLACING, WATERLOGGED);
	}

	@Override
	public FluidState getFluidState(BlockState state) {
		return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
	}

	public static boolean hasShade(BlockState state) {
		FloorLampProperty shape = state.getValue(SHAPE);
		return shape == FloorLampProperty.SINGLE || shape == FloorLampProperty.TOP;
	}

	public BlockPos getBase(BlockGetter level, BlockPos pos) {
		BlockPos.MutableBlockPos cursor = pos.mutable();
		while (level.getBlockState(cursor.below()).is(this)) {
			cursor.move(Direction.DOWN);
		}
		return cursor.immutable();
	}

	/** Bottom to top. */
	public List<BlockPos> getColumn(BlockGetter level, BlockPos pos) {
		List<BlockPos> column = new ArrayList<>();
		BlockPos.MutableBlockPos cursor = getBase(level, pos).mutable();
		while (level.getBlockState(cursor).is(this)) {
			column.add(cursor.immutable());
			cursor.move(Direction.UP);
		}
		return column;
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE_MAP.get(state.getValue(SHAPE));
	}

	@Override
	public BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor world, BlockPos currentPos, BlockPos facingPos) {
		if (state.getValue(WATERLOGGED)) {
			world.scheduleTick(currentPos, Fluids.WATER, Fluids.WATER.getTickDelay(world));
		}
		FloorLampProperty type = state.getValue(SHAPE);

		if (!state.getValue(PLACING)) {
			if ((facing == Direction.UP && (type == FloorLampProperty.BOTTOM || type == FloorLampProperty.MIDDLE) && !facingState.is(this))
					|| (facing == Direction.DOWN && (type == FloorLampProperty.TOP || type == FloorLampProperty.MIDDLE) && !facingState.is(this))) {
				return Blocks.AIR.defaultBlockState();
			}
			return state;
		}

		if (facing == Direction.UP) {
			if (facingState.is(this)) {
				BlockState below = world.getBlockState(currentPos.below());
				return state.setValue(SHAPE, below.is(this) ? FloorLampProperty.MIDDLE : FloorLampProperty.BOTTOM);
			} else if (type == FloorLampProperty.BOTTOM || type == FloorLampProperty.MIDDLE) {
				BlockState below = world.getBlockState(currentPos.below());
				return state.setValue(
						SHAPE,
						below.is(this) ? FloorLampProperty.TOP : FloorLampProperty.SINGLE
				);
			}
		}

		if (facing == Direction.DOWN) {
			if (facingState.is(this)) {
				BlockState above = world.getBlockState(currentPos.above());
				return state.setValue(SHAPE, above.is(this) ? FloorLampProperty.MIDDLE : FloorLampProperty.TOP);
			} else if (type == FloorLampProperty.TOP || type == FloorLampProperty.MIDDLE) {
				BlockState above = world.getBlockState(currentPos.above());
				return state.setValue(
						SHAPE,
						above.is(this) ? FloorLampProperty.BOTTOM : FloorLampProperty.SINGLE
				);
			}
		}

		return state;
	}

	@Override
	public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
		BlockPos pos = context.getClickedPos();
		LevelAccessor level = context.getLevel();

		boolean hasLampAbove = level.getBlockState(pos.above()).is(this);
		boolean hasLampBelow = level.getBlockState(pos.below()).is(this);

		FloorLampProperty type;
		if (hasLampAbove && hasLampBelow) {
			type = FloorLampProperty.MIDDLE;
		} else if (hasLampAbove) {
			type = FloorLampProperty.BOTTOM;
		} else if (hasLampBelow) {
			type = FloorLampProperty.TOP;
		} else {
			type = FloorLampProperty.SINGLE;
		}

		BlockState state = super.getStateForPlacement(context);
		if (state == null) return null;
		boolean waterlogged = level.getFluidState(pos).getType() == Fluids.WATER;
		return state.setValue(SHAPE, type).setValue(WATERLOGGED, waterlogged);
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
		// Clicking a lamp being placed confirms it
		if (TwoStepPlacementBlockItem.isPlacing(stack)) {
			return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
		}
		return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
	}

	//? if >=1.20.5 {
	@Override
	//?}
	public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		// Only the shade is a switch, and not while mid-placement
		if (state.getValue(PLACING) || !hasShade(state)) return InteractionResult.PASS;
		return toggle(state, level, pos, player);
	}

	@Override
	public void setLit(Level level, BlockPos pos, BlockState state, boolean lit) {
		for (BlockPos part : getColumn(level, pos)) {
			BlockState partState = level.getBlockState(part);
			level.setBlock(part, partState.setValue(LIT, lit), Block.UPDATE_ALL);
		}
	}

	@Override
	public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
		updateFromRedstone(state, level, pos);
		super.neighborChanged(state, level, pos, block, fromPos, isMoving);
	}

	@Override
	//? if >=1.20.5 {
	public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
	//?} else {
	/*public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
	*///?}
		if (!level.isClientSide) {
			// Bottom/single owns the drop; other parts drop nothing
			for (BlockPos part : getColumn(level, pos)) {
				if (!part.equals(pos)) {
					BlockState partState = level.getBlockState(part);
					if (!player.isCreative() && !partState.getValue(PLACING) && partState.getValue(SHAPE) == FloorLampProperty.BOTTOM) {
						level.destroyBlock(part, true, player);
					} else {
						level.setBlock(part, partState.getFluidState().createLegacyBlock(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
						level.levelEvent(player, 2001, part, Block.getId(partState));
					}
				}
			}
		}
		//? if >=1.20.5 {
		return super.playerWillDestroy(level, pos, state, player);
		//?} else {
		/*super.playerWillDestroy(level, pos, state, player);
		*///?}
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
	public BlockPos getPlacingOrigin(BlockGetter level, BlockPos pos) {
		return getBase(level, pos);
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
}

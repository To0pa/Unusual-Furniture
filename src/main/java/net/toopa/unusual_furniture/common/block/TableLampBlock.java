package net.toopa.unusual_furniture.common.block;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import net.toopa.unusual_furniture.common.block.properties.FloorLampProperty;
import net.toopa.unusual_furniture.common.item.TableLampBlockItem;
import net.toopa.unusual_furniture.common.item.TwoStepPlacementBlockItem;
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
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Column lamp (base, pole, shade): switched from the shade, broken together, drops one lamp. */
public class TableLampBlock extends Block implements IToggleableLamp, ITwoStepPlaceableBlock {

	public static final EnumProperty<FloorLampProperty> SHAPE = EnumProperty.create("shape", FloorLampProperty.class);
	private static final Map<FloorLampProperty, VoxelShape> SHAPE_MAP = Map.of(
			FloorLampProperty.SINGLE, Shapes.or(
					box(5.0F, 0.0F, 5.0F, 11.0F, 1.0F, 11.0F),
					box(6.0F, 15.0F, 6.0F, 10.0F, 16.0F, 10.0F),
					box(7.0F, 1.0F, 7.0F, 9.0F, 10.0F, 9.0F),
					box(3.0F, 7.0F, 3.0F, 13.0F, 15.0F, 13.0F),
					box(6.0F, 9.0F, 6.0F, 10.0F, 13.0F, 10.0F),
					box(3.0F, 7.0F, 3.0F, 13.0F, 15.0F, 13.0F)
			),
			FloorLampProperty.TOP, Shapes.or(
					box(6.0F, 15.0F, 6.0F, 10.0F, 16.0F, 10.0F),
					box(7.0F, 0.0F, 7.0F, 9.0F, 10.0F, 9.0F),
					box(3.0F, 7.0F, 3.0F, 13.0F, 15.0F, 13.0F),
					box(6.0F, 9.0F, 6.0F, 10.0F, 13.0F, 10.0F),
					box(3.0F, 7.0F, 3.0F, 13.0F, 15.0F, 13.0F)
			),
			FloorLampProperty.BOTTOM, Shapes.or(
					box(7.0F, 0.0F, 7.0F, 9.0F, 16.0F, 9.0F),
					box(5.0F, 0.0F, 5.0F, 11.0F, 1.0F, 11.0F)
			),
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
				.setValue(PLACING, false));
	}

	@Override
	public void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(SHAPE, LIT, REDSTONE_MODE, PLACING);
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
		if (facing == Direction.DOWN && !state.canSurvive(world, currentPos)) {
			return Blocks.AIR.defaultBlockState();
		}

		FloorLampProperty type = state.getValue(SHAPE);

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

		boolean hasPlantAbove = level.getBlockState(pos.above()).is(this);
		boolean hasPlantBelow = level.getBlockState(pos.below()).is(this);

		FloorLampProperty type;
		if (hasPlantAbove && hasPlantBelow) {
			type = FloorLampProperty.MIDDLE;
		} else if (hasPlantAbove) {
			type = FloorLampProperty.BOTTOM;
		} else if (hasPlantBelow) {
			type = FloorLampProperty.TOP;
		} else {
			type = FloorLampProperty.SINGLE;
		}

		BlockState state = super.getStateForPlacement(context);
		if (state == null) return null;
		return state.setValue(SHAPE, type);
	}

	//? if <1.20.5 {
	/*@Override
	public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, net.minecraft.world.InteractionHand hand, BlockHitResult hit) {
		return net.toopa.unusual_furniture.common.backport.LegacyBlockUse.use(state, level, pos, player, hand, hit, this::useItemOn, this::useWithoutItem);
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
		// Only the shade is a switch
		if (!hasShade(state)) return InteractionResult.PASS;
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
			// Only the broken block drops the lamp
			for (BlockPos part : getColumn(level, pos)) {
				if (!part.equals(pos)) {
					level.destroyBlock(part, false, player);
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
	/*public void appendHoverText(ItemStack itemstack, net.minecraft.world.level.@org.jspecify.annotations.Nullable BlockGetter context, List<Component> list, TooltipFlag flag) {
	*///?}
		super.appendHoverText(itemstack, context, list, flag);
		list.add(Component.translatable(this.getDescriptionId() + ".description_0"));
	}
}

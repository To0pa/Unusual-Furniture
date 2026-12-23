package net.to0pa.unusual_furniture.common.block;

import net.to0pa.unusual_furniture.common.item.TwoStepPlacementBlockItem;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * Block side of {@link TwoStepPlacementBlockItem}: has {@link #PLACING} until confirmed and drops nothing meanwhile.
 * Add {@link #PLACING} to the state; call {@link #schedulePlacingCheck} from {@code onPlace}, {@link #checkPlacing} from {@code tick}.
 */
public interface ITwoStepPlaceableBlock {

	BooleanProperty PLACING = BooleanProperty.create("placing");
	int PLACING_CHECK_DELAY = 20;

	default BlockPos getPlacingOrigin(BlockGetter level, BlockPos pos) {
		return pos;
	}

	default boolean isPartOf(BlockGetter level, BlockPos pos, BlockPos origin) {
		return getPlacingOrigin(level, pos).equals(origin);
	}

	static boolean isPlacing(BlockState state) {
		return state.hasProperty(PLACING) && state.getValue(PLACING);
	}

	default void schedulePlacingCheck(BlockState state, Level level, BlockPos pos) {
		Block block = (Block) this;
		if (isPlacing(state) && !level.isClientSide() && !level.getBlockTicks().hasScheduledTick(pos, block)) {
			level.scheduleTick(pos, block, PLACING_CHECK_DELAY);
		}
	}

	/** Removes a block left mid-placement (player left, item dropped...). */
	default void checkPlacing(BlockState state, ServerLevel level, BlockPos pos) {
		if (!isPlacing(state)) return;

		boolean stillPlacing = false;
		for (ServerPlayer player : level.players()) {
			if (isPlacedBy(level, pos, player.getMainHandItem()) || isPlacedBy(level, pos, player.getOffhandItem())) {
				stillPlacing = true;
				break;
			}
		}
		if (stillPlacing) {
			level.scheduleTick(pos, (Block) this, PLACING_CHECK_DELAY);
		} else {
			level.setBlock(pos, level.getFluidState(pos).createLegacyBlock(), Block.UPDATE_ALL);
		}
	}

	private boolean isPlacedBy(Level level, BlockPos pos, ItemStack stack) {
		if (!(stack.getItem() instanceof BlockItem blockItem) || blockItem.getBlock() != this) {
			return false;
		}
		if (!TwoStepPlacementBlockItem.isPendingInLevel(stack, level)) {
			return false;
		}
		return TwoStepPlacementBlockItem.getPendingPos(stack)
				.filter(origin -> isPartOf(level, pos, origin))
				.isPresent();
	}
}

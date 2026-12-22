package net.to0pa.unusual_furniture.common.backport;

//? if <1.20.5 {
/*import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

// Before 1.20.5 a block has a single use method. Blocks written against the 1.20.5 split
// (useItemOn, then useWithoutItem) forward their legacy use to this, which follows vanilla's order.
public final class LegacyBlockUse {

	private LegacyBlockUse() {
	}

	public static InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit,
										@Nullable ItemUse itemUse, @Nullable NoItemUse noItemUse) {
		if (itemUse != null) {
			ItemStack stack = player.getItemInHand(hand);
			ItemInteractionResult result = itemUse.useItemOn(stack, state, level, pos, player, hand, hit);
			if (result != ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION) {
				return result.result();
			}
		}
		if (noItemUse != null && hand == InteractionHand.MAIN_HAND) {
			return noItemUse.useWithoutItem(state, level, pos, player, hit);
		}
		return InteractionResult.PASS;
	}

	@FunctionalInterface
	public interface ItemUse {
		ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit);
	}

	@FunctionalInterface
	public interface NoItemUse {
		InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit);
	}
}
*///?}

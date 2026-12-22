package net.toopa.unusual_furniture.common.item;

import java.util.Optional;
import java.util.ArrayList;
import java.util.List;

import net.toopa.unusual_furniture.common.block.AbstractFloorLampDecorationBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Two-click floor lamp decoration: scrolling changes the number of arms. */
public class FloorLampDecorationBlockItem extends TwoStepPlacementBlockItem {

	public static final Component SCROLL_HINT = Component.translatable("gui.unusual_furniture.placing.arms");
	private static final int ARM_OPTIONS = AbstractFloorLampDecorationBlock.MAX_NUMBER_OF_ARMS + 1;

	public FloorLampDecorationBlockItem(Block block, Properties properties) {
		super(block, properties);
	}

	@Override
	protected List<BlockPos> getPlacingParts(Level level, BlockPos origin) {
		// Only the decoration carries PLACING, not its arms
		return List.of(origin);
	}

	@Override
	public boolean usesScroll() {
		return true;
	}

	@Override
	public List<Component> getPlacingHints(Player player, ItemStack stack) {
		List<Component> hints = new ArrayList<>();
		hints.add(SCROLL_HINT);
		hints.addAll(super.getPlacingHints(player, stack));
		return hints;
	}

	@Override
	public void onScroll(ServerPlayer player, ItemStack stack, int direction) {
		Optional<BlockPos> pending = getPendingPos(stack);
		if (pending.isEmpty() || direction == 0) return;
		BlockPos origin = pending.get();

		Level level = player.level();
		BlockState state = level.getBlockState(origin);
		if (!isPlacingBlock(state) || !(state.getBlock() instanceof AbstractFloorLampDecorationBlock decoration)) return;

		int arms = state.getValue(AbstractFloorLampDecorationBlock.NUMBER_OF_ARMS);
		int step = Integer.signum(direction);
		for (int i = 1; i < ARM_OPTIONS; i++) {
			int next = Mth.positiveModulo(arms + step * i, ARM_OPTIONS);
			if (decoration.setArms(level, origin, state, next)) {
				level.playSound(null, origin, SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 0.6F, 1.2F);
				return;
			}
		}
	}
}

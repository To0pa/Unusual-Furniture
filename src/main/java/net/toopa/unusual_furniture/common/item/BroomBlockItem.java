package net.toopa.unusual_furniture.common.item;

import java.util.Optional;
import java.util.ArrayList;
import java.util.List;

import net.toopa.unusual_furniture.common.block.BroomBlock;
import net.toopa.unusual_furniture.common.block.properties.BroomProperty;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;

/** Two-click broom and rake: scrolling changes the position (standing, leaning, laying). */
public class BroomBlockItem extends TwoStepPlacementBlockItem {

	public static final Component SCROLL_HINT = Component.translatable("gui.unusual_furniture.placing.position");
	private static final BroomProperty[] POSITIONS = BroomProperty.values();

	public BroomBlockItem(Block block, Properties properties) {
		super(block, properties);
	}

	@Override
	protected List<BlockPos> getPlacingParts(Level level, BlockPos origin) {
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
		if (!isPlacingBlock(state)) return;

		int current = state.getValue(BroomBlock.PLACEMENT).ordinal();
		BroomProperty next = POSITIONS[Mth.positiveModulo(current + Integer.signum(direction), POSITIONS.length)];
		BlockState newState = state.setValue(BroomBlock.PLACEMENT, next);
		level.setBlock(origin, newState, Block.UPDATE_CLIENTS);
		SoundType sound = newState.getSoundType();
		level.playSound(null, origin, sound.getPlaceSound(), SoundSource.BLOCKS, (sound.getVolume() + 1.0F) / 4.0F, sound.getPitch() * 1.2F);
	}
}

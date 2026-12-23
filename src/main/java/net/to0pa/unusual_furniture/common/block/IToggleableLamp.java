package net.to0pa.unusual_furniture.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** Lamp switched by click or redstone. Add {@link #LIT} and {@link #REDSTONE_MODE} to the state. */
public interface IToggleableLamp {

	BooleanProperty LIT = BlockStateProperties.LIT;
	BooleanProperty REDSTONE_MODE = BooleanProperty.create("redstone_mode");

	/** Call from {@code useWithoutItem}. */
	default InteractionResult toggle(BlockState state, Level level, BlockPos pos, Player player) {
		if (state.getValue(REDSTONE_MODE)) return InteractionResult.PASS;

		boolean nextLit = !state.getValue(LIT);
		if (!level.isClientSide()) {
			setLit(level, pos, state, nextLit);
		}
		playToggleSound(level, player, pos, nextLit);
		return InteractionResult.sidedSuccess(level.isClientSide());
	}

	/** Call from {@code neighborChanged}. */
	default void updateFromRedstone(BlockState state, Level level, BlockPos pos) {
		if (level.isClientSide() || !state.getValue(REDSTONE_MODE)) return;

		boolean powered = level.hasNeighborSignal(pos);
		if (state.getValue(LIT) != powered) {
			setLit(level, pos, state, powered);
		}
	}

	/** Multi-block lamps override this to switch every part. */
	default void setLit(Level level, BlockPos pos, BlockState state, boolean lit) {
		level.setBlock(pos, state.setValue(LIT, lit), Block.UPDATE_ALL);
	}

	default SoundEvent getToggleSound() {
		return SoundEvents.WOODEN_BUTTON_CLICK_ON;
	}

	default void playToggleSound(Level level, Player player, BlockPos pos, boolean lit) {
		level.playSound(player, pos, getToggleSound(), SoundSource.BLOCKS, 1F, lit ? 3F : 2F);
	}
}

package net.toopa.unusual_furniture.mixin;

import net.toopa.unusual_furniture.common.frost.Frost;
import net.toopa.unusual_furniture.common.tablecloth.Tablecloth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

@Mixin(ServerLevel.class)
public class ServerLevelMixin {

	/** Frost goes with its block: breaking or replacing the block removes it, a state change like opening a door doesn't. */
	@Inject(method = "onBlockStateChange", at = @At("HEAD"))
	private void unusual_furniture$removeFrost(BlockPos pos, BlockState oldState, BlockState newState, CallbackInfo ci) {
		if (!oldState.is(newState.getBlock())) {
			Frost.remove((ServerLevel) (Object) this, pos);
		}
	}

	/** A tablecloth falls off when its table is broken or replaced. */
	@Inject(method = "onBlockStateChange", at = @At("HEAD"))
	private void unusual_furniture$dropTablecloth(BlockPos pos, BlockState oldState, BlockState newState, CallbackInfo ci) {
		if (!oldState.is(newState.getBlock())) {
			Tablecloth.removeAndDrop((ServerLevel) (Object) this, pos);
		}
	}
}

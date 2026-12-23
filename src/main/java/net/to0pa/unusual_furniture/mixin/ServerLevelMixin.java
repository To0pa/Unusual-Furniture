package net.to0pa.unusual_furniture.mixin;

import net.to0pa.unusual_furniture.common.cloth.Cloth;
import net.to0pa.unusual_furniture.common.frost.Frost;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

@Mixin(ServerLevel.class)
class ServerLevelMixin {

	/** Frost and cloths go with their block: breaking or replacing removes them, a state change like opening a door doesn't. */
	//? if <26.1 {
	@Inject(method = "onBlockStateChange", at = @At("HEAD"))
	//?} else {
	/*@Inject(method = "updatePOIOnBlockStateChange", at = @At("HEAD"))
	*///?}
	private void unusual_furniture$onBlockReplaced(BlockPos pos, BlockState oldState, BlockState newState, CallbackInfo ci) {
		if (!oldState.is(newState.getBlock())) {
			ServerLevel level = (ServerLevel) (Object) this;
			Frost.remove(level, pos);
			Cloth.removeAndDrop(level, pos);
		}
	}
}

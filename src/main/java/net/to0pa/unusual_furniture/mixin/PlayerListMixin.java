package net.to0pa.unusual_furniture.mixin;

import net.to0pa.unusual_furniture.common.cloth.Cloth;
import net.to0pa.unusual_furniture.common.frost.Frost;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;

@Mixin(PlayerList.class)
class PlayerListMixin {

	/** Vanilla sends the level's info when a player joins, respawns or changes dimension: send its frost and cloths too. */
	@Inject(method = "sendLevelInfo", at = @At("TAIL"))
	private void unusual_furniture$syncOverlays(ServerPlayer player, ServerLevel level, CallbackInfo ci) {
		Frost.syncTo(player, level);
		Cloth.syncTo(player, level);
	}
}

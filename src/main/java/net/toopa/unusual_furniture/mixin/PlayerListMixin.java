package net.toopa.unusual_furniture.mixin;

import net.toopa.unusual_furniture.common.frost.Frost;
import net.toopa.unusual_furniture.common.tablecloth.Tablecloth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;

@Mixin(PlayerList.class)
public class PlayerListMixin {

	/** Vanilla sends the level's info when a player joins, respawns or changes dimension: send its frost too. */
	@Inject(method = "sendLevelInfo", at = @At("TAIL"))
	private void unusual_furniture$syncFrost(ServerPlayer player, ServerLevel level, CallbackInfo ci) {
		Frost.syncTo(player, level);
	}

	/** Tablecloths are sent the same way. */
	@Inject(method = "sendLevelInfo", at = @At("TAIL"))
	private void unusual_furniture$syncTablecloths(ServerPlayer player, ServerLevel level, CallbackInfo ci) {
		Tablecloth.syncTo(player, level);
	}
}

package net.to0pa.unusual_furniture.client.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;

import net.to0pa.unusual_furniture.client.PlacingHintOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.client.MouseHandler;
import net.minecraft.world.entity.player.Inventory;

/** Scrolling while placing adjusts the placement instead of the hotbar slot. */
@Mixin(MouseHandler.class)
abstract class MouseHandlerMixin {

	@WrapWithCondition(method = "onScroll", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Inventory;swapPaint(D)V"))
	private boolean unusual_furniture$scrollWhilePlacing(Inventory inventory, double direction) {
		return !PlacingHintOverlay.onScroll((int) Math.signum(direction));
	}
}

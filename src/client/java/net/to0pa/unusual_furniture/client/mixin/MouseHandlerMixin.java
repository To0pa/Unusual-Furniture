package net.to0pa.unusual_furniture.client.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.kikugie.fletching_table.mixin.MixinEnvironment;
import net.to0pa.unusual_furniture.client.PlacingHintOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.client.MouseHandler;
import net.minecraft.world.entity.player.Inventory;
//? if >=26.1 {
/*import com.llamalad7.mixinextras.sugar.Local;
import org.joml.Vector2i;
*///?}

/** Scrolling while placing adjusts the placement instead of the hotbar slot. */
@MixinEnvironment(type = MixinEnvironment.Env.CLIENT)
@Mixin(MouseHandler.class)
abstract class MouseHandlerMixin {

	//? if <26.1 {
	@WrapWithCondition(method = "onScroll", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Inventory;swapPaint(D)V"))
	private boolean unusual_furniture$scrollWhilePlacing(Inventory inventory, double direction) {
		return !PlacingHintOverlay.onScroll((int) Math.signum(direction));
	}
	//?} else {
	/*@WrapWithCondition(method = "onScroll", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Inventory;setSelectedSlot(I)V"))
	private boolean unusual_furniture$scrollWhilePlacing(Inventory inventory, int slot, @Local Vector2i wheel) {
		return !PlacingHintOverlay.onScroll(Integer.signum(wheel.y == 0 ? -wheel.x : wheel.y));
	}
	*///?}
}

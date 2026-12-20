package net.toopa.unusual_furniture.client;

import java.util.List;

import net.toopa.unusual_furniture.common.UnusualFurniture;
import net.toopa.unusual_furniture.common.item.TwoStepPlacementBlockItem;
import net.toopa.unusual_furniture.common.network.PlacingScrollPayload;
import net.toopa.unusual_furniture.CommonAbstraction;
import org.jspecify.annotations.Nullable;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Client side of {@link TwoStepPlacementBlockItem}: crosshair hints and scroll handling. */
public final class PlacingHintOverlay {

	public static final ResourceLocation ID = UnusualFurniture.id("placing_hints");

	private PlacingHintOverlay() {
	}

	private static @Nullable ItemStack getPlacingStack(Player player) {
		for (ItemStack stack : new ItemStack[]{player.getMainHandItem(), player.getOffhandItem()}) {
			if (stack.getItem() instanceof TwoStepPlacementBlockItem && TwoStepPlacementBlockItem.isPlacing(stack)) {
				return stack;
			}
		}
		return null;
	}

	public static void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.options.hideGui) return;

		ItemStack stack = getPlacingStack(mc.player);
		if (stack == null || !(stack.getItem() instanceof TwoStepPlacementBlockItem item)) return;

		List<Component> hints = item.getPlacingHints(mc.player, stack);
		int y = graphics.guiHeight() / 2 + 12;
		for (Component hint : hints) {
			graphics.drawCenteredString(mc.font, hint, graphics.guiWidth() / 2, y, 0xFFFFFF);
			y += mc.font.lineHeight + 2;
		}
	}

	/** @return true if the scroll was used (the hotbar must not change slot) */
	public static boolean onScroll(int direction) {
		Player player = Minecraft.getInstance().player;
		if (player == null || direction == 0) return false;

		ItemStack stack = getPlacingStack(player);
		if (stack == null || !(stack.getItem() instanceof TwoStepPlacementBlockItem item) || !item.usesScroll()) return false;

		CommonAbstraction.INSTANCE.sendToServer(new PlacingScrollPayload(direction));
		return true;
	}
}

package net.to0pa.unusual_furniture.client;

import java.util.List;
import java.util.Optional;

import net.to0pa.unusual_furniture.UnusualFurniture;
import net.to0pa.unusual_furniture.common.item.TwoStepPlacementBlockItem;
import net.to0pa.unusual_furniture.common.network.PlacingScrollPayload;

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

	private static Optional<ItemStack> findPlacingStack(Player player) {
		ItemStack main = player.getMainHandItem();
		if (isPlacing(main)) {
			return Optional.of(main);
		}
		ItemStack off = player.getOffhandItem();
		if (isPlacing(off)) {
			return Optional.of(off);
		}
		return Optional.empty();
	}

	private static boolean isPlacing(ItemStack stack) {
		return stack.getItem() instanceof TwoStepPlacementBlockItem && TwoStepPlacementBlockItem.isPlacing(stack);
	}

	private static boolean hasScrollablePlacingStack(Player player) {
		return isScrollablePlacing(player.getMainHandItem()) || isScrollablePlacing(player.getOffhandItem());
	}

	private static boolean isScrollablePlacing(ItemStack stack) {
		return stack.getItem() instanceof TwoStepPlacementBlockItem item
				&& TwoStepPlacementBlockItem.isPlacing(stack)
				&& item.usesScroll();
	}

	public static void render(GuiGraphics graphics) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.options.hideGui || mc.screen != null) return;

		Optional<ItemStack> placing = findPlacingStack(mc.player);
		if (placing.isEmpty() || !(placing.get().getItem() instanceof TwoStepPlacementBlockItem item)) return;

		List<Component> hints = item.getPlacingHints(mc.player, placing.get());
		int y = graphics.guiHeight() / 2 + 12;
		for (Component hint : hints) {
			graphics.drawCenteredString(mc.font, hint, graphics.guiWidth() / 2, y, 0xFFFFFFFF);
			y += mc.font.lineHeight + 2;
		}
	}

	/** @return true if the scroll was used (the hotbar must not change slot) */
	public static boolean onScroll(int direction) {
		Player player = Minecraft.getInstance().player;
		if (player == null || direction == 0) return false;

		if (!hasScrollablePlacingStack(player)) return false;

		ClientAbstraction.INSTANCE.sendToServer(new PlacingScrollPayload(direction));
		return true;
	}
}

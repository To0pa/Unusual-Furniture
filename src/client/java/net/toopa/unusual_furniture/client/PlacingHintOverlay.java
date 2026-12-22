package net.toopa.unusual_furniture.client;

import java.util.stream.Stream;
import java.util.Optional;
import java.util.List;

import net.toopa.unusual_furniture.UnusualFurniture;
import net.toopa.unusual_furniture.common.item.TwoStepPlacementBlockItem;
import net.toopa.unusual_furniture.common.network.PlacingScrollPayload;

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

	private static Optional<ItemStack> getPlacingStack(Player player) {
		return Stream.of(player.getMainHandItem(), player.getOffhandItem())
				.filter(stack -> stack.getItem() instanceof TwoStepPlacementBlockItem && TwoStepPlacementBlockItem.isPlacing(stack))
				.findFirst();
	}

	public static void render(GuiGraphics graphics) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.options.hideGui) return;

		Optional<ItemStack> placing = getPlacingStack(mc.player);
		if (placing.isEmpty() || !(placing.get().getItem() instanceof TwoStepPlacementBlockItem item)) return;

		List<Component> hints = item.getPlacingHints(mc.player, placing.get());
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

		Optional<ItemStack> placing = getPlacingStack(player);
		if (placing.isEmpty() || !(placing.get().getItem() instanceof TwoStepPlacementBlockItem item) || !item.usesScroll()) return false;

		ClientAbstraction.INSTANCE.sendToServer(new PlacingScrollPayload(direction));
		return true;
	}
}

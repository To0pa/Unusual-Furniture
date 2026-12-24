package net.to0pa.unusual_furniture.client;

import java.util.List;
import java.util.Optional;

import net.to0pa.unusual_furniture.UnusualFurniture;
import net.to0pa.unusual_furniture.client.UFCreativeFilter.Option;
import org.jspecify.annotations.Nullable;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

//? if <26.1 {
import net.minecraft.Util;
//?} else {
/*import net.minecraft.util.Util;
*///?}

/**
 * The wood and dye filters at the bottom left of the creative inventory: a strip with one slot per filter,
 * which loops through the selected variants, and the popup where they are selected.
 */
public final class UFCreativeFilterPanel {

	private UFCreativeFilterPanel() {}

	private static final ResourceLocation STRIP_SPRITE = UnusualFurniture.id("creative_filter/strip");
	private static final ResourceLocation ACTIVE_SLOT_SPRITE = UnusualFurniture.id("creative_group/open");
	private static final ResourceLocation POPUP_LEFT_SPRITE = UnusualFurniture.id("creative_filter/popup_left");
	private static final ResourceLocation POPUP_COLUMN_SPRITE = UnusualFurniture.id("creative_filter/popup_column");
	private static final ResourceLocation POPUP_RIGHT_SPRITE = UnusualFurniture.id("creative_filter/popup_right");
	private static final ResourceLocation POPUP_ARROW_SPRITE = UnusualFurniture.id("creative_filter/popup_arrow");
	private static final ResourceLocation ALL_SPRITE = UnusualFurniture.id("creative_filter/all");
	private static final ResourceLocation CLEAR_SPRITE = UnusualFurniture.id("creative_filter/clear");

	private static final int SLOT_SIZE = 18;
	private static final int BORDER = 7;

	private static final int STRIP_X_OFFSET = -58;
	// The bottom of the strip is level with the bottom of the inventory
	private static final int STRIP_Y_OFFSET = 104;
	private static final int STRIP_WIDTH = 54;
	private static final int STRIP_HEIGHT = 32;
	private static final int STRIP_SLOT_SPACING = 22;

	private static final int POPUP_HEIGHT = 59;
	private static final int POPUP_ROWS = 2;
	private static final int SCREEN_MARGIN = 2;
	private static final int ARROW_WIDTH = 11;
	private static final int ARROW_HEIGHT = 9;
	// The arrow starts inside the bottom border of the popup, to open it
	private static final int ARROW_Y = 56;
	private static final int BUTTON_Y = 45;
	private static final int BUTTON_HEIGHT = 9;
	private static final int BUTTON_SPACING = 3;
	private static final int ALL_WIDTH = 21;
	private static final int CLEAR_WIDTH = 33;

	private static final int UNSELECTED_OVERLAY = 0xB08B8B8B;
	private static final int HOVER_OVERLAY = 0x80FFFFFF;
	private static final long PREVIEW_MILLIS = 1000L;

	private static @Nullable UFCreativeFilter openFilter;

	public enum ClickResult {
		/** The click was not on the panel. */
		OUTSIDE,
		/** The click was on the panel, but the shown items stay the same. */
		HANDLED,
		/** The click changed which items are shown. */
		FILTER_CHANGED
	}

	private record Area(int x, int y, int width, int height) {
		boolean contains(double mouseX, double mouseY) {
			return mouseX >= this.x && mouseX < this.x + this.width && mouseY >= this.y && mouseY < this.y + this.height;
		}

		void blit(GuiGraphics graphics, ResourceLocation sprite) {
			UFGuiSprites.blit(graphics, sprite, this.x, this.y, this.width, this.height);
		}

		void fillInside(GuiGraphics graphics, int color) {
			graphics.fill(this.x + 1, this.y + 1, this.x + this.width - 1, this.y + this.height - 1, color);
		}
	}

	public static void closePopup() {
		openFilter = null;
	}

	public static boolean isOver(int leftPos, int topPos, double mouseX, double mouseY) {
		return stripArea(leftPos, topPos).contains(mouseX, mouseY)
				|| openFilter != null && popupArea(openFilter, leftPos, topPos).contains(mouseX, mouseY);
	}

	/**
	 * Handles a left click. The popup is above everything else, and closes when the click is outside of the panel.
	 */
	public static ClickResult click(int leftPos, int topPos, double mouseX, double mouseY) {
		if (!isOver(leftPos, topPos, mouseX, mouseY)) {
			closePopup();
			return ClickResult.OUTSIDE;
		}
		if (openFilter != null && popupArea(openFilter, leftPos, topPos).contains(mouseX, mouseY)) {
			return clickPopup(openFilter, popupArea(openFilter, leftPos, topPos), mouseX, mouseY);
		}
		filterAt(leftPos, topPos, mouseX, mouseY).ifPresent(filter -> {
			openFilter = filter == openFilter ? null : filter;
			playClickSound();
		});
		return ClickResult.HANDLED;
	}

	private static ClickResult clickPopup(UFCreativeFilter filter, Area popup, double mouseX, double mouseY) {
		Optional<Option> option = optionAt(filter, popup, mouseX, mouseY);
		if (option.isPresent()) {
			filter.toggle(option.get());
		} else if (allButton(popup).contains(mouseX, mouseY)) {
			filter.selectAll();
		} else if (clearButton(popup).contains(mouseX, mouseY)) {
			filter.clear();
		} else {
			return ClickResult.HANDLED;
		}
		playClickSound();
		return ClickResult.FILTER_CHANGED;
	}

	private static void playClickSound() {
		Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
	}

	private static Area stripArea(int leftPos, int topPos) {
		return new Area(leftPos + STRIP_X_OFFSET, topPos + STRIP_Y_OFFSET, STRIP_WIDTH, STRIP_HEIGHT);
	}

	private static Area stripSlot(UFCreativeFilter filter, int leftPos, int topPos) {
		Area strip = stripArea(leftPos, topPos);
		return new Area(strip.x() + BORDER + filter.ordinal() * STRIP_SLOT_SPACING, strip.y() + BORDER, SLOT_SIZE, SLOT_SIZE);
	}

	private static int columns(UFCreativeFilter filter) {
		return Mth.positiveCeilDiv(filter.options().size(), POPUP_ROWS);
	}

	private static Area popupArea(UFCreativeFilter filter, int leftPos, int topPos) {
		Area slot = stripSlot(filter, leftPos, topPos);
		int width = 2 * BORDER + columns(filter) * SLOT_SIZE;
		int x = Math.max(SCREEN_MARGIN, slot.x() + (SLOT_SIZE - width) / 2);
		// The bottom border of the popup covers the top border of the strip
		return new Area(x, stripArea(leftPos, topPos).y() + 1 - POPUP_HEIGHT, width, POPUP_HEIGHT);
	}

	private static Area optionSlot(UFCreativeFilter filter, Area popup, int index) {
		int columns = columns(filter);
		return new Area(popup.x() + BORDER + index % columns * SLOT_SIZE, popup.y() + BORDER + index / columns * SLOT_SIZE, SLOT_SIZE, SLOT_SIZE);
	}

	private static Area clearButton(Area popup) {
		return new Area(popup.x() + popup.width() - BORDER - CLEAR_WIDTH, popup.y() + BUTTON_Y, CLEAR_WIDTH, BUTTON_HEIGHT);
	}

	private static Area allButton(Area popup) {
		return new Area(clearButton(popup).x() - BUTTON_SPACING - ALL_WIDTH, popup.y() + BUTTON_Y, ALL_WIDTH, BUTTON_HEIGHT);
	}

	private static Optional<UFCreativeFilter> filterAt(int leftPos, int topPos, double mouseX, double mouseY) {
		for (UFCreativeFilter filter : UFCreativeFilter.values()) {
			if (stripSlot(filter, leftPos, topPos).contains(mouseX, mouseY)) {
				return Optional.of(filter);
			}
		}
		return Optional.empty();
	}

	private static Optional<Option> optionAt(UFCreativeFilter filter, Area popup, double mouseX, double mouseY) {
		List<Option> options = filter.options();
		for (int i = 0; i < options.size(); i++) {
			if (optionSlot(filter, popup, i).contains(mouseX, mouseY)) {
				return Optional.of(options.get(i));
			}
		}
		return Optional.empty();
	}

	public static void renderStrip(GuiGraphics graphics, int leftPos, int topPos, int mouseX, int mouseY) {
		stripArea(leftPos, topPos).blit(graphics, STRIP_SPRITE);
		for (UFCreativeFilter filter : UFCreativeFilter.values()) {
			Area slot = stripSlot(filter, leftPos, topPos);
			if (filter == openFilter) {
				slot.blit(graphics, ACTIVE_SLOT_SPRITE);
			}
			if (slot.contains(mouseX, mouseY)) {
				slot.fillInside(graphics, HOVER_OVERLAY);
			}
			List<Option> selected = filter.selected();
			if (!selected.isEmpty()) {
				int index = (int) (Util.getMillis() / PREVIEW_MILLIS % selected.size());
				renderIcon(graphics, selected.get(index).icon(), slot);
			}
		}
	}

	public static void renderPopup(GuiGraphics graphics, Font font, int leftPos, int topPos, int mouseX, int mouseY) {
		if (openFilter != null) {
			Area popup = popupArea(openFilter, leftPos, topPos);
			startLayer(graphics, 310.0F);
			renderPopupBackground(graphics, openFilter, popup, stripSlot(openFilter, leftPos, topPos), mouseX, mouseY);
			endLayer(graphics);
			// Items are drawn 150 above their layer: this keeps them between the popup and the tooltips (z=400)
			startLayer(graphics, 180.0F);
			for (int i = 0; i < openFilter.options().size(); i++) {
				renderIcon(graphics, openFilter.options().get(i).icon(), optionSlot(openFilter, popup, i));
			}
			endLayer(graphics);
			startLayer(graphics, 350.0F);
			renderPopupOverlays(graphics, openFilter, popup, mouseX, mouseY);
			endLayer(graphics);
		}
		renderTooltip(graphics, font, leftPos, topPos, mouseX, mouseY);
	}

	private static void renderPopupBackground(GuiGraphics graphics, UFCreativeFilter filter, Area popup, Area filterSlot, int mouseX, int mouseY) {
		new Area(popup.x(), popup.y(), BORDER, POPUP_HEIGHT).blit(graphics, POPUP_LEFT_SPRITE);
		for (int column = 0; column < columns(filter); column++) {
			new Area(popup.x() + BORDER + column * SLOT_SIZE, popup.y(), SLOT_SIZE, POPUP_HEIGHT).blit(graphics, POPUP_COLUMN_SPRITE);
		}
		new Area(popup.x() + popup.width() - BORDER, popup.y(), BORDER, POPUP_HEIGHT).blit(graphics, POPUP_RIGHT_SPRITE);
		new Area(filterSlot.x() + SLOT_SIZE / 2 - ARROW_WIDTH / 2, popup.y() + ARROW_Y, ARROW_WIDTH, ARROW_HEIGHT).blit(graphics, POPUP_ARROW_SPRITE);
		allButton(popup).blit(graphics, ALL_SPRITE);
		clearButton(popup).blit(graphics, CLEAR_SPRITE);
		// Behind the icons, so the selected ones do not look faded while hovered
		for (int i = 0; i < filter.options().size(); i++) {
			Area slot = optionSlot(filter, popup, i);
			if (slot.contains(mouseX, mouseY)) {
				slot.fillInside(graphics, HOVER_OVERLAY);
			}
		}
	}

	private static void renderPopupOverlays(GuiGraphics graphics, UFCreativeFilter filter, Area popup, int mouseX, int mouseY) {
		List<Option> options = filter.options();
		for (int i = 0; i < options.size(); i++) {
			if (!filter.isSelected(options.get(i))) {
				optionSlot(filter, popup, i).fillInside(graphics, UNSELECTED_OVERLAY);
			}
		}
		for (Area button : List.of(allButton(popup), clearButton(popup))) {
			if (button.contains(mouseX, mouseY)) {
				button.fillInside(graphics, HOVER_OVERLAY);
			}
		}
	}

	private static void renderTooltip(GuiGraphics graphics, Font font, int leftPos, int topPos, int mouseX, int mouseY) {
		if (openFilter != null) {
			UFCreativeFilter filter = openFilter;
			optionAt(filter, popupArea(filter, leftPos, topPos), mouseX, mouseY).ifPresent(option -> renderTooltip(
					graphics, font, option.name(),
					filter.isSelected(option) ? "gui.unusual_furniture.filter.hide" : "gui.unusual_furniture.filter.show",
					mouseX, mouseY
			));
		}
		filterAt(leftPos, topPos, mouseX, mouseY).ifPresent(filter -> renderTooltip(
				graphics, font, filter.displayName(), "gui.unusual_furniture.filter.choose", mouseX, mouseY
		));
	}

	private static void renderTooltip(GuiGraphics graphics, Font font, Component title, String hintKey, int mouseX, int mouseY) {
		List<Component> lines = List.of(title, Component.translatable(hintKey).withStyle(ChatFormatting.GRAY));
		//? if <26.1 {
		graphics.renderComponentTooltip(font, lines, mouseX, mouseY);
		//?} else {
		/*graphics.setComponentTooltipForNextFrame(font, lines, mouseX, mouseY);
		*///?}
	}

	private static void renderIcon(GuiGraphics graphics, ItemStack icon, Area slot) {
		//? if <26.1 {
		graphics.renderFakeItem(icon, slot.x() + 1, slot.y() + 1);
		//?} else {
		/*graphics.fakeItem(icon, slot.x() + 1, slot.y() + 1);
		*///?}
	}

	private static void startLayer(GuiGraphics graphics, float z) {
		//? if <26.1 {
		graphics.pose().pushPose();
		graphics.pose().translate(0.0F, 0.0F, z);
		//?} else {
		/*graphics.nextStratum();
		*///?}
	}

	private static void endLayer(GuiGraphics graphics) {
		//? if <26.1 {
		graphics.pose().popPose();
		//?}
	}
}

package net.toopa.unusual_furniture.client;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import net.toopa.unusual_furniture.common.reg.UFCreativeTabs;
import net.toopa.unusual_furniture.common.reg.UFCreativeTabs.Category;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;

//? <26.1 {
import net.minecraft.client.gui.GuiGraphics;
//?} else {
//import net.minecraft.client.gui.GuiGraphicsExtractor;
//import net.minecraft.client.renderer.RenderPipelines;
//?}

/**
 * The category tabs on the left side of the creative inventory, shown while the mod's creative tab is selected.
 * They look like the recipe book tabs: the selected one sticks out further to the left.
 */
public final class UFCreativeCategoryTabs {

	private UFCreativeCategoryTabs() {}

	//? if >=1.20.2 {
	private static final ResourceLocation TAB_SPRITE = ResourceLocation.withDefaultNamespace("recipe_book/tab");
	private static final ResourceLocation SELECTED_TAB_SPRITE = ResourceLocation.withDefaultNamespace("recipe_book/tab_selected");
	//?} else {
	/*// Before the GUI sprite atlas, the tabs are part of the recipe book texture
	private static final ResourceLocation RECIPE_BOOK_TEXTURE = ResourceLocation.fromNamespaceAndPath("minecraft", "textures/gui/recipe_book.png");
	private static final int TAB_U = 153;
	private static final int SELECTED_TAB_U = 188;
	private static final int TAB_V = 2;
	*///?}
	private static final int TAB_WIDTH = 35;
	private static final int TAB_HEIGHT = 27;
	// The tabs overlap the left border of the inventory by 5 pixels
	private static final int TAB_X_OFFSET = -30;
	private static final int TAB_Y_OFFSET = 3;
	private static final int SELECTED_TAB_SHIFT = 2;
	private static final int ICON_X_OFFSET = 9;
	private static final int ICON_Y_OFFSET = 5;
	private static final Map<Category, ItemStack> ICON_CACHE = new IdentityHashMap<>();

	private static List<Category> categories() {
		return UFCreativeTabs.CATEGORIES;
	}

	private static ItemStack iconOf(Category category) {
		return ICON_CACHE.computeIfAbsent(category, entry -> entry.icon().get());
	}

	private static int tabX(int leftPos, Category category) {
		boolean selected = category == UFCreativeTabGrouping.selectedCategory();
		return leftPos + TAB_X_OFFSET - (selected ? SELECTED_TAB_SHIFT : 0);
	}

	private static int tabY(int topPos, int index) {
		return topPos + TAB_Y_OFFSET + index * TAB_HEIGHT;
	}

	public static Optional<Category> categoryAt(int leftPos, int topPos, double mouseX, double mouseY) {
		List<Category> categories = categories();
		for (int i = 0; i < categories.size(); i++) {
			Category category = categories.get(i);
			int x = tabX(leftPos, category);
			int y = tabY(topPos, i);
			if (mouseX >= x && mouseX < x + TAB_WIDTH && mouseY >= y && mouseY < y + TAB_HEIGHT) {
				return Optional.of(category);
			}
		}
		return Optional.empty();
	}

	/**
	 * Selects the category of the tab under the mouse, if it is different from the current one.
	 *
	 * @return whether the selected category changed
	 */
	public static boolean click(int leftPos, int topPos, double mouseX, double mouseY) {
		Optional<Category> clicked = categoryAt(leftPos, topPos, mouseX, mouseY);
		if (clicked.isEmpty() || clicked.get() == UFCreativeTabGrouping.selectedCategory()) {
			return false;
		}
		UFCreativeTabGrouping.selectCategory(clicked.get());
		Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
		return true;
	}

	//? <26.1 {
	public static void render(GuiGraphics graphics, int leftPos, int topPos) {
		List<Category> categories = categories();
		for (int i = 0; i < categories.size(); i++) {
			Category category = categories.get(i);
			boolean selected = category == UFCreativeTabGrouping.selectedCategory();
			int x = tabX(leftPos, category);
			int y = tabY(topPos, i);
			//? if >=1.20.2 {
			graphics.blitSprite(selected ? SELECTED_TAB_SPRITE : TAB_SPRITE, x, y, TAB_WIDTH, TAB_HEIGHT);
			//?} else {
			/*graphics.blit(RECIPE_BOOK_TEXTURE, x, y, selected ? SELECTED_TAB_U : TAB_U, TAB_V, TAB_WIDTH, TAB_HEIGHT);
			*///?}
			graphics.renderFakeItem(iconOf(category), x + ICON_X_OFFSET, y + ICON_Y_OFFSET);
		}
	}

	public static void renderTooltip(GuiGraphics graphics, Font font, int leftPos, int topPos, int mouseX, int mouseY) {
		categoryAt(leftPos, topPos, mouseX, mouseY).ifPresent(category -> graphics.renderTooltip(font, category.name(), mouseX, mouseY));
	}
	//?} else {
	//public static void render(GuiGraphicsExtractor graphics, int leftPos, int topPos) {
	//	List<Category> categories = categories();
	//	for (int i = 0; i < categories.size(); i++) {
	//		Category category = categories.get(i);
	//		boolean selected = category == UFCreativeTabGrouping.selectedCategory();
	//		int x = tabX(leftPos, category);
	//		int y = tabY(topPos, i);
	//		graphics.blitSprite(RenderPipelines.GUI_TEXTURED, selected ? SELECTED_TAB_SPRITE : TAB_SPRITE, x, y, TAB_WIDTH, TAB_HEIGHT);
	//		graphics.fakeItem(iconOf(category), x + ICON_X_OFFSET, y + ICON_Y_OFFSET);
	//	}
	//}
	//
	//public static void renderTooltip(GuiGraphicsExtractor graphics, Font font, int leftPos, int topPos, int mouseX, int mouseY) {
	//	categoryAt(leftPos, topPos, mouseX, mouseY).ifPresent(category -> graphics.setTooltipForNextFrame(font, category.name(), mouseX, mouseY));
	//}
	//?}
}

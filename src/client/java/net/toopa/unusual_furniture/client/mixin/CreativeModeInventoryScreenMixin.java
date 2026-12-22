package net.toopa.unusual_furniture.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import net.toopa.unusual_furniture.client.UFCreativeCategoryTabs;
import net.toopa.unusual_furniture.client.UFCreativeTabGrouping;
import net.toopa.unusual_furniture.client.UFGuiSprites;
import net.toopa.unusual_furniture.UnusualFurniture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

//? <26.1 {
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.world.inventory.ClickType;
//?} else {
//import net.minecraft.client.input.MouseButtonEvent;
//import net.minecraft.client.gui.GuiGraphicsExtractor;
//import net.minecraft.client.renderer.RenderPipelines;
//import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
//import net.minecraft.world.inventory.ContainerInput;
//?}

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

@Mixin(CreativeModeInventoryScreen.class)
//? <26.1 {
abstract class CreativeModeInventoryScreenMixin extends EffectRenderingInventoryScreen<CreativeModeInventoryScreen.ItemPickerMenu> {
//?} else {
//public abstract class CreativeModeInventoryScreenMixin extends AbstractContainerScreen<CreativeModeInventoryScreen.ItemPickerMenu> {
//?}

	@Shadow
	private static CreativeModeTab selectedTab;

	@Shadow
	private float scrollOffs;

	@Unique
	private static final ResourceLocation UNUSUAL_FURNITURE$OPEN_SLOT_SPRITE = UnusualFurniture.id("creative_group/open");
	@Unique
	private static final ResourceLocation UNUSUAL_FURNITURE$CLOSED_SLOT_SPRITE = UnusualFurniture.id("creative_group/closed");
	@Unique
	private static final ResourceLocation UNUSUAL_FURNITURE$EXPAND_SPRITE = UnusualFurniture.id("creative_group/expand");
	@Unique
	private static final ResourceLocation UNUSUAL_FURNITURE$COLLAPSE_SPRITE = UnusualFurniture.id("creative_group/collapse");
	@Unique
	private static final int UNUSUAL_FURNITURE$SLOT_SPRITE_SIZE = 18;
	@Unique
	private static final int UNUSUAL_FURNITURE$BADGE_SPRITE_SIZE = 7;

	public CreativeModeInventoryScreenMixin(CreativeModeInventoryScreen.ItemPickerMenu menu, Inventory inventory, Component component) {
		super(menu, inventory, component);
	}

	@Inject(method = "selectTab", at = @At("RETURN"))
	private void unusual_furniture$regroupOnTabSelect(CreativeModeTab tab, CallbackInfo ci) {
		unusual_furniture$regroupItems();
	}

	@Inject(method = "refreshCurrentTabContents", at = @At("RETURN"))
	private void unusual_furniture$regroupOnTabRefresh(Collection<ItemStack> collection, CallbackInfo ci) {
		unusual_furniture$regroupItems();
	}

	//? <26.1 {
	@Inject(method = "slotClicked", at = @At("HEAD"), cancellable = true)
	private void unusual_furniture$toggleGroupOnSlotClick(Slot slot, int slotId, int button, ClickType clickType, CallbackInfo ci) {
		// Toggling moves the rows: vanilla would go on and pick up whatever is now in the clicked slot
		if (unusual_furniture$handleGroupSlotClick(slot)) {
			ci.cancel();
		}
	}
	//?} else {
	//@Inject(method = "slotClicked", at = @At("HEAD"), cancellable = true)
	//private void unusual_furniture$toggleGroupOnSlotClick(Slot slot, int slotId, int button, ContainerInput containerInput, CallbackInfo ci) {
	//	if (unusual_furniture$handleGroupSlotClick(slot)) {
	//		ci.cancel();
	//	}
	//}
	//?}

	//? <26.1 {
	@Inject(method = "renderBg", at = @At("RETURN"))
	private void unusual_furniture$renderGroupSlotBackground(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY, CallbackInfo ci) {
		// Drawn with the screen background, so items and the hover highlight stay on top
		unusual_furniture$forEachGroupedSlot(slot -> unusual_furniture$slotSpriteFor(slot).ifPresent(sprite -> UFGuiSprites.blit(
				guiGraphics, sprite,
				this.leftPos + slot.x - 1, this.topPos + slot.y - 1,
				UNUSUAL_FURNITURE$SLOT_SPRITE_SIZE, UNUSUAL_FURNITURE$SLOT_SPRITE_SIZE
		)));
	}

	@Inject(method = "render", at = @At("RETURN"))
	private void unusual_furniture$renderGroupBadges(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
		// z=300: above the item model (z=150) and item decorations (z=200)
		guiGraphics.pose().pushPose();
		guiGraphics.pose().translate(0.0F, 0.0F, 300.0F);
		unusual_furniture$forEachGroupedSlot(slot -> unusual_furniture$badgeFor(slot).ifPresent(sprite -> UFGuiSprites.blit(
				guiGraphics, sprite,
				this.leftPos + slot.x + 9, this.topPos + slot.y + 9,
				UNUSUAL_FURNITURE$BADGE_SPRITE_SIZE, UNUSUAL_FURNITURE$BADGE_SPRITE_SIZE
		)));
		guiGraphics.pose().popPose();
	}
	//?} else {
	//@Inject(method = "extractLabels", at = @At("RETURN"))
	//private void unusual_furniture$renderGroupSlotBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, CallbackInfo ci) {
	//	unusual_furniture$forEachGroupedSlot(slot -> unusual_furniture$slotSpriteFor(slot).ifPresent(sprite -> graphics.blitSprite(
	//			RenderPipelines.GUI_TEXTURED, sprite,
	//			slot.x - 1, slot.y - 1,
	//			UNUSUAL_FURNITURE$SLOT_SPRITE_SIZE, UNUSUAL_FURNITURE$SLOT_SPRITE_SIZE
	//	)));
	//}
	//
	//@Inject(method = "extractRenderState", at = @At("RETURN"))
	//private void unusual_furniture$renderGroupBadges(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
	//	graphics.nextStratum();
	//	unusual_furniture$forEachGroupedSlot(slot -> unusual_furniture$badgeFor(slot).ifPresent(sprite -> graphics.blitSprite(
	//			RenderPipelines.GUI_TEXTURED, sprite,
	//			this.leftPos + slot.x + 9, this.topPos + slot.y + 9,
	//			UNUSUAL_FURNITURE$BADGE_SPRITE_SIZE, UNUSUAL_FURNITURE$BADGE_SPRITE_SIZE
	//	)));
	//}
	//?}

	//? <26.1 {
	@Inject(method = "renderBg", at = @At("RETURN"))
	private void unusual_furniture$renderCategoryTabs(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY, CallbackInfo ci) {
		if (UFCreativeTabGrouping.isGroupedTab(selectedTab)) {
			UFCreativeCategoryTabs.render(guiGraphics, this.leftPos, this.topPos);
		}
	}

	@Inject(method = "render", at = @At("RETURN"))
	private void unusual_furniture$renderCategoryTabTooltip(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
		if (UFCreativeTabGrouping.isGroupedTab(selectedTab)) {
			UFCreativeCategoryTabs.renderTooltip(guiGraphics, this.font, this.leftPos, this.topPos, mouseX, mouseY);
		}
	}

	@Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
	private void unusual_furniture$clickCategoryTab(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
		if (button == 0 && unusual_furniture$handleCategoryTabClick(mouseX, mouseY)) {
			cir.setReturnValue(true);
		}
	}

	@Inject(method = "hasClickedOutside", at = @At("HEAD"), cancellable = true)
	private void unusual_furniture$categoryTabsAreInside(double mouseX, double mouseY, int guiLeft, int guiTop, int mouseButton, CallbackInfoReturnable<Boolean> cir) {
		if (unusual_furniture$isOverCategoryTab(mouseX, mouseY)) {
			cir.setReturnValue(false);
		}
	}

	@ModifyExpressionValue(method = "renderLabels", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/CreativeModeTab;getDisplayName()Lnet/minecraft/network/chat/Component;"))
	private Component unusual_furniture$categoryTitle(Component original) {
		return UFCreativeTabGrouping.isGroupedTab(selectedTab) ? UFCreativeTabGrouping.selectedCategory().title() : original;
	}
	//?} else {
	//@Inject(method = "extractBackground", at = @At("RETURN"))
	//private void unusual_furniture$renderCategoryTabs(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
	//	if (UFCreativeTabGrouping.isGroupedTab(selectedTab)) {
	//		UFCreativeCategoryTabs.render(graphics, this.leftPos, this.topPos);
	//	}
	//}
	//
	//@Inject(method = "extractRenderState", at = @At("RETURN"))
	//private void unusual_furniture$renderCategoryTabTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
	//	if (UFCreativeTabGrouping.isGroupedTab(selectedTab)) {
	//		UFCreativeCategoryTabs.renderTooltip(graphics, this.font, this.leftPos, this.topPos, mouseX, mouseY);
	//	}
	//}
	//
	//@Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
	//private void unusual_furniture$clickCategoryTab(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
	//	if (event.button() == 0 && unusual_furniture$handleCategoryTabClick(event.x(), event.y())) {
	//		cir.setReturnValue(true);
	//	}
	//}
	//
	//@Inject(method = "hasClickedOutside", at = @At("HEAD"), cancellable = true)
	//private void unusual_furniture$categoryTabsAreInside(double mouseX, double mouseY, int guiLeft, int guiTop, CallbackInfoReturnable<Boolean> cir) {
	//	if (unusual_furniture$isOverCategoryTab(mouseX, mouseY)) {
	//		cir.setReturnValue(false);
	//	}
	//}
	//
	//@ModifyExpressionValue(method = "extractLabels", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/CreativeModeTab;getDisplayName()Lnet/minecraft/network/chat/Component;"))
	//private Component unusual_furniture$categoryTitle(Component original) {
	//	return UFCreativeTabGrouping.isGroupedTab(selectedTab) ? UFCreativeTabGrouping.selectedCategory().title() : original;
	//}
	//?}

	@Unique
	private boolean unusual_furniture$isOverCategoryTab(double mouseX, double mouseY) {
		return UFCreativeTabGrouping.isGroupedTab(selectedTab)
				&& UFCreativeCategoryTabs.categoryAt(this.leftPos, this.topPos, mouseX, mouseY).isPresent();
	}

	@Unique
	private boolean unusual_furniture$handleCategoryTabClick(double mouseX, double mouseY) {
		if (!UFCreativeTabGrouping.isGroupedTab(selectedTab) || !UFCreativeCategoryTabs.click(this.leftPos, this.topPos, mouseX, mouseY)) {
			return false;
		}
		// A new category starts at the top of its list
		this.scrollOffs = 0.0F;
		unusual_furniture$regroupItems();
		return true;
	}

	@ModifyReturnValue(method = "getTooltipFromContainerItem", at = @At("RETURN"))
	private List<Component> unusual_furniture$groupSlotTooltip(List<Component> original, ItemStack itemStack) {
		return UFCreativeTabGrouping.groupKeyFor(itemStack)
				.map(groupKey -> List.of(UFCreativeTabGrouping.groupName(groupKey), UFCreativeTabGrouping.toggleHint(groupKey)))
				.orElse(original);
	}

	/** @return whether the slot was a group icon */
	@Unique
	private boolean unusual_furniture$handleGroupSlotClick(Slot slot) {
		if (slot == null || !UFCreativeTabGrouping.isGroupedTab(selectedTab)) {
			return false;
		}
		Optional<String> groupKey = UFCreativeTabGrouping.groupKeyFor(slot.getItem());
		if (groupKey.isPresent()) {
			UFCreativeTabGrouping.toggle(groupKey.get());
			unusual_furniture$regroupItems();
			return true;
		}
		return false;
	}

	@Unique
	private void unusual_furniture$forEachGroupedSlot(Consumer<Slot> action) {
		if (!UFCreativeTabGrouping.isGroupedTab(selectedTab)) {
			return;
		}
		for (Slot slot : this.getMenu().slots) {
			ItemStack stack = slot.getItem();
			if (UFCreativeTabGrouping.groupKeyFor(stack).isPresent() || UFCreativeTabGrouping.isGroupMember(stack)) {
				action.accept(slot);
			}
		}
	}

	/**
	 * Open group icon: open sprite. Closed group icon and items taken out of a group: closed sprite.
	 */
	@Unique
	private Optional<ResourceLocation> unusual_furniture$slotSpriteFor(Slot slot) {
		ItemStack stack = slot.getItem();
		Optional<String> groupKey = UFCreativeTabGrouping.groupKeyFor(stack);
		if (groupKey.isPresent()) {
			return Optional.of(UFCreativeTabGrouping.isExpanded(groupKey.get()) ? UNUSUAL_FURNITURE$OPEN_SLOT_SPRITE : UNUSUAL_FURNITURE$CLOSED_SLOT_SPRITE);
		}
		return UFCreativeTabGrouping.isGroupMember(stack) ? Optional.of(UNUSUAL_FURNITURE$CLOSED_SLOT_SPRITE) : Optional.empty();
	}

	@Unique
	private Optional<ResourceLocation> unusual_furniture$badgeFor(Slot slot) {
		return UFCreativeTabGrouping.groupKeyFor(slot.getItem())
				.map(groupKey -> UFCreativeTabGrouping.isExpanded(groupKey) ? UNUSUAL_FURNITURE$COLLAPSE_SPRITE : UNUSUAL_FURNITURE$EXPAND_SPRITE);
	}

	@Unique
	private void unusual_furniture$regroupItems() {
		if (!UFCreativeTabGrouping.isGroupedTab(selectedTab)) {
			return;
		}
		CreativeModeInventoryScreen.ItemPickerMenu pickerMenu = this.getMenu();
		pickerMenu.items.clear();
		pickerMenu.items.addAll(UFCreativeTabGrouping.buildDisplayItems());
		pickerMenu.scrollTo(this.scrollOffs);
	}
}

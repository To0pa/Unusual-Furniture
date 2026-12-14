package net.toopa.unusual_furniture.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import net.toopa.unusual_furniture.client.UFCreativeTabGrouping;
import net.toopa.unusual_furniture.common.UnusualFurniture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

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
public abstract class CreativeModeInventoryScreenMixin extends EffectRenderingInventoryScreen<CreativeModeInventoryScreen.ItemPickerMenu> {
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
	@Inject(method = "slotClicked", at = @At("HEAD"))
	private void unusual_furniture$toggleGroupOnSlotClick(Slot slot, int slotId, int button, ClickType clickType, CallbackInfo ci) {
		unusual_furniture$handleGroupSlotClick(slot);
	}
	//?} else {
	//@Inject(method = "slotClicked", at = @At("HEAD"))
	//private void unusual_furniture$toggleGroupOnSlotClick(Slot slot, int slotId, int button, ContainerInput containerInput, CallbackInfo ci) {
	//	unusual_furniture$handleGroupSlotClick(slot);
	//}
	//?}

	//? <26.1 {
	@Inject(method = "renderBg", at = @At("RETURN"))
	private void unusual_furniture$renderGroupSlotBackground(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY, CallbackInfo ci) {
		// Drawn with the screen background, so items and the hover highlight stay on top
		unusual_furniture$forEachGroupedSlot(slot -> unusual_furniture$slotSpriteFor(slot).ifPresent(sprite -> guiGraphics.blitSprite(
				sprite,
				this.leftPos + slot.x - 1, this.topPos + slot.y - 1,
				UNUSUAL_FURNITURE$SLOT_SPRITE_SIZE, UNUSUAL_FURNITURE$SLOT_SPRITE_SIZE
		)));
	}

	@Inject(method = "render", at = @At("RETURN"))
	private void unusual_furniture$renderGroupBadges(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
		// z=300: above the item model (z=150) and item decorations (z=200)
		guiGraphics.pose().pushPose();
		guiGraphics.pose().translate(0.0F, 0.0F, 300.0F);
		unusual_furniture$forEachGroupedSlot(slot -> unusual_furniture$badgeFor(slot).ifPresent(sprite -> guiGraphics.blitSprite(
				sprite,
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

	@ModifyReturnValue(method = "getTooltipFromContainerItem", at = @At("RETURN"))
	private List<Component> unusual_furniture$groupSlotTooltip(List<Component> original, ItemStack itemStack) {
		return UFCreativeTabGrouping.groupKeyFor(itemStack)
				.map(groupKey -> List.of(UFCreativeTabGrouping.groupName(groupKey), UFCreativeTabGrouping.toggleHint(groupKey)))
				.orElse(original);
	}

	@Unique
	private void unusual_furniture$handleGroupSlotClick(Slot slot) {
		if (slot == null || !UFCreativeTabGrouping.isGroupedTab(selectedTab)) {
			return;
		}
		Optional<String> groupKey = UFCreativeTabGrouping.groupKeyFor(slot.getItem());
		if (groupKey.isPresent()) {
			UFCreativeTabGrouping.toggle(groupKey.get());
			unusual_furniture$regroupItems();
		}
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
			return Optional.of(UFCreativeTabGrouping.isExpanded(groupKey.get())
					? UNUSUAL_FURNITURE$OPEN_SLOT_SPRITE
					: UNUSUAL_FURNITURE$CLOSED_SLOT_SPRITE);
		}
		return UFCreativeTabGrouping.isGroupMember(stack) ? Optional.of(UNUSUAL_FURNITURE$CLOSED_SLOT_SPRITE) : Optional.empty();
	}

	@Unique
	private Optional<ResourceLocation> unusual_furniture$badgeFor(Slot slot) {
		return UFCreativeTabGrouping.groupKeyFor(slot.getItem())
				.map(groupKey -> UFCreativeTabGrouping.isExpanded(groupKey)
						? UNUSUAL_FURNITURE$COLLAPSE_SPRITE
						: UNUSUAL_FURNITURE$EXPAND_SPRITE);
	}

	@Unique
	private void unusual_furniture$regroupItems() {
		if (!UFCreativeTabGrouping.isGroupedTab(selectedTab)) {
			return;
		}
		CreativeModeInventoryScreen.ItemPickerMenu pickerMenu = this.getMenu();
		pickerMenu.items.clear();
		pickerMenu.items.addAll(UFCreativeTabGrouping.buildDisplayItems(selectedTab));
		pickerMenu.scrollTo(this.scrollOffs);
	}
}

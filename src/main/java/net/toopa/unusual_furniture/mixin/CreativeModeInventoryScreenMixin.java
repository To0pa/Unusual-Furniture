package net.toopa.unusual_furniture.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import net.toopa.unusual_furniture.client.UFCreativeTabGrouping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

//? <26.1 {
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.inventory.ClickType;
//?} else {
//import net.minecraft.client.gui.GuiGraphicsExtractor;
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
	@Inject(method = "render", at = @At("RETURN"))
	private void unusual_furniture$renderGroupSlotBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
		// z=50: above the slot background texture (z=0), below the item model (z=150)
		guiGraphics.pose().pushPose();
		guiGraphics.pose().translate(0.0F, 0.0F, 50.0F);
		unusual_furniture$forEachGroupSlot(slot -> guiGraphics.fill(
				RenderType.gui(),
				this.leftPos + slot.x, this.topPos + slot.y,
				this.leftPos + slot.x + 16, this.topPos + slot.y + 16,
				unusual_furniture$groupSlotShade(slot)
		));
		guiGraphics.pose().popPose();
	}

	@Inject(method = "render", at = @At("RETURN"))
	private void unusual_furniture$renderGroupBadges(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
		// z=300: above the item model (z=150) and item decorations (z=200)
		var font = Minecraft.getInstance().font;
		guiGraphics.pose().pushPose();
		guiGraphics.pose().translate(0.0F, 0.0F, 300.0F);
		unusual_furniture$forEachGroupSlot(slot -> {
			Optional<String> badge = unusual_furniture$badgeFor(slot);
			if (badge.isPresent()) {
				int badgeX = this.leftPos + slot.x + 11;
				int badgeY = this.topPos + slot.y + 8;
				guiGraphics.drawString(font, badge.get(), badgeX + 1, badgeY + 1, 0xFF404040, false);
				guiGraphics.drawString(font, badge.get(), badgeX, badgeY, 0xFFFFFFFF, false);
			}
		});
		guiGraphics.pose().popPose();
	}
	//?} else {
	//@Inject(method = "extractLabels", at = @At("RETURN"))
	//private void unusual_furniture$renderGroupSlotBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, CallbackInfo ci) {
	//	unusual_furniture$forEachGroupSlot(slot -> graphics.fill(slot.x, slot.y, slot.x + 16, slot.y + 16, unusual_furniture$groupSlotShade(slot)));
	//}
	//
	//@Inject(method = "extractRenderState", at = @At("RETURN"))
	//private void unusual_furniture$renderGroupBadges(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
	//	var font = Minecraft.getInstance().font;
	//	graphics.nextStratum();
	//	unusual_furniture$forEachGroupSlot(slot -> {
	//		Optional<String> badge = unusual_furniture$badgeFor(slot);
	//		if (badge.isPresent()) {
	//			int badgeX = this.leftPos + slot.x + 11;
	//			int badgeY = this.topPos + slot.y + 8;
	//			graphics.text(font, badge.get(), badgeX + 1, badgeY + 1, 0xFF404040, false);
	//			graphics.text(font, badge.get(), badgeX, badgeY, 0xFFFFFFFF, false);
	//		}
	//	});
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
		if (!UFCreativeTabGrouping.isGroupedTab(selectedTab)) {
			return;
		}
		Optional<String> groupKey = UFCreativeTabGrouping.groupKeyFor(slot.getItem());
		if (groupKey.isPresent()) {
			UFCreativeTabGrouping.toggle(groupKey.get());
			unusual_furniture$regroupItems();
		}
	}

	@Unique
	private void unusual_furniture$forEachGroupSlot(Consumer<Slot> action) {
		if (!UFCreativeTabGrouping.isGroupedTab(selectedTab)) {
			return;
		}
		for (Slot slot : this.getMenu().slots) {
			if (UFCreativeTabGrouping.groupKeyFor(slot.getItem()).isPresent()) {
				action.accept(slot);
			}
		}
	}

	@Unique
	private Optional<String> unusual_furniture$badgeFor(Slot slot) {
		return UFCreativeTabGrouping.groupKeyFor(slot.getItem())
				.map(groupKey -> UFCreativeTabGrouping.isExpanded(groupKey) ? "-" : "+");
	}

	@Unique
	private int unusual_furniture$groupSlotShade(Slot slot) {
		Optional<String> groupKey = UFCreativeTabGrouping.groupKeyFor(slot.getItem());
		boolean expanded = groupKey.isPresent() && UFCreativeTabGrouping.isExpanded(groupKey.get());
		return expanded ? 0x20000000 : 0x40000000;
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

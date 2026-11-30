package net.toopa.unusual_furniture.client;

import net.toopa.unusual_furniture.common.reg.UFCreativeTabs;
import net.toopa.unusual_furniture.common.reg.UFCreativeTabs.TabEntry;
import net.toopa.unusual_furniture.common.util.RegistryGroup;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Unit;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public final class UFCreativeTabGrouping {

	private UFCreativeTabGrouping() {}

	private static final Set<String> expandedGroupKeys = new HashSet<>();
	private static final IdentityHashMap<ItemStack, String> groupKeyByIcon = new IdentityHashMap<>();

	public static boolean isGroupedTab(CreativeModeTab tab) {
		return tab.getType() == CreativeModeTab.Type.CATEGORY && UFCreativeTabs.layoutFor(tab).isPresent();
	}

	public static List<ItemStack> buildDisplayItems(CreativeModeTab tab) {
		groupKeyByIcon.clear();
		List<ItemStack> items = new ArrayList<>();
		UFCreativeTabs.layoutFor(tab).ifPresent(layout -> layout.forEach(entry -> appendEntry(entry, items)));
		return items;
	}

	public static Optional<String> groupKeyFor(ItemStack stack) {
		return Optional.ofNullable(groupKeyByIcon.get(stack));
	}

	public static boolean isExpanded(String groupKey) {
		return expandedGroupKeys.contains(groupKey);
	}

	public static void toggle(String groupKey) {
		if (!expandedGroupKeys.remove(groupKey)) {
			expandedGroupKeys.add(groupKey);
		}
	}

	public static Component groupName(String groupKey) {
		return Component.translatable("item_group.unusual_furniture.group." + groupKey);
	}

	public static Component toggleHint(String groupKey) {
		String translationKey = isExpanded(groupKey) ? "gui.unusual_furniture.group.collapse" : "gui.unusual_furniture.group.expand";
		return Component.translatable(translationKey).withStyle(ChatFormatting.GRAY);
	}

	private static void appendEntry(TabEntry entry, List<ItemStack> items) {
		switch (entry) {
			case TabEntry.Single single -> items.add(new ItemStack(single.item()));
			case TabEntry.Group group -> appendGroup(group.group(), items);
		}
	}

	private static void appendGroup(RegistryGroup<Item> group, List<ItemStack> items) {
		Optional<Item> iconItem = group.flatten().keySet().stream().findFirst();
		if (iconItem.isEmpty()) {
			return;
		}
		String groupKey = group.key().orElseGet(() -> BuiltInRegistries.ITEM.getKey(iconItem.get()).getPath());
		ItemStack icon = new ItemStack(iconItem.get());
		icon.set(DataComponents.CREATIVE_SLOT_LOCK, Unit.INSTANCE);
		groupKeyByIcon.put(icon, groupKey);
		items.add(icon);
		if (isExpanded(groupKey)) {
			group.entries().keySet().forEach(item -> items.add(new ItemStack(item)));
			group.children().forEach(child -> appendGroup(child, items));
		}
	}
}

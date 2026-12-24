package net.to0pa.unusual_furniture.client;

import net.to0pa.unusual_furniture.common.reg.UFCreativeTabs;
import net.to0pa.unusual_furniture.common.reg.UFCreativeTabs.Category;
import net.to0pa.unusual_furniture.common.reg.UFCreativeTabs.TabEntry;
import net.to0pa.unusual_furniture.common.util.RegistryGroup;

import net.minecraft.ChatFormatting;
//? if >=1.20.5 {
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Unit;
//?}
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public final class UFCreativeTabGrouping {

	private UFCreativeTabGrouping() {}

	private static final Set<String> expandedGroupKeys = new HashSet<>();
	private static final IdentityHashMap<ItemStack, String> groupKeyByIcon = new IdentityHashMap<>();
	private static final Set<ItemStack> groupMembers = Collections.newSetFromMap(new IdentityHashMap<>());

	private static Category selectedCategory = UFCreativeTabs.CATEGORIES.get(0);

	public static boolean isGroupedTab(CreativeModeTab tab) {
		return tab.getType() == CreativeModeTab.Type.CATEGORY && UFCreativeTabs.isModTab(tab);
	}

	public static Category selectedCategory() {
		return selectedCategory;
	}

	public static void selectCategory(Category category) {
		selectedCategory = category;
	}

	public static void clearState() {
		groupKeyByIcon.clear();
		groupMembers.clear();
	}

	/**
	 * The items of the selected category that the filters let through, with its groups shown as folders.
	 */
	public static List<ItemStack> buildDisplayItems() {
		clearState();
		List<ItemStack> items = new ArrayList<>();
		selectedCategory.layout().forEach(entry -> appendEntry(entry, items));
		return items;
	}

	public static Optional<String> groupKeyFor(ItemStack stack) {
		return Optional.ofNullable(groupKeyByIcon.get(stack));
	}

	/**
	 * Whether the stack is an item shown because its group is expanded (not a group icon itself).
	 */
	public static boolean isGroupMember(ItemStack stack) {
		return groupMembers.contains(stack);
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
		if (entry instanceof TabEntry.Single single) {
			if (UFCreativeFilter.isShown(single.item().asItem())) {
				items.add(new ItemStack(single.item()));
			}
		} else if (entry instanceof TabEntry.Group group) {
			if (group.subFolders()) {
				appendNestedGroup(group.group(), items);
			} else {
				appendFlatGroup(group.group(), items);
			}
		}
	}

	/** A folder with the group's own items first, then each sub group as a folder of its own (one level deep). */
	private static void appendNestedGroup(RegistryGroup<Item> group, List<ItemStack> items) {
		if (appendFolder(group, items)) {
			group.entries().keySet().forEach(item -> addMember(item, items));
			group.children().forEach(child -> {
				List<Item> shownItems = shownItems(child);
				if (shownItems.size() == 1) {
					addMember(shownItems.get(0), items);
				} else {
					appendFlatGroup(child, items);
				}
			});
		}
	}

	/** A folder listing its sub groups' items directly, instead of showing them as folders of their own. */
	private static void appendFlatGroup(RegistryGroup<Item> group, List<ItemStack> items) {
		if (appendFolder(group, items)) {
			group.forEachEntry((item, id) -> addMember(item, items));
		}
	}

	private static List<Item> shownItems(RegistryGroup<Item> group) {
		return group.flatten().keySet().stream().filter(UFCreativeFilter::isShown).toList();
	}

	/**
	 * Adds the icon that opens and closes the group. A group with a single shown item is not a folder,
	 * the item is added directly.
	 *
	 * @return whether the group is open, so its members follow the icon
	 */
	private static boolean appendFolder(RegistryGroup<Item> group, List<ItemStack> items) {
		List<Item> shownItems = shownItems(group);
		if (shownItems.isEmpty()) {
			return false;
		}
		Item iconItem = shownItems.get(0);
		ItemStack icon = new ItemStack(iconItem);
		if (shownItems.size() == 1) {
			items.add(icon);
			return false;
		}
		String groupKey = group.key().orElseGet(() -> BuiltInRegistries.ITEM.getKey(iconItem).getPath());
		//? if >=1.20.5 {
		icon.set(DataComponents.CREATIVE_SLOT_LOCK, Unit.INSTANCE);
		//?}
		groupKeyByIcon.put(icon, groupKey);
		items.add(icon);
		return isExpanded(groupKey);
	}

	private static void addMember(Item item, List<ItemStack> items) {
		if (!UFCreativeFilter.isShown(item)) {
			return;
		}
		ItemStack member = new ItemStack(item);
		groupMembers.add(member);
		items.add(member);
	}
}

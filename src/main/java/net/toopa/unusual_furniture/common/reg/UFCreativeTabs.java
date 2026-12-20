package net.toopa.unusual_furniture.common.reg;

import net.toopa.unusual_furniture.common.UnusualFurniture;
import net.toopa.unusual_furniture.common.util.RegistryGroup;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

import java.util.List;
import java.util.Optional;

public final class UFCreativeTabs {

	private UFCreativeTabs() {}

	public sealed interface TabEntry {
		record Single(ItemLike item) implements TabEntry {}
		/**
		 * @param subFolders whether the keyed children of the group are shown as folders of their own when it is open
		 */
		record Group(RegistryGroup<Item> group, boolean subFolders) implements TabEntry {}
	}

	private static TabEntry single(ItemLike item) {
		return new TabEntry.Single(item);
	}

	private static TabEntry group(RegistryGroup<Item> items) {
		return new TabEntry.Group(items, false);
	}

	private static TabEntry groupWithSubFolders(RegistryGroup<Item> items) {
		return new TabEntry.Group(items, true);
	}

	public static final List<TabEntry> FURNITURE_LAYOUT = List.of(
			group(UFObjects.TABLE_ITEMS),
			single(UFObjects.COFFEE_TABLE),
			group(UFObjects.CHAIR_ITEMS),
			group(UFObjects.STOOL_ITEMS),
			groupWithSubFolders(UFObjects.SOFA_ITEMS),
			group(UFObjects.CEILING_LAMP_ITEMS),
			group(UFObjects.DRAWER_ITEMS),
			group(UFObjects.BENCH_ITEMS),
			group(UFObjects.CURTAIN_ITEMS),
			group(UFObjects.TABLECLOTH_ITEMS),
			group(UFObjects.SHELF_ITEMS)
	);

	// Folders first, then the items that are not in a folder
	public static final List<TabEntry> PROPS_LAYOUT = List.of(
			group(UFObjects.BAG_ITEMS),
			group(UFObjects.POT_ITEMS),
			group(UFObjects.TRASH_ITEMS),
			group(UFObjects.FIRE_HYDRANT_ITEMS),
			group(UFObjects.BARRIER_ITEMS),
			group(UFObjects.CLOCK_ITEMS),
			group(UFObjects.TABLE_LAMP_ITEMS),
			group(UFObjects.PLUSH_ITEMS),
			group(UFObjects.GRAVE_ITEMS),
			group(UFObjects.BLACKBOARD_MENU_ITEMS),
			single(UFObjects.POSTER),
			single(UFObjects.MANHOLE),
			single(UFObjects.TOOLBOX),
			single(UFObjects.BROOM),
			single(UFObjects.RAKE)
	);

	public static final List<TabEntry> BUILDING_LAYOUT = List.of(
			group(UFObjects.CARVED_PLANK_ITEMS),
			group(UFObjects.OPEN_RISER_STAIR_ITEMS),
			group(UFObjects.RAILING_ITEMS),
			group(UFObjects.BEAM_ITEMS),
			group(UFObjects.FLOOR_LAMP_ITEMS),
			group(UFObjects.LAMP_ITEMS)
	);

	private static CreativeModeTab.Builder creativeModeTabBuilder() {
		return	//? fabric {
				CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0);
				//?} neoforge {
				//CreativeModeTab.builder();
				//?}
	}

	public static final ResourceKey<CreativeModeTab> FURNITURE_TAB_KEY = ResourceKey.create(BuiltInRegistries.CREATIVE_MODE_TAB.key(), UnusualFurniture.id("01_furniture"));
	public static final CreativeModeTab FURNITURE_TAB = creativeModeTabBuilder()
			.title(Component.translatable("item_group.unusual_furniture.unusual_furniture"))
			.icon(() -> new ItemStack(UFObjects.WOOD_SETS.get("oak").chair()))
			.displayItems((itemDisplayParameters, output) -> collectItems(FURNITURE_LAYOUT, output))
			.build();

	public static final ResourceKey<CreativeModeTab> PROPS_TAB_KEY = ResourceKey.create(BuiltInRegistries.CREATIVE_MODE_TAB.key(), UnusualFurniture.id("02_props"));
	public static final CreativeModeTab PROPS_TAB = creativeModeTabBuilder()
			.title(Component.translatable("item_group.unusual_furniture.unusual_furniture_props"))
			.icon(() -> new ItemStack(UFObjects.HUGE_POT))
			.displayItems((itemDisplayParameters, output) -> collectItems(PROPS_LAYOUT, output))
			.build();

	public static final ResourceKey<CreativeModeTab> BUILDING_TAB_KEY = ResourceKey.create(BuiltInRegistries.CREATIVE_MODE_TAB.key(), UnusualFurniture.id("03_building"));
	public static final CreativeModeTab BUILDING_TAB = creativeModeTabBuilder()
			.title(Component.translatable("item_group.unusual_furniture.unusual_tab_2"))
			.icon(() -> new ItemStack(UFObjects.WOOD_SETS.get("acacia").open_riser_stairs()))
			.displayItems((itemDisplayParameters, output) -> collectItems(BUILDING_LAYOUT, output))
			.build();

	public static Optional<List<TabEntry>> layoutFor(CreativeModeTab tab) {
		ResourceLocation id = BuiltInRegistries.CREATIVE_MODE_TAB.getKey(tab);
		if (FURNITURE_TAB_KEY.location().equals(id)) {
			return Optional.of(FURNITURE_LAYOUT);
		}
		if (PROPS_TAB_KEY.location().equals(id)) {
			return Optional.of(PROPS_LAYOUT);
		}
		if (BUILDING_TAB_KEY.location().equals(id)) {
			return Optional.of(BUILDING_LAYOUT);
		}
		return Optional.empty();
	}

	private static void collectItems(List<TabEntry> layout, CreativeModeTab.Output output) {
		for (TabEntry entry : layout) {
			collectEntry(entry, output);
		}
	}

	private static void collectEntry(TabEntry entry, CreativeModeTab.Output output) {
		switch (entry) {
			case TabEntry.Single single -> output.accept(single.item());
			case TabEntry.Group group -> collectGroup(group.group(), output);
		}
	}

	private static void collectGroup(RegistryGroup<Item> group, CreativeModeTab.Output output) {
		group.entries().keySet().forEach(output::accept);
		group.children().forEach(child -> collectGroup(child, output));
	}

	public static void init() {
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, FURNITURE_TAB_KEY, FURNITURE_TAB);
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, PROPS_TAB_KEY, PROPS_TAB);
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, BUILDING_TAB_KEY, BUILDING_TAB);
	}
}

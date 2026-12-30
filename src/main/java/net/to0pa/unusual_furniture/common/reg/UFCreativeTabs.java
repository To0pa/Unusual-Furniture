package net.to0pa.unusual_furniture.common.reg;

import java.util.List;
import java.util.function.Supplier;

import net.to0pa.unusual_furniture.UnusualFurniture;
import net.to0pa.unusual_furniture.common.util.RegistryGroup;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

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
			group(UFObjects.CLOTH_ITEMS),
			group(UFObjects.LEDGE_ITEMS)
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
			single(UFObjects.RAKE),
			single(UFObjects.SCREW)
	);

	public static final List<TabEntry> BUILDING_LAYOUT = List.of(
			group(UFObjects.CARVED_PLANK_ITEMS),
			group(UFObjects.OPEN_RISER_STAIR_ITEMS),
			group(UFObjects.RAILING_ITEMS),
			group(UFObjects.BEAM_ITEMS),
			group(UFObjects.FLOOR_LAMP_ITEMS),
			group(UFObjects.LAMP_ITEMS)
	);

	/**
	 * A category of the mod's creative tab, shown as a tab on the side of the creative inventory.
	 *
	 * @param id        used in the translation keys of the category: {@code item_group.unusual_furniture.category.<id>}
	 *                  for its name and {@code item_group.unusual_furniture.category.<id>.title} for the inventory title
	 * @param icon      the item shown on the side tab
	 * @param layout    the items of the category, in order
	 */
	public record Category(String id, Supplier<ItemStack> icon, List<TabEntry> layout) {
		public Component name() {
			return Component.translatable("item_group.unusual_furniture.category." + this.id);
		}

		public Component title() {
			return Component.translatable("item_group.unusual_furniture.category." + this.id + ".title");
		}
	}

	public static final Category FURNITURE = new Category("furniture",
			() -> new ItemStack(UFObjects.WOOD_SETS.get("oak").chair()), FURNITURE_LAYOUT);
	public static final Category PROPS = new Category("props",
			() -> new ItemStack(UFObjects.HUGE_POT), PROPS_LAYOUT);
	public static final Category BUILDING = new Category("building",
			() -> new ItemStack(UFObjects.WOOD_SETS.get("acacia").open_riser_stairs()), BUILDING_LAYOUT);

	/**
	 * The categories of the creative tab, in the order of their side tabs (top to bottom).
	 */
	public static final List<Category> CATEGORIES = List.of(FURNITURE, PROPS, BUILDING);

	private static CreativeModeTab.Builder creativeModeTabBuilder() {
		return	//? fabric {
				CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0);
				//?} else {
				//CreativeModeTab.builder();
				//?}
	}

	public static final ResourceKey<CreativeModeTab> TAB_KEY = ResourceKey.create(BuiltInRegistries.CREATIVE_MODE_TAB.key(), UnusualFurniture.id("unusual_furniture"));
	// Holds every item of every category, so they are all found by the creative search
	public static final CreativeModeTab TAB = creativeModeTabBuilder()
			.title(Component.translatable("item_group.unusual_furniture.unusual_furniture"))
			.icon(FURNITURE.icon())
			.displayItems((itemDisplayParameters, output) -> CATEGORIES.forEach(category -> collectItems(category.layout(), output)))
			.build();

	public static boolean isModTab(CreativeModeTab tab) {
		return TAB_KEY.location().equals(BuiltInRegistries.CREATIVE_MODE_TAB.getKey(tab));
	}

	private static void collectItems(List<TabEntry> layout, CreativeModeTab.Output output) {
		for (TabEntry entry : layout) {
			collectEntry(entry, output);
		}
	}

	private static void collectEntry(TabEntry entry, CreativeModeTab.Output output) {
		if (entry instanceof TabEntry.Single single) {
			output.accept(single.item());
		} else if (entry instanceof TabEntry.Group group) {
			collectGroup(group.group(), output);
		}
	}

	private static void collectGroup(RegistryGroup<Item> group, CreativeModeTab.Output output) {
		group.entries().keySet().stream().filter(BackportedWoods::isShown).forEach(output::accept);
		group.children().forEach(child -> collectGroup(child, output));
	}

	public static void init() {
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, TAB_KEY, TAB);
	}
}

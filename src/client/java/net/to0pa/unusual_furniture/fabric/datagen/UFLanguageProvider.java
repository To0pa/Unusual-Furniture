package net.to0pa.unusual_furniture.fabric.datagen;

//? fabric {
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.to0pa.unusual_furniture.common.item.FrostBagItem;
import net.to0pa.unusual_furniture.common.item.ClothItem;
import net.to0pa.unusual_furniture.common.item.PlushItem;
import net.to0pa.unusual_furniture.common.reg.UFEntityTypes;
import net.to0pa.unusual_furniture.common.reg.UFObjects;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import net.minecraft.world.item.BlockItem;

public class UFLanguageProvider extends FabricLanguageProvider {

	private static final Set<String> LOWERCASE_WORDS = Set.of(
			"a", "an", "and", "for", "from", "in", "of", "on", "the", "to", "with"
	);

	//? if >=1.20.5 {
	protected UFLanguageProvider(FabricDataOutput dataOutput, CompletableFuture<HolderLookup.Provider> registryLookup) {
		super(dataOutput, "en_us", registryLookup);
	}
	//?} else {
	/*protected UFLanguageProvider(FabricDataOutput dataOutput) {
		super(dataOutput, "en_us");
	}
	*///?}

	@Override
	//? if >=1.20.5 {
	public void generateTranslations(
			HolderLookup.Provider registryLookup,
			TranslationBuilder translationBuilder
	) {
	//?} else {
	/*public void generateTranslations(TranslationBuilder translationBuilder) {
	*///?}
		translationBuilder.add("item_group.unusual_furniture.unusual_furniture", "Unusual Furniture");

		// Categories of the creative tab: name on the side tab, title of the inventory
		Map<String, String> creativeCategoryNames = Map.of(
				"furniture", "Furniture",
				"props", "Props",
				"building", "Building Blocks"
		);
		creativeCategoryNames.forEach((id, name) -> {
			translationBuilder.add("item_group.unusual_furniture.category." + id, name);
			translationBuilder.add("item_group.unusual_furniture.category." + id + ".title", "§f\ue800§r - " + name);
		});

		Map<String, String> creativeGroupNames = Map.ofEntries(
				Map.entry("tables", "Tables"),
				Map.entry("wooden_tables", "Wooden Tables"),
				Map.entry("chairs", "Chairs"),
				Map.entry("stools", "Stools"),
				Map.entry("sofas", "Sofas"),
				Map.entry("ceiling_lamps", "Ceiling Lamps"),
				Map.entry("wooden_ceiling_lamps", "Wooden Ceiling Lamps"),
				Map.entry("copper_ceiling_lamps", "Copper Ceiling Lamps"),
				Map.entry("drawers", "Drawers"),
				Map.entry("benches", "Benches"),
				Map.entry("curtains", "Curtains"),
				Map.entry("cloths", "Cloths"),
				Map.entry("ledges", "Ledges"),
				Map.entry("bags", "Bags"),
				Map.entry("pots", "Pots"),
				Map.entry("fire_hydrants", "Fire Hydrants"),
				Map.entry("barriers", "Barriers"),
				Map.entry("wooden_barriers", "Wooden Barriers"),
				Map.entry("trash_cans", "Trash Cans"),
				Map.entry("clocks", "Clocks"),
				Map.entry("table_lamps", "Table Lamps"),
				Map.entry("plushes", "Plushes"),
				Map.entry("blackboard_menus", "Blackboard Menus"),
				Map.entry("graves", "Graves"),
				Map.entry("carved_planks", "Carved Planks"),
				Map.entry("open_riser_stairs", "Open Riser Stairs"),
				Map.entry("railings", "Railings"),
				Map.entry("beams", "Beams"),
				Map.entry("wooden_beams", "Wooden Beams"),
				Map.entry("floor_lamps", "Floor Lamps"),
				Map.entry("lamps", "Lamps")
		);
		creativeGroupNames.forEach((key, name) -> translationBuilder.add("item_group.unusual_furniture.group." + key, name));
		UFObjects.DYES.forEach(dye -> translationBuilder.add(
				"item_group.unusual_furniture.group." + dye.name() + "_sofas",
				capitalizeString(dye.name().replace("_", " ")) + " Sofas"
		));

		translationBuilder.add("gui.unusual_furniture.group.expand", "Click to expand");
		translationBuilder.add("gui.unusual_furniture.group.collapse", "Click to collapse");
		translationBuilder.add("gui.unusual_furniture.filter.wood", "Woods");
		translationBuilder.add("gui.unusual_furniture.filter.dye", "Dyes");
		translationBuilder.add("gui.unusual_furniture.filter.choose", "Click to choose which ones are shown");
		translationBuilder.add("gui.unusual_furniture.filter.show", "Click to show");
		translationBuilder.add("gui.unusual_furniture.filter.hide", "Click to hide");
		UFObjects.WOODS.forEach(wood -> translationBuilder.add(
				"gui.unusual_furniture.filter.wood." + wood.name(),
				capitalizeString(wood.name().replace("_", " "))
		));
		translationBuilder.add("gui.unusual_furniture.placing.finish", "Click again to finish placing");
		translationBuilder.add("gui.unusual_furniture.placing.arms", "Scroll to change the number of arms");
		translationBuilder.add("gui.unusual_furniture.placing.position", "Scroll to change the position");
		translationBuilder.add("gui.unusual_furniture.placing.not_enough", "Not enough items: %s needed, %s in inventory");

		translationBuilder.add("gui.unusual_furniture.drawer_gui.label_inventory", "Drawer");

		translationBuilder.add("subtitles.squeak", "squeak");

		translationBuilder.add(UFEntityTypes.PLUSH, "Plush");
		translationBuilder.add(UFEntityTypes.TABLE_ITEM, "Table Item");
		translationBuilder.add("commands.unusual_furniture.frost.add.success", "Frosted %s blocks");
		translationBuilder.add("commands.unusual_furniture.frost.add.failed", "No block there could be frosted");
		translationBuilder.add("commands.unusual_furniture.frost.remove.success", "Removed the frost from %s blocks");
		translationBuilder.add("commands.unusual_furniture.frost.remove.failed", "No frosted block there");
		translationBuilder.add(FrostBagItem.DESCRIPTION_KEY, "§7Right-click a block to cover it in frost, sneak and right-click it with an empty hand to scrape it off");
		translationBuilder.add(ClothItem.DESCRIPTION_KEY, "§7Right-click a block to lay it on top, sneak and right-click it with an empty hand to take it back");
		translationBuilder.add(PlushItem.DESCRIPTION_KEY, "§7Sneak + right-click to rotate it once placed");

		// These blocks intentionally share display names, so their names cannot be generated from the registry id.
		Map<String, String> blockOverrides = Map.of(
				"floor_lamp_decoration_villager", "Floor Lamp Decoration",
				"floor_lamp_decoration_bat", "Floor Lamp Decoration",
				"grave_broken", "Grave",
				"grave_skeleton", "Grave",
				"grave_creeper", "Grave"
		);

		// Blocks with appendHoverText resolve these dynamically from their description id.
		Map<String, String> blockDescriptions = Map.ofEntries(
				Map.entry("bamboo_ceiling_lamp", "§7Right-click with a Wrench to toggle redstone mode"),
				Map.entry("jungle_ceiling_lamp", "§7Right-click with a Wrench to toggle redstone mode"),
				Map.entry("mangrove_ceiling_lamp", "§7Right-click with a Wrench to toggle redstone mode"),
				Map.entry("dark_oak_ceiling_lamp", "§7Right-click with a Wrench to toggle redstone mode"),
				Map.entry("oak_ceiling_lamp", "§7Right-click with a Wrench to toggle redstone mode"),
				Map.entry("crimson_ceiling_lamp", "§7Right-click with a Wrench to toggle redstone mode"),
				Map.entry("birch_ceiling_lamp", "§7Right-click with a Wrench to toggle redstone mode"),
				Map.entry("spruce_ceiling_lamp", "§7Right-click with a Wrench to toggle redstone mode"),
				Map.entry("acacia_ceiling_lamp", "§7Right-click with a Wrench to toggle redstone mode"),
				Map.entry("warped_ceiling_lamp", "§7Right-click with a Wrench to toggle redstone mode"),
				Map.entry("cherry_ceiling_lamp", "§7Right-click with a Wrench to toggle redstone mode"),
				Map.entry("pale_oak_ceiling_lamp", "§7Right-click with a Wrench to toggle redstone mode"),
				Map.entry("poplar_ceiling_lamp", "§7Right-click with a Wrench to toggle redstone mode"),
				Map.entry("copper_ceiling_lamp", "§7Right-click with a Wrench to toggle redstone mode"),
				Map.entry("toolbox", "§7Right-click to open"),
				Map.entry("manhole", "§7Right-click to open"),
				Map.entry("poster", "§7Has 7 random variations"),
				Map.entry("bag_of_water_plants", "§7Placeable on dirt and water"),
				Map.entry("bag_of_tropical_plants", "§7Placeable on dirt, pots and walls"),
				Map.entry("bag_of_mushrooms", "§7Placeable on dirt, pots and walls"),
				Map.entry("bag_of_pebbles", "§7Placeable on dirt, pots and walls"),
				Map.entry("street_lantern", "§7Reacts to the day cycle"),
				Map.entry("sphere_lantern", "§7Reacts to the day cycle"),
				Map.entry("floor_lamp_decoration_bat", "§7Scroll while placing to change the number of arms"),
				Map.entry("floor_lamp_decoration_villager", "§7Scroll while placing to change the number of arms"),
				Map.entry("broom", "§7Scroll while placing to change the position"),
				Map.entry("rake", "§7Scroll while placing to change the position"),
				Map.entry("grave_broken", "§7Broken"),
				Map.entry("grave_skeleton", "§7Skeleton"),
				Map.entry("grave_creeper", "§7Creeper")
		);

		BuiltInRegistries.BLOCK.forEach(block -> {
			var id = BuiltInRegistries.BLOCK.getKey(block);

			if (!id.getNamespace().equals("unusual_furniture")) {
				return;
			}

			String path = id.getPath();
			String name = blockOverrides.getOrDefault(
					path,
					capitalizeString(path.replace("_", " "))
			);

			translationBuilder.add(block, name);

			String description = blockDescriptions.get(path);
			if (description == null && path.endsWith("_table_lamp")) {
				description = "§7Look up or down while placing to choose its height";
			}
			if (description == null && path.endsWith("_copper_ceiling_lamp")) {
				description = "§7Right-click with a Wrench to toggle redstone mode";
			}

			if (description != null) {
				translationBuilder.add(
						"block.unusual_furniture." + path + ".description_0",
						description
				);
			}
		});

		BuiltInRegistries.ITEM.forEach(item -> {
			var id = BuiltInRegistries.ITEM.getKey(item);

			if (!id.getNamespace().equals("unusual_furniture")
					|| item instanceof BlockItem) {
				return;
			}

			String path = id.getPath();
			translationBuilder.add(item, capitalizeString(path.replace("_", " ")));
		});
	}

	private String capitalizeString(String string) {
		String[] words = string.toLowerCase(Locale.ROOT).split(" ");
		StringBuilder result = new StringBuilder(string.length());

		for (int i = 0; i < words.length; i++) {
			String word = words[i];

			if (i > 0 && LOWERCASE_WORDS.contains(word)) {
				result.append(word);
			} else if (!word.isEmpty()) {
				result.append(Character.toUpperCase(word.charAt(0)))
						.append(word.substring(1));
			}

			if (i < words.length - 1) {
				result.append(' ');
			}
		}

		return result.toString();
	}
}
//?}

package net.toopa.unusual_furniture.common.reg;

import java.util.Optional;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.UnaryOperator;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import net.toopa.unusual_furniture.CommonAbstraction;
import net.toopa.unusual_furniture.UnusualFurniture;
import net.toopa.unusual_furniture.common.block.BarrierBlock;
import net.toopa.unusual_furniture.common.block.BauhausPotBlock;
import net.toopa.unusual_furniture.common.block.BeamBlock;
import net.toopa.unusual_furniture.common.block.BenchBlock;
import net.toopa.unusual_furniture.common.block.BlackboardMenuBlock;
import net.toopa.unusual_furniture.common.block.BlackstonePotBlock;
import net.toopa.unusual_furniture.common.block.BroomBlock;
import net.toopa.unusual_furniture.common.block.CarvedPlanksBlock;
import net.toopa.unusual_furniture.common.block.CatPlushBlock;
import net.toopa.unusual_furniture.common.block.CeilingLampBlock;
import net.toopa.unusual_furniture.common.block.ChairBlock;
import net.toopa.unusual_furniture.common.block.CoffeeTableBlock;
import net.toopa.unusual_furniture.common.block.ConnectedTableBlock;
import net.toopa.unusual_furniture.common.block.CopperCeilingLampBlock;
import net.toopa.unusual_furniture.common.block.CurtainBlock;
import net.toopa.unusual_furniture.common.block.DecoratedIronBeamBlock;
import net.toopa.unusual_furniture.common.block.DrawerBlock;
import net.toopa.unusual_furniture.common.block.FireHydrantBlock;
import net.toopa.unusual_furniture.common.block.FloorLampDecorationBatBlock;
import net.toopa.unusual_furniture.common.block.FloorLampDecorationVillagerBlock;
import net.toopa.unusual_furniture.common.block.FloorLampSupportBlock;
import net.toopa.unusual_furniture.common.block.FudgePotBlock;
import net.toopa.unusual_furniture.common.block.GraveBlock;
import net.toopa.unusual_furniture.common.block.GreekPotBlock;
import net.toopa.unusual_furniture.common.block.HangingPotBlock;
import net.toopa.unusual_furniture.common.block.HugePotBlock;
import net.toopa.unusual_furniture.common.block.IndustrialTableBlock;
import net.toopa.unusual_furniture.common.block.IronBeamBlock;
import net.toopa.unusual_furniture.common.block.IronLampBlock;
import net.toopa.unusual_furniture.common.block.LargeHangingPotBlock;
import net.toopa.unusual_furniture.common.block.ManholeBlock;
import net.toopa.unusual_furniture.common.block.MushroomPatchBlock;
import net.toopa.unusual_furniture.common.block.OpenRiserStairBlock;
import net.toopa.unusual_furniture.common.block.PebbleBagBlock;
import net.toopa.unusual_furniture.common.block.PlushBlock;
import net.toopa.unusual_furniture.common.block.PosterBlock;
import net.toopa.unusual_furniture.common.block.RailingBlock;
import net.toopa.unusual_furniture.common.block.RakeBlock;
import net.toopa.unusual_furniture.common.block.ShelfBlock;
import net.toopa.unusual_furniture.common.block.SofaBlock;
import net.toopa.unusual_furniture.common.block.SphereLampBlock;
import net.toopa.unusual_furniture.common.block.StonePotBlock;
import net.toopa.unusual_furniture.common.block.StoolBlock;
import net.toopa.unusual_furniture.common.block.TableBlock;
import net.toopa.unusual_furniture.common.block.TableLampBlock;
import net.toopa.unusual_furniture.common.block.TallTerracottaPotBlock;
import net.toopa.unusual_furniture.common.block.ToolboxBlock;
import net.toopa.unusual_furniture.common.block.TrashBlock;
import net.toopa.unusual_furniture.common.block.TropicalPlantBlock;
import net.toopa.unusual_furniture.common.block.WallClockBlock;
import net.toopa.unusual_furniture.common.block.WallMushroomPatchBlock;
import net.toopa.unusual_furniture.common.block.WallTropicalPlantBlock;
import net.toopa.unusual_furniture.common.block.WaterPlantsBlock;
import net.toopa.unusual_furniture.common.block.WaterPlantsLandBlock;
import net.toopa.unusual_furniture.common.block.WeatheringCopperCeilingLampBlock;
import net.toopa.unusual_furniture.common.block.WoodenHangingPotBlock;
import net.toopa.unusual_furniture.common.item.BagBlockItem;
import net.toopa.unusual_furniture.common.item.FrostBagItem;
import net.toopa.unusual_furniture.common.item.BroomBlockItem;
import net.toopa.unusual_furniture.common.item.CurtainBlockItem;
import net.toopa.unusual_furniture.common.item.FloorLampDecorationBlockItem;
import net.toopa.unusual_furniture.common.item.HangingPotBlockItem;
import net.toopa.unusual_furniture.common.item.OpenRiserStairBlockItem;
import net.toopa.unusual_furniture.common.item.PlushItem;
import net.toopa.unusual_furniture.common.item.TableLampBlockItem;
import net.toopa.unusual_furniture.common.item.ClothItem;
import net.toopa.unusual_furniture.common.item.WaterBagBlockItem;
import net.toopa.unusual_furniture.common.util.DyeSet;
import net.toopa.unusual_furniture.common.util.RegistryGroup;
import net.toopa.unusual_furniture.common.util.WoodSet;
import org.jspecify.annotations.Nullable;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.WeatheringCopper.WeatherState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public final class UFObjects {

	private UFObjects() {}

	/* --------------------------------------------------------------------- */
	/* Creative-tab grouping                                                 */
	/* --------------------------------------------------------------------- */

	public static final RegistryGroup<Block> BLOCKS = new RegistryGroup<>();
	public static final RegistryGroup<Item> ITEM = new RegistryGroup<>();

	public static final RegistryGroup<Block> FURNITURE_BLOCKS = BLOCKS.child();
	public static final RegistryGroup<Block> BUILDING_BLOCKS = BLOCKS.child();
	public static final RegistryGroup<Block> PROPS_BLOCKS = BLOCKS.child();

	public static final RegistryGroup<Item> FURNITURE_ITEMS = ITEM.child();
	public static final RegistryGroup<Item> BUILDING_ITEMS = ITEM.child();
	public static final RegistryGroup<Item> PROPS_ITEMS = ITEM.child();

	/* --------------------------------------------------------------------- */
	/* Variant lookup                                                        */
	/* --------------------------------------------------------------------- */

	public static final Map<Block, WoodSet> BLOCK_TO_WOODSET = new LinkedHashMap<>();
	public static final Map<Block, DyeSet> BLOCK_TO_DYESET = new LinkedHashMap<>();

	public static final Map<String, WoodSet> WOOD_SETS = new LinkedHashMap<>();

	/** The cloth of each colour. */
	public static final Map<DyeColor, ClothItem> CLOTHS = new EnumMap<>(DyeColor.class);

	public static final List<Block> LOOT_TABLE_BLACKLIST = new ArrayList<>();

	/** Next oxidation stage of each weathering copper block. */
	public static final Map<Block, Block> COPPER_OXIDATION = new LinkedHashMap<>();
	/** Waxed version of each unwaxed copper block. */
	public static final BiMap<Block, Block> COPPER_WAXING = HashBiMap.create();

	/* --------------------------------------------------------------------- */
	/* Per-type registries                                                   */
	/* --------------------------------------------------------------------- */

	public static final RegistryGroup<Block> TABLE_BLOCKS = FURNITURE_BLOCKS.child();
	public static final RegistryGroup<Item> TABLE_ITEMS = FURNITURE_ITEMS.child("tables");

	public static final RegistryGroup<Block> WOODEN_TABLE_BLOCKS = TABLE_BLOCKS.child();
	public static final RegistryGroup<Item> WOODEN_TABLE_ITEMS = TABLE_ITEMS.child("wooden_tables");

	// Shown on its own in the creative tab (a group would be a folder)
	public static final RegistryGroup<Block> COFFEE_TABLE_BLOCKS = FURNITURE_BLOCKS.child();
	public static final RegistryGroup<Item> COFFEE_TABLE_ITEMS = FURNITURE_ITEMS.child();

	// Legacy blocks: still registered so they stay in worlds, but not in any creative tab and not craftable
	public static final RegistryGroup<Block> LEGACY_TABLE_BLOCKS = FURNITURE_BLOCKS.child();
	public static final RegistryGroup<Item> LEGACY_TABLE_ITEMS = ITEM.child();

	public static final RegistryGroup<Block> LEGACY_WOODEN_TABLE_BLOCKS = LEGACY_TABLE_BLOCKS.child();
	public static final RegistryGroup<Item> LEGACY_WOODEN_TABLE_ITEMS = LEGACY_TABLE_ITEMS.child();

	public static final RegistryGroup<Block> CHAIR_BLOCKS = FURNITURE_BLOCKS.child();
	public static final RegistryGroup<Item> CHAIR_ITEMS = FURNITURE_ITEMS.child("chairs");

	public static final RegistryGroup<Block> STOOL_BLOCKS = FURNITURE_BLOCKS.child();
	public static final RegistryGroup<Item> STOOL_ITEMS = FURNITURE_ITEMS.child("stools");

	public static final RegistryGroup<Block> SOFA_BLOCKS = FURNITURE_BLOCKS.child();
	public static final RegistryGroup<Item> SOFA_ITEMS = FURNITURE_ITEMS.child("sofas");

	public static final RegistryGroup<Block> CEILING_LAMP_BLOCKS = FURNITURE_BLOCKS.child();
	public static final RegistryGroup<Item> CEILING_LAMP_ITEMS = FURNITURE_ITEMS.child("ceiling_lamps");

	public static final RegistryGroup<Block> WOODEN_CEILING_LAMP_BLOCKS = CEILING_LAMP_BLOCKS.child();
	public static final RegistryGroup<Item> WOODEN_CEILING_LAMP_ITEMS = CEILING_LAMP_ITEMS.child("wooden_ceiling_lamps");

	public static final RegistryGroup<Block> COPPER_CEILING_LAMP_BLOCKS = CEILING_LAMP_BLOCKS.child();
	public static final RegistryGroup<Item> COPPER_CEILING_LAMP_ITEMS = CEILING_LAMP_ITEMS.child("copper_ceiling_lamps");

	public static final RegistryGroup<Block> DRAWER_BLOCKS = FURNITURE_BLOCKS.child();
	public static final RegistryGroup<Item> DRAWER_ITEMS = FURNITURE_ITEMS.child("drawers");

	public static final RegistryGroup<Block> BENCH_BLOCKS = FURNITURE_BLOCKS.child();
	public static final RegistryGroup<Item> BENCH_ITEMS = FURNITURE_ITEMS.child("benches");

	public static final RegistryGroup<Block> CURTAIN_BLOCKS = FURNITURE_BLOCKS.child();
	public static final RegistryGroup<Item> CURTAIN_ITEMS = FURNITURE_ITEMS.child("curtains");

	public static final RegistryGroup<Item> CLOTH_ITEMS = FURNITURE_ITEMS.child("cloths");

	public static final RegistryGroup<Block> SHELF_BLOCKS = FURNITURE_BLOCKS.child();
	public static final RegistryGroup<Item> SHELF_ITEMS = FURNITURE_ITEMS.child("shelves");

	public static final RegistryGroup<Block> BAG_BLOCKS = PROPS_BLOCKS.child();
	public static final RegistryGroup<Item> BAG_ITEMS = PROPS_ITEMS.child("bags");

	public static final RegistryGroup<Block> POT_BLOCKS = PROPS_BLOCKS.child();
	public static final RegistryGroup<Item> POT_ITEMS = PROPS_ITEMS.child("pots");

	public static final RegistryGroup<Block> FIRE_HYDRANT_BLOCKS = PROPS_BLOCKS.child();
	public static final RegistryGroup<Item> FIRE_HYDRANT_ITEMS = PROPS_ITEMS.child("fire_hydrants");

	public static final RegistryGroup<Block> BARRIER_BLOCKS = PROPS_BLOCKS.child();
	public static final RegistryGroup<Item> BARRIER_ITEMS = PROPS_ITEMS.child("barriers");

	public static final RegistryGroup<Block> WOODEN_BARRIER_BLOCKS = BARRIER_BLOCKS.child();
	public static final RegistryGroup<Item> WOODEN_BARRIER_ITEMS = BARRIER_ITEMS.child("wooden_barriers");

	public static final RegistryGroup<Block> TRASH_BLOCKS = PROPS_BLOCKS.child();
	public static final RegistryGroup<Item> TRASH_ITEMS = PROPS_ITEMS.child("trash_cans");

	public static final RegistryGroup<Block> CLOCK_BLOCKS = PROPS_BLOCKS.child();
	public static final RegistryGroup<Item> CLOCK_ITEMS = PROPS_ITEMS.child("clocks");

	public static final RegistryGroup<Block> TABLE_LAMP_BLOCKS = PROPS_BLOCKS.child();
	public static final RegistryGroup<Item> TABLE_LAMP_ITEMS = PROPS_ITEMS.child("table_lamps");

	public static final RegistryGroup<Item> PLUSH_ITEMS = PROPS_ITEMS.child("plushes");

	// Legacy blocks: plushes are entities now, the blocks only stay to turn into them in old worlds
	public static final RegistryGroup<Block> LEGACY_PLUSH_BLOCKS = PROPS_BLOCKS.child();

	public static final RegistryGroup<Block> BLACKBOARD_MENU_BLOCKS = PROPS_BLOCKS.child();
	public static final RegistryGroup<Item> BLACKBOARD_MENU_ITEMS = PROPS_ITEMS.child("blackboard_menus");

	public static final RegistryGroup<Block> GRAVE_BLOCKS = PROPS_BLOCKS.child();
	public static final RegistryGroup<Item> GRAVE_ITEMS = PROPS_ITEMS.child("graves");

	public static final RegistryGroup<Block> CARVED_PLANK_BLOCKS = BUILDING_BLOCKS.child();
	public static final RegistryGroup<Item> CARVED_PLANK_ITEMS = BUILDING_ITEMS.child("carved_planks");

	public static final RegistryGroup<Block> OPEN_RISER_STAIR_BLOCKS = BUILDING_BLOCKS.child();
	public static final RegistryGroup<Item> OPEN_RISER_STAIR_ITEMS = BUILDING_ITEMS.child("open_riser_stairs");

	public static final RegistryGroup<Block> RAILING_BLOCKS = BUILDING_BLOCKS.child();
	public static final RegistryGroup<Item> RAILING_ITEMS = BUILDING_ITEMS.child("railings");

	public static final RegistryGroup<Block> BEAM_BLOCKS = BUILDING_BLOCKS.child();
	public static final RegistryGroup<Item> BEAM_ITEMS = BUILDING_ITEMS.child("beams");

	public static final RegistryGroup<Block> WOODEN_BEAM_BLOCKS = BEAM_BLOCKS.child();
	public static final RegistryGroup<Item> WOODEN_BEAM_ITEMS = BEAM_ITEMS.child("wooden_beams");

	public static final RegistryGroup<Block> FLOOR_LAMP_BLOCKS = BUILDING_BLOCKS.child();
	public static final RegistryGroup<Item> FLOOR_LAMP_ITEMS = BUILDING_ITEMS.child("floor_lamps");

	public static final RegistryGroup<Block> LAMP_BLOCKS = BUILDING_BLOCKS.child();
	public static final RegistryGroup<Item> LAMP_ITEMS = BUILDING_ITEMS.child("lamps");

	/* --------------------------------------------------------------------- */
	/* Variant definitions                                                   */
	/* --------------------------------------------------------------------- */

	public record WoodDef(String name, Block plank, Block log, Block wood) {
	}

	public record DyeDef(String name, Block wool) {
	}

	public static final List<WoodDef> WOODS = List.of(
			new WoodDef("oak", Blocks.OAK_PLANKS, Blocks.OAK_LOG, Blocks.OAK_WOOD),
			new WoodDef("spruce", Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_LOG, Blocks.SPRUCE_WOOD),
			new WoodDef("birch", Blocks.BIRCH_PLANKS, Blocks.BIRCH_LOG, Blocks.BIRCH_WOOD),
			new WoodDef("jungle", Blocks.JUNGLE_PLANKS, Blocks.JUNGLE_LOG, Blocks.JUNGLE_WOOD),
			new WoodDef("acacia", Blocks.ACACIA_PLANKS, Blocks.ACACIA_LOG, Blocks.ACACIA_WOOD),
			new WoodDef("dark_oak", Blocks.DARK_OAK_PLANKS, Blocks.DARK_OAK_LOG, Blocks.DARK_OAK_WOOD),
			new WoodDef("mangrove", Blocks.MANGROVE_PLANKS, Blocks.MANGROVE_LOG, Blocks.MANGROVE_WOOD),
			new WoodDef("cherry", Blocks.CHERRY_PLANKS, Blocks.CHERRY_LOG, Blocks.CHERRY_WOOD),
			new WoodDef("bamboo", Blocks.BAMBOO_PLANKS, Blocks.BAMBOO_BLOCK, Blocks.BAMBOO_BLOCK),
			new WoodDef("crimson", Blocks.CRIMSON_PLANKS, Blocks.CRIMSON_STEM, Blocks.CRIMSON_HYPHAE),
			new WoodDef("warped", Blocks.WARPED_PLANKS, Blocks.WARPED_STEM, Blocks.WARPED_HYPHAE)
	);

	public static final List<DyeDef> DYES = List.of(
			new DyeDef("white", Blocks.WHITE_WOOL),
			new DyeDef("light_gray", Blocks.LIGHT_GRAY_WOOL),
			new DyeDef("gray", Blocks.GRAY_WOOL),
			new DyeDef("black", Blocks.BLACK_WOOL),
			new DyeDef("brown", Blocks.BROWN_WOOL),
			new DyeDef("red", Blocks.RED_WOOL),
			new DyeDef("orange", Blocks.ORANGE_WOOL),
			new DyeDef("yellow", Blocks.YELLOW_WOOL),
			new DyeDef("lime", Blocks.LIME_WOOL),
			new DyeDef("green", Blocks.GREEN_WOOL),
			new DyeDef("cyan", Blocks.CYAN_WOOL),
			new DyeDef("light_blue", Blocks.LIGHT_BLUE_WOOL),
			new DyeDef("blue", Blocks.BLUE_WOOL),
			new DyeDef("purple", Blocks.PURPLE_WOOL),
			new DyeDef("magenta", Blocks.MAGENTA_WOOL),
			new DyeDef("pink", Blocks.PINK_WOOL)
	);

	/* --------------------------------------------------------------------- */
	/* Items                                                                 */
	/* --------------------------------------------------------------------- */

	public static final Item SCREW =
			registerItem("screw", new Item(new Item.Properties()), PROPS_ITEMS);

	public static final Block FLOOR_LAMP_SUPPORT =
			registerBlock("floor_lamp_support", new FloorLampSupportBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BEDROCK)), BLOCKS);

	/* --------------------------------------------------------------------- */
	/* Init                                                                  */
	/* --------------------------------------------------------------------- */

	public static void init() {
		setup();
		registerBlocks();
		registerItems();
	}

	/** Fills the groups and copper maps, without touching the registries. */
	public static void setup() {
		/* ---------- Wood furniture ---------- */

		for (WoodDef wood : WOODS) {
			String w = wood.name();

			TableBlock legacyTable = registerLegacyTable("legacy_" + w + "_table", wood.plank(),
					p -> p.strength(1.0F, 10.0F)
							.noOcclusion()
							.ignitedByLava()
							.instrument(NoteBlockInstrument.BASS));
			ConnectedTableBlock table = registerTable(w + "_table", wood.plank(),
					p -> p.strength(1.0F, 10.0F)
							.noOcclusion()
							.ignitedByLava()
							.instrument(NoteBlockInstrument.BASS));
			ChairBlock chair = registerChair(w + "_chair", wood.plank(),
					p -> p.strength(1.0F, 10.0F)
							.noOcclusion()
							.ignitedByLava()
							.instrument(NoteBlockInstrument.BASS));
			StoolBlock stool = registerStool(w + "_stool", wood.plank(),
					p -> p.strength(1.0F, 10.0F)
							.noOcclusion()
							.ignitedByLava()
							.instrument(NoteBlockInstrument.BASS));
			CeilingLampBlock lamp = registerCeilingLamp(w + "_ceiling_lamp", wood.plank(),
					p -> p.strength(1.0F, 10.0F)
							.noOcclusion()
							.dynamicShape()
							.ignitedByLava()
							.instrument(NoteBlockInstrument.BASS));
			DrawerBlock drawer = registerDrawer(w + "_drawer", wood.plank(),
					p -> p.strength(1.0F, 10.0F)
							.noOcclusion()
							.dynamicShape()
							.ignitedByLava()
							.instrument(NoteBlockInstrument.BASS));
			BenchBlock bench = registerBench(w + "_bench", wood.plank(),
					p -> p.strength(1.0F, 10.0F)
							.noOcclusion()
							.dynamicShape()
							.ignitedByLava()
							.instrument(NoteBlockInstrument.BASS));
			ShelfBlock shelf = registerShelf(w + "_shelf", wood.plank(),
					p -> p.sound(wood.plank().defaultBlockState().getSoundType())
							.strength(1.0F, 10.0F)
							.noOcclusion());
			CarvedPlanksBlock carved = registerCarvedPlanks("carved_" + w + "_planks", wood.plank(),
					p -> p.strength(1.0F, 10.0F)
							.dynamicShape()
							.ignitedByLava()
							.instrument(NoteBlockInstrument.BASS));
			OpenRiserStairBlock stairs = registerOpenRiserStair(w + "_open_riser_stairs", wood.plank(),
					p -> p.strength(1.0F, 10.0F)
							.noOcclusion()
							.ignitedByLava()
							.instrument(NoteBlockInstrument.BASS));
			RailingBlock railing = registerRailing(w + "_railing", wood.plank(),
					p -> p.strength(1.0F, 10.0F)
							.noOcclusion()
							.dynamicShape()
							.ignitedByLava()
							.instrument(NoteBlockInstrument.BASS));
			BeamBlock beam = registerBeam(w + "_beam", wood.plank(),
					p -> p.strength(1.0F, 10.0F)
							.noOcclusion()
							.ignitedByLava()
							.instrument(NoteBlockInstrument.BASS));
			BarrierBlock barrier = registerWoodenBarrier(w + "_barrier", wood.plank(),
					p -> p.strength(1.0F, 10.0F)
							.noOcclusion()
							.ignitedByLava()
							.instrument(NoteBlockInstrument.BASS));
			TrashBlock trash = registerTrashBlock(w + "_trash", wood.plank(),
					p -> p.sound(SoundType.METAL)
							.strength(1.0F, 10.0F)
							.noOcclusion()
							.dynamicShape()
							.mapColor(MapColor.METAL));
			WallClockBlock clock = registerWallClockBlock(w + "_clock", wood.plank(),
					p -> p.sound(SoundType.WOOD)
							.strength(1.0F, 10.0F)
							.noOcclusion());
			BlackboardMenuBlock blackboardMenu = registerBlackboardMenuBlock(w + "_blackboard_menu", wood.plank(),
					p -> p.sound(SoundType.WOOD)
							.strength(1.0F, 10.0F)
							.noOcclusion());

			WoodSet set = new WoodSet(
					wood.plank(), wood.log(), wood.wood(),
					legacyTable, table, chair, stool, lamp,
					drawer, bench, shelf, carved, stairs,
					railing, beam, barrier, trash, clock,
					blackboardMenu
			);

			WOOD_SETS.put(w, set);

			for (Block block : set.stream().toList()) {
				BLOCK_TO_WOODSET.put(block, set);
			}
		}

		/* ---------- Dye furniture ---------- */

		for (DyeDef dye : DYES) {
			// One sofa per wood, in a sub group (creative folder) per colour
			RegistryGroup<Block> dyeSofaBlocks = SOFA_BLOCKS.child();
			RegistryGroup<Item> dyeSofaItems = SOFA_ITEMS.child(dye.name() + "_sofas");
			Map<String, SofaBlock> sofas = new LinkedHashMap<>();
			for (WoodDef wood : WOODS) {
				SofaBlock sofa = registerSofa(wood.name() + "_" + dye.name() + "_sofa", dye.wool(),
						p -> p.sound(SoundType.WOOD)
								.strength(1.0F, 10.0F)
								.noOcclusion()
								.dynamicShape()
								.ignitedByLava()
								.instrument(NoteBlockInstrument.BASS),
						dyeSofaBlocks, dyeSofaItems);
				sofas.put(wood.name(), sofa);
				BLOCK_TO_WOODSET.put(sofa, WOOD_SETS.get(wood.name()));
			}
			CurtainBlock curtain = registerCurtain(dye.name() + "_curtain", dye.wool(),
					p -> p.sound(SoundType.WOOL)
							.strength(0.5F, 10.0F)
							.noOcclusion()
							.dynamicShape());
			TableLampBlock floorLamp = registerTableLamp(dye.name() + "_table_lamp", dye.wool(),
					p -> p.sound(SoundType.WOOD)
							.strength(1.0F, 10.0F)
							.noOcclusion()
							.dynamicShape());

			DyeColor color = DyeColor.byName(dye.name(), DyeColor.WHITE);
			CLOTHS.put(color, registerItem(dye.name() + "_cloth", new ClothItem(color, new Item.Properties()), CLOTH_ITEMS));

			DyeSet set = new DyeSet(dye.wool(), Collections.unmodifiableMap(sofas), curtain, floorLamp);
			for (Block block : set.stream().toList()) {
				BLOCK_TO_DYESET.put(block, set);
			}
		}

		/* ---------- Copper oxidation ---------- */

		COPPER_OXIDATION.put(COPPER_CEILING_LAMP, EXPOSED_COPPER_CEILING_LAMP);
		COPPER_OXIDATION.put(EXPOSED_COPPER_CEILING_LAMP, WEATHERED_COPPER_CEILING_LAMP);
		COPPER_OXIDATION.put(WEATHERED_COPPER_CEILING_LAMP, OXIDIZED_COPPER_CEILING_LAMP);
		COPPER_WAXING.put(COPPER_CEILING_LAMP, WAXED_COPPER_CEILING_LAMP);
		COPPER_WAXING.put(EXPOSED_COPPER_CEILING_LAMP, WAXED_EXPOSED_COPPER_CEILING_LAMP);
		COPPER_WAXING.put(WEATHERED_COPPER_CEILING_LAMP, WAXED_WEATHERED_COPPER_CEILING_LAMP);
		COPPER_WAXING.put(OXIDIZED_COPPER_CEILING_LAMP, WAXED_OXIDIZED_COPPER_CEILING_LAMP);
		COPPER_OXIDATION.forEach(CommonAbstraction.INSTANCE::registerOxidizable);
		COPPER_WAXING.forEach(CommonAbstraction.INSTANCE::registerWaxable);

		LOOT_TABLE_BLACKLIST.add(FLOOR_LAMP_SUPPORT);
	}

	// Split so Forge, which only unlocks one registry at a time, can call them from separate RegisterEvents
	public static void registerBlocks() {
		BLOCKS.forEachEntry((block, id) -> Registry.register(BuiltInRegistries.BLOCK, id, block));
	}

	public static void registerItems() {
		ITEM.forEachEntry((item, id) -> Registry.register(BuiltInRegistries.ITEM, id, item));
	}

	/* --------------------------------------------------------------------- */
	/* Other blocks                                                          */
	/* --------------------------------------------------------------------- */

	public static final IndustrialTableBlock LEGACY_INDUSTRIAL_TABLE = registerIndustrialTable("legacy_industrial_table",
			p -> p.sound(SoundType.METAL)
					.strength(1.0F, 10.0F)
					.noOcclusion()
					.dynamicShape()
					.mapColor(MapColor.METAL)
					.requiresCorrectToolForDrops());
	public static final CoffeeTableBlock COFFEE_TABLE = registerCoffeeTable("coffee_table",
			p -> p.sound(SoundType.METAL)
					.strength(1.0F, 10.0F)
					.noOcclusion()
					.dynamicShape()
					.mapColor(MapColor.METAL)
					.requiresCorrectToolForDrops());
	public static final WeatheringCopperCeilingLampBlock COPPER_CEILING_LAMP = registerCopperLamp("copper_ceiling_lamp", WeatherState.UNAFFECTED, MapColor.COLOR_ORANGE);
	public static final WeatheringCopperCeilingLampBlock EXPOSED_COPPER_CEILING_LAMP = registerCopperLamp("exposed_copper_ceiling_lamp", WeatherState.EXPOSED, MapColor.TERRACOTTA_LIGHT_GRAY);
	public static final WeatheringCopperCeilingLampBlock WEATHERED_COPPER_CEILING_LAMP = registerCopperLamp("weathered_copper_ceiling_lamp", WeatherState.WEATHERED, MapColor.WARPED_STEM);
	public static final WeatheringCopperCeilingLampBlock OXIDIZED_COPPER_CEILING_LAMP = registerCopperLamp("oxidized_copper_ceiling_lamp", WeatherState.OXIDIZED, MapColor.WARPED_NYLIUM);
	public static final CopperCeilingLampBlock WAXED_COPPER_CEILING_LAMP = registerWaxedCopperLamp("waxed_copper_ceiling_lamp", COPPER_CEILING_LAMP);
	public static final CopperCeilingLampBlock WAXED_EXPOSED_COPPER_CEILING_LAMP = registerWaxedCopperLamp("waxed_exposed_copper_ceiling_lamp", EXPOSED_COPPER_CEILING_LAMP);
	public static final CopperCeilingLampBlock WAXED_WEATHERED_COPPER_CEILING_LAMP = registerWaxedCopperLamp("waxed_weathered_copper_ceiling_lamp", WEATHERED_COPPER_CEILING_LAMP);
	public static final CopperCeilingLampBlock WAXED_OXIDIZED_COPPER_CEILING_LAMP = registerWaxedCopperLamp("waxed_oxidized_copper_ceiling_lamp", OXIDIZED_COPPER_CEILING_LAMP);
	public static final DecoratedIronBeamBlock DECORATED_IRON_BEAM = registerDecoratedIronBeam("decorated_iron_beam",
			p -> p.sound(SoundType.NETHERITE_BLOCK)
					.strength(1.0F, 10.0F)
					.noOcclusion()
					.mapColor(MapColor.METAL)
					.requiresCorrectToolForDrops());
	public static final IronBeamBlock IRON_BEAM = registerIronBeam("iron_beam",
			p -> p.sound(SoundType.NETHERITE_BLOCK)
					.strength(1.0F, 10.0F)
					.noOcclusion()
					.mapColor(MapColor.METAL)
					.requiresCorrectToolForDrops());

	public static final FloorLampDecorationBatBlock FLOOR_LAMP_DECORATION_BAT = registerFloorLampDecorationBatBlock("floor_lamp_decoration_bat",
			p -> p.sound(SoundType.NETHERITE_BLOCK)
					.strength(1.0F, 10.0F)
					.noOcclusion()
					.dynamicShape()
					.mapColor(MapColor.METAL));
	public static final FloorLampDecorationVillagerBlock FLOOR_LAMP_DECORATION_VILLAGER = registerFloorLampDecorationVillagerBlock("floor_lamp_decoration_villager",
			p -> p.sound(SoundType.NETHERITE_BLOCK)
					.strength(1.0F, 10.0F)
					.noOcclusion()
					.dynamicShape()
					.mapColor(MapColor.METAL));
	public static final IronLampBlock IRON_LAMP = registerIronLampBlock("street_lantern",
			p -> p.sound(SoundType.NETHERITE_BLOCK)
					.strength(1.0F, 10.0F)
					.noOcclusion()
					.dynamicShape()
					.mapColor(MapColor.METAL));
	public static final SphereLampBlock SPHERE_LAMP = registerSphereLampBlock("sphere_lantern",
			p -> p.sound(SoundType.GLASS)
					.strength(1.0F, 10.0F)
					.noOcclusion()
					.dynamicShape());

	public static final TropicalPlantBlock TROPICAL_PLANT = registerTropicalPlantBlock("bag_of_tropical_plants", "tropical_plant_wall",
			p -> p.sound(SoundType.BIG_DRIPLEAF)
					.instabreak()
					.noCollission()
					.noOcclusion()
					.pushReaction(PushReaction.DESTROY)
					.dynamicShape());
	public static final MushroomPatchBlock MUSHROOM_PATCH = registerMushroomPatchBlock("bag_of_mushrooms", "mushroom_patch_wall",
			p -> p.sound(SoundType.GRASS)
					.instabreak()
					.noCollission()
					.noOcclusion()
					.pushReaction(PushReaction.DESTROY)
					.dynamicShape());
	public static final WaterPlantsLandBlock WATER_PLANTS = registerWaterPlantsBlock("bag_of_water_plants", "water_plant",
			p -> p.sound(SoundType.SMALL_DRIPLEAF)
					.instabreak()
					.noCollission()
					.pushReaction(PushReaction.DESTROY)
					.offsetType(BlockBehaviour.OffsetType.XZ)
					.mapColor(MapColor.PLANT),
			p -> p.sound(SoundType.LILY_PAD)
					.instabreak()
					.noCollission()
					.noOcclusion()
					.pushReaction(PushReaction.DESTROY)
					.offsetType(BlockBehaviour.OffsetType.XYZ)
					.dynamicShape()
					.mapColor(MapColor.PLANT));
	public static final PebbleBagBlock PEBBLE_BAG = registerPebbleBagBlock("bag_of_pebbles",
			p -> p.strength(1.0F, 0.0F)
					.noOcclusion()
					.pushReaction(PushReaction.DESTROY)
					.dynamicShape()
					.mapColor(MapColor.STONE));
	public static final FrostBagItem FROST_BAG = registerItem("bag_of_frost", new FrostBagItem(new Item.Properties()), BAG_ITEMS);
	public static final GreekPotBlock GREEK_POT = registerGreekPotBlock("greek_pot",
			p -> p.sound(SoundType.DECORATED_POT)
					.strength(1.0F, 10.0F)
					.noOcclusion()
					.instrument(NoteBlockInstrument.BASEDRUM));
	public static final HugePotBlock HUGE_POT = registerHugePotBlock("huge_pot",
			p -> p.sound(SoundType.DECORATED_POT)
					.strength(1.0F, 10.0F)
					.noOcclusion()
					.instrument(NoteBlockInstrument.BASEDRUM));
	public static final StonePotBlock STONE_POT = registerStonePotBlock("stone_pot",
			p -> p.sound(SoundType.DECORATED_POT)
					.strength(1.0F, 10.0F)
					.noOcclusion()
					.instrument(NoteBlockInstrument.BASEDRUM));
	public static final TallTerracottaPotBlock TALL_TERRACOTTA_POT = registerTallTerracottaPotBlock("tall_terracotta_pot",
			p -> p.sound(SoundType.DECORATED_POT)
					.strength(1.0F, 10.0F)
					.noOcclusion()
					.instrument(NoteBlockInstrument.BASEDRUM));
	public static final BauhausPotBlock BAUHAUS_POT = registerBauhausPotBlock("bauhaus_pot",
			p -> p.sound(SoundType.DECORATED_POT)
					.strength(1.0F, 10.0F)
					.noOcclusion()
					.instrument(NoteBlockInstrument.BASEDRUM));
	public static final BlackstonePotBlock BLACKSTONE_POT = registerBlackstonePotBlock("blackstone_pot",
			p -> p.sound(SoundType.DECORATED_POT)
					.strength(1.0F, 10.0F)
					.noOcclusion()
					.instrument(NoteBlockInstrument.BASEDRUM));
	public static final FudgePotBlock FUDGE_POT = registerFudgePotBlock("fudge_pot",
			p -> p.sound(SoundType.DECORATED_POT)
					.strength(1.0F, 10.0F)
					.noOcclusion()
					.instrument(NoteBlockInstrument.BASEDRUM));
	public static final HangingPotBlock HANGING_POT = registerHangingPotBlock("hanging_pot",
			p -> p.sound(SoundType.DECORATED_POT)
					.strength(1.0F, 10.0F)
					.noOcclusion()
					.instrument(NoteBlockInstrument.BASEDRUM));
	public static final LargeHangingPotBlock LARGE_HANGING_POT = registerLargeHangingPotBlock("large_hanging_pot",
			p -> p.sound(SoundType.DECORATED_POT)
					.strength(1.0F, 10.0F)
					.noOcclusion()
					.instrument(NoteBlockInstrument.BASEDRUM));
	public static final WoodenHangingPotBlock WOODEN_HANGING_POT = registerWoodenHangingPotBlock("wooden_hanging_pot",
			p -> p.sound(SoundType.WOOD)
					.strength(1.0F, 10.0F)
					.noOcclusion()
					.instrument(NoteBlockInstrument.BASEDRUM));
	public static final PosterBlock POSTER = registerPosterBlock("poster",
			p -> p.sound(new SoundType(1.0F, 1.0F, SoundEvents.BOOK_PAGE_TURN, SoundEvents.BOOK_PAGE_TURN, SoundEvents.BOOK_PAGE_TURN, SoundEvents.BOOK_PAGE_TURN, SoundEvents.BOOK_PAGE_TURN))
					.strength(0.01F, 10.0F)
					.noOcclusion()
					.dynamicShape()
					.instrument(NoteBlockInstrument.BASEDRUM));
	public static final FireHydrantBlock FIRE_HYDRANT = registerFireHydrantBlock("fire_hydrant",
			p -> p.sound(SoundType.NETHERITE_BLOCK)
					.strength(1.0F, 10.0F)
					.noOcclusion()
					.mapColor(MapColor.METAL));
	public static final FireHydrantBlock EMERGENCY_FIRE_HYDRANT = registerFireHydrantBlock("emergency_fire_hydrant",
			p -> p.sound(SoundType.NETHERITE_BLOCK)
					.strength(1.0F, 10.0F)
					.noOcclusion()
					.mapColor(MapColor.METAL));
	public static final ManholeBlock MANHOLE = registerManholeBlock("manhole",
			p -> p.sound(SoundType.NETHERITE_BLOCK)
					.strength(1.0F, 10.0F)
					.noOcclusion()
					.dynamicShape()
					.mapColor(MapColor.METAL));
	public static final ToolboxBlock TOOLBOX = registerToolboxBlock("toolbox",
			p -> p.sound(SoundType.METAL)
					.strength(1.0F, 10.0F)
					.noOcclusion()
					.dynamicShape()
					.mapColor(MapColor.METAL));
	public static final BarrierBlock WARNING_BARRIER = registerBarrierBlock("warning_barrier",
			p -> p.sound(SoundType.NETHERITE_BLOCK)
					.strength(1.0F, 10.0F)
					.noOcclusion()
					.mapColor(MapColor.METAL));
	public static final BarrierBlock ROAD_WORKS_BARRIER = registerBarrierBlock("road_works_barrier",
			p -> p.sound(SoundType.NETHERITE_BLOCK)
					.strength(1.0F, 10.0F)
					.noOcclusion()
					.mapColor(MapColor.METAL));
	public static final BarrierBlock DANGER_BARRIER = registerBarrierBlock("danger_barrier",
			p -> p.sound(SoundType.NETHERITE_BLOCK)
					.strength(1.0F, 10.0F)
					.noOcclusion()
					.mapColor(MapColor.METAL));
	public static final PlushBlock LEGACY_PIG_PLUSH = registerLegacyPlushBlock("pig_plush",
			p -> p.sound(SoundType.WOOL)
					.strength(0.7F, 10.0F)
					.noOcclusion()
					.dynamicShape());
	public static final PlushBlock LEGACY_COW_PLUSH = registerLegacyPlushBlock("cow_plush",
			p -> p.sound(SoundType.WOOL)
					.strength(0.7F, 10.0F)
					.noOcclusion()
					.dynamicShape());
	public static final CatPlushBlock LEGACY_CAT_PLUSH = registerLegacyCatPlushBlock("cat_plush",
			p -> p.sound(SoundType.WOOL)
					.strength(0.7F, 10.0F)
					.noOcclusion()
					.dynamicShape());
	public static final PlushItem PIG_PLUSH = registerPlushItem("pig_plush");
	public static final PlushItem COW_PLUSH = registerPlushItem("cow_plush");
	public static final PlushItem CAT_PLUSH = registerPlushItem("cat_plush");
	public static final BroomBlock BROOM = registerBroomBlock("broom",
			p -> p.sound(SoundType.WOOD)
					.strength(1.0F, 10.0F)
					.noOcclusion()
					.dynamicShape());
	public static final RakeBlock RAKE = registerRakeBlock("rake",
			p -> p.sound(SoundType.WOOD)
					.strength(1.0F, 10.0F)
					.noOcclusion()
					.dynamicShape());
	public static final GraveBlock GRAVE_BROKEN = registerGraveBlock("grave_broken",
			p -> p.strength(1.0F, 10.0F)
					.noOcclusion()
					.mapColor(MapColor.STONE));
	public static final GraveBlock GRAVE_SKELETON = registerGraveBlock("grave_skeleton",
			p -> p.strength(1.0F, 10.0F)
					.noOcclusion()
					.mapColor(MapColor.STONE));
	public static final GraveBlock GRAVE_CREEPER = registerGraveBlock("grave_creeper",
			p -> p.strength(1.0F, 10.0F)
					.noOcclusion()
					.mapColor(MapColor.STONE));

	/* --------------------------------------------------------------------- */
	/* Registration wrappers                                                 */
	/* --------------------------------------------------------------------- */

	private static <T extends Block> T registerWithItem(
			String name,
			Function<BlockBehaviour.Properties, T> blockFactory,
			BlockBehaviour.Properties properties,
			@Nullable BiFunction<Block, Item.Properties, ? extends BlockItem> itemFactory,
			RegistryGroup<Block> blockGroup,
			RegistryGroup<Item> itemGroup
	) {
		T block = blockFactory.apply(properties);
		blockGroup.add(block, UnusualFurniture.id(name));
		if (itemFactory != null) {
			Item item = itemFactory.apply(block, new Item.Properties());
			itemGroup.add(item, UnusualFurniture.id(name));
		}
		return block;
	}

	private static <T extends Block> T simple(
			String name,
			Function<BlockBehaviour.Properties, T> factory,
			Block base,
			@Nullable UnaryOperator<BlockBehaviour.Properties> modifier,
			RegistryGroup<Block> blockGroup,
			RegistryGroup<Item> itemGroup
	) {
		BlockBehaviour.Properties props =
				BlockBehaviour.Properties.ofFullCopy(base)
						.mapColor(base.defaultMapColor());

		if (modifier != null) {
			props = modifier.apply(props);
		}

		return registerWithItem(
				name,
				factory,
				props,
				BlockItem::new,
				blockGroup,
				itemGroup
		);
	}

	private static <T extends Block> T simple(
			String name,
			Function<BlockBehaviour.Properties, T> factory,
			Block base,
			RegistryGroup<Block> blockGroup,
			RegistryGroup<Item> itemGroup
	) {
		return simple(name, factory, base, null, blockGroup, itemGroup);
	}

	private static <T extends Block> T simpleOf(
			String name,
			Function<BlockBehaviour.Properties, T> factory,
			@Nullable UnaryOperator<BlockBehaviour.Properties> modifier,
			RegistryGroup<Block> blockGroup,
			RegistryGroup<Item> itemGroup
	) {
		BlockBehaviour.Properties props = BlockBehaviour.Properties.of();

		if (modifier != null) {
			props = modifier.apply(props);
		}

		return registerWithItem(
				name,
				factory,
				props,
				BlockItem::new,
				blockGroup,
				itemGroup
		);
	}

	private static <T extends Block> T simpleOf(
			String name,
			Function<BlockBehaviour.Properties, T> factory,
			RegistryGroup<Block> blockGroup,
			RegistryGroup<Item> itemGroup
	) {
		return simpleOf(name, factory, null, blockGroup, itemGroup);
	}

	// @formatter:off
	private static TableBlock registerLegacyTable(String name, Block base) { return simple(name, TableBlock::new, base, LEGACY_WOODEN_TABLE_BLOCKS, LEGACY_WOODEN_TABLE_ITEMS); }
	private static TableBlock registerLegacyTable(String name, Block base, UnaryOperator<BlockBehaviour.Properties> modifier) { return simple(name, TableBlock::new, base, modifier, LEGACY_WOODEN_TABLE_BLOCKS, LEGACY_WOODEN_TABLE_ITEMS); }
	private static ConnectedTableBlock registerTable(String name, Block base) { return simple(name, ConnectedTableBlock::new, base, WOODEN_TABLE_BLOCKS, WOODEN_TABLE_ITEMS); }
	private static ConnectedTableBlock registerTable(String name, Block base, UnaryOperator<BlockBehaviour.Properties> modifier) { return simple(name, ConnectedTableBlock::new, base, modifier, WOODEN_TABLE_BLOCKS, WOODEN_TABLE_ITEMS); }
	private static ChairBlock registerChair(String name, Block base) { return simple(name, ChairBlock::new, base, CHAIR_BLOCKS, CHAIR_ITEMS); }
	private static ChairBlock registerChair(String name, Block base, UnaryOperator<BlockBehaviour.Properties> modifier) { return simple(name, ChairBlock::new, base, modifier, CHAIR_BLOCKS, CHAIR_ITEMS); }
	private static StoolBlock registerStool(String name, Block base) { return simple(name, StoolBlock::new, base, STOOL_BLOCKS, STOOL_ITEMS); }
	private static StoolBlock registerStool(String name, Block base, UnaryOperator<BlockBehaviour.Properties> modifier) { return simple(name, StoolBlock::new, base, modifier, STOOL_BLOCKS, STOOL_ITEMS); }
	private static SofaBlock registerSofa(String name, Block base, RegistryGroup<Block> blockGroup, RegistryGroup<Item> itemGroup) { return simple(name, SofaBlock::new, base, blockGroup, itemGroup); }
	private static SofaBlock registerSofa(String name, Block base, UnaryOperator<BlockBehaviour.Properties> modifier, RegistryGroup<Block> blockGroup, RegistryGroup<Item> itemGroup) { return simple(name, SofaBlock::new, base, modifier, blockGroup, itemGroup); }
	private static CurtainBlock registerCurtain(String name, Block base) { return registerWithItem(name, CurtainBlock::new, BlockBehaviour.Properties.ofFullCopy(base).mapColor(base.defaultMapColor()), CurtainBlockItem::new, CURTAIN_BLOCKS, CURTAIN_ITEMS); }
	private static CurtainBlock registerCurtain(String name, Block base, UnaryOperator<BlockBehaviour.Properties> modifier) { return registerWithItem(name, CurtainBlock::new, modifier.apply(BlockBehaviour.Properties.ofFullCopy(base).mapColor(base.defaultMapColor())), CurtainBlockItem::new, CURTAIN_BLOCKS, CURTAIN_ITEMS); }
	private static TableLampBlock registerTableLamp(String name, Block base) { return registerWithItem(name, TableLampBlock::new, BlockBehaviour.Properties.ofFullCopy(base).mapColor(base.defaultMapColor()), TableLampBlockItem::new, TABLE_LAMP_BLOCKS, TABLE_LAMP_ITEMS); }
	private static TableLampBlock registerTableLamp(String name, Block base, UnaryOperator<BlockBehaviour.Properties> modifier) { return registerWithItem(name, TableLampBlock::new, modifier.apply(BlockBehaviour.Properties.ofFullCopy(base).mapColor(base.defaultMapColor())), TableLampBlockItem::new, TABLE_LAMP_BLOCKS, TABLE_LAMP_ITEMS); }
	private static CeilingLampBlock registerCeilingLamp(String name, Block base) { return simple(name, CeilingLampBlock::new, base, WOODEN_CEILING_LAMP_BLOCKS, WOODEN_CEILING_LAMP_ITEMS); }
	private static CeilingLampBlock registerCeilingLamp(String name, Block base, UnaryOperator<BlockBehaviour.Properties> modifier) { return simple(name, CeilingLampBlock::new, base, modifier, WOODEN_CEILING_LAMP_BLOCKS, WOODEN_CEILING_LAMP_ITEMS); }
	private static DrawerBlock registerDrawer(String name, Block base) { return simple(name, DrawerBlock::new, base, DRAWER_BLOCKS, DRAWER_ITEMS); }
	private static DrawerBlock registerDrawer(String name, Block base, UnaryOperator<BlockBehaviour.Properties> modifier) { return simple(name, DrawerBlock::new, base, modifier, DRAWER_BLOCKS, DRAWER_ITEMS); }
	private static BenchBlock registerBench(String name, Block base) { return simple(name, BenchBlock::new, base, BENCH_BLOCKS, BENCH_ITEMS); }
	private static BenchBlock registerBench(String name, Block base, UnaryOperator<BlockBehaviour.Properties> modifier) { return simple(name, BenchBlock::new, base, modifier, BENCH_BLOCKS, BENCH_ITEMS); }
	private static ShelfBlock registerShelf(String name, Block base) { return simple(name, ShelfBlock::new, Blocks.DIRT, SHELF_BLOCKS, SHELF_ITEMS); }
	private static ShelfBlock registerShelf(String name, Block base, UnaryOperator<BlockBehaviour.Properties> modifier) { return simple(name, ShelfBlock::new, Blocks.DIRT, modifier, SHELF_BLOCKS, SHELF_ITEMS); }
	private static CarvedPlanksBlock registerCarvedPlanks(String name, Block base) { return simple(name, CarvedPlanksBlock::new, base, CARVED_PLANK_BLOCKS, CARVED_PLANK_ITEMS); }
	private static CarvedPlanksBlock registerCarvedPlanks(String name, Block base, UnaryOperator<BlockBehaviour.Properties> modifier) { return simple(name, CarvedPlanksBlock::new, base, modifier, CARVED_PLANK_BLOCKS, CARVED_PLANK_ITEMS); }
	private static OpenRiserStairBlock registerOpenRiserStair(String name, Block base) { return registerWithItem(name, OpenRiserStairBlock::new, BlockBehaviour.Properties.ofFullCopy(base).mapColor(base.defaultMapColor()), OpenRiserStairBlockItem::new, OPEN_RISER_STAIR_BLOCKS, OPEN_RISER_STAIR_ITEMS); }
	private static OpenRiserStairBlock registerOpenRiserStair(String name, Block base, UnaryOperator<BlockBehaviour.Properties> modifier) { return registerWithItem(name, OpenRiserStairBlock::new, modifier.apply(BlockBehaviour.Properties.ofFullCopy(base).mapColor(base.defaultMapColor())), OpenRiserStairBlockItem::new, OPEN_RISER_STAIR_BLOCKS, OPEN_RISER_STAIR_ITEMS); }
	private static RailingBlock registerRailing(String name, Block base) { return simple(name, RailingBlock::new, base, RAILING_BLOCKS, RAILING_ITEMS); }
	private static RailingBlock registerRailing(String name, Block base, UnaryOperator<BlockBehaviour.Properties> modifier) { return simple(name, RailingBlock::new, base, modifier, RAILING_BLOCKS, RAILING_ITEMS); }
	private static BeamBlock registerBeam(String name, Block base) { return simple(name, BeamBlock::new, base, WOODEN_BEAM_BLOCKS, WOODEN_BEAM_ITEMS); }
	private static BeamBlock registerBeam(String name, Block base, UnaryOperator<BlockBehaviour.Properties> modifier) { return simple(name, BeamBlock::new, base, modifier, WOODEN_BEAM_BLOCKS, WOODEN_BEAM_ITEMS); }

	private static IndustrialTableBlock registerIndustrialTable(String name) { return simple(name, IndustrialTableBlock::new, Blocks.IRON_BLOCK, LEGACY_TABLE_BLOCKS, LEGACY_TABLE_ITEMS); }
	private static IndustrialTableBlock registerIndustrialTable(String name, UnaryOperator<BlockBehaviour.Properties> modifier) { return simple(name, IndustrialTableBlock::new, Blocks.IRON_BLOCK, modifier, LEGACY_TABLE_BLOCKS, LEGACY_TABLE_ITEMS); }
	private static CoffeeTableBlock registerCoffeeTable(String name) { return simple(name, CoffeeTableBlock::new, Blocks.IRON_BLOCK, COFFEE_TABLE_BLOCKS, COFFEE_TABLE_ITEMS); }
	private static CoffeeTableBlock registerCoffeeTable(String name, UnaryOperator<BlockBehaviour.Properties> modifier) { return simple(name, CoffeeTableBlock::new, Blocks.IRON_BLOCK, modifier, COFFEE_TABLE_BLOCKS, COFFEE_TABLE_ITEMS); }
	private static WeatheringCopperCeilingLampBlock registerCopperLamp(String name, WeatherState weatherState, MapColor mapColor) { return simple(name, properties -> new WeatheringCopperCeilingLampBlock(weatherState, properties), Blocks.DIRT, properties -> copperLampProperties(properties).mapColor(mapColor), COPPER_CEILING_LAMP_BLOCKS, COPPER_CEILING_LAMP_ITEMS); }
	private static CopperCeilingLampBlock registerWaxedCopperLamp(String name, Block unwaxed) { return simple(name, CopperCeilingLampBlock::new, Blocks.DIRT, properties -> copperLampProperties(properties).mapColor(unwaxed.defaultMapColor()), COPPER_CEILING_LAMP_BLOCKS, COPPER_CEILING_LAMP_ITEMS); }
	private static BlockBehaviour.Properties copperLampProperties(BlockBehaviour.Properties properties) { return properties.sound(SoundType.COPPER).strength(1.0F, 10.0F).noOcclusion().dynamicShape(); }
	private static IronBeamBlock registerIronBeam(String name) { return simple(name, IronBeamBlock::new, Blocks.IRON_BLOCK, BEAM_BLOCKS, BEAM_ITEMS); }
	private static IronBeamBlock registerIronBeam(String name, UnaryOperator<BlockBehaviour.Properties> modifier) { return simple(name, IronBeamBlock::new, Blocks.IRON_BLOCK, modifier, BEAM_BLOCKS, BEAM_ITEMS); }
	private static DecoratedIronBeamBlock registerDecoratedIronBeam(String name) { return simple(name, DecoratedIronBeamBlock::new, Blocks.IRON_BLOCK, BEAM_BLOCKS, BEAM_ITEMS); }
	private static DecoratedIronBeamBlock registerDecoratedIronBeam(String name, UnaryOperator<BlockBehaviour.Properties> modifier) { return simple(name, DecoratedIronBeamBlock::new, Blocks.IRON_BLOCK, modifier, BEAM_BLOCKS, BEAM_ITEMS); }
	private static FloorLampDecorationBatBlock registerFloorLampDecorationBatBlock(String name) { return registerWithItem(name, FloorLampDecorationBatBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT).mapColor(Blocks.DIRT.defaultMapColor()), FloorLampDecorationBlockItem::new, FLOOR_LAMP_BLOCKS, FLOOR_LAMP_ITEMS); }
	private static FloorLampDecorationBatBlock registerFloorLampDecorationBatBlock(String name, UnaryOperator<BlockBehaviour.Properties> modifier) { return registerWithItem(name, FloorLampDecorationBatBlock::new, modifier.apply(BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT).mapColor(Blocks.DIRT.defaultMapColor())), FloorLampDecorationBlockItem::new, FLOOR_LAMP_BLOCKS, FLOOR_LAMP_ITEMS); }
	private static FloorLampDecorationVillagerBlock registerFloorLampDecorationVillagerBlock(String name) { return registerWithItem(name, FloorLampDecorationVillagerBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT).mapColor(Blocks.DIRT.defaultMapColor()), FloorLampDecorationBlockItem::new, FLOOR_LAMP_BLOCKS, FLOOR_LAMP_ITEMS); }
	private static FloorLampDecorationVillagerBlock registerFloorLampDecorationVillagerBlock(String name, UnaryOperator<BlockBehaviour.Properties> modifier) { return registerWithItem(name, FloorLampDecorationVillagerBlock::new, modifier.apply(BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT).mapColor(Blocks.DIRT.defaultMapColor())), FloorLampDecorationBlockItem::new, FLOOR_LAMP_BLOCKS, FLOOR_LAMP_ITEMS); }
	private static IronLampBlock registerIronLampBlock(String name) { return simple(name, IronLampBlock::new, Blocks.DIRT, LAMP_BLOCKS, LAMP_ITEMS); }
	private static IronLampBlock registerIronLampBlock(String name, UnaryOperator<BlockBehaviour.Properties> modifier) { return simple(name, IronLampBlock::new, Blocks.DIRT, modifier, LAMP_BLOCKS, LAMP_ITEMS); }
	private static SphereLampBlock registerSphereLampBlock(String name) { return simple(name, SphereLampBlock::new, Blocks.GLASS, LAMP_BLOCKS, LAMP_ITEMS); }
	private static SphereLampBlock registerSphereLampBlock(String name, UnaryOperator<BlockBehaviour.Properties> modifier) { return simple(name, SphereLampBlock::new, Blocks.GLASS, modifier, LAMP_BLOCKS, LAMP_ITEMS); }
	private static TropicalPlantBlock registerTropicalPlantBlock(String name, String wallName, UnaryOperator<BlockBehaviour.Properties> modifier) {
		TropicalPlantBlock block = new TropicalPlantBlock(modifier.apply(BlockBehaviour.Properties.of()));
		WallTropicalPlantBlock wallBlock = new WallTropicalPlantBlock(modifier.apply(BlockBehaviour.Properties.of()));
		BAG_BLOCKS.add(block, UnusualFurniture.id(name));
		BAG_BLOCKS.add(wallBlock, UnusualFurniture.id(wallName));
		LOOT_TABLE_BLACKLIST.add(wallBlock);
		BagBlockItem blockItem = new BagBlockItem(block, wallBlock, new Item.Properties());
		BAG_ITEMS.add(blockItem, UnusualFurniture.id(name));
		return block;
	}
	private static MushroomPatchBlock registerMushroomPatchBlock(String name, String wallName, UnaryOperator<BlockBehaviour.Properties> modifier) {
		MushroomPatchBlock block = new MushroomPatchBlock(modifier.apply(BlockBehaviour.Properties.of()));
		WallMushroomPatchBlock wallBlock = new WallMushroomPatchBlock(modifier.apply(BlockBehaviour.Properties.of()));
		BAG_BLOCKS.add(block, UnusualFurniture.id(name));
		BAG_BLOCKS.add(wallBlock, UnusualFurniture.id(wallName));
		LOOT_TABLE_BLACKLIST.add(wallBlock);
		BagBlockItem blockItem = new BagBlockItem(block, wallBlock, new Item.Properties());
		BAG_ITEMS.add(blockItem, UnusualFurniture.id(name));
		return block;
	}
	private static WaterPlantsLandBlock registerWaterPlantsBlock(String name, String waterName, UnaryOperator<BlockBehaviour.Properties> landModifier, UnaryOperator<BlockBehaviour.Properties> waterModifier) {
		WaterPlantsLandBlock block = new WaterPlantsLandBlock(landModifier.apply(BlockBehaviour.Properties.of()));
		WaterPlantsBlock waterBlock = new WaterPlantsBlock(waterModifier.apply(BlockBehaviour.Properties.of()));
		BAG_BLOCKS.add(block, UnusualFurniture.id(name));
		BAG_BLOCKS.add(waterBlock, UnusualFurniture.id(waterName));
		LOOT_TABLE_BLACKLIST.add(waterBlock);
		WaterBagBlockItem blockItem = new WaterBagBlockItem(block, waterBlock, new Item.Properties());
		BAG_ITEMS.add(blockItem, UnusualFurniture.id(name));
		return block;
	}
	private static PebbleBagBlock registerPebbleBagBlock(String name) { return simpleOf(name, PebbleBagBlock::new, BAG_BLOCKS, BAG_ITEMS); }
	private static PebbleBagBlock registerPebbleBagBlock(String name, UnaryOperator<BlockBehaviour.Properties> modifier) { return simpleOf(name, PebbleBagBlock::new, modifier, BAG_BLOCKS, BAG_ITEMS); }
	private static GreekPotBlock registerGreekPotBlock(String name) { return simple(name, GreekPotBlock::new, Blocks.DECORATED_POT, POT_BLOCKS, POT_ITEMS); }
	private static GreekPotBlock registerGreekPotBlock(String name, UnaryOperator<BlockBehaviour.Properties> modifier) { return simple(name, GreekPotBlock::new, Blocks.DECORATED_POT, modifier, POT_BLOCKS, POT_ITEMS); }
	private static HugePotBlock registerHugePotBlock(String name) { return simple(name, HugePotBlock::new, Blocks.DECORATED_POT, POT_BLOCKS, POT_ITEMS); }
	private static HugePotBlock registerHugePotBlock(String name, UnaryOperator<BlockBehaviour.Properties> modifier) { return simple(name, HugePotBlock::new, Blocks.DECORATED_POT, modifier, POT_BLOCKS, POT_ITEMS); }
	private static StonePotBlock registerStonePotBlock(String name) { return simple(name, StonePotBlock::new, Blocks.DECORATED_POT, POT_BLOCKS, POT_ITEMS); }
	private static StonePotBlock registerStonePotBlock(String name, UnaryOperator<BlockBehaviour.Properties> modifier) { return simple(name, StonePotBlock::new, Blocks.DECORATED_POT, modifier, POT_BLOCKS, POT_ITEMS); }
	private static TallTerracottaPotBlock registerTallTerracottaPotBlock(String name) { return simple(name, TallTerracottaPotBlock::new, Blocks.DECORATED_POT, POT_BLOCKS, POT_ITEMS); }
	private static TallTerracottaPotBlock registerTallTerracottaPotBlock(String name, UnaryOperator<BlockBehaviour.Properties> modifier) { return simple(name, TallTerracottaPotBlock::new, Blocks.DECORATED_POT, modifier, POT_BLOCKS, POT_ITEMS); }
	private static BauhausPotBlock registerBauhausPotBlock(String name) { return simple(name, BauhausPotBlock::new, Blocks.DECORATED_POT, POT_BLOCKS, POT_ITEMS); }
	private static BauhausPotBlock registerBauhausPotBlock(String name, UnaryOperator<BlockBehaviour.Properties> modifier) { return simple(name, BauhausPotBlock::new, Blocks.DECORATED_POT, modifier, POT_BLOCKS, POT_ITEMS); }
	private static BlackstonePotBlock registerBlackstonePotBlock(String name) { return simple(name, BlackstonePotBlock::new, Blocks.DECORATED_POT, POT_BLOCKS, POT_ITEMS); }
	private static BlackstonePotBlock registerBlackstonePotBlock(String name, UnaryOperator<BlockBehaviour.Properties> modifier) { return simple(name, BlackstonePotBlock::new, Blocks.DECORATED_POT, modifier, POT_BLOCKS, POT_ITEMS); }
	private static FudgePotBlock registerFudgePotBlock(String name) { return simple(name, FudgePotBlock::new, Blocks.DECORATED_POT, POT_BLOCKS, POT_ITEMS); }
	private static FudgePotBlock registerFudgePotBlock(String name, UnaryOperator<BlockBehaviour.Properties> modifier) { return simple(name, FudgePotBlock::new, Blocks.DECORATED_POT, modifier, POT_BLOCKS, POT_ITEMS); }
	private static HangingPotBlock registerHangingPotBlock(String name) { return registerWithItem(name, HangingPotBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.DECORATED_POT).mapColor(Blocks.DECORATED_POT.defaultMapColor()), HangingPotBlockItem::new, POT_BLOCKS, POT_ITEMS); }
	private static HangingPotBlock registerHangingPotBlock(String name, UnaryOperator<BlockBehaviour.Properties> modifier) { return registerWithItem(name, HangingPotBlock::new, modifier.apply(BlockBehaviour.Properties.ofFullCopy(Blocks.DECORATED_POT).mapColor(Blocks.DECORATED_POT.defaultMapColor())), HangingPotBlockItem::new, POT_BLOCKS, POT_ITEMS); }
	private static LargeHangingPotBlock registerLargeHangingPotBlock(String name) { return registerWithItem(name, LargeHangingPotBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.DECORATED_POT).mapColor(Blocks.DECORATED_POT.defaultMapColor()), HangingPotBlockItem::new, POT_BLOCKS, POT_ITEMS); }
	private static LargeHangingPotBlock registerLargeHangingPotBlock(String name, UnaryOperator<BlockBehaviour.Properties> modifier) { return registerWithItem(name, LargeHangingPotBlock::new, modifier.apply(BlockBehaviour.Properties.ofFullCopy(Blocks.DECORATED_POT).mapColor(Blocks.DECORATED_POT.defaultMapColor())), HangingPotBlockItem::new, POT_BLOCKS, POT_ITEMS); }
	private static WoodenHangingPotBlock registerWoodenHangingPotBlock(String name) { return registerWithItem(name, WoodenHangingPotBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.DECORATED_POT).mapColor(Blocks.DECORATED_POT.defaultMapColor()), HangingPotBlockItem::new, POT_BLOCKS, POT_ITEMS); }
	private static WoodenHangingPotBlock registerWoodenHangingPotBlock(String name, UnaryOperator<BlockBehaviour.Properties> modifier) { return registerWithItem(name, WoodenHangingPotBlock::new, modifier.apply(BlockBehaviour.Properties.ofFullCopy(Blocks.DECORATED_POT).mapColor(Blocks.DECORATED_POT.defaultMapColor())), HangingPotBlockItem::new, POT_BLOCKS, POT_ITEMS); }
	private static PosterBlock registerPosterBlock(String name) { return simple(name, PosterBlock::new, Blocks.DIRT, PROPS_BLOCKS, PROPS_ITEMS); }
	private static PosterBlock registerPosterBlock(String name, UnaryOperator<BlockBehaviour.Properties> modifier) { return simple(name, PosterBlock::new, Blocks.DIRT, modifier, PROPS_BLOCKS, PROPS_ITEMS); }
	private static TrashBlock registerTrashBlock(String name, Block base) { return simple(name, TrashBlock::new, base, TRASH_BLOCKS, TRASH_ITEMS); }
	private static TrashBlock registerTrashBlock(String name, Block base, UnaryOperator<BlockBehaviour.Properties> modifier) { return simple(name, TrashBlock::new, base, modifier, TRASH_BLOCKS, TRASH_ITEMS); }
	private static FireHydrantBlock registerFireHydrantBlock(String name) { return simple(name, FireHydrantBlock::new, Blocks.DIRT, FIRE_HYDRANT_BLOCKS, FIRE_HYDRANT_ITEMS); }
	private static FireHydrantBlock registerFireHydrantBlock(String name, UnaryOperator<BlockBehaviour.Properties> modifier) { return simple(name, FireHydrantBlock::new, Blocks.DIRT, modifier, FIRE_HYDRANT_BLOCKS, FIRE_HYDRANT_ITEMS); }
	private static ManholeBlock registerManholeBlock(String name) { return simple(name, ManholeBlock::new, Blocks.DIRT, PROPS_BLOCKS, PROPS_ITEMS); }
	private static ManholeBlock registerManholeBlock(String name, UnaryOperator<BlockBehaviour.Properties> modifier) { return simple(name, ManholeBlock::new, Blocks.DIRT, modifier, PROPS_BLOCKS, PROPS_ITEMS); }
	private static ToolboxBlock registerToolboxBlock(String name) { return simple(name, ToolboxBlock::new, Blocks.DIRT, PROPS_BLOCKS, PROPS_ITEMS); }
	private static ToolboxBlock registerToolboxBlock(String name, UnaryOperator<BlockBehaviour.Properties> modifier) { return simple(name, ToolboxBlock::new, Blocks.DIRT, modifier, PROPS_BLOCKS, PROPS_ITEMS); }
	private static BarrierBlock registerBarrierBlock(String name) { return simple(name, BarrierBlock::new, Blocks.DIRT, BARRIER_BLOCKS, BARRIER_ITEMS); }
	private static BarrierBlock registerBarrierBlock(String name, UnaryOperator<BlockBehaviour.Properties> modifier) { return simple(name, BarrierBlock::new, Blocks.DIRT, modifier, BARRIER_BLOCKS, BARRIER_ITEMS); }
	private static BarrierBlock registerWoodenBarrier(String name, Block base) { return simple(name, BarrierBlock::new, base, WOODEN_BARRIER_BLOCKS, WOODEN_BARRIER_ITEMS); }
	private static BarrierBlock registerWoodenBarrier(String name, Block base, UnaryOperator<BlockBehaviour.Properties> modifier) { return simple(name, BarrierBlock::new, base, modifier, WOODEN_BARRIER_BLOCKS, WOODEN_BARRIER_ITEMS); }
	private static BlackboardMenuBlock registerBlackboardMenuBlock(String name, Block base) { return simple(name, BlackboardMenuBlock::new, base, BLACKBOARD_MENU_BLOCKS, BLACKBOARD_MENU_ITEMS); }
	private static BlackboardMenuBlock registerBlackboardMenuBlock(String name, Block base, UnaryOperator<BlockBehaviour.Properties> modifier) { return simple(name, BlackboardMenuBlock::new, base, modifier, BLACKBOARD_MENU_BLOCKS, BLACKBOARD_MENU_ITEMS); }
	private static WallClockBlock registerWallClockBlock(String name, Block base) { return simple(name, WallClockBlock::new, base, CLOCK_BLOCKS, CLOCK_ITEMS); }
	private static WallClockBlock registerWallClockBlock(String name, Block base, UnaryOperator<BlockBehaviour.Properties> modifier) { return simple(name, WallClockBlock::new, base, modifier, CLOCK_BLOCKS, CLOCK_ITEMS); }
	private static TableLampBlock registerFloorLampBlock(String name) { return registerTableLamp(name, Blocks.OAK_PLANKS); }
	private static TableLampBlock registerFloorLampBlock(String name, UnaryOperator<BlockBehaviour.Properties> modifier) { return registerTableLamp(name, Blocks.OAK_PLANKS, modifier); }
	// The legacy plush blocks have no block item: their id is used by the plush item
	private static PlushBlock registerLegacyPlushBlock(String name, UnaryOperator<BlockBehaviour.Properties> modifier) { return registerWithItem(name, PlushBlock::new, modifier.apply(BlockBehaviour.Properties.ofFullCopy(Blocks.WHITE_WOOL).mapColor(Blocks.WHITE_WOOL.defaultMapColor())), null, LEGACY_PLUSH_BLOCKS, PLUSH_ITEMS); }
	private static CatPlushBlock registerLegacyCatPlushBlock(String name, UnaryOperator<BlockBehaviour.Properties> modifier) { return registerWithItem(name, CatPlushBlock::new, modifier.apply(BlockBehaviour.Properties.ofFullCopy(Blocks.WHITE_WOOL).mapColor(Blocks.WHITE_WOOL.defaultMapColor())), null, LEGACY_PLUSH_BLOCKS, PLUSH_ITEMS); }
	private static PlushItem registerPlushItem(String name) { return registerItem(name, new PlushItem(new Item.Properties()), PLUSH_ITEMS); }
	private static BroomBlock registerBroomBlock(String name) { return registerWithItem(name, BroomBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT).mapColor(Blocks.DIRT.defaultMapColor()), BroomBlockItem::new, PROPS_BLOCKS, PROPS_ITEMS); }
	private static BroomBlock registerBroomBlock(String name, UnaryOperator<BlockBehaviour.Properties> modifier) { return registerWithItem(name, BroomBlock::new, modifier.apply(BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT).mapColor(Blocks.DIRT.defaultMapColor())), BroomBlockItem::new, PROPS_BLOCKS, PROPS_ITEMS); }
	private static RakeBlock registerRakeBlock(String name) { return registerWithItem(name, RakeBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT).mapColor(Blocks.DIRT.defaultMapColor()), BroomBlockItem::new, PROPS_BLOCKS, PROPS_ITEMS); }
	private static RakeBlock registerRakeBlock(String name, UnaryOperator<BlockBehaviour.Properties> modifier) { return registerWithItem(name, RakeBlock::new, modifier.apply(BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT).mapColor(Blocks.DIRT.defaultMapColor())), BroomBlockItem::new, PROPS_BLOCKS, PROPS_ITEMS); }
	private static GraveBlock registerGraveBlock(String name) { return simpleOf(name, GraveBlock::new, GRAVE_BLOCKS, GRAVE_ITEMS); }
	private static GraveBlock registerGraveBlock(String name, UnaryOperator<BlockBehaviour.Properties> modifier) { return simpleOf(name, GraveBlock::new, modifier, GRAVE_BLOCKS, GRAVE_ITEMS); }
	// @formatter:on

	private static <T extends Item> T registerItem(String name, T item, RegistryGroup<Item> regGroup) {
		regGroup.add(item, UnusualFurniture.id(name));
		return item;
	}

	private static <T extends Block> T registerBlock(String name, T block, RegistryGroup<Block> regGroup) {
		regGroup.add(block, UnusualFurniture.id(name));
		return block;
	}

	public static Optional<WoodSet> getWoodSet(Block block) {
		return Optional.ofNullable(BLOCK_TO_WOODSET.get(block));
	}

	public static Optional<DyeSet> getDyeSet(Block block) {
		return Optional.ofNullable(BLOCK_TO_DYESET.get(block));
	}
}

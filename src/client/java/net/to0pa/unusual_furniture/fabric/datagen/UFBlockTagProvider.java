package net.to0pa.unusual_furniture.fabric.datagen;

//? fabric {
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;

import net.to0pa.unusual_furniture.common.reg.UFBlockTags;
import net.to0pa.unusual_furniture.common.reg.UFObjects;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;

public class UFBlockTagProvider extends FabricTagProvider.BlockTagProvider {

	public UFBlockTagProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
		super(output, registriesFuture);
	}

	@Override
	protected void addTags(HolderLookup.Provider provider) {
		getOrCreateTagBuilder(UFBlockTags.TABLE)
				.add(UFObjects.TABLE_BLOCKS.keys(Block[]::new))
				.add(UFObjects.LEGACY_TABLE_BLOCKS.keys(Block[]::new));
		getOrCreateTagBuilder(UFBlockTags.COFFEE_TABLE)
				.add(UFObjects.COFFEE_TABLE_BLOCKS.keys(Block[]::new));
		// Not the legacy tables: their top already hangs over the blocks around them
		getOrCreateTagBuilder(UFBlockTags.CHAIRS_TUCK_UNDER)
				.add(UFObjects.TABLE_BLOCKS.keys(Block[]::new))
				.addTag(UFBlockTags.COFFEE_TABLE);
		getOrCreateTagBuilder(UFBlockTags.CHAIR)
				.add(UFObjects.CHAIR_BLOCKS.keys(Block[]::new));
		getOrCreateTagBuilder(UFBlockTags.STOOL)
				.add(UFObjects.STOOL_BLOCKS.keys(Block[]::new));
		getOrCreateTagBuilder(UFBlockTags.SOFA)
				.add(UFObjects.SOFA_BLOCKS.keys(Block[]::new));
		getOrCreateTagBuilder(UFBlockTags.CEILING_LAMP)
				.add(UFObjects.CEILING_LAMP_BLOCKS.keys(Block[]::new));
		getOrCreateTagBuilder(UFBlockTags.DRAWER)
				.add(UFObjects.DRAWER_BLOCKS.keys(Block[]::new));
		getOrCreateTagBuilder(UFBlockTags.BENCH)
				.add(UFObjects.BENCH_BLOCKS.keys(Block[]::new));
		getOrCreateTagBuilder(UFBlockTags.CURTAIN)
				.add(UFObjects.CURTAIN_BLOCKS.keys(Block[]::new));
		getOrCreateTagBuilder(UFBlockTags.LEDGE)
				.add(UFObjects.LEDGE_BLOCKS.keys(Block[]::new));
		getOrCreateTagBuilder(UFBlockTags.ALLOWS_PLACING_ITEMS)
				.add(UFObjects.TABLE_BLOCKS.keys(Block[]::new))
				.add(UFObjects.LEGACY_TABLE_BLOCKS.keys(Block[]::new))
				.add(UFObjects.COFFEE_TABLE)
				.addTag(UFBlockTags.LEDGE);
		getOrCreateTagBuilder(UFBlockTags.CLOTH_COVERS_ALL_TOPS)
				.forceAddTag(BlockTags.STAIRS)
				.addTag(UFBlockTags.OPEN_RISER_STAIRS)
				.addTag(UFBlockTags.CHAIR)
				.addTag(UFBlockTags.CEILING_LAMP)
				.addTag(UFBlockTags.RAILING);
		getOrCreateTagBuilder(UFBlockTags.POT)
				.add(UFObjects.POT_BLOCKS.keys(Block[]::new));
		getOrCreateTagBuilder(UFBlockTags.TABLE_LAMP)
				.add(UFObjects.TABLE_LAMP_BLOCKS.keys(Block[]::new));
		getOrCreateTagBuilder(UFBlockTags.CARVED_PLANKS)
				.add(UFObjects.CARVED_PLANK_BLOCKS.keys(Block[]::new));
		getOrCreateTagBuilder(UFBlockTags.OPEN_RISER_STAIRS)
				.add(UFObjects.OPEN_RISER_STAIR_BLOCKS.keys(Block[]::new));
		getOrCreateTagBuilder(UFBlockTags.RAILING)
				.add(UFObjects.RAILING_BLOCKS.keys(Block[]::new));
		getOrCreateTagBuilder(UFBlockTags.BEAM)
				.add(UFObjects.BEAM_BLOCKS.keys(Block[]::new));
		getOrCreateTagBuilder(UFBlockTags.FLOOR_LAMP_DECORATIONS)
				.add(UFObjects.FLOOR_LAMP_BLOCKS.keys(Block[]::new));

		getOrCreateTagBuilder(BlockTags.NEEDS_STONE_TOOL)
				.add(UFObjects.LEGACY_INDUSTRIAL_TABLE)
				.add(UFObjects.COFFEE_TABLE)
				.add(UFObjects.COPPER_CEILING_LAMP_BLOCKS.keys(Block[]::new))
				.add(UFObjects.IRON_BEAM)
				.add(UFObjects.DECORATED_IRON_BEAM)
				.add(UFObjects.FLOOR_LAMP_BLOCKS.keys(Block[]::new));
		getOrCreateTagBuilder(BlockTags.MINEABLE_WITH_PICKAXE)
				.add(UFObjects.LEGACY_INDUSTRIAL_TABLE)
				.add(UFObjects.COFFEE_TABLE)
				.add(UFObjects.COPPER_CEILING_LAMP_BLOCKS.keys(Block[]::new))
				.add(UFObjects.POT_BLOCKS.stream().filter((entry) ->
								!entry.getValue().getPath().contains("wood"))
						.map(Map.Entry::getKey).toArray(Block[]::new))
				.add(UFObjects.WARNING_BARRIER)
				.add(UFObjects.ROAD_WORKS_BARRIER)
				.add(UFObjects.DANGER_BARRIER)
				.add(UFObjects.TOOLBOX)
				.add(UFObjects.IRON_LAMP)
				.add(UFObjects.SPHERE_LAMP)
				.add(UFObjects.MANHOLE)
				.add(UFObjects.FIRE_HYDRANT_BLOCKS.keys(Block[]::new))
				.add(UFObjects.TRASH_BLOCKS.keys(Block[]::new))
				.add(UFObjects.GRAVE_BLOCKS.keys(Block[]::new))
				.add(UFObjects.IRON_BEAM)
				.add(UFObjects.DECORATED_IRON_BEAM)
				.add(UFObjects.FLOOR_LAMP_BLOCKS.keys(Block[]::new));
		getOrCreateTagBuilder(BlockTags.MINEABLE_WITH_AXE)
				.add(UFObjects.WOODEN_TABLE_BLOCKS.keys(Block[]::new))
				.add(UFObjects.LEGACY_WOODEN_TABLE_BLOCKS.keys(Block[]::new))
				.add(UFObjects.CHAIR_BLOCKS.keys(Block[]::new))
				.add(UFObjects.STOOL_BLOCKS.keys(Block[]::new))
				.add(UFObjects.SOFA_BLOCKS.keys(Block[]::new))
				.add(UFObjects.WOODEN_CEILING_LAMP_BLOCKS.keys(Block[]::new))
				.add(UFObjects.DRAWER_BLOCKS.keys(Block[]::new))
				.add(UFObjects.BENCH_BLOCKS.keys(Block[]::new))
				.add(UFObjects.CURTAIN_BLOCKS.keys(Block[]::new))
				.add(UFObjects.LEDGE_BLOCKS.keys(Block[]::new))
				.add(UFObjects.POT_BLOCKS.stream().filter((entry) ->
								entry.getValue().getPath().contains("wood"))
						.map(Map.Entry::getKey).toArray(Block[]::new))
				.add(UFObjects.TABLE_LAMP_BLOCKS.keys(Block[]::new))
				.add(UFObjects.CARVED_PLANK_BLOCKS.keys(Block[]::new))
				.add(UFObjects.OPEN_RISER_STAIR_BLOCKS.keys(Block[]::new))
				.add(UFObjects.RAILING_BLOCKS.keys(Block[]::new))
				.add(UFObjects.WOODEN_BEAM_BLOCKS.keys(Block[]::new))
				.add(UFObjects.WOODEN_BARRIER_BLOCKS.keys(Block[]::new))
				.add(UFObjects.CLOCK_BLOCKS.keys(Block[]::new))
				.add(UFObjects.BLACKBOARD_MENU_BLOCKS.keys(Block[]::new))
				.add(UFObjects.BROOM)
				.add(UFObjects.RAKE);

		getOrCreateTagBuilder(createTag("ftbchunks", "interact_whitelist"))
				.addTag(UFBlockTags.CHAIR)
				.addTag(UFBlockTags.STOOL)
				.addTag(UFBlockTags.SOFA)
				.addTag(UFBlockTags.BENCH)
				.addTag(UFBlockTags.SITTABLE_BLOCKS);

		getOrCreateTagBuilder(createTag("offgrid", "can_blocklog"))
				.addTag(UFBlockTags.RAILING)
				.addTag(UFBlockTags.BEAM);

		getOrCreateTagBuilder(createTag("offgrid", "can_overlay"))
				.add(UFObjects.FIRE_HYDRANT_BLOCKS.keys(Block[]::new))
				.add(UFObjects.TOOLBOX)
				.add(UFObjects.BARRIER_BLOCKS.keys(Block[]::new))
				.add(UFObjects.BLACKBOARD_MENU_BLOCKS.keys(Block[]::new))
				.addTag(UFBlockTags.TABLE_LAMP)
				.add(UFObjects.LEGACY_PLUSH_BLOCKS.keys(Block[]::new))
				.add(UFObjects.BROOM)
				.add(UFObjects.RAKE)
				.add(UFObjects.GRAVE_BLOCKS.keys(Block[]::new))
				.addTag(UFBlockTags.CEILING_LAMP);

		getOrCreateTagBuilder(createTag("offgrid", "facing_attaching"))
				.addTag(UFBlockTags.LEDGE)
				.add(UFObjects.CLOCK_BLOCKS.keys(Block[]::new))
				.add(UFObjects.POSTER);

		getOrCreateTagBuilder(UFBlockTags.SITTABLE_BLOCKS);

		getOrCreateTagBuilder(UFBlockTags.EMITS_DUST_PARTICLES)
				.add(UFObjects.BARRIER_BLOCKS.keys(Block[]::new))
				.add(UFObjects.BLACKBOARD_MENU_BLOCKS.keys(Block[]::new))
				.add(UFObjects.FIRE_HYDRANT_BLOCKS.keys(Block[]::new))
				.add(UFObjects.LEGACY_PLUSH_BLOCKS.keys(Block[]::new))
				.add(UFObjects.GRAVE_BLOCKS.keys(Block[]::new))
				.add(UFObjects.TOOLBOX)
				.addTag(UFBlockTags.TABLE)
				.addTag(UFBlockTags.COFFEE_TABLE)
				.addTag(UFBlockTags.CHAIR)
				.addTag(UFBlockTags.STOOL)
				.addTag(UFBlockTags.SOFA)
				.addTag(UFBlockTags.CEILING_LAMP)
				.addTag(UFBlockTags.BENCH)
				.addTag(UFBlockTags.TABLE_LAMP)
				.addTag(UFBlockTags.LEDGE)
				.addTag(UFBlockTags.POT)
				.addTag(UFBlockTags.FLOOR_LAMP_DECORATIONS);

		getOrCreateTagBuilder(UFBlockTags.POT_PLANTABLE)
				.addOptionalTag(BlockTags.FLOWERS);
	}

	private static TagKey<Block> createTag(String modId, String name) {
		return TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(modId, name));
	}
}
//?}

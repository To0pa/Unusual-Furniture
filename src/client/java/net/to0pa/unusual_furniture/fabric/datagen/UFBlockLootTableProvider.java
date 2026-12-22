package net.to0pa.unusual_furniture.fabric.datagen;

//? fabric {
import java.util.Set;
import java.util.concurrent.CompletableFuture;

import net.to0pa.unusual_furniture.UnusualFurniture;
import net.to0pa.unusual_furniture.common.block.TableLampBlock;
import net.to0pa.unusual_furniture.common.block.TrashBlock;
import net.to0pa.unusual_furniture.common.block.WaterPlantsLandBlock;
import net.to0pa.unusual_furniture.common.block.properties.FloorLampProperty;
import net.to0pa.unusual_furniture.common.block.properties.WaterPlantProperty;
import net.to0pa.unusual_furniture.common.reg.UFObjects;

import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.AnyOfCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootTableProvider;

public class UFBlockLootTableProvider extends FabricBlockLootTableProvider {

	//? if >=1.20.5 {
	protected UFBlockLootTableProvider(FabricDataOutput dataOutput, CompletableFuture<HolderLookup.Provider> registryLookup) {
		super(dataOutput, registryLookup);
	}
	//?} else {
	/*protected UFBlockLootTableProvider(FabricDataOutput dataOutput) {
		super(dataOutput);
	}
	*///?}

	private void addConditionalDrop(Block block, ItemLike drop, LootItemCondition.Builder condition) {
		add(block, LootTable.lootTable().withPool(
				applyExplosionCondition(block, LootPool.lootPool()
						.setRolls(ConstantValue.exactly(1.0F))
						.add(LootItem.lootTableItem(drop).when(condition)))
		));
	}

	@Override
	public void generate() {
		Block mushroomPatchWall = BuiltInRegistries.BLOCK.get(
				UnusualFurniture.id("mushroom_patch_wall")
		);
		Block tropicalPlantWall = BuiltInRegistries.BLOCK.get(
				UnusualFurniture.id("tropical_plant_wall")
		);
		Block waterPlantsWater = BuiltInRegistries.BLOCK.get(
				UnusualFurniture.id("water_plant")
		);

		Item mushroomPatchItem = BuiltInRegistries.ITEM.get(
				UnusualFurniture.id("bag_of_mushrooms")
		);
		Item tropicalPlantItem = BuiltInRegistries.ITEM.get(
				UnusualFurniture.id("bag_of_tropical_plants")
		);
		Item waterPlantsItem = BuiltInRegistries.ITEM.get(
				UnusualFurniture.id("bag_of_water_plants")
		);

		Set<Block> handledBlocks = Set.of(
				UFObjects.MUSHROOM_PATCH,
				mushroomPatchWall,
				UFObjects.TROPICAL_PLANT,
				tropicalPlantWall,
				UFObjects.WATER_PLANTS,
				waterPlantsWater
		);

		dropOther(UFObjects.MUSHROOM_PATCH, mushroomPatchItem);
		dropOther(mushroomPatchWall, mushroomPatchItem);

		dropOther(UFObjects.TROPICAL_PLANT, tropicalPlantItem);
		dropOther(tropicalPlantWall, tropicalPlantItem);

		addConditionalDrop(
				UFObjects.WATER_PLANTS,
				waterPlantsItem,
				AnyOfCondition.anyOf(
						LootItemBlockStatePropertyCondition.hasBlockStateProperties(UFObjects.WATER_PLANTS)
								.setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(WaterPlantsLandBlock.PLANT_TYPE, WaterPlantProperty.SINGLE)),
						LootItemBlockStatePropertyCondition.hasBlockStateProperties(UFObjects.WATER_PLANTS)
								.setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(WaterPlantsLandBlock.PLANT_TYPE, WaterPlantProperty.BOTTOM))
				)
		);
		dropOther(waterPlantsWater, waterPlantsItem);

		Set<Block> trashBlocks = Set.of(UFObjects.TRASH_BLOCKS.keys(Block[]::new));
		for (Block trash : trashBlocks) {
			addConditionalDrop(
					trash,
					trash,
					LootItemBlockStatePropertyCondition.hasBlockStateProperties(trash)
							.setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(TrashBlock.SHAPE, 0))
			);
		}

		Set<Block> tableLampBlocks = Set.of(UFObjects.TABLE_LAMP_BLOCKS.keys(Block[]::new));
		for (Block lamp : tableLampBlocks) {
			addConditionalDrop(
					lamp,
					lamp,
					AnyOfCondition.anyOf(
							LootItemBlockStatePropertyCondition.hasBlockStateProperties(lamp)
									.setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(TableLampBlock.SHAPE, FloorLampProperty.SINGLE)),
							LootItemBlockStatePropertyCondition.hasBlockStateProperties(lamp)
									.setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(TableLampBlock.SHAPE, FloorLampProperty.BOTTOM))
					)
			);
		}

		UFObjects.BLOCKS.forEachEntry((block, id) -> {
			if (!handledBlocks.contains(block)
					&& !trashBlocks.contains(block)
					&& !tableLampBlocks.contains(block)
					&& !UFObjects.LOOT_TABLE_BLACKLIST.contains(block)) {
				dropSelf(block);
			}
		});
	}
}
//?}

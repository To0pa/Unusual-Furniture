package net.toopa.unusual_furniture.fabric.datagen;

//? fabric {
import java.util.concurrent.CompletableFuture;

import net.minecraft.core.HolderLookup;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import net.toopa.unusual_furniture.common.reg.UFItemTags;

public class UFItemTagProvider extends FabricTagProvider.ItemTagProvider {

	private static final TagKey<Item> WATER_BUCKETS_COMMON = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "buckets/water"));
	private static final TagKey<Item> WATER_BUCKETS_FABRIC_LEGACY = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "water_buckets"));
	private static final TagKey<Item> WATER_BUCKETS_FORGE = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("forge", "buckets/water"));
	private static final TagKey<Item> MUSHROOMS_COMMON = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "mushrooms"));
	private static final TagKey<Item> MUSHROOMS_FORGE = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("forge", "mushrooms"));

	public UFItemTagProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> completableFuture) {
		super(output, completableFuture, null);
	}

	@Override
	protected void addTags(HolderLookup.Provider wrapperLookup) {
		getOrCreateTagBuilder(UFItemTags.COMMON_WATER_BUCKETS)
				.add(Items.WATER_BUCKET)
				.addOptionalTag(WATER_BUCKETS_COMMON)
				.addOptionalTag(WATER_BUCKETS_FABRIC_LEGACY)
				.addOptionalTag(WATER_BUCKETS_FORGE);

		getOrCreateTagBuilder(UFItemTags.MUSHROOMS)
				.add(Items.RED_MUSHROOM)
				.add(Items.BROWN_MUSHROOM)
				.addOptionalTag(MUSHROOMS_COMMON)
				.addOptionalTag(MUSHROOMS_FORGE);

		getOrCreateTagBuilder(UFItemTags.TROPICAL_PLANTS)
				.add(Items.SMALL_DRIPLEAF)
				.add(Items.SPORE_BLOSSOM)
				.add(Items.BIG_DRIPLEAF)
				.add(Items.JUNGLE_SAPLING);
		getOrCreateTagBuilder(UFItemTags.WATER_PLANTS)
				.add(Items.SEAGRASS)
				.add(Items.KELP)
				.add(Items.LILY_PAD)
				.add(Items.SEA_PICKLE);
	}
}
//?}

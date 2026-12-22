package net.toopa.unusual_furniture.client;

import net.toopa.unusual_furniture.client.model.DrawerModel;
import net.toopa.unusual_furniture.client.model.WallClockModel;
import net.toopa.unusual_furniture.client.particle.FurnitureSmokeParticle;
import net.toopa.unusual_furniture.client.renderer.DrawerRenderer;
import net.toopa.unusual_furniture.client.renderer.FrostRenderer;
import net.toopa.unusual_furniture.client.renderer.PlushRenderer;
import net.toopa.unusual_furniture.client.renderer.TableItemRenderer;
import net.toopa.unusual_furniture.client.renderer.ClothRenderer;
import net.toopa.unusual_furniture.client.renderer.WallClockRenderer;
import net.toopa.unusual_furniture.UnusualFurniture;
import net.toopa.unusual_furniture.common.network.FrostSyncPayload;
import net.toopa.unusual_furniture.common.network.ClothSyncPayload;
import net.toopa.unusual_furniture.common.reg.UFBlockEntityTypes;
import net.toopa.unusual_furniture.common.reg.UFEntityTypes;
import net.toopa.unusual_furniture.common.reg.UFObjects;
import net.toopa.unusual_furniture.common.reg.UFParticleTypes;

import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.GrassColor;

public class UnusualFurnitureClient {

	private UnusualFurnitureClient() {}

	public static void initEarly() {
		ClientAbstraction.INSTANCE.registerLayerDefinition(DrawerModel.LAYER_LOCATION, DrawerModel::createBodyLayer);
		ClientAbstraction.INSTANCE.registerLayerDefinition(WallClockModel.LAYER_LOCATION, WallClockModel::createBodyLayer);
		ClientAbstraction.INSTANCE.registerClientParticleType(UFParticleTypes.FURNITURE_SMOKE, FurnitureSmokeParticle.FurnitureSmokeParticleProvider::new);
		// NeoForge registers GUI layers before client setup
		ClientAbstraction.INSTANCE.registerHudRenderer(PlacingHintOverlay.ID, PlacingHintOverlay::render);
		ClientAbstraction.INSTANCE.registerClientboundHandler(FrostSyncPayload.TYPE, FrostRenderer::handleSync);
		ClientAbstraction.INSTANCE.registerClientboundHandler(ClothSyncPayload.TYPE, ClothRenderer::handleSync);
	}

	public static void init() {
		ClientAbstraction.INSTANCE.registerRenderType(RenderType.cutoutMipped(),
				UFObjects.LEGACY_INDUSTRIAL_TABLE,
				UFObjects.COFFEE_TABLE
		);
		UFObjects.BENCH_BLOCKS.forEachEntry((block, reLo) -> ClientAbstraction.INSTANCE.registerRenderType(RenderType.cutoutMipped(), block));
		UFObjects.CURTAIN_BLOCKS.forEachEntry((block, reLo) -> ClientAbstraction.INSTANCE.registerRenderType(RenderType.cutoutMipped(), block));
		UFObjects.FLOOR_LAMP_BLOCKS.forEachEntry((block, reLo) -> ClientAbstraction.INSTANCE.registerRenderType(RenderType.cutoutMipped(), block));
		UFObjects.LAMP_BLOCKS.forEachEntry((block, reLo) -> ClientAbstraction.INSTANCE.registerRenderType(RenderType.translucent(), block));
		UFObjects.POT_BLOCKS.forEachEntry((block, reLo) -> ClientAbstraction.INSTANCE.registerRenderType(RenderType.cutoutMipped(), block));
		ClientAbstraction.INSTANCE.registerRenderType(RenderType.cutoutMipped(),
				UFObjects.TROPICAL_PLANT,
				BuiltInRegistries.BLOCK.get(UnusualFurniture.id("tropical_plant_wall")),
				UFObjects.WOOD_SETS.get("bamboo").chair(),
				UFObjects.WATER_PLANTS,
				BuiltInRegistries.BLOCK.get(UnusualFurniture.id("water_plant")),
				UFObjects.POSTER
		);
		UFObjects.TRASH_BLOCKS.forEachEntry((block, reLo) -> ClientAbstraction.INSTANCE.registerRenderType(RenderType.cutoutMipped(), block));
		UFObjects.TABLE_LAMP_BLOCKS.forEachEntry((block, reLo) -> ClientAbstraction.INSTANCE.registerRenderType(RenderType.cutoutMipped(), block));
		ClientAbstraction.INSTANCE.registerRenderType(RenderType.cutoutMipped(),
				UFObjects.MANHOLE,
				UFObjects.TOOLBOX,
				UFObjects.LEGACY_PIG_PLUSH,
				UFObjects.LEGACY_COW_PLUSH,
				UFObjects.BROOM,
				UFObjects.RAKE
		);
		ClientAbstraction.INSTANCE.registerBlockColors(
				(blockState, blockAndTintGetter, blockPos, i) -> blockAndTintGetter != null && blockPos != null ? BiomeColors.getAverageFoliageColor(blockAndTintGetter, blockPos) : GrassColor.getDefaultColor(),
				UFObjects.TROPICAL_PLANT,
				BuiltInRegistries.BLOCK.get(UnusualFurniture.id("tropical_plant_wall")),
				BuiltInRegistries.BLOCK.get(UnusualFurniture.id("water_plant")));
		ClientAbstraction.INSTANCE.registerEntityRenderer(UFEntityTypes.SEAT, NoopRenderer::new);
		ClientAbstraction.INSTANCE.registerEntityRenderer(UFEntityTypes.PLUSH, PlushRenderer::new);
		ClientAbstraction.INSTANCE.registerEntityRenderer(UFEntityTypes.TABLE_ITEM, TableItemRenderer::new);
		BlockEntityRenderers.register(UFBlockEntityTypes.DRAWER_BLOCK_ENTITY, DrawerRenderer::new);
		BlockEntityRenderers.register(UFBlockEntityTypes.WALL_CLOCK_BLOCK_ENTITY, WallClockRenderer::new);
	}
}

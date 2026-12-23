package net.to0pa.unusual_furniture.client;

import net.to0pa.unusual_furniture.UnusualFurniture;
import net.to0pa.unusual_furniture.client.model.DrawerModel;
import net.to0pa.unusual_furniture.client.model.WallClockModel;
import net.to0pa.unusual_furniture.client.particle.FurnitureSmokeParticle;
import net.to0pa.unusual_furniture.client.renderer.ClothRenderer;
import net.to0pa.unusual_furniture.client.renderer.DrawerRenderer;
import net.to0pa.unusual_furniture.client.renderer.FrostRenderer;
import net.to0pa.unusual_furniture.client.renderer.PlushRenderer;
import net.to0pa.unusual_furniture.client.renderer.TableItemRenderer;
import net.to0pa.unusual_furniture.client.renderer.WallClockRenderer;
import net.to0pa.unusual_furniture.common.cloth.Cloth;
import net.to0pa.unusual_furniture.common.frost.Frost;
import net.to0pa.unusual_furniture.common.network.ClothSyncPayload;
import net.to0pa.unusual_furniture.common.network.FrostSyncPayload;
import net.to0pa.unusual_furniture.common.reg.UFBlockEntityTypes;
import net.to0pa.unusual_furniture.common.reg.UFEntityTypes;
import net.to0pa.unusual_furniture.common.reg.UFObjects;
import net.to0pa.unusual_furniture.common.reg.UFParticleTypes;

import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;

//? if <26.1 {
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.GrassColor;
//?} else {
/*import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.color.block.BlockTintSources;
*///?}

public class UnusualFurnitureClient {

	private UnusualFurnitureClient() {}

	public static void initEarly() {
		ClientAbstraction.INSTANCE.registerLayerDefinition(DrawerModel.LAYER_LOCATION, DrawerModel::createBodyLayer);
		ClientAbstraction.INSTANCE.registerLayerDefinition(WallClockModel.LAYER_LOCATION, WallClockModel::createBodyLayer);
		ClientAbstraction.INSTANCE.registerClientParticleType(UFParticleTypes.FURNITURE_SMOKE, FurnitureSmokeParticle.FurnitureSmokeParticleProvider::new);
		// NeoForge registers GUI layers and block entity renderers before client setup
		ClientAbstraction.INSTANCE.registerHudRenderer(PlacingHintOverlay.ID, PlacingHintOverlay::render);
		ClientAbstraction.INSTANCE.registerBlockEntityRenderer(() -> UFBlockEntityTypes.DRAWER_BLOCK_ENTITY, DrawerRenderer::new);
		ClientAbstraction.INSTANCE.registerBlockEntityRenderer(() -> UFBlockEntityTypes.WALL_CLOCK_BLOCK_ENTITY, WallClockRenderer::new);
		ClientAbstraction.INSTANCE.registerClientboundHandler(FrostSyncPayload.TYPE, FrostRenderer::handleSync);
		ClientAbstraction.INSTANCE.registerClientboundHandler(ClothSyncPayload.TYPE, ClothRenderer::handleSync);
		ClientAbstraction.INSTANCE.registerClientReloadListener(UnusualFurniture.id("overlay_cache"), () -> {
			FrostRenderer.clearCache();
			ClothRenderer.clearCache();
		});
		ClientAbstraction.INSTANCE.registerClientDisconnectListener(() -> {
			Frost.clearClientState();
			Cloth.clearClientState();
			FrostRenderer.clearPositions();
			ClothRenderer.clearPositions();
		});
	}

	public static void init() {
		//? if <26.1 {
		ClientAbstraction.INSTANCE.registerRenderType(RenderType.cutoutMipped(),
				UFObjects.LEGACY_INDUSTRIAL_TABLE,
				UFObjects.COFFEE_TABLE
		);
		ClientAbstraction.INSTANCE.registerRenderType(RenderType.cutoutMipped(), UFObjects.BENCH_BLOCKS.keys(Block[]::new));
		ClientAbstraction.INSTANCE.registerRenderType(RenderType.cutoutMipped(), UFObjects.CURTAIN_BLOCKS.keys(Block[]::new));
		ClientAbstraction.INSTANCE.registerRenderType(RenderType.cutoutMipped(), UFObjects.FLOOR_LAMP_BLOCKS.keys(Block[]::new));
		ClientAbstraction.INSTANCE.registerRenderType(RenderType.translucent(), UFObjects.LAMP_BLOCKS.keys(Block[]::new));
		ClientAbstraction.INSTANCE.registerRenderType(RenderType.cutoutMipped(), UFObjects.POT_BLOCKS.keys(Block[]::new));
		ClientAbstraction.INSTANCE.registerRenderType(RenderType.cutoutMipped(),
				UFObjects.TROPICAL_PLANT,
				BuiltInRegistries.BLOCK.get(UnusualFurniture.id("tropical_plant_wall")),
				UFObjects.WOOD_SETS.get("bamboo").chair(),
				UFObjects.WATER_PLANTS,
				BuiltInRegistries.BLOCK.get(UnusualFurniture.id("water_plant")),
				UFObjects.POSTER
		);
		ClientAbstraction.INSTANCE.registerRenderType(RenderType.cutoutMipped(), UFObjects.TRASH_BLOCKS.keys(Block[]::new));
		ClientAbstraction.INSTANCE.registerRenderType(RenderType.cutoutMipped(), UFObjects.TABLE_LAMP_BLOCKS.keys(Block[]::new));
		ClientAbstraction.INSTANCE.registerRenderType(RenderType.cutoutMipped(),
				UFObjects.MANHOLE,
				UFObjects.TOOLBOX,
				UFObjects.LEGACY_PIG_PLUSH,
				UFObjects.LEGACY_COW_PLUSH,
				UFObjects.LEGACY_CAT_PLUSH,
				UFObjects.BROOM,
				UFObjects.RAKE
		);
		//?} else {
		/*ClientAbstraction.INSTANCE.registerLevelOverlayRenderer(cameraPosition -> {
			// Cloths before frost so frost sits on top when both are present
			PoseStack poseStack = new PoseStack();
			ClothRenderer.render(cameraPosition, poseStack);
			FrostRenderer.render(cameraPosition, poseStack);
		});
		*///?}
		ClientAbstraction.INSTANCE.registerBlockColors(
				//? if <26.1 {
				(blockState, tintGetter, blockPos, tintIndex) -> {
					if (tintGetter != null && blockPos != null) {
						return BiomeColors.getAverageFoliageColor(tintGetter, blockPos);
					}
					return GrassColor.getDefaultColor();
				},
				//?} else {
				/*BlockTintSources.foliage(),
				*///?}
				UFObjects.TROPICAL_PLANT,
				BuiltInRegistries.BLOCK.get(UnusualFurniture.id("tropical_plant_wall")),
				BuiltInRegistries.BLOCK.get(UnusualFurniture.id("water_plant")));
		ClientAbstraction.INSTANCE.registerEntityRenderer(UFEntityTypes.SEAT, NoopRenderer::new);
		ClientAbstraction.INSTANCE.registerEntityRenderer(UFEntityTypes.PLUSH, PlushRenderer::new);
		ClientAbstraction.INSTANCE.registerEntityRenderer(UFEntityTypes.TABLE_ITEM, TableItemRenderer::new);
	}
}

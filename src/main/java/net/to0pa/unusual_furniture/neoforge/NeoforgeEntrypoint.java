package net.to0pa.unusual_furniture.neoforge;

//? neoforge {
/*import net.minecraft.core.registries.Registries;
import net.minecraft.world.InteractionResult;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
//? if >=26.1 {
/^import net.neoforged.neoforge.event.level.LevelEvent;

import net.minecraft.server.level.ServerLevel;
^///?}

import net.to0pa.unusual_furniture.UFEventHandler;
import net.to0pa.unusual_furniture.UnusualFurniture;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

import net.to0pa.unusual_furniture.client.UnusualFurnitureClient;
import net.to0pa.unusual_furniture.common.reg.*;

@Mod(UnusualFurniture.MOD_ID)
@EventBusSubscriber(modid = UnusualFurniture.MOD_ID)
public class NeoforgeEntrypoint {

	public NeoforgeEntrypoint(IEventBus modBus) {
		NeoCommonAbstraction.EVENT_BUS = modBus;
		for (var action : NeoCommonAbstraction.instance().lateActions()) {
			action.accept(modBus);
		}
		//? if <26.1 {
		boolean isClient = FMLEnvironment.dist.isClient();
		//?} else {
		/^boolean isClient = FMLEnvironment.getDist().isClient();
		^///?}
		if (isClient) {
			UnusualFurnitureClient.initEarly();
		}
		NeoCommonAbstraction.instance().lateActions().clear();
		UnusualFurniture.init();
	}

	@EventBusSubscriber(modid = UnusualFurniture.MOD_ID, value = Dist.CLIENT)
	public static class ClientEvents {
		@SubscribeEvent
		public static void onClientSetup(final FMLClientSetupEvent event) {
			event.enqueueWork(UnusualFurnitureClient::init);
		}
	}

	@SubscribeEvent
	static void register(RegisterEvent event) {
		if (event.getRegistryKey().equals(Registries.BLOCK)) {
			UFObjects.setup();
			UFObjects.registerBlocks();
			UFRegistryAliases.addBlockAliases();
		}
		if (event.getRegistryKey().equals(Registries.ITEM)) {
			UFObjects.registerItems();
			UFRegistryAliases.addItemAliases();
		}
		if (event.getRegistryKey().equals(Registries.BLOCK_ENTITY_TYPE)) {
			UFBlockEntityTypes.init();
		}
		if (event.getRegistryKey().equals(Registries.CREATIVE_MODE_TAB)) {
			UFCreativeTabs.init();
		}
		if (event.getRegistryKey().equals(Registries.ENTITY_TYPE)) {
			UFEntityTypes.init();
		}
		if (event.getRegistryKey().equals(Registries.PARTICLE_TYPE)) {
			UFParticleTypes.init();
		}
		if (event.getRegistryKey().equals(Registries.SOUND_EVENT)) {
			UFSoundEvents.init();
		}
	}

	@SubscribeEvent
	static void onUseBlock(PlayerInteractEvent.RightClickBlock event) {
		InteractionResult result = UFEventHandler.onBlockClick(event.getEntity(), event.getLevel(), event.getHand(), event.getHitVec());
		if (result != InteractionResult.PASS) {
			// Like Fabric's UseBlockCallback: stop the block and the item from being used too
			event.setCanceled(true);
			event.setCancellationResult(result);
		}
	}

	//? if >=26.1 {
	/^@SubscribeEvent
	static void migrateSavedData(LevelEvent.Load event) {
		if (event.getLevel() instanceof ServerLevel level) {
			UFEventHandler.migrateSavedData(level);
		}
	}
	^///?}

	@SubscribeEvent
	static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
		UFEventHandler.addToCreativeTab(event);
	}

}
*///?}

package net.to0pa.unusual_furniture.fabric;

//? fabric {
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;

import net.minecraft.world.item.CreativeModeTabs;

import net.to0pa.unusual_furniture.UFEventHandler;
import net.to0pa.unusual_furniture.UnusualFurniture;
import net.to0pa.unusual_furniture.common.reg.UFBlockEntityTypes;
import net.to0pa.unusual_furniture.common.reg.UFCreativeTabs;
import net.to0pa.unusual_furniture.common.reg.UFEntityTypes;
import net.to0pa.unusual_furniture.common.reg.UFObjects;
import net.to0pa.unusual_furniture.common.reg.UFParticleTypes;
import net.to0pa.unusual_furniture.common.reg.UFRegistryAliases;
import net.to0pa.unusual_furniture.common.reg.UFSoundEvents;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;

public class FabricEntrypoint implements ModInitializer {

	@Override
	public void onInitialize() {
		UnusualFurniture.init();

		initRegistries();

		UseBlockCallback.EVENT.register(UFEventHandler::onBlockClick);
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS).register(UFEventHandler::addToCreativeTab);
	}

	public static void initRegistries() {
		UFObjects.init();
		UFRegistryAliases.addAliases();
		UFBlockEntityTypes.init();
		UFCreativeTabs.init();
		UFEntityTypes.init();
		UFParticleTypes.init();
		UFSoundEvents.init();
	}
}
//?}

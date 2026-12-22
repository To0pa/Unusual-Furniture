package net.to0pa.unusual_furniture.fabric;

//? fabric {
import net.to0pa.unusual_furniture.client.UnusualFurnitureClient;

import net.fabricmc.api.ClientModInitializer;

public class FabricClientEntrypoint implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
		UnusualFurnitureClient.initEarly();
		UnusualFurnitureClient.init();
	}

}
//?}

package net.to0pa.unusual_furniture.fabric;

//? fabric {
import dev.kikugie.fletching_table.fabric.Entrypoint;
import net.to0pa.unusual_furniture.client.UnusualFurnitureClient;

import net.fabricmc.api.ClientModInitializer;

@Entrypoint("client")
public class FabricClientEntrypoint implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
		UnusualFurnitureClient.initEarly();
		UnusualFurnitureClient.init();
	}

}
//?}

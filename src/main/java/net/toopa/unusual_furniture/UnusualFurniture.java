package net.toopa.unusual_furniture;

import net.toopa.unusual_furniture.common.frost.FrostCommand;
import net.toopa.unusual_furniture.common.network.UFNetworking;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.resources.ResourceLocation;

public class UnusualFurniture {

	public static final String MOD_ID = "unusual_furniture";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private UnusualFurniture() {}

	public static void init() {
		LOGGER.info("Initializing {} on {}", MOD_ID, CommonAbstraction.INSTANCE.loader());
		UFNetworking.init();
		CommonAbstraction.INSTANCE.registerCommands(FrostCommand::register);
	}

	public static ResourceLocation id(String name) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, name);
	}
}

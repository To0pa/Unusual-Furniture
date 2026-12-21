package net.toopa.unusual_furniture;

import net.toopa.unusual_furniture.common.frost.FrostCommand;
import net.toopa.unusual_furniture.common.network.UFNetworking;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class UnusualFurniture {

	public static final String MOD_ID = "unusual_furniture";
	public static final Logger LOG = LoggerFactory.getLogger(MOD_ID);

	public static void init() {
		LOG.info("Initializing {} on {}", MOD_ID, CommonAbstraction.INSTANCE.loader());
		UFNetworking.init();
		CommonAbstraction.INSTANCE.registerCommands(FrostCommand::register);
	}

}

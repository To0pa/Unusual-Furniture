package net.to0pa.unusual_furniture.common.util;

//? if >=26.1 {
/*import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import net.to0pa.unusual_furniture.UnusualFurniture;

import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.storage.LevelResource;

// Until 26.1 a level's saved data was <dimension folder>/data/<name>.dat. Since then vanilla gives the overworld, the
// nether and the end folders of their own and saves by namespace, but its world upgrade leaves modded files behind.
public final class LegacySavedData {

	private LegacySavedData() {
	}

	// Moves the file to where id is saved now, unless there is one already. The contents need no change.
	public static void migrate(ServerLevel level, String oldName, ResourceLocation id) {
		Path root = level.getServer().getWorldPath(LevelResource.ROOT);
		Path current = id.withSuffix(".dat").resolveAgainst(DimensionType.getStorageFolder(level.dimension(), root).resolve("data"));
		Path legacy = legacyDimensionFolder(level.dimension(), root).resolve("data").resolve(oldName + ".dat");
		if (Files.exists(current) || !Files.exists(legacy)) {
			return;
		}
		try {
			Files.createDirectories(current.getParent());
			Files.move(legacy, current);
			UnusualFurniture.LOGGER.info("Moved {} to {}", legacy, current);
		} catch (IOException e) {
			UnusualFurniture.LOGGER.error("Could not move {} to {}", legacy, current, e);
		}
	}

	private static Path legacyDimensionFolder(ResourceKey<Level> dimension, Path root) {
		if (dimension == Level.OVERWORLD) {
			return root;
		}
		if (dimension == Level.NETHER) {
			return root.resolve("DIM-1");
		}
		if (dimension == Level.END) {
			return root.resolve("DIM1");
		}
		return DimensionType.getStorageFolder(dimension, root);
	}
}
*///?}

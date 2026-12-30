package net.to0pa.unusual_furniture.fabric.datagen;

//? if fabric && <1.21.4 {
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Pattern;

import com.google.common.hash.HashCode;
import com.google.common.hash.Hashing;
import net.to0pa.unusual_furniture.common.reg.BackportedWoods;

import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;

// Birch stands in for the backported woods, this puts their own blocks back in the generated files
public record BackportedWoodProvider(DataProvider provider) implements DataProvider {

	private static final Pattern RECIPE_INGREDIENT = Pattern.compile("\"item\": \"minecraft:(\\w*birch_\\w+)\"");
	//? if >=1.20.5 {
	private static final Pattern ADVANCEMENT_ITEM = Pattern.compile("\"items\": \"minecraft:(\\w*birch_\\w+)\"");
	private static final String ADVANCEMENT_TAG = "\"items\": \"#unusual_furniture:$1\"";
	//?} else {
	/*private static final Pattern ADVANCEMENT_ITEM = Pattern.compile("\"items\": \\[\\s*\"minecraft:(\\w*birch_\\w+)\"\\s*]");
	private static final String ADVANCEMENT_TAG = "\"tag\": \"unusual_furniture:$1\"";
	*///?}

	@Override
	public CompletableFuture<?> run(CachedOutput output) {
		return provider.run((path, data, hash) -> write(output, path, data, hash));
	}

	private static void write(CachedOutput output, Path path, byte[] data, HashCode hash) throws IOException {
		String fileName = path.getFileName().toString();
		Optional<String> wood = BackportedWoods.NAMES.stream().filter(fileName::contains).findFirst();
		if (wood.isEmpty()) {
			output.writeIfNeeded(path, data, hash);
			return;
		}
		String content = new String(data, StandardCharsets.UTF_8);
		content = RECIPE_INGREDIENT.matcher(content).replaceAll("\"tag\": \"unusual_furniture:$1\"");
		content = ADVANCEMENT_ITEM.matcher(content).replaceAll(ADVANCEMENT_TAG);
		byte[] woodData = content.replace("birch_", wood.get() + "_").getBytes(StandardCharsets.UTF_8);
		output.writeIfNeeded(path, woodData, Hashing.sha1().hashBytes(woodData));
	}

	@Override
	public String getName() {
		return provider.getName();
	}
}
//?}

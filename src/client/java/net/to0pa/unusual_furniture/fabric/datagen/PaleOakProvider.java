package net.to0pa.unusual_furniture.fabric.datagen;

//? if fabric && <1.21.4 {
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Pattern;

import com.google.common.hash.HashCode;
import com.google.common.hash.Hashing;
import net.to0pa.unusual_furniture.common.reg.PaleOak;

import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;

// Generates pale oak's needed stuff for versions without a Blocks.PALE_OAK by just copying birch
public record PaleOakProvider(DataProvider provider) implements DataProvider {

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
		if (!path.getFileName().toString().contains(PaleOak.WOOD_NAME)) {
			output.writeIfNeeded(path, data, hash);
			return;
		}
		String content = new String(data, StandardCharsets.UTF_8);
		content = RECIPE_INGREDIENT.matcher(content).replaceAll("\"tag\": \"unusual_furniture:$1\"");
		content = ADVANCEMENT_ITEM.matcher(content).replaceAll(ADVANCEMENT_TAG);
		byte[] paleOakData = content.replace("birch_", PaleOak.WOOD_NAME + "_").getBytes(StandardCharsets.UTF_8);
		output.writeIfNeeded(path, paleOakData, Hashing.sha1().hashBytes(paleOakData));
	}

	@Override
	public String getName() {
		return provider.getName();
	}
}
//?}

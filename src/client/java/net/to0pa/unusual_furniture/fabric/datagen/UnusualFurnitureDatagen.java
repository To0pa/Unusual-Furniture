package net.to0pa.unusual_furniture.fabric.datagen;

//? fabric {
import dev.kikugie.fletching_table.fabric.Entrypoint;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
//? if <26.1 {
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
//?}

@Entrypoint("fabric-datagen")
public class UnusualFurnitureDatagen implements DataGeneratorEntrypoint {
	@Override
	public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
		FabricDataGenerator.Pack pack = fabricDataGenerator.createPack();

		pack.addProvider(UFBlockLootTableProvider::new);
		pack.addProvider(UFBlockTagProvider::new);
		pack.addProvider(UFItemTagProvider::new);
		pack.addProvider(UFEntityTypeTagProvider::new);
		pack.addProvider(UFLanguageProvider::new);
		//? if <26.1 {
		pack.addProvider((FabricDataOutput output) -> new BackportedWoodProvider(new UFModelProvider(output)));
		pack.addProvider((output, registries) -> new BackportedWoodProvider(new UFRecipeProvider(output, registries)));
		//?} else {
		/*pack.addProvider(UFModelProvider::new);
		pack.addProvider(UFRecipeProvider.Runner::new);
		*///?}
	}
}
//?}

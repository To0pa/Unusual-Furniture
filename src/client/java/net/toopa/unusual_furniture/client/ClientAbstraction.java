package net.toopa.unusual_furniture.client;

import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Supplier;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.color.block.BlockColor;
import net.minecraft.client.color.item.ItemColor;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

//? <26.1 {
//?} else {
//import net.minecraft.client.renderer.rendertype.RenderType;
//?}
//? fabric {
import net.toopa.unusual_furniture.fabric.FabricClientAbstraction;
//?}
//? neoforge {
/*import net.toopa.unusual_furniture.neoforge.NeoClientAbstraction;
 *///?}
//? forge {
/*import net.toopa.unusual_furniture.forge.ForgeClientAbstraction;
 *///?}

/** The client half of {@link net.toopa.unusual_furniture.CommonAbstraction}. */
public interface ClientAbstraction {

	//? fabric {
	ClientAbstraction INSTANCE = new FabricClientAbstraction();
	//?}
	//? neoforge {
	//ClientAbstraction INSTANCE = new NeoClientAbstraction();
	//?}
	//? forge {
	//ClientAbstraction INSTANCE = new ForgeClientAbstraction();
	//?}

	<T extends ParticleOptions> void registerClientParticleType(ParticleType<T> type, CommonSpriteParticleRegistration<T> factory);

	void registerRenderType(RenderType renderType, Block... blocks);

	<T extends Entity> void registerEntityRenderer(EntityType<? extends T> type, EntityRendererProvider<T> provider);

	void registerLayerDefinition(ModelLayerLocation modelLayer, CommonTexturedModelDataProvider provider);

	void registerHudRenderer(ResourceLocation id, Consumer<GuiGraphics> renderer);

	void sendToServer(CustomPacketPayload payload);

	/** The handler runs on the client thread. */
	<T extends CustomPacketPayload> void registerClientboundHandler(CustomPacketPayload.Type<T> type, Consumer<T> handler);

	void registerItemColors(ItemColor color, Supplier<? extends ItemLike>... items);

	void registerBlockColors(BlockColor color, Supplier<? extends Block>... blocks);

	default void registerItemColors(ItemColor color, ItemLike... items) {
		Supplier<ItemLike>[] array = new Supplier[items.length];
		for (var i = 0; i < items.length; i++) {
			var item = Objects.requireNonNull(items[i], "items[i] is null!");
			array[i] = () -> item;
		}
		registerItemColors(color, array);
	}

	default void registerBlockColors(BlockColor color, Block... blocks) {
		Supplier<Block>[] array = new Supplier[blocks.length];
		for (var i = 0; i < blocks.length; i++) {
			var block = Objects.requireNonNull(blocks[i], "blocks[i] is null!");
			array[i] = () -> block;
		}
		registerBlockColors(color, array);
	}

	@FunctionalInterface
	interface CommonSpriteParticleRegistration<T extends ParticleOptions> {
		ParticleProvider<T> create(SpriteSet sprites);
	}

	@FunctionalInterface
	interface CommonTexturedModelDataProvider {
		LayerDefinition createModelData();
	}
}

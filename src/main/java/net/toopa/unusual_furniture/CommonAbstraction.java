package net.toopa.unusual_furniture;

import java.nio.file.Path;
import java.util.Objects;
import java.util.function.BiConsumer;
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
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

//? <26.1 {
//?} else {
//import net.minecraft.client.renderer.rendertype.RenderType;
//?}
//? fabric {
import net.toopa.unusual_furniture.fabric.FabricCommonAbstraction;
//?}
//? neoforge {
/*import java.util.ArrayList;

import net.toopa.unusual_furniture.neoforge.NeoCommonAbstraction;
 *///?}
//? forge {
/*import java.util.ArrayList;

import net.toopa.unusual_furniture.forge.ForgeCommonAbstraction;
 *///?}

public interface CommonAbstraction {

	//? fabric {
	CommonAbstraction INSTANCE = new FabricCommonAbstraction();
	//?}
	//? neoforge {
	//CommonAbstraction INSTANCE = new NeoCommonAbstraction(new ArrayList<>());
	//?}
	//? forge {
	//CommonAbstraction INSTANCE = new ForgeCommonAbstraction(new ArrayList<>());
	//?}

	boolean isModLoaded(String modid);

	String loader();

	Path getConfigDir();

	boolean isDevelopment();

	<T extends ParticleOptions> void registerClientParticleType(ParticleType<T> type, CommonSpriteParticleRegistration<T> factory);

	void registerRenderType(RenderType renderType, Block... blocks);

	<T extends Entity> void registerEntityRenderer(EntityType<? extends T> type, EntityRendererProvider<T> provider);

	void registerLayerDefinition(ModelLayerLocation modelLayer, CommonTexturedModelDataProvider provider);

	void registerHudRenderer(ResourceLocation id, Consumer<GuiGraphics> renderer);

	/** The handler runs on the server thread. */
	<T extends CustomPacketPayload> void registerServerboundPayload(CustomPacketPayload.Type<T> type, StreamCodec<RegistryFriendlyByteBuf, T> codec, BiConsumer<T, ServerPlayer> handler);

	void sendToServer(CustomPacketPayload payload);

	/** A payload the server sends to clients. Call on both sides; the client gives its handler with {@link #registerClientboundHandler}. */
	<T extends CustomPacketPayload> void registerClientboundPayload(CustomPacketPayload.Type<T> type, StreamCodec<RegistryFriendlyByteBuf, T> codec);

	/** Client only. The handler runs on the client thread. */
	<T extends CustomPacketPayload> void registerClientboundHandler(CustomPacketPayload.Type<T> type, Consumer<T> handler);

	void sendToPlayer(ServerPlayer player, CustomPacketPayload payload);

	void addRegistryAlias(Registry<?> registry, ResourceLocation oldId, ResourceLocation newId);

	/** Adds server commands, each time the server builds its command list. */
	void registerCommands(Consumer<com.mojang.brigadier.CommandDispatcher<net.minecraft.commands.CommandSourceStack>> registrar);

	/** Lets vanilla oxidize, scrape and strike with lightning a modded copper block. On NeoForge this is done by data maps. */
	void registerOxidizable(Block block, Block next);

	/** Lets vanilla wax and unwax a modded copper block. On NeoForge this is done by data maps. */
	void registerWaxable(Block unwaxed, Block waxed);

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

package net.toopa.unusual_furniture;

import java.nio.file.Path;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import net.minecraft.core.Registry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;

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
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;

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

	/** The handler runs on the server thread. */
	<T extends CustomPacketPayload> void registerServerboundPayload(CustomPacketPayload.Type<T> type, StreamCodec<RegistryFriendlyByteBuf, T> codec, BiConsumer<T, ServerPlayer> handler);

	/** A payload the server sends to clients. Call on both sides; the client gives its handler with its own abstraction. */
	<T extends CustomPacketPayload> void registerClientboundPayload(CustomPacketPayload.Type<T> type, StreamCodec<RegistryFriendlyByteBuf, T> codec);

	void sendToPlayer(ServerPlayer player, CustomPacketPayload payload);

	void addRegistryAlias(Registry<?> registry, ResourceLocation oldId, ResourceLocation newId);

	/** Adds server commands, each time the server builds its command list. */
	void registerCommands(Consumer<CommandDispatcher<CommandSourceStack>> registrar);

	/** Lets vanilla oxidize, scrape and strike with lightning a modded copper block. On NeoForge this is done by data maps. */
	void registerOxidizable(Block block, Block next);

	/** Lets vanilla wax and unwax a modded copper block. On NeoForge this is done by data maps. */
	void registerWaxable(Block unwaxed, Block waxed);
}

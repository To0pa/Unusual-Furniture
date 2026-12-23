package net.to0pa.unusual_furniture.neoforge;

//? neoforge {
/*import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import net.to0pa.unusual_furniture.CommonAbstraction;
import org.jspecify.annotations.Nullable;

import net.minecraft.core.Registry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.IRegistryExtension;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

public record NeoCommonAbstraction(List<Consumer<IEventBus>> lateActions) implements CommonAbstraction {
	public static @Nullable IEventBus EVENT_BUS = null;
	static final Map<CustomPacketPayload.Type<?>, Consumer<?>> CLIENT_HANDLERS = new ConcurrentHashMap<>();

	public static NeoCommonAbstraction instance() {
		return (NeoCommonAbstraction) CommonAbstraction.INSTANCE;
	}

	@Override
	public boolean isModLoaded(String modid) {
		return ModList.get().isLoaded(modid);
	}

	@Override
	public String loader() {
		return "neoforge";
	}

	@Override
	public Path getConfigDir() {
		return FMLPaths.CONFIGDIR.get();
	}

	@Override
	public boolean isDevelopment() {
		//? if <26.1 {
		return !FMLEnvironment.production;
		//?} else {
		/^return !FMLEnvironment.isProduction();
		^///?}
	}

	@Override
	public <T extends CustomPacketPayload> void registerServerboundPayload(CustomPacketPayload.Type<T> type, StreamCodec<RegistryFriendlyByteBuf, T> codec, BiConsumer<T, ServerPlayer> handler) {
		addLateAction(bus -> {
			bus.addListener(RegisterPayloadHandlersEvent.class, event -> {
				event.registrar("1").playToServer(type, codec, (payload, context) -> handler.accept(payload, (ServerPlayer) context.player()));
			});
		});
	}

	@Override
	public <T extends CustomPacketPayload> void registerClientboundPayload(CustomPacketPayload.Type<T> type, StreamCodec<RegistryFriendlyByteBuf, T> codec) {
		// NeoForge wants the handler with the payload, on both sides: it looks up the one the client gave later
		addLateAction(bus -> {
			bus.addListener(RegisterPayloadHandlersEvent.class, event -> {
				event.registrar("1").playToClient(type, codec, (payload, context) -> {
					@SuppressWarnings("unchecked")
					Consumer<T> handler = (Consumer<T>) CLIENT_HANDLERS.get(type);
					if (handler != null) {
						handler.accept(payload);
					}
				});
			});
		});
	}

	@Override
	public void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
		PacketDistributor.sendToPlayer(player, payload);
	}

	@Override
	public void registerCommands(Consumer<CommandDispatcher<CommandSourceStack>> registrar) {
		NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent event) -> registrar.accept(event.getDispatcher()));
	}

	@Override
	public void addRegistryAlias(Registry<?> registry, ResourceLocation oldId, ResourceLocation newId) {
		((IRegistryExtension<?>) registry).addAlias(oldId, newId);
	}

	@Override
	public void registerOxidizable(Block block, Block next) {
		// data/neoforge/data_maps/block/oxidizables.json
	}

	@Override
	public void registerWaxable(Block unwaxed, Block waxed) {
		// data/neoforge/data_maps/block/waxables.json
	}

	public void addLateAction(Consumer<IEventBus> consumer) {
		if (EVENT_BUS != null) {
			consumer.accept(EVENT_BUS);
		} else {
			this.lateActions.add(consumer);
		}
	}
}
*///?}

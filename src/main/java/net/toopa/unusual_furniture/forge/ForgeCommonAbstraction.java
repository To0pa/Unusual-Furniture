package net.toopa.unusual_furniture.forge;

//? forge {
/*import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import net.toopa.unusual_furniture.CommonAbstraction;
import net.toopa.unusual_furniture.common.backport.LegacyPayloads;
import org.jspecify.annotations.Nullable;

import net.minecraft.core.Registry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.game.ClientboundCustomPayloadPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.event.EventNetworkChannel;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;

public record ForgeCommonAbstraction(List<Consumer<IEventBus>> lateActions) implements CommonAbstraction {
	public static @Nullable IEventBus EVENT_BUS = null;
	private static final String PROTOCOL = "1";
	private static final Map<ResourceLocation, EventNetworkChannel> CHANNELS = new ConcurrentHashMap<>();
	/^* Forge 1.20.1 has no oxidation or waxing registry: {@link ForgeEntrypoint} applies these with block events. *^/
	static final BiMap<Block, Block> OXIDIZABLES = HashBiMap.create();
	static final BiMap<Block, Block> WAXABLES = HashBiMap.create();
	/^* Forge only takes aliases while their registry is open, so they wait for its RegisterEvent in {@link ForgeEntrypoint}. *^/
	static final Map<ResourceKey<?>, Map<ResourceLocation, ResourceLocation>> PENDING_ALIASES = new ConcurrentHashMap<>();

	public static ForgeCommonAbstraction instance() {
		return (ForgeCommonAbstraction) CommonAbstraction.INSTANCE;
	}

	@Override
	public boolean isModLoaded(String modid) {
		return ModList.get().isLoaded(modid);
	}

	@Override
	public String loader() {
		return "forge";
	}

	@Override
	public Path getConfigDir() {
		return FMLPaths.CONFIGDIR.get();
	}

	@Override
	public boolean isDevelopment() {
		return !FMLEnvironment.production;
	}

	/^* One event channel per payload type, created the first time either side needs it. *^/
	static EventNetworkChannel channel(CustomPacketPayload.Type<?> type) {
		return CHANNELS.computeIfAbsent(type.id(), id -> NetworkRegistry.newEventChannel(id, () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals));
	}

	@Override
	public <T extends CustomPacketPayload> void registerServerboundPayload(CustomPacketPayload.Type<T> type, StreamCodec<RegistryFriendlyByteBuf, T> codec, BiConsumer<T, ServerPlayer> handler) {
		LegacyPayloads.register(type, codec);
		channel(type).addListener((NetworkEvent.ClientCustomPayloadEvent event) -> {
			NetworkEvent.Context context = event.getSource().get();
			ServerPlayer player = context.getSender();
			var payloadBuf = event.getPayload();
			if (player != null && payloadBuf != null) {
				T payload = LegacyPayloads.decode(type, payloadBuf);
				context.enqueueWork(() -> handler.accept(payload, player));
			}
			context.setPacketHandled(true);
		});
	}

	@Override
	public <T extends CustomPacketPayload> void registerClientboundPayload(CustomPacketPayload.Type<T> type, StreamCodec<RegistryFriendlyByteBuf, T> codec) {
		LegacyPayloads.register(type, codec);
		channel(type);
	}

	@Override
	public void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
		player.connection.send(new ClientboundCustomPayloadPacket(payload.type().id(), LegacyPayloads.encode(payload)));
	}

	@Override
	public void registerCommands(Consumer<CommandDispatcher<CommandSourceStack>> registrar) {
		MinecraftForge.EVENT_BUS.addListener((RegisterCommandsEvent event) -> registrar.accept(event.getDispatcher()));
	}

	@Override
	public void addRegistryAlias(Registry<?> registry, ResourceLocation oldId, ResourceLocation newId) {
		PENDING_ALIASES.computeIfAbsent(registry.key(), key -> new LinkedHashMap<>()).put(oldId, newId);
	}

	@Override
	public void registerOxidizable(Block block, Block next) {
		OXIDIZABLES.put(block, next);
	}

	@Override
	public void registerWaxable(Block unwaxed, Block waxed) {
		WAXABLES.put(unwaxed, waxed);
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

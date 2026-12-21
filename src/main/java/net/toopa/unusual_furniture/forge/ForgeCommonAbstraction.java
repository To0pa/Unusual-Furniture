package net.toopa.unusual_furniture.forge;

//? forge {
/*import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import net.toopa.unusual_furniture.CommonAbstraction;
import net.toopa.unusual_furniture.common.backport.LegacyPayloads;
import org.jetbrains.annotations.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.color.block.BlockColor;
import net.minecraft.client.color.item.ItemColor;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.game.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.game.ServerboundCustomPayloadPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.event.EventNetworkChannel;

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

	@Override
	public <T extends ParticleOptions> void registerClientParticleType(ParticleType<T> type, CommonSpriteParticleRegistration<T> factory) {
		addLateAction(bus -> bus.addListener((RegisterParticleProvidersEvent e) -> e.registerSpriteSet(type, factory::create)));
	}

	@Override
	@SuppressWarnings("deprecation")
	public void registerRenderType(RenderType renderType, Block... blocks) {
		for (Block block : blocks) {
			ItemBlockRenderTypes.setRenderLayer(block, renderType);
		}
	}

	@Override
	public <T extends Entity> void registerEntityRenderer(EntityType<? extends T> type, EntityRendererProvider<T> provider) {
		EntityRenderers.register(type, provider);
	}

	@Override
	public void registerLayerDefinition(ModelLayerLocation modelLayer, CommonTexturedModelDataProvider provider) {
		addLateAction(bus -> bus.addListener((EntityRenderersEvent.RegisterLayerDefinitions e) ->
				e.registerLayerDefinition(modelLayer, provider::createModelData)));
	}

	@Override
	public void registerHudRenderer(ResourceLocation id, Consumer<GuiGraphics> renderer) {
		addLateAction(bus -> bus.addListener((RegisterGuiOverlaysEvent e) ->
				e.registerAbove(VanillaGuiOverlay.CROSSHAIR.id(), id.getPath(), (gui, graphics, partialTick, width, height) -> renderer.accept(graphics))));
	}

	/^* One event channel per payload type, created the first time either side needs it. *^/
	private static EventNetworkChannel channel(CustomPacketPayload.Type<?> type) {
		return CHANNELS.computeIfAbsent(type.id(), id -> NetworkRegistry.newEventChannel(id, () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals));
	}

	@Override
	public <T extends CustomPacketPayload> void registerServerboundPayload(CustomPacketPayload.Type<T> type, StreamCodec<RegistryFriendlyByteBuf, T> codec, BiConsumer<T, ServerPlayer> handler) {
		LegacyPayloads.register(type, codec);
		channel(type).addListener((NetworkEvent.ClientCustomPayloadEvent event) -> {
			NetworkEvent.Context context = event.getSource().get();
			ServerPlayer player = context.getSender();
			if (player != null) {
				T payload = LegacyPayloads.decode(type, event.getPayload());
				context.enqueueWork(() -> handler.accept(payload, player));
			}
			context.setPacketHandled(true);
		});
	}

	@Override
	public void sendToServer(CustomPacketPayload payload) {
		ClientPacketListener connection = Minecraft.getInstance().getConnection();
		if (connection != null) {
			connection.send(new ServerboundCustomPayloadPacket(payload.type().id(), LegacyPayloads.encode(payload)));
		}
	}

	@Override
	public <T extends CustomPacketPayload> void registerClientboundPayload(CustomPacketPayload.Type<T> type, StreamCodec<RegistryFriendlyByteBuf, T> codec) {
		LegacyPayloads.register(type, codec);
		channel(type);
	}

	@Override
	public <T extends CustomPacketPayload> void registerClientboundHandler(CustomPacketPayload.Type<T> type, Consumer<T> handler) {
		channel(type).addListener((NetworkEvent.ServerCustomPayloadEvent event) -> {
			NetworkEvent.Context context = event.getSource().get();
			T payload = LegacyPayloads.decode(type, event.getPayload());
			context.enqueueWork(() -> handler.accept(payload));
			context.setPacketHandled(true);
		});
	}

	@Override
	public void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
		player.connection.send(new ClientboundCustomPayloadPacket(payload.type().id(), LegacyPayloads.encode(payload)));
	}

	@Override
	public void registerCommands(Consumer<com.mojang.brigadier.CommandDispatcher<net.minecraft.commands.CommandSourceStack>> registrar) {
		net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.RegisterCommandsEvent event) -> registrar.accept(event.getDispatcher()));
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

	public void registerItemColors(ItemColor color, ItemLike... items) {
		Supplier<ItemLike>[] array = new Supplier[items.length];
		for (var i = 0; i < items.length; i++) {
			var item = Objects.requireNonNull(items[i], "items[i] is null!");
			array[i] = () -> item;
		}
		registerItemColors(color, array);
	}

	public void registerBlockColors(BlockColor color, Block... blocks) {
		Supplier<Block>[] array = new Supplier[blocks.length];
		for (var i = 0; i < blocks.length; i++) {
			var block = Objects.requireNonNull(blocks[i], "blocks[i] is null!");
			array[i] = () -> block;
		}
		registerBlockColors(color, array);
	}

	private static ItemLike[] unpackItems(Supplier<? extends ItemLike>[] items) {
		ItemLike[] array = new ItemLike[items.length];
		for (int i = 0; i < items.length; i++) {
			array[i] = Objects.requireNonNull(items[i].get());
		}
		return array;
	}

	private static Block[] unpackBlocks(Supplier<? extends Block>[] blocks) {
		Block[] array = new Block[blocks.length];
		for (int i = 0; i < blocks.length; i++) {
			array[i] = Objects.requireNonNull(blocks[i].get());
		}
		return array;
	}

	@SafeVarargs
	@Override
	public final void registerItemColors(ItemColor itemColor, Supplier<? extends ItemLike>... items) {
		Objects.requireNonNull(itemColor, "color is null!");
		if (Minecraft.getInstance().getItemColors() == null) {
			addLateAction(bus -> bus.addListener((RegisterColorHandlersEvent.Item e) -> e.register(itemColor, unpackItems(items))));
		} else {
			Minecraft.getInstance().getItemColors().register(itemColor, unpackItems(items));
		}
	}

	@SafeVarargs
	@Override
	public final void registerBlockColors(BlockColor blockColor, Supplier<? extends Block>... blocks) {
		Objects.requireNonNull(blockColor, "color is null!");
		if (Minecraft.getInstance().getBlockColors() == null) {
			addLateAction(bus -> bus.addListener((RegisterColorHandlersEvent.Block e) -> e.register(blockColor, unpackBlocks(blocks))));
		} else {
			Minecraft.getInstance().getBlockColors().register(blockColor, unpackBlocks(blocks));
		}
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

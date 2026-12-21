package net.toopa.unusual_furniture.neoforge;

//? neoforge {
/*import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;

import net.toopa.unusual_furniture.CommonAbstraction;
import org.jetbrains.annotations.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.color.block.BlockColor;
import net.minecraft.client.color.item.ItemColor;
import net.minecraft.client.model.geom.ModelLayerLocation;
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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.IRegistryExtension;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public record NeoCommonAbstraction(List<Consumer<IEventBus>> lateActions) implements CommonAbstraction {
	public static @Nullable IEventBus EVENT_BUS = null;
	private static final Map<CustomPacketPayload.Type<?>, Consumer<?>> CLIENT_HANDLERS = new ConcurrentHashMap<>();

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
		return !FMLEnvironment.production;
	}

	@Override
	public <T extends ParticleOptions> void registerClientParticleType(ParticleType<T> type, CommonSpriteParticleRegistration<T> factory) {
		addLateAction(bus -> {
			bus.addListener(RegisterParticleProvidersEvent.class, e -> {
				e.registerSpriteSet(type, factory::create);
			});
		});
	}

	@Override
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
		addLateAction(bus -> {
			bus.addListener(EntityRenderersEvent.RegisterLayerDefinitions.class, e -> {
				e.registerLayerDefinition(modelLayer, provider::createModelData);
			});
		});
	}

	@Override
	public void registerHudRenderer(ResourceLocation id, Consumer<GuiGraphics> renderer) {
		addLateAction(bus -> {
			bus.addListener(RegisterGuiLayersEvent.class, e -> {
				e.registerAbove(VanillaGuiLayers.CROSSHAIR, id, (graphics, deltaTracker) -> renderer.accept(graphics));
			});
		});
	}

	@Override
	public <T extends CustomPacketPayload> void registerServerboundPayload(CustomPacketPayload.Type<T> type, StreamCodec<RegistryFriendlyByteBuf, T> codec, BiConsumer<T, ServerPlayer> handler) {
		addLateAction(bus -> {
			bus.addListener(RegisterPayloadHandlersEvent.class, e -> {
				e.registrar("1").playToServer(type, codec, (payload, context) -> handler.accept(payload, (ServerPlayer) context.player()));
			});
		});
	}

	@Override
	public void sendToServer(CustomPacketPayload payload) {
		PacketDistributor.sendToServer(payload);
	}

	@Override
	public <T extends CustomPacketPayload> void registerClientboundPayload(CustomPacketPayload.Type<T> type, StreamCodec<RegistryFriendlyByteBuf, T> codec) {
		// NeoForge wants the handler with the payload, on both sides: it looks up the one the client gave later
		addLateAction(bus -> {
			bus.addListener(RegisterPayloadHandlersEvent.class, e -> {
				e.registrar("1").playToClient(type, codec, (payload, context) -> {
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
	public <T extends CustomPacketPayload> void registerClientboundHandler(CustomPacketPayload.Type<T> type, Consumer<T> handler) {
		CLIENT_HANDLERS.put(type, handler);
	}

	@Override
	public void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
		PacketDistributor.sendToPlayer(player, payload);
	}

	@Override
	public void registerCommands(Consumer<com.mojang.brigadier.CommandDispatcher<net.minecraft.commands.CommandSourceStack>> registrar) {
		net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.RegisterCommandsEvent event) -> registrar.accept(event.getDispatcher()));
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
			addLateAction(bus -> {
				bus.addListener(RegisterColorHandlersEvent.Item.class, e -> {
					e.register(itemColor, unpackItems(items));
				});
			});
		} else {
			Minecraft.getInstance().getItemColors().register(itemColor, unpackItems(items));
		}
	}

	@SafeVarargs
	@Override
	public final void registerBlockColors(BlockColor blockColor, Supplier<? extends Block>... blocks) {
		Objects.requireNonNull(blockColor, "color is null!");
		if (Minecraft.getInstance().getBlockColors() == null) {
			addLateAction(bus -> {
				bus.addListener(RegisterColorHandlersEvent.Block.class, e -> {
					e.register(blockColor, unpackBlocks(blocks));
				});
			});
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

package net.to0pa.unusual_furniture.neoforge;

//? neoforge {
/*import java.util.function.Consumer;
import java.util.function.Supplier;

import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;

import net.to0pa.unusual_furniture.client.ClientAbstraction;

import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockColor;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class NeoClientAbstraction implements ClientAbstraction {

	@Override
	public <T extends ParticleOptions> void registerClientParticleType(ParticleType<T> type, CommonSpriteParticleRegistration<T> factory) {
		NeoCommonAbstraction.instance().addLateAction(bus -> bus.addListener(RegisterParticleProvidersEvent.class, event ->
				event.registerSpriteSet(type, factory::create)));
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
	public <T extends BlockEntity> void registerBlockEntityRenderer(Supplier<BlockEntityType<T>> type, BlockEntityRendererProvider<T> provider) {
		NeoCommonAbstraction.instance().addLateAction(bus -> bus.addListener(EntityRenderersEvent.RegisterRenderers.class, event ->
				event.registerBlockEntityRenderer(type.get(), provider)));
	}

	@Override
	public void registerLayerDefinition(ModelLayerLocation modelLayer, CommonTexturedModelDataProvider provider) {
		NeoCommonAbstraction.instance().addLateAction(bus -> bus.addListener(EntityRenderersEvent.RegisterLayerDefinitions.class, event ->
				event.registerLayerDefinition(modelLayer, provider::createModelData)));
	}

	@Override
	public void registerHudRenderer(ResourceLocation id, Consumer<GuiGraphics> renderer) {
		NeoCommonAbstraction.instance().addLateAction(bus -> bus.addListener(RegisterGuiLayersEvent.class, event ->
				event.registerAbove(VanillaGuiLayers.CROSSHAIR, id, (graphics, deltaTracker) -> renderer.accept(graphics))));
	}

	@Override
	public void registerClientReloadListener(ResourceLocation id, Runnable onReload) {
		NeoCommonAbstraction.instance().addLateAction(bus -> bus.addListener(RegisterClientReloadListenersEvent.class, event ->
				event.registerReloadListener((ResourceManagerReloadListener) manager -> onReload.run())));
	}

	@Override
	public void registerClientDisconnectListener(Runnable onDisconnect) {
		NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> onDisconnect.run());
	}

	@Override
	public void sendToServer(CustomPacketPayload payload) {
		PacketDistributor.sendToServer(payload);
	}

	@Override
	public <T extends CustomPacketPayload> void registerClientboundHandler(CustomPacketPayload.Type<T> type, Consumer<T> handler) {
		NeoCommonAbstraction.CLIENT_HANDLERS.put(type, handler);
	}

	@Override
	public void registerBlockColors(BlockColor blockColor, Block... blocks) {
		if (Minecraft.getInstance().getBlockColors() == null) {
			NeoCommonAbstraction.instance().addLateAction(bus -> bus.addListener(RegisterColorHandlersEvent.Block.class, event ->
					event.register(blockColor, blocks)));
		} else {
			Minecraft.getInstance().getBlockColors().register(blockColor, blocks);
		}
	}
}
*///?}

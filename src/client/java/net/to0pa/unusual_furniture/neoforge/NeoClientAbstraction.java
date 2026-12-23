package net.to0pa.unusual_furniture.neoforge;

//? neoforge {
/*import java.util.function.Consumer;
import java.util.function.Supplier;

import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;

import net.to0pa.unusual_furniture.client.ClientAbstraction;

import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockColor;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.geom.ModelLayerLocation;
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

//? if <26.1 {
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
//?} else {
/^import java.util.List;

import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.world.phys.Vec3;
^///?}

public class NeoClientAbstraction implements ClientAbstraction {

	@Override
	public <T extends ParticleOptions> void registerClientParticleType(ParticleType<T> type, CommonSpriteParticleRegistration<T> factory) {
		NeoCommonAbstraction.instance().addLateAction(bus -> bus.addListener(RegisterParticleProvidersEvent.class, event ->
				event.registerSpriteSet(type, factory::create)));
	}

	//? if <26.1 {
	@Override
	public void registerRenderType(RenderType renderType, Block... blocks) {
		for (Block block : blocks) {
			ItemBlockRenderTypes.setRenderLayer(block, renderType);
		}
	}
	//?} else {
	/^@Override
	public void registerLevelOverlayRenderer(Consumer<Vec3> renderer) {
		NeoForge.EVENT_BUS.addListener((RenderLevelStageEvent.AfterOpaqueFeatures event) -> renderer.accept(event.getLevelRenderState().cameraRenderState.pos));
	}
	^///?}

	@Override
	public <T extends Entity> void registerEntityRenderer(EntityType<? extends T> type, EntityRendererProvider<T> provider) {
		EntityRenderers.register(type, provider);
	}

	@Override
	//? if <26.1 {
	public <T extends BlockEntity> void registerBlockEntityRenderer(Supplier<BlockEntityType<T>> type, BlockEntityRendererProvider<T> provider) {
	//?} else {
	/^public <T extends BlockEntity, S extends BlockEntityRenderState> void registerBlockEntityRenderer(Supplier<BlockEntityType<T>> type, BlockEntityRendererProvider<T, S> provider) {
	^///?}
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
		//? if <26.1 {
		NeoCommonAbstraction.instance().addLateAction(bus -> bus.addListener(RegisterClientReloadListenersEvent.class, event ->
				event.registerReloadListener((ResourceManagerReloadListener) manager -> onReload.run())));
		//?} else {
		/^NeoCommonAbstraction.instance().addLateAction(bus -> bus.addListener(AddClientReloadListenersEvent.class, event ->
				event.addListener(id, (ResourceManagerReloadListener) manager -> onReload.run())));
		^///?}
	}

	@Override
	public void registerClientDisconnectListener(Runnable onDisconnect) {
		NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> onDisconnect.run());
	}

	@Override
	public void sendToServer(CustomPacketPayload payload) {
		//? if <26.1 {
		PacketDistributor.sendToServer(payload);
		//?} else {
		/^ClientPacketDistributor.sendToServer(payload);
		^///?}
	}

	@Override
	public <T extends CustomPacketPayload> void registerClientboundHandler(CustomPacketPayload.Type<T> type, Consumer<T> handler) {
		NeoCommonAbstraction.CLIENT_HANDLERS.put(type, handler);
	}

	@Override
	public void registerBlockColors(BlockColor blockColor, Block... blocks) {
		if (Minecraft.getInstance().getBlockColors() == null) {
			//? if <26.1 {
			NeoCommonAbstraction.instance().addLateAction(bus -> bus.addListener(RegisterColorHandlersEvent.Block.class, event ->
					event.register(blockColor, blocks)));
			//?} else {
			/^NeoCommonAbstraction.instance().addLateAction(bus -> bus.addListener(RegisterColorHandlersEvent.BlockTintSources.class, event ->
					event.register(List.of(blockColor), blocks)));
			^///?}
		} else {
			//? if <26.1 {
			Minecraft.getInstance().getBlockColors().register(blockColor, blocks);
			//?} else {
			/^Minecraft.getInstance().getBlockColors().register(List.of(blockColor), blocks);
			^///?}
		}
	}
}
*///?}

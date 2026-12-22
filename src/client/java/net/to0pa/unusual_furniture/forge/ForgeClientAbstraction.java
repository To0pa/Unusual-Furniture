package net.to0pa.unusual_furniture.forge;

//? forge {
/*import java.util.function.Consumer;
import java.util.function.Supplier;

import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.network.NetworkEvent;

import net.to0pa.unusual_furniture.client.ClientAbstraction;
import net.to0pa.unusual_furniture.common.backport.LegacyPayloads;

import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockColor;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.game.ServerboundCustomPayloadPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class ForgeClientAbstraction implements ClientAbstraction {

	@Override
	public <T extends ParticleOptions> void registerClientParticleType(ParticleType<T> type, CommonSpriteParticleRegistration<T> factory) {
		ForgeCommonAbstraction.instance().addLateAction(bus -> bus.addListener((RegisterParticleProvidersEvent event) -> event.registerSpriteSet(type, factory::create)));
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
	public <T extends BlockEntity> void registerBlockEntityRenderer(Supplier<BlockEntityType<T>> type, BlockEntityRendererProvider<T> provider) {
		ForgeCommonAbstraction.instance().addLateAction(bus -> bus.addListener((EntityRenderersEvent.RegisterRenderers event) ->
				event.registerBlockEntityRenderer(type.get(), provider)));
	}

	@Override
	public void registerLayerDefinition(ModelLayerLocation modelLayer, CommonTexturedModelDataProvider provider) {
		ForgeCommonAbstraction.instance().addLateAction(bus -> bus.addListener((EntityRenderersEvent.RegisterLayerDefinitions event) ->
				event.registerLayerDefinition(modelLayer, provider::createModelData)));
	}

	@Override
	public void registerHudRenderer(ResourceLocation id, Consumer<GuiGraphics> renderer) {
		ForgeCommonAbstraction.instance().addLateAction(bus -> bus.addListener((RegisterGuiOverlaysEvent event) ->
				event.registerAbove(VanillaGuiOverlay.CROSSHAIR.id(), id.getPath(), (gui, graphics, partialTick, width, height) -> renderer.accept(graphics))));
	}

	@Override
	public void registerClientReloadListener(ResourceLocation id, Runnable onReload) {
		ForgeCommonAbstraction.instance().addLateAction(bus -> bus.addListener((RegisterClientReloadListenersEvent event) ->
				event.registerReloadListener((ResourceManagerReloadListener) manager -> onReload.run())));
	}

	@Override
	public void registerClientDisconnectListener(Runnable onDisconnect) {
		MinecraftForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> onDisconnect.run());
	}

	@Override
	public void sendToServer(CustomPacketPayload payload) {
		ClientPacketListener connection = Minecraft.getInstance().getConnection();
		if (connection != null) {
			connection.send(new ServerboundCustomPayloadPacket(payload.type().id(), LegacyPayloads.encode(payload)));
		}
	}

	@Override
	public <T extends CustomPacketPayload> void registerClientboundHandler(CustomPacketPayload.Type<T> type, Consumer<T> handler) {
		ForgeCommonAbstraction.channel(type).addListener((NetworkEvent.ServerCustomPayloadEvent event) -> {
			NetworkEvent.Context context = event.getSource().get();
			var payloadBuf = event.getPayload();
			if (payloadBuf != null) {
				T payload = LegacyPayloads.decode(type, payloadBuf);
				context.enqueueWork(() -> handler.accept(payload));
			}
			context.setPacketHandled(true);
		});
	}

	@Override
	public void registerBlockColors(BlockColor blockColor, Block... blocks) {
		if (Minecraft.getInstance().getBlockColors() == null) {
			ForgeCommonAbstraction.instance().addLateAction(bus -> bus.addListener((RegisterColorHandlersEvent.Block event) -> event.register(blockColor, blocks)));
		} else {
			Minecraft.getInstance().getBlockColors().register(blockColor, blocks);
		}
	}
}
*///?}

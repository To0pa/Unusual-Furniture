package net.to0pa.unusual_furniture.fabric;

//? fabric {
import java.util.function.Consumer;
import java.util.function.Supplier;

import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;

import net.to0pa.unusual_furniture.client.ClientAbstraction;
import org.jspecify.annotations.NullMarked;

import net.minecraft.client.color.block.BlockColor;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

//? <26.1 {
import net.minecraft.client.renderer.RenderType;
//?} else {
//import net.minecraft.client.renderer.rendertype.RenderType;
//?}
//? if >=1.20.5 {
//?} else {
/*import net.to0pa.unusual_furniture.common.backport.LegacyPayloads;
*///?}

@NullMarked
public class FabricClientAbstraction implements ClientAbstraction {

	@Override
	public <T extends ParticleOptions> void registerClientParticleType(ParticleType<T> type, CommonSpriteParticleRegistration<T> factory) {
		ParticleFactoryRegistry.getInstance().register(type, factory::create);
	}

	@Override
	public void registerRenderType(RenderType renderType, Block... blocks) {
		BlockRenderLayerMap.INSTANCE.putBlocks(renderType, blocks);
	}

	@Override
	public <T extends Entity> void registerEntityRenderer(EntityType<? extends T> type, EntityRendererProvider<T> provider) {
		EntityRendererRegistry.register(type, provider);
	}

	@Override
	public <T extends BlockEntity> void registerBlockEntityRenderer(Supplier<BlockEntityType<T>> type, BlockEntityRendererProvider<T> provider) {
		BlockEntityRenderers.register(type.get(), provider);
	}

	@Override
	public void registerLayerDefinition(ModelLayerLocation modelLayer, CommonTexturedModelDataProvider provider) {
		EntityModelLayerRegistry.registerModelLayer(modelLayer, provider::createModelData);
	}

	@Override
	public void registerHudRenderer(ResourceLocation id, Consumer<GuiGraphics> renderer) {
		HudRenderCallback.EVENT.register((graphics, delta) -> renderer.accept(graphics));
	}

	@Override
	public void registerClientReloadListener(ResourceLocation id, Runnable onReload) {
		ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(new SimpleSynchronousResourceReloadListener() {
			@Override
			public ResourceLocation getFabricId() {
				return id;
			}

			@Override
			public void onResourceManagerReload(ResourceManager resourceManager) {
				onReload.run();
			}
		});
	}

	@Override
	public void registerClientDisconnectListener(Runnable onDisconnect) {
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(onDisconnect));
	}

	//? if >=1.20.5 {
	@Override
	public void sendToServer(CustomPacketPayload payload) {
		ClientPlayNetworking.send(payload);
	}

	@Override
	public <T extends CustomPacketPayload> void registerClientboundHandler(CustomPacketPayload.Type<T> type, Consumer<T> handler) {
		ClientPlayNetworking.registerGlobalReceiver(type, (payload, context) -> handler.accept(payload));
	}
	//?} else {
	/*@Override
	public void sendToServer(CustomPacketPayload payload) {
		ClientPlayNetworking.send(payload.type().id(), LegacyPayloads.encode(payload));
	}

	@Override
	public <T extends CustomPacketPayload> void registerClientboundHandler(CustomPacketPayload.Type<T> type, Consumer<T> handler) {
		ClientPlayNetworking.registerGlobalReceiver(type.id(), (client, listener, buf, sender) -> {
			T payload = LegacyPayloads.decode(type, buf);
			client.execute(() -> handler.accept(payload));
		});
	}
	*///?}

	@Override
	public void registerBlockColors(BlockColor color, Block... blocks) {
		ColorProviderRegistry.BLOCK.register(color, blocks);
	}
}
//?}

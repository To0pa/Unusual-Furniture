package net.to0pa.unusual_furniture.fabric;

//? fabric {
import java.util.function.Consumer;
import java.util.function.Supplier;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

//? if <26.1 {
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.server.packs.resources.ResourceManager;
//?} else {
/*import java.util.List;

import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.phys.Vec3;
*///?}
//? if <1.20.5 {
/*import net.to0pa.unusual_furniture.common.backport.LegacyPayloads;
*///?}

@NullMarked
public class FabricClientAbstraction implements ClientAbstraction {

	@Override
	public <T extends ParticleOptions> void registerClientParticleType(ParticleType<T> type, CommonSpriteParticleRegistration<T> factory) {
		ParticleFactoryRegistry.getInstance().register(type, factory::create);
	}

	//? if <26.1 {
	@Override
	public void registerRenderType(RenderType renderType, Block... blocks) {
		BlockRenderLayerMap.INSTANCE.putBlocks(renderType, blocks);
	}
	//?} else {
	/*@Override
	public void registerLevelOverlayRenderer(Consumer<Vec3> renderer) {
		LevelRenderEvents.AFTER_SOLID_FEATURES.register(context -> renderer.accept(context.levelState().cameraRenderState.pos));
	}
	*///?}

	@Override
	public <T extends Entity> void registerEntityRenderer(EntityType<? extends T> type, EntityRendererProvider<T> provider) {
		EntityRendererRegistry.register(type, provider);
	}

	@Override
	//? if <26.1 {
	public <T extends BlockEntity> void registerBlockEntityRenderer(Supplier<BlockEntityType<T>> type, BlockEntityRendererProvider<T> provider) {
	//?} else {
	/*public <T extends BlockEntity, S extends BlockEntityRenderState> void registerBlockEntityRenderer(Supplier<BlockEntityType<T>> type, BlockEntityRendererProvider<T, S> provider) {
	*///?}
		BlockEntityRenderers.register(type.get(), provider);
	}

	@Override
	public void registerLayerDefinition(ModelLayerLocation modelLayer, CommonTexturedModelDataProvider provider) {
		EntityModelLayerRegistry.registerModelLayer(modelLayer, provider::createModelData);
	}

	@Override
	public void registerHudRenderer(ResourceLocation id, Consumer<GuiGraphics> renderer) {
		//? if <26.1 {
		HudRenderCallback.EVENT.register((graphics, delta) -> renderer.accept(graphics));
		//?} else {
		/*HudElementRegistry.attachElementAfter(VanillaHudElements.CROSSHAIR, id, (graphics, delta) -> renderer.accept(graphics));
		*///?}
	}

	@Override
	public void registerClientReloadListener(ResourceLocation id, Runnable onReload) {
		//? if <26.1 {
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
		//?} else {
		/*ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(id, (ResourceManagerReloadListener) manager -> onReload.run());
		*///?}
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
		//? if <26.1 {
		ColorProviderRegistry.BLOCK.register(color, blocks);
		//?} else {
		/*BlockColorRegistry.register(List.of(color), blocks);
		*///?}
	}
}
//?}

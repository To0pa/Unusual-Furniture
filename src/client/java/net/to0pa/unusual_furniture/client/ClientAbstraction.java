package net.to0pa.unusual_furniture.client;

import java.util.function.Consumer;
import java.util.function.Supplier;

import net.to0pa.unusual_furniture.CommonAbstraction;

import net.minecraft.client.color.block.BlockColor;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

//? if <26.1 {
import net.minecraft.client.renderer.RenderType;
//?} else {
/*import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.world.phys.Vec3;
*///?}
//? fabric {
import net.to0pa.unusual_furniture.fabric.FabricClientAbstraction;
//?}
//? neoforge {
/*import net.to0pa.unusual_furniture.neoforge.NeoClientAbstraction;
 *///?}
//? forge {
/*import net.to0pa.unusual_furniture.forge.ForgeClientAbstraction;
 *///?}

/** The client half of {@link CommonAbstraction}. */
public interface ClientAbstraction {

	//? fabric {
	ClientAbstraction INSTANCE = new FabricClientAbstraction();
	//?}
	//? neoforge {
	//ClientAbstraction INSTANCE = new NeoClientAbstraction();
	//?}
	//? forge {
	//ClientAbstraction INSTANCE = new ForgeClientAbstraction();
	//?}

	<T extends ParticleOptions> void registerClientParticleType(ParticleType<T> type, CommonSpriteParticleRegistration<T> factory);

	//? if <26.1 {
	/** Since 26.1 the layer comes from the transparency of the block's textures. */
	void registerRenderType(RenderType renderType, Block... blocks);
	//?} else {
	/*// Runs the renderer with the camera position after the level's opaque features, with the camera rotation in the model view matrix
	void registerLevelOverlayRenderer(Consumer<Vec3> renderer);
	*///?}

	<T extends Entity> void registerEntityRenderer(EntityType<? extends T> type, EntityRendererProvider<T> provider);

	//? if <26.1 {
	<T extends BlockEntity> void registerBlockEntityRenderer(Supplier<BlockEntityType<T>> type, BlockEntityRendererProvider<T> provider);
	//?} else {
	/*<T extends BlockEntity, S extends BlockEntityRenderState> void registerBlockEntityRenderer(Supplier<BlockEntityType<T>> type, BlockEntityRendererProvider<T, S> provider);
	*///?}

	void registerLayerDefinition(ModelLayerLocation modelLayer, CommonTexturedModelDataProvider provider);

	void registerHudRenderer(ResourceLocation id, Consumer<GuiGraphics> renderer);

	void registerClientReloadListener(ResourceLocation id, Runnable onReload);

	void registerClientDisconnectListener(Runnable onDisconnect);

	void sendToServer(CustomPacketPayload payload);

	/** The handler runs on the client thread. */
	<T extends CustomPacketPayload> void registerClientboundHandler(CustomPacketPayload.Type<T> type, Consumer<T> handler);

	void registerBlockColors(BlockColor color, Block... blocks);

	@FunctionalInterface
	interface CommonSpriteParticleRegistration<T extends ParticleOptions> {
		ParticleProvider<T> create(SpriteSet sprites);
	}

	@FunctionalInterface
	interface CommonTexturedModelDataProvider {
		LayerDefinition createModelData();
	}
}

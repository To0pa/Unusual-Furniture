package net.toopa.unusual_furniture.forge;

//? forge {
/*import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Supplier;

import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.network.NetworkEvent;

import net.toopa.unusual_furniture.client.ClientAbstraction;
import net.toopa.unusual_furniture.common.backport.LegacyPayloads;

import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockColor;
import net.minecraft.client.color.item.ItemColor;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.game.ServerboundCustomPayloadPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

public class ForgeClientAbstraction implements ClientAbstraction {

	@Override
	public <T extends ParticleOptions> void registerClientParticleType(ParticleType<T> type, CommonSpriteParticleRegistration<T> factory) {
		ForgeCommonAbstraction.instance().addLateAction(bus -> bus.addListener((RegisterParticleProvidersEvent e) -> e.registerSpriteSet(type, factory::create)));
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
		ForgeCommonAbstraction.instance().addLateAction(bus -> bus.addListener((EntityRenderersEvent.RegisterLayerDefinitions e) ->
				e.registerLayerDefinition(modelLayer, provider::createModelData)));
	}

	@Override
	public void registerHudRenderer(ResourceLocation id, Consumer<GuiGraphics> renderer) {
		ForgeCommonAbstraction.instance().addLateAction(bus -> bus.addListener((RegisterGuiOverlaysEvent e) ->
				e.registerAbove(VanillaGuiOverlay.CROSSHAIR.id(), id.getPath(), (gui, graphics, partialTick, width, height) -> renderer.accept(graphics))));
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
			T payload = LegacyPayloads.decode(type, event.getPayload());
			context.enqueueWork(() -> handler.accept(payload));
			context.setPacketHandled(true);
		});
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
			ForgeCommonAbstraction.instance().addLateAction(bus -> bus.addListener((RegisterColorHandlersEvent.Item e) -> e.register(itemColor, unpackItems(items))));
		} else {
			Minecraft.getInstance().getItemColors().register(itemColor, unpackItems(items));
		}
	}

	@SafeVarargs
	@Override
	public final void registerBlockColors(BlockColor blockColor, Supplier<? extends Block>... blocks) {
		Objects.requireNonNull(blockColor, "color is null!");
		if (Minecraft.getInstance().getBlockColors() == null) {
			ForgeCommonAbstraction.instance().addLateAction(bus -> bus.addListener((RegisterColorHandlersEvent.Block e) -> e.register(blockColor, unpackBlocks(blocks))));
		} else {
			Minecraft.getInstance().getBlockColors().register(blockColor, unpackBlocks(blocks));
		}
	}
}
*///?}

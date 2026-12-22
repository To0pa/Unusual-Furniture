package net.toopa.unusual_furniture.neoforge;

//? neoforge {
/*import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Supplier;

import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.network.PacketDistributor;

import net.toopa.unusual_furniture.client.ClientAbstraction;

import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockColor;
import net.minecraft.client.color.item.ItemColor;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

public class NeoClientAbstraction implements ClientAbstraction {

	@Override
	public <T extends ParticleOptions> void registerClientParticleType(ParticleType<T> type, CommonSpriteParticleRegistration<T> factory) {
		NeoCommonAbstraction.instance().addLateAction(bus -> {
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
		NeoCommonAbstraction.instance().addLateAction(bus -> {
			bus.addListener(EntityRenderersEvent.RegisterLayerDefinitions.class, e -> {
				e.registerLayerDefinition(modelLayer, provider::createModelData);
			});
		});
	}

	@Override
	public void registerHudRenderer(ResourceLocation id, Consumer<GuiGraphics> renderer) {
		NeoCommonAbstraction.instance().addLateAction(bus -> {
			bus.addListener(RegisterGuiLayersEvent.class, e -> {
				e.registerAbove(VanillaGuiLayers.CROSSHAIR, id, (graphics, deltaTracker) -> renderer.accept(graphics));
			});
		});
	}

	@Override
	public void sendToServer(CustomPacketPayload payload) {
		PacketDistributor.sendToServer(payload);
	}

	@Override
	public <T extends CustomPacketPayload> void registerClientboundHandler(CustomPacketPayload.Type<T> type, Consumer<T> handler) {
		NeoCommonAbstraction.CLIENT_HANDLERS.put(type, handler);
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
			NeoCommonAbstraction.instance().addLateAction(bus -> {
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
			NeoCommonAbstraction.instance().addLateAction(bus -> {
				bus.addListener(RegisterColorHandlersEvent.Block.class, e -> {
					e.register(blockColor, unpackBlocks(blocks));
				});
			});
		} else {
			Minecraft.getInstance().getBlockColors().register(blockColor, unpackBlocks(blocks));
		}
	}
}
*///?}

package net.toopa.unusual_furniture.common.network;

import net.toopa.unusual_furniture.common.UnusualFurniture;
import net.toopa.unusual_furniture.common.item.TwoStepPlacementBlockItem;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/** Scroll while placing. {@code direction} > 0 is up. */
public record PlacingScrollPayload(int direction) implements CustomPacketPayload {

	public static final Type<PlacingScrollPayload> TYPE = new Type<>(UnusualFurniture.id("placing_scroll"));
	public static final StreamCodec<RegistryFriendlyByteBuf, PlacingScrollPayload> STREAM_CODEC =
			ByteBufCodecs.VAR_INT.map(PlacingScrollPayload::new, PlacingScrollPayload::direction).cast();

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handle(PlacingScrollPayload payload, ServerPlayer player) {
		for (ItemStack stack : new ItemStack[]{player.getMainHandItem(), player.getOffhandItem()}) {
			if (stack.getItem() instanceof TwoStepPlacementBlockItem item && TwoStepPlacementBlockItem.isPlacing(stack)) {
				item.onScroll(player, stack, payload.direction());
				return;
			}
		}
	}
}

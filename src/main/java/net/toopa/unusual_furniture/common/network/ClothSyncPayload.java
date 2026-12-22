package net.toopa.unusual_furniture.common.network;

import net.toopa.unusual_furniture.UnusualFurniture;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Cloths for the client. With {@code reset}, {@code added} is every cloth of the player's level.
 * Positions are {@link BlockPos#asLong()}, {@code colors} the dye colour id of each added cloth.
 */
public record ClothSyncPayload(boolean reset, long[] added, byte[] colors, long[] removed) implements CustomPacketPayload {

	public static final Type<ClothSyncPayload> TYPE = new Type<>(UnusualFurniture.id("cloth_sync"));
	public static final StreamCodec<RegistryFriendlyByteBuf, ClothSyncPayload> STREAM_CODEC = StreamCodec.of(
			(buf, payload) -> {
				buf.writeBoolean(payload.reset());
				buf.writeLongArray(payload.added());
				buf.writeByteArray(payload.colors());
				buf.writeLongArray(payload.removed());
			},
			buf -> new ClothSyncPayload(buf.readBoolean(), buf.readLongArray(), buf.readByteArray(), buf.readLongArray())
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}

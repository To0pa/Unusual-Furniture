package net.toopa.unusual_furniture.common.network;

import net.toopa.unusual_furniture.common.UnusualFurniture;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Tablecloths for the client. With {@code reset}, {@code added} is every tablecloth of the player's level.
 * Positions are {@link net.minecraft.core.BlockPos#asLong()}, {@code colors} the dye colour id of each added cloth.
 */
public record TableclothSyncPayload(boolean reset, long[] added, byte[] colors, long[] removed) implements CustomPacketPayload {

	public static final Type<TableclothSyncPayload> TYPE = new Type<>(UnusualFurniture.id("tablecloth_sync"));
	public static final StreamCodec<RegistryFriendlyByteBuf, TableclothSyncPayload> STREAM_CODEC = StreamCodec.of(
			(buf, payload) -> {
				buf.writeBoolean(payload.reset());
				buf.writeLongArray(payload.added());
				buf.writeByteArray(payload.colors());
				buf.writeLongArray(payload.removed());
			},
			buf -> new TableclothSyncPayload(buf.readBoolean(), buf.readLongArray(), buf.readByteArray(), buf.readLongArray())
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}

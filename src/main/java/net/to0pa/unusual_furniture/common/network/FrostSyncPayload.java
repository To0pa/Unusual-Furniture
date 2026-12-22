package net.to0pa.unusual_furniture.common.network;

import net.to0pa.unusual_furniture.UnusualFurniture;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Frosted blocks for the client. With {@code reset}, {@code added} is every frosted block of the player's level.
 * Positions are {@link BlockPos#asLong()}.
 */
public record FrostSyncPayload(boolean reset, long[] added, long[] removed) implements CustomPacketPayload {

	public static final Type<FrostSyncPayload> TYPE = new Type<>(UnusualFurniture.id("frost_sync"));
	public static final StreamCodec<RegistryFriendlyByteBuf, FrostSyncPayload> STREAM_CODEC = StreamCodec.of(
			(buf, payload) -> {
				buf.writeBoolean(payload.reset());
				buf.writeLongArray(payload.added());
				buf.writeLongArray(payload.removed());
			},
			buf -> new FrostSyncPayload(buf.readBoolean(), buf.readLongArray(), buf.readLongArray())
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}

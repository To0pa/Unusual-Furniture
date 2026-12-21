package net.toopa.unusual_furniture.common.backport;

//? if <1.20.5 {
/*import net.minecraft.network.FriendlyByteBuf;

// Backport of the 1.20.5 codecs the payloads use.
public final class ByteBufCodecs {

	public static final StreamCodec<FriendlyByteBuf, Integer> VAR_INT = StreamCodec.of(FriendlyByteBuf::writeVarInt, FriendlyByteBuf::readVarInt);

	private ByteBufCodecs() {
	}
}
*///?}

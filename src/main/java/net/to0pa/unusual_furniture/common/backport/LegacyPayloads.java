package net.to0pa.unusual_furniture.common.backport;

//? if <1.20.5 {
/*import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import io.netty.buffer.Unpooled;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

// Before 1.20.5 loaders send raw buffers on a channel id. This keeps the codec of each payload type
// so the loader abstractions can write and read payloads like on newer versions.
public final class LegacyPayloads {

	private static final Map<ResourceLocation, StreamCodec<RegistryFriendlyByteBuf, ?>> CODECS = new ConcurrentHashMap<>();

	private LegacyPayloads() {
	}

	public static <T extends CustomPacketPayload> void register(CustomPacketPayload.Type<T> type, StreamCodec<RegistryFriendlyByteBuf, T> codec) {
		CODECS.put(type.id(), codec);
	}

	@SuppressWarnings("unchecked")
	public static FriendlyByteBuf encode(CustomPacketPayload payload) {
		ResourceLocation id = payload.type().id();
		StreamCodec<RegistryFriendlyByteBuf, CustomPacketPayload> codec = (StreamCodec<RegistryFriendlyByteBuf, CustomPacketPayload>) CODECS.get(id);
		if (codec == null) {
			throw new IllegalStateException("Unregistered payload " + id);
		}
		RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer());
		codec.encode(buf, payload);
		return buf;
	}

	@SuppressWarnings("unchecked")
	public static <T extends CustomPacketPayload> T decode(CustomPacketPayload.Type<T> type, FriendlyByteBuf buf) {
		StreamCodec<RegistryFriendlyByteBuf, T> codec = (StreamCodec<RegistryFriendlyByteBuf, T>) CODECS.get(type.id());
		if (codec == null) {
			throw new IllegalStateException("Unregistered payload " + type.id());
		}
		return codec.decode(new RegistryFriendlyByteBuf(buf));
	}
}
*///?}

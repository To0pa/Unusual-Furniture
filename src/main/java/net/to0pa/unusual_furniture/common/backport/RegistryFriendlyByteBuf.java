package net.to0pa.unusual_furniture.common.backport;

//? if <1.20.5 {
/*import io.netty.buffer.ByteBuf;

import net.minecraft.network.FriendlyByteBuf;

// Backport of the 1.20.5 buffer payloads are written to. Before 1.20.5 items are written without registries.
public class RegistryFriendlyByteBuf extends FriendlyByteBuf {

	public RegistryFriendlyByteBuf(ByteBuf source) {
		super(source);
	}
}
*///?}

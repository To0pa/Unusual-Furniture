package net.toopa.unusual_furniture.common.backport;

//? if <1.20.5 {
/*import net.minecraft.resources.ResourceLocation;

// Backport of the 1.20.5 payload API. The shared code imports the vanilla name, which
// stonecutter.gradle.kts rewrites to this class before 1.20.5.
public interface CustomPacketPayload {

	Type<? extends CustomPacketPayload> type();

	record Type<T extends CustomPacketPayload>(ResourceLocation id) {
	}
}
*///?}

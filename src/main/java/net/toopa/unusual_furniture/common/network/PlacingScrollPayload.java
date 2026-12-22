package net.toopa.unusual_furniture.common.network;

import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;

import net.toopa.unusual_furniture.UnusualFurniture;
import net.toopa.unusual_furniture.common.item.TwoStepPlacementBlockItem;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Scroll while placing. {@code direction} > 0 is up. */
public record PlacingScrollPayload(int direction) implements CustomPacketPayload {

	public static final Type<PlacingScrollPayload> TYPE = new Type<>(UnusualFurniture.id("placing_scroll"));
	public static final StreamCodec<RegistryFriendlyByteBuf, PlacingScrollPayload> STREAM_CODEC =
			ByteBufCodecs.VAR_INT.map(PlacingScrollPayload::new, PlacingScrollPayload::direction).cast();
	private static final Map<ServerPlayer, Long> LAST_SCROLL_TICK = new WeakHashMap<>();

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handle(PlacingScrollPayload payload, ServerPlayer player) {
		if (!player.isAlive() || player.isSpectator() || !player.mayBuild() || payload.direction() == 0) {
			return;
		}
		Level level = player.level();
		long gameTime = level.getGameTime();
		Long lastTick = LAST_SCROLL_TICK.get(player);
		if (lastTick != null && lastTick == gameTime) {
			return;
		}
		if (tryScroll(player, level, player.getMainHandItem(), payload.direction())
				|| tryScroll(player, level, player.getOffhandItem(), payload.direction())) {
			LAST_SCROLL_TICK.put(player, gameTime);
		}
	}

	private static boolean tryScroll(ServerPlayer player, Level level, ItemStack stack, int direction) {
		if (!(stack.getItem() instanceof TwoStepPlacementBlockItem item) || !item.usesScroll()) {
			return false;
		}
		Optional<BlockPos> pending = TwoStepPlacementBlockItem.getPendingPos(stack);
		if (pending.isEmpty() || !TwoStepPlacementBlockItem.isPendingInLevel(stack, level)) {
			return false;
		}
		BlockPos origin = pending.get();
		double maxDist = item.getMaxPlacingDistance();
		if (!level.isLoaded(origin)
				|| !level.mayInteract(player, origin)
				|| player.distanceToSqr(origin.getCenter()) > maxDist * maxDist) {
			return false;
		}
		item.onScroll(player, stack, Integer.signum(direction));
		return true;
	}
}

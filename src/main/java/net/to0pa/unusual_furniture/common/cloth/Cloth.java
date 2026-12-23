package net.to0pa.unusual_furniture.common.cloth;

import java.util.Arrays;
import java.util.Optional;

import it.unimi.dsi.fastutil.longs.Long2ByteMap;
import it.unimi.dsi.fastutil.longs.Long2ByteMaps;
import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;
import net.to0pa.unusual_furniture.CommonAbstraction;
import net.to0pa.unusual_furniture.common.block.WallTropicalPlantBlock;
import net.to0pa.unusual_furniture.common.frost.Frost;
import net.to0pa.unusual_furniture.common.item.ClothItem;
import net.to0pa.unusual_furniture.common.network.ClothSyncPayload;
import net.to0pa.unusual_furniture.common.reg.UFObjects;
import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BambooSaplingBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.WebBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Cloths laid on the top of blocks, kept like frost: not a block, but positions saved per dimension
 * ({@link ClothData}) with the cloth's colour, sent to the players and drawn over the block's top. A cloth
 * drops when its block is broken or replaced.
 */
public final class Cloth {

	private static final long[] NO_POSITIONS = new long[0];
	private static final byte[] NO_COLORS = new byte[0];
	/** Caps custom payload sizes well below vanilla's 1 MiB limit. */
	private static final int MAX_SYNC_ENTRIES = 16384;

	/** What the client knows, for the level it is in: position to colour id. */
	private static final Long2ByteOpenHashMap CLIENT_CLOTHS = new Long2ByteOpenHashMap();
	private static @Nullable Level clientLevel;

	static {
		CLIENT_CLOTHS.defaultReturnValue(ClothData.NONE);
	}

	private Cloth() {
	}

	/** Any block frost can go on takes a cloth too, but plants drawn as a cross (flowers, grass...). */
	public static boolean canCover(BlockState state) {
		Block block = state.getBlock();
		return Frost.canFrost(state)
				&& !(block instanceof BushBlock)
				&& !(block instanceof SugarCaneBlock)
				&& !(block instanceof WebBlock)
				&& !(block instanceof BambooSaplingBlock)
				&& !(block instanceof WallTropicalPlantBlock);
	}

	public static boolean isCovered(Level level, BlockPos pos) {
		if (level instanceof ServerLevel serverLevel) {
			return ClothData.getIfPresent(serverLevel).map(data -> data.get(pos) != ClothData.NONE).orElse(false);
		}
		return level == clientLevel && CLIENT_CLOTHS.containsKey(pos.asLong());
	}

	public static boolean place(ServerLevel level, BlockPos pos, DyeColor color) {
		if (!ClothData.get(level).add(pos, color)) {
			return false;
		}
		broadcast(level, new ClothSyncPayload(false, new long[]{pos.asLong()}, new byte[]{(byte) color.getId()}, NO_POSITIONS));
		return true;
	}

	/** Takes the cloth off and returns it as an item, or an empty stack if there was none. */
	public static ItemStack remove(ServerLevel level, BlockPos pos) {
		Optional<ClothData> optionalData = ClothData.getIfPresent(level);
		if (optionalData.isEmpty()) {
			return ItemStack.EMPTY;
		}
		ClothData data = optionalData.get();
		if (data.isEmpty()) {
			return ItemStack.EMPTY;
		}
		byte color = data.remove(pos);
		if (color == ClothData.NONE) {
			return ItemStack.EMPTY;
		}
		broadcast(level, new ClothSyncPayload(false, NO_POSITIONS, NO_COLORS, new long[]{pos.asLong()}));
		ClothItem item = UFObjects.CLOTHS.get(DyeColor.byId(color));
		return item == null ? ItemStack.EMPTY : new ItemStack(item);
	}

	/** The block here was broken or replaced: its cloth falls as an item. */
	public static void removeAndDrop(ServerLevel level, BlockPos pos) {
		ItemStack stack = remove(level, pos);
		if (!stack.isEmpty()) {
			Block.popResource(level, pos, stack);
		}
	}

	/** Whether this click could take a cloth off: an empty main hand on a covered block with build permission. */
	private static boolean canTakeOff(Player player, Level level, InteractionHand hand, BlockPos pos) {
		return hand == InteractionHand.MAIN_HAND
				&& player.getMainHandItem().isEmpty()
				&& !player.isSpectator()
				&& player.mayBuild()
				&& level.mayInteract(player, pos)
				&& isCovered(level, pos);
	}

	/**
	 * Takes the cloth back from a block right-clicked with an empty hand. Runs on both sides. The caller checks that
	 * the player is sneaking.
	 */
	public static boolean tryTakeOff(Player player, Level level, InteractionHand hand, BlockHitResult hitResult) {
		BlockPos pos = hitResult.getBlockPos();
		if (!canTakeOff(player, level, hand, pos)) {
			return false;
		}
		if (level instanceof ServerLevel serverLevel) {
			ItemStack stack = remove(serverLevel, pos);
			if (stack.isEmpty()) {
				return false;
			}
			if (!player.getAbilities().instabuild && !player.getInventory().add(stack)) {
				player.drop(stack, false);
			}
			level.playSound(null, pos, SoundEvents.WOOL_BREAK, SoundSource.BLOCKS, 1.0F, 1.2F);
			level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
		}
		return true;
	}

	/** Sends every cloth of the level in bounded batches, replacing what the player knew. */
	public static void syncTo(ServerPlayer player, ServerLevel level) {
		Optional<ClothData> optionalData = ClothData.getIfPresent(level);
		if (optionalData.isEmpty() || optionalData.get().isEmpty()) {
			CommonAbstraction.INSTANCE.sendToPlayer(player, new ClothSyncPayload(true, NO_POSITIONS, NO_COLORS, NO_POSITIONS));
			return;
		}
		Long2ByteMap all = optionalData.get().all();
		long[] positions = new long[all.size()];
		byte[] colors = new byte[all.size()];
		int i = 0;
		for (Long2ByteMap.Entry entry : all.long2ByteEntrySet()) {
			positions[i] = entry.getLongKey();
			colors[i] = entry.getByteValue();
			i++;
		}
		for (int offset = 0; offset < positions.length; offset += MAX_SYNC_ENTRIES) {
			int end = Math.min(offset + MAX_SYNC_ENTRIES, positions.length);
			long[] posSlice = Arrays.copyOfRange(positions, offset, end);
			byte[] colorSlice = Arrays.copyOfRange(colors, offset, end);
			CommonAbstraction.INSTANCE.sendToPlayer(player, new ClothSyncPayload(offset == 0, posSlice, colorSlice, NO_POSITIONS));
		}
	}

	private static void broadcast(ServerLevel level, ClothSyncPayload payload) {
		for (ServerPlayer player : level.players()) {
			CommonAbstraction.INSTANCE.sendToPlayer(player, payload);
		}
	}

	/* ---------- Client side ---------- */

	/** Runs on the client thread, for the level the player is in. */
	public static void applySync(Level level, ClothSyncPayload payload) {
		if (payload.reset() || level != clientLevel) {
			CLIENT_CLOTHS.clear();
			clientLevel = level;
		}
		for (long pos : payload.removed()) {
			CLIENT_CLOTHS.remove(pos);
		}
		long[] added = payload.added();
		byte[] colors = payload.colors();
		int colorCount = DyeColor.values().length;
		for (int i = 0; i < added.length && i < colors.length; i++) {
			byte color = colors[i];
			if (color >= 0 && color < colorCount) {
				CLIENT_CLOTHS.put(added[i], color);
			}
		}
	}

	/** Clears client-side state on disconnect so unloaded levels are not retained. */
	public static void clearClientState() {
		CLIENT_CLOTHS.clear();
		clientLevel = null;
	}

	/** The cloths the client knows for this level, position to colour id. Read only. */
	public static Long2ByteMap clientCloths(Level level) {
		return level == clientLevel ? Long2ByteMaps.unmodifiable(CLIENT_CLOTHS) : Long2ByteMaps.EMPTY_MAP;
	}
}

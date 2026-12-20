package net.toopa.unusual_furniture.common.tablecloth;

import it.unimi.dsi.fastutil.longs.Long2ByteMap;
import it.unimi.dsi.fastutil.longs.Long2ByteMaps;
import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;
import net.toopa.unusual_furniture.CommonAbstraction;
import net.toopa.unusual_furniture.common.item.TableclothItem;
import net.toopa.unusual_furniture.common.network.TableclothSyncPayload;
import net.toopa.unusual_furniture.common.block.TropicalPlantBlock;
import net.toopa.unusual_furniture.common.block.WallTropicalPlantBlock;
import net.toopa.unusual_furniture.common.frost.Frost;
import net.toopa.unusual_furniture.common.reg.UFObjects;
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
 * Tablecloths laid on the top of blocks, kept like frost: not a block, but positions saved per dimension
 * ({@link TableclothData}) with the cloth's colour, sent to the players and drawn over the block's top. A cloth
 * drops when its block is broken or replaced.
 */
public final class Tablecloth {

	private static final long[] NO_POSITIONS = new long[0];
	private static final byte[] NO_COLORS = new byte[0];

	/** What the client knows, for the level it is in: position to colour id. */
	private static final Long2ByteOpenHashMap CLIENT_CLOTHS = new Long2ByteOpenHashMap();
	private static @Nullable Level clientLevel;

	static {
		CLIENT_CLOTHS.defaultReturnValue(TableclothData.NONE);
	}

	private Tablecloth() {
	}

	/** Any block frost can go on takes a tablecloth too, but plants drawn as a cross (flowers, grass...). */
	public static boolean canCover(BlockState state) {
		Block block = state.getBlock();
		return Frost.canFrost(state)
				&& !(block instanceof BushBlock)
				&& !(block instanceof SugarCaneBlock)
				&& !(block instanceof WebBlock)
				&& !(block instanceof BambooSaplingBlock)
				&& !(block instanceof TropicalPlantBlock)
				&& !(block instanceof WallTropicalPlantBlock);
	}

	public static boolean isCovered(Level level, BlockPos pos) {
		if (level instanceof ServerLevel serverLevel) {
			return TableclothData.get(serverLevel).get(pos) != TableclothData.NONE;
		}
		return level == clientLevel && CLIENT_CLOTHS.containsKey(pos.asLong());
	}

	public static boolean place(ServerLevel level, BlockPos pos, DyeColor color) {
		if (!TableclothData.get(level).add(pos, color)) {
			return false;
		}
		broadcast(level, new TableclothSyncPayload(false, new long[]{pos.asLong()}, new byte[]{(byte) color.getId()}, NO_POSITIONS));
		return true;
	}

	/** Takes the cloth off and returns it as an item, or an empty stack if there was none. */
	public static ItemStack remove(ServerLevel level, BlockPos pos) {
		TableclothData data = TableclothData.get(level);
		if (data.isEmpty()) {
			return ItemStack.EMPTY;
		}
		byte color = data.remove(pos);
		if (color == TableclothData.NONE) {
			return ItemStack.EMPTY;
		}
		broadcast(level, new TableclothSyncPayload(false, NO_POSITIONS, NO_COLORS, new long[]{pos.asLong()}));
		TableclothItem item = UFObjects.TABLECLOTHS.get(DyeColor.byId(color));
		return item == null ? ItemStack.EMPTY : new ItemStack(item);
	}

	/** The block here was broken or replaced: its cloth falls as an item. */
	public static void removeAndDrop(ServerLevel level, BlockPos pos) {
		ItemStack stack = remove(level, pos);
		if (!stack.isEmpty()) {
			Block.popResource(level, pos, stack);
		}
	}

	/** Whether this click could take a cloth off: an empty main hand on a covered block. */
	public static boolean canTakeOff(Player player, Level level, InteractionHand hand, BlockPos pos) {
		return hand == InteractionHand.MAIN_HAND && player.getMainHandItem().isEmpty() && !player.isSpectator() && isCovered(level, pos);
	}

	/** Right-clicking a covered block with an empty hand takes the cloth back. Runs on both sides. */
	public static boolean tryTakeOff(Player player, Level level, InteractionHand hand, BlockHitResult hitResult) {
		BlockPos pos = hitResult.getBlockPos();
		if (!canTakeOff(player, level, hand, pos)) {
			return false;
		}
		if (level instanceof ServerLevel serverLevel) {
			ItemStack stack = remove(serverLevel, pos);
			if (!stack.isEmpty() && !player.hasInfiniteMaterials() && !player.getInventory().add(stack)) {
				player.drop(stack, false);
			}
			level.playSound(null, pos, SoundEvents.WOOL_BREAK, SoundSource.BLOCKS, 1.0F, 1.2F);
			level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
		}
		return true;
	}

	/** Sends every tablecloth of the level, replacing what the player knew. */
	public static void syncTo(ServerPlayer player, ServerLevel level) {
		Long2ByteOpenHashMap all = TableclothData.get(level).all();
		long[] positions = new long[all.size()];
		byte[] colors = new byte[all.size()];
		int i = 0;
		for (Long2ByteMap.Entry entry : all.long2ByteEntrySet()) {
			positions[i] = entry.getLongKey();
			colors[i] = entry.getByteValue();
			i++;
		}
		CommonAbstraction.INSTANCE.sendToPlayer(player, new TableclothSyncPayload(true, positions, colors, NO_POSITIONS));
	}

	private static void broadcast(ServerLevel level, TableclothSyncPayload payload) {
		for (ServerPlayer player : level.players()) {
			CommonAbstraction.INSTANCE.sendToPlayer(player, payload);
		}
	}

	/* ---------- Client side ---------- */

	/** Runs on the client thread, for the level the player is in. */
	public static void applySync(Level level, TableclothSyncPayload payload) {
		if (payload.reset() || level != clientLevel) {
			CLIENT_CLOTHS.clear();
			clientLevel = level;
		}
		for (long pos : payload.removed()) {
			CLIENT_CLOTHS.remove(pos);
		}
		long[] added = payload.added();
		byte[] colors = payload.colors();
		for (int i = 0; i < added.length && i < colors.length; i++) {
			CLIENT_CLOTHS.put(added[i], colors[i]);
		}
	}

	/** The tablecloths the client knows for this level, position to colour id. Read only. */
	public static Long2ByteMap clientCloths(Level level) {
		return level == clientLevel ? Long2ByteMaps.unmodifiable(CLIENT_CLOTHS) : Long2ByteMaps.EMPTY_MAP;
	}
}

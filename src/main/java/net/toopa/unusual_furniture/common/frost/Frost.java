package net.toopa.unusual_furniture.common.frost;

import java.util.Arrays;
import java.util.Optional;

import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.LongSets;
import net.toopa.unusual_furniture.CommonAbstraction;
import net.toopa.unusual_furniture.common.network.FrostSyncPayload;
import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Frost put on blocks with the bag of frost. It is not a block: the frosted positions are saved per dimension
 * ({@link FrostData}), sent to the players, and drawn over the block's own model. Frost goes away when its block
 * is broken or replaced by another block.
 */
public final class Frost {

	private static final long[] NONE = new long[0];
	/** Caps custom payload sizes well below vanilla's 1 MiB limit. */
	private static final int MAX_SYNC_ENTRIES = 16384;

	/** What the client knows, for the level it is in. */
	private static final LongOpenHashSet CLIENT_POSITIONS = new LongOpenHashSet();
	private static @Nullable Level clientLevel;

	private Frost() {
	}

	/** Air, liquids and invisible blocks like barriers can't be frosted. */
	public static boolean canFrost(BlockState state) {
		return !state.isAir() && state.getRenderShape() != RenderShape.INVISIBLE;
	}

	public static boolean isFrosted(Level level, BlockPos pos) {
		if (level instanceof ServerLevel serverLevel) {
			return FrostData.getIfPresent(serverLevel).map(data -> data.contains(pos)).orElse(false);
		}
		return level == clientLevel && CLIENT_POSITIONS.contains(pos.asLong());
	}

	public static boolean place(ServerLevel level, BlockPos pos) {
		if (!FrostData.get(level).add(pos)) {
			return false;
		}
		broadcast(level, new FrostSyncPayload(false, new long[]{pos.asLong()}, NONE));
		return true;
	}

	/** Removes frost from {@code pos}. Returns whether frost was present and removed. */
	public static boolean remove(ServerLevel level, BlockPos pos) {
		Optional<FrostData> optionalData = FrostData.getIfPresent(level);
		if (optionalData.isEmpty()) {
			return false;
		}
		FrostData data = optionalData.get();
		if (!data.isEmpty() && data.remove(pos)) {
			broadcast(level, new FrostSyncPayload(false, NONE, new long[]{pos.asLong()}));
			return true;
		}
		return false;
	}

	/**
	 * Frosts, among these, the blocks open to the sky: those with no full block right on top of them (the top of a
	 * pile, or under a slab, a fence...) and no roof higher up (any block stopping movement, leaves included).
	 * Sends updates in bounded batches. Returns how many were frosted.
	 */
	public static int placeAll(ServerLevel level, Iterable<BlockPos> positions) {
		FrostData data = FrostData.get(level);
		LongArrayList added = new LongArrayList();
		for (BlockPos pos : positions) {
			BlockPos above = pos.above();
			// The highest block stopping movement in this column is this one or the one right above
			int roofless = level.getHeight(Heightmap.Types.MOTION_BLOCKING, pos.getX(), pos.getZ()) - 2;
			if (canFrost(level.getBlockState(pos))
					&& pos.getY() >= roofless
					&& level.getFluidState(pos).isEmpty()
					&& level.getFluidState(above).isEmpty()
					&& !Block.isShapeFullBlock(level.getBlockState(above).getShape(level, above))
					&& data.add(pos)) {
				added.add(pos.asLong());
			}
		}
		if (!added.isEmpty()) {
			broadcastAdded(level, added.toLongArray());
		}
		return added.size();
	}

	/** Removes the frost from these blocks, sending updates in bounded batches. Returns how many had frost. */
	public static int removeAll(ServerLevel level, Iterable<BlockPos> positions) {
		Optional<FrostData> optionalData = FrostData.getIfPresent(level);
		if (optionalData.isEmpty()) {
			return 0;
		}
		FrostData data = optionalData.get();
		LongArrayList removed = new LongArrayList();
		for (BlockPos pos : positions) {
			if (data.remove(pos)) {
				removed.add(pos.asLong());
			}
		}
		if (!removed.isEmpty()) {
			broadcastRemoved(level, removed.toLongArray());
		}
		return removed.size();
	}

	/** Whether this click could scrape frost: an empty main hand on a frosted block with build permission. */
	public static boolean canScrape(Player player, Level level, InteractionHand hand, BlockPos pos) {
		return hand == InteractionHand.MAIN_HAND
				&& player.getMainHandItem().isEmpty()
				&& !player.isSpectator()
				&& player.mayBuild()
				&& level.mayInteract(player, pos)
				&& isFrosted(level, pos);
	}

	/**
	 * Right-clicking a frosted block with an empty hand scrapes the frost off. Runs on both sides. On blocks with
	 * their own right-click (doors, chairs...) that comes first, and sneaking scrapes instead.
	 */
	public static boolean tryScrape(Player player, Level level, InteractionHand hand, BlockHitResult hitResult) {
		BlockPos pos = hitResult.getBlockPos();
		if (!canScrape(player, level, hand, pos)) {
			return false;
		}
		if (level instanceof ServerLevel serverLevel && remove(serverLevel, pos)) {
			BlockState state = level.getBlockState(pos);
			VoxelShape shape = state.getShape(level, pos);
			double top = shape.isEmpty() ? 1.0 : shape.max(Direction.Axis.Y);
			serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SNOW_BLOCK.defaultBlockState()),
					pos.getX() + 0.5, pos.getY() + top, pos.getZ() + 0.5, 10, 0.3, 0.05, 0.3, 0.05);
			level.playSound(null, pos, SoundEvents.POWDER_SNOW_BREAK, SoundSource.BLOCKS, 1.0F, 1.2F);
		}
		return true;
	}

	/** Sends every frosted block of the level in bounded batches, replacing what the player knew. */
	public static void syncTo(ServerPlayer player, ServerLevel level) {
		long[] all = FrostData.getIfPresent(level).map(FrostData::toArray).orElse(NONE);
		if (all.length == 0) {
			CommonAbstraction.INSTANCE.sendToPlayer(player, new FrostSyncPayload(true, NONE, NONE));
			return;
		}
		for (int offset = 0; offset < all.length; offset += MAX_SYNC_ENTRIES) {
			int end = Math.min(offset + MAX_SYNC_ENTRIES, all.length);
			long[] slice = Arrays.copyOfRange(all, offset, end);
			CommonAbstraction.INSTANCE.sendToPlayer(player, new FrostSyncPayload(offset == 0, slice, NONE));
		}
	}

	private static void broadcastAdded(ServerLevel level, long[] added) {
		for (int offset = 0; offset < added.length; offset += MAX_SYNC_ENTRIES) {
			int end = Math.min(offset + MAX_SYNC_ENTRIES, added.length);
			long[] slice = offset == 0 && end == added.length ? added : Arrays.copyOfRange(added, offset, end);
			broadcast(level, new FrostSyncPayload(false, slice, NONE));
		}
	}

	private static void broadcastRemoved(ServerLevel level, long[] removed) {
		for (int offset = 0; offset < removed.length; offset += MAX_SYNC_ENTRIES) {
			int end = Math.min(offset + MAX_SYNC_ENTRIES, removed.length);
			long[] slice = offset == 0 && end == removed.length ? removed : Arrays.copyOfRange(removed, offset, end);
			broadcast(level, new FrostSyncPayload(false, NONE, slice));
		}
	}

	private static void broadcast(ServerLevel level, FrostSyncPayload payload) {
		for (ServerPlayer player : level.players()) {
			CommonAbstraction.INSTANCE.sendToPlayer(player, payload);
		}
	}

	/* ---------- Client side ---------- */

	/** Runs on the client thread, for the level the player is in. */
	public static void applySync(Level level, FrostSyncPayload payload) {
		if (payload.reset() || level != clientLevel) {
			CLIENT_POSITIONS.clear();
			clientLevel = level;
		}
		for (long pos : payload.removed()) {
			CLIENT_POSITIONS.remove(pos);
		}
		for (long pos : payload.added()) {
			CLIENT_POSITIONS.add(pos);
		}
	}

	/** Clears client-side state on disconnect so unloaded levels are not retained. */
	public static void clearClientState() {
		CLIENT_POSITIONS.clear();
		clientLevel = null;
	}

	/** The frosted positions the client knows for this level. Read only. */
	public static LongSet clientPositions(Level level) {
		return level == clientLevel ? LongSets.unmodifiable(CLIENT_POSITIONS) : LongSets.EMPTY_SET;
	}
}

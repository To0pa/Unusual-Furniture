package net.toopa.unusual_furniture.common.frost;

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
			return FrostData.get(serverLevel).contains(pos);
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

	public static void remove(ServerLevel level, BlockPos pos) {
		FrostData data = FrostData.get(level);
		if (!data.isEmpty() && data.remove(pos)) {
			broadcast(level, new FrostSyncPayload(false, NONE, new long[]{pos.asLong()}));
		}
	}

	/**
	 * Frosts, among these, the blocks open to the sky: those with no full block right on top of them (the top of a
	 * pile, or under a slab, a fence...) and no roof higher up (any block stopping movement, leaves included).
	 * Sends one update. Returns how many were frosted.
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
					&& !Block.isShapeFullBlock(level.getBlockState(above).getShape(level, above))
					&& data.add(pos)) {
				added.add(pos.asLong());
			}
		}
		if (!added.isEmpty()) {
			broadcast(level, new FrostSyncPayload(false, added.toLongArray(), NONE));
		}
		return added.size();
	}

	/** Removes the frost from these blocks, sending one update. Returns how many had frost. */
	public static int removeAll(ServerLevel level, Iterable<BlockPos> positions) {
		FrostData data = FrostData.get(level);
		LongArrayList removed = new LongArrayList();
		for (BlockPos pos : positions) {
			if (data.remove(pos)) {
				removed.add(pos.asLong());
			}
		}
		if (!removed.isEmpty()) {
			broadcast(level, new FrostSyncPayload(false, NONE, removed.toLongArray()));
		}
		return removed.size();
	}

	/** Whether this click could scrape frost: an empty main hand on a frosted block. */
	public static boolean canScrape(Player player, Level level, InteractionHand hand, BlockPos pos) {
		return hand == InteractionHand.MAIN_HAND && player.getMainHandItem().isEmpty() && !player.isSpectator() && isFrosted(level, pos);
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
		if (level instanceof ServerLevel serverLevel) {
			remove(serverLevel, pos);
			BlockState state = level.getBlockState(pos);
			VoxelShape shape = state.getShape(level, pos);
			double top = shape.isEmpty() ? 1.0 : shape.max(Direction.Axis.Y);
			serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SNOW_BLOCK.defaultBlockState()),
					pos.getX() + 0.5, pos.getY() + top, pos.getZ() + 0.5, 10, 0.3, 0.05, 0.3, 0.05);
			level.playSound(null, pos, SoundEvents.POWDER_SNOW_BREAK, SoundSource.BLOCKS, 1.0F, 1.2F);
		}
		return true;
	}

	/** Sends every frosted block of the level, replacing what the player knew. */
	public static void syncTo(ServerPlayer player, ServerLevel level) {
		CommonAbstraction.INSTANCE.sendToPlayer(player, new FrostSyncPayload(true, FrostData.get(level).toArray(), NONE));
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

	/** The frosted positions the client knows for this level. Read only. */
	public static LongSet clientPositions(Level level) {
		return level == clientLevel ? LongSets.unmodifiable(CLIENT_POSITIONS) : LongSets.EMPTY_SET;
	}
}

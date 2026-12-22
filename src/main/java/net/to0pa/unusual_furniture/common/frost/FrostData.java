package net.to0pa.unusual_furniture.common.frost;

import java.util.Optional;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.to0pa.unusual_furniture.UnusualFurniture;

import net.minecraft.core.BlockPos;
//? if >=1.20.5 {
import net.minecraft.core.HolderLookup;
//?}
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** The frosted blocks of one dimension, saved with the world. */
public class FrostData extends SavedData {

	private static final String NAME = UnusualFurniture.MOD_ID + "_frost";
	private static final String POSITIONS_KEY = "positions";
	//? if >=1.20.5 {
	private static final SavedData.Factory<FrostData> FACTORY = new SavedData.Factory<>(FrostData::new, FrostData::load, null);
	//?}

	private final LongOpenHashSet positions = new LongOpenHashSet();

	public static FrostData get(ServerLevel level) {
		//? if >=1.20.5 {
		return level.getDataStorage().computeIfAbsent(FACTORY, NAME);
		//?} else {
		/*return level.getDataStorage().computeIfAbsent(FrostData::load, FrostData::new, NAME);
		*///?}
	}

	public static Optional<FrostData> getIfPresent(ServerLevel level) {
		//? if >=1.20.5 {
		return Optional.ofNullable(level.getDataStorage().get(FACTORY, NAME));
		//?} else {
		/*return Optional.ofNullable(level.getDataStorage().get(FrostData::load, NAME));
		*///?}
	}

	//? if >=1.20.5 {
	private static FrostData load(CompoundTag tag, HolderLookup.Provider registries) {
	//?} else {
	/*private static FrostData load(CompoundTag tag) {
	*///?}
		FrostData data = new FrostData();
		for (long pos : tag.getLongArray(POSITIONS_KEY)) {
			data.positions.add(pos);
		}
		return data;
	}

	@Override
	//? if >=1.20.5 {
	public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
	//?} else {
	/*public CompoundTag save(CompoundTag tag) {
	*///?}
		tag.putLongArray(POSITIONS_KEY, positions.toLongArray());
		return tag;
	}

	public boolean contains(BlockPos pos) {
		return positions.contains(pos.asLong());
	}

	public boolean isEmpty() {
		return positions.isEmpty();
	}

	public boolean add(BlockPos pos) {
		if (positions.add(pos.asLong())) {
			setDirty();
			return true;
		}
		return false;
	}

	public boolean remove(BlockPos pos) {
		if (positions.remove(pos.asLong())) {
			setDirty();
			return true;
		}
		return false;
	}

	public long[] toArray() {
		return positions.toLongArray();
	}
}

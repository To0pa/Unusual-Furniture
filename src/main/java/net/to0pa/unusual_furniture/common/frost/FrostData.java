package net.to0pa.unusual_furniture.common.frost;

import java.util.Optional;
//? if >=26.1 {
/*import java.util.Arrays;
import java.util.stream.LongStream;
*///?}

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.to0pa.unusual_furniture.UnusualFurniture;

import net.minecraft.core.BlockPos;
//? if >=26.1 {
/*import com.mojang.serialization.Codec;
import net.to0pa.unusual_furniture.common.util.LegacySavedData;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.saveddata.SavedDataType;
*///?} else if >=1.20.5 {
import net.minecraft.core.HolderLookup;
//?}
//? if <26.1 {
import net.minecraft.nbt.CompoundTag;
//?}
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** The frosted blocks of one dimension, saved with the world. */
public class FrostData extends SavedData {

	private static final String NAME = UnusualFurniture.MOD_ID + "_frost";
	private static final String POSITIONS_KEY = "positions";
	//? if >=26.1 {
	/*private static final ResourceLocation ID = UnusualFurniture.id("frost");
	private static final Codec<FrostData> CODEC = Codec.LONG_STREAM.fieldOf(POSITIONS_KEY).codec()
			.xmap(FrostData::new, data -> Arrays.stream(data.toArray()));
	private static final SavedDataType<FrostData> TYPE = new SavedDataType<>(ID, FrostData::new, CODEC, null);
	*///?} else if >=1.20.5 {
	private static final SavedData.Factory<FrostData> FACTORY = new SavedData.Factory<>(FrostData::new, FrostData::load, null);
	//?}

	private final LongOpenHashSet positions = new LongOpenHashSet();

	public FrostData() {
	}

	//? if >=26.1 {
	/*private FrostData(LongStream saved) {
		saved.forEach(positions::add);
	}
	*///?}

	public static FrostData get(ServerLevel level) {
		//? if >=26.1 {
		/*return level.getDataStorage().computeIfAbsent(TYPE);
		*///?} else if >=1.20.5 {
		return level.getDataStorage().computeIfAbsent(FACTORY, NAME);
		//?} else {
		/*return level.getDataStorage().computeIfAbsent(FrostData::load, FrostData::new, NAME);
		*///?}
	}

	public static Optional<FrostData> getIfPresent(ServerLevel level) {
		//? if >=26.1 {
		/*return Optional.ofNullable(level.getDataStorage().get(TYPE));
		*///?} else if >=1.20.5 {
		return Optional.ofNullable(level.getDataStorage().get(FACTORY, NAME));
		//?} else {
		/*return Optional.ofNullable(level.getDataStorage().get(FrostData::load, NAME));
		*///?}
	}

	//? if >=26.1 {
	/*// Moves the file of older versions to where this one looks for it. Call before the level's data is first read.
	public static void migrateLegacyFile(ServerLevel level) {
		LegacySavedData.migrate(level, NAME, ID);
	}
	*///?}

	//? if <26.1 {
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
	//?}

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

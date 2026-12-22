package net.toopa.unusual_furniture.common.cloth;

import java.util.Optional;

import it.unimi.dsi.fastutil.longs.Long2ByteMap;
import it.unimi.dsi.fastutil.longs.Long2ByteMaps;
import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;
import net.toopa.unusual_furniture.UnusualFurniture;

import net.minecraft.core.BlockPos;
//? if >=1.20.5 {
import net.minecraft.core.HolderLookup;
//?}
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.saveddata.SavedData;

/** The blocks covered with a cloth in one dimension, with the cloth's colour, saved with the world. */
public class ClothData extends SavedData {

	/** Kept from when cloths were called tablecloths, so the cloths already laid stay. */
	private static final String NAME = UnusualFurniture.MOD_ID + "_tablecloths";
	private static final String POSITIONS_KEY = "positions";
	private static final String COLORS_KEY = "colors";
	static final byte NONE = -1;
	//? if >=1.20.5 {
	private static final SavedData.Factory<ClothData> FACTORY = new SavedData.Factory<>(ClothData::new, ClothData::load, null);
	//?}

	private final Long2ByteOpenHashMap cloths = new Long2ByteOpenHashMap();

	{
		cloths.defaultReturnValue(NONE);
	}

	public static ClothData get(ServerLevel level) {
		//? if >=1.20.5 {
		return level.getDataStorage().computeIfAbsent(FACTORY, NAME);
		//?} else {
		/*return level.getDataStorage().computeIfAbsent(ClothData::load, ClothData::new, NAME);
		*///?}
	}

	public static Optional<ClothData> getIfPresent(ServerLevel level) {
		//? if >=1.20.5 {
		return Optional.ofNullable(level.getDataStorage().get(FACTORY, NAME));
		//?} else {
		/*return Optional.ofNullable(level.getDataStorage().get(ClothData::load, NAME));
		*///?}
	}

	//? if >=1.20.5 {
	private static ClothData load(CompoundTag tag, HolderLookup.Provider registries) {
	//?} else {
	/*private static ClothData load(CompoundTag tag) {
	*///?}
		ClothData data = new ClothData();
		long[] positions = tag.getLongArray(POSITIONS_KEY);
		byte[] colors = tag.getByteArray(COLORS_KEY);
		int colorCount = DyeColor.values().length;
		for (int i = 0; i < positions.length && i < colors.length; i++) {
			byte color = colors[i];
			if (color >= 0 && color < colorCount) {
				data.cloths.put(positions[i], color);
			}
		}
		return data;
	}

	@Override
	//? if >=1.20.5 {
	public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
	//?} else {
	/*public CompoundTag save(CompoundTag tag) {
	*///?}
		long[] positions = new long[cloths.size()];
		byte[] colors = new byte[cloths.size()];
		int i = 0;
		for (Long2ByteMap.Entry entry : cloths.long2ByteEntrySet()) {
			positions[i] = entry.getLongKey();
			colors[i] = entry.getByteValue();
			i++;
		}
		tag.putLongArray(POSITIONS_KEY, positions);
		tag.putByteArray(COLORS_KEY, colors);
		return tag;
	}

	public boolean isEmpty() {
		return cloths.isEmpty();
	}

	/** The colour id of the cloth here, or {@link #NONE}. */
	public byte get(BlockPos pos) {
		return cloths.get(pos.asLong());
	}

	public boolean add(BlockPos pos, DyeColor color) {
		if (cloths.containsKey(pos.asLong())) {
			return false;
		}
		cloths.put(pos.asLong(), (byte) color.getId());
		setDirty();
		return true;
	}

	/** Removes the cloth here and returns its colour id, or {@link #NONE}. */
	public byte remove(BlockPos pos) {
		byte color = cloths.remove(pos.asLong());
		if (color != NONE) {
			setDirty();
		}
		return color;
	}

	public Long2ByteMap all() {
		return Long2ByteMaps.unmodifiable(cloths);
	}
}

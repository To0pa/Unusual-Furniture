package net.toopa.unusual_furniture.common.tablecloth;

import it.unimi.dsi.fastutil.longs.Long2ByteMap;
import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;
import net.toopa.unusual_furniture.common.UnusualFurniture;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.saveddata.SavedData;

/** The tables covered with a tablecloth in one dimension, with the cloth's colour, saved with the world. */
public class TableclothData extends SavedData {

	private static final String NAME = UnusualFurniture.MOD_ID + "_tablecloths";
	private static final String POSITIONS_KEY = "positions";
	private static final String COLORS_KEY = "colors";
	static final byte NONE = -1;

	private final Long2ByteOpenHashMap cloths = new Long2ByteOpenHashMap();

	{
		cloths.defaultReturnValue(NONE);
	}

	public static TableclothData get(ServerLevel level) {
		return level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(TableclothData::new, TableclothData::load, null), NAME);
	}

	private static TableclothData load(CompoundTag tag, HolderLookup.Provider registries) {
		TableclothData data = new TableclothData();
		long[] positions = tag.getLongArray(POSITIONS_KEY);
		byte[] colors = tag.getByteArray(COLORS_KEY);
		for (int i = 0; i < positions.length && i < colors.length; i++) {
			data.cloths.put(positions[i], colors[i]);
		}
		return data;
	}

	@Override
	public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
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

	public Long2ByteOpenHashMap all() {
		return cloths;
	}
}

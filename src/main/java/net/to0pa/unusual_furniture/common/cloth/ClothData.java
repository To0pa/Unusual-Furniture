package net.to0pa.unusual_furniture.common.cloth;

import java.util.Optional;
//? if >=26.1 {
/*import java.nio.ByteBuffer;
import java.util.Arrays;
*///?}

import it.unimi.dsi.fastutil.longs.Long2ByteMap;
import it.unimi.dsi.fastutil.longs.Long2ByteMaps;
import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;
import net.to0pa.unusual_furniture.UnusualFurniture;

import net.minecraft.core.BlockPos;
//? if >=26.1 {
/*import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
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
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.saveddata.SavedData;

/** The blocks covered with a cloth in one dimension, with the cloth's colour, saved with the world. */
public class ClothData extends SavedData {

	/** Kept from when cloths were called tablecloths, so the cloths already laid stay. */
	private static final String NAME = UnusualFurniture.MOD_ID + "_tablecloths";
	private static final String POSITIONS_KEY = "positions";
	private static final String COLORS_KEY = "colors";
	static final byte NONE = -1;
	//? if >=26.1 {
	/*private static final ResourceLocation ID = UnusualFurniture.id("cloths");
	private static final Codec<ClothData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.LONG_STREAM.fieldOf(POSITIONS_KEY).forGetter(data -> Arrays.stream(data.savedPositions())),
			Codec.BYTE_BUFFER.fieldOf(COLORS_KEY).forGetter(data -> ByteBuffer.wrap(data.savedColors()))
	).apply(instance, (positions, colors) -> load(positions.toArray(), toBytes(colors))));
	private static final SavedDataType<ClothData> TYPE = new SavedDataType<>(ID, ClothData::new, CODEC, null);
	*///?} else if >=1.20.5 {
	private static final SavedData.Factory<ClothData> FACTORY = new SavedData.Factory<>(ClothData::new, ClothData::load, null);
	//?}

	private final Long2ByteOpenHashMap cloths = new Long2ByteOpenHashMap();

	{
		cloths.defaultReturnValue(NONE);
	}

	public static ClothData get(ServerLevel level) {
		//? if >=26.1 {
		/*return level.getDataStorage().computeIfAbsent(TYPE);
		*///?} else if >=1.20.5 {
		return level.getDataStorage().computeIfAbsent(FACTORY, NAME);
		//?} else {
		/*return level.getDataStorage().computeIfAbsent(ClothData::load, ClothData::new, NAME);
		*///?}
	}

	public static Optional<ClothData> getIfPresent(ServerLevel level) {
		//? if >=26.1 {
		/*return Optional.ofNullable(level.getDataStorage().get(TYPE));
		*///?} else if >=1.20.5 {
		return Optional.ofNullable(level.getDataStorage().get(FACTORY, NAME));
		//?} else {
		/*return Optional.ofNullable(level.getDataStorage().get(ClothData::load, NAME));
		*///?}
	}

	//? if >=26.1 {
	/*// Moves the file of older versions to where this one looks for it. Call before the level's data is first read.
	public static void migrateLegacyFile(ServerLevel level) {
		LegacySavedData.migrate(level, NAME, ID);
	}
	*///?}

	//? if >=26.1 {
	/*private static byte[] toBytes(ByteBuffer buffer) {
		byte[] bytes = new byte[buffer.remaining()];
		buffer.duplicate().get(bytes);
		return bytes;
	}
	*///?} else {
	//? if >=1.20.5 {
	private static ClothData load(CompoundTag tag, HolderLookup.Provider registries) {
	//?} else {
	/*private static ClothData load(CompoundTag tag) {
	*///?}
		return load(tag.getLongArray(POSITIONS_KEY), tag.getByteArray(COLORS_KEY));
	}

	@Override
	//? if >=1.20.5 {
	public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
	//?} else {
	/*public CompoundTag save(CompoundTag tag) {
	*///?}
		tag.putLongArray(POSITIONS_KEY, savedPositions());
		tag.putByteArray(COLORS_KEY, savedColors());
		return tag;
	}
	//?}

	private static ClothData load(long[] positions, byte[] colors) {
		ClothData data = new ClothData();
		int colorCount = DyeColor.values().length;
		for (int i = 0; i < positions.length && i < colors.length; i++) {
			byte color = colors[i];
			if (color >= 0 && color < colorCount) {
				data.cloths.put(positions[i], color);
			}
		}
		return data;
	}

	private long[] savedPositions() {
		return cloths.keySet().toLongArray();
	}

	/** In the order of {@link #savedPositions}. */
	private byte[] savedColors() {
		return cloths.values().toByteArray();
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

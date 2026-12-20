package net.toopa.unusual_furniture.common.block.properties;

import java.util.Locale;

import net.minecraft.util.StringRepresentable;

/** Which block of a 2x2 coffee table this is, or SINGLE. */
public enum CoffeeTableProperty implements StringRepresentable {
	SINGLE(0, 0),
	NORTH_WEST(0, 0),
	NORTH_EAST(1, 0),
	SOUTH_WEST(0, 1),
	SOUTH_EAST(1, 1),
	;

	/** Position in the 2x2 square, from its north west block. */
	public final int x;
	public final int z;

	CoffeeTableProperty(int x, int z) {
		this.x = x;
		this.z = z;
	}

	@Override
	public String getSerializedName() {
		return name().toLowerCase(Locale.ROOT);
	}

	@Override
	public String toString() {
		return getSerializedName();
	}
}

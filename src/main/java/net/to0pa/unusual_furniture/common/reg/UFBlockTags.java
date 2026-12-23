package net.to0pa.unusual_furniture.common.reg;

import net.to0pa.unusual_furniture.UnusualFurniture;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public final class UFBlockTags {

	private UFBlockTags() {}

	public static final TagKey<Block> TABLE = createTag("table");
	public static final TagKey<Block> COFFEE_TABLE = createTag("coffee_table");
	public static final TagKey<Block> CHAIR = createTag("chair");
	/** Tables that chairs facing them can be tucked under. */
	public static final TagKey<Block> CHAIRS_TUCK_UNDER = createTag("chairs_tuck_under");
	public static final TagKey<Block> STOOL = createTag("stool");
	public static final TagKey<Block> SOFA = createTag("sofa");
	public static final TagKey<Block> CEILING_LAMP = createTag("ceiling_lamp");
	public static final TagKey<Block> DRAWER = createTag("drawer");
	public static final TagKey<Block> BENCH = createTag("bench");
	public static final TagKey<Block> CURTAIN = createTag("curtain");
	public static final TagKey<Block> TABLE_LAMP = createTag("table_lamp");
	public static final TagKey<Block> LEDGE = createTag("ledge");
	public static final TagKey<Block> CARVED_PLANKS = createTag("craved_planks");
	public static final TagKey<Block> OPEN_RISER_STAIRS = createTag("open_riser_stairs");
	public static final TagKey<Block> BEAM = createTag("beam");
	public static final TagKey<Block> RAILING = createTag("railing");
	public static final TagKey<Block> POT = createTag("pot");
	public static final TagKey<Block> FLOOR_LAMP_DECORATIONS = createTag("floor_lamp_decorations");
	public static final TagKey<Block> SITTABLE_BLOCKS = createTag("sittable_blocks");
	public static final TagKey<Block> EMITS_DUST_PARTICLES = createTag("emits_dust_particles");
	public static final TagKey<Block> POT_PLANTABLE = createTag("pot_plantable");
	/** Blocks whose top holds items laid flat with a right-click (sneak to place blocks instead). */
	public static final TagKey<Block> ALLOWS_PLACING_ITEMS = createTag("allows_placing_items");
	/** Blocks a cloth covers on every flat top with nothing above it (both steps of stairs, chairs, ceiling lamps, railings), not only on the highest one. */
	public static final TagKey<Block> CLOTH_COVERS_ALL_TOPS = createTag("cloth_covers_all_tops");

	private static TagKey<Block> createTag(String name) {
		return TagKey.create(Registries.BLOCK, UnusualFurniture.id(name));
	}
}

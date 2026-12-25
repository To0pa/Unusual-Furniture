package net.to0pa.unusual_furniture.common.reg;

//? if <1.21.4 {
import net.to0pa.unusual_furniture.CommonAbstraction;
//?}

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;

public final class PaleOak {

	public static final String WOOD_NAME = "pale_oak";

	private PaleOak() {}

	private static boolean isAvailable() {
		//? if >=1.21.4 {
		/*return true;
		*///?} else {
		return CommonAbstraction.INSTANCE.isModLoaded("vanillabackport");
		//?}
	}

	public static boolean isShown(Item item) {
		return isAvailable() || !isPaleOak(item);
	}

	private static boolean isPaleOak(Item item) {
		return item instanceof BlockItem blockItem
				&& UFObjects.getWoodSet(blockItem.getBlock())
				.filter(woodSet -> woodSet == UFObjects.WOOD_SETS.get(WOOD_NAME))
				.isPresent();
	}
}

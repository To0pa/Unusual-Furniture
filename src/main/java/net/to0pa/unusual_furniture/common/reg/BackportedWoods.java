package net.to0pa.unusual_furniture.common.reg;

import java.util.List;

import net.to0pa.unusual_furniture.common.util.WoodSet;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;

/** The woods that Vanilla Backport adds to the versions that do not have them. */
public final class BackportedWoods {

	public static final String PALE_OAK = "pale_oak";
	public static final String POPLAR = "poplar";
	public static final List<String> NAMES = List.of(PALE_OAK, POPLAR);

	private BackportedWoods() {}

	/** Whether the wood of the item is in the game. Vanilla Backport only has poplar since 1.2. */
	public static boolean isShown(Item item) {
		return NAMES.stream().noneMatch(name -> isMadeOf(item, name) && !isAvailable(name));
	}

	private static boolean isAvailable(String name) {
		return BuiltInRegistries.ITEM.containsKey(ResourceLocation.fromNamespaceAndPath("minecraft", name + "_planks"));
	}

	private static boolean isMadeOf(Item item, String name) {
		WoodSet wood = UFObjects.WOOD_SETS.get(name);
		return wood != null
				&& item instanceof BlockItem blockItem
				&& UFObjects.getWoodSet(blockItem.getBlock()).filter(woodSet -> woodSet == wood).isPresent();
	}
}

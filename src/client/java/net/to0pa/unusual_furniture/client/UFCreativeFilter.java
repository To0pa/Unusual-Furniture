package net.to0pa.unusual_furniture.client;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

import net.to0pa.unusual_furniture.common.item.ClothItem;
import net.to0pa.unusual_furniture.common.reg.BackportedWoods;
import net.to0pa.unusual_furniture.common.reg.UFObjects;
import net.to0pa.unusual_furniture.common.util.DyeSet;
import net.to0pa.unusual_furniture.common.util.WoodSet;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

/**
 * A filter of the mod's creative tab. Items made of a variant that is not selected are hidden,
 * items without any variant of the filter are always shown.
 */
public enum UFCreativeFilter {
	WOOD("wood", UFObjects.WOODS.stream().map(UFCreativeFilter::woodOption).filter(option -> BackportedWoods.isShown(option.base().asItem())).toList(), UFCreativeFilter::woodOf),
	DYE("dye", UFObjects.DYES.stream().map(UFCreativeFilter::dyeOption).toList(), UFCreativeFilter::dyeOf);

	/**
	 * @param base the block that tells the variant apart: carved planks or wool
	 */
	public record Option(Block base, ItemStack icon, Component name) {}

	private final String id;
	private final List<Option> options;
	private final Function<Item, Optional<Block>> baseGetter;
	private List<Option> selected;

	UFCreativeFilter(String id, List<Option> options, Function<Item, Optional<Block>> baseGetter) {
		this.id = id;
		this.options = options;
		this.baseGetter = baseGetter;
		this.selected = options;
	}

	/** Whether the item can be obtained and every filter lets it through. */
	public static boolean isShown(Item item) {
		if (!BackportedWoods.isShown(item)) {
			return false;
		}
		for (UFCreativeFilter filter : values()) {
			Optional<Block> base = filter.baseGetter.apply(item);
			if (base.isPresent() && filter.selected.stream().noneMatch(option -> option.base() == base.get())) {
				return false;
			}
		}
		return true;
	}

	public Component displayName() {
		return Component.translatable("gui.unusual_furniture.filter." + this.id);
	}

	public List<Option> options() {
		return this.options;
	}

	/** The selected options, in the order of {@link #options()}. */
	public List<Option> selected() {
		return this.selected;
	}

	public boolean isSelected(Option option) {
		return this.selected.contains(option);
	}

	public void toggle(Option toggled) {
		this.selected = this.options.stream()
				.filter(option -> (option == toggled) != isSelected(option))
				.toList();
	}

	public void selectAll() {
		this.selected = this.options;
	}

	public void clear() {
		this.selected = List.of();
	}

	private static Option woodOption(UFObjects.WoodDef wood) {
		Item planks = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("minecraft", wood.name() + "_planks"));
		return new Option(UFObjects.WOOD_SETS.get(wood.name()).carved_planks(), new ItemStack(planks), Component.translatable("gui.unusual_furniture.filter.wood." + wood.name()));
	}

	private static Option dyeOption(UFObjects.DyeDef dye) {
		Item dyeItem = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("minecraft", dye.name() + "_dye"));
		return new Option(dye.wool(), new ItemStack(dyeItem), Component.translatable("color.minecraft." + dye.name()));
	}

	private static Optional<Block> woodOf(Item item) {
		return item instanceof BlockItem blockItem ? UFObjects.getWoodSet(blockItem.getBlock()).map(WoodSet::carved_planks) : Optional.empty();
	}

	private static Optional<Block> dyeOf(Item item) {
		if (item instanceof ClothItem cloth) {
			DyeColor color = cloth.getColor();
			return UFObjects.DYES.stream().filter(dye -> dye.color() == color).map(UFObjects.DyeDef::wool).findFirst();
		}
		return item instanceof BlockItem blockItem ? UFObjects.getDyeSet(blockItem.getBlock()).map(DyeSet::base) : Optional.empty();
	}
}

package net.to0pa.unusual_furniture.common.item;

import java.util.List;

import net.to0pa.unusual_furniture.common.block.IDescribedBlock;
//? if <1.20.5 {
/*import org.jspecify.annotations.Nullable;
*///?}

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/** Block item that adds the description line of an {@link IDescribedBlock}. */
public class UFBlockItem extends BlockItem {

	public UFBlockItem(Block block, Properties properties) {
		super(block, properties);
	}

	@Override
	//? if >=1.20.5 {
	public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
	//?} else {
	/*public void appendHoverText(ItemStack stack, @Nullable Level context, List<Component> tooltip, TooltipFlag flag) {
	*///?}
		super.appendHoverText(stack, context, tooltip, flag);
		if (getBlock() instanceof IDescribedBlock) {
			tooltip.add(Component.translatable(getBlock().getDescriptionId() + ".description_0"));
		}
	}
}

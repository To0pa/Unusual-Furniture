package net.to0pa.unusual_furniture.common.block;

import net.to0pa.unusual_furniture.common.reg.UFObjects;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
//? if >=26.1 {
/*import net.minecraft.world.InteractionResult;
*///?}
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
//? if <1.20.5 {
/*import net.minecraft.world.InteractionResult;
import net.to0pa.unusual_furniture.common.backport.LegacyBlockUse;
*///?}

public class CopperCeilingLampBlock extends CeilingLampBlock {

	public CopperCeilingLampBlock(Properties properties) {
		super(properties);
	}

	@Override
	public SoundEvent getToggleSound() {
		return SoundEvents.COPPER_STEP;
	}

	//? if <1.20.5 {
	/*@Override
	public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		return LegacyBlockUse.use(state, level, pos, player, hand, hit, this::useItemOn, this::useWithoutItem);
	}
	*///?}

	//? if >=1.20.5 {
	@Override
	//?}
	public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
		if ((stack.is(Items.HONEYCOMB) && UFObjects.COPPER_WAXING.containsKey(this))
				|| (stack.is(ItemTags.AXES) && (UFObjects.COPPER_WAXING.containsValue(this) || UFObjects.COPPER_OXIDATION.containsValue(this)))) {
			return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
		}
		return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
	}
}

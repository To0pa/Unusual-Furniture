package net.toopa.unusual_furniture;

import net.minecraft.world.item.Items;

import net.toopa.unusual_furniture.common.block.ISittableBlock;
import net.toopa.unusual_furniture.common.frost.Frost;
import net.toopa.unusual_furniture.common.item.TableclothItem;
import net.toopa.unusual_furniture.common.tablecloth.Tablecloth;
import net.toopa.unusual_furniture.common.entity.TableItemEntity;
import net.toopa.unusual_furniture.common.reg.UFBlockTags;
import net.toopa.unusual_furniture.common.reg.UFObjects;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

//? fabric {
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroupEntries;
//?} neoforge {
/*import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;

import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
*///?}

public class UFEventHandler {

	public static InteractionResult onBlockClick(Player player, Level level, InteractionHand hand, BlockHitResult hitResult) {
		var blockPos = hitResult.getBlockPos();
		var block = level.getBlockState(blockPos);
		// Sneaking always scrapes frost, then takes the tablecloth off; otherwise the block's own right-click comes first
		if (player.isSecondaryUseActive() && Frost.tryScrape(player, level, hand, hitResult))
			return InteractionResult.sidedSuccess(level.isClientSide);
		if (player.isSecondaryUseActive() && Tablecloth.tryTakeOff(player, level, hand, hitResult))
			return InteractionResult.sidedSuccess(level.isClientSide);
		if (block.is(UFBlockTags.SITTABLE_BLOCKS)) {
			if (ISittableBlock.sitOn(level, blockPos, player))
				return InteractionResult.CONSUME;
		}
		// A tablecloth is laid on the block by the item itself, not put down as a table item
		boolean layingCloth = player.getItemInHand(hand).getItem() instanceof TableclothItem && Tablecloth.canCover(block);
		if (block.is(UFBlockTags.ALLOWS_PLACING_ITEMS) && !player.isSecondaryUseActive() && !player.isSpectator() && !layingCloth) {
			if (TableItemEntity.tryPlace(level, player, hand, hitResult))
				return InteractionResult.sidedSuccess(level.isClientSide);
		}
		if (Frost.canScrape(player, level, hand, blockPos)) {
			InteractionResult used = block.useWithoutItem(level, player, hitResult);
			if (used.consumesAction())
				return used;
			Frost.tryScrape(player, level, hand, hitResult);
			return InteractionResult.sidedSuccess(level.isClientSide);
		}
		// Frost comes off first, then the tablecloth, the same way
		if (Tablecloth.canTakeOff(player, level, hand, blockPos)) {
			InteractionResult used = block.useWithoutItem(level, player, hitResult);
			if (used.consumesAction())
				return used;
			Tablecloth.tryTakeOff(player, level, hand, hitResult);
			return InteractionResult.sidedSuccess(level.isClientSide);
		}
		return InteractionResult.PASS;
	}

	public static void addToCreativeTab(
			//? fabric {
			FabricItemGroupEntries creativeTabEdit
			//?} else {
			//BuildCreativeModeTabContentsEvent creativeTabEdit
			//?}
	) {
		//? neoforge {
		/*if (creativeTabEdit.getTabKey() != CreativeModeTabs.INGREDIENTS) {
			return;
		}
		*///?}
		//~ if fabric 'insertBefore' -> 'addBefore' {
		creativeTabEdit.addBefore(Items.BRICK.getDefaultInstance(), UFObjects.SCREW.getDefaultInstance()
				//? neoforge {
				//, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS
				//?}
		);
		//~}
	}
}

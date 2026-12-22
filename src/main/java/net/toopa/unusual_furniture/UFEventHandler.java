package net.toopa.unusual_furniture;

import net.minecraft.world.item.Items;

import net.toopa.unusual_furniture.common.block.ISittableBlock;
import net.toopa.unusual_furniture.common.frost.Frost;
import net.toopa.unusual_furniture.common.item.ClothItem;
import net.toopa.unusual_furniture.common.cloth.Cloth;
import net.toopa.unusual_furniture.common.entity.TableItemEntity;
import net.toopa.unusual_furniture.common.reg.UFBlockTags;
import net.toopa.unusual_furniture.common.reg.UFObjects;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

//? fabric {
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroupEntries;
//?} neoforge {
/*import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;

import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
*///?} forge {
/*import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;

import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
*///?}

public class UFEventHandler {

	private UFEventHandler() {}

	public static InteractionResult onBlockClick(Player player, Level level, InteractionHand hand, BlockHitResult hitResult) {
		var blockPos = hitResult.getBlockPos();
		var block = level.getBlockState(blockPos);
		// Sneaking always scrapes frost, then takes the cloth off; otherwise the block's own right-click comes first
		if (player.isSecondaryUseActive() && Frost.tryScrape(player, level, hand, hitResult)) {
			return InteractionResult.sidedSuccess(level.isClientSide);
		}
		if (player.isSecondaryUseActive() && Cloth.tryTakeOff(player, level, hand, hitResult)) {
			return InteractionResult.sidedSuccess(level.isClientSide);
		}
		if (block.is(UFBlockTags.SITTABLE_BLOCKS)) {
			if (ISittableBlock.sitOn(level, blockPos, player)) {
				return InteractionResult.CONSUME;
			}
		}
		// A cloth is laid on the block by the item itself, not put down as a table item
		boolean layingCloth = player.getItemInHand(hand).getItem() instanceof ClothItem && Cloth.canCover(block);
		if (block.is(UFBlockTags.ALLOWS_PLACING_ITEMS) && !player.isSecondaryUseActive() && !player.isSpectator() && !layingCloth) {
			if (TableItemEntity.tryPlace(level, player, hand, hitResult)) {
				return InteractionResult.sidedSuccess(level.isClientSide);
			}
		}
		if (Frost.canScrape(player, level, hand, blockPos)) {
			InteractionResult used = useWithoutItem(block, level, player, hand, hitResult);
			if (used.consumesAction()) {
				return used;
			}
			Frost.tryScrape(player, level, hand, hitResult);
			return InteractionResult.sidedSuccess(level.isClientSide);
		}
		// Frost comes off first, then the cloth, the same way
		if (Cloth.canTakeOff(player, level, hand, blockPos)) {
			InteractionResult used = useWithoutItem(block, level, player, hand, hitResult);
			if (used.consumesAction()) {
				return used;
			}
			Cloth.tryTakeOff(player, level, hand, hitResult);
			return InteractionResult.sidedSuccess(level.isClientSide);
		}
		return InteractionResult.PASS;
	}

	private static InteractionResult useWithoutItem(BlockState state, Level level, Player player, InteractionHand hand, BlockHitResult hitResult) {
		//? if >=1.20.5 {
		return state.useWithoutItem(level, player, hitResult);
		//?} else {
		/*return state.use(level, player, hand, hitResult);
		*///?}
	}

	public static void addToCreativeTab(
			//? fabric {
			FabricItemGroupEntries creativeTabEdit
			//?} else {
			//BuildCreativeModeTabContentsEvent creativeTabEdit
			//?}
	) {
		//? neoforge || forge {
		/*if (creativeTabEdit.getTabKey() != CreativeModeTabs.INGREDIENTS) {
			return;
		}
		*///?}
		//? fabric {
		creativeTabEdit.addBefore(Items.BRICK.getDefaultInstance(), UFObjects.SCREW.getDefaultInstance());
		//?} neoforge {
		/*creativeTabEdit.insertBefore(Items.BRICK.getDefaultInstance(), UFObjects.SCREW.getDefaultInstance(), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
		*///?} forge {
		/*creativeTabEdit.getEntries().putBefore(Items.BRICK.getDefaultInstance(), UFObjects.SCREW.getDefaultInstance(), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
		*///?}
	}
}

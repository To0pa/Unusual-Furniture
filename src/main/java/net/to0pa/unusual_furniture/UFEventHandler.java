package net.to0pa.unusual_furniture;

import net.to0pa.unusual_furniture.common.block.ISittableBlock;
import net.to0pa.unusual_furniture.common.cloth.Cloth;
import net.to0pa.unusual_furniture.common.entity.TableItemEntity;
import net.to0pa.unusual_furniture.common.frost.Frost;
import net.to0pa.unusual_furniture.common.item.ClothItem;
import net.to0pa.unusual_furniture.common.item.FrostBagItem;
import net.to0pa.unusual_furniture.common.item.PlushItem;
import net.to0pa.unusual_furniture.common.item.TwoStepPlacementBlockItem;
import net.to0pa.unusual_furniture.common.reg.UFBlockTags;
import net.to0pa.unusual_furniture.common.reg.UFObjects;

//? if >=26.1 {
/*import net.to0pa.unusual_furniture.common.cloth.ClothData;
import net.to0pa.unusual_furniture.common.frost.FrostData;
import net.minecraft.server.level.ServerLevel;
*///?}
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

//? fabric {
//? if >=26.1 {
/*import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTabOutput;
*///?} else {
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroupEntries;
//?}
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
		// Only sneaking takes overlays off, frost first and then the cloth, so a plain right-click never removes them by accident
		if (player.isSecondaryUseActive() && Frost.tryScrape(player, level, hand, hitResult)) {
			return InteractionResult.sidedSuccess(level.isClientSide());
		}
		if (player.isSecondaryUseActive() && Cloth.tryTakeOff(player, level, hand, hitResult)) {
			return InteractionResult.sidedSuccess(level.isClientSide());
		}
		ItemStack held = player.getItemInHand(hand);
		Item heldItem = held.getItem();
		boolean holdingOverlayItem = (heldItem instanceof ClothItem && Cloth.canCover(block) && !Cloth.isCovered(level, blockPos))
				|| (heldItem instanceof FrostBagItem && Frost.canFrost(block) && !Frost.isFrosted(level, blockPos));
		boolean holdingPlacing = TwoStepPlacementBlockItem.isPlacing(held);
		if (block.is(UFBlockTags.SITTABLE_BLOCKS)
				&& !(block.getBlock() instanceof ISittableBlock)
				&& !player.isSecondaryUseActive()
				&& !player.isSpectator()
				&& !holdingOverlayItem
				&& !holdingPlacing) {
			if (level.isClientSide() || ISittableBlock.sitOn(level, blockPos, player)) {
				return InteractionResult.sidedSuccess(level.isClientSide());
			}
		}
		// Overlay items, plush items, and confirming a two-step placement handle their own right-click
		if (block.is(UFBlockTags.ALLOWS_PLACING_ITEMS)
				&& !player.isSecondaryUseActive()
				&& !player.isSpectator()
				&& !holdingOverlayItem
				&& !holdingPlacing
				&& !(heldItem instanceof PlushItem)) {
			if (TableItemEntity.tryPlace(level, player, hand, hitResult)) {
				return InteractionResult.sidedSuccess(level.isClientSide());
			}
		}
		return InteractionResult.PASS;
	}

	//? if >=26.1 {
	/*public static void migrateSavedData(ServerLevel level) {
		FrostData.migrateLegacyFile(level);
		ClothData.migrateLegacyFile(level);
	}
	*///?}

	public static void addToCreativeTab(
			//? fabric && >=26.1 {
			/*FabricCreativeModeTabOutput creativeTabEdit
			*///?} else if fabric {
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
		//? if >=26.1 {
		/*creativeTabEdit.insertBefore(Items.BRICK.getDefaultInstance(), UFObjects.SCREW.getDefaultInstance());
		*///?} else {
		creativeTabEdit.addBefore(Items.BRICK.getDefaultInstance(), UFObjects.SCREW.getDefaultInstance());
		//?}
		//?} neoforge {
		/*creativeTabEdit.insertBefore(Items.BRICK.getDefaultInstance(), UFObjects.SCREW.getDefaultInstance(), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
		*///?} forge {
		/*creativeTabEdit.getEntries().putBefore(Items.BRICK.getDefaultInstance(), UFObjects.SCREW.getDefaultInstance(), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
		*///?}
	}
}

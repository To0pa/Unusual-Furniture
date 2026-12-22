package net.toopa.unusual_furniture.forge;

//? forge {
/*import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.ToolActions;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.RegisterEvent;
import net.minecraftforge.registries.RegistryManager;

import net.toopa.unusual_furniture.UFEventHandler;
import net.toopa.unusual_furniture.UnusualFurniture;
import net.toopa.unusual_furniture.client.UnusualFurnitureClient;
import net.toopa.unusual_furniture.common.reg.*;

@Mod(UnusualFurniture.MOD_ID)
public class ForgeEntrypoint {

	@SuppressWarnings("removal")
	public ForgeEntrypoint() {
		IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
		ForgeCommonAbstraction.EVENT_BUS = modBus;
		for (var action : ForgeCommonAbstraction.instance().lateActions()) {
			action.accept(modBus);
		}
		if (FMLEnvironment.dist.isClient()) {
			UnusualFurnitureClient.initEarly();
			modBus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(UnusualFurnitureClient::init));
		}
		ForgeCommonAbstraction.instance().lateActions().clear();
		UnusualFurniture.init();

		modBus.addListener(ForgeEntrypoint::register);
		modBus.addListener(UFEventHandler::addToCreativeTab);

		MinecraftForge.EVENT_BUS.addListener(ForgeEntrypoint::onUseBlock);
		MinecraftForge.EVENT_BUS.addListener(ForgeEntrypoint::onToolModification);
	}

	@SuppressWarnings({"rawtypes", "unchecked"})
	private static void register(RegisterEvent event) {
		if (event.getRegistryKey().equals(Registries.BLOCK)) {
			UFObjects.setup();
			UFObjects.registerBlocks();
			UFRegistryAliases.addBlockAliases();
		}
		if (event.getRegistryKey().equals(Registries.ITEM)) {
			UFObjects.registerItems();
			UFRegistryAliases.addItemAliases();
		}
		if (event.getRegistryKey().equals(Registries.BLOCK_ENTITY_TYPE)) {
			UFBlockEntityTypes.init();
		}
		if (event.getRegistryKey().equals(Registries.CREATIVE_MODE_TAB)) {
			UFCreativeTabs.init();
		}
		if (event.getRegistryKey().equals(Registries.ENTITY_TYPE)) {
			UFEntityTypes.init();
		}
		if (event.getRegistryKey().equals(Registries.PARTICLE_TYPE)) {
			UFParticleTypes.init();
		}
		if (event.getRegistryKey().equals(Registries.SOUND_EVENT)) {
			UFSoundEvents.init();
		}
		var aliases = ForgeCommonAbstraction.PENDING_ALIASES.remove(event.getRegistryKey());
		if (aliases != null) {
			var registry = RegistryManager.ACTIVE.getRegistry((ResourceKey) event.getRegistryKey());
			aliases.forEach(registry::addAlias);
		}
	}

	private static void onUseBlock(PlayerInteractEvent.RightClickBlock event) {
		InteractionResult result = UFEventHandler.onBlockClick(event.getEntity(), event.getLevel(), event.getHand(), event.getHitVec());
		if (result == InteractionResult.PASS) {
			result = waxWithHoneycomb(event.getEntity(), event.getLevel(), event.getPos(), event.getItemStack());
		}
		if (result != InteractionResult.PASS) {
			// Like Fabric's UseBlockCallback: stop the block and the item from being used too
			event.setCanceled(true);
			event.setCancellationResult(result);
		}
	}

	/^* Vanilla's honeycomb only knows vanilla copper before data maps, so it is done here for the mod's waxables. *^/
	private static InteractionResult waxWithHoneycomb(Player player, Level level, BlockPos pos, ItemStack stack) {
		if (player.isSpectator() || !player.mayBuild() || !level.mayInteract(player, pos)) {
			return InteractionResult.PASS;
		}
		BlockState state = level.getBlockState(pos);
		Block waxed = ForgeCommonAbstraction.WAXABLES.get(state.getBlock());
		if (!stack.is(Items.HONEYCOMB) || waxed == null) {
			return InteractionResult.PASS;
		}
		if (player instanceof ServerPlayer serverPlayer) {
			CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(serverPlayer, pos, stack);
		}
		if (!player.getAbilities().instabuild) {
			stack.shrink(1);
		}
		BlockState waxedState = waxed.withPropertiesOf(state);
		level.setBlock(pos, waxedState, Block.UPDATE_ALL_IMMEDIATE);
		level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, waxedState));
		level.levelEvent(player, 3003, pos, 0);
		return InteractionResult.sidedSuccess(level.isClientSide);
	}

	/^* Axes scrape and unwax the mod's copper blocks. *^/
	private static void onToolModification(BlockEvent.BlockToolModificationEvent event) {
		Block block = event.getState().getBlock();
		Block previous = null;
		if (event.getToolAction() == ToolActions.AXE_SCRAPE) {
			previous = ForgeCommonAbstraction.OXIDIZABLES.inverse().get(block);
		} else if (event.getToolAction() == ToolActions.AXE_WAX_OFF) {
			previous = ForgeCommonAbstraction.WAXABLES.inverse().get(block);
		}
		if (previous != null) {
			event.setFinalState(previous.withPropertiesOf(event.getState()));
		}
	}
}
*///?}

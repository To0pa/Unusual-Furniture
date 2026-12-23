package net.to0pa.unusual_furniture.common.block.entity;

import net.to0pa.unusual_furniture.common.reg.UFBlockEntityTypes;

import net.minecraft.core.BlockPos;
//? if >=1.20.5 {
import net.minecraft.core.HolderLookup;
//?}
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
//? if >=26.1 {
/*import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
*///?}
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.ContainerOpenersCounter;
import net.minecraft.world.level.block.state.BlockState;
//? if <1.20.5 {
/*import net.minecraft.world.Container;
*///?}

public class DrawerBlockEntity extends BaseContainerBlockEntity {

	private static final int EVENT_SET_OPEN_COUNT = 1;

	private NonNullList<ItemStack> items = NonNullList.withSize(27, ItemStack.EMPTY);

	private final DrawerController drawerController = new DrawerController();

	private final ContainerOpenersCounter openersCounter = new ContainerOpenersCounter() {

		@Override
		protected void onOpen(Level level, BlockPos pos, BlockState state) {
			level.playSound(null, pos, SoundEvents.BARREL_OPEN, SoundSource.BLOCKS, 0.5F, 1.3F);
		}

		@Override
		protected void onClose(Level level, BlockPos pos, BlockState state) {
			level.playSound(null, pos, SoundEvents.BARREL_CLOSE, SoundSource.BLOCKS, 0.5F, 1.3F);
		}

		@Override
		protected void openerCountChanged(Level level, BlockPos pos, BlockState state, int oldCount, int newCount) {
			DrawerBlockEntity.this.signalOpenCount(level, pos, state, oldCount, newCount);
		}

		@Override
		//? if >=26.1 {
		/*public boolean isOwnContainer(Player player) {
		*///?} else {
		protected boolean isOwnContainer(Player player) {
		//?}
			if (!(player.containerMenu instanceof ChestMenu menu)) {
				return false;
			}

			return menu.getContainer() == DrawerBlockEntity.this;
		}
	};

	public DrawerBlockEntity(BlockPos pos, BlockState state) {
		super(UFBlockEntityTypes.DRAWER_BLOCK_ENTITY, pos, state);
	}

	@Override
	public int getContainerSize() {
		return 27;
	}

	@Override
	public Component getDefaultName() {
		return Component.translatable("gui.unusual_furniture.drawer_gui.label_inventory");
	}

	//? if >=1.20.5 {
	@Override
	//?}
	public NonNullList<ItemStack> getItems() {
		return items;
	}

	//? if >=1.20.5 {
	@Override
	//?}
	public void setItems(NonNullList<ItemStack> items) {
		this.items = items;
	}

	//? if >=26.1 {
	/*@Override
	public void loadAdditional(ValueInput input) {
		super.loadAdditional(input);

		this.items = NonNullList.withSize(getContainerSize(), ItemStack.EMPTY);
		ContainerHelper.loadAllItems(input, items);
	}

	@Override
	public void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		ContainerHelper.saveAllItems(output, items);
	}
	*///?} else if >=1.20.5 {
	@Override
	public void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);

		this.items = NonNullList.withSize(getContainerSize(), ItemStack.EMPTY);
		ContainerHelper.loadAllItems(tag, items, registries);
	}

	@Override
	public void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		ContainerHelper.saveAllItems(tag, items, registries);
	}
	//?} else {
	/*@Override
	public void load(CompoundTag tag) {
		super.load(tag);

		this.items = NonNullList.withSize(getContainerSize(), ItemStack.EMPTY);
		ContainerHelper.loadAllItems(tag, items);
	}

	@Override
	public void saveAdditional(CompoundTag tag) {
		super.saveAdditional(tag);
		ContainerHelper.saveAllItems(tag, items);
	}

	// Before 1.20.5 BaseContainerBlockEntity leaves the container methods to subclasses

	@Override
	public boolean isEmpty() {
		return items.stream().allMatch(ItemStack::isEmpty);
	}

	@Override
	public ItemStack getItem(int slot) {
		return items.get(slot);
	}

	@Override
	public ItemStack removeItem(int slot, int amount) {
		ItemStack removed = ContainerHelper.removeItem(items, slot, amount);
		if (!removed.isEmpty()) {
			setChanged();
		}
		return removed;
	}

	@Override
	public ItemStack removeItemNoUpdate(int slot) {
		return ContainerHelper.takeItem(items, slot);
	}

	@Override
	public void setItem(int slot, ItemStack stack) {
		items.set(slot, stack);
		if (stack.getCount() > getMaxStackSize()) {
			stack.setCount(getMaxStackSize());
		}
		setChanged();
	}

	@Override
	public boolean stillValid(Player player) {
		return Container.stillValidBlockEntity(this, player);
	}

	@Override
	public void clearContent() {
		items.clear();
	}
	*///?}

	//? if >=26.1 {
	/*@Override
	public void startOpen(ContainerUser user) {
		if (!remove && !user.getLivingEntity().isSpectator() && level != null) {
			openersCounter.incrementOpeners(user.getLivingEntity(), level, worldPosition, getBlockState(), user.getContainerInteractionRange());
		}
	}

	@Override
	public void stopOpen(ContainerUser user) {
		if (!remove && !user.getLivingEntity().isSpectator() && level != null) {
			openersCounter.decrementOpeners(user.getLivingEntity(), level, worldPosition, getBlockState());
		}
	}
	*///?} else {
	@Override
	public void startOpen(Player player) {
		if (!remove && !player.isSpectator() && level != null) {
			openersCounter.incrementOpeners(player, level, worldPosition, getBlockState());
		}
	}

	@Override
	public void stopOpen(Player player) {
		if (!remove && !player.isSpectator() && level != null) {
			openersCounter.decrementOpeners(player, level, worldPosition, getBlockState());
		}
	}
	//?}

	@Override
	public boolean triggerEvent(int id, int data) {
		if (id == EVENT_SET_OPEN_COUNT) {
			drawerController.shouldBeOpen(data > 0);
			return true;
		}

		return super.triggerEvent(id, data);
	}

	protected void signalOpenCount(Level level, BlockPos pos, BlockState state, int oldCount, int newCount) {
		level.blockEvent(pos, state.getBlock(), EVENT_SET_OPEN_COUNT, newCount);
	}

	public void recheckOpen() {
		if (!remove && level != null) {
			openersCounter.recheckOpeners(level, worldPosition, getBlockState());
		}
	}

	public float getOpenNess(float partialTicks) {
		return drawerController.getOpenness(partialTicks);
	}

	public static void drawerAnimateTick(Level level, BlockPos pos, BlockState state, DrawerBlockEntity drawer) {
		drawer.drawerController.tickDrawer();
	}

	@Override
	public AbstractContainerMenu createMenu(int id, Inventory inventory) {
		return ChestMenu.threeRows(id, inventory, this);
	}
}

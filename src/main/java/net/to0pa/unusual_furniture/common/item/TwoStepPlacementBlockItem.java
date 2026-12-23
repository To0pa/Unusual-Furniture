package net.to0pa.unusual_furniture.common.item;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import net.to0pa.unusual_furniture.common.block.ITwoStepPlaceableBlock;
import org.jspecify.annotations.Nullable;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
//? if >=1.20.5 {
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;
//?}
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
//? if <1.21.2 {
import net.minecraft.world.InteractionResultHolder;
//?}
//? if >=26.1 {
/*import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
*///?}
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

/**
 * Two-click placement: the first click places a {@link ITwoStepPlaceableBlock#PLACING} block for free,
 * the second confirms it and uses the items. Switching item or walking away cancels it.
 */
public abstract class TwoStepPlacementBlockItem extends UFBlockItem {

	public static final Component FINISH_HINT = Component.translatable("gui.unusual_furniture.placing.finish");
	/** So the placing click itself never counts as the confirmation. */
	private static final int CONFIRM_DELAY = 5;

	private static final String PENDING_TAG = "unusual_furniture:placing";
	private static final String POS_KEY = "pos";
	private static final String TIME_KEY = "time";
	private static final String DIM_KEY = "dim";

	public TwoStepPlacementBlockItem(Block block, Properties properties) {
		super(block, properties);
	}

	private static Optional<CompoundTag> getPendingTag(ItemStack stack) {
		//? if >=26.1 {
		/*CustomData data = stack.get(DataComponents.CUSTOM_DATA);
		return data == null ? Optional.empty() : data.copyTag().getCompound(PENDING_TAG);
		*///?} else if >=1.20.5 {
		CustomData data = stack.get(DataComponents.CUSTOM_DATA);
		if (data == null || !data.contains(PENDING_TAG)) {
			return Optional.empty();
		}
		return Optional.of(data.copyTag().getCompound(PENDING_TAG));
		//?} else {
		/*CompoundTag tag = stack.getTag();
		if (tag == null || !tag.contains(PENDING_TAG, Tag.TAG_COMPOUND)) {
			return Optional.empty();
		}
		return Optional.of(tag.getCompound(PENDING_TAG));
		*///?}
	}

	private static long getLong(CompoundTag pending, String key) {
		//? if >=26.1 {
		/*return pending.getLongOr(key, 0L);
		*///?} else {
		return pending.getLong(key);
		//?}
	}

	public static Optional<BlockPos> getPendingPos(ItemStack stack) {
		if (!(stack.getItem() instanceof TwoStepPlacementBlockItem)) return Optional.empty();
		return getPendingTag(stack).map(pending -> BlockPos.of(getLong(pending, POS_KEY)));
	}

	public static Optional<ResourceLocation> getPendingDimension(ItemStack stack) {
		if (!(stack.getItem() instanceof TwoStepPlacementBlockItem)) return Optional.empty();
		//? if >=26.1 {
		/*return getPendingTag(stack).flatMap(pending -> pending.getString(DIM_KEY)).map(ResourceLocation::tryParse);
		*///?} else {
		return getPendingTag(stack)
				.filter(pending -> pending.contains(DIM_KEY, Tag.TAG_STRING))
				.map(pending -> ResourceLocation.tryParse(pending.getString(DIM_KEY)));
		//?}
	}

	public static boolean isPlacing(ItemStack stack) {
		return getPendingPos(stack).isPresent();
	}

	public static boolean isPendingInLevel(ItemStack stack, Level level) {
		Optional<ResourceLocation> dim = getPendingDimension(stack);
		return dim.isEmpty() || dim.get().equals(level.dimension().location());
	}

	private static void setPending(ItemStack stack, Level level, BlockPos pos, long time) {
		CompoundTag pending = new CompoundTag();
		pending.putLong(POS_KEY, pos.asLong());
		pending.putLong(TIME_KEY, time);
		pending.putString(DIM_KEY, level.dimension().location().toString());
		//? if >=1.20.5 {
		CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.put(PENDING_TAG, pending));
		//?} else {
		/*stack.getOrCreateTag().put(PENDING_TAG, pending);
		*///?}
	}

	private static void clearPending(ItemStack stack) {
		//? if >=1.20.5 {
		CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.remove(PENDING_TAG));
		CustomData remaining = stack.get(DataComponents.CUSTOM_DATA);
		if (remaining != null && remaining.isEmpty()) {
			stack.remove(DataComponents.CUSTOM_DATA);
		}
		//?} else {
		/*stack.removeTagKey(PENDING_TAG);
		*///?}
	}

	/** Server tick while placing. */
	protected void whilePlacing(Level level, Entity entity, BlockPos origin) {
	}

	/** Server side; {@code direction} > 0 is scrolling up. */
	public void onScroll(ServerPlayer player, ItemStack stack, int direction) {
	}

	public boolean usesScroll() {
		return false;
	}

	public List<Component> getPlacingHints(Player player, ItemStack stack) {
		List<Component> hints = new ArrayList<>();
		hints.add(FINISH_HINT);
		Optional<BlockPos> pending = getPendingPos(stack);
		if (pending.isPresent() && isPendingInLevel(stack, player.level()) && player.level().isLoaded(pending.get())) {
			BlockPos origin = pending.get();
			int cost = getPlacingCost(player.level(), origin);
			int available = countAvailable(player);
			if (!player.getAbilities().instabuild && available < cost) {
				hints.add(Component.translatable("gui.unusual_furniture.placing.not_enough", cost, available).withStyle(ChatFormatting.RED));
			}
		}
		return hints;
	}

	protected int getPlacingCost(Level level, BlockPos origin) {
		return 1;
	}

	/** Distance at which the placement is cancelled. */
	public double getMaxPlacingDistance() {
		return 8.0;
	}

	public int countAvailable(Player player) {
		return player.getInventory().countItem(this);
	}

	/** Takes from the held stack first. */
	private void consumeItems(Player player, ItemStack stack, int cost) {
		if (player.getAbilities().instabuild) return;
		int fromHand = Math.min(cost, stack.getCount());
		stack.shrink(fromHand);
		int remaining = cost - fromHand;
		Inventory inventory = player.getInventory();
		for (int i = 0; i < inventory.getContainerSize() && remaining > 0; i++) {
			ItemStack other = inventory.getItem(i);
			if (other != stack && other.is(this)) {
				int taken = Math.min(remaining, other.getCount());
				other.shrink(taken);
				remaining -= taken;
			}
		}
	}

	protected List<BlockPos> getPlacingParts(Level level, BlockPos origin) {
		return List.of(origin);
	}

	protected boolean isPlacingBlock(BlockState state) {
		return state.is(getBlock()) && ITwoStepPlaceableBlock.isPlacing(state);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		if (isPlacing(context.getItemInHand())) {
			return confirm(context.getLevel(), context.getPlayer(), context.getItemInHand());
		}
		return super.useOn(context);
	}

	@Override
	//? if >=1.21.2 {
	/*public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (isPlacing(stack)) {
			return confirm(level, player, stack);
		}
	*///?} else {
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (isPlacing(stack)) {
			return new InteractionResultHolder<>(confirm(level, player, stack), stack);
		}
	//?}
		return super.use(level, player, hand);
	}

	@Override
	protected @Nullable BlockState getPlacementState(BlockPlaceContext context) {
		BlockState state = super.getPlacementState(context);
		if (state == null) {
			return null;
		}
		return context.getPlayer() != null ? state.setValue(ITwoStepPlaceableBlock.PLACING, true) : state;
	}

	@Override
	public InteractionResult place(BlockPlaceContext context) {
		Player player = context.getPlayer();
		ItemStack stack = context.getItemInHand();
		int count = stack.getCount();
		InteractionResult result = super.place(context);
		if (result.consumesAction() && player != null) {
			// The item is only used once the placement is confirmed
			stack.setCount(count);
			if (!context.getLevel().isClientSide()) {
				setPending(stack, context.getLevel(), context.getClickedPos(), context.getLevel().getGameTime());
			}
		}
		return result;
	}

	@Override
	//? if >=26.1 {
	/*public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, @Nullable EquipmentSlot slot) {
		super.inventoryTick(stack, level, entity, slot);
	*///?} else {
	public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
		super.inventoryTick(stack, level, entity, slot, selected);
	//?}
		if (level.isClientSide()) return;

		Optional<BlockPos> pending = getPendingPos(stack);
		if (pending.isEmpty()) return;
		if (!isPendingInLevel(stack, level)) {
			// Player changed dimension: clear stale NBT without touching blocks in the new dimension
			clearPending(stack);
			return;
		}
		BlockPos origin = pending.get();
		if (!level.isLoaded(origin)) {
			clearPending(stack);
			return;
		}

		if (!isPlacingBlock(level.getBlockState(origin))) {
			// The block was broken or replaced meanwhile
			clearPending(stack);
			return;
		}

		boolean held = entity instanceof Player player
				&& (player.getMainHandItem() == stack || player.getOffhandItem() == stack);
		if (!held || entity.distanceToSqr(origin.getCenter()) > getMaxPlacingDistance() * getMaxPlacingDistance()) {
			cancel(level, origin, stack);
			return;
		}

		whilePlacing(level, entity, origin);
	}

	private InteractionResult confirm(Level level, @Nullable Player player, ItemStack stack) {
		if (level.isClientSide()) return InteractionResult.SUCCESS;

		Optional<CompoundTag> stored = getPendingTag(stack);
		if (stored.isEmpty()) return InteractionResult.PASS;
		if (!isPendingInLevel(stack, level)) {
			clearPending(stack);
			return InteractionResult.PASS;
		}
		CompoundTag pending = stored.get();
		if (level.getGameTime() - getLong(pending, TIME_KEY) < CONFIRM_DELAY) return InteractionResult.CONSUME;

		BlockPos origin = BlockPos.of(getLong(pending, POS_KEY));
		if (!level.isLoaded(origin) || !isPlacingBlock(level.getBlockState(origin))) {
			clearPending(stack);
			return InteractionResult.PASS;
		}
		double maxDist = getMaxPlacingDistance();
		if (player != null && (player.isSpectator()
				|| !player.mayBuild()
				|| !level.mayInteract(player, origin)
				|| player.distanceToSqr(origin.getCenter()) > maxDist * maxDist)) {
			return InteractionResult.FAIL;
		}

		int cost = getPlacingCost(level, origin);
		if (player != null && !player.getAbilities().instabuild && countAvailable(player) < cost) {
			// Not enough items: keep placing, the hint says why
			return InteractionResult.FAIL;
		}
		clearPending(stack);

		for (BlockPos part : getPlacingParts(level, origin)) {
			BlockState state = level.getBlockState(part);
			if (isPlacingBlock(state)) {
				// Only PLACING changes, so neighbours need no update
				level.setBlock(part, state.setValue(ITwoStepPlaceableBlock.PLACING, false), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
			}
		}

		BlockState placed = level.getBlockState(origin);
		SoundType sound = placed.getSoundType();
		level.playSound(null, origin, sound.getPlaceSound(), SoundSource.BLOCKS, (sound.getVolume() + 1.0F) / 2.0F, sound.getPitch() * 0.8F);
		level.gameEvent(GameEvent.BLOCK_PLACE, origin, GameEvent.Context.of(player, placed));
		if (player != null) {
			consumeItems(player, stack, cost);
		} else {
			stack.shrink(cost);
		}
		return InteractionResult.CONSUME;
	}

	private void cancel(Level level, BlockPos origin, ItemStack stack) {
		clearPending(stack);
		List<BlockPos> parts = getPlacingParts(level, origin);
		for (int i = parts.size() - 1; i >= 0; i--) {
			BlockPos part = parts.get(i);
			if (isPlacingBlock(level.getBlockState(part))) {
				level.setBlock(part, level.getFluidState(part).createLegacyBlock(), Block.UPDATE_ALL);
			}
		}
	}
}

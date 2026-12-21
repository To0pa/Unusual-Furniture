package net.toopa.unusual_furniture.common.entity;

import net.toopa.unusual_furniture.common.reg.UFBlockTags;
import net.toopa.unusual_furniture.common.reg.UFEntityTypes;
import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * An item laid flat on a table, drawn like in an item frame. Tables have no block entity:
 * only the items placed on them exist, one small entity each, that never moves and is not synced while still.
 * Clicking it gives the item back; it pops off when the block under it goes.
 */
public class TableItemEntity extends Entity {

	/** Ticks of the slide into place after placing. */
	public static final int SLIDE_TICKS = 4;
	/** How far the item slides, in blocks, along the look of the player who placed it. */
	public static final float SLIDE_DISTANCE = 0.12F;

	private static final EntityDataAccessor<ItemStack> DATA_ITEM = SynchedEntityData.defineId(TableItemEntity.class, EntityDataSerializers.ITEM_STACK);
	private static final EntityDataAccessor<Float> DATA_YAW = SynchedEntityData.defineId(TableItemEntity.class, EntityDataSerializers.FLOAT);
	/** Only right after placing, never saved: loaded items do not slide. */
	private static final EntityDataAccessor<Boolean> DATA_SLIDING = SynchedEntityData.defineId(TableItemEntity.class, EntityDataSerializers.BOOLEAN);

	private static final String TAG_ITEM = "Item";
	private static final String TAG_YAW = "Yaw";
	private static final int SUPPORT_CHECK_INTERVAL = 10;

	public TableItemEntity(EntityType<? extends TableItemEntity> type, Level level) {
		super(type, level);
	}

	public TableItemEntity(Level level, Vec3 pos, ItemStack item, float yaw) {
		this(UFEntityTypes.TABLE_ITEM, level);
		setPos(pos);
		setItem(item);
		setYaw(yaw);
		entityData.set(DATA_SLIDING, true);
	}

	/* --------------------------------------------------------------------- */
	/* Placement, called by the tables                                       */
	/* --------------------------------------------------------------------- */

	/**
	 * Lays one of the held item where the top of a block was clicked, turned to the player's look.
	 * Used for blocks in {@link UFBlockTags#ALLOWS_PLACING_ITEMS}.
	 */
	public static boolean tryPlace(Level level, Player player, InteractionHand hand, BlockHitResult hit) {
		ItemStack stack = player.getItemInHand(hand);
		if (stack.isEmpty() || hit.getDirection() != Direction.UP || !level.mayInteract(player, hit.getBlockPos())) {
			return false;
		}
		if (!level.isClientSide) {
			Vec3 at = hit.getLocation();
			TableItemEntity entity = new TableItemEntity(level, at, stack, player.getYRot());
			level.addFreshEntity(entity);
			entity.playSound(SoundEvents.ITEM_FRAME_ADD_ITEM, 1.0F, 1.0F);
			level.gameEvent(player, GameEvent.ENTITY_PLACE, at);
			if (!player.getAbilities().instabuild) {
				stack.shrink(1);
			}
		}
		return true;
	}

	/* --------------------------------------------------------------------- */
	/* Data                                                                  */
	/* --------------------------------------------------------------------- */

	//? if >=1.20.5 {
	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		builder.define(DATA_ITEM, ItemStack.EMPTY);
		builder.define(DATA_YAW, 0.0F);
		builder.define(DATA_SLIDING, false);
	}
	//?} else {
	/*@Override
	protected void defineSynchedData() {
		this.entityData.define(DATA_ITEM, ItemStack.EMPTY);
		this.entityData.define(DATA_YAW, 0.0F);
		this.entityData.define(DATA_SLIDING, false);
	}
	*///?}

	public ItemStack getItem() {
		return entityData.get(DATA_ITEM);
	}

	public void setItem(ItemStack stack) {
		entityData.set(DATA_ITEM, stack.copyWithCount(1));
	}

	/** Yaw of the player who placed it: the top of the item points the way they looked. */
	public float getYaw() {
		return entityData.get(DATA_YAW);
	}

	public void setYaw(float yaw) {
		entityData.set(DATA_YAW, Mth.wrapDegrees(yaw));
	}

	public boolean isSliding() {
		return entityData.get(DATA_SLIDING);
	}

	@Override
	protected void readAdditionalSaveData(CompoundTag tag) {
		if (tag.contains(TAG_ITEM)) {
			//? if >=1.20.5 {
			setItem(ItemStack.parse(registryAccess(), tag.getCompound(TAG_ITEM)).orElse(ItemStack.EMPTY));
			//?} else {
			/*setItem(ItemStack.of(tag.getCompound(TAG_ITEM)));
			*///?}
		}
		setYaw(tag.getFloat(TAG_YAW));
	}

	@Override
	protected void addAdditionalSaveData(CompoundTag tag) {
		if (!getItem().isEmpty()) {
			//? if >=1.20.5 {
			tag.put(TAG_ITEM, getItem().save(registryAccess()));
			//?} else {
			/*tag.put(TAG_ITEM, getItem().save(new CompoundTag()));
			*///?}
		}
		tag.putFloat(TAG_YAW, getYaw());
	}

	/* --------------------------------------------------------------------- */
	/* Behaviour                                                             */
	/* --------------------------------------------------------------------- */

	@Override
	public void tick() {
		super.tick();
		if (level().isClientSide) {
			return;
		}
		if (getItem().isEmpty()) {
			discard();
			return;
		}
		if (tickCount > SLIDE_TICKS && isSliding()) {
			// So that players coming near later do not see it slide
			entityData.set(DATA_SLIDING, false);
		}
		if (tickCount % SUPPORT_CHECK_INTERVAL == 0 && !isSupported()) {
			dropItem(null);
		}
	}

	/** Whether the block under the item still allows placing items. */
	public boolean isSupported() {
		BlockState below = level().getBlockState(BlockPos.containing(getX(), getY() - 1.0E-3, getZ()));
		return below.is(UFBlockTags.ALLOWS_PLACING_ITEMS);
	}

	@Override
	public InteractionResult interact(Player player, InteractionHand hand) {
		if (!level().isClientSide) {
			takeItem(player);
		}
		return InteractionResult.sidedSuccess(level().isClientSide);
	}

	@Override
	public boolean skipAttackInteraction(Entity attacker) {
		if (attacker instanceof Player player) {
			if (level().mayInteract(player, blockPosition()) && !level().isClientSide) {
				takeItem(player);
			}
			return true;
		}
		return false;
	}

	@Override
	public boolean hurt(DamageSource source, float amount) {
		if (isInvulnerableTo(source)) {
			return false;
		}
		if (!level().isClientSide && !isRemoved()) {
			dropItem(source.getEntity());
		}
		return true;
	}

	/** Gives the item back to the player, or drops it if their inventory is full. */
	private void takeItem(Player player) {
		if (isRemoved()) {
			return;
		}
		ItemStack item = getItem().copy();
		playSound(SoundEvents.ITEM_FRAME_REMOVE_ITEM, 1.0F, 1.0F);
		gameEvent(GameEvent.ENTITY_INTERACT, player);
		discard();
		if (!player.getInventory().add(item)) {
			player.drop(item, false);
		}
	}

	/** Removes it, dropping the item on the ground. */
	public void dropItem(@Nullable Entity breaker) {
		if (isRemoved()) {
			return;
		}
		playSound(SoundEvents.ITEM_FRAME_REMOVE_ITEM, 1.0F, 1.0F);
		spawnAtLocation(getItem().copy(), 0.1F);
		gameEvent(GameEvent.ENTITY_DIE, breaker);
		discard();
	}

	@Override
	public ItemStack getPickResult() {
		return getItem().copy();
	}

	@Override
	public boolean isPickable() {
		return !isRemoved();
	}

	@Override
	public boolean canBeCollidedWith() {
		return false;
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	public void push(double x, double y, double z) {
	}

	@Override
	public boolean isAttackable() {
		return true;
	}
}

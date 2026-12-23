package net.to0pa.unusual_furniture.common.entity;

import net.to0pa.unusual_furniture.common.reg.UFBlockTags;
import net.to0pa.unusual_furniture.common.reg.UFEntityTypes;
import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
//? if >=26.1 {
/*import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
*///?} else {
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
//?}
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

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
		BlockPos pos = hit.getBlockPos();
		if (stack.isEmpty() || hit.getDirection() != Direction.UP || player.isSpectator() || !player.mayBuild() || !level.mayInteract(player, pos)) {
			return false;
		}
		if (!level.isClientSide()) {
			Vec3 raw = hit.getLocation();
			double edgeInset = 1.0E-3;
			Vec3 at = new Vec3(
					Mth.clamp(raw.x, pos.getX() + edgeInset, pos.getX() + 1.0 - edgeInset),
					raw.y,
					Mth.clamp(raw.z, pos.getZ() + edgeInset, pos.getZ() + 1.0 - edgeInset));
			TableItemEntity entity = new TableItemEntity(level, at, stack, player.getYRot());
			if (!level.addFreshEntity(entity)) {
				return false;
			}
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
		entityData.set(DATA_YAW, Float.isFinite(yaw) ? Mth.wrapDegrees(yaw) : 0.0F);
	}

	public boolean isSliding() {
		return entityData.get(DATA_SLIDING);
	}

	//? if >=26.1 {
	/*@Override
	protected void readAdditionalSaveData(ValueInput input) {
		input.read(TAG_ITEM, ItemStack.CODEC).ifPresent(this::setItem);
		setYaw(input.getFloatOr(TAG_YAW, 0.0F));
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		if (!getItem().isEmpty()) {
			output.store(TAG_ITEM, ItemStack.CODEC, getItem());
		}
		output.putFloat(TAG_YAW, getYaw());
	}
	*///?} else {
	@Override
	protected void readAdditionalSaveData(CompoundTag tag) {
		if (tag.contains(TAG_ITEM, Tag.TAG_COMPOUND)) {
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
	//?}

	/* --------------------------------------------------------------------- */
	/* Behaviour                                                             */
	/* --------------------------------------------------------------------- */

	@Override
	public void tick() {
		super.tick();
		if (level().isClientSide()) {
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

	/** Whether the block under the item still allows placing items and has a surface there. */
	public boolean isSupported() {
		BlockPos supportPos = BlockPos.containing(getX(), getY() - 1.0E-3, getZ());
		if (!level().isLoaded(supportPos)) {
			return true;
		}
		BlockState below = level().getBlockState(supportPos);
		if (!below.is(UFBlockTags.ALLOWS_PLACING_ITEMS)) {
			return false;
		}
		VoxelShape shape = below.getShape(level(), supportPos);
		if (shape.isEmpty()) {
			return false;
		}
		AABB probe = new AABB(getX() - 0.05, getY() - 0.05, getZ() - 0.05, getX() + 0.05, getY() + 0.01, getZ() + 0.05)
				.move(-supportPos.getX(), -supportPos.getY(), -supportPos.getZ());
		for (AABB box : shape.toAabbs()) {
			if (box.intersects(probe)) {
				return true;
			}
		}
		return false;
	}

	@Override
	public InteractionResult interact(Player player, InteractionHand hand) {
		if (player.isSpectator() || !player.mayBuild() || !level().mayInteract(player, blockPosition())) {
			return InteractionResult.PASS;
		}
		if (!level().isClientSide()) {
			takeItem(player);
		}
		return InteractionResult.sidedSuccess(level().isClientSide());
	}

	@Override
	public boolean skipAttackInteraction(Entity attacker) {
		if (attacker instanceof Player player) {
			if (!player.isSpectator() && player.mayBuild() && level().mayInteract(player, blockPosition()) && !level().isClientSide()) {
				if (player.getAbilities().instabuild) {
					dropItem(player);
				} else {
					takeItem(player);
				}
			}
			return true;
		}
		return false;
	}

	//? if >=26.1 {
	/*@Override
	public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
		return !isInvulnerableToBase(source) && onHurt(source);
	}

	@Override
	public boolean hurtClient(DamageSource source) {
		return !isInvulnerableToBase(source) && onHurt(source);
	}
	*///?} else {
	@Override
	public boolean hurt(DamageSource source, float amount) {
		return !isInvulnerableTo(source) && onHurt(source);
	}
	//?}

	private boolean onHurt(DamageSource source) {
		if (source.getEntity() instanceof Player player
				&& (player.isSpectator() || !player.mayBuild() || !level().mayInteract(player, blockPosition()))) {
			return false;
		}
		if (!level().isClientSide() && !isRemoved()) {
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

	/** Removes it, dropping the item on the ground unless broken in creative mode. */
	public void dropItem(@Nullable Entity breaker) {
		if (isRemoved()) {
			return;
		}
		ItemStack drop = getItem().copy();
		playSound(SoundEvents.ITEM_FRAME_REMOVE_ITEM, 1.0F, 1.0F);
		discard();
		boolean creative = breaker instanceof Player player && player.getAbilities().instabuild;
		if (!creative && level() instanceof ServerLevel serverLevel && serverLevel.getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
			spawnAtLocation(drop, 0.1F);
		}
		gameEvent(GameEvent.ENTITY_DIE, breaker);
	}

	@Override
	public PushReaction getPistonPushReaction() {
		return PushReaction.IGNORE;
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

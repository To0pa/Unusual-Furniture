package net.to0pa.unusual_furniture.common.entity;

import java.util.OptionalDouble;

import net.to0pa.unusual_furniture.common.reg.UFEntityTypes;
import net.to0pa.unusual_furniture.common.reg.UFSoundEvents;
import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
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
import net.minecraft.sounds.SoundSource;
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
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A plush placed in the world. Like a cushion, it sits on top of whatever is below it, at any height,
 * has no collision and pops off as an item when what holds it is removed.
 * Its look comes from the plush item it holds, so every plush shares this entity.
 */
public class PlushEntity extends Entity {

	/** Number of steps in a full turn, like signs and heads. */
	public static final int ROTATIONS = 16;

	private static final EntityDataAccessor<ItemStack> DATA_ITEM = SynchedEntityData.defineId(PlushEntity.class, EntityDataSerializers.ITEM_STACK);
	private static final EntityDataAccessor<Integer> DATA_ROTATION = SynchedEntityData.defineId(PlushEntity.class, EntityDataSerializers.INT);

	private static final String TAG_ITEM = "Item";
	private static final String TAG_ROTATION = "PlushRotation";
	private static final String LEGACY_TAG_ROTATION = "Rotation";
	private static final int SUPPORT_CHECK_INTERVAL = 10;

	public PlushEntity(EntityType<? extends PlushEntity> type, Level level) {
		super(type, level);
	}

	public PlushEntity(Level level, double x, double y, double z, ItemStack item, int rotation) {
		this(UFEntityTypes.PLUSH, level);
		setPos(x, y, z);
		setItem(item);
		setRotation(rotation);
	}

	/* --------------------------------------------------------------------- */
	/* Placement                                                             */
	/* --------------------------------------------------------------------- */

	/** The rotation step that makes a plush face a player looking with this yaw. */
	public static int rotationFromYaw(float yaw) {
		return Mth.floor(yaw * ROTATIONS / 360.0F + 0.5F) & (ROTATIONS - 1);
	}

	/** The rotation step matching the facing of a plush block. */
	public static int rotationFromFacing(Direction facing) {
		return ((facing.get2DDataValue() + 2) % 4) * (ROTATIONS / 4);
	}

	/**
	 * The height a plush placed in the column of {@code pos} would sit at: the top of the block there,
	 * or of the block below when it is empty. Empty if nothing can hold it.
	 */
	public static OptionalDouble findSurface(Level level, BlockPos pos) {
		double cx = pos.getX() + 0.5;
		double cz = pos.getZ() + 0.5;

		// The top of the block at the centre of the column, so plushes sit on slabs, tables, sofas...
		OptionalDouble atPos = surfaceHeight(level, pos, cx, cz);
		if (atPos.isPresent()) {
			return atPos;
		}
		return surfaceHeight(level, pos.below(), cx, cz);
	}

	private static OptionalDouble surfaceHeight(Level level, BlockPos column, double cx, double cz) {
		BlockState state = level.getBlockState(column);
		VoxelShape shape = state.getCollisionShape(level, column);
		if (shape.isEmpty()) {
			return OptionalDouble.empty();
		}
		double top = column.getY() + shape.max(Direction.Axis.Y);
		BlockHitResult hit = shape.clip(new Vec3(cx, top + 1.0E-4, cz), new Vec3(cx, column.getY() - 1.0E-4, cz), column);
		if (hit != null && hit.getType() != HitResult.Type.MISS) {
			return OptionalDouble.of(hit.getLocation().y);
		}
		return OptionalDouble.empty();
	}

	/** Whether a plush can stand at this position. Like cushions, it may overlap blocks, but not another plush. */
	public static boolean canStandAt(Level level, EntityType<?> type, double x, double y, double z) {
		AABB box = type.getDimensions().makeBoundingBox(x, y, z).deflate(1.0E-3);
		return level.getEntitiesOfClass(PlushEntity.class, box).isEmpty();
	}

	/* --------------------------------------------------------------------- */
	/* Data                                                                  */
	/* --------------------------------------------------------------------- */

	//? if >=1.20.5 {
	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		builder.define(DATA_ITEM, ItemStack.EMPTY);
		builder.define(DATA_ROTATION, 0);
	}
	//?} else {
	/*@Override
	protected void defineSynchedData() {
		this.entityData.define(DATA_ITEM, ItemStack.EMPTY);
		this.entityData.define(DATA_ROTATION, 0);
	}
	*///?}

	public ItemStack getItem() {
		return entityData.get(DATA_ITEM);
	}

	public void setItem(ItemStack stack) {
		entityData.set(DATA_ITEM, stack.copyWithCount(1));
	}

	public int getRotation() {
		return entityData.get(DATA_ROTATION);
	}

	public void setRotation(int rotation) {
		entityData.set(DATA_ROTATION, Math.floorMod(rotation, ROTATIONS));
	}

	/** The rotation in degrees, clockwise seen from above, like block state rotations. */
	public float getRotationDegrees() {
		return getRotation() * 360.0F / ROTATIONS;
	}

	//? if >=26.1 {
	/*@Override
	protected void readAdditionalSaveData(ValueInput input) {
		input.read(TAG_ITEM, ItemStack.CODEC).ifPresent(this::setItem);
		input.getInt(TAG_ROTATION).or(() -> input.getInt(LEGACY_TAG_ROTATION)).ifPresent(this::setRotation);
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		if (!getItem().isEmpty()) {
			output.store(TAG_ITEM, ItemStack.CODEC, getItem());
		}
		output.putInt(TAG_ROTATION, getRotation());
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
		if (tag.contains(TAG_ROTATION, Tag.TAG_INT)) {
			setRotation(tag.getInt(TAG_ROTATION));
		} else if (tag.contains(LEGACY_TAG_ROTATION, Tag.TAG_INT)) {
			setRotation(tag.getInt(LEGACY_TAG_ROTATION));
		}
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
		tag.putInt(TAG_ROTATION, getRotation());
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
		if (tickCount % SUPPORT_CHECK_INTERVAL == 0 && !isSupported()) {
			breakPlush(null);
		}
	}

	/** Whether there is still a block supporting the plush. */
	public boolean isSupported() {
		if (!level().isLoaded(blockPosition())) {
			return true;
		}
		AABB below = new AABB(getX() - 0.25, getY() - 0.0625, getZ() - 0.25, getX() + 0.25, getY() - 1.0E-3, getZ() + 0.25);
		return level().getBlockCollisions(this, below).iterator().hasNext();
	}

	@Override
	public InteractionResult interact(Player player, InteractionHand hand) {
		if (player.isSpectator()) {
			return InteractionResult.PASS;
		}
		if (player.isSecondaryUseActive()) {
			if (!player.mayBuild() || !level().mayInteract(player, blockPosition())) {
				return InteractionResult.PASS;
			}
			// Sneak + right-click turns it a step
			if (!level().isClientSide()) {
				setRotation(getRotation() + 1);
				playSound(SoundEvents.WOOL_HIT, 0.5F, 1.2F);
			}
			return InteractionResult.sidedSuccess(level().isClientSide());
		}

		// Same as the plush blocks: squeak and hearts
		if (level() instanceof ServerLevel serverLevel) {
			serverLevel.playSound(null, getX(), getY(), getZ(), UFSoundEvents.SQUEAK, SoundSource.NEUTRAL, 0.2F, 1.0F);
			serverLevel.sendParticles(ParticleTypes.HEART, getX(), getY() + 1.0, getZ(), 2, 0.2, 0.2, 0.2, 1.0F);
		}
		return InteractionResult.sidedSuccess(level().isClientSide());
	}

	@Override
	public boolean skipAttackInteraction(Entity attacker) {
		if (attacker instanceof Player player) {
			return player.isSpectator()
					|| !player.mayBuild()
					|| !level().mayInteract(player, blockPosition())
					//? if >=26.1 {
					/*|| hurtOrSimulate(damageSources().playerAttack(player), 0.0F);
					*///?} else {
					|| hurt(damageSources().playerAttack(player), 0.0F);
					//?}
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
			markHurt();
			breakPlush(source.getEntity());
		}
		return true;
	}

	/** Removes the plush, dropping its item unless broken by a player in creative mode. */
	public void breakPlush(@Nullable Entity breaker) {
		if (isRemoved()) {
			return;
		}
		ItemStack drop = getItem().copy();
		playSound(SoundEvents.WOOL_BREAK, 1.0F, 1.0F);
		discard();
		boolean creative = breaker instanceof Player player && player.getAbilities().instabuild;
		if (!creative && level() instanceof ServerLevel serverLevel && serverLevel.getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
			spawnAtLocation(drop);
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

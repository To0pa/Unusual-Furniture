package net.to0pa.unusual_furniture.common.entity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.to0pa.unusual_furniture.common.block.ISittableBlock;
import net.to0pa.unusual_furniture.common.reg.UFBlockTags;
import net.to0pa.unusual_furniture.common.reg.UFEntityTypes;
import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
//? if >=26.1 {
/*import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
*///?} else {
import net.minecraft.nbt.CompoundTag;
//?}
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.entity.EntityInLevelCallback;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
//? if <1.20.5 {
/*import net.minecraft.world.entity.Pose;
*///?}

public class SeatEntity extends Entity {

	private static final AABB DEFAULT_SHAPE = new AABB(0, 0, 0, 1, 0.5, 1);
	private static final Map<ResourceKey<Level>, Map<BlockPos, UUID>> SITTING_POSITIONS = new HashMap<>();

	private @Nullable AABB shape;
	private @Nullable ResourceKey<Level> reservedDimension;
	private @Nullable BlockPos reservedPos;
	private boolean canRotate;
	private int emptyTicks = 0;

	public SeatEntity(EntityType<? extends Entity> type, Level world) {
		super(type, world);
		this.shape = DEFAULT_SHAPE;
	}

	public SeatEntity(Level world, AABB shape) {
		super(UFEntityTypes.SEAT, world);
		this.shape = copyBox(shape);
	}

	public static SeatEntity of(Level world, BlockPos pos, @Nullable Direction dir) {
		BlockState state = world.getBlockState(pos);
		AABB shape = DEFAULT_SHAPE;
		if (state.getBlock() instanceof ISittableBlock seat) {
			shape = seat.getSeatSize(state);
		}

		SeatEntity entity = new SeatEntity(world, shape);
		if (dir != null) {
			entity.setYRot(dir.toYRot());
		} else {
			entity.canRotate = true;
		}

		entity.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
		return entity;
	}

	private static AABB copyBox(AABB box) {
		return new AABB(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ);
	}

	public static boolean isSeatOccupied(Level level, BlockPos pos) {
		if (!(level instanceof ServerLevel serverLevel)) {
			return false;
		}
		Map<BlockPos, UUID> positions = SITTING_POSITIONS.get(serverLevel.dimension());
		if (positions == null) {
			return false;
		}

		UUID uuid = positions.get(pos);
		if (uuid == null) {
			return false;
		}

		Entity entity = serverLevel.getEntity(uuid);
		if (entity instanceof SeatEntity seat && !seat.isRemoved()) {
			return true;
		}

		positions.remove(pos, uuid);
		if (positions.isEmpty()) {
			SITTING_POSITIONS.remove(serverLevel.dimension(), positions);
		}
		return false;
	}

	public static void reserveSeat(Level level, BlockPos pos, SeatEntity seat) {
		if (!(level instanceof ServerLevel serverLevel)) {
			return;
		}
		BlockPos immutablePos = pos.immutable();
		SITTING_POSITIONS.computeIfAbsent(serverLevel.dimension(), key -> new HashMap<>())
				.put(immutablePos, seat.getUUID());
		seat.reservedDimension = serverLevel.dimension();
		seat.reservedPos = immutablePos;
	}

	private void releaseSeatPosition() {
		if (reservedDimension == null || reservedPos == null) {
			return;
		}

		Map<BlockPos, UUID> positions = SITTING_POSITIONS.get(reservedDimension);
		if (positions != null) {
			positions.remove(reservedPos, getUUID());
			if (positions.isEmpty()) {
				SITTING_POSITIONS.remove(reservedDimension, positions);
			}
		}

		reservedDimension = null;
		reservedPos = null;
	}

	//? if >=1.21 {
	@Override
	public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity tracker) {
		return new ClientboundAddEntityPacket(this, tracker, canRotate ? 1 : 0);
	}
	//?} else {
	/*@Override
	public Packet<ClientGamePacketListener> getAddEntityPacket() {
		return new ClientboundAddEntityPacket(this, canRotate ? 1 : 0);
	}
	*///?}

	@Override
	public void recreateFromPacket(ClientboundAddEntityPacket packet) {
		super.recreateFromPacket(packet);
		this.canRotate = packet.getData() == 1;
	}

	@Override
	public boolean isInvulnerable() {
		return true;
	}

	@Override
	public boolean shouldRender(double x, double y, double z) {
		return false;
	}

	@Override
	public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
		Direction facing = this.getDirection();
		BlockPos seatPos = this.blockPosition();
		Vec3 seatCenter = this.position();
		Direction[] offsets = {facing, facing.getClockWise(), facing.getCounterClockWise(), facing.getOpposite()};

		for (Direction offset : offsets) {
			BlockPos targetPos = seatPos.relative(offset);
			Vec3 dismountPos = DismountHelper.findSafeDismountLocation(
					passenger.getType(),
					this.level(),
					targetPos,
					false
			);

			if (dismountPos != null && dismountPos.distanceToSqr(seatCenter) <= 9.0) {
				return dismountPos;
			}
		}

		return this.position().add(0.0, 1.0, 0.0);
	}

	@Override
	public void tick() {
		super.tick();

		if (!level().isClientSide()) {
			if (getPassengers().isEmpty()) {
				emptyTicks++;
			} else {
				emptyTicks = 0;
			}

			if (emptyTicks > 5) {
				removeSeat();
				return;
			}

			var blockState = level().getBlockState(blockPosition());
			if (!(blockState.getBlock() instanceof ISittableBlock || blockState.is(UFBlockTags.SITTABLE_BLOCKS))) {
				removeSeat();
			}
		}
	}

	public void removeSeat() {
		discard();
	}

	@Override
	public void remove(Entity.RemovalReason reason) {
		releaseSeatPosition();
		super.remove(reason);
	}

	//? if >=26.1 {
	/*@Override
	protected AABB makeBoundingBox(Vec3 position) {
		return shape == null ? super.makeBoundingBox(position) : shape.move(BlockPos.containing(position));
	}
	*///?} else {
	@Override
	protected AABB makeBoundingBox() {
		return shape == null ? super.makeBoundingBox() : shape.move(blockPosition());
	}
	//?}

	//? if >=1.20.5 {
	@Override
	protected Vec3 getPassengerAttachmentPoint(Entity entity, EntityDimensions dims, float partialTick) {
		if (shape == null) return super.getPassengerAttachmentPoint(entity, dims, partialTick);
		return new Vec3(0, (float) (shape.getYsize() * 0.75) + 0.2f, 0);
	}
	//?} else {
	/*@Override
	public double getPassengersRidingOffset() {
		if (shape == null) return super.getPassengersRidingOffset();
		// Same height as the attachment point above: players sit 0.25 lower here (0.35 riding offset instead of 0.6)
		return shape.getYsize() * 0.75 + 0.2 - 0.25;
	}

	@Override
	protected float getEyeHeight(Pose pose, EntityDimensions dims) {
		return 0.5f;
	}
	*///?}

	protected void clampRotation(Entity entity) {
		entity.setYBodyRot(getYRot());
		float diff = Mth.wrapDegrees(entity.getYRot() - getYRot());
		float clamped = Mth.clamp(diff, -105.0f, 105.0f);
		entity.yRotO += clamped - diff;
		entity.setYRot(entity.getYRot() + clamped - diff);
		entity.setYHeadRot(entity.getYRot());
	}

	@Override
	public void onPassengerTurned(Entity entity) {
		if (!canRotate) {
			clampRotation(entity);
		}
	}

	@Override
	public void setLevelCallback(EntityInLevelCallback callback) {
		super.setLevelCallback(new WrappedCallback(callback));
	}

	@Override
	//? if >=1.20.5 {
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
	//?} else {
	/*protected void defineSynchedData() {
	*///?}
	}

	//? if >=26.1 {
	/*@Override
	public boolean shouldBeSaved() {
		return false;
	}

	@Override
	public boolean saveAsPassenger(ValueOutput output) {
		return false;
	}

	@Override
	public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
		return false;
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
	}
	*///?} else {
	@Override
	protected void readAdditionalSaveData(CompoundTag tag) {
	}

	@Override
	protected void addAdditionalSaveData(CompoundTag tag) {
	}
	//?}

	private class WrappedCallback implements EntityInLevelCallback {

		private final EntityInLevelCallback delegate;

		public WrappedCallback(EntityInLevelCallback delegate) {
			this.delegate = delegate;
		}

		@Override
		public void onMove() {
			delegate.onMove();
			BlockState state = SeatEntity.this.level().getBlockState(blockPosition());
			if (state.getBlock() instanceof ISittableBlock seat) {
				shape = seat.getSeatSize(state);
				SeatEntity.this.setBoundingBox(SeatEntity.this.makeBoundingBox());
			}
		}

		@Override
		public void onRemove(RemovalReason reason) {
			releaseSeatPosition();
			delegate.onRemove(reason);
		}
	}
}

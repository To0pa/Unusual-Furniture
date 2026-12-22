package net.toopa.unusual_furniture.common.block;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.mojang.serialization.MapCodec;
import net.toopa.unusual_furniture.common.block.properties.ModularCurtainProperty;
import net.toopa.unusual_furniture.common.item.CurtainBlockItem;
import net.toopa.unusual_furniture.common.item.TwoStepPlacementBlockItem;
import net.toopa.unusual_furniture.common.reg.UFBlockTags;
import net.toopa.unusual_furniture.common.util.VoxelShapeUtils;
import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
//? if <1.20.5 {
/*import net.toopa.unusual_furniture.common.backport.LegacyBlockUse;
*///?}

public class CurtainBlock extends HorizontalDirectionalBlock implements SimpleWaterloggedBlock, ITwoStepPlaceableBlock {

	public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
	public static final EnumProperty<ModularCurtainProperty> SHAPE = EnumProperty.create("shape", ModularCurtainProperty.class);
	//? if >=1.20.3 {
	private static final MapCodec<CurtainBlock> CODEC = simpleCodec(CurtainBlock::new);
	//?}
	/** Caps group collection on huge walls. */
	private static final int MAX_STRUCTURE_SIZE = 4096;

	// Base shapes
	private static final VoxelShape VOXEL_SHAPE = box(0.0F, 0.0F, 14.0F, 16.0F, 16.0F, 15.0F);
	private static final VoxelShape LEFT_OPEN_SHAPE = box(0.0F, 0.0F, 14.0F, 8.0F, 16.0F, 15.0F);
	private static final VoxelShape RIGHT_OPEN_SHAPE = box(8.0F, 0.0F, 14.0F, 16.0F, 16.0F, 15.0F);
	private static final VoxelShape CENTER_HALF_SHAPE = box(0.0F, 8.0F, 14.0F, 16.0F, 16.0F, 15.0F);

	public CurtainBlock(Properties properties) {
		super(properties);
		registerDefaultState(defaultBlockState()
				.setValue(FACING, Direction.NORTH)
				.setValue(SHAPE, ModularCurtainProperty.SINGLE_CLOSED)
				.setValue(WATERLOGGED, false)
				.setValue(PLACING, false));
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		BlockPos pos = context.getClickedPos();
		FluidState fluidState = context.getLevel().getFluidState(pos);
		BlockState state = defaultBlockState()
				.setValue(FACING, context.getHorizontalDirection().getOpposite())
				.setValue(WATERLOGGED, fluidState.getType() == Fluids.WATER);
		return state.setValue(SHAPE, computeShape(state, context.getLevel(), pos));
	}

	@Override
	public void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(FACING, SHAPE, WATERLOGGED, PLACING);
	}

	//? if <1.20.5 {
	/*@Override
	public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		return LegacyBlockUse.use(state, level, pos, player, hand, hit, this::useItemOn, this::useWithoutItem);
	}
	*///?}

	//? if >=1.20.5 {
	@Override
	//?}
	public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
		// Clicking a curtain being placed confirms it
		if (TwoStepPlacementBlockItem.isPlacing(stack)) {
			return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
		}
		return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
	}

	//? if >=1.20.5 {
	@Override
	//?}
	public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		if (level.isClientSide) return InteractionResult.SUCCESS;

		boolean currentlyOpen = state.getValue(SHAPE).isOpen();
		List<BlockPos> group = new ArrayList<>();
		collectConnectedCurtains(level, pos, state.getValue(FACING), group);

		for (BlockPos curtainPos : group) {
			BlockState curtainState = level.getBlockState(curtainPos);
			if (curtainState.getBlock() instanceof CurtainBlock cBlock) {
				ModularCurtainProperty newShape = cBlock.computeShape(curtainState, level, curtainPos, !currentlyOpen);
				if (curtainState.getValue(SHAPE) != newShape) {
					level.setBlock(curtainPos, curtainState.setValue(SHAPE, newShape), Block.UPDATE_ALL);
				}
			}
		}

		level.playSound(null, pos, SoundEvents.BUNDLE_INSERT, SoundSource.BLOCKS, 0.5F, 0.5F);
		return InteractionResult.SUCCESS;
	}

	@Override
	public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
		if (state.getValue(WATERLOGGED)) {
			level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
		}

		if ((direction.getAxis().isHorizontal() || direction == Direction.UP || direction == Direction.DOWN) && level instanceof Level realLevel) {
			updateCurtainGroup(realLevel, pos);
			if (neighborState.is(UFBlockTags.CURTAIN) && neighborState.getBlock() instanceof CurtainBlock) {
				updateCurtainGroup(realLevel, neighborPos);
			}
		}

		return state;
	}

	private void updateCurtainGroup(Level level, BlockPos origin) {
		BlockState originState = level.getBlockState(origin);
		if (!originState.is(UFBlockTags.CURTAIN) || !(originState.getBlock() instanceof CurtainBlock)) return;

		List<BlockPos> group = new ArrayList<>();
		collectConnectedCurtains(level, origin, originState.getValue(FACING), group);

		for (BlockPos curtainPos : group) {
			BlockState oldState = level.getBlockState(curtainPos);
			if (oldState.getBlock() instanceof CurtainBlock cBlock) {
				ModularCurtainProperty newShape = cBlock.computeShape(oldState, level, curtainPos);
				if (oldState.getValue(SHAPE) != newShape) {
					level.setBlock(curtainPos, oldState.setValue(SHAPE, newShape), Block.UPDATE_ALL);
				}
			}
		}
	}

	private void collectConnectedCurtains(Level level, BlockPos pos, Direction facing, List<BlockPos> group) {
		Set<BlockPos> seen = new HashSet<>(group);
		if (!seen.add(pos)) return;
		ArrayDeque<BlockPos> queue = new ArrayDeque<>();
		queue.add(pos);
		group.add(pos);
		while (!queue.isEmpty() && group.size() < MAX_STRUCTURE_SIZE) {
			BlockPos current = queue.poll();
			for (Direction dir : new Direction[]{Direction.UP, Direction.DOWN, facing.getClockWise(), facing.getCounterClockWise()}) {
				BlockPos neighbor = current.relative(dir);
				if (isSameCurtain(level, neighbor, facing) && seen.add(neighbor)) {
					group.add(neighbor);
					queue.add(neighbor);
				}
			}
		}
	}

	/** Recomputes the whole connected curtain, after silent block changes. */
	public void refreshShapes(Level level, BlockPos origin) {
		BlockState originState = level.getBlockState(origin);
		if (!originState.is(UFBlockTags.CURTAIN) || !(originState.getBlock() instanceof CurtainBlock)) return;

		List<BlockPos> group = new ArrayList<>();
		collectConnectedCurtains(level, origin, originState.getValue(FACING), group);
		for (BlockPos curtainPos : group) {
			BlockState oldState = level.getBlockState(curtainPos);
			if (oldState.getBlock() instanceof CurtainBlock cBlock) {
				ModularCurtainProperty newShape = cBlock.computeShape(oldState, level, curtainPos);
				if (oldState.getValue(SHAPE) != newShape) {
					// Whole group handled here: no neighbour updates needed
					level.setBlock(curtainPos, oldState.setValue(SHAPE, newShape), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
				}
			}
		}
	}

	/** Connected blocks of the same colour and facing, {@code pos} first. */
	public List<BlockPos> getStructure(BlockGetter level, BlockPos pos, Direction facing) {
		List<BlockPos> structure = new ArrayList<>();
		Set<BlockPos> seen = new HashSet<>();
		ArrayDeque<BlockPos> queue = new ArrayDeque<>();
		queue.add(pos);
		seen.add(pos);
		while (!queue.isEmpty() && structure.size() < MAX_STRUCTURE_SIZE) {
			BlockPos current = queue.poll();
			structure.add(current);
			for (Direction dir : new Direction[]{Direction.UP, Direction.DOWN, facing.getClockWise(), facing.getCounterClockWise()}) {
				BlockPos neighbor = current.relative(dir);
				BlockState neighborState = level.getBlockState(neighbor);
				if (neighborState.is(this) && neighborState.getValue(FACING) == facing && seen.add(neighbor)) {
					queue.add(neighbor);
				}
			}
		}
		return structure;
	}

	@Override
	//? if >=1.20.5 {
	public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
	//?} else {
	/*public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
	*///?}
		if (!level.isClientSide) {
			// Each block cost one item, so each drops one
			for (BlockPos part : getStructure(level, pos, state.getValue(FACING))) {
				if (!part.equals(pos)) {
					level.destroyBlock(part, !player.isCreative(), player);
				}
			}
		}
		//? if >=1.20.5 {
		return super.playerWillDestroy(level, pos, state, player);
		//?} else {
		/*super.playerWillDestroy(level, pos, state, player);
		*///?}
	}

	@Override
	public List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
		// Not paid for yet while placing
		if (state.getValue(PLACING)) return List.of();
		return super.getDrops(state, params);
	}

	@Override
	public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
		super.onPlace(state, level, pos, oldState, movedByPiston);
		schedulePlacingCheck(state, level, pos);
	}

	@Override
	public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		super.tick(state, level, pos, random);
		checkPlacing(state, level, pos);
	}

	@Override
	public boolean isPartOf(BlockGetter level, BlockPos pos, BlockPos origin) {
		// Hot path: only check the origin's plane and distance
		BlockState state = level.getBlockState(pos);
		BlockState originState = level.getBlockState(origin);
		if (!state.is(this) || !originState.is(this) || !ITwoStepPlaceableBlock.isPlacing(originState)) return false;
		Direction facing = state.getValue(FACING);
		if (originState.getValue(FACING) != facing) return false;
		int depth = (pos.getX() - origin.getX()) * facing.getStepX() + (pos.getZ() - origin.getZ()) * facing.getStepZ();
		return depth == 0
				&& Math.abs(pos.getX() - origin.getX()) < CurtainBlockItem.MAX_SIZE
				&& Math.abs(pos.getY() - origin.getY()) < CurtainBlockItem.MAX_SIZE
				&& Math.abs(pos.getZ() - origin.getZ()) < CurtainBlockItem.MAX_SIZE;
	}

	private boolean isSameCurtain(Level level, BlockPos pos, Direction facing) {
		if (!level.isLoaded(pos)) return false;
		BlockState curtainState = level.getBlockState(pos);
		return curtainState.is(UFBlockTags.CURTAIN) && curtainState.getBlock() instanceof CurtainBlock && curtainState.getValue(FACING) == facing;
	}

	public ModularCurtainProperty computeShape(BlockState state, Level level, BlockPos pos) {
		return computeShape(state, level, pos, null);
	}

	public ModularCurtainProperty computeShape(BlockState state, Level level, BlockPos pos, @Nullable Boolean forceOpenState) {
		Direction facing = state.getValue(FACING);
		Direction leftDir = facing.getCounterClockWise();
		Direction rightDir = facing.getClockWise();

		boolean connectedAbove = isSameCurtain(level, pos.above(), facing);
		boolean connectedBelow = isSameCurtain(level, pos.below(), facing);
		boolean connectedLeft = isSameCurtain(level, pos.relative(leftDir), facing);
		boolean connectedRight = isSameCurtain(level, pos.relative(rightDir), facing);

		boolean isOpen = forceOpenState != null ? forceOpenState : state.getValue(SHAPE).isOpen();

		if (!connectedAbove && !connectedBelow && !connectedLeft && !connectedRight) {
			return isOpen ? ModularCurtainProperty.TOP_OPEN : ModularCurtainProperty.SINGLE_CLOSED;
		}
		if (connectedAbove && connectedBelow && !connectedLeft && !connectedRight) {
			return isOpen ? ModularCurtainProperty.MIDDLE_OPEN : ModularCurtainProperty.MIDDLE_CLOSED;
		}

		if (!connectedAbove && connectedBelow) {
			if (connectedLeft && !connectedRight) {
				return isOpen ? ModularCurtainProperty.LEFT_TOP_OPEN : ModularCurtainProperty.TOP_CLOSED;
			}
			if (!connectedLeft && connectedRight) {
				return isOpen ? ModularCurtainProperty.RIGHT_TOP_OPEN : ModularCurtainProperty.TOP_CLOSED;
			}
			return isOpen ? ModularCurtainProperty.TOP_OPEN : ModularCurtainProperty.TOP_CLOSED;
		}

		if (connectedAbove && !connectedBelow) {
			if (connectedLeft && !connectedRight) {
				return isOpen ? ModularCurtainProperty.LEFT_BOTTOM_OPEN : ModularCurtainProperty.BOTTOM_CLOSED;
			}
			if (!connectedLeft && connectedRight) {
				return isOpen ? ModularCurtainProperty.RIGHT_BOTTOM_OPEN : ModularCurtainProperty.BOTTOM_CLOSED;
			}
			return isOpen ? ModularCurtainProperty.MIDDLE_OPEN : ModularCurtainProperty.BOTTOM_CLOSED;
		}

		if (connectedAbove) {
			if (connectedLeft && !connectedRight) {
				return isOpen ? ModularCurtainProperty.LEFT_MIDDLE_OPEN : ModularCurtainProperty.MIDDLE_CLOSED;
			}
			if (!connectedLeft) {
				return isOpen ? ModularCurtainProperty.RIGHT_MIDDLE_OPEN : ModularCurtainProperty.MIDDLE_CLOSED;
			}
			return isOpen ? ModularCurtainProperty.MIDDLE_OPEN : ModularCurtainProperty.MIDDLE_CLOSED;
		}

		return isOpen ? ModularCurtainProperty.TOP_OPEN : ModularCurtainProperty.SINGLE_CLOSED;
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		ModularCurtainProperty shape = state.getValue(SHAPE);
		Direction facing = state.getValue(FACING);

		if (shape.isOpen()) {
			// Immediately return an empty shape for the middle open piece so there is NO hitbox
			if (shape == ModularCurtainProperty.MIDDLE_OPEN) {
				return Shapes.empty();
			}

			VoxelShape voxelShape = getBaseVoxelShape(shape);

			return switch (facing) {
				case NORTH -> voxelShape;
				case SOUTH -> VoxelShapeUtils.rotateVoxelShape(voxelShape, Direction.Axis.Y, 180);
				case WEST -> VoxelShapeUtils.rotateVoxelShape(voxelShape, Direction.Axis.Y, 270);
				case EAST -> VoxelShapeUtils.rotateVoxelShape(voxelShape, Direction.Axis.Y, 90);
				default -> Shapes.block();
			};
		}

		// For closed states, standard full box
		return switch (facing) {
			case NORTH -> VOXEL_SHAPE;
			case SOUTH -> VoxelShapeUtils.rotateVoxelShape(VOXEL_SHAPE, Direction.Axis.Y, 180);
			case WEST -> VoxelShapeUtils.rotateVoxelShape(VOXEL_SHAPE, Direction.Axis.Y, 270);
			case EAST -> VoxelShapeUtils.rotateVoxelShape(VOXEL_SHAPE, Direction.Axis.Y, 90);
			default -> Shapes.block();
		};
	}

	private static VoxelShape getBaseVoxelShape(ModularCurtainProperty shape) {
		VoxelShape voxelShape = VOXEL_SHAPE;
		if (shape == ModularCurtainProperty.LEFT_MIDDLE_OPEN || shape == ModularCurtainProperty.LEFT_BOTTOM_OPEN) {
			voxelShape = RIGHT_OPEN_SHAPE;
		} else if (shape == ModularCurtainProperty.RIGHT_MIDDLE_OPEN || shape == ModularCurtainProperty.RIGHT_BOTTOM_OPEN) {
			voxelShape = LEFT_OPEN_SHAPE;
		} else if (shape == ModularCurtainProperty.TOP_OPEN) {
			voxelShape = CENTER_HALF_SHAPE;
		}
		return voxelShape;
	}

	@Override
	public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		return state.getValue(SHAPE).isOpen() ? Shapes.empty() : super.getCollisionShape(state, world, pos, context);
	}

	//? if >=1.20.3 {
	@Override
	public MapCodec<? extends HorizontalDirectionalBlock> codec() {return CODEC;}
	//?}

	@Override
	//? if >=1.20.5 {
	public boolean isPathfindable(BlockState state, PathComputationType type) {return false;}
	//?} else {
	/*public boolean isPathfindable(BlockState state, BlockGetter level, BlockPos pos, PathComputationType type) {return false;}
	*///?}

	@Override
	public void setPlacedBy(Level world, BlockPos pos, BlockState blockstate, @Nullable LivingEntity entity, ItemStack itemstack) {
		super.setPlacedBy(world, pos, blockstate, entity, itemstack);
		Direction facing = blockstate.getValue(FACING);
		boolean hasOpenNeighbor = false;

		for (Direction dir : new Direction[]{Direction.UP, Direction.DOWN, facing.getClockWise(), facing.getCounterClockWise()}) {
			BlockPos neighborPos = pos.relative(dir);
			if (isSameCurtain(world, neighborPos, facing) && world.getBlockState(neighborPos).getValue(SHAPE).isOpen()) {
				hasOpenNeighbor = true;
				break;
			}
		}

		BlockState newState = blockstate.setValue(SHAPE, computeShape(blockstate, world, pos, hasOpenNeighbor ? true : null));
		if (!blockstate.equals(newState)) world.setBlock(pos, newState, Block.UPDATE_ALL);
	}
}

package net.to0pa.unusual_furniture.common.block;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

//? if >=1.20.3 {
import com.mojang.serialization.MapCodec;
//?}
import net.to0pa.unusual_furniture.common.block.properties.ModularCurtainProperty;
import net.to0pa.unusual_furniture.common.item.CurtainBlockItem;
import net.to0pa.unusual_furniture.common.item.TwoStepPlacementBlockItem;
import net.to0pa.unusual_furniture.common.reg.UFBlockTags;
import net.to0pa.unusual_furniture.common.util.VoxelShapeUtils;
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
import net.minecraft.world.level.block.Mirror;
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
/*import net.to0pa.unusual_furniture.common.backport.LegacyBlockUse;
*///?}

public class CurtainBlock extends HorizontalDirectionalBlock implements SimpleWaterloggedBlock, ITwoStepPlaceableBlock {

	public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
	public static final EnumProperty<ModularCurtainProperty> SHAPE = EnumProperty.create("shape", ModularCurtainProperty.class);
	//? if >=1.20.3 {
	private static final MapCodec<CurtainBlock> CODEC = simpleCodec(CurtainBlock::new);
	//?}
	/** Caps group collection on huge walls. */
	private static final int MAX_STRUCTURE_SIZE = 4096;

	// Base shapes precomputed for all horizontal directions
	private static final Map<Direction, VoxelShape> CLOSED_SHAPES = VoxelShapeUtils.createHorizontalShapeMap(box(0.0F, 0.0F, 14.0F, 16.0F, 16.0F, 15.0F));
	private static final Map<Direction, VoxelShape> LEFT_OPEN_SHAPES = VoxelShapeUtils.createHorizontalShapeMap(box(0.0F, 0.0F, 14.0F, 8.0F, 16.0F, 15.0F));
	private static final Map<Direction, VoxelShape> RIGHT_OPEN_SHAPES = VoxelShapeUtils.createHorizontalShapeMap(box(8.0F, 0.0F, 14.0F, 16.0F, 16.0F, 15.0F));
	private static final Map<Direction, VoxelShape> CENTER_HALF_SHAPES = VoxelShapeUtils.createHorizontalShapeMap(box(0.0F, 8.0F, 14.0F, 16.0F, 16.0F, 15.0F));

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

	@Override
	public BlockState mirror(BlockState state, Mirror mirror) {
		if (mirror == Mirror.NONE) {
			return state;
		}
		ModularCurtainProperty shape = state.getValue(SHAPE);
		ModularCurtainProperty mirrored = switch (shape) {
			case LEFT_TOP_OPEN -> ModularCurtainProperty.RIGHT_TOP_OPEN;
			case RIGHT_TOP_OPEN -> ModularCurtainProperty.LEFT_TOP_OPEN;
			case LEFT_MIDDLE_OPEN -> ModularCurtainProperty.RIGHT_MIDDLE_OPEN;
			case RIGHT_MIDDLE_OPEN -> ModularCurtainProperty.LEFT_MIDDLE_OPEN;
			case LEFT_BOTTOM_OPEN -> ModularCurtainProperty.RIGHT_BOTTOM_OPEN;
			case RIGHT_BOTTOM_OPEN -> ModularCurtainProperty.LEFT_BOTTOM_OPEN;
			default -> shape;
		};
		return state.rotate(mirror.getRotation(state.getValue(FACING))).setValue(SHAPE, mirrored);
	}

	@Override
	public FluidState getFluidState(BlockState state) {
		return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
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
		if (state.getValue(PLACING)) {
			return InteractionResult.PASS;
		}
		if (level.isClientSide()) return InteractionResult.SUCCESS;

		boolean nextOpen = !state.getValue(SHAPE).isOpen();
		List<BlockPos> group = new ArrayList<>();
		collectConnectedCurtains(level, pos, state.getValue(FACING), group);

		for (BlockPos curtainPos : group) {
			BlockState curtainState = level.getBlockState(curtainPos);
			if (curtainState.getBlock() instanceof CurtainBlock curtainBlock) {
				ModularCurtainProperty newShape = curtainBlock.computeShape(curtainState, level, curtainPos, nextOpen);
				if (curtainState.getValue(SHAPE) != newShape) {
					level.setBlock(curtainPos, curtainState.setValue(SHAPE, newShape), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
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

		Direction facing = state.getValue(FACING);
		if (direction.getAxis() == Direction.Axis.Y || direction.getAxis() != facing.getAxis()) {
			return state.setValue(SHAPE, computeShape(state, level, pos));
		}

		return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
	}

	private void collectConnectedCurtains(Level level, BlockPos pos, Direction facing, List<BlockPos> group) {
		Set<BlockPos> seen = new HashSet<>(group);
		if (!seen.add(pos)) return;
		Direction[] directions = {Direction.UP, Direction.DOWN, facing.getClockWise(), facing.getCounterClockWise()};
		ArrayDeque<BlockPos> queue = new ArrayDeque<>();
		queue.add(pos);
		group.add(pos);
		while (!queue.isEmpty() && group.size() < MAX_STRUCTURE_SIZE) {
			BlockPos current = queue.poll();
			for (Direction dir : directions) {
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
			if (oldState.getBlock() instanceof CurtainBlock curtainBlock) {
				ModularCurtainProperty newShape = curtainBlock.computeShape(oldState, level, curtainPos);
				if (oldState.getValue(SHAPE) != newShape) {
					// Whole group handled here: no neighbour updates needed
					level.setBlock(curtainPos, oldState.setValue(SHAPE, newShape), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
				}
			}
		}
	}

	/** Connected blocks of the same colour, facing, and placing state, {@code pos} first. */
	public List<BlockPos> getStructure(BlockGetter level, BlockPos pos, Direction facing, boolean placing) {
		List<BlockPos> structure = new ArrayList<>();
		Set<BlockPos> seen = new HashSet<>();
		Direction[] directions = {Direction.UP, Direction.DOWN, facing.getClockWise(), facing.getCounterClockWise()};
		ArrayDeque<BlockPos> queue = new ArrayDeque<>();
		queue.add(pos);
		seen.add(pos);
		while (!queue.isEmpty() && structure.size() < MAX_STRUCTURE_SIZE) {
			BlockPos current = queue.poll();
			structure.add(current);
			for (Direction dir : directions) {
				BlockPos neighbor = current.relative(dir);
				if (level instanceof Level realLevel && !realLevel.isLoaded(neighbor)) {
					continue;
				}
				BlockState neighborState = level.getBlockState(neighbor);
				if (neighborState.is(this)
						&& neighborState.getValue(FACING) == facing
						&& neighborState.getValue(PLACING) == placing
						&& seen.add(neighbor)) {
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
		if (!level.isClientSide()) {
			// Each block cost one item, so each drops one
			for (BlockPos part : getStructure(level, pos, state.getValue(FACING), state.getValue(PLACING))) {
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

	private boolean isSameCurtain(BlockGetter level, BlockPos pos, Direction facing) {
		if (level instanceof Level realLevel && !realLevel.isLoaded(pos)) return false;
		BlockState curtainState = level.getBlockState(pos);
		return curtainState.is(UFBlockTags.CURTAIN) && curtainState.getBlock() instanceof CurtainBlock && curtainState.getValue(FACING) == facing;
	}

	public ModularCurtainProperty computeShape(BlockState state, BlockGetter level, BlockPos pos) {
		return computeShape(state, level, pos, state.getValue(SHAPE).isOpen());
	}

	public ModularCurtainProperty computeShape(BlockState state, BlockGetter level, BlockPos pos, boolean isOpen) {
		Direction facing = state.getValue(FACING);
		Direction leftDir = facing.getCounterClockWise();
		Direction rightDir = facing.getClockWise();

		boolean connectedAbove = isSameCurtain(level, pos.above(), facing);
		boolean connectedBelow = isSameCurtain(level, pos.below(), facing);
		boolean connectedLeft = isSameCurtain(level, pos.relative(leftDir), facing);
		boolean connectedRight = isSameCurtain(level, pos.relative(rightDir), facing);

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
			if (shape == ModularCurtainProperty.MIDDLE_OPEN) {
				return Shapes.empty();
			}
			return getOpenShapeMap(shape).getOrDefault(facing, Shapes.block());
		}

		return CLOSED_SHAPES.getOrDefault(facing, Shapes.block());
	}

	private static Map<Direction, VoxelShape> getOpenShapeMap(ModularCurtainProperty shape) {
		if (shape == ModularCurtainProperty.LEFT_MIDDLE_OPEN || shape == ModularCurtainProperty.LEFT_BOTTOM_OPEN) {
			return RIGHT_OPEN_SHAPES;
		}
		if (shape == ModularCurtainProperty.RIGHT_MIDDLE_OPEN || shape == ModularCurtainProperty.RIGHT_BOTTOM_OPEN) {
			return LEFT_OPEN_SHAPES;
		}
		if (shape == ModularCurtainProperty.TOP_OPEN) {
			return CENTER_HALF_SHAPES;
		}
		return CLOSED_SHAPES;
	}

	@Override
	public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		return state.getValue(SHAPE).isOpen() ? Shapes.empty() : super.getCollisionShape(state, world, pos, context);
	}

	//? if >=1.20.3 {
	@Override
	public MapCodec<? extends HorizontalDirectionalBlock> codec() {
		return CODEC;
	}
	//?}

	@Override
	//? if >=1.20.5 {
	public boolean isPathfindable(BlockState state, PathComputationType type) {
	//?} else {
	/*public boolean isPathfindable(BlockState state, BlockGetter level, BlockPos pos, PathComputationType type) {
	*///?}
		return false;
	}

	@Override
	public void setPlacedBy(Level world, BlockPos pos, BlockState blockstate, @Nullable LivingEntity entity, ItemStack itemstack) {
		super.setPlacedBy(world, pos, blockstate, entity, itemstack);
		Direction facing = blockstate.getValue(FACING);
		boolean hasOpenNeighbor = false;

		Direction[] directions = {Direction.UP, Direction.DOWN, facing.getClockWise(), facing.getCounterClockWise()};
		for (Direction dir : directions) {
			BlockPos neighborPos = pos.relative(dir);
			if (isSameCurtain(world, neighborPos, facing) && world.getBlockState(neighborPos).getValue(SHAPE).isOpen()) {
				hasOpenNeighbor = true;
				break;
			}
		}

		boolean open = hasOpenNeighbor || blockstate.getValue(SHAPE).isOpen();
		BlockState newState = blockstate.setValue(SHAPE, computeShape(blockstate, world, pos, open));
		if (!blockstate.equals(newState)) world.setBlock(pos, newState, Block.UPDATE_ALL);
	}
}

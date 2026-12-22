package net.toopa.unusual_furniture.common.block;

import java.util.Optional;

//? if >=1.20.3 {
import com.mojang.serialization.MapCodec;
//?}

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Table that joins the same tables next to it into one large table.
 * The top uses a connected texture (Create casing layout), so the diagonals are tracked too;
 * a diagonal is only true when both of its sides are connected.
 * Legs: four with a shelf when alone, two at the end of a line, one in the outer corner.
 */
public class ConnectedTableBlock extends Block implements SimpleWaterloggedBlock {

	//? if >=1.20.3 {
	private static final MapCodec<ConnectedTableBlock> CODEC = simpleCodec(ConnectedTableBlock::new);
	//?}

	public static final BooleanProperty NORTH = BlockStateProperties.NORTH;
	public static final BooleanProperty EAST = BlockStateProperties.EAST;
	public static final BooleanProperty SOUTH = BlockStateProperties.SOUTH;
	public static final BooleanProperty WEST = BlockStateProperties.WEST;
	public static final BooleanProperty NORTH_EAST = BooleanProperty.create("north_east");
	public static final BooleanProperty NORTH_WEST = BooleanProperty.create("north_west");
	public static final BooleanProperty SOUTH_EAST = BooleanProperty.create("south_east");
	public static final BooleanProperty SOUTH_WEST = BooleanProperty.create("south_west");
	public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

	private static final VoxelShape TOP = box(0.0, 12.0, 0.0, 16.0, 16.0, 16.0);
	private static final VoxelShape LEGS_SINGLE = Shapes.or(
			box(1.0, 0.0, 1.0, 4.0, 12.0, 4.0),
			box(12.0, 0.0, 1.0, 15.0, 12.0, 4.0),
			box(1.0, 0.0, 12.0, 4.0, 12.0, 15.0),
			box(12.0, 0.0, 12.0, 15.0, 12.0, 15.0),
			box(1.0, 5.0, 1.0, 15.0, 8.0, 15.0));

	private static final VoxelShape[] SHAPES = new VoxelShape[16];

	static {
		for (int mask = 0; mask < 16; mask++) {
			boolean north = (mask & 1) != 0;
			boolean east = (mask & 2) != 0;
			boolean south = (mask & 4) != 0;
			boolean west = (mask & 8) != 0;
			SHAPES[mask] = makeShape(north, east, south, west).optimize();
		}
	}

	public ConnectedTableBlock(Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any()
				.setValue(NORTH, false)
				.setValue(EAST, false)
				.setValue(SOUTH, false)
				.setValue(WEST, false)
				.setValue(NORTH_EAST, false)
				.setValue(NORTH_WEST, false)
				.setValue(SOUTH_EAST, false)
				.setValue(SOUTH_WEST, false)
				.setValue(WATERLOGGED, false));
	}

	//? if >=1.20.3 {
	@Override
	public MapCodec<? extends Block> codec() {
		return CODEC;
	}
	//?}

	@Override
	public void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(NORTH, EAST, SOUTH, WEST, NORTH_EAST, NORTH_WEST, SOUTH_EAST, SOUTH_WEST, WATERLOGGED);
	}

	public static BooleanProperty getProperty(Direction direction) {
		return switch (direction) {
			case NORTH -> NORTH;
			case EAST -> EAST;
			case SOUTH -> SOUTH;
			case WEST -> WEST;
			default -> throw new IllegalArgumentException("Not horizontal: " + direction);
		};
	}

	/** Where the legs go, from the connected sides. */
	public enum Legs {
		/** Four legs and a shelf. */
		SINGLE,
		/** End of a line: two legs on the side away from the connected direction. */
		END,
		/** Outer corner: one leg in the corner away from the two connected sides. */
		CORNER,
		NONE;

		public static Legs of(BlockState state) {
			return of(state.getValue(NORTH), state.getValue(EAST), state.getValue(SOUTH), state.getValue(WEST));
		}

		private static Legs of(boolean north, boolean east, boolean south, boolean west) {
			int count = (north ? 1 : 0) + (east ? 1 : 0) + (south ? 1 : 0) + (west ? 1 : 0);
			return switch (count) {
				case 0 -> SINGLE;
				case 1 -> END;
				case 2 -> findCornerDirection(north, east, south, west).isPresent() ? CORNER : NONE;
				default -> NONE;
			};
		}
	}

	/** For {@link Legs#END}: the only connected side. */
	public static Direction getEndDirection(BlockState state) {
		for (Direction dir : Direction.Plane.HORIZONTAL) {
			if (state.getValue(getProperty(dir))) return dir;
		}
		return Direction.NORTH;
	}

	/** For {@link Legs#CORNER}: the connected side whose clockwise side is connected too, or empty for a straight line. */
	public static Optional<Direction> getCornerDirection(BlockState state) {
		return findCornerDirection(state.getValue(NORTH), state.getValue(EAST), state.getValue(SOUTH), state.getValue(WEST));
	}

	private static Optional<Direction> findCornerDirection(boolean north, boolean east, boolean south, boolean west) {
		if (north && east) return Optional.of(Direction.NORTH);
		if (east && south) return Optional.of(Direction.EAST);
		if (south && west) return Optional.of(Direction.SOUTH);
		if (west && north) return Optional.of(Direction.WEST);
		return Optional.empty();
	}

	private static VoxelShape makeShape(boolean north, boolean east, boolean south, boolean west) {
		return switch (Legs.of(north, east, south, west)) {
			case SINGLE -> Shapes.or(TOP, LEGS_SINGLE);
			case END -> {
				Direction connected = north ? Direction.NORTH : east ? Direction.EAST : south ? Direction.SOUTH : Direction.WEST;
				Direction away = connected.getOpposite();
				Direction side = away.getClockWise();
				yield Shapes.or(TOP, leg(away, side), leg(away, side.getOpposite()));
			}
			case CORNER -> {
				Direction dir = findCornerDirection(north, east, south, west).orElseThrow();
				yield Shapes.or(TOP, leg(dir.getOpposite(), dir.getCounterClockWise()));
			}
			case NONE -> TOP;
		};
	}

	/** 4x4 leg in the corner between two horizontal sides. */
	private static VoxelShape leg(Direction first, Direction second) {
		double x = first == Direction.WEST || second == Direction.WEST ? 1.0 : 11.0;
		double z = first == Direction.NORTH || second == Direction.NORTH ? 1.0 : 11.0;
		return box(x, 0.0, z, x + 4.0, 12.0, z + 4.0);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		BlockState state = defaultBlockState()
				.setValue(WATERLOGGED, context.getLevel().getFluidState(context.getClickedPos()).getType() == Fluids.WATER);
		return updateConnections(state, context.getLevel(), context.getClickedPos());
	}

	@Override
	public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
		if (state.getValue(WATERLOGGED)) {
			level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
		}
		if (direction.getAxis().isHorizontal()) {
			// A diagonal changes with its two sides, which update this table when they change
			return updateConnections(state, level, pos);
		}
		return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
	}

	public BlockState updateConnections(BlockState state, BlockGetter level, BlockPos pos) {
		boolean north = connectsTo(level, pos.north());
		boolean east = connectsTo(level, pos.east());
		boolean south = connectsTo(level, pos.south());
		boolean west = connectsTo(level, pos.west());
		return state
				.setValue(NORTH, north)
				.setValue(EAST, east)
				.setValue(SOUTH, south)
				.setValue(WEST, west)
				.setValue(NORTH_EAST, north && east && connectsTo(level, pos.north().east()))
				.setValue(NORTH_WEST, north && west && connectsTo(level, pos.north().west()))
				.setValue(SOUTH_EAST, south && east && connectsTo(level, pos.south().east()))
				.setValue(SOUTH_WEST, south && west && connectsTo(level, pos.south().west()));
	}

	private boolean connectsTo(BlockGetter level, BlockPos pos) {
		return level.getBlockState(pos).is(this);
	}

	@Override
	public BlockState rotate(BlockState state, Rotation rotation) {
		boolean n = state.getValue(NORTH), e = state.getValue(EAST), s = state.getValue(SOUTH), w = state.getValue(WEST);
		boolean ne = state.getValue(NORTH_EAST), nw = state.getValue(NORTH_WEST);
		boolean se = state.getValue(SOUTH_EAST), sw = state.getValue(SOUTH_WEST);
		return switch (rotation) {
			case CLOCKWISE_180 -> state
					.setValue(NORTH, s).setValue(EAST, w).setValue(SOUTH, n).setValue(WEST, e)
					.setValue(NORTH_EAST, sw).setValue(NORTH_WEST, se)
					.setValue(SOUTH_EAST, nw).setValue(SOUTH_WEST, ne);
			case COUNTERCLOCKWISE_90 -> state
					.setValue(NORTH, e).setValue(EAST, s).setValue(SOUTH, w).setValue(WEST, n)
					.setValue(NORTH_EAST, se).setValue(NORTH_WEST, ne)
					.setValue(SOUTH_EAST, sw).setValue(SOUTH_WEST, nw);
			case CLOCKWISE_90 -> state
					.setValue(NORTH, w).setValue(EAST, n).setValue(SOUTH, e).setValue(WEST, s)
					.setValue(NORTH_EAST, nw).setValue(NORTH_WEST, sw)
					.setValue(SOUTH_EAST, ne).setValue(SOUTH_WEST, se);
			case NONE -> state;
		};
	}

	@Override
	public BlockState mirror(BlockState state, Mirror mirror) {
		boolean n = state.getValue(NORTH), e = state.getValue(EAST), s = state.getValue(SOUTH), w = state.getValue(WEST);
		boolean ne = state.getValue(NORTH_EAST), nw = state.getValue(NORTH_WEST);
		boolean se = state.getValue(SOUTH_EAST), sw = state.getValue(SOUTH_WEST);
		return switch (mirror) {
			case LEFT_RIGHT -> state
					.setValue(NORTH, s).setValue(SOUTH, n)
					.setValue(NORTH_EAST, se).setValue(SOUTH_EAST, ne)
					.setValue(NORTH_WEST, sw).setValue(SOUTH_WEST, nw);
			case FRONT_BACK -> state
					.setValue(EAST, w).setValue(WEST, e)
					.setValue(NORTH_EAST, nw).setValue(NORTH_WEST, ne)
					.setValue(SOUTH_EAST, sw).setValue(SOUTH_WEST, se);
			case NONE -> state;
		};
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		int mask = (state.getValue(NORTH) ? 1 : 0)
				| (state.getValue(EAST) ? 2 : 0)
				| (state.getValue(SOUTH) ? 4 : 0)
				| (state.getValue(WEST) ? 8 : 0);
		return SHAPES[mask];
	}

	@Override
	public FluidState getFluidState(BlockState state) {
		return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
	}

	@Override
	//? if >=1.20.5 {
	public boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
	//?} else {
	/*public boolean isPathfindable(BlockState state, BlockGetter level, BlockPos pos, PathComputationType pathComputationType) {
	*///?}
		return false;
	}
}

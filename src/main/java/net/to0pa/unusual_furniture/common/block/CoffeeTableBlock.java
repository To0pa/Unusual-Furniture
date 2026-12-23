package net.to0pa.unusual_furniture.common.block;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

//? if >=1.20.3 {
import com.mojang.serialization.MapCodec;
//?}
import net.to0pa.unusual_furniture.common.block.properties.CoffeeTableProperty;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
//? if >=26.1 {
/*import net.minecraft.server.level.ServerLevel;
*///?}
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Industrial coffee table. Coffee tables next to each other are split into 2x2 squares,
 * each one showing as a large table (the model of the legacy industrial table, cut in four).
 */
public class CoffeeTableBlock extends TableBlock {

	//? if >=1.20.3 {
	private static final MapCodec<CoffeeTableBlock> CODEC = simpleCodec(CoffeeTableBlock::new);
	//?}
	public static final EnumProperty<CoffeeTableProperty> PART = EnumProperty.create("part", CoffeeTableProperty.class);
	/** Bigger groups are only split up to here. */
	private static final int MAX_GROUP_SIZE = 1024;

	private static final VoxelShape SHAPE = Shapes.or(
			box(0.0, 14.0, 0.0, 16.0, 16.0, 16.0),
			box(7.0, 1.0, 7.0, 9.0, 16.0, 9.0),
			box(6.0, 0.0, 6.0, 10.0, 3.0, 10.0)
	).optimize();
	/** The large table over the 2x2 square, from the north west block. */
	private static final VoxelShape LARGE_SHAPE = Shapes.or(
			box(0.0, 14.0, 0.0, 32.0, 16.0, 32.0),
			box(15.0, 1.0, 15.0, 17.0, 16.0, 17.0),
			box(14.0, 0.0, 14.0, 18.0, 3.0, 18.0));
	private static final Map<CoffeeTableProperty, VoxelShape> PART_SHAPES = new EnumMap<>(CoffeeTableProperty.class);

	static {
		for (CoffeeTableProperty part : CoffeeTableProperty.values()) {
			if (part == CoffeeTableProperty.SINGLE) {
				PART_SHAPES.put(part, SHAPE);
			} else {
				VoxelShape moved = LARGE_SHAPE.move(-part.x, 0, -part.z);
				PART_SHAPES.put(part, Shapes.join(moved, Shapes.block(), BooleanOp.AND).optimize());
			}
		}
	}

	public CoffeeTableBlock(Properties properties) {
		super(properties);
		registerDefaultState(defaultBlockState().setValue(PART, CoffeeTableProperty.SINGLE));
	}

	@Override
	public void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(PART);
	}

	//? if >=1.20.3 {
	@Override
	public MapCodec<CoffeeTableBlock> codec() {
		return CODEC;
	}
	//?}

	@Override
	public BlockState rotate(BlockState state, Rotation rotation) {
		CoffeeTableProperty part = state.getValue(PART);
		CoffeeTableProperty rotated = switch (rotation) {
			case CLOCKWISE_90 -> switch (part) {
				case NORTH_WEST -> CoffeeTableProperty.NORTH_EAST;
				case NORTH_EAST -> CoffeeTableProperty.SOUTH_EAST;
				case SOUTH_EAST -> CoffeeTableProperty.SOUTH_WEST;
				case SOUTH_WEST -> CoffeeTableProperty.NORTH_WEST;
				case SINGLE -> CoffeeTableProperty.SINGLE;
			};
			case CLOCKWISE_180 -> switch (part) {
				case NORTH_WEST -> CoffeeTableProperty.SOUTH_EAST;
				case NORTH_EAST -> CoffeeTableProperty.SOUTH_WEST;
				case SOUTH_EAST -> CoffeeTableProperty.NORTH_WEST;
				case SOUTH_WEST -> CoffeeTableProperty.NORTH_EAST;
				case SINGLE -> CoffeeTableProperty.SINGLE;
			};
			case COUNTERCLOCKWISE_90 -> switch (part) {
				case NORTH_WEST -> CoffeeTableProperty.SOUTH_WEST;
				case NORTH_EAST -> CoffeeTableProperty.NORTH_WEST;
				case SOUTH_EAST -> CoffeeTableProperty.NORTH_EAST;
				case SOUTH_WEST -> CoffeeTableProperty.SOUTH_EAST;
				case SINGLE -> CoffeeTableProperty.SINGLE;
			};
			case NONE -> part;
		};
		return super.rotate(state, rotation).setValue(PART, rotated);
	}

	@Override
	public BlockState mirror(BlockState state, Mirror mirror) {
		CoffeeTableProperty part = state.getValue(PART);
		CoffeeTableProperty mirrored = switch (mirror) {
			case LEFT_RIGHT -> switch (part) {
				case NORTH_WEST -> CoffeeTableProperty.SOUTH_WEST;
				case NORTH_EAST -> CoffeeTableProperty.SOUTH_EAST;
				case SOUTH_WEST -> CoffeeTableProperty.NORTH_WEST;
				case SOUTH_EAST -> CoffeeTableProperty.NORTH_EAST;
				case SINGLE -> CoffeeTableProperty.SINGLE;
			};
			case FRONT_BACK -> switch (part) {
				case NORTH_WEST -> CoffeeTableProperty.NORTH_EAST;
				case NORTH_EAST -> CoffeeTableProperty.NORTH_WEST;
				case SOUTH_WEST -> CoffeeTableProperty.SOUTH_EAST;
				case SOUTH_EAST -> CoffeeTableProperty.SOUTH_WEST;
				case SINGLE -> CoffeeTableProperty.SINGLE;
			};
			case NONE -> part;
		};
		return super.mirror(state, mirror).setValue(PART, mirrored);
	}

	@Override
	public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
		super.onPlace(state, level, pos, oldState, movedByPiston);
		if (!level.isClientSide() && !oldState.is(this)) {
			refreshGroup(level, pos, new HashSet<>());
		}
	}

	//? if >=26.1 {
	/*@Override
	protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
		super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
		refreshNeighborGroups(level, pos);
	}
	*///?} else {
	@Override
	public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
		super.onRemove(state, level, pos, newState, movedByPiston);
		if (!level.isClientSide() && !newState.is(this)) {
			refreshNeighborGroups(level, pos);
		}
	}
	//?}

	/** Removing one can split the group in up to four; skips neighbors already processed. */
	private void refreshNeighborGroups(Level level, BlockPos pos) {
		Set<BlockPos> visited = new HashSet<>();
		for (Direction dir : Direction.Plane.HORIZONTAL) {
			BlockPos neighbor = pos.relative(dir);
			if (!visited.contains(neighbor) && level.isLoaded(neighbor) && level.getBlockState(neighbor).is(this)) {
				refreshGroup(level, neighbor, visited);
			}
		}
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		return PART_SHAPES.get(state.getValue(PART));
	}

	/**
	 * Splits the group of coffee tables touching {@code start} into 2x2 squares: going north to south, then west to east,
	 * each free table starts a square if the 3 others are free tables too. The rest stay single.
	 */
	private void refreshGroup(Level level, BlockPos start, Set<BlockPos> visited) {
		Set<BlockPos> group = new HashSet<>();
		Deque<BlockPos> queue = new ArrayDeque<>();
		group.add(start);
		visited.add(start);
		queue.add(start);
		while (!queue.isEmpty() && group.size() < MAX_GROUP_SIZE) {
			BlockPos pos = queue.poll();
			for (Direction dir : Direction.Plane.HORIZONTAL) {
				if (group.size() >= MAX_GROUP_SIZE) {
					break;
				}
				BlockPos next = pos.relative(dir);
				if (!group.contains(next) && level.isLoaded(next) && level.getBlockState(next).is(this)) {
					group.add(next);
					visited.add(next);
					queue.add(next);
				}
			}
		}

		List<BlockPos> ordered = new ArrayList<>(group);
		ordered.sort(Comparator.<BlockPos>comparingInt(BlockPos::getZ).thenComparingInt(BlockPos::getX));
		Map<BlockPos, CoffeeTableProperty> parts = new HashMap<>();
		for (BlockPos pos : ordered) {
			if (parts.containsKey(pos)) continue;
			BlockPos east = pos.east();
			BlockPos south = pos.south();
			BlockPos southEast = south.east();
			if (group.contains(east) && !parts.containsKey(east)
					&& group.contains(south) && !parts.containsKey(south)
					&& group.contains(southEast) && !parts.containsKey(southEast)) {
				parts.put(pos, CoffeeTableProperty.NORTH_WEST);
				parts.put(east, CoffeeTableProperty.NORTH_EAST);
				parts.put(south, CoffeeTableProperty.SOUTH_WEST);
				parts.put(southEast, CoffeeTableProperty.SOUTH_EAST);
			} else {
				parts.put(pos, CoffeeTableProperty.SINGLE);
			}
		}

		parts.forEach((pos, part) -> {
			BlockState state = level.getBlockState(pos);
			if (state.is(this) && state.getValue(PART) != part) {
				level.setBlock(pos, state.setValue(PART, part), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
			}
		});
	}
}

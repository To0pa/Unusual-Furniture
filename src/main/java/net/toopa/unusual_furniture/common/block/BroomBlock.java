package net.toopa.unusual_furniture.common.block;

import java.util.List;
import java.util.Map;

import com.mojang.serialization.MapCodec;
import net.toopa.unusual_furniture.common.block.properties.BroomProperty;
import net.toopa.unusual_furniture.common.util.VoxelShapeUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class BroomBlock extends HorizontalDirectionalBlock implements ITwoStepPlaceableBlock {

	//? if >=1.20.3 {
	private static final MapCodec<BroomBlock> CODEC = simpleCodec(BroomBlock::new);
	//?}
	private static final VoxelShape DEFAULT_STANDING_SHAPE = Shapes.or(
			box(4.0F, 0.0F, 4.0F, 12.0F, 10.0F, 12.0F),
			box(4.0F, 0.0F, 4.0F, 12.0F, 10.0F, 12.0F),
			box(5.0F, 10.0F, 5.0F, 11.0F, 12.0F, 11.0F),
			box(7.0F, 14.0F, 7.0F, 9.0F, 32.0F, 9.0F),
			box(5.0F, 12.0F, 5.0F, 11.0F, 14.0F, 11.0F)
	);
	private static final Map<Direction, VoxelShape> STANDING_SHAPE_MAP = VoxelShapeUtils.createHorizontalShapeMap(DEFAULT_STANDING_SHAPE);
	private static final VoxelShape DEFAULT_LAYING_SHAPE = Shapes.or(
			box(4.0F, 0.1, -8.0F, 12.0F, 8.1, 2.0F),
			box(4.0F, 0.1, -8.0F, 12.0F, 8.1, 2.0F),
			box(5.0F, 1.1, 2.0F, 11.0F, 7.1, 4.0F),
			box(7.0F, 3.1, 6.0F, 9.0F, 5.1, 24.0F),
			box(5.0F, 1.1, 4.0F, 11.0F, 7.1, 6.0F)
	);
	private static final Map<Direction, VoxelShape> LAYING_SHAPE_MAP = VoxelShapeUtils.createHorizontalShapeMap(DEFAULT_LAYING_SHAPE);
	public static final EnumProperty<BroomProperty> PLACEMENT =
			EnumProperty.create("placement", BroomProperty.class);

	public BroomBlock(Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any()
				.setValue(PLACEMENT, BroomProperty.STANDING)
				.setValue(FACING, Direction.NORTH)
				.setValue(PLACING, false));
	}

	//? if >=1.20.3 {
	@Override
	public MapCodec<? extends HorizontalDirectionalBlock> codec() {
		return CODEC;
	}
	//?}

	@Override
	public void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(PLACEMENT, FACING, PLACING);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return this.defaultBlockState()
				.setValue(FACING, context.getHorizontalDirection().getOpposite());
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		Direction dir = state.getValue(FACING);
		return state.getValue(PLACEMENT) == BroomProperty.LAYING ? LAYING_SHAPE_MAP.get(dir) : STANDING_SHAPE_MAP.get(dir);
	}

	@Override
	//? if >=1.20.5 {
	public void appendHoverText(ItemStack itemstack, Item.TooltipContext context, List<Component> list, TooltipFlag flag) {
	//?} else {
	/*public void appendHoverText(ItemStack itemstack, net.minecraft.world.level.@org.jspecify.annotations.Nullable BlockGetter context, List<Component> list, TooltipFlag flag) {
	*///?}
		super.appendHoverText(itemstack, context, list, flag);
		list.add(Component.translatable(this.getDescriptionId() + ".description_0"));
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
	//? if >=1.20.5 {
	public boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
	//?} else {
	/*public boolean isPathfindable(BlockState state, net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, PathComputationType pathComputationType) {
	*///?}
		return false;
	}
}

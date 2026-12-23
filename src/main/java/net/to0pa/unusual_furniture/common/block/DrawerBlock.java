package net.to0pa.unusual_furniture.common.block;

//? if >=1.20.3 {
import com.mojang.serialization.MapCodec;
//?}
import net.to0pa.unusual_furniture.common.block.entity.DrawerBlockEntity;
import net.to0pa.unusual_furniture.common.reg.UFBlockEntityTypes;
import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
//? if <1.20.5 {
/*import net.minecraft.world.InteractionHand;
import net.to0pa.unusual_furniture.common.backport.LegacyBlockUse;
*///?}

public class DrawerBlock extends BaseEntityBlock {

	public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
	//? if >=1.20.3 {
	private static final MapCodec<DrawerBlock> CODEC = simpleCodec(DrawerBlock::new);
	//?}

	public DrawerBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.defaultBlockState().setValue(FACING, Direction.NORTH));
	}

	public ResourceLocation getDrawerTexture() {
		ResourceLocation id = BuiltInRegistries.BLOCK.getKey(this);
		return ResourceLocation.fromNamespaceAndPath(id.getNamespace(), "textures/block/" + id.getPath() + "_be.png");
	}

	//? if >=1.20.3 {
	@Override
	public MapCodec<? extends BaseEntityBlock> codec() {
		return CODEC;
	}
	//?}

	@Override
	public void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(FACING);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
	}

	@Override
	public BlockState rotate(BlockState blockState, Rotation rotation) {
		return blockState.setValue(FACING, rotation.rotate(blockState.getValue(FACING)));
	}

	@Override
	public BlockState mirror(BlockState blockState, Mirror mirror) {
		return blockState.rotate(mirror.getRotation(blockState.getValue(FACING)));
	}

	// Since 26.1 blocks drawn by a renderer use a normal model with only a particle texture
	//? if <26.1 {
	@Override
	public RenderShape getRenderShape(BlockState state) {
		return RenderShape.ENTITYBLOCK_ANIMATED;
	}
	//?}

	//? if <1.20.5 {
	/*@Override
	public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		return LegacyBlockUse.use(state, level, pos, player, hand, hit, null, this::useWithoutItem);
	}
	*///?}

	//? if >=1.20.5 {
	@Override
	//?}
	public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}

		BlockEntity blockEntity = level.getBlockEntity(pos);
		if (blockEntity instanceof DrawerBlockEntity drawer) {
			player.openMenu(drawer);
		}
		return InteractionResult.CONSUME;
	}

	//? if >=26.1 {
	/*// The block entity drops its own contents
	@Override
	protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
		Containers.updateNeighboursAfterDestroy(state, level, pos);
	}
	*///?} else {
	@Override
	public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
		if (!state.is(newState.getBlock())) {
			BlockEntity blockEntity = level.getBlockEntity(pos);
			if (blockEntity instanceof DrawerBlockEntity drawer) {
				Containers.dropContents(level, pos, drawer);
				level.updateNeighbourForOutputSignal(pos, this);
			}
			super.onRemove(state, level, pos, newState, isMoving);
		}
	}
	//?}

	@Override
	public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (level.getBlockEntity(pos) instanceof DrawerBlockEntity drawer) {
			drawer.recheckOpen();
		}
	}

	@Override
	public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		return level.isClientSide() ? createTickerHelper(type, UFBlockEntityTypes.DRAWER_BLOCK_ENTITY, DrawerBlockEntity::drawerAnimateTick) : null;
	}

	@Override
	public boolean hasAnalogOutputSignal(BlockState state) {
		return true;
	}

	@Override
	//? if >=26.1 {
	/*public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction direction) {
	*///?} else {
	public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
	//?}
		return AbstractContainerMenu.getRedstoneSignalFromBlockEntity(level.getBlockEntity(pos));
	}

	@Override
	public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new DrawerBlockEntity(pos, state);
	}
}

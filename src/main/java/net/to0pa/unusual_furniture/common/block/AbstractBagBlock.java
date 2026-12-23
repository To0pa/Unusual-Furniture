package net.to0pa.unusual_furniture.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

public abstract class AbstractBagBlock extends BushBlock implements IDescribedBlock {

	public AbstractBagBlock(Properties properties) {
		super(properties);
		registerDefaultState(defaultBlockState().setValue(getPlantTypeProperty(), 0));
	}

	protected IntegerProperty getPlantTypeProperty() {
		throw new UnsupportedOperationException("Must be overridden by child class");
	}

	@Override
	public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
		super.onPlace(state, level, pos, oldState, movedByPiston);
		if (!level.isClientSide() && !oldState.is(this)) {
			level.setBlock(pos, state.setValue(getPlantTypeProperty(), level.getRandom().nextInt(getPlantTypeProperty().getPossibleValues().stream().max(Integer::compareTo).orElse(0) + 1)), Block.UPDATE_ALL);
		}
	}

	@Override
	public void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(getPlantTypeProperty());
	}
}

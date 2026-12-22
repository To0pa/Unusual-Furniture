package net.toopa.unusual_furniture.common.block;

import java.util.Optional;

//? if >=1.20.3 {
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
//?}
import net.toopa.unusual_furniture.common.reg.UFObjects;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.BlockState;

/** Copper ceiling lamp that oxidizes over time, like the vanilla copper blocks. The waxed lamps are plain {@link CopperCeilingLampBlock}s. */
public class WeatheringCopperCeilingLampBlock extends CopperCeilingLampBlock implements WeatheringCopper {

	//? if >=1.20.3 {
	private static final MapCodec<WeatheringCopperCeilingLampBlock> CODEC = RecordCodecBuilder.mapCodec(instance ->
			instance.group(
					WeatherState.CODEC.fieldOf("weathering_state").forGetter(WeatheringCopperCeilingLampBlock::getAge),
					propertiesCodec()
			).apply(instance, WeatheringCopperCeilingLampBlock::new));
	//?}

	private final WeatherState weatherState;

	public WeatheringCopperCeilingLampBlock(WeatherState weatherState, Properties properties) {
		super(properties);
		this.weatherState = weatherState;
	}

	//? if >=1.20.3 {
	@Override
	public MapCodec<WeatheringCopperCeilingLampBlock> codec() {
		return CODEC;
	}
	//?}

	@Override
	public WeatherState getAge() {
		return weatherState;
	}

	@Override
	public Optional<BlockState> getNext(BlockState state) {
		Block next = UFObjects.COPPER_OXIDATION.get(state.getBlock());
		return Optional.ofNullable(next).map(block -> block.withPropertiesOf(state));
	}

	@Override
	public boolean isRandomlyTicking(BlockState state) {
		return UFObjects.COPPER_OXIDATION.containsKey(state.getBlock());
	}

	@Override
	public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		//? if >=1.20.5 {
		changeOverTime(state, level, pos, random);
		//?} else {
		/*onRandomTick(state, level, pos, random);
		*///?}
	}
}

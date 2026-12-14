package net.toopa.unusual_furniture.common.block;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

public class CopperCeilingLampBlock extends CeilingLampBlock {

	public CopperCeilingLampBlock(Properties properties) {
		super(properties);
	}

	@Override
	public SoundEvent getToggleSound() {
		return SoundEvents.COPPER_STEP;
	}
}

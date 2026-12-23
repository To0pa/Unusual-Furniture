package net.to0pa.unusual_furniture.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import net.to0pa.unusual_furniture.common.block.WaterPlantsBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.Vec3;

//? if <26.1 {
import com.llamalad7.mixinextras.sugar.Local;
import net.to0pa.unusual_furniture.common.reg.UFBlockTags;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
//?}

@Mixin(BlockBehaviour.BlockStateBase.class)
abstract class BlockStateBaseMixin {

	/** Keeps the plants of single water plants centred, and the ones in a pot (since 26.1 the client's BlockStateBaseMixin does that, as there is no level here). */
	@ModifyReturnValue(method = "getOffset", at = @At("RETURN"))
	//? if <26.1 {
	private Vec3 unusual_furniture$adjustOffset(
			Vec3 original,
			@Local(argsOnly = true) BlockGetter level,
			@Local(argsOnly = true) BlockPos pos
	) {
	//?} else {
	/*private Vec3 unusual_furniture$adjustOffset(Vec3 original) {
	*///?}
		if (original.equals(Vec3.ZERO)) {
			return original;
		}

		BlockBehaviour.BlockStateBase self = (BlockBehaviour.BlockStateBase) (Object) this;

		if (self.getBlock() instanceof WaterPlantsBlock
				&& self.getValue(WaterPlantsBlock.PLANT_TYPE) == 0) {
			return Vec3.ZERO;
		}

		//? if <26.1 {
		if (!self.is(UFBlockTags.POT_PLANTABLE)) {
			return original;
		}

		if (level instanceof LevelReader reader && !reader.hasChunkAt(pos)) {
			return original;
		}

		BlockState below = level.getBlockState(pos.below());
		return below.is(UFBlockTags.POT) ? Vec3.ZERO : original;
		//?} else {
		/*return original;
		*///?}
	}
}

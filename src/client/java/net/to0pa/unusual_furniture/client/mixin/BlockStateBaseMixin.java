package net.to0pa.unusual_furniture.client.mixin;

//? if >=26.1 {
/*import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.kikugie.fletching_table.mixin.MixinEnvironment;
import net.to0pa.unusual_furniture.common.reg.UFBlockTags;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.Vec3;

// Centres the plants that stand in a pot. The offset only knows the position since 26.1, so the pot is looked up in the
// client's level: it is what draws the plant and picks its outline, whichever renderer is installed.
@MixinEnvironment(type = MixinEnvironment.Env.CLIENT)
@Mixin(BlockBehaviour.BlockStateBase.class)
abstract class BlockStateBaseMixin {

	@ModifyReturnValue(method = "getOffset", at = @At("RETURN"))
	private Vec3 unusual_furniture$centreInPot(Vec3 original, @Local(argsOnly = true) BlockPos pos) {
		Minecraft minecraft = Minecraft.getInstance();
		// Vanilla blocks ask for their shape while they are registered, before there is a client or any tag
		if (original.equals(Vec3.ZERO) || minecraft == null || minecraft.level == null) {
			return original;
		}
		boolean inPot = ((BlockBehaviour.BlockStateBase) (Object) this).is(UFBlockTags.POT_PLANTABLE)
				&& minecraft.level.getBlockState(pos.below()).is(UFBlockTags.POT);
		return inPot ? Vec3.ZERO : original;
	}
}
*///?}

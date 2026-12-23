package net.to0pa.unusual_furniture.client.mixin;

//? if <26.1 {
import com.mojang.blaze3d.vertex.PoseStack;
import dev.kikugie.fletching_table.mixin.MixinEnvironment;
import net.to0pa.unusual_furniture.client.renderer.ClothRenderer;
import net.to0pa.unusual_furniture.client.renderer.FrostRenderer;
import net.to0pa.unusual_furniture.common.cloth.Cloth;
import net.to0pa.unusual_furniture.common.frost.Frost;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.Camera;
//? if >=1.21 {
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
//?}
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;

@MixinEnvironment(type = MixinEnvironment.Env.CLIENT)
@Mixin(LevelRenderer.class)
class LevelRendererMixin {

	/**
	 * At the end of block entities, before block breaking cracks (keeps Iris in {@code BLOCK_ENTITIES} /
	 * {@code gbuffers_block} instead of {@code DESTROY} / {@code gbuffers_damagedblock}).
	 * Cloths render before frost so frost sits on top when both are present.
	 */
	//? if >=1.21 {
	@Inject(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;checkPoseStack(Lcom/mojang/blaze3d/vertex/PoseStack;)V", ordinal = 1))
	private void unusual_furniture$renderOverlays(DeltaTracker deltaTracker, boolean renderBlockOutline, Camera camera, GameRenderer gameRenderer, LightTexture lightTexture, Matrix4f frustumMatrix, Matrix4f projectionMatrix, CallbackInfo ci) {
		ClientLevel level = Minecraft.getInstance().level;
		if (level == null || (Cloth.clientCloths(level).isEmpty() && Frost.clientPositions(level).isEmpty())) {
			return;
		}
		// The camera rotation is in the model view matrix
		PoseStack poseStack = new PoseStack();
		ClothRenderer.render(camera.getPosition(), poseStack);
		FrostRenderer.render(camera.getPosition(), poseStack);
	}
	//?} else {
	/*@Inject(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;checkPoseStack(Lcom/mojang/blaze3d/vertex/PoseStack;)V", ordinal = 1))
	private void unusual_furniture$renderOverlays(PoseStack poseStack, float partialTick, long finishNanoTime, boolean renderBlockOutline, Camera camera, GameRenderer gameRenderer, LightTexture lightTexture, Matrix4f projectionMatrix, CallbackInfo ci) {
		// The camera rotation is in the level's pose stack
		ClothRenderer.render(camera.getPosition(), poseStack);
		FrostRenderer.render(camera.getPosition(), poseStack);
	}
	*///?}
}
//?}

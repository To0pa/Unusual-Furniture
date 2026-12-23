package net.to0pa.unusual_furniture.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.to0pa.unusual_furniture.common.entity.PlushEntity;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;

//? if <26.1 {
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
//?} else {
/*import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
*///?}

/** Draws the plush item model as it was drawn by the plush blocks, turned by the plush rotation. */
//? if <26.1 {
public class PlushRenderer extends EntityRenderer<PlushEntity> {

	private final ItemRenderer itemRenderer;
//?} else {
/*public class PlushRenderer extends EntityRenderer<PlushEntity, PlushRenderer.State> {

	private final ItemModelResolver itemModelResolver;
*///?}

	public PlushRenderer(EntityRendererProvider.Context context) {
		super(context);
		//? if <26.1 {
		this.itemRenderer = context.getItemRenderer();
		//?} else {
		/*this.itemModelResolver = context.getItemModelResolver();
		*///?}
		this.shadowRadius = 0.3F;
		this.shadowStrength = 0.6F;
	}

	//? if <26.1 {
	@Override
	public void render(PlushEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
		if (entity.getItem().isEmpty()) {
			return;
		}
		poseStack.pushPose();
		moveToModel(poseStack, entity.getRotationDegrees());
		itemRenderer.renderStatic(entity.getItem(), ItemDisplayContext.NONE, packedLight, OverlayTexture.NO_OVERLAY,
				poseStack, buffer, entity.level(), entity.getId());
		poseStack.popPose();
		super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
	}

	@Override
	@SuppressWarnings("deprecation")
	public ResourceLocation getTextureLocation(PlushEntity entity) {
		return TextureAtlas.LOCATION_BLOCKS;
	}
	//?} else {
	/*@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(PlushEntity entity, State state, float partialTick) {
		super.extractRenderState(entity, state, partialTick);
		state.rotationDegrees = entity.getRotationDegrees();
		itemModelResolver.updateForNonLiving(state.item, entity.getItem(), ItemDisplayContext.NONE, entity);
	}

	@Override
	public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
		if (state.item.isEmpty()) {
			return;
		}
		poseStack.pushPose();
		moveToModel(poseStack, state.rotationDegrees);
		state.item.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
		poseStack.popPose();
		super.submit(state, poseStack, collector, camera);
	}

	public static class State extends EntityRenderState {
		private final ItemStackRenderState item = new ItemStackRenderState();
		private float rotationDegrees;
	}
	*///?}

	private static void moveToModel(PoseStack poseStack, float rotationDegrees) {
		// The item renderer centres the model on the origin: lift it so its bottom is on the entity position
		poseStack.translate(0.0F, 0.5F, 0.0F);
		poseStack.mulPose(Axis.YP.rotationDegrees(-rotationDegrees));
	}
}

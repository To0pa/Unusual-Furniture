package net.to0pa.unusual_furniture.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.to0pa.unusual_furniture.common.entity.TableItemEntity;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;

//? if <26.1 {
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
//?} else {
/*import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
*///?}

/** Draws the item lying flat on the table, as an item frame on the floor would, with its top the way the placer looked. */
//? if <26.1 {
public class TableItemRenderer extends EntityRenderer<TableItemEntity> {
//?} else {
/*public class TableItemRenderer extends EntityRenderer<TableItemEntity, TableItemRenderer.State> {
*///?}

	private static final float ITEM_SCALE = 0.5F;

	//? if <26.1 {
	private final ItemRenderer itemRenderer;
	//?} else {
	/*private final ItemModelResolver itemModelResolver;
	*///?}

	public TableItemRenderer(EntityRendererProvider.Context context) {
		super(context);
		//? if <26.1 {
		this.itemRenderer = context.getItemRenderer();
		//?} else {
		/*this.itemModelResolver = context.getItemModelResolver();
		*///?}
	}

	//? if <26.1 {
	@Override
	public void render(TableItemEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
		ItemStack stack = entity.getItem();
		if (stack.isEmpty()) return;

		poseStack.pushPose();
		if (entity.isSliding()) {
			slideIn(poseStack, entity.getYaw(), entity.tickCount + partialTick);
		}
		BakedModel model = itemRenderer.getModel(stack, entity.level(), null, entity.getId());
		// Half of the thickness once scaled, so the item lies on the table: items are 1/16 thick, blocks a full cube
		layDown(poseStack, entity.getYaw(), model.isGui3d() ? 0.125F : 1.0F / 64.0F);
		itemRenderer.render(stack, ItemDisplayContext.FIXED, false, poseStack, buffer, packedLight, OverlayTexture.NO_OVERLAY, model);
		poseStack.popPose();
		super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
	}

	@Override
	@SuppressWarnings("deprecation")
	public ResourceLocation getTextureLocation(TableItemEntity entity) {
		return TextureAtlas.LOCATION_BLOCKS;
	}
	//?} else {
	/*@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(TableItemEntity entity, State state, float partialTick) {
		super.extractRenderState(entity, state, partialTick);
		state.yaw = entity.getYaw();
		state.sliding = entity.isSliding();
		itemModelResolver.updateForNonLiving(state.item, entity.getItem(), ItemDisplayContext.FIXED, entity);
	}

	@Override
	public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
		if (state.item.isEmpty()) {
			return;
		}
		poseStack.pushPose();
		if (state.sliding) {
			slideIn(poseStack, state.yaw, state.ageInTicks);
		}
		// How far the model goes behind its middle, the side that lies on the table
		layDown(poseStack, state.yaw, -(float) state.item.getModelBoundingBox().minZ * ITEM_SCALE);
		state.item.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
		poseStack.popPose();
		super.submit(state, poseStack, collector, camera);
	}

	public static class State extends EntityRenderState {
		private final ItemStackRenderState item = new ItemStackRenderState();
		private float yaw;
		private boolean sliding;
	}
	*///?}

	/** Slides in along the placer's look, slowing down at the end. */
	private static void slideIn(PoseStack poseStack, float yaw, float age) {
		float progress = Mth.clamp(age / TableItemEntity.SLIDE_TICKS, 0.0F, 1.0F);
		float left = 1.0F - progress;
		float distance = TableItemEntity.SLIDE_DISTANCE * left * left * left;
		float rad = yaw * Mth.DEG_TO_RAD;
		poseStack.translate(Mth.sin(rad) * distance, 0.0F, -Mth.cos(rad) * distance);
	}

	private static void layDown(PoseStack poseStack, float yaw, float lift) {
		poseStack.translate(0.0F, lift, 0.0F);
		poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
		poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
		poseStack.scale(ITEM_SCALE, ITEM_SCALE, ITEM_SCALE);
	}
}

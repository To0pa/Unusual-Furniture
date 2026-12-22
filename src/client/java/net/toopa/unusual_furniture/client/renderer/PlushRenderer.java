package net.toopa.unusual_furniture.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.toopa.unusual_furniture.common.entity.PlushEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;

/** Draws the plush item model as it was drawn by the plush blocks, turned by the plush rotation. */
public class PlushRenderer extends EntityRenderer<PlushEntity> {

	private final ItemRenderer itemRenderer;

	public PlushRenderer(EntityRendererProvider.Context context) {
		super(context);
		this.itemRenderer = context.getItemRenderer();
		this.shadowRadius = 0.3F;
		this.shadowStrength = 0.6F;
	}

	@Override
	public void render(PlushEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
		if (entity.getItem().isEmpty()) {
			return;
		}
		poseStack.pushPose();
		// The item renderer centres the model on the origin: lift it so its bottom is on the entity position
		poseStack.translate(0.0F, 0.5F, 0.0F);
		poseStack.mulPose(Axis.YP.rotationDegrees(-entity.getRotationDegrees()));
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
}

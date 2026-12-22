package net.to0pa.unusual_furniture.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.to0pa.unusual_furniture.common.entity.TableItemEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** Draws the item lying flat on the table, as an item frame on the floor would, with its top the way the placer looked. */
public class TableItemRenderer extends EntityRenderer<TableItemEntity> {

	private final ItemRenderer itemRenderer;

	public TableItemRenderer(EntityRendererProvider.Context context) {
		super(context);
		this.itemRenderer = context.getItemRenderer();
	}

	@Override
	public void render(TableItemEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
		ItemStack stack = entity.getItem();
		if (stack.isEmpty()) return;

		float yaw = entity.getYaw();
		poseStack.pushPose();

		if (entity.isSliding()) {
			// Slides in along the placer's look, slowing down at the end
			float progress = Mth.clamp((entity.tickCount + partialTick) / TableItemEntity.SLIDE_TICKS, 0.0F, 1.0F);
			float left = 1.0F - progress;
			float distance = TableItemEntity.SLIDE_DISTANCE * left * left * left;
			float rad = yaw * Mth.DEG_TO_RAD;
			poseStack.translate(Mth.sin(rad) * distance, 0.0F, -Mth.cos(rad) * distance);
		}

		BakedModel model = itemRenderer.getModel(stack, entity.level(), null, entity.getId());
		// Half of the thickness once scaled, so the item lies on the table: items are 1/16 thick, blocks a full cube
		float lift = model.isGui3d() ? 0.125F : 1.0F / 64.0F;
		poseStack.translate(0.0F, lift, 0.0F);
		poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
		poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
		poseStack.scale(0.5F, 0.5F, 0.5F);
		itemRenderer.render(stack, ItemDisplayContext.FIXED, false, poseStack, buffer, packedLight, OverlayTexture.NO_OVERLAY, model);

		poseStack.popPose();
		super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
	}

	@Override
	@SuppressWarnings("deprecation")
	public ResourceLocation getTextureLocation(TableItemEntity entity) {
		return TextureAtlas.LOCATION_BLOCKS;
	}
}

package net.to0pa.unusual_furniture.client.renderer;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.to0pa.unusual_furniture.client.model.DrawerModel;
import net.to0pa.unusual_furniture.common.block.DrawerBlock;
import net.to0pa.unusual_furniture.common.block.entity.DrawerBlockEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class DrawerRenderer implements BlockEntityRenderer<DrawerBlockEntity> {
	private final DrawerModel model;
	private static final Map<DrawerBlock, ResourceLocation> TEXTURE_CACHE = new ConcurrentHashMap<>();

	public DrawerRenderer(BlockEntityRendererProvider.Context context) {
		this.model = new DrawerModel(context.bakeLayer(DrawerModel.LAYER_LOCATION));
	}

	@Override
	public void render(DrawerBlockEntity blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
		poseStack.pushPose();

		poseStack.translate(0.5F, 1.5F, 0.5F);
		poseStack.scale(-1.0F, -1.0F, 1.0F);

		float open = blockEntity.getOpenNess(partialTick);

		float topProgress = Mth.clamp(open / 0.3333F, 0.0F, 1.0F);
		float bottomProgress = Mth.clamp(open / 0.4167F, 0.0F, 1.0F);

		topProgress = drawerCurve(topProgress);
		bottomProgress = drawerCurve(bottomProgress);

		this.model.getTop().z = -7.0F * topProgress;
		this.model.getBottom().z = -10.0F * bottomProgress;

		poseStack.mulPose(Axis.YP.rotationDegrees(switch (blockEntity.getBlockState().getValue(DrawerBlock.FACING)) {
			case EAST -> 90;
			case SOUTH -> 180;
			case WEST -> 270;
			default -> 0;
		}));

		ResourceLocation texture = getTexture((DrawerBlock) blockEntity.getBlockState().getBlock());
		//? if >=1.21 {
		this.model.renderToBuffer(poseStack, bufferSource.getBuffer(RenderType.entitySolid(texture)), packedLight, packedOverlay);
		//?} else {
		/*this.model.renderToBuffer(poseStack, bufferSource.getBuffer(RenderType.entitySolid(texture)), packedLight, packedOverlay, 1.0F, 1.0F, 1.0F, 1.0F);
		*///?}

		poseStack.popPose();
	}

	private static ResourceLocation getTexture(DrawerBlock block) {
		return TEXTURE_CACHE.computeIfAbsent(block, DrawerBlock::getDrawerTexture);
	}

	private static float drawerCurve(float progress) {
		progress = Mth.clamp(progress, 0.0F, 1.0F);

		float t2 = progress * progress;
		float t3 = t2 * progress;

		return 3.0F * t2 - 2.0F * t3;
	}
}

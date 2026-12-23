package net.to0pa.unusual_furniture.client.renderer;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.to0pa.unusual_furniture.client.model.DrawerModel;
import net.to0pa.unusual_furniture.common.block.DrawerBlock;
import net.to0pa.unusual_furniture.common.block.entity.DrawerBlockEntity;

import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;

//? if <26.1 {
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
//?} else {
/*import org.jspecify.annotations.Nullable;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;
*///?}

//? if <26.1 {
public class DrawerRenderer implements BlockEntityRenderer<DrawerBlockEntity> {
//?} else {
/*public class DrawerRenderer implements BlockEntityRenderer<DrawerBlockEntity, DrawerRenderer.State> {
*///?}
	private final DrawerModel model;
	private static final Map<DrawerBlock, ResourceLocation> TEXTURE_CACHE = new ConcurrentHashMap<>();

	public DrawerRenderer(BlockEntityRendererProvider.Context context) {
		this.model = new DrawerModel(context.bakeLayer(DrawerModel.LAYER_LOCATION));
	}

	//? if <26.1 {
	@Override
	public void render(DrawerBlockEntity blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
		BlockState blockState = blockEntity.getBlockState();
		poseStack.pushPose();
		moveToModel(poseStack, blockState);
		this.model.setupAnim(opennessOf(blockEntity, partialTick));
		//? if >=1.21 {
		this.model.renderToBuffer(poseStack, bufferSource.getBuffer(RenderType.entitySolid(getTexture(blockState))), packedLight, packedOverlay);
		//?} else {
		/*this.model.renderToBuffer(poseStack, bufferSource.getBuffer(RenderType.entitySolid(getTexture(blockState))), packedLight, packedOverlay, 1.0F, 1.0F, 1.0F, 1.0F);
		*///?}
		poseStack.popPose();
	}
	//?} else {
	/*@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(DrawerBlockEntity blockEntity, State state, float partialTick, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTick, cameraPosition, breakProgress);
		state.blockState = blockEntity.getBlockState();
		state.openness = opennessOf(blockEntity, partialTick);
	}

	@Override
	public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
		if (state.blockState == null) {
			return;
		}
		poseStack.pushPose();
		moveToModel(poseStack, state.blockState);
		collector.submitModel(this.model, state.openness, poseStack, getTexture(state.blockState), state.lightCoords, OverlayTexture.NO_OVERLAY, 0, state.breakProgress);
		poseStack.popPose();
	}

	public static class State extends BlockEntityRenderState {
		private @Nullable BlockState blockState;
		private DrawerModel.Openness openness = new DrawerModel.Openness(0.0F, 0.0F);
	}
	*///?}

	private static void moveToModel(PoseStack poseStack, BlockState state) {
		poseStack.translate(0.5F, 1.5F, 0.5F);
		poseStack.scale(-1.0F, -1.0F, 1.0F);
		poseStack.mulPose(Axis.YP.rotationDegrees(switch (state.getValue(DrawerBlock.FACING)) {
			case EAST -> 90;
			case SOUTH -> 180;
			case WEST -> 270;
			default -> 0;
		}));
	}

	private static DrawerModel.Openness opennessOf(DrawerBlockEntity blockEntity, float partialTick) {
		float open = blockEntity.getOpenNess(partialTick);
		return new DrawerModel.Openness(drawerCurve(open / 0.3333F), drawerCurve(open / 0.4167F));
	}

	private static ResourceLocation getTexture(BlockState state) {
		return TEXTURE_CACHE.computeIfAbsent((DrawerBlock) state.getBlock(), DrawerBlock::getDrawerTexture);
	}

	private static float drawerCurve(float progress) {
		progress = Mth.clamp(progress, 0.0F, 1.0F);

		float t2 = progress * progress;
		float t3 = t2 * progress;

		return 3.0F * t2 - 2.0F * t3;
	}
}

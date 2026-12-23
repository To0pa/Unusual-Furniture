package net.to0pa.unusual_furniture.client.renderer;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.to0pa.unusual_furniture.client.model.WallClockModel;
import net.to0pa.unusual_furniture.common.block.WallClockBlock;
import net.to0pa.unusual_furniture.common.block.entity.WallClockBlockEntity;

import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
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
public class WallClockRenderer implements BlockEntityRenderer<WallClockBlockEntity> {
//?} else {
/*public class WallClockRenderer implements BlockEntityRenderer<WallClockBlockEntity, WallClockRenderer.State> {
*///?}
	private static final long TICKS_PER_DAY = 24000L;
	private static final long MINUTES_PER_DAY = 24L * 60L;
	private static final long CLOCK_FACE_OFFSET_TICKS = 6000L;

	private final WallClockModel model;
	private static final Map<WallClockBlock, ResourceLocation> TEXTURE_CACHE = new ConcurrentHashMap<>();

	public WallClockRenderer(BlockEntityRendererProvider.Context context) {
		this.model = new WallClockModel(context.bakeLayer(WallClockModel.LAYER_LOCATION));
	}

	//? if <26.1 {
	@Override
	public void render(WallClockBlockEntity blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
		Level level = blockEntity.getLevel();
		BlockState blockState = blockEntity.getBlockState();
		if (level == null || !(blockState.getBlock() instanceof WallClockBlock clock)) return;

		poseStack.pushPose();
		moveToModel(poseStack, blockState);
		this.model.setupAnim(handsAt(level));
		//? if >=1.21 {
		this.model.renderToBuffer(poseStack, bufferSource.getBuffer(RenderType.entityTranslucent(getTexture(clock))), packedLight, packedOverlay);
		//?} else {
		/*this.model.renderToBuffer(poseStack, bufferSource.getBuffer(RenderType.entityTranslucent(getTexture(clock))), packedLight, packedOverlay, 1.0F, 1.0F, 1.0F, 1.0F);
		*///?}
		poseStack.popPose();
	}
	//?} else {
	/*@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(WallClockBlockEntity blockEntity, State state, float partialTick, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTick, cameraPosition, breakProgress);
		state.blockState = blockEntity.getBlockState();
		Level level = blockEntity.getLevel();
		if (level != null) {
			state.hands = handsAt(level);
		}
	}

	@Override
	public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
		if (state.blockState == null || !(state.blockState.getBlock() instanceof WallClockBlock clock)) {
			return;
		}
		poseStack.pushPose();
		moveToModel(poseStack, state.blockState);
		collector.submitModel(this.model, state.hands, poseStack, getTexture(clock), state.lightCoords, OverlayTexture.NO_OVERLAY, 0, state.breakProgress);
		poseStack.popPose();
	}

	public static class State extends BlockEntityRenderState {
		private @Nullable BlockState blockState;
		private WallClockModel.Hands hands = new WallClockModel.Hands(0.0F, 0.0F);
	}
	*///?}

	private static void moveToModel(PoseStack poseStack, BlockState state) {
		poseStack.translate(0.5F, 1.5F, 0.5F);
		poseStack.scale(-1.0F, -1.0F, 1.0F);
		poseStack.mulPose(Axis.YP.rotationDegrees(switch (state.getValue(WallClockBlock.FACING)) {
			case SOUTH -> 180;
			case WEST -> 270;
			case EAST -> 90;
			default -> 0;
		}));
	}

	private static WallClockModel.Hands handsAt(Level level) {
		//? if <26.1 {
		long dayTime = level.getDayTime();
		//?} else {
		/*long dayTime = level.getDefaultClockTime();
		*///?}
		long clockTicks = Math.floorMod(dayTime + CLOCK_FACE_OFFSET_TICKS, TICKS_PER_DAY);
		int totalMinutes = (int) (clockTicks * MINUTES_PER_DAY / TICKS_PER_DAY);

		int minute = totalMinutes % 60;
		int hour = totalMinutes % (12 * 60);

		return new WallClockModel.Hands(hour * 0.5F, minute * 6F);
	}

	private static ResourceLocation getTexture(WallClockBlock block) {
		return TEXTURE_CACHE.computeIfAbsent(block, WallClockBlock::getClockTexture);
	}
}

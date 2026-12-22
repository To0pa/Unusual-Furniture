package net.to0pa.unusual_furniture.client.renderer;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.to0pa.unusual_furniture.UnusualFurniture;
import net.to0pa.unusual_furniture.common.frost.Frost;
import net.to0pa.unusual_furniture.common.network.FrostSyncPayload;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Draws frost over frosted blocks, painted on the blocks' own models by an {@link OverlayRenderer}.
 * <ul>
 * <li>Faces looking up get {@code frost_top}, tiled on x and z.</li>
 * <li>Faces looking sideways get {@code frost_side} hanging from the top of the face. Sides shorter than 8 pixels
 * show the bottom of the frost band, its drips. Sides narrower than a block show the left half of the texture from
 * their left edge and the right half from their right edge.</li>
 * <li>Frost spills a few pixels onto the top of an unfrosted block next to it that touches it at the same height,
 * see {@link FrostEdges}.</li>
 * </ul>
 */
public final class FrostRenderer {

	/** The side texture's frost band ends here; shorter sides start this many rows up from it. */
	private static final int SIDE_BAND = 8;
	private static final OverlayRenderer OVERLAY = new OverlayRenderer("frost",
			UnusualFurniture.id("textures/block/frost_top.png"),
			UnusualFurniture.id("textures/block/frost_side.png"),
			SIDE_BAND);

	private FrostRenderer() {
	}

	public static void handleSync(FrostSyncPayload payload) {
		ClientLevel level = Minecraft.getInstance().level;
		if (level == null) {
			return;
		}
		Frost.applySync(level, payload);
		if (payload.reset()) {
			OVERLAY.forgetAll(level);
		} else {
			OVERLAY.forgetOtherLevel(level);
		}
		for (long pos : payload.removed()) {
			OVERLAY.forget(pos);
		}
	}

	public static void clearPositions() {
		OVERLAY.clearPositions();
	}

	public static void clearCache() {
		OVERLAY.clearCache();
	}

	/** @param poseStack the level's pose stack, empty when the camera rotation is in the model view matrix */
	public static void render(Camera camera, PoseStack poseStack) {
		Minecraft minecraft = Minecraft.getInstance();
		ClientLevel level = minecraft.level;
		if (level == null) {
			return;
		}
		LongSet positions = Frost.clientPositions(level);
		if (positions.isEmpty()) {
			return;
		}

		Vec3 cam = camera.getPosition();
		double maxDistance = minecraft.options.getEffectiveRenderDistance() * 16.0;
		double maxDistanceSqr = maxDistance * maxDistance;
		Map<OverlayRenderer.Mesh, List<Visible>> visible = new IdentityHashMap<>();
		BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
		for (LongIterator iterator = positions.iterator(); iterator.hasNext(); ) {
			long packed = iterator.nextLong();
			cursor.set(packed);
			if (SubLevels.toWorld(cursor, Vec3.atCenterOf(cursor)).distanceToSqr(cam) > maxDistanceSqr) {
				continue;
			}
			BlockState state = level.getBlockState(cursor);
			if (!Frost.canFrost(state)) {
				continue;
			}
			OverlayRenderer.Mesh mesh = OVERLAY.meshAt(level, cursor, packed, state, OverlayRenderer.Surroundings.NONE);
			if (mesh.renderType() != null) {
				visible.computeIfAbsent(mesh, key -> new ArrayList<>()).add(new Visible(cursor.immutable(), state));
			}
		}
		if (visible.isEmpty()) {
			return;
		}

		MultiBufferSource.BufferSource buffers = minecraft.renderBuffers().bufferSource();
		// One texture at a time: the buffer source draws a batch as soon as another render type is asked for
		// Deeper polygon offset than cloths so frost wins cleanly when both cover the same face
		RenderSystem.polygonOffset(-2.0F, -20.0F);
		RenderSystem.enablePolygonOffset();
		try {
			visible.forEach((mesh, list) -> {
				RenderType renderType = mesh.renderType();
				if (renderType == null) {
					return;
				}
				VertexConsumer consumer = buffers.getBuffer(renderType);
				for (Visible entry : list) {
					OVERLAY.draw(consumer, poseStack, level, entry.pos(), entry.state(), mesh, cam);
				}
				buffers.endBatch(renderType);
			});

			VertexConsumer edges = buffers.getBuffer(FrostEdges.renderType());
			visible.values().forEach(list -> list.forEach(entry -> FrostEdges.draw(edges, poseStack, level, entry.pos(), entry.state(), cam)));
			buffers.endBatch(FrostEdges.renderType());
		} finally {
			RenderSystem.polygonOffset(0.0F, 0.0F);
			RenderSystem.disablePolygonOffset();
		}
	}

	private record Visible(BlockPos pos, BlockState state) {
	}
}

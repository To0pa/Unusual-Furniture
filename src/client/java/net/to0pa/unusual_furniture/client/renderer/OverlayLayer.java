package net.to0pa.unusual_furniture.client.renderer;

import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

//? if >=26.1 {
/*import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.LayeringTransform;
import net.minecraft.client.renderer.rendertype.RenderSetup;
*///?}

/** How far an overlay is pulled towards the camera, so it doesn't flicker with the block it covers. */
enum OverlayLayer {
	CLOTH(1.0F),
	/** Further than cloths, so frost wins cleanly when both cover the same face. */
	FROST(2.0F);

	private final float depth;

	OverlayLayer(float depth) {
		this.depth = depth;
	}

	//? if <26.1 {
	RenderType renderType(ResourceLocation texture) {
		return RenderType.entityCutoutNoCull(texture);
	}

	/** Draws the batches ended by {@code drawing} on this layer. */
	void draw(Runnable drawing) {
		RenderSystem.polygonOffset(-depth, -10.0F * depth);
		RenderSystem.enablePolygonOffset();
		try {
			drawing.run();
		} finally {
			RenderSystem.polygonOffset(0.0F, 0.0F);
			RenderSystem.disablePolygonOffset();
		}
	}
	//?} else {
	/*RenderType renderType(ResourceLocation texture) {
		// The vanilla pipeline of entityCutout, which shader packs know
		return RenderType.create("unusual_furniture_overlay", RenderSetup.builder(RenderPipelines.ENTITY_CUTOUT)
				.withTexture("Sampler0", texture)
				.useLightmap()
				.useOverlay()
				.setLayeringTransform(new LayeringTransform("unusual_furniture_overlay",
						stack -> RenderSystem.getProjectionType().applyLayeringTransform(stack, depth)))
				.createRenderSetup());
	}

	// The offset is part of the render type
	void draw(Runnable drawing) {
		drawing.run();
	}
	*///?}
}

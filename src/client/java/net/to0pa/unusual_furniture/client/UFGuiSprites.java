package net.to0pa.unusual_furniture.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
//? if >=26.1 {
/*import net.minecraft.client.renderer.RenderPipelines;
*///?}

/**
 * Draws the mod's GUI sprites ({@code textures/gui/sprites/<path>.png}).
 * Before 1.20.2 there is no GUI sprite atlas, so the sprite's texture is drawn whole.
 */
public final class UFGuiSprites {

	private UFGuiSprites() {
	}

	public static void blit(GuiGraphics graphics, ResourceLocation sprite, int x, int y, int width, int height) {
		//? if >=26.1 {
		/*graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, width, height);
		*///?} else if >=1.20.2 {
		graphics.blitSprite(sprite, x, y, width, height);
		//?} else {
		/*ResourceLocation texture = ResourceLocation.fromNamespaceAndPath(sprite.getNamespace(), "textures/gui/sprites/" + sprite.getPath() + ".png");
		graphics.blit(texture, x, y, 0, 0, width, height, width, height);
		*///?}
	}
}

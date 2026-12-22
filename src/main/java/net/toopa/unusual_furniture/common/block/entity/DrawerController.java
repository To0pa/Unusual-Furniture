package net.toopa.unusual_furniture.common.block.entity;

import net.minecraft.util.Mth;

public class DrawerController {
	private boolean shouldBeOpen;
	private float openness;
	private float oOpenness;

	public void tickDrawer() {
		this.oOpenness = this.openness;
		float f = 0.1F;
		if (!this.shouldBeOpen && this.openness > 0.0F) {
			this.openness = Math.max(this.openness - 0.1F, 0.0F);
		} else if (this.shouldBeOpen && this.openness < 1.0F) {
			this.openness = Math.min(this.openness + 0.1F, 1.0F);
		}
	}

	public float getOpenness(float f) {
		return Mth.lerp(f, this.oOpenness, this.openness);
	}

	public void shouldBeOpen(boolean open) {
		this.shouldBeOpen = open;
	}
}

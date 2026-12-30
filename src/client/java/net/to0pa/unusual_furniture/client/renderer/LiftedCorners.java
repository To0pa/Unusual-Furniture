package net.to0pa.unusual_furniture.client.renderer;

import java.util.List;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.Direction;
import net.minecraft.util.Mth;

/**
 * Where the corners of an overlay's quads are drawn: lifted off the block so they don't flicker with it.
 * <p>
 * Moving each quad along its own normal only would pull the quads apart and leave a line open along every edge they
 * share. So a corner touching other quads moves until it is lifted from all of them, where their lifted planes meet.
 * Quads hidden by the block next to them don't count: reaching towards them would overlap that block's overlay.
 */
final class LiftedCorners {

	private static final int CORNERS = 4;
	/** A fall hangs slightly in front of its side, so corners that meet can be a bit more than that apart. */
	private static final float TOUCHING = 2.0E-3F;
	/** Below this, two normals are too close to parallel for their planes to meet nearby. */
	private static final float MIN_TURN_SQR = 0.05F;

	private final List<OverlayRenderer.OverlayQuad> quads;
	private final float lift;
	/** By covered sides, as {@link #sideBit} flags. */
	private final float[] @Nullable [][] cache = new float[1 << Direction.values().length][][];

	LiftedCorners(List<OverlayRenderer.OverlayQuad> quads, float lift) {
		this.quads = quads;
		this.lift = lift;
	}

	static int sideBit(Direction side) {
		return 1 << side.ordinal();
	}

	/** The lifted corners of each quad, in the order of the quads, when the blocks around cover these sides. */
	float[][] get(int coveredSides) {
		float[][] corners = cache[coveredSides];
		if (corners == null) {
			corners = new float[quads.size()][];
			for (int i = 0; i < corners.length; i++) {
				corners[i] = lift(quads.get(i), coveredSides);
			}
			cache[coveredSides] = corners;
		}
		return corners;
	}

	private float[] lift(OverlayRenderer.OverlayQuad quad, int coveredSides) {
		float[] lifted = quad.xyz().clone();
		for (int corner = 0; corner < CORNERS; corner++) {
			float x = quad.xyz()[corner * 3], y = quad.xyz()[corner * 3 + 1], z = quad.xyz()[corner * 3 + 2];
			float[] normal = quad.normal();
			float[] move = {normal[0] * lift, normal[1] * lift, normal[2] * lift};
			// Directions the corner can't move in anymore without leaving a plane it was already put on
			float[][] fixed = {normal, null, null};
			int fixedCount = 1;
			for (OverlayRenderer.OverlayQuad other : quads) {
				if (fixedCount == fixed.length) {
					break;
				}
				if (other == quad || isCovered(other, coveredSides)) {
					continue;
				}
				float[] turn = other.normal().clone();
				for (int i = 0; i < fixedCount; i++) {
					float along = dot(turn, fixed[i]);
					for (int axis = 0; axis < 3; axis++) {
						turn[axis] -= along * fixed[i][axis];
					}
				}
				float turnSqr = dot(turn, turn);
				if (turnSqr < MIN_TURN_SQR || !touchesOutline(other.xyz(), x, y, z)) {
					continue;
				}
				float[] plane = other.xyz();
				float[] fromCorner = {plane[0] - x - move[0], plane[1] - y - move[1], plane[2] - z - move[2]};
				float missing = lift + dot(fromCorner, other.normal());
				float length = Mth.sqrt(turnSqr);
				for (int axis = 0; axis < 3; axis++) {
					move[axis] += turn[axis] * missing / turnSqr;
					turn[axis] /= length;
				}
				fixed[fixedCount++] = turn;
			}
			for (int axis = 0; axis < 3; axis++) {
				lifted[corner * 3 + axis] += move[axis];
			}
		}
		return lifted;
	}

	private static boolean isCovered(OverlayRenderer.OverlayQuad quad, int coveredSides) {
		Direction cullFace = quad.cullFace();
		return cullFace != null && (coveredSides & sideBit(cullFace)) != 0;
	}

	/** Whether the point is on one of the quad's edges, not only on one of its corners: a long edge can meet several quads. */
	private static boolean touchesOutline(float[] xyz, float x, float y, float z) {
		for (int i = 0; i < CORNERS; i++) {
			int from = i * 3, to = (i + 1) % CORNERS * 3;
			float edgeX = xyz[to] - xyz[from], edgeY = xyz[to + 1] - xyz[from + 1], edgeZ = xyz[to + 2] - xyz[from + 2];
			float pointX = x - xyz[from], pointY = y - xyz[from + 1], pointZ = z - xyz[from + 2];
			float lengthSqr = edgeX * edgeX + edgeY * edgeY + edgeZ * edgeZ;
			float along = lengthSqr == 0 ? 0 : Mth.clamp((pointX * edgeX + pointY * edgeY + pointZ * edgeZ) / lengthSqr, 0, 1);
			float awayX = pointX - along * edgeX, awayY = pointY - along * edgeY, awayZ = pointZ - along * edgeZ;
			if (awayX * awayX + awayY * awayY + awayZ * awayZ <= TOUCHING * TOUCHING) {
				return true;
			}
		}
		return false;
	}

	private static float dot(float[] a, float[] b) {
		return a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
	}
}

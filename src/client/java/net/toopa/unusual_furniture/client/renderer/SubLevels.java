package net.toopa.unusual_furniture.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
//? if >=1.21 && <26.1 {
import org.joml.Quaternionf;

import dev.ryanhcode.sable.companion.ClientSubLevelAccess;
import dev.ryanhcode.sable.companion.SableCompanion;
import dev.ryanhcode.sable.companion.math.Pose3dc;
//?}

final class SubLevels {

	private SubLevels() {
	}

	static Vec3 toWorld(BlockPos pos, Vec3 point) {
		//? if >=1.21 && <26.1 {
		ClientSubLevelAccess subLevel = SableCompanion.INSTANCE.getContainingClient(pos);
		if (subLevel != null) {
			return subLevel.renderPose().transformPosition(point);
		}
		//?}
		return point;
	}

	static Vec3 toBlockSpace(BlockPos pos, Vec3 point) {
		//? if >=1.21 && <26.1 {
		ClientSubLevelAccess subLevel = SableCompanion.INSTANCE.getContainingClient(pos);
		if (subLevel != null) {
			return subLevel.renderPose().transformPositionInverse(point);
		}
		//?}
		return point;
	}

	static void moveTo(PoseStack poseStack, BlockPos pos, Vec3 origin, Vec3 cam) {
		//? if >=1.21 && <26.1 {
		ClientSubLevelAccess subLevel = SableCompanion.INSTANCE.getContainingClient(pos);
		if (subLevel != null) {
			// Plot coordinates are too large for floats: subtract in doubles before anything goes in the pose stack
			Pose3dc pose = subLevel.renderPose();
			poseStack.translate(pose.position().x() - cam.x, pose.position().y() - cam.y, pose.position().z() - cam.z);
			poseStack.mulPose(new Quaternionf(pose.orientation()));
			poseStack.scale((float) pose.scale().x(), (float) pose.scale().y(), (float) pose.scale().z());
			poseStack.translate(origin.x - pose.rotationPoint().x(), origin.y - pose.rotationPoint().y(), origin.z - pose.rotationPoint().z());
			return;
		}
		//?}
		poseStack.translate(origin.x - cam.x, origin.y - cam.y, origin.z - cam.z);
	}
}

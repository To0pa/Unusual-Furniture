package net.to0pa.unusual_furniture.client.model;

import net.to0pa.unusual_furniture.UnusualFurniture;

import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

//? if <26.1 {
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.RenderType;
//?} else {
/*import net.minecraft.client.renderer.rendertype.RenderTypes;
*///?}

//? if <26.1 {
public class WallClockModel extends Model {
//?} else {
/*public class WallClockModel extends Model<WallClockModel.Hands> {
*///?}
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(UnusualFurniture.id("wall_clock"), "main_layer");

	private final ModelPart main;
	private final ModelPart minute;
	private final ModelPart hour;

	public WallClockModel(ModelPart root) {
		//? if <26.1 {
		super(RenderType::entityTranslucent);
		//?} else {
		/*super(root, RenderTypes::entityTranslucent);
		*///?}
		this.main = root.getChild("main");
		this.minute = this.main.getChild("minute");
		this.hour = this.main.getChild("hour");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition main = partdefinition.addOrReplaceChild("main", CubeListBuilder.create()
				.texOffs(0, 0)
				.addBox(-6.0F, -12.0F, 6.0F, 11.0F, 11.0F, 2.0F, new CubeDeformation(0.0F))
				.texOffs(0, 13)
				.addBox(-3.5F, -16.0F, 7.8F, 6.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 24.0F, 0.0F));

		PartDefinition minute = main.addOrReplaceChild("minute", CubeListBuilder.create(), PartPose.offset(-0.5F, -6.5F, 5.9F));
		minute.addOrReplaceChild("cube_r1", CubeListBuilder.create()
				.texOffs(12, 14)
				.addBox(-0.5F, -0.5F, 0.0F, 1.0F, 4.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -3.1416F));

		PartDefinition hour = main.addOrReplaceChild("hour", CubeListBuilder.create(), PartPose.offset(-0.5F, -6.5F, 5.8F));
		hour.addOrReplaceChild("cube_r2", CubeListBuilder.create()
				.texOffs(12, 13)
				.addBox(-0.5F, -0.5F, 0.0F, 4.0F, 1.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.5708F));

		return LayerDefinition.create(meshdefinition, 32, 32);
	}

	//? if >=26.1 {
	/*@Override
	*///?}
	public void setupAnim(Hands hands) {
		hour.zRot = hands.hourDegrees() * Mth.DEG_TO_RAD;
		minute.zRot = hands.minuteDegrees() * Mth.DEG_TO_RAD;
	}

	//? if >=1.21 && <26.1 {
	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int light, int overlay, int color) {
		main.render(poseStack, vertexConsumer, light, overlay, color);
	}
	//?} else if <1.21 {
	/*@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int light, int overlay, float red, float green, float blue, float alpha) {
		main.render(poseStack, vertexConsumer, light, overlay, red, green, blue, alpha);
	}
	*///?}

	/** Where the hands point, clockwise from the top. */
	public record Hands(float hourDegrees, float minuteDegrees) {
	}
}

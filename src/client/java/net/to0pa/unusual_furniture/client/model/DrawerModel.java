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

//? if <26.1 {
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.RenderType;
//?} else {
/*import net.minecraft.client.renderer.rendertype.RenderTypes;
*///?}

//? if <26.1 {
public class DrawerModel extends Model {
//?} else {
/*public class DrawerModel extends Model<DrawerModel.Openness> {
*///?}
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(UnusualFurniture.id("drawer"), "main_layer");
	private final ModelPart main;
	private final ModelPart top;
	private final ModelPart bottom;

	public DrawerModel(ModelPart root) {
		//? if <26.1 {
		super(RenderType::entitySolid);
		//?} else {
		/*super(root, RenderTypes::entitySolid);
		*///?}
		this.main = root.getChild("main");
		this.top = this.main.getChild("top");
		this.bottom = this.main.getChild("bottom");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition main = partdefinition.addOrReplaceChild("main", CubeListBuilder.create()
				.texOffs(0, 0)
				.addBox(-8.0F, -16.0F, -8.0F, 16.0F, 16.0F, 16.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 24.0F, 0.0F));

		main.addOrReplaceChild("top", CubeListBuilder.create()
				.texOffs(0, 32)
				.addBox(-7.0F, -13.0F, -8.001F, 14.0F, 6.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		main.addOrReplaceChild("bottom", CubeListBuilder.create()
				.texOffs(0, 32)
				.addBox(-7.0F, -7.0F, -8.001F, 14.0F, 6.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

		return LayerDefinition.create(meshdefinition, 64, 64);
	}

	//? if >=26.1 {
	/*@Override
	*///?}
	public void setupAnim(Openness openness) {
		top.z = -7.0F * openness.top();
		bottom.z = -10.0F * openness.bottom();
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

	/** How far each drawer is pulled out, from 0 to 1. */
	public record Openness(float top, float bottom) {
	}
}

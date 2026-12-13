package com.spiritsandstills.client.renderer;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;

public class SpiritWraithModel extends EntityModel<LivingEntityRenderState> {
	private final ModelPart head;
	private final ModelPart robe;
	private final ModelPart armLeft;
	private final ModelPart armRight;
	private final ModelPart tendril1;
	private final ModelPart tendril2;
	private final ModelPart tendril3;

	public SpiritWraithModel(ModelPart root) {
		super(root);
		this.head = root.getChild("head");
		this.robe = root.getChild("robe");
		this.armLeft = root.getChild("arm_left");
		this.armRight = root.getChild("arm_right");
		this.tendril1 = root.getChild("tendril_1");
		this.tendril2 = root.getChild("tendril_2");
		this.tendril3 = root.getChild("tendril_3");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild(
				"robe",
				CubeListBuilder.create().texOffs(0, 0).addBox(-4.0f, -12.0f, -3.0f, 8, 12, 6),
				PartPose.offset(0.0f, 24.0f, 0.0f)
		);
		root.addOrReplaceChild(
				"head",
				CubeListBuilder.create().texOffs(30, 0).addBox(-3.0f, -8.0f, -3.0f, 6, 8, 6),
				PartPose.offset(0.0f, 12.0f, 0.0f)
		);
		root.addOrReplaceChild(
				"face",
				CubeListBuilder.create().texOffs(0, 20).addBox(-2.0f, -6.0f, -3.6f, 4, 4, 1),
				PartPose.offset(0.0f, 12.0f, 0.0f)
		);
		root.addOrReplaceChild(
				"eye_left",
				CubeListBuilder.create().texOffs(50, 20).addBox(-2.0f, -5.0f, -3.8f, 1, 1, 1),
				PartPose.offset(0.0f, 12.0f, 0.0f)
		);
		root.addOrReplaceChild(
				"eye_right",
				CubeListBuilder.create().texOffs(50, 22).addBox(1.0f, -5.0f, -3.8f, 1, 1, 1),
				PartPose.offset(0.0f, 12.0f, 0.0f)
		);
		root.addOrReplaceChild(
				"core",
				CubeListBuilder.create().texOffs(12, 20).addBox(-1.5f, -9.0f, -3.8f, 3, 5, 2),
				PartPose.offset(0.0f, 24.0f, 0.0f)
		);
		root.addOrReplaceChild(
				"arm_left",
				CubeListBuilder.create().texOffs(24, 20).addBox(-2.0f, 0.0f, -1.0f, 2, 10, 2),
				PartPose.offset(-4.0f, 12.0f, 0.0f)
		);
		root.addOrReplaceChild(
				"arm_right",
				CubeListBuilder.create().texOffs(34, 20).addBox(0.0f, 0.0f, -1.0f, 2, 10, 2),
				PartPose.offset(4.0f, 12.0f, 0.0f)
		);
		root.addOrReplaceChild(
				"tendril_1",
				CubeListBuilder.create().texOffs(44, 20).addBox(0.0f, 0.0f, 0.0f, 1, 6, 1),
				PartPose.offset(-2.0f, 24.0f, 0.0f)
		);
		root.addOrReplaceChild(
				"tendril_2",
				CubeListBuilder.create().texOffs(44, 20).addBox(0.0f, 0.0f, 0.0f, 1, 7, 1),
				PartPose.offset(0.0f, 24.0f, 1.0f)
		);
		root.addOrReplaceChild(
				"tendril_3",
				CubeListBuilder.create().texOffs(44, 20).addBox(0.0f, 0.0f, 0.0f, 1, 5, 1),
				PartPose.offset(2.0f, 24.0f, -1.0f)
		);
		return LayerDefinition.create(mesh, 64, 64);
	}

	@Override
	public void setupAnim(LivingEntityRenderState state) {
		super.setupAnim(state);
		float time = state.ageInTicks;
		this.root.y = Mth.sin(time * 0.08f) * 0.9f;
		this.robe.yRot = Mth.sin(time * 0.05f) * 0.08f;
		this.head.yRot = (float) Math.toRadians(state.yRot - state.bodyRot) * 0.55f;
		this.head.xRot = (float) Math.toRadians(state.xRot) * 0.45f;
		this.armLeft.xRot = 0.35f + Mth.sin(time * 0.1f) * 0.22f;
		this.armRight.xRot = 0.35f + Mth.cos(time * 0.1f) * 0.22f;
		this.armLeft.zRot = 0.12f;
		this.armRight.zRot = -0.12f;
		this.tendril1.xRot = Mth.sin(time * 0.14f) * 0.25f;
		this.tendril2.xRot = Mth.sin(time * 0.14f + 1.1f) * 0.3f;
		this.tendril3.xRot = Mth.cos(time * 0.16f) * 0.24f;
	}
}

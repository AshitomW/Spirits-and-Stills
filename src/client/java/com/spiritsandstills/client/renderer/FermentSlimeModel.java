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

public class FermentSlimeModel extends EntityModel<LivingEntityRenderState> {
	private final ModelPart body;
	private final ModelPart core;
	private final ModelPart bubbleA;
	private final ModelPart bubbleB;
	private final ModelPart bubbleC;

	public FermentSlimeModel(ModelPart root) {
		super(root);
		this.body = root.getChild("body");
		this.core = root.getChild("core");
		this.bubbleA = root.getChild("bubble_a");
		this.bubbleB = root.getChild("bubble_b");
		this.bubbleC = root.getChild("bubble_c");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild(
				"body",
				CubeListBuilder.create().texOffs(0, 0).addBox(-5.0f, -8.0f, -5.0f, 10, 8, 10),
				PartPose.offset(0.0f, 24.0f, 0.0f)
		);
		root.addOrReplaceChild(
				"core",
				CubeListBuilder.create().texOffs(42, 0).addBox(-2.5f, -3.0f, -2.5f, 5, 3, 5),
				PartPose.offset(0.0f, 16.0f, 0.0f)
		);
		root.addOrReplaceChild(
				"eye_left",
				CubeListBuilder.create().texOffs(0, 20).addBox(-2.0f, -6.0f, -5.2f, 1, 1, 1),
				PartPose.offset(0.0f, 24.0f, 0.0f)
		);
		root.addOrReplaceChild(
				"eye_right",
				CubeListBuilder.create().texOffs(6, 20).addBox(1.0f, -6.0f, -5.2f, 1, 1, 1),
				PartPose.offset(0.0f, 24.0f, 0.0f)
		);
		root.addOrReplaceChild(
				"mouth",
				CubeListBuilder.create().texOffs(12, 20).addBox(-1.5f, -4.0f, -5.2f, 3, 1, 1),
				PartPose.offset(0.0f, 24.0f, 0.0f)
		);
		root.addOrReplaceChild(
				"bubble_a",
				CubeListBuilder.create().texOffs(24, 20).addBox(-3.0f, -2.5f, -1.0f, 2, 2, 2),
				PartPose.offset(0.0f, 16.0f, 0.0f)
		);
		root.addOrReplaceChild(
				"bubble_b",
				CubeListBuilder.create().texOffs(34, 20).addBox(1.0f, -3.5f, 1.0f, 1, 1, 1),
				PartPose.offset(0.0f, 16.0f, 0.0f)
		);
		root.addOrReplaceChild(
				"bubble_c",
				CubeListBuilder.create().texOffs(40, 20).addBox(0.0f, -2.0f, -3.0f, 1, 1, 1),
				PartPose.offset(0.0f, 16.0f, 0.0f)
		);
		return LayerDefinition.create(mesh, 64, 64);
	}

	@Override
	public void setupAnim(LivingEntityRenderState state) {
		super.setupAnim(state);
		float time = state.ageInTicks;
		float squish = 1.0f + Mth.sin(time * 0.28f) * 0.09f;
		this.body.yScale = squish;
		this.body.xScale = 1.0f / squish;
		this.body.zScale = 1.0f / squish;
		this.core.y = 16.0f - (squish - 1.0f) * 6.0f;
		this.bubbleA.y = 16.0f + Mth.sin(time * 0.22f) * 0.6f;
		this.bubbleB.y = 16.0f + Mth.cos(time * 0.3f) * 0.5f;
		this.bubbleC.y = 16.0f + Mth.sin(time * 0.26f + 1.4f) * 0.4f;
	}
}

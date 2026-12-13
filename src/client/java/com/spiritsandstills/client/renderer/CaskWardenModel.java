package com.spiritsandstills.client.renderer;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class CaskWardenModel extends EntityModel<CaskWardenRenderState> {
	private final ModelPart torso;
	private final ModelPart head;
	private final ModelPart spout;
	private final ModelPart armLeft;
	private final ModelPart armRight;
	private final ModelPart legLeft;
	private final ModelPart legRight;

	private final ModelPart witherGroup;
	private final ModelPart witherHeadLeft;
	private final ModelPart witherHeadRight;

	private final ModelPart dragonGroup;
	private final ModelPart wingLeft;
	private final ModelPart wingRight;
	private final ModelPart tail;

	private final ModelPart wardenGroup;
	private final ModelPart hood;
	private final ModelPart tendrilLeft;
	private final ModelPart tendrilRight;
	private final ModelPart tendrilMiddle;

	public CaskWardenModel(ModelPart root) {
		super(root);
		this.torso = root.getChild("torso");
		this.head = root.getChild("head");
		this.spout = root.getChild("spout");
		this.armLeft = root.getChild("arm_left");
		this.armRight = root.getChild("arm_right");
		this.legLeft = root.getChild("leg_left");
		this.legRight = root.getChild("leg_right");

		this.witherGroup = root.getChild("wither_group");
		this.witherHeadLeft = this.witherGroup.getChild("wither_head_left");
		this.witherHeadRight = this.witherGroup.getChild("wither_head_right");

		this.dragonGroup = root.getChild("dragon_group");
		this.wingLeft = this.dragonGroup.getChild("wing_left");
		this.wingRight = this.dragonGroup.getChild("wing_right");
		this.tail = this.dragonGroup.getChild("tail");

		this.wardenGroup = root.getChild("warden_group");
		this.hood = this.wardenGroup.getChild("hood");
		this.tendrilLeft = this.wardenGroup.getChild("tendril_left");
		this.tendrilRight = this.wardenGroup.getChild("tendril_right");
		this.tendrilMiddle = this.wardenGroup.getChild("tendril_middle");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();

		root.addOrReplaceChild(
				"torso",
				CubeListBuilder.create().texOffs(0, 0).addBox(-8.0f, -20.0f, -7.0f, 16, 22, 14),
				PartPose.offset(0.0f, 12.0f, 0.0f)
		);
		root.addOrReplaceChild(
				"head",
				CubeListBuilder.create().texOffs(0, 38).addBox(-5.0f, -10.0f, -5.0f, 10, 10, 10),
				PartPose.offset(0.0f, -8.0f, 0.0f)
		);
		root.addOrReplaceChild(
				"spout",
				CubeListBuilder.create().texOffs(42, 38).addBox(-1.0f, -4.0f, -1.0f, 2, 4, 2),
				PartPose.offset(0.0f, -18.0f, 0.0f)
		);
		root.addOrReplaceChild(
				"eye_left",
				CubeListBuilder.create().texOffs(92, 0).addBox(-3.0f, -6.0f, -5.2f, 1, 1, 1),
				PartPose.offset(0.0f, -8.0f, 0.0f)
		);
		root.addOrReplaceChild(
				"eye_right",
				CubeListBuilder.create().texOffs(96, 0).addBox(2.0f, -6.0f, -5.2f, 1, 1, 1),
				PartPose.offset(0.0f, -8.0f, 0.0f)
		);
		root.addOrReplaceChild(
				"mouth",
				CubeListBuilder.create().texOffs(92, 4).addBox(-3.0f, -2.5f, -5.2f, 6, 1, 1),
				PartPose.offset(0.0f, -8.0f, 0.0f)
		);
		root.addOrReplaceChild(
				"arm_left",
				CubeListBuilder.create().texOffs(64, 0).addBox(-2.0f, 0.0f, -3.0f, 4, 18, 6),
				PartPose.offset(-10.0f, -6.0f, 0.0f)
		);
		root.addOrReplaceChild(
				"arm_right",
				CubeListBuilder.create().texOffs(64, 0).addBox(-2.0f, 0.0f, -3.0f, 4, 18, 6),
				PartPose.offset(10.0f, -6.0f, 0.0f)
		);
		root.addOrReplaceChild(
				"leg_left",
				CubeListBuilder.create().texOffs(64, 26).addBox(-2.5f, 0.0f, -4.0f, 5, 10, 8),
				PartPose.offset(-3.5f, 14.0f, 0.0f)
		);
		root.addOrReplaceChild(
				"leg_right",
				CubeListBuilder.create().texOffs(64, 26).addBox(-2.5f, 0.0f, -4.0f, 5, 10, 8),
				PartPose.offset(4.5f, 14.0f, 0.0f)
		);

		PartDefinition wither = root.addOrReplaceChild(
				"wither_group", CubeListBuilder.create(), PartPose.offset(0.0f, 0.0f, 0.0f)
		);
		wither.addOrReplaceChild(
				"wither_head_left",
				CubeListBuilder.create().texOffs(0, 90).addBox(-3.0f, -3.0f, -3.0f, 6, 6, 6),
				PartPose.offset(-8.0f, -14.0f, 0.0f)
		);
		wither.addOrReplaceChild(
				"wither_head_right",
				CubeListBuilder.create().texOffs(0, 90).addBox(-3.0f, -3.0f, -3.0f, 6, 6, 6),
				PartPose.offset(8.0f, -14.0f, 0.0f)
		);
		wither.addOrReplaceChild(
				"wither_spike_left",
				CubeListBuilder.create().texOffs(24, 90).addBox(-0.5f, -6.0f, -0.5f, 1, 6, 1),
				PartPose.offset(-8.0f, -17.0f, 0.0f)
		);
		wither.addOrReplaceChild(
				"wither_spike_right",
				CubeListBuilder.create().texOffs(24, 90).addBox(-0.5f, -6.0f, -0.5f, 1, 6, 1),
				PartPose.offset(8.0f, -17.0f, 0.0f)
		);

		PartDefinition dragon = root.addOrReplaceChild(
				"dragon_group", CubeListBuilder.create(), PartPose.offset(0.0f, 0.0f, 0.0f)
		);
		dragon.addOrReplaceChild(
				"wing_left",
				CubeListBuilder.create().texOffs(64, 64).addBox(-24.0f, -1.0f, 0.0f, 14, 2, 20),
				PartPose.offset(0.0f, 6.0f, 0.0f)
		);
		dragon.addOrReplaceChild(
				"wing_right",
				CubeListBuilder.create().texOffs(64, 64).addBox(10.0f, -1.0f, 0.0f, 14, 2, 20),
				PartPose.offset(0.0f, 6.0f, 0.0f)
		);
		dragon.addOrReplaceChild(
				"tail",
				CubeListBuilder.create().texOffs(64, 88).addBox(-3.0f, 0.0f, 7.0f, 6, 6, 12),
				PartPose.offset(0.0f, 14.0f, 0.0f)
		);

		PartDefinition warden = root.addOrReplaceChild(
				"warden_group", CubeListBuilder.create(), PartPose.offset(0.0f, 0.0f, 0.0f)
		);
		warden.addOrReplaceChild(
				"hood",
				CubeListBuilder.create().texOffs(0, 64).addBox(-6.0f, -12.0f, -6.0f, 12, 12, 12),
				PartPose.offset(0.0f, -8.0f, 0.0f)
		);
		warden.addOrReplaceChild(
				"tendril_left",
				CubeListBuilder.create().texOffs(50, 64).addBox(0.0f, 0.0f, 0.0f, 1, 8, 1),
				PartPose.offset(-4.0f, -8.0f, 0.0f)
		);
		warden.addOrReplaceChild(
				"tendril_right",
				CubeListBuilder.create().texOffs(50, 64).addBox(0.0f, 0.0f, 0.0f, 1, 8, 1),
				PartPose.offset(3.0f, -8.0f, 0.0f)
		);
		warden.addOrReplaceChild(
				"tendril_middle",
				CubeListBuilder.create().texOffs(50, 64).addBox(0.0f, 0.0f, 0.0f, 1, 7, 1),
				PartPose.offset(0.0f, -8.0f, -4.0f)
		);
		warden.addOrReplaceChild(
				"warden_core",
				CubeListBuilder.create().texOffs(50, 78).addBox(-2.0f, -4.0f, -8.0f, 4, 8, 2),
				PartPose.offset(0.0f, 0.0f, 0.0f)
		);

		return LayerDefinition.create(mesh, 128, 128);
	}

	@Override
	public void setupAnim(CaskWardenRenderState state) {
		super.setupAnim(state);
		float time = state.ageInTicks;
		int form = state.form;

		this.root.x = 0.0f;
		this.root.y = 0.0f;
		this.root.z = 0.0f;

		boolean colossus = form == 0;
		boolean wither = form == 1;
		boolean dragon = form == 2;
		boolean warden = form == 3;

		this.witherGroup.visible = wither;
		this.dragonGroup.visible = dragon;
		this.wardenGroup.visible = warden;
		this.legLeft.visible = colossus;
		this.legRight.visible = colossus;
		this.head.visible = !warden;
		this.spout.visible = !warden;

		float swing = Mth.cos(state.walkAnimationPos * 0.6662f) * 0.7f * state.walkAnimationSpeed;
		this.armLeft.xRot = swing;
		this.armRight.xRot = -swing;
		this.legLeft.xRot = -swing;
		this.legRight.xRot = swing;
		this.torso.yRot = Mth.sin(time * 0.04f) * 0.04f;
		this.head.yRot = (float) Math.toRadians(state.yRot - state.bodyRot) * 0.5f;
		this.head.xRot = (float) Math.toRadians(state.xRot) * 0.35f;

		if (wither) {
			this.root.y = Mth.sin(time * 0.07f) * 0.12f;
			this.witherHeadLeft.yRot = Mth.sin(time * 0.09f) * 0.2f;
			this.witherHeadRight.yRot = Mth.cos(time * 0.09f) * 0.2f;
			this.armLeft.xRot = 0.25f + Mth.sin(time * 0.08f) * 0.15f;
			this.armRight.xRot = 0.25f + Mth.cos(time * 0.08f) * 0.15f;
		} else if (dragon) {
			this.root.y = Mth.sin(time * 0.05f) * 0.1f;
			float flap = Mth.sin(time * 0.18f) * 0.55f;
			this.wingLeft.zRot = flap;
			this.wingRight.zRot = -flap;
			this.tail.yRot = Mth.sin(time * 0.1f) * 0.16f;
			this.armLeft.xRot = 0.4f;
			this.armRight.xRot = 0.4f;
		} else if (warden) {
			this.wardenGroup.y = Mth.sin(time * 0.05f) * 0.08f;
			this.hood.xRot = Mth.sin(time * 0.06f) * 0.04f;
			this.tendrilLeft.zRot = Mth.sin(time * 0.12f) * 0.3f;
			this.tendrilRight.zRot = Mth.cos(time * 0.12f) * 0.3f;
			this.tendrilMiddle.xRot = Mth.sin(time * 0.14f) * 0.25f;
			this.armLeft.xRot = 0.55f + Mth.sin(time * 0.1f) * 0.12f;
			this.armRight.xRot = 0.55f + Mth.cos(time * 0.1f) * 0.12f;
		} else {
			this.root.y = Math.abs(Mth.sin(state.walkAnimationPos * 0.6662f)) * 0.06f * state.walkAnimationSpeed;
		}

		if (state.glitchTicks > 0) {
			this.root.x = Mth.sin(time * 2.3f) * 0.14f;
			this.root.z = Mth.cos(time * 2.9f) * 0.14f;
		}
	}
}

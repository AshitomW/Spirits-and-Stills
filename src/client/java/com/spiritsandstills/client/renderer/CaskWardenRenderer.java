package com.spiritsandstills.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.spiritsandstills.SpiritsAndStillsMod;
import com.spiritsandstills.entity.CaskWardenEntity;
import net.minecraft.client.model.animal.golem.IronGolemModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.dragon.EnderDragonModel;
import net.minecraft.client.model.monster.warden.WardenModel;
import net.minecraft.client.model.monster.wither.WitherBossModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Crackiness;

public class CaskWardenRenderer extends EntityRenderer<CaskWardenEntity, CaskWardenRenderState> {
	private static final Identifier GOLEM_TEX = Identifier.fromNamespaceAndPath(
			SpiritsAndStillsMod.MOD_ID, "textures/entity/cask_warden.png"
	);
	private static final Identifier WITHER_TEX = Identifier.fromNamespaceAndPath(
			SpiritsAndStillsMod.MOD_ID, "textures/entity/cask_warden_wither.png"
	);
	private static final Identifier DRAGON_TEX = Identifier.fromNamespaceAndPath(
			SpiritsAndStillsMod.MOD_ID, "textures/entity/cask_warden_dragon.png"
	);
	private static final Identifier WARDEN_TEX = Identifier.fromNamespaceAndPath(
			SpiritsAndStillsMod.MOD_ID, "textures/entity/cask_warden_warden.png"
	);

	private final IronGolemModel golemModel;
	private final WitherBossModel witherModel;
	private final EnderDragonModel dragonModel;
	private final WardenModel wardenModel;

	public CaskWardenRenderer(EntityRendererProvider.Context context) {
		super(context);
		this.shadowRadius = 1.0f;
		this.golemModel = new IronGolemModel(context.bakeLayer(ModelLayers.IRON_GOLEM));
		this.witherModel = new WitherBossModel(context.bakeLayer(ModelLayers.WITHER));
		this.dragonModel = new EnderDragonModel(context.bakeLayer(ModelLayers.ENDER_DRAGON));
		this.wardenModel = new WardenModel(context.bakeLayer(ModelLayers.WARDEN));
	}

	@Override
	public CaskWardenRenderState createRenderState() {
		return new CaskWardenRenderState();
	}

	@Override
	public void extractRenderState(CaskWardenEntity entity, CaskWardenRenderState state, float partialTick) {
		super.extractRenderState(entity, state, partialTick);
		state.form = entity.getForm();
		state.glitchTicks = entity.getGlitchTicks();
		state.bodyRot = entity.yBodyRot;
		state.yRot = entity.getYRot();
		state.xRot = entity.getXRot();
		state.walkAnimationPos = entity.walkAnimation.position(partialTick);
		state.walkAnimationSpeed = entity.walkAnimation.speed(partialTick);
		state.hasRedOverlay = entity.hurtTime > 0 || entity.deathTime > 0;

		state.golemState.ageInTicks = state.ageInTicks;
		state.golemState.bodyRot = state.bodyRot;
		state.golemState.yRot = state.yRot - state.bodyRot;
		state.golemState.xRot = state.xRot;
		state.golemState.walkAnimationPos = state.walkAnimationPos;
		state.golemState.walkAnimationSpeed = state.walkAnimationSpeed;
		state.golemState.attackTicksRemaining = Math.max(0.0f, entity.getAttackAnimationTick() - partialTick);
		state.golemState.crackiness = Crackiness.Level.NONE;

		state.witherState.ageInTicks = state.ageInTicks;
		state.witherState.bodyRot = state.bodyRot;
		state.witherState.yRot = state.yRot - state.bodyRot;
		state.witherState.xRot = state.xRot;
		state.witherState.isPowered = entity.getHealth() < entity.getMaxHealth() * 0.5f;
		state.witherState.xHeadRots[0] = state.xRot;
		state.witherState.yHeadRots[0] = state.yRot - state.bodyRot;

		state.dragonState.ageInTicks = state.ageInTicks;
		state.dragonState.flapTime = (entity.tickCount + partialTick) * 0.08f;
		state.dragonState.partialTicks = partialTick;
		state.dragonState.flightHistory.record(entity.getY(), entity.getYRot());

		state.wardenState.ageInTicks = state.ageInTicks;
		state.wardenState.bodyRot = state.bodyRot;
		state.wardenState.yRot = state.yRot - state.bodyRot;
		state.wardenState.xRot = state.xRot;
		state.wardenState.walkAnimationPos = state.walkAnimationPos;
		state.wardenState.walkAnimationSpeed = state.walkAnimationSpeed;
		state.wardenState.tendrilAnimation = (float) Math.abs(Math.sin(state.ageInTicks * 0.22f));
		state.wardenState.heartAnimation = (float) (0.5 + 0.5 * Math.sin(state.ageInTicks * 0.3f));
	}

	@Override
	public void submit(
			CaskWardenRenderState state,
			PoseStack poseStack,
			SubmitNodeCollector submitNodeCollector,
			CameraRenderState cameraRenderState
	) {
		int visualForm = state.form;
		if (state.glitchTicks > 0) {
			visualForm = ((int) (state.ageInTicks * 0.7f) + state.glitchTicks) % 4;
		}

		int overlay = state.hasRedOverlay ? OverlayTexture.pack(0.0f, true) : OverlayTexture.NO_OVERLAY;
		poseStack.pushPose();

		if (state.glitchTicks > 0) {
			float jitterX = (float) Math.sin(state.ageInTicks * 2.3f) * 0.14f;
			float jitterZ = (float) Math.cos(state.ageInTicks * 2.9f) * 0.14f;
			poseStack.translate(jitterX, 0.0f, jitterZ);
		}

		poseStack.rotateDegrees(Axis.YP, 180.0f - state.bodyRot);

		switch (visualForm) {
			case CaskWardenEntity.FORM_WITHER -> {
				poseStack.scale(-1.2f, -1.2f, 1.2f);
				poseStack.translate(0.0f, -1.65f, 0.0f);
				submitNodeCollector.submitModel(
						this.witherModel,
						state.witherState,
						poseStack,
						RenderTypes.entityTranslucent(WITHER_TEX),
						state.lightCoords,
						overlay,
						state.outlineColor
				);
			}
			case CaskWardenEntity.FORM_DRAGON -> {
				poseStack.scale(-0.42f, -0.42f, 0.42f);
				poseStack.translate(0.0f, -2.1f, 0.0f);
				submitNodeCollector.submitModel(
						this.dragonModel,
						state.dragonState,
						poseStack,
						RenderTypes.entityTranslucent(DRAGON_TEX),
						state.lightCoords,
						overlay,
						state.outlineColor
				);
			}
			case CaskWardenEntity.FORM_WARDEN -> {
				poseStack.scale(-1.0f, -1.0f, 1.0f);
				poseStack.translate(0.0f, -1.501f, 0.0f);
				submitNodeCollector.submitModel(
						this.wardenModel,
						state.wardenState,
						poseStack,
						RenderTypes.entityTranslucent(WARDEN_TEX),
						state.lightCoords,
						overlay,
						state.outlineColor
				);
			}
			default -> {
				poseStack.scale(-1.05f, -1.05f, 1.05f);
				poseStack.translate(0.0f, -1.501f, 0.0f);
				submitNodeCollector.submitModel(
						this.golemModel,
						state.golemState,
						poseStack,
						RenderTypes.entityCutout(GOLEM_TEX),
						state.lightCoords,
						overlay,
						state.outlineColor
				);
			}
		}

		poseStack.popPose();
		super.submit(state, poseStack, submitNodeCollector, cameraRenderState);
	}
}

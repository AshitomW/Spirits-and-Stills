package com.spiritsandstills.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.spiritsandstills.SpiritsAndStillsMod;
import com.spiritsandstills.entity.CaskWardenEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class CaskWardenRenderer extends MobRenderer<CaskWardenEntity, CaskWardenRenderState, CaskWardenModel> {
	private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(
			SpiritsAndStillsMod.MOD_ID, "textures/entity/cask_warden.png"
	);

	public CaskWardenRenderer(EntityRendererProvider.Context context) {
		super(context, new CaskWardenModel(context.bakeLayer(ModModelLayers.CASK_WARDEN)), 1.0f);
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
	}

	@Override
	public Identifier getTextureLocation(CaskWardenRenderState state) {
		return TEXTURE;
	}

	@Override
	protected void scale(CaskWardenRenderState state, PoseStack poseStack) {
		super.scale(state, poseStack);
		float scale = state.form == CaskWardenEntity.FORM_DRAGON ? 1.0f : 1.15f;
		poseStack.scale(scale, scale, scale);
	}
}

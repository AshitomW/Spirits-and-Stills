package com.spiritsandstills.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.spiritsandstills.SpiritsAndStillsMod;
import com.spiritsandstills.entity.SpiritWraithEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;

public class SpiritWraithRenderer extends MobRenderer<SpiritWraithEntity, LivingEntityRenderState, SpiritWraithModel> {
	private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(
			SpiritsAndStillsMod.MOD_ID, "textures/entity/spirit_wraith.png"
	);

	public SpiritWraithRenderer(EntityRendererProvider.Context context) {
		super(context, new SpiritWraithModel(context.bakeLayer(ModModelLayers.SPIRIT_WRAITH)), 0.5f);
	}

	@Override
	public LivingEntityRenderState createRenderState() {
		return new LivingEntityRenderState();
	}

	@Override
	public Identifier getTextureLocation(LivingEntityRenderState state) {
		return TEXTURE;
	}

	@Override
	protected void scale(LivingEntityRenderState state, PoseStack poseStack) {
		super.scale(state, poseStack);
		poseStack.scale(0.75f, 0.75f, 0.75f);
	}
}

package com.spiritsandstills.client.renderer;

import com.spiritsandstills.SpiritsAndStillsMod;
import com.spiritsandstills.entity.FermentSlimeEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;

public class FermentSlimeRenderer extends MobRenderer<FermentSlimeEntity, LivingEntityRenderState, FermentSlimeModel> {
	private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(
			SpiritsAndStillsMod.MOD_ID, "textures/entity/ferment_slime.png"
	);

	public FermentSlimeRenderer(EntityRendererProvider.Context context) {
		super(context, new FermentSlimeModel(context.bakeLayer(ModModelLayers.FERMENT_SLIME)), 0.4f);
	}

	@Override
	public LivingEntityRenderState createRenderState() {
		return new LivingEntityRenderState();
	}

	@Override
	public Identifier getTextureLocation(LivingEntityRenderState state) {
		return TEXTURE;
	}
}

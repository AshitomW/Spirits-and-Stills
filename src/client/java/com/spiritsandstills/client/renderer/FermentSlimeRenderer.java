package com.spiritsandstills.client.renderer;

import com.spiritsandstills.SpiritsAndStillsMod;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.SlimeRenderer;
import net.minecraft.client.renderer.entity.state.SlimeRenderState;
import net.minecraft.resources.Identifier;

public class FermentSlimeRenderer extends SlimeRenderer {
	private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(
			SpiritsAndStillsMod.MOD_ID, "textures/entity/ferment_slime.png"
	);

	public FermentSlimeRenderer(EntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	public Identifier getTextureLocation(SlimeRenderState state) {
		return TEXTURE;
	}
}

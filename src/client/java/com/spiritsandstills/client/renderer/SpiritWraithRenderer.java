package com.spiritsandstills.client.renderer;

import com.spiritsandstills.SpiritsAndStillsMod;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.VexRenderer;
import net.minecraft.client.renderer.entity.state.VexRenderState;
import net.minecraft.resources.Identifier;

public class SpiritWraithRenderer extends VexRenderer {
	private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(
			SpiritsAndStillsMod.MOD_ID, "textures/entity/spirit_wraith.png"
	);

	public SpiritWraithRenderer(EntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	public Identifier getTextureLocation(VexRenderState state) {
		return TEXTURE;
	}
}

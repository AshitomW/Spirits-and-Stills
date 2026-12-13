package com.spiritsandstills.client.renderer;

import com.spiritsandstills.SpiritsAndStillsMod;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.Identifier;

public final class ModModelLayers {
	public static final ModelLayerLocation FERMENT_SLIME = new ModelLayerLocation(
			Identifier.fromNamespaceAndPath(SpiritsAndStillsMod.MOD_ID, "ferment_slime"), "main"
	);
	public static final ModelLayerLocation SPIRIT_WRAITH = new ModelLayerLocation(
			Identifier.fromNamespaceAndPath(SpiritsAndStillsMod.MOD_ID, "spirit_wraith"), "main"
	);
	public static final ModelLayerLocation CASK_WARDEN = new ModelLayerLocation(
			Identifier.fromNamespaceAndPath(SpiritsAndStillsMod.MOD_ID, "cask_warden"), "main"
	);

	private ModModelLayers() {
	}
}

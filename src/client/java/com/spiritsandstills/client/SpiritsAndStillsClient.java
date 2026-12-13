package com.spiritsandstills.client;

import com.spiritsandstills.SpiritsAndStillsMod;
import com.spiritsandstills.client.renderer.CaskWardenModel;
import com.spiritsandstills.client.renderer.CaskWardenRenderer;
import com.spiritsandstills.client.renderer.FermentSlimeModel;
import com.spiritsandstills.client.renderer.FermentSlimeRenderer;
import com.spiritsandstills.client.renderer.ModModelLayers;
import com.spiritsandstills.client.renderer.SpiritWraithModel;
import com.spiritsandstills.client.renderer.SpiritWraithRenderer;
import com.spiritsandstills.client.screen.BrewersLedgerScreen;
import com.spiritsandstills.item.BrewersLedgerItem;
import com.spiritsandstills.registry.ModBlocks;
import com.spiritsandstills.registry.ModEntities;
import com.spiritsandstills.registry.ModFluids;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderingRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;

public class SpiritsAndStillsClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		AlcoholHudOverlay.register();
		ChatSlurHandler.register();
		DrunkChaosClientHandler.register();

		ModelLayerRegistry.registerModelLayer(ModModelLayers.FERMENT_SLIME, FermentSlimeModel::createBodyLayer);
		ModelLayerRegistry.registerModelLayer(ModModelLayers.SPIRIT_WRAITH, SpiritWraithModel::createBodyLayer);
		ModelLayerRegistry.registerModelLayer(ModModelLayers.CASK_WARDEN, CaskWardenModel::createBodyLayer);

		EntityRendererRegistry.register(ModEntities.FERMENT_SLIME, FermentSlimeRenderer::new);
		EntityRendererRegistry.register(ModEntities.SPIRIT_WRAITH, SpiritWraithRenderer::new);
		EntityRendererRegistry.register(ModEntities.CASK_WARDEN, CaskWardenRenderer::new);
		EntityRendererRegistry.register(ModEntities.MOLOTOV, ThrownItemRenderer::new);

		FluidRenderingRegistry.register(
				ModFluids.STILL_ALCOHOL,
				ModFluids.FLOWING_ALCOHOL,
				new FluidModel.Unbaked(
						new Material(Identifier.fromNamespaceAndPath(SpiritsAndStillsMod.MOD_ID, "block/liquid_alcohol_still"), true),
						new Material(Identifier.fromNamespaceAndPath(SpiritsAndStillsMod.MOD_ID, "block/liquid_alcohol_flow"), true),
						null,
						null
				)
		);
		FluidRenderingRegistry.setBlockTransparency(ModBlocks.LIQUID_ALCOHOL, true);

		BrewersLedgerItem.openClientLedger = () -> Minecraft.getInstance().setScreenAndShow(new BrewersLedgerScreen());
	}
}

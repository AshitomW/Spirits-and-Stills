package com.spiritsandstills;

import com.spiritsandstills.alcohol.CheersHandler;
import com.spiritsandstills.alcohol.IntoxicationManager;
import com.spiritsandstills.config.ModConfig;
import com.spiritsandstills.registry.ModAttachments;
import com.spiritsandstills.registry.ModBlockEntities;
import com.spiritsandstills.registry.ModBlocks;
import com.spiritsandstills.registry.ModCommands;
import com.spiritsandstills.registry.ModDataComponents;
import com.spiritsandstills.registry.ModEffects;
import com.spiritsandstills.registry.ModEntities;
import com.spiritsandstills.registry.ModFluids;
import com.spiritsandstills.registry.ModItems;
import com.spiritsandstills.registry.ModVillagers;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SpiritsAndStillsMod implements ModInitializer {
	public static final String MOD_ID = "spirits_and_stills";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ModConfig.load();
		ModDataComponents.register();
		ModEffects.register();
		ModFluids.register();
		ModBlocks.register();
		ModBlockEntities.register();
		ModEntities.register();
		ModVillagers.register();
		ModAttachments.register();
		ModItems.register();
		IntoxicationManager.register();
		CheersHandler.register();
		ModCommands.register();
		LOGGER.info("Spirits and Stills initialized for Minecraft 26.3");
	}
}

package com.spiritsandstills.registry;

import com.google.common.collect.ImmutableSet;
import com.spiritsandstills.SpiritsAndStillsMod;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.fabricmc.fabric.api.object.builder.v1.world.poi.PoiHelper;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.trading.TradeSet;

public final class ModVillagers {
	public static final ResourceKey<PoiType> BREWMASTER_POI_KEY = ResourceKey.create(
			Registries.POINT_OF_INTEREST_TYPE,
			Identifier.fromNamespaceAndPath(SpiritsAndStillsMod.MOD_ID, "brewmaster_poi")
	);

	public static final PoiType BREWMASTER_POI = PoiHelper.register(
			BREWMASTER_POI_KEY.identifier(),
			1,
			1,
			ModBlocks.FERMENTATION_BARREL
	);

	public static final VillagerProfession BREWMASTER = registerProfession();

	private ModVillagers() {
	}

	private static VillagerProfession registerProfession() {
		Int2ObjectMap<ResourceKey<TradeSet>> trades = new Int2ObjectOpenHashMap<>();
		for (int level = 1; level <= 5; level++) {
			trades.put(level, ResourceKey.create(
					Registries.TRADE_SET,
					Identifier.fromNamespaceAndPath(SpiritsAndStillsMod.MOD_ID, "brewmaster/level_" + level)
			));
		}
		Identifier id = Identifier.fromNamespaceAndPath(SpiritsAndStillsMod.MOD_ID, "brewmaster");
		return Registry.register(
				BuiltInRegistries.VILLAGER_PROFESSION,
				id,
				new VillagerProfession(
						Component.translatable("entity.minecraft.villager.spirits_and_stills.brewmaster"),
						holder -> holder.is(BREWMASTER_POI_KEY),
						holder -> holder.is(BREWMASTER_POI_KEY),
						ImmutableSet.of(),
						ImmutableSet.of(),
						SoundEvents.BREWING_STAND_BREW,
						trades
				)
		);
	}

	public static void register() {
	}
}

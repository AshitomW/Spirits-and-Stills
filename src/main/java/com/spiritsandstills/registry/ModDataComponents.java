package com.spiritsandstills.registry;

import com.spiritsandstills.SpiritsAndStillsMod;
import com.spiritsandstills.alcohol.DrinkQuality;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

public final class ModDataComponents {
	public static final DataComponentType<DrinkQuality> DRINK_QUALITY = Registry.register(
			BuiltInRegistries.DATA_COMPONENT_TYPE,
			Identifier.fromNamespaceAndPath(SpiritsAndStillsMod.MOD_ID, "drink_quality"),
			DataComponentType.<DrinkQuality>builder()
					.persistent(DrinkQuality.CODEC)
					.networkSynchronized(DrinkQuality.STREAM_CODEC)
					.build()
	);

	private ModDataComponents() {
	}

	public static void register() {
	}
}

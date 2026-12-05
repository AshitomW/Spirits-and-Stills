package com.spiritsandstills.registry;

import com.spiritsandstills.SpiritsAndStillsMod;
import com.spiritsandstills.fluid.LiquidAlcoholFluid;
import net.fabricmc.fabric.api.registry.fluid.EntityFluidInteractionRegistry;
import net.fabricmc.fabric.api.registry.fluid.FluidBehavior;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;

public final class ModFluids {
	public static final FlowingFluid STILL_ALCOHOL = Registry.register(
			BuiltInRegistries.FLUID,
			Identifier.fromNamespaceAndPath(SpiritsAndStillsMod.MOD_ID, "liquid_alcohol"),
			new LiquidAlcoholFluid.Source()
	);

	public static final FlowingFluid FLOWING_ALCOHOL = Registry.register(
			BuiltInRegistries.FLUID,
			Identifier.fromNamespaceAndPath(SpiritsAndStillsMod.MOD_ID, "flowing_liquid_alcohol"),
			new LiquidAlcoholFluid.Flowing()
	);

	public static final TagKey<Fluid> ALCOHOL_TAG = TagKey.create(
			Registries.FLUID,
			Identifier.fromNamespaceAndPath(SpiritsAndStillsMod.MOD_ID, "liquid_alcohol")
	);

	private ModFluids() {
	}

	public static void register() {
		EntityFluidInteractionRegistry.register(
				ALCOHOL_TAG,
				FluidBehavior.simple()
						.allowSwimming(true)
						.allowBoats(true)
						.allowSprinting(true)
						.enableDrowning(true)
						.makeMobsFloat(true)
						.makeRiddenMobsFloat(true)
						.build()
		);
	}
}

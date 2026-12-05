package com.spiritsandstills.registry;

import com.spiritsandstills.SpiritsAndStillsMod;
import com.spiritsandstills.effect.AlcoholStatusEffect;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public final class ModEffects {
	public static final Holder<MobEffect> TIPSY = register(
			"tipsy",
			new AlcoholStatusEffect(MobEffectCategory.NEUTRAL, 0xD98A2B, AlcoholStatusEffect.Behavior.NONE)
	);

	public static final Holder<MobEffect> HANGOVER = register(
			"hangover",
			new AlcoholStatusEffect(MobEffectCategory.HARMFUL, 0x6E783B, AlcoholStatusEffect.Behavior.HANGOVER_SUNLIGHT)
					.addAttributeModifier(
							Attributes.BLOCK_BREAK_SPEED,
							Identifier.fromNamespaceAndPath(SpiritsAndStillsMod.MOD_ID, "hangover_mining_fatigue"),
							-0.25,
							AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
					)
					.addAttributeModifier(
							Attributes.ATTACK_DAMAGE,
							Identifier.fromNamespaceAndPath(SpiritsAndStillsMod.MOD_ID, "hangover_weakness"),
							-0.15,
							AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
					)
	);

	public static final Holder<MobEffect> ALCOHOL_POISONING = register(
			"alcohol_poisoning",
			new AlcoholStatusEffect(MobEffectCategory.HARMFUL, 0x8A1C1C, AlcoholStatusEffect.Behavior.ALCOHOL_POISONING)
	);

	public static final Holder<MobEffect> CIRRHOSIS = register(
			"cirrhosis",
			new AlcoholStatusEffect(MobEffectCategory.HARMFUL, 0xA69E4E, AlcoholStatusEffect.Behavior.NONE)
	);

	public static final Holder<MobEffect> DETOX = register(
			"detox",
			new AlcoholStatusEffect(MobEffectCategory.BENEFICIAL, 0x4CD995, AlcoholStatusEffect.Behavior.NONE)
	);

	public static final Holder<MobEffect> LIQUID_COURAGE = register(
			"liquid_courage",
			new AlcoholStatusEffect(MobEffectCategory.BENEFICIAL, 0xC75B24, AlcoholStatusEffect.Behavior.NONE)
	);

	public static final Holder<MobEffect> FULL_STOMACH = register(
			"full_stomach",
			new AlcoholStatusEffect(MobEffectCategory.BENEFICIAL, 0xD9A441, AlcoholStatusEffect.Behavior.NONE)
	);

	public static final Holder<MobEffect> GOOD_COMPANY = register(
			"good_company",
			new AlcoholStatusEffect(MobEffectCategory.BENEFICIAL, 0xF2B84B, AlcoholStatusEffect.Behavior.NONE)
	);

	public static final Holder<MobEffect> ETHANOL_SOAKED = register(
			"ethanol_soaked",
			new AlcoholStatusEffect(MobEffectCategory.HARMFUL, 0x4DA6FF, AlcoholStatusEffect.Behavior.NONE)
	);

	private ModEffects() {
	}

	private static Holder<MobEffect> register(String name, MobEffect effect) {
		return Registry.registerForHolder(
				BuiltInRegistries.MOB_EFFECT,
				Identifier.fromNamespaceAndPath(SpiritsAndStillsMod.MOD_ID, name),
				effect
		);
	}

	public static void register() {
	}
}

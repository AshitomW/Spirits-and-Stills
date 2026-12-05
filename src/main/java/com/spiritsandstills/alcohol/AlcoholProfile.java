package com.spiritsandstills.alcohol;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;

import java.util.List;

public record AlcoholProfile(
		String id,
		int tier,
		float bacIncrease,
		float strainFactor,
		List<BuffSpec> buffs,
		SpecialSideEffect specialSideEffect,
		String summaryBuff,
		String summaryDrawback
) {
	public record BuffSpec(Holder<MobEffect> effect, int durationTicks, int amplifier) {
	}

	public enum SpecialSideEffect {
		NONE,
		ABSORPTION_AND_HEAVY,
		SUGAR_CRASH_RISK,
		EXTRA_STRAIN_IF_SPAMMED,
		FRAGILE_FALLS,
		STAGGERED_DAMAGE,
		DEHYDRATION_HUNGER,
		SEA_LEGS_ON_LAND,
		HALLUCINATIONS_AND_PULSE,
		VOIDSHINE_BLACKOUT,
		GUT_ROT_SICKNESS,
		BLAZING_AURA,
		PHANTOM_CHILL,
		DESERT_HEAT,
		ASTRAL_LEAP
	}

	public static final AlcoholProfile STOUT_ALE = new AlcoholProfile(
			"stout_ale", 1, 12.0f, 0.85f,
			List.of(
					new BuffSpec(MobEffects.RESISTANCE, 20 * 45, 0),
					new BuffSpec(MobEffects.ABSORPTION, 20 * 45, 0)
			),
			SpecialSideEffect.ABSORPTION_AND_HEAVY,
			"Resistance I, Absorption I (45s)",
			"Heavy sluggishness when Tipsy+"
	);

	public static final AlcoholProfile SPICED_MEAD = new AlcoholProfile(
			"spiced_mead", 1, 15.0f, 0.90f,
			List.of(
					new BuffSpec(MobEffects.REGENERATION, 20 * 30, 0),
					new BuffSpec(MobEffects.HASTE, 20 * 50, 0)
			),
			SpecialSideEffect.SUGAR_CRASH_RISK,
			"Regeneration I (30s), Haste I (50s)",
			"Extra hunger drain while intoxicated"
	);

	public static final AlcoholProfile RED_WINE = new AlcoholProfile(
			"red_wine", 1, 18.0f, 1.10f,
			List.of(
					new BuffSpec(MobEffects.LUCK, 20 * 75, 1),
					new BuffSpec(MobEffects.HERO_OF_THE_VILLAGE, 20 * 60, 0)
			),
			SpecialSideEffect.EXTRA_STRAIN_IF_SPAMMED,
			"Luck II, Village Favor (60-75s)",
			"Higher liver strain when binged"
	);

	public static final AlcoholProfile HARD_CIDER = new AlcoholProfile(
			"hard_cider", 1, 14.0f, 0.85f,
			List.of(
					new BuffSpec(MobEffects.SPEED, 20 * 50, 0),
					new BuffSpec(MobEffects.JUMP_BOOST, 20 * 50, 0)
			),
			SpecialSideEffect.FRAGILE_FALLS,
			"Speed I, Jump Boost I (50s)",
			"+25% fall damage while Tipsy+"
	);

	public static final AlcoholProfile BOURBON_WHISKEY = new AlcoholProfile(
			"bourbon_whiskey", 2, 30.0f, 1.35f,
			List.of(
					new BuffSpec(MobEffects.STRENGTH, 20 * 55, 1)
			),
			SpecialSideEffect.STAGGERED_DAMAGE,
			"Strength II + 35% Staggered Damage (55s)",
			"Delayed damage still hits; harsh hangover"
	);

	public static final AlcoholProfile FROSTBITE_VODKA = new AlcoholProfile(
			"frostbite_vodka", 2, 32.0f, 1.45f,
			List.of(
					new BuffSpec(MobEffects.HASTE, 20 * 60, 1),
					new BuffSpec(MobEffects.RESISTANCE, 20 * 40, 0)
			),
			SpecialSideEffect.DEHYDRATION_HUNGER,
			"Haste II (60s), Resistance I (40s)",
			"Severe dehydration hunger & liver strain"
	);

	public static final AlcoholProfile SPICED_RUM = new AlcoholProfile(
			"spiced_rum", 2, 26.0f, 1.25f,
			List.of(
					new BuffSpec(MobEffects.WATER_BREATHING, 20 * 90, 0),
					new BuffSpec(MobEffects.DOLPHINS_GRACE, 20 * 60, 0),
					new BuffSpec(MobEffects.LUCK, 20 * 60, 0)
			),
			SpecialSideEffect.SEA_LEGS_ON_LAND,
			"Water Breathing (90s), Dolphin's Grace, Luck",
			"Clumsy stumble impulses on dry land"
	);

	public static final AlcoholProfile ABSINTHE = new AlcoholProfile(
			"absinthe", 2, 38.0f, 1.65f,
			List.of(
					new BuffSpec(MobEffects.NIGHT_VISION, 20 * 75, 0),
					new BuffSpec(MobEffects.SPEED, 20 * 45, 1)
			),
			SpecialSideEffect.HALLUCINATIONS_AND_PULSE,
			"Night Vision (75s), Speed II, Entity Sense",
			"Hallucinatory sounds & high poisoning risk"
	);

	public static final AlcoholProfile NECTAR_OF_THE_VAT = new AlcoholProfile(
			"nectar_of_the_vat", 3, 28.0f, 1.10f,
			List.of(
					new BuffSpec(MobEffects.RESISTANCE, 20 * 65, 1),
					new BuffSpec(MobEffects.FIRE_RESISTANCE, 20 * 90, 0),
					new BuffSpec(MobEffects.SLOW_FALLING, 20 * 45, 0)
			),
			SpecialSideEffect.NONE,
			"Resistance II (65s), Fire Resist (90s), Slow Falling",
			"Moderate liver strain; requires Planar Yeast"
	);

	public static final AlcoholProfile VOIDSHINE = new AlcoholProfile(
			"voidshine", 3, 55.0f, 2.00f,
			List.of(
					new BuffSpec(MobEffects.STRENGTH, 20 * 30, 2),
					new BuffSpec(MobEffects.HASTE, 20 * 30, 2),
					new BuffSpec(MobEffects.SPEED, 20 * 30, 1)
			),
			SpecialSideEffect.VOIDSHINE_BLACKOUT,
			"Strength III, Haste III, Speed II (30s burst)",
			"+15% Strain, guaranteed Hangover, Blackout Rift"
	);

	public static final AlcoholProfile MOLTEN_MULE = new AlcoholProfile(
			"molten_mule", 2, 30.0f, 1.30f,
			List.of(
					new BuffSpec(MobEffects.FIRE_RESISTANCE, 20 * 90, 0),
					new BuffSpec(MobEffects.STRENGTH, 20 * 50, 1)
			),
			SpecialSideEffect.NONE,
			"Fire Resistance (90s), Strength II (50s)",
			"Moderate strain; warm cocktail kick"
	);

	public static final AlcoholProfile AMBER_SUNRISE = new AlcoholProfile(
			"amber_sunrise", 2, 24.0f, 1.05f,
			List.of(
					new BuffSpec(MobEffects.REGENERATION, 20 * 25, 1),
					new BuffSpec(MobEffects.SPEED, 20 * 55, 1),
					new BuffSpec(MobEffects.ABSORPTION, 20 * 55, 1)
			),
			SpecialSideEffect.NONE,
			"Regeneration II, Speed II, Absorption II",
			"High sugar; steady BAC rise"
	);

	public static final AlcoholProfile VELVET_FANG = new AlcoholProfile(
			"velvet_fang", 2, 34.0f, 1.45f,
			List.of(
					new BuffSpec(MobEffects.NIGHT_VISION, 20 * 90, 0),
					new BuffSpec(MobEffects.STRENGTH, 20 * 45, 1),
					new BuffSpec(MobEffects.SPEED, 20 * 45, 1)
			),
			SpecialSideEffect.HALLUCINATIONS_AND_PULSE,
			"Night Vision (90s), Strength II, Speed II, Sense",
			"Eerie hallucinations & elevated strain"
	);

	public static final AlcoholProfile GUT_ROT = new AlcoholProfile(
			"gut_rot", 2, 42.0f, 2.20f,
			List.of(),
			SpecialSideEffect.GUT_ROT_SICKNESS,
			"None (ruined cocktail mix!)",
			"Nausea II, Hunger II, massive Liver Strain"
	);

	public static final AlcoholProfile DWARVEN_PORTER = new AlcoholProfile(
			"dwarven_porter", 1, 16.0f, 0.95f,
			List.of(
					new BuffSpec(MobEffects.HASTE, 20 * 45, 1),
					new BuffSpec(MobEffects.NIGHT_VISION, 20 * 60, 0)
			),
			SpecialSideEffect.ABSORPTION_AND_HEAVY,
			"Haste II (45s), Night Vision (60s)",
			"Sluggishness when Drunk+"
	);

	public static final AlcoholProfile GOLDEN_SAKE = new AlcoholProfile(
			"golden_sake", 1, 17.0f, 0.90f,
			List.of(
					new BuffSpec(MobEffects.SPEED, 20 * 60, 0),
					new BuffSpec(MobEffects.ABSORPTION, 20 * 45, 1),
					new BuffSpec(MobEffects.REGENERATION, 20 * 25, 0)
			),
			SpecialSideEffect.NONE,
			"Speed I, Absorption II, Regeneration I",
			"Clean warrior spirit; watch binge buildup"
	);

	public static final AlcoholProfile FIREBRAND_BRANDY = new AlcoholProfile(
			"firebrand_brandy", 2, 31.0f, 1.35f,
			List.of(
					new BuffSpec(MobEffects.FIRE_RESISTANCE, 20 * 120, 0),
					new BuffSpec(MobEffects.STRENGTH, 20 * 45, 1),
					new BuffSpec(MobEffects.ABSORPTION, 20 * 45, 1)
			),
			SpecialSideEffect.BLAZING_AURA,
			"Fire Resist (120s), Strength II, Flame Burst",
			"Soaks drinker in ethanol (6s); scorching backlash"
	);

	public static final AlcoholProfile PHANTOM_GIN = new AlcoholProfile(
			"phantom_gin", 2, 29.0f, 1.30f,
			List.of(
					new BuffSpec(MobEffects.INVISIBILITY, 20 * 55, 0),
					new BuffSpec(MobEffects.SPEED, 20 * 55, 1),
					new BuffSpec(MobEffects.JUMP_BOOST, 20 * 55, 1)
			),
			SpecialSideEffect.PHANTOM_CHILL,
			"Invisibility, Speed II, Jump Boost II (55s)",
			"Eerie phantom chill & hunger drain"
	);

	public static final AlcoholProfile SUNFIRE_TEQUILA = new AlcoholProfile(
			"sunfire_tequila", 2, 34.0f, 1.40f,
			List.of(
					new BuffSpec(MobEffects.STRENGTH, 20 * 50, 1),
					new BuffSpec(MobEffects.SPEED, 20 * 50, 1),
					new BuffSpec(MobEffects.HASTE, 20 * 50, 1)
			),
			SpecialSideEffect.DESERT_HEAT,
			"Strength II, Speed II, Haste II + Burst Leap",
			"Glowing (12s) & desert dehydration"
	);

	public static final AlcoholProfile KRAKENS_DEPTH = new AlcoholProfile(
			"krakens_depth", 2, 28.0f, 1.20f,
			List.of(
					new BuffSpec(MobEffects.CONDUIT_POWER, 20 * 90, 0),
					new BuffSpec(MobEffects.DOLPHINS_GRACE, 20 * 90, 0),
					new BuffSpec(MobEffects.RESISTANCE, 20 * 60, 0)
			),
			SpecialSideEffect.SEA_LEGS_ON_LAND,
			"Conduit Power (90s), Dolphin's Grace, Resist I",
			"Clumsy sea-legs on dry land"
	);

	public static final AlcoholProfile VALKYRIES_KISS = new AlcoholProfile(
			"valkyries_kiss", 2, 26.0f, 1.15f,
			List.of(
					new BuffSpec(MobEffects.JUMP_BOOST, 20 * 60, 2),
					new BuffSpec(MobEffects.SLOW_FALLING, 20 * 75, 0),
					new BuffSpec(MobEffects.SPEED, 20 * 60, 1),
					new BuffSpec(MobEffects.REGENERATION, 20 * 30, 0)
			),
			SpecialSideEffect.NONE,
			"Jump Boost III, Slow Falling, Speed II, Regen I",
			"Airy balance; steady BAC rise"
	);

	public static final AlcoholProfile ASTRAL_AMBROSIA = new AlcoholProfile(
			"astral_ambrosia", 3, 40.0f, 1.55f,
			List.of(
					new BuffSpec(MobEffects.RESISTANCE, 20 * 90, 1),
					new BuffSpec(MobEffects.REGENERATION, 20 * 35, 1),
					new BuffSpec(MobEffects.ABSORPTION, 20 * 90, 2),
					new BuffSpec(MobEffects.LUCK, 20 * 120, 2),
					new BuffSpec(MobEffects.NIGHT_VISION, 20 * 120, 0)
			),
			SpecialSideEffect.ASTRAL_LEAP,
			"Resist II, Regen II, Absorption III, Luck III",
			"High BAC & steep strain if binged"
	);

	public static final List<AlcoholProfile> ALL = List.of(
			STOUT_ALE, SPICED_MEAD, RED_WINE, HARD_CIDER,
			DWARVEN_PORTER, GOLDEN_SAKE,
			BOURBON_WHISKEY, FROSTBITE_VODKA, SPICED_RUM, ABSINTHE,
			FIREBRAND_BRANDY, PHANTOM_GIN, SUNFIRE_TEQUILA,
			NECTAR_OF_THE_VAT, VOIDSHINE, ASTRAL_AMBROSIA,
			MOLTEN_MULE, AMBER_SUNRISE, VELVET_FANG, KRAKENS_DEPTH, VALKYRIES_KISS, GUT_ROT
	);

	public static AlcoholProfile byId(String id) {
		for (AlcoholProfile profile : ALL) {
			if (profile.id().equals(id)) {
				return profile;
			}
		}
		return null;
	}
}

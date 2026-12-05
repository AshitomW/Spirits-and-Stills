package com.spiritsandstills.alcohol;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record PlayerAlcoholData(
		float bac,
		float liverStrain,
		float peakBacSession,
		int hangoverTicks,
		float staggeredDamage,
		int bingeCounter,
		long lastDrinkTick
) {
	public static final PlayerAlcoholData DEFAULT = new PlayerAlcoholData(0.0f, 0.0f, 0.0f, 0, 0.0f, 0, 0L);

	public static final Codec<PlayerAlcoholData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.FLOAT.fieldOf("bac").orElse(0.0f).forGetter(PlayerAlcoholData::bac),
			Codec.FLOAT.fieldOf("liver_strain").orElse(0.0f).forGetter(PlayerAlcoholData::liverStrain),
			Codec.FLOAT.fieldOf("peak_bac_session").orElse(0.0f).forGetter(PlayerAlcoholData::peakBacSession),
			Codec.INT.fieldOf("hangover_ticks").orElse(0).forGetter(PlayerAlcoholData::hangoverTicks),
			Codec.FLOAT.fieldOf("staggered_damage").orElse(0.0f).forGetter(PlayerAlcoholData::staggeredDamage),
			Codec.INT.fieldOf("binge_counter").orElse(0).forGetter(PlayerAlcoholData::bingeCounter),
			Codec.LONG.fieldOf("last_drink_tick").orElse(0L).forGetter(PlayerAlcoholData::lastDrinkTick)
	).apply(instance, PlayerAlcoholData::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, PlayerAlcoholData> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.FLOAT, PlayerAlcoholData::bac,
			ByteBufCodecs.FLOAT, PlayerAlcoholData::liverStrain,
			ByteBufCodecs.FLOAT, PlayerAlcoholData::peakBacSession,
			ByteBufCodecs.VAR_INT, PlayerAlcoholData::hangoverTicks,
			ByteBufCodecs.FLOAT, PlayerAlcoholData::staggeredDamage,
			ByteBufCodecs.VAR_INT, PlayerAlcoholData::bingeCounter,
			ByteBufCodecs.VAR_LONG, PlayerAlcoholData::lastDrinkTick,
			PlayerAlcoholData::new
	);

	public enum Stage {
		SOBER("Sober", 0xFFAAAAAA),
		BUZZED("Buzzed", 0xFF7CE06E),
		TIPSY("Tipsy", 0xFFF2C94C),
		DRUNK("Drunk", 0xFFF2994A),
		POISONED("Poisoning", 0xFFEB5757);

		private final String label;
		private final int argbColor;

		Stage(String label, int argbColor) {
			this.label = label;
			this.argbColor = argbColor;
		}

		public String label() {
			return label;
		}

		public int argbColor() {
			return argbColor;
		}
	}

	public static float clampPercent(float value) {
		return Math.max(0.0f, Math.min(100.0f, value));
	}

	public Stage getIntoxicationStage() {
		return stageForBac(bac);
	}

	public static Stage stageForBac(float bacValue) {
		if (bacValue >= AlcoholThresholds.BAC_POISONING) return Stage.POISONED;
		if (bacValue >= AlcoholThresholds.BAC_DRUNK) return Stage.DRUNK;
		if (bacValue >= AlcoholThresholds.BAC_TIPSY) return Stage.TIPSY;
		if (bacValue >= AlcoholThresholds.BAC_BUZZED) return Stage.BUZZED;
		return Stage.SOBER;
	}

	public double getMaxHealthPenalty() {
		if (liverStrain >= AlcoholThresholds.STRAIN_TIER_4) return -10.0;
		if (liverStrain >= AlcoholThresholds.STRAIN_TIER_3) return -6.0;
		if (liverStrain >= AlcoholThresholds.STRAIN_TIER_2) return -4.0;
		if (liverStrain >= AlcoholThresholds.STRAIN_TIER_1) return -2.0;
		return 0.0;
	}

	public PlayerAlcoholData withBac(float newBac) {
		float clamped = clampPercent(newBac);
		return new PlayerAlcoholData(clamped, liverStrain, Math.max(peakBacSession, clamped), hangoverTicks, staggeredDamage, bingeCounter, lastDrinkTick);
	}

	public PlayerAlcoholData withLiverStrain(float newStrain) {
		return new PlayerAlcoholData(bac, clampPercent(newStrain), peakBacSession, hangoverTicks, staggeredDamage, bingeCounter, lastDrinkTick);
	}

	public PlayerAlcoholData withHangoverTicks(int ticks) {
		return new PlayerAlcoholData(bac, liverStrain, peakBacSession, Math.max(0, ticks), staggeredDamage, bingeCounter, lastDrinkTick);
	}

	public PlayerAlcoholData withStaggeredDamage(float dmg) {
		return new PlayerAlcoholData(bac, liverStrain, peakBacSession, hangoverTicks, Math.max(0.0f, dmg), bingeCounter, lastDrinkTick);
	}

	public PlayerAlcoholData withPeakBacSession(float peak) {
		return new PlayerAlcoholData(bac, liverStrain, clampPercent(peak), hangoverTicks, staggeredDamage, bingeCounter, lastDrinkTick);
	}

	public PlayerAlcoholData withBinge(int newBinge, long drinkTick) {
		return new PlayerAlcoholData(bac, liverStrain, peakBacSession, hangoverTicks, staggeredDamage, Math.max(0, newBinge), drinkTick);
	}
}

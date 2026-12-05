package com.spiritsandstills.alcohol;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.ChatFormatting;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

public enum DrinkQuality implements StringRepresentable {
	FRESH("fresh", "Fresh", 1.0f, 1.0f, ChatFormatting.GRAY),
	AGED("aged", "Aged", 1.35f, 0.85f, ChatFormatting.GOLD),
	VINTAGE("vintage", "Vintage", 1.75f, 0.70f, ChatFormatting.AQUA),
	RESERVE("reserve", "Cellar Reserve", 2.10f, 0.55f, ChatFormatting.LIGHT_PURPLE);

	public static final Codec<DrinkQuality> CODEC = StringRepresentable.fromEnum(DrinkQuality::values);
	public static final StreamCodec<ByteBuf, DrinkQuality> STREAM_CODEC = ByteBufCodecs.idMapper(
			ordinal -> values()[Math.max(0, Math.min(values().length - 1, ordinal))],
			DrinkQuality::ordinal
	);

	private final String serializedName;
	private final String displayName;
	private final float durationMultiplier;
	private final float strainMultiplier;
	private final ChatFormatting color;

	DrinkQuality(String serializedName, String displayName, float durationMultiplier, float strainMultiplier, ChatFormatting color) {
		this.serializedName = serializedName;
		this.displayName = displayName;
		this.durationMultiplier = durationMultiplier;
		this.strainMultiplier = strainMultiplier;
		this.color = color;
	}

	@Override
	public String getSerializedName() {
		return serializedName;
	}

	public String displayName() {
		return displayName;
	}

	public float durationMultiplier() {
		return durationMultiplier;
	}

	public float strainMultiplier() {
		return strainMultiplier;
	}

	public ChatFormatting color() {
		return color;
	}

	public DrinkQuality nextTier() {
		return switch (this) {
			case FRESH -> AGED;
			case AGED -> VINTAGE;
			case VINTAGE, RESERVE -> RESERVE;
		};
	}
}

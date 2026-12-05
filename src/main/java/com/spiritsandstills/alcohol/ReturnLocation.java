package com.spiritsandstills.alcohol;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.Identifier;

public record ReturnLocation(Identifier dimension, double x, double y, double z) {
	public static final ReturnLocation EMPTY = new ReturnLocation(
			Identifier.withDefaultNamespace("overworld"), 0.0, 80.0, 0.0
	);

	public static final Codec<ReturnLocation> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Identifier.CODEC.fieldOf("dimension").forGetter(ReturnLocation::dimension),
			Codec.DOUBLE.fieldOf("x").forGetter(ReturnLocation::x),
			Codec.DOUBLE.fieldOf("y").forGetter(ReturnLocation::y),
			Codec.DOUBLE.fieldOf("z").forGetter(ReturnLocation::z)
	).apply(instance, ReturnLocation::new));
}

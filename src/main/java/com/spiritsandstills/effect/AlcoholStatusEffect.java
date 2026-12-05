package com.spiritsandstills.effect;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

public class AlcoholStatusEffect extends MobEffect {
	public enum Behavior {
		NONE,
		HANGOVER_SUNLIGHT,
		ALCOHOL_POISONING
	}

	private final Behavior behavior;

	public AlcoholStatusEffect(MobEffectCategory category, int color, Behavior behavior) {
		super(category, color);
		this.behavior = behavior;
	}

	@Override
	public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
		return switch (behavior) {
			case NONE -> false;
			case HANGOVER_SUNLIGHT -> duration % 60 == 0;
			case ALCOHOL_POISONING -> duration % 40 == 0;
		};
	}

	@Override
	public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
		if (behavior == Behavior.HANGOVER_SUNLIGHT) {
			if (level.isBrightOutside() && !level.isRaining() && level.canSeeSky(entity.blockPosition())) {
				entity.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 30, 0, true, false, false));
				entity.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 50, 0, true, false, false));
			}
			return true;
		}
		if (behavior == Behavior.ALCOHOL_POISONING) {
			if (amplifier >= 1 || entity.getHealth() > 1.0f) {
				entity.hurtServer(level, level.damageSources().magic(), 1.0f);
			}
			return true;
		}
		return false;
	}
}

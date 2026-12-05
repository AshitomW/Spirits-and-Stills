package com.spiritsandstills.entity;

import com.spiritsandstills.alcohol.IntoxicationManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.level.Level;

public class SpiritWraithEntity extends Vex {
	public SpiritWraithEntity(EntityType<? extends Vex> entityType, Level level) {
		super(entityType, level);
	}

	@Override
	public boolean doHurtTarget(ServerLevel level, Entity target) {
		boolean hit = super.doHurtTarget(level, target);
		if (hit && target instanceof ServerPlayer player) {
			player.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 20 * 5, 0));
			IntoxicationManager.addAmbientBac(player, 10.0f);
		}
		return hit;
	}
}

package com.spiritsandstills.entity;

import com.spiritsandstills.alcohol.IntoxicationManager;
import com.spiritsandstills.registry.ModEffects;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.cubemob.Slime;
import net.minecraft.world.level.Level;

public class FermentSlimeEntity extends Slime {
	public FermentSlimeEntity(EntityType<? extends Slime> entityType, Level level) {
		super(entityType, level);
	}

	@Override
	protected void dealDamage(LivingEntity target) {
		int prevHurtTime = target.hurtTime;
		super.dealDamage(target);
		if (!level().isClientSide() && target instanceof ServerPlayer player && target.hurtTime > prevHurtTime) {
			player.addEffect(new MobEffectInstance(ModEffects.TIPSY, 20 * 8, 0));
			IntoxicationManager.addAmbientBac(player, 8.0f);
		}
	}
}

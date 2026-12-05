package com.spiritsandstills.entity;

import com.spiritsandstills.registry.ModEffects;
import com.spiritsandstills.registry.ModEntities;
import com.spiritsandstills.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;

import java.util.List;

public class MolotovProjectileEntity extends ThrowableItemProjectile {
	public MolotovProjectileEntity(EntityType<? extends ThrowableItemProjectile> type, Level level) {
		super(type, level);
	}

	public MolotovProjectileEntity(Level level, LivingEntity owner, ItemStack stack) {
		super(ModEntities.MOLOTOV, owner, level, stack);
	}

	@Override
	protected Item getDefaultItem() {
		return ModItems.MOLOTOV_COCKTAIL;
	}

	@Override
	protected void onHit(HitResult result) {
		super.onHit(result);
		if (level().isClientSide()) {
			return;
		}
		ServerLevel serverLevel = (ServerLevel) level();
		BlockPos center = BlockPos.containing(result.getLocation());

		serverLevel.playSound(null, center, SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.0f, 1.0f);
		serverLevel.sendParticles(ParticleTypes.FLAME, result.getLocation().x, result.getLocation().y + 0.3, result.getLocation().z, 24, 1.0, 0.4, 1.0, 0.05);

		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				if (Math.abs(dx) + Math.abs(dz) > 1 && serverLevel.getRandom().nextBoolean()) {
					continue;
				}
				BlockPos p = center.offset(dx, 0, dz);
				if (serverLevel.getBlockState(p).isAir() && serverLevel.getBlockState(p.below()).isSolid()) {
					serverLevel.setBlock(p, Blocks.FIRE.defaultBlockState(), 3);
				}
			}
		}

		List<LivingEntity> targets = serverLevel.getEntitiesOfClass(
				LivingEntity.class,
				new AABB(center).inflate(3.5),
				LivingEntity::isAlive
		);
		for (LivingEntity target : targets) {
			target.addEffect(new MobEffectInstance(ModEffects.ETHANOL_SOAKED, 20 * 12, 0));
			target.addEffect(new MobEffectInstance(ModEffects.TIPSY, 20 * 10, 1));
			target.igniteForSeconds(5.0f);
			target.hurtServer(serverLevel, serverLevel.damageSources().onFire(), 4.0f);
		}

		discard();
	}
}

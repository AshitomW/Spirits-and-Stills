package com.spiritsandstills.entity;

import com.spiritsandstills.alcohol.IntoxicationManager;
import com.spiritsandstills.dimension.ModDimensions;
import com.spiritsandstills.registry.ModBlocks;
import com.spiritsandstills.registry.ModEffects;
import com.spiritsandstills.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.PowerParticleOption;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class CaskWardenEntity extends Monster {
	public static final int FORM_GOLEM = 0;
	public static final int FORM_WITHER = 1;
	public static final int FORM_DRAGON = 2;
	public static final int FORM_WARDEN = 3;

	private static final EntityDataAccessor<Integer> DATA_FORM = SynchedEntityData.defineId(
			CaskWardenEntity.class, EntityDataSerializers.INT
	);
	private static final EntityDataAccessor<Integer> DATA_GLITCH_TICKS = SynchedEntityData.defineId(
			CaskWardenEntity.class, EntityDataSerializers.INT
	);

	private final ServerBossEvent bossEvent = new ServerBossEvent(
			getUUID(),
			Component.literal("The Cask Warden [Colossus]"),
			BossEvent.BossBarColor.YELLOW,
			BossEvent.BossBarOverlay.PROGRESS
	);

	private int formSwitchTimer = 240;
	private int attackCooldown = 60;
	private int secondaryCooldown = 120;
	private int wardenChargeTicks = 0;

	public CaskWardenEntity(EntityType<? extends Monster> type, Level level) {
		super(type, level);
		this.xpReward = 200;
	}

	public static AttributeSupplier.Builder createWardenAttributes() {
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, 280.0)
				.add(Attributes.MOVEMENT_SPEED, 0.30)
				.add(Attributes.KNOCKBACK_RESISTANCE, 0.9)
				.add(Attributes.ATTACK_DAMAGE, 14.0);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DATA_FORM, FORM_GOLEM);
		builder.define(DATA_GLITCH_TICKS, 0);
	}

	public int getForm() {
		return this.entityData.get(DATA_FORM);
	}

	public void setForm(int form) {
		this.entityData.set(DATA_FORM, Math.floorMod(form, 4));
	}

	public int getGlitchTicks() {
		return this.entityData.get(DATA_GLITCH_TICKS);
	}

	public void setGlitchTicks(int ticks) {
		this.entityData.set(DATA_GLITCH_TICKS, Math.max(0, ticks));
	}

	@Override
	protected void registerGoals() {
		super.registerGoals();
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, true));
		this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 24.0f));
		this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
	}

	@Override
	public boolean canAttack(LivingEntity target) {
		return target instanceof Player && super.canAttack(target);
	}

	@Override
	public void startSeenByPlayer(ServerPlayer player) {
		super.startSeenByPlayer(player);
		bossEvent.addPlayer(player);
	}

	@Override
	public void stopSeenByPlayer(ServerPlayer player) {
		super.stopSeenByPlayer(player);
		bossEvent.removePlayer(player);
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		float hpRatio = getHealth() / getMaxHealth();
		bossEvent.setProgress(hpRatio);

		int glitch = getGlitchTicks();
		if (glitch > 0) {
			setGlitchTicks(glitch - 1);
			level.sendParticles(ParticleTypes.PORTAL, getX(), getY() + 1.5, getZ(), 5, 0.7, 0.9, 0.7, 0.15);
			if (glitch == 1) {
				shiftToNextForm(level);
			}
		}

		LivingEntity target = getTarget();
		if (target == null || !target.isAlive()) {
			setNoGravity(false);
			wardenChargeTicks = 0;
			return;
		}

		if (--formSwitchTimer <= 0 && glitch == 0) {
			setGlitchTicks(20);
			formSwitchTimer = hpRatio < 0.45f ? 160 : 240;
		}

		int form = getForm();
		switch (form) {
			case FORM_GOLEM -> runGolemForm(level, target);
			case FORM_WITHER -> runWitherForm(level, target);
			case FORM_DRAGON -> runDragonForm(level, target);
			case FORM_WARDEN -> runWardenForm(level, target);
			default -> setNoGravity(false);
		}
	}

	private void shiftToNextForm(ServerLevel level) {
		int nextForm = (getForm() + 1 + level.getRandom().nextInt(3)) % 4;
		setForm(nextForm);
		wardenChargeTicks = 0;
		switch (nextForm) {
			case FORM_GOLEM -> {
				setNoGravity(false);
				bossEvent.setName(Component.literal("The Cask Warden [Cask Colossus]"));
				bossEvent.setColor(BossEvent.BossBarColor.YELLOW);
				level.playSound(null, blockPosition(), SoundEvents.WARDEN_ROAR, SoundSource.HOSTILE, 1.2f, 0.75f);
			}
			case FORM_WITHER -> {
				setNoGravity(true);
				bossEvent.setName(Component.literal("The Cask Warden [Wither Delirium]"));
				bossEvent.setColor(BossEvent.BossBarColor.PURPLE);
				level.playSound(null, blockPosition(), SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 1.0f, 1.1f);
			}
			case FORM_DRAGON -> {
				setNoGravity(true);
				bossEvent.setName(Component.literal("The Cask Warden [Dragon Delirium]"));
				bossEvent.setColor(BossEvent.BossBarColor.RED);
				level.playSound(null, blockPosition(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 1.2f, 0.85f);
			}
			case FORM_WARDEN -> {
				setNoGravity(false);
				bossEvent.setName(Component.literal("The Cask Warden [Warden Delirium]"));
				bossEvent.setColor(BossEvent.BossBarColor.BLUE);
				level.playSound(null, blockPosition(), SoundEvents.WARDEN_ANGRY, SoundSource.HOSTILE, 1.3f, 0.85f);
				level.playSound(null, blockPosition(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 1.2f, 0.9f);
			}
		}
		level.sendParticles(PowerParticleOption.create(ParticleTypes.DRAGON_BREATH, 1.0f), getX(), getY() + 1.5, getZ(), 32, 1.1, 1.0, 1.1, 0.08);
		attackCooldown = 25;
	}

	private void runGolemForm(ServerLevel level, LivingEntity target) {
		setNoGravity(false);
		if (--secondaryCooldown <= 0) {
			secondaryCooldown = 110;
			BlockPos base = blockPosition();
			for (int i = 0; i < 3; i++) {
				BlockPos p = base.offset(level.getRandom().nextInt(5) - 2, level.getRandom().nextInt(2), level.getRandom().nextInt(5) - 2);
				if (level.getBlockState(p).isAir()) {
					level.setBlock(p, ModBlocks.ALCOHOL_VAPOR.defaultBlockState(), 3);
				}
			}
			level.playSound(null, base, SoundEvents.BREWING_STAND_BREW, SoundSource.HOSTILE, 1.0f, 0.65f);
		}
	}

	private void runWitherForm(ServerLevel level, LivingEntity target) {
		setNoGravity(true);

		double desiredY = target.getY() + 3.2;
		double dy = (desiredY - getY()) * 0.08;
		Vec3 toTarget = new Vec3(target.getX() - getX(), 0.0, target.getZ() - getZ());
		double horizDist = toTarget.length();
		Vec3 horiz = horizDist > 8.0 ? toTarget.normalize().scale(0.18)
				: (horizDist < 4.5 ? toTarget.normalize().scale(-0.14) : Vec3.ZERO);
		setDeltaMovement(horiz.x, Math.max(-0.18, Math.min(0.22, dy)), horiz.z);
		this.syncVelocity = true;

		if (--attackCooldown <= 0) {
			attackCooldown = 48;
			Vec3 dir = new Vec3(
					target.getX() - getX(),
					target.getEyeY() - (getY() + 1.8),
					target.getZ() - getZ()
			).normalize().scale(0.95);
			WitherSkull skull = new WitherSkull(level, this, dir);
			skull.setPos(getX(), getY() + 1.8, getZ());
			skull.setDangerous(level.getRandom().nextFloat() < 0.35f);
			level.addFreshEntity(skull);
			level.playSound(null, blockPosition(), SoundEvents.WITHER_SHOOT, SoundSource.HOSTILE, 1.0f, 0.9f);
		}

		if (--secondaryCooldown <= 0) {
			secondaryCooldown = 100;
			for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, new AABB(blockPosition()).inflate(10.0))) {
				p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 20 * 3, 0));
				p.addEffect(new MobEffectInstance(MobEffects.WITHER, 20 * 4, 0));
			}
		}
	}

	private void runDragonForm(ServerLevel level, LivingEntity target) {
		setNoGravity(true);

		Vec3 swoop = new Vec3(
				target.getX() - getX(),
				(target.getY() + 1.5) - getY(),
				target.getZ() - getZ()
		);
		if (swoop.lengthSqr() > 1.0) {
			setDeltaMovement(swoop.normalize().scale(0.32));
			this.syncVelocity = true;
		}

		if (--attackCooldown <= 0) {
			attackCooldown = 65;
			MolotovProjectileEntity molotov = new MolotovProjectileEntity(level, this, new ItemStack(ModItems.MOLOTOV_COCKTAIL));
			molotov.shoot(target.getX() - getX(), target.getEyeY() - getEyeY() + 1.0, target.getZ() - getZ(), 1.15f, 3.0f);
			level.addFreshEntity(molotov);
			level.playSound(null, blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 1.0f, 0.75f);
		}

		if (--secondaryCooldown <= 0) {
			secondaryCooldown = 90;
			AreaEffectCloud cloud = new AreaEffectCloud(level, target.getX(), target.getY(), target.getZ());
			cloud.setRadius(3.5f);
			cloud.setCustomParticle(PowerParticleOption.create(ParticleTypes.DRAGON_BREATH, 1.0f));
			cloud.addEffect(new MobEffectInstance(ModEffects.TIPSY, 20 * 10, 2));
			cloud.addEffect(new MobEffectInstance(ModEffects.ALCOHOL_POISONING, 20 * 5, 0));
			level.addFreshEntity(cloud);
			level.playSound(null, target.blockPosition(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 0.9f, 1.2f);
		}
	}

	private void runWardenForm(ServerLevel level, LivingEntity target) {
		setNoGravity(false);

		if (--secondaryCooldown <= 0) {
			secondaryCooldown = 70;
			for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, new AABB(blockPosition()).inflate(16.0))) {
				p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 20 * 6, 0));
				level.playSound(null, p.blockPosition(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 1.0f, 0.95f);
			}
			level.sendParticles(ParticleTypes.SCULK_SOUL, getX(), getY() + 1.5, getZ(), 10, 0.7, 0.8, 0.7, 0.04);
		}

		if (wardenChargeTicks > 0) {
			wardenChargeTicks--;
			if (wardenChargeTicks % 5 == 0) {
				level.sendParticles(ParticleTypes.SCULK_SOUL, getX(), getY() + 1.6, getZ(), 6, 0.4, 0.4, 0.4, 0.03);
			}
			if (wardenChargeTicks == 0) {
				Vec3 origin = position().add(0.0, 1.6, 0.0);
				Vec3 dest = target.getEyePosition();
				Vec3 diff = dest.subtract(origin);
				double dist = diff.length();
				if (dist > 0.1) {
					Vec3 step = diff.normalize();
					int count = Math.max(4, Math.min(28, (int) Math.ceil(dist)));
					for (int i = 1; i <= count; i++) {
						level.sendParticles(
								ParticleTypes.SONIC_BOOM,
								origin.x + step.x * i,
								origin.y + step.y * i,
								origin.z + step.z * i,
								1,
								0.0, 0.0, 0.0,
								0.0
						);
					}
					level.playSound(null, blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 2.2f, 0.9f);
					target.hurtServer(level, level.damageSources().sonicBoom(this), 10.0f);
					target.push(step.x * 1.4, 0.45, step.z * 1.4);
					target.syncVelocity = true;
					if (target instanceof ServerPlayer sp) {
						IntoxicationManager.addAmbientBac(sp, 10.0f);
						sp.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 20 * 6, 0));
					}
				}
				attackCooldown = 85;
			}
		} else if (--attackCooldown <= 0) {
			wardenChargeTicks = 30;
			level.playSound(null, blockPosition(), SoundEvents.WARDEN_SONIC_CHARGE, SoundSource.HOSTILE, 1.8f, 0.9f);
			level.sendParticles(ParticleTypes.SCULK_SOUL, getX(), getY() + 1.6, getZ(), 14, 0.6, 0.6, 0.6, 0.06);
		}
	}

	@Override
	public boolean doHurtTarget(ServerLevel level, Entity target) {
		boolean hit = super.doHurtTarget(level, target);
		if (hit && target instanceof ServerPlayer player) {
			player.addEffect(new MobEffectInstance(ModEffects.TIPSY, 20 * 15, 2));
			IntoxicationManager.addAmbientBac(player, 15.0f);
		}
		return hit;
	}

	@Override
	public void die(DamageSource cause) {
		super.die(cause);
		if (level() instanceof ServerLevel serverLevel && serverLevel.dimension().equals(ModDimensions.FERMENTIA)) {
			ModDimensions.releaseFromBlackout(serverLevel, blockPosition());
		}
	}

	@Override
	public boolean removeWhenFarAway(double distanceToClosestPlayer) {
		return false;
	}
}

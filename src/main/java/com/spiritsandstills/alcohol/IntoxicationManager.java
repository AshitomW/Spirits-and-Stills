package com.spiritsandstills.alcohol;

import com.spiritsandstills.SpiritsAndStillsMod;
import com.spiritsandstills.config.ModConfig;
import com.spiritsandstills.dimension.ModDimensions;
import com.spiritsandstills.item.BreathalyzerItem;
import com.spiritsandstills.item.BrewersLedgerItem;
import com.spiritsandstills.item.LiverCharmItem;
import com.spiritsandstills.item.SobrietyTotemItem;
import com.spiritsandstills.registry.ModAttachments;
import com.spiritsandstills.registry.ModEffects;
import com.spiritsandstills.registry.ModFluids;
import com.spiritsandstills.registry.ModItems;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.phys.AABB;

import java.util.List;

public final class IntoxicationManager {
	public static final Identifier MAX_HEALTH_PENALTY_ID = Identifier.fromNamespaceAndPath(
			SpiritsAndStillsMod.MOD_ID, "liver_strain_health_penalty"
	);

	private static final ThreadLocal<Boolean> APPLYING_STAGGERED_DAMAGE = ThreadLocal.withInitial(() -> false);
	private static final long BINGE_WINDOW_TICKS = 20L * 180L;

	private IntoxicationManager() {
	}

	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (ServerPlayer player : server.getPlayerList().getPlayers()) {
				tickPlayer(player);
			}
		});
	}

	public static void onDrinkConsumed(ServerPlayer player, AlcoholProfile profile) {
		onDrinkConsumed(player, profile, DrinkQuality.FRESH);
	}

	public static void onDrinkConsumed(ServerPlayer player, AlcoholProfile profile, DrinkQuality quality) {
		PlayerAlcoholData current = ModAttachments.get(player);
		ServerLevel level = player.level();
		long gameTime = level.getGameTime();

		int newBinge = (gameTime - current.lastDrinkTick() <= BINGE_WINDOW_TICKS)
				? current.bingeCounter() + 1
				: 1;

		float toleranceScale = Math.max(0.35f, 1.0f - (newBinge - 1) * 0.12f);
		float durationScale = toleranceScale * quality.durationMultiplier();

		boolean hasFullStomach = player.hasEffect(ModEffects.FULL_STOMACH);
		boolean hasGoodCompany = player.hasEffect(ModEffects.GOOD_COMPANY);
		boolean hasLiverCharm = hasInventoryItem(player, ModItems.LIVER_CHARM);

		float bacEscalation = 1.0f + (current.bac() / 65.0f);
		float strainEscalation = 1.0f + (current.bac() / 55.0f);

		float bacGain = profile.bacIncrease() * bacEscalation * (hasFullStomach ? 0.65f : 1.0f);
		float strainDefense = (hasFullStomach ? 0.65f : 1.0f)
				* (hasGoodCompany ? 0.50f : 1.0f)
				* (hasLiverCharm ? 0.60f : 1.0f);

		float newBac = PlayerAlcoholData.clampPercent(current.bac() + bacGain);
		float strainGain;
		if (newBac >= AlcoholThresholds.BAC_DRUNK || newBinge >= 3) {
			strainGain = (4.5f + Math.max(0, newBinge - 2) * 2.5f) * profile.strainFactor() * quality.strainMultiplier() * strainEscalation * strainDefense;
		} else {
			strainGain = 1.25f * profile.strainFactor() * quality.strainMultiplier() * strainEscalation * strainDefense;
		}
		if (profile.specialSideEffect() == AlcoholProfile.SpecialSideEffect.EXTRA_STRAIN_IF_SPAMMED && newBinge >= 2) {
			strainGain += 3.5f * strainDefense;
		}
		if (profile.specialSideEffect() == AlcoholProfile.SpecialSideEffect.GUT_ROT_SICKNESS) {
			strainGain += 9.0f * strainDefense;
		}
		if (profile.specialSideEffect() == AlcoholProfile.SpecialSideEffect.VOIDSHINE_BLACKOUT) {
			strainGain += 16.0f * strainDefense;
		}
		float newStrain = PlayerAlcoholData.clampPercent(current.liverStrain() + strainGain);

		int hangover = current.hangoverTicks();
		if (profile.specialSideEffect() == AlcoholProfile.SpecialSideEffect.VOIDSHINE_BLACKOUT) {
			hangover = Math.max(hangover, 20 * 60);
		}

		PlayerAlcoholData updated = new PlayerAlcoholData(
				newBac,
				newStrain,
				Math.max(current.peakBacSession(), newBac),
				hangover,
				current.staggeredDamage(),
				newBinge,
				gameTime
		);
		ModAttachments.set(player, updated);
		applyMaxHealthPenalty(player, updated);

		for (AlcoholProfile.BuffSpec buff : profile.buffs()) {
			int scaledDuration = Math.max(60, Math.round(buff.durationTicks() * durationScale));
			int scaledAmp = (toleranceScale < 0.6f && buff.amplifier() > 0) ? buff.amplifier() - 1 : buff.amplifier();
			player.addEffect(new MobEffectInstance(buff.effect(), scaledDuration, scaledAmp));
		}

		switch (profile.specialSideEffect()) {
			case STAGGERED_DAMAGE -> {
				int courageDuration = Math.max(100, Math.round(20 * 55 * durationScale));
				player.addEffect(new MobEffectInstance(ModEffects.LIQUID_COURAGE, courageDuration, 0));
			}
			case DEHYDRATION_HUNGER -> {
				player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 20 * 25, 1));
				player.causeFoodExhaustion(4.0f);
			}
			case HALLUCINATIONS_AND_PULSE -> {
				List<LivingEntity> nearby = level.getEntitiesOfClass(
						LivingEntity.class,
						new AABB(player.blockPosition()).inflate(18.0),
						entity -> entity != player && entity.isAlive()
				);
				for (LivingEntity target : nearby) {
					target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 20 * 8, 0, true, false, false));
				}
				level.playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_STARE, SoundSource.PLAYERS, 0.55f, 0.7f);
			}
			case VOIDSHINE_BLACKOUT -> {
				player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 20 * 5, 0));
				if (!level.dimension().equals(ModDimensions.FERMENTIA)) {
					ModDimensions.teleportToFermentia(player, true);
				}
			}
			case GUT_ROT_SICKNESS -> {
				player.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 20 * 15, 1));
				player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 20 * 15, 1));
			}
			case BLAZING_AURA -> {
				List<LivingEntity> nearby = level.getEntitiesOfClass(
						LivingEntity.class,
						new AABB(player.blockPosition()).inflate(4.5),
						entity -> entity != player && entity.isAlive()
				);
				for (LivingEntity target : nearby) {
					target.igniteForSeconds(4.0f);
				}
				level.sendParticles(ParticleTypes.FLAME, player.getX(), player.getY() + 1.0, player.getZ(), 18, 1.2, 0.5, 1.2, 0.05);
				level.playSound(null, player.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.7f, 1.1f);
				player.addEffect(new MobEffectInstance(ModEffects.ETHANOL_SOAKED, 20 * 6, 0));
			}
			case PHANTOM_CHILL -> {
				player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 20 * 15, 0));
				player.causeFoodExhaustion(2.5f);
				level.playSound(null, player.blockPosition(), SoundEvents.PHANTOM_SWOOP, SoundSource.PLAYERS, 0.7f, 1.0f);
			}
			case DESERT_HEAT -> {
				var impulse = player.getLookAngle().scale(0.55).add(0.0, 0.25, 0.0);
				player.push(impulse.x, impulse.y, impulse.z);
				player.syncVelocity = true;
				player.addEffect(new MobEffectInstance(MobEffects.GLOWING, 20 * 12, 0));
				player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 20 * 20, 0));
				level.sendParticles(ParticleTypes.FLAME, player.getX(), player.getY() + 0.5, player.getZ(), 10, 0.4, 0.3, 0.4, 0.04);
			}
			case ASTRAL_LEAP -> {
				player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 20 * 45, 0));
				level.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.0, player.getZ(), 20, 0.8, 0.8, 0.8, 0.05);
				level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.9f, 1.1f);
			}
			default -> {
			}
		}

		if (newBinge >= 4) {
			player.sendSystemMessage(
					Component.translatable("message.spirits_and_stills.tolerance_warning")
							.withStyle(ChatFormatting.YELLOW),
					true
			);
		}
		if (updated.getMaxHealthPenalty() < current.getMaxHealthPenalty()) {
			int lostHearts = (int) Math.round(-updated.getMaxHealthPenalty() / 2.0);
			player.sendSystemMessage(
					Component.translatable("message.spirits_and_stills.liver_strain_warning", lostHearts)
							.withStyle(ChatFormatting.DARK_RED),
					false
			);
		}

		if (newBac >= AlcoholThresholds.BAC_BLACKOUT_RIFT && !player.level().dimension().equals(ModDimensions.FERMENTIA)) {
			triggerBlackoutRift(player);
		}
	}

	public static void addAmbientBac(ServerPlayer player, float delta) {
		if (delta <= 0.0f || player.isCreative() || player.isSpectator()) {
			return;
		}
		PlayerAlcoholData current = ModAttachments.get(player);
		float newBac = PlayerAlcoholData.clampPercent(current.bac() + delta);
		PlayerAlcoholData updated = current.withBac(newBac);
		ModAttachments.set(player, updated);
		if (newBac >= AlcoholThresholds.BAC_BLACKOUT_RIFT && !player.level().dimension().equals(ModDimensions.FERMENTIA)) {
			triggerBlackoutRift(player);
		}
	}

	public static void reduceStrainAndBac(ServerPlayer player, float bacDelta, float strainDelta) {
		PlayerAlcoholData current = ModAttachments.get(player);
		float effectiveStrainDelta = ModConfig.get().permanentHeartLoss ? 0.0f : strainDelta;
		PlayerAlcoholData updated = new PlayerAlcoholData(
				PlayerAlcoholData.clampPercent(current.bac() - bacDelta),
				PlayerAlcoholData.clampPercent(current.liverStrain() - effectiveStrainDelta),
				current.peakBacSession(),
				current.hangoverTicks(),
				current.staggeredDamage(),
				current.bingeCounter(),
				current.lastDrinkTick()
		);
		if (!updated.equals(current)) {
			ModAttachments.set(player, updated);
			if (updated.getMaxHealthPenalty() != current.getMaxHealthPenalty()) {
				applyMaxHealthPenalty(player, updated);
			}
		}
	}

	private static void triggerBlackoutRift(ServerPlayer player) {
		if (!ModDimensions.canTriggerPortal(player)) {
			return;
		}
		player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 20 * 5, 0));
		player.sendSystemMessage(
				Component.translatable("message.spirits_and_stills.blackout_rift").withStyle(ChatFormatting.DARK_PURPLE),
				false
		);
		ModDimensions.teleportToFermentia(player, true);
	}

	public static void onDetoxTeaConsumed(ServerPlayer player) {
		PlayerAlcoholData current = ModAttachments.get(player);
		float strainHeal = ModConfig.get().permanentHeartLoss ? 0.0f : 15.0f;
		PlayerAlcoholData updated = new PlayerAlcoholData(
				PlayerAlcoholData.clampPercent(current.bac() - 25.0f),
				PlayerAlcoholData.clampPercent(current.liverStrain() - strainHeal),
				current.peakBacSession(),
				Math.round(current.hangoverTicks() * 0.4f),
				current.staggeredDamage(),
				0,
				current.lastDrinkTick()
		);
		ModAttachments.set(player, updated);
		applyMaxHealthPenalty(player, updated);
		player.addEffect(new MobEffectInstance(ModEffects.DETOX, 20 * 60, 0));
		if (updated.hangoverTicks() <= 0) {
			player.removeEffect(ModEffects.HANGOVER);
		}
		player.sendSystemMessage(
				Component.translatable("message.spirits_and_stills.detox_tea_used").withStyle(ChatFormatting.GREEN),
				true
		);
	}

	public static void onCharcoalTonicConsumed(ServerPlayer player) {
		PlayerAlcoholData current = ModAttachments.get(player);
		PlayerAlcoholData updated = current
				.withBac(current.bac() - 35.0f)
				.withBinge(0, current.lastDrinkTick());
		ModAttachments.set(player, updated);
		player.removeEffect(ModEffects.ALCOHOL_POISONING);
		player.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 20 * 4, 0));
		player.sendSystemMessage(
				Component.translatable("message.spirits_and_stills.charcoal_tonic_used").withStyle(ChatFormatting.AQUA),
				true
		);
	}

	public static void onWaterBottleConsumed(ServerPlayer player) {
		PlayerAlcoholData current = ModAttachments.get(player);
		if (current.hangoverTicks() <= 0 && current.bac() < 1.0f) {
			return;
		}
		int newHangover = Math.max(0, current.hangoverTicks() - 20 * 20);
		PlayerAlcoholData updated = current
				.withBac(current.bac() - 4.0f)
				.withHangoverTicks(newHangover);
		ModAttachments.set(player, updated);
		if (newHangover <= 0) {
			player.removeEffect(ModEffects.HANGOVER);
		}
		player.sendSystemMessage(
				Component.literal("Cool water eases your dehydration and hangover.").withStyle(ChatFormatting.AQUA),
				true
		);
	}

	public static void onElixirOfRenewalConsumed(ServerPlayer player) {
		ModAttachments.set(player, PlayerAlcoholData.DEFAULT);
		ModAttachments.setReturnLocation(player, ModAttachments.getReturnLocation(player).withTrappedByBlackout(false));
		applyMaxHealthPenalty(player, PlayerAlcoholData.DEFAULT);

		player.removeEffect(ModEffects.CIRRHOSIS);
		player.removeEffect(ModEffects.TIPSY);
		player.removeEffect(ModEffects.HANGOVER);
		player.removeEffect(ModEffects.ALCOHOL_POISONING);
		player.removeEffect(ModEffects.ETHANOL_SOAKED);
		player.removeEffect(MobEffects.NAUSEA);
		player.removeEffect(MobEffects.DARKNESS);
		player.removeEffect(MobEffects.SLOWNESS);
		player.removeEffect(MobEffects.MINING_FATIGUE);

		player.addEffect(new MobEffectInstance(ModEffects.DETOX, 20 * 60, 0));
		player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 20 * 10, 1));
		player.setHealth(player.getMaxHealth());

		ServerLevel level = player.level();
		level.playSound(null, player.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 0.9f, 1.05f);
		level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.8f, 1.2f);
		level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, player.getX(), player.getEyeY(), player.getZ(), 24, 0.45, 0.45, 0.45, 0.15);
		level.sendParticles(ParticleTypes.HAPPY_VILLAGER, player.getX(), player.getEyeY(), player.getZ(), 16, 0.5, 0.4, 0.5, 0.05);

		player.sendSystemMessage(
				Component.translatable("message.spirits_and_stills.elixir_of_renewal_used")
						.withStyle(ChatFormatting.GREEN),
				false
		);
	}

	private static boolean hasInventoryItem(ServerPlayer player, Item item) {
		for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
			if (player.getInventory().getItem(i).is(item)) {
				return true;
			}
		}
		return false;
	}

	private static void tickPlayer(ServerPlayer player) {
		ServerLevel level = player.level();
		if (level.getGameTime() % 20L != 0L) {
			return;
		}
		if (player.isCreative() || player.isSpectator()) {
			return;
		}

		if (level.getFluidState(player.blockPosition()).is(ModFluids.ALCOHOL_TAG)) {
			addAmbientBac(player, 1.5f);
		}
		if (level.dimension().equals(ModDimensions.FERMENTIA)) {
			if (!player.hasEffect(ModEffects.DETOX)
					&& level.getBiome(player.blockPosition()).is(ModDimensions.HANGOVER_BADLANDS)) {
				player.causeFoodExhaustion(0.25f);
			}
		}

		PlayerAlcoholData current = ModAttachments.get(player);
		float bac = current.bac();
		float strain = current.liverStrain();
		float peak = current.peakBacSession();
		int hangover = current.hangoverTicks();
		float staggered = current.staggeredDamage();
		int binge = current.bingeCounter();

		if (staggered > 0.05f) {
			float tickDmg = Math.min(staggered, Math.max(0.5f, staggered * 0.25f));
			staggered = Math.max(0.0f, staggered - tickDmg);
			APPLYING_STAGGERED_DAMAGE.set(true);
			try {
				player.hurtServer(level, level.damageSources().magic(), tickDmg);
			} finally {
				APPLYING_STAGGERED_DAMAGE.set(false);
			}
		}

		boolean hasDetox = player.hasEffect(ModEffects.DETOX);
		float decayMult = hasDetox ? 3.0f : (player.isSleeping() ? 2.0f : 1.0f);

		if (bac > 0.0f) {
			bac = Math.max(0.0f, bac - ModConfig.get().bacDecayPerSecond * decayMult);

			if (bac >= AlcoholThresholds.BAC_TIPSY) {
				int tipsyAmp = bac >= AlcoholThresholds.BAC_HEAVILY_DRUNK ? 2
						: (bac >= AlcoholThresholds.BAC_DRUNK ? 1 : 0);
				player.addEffect(new MobEffectInstance(ModEffects.TIPSY, 45, tipsyAmp, true, false, true));
			}

			if (bac >= AlcoholThresholds.BAC_DRUNK) {
				player.addEffect(new MobEffectInstance(
						MobEffects.SLOWNESS, 45, bac >= AlcoholThresholds.BAC_HEAVILY_DRUNK ? 1 : 0, true, false, true
				));
				strain = PlayerAlcoholData.clampPercent(strain + 0.18f);
				player.causeFoodExhaustion(bac >= AlcoholThresholds.BAC_HEAVILY_DRUNK ? 0.35f : 0.18f);
				executeRandomDrunkAction(player, bac);
			}

			if (bac >= AlcoholThresholds.BAC_HEAVILY_DRUNK) {
				player.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE, 45, 0, true, false, true));
				if (level.getGameTime() % 140L == 0L) {
					player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 45, 0, true, false, false));
				}
			}

			if (bac >= AlcoholThresholds.BAC_NAUSEA && level.getGameTime() % 280L == 0L) {
				player.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 20 * 4, 0, true, false, false));
			}

			if (bac >= AlcoholThresholds.BAC_POISONING) {
				int poisonAmp = bac >= AlcoholThresholds.BAC_LETHAL_POISONING ? 1 : 0;
				player.addEffect(new MobEffectInstance(ModEffects.ALCOHOL_POISONING, 60, poisonAmp, true, true, true));
				if (level.getGameTime() % 40L == 0L) {
					level.playSound(null, player.blockPosition(), SoundEvents.NOTE_BLOCK_BASEDRUM.value(), SoundSource.PLAYERS, 0.55f, 0.55f);
				}
			}

			if (bac <= 0.0f && peak >= AlcoholThresholds.BAC_DRUNK) {
				int newHangover = Math.round(20 * (35 + (peak - AlcoholThresholds.BAC_DRUNK) * 1.5f));
				hangover = Math.max(hangover, newHangover);
				peak = 0.0f;
				binge = 0;
			}
		} else {
			if (binge > 0 && (level.getGameTime() - current.lastDrinkTick() > BINGE_WINDOW_TICKS)) {
				binge = 0;
			}

			if (!ModConfig.get().permanentHeartLoss && strain > 0.0f && ModConfig.get().strainDecayPerSecondWhenSober > 0.0f) {
				float strainHeal = ModConfig.get().strainDecayPerSecondWhenSober * (hasDetox ? 3.0f : 1.0f);
				strain = Math.max(0.0f, strain - strainHeal);
			}
		}

		if (hangover > 0) {
			hangover = Math.max(0, hangover - 20);
			player.addEffect(new MobEffectInstance(ModEffects.HANGOVER, Math.max(30, hangover), 0, true, true, true));
		}

		if (strain >= AlcoholThresholds.STRAIN_TIER_1) {
			int cirrhosisAmp = strain >= AlcoholThresholds.STRAIN_TIER_3 ? 1 : 0;
			player.addEffect(new MobEffectInstance(ModEffects.CIRRHOSIS, 45, cirrhosisAmp, true, false, true));
		}

		PlayerAlcoholData updated = new PlayerAlcoholData(bac, strain, peak, hangover, staggered, binge, current.lastDrinkTick());
		if (!updated.equals(current)) {
			ModAttachments.set(player, updated);
			if (updated.getMaxHealthPenalty() != current.getMaxHealthPenalty()) {
				applyMaxHealthPenalty(player, updated);
			}
		}
	}

	private static void executeRandomDrunkAction(ServerPlayer player, float bac) {
		RandomSource rng = player.getRandom();
		ServerLevel level = player.level();
		float intensity = Math.min(1.0f, (bac - AlcoholThresholds.BAC_DRUNK) / (100.0f - AlcoholThresholds.BAC_DRUNK));
		float chance = 0.02f + intensity * 0.05f;
		if (rng.nextFloat() >= chance) {
			return;
		}

		float fumbleChance = bac >= AlcoholThresholds.BAC_POISONING ? 0.03f : 0.015f;
		if (bac >= AlcoholThresholds.BAC_HEAVILY_DRUNK
				&& !player.isUsingItem()
				&& rng.nextFloat() < fumbleChance
				&& fumbleOneItem(player, level, rng)) {
			player.sendSystemMessage(Component.literal("*hic* You fumbled an item!").withStyle(ChatFormatting.YELLOW), true);
			return;
		}

		int roll = rng.nextInt(5);
		switch (roll) {
			case 0 -> {
				double angle = rng.nextDouble() * Math.PI * 2.0;
				double strength = 0.08 + intensity * 0.07;
				player.push(Math.cos(angle) * strength, 0.02, Math.sin(angle) * strength);
				player.syncVelocity = true;
			}
			case 1 -> {
				if (player.onGround()) {
					player.push((rng.nextDouble() - 0.5) * 0.12, 0.18, (rng.nextDouble() - 0.5) * 0.12);
					player.syncVelocity = true;
				}
			}
			case 2 -> {
				player.swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT, true);
				player.sendSystemMessage(Component.literal("*hic*").withStyle(ChatFormatting.GOLD), true);
			}
			case 3 -> {
				level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_BURP, SoundSource.PLAYERS, 0.9f, 0.8f + rng.nextFloat() * 0.3f);
				level.sendParticles(ParticleTypes.BUBBLE_POP, player.getX(), player.getEyeY() - 0.1, player.getZ(), 6, 0.2, 0.1, 0.2, 0.02);
			}
			case 4 -> {
				SoundEvent phantom = switch (rng.nextInt(3)) {
					case 0 -> SoundEvents.CREEPER_PRIMED;
					case 1 -> SoundEvents.ENDERMAN_STARE;
					default -> SoundEvents.WARDEN_ROAR;
				};
				level.playSound(null, player.blockPosition(), phantom, SoundSource.HOSTILE, 0.55f, 0.85f);
			}
			default -> {
			}
		}
	}

	private static boolean fumbleOneItem(ServerPlayer player, ServerLevel level, RandomSource rng) {
		Inventory inventory = player.getInventory();
		int selected = inventory.getSelectedSlot();
		int chosen = -1;

		if (isFumbleable(inventory.getItem(selected))) {
			chosen = selected;
		}
		if (chosen < 0 && isFumbleable(inventory.getItem(Inventory.SLOT_OFFHAND))) {
			chosen = Inventory.SLOT_OFFHAND;
		}
		if (chosen < 0) {
			int start = rng.nextInt(Inventory.INVENTORY_SIZE);
			for (int i = 0; i < Inventory.INVENTORY_SIZE; i++) {
				int slot = (start + i) % Inventory.INVENTORY_SIZE;
				if (slot == selected) {
					continue;
				}
				if (isFumbleable(inventory.getItem(slot))) {
					chosen = slot;
					break;
				}
			}
		}
		if (chosen < 0) {
			return false;
		}

		ItemStack dropped = inventory.removeItem(chosen, 1);
		if (dropped.isEmpty()) {
			return false;
		}
		ItemEntity dropEntity = new ItemEntity(level, player.getX(), player.getEyeY() - 0.3, player.getZ(), dropped);
		dropEntity.setPickUpDelay(40);
		dropEntity.setDeltaMovement(player.getLookAngle().scale(0.18).add(0.0, 0.12, 0.0));
		level.addFreshEntity(dropEntity);
		return true;
	}

	private static boolean isFumbleable(ItemStack stack) {
		if (stack.isEmpty()) {
			return false;
		}
		Item item = stack.getItem();
		return !(item instanceof BreathalyzerItem)
				&& !(item instanceof BrewersLedgerItem)
				&& !(item instanceof SobrietyTotemItem)
				&& !(item instanceof LiverCharmItem);
	}

	public static float modifyIncomingDamage(ServerPlayer player, DamageSource source, float amount) {
		if (amount <= 0.0f || APPLYING_STAGGERED_DAMAGE.get()) {
			return amount;
		}
		PlayerAlcoholData data = ModAttachments.get(player);

		if (data.bac() >= AlcoholThresholds.BAC_DRUNK && source.is(DamageTypeTags.IS_FALL)) {
			amount *= 1.25f;
		}

		if (player.hasEffect(ModEffects.LIQUID_COURAGE) && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
			float delayed = amount * 0.35f;
			ModAttachments.set(player, data.withStaggeredDamage(data.staggeredDamage() + delayed));
			return amount - delayed;
		}

		return amount;
	}

	public static void applyMaxHealthPenalty(ServerPlayer player, PlayerAlcoholData data) {
		AttributeInstance maxHealth = player.getAttribute(Attributes.MAX_HEALTH);
		if (maxHealth == null) {
			return;
		}

		maxHealth.removeModifier(MAX_HEALTH_PENALTY_ID);

		double penalty = data.getMaxHealthPenalty();
		if (penalty < 0.0) {
			double currentMaxWithoutPenalty = maxHealth.getValue();
			double floor = ModConfig.get().minMaxHealth;
			double maxAllowedReduction = Math.max(0.0, currentMaxWithoutPenalty - floor);
			double clampedPenalty = -Math.min(-penalty, maxAllowedReduction);

			if (clampedPenalty < -0.01) {
				maxHealth.addTransientModifier(new AttributeModifier(
						MAX_HEALTH_PENALTY_ID,
						clampedPenalty,
						AttributeModifier.Operation.ADD_VALUE
				));
			}
		}

		if (player.getHealth() > player.getMaxHealth()) {
			player.setHealth(player.getMaxHealth());
		}
	}
}

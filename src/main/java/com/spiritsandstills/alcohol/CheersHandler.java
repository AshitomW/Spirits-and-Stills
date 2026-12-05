package com.spiritsandstills.alcohol;

import com.spiritsandstills.item.AlcoholDrinkItem;
import com.spiritsandstills.registry.ModEffects;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;

public final class CheersHandler {
	private CheersHandler() {
	}

	public static void register() {
		UseEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
			if (level.isClientSide() || !(player instanceof ServerPlayer p1) || !(entity instanceof ServerPlayer p2)) {
				return InteractionResult.PASS;
			}
			if (p1.getItemInHand(hand).getItem() instanceof AlcoholDrinkItem
					&& p2.getMainHandItem().getItem() instanceof AlcoholDrinkItem) {
				p1.addEffect(new MobEffectInstance(ModEffects.GOOD_COMPANY, 20 * 60, 0));
				p2.addEffect(new MobEffectInstance(ModEffects.GOOD_COMPANY, 20 * 60, 0));

				level.playSound(null, p1.blockPosition(), SoundEvents.GLASS_HIT, SoundSource.PLAYERS, 0.8f, 1.5f);
				if (level instanceof ServerLevel serverLevel) {
					double mx = (p1.getX() + p2.getX()) * 0.5;
					double my = p1.getY() + 1.4;
					double mz = (p1.getZ() + p2.getZ()) * 0.5;
					serverLevel.sendParticles(ParticleTypes.HEART, mx, my, mz, 5, 0.25, 0.2, 0.25, 0.02);
				}

				Component msg = Component.literal("Cheers! Good Company halves Liver Strain (60s).")
						.withStyle(ChatFormatting.GOLD);
				p1.sendSystemMessage(msg, true);
				p2.sendSystemMessage(msg, true);
				p1.getCooldowns().addCooldown(p1.getItemInHand(hand), 40);
				return InteractionResult.SUCCESS;
			}
			return InteractionResult.PASS;
		});
	}
}

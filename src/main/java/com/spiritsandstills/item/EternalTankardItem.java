package com.spiritsandstills.item;

import com.spiritsandstills.alcohol.IntoxicationManager;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

public class EternalTankardItem extends Item {
	public EternalTankardItem(Properties properties) {
		super(properties);
	}

	@Override
	public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
		if (!level.isClientSide() && entity instanceof ServerPlayer serverPlayer) {
			IntoxicationManager.addAmbientBac(serverPlayer, 10.0f);
			serverPlayer.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 20 * 40, 0));
			serverPlayer.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 20 * 20, 0));
			serverPlayer.getCooldowns().addCooldown(stack, 20 * 30);
		}

		return stack;
	}

	@Override
	@SuppressWarnings("deprecation")
	public void appendHoverText(
			ItemStack stack,
			TooltipContext context,
			TooltipDisplay display,
			Consumer<Component> tooltipAdder,
			TooltipFlag flag
	) {
		tooltipAdder.accept(Component.literal("Endless Tankard (30s cooldown)")
				.withStyle(ChatFormatting.GOLD));
		tooltipAdder.accept(Component.literal("+ Resistance I (40s), Regeneration I (20s), +10% BAC")
				.withStyle(ChatFormatting.GREEN));
	}
}

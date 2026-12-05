package com.spiritsandstills.item;

import com.spiritsandstills.registry.ModEffects;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

public class TavernFoodItem extends Item {
	private final int fullStomachSeconds;

	public TavernFoodItem(Properties properties, int fullStomachSeconds) {
		super(properties);
		this.fullStomachSeconds = fullStomachSeconds;
	}

	@Override
	public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
		if (!level.isClientSide() && entity instanceof ServerPlayer serverPlayer) {
			serverPlayer.addEffect(new MobEffectInstance(ModEffects.FULL_STOMACH, 20 * fullStomachSeconds, 0));
		}
		return super.finishUsingItem(stack, level, entity);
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
		tooltipAdder.accept(Component.literal("Grants Full Stomach (" + fullStomachSeconds + "s): -35% BAC & Strain gain")
				.withStyle(ChatFormatting.GOLD));
	}
}

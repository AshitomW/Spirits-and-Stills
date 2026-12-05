package com.spiritsandstills.item;

import com.spiritsandstills.alcohol.AlcoholProfile;
import com.spiritsandstills.alcohol.DrinkQuality;
import com.spiritsandstills.alcohol.IntoxicationManager;
import com.spiritsandstills.registry.ModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

public class AlcoholDrinkItem extends Item {
	private final AlcoholProfile profile;

	public AlcoholDrinkItem(Properties properties, AlcoholProfile profile) {
		super(properties);
		this.profile = profile;
	}

	public AlcoholProfile getProfile() {
		return profile;
	}

	public static DrinkQuality getQuality(ItemStack stack) {
		return stack.getOrDefault(ModDataComponents.DRINK_QUALITY, DrinkQuality.FRESH);
	}

	@Override
	public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
		if (!level.isClientSide() && entity instanceof ServerPlayer serverPlayer) {
			IntoxicationManager.onDrinkConsumed(serverPlayer, profile, getQuality(stack));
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
		DrinkQuality quality = getQuality(stack);
		tooltipAdder.accept(Component.literal("Tier " + profile.tier() + " | ")
				.withStyle(ChatFormatting.GOLD)
				.append(Component.literal(quality.displayName()).withStyle(quality.color()))
				.append(Component.literal(" | +" + Math.round(profile.bacIncrease()) + "% BAC").withStyle(ChatFormatting.GOLD)));
		tooltipAdder.accept(Component.literal("+ " + profile.summaryBuff())
				.withStyle(ChatFormatting.GREEN));
		tooltipAdder.accept(Component.literal("- " + profile.summaryDrawback())
				.withStyle(ChatFormatting.RED));
	}
}

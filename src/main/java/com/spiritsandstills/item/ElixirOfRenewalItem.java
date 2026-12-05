package com.spiritsandstills.item;

import com.spiritsandstills.alcohol.IntoxicationManager;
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

public class ElixirOfRenewalItem extends Item {
	public ElixirOfRenewalItem(Properties properties) {
		super(properties);
	}

	@Override
	public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
		if (!level.isClientSide() && entity instanceof ServerPlayer serverPlayer) {
			IntoxicationManager.onElixirOfRenewalConsumed(serverPlayer);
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
		tooltipAdder.accept(Component.literal("Reverses ALL permanent Liver Strain & restores lost Max Hearts")
				.withStyle(ChatFormatting.GOLD));
		tooltipAdder.accept(Component.literal("Purges BAC, Hangover, Alcohol Poisoning, and heals to full HP")
				.withStyle(ChatFormatting.GREEN));
	}
}


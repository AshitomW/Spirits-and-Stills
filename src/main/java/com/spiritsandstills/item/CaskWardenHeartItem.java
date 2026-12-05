package com.spiritsandstills.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

public class CaskWardenHeartItem extends Item {
	public CaskWardenHeartItem(Properties properties) {
		super(properties);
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
		tooltipAdder.accept(Component.literal("Dropped by The Cask Warden")
				.withStyle(ChatFormatting.LIGHT_PURPLE));
		tooltipAdder.accept(Component.literal("Craft into an Elixir of Renewal to reverse permanent alcohol damage")
				.withStyle(ChatFormatting.AQUA));
	}
}


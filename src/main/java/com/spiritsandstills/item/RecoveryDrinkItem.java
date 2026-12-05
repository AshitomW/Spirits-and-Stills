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

public class RecoveryDrinkItem extends Item {
	public enum Kind {
		DETOX_TEA,
		CHARCOAL_TONIC
	}

	private final Kind kind;

	public RecoveryDrinkItem(Properties properties, Kind kind) {
		super(properties);
		this.kind = kind;
	}

	@Override
	public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
		if (!level.isClientSide() && entity instanceof ServerPlayer serverPlayer) {
			switch (kind) {
				case DETOX_TEA -> IntoxicationManager.onDetoxTeaConsumed(serverPlayer);
				case CHARCOAL_TONIC -> IntoxicationManager.onCharcoalTonicConsumed(serverPlayer);
			}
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
		if (kind == Kind.DETOX_TEA) {
			tooltipAdder.accept(Component.literal("-20% BAC, eases Hangover, stops new strain (permanent HP loss remains)")
					.withStyle(ChatFormatting.AQUA));
			tooltipAdder.accept(Component.literal("Grants Detox (60s) for 3x faster BAC clearance")
					.withStyle(ChatFormatting.GREEN));
		} else {
			tooltipAdder.accept(Component.literal("-35% BAC, cures Alcohol Poisoning")
					.withStyle(ChatFormatting.AQUA));
			tooltipAdder.accept(Component.literal("Causes brief Nausea (4s)")
					.withStyle(ChatFormatting.YELLOW));
		}
	}
}

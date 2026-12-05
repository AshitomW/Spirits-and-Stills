package com.spiritsandstills.item;

import com.spiritsandstills.alcohol.PlayerAlcoholData;
import com.spiritsandstills.registry.ModAttachments;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

public class BreathalyzerItem extends Item {
	public BreathalyzerItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
			PlayerAlcoholData data = ModAttachments.get(serverPlayer);
			PlayerAlcoholData.Stage stage = data.getIntoxicationStage();
			int lostHearts = (int) Math.round(-data.getMaxHealthPenalty() / 2.0);
			int hangoverSec = data.hangoverTicks() / 20;

			ChatFormatting stageColor = switch (stage) {
				case SOBER -> ChatFormatting.GRAY;
				case BUZZED -> ChatFormatting.GREEN;
				case TIPSY -> ChatFormatting.YELLOW;
				case DRUNK -> ChatFormatting.GOLD;
				case POISONED -> ChatFormatting.RED;
			};

			Component readout = Component.literal("BAC: ")
					.withStyle(ChatFormatting.WHITE)
					.append(Component.literal(String.format("%.1f%% (%s)", data.bac(), stage.label())).withStyle(stageColor))
					.append(Component.literal(" | Strain: ").withStyle(ChatFormatting.GRAY))
					.append(Component.literal(String.format("%.1f%%", data.liverStrain()))
							.withStyle(data.liverStrain() >= 25.0f ? ChatFormatting.RED : ChatFormatting.GREEN))
					.append(Component.literal(" | Hearts Lost: -" + lostHearts)
							.withStyle(lostHearts > 0 ? ChatFormatting.DARK_RED : ChatFormatting.GRAY));

			serverPlayer.sendSystemMessage(readout, false);
			if (hangoverSec > 0 || data.staggeredDamage() > 0.1f) {
				serverPlayer.sendSystemMessage(
						Component.literal(String.format("Hangover: %ds | Staggered Damage Pool: %.1f HP", hangoverSec, data.staggeredDamage()))
								.withStyle(ChatFormatting.YELLOW),
						false
				);
			}
			player.getCooldowns().addCooldown(player.getItemInHand(hand), 20);
		}
		return InteractionResult.SUCCESS;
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
		tooltipAdder.accept(Component.literal("Hold in either hand to display the live Alcohol Status HUD")
				.withStyle(ChatFormatting.AQUA));
		tooltipAdder.accept(Component.literal("Right-click for a chat readout of BAC, Liver Strain, and Permanent Heart Loss")
				.withStyle(ChatFormatting.GRAY));
	}
}

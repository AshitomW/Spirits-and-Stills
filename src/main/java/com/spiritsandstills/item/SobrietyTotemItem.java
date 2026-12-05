package com.spiritsandstills.item;

import com.spiritsandstills.alcohol.IntoxicationManager;
import com.spiritsandstills.dimension.ModDimensions;
import com.spiritsandstills.registry.ModEffects;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

public class SobrietyTotemItem extends Item {
	public SobrietyTotemItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
			if (level.dimension().equals(ModDimensions.FERMENTIA) && ModDimensions.isTrappedByBlackout(serverPlayer)) {
				ModDimensions.notifyTrapped(serverPlayer);
				player.getCooldowns().addCooldown(player.getItemInHand(hand), 40);
				return InteractionResult.FAIL;
			}
			IntoxicationManager.reduceStrainAndBac(serverPlayer, 40.0f, 10.0f);
			serverPlayer.removeEffect(ModEffects.HANGOVER);
			serverPlayer.removeEffect(ModEffects.ALCOHOL_POISONING);
			level.playSound(null, serverPlayer.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.8f, 1.2f);

			if (level.dimension().equals(ModDimensions.FERMENTIA)) {
				ModDimensions.teleportBackToOverworld(serverPlayer);
			} else {
				serverPlayer.sendSystemMessage(Component.literal("The Sobriety Totem clears your head.").withStyle(ChatFormatting.AQUA), true);
			}

			if (!serverPlayer.isCreative()) {
				player.getItemInHand(hand).shrink(1);
			}
			player.getCooldowns().addCooldown(player.getItemInHand(hand), 40);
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
		tooltipAdder.accept(Component.literal("Returns you from The Fermentia & clears -40% BAC + acute effects")
				.withStyle(ChatFormatting.AQUA));
	}
}

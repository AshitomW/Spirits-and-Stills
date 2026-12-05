package com.spiritsandstills.client;

import com.spiritsandstills.alcohol.AlcoholThresholds;
import com.spiritsandstills.alcohol.PlayerAlcoholData;
import com.spiritsandstills.config.ModConfig;
import com.spiritsandstills.registry.ModAttachments;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

public final class ChatSlurHandler {
	private ChatSlurHandler() {
	}

	public static void register() {
		ClientSendMessageEvents.MODIFY_CHAT.register(message -> {
			if (!ModConfig.get().enableChatSlurring || message == null || message.isEmpty()) {
				return message;
			}
			LocalPlayer player = Minecraft.getInstance().player;
			if (player == null) {
				return message;
			}
			PlayerAlcoholData data = player.getAttachedOrElse(ModAttachments.PLAYER_ALCOHOL, PlayerAlcoholData.DEFAULT);
			if (data.bac() < AlcoholThresholds.BAC_DRUNK) {
				return message;
			}
			String slurred = message
					.replace("s", "sh")
					.replace("S", "Sh");
			if (data.bac() >= AlcoholThresholds.BAC_NAUSEA && player.getRandom().nextFloat() < 0.35f) {
				slurred = slurred + " *hic*";
			}
			return slurred;
		});
	}
}

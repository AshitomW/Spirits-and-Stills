package com.spiritsandstills.client;

import com.spiritsandstills.alcohol.PlayerAlcoholData;
import com.spiritsandstills.config.ModConfig;
import com.spiritsandstills.registry.ModAttachments;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.player.LocalPlayer;

public final class DrunkChaosClientHandler {
	private static int slotSlipCooldown = 0;

	private DrunkChaosClientHandler() {
	}

	public static void register() {
		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			LocalPlayer player = mc.player;
			if (player == null || mc.isPaused() || ModConfig.get().reducedMotion) {
				return;
			}
			PlayerAlcoholData data = player.getAttachedOrElse(ModAttachments.PLAYER_ALCOHOL, PlayerAlcoholData.DEFAULT);
			float bac = data.bac();
			if (bac < 50.0f) {
				return;
			}

			float intensity = Math.min(1.0f, (bac - 50.0f) / 50.0f);
			double t = player.tickCount * 0.06;
			double dyaw = Math.sin(t) * (0.35 + 0.9 * intensity);
			double dpitch = Math.cos(t * 0.7) * (0.15 + 0.4 * intensity);
			player.turn(dyaw, dpitch);

			if (bac >= 65.0f && mc.mouseHandler.isMouseGrabbed()) {
				if (slotSlipCooldown > 0) {
					slotSlipCooldown--;
				} else if (player.getRandom().nextFloat() < 0.02f) {
					int currentSlot = player.getInventory().getSelectedSlot();
					int step = player.getRandom().nextBoolean() ? 1 : -1;
					int nextSlot = Math.floorMod(currentSlot + step, 9);
					player.getInventory().setSelectedSlot(nextSlot);
					slotSlipCooldown = 80;
				}
			}
		});
	}
}

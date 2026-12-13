package com.spiritsandstills.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.spiritsandstills.alcohol.AlcoholThresholds;
import com.spiritsandstills.alcohol.PlayerAlcoholData;
import com.spiritsandstills.config.ModConfig;
import com.spiritsandstills.registry.ModAttachments;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
	@Inject(method = "bobView", at = @At("TAIL"))
	private void spiritsAndStills$applyDrunkSway(CameraRenderState cameraState, PoseStack poseStack, CallbackInfo ci) {
		if (ModConfig.get().reducedMotion) {
			return;
		}
		LocalPlayer player = Minecraft.getInstance().player;
		if (player == null) {
			return;
		}
		PlayerAlcoholData data = player.getAttachedOrElse(ModAttachments.PLAYER_ALCOHOL, PlayerAlcoholData.DEFAULT);
		float bac = data.bac();
		if (bac < AlcoholThresholds.BAC_TIPSY) {
			return;
		}

		float intensity = Math.min(1.0f, (bac - AlcoholThresholds.BAC_TIPSY) / (100.0f - AlcoholThresholds.BAC_TIPSY));
		float time = (player.tickCount + cameraState.cameraEntityPartialTicks) * 0.035f;

		float rollDegrees = (float) Math.sin(time) * (0.25f + 0.55f * intensity);
		float pitchDegrees = (float) Math.cos(time * 0.8f) * (0.08f + 0.16f * intensity);

		poseStack.rotateDegrees(Axis.ZP, rollDegrees);
		poseStack.rotateDegrees(Axis.XP, pitchDegrees);
	}
}

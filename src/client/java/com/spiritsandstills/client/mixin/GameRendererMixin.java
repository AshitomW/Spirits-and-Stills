package com.spiritsandstills.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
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
		if (bac < 20.0f) {
			return;
		}

		float intensity = Math.min(1.0f, (bac - 20.0f) / 70.0f);
		float time = (player.tickCount + cameraState.cameraEntityPartialTicks) * 0.11f;

		float rollDegrees = (float) (Math.sin(time) * (4.0f + 14.0f * intensity)
				+ Math.sin(time * 1.9f) * 3.5f * intensity);
		float pitchDegrees = (float) Math.cos(time * 1.3f) * (2.0f + 5.5f * intensity);
		float driftX = (float) Math.cos(time * 0.85f) * 0.11f * intensity;
		float driftY = (float) Math.sin(time * 1.6f) * 0.06f * intensity;

		poseStack.translate(driftX, driftY, 0.0f);
		poseStack.rotateDegrees(Axis.ZP, rollDegrees);
		poseStack.rotateDegrees(Axis.XP, pitchDegrees);
	}
}

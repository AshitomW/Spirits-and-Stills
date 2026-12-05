package com.spiritsandstills.client;

import com.spiritsandstills.SpiritsAndStillsMod;
import com.spiritsandstills.alcohol.AlcoholProfile;
import com.spiritsandstills.alcohol.AlcoholThresholds;
import com.spiritsandstills.alcohol.PlayerAlcoholData;
import com.spiritsandstills.config.ModConfig;
import com.spiritsandstills.item.AlcoholDrinkItem;
import com.spiritsandstills.item.BreathalyzerItem;
import com.spiritsandstills.registry.ModAttachments;
import com.spiritsandstills.registry.ModEffects;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffects;

import java.util.ArrayList;
import java.util.List;

public final class AlcoholHudOverlay {
	private static final Identifier HUD_ID = Identifier.fromNamespaceAndPath(
			SpiritsAndStillsMod.MOD_ID, "alcohol_status_hud"
	);

	private static final int PANEL_WIDTH = 158;
	private static final int BAR_WIDTH = 148;
	private static final int PAD = 5;

	private record StatusLine(String text, int color) {
	}

	private AlcoholHudOverlay() {
	}

	public static void register() {
		HudElementRegistry.attachElementAfter(VanillaHudElements.HOTBAR, HUD_ID, AlcoholHudOverlay::render);
	}

	private static void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		if (player == null) {
			return;
		}

		PlayerAlcoholData data = player.getAttachedOrElse(ModAttachments.PLAYER_ALCOHOL, PlayerAlcoholData.DEFAULT);
		boolean hasDetox = player.hasEffect(ModEffects.DETOX);
		AlcoholDrinkItem heldDrink = findHeldAlcohol(player);
		boolean holdingBreathalyzer = player.getMainHandItem().getItem() instanceof BreathalyzerItem
				|| player.getOffhandItem().getItem() instanceof BreathalyzerItem;

		Font font = mc.font;
		int screenW = graphics.guiWidth();
		int screenH = graphics.guiHeight();
		int lostHearts = (int) Math.round(-data.getMaxHealthPenalty() / 2.0);

		if (data.bac() >= AlcoholThresholds.BAC_TIPSY) {
			renderBacVignette(graphics, player, data.bac(), screenW, screenH);
		}

		if (lostHearts > 0 && !player.isCreative() && !player.isSpectator()) {
			renderHeartPenaltyBadge(graphics, font, screenW, screenH, lostHearts);
		}

		if (!ModConfig.get().alwaysShowHud && !holdingBreathalyzer) {
			return;
		}

		List<StatusLine> extraLines = new ArrayList<>();
		if (data.hangoverTicks() > 0) {
			extraLines.add(new StatusLine(
					String.format("Hangover: %ds (Slow mining, glare)", data.hangoverTicks() / 20),
					0xFFF2C94C
			));
		}
		if (data.staggeredDamage() > 0.05f) {
			extraLines.add(new StatusLine(
					String.format("Delayed Dmg: %.1f HP (bleeding)", data.staggeredDamage()),
					0xFFF2994A
			));
		}
		if (hasDetox) {
			String detoxMsg = ModConfig.get().permanentHeartLoss
					? "Detox Active: 3x faster BAC clearance"
					: "Detox Active: 3x BAC & strain recovery";
			extraLines.add(new StatusLine(detoxMsg, 0xFF4CD995));
		}
		if (data.bingeCounter() >= 3) {
			extraLines.add(new StatusLine("Tolerance x" + data.bingeCounter() + ": Drink buffs weaker", 0xFFE69138));
		}
		if (heldDrink != null) {
			AlcoholProfile profile = heldDrink.getProfile();
			float projected = PlayerAlcoholData.clampPercent(data.bac() + profile.bacIncrease());
			PlayerAlcoholData.Stage projectedStage = PlayerAlcoholData.stageForBac(projected);
			extraLines.add(new StatusLine(
					String.format("Next sip: +%.0f%% -> %.0f%% (%s)", profile.bacIncrease(), projected, projectedStage.label()),
					projectedStage.argbColor()
			));
		}

		int baseHeight = PAD + 10 + 7 + 11 + 4 + 10 + 7 + 11 + PAD;
		int extraHeight = extraLines.isEmpty() ? 0 : (3 + extraLines.size() * 10);
		int panelHeight = baseHeight + extraHeight;

		int x = (screenW / 2) + 98;
		int y = screenH - panelHeight - 4;
		if (x + PANEL_WIDTH > screenW - 4) {
			x = 6;
			y = 6;
		}

		PlayerAlcoholData.Stage stage = data.getIntoxicationStage();
		int borderColor = data.bac() >= AlcoholThresholds.BAC_BUZZED ? stage.argbColor() : 0xFF555B66;

		graphics.fill(x - 1, y - 1, x + PANEL_WIDTH + 1, y + panelHeight + 1, borderColor);
		graphics.fill(x, y, x + PANEL_WIDTH, y + panelHeight, 0xCC101218);

		int cx = x + PAD;
		int cy = y + PAD;

		String bacLeft = String.format("Alcohol: %.0f%%", data.bac());
		String bacRight = "[" + stage.label() + "]";
		graphics.text(font, bacLeft, cx, cy, 0xFFFFFFFF, true);
		graphics.text(font, bacRight, cx + BAR_WIDTH - font.width(bacRight), cy, stage.argbColor(), true);
		cy += 10;

		drawSegmentedBar(
				graphics, cx, cy, BAR_WIDTH, 5, data.bac(), stage.argbColor(),
				AlcoholThresholds.BAC_TIPSY, AlcoholThresholds.BAC_DRUNK, AlcoholThresholds.BAC_POISONING, AlcoholThresholds.BAC_BLACKOUT_RIFT
		);
		cy += 7;

		graphics.text(font, explainBac(data.bac()), cx, cy, 0xFFD0D5DD, true);
		cy += 11;

		graphics.fill(cx, cy + 1, cx + BAR_WIDTH, cy + 2, 0x44FFFFFF);
		cy += 4;

		String strainLeft = String.format("Liver Strain: %.0f%%", data.liverStrain());
		String strainRight = lostHearts > 0 ? ("-" + lostHearts + (lostHearts == 1 ? " Heart" : " Hearts")) : "Safe";
		int strainColor = lostHearts > 0
				? (data.liverStrain() >= AlcoholThresholds.STRAIN_TIER_3 ? 0xFFEB5757 : 0xFFF2994A)
				: 0xFF7CE06E;

		graphics.text(font, strainLeft, cx, cy, 0xFFE2E8F0, true);
		graphics.text(font, strainRight, cx + BAR_WIDTH - font.width(strainRight), cy, strainColor, true);
		cy += 10;

		drawSegmentedBar(
				graphics, cx, cy, BAR_WIDTH, 5, data.liverStrain(), strainColor,
				AlcoholThresholds.STRAIN_TIER_1, AlcoholThresholds.STRAIN_TIER_2, AlcoholThresholds.STRAIN_TIER_3, AlcoholThresholds.STRAIN_TIER_4
		);
		cy += 7;

		String strainNote = lostHearts > 0
				? (ModConfig.get().permanentHeartLoss
						? String.format("PERMANENT Max HP -%d", lostHearts * 2)
						: String.format("Max HP -%d · Sober up / Detox Tea", lostHearts * 2))
				: "Permanent heart loss at 25%+";
		graphics.text(font, strainNote, cx, cy, lostHearts > 0 ? 0xFFFFB4A2 : 0xFFA0AEC0, true);
		cy += 11;

		if (!extraLines.isEmpty()) {
			graphics.fill(cx, cy, cx + BAR_WIDTH, cy + 1, 0x44FFFFFF);
			cy += 3;
			for (StatusLine line : extraLines) {
				graphics.text(font, line.text(), cx, cy, line.color(), true);
				cy += 10;
			}
		}
	}

	private static void renderBacVignette(
			GuiGraphicsExtractor graphics, LocalPlayer player, float bac, int screenW, int screenH
	) {
		float intensity = Math.min(1.0f, (bac - AlcoholThresholds.BAC_TIPSY) / (100.0f - AlcoholThresholds.BAC_TIPSY));
		float pulse = ModConfig.get().reducedMotion
				? 1.0f
				: (0.78f + 0.22f * (float) Math.sin(player.tickCount * 0.12));
		int alpha = Math.max(12, Math.min(72, Math.round((18 + 48 * intensity) * pulse)));
		int rgb;
		if (bac >= AlcoholThresholds.BAC_POISONING) {
			rgb = 0xAA1818;
		} else if (player.hasEffect(MobEffects.NIGHT_VISION) && bac >= 35.0f) {
			rgb = 0x38CC6E;
		} else {
			rgb = 0xD98A2B;
		}
		int topColor = (alpha << 24) | rgb;
		int clearColor = rgb;

		int band = 18;
		graphics.fillGradient(0, 0, screenW, band, topColor, clearColor);
		graphics.fillGradient(0, screenH - band, screenW, screenH, clearColor, topColor);
	}

	private static void renderHeartPenaltyBadge(
			GuiGraphicsExtractor graphics, Font font, int screenW, int screenH, int lostHearts
	) {
		String badge = "-" + lostHearts + "\u2665";
		int textW = font.width(badge);
		int boxW = textW + 6;
		int bx = Math.max(4, (screenW / 2) - 91 - boxW - 5);
		int by = screenH - 40;

		graphics.fill(bx - 1, by - 1, bx + boxW + 1, by + 11, 0xFFB83232);
		graphics.fill(bx, by, bx + boxW, by + 10, 0xCC1B0B0D);
		graphics.text(font, badge, bx + 3, by + 1, 0xFFFF6B6B, true);
	}

	private static void drawSegmentedBar(
			GuiGraphicsExtractor graphics,
			int x,
			int y,
			int width,
			int height,
			float percent,
			int fillColor,
			float... ticks
	) {
		graphics.fill(x, y, x + width, y + height, 0xCC1E222B);
		int fillW = Math.round((PlayerAlcoholData.clampPercent(percent) / 100.0f) * width);
		if (fillW > 0) {
			graphics.fill(x, y, x + fillW, y + height, fillColor);
		}
		for (float tick : ticks) {
			int tx = x + Math.round((tick / 100.0f) * width);
			graphics.fill(tx, y, tx + 1, y + height, 0x88FFFFFF);
		}
	}

	private static String explainBac(float bac) {
		if (bac >= AlcoholThresholds.BAC_BLACKOUT_RIFT) return "BLACKOUT RISK! Use Charcoal/Detox";
		if (bac >= AlcoholThresholds.BAC_POISONING) return "Poison dmg! Blackout at 95%";
		if (bac >= AlcoholThresholds.BAC_DRUNK) return "Stumbles · +25% Fall Dmg";
		if (bac >= AlcoholThresholds.BAC_TIPSY) return "Smooth sway · Buffs active";
		if (bac >= AlcoholThresholds.BAC_BUZZED) return "Drink buffs active";
		return "Clear-headed";
	}

	private static AlcoholDrinkItem findHeldAlcohol(LocalPlayer player) {
		if (player.getMainHandItem().getItem() instanceof AlcoholDrinkItem mainDrink) {
			return mainDrink;
		}
		if (player.getOffhandItem().getItem() instanceof AlcoholDrinkItem offDrink) {
			return offDrink;
		}
		return null;
	}
}

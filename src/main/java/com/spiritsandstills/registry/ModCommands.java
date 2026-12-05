package com.spiritsandstills.registry;

import com.mojang.brigadier.arguments.FloatArgumentType;
import com.spiritsandstills.alcohol.IntoxicationManager;
import com.spiritsandstills.alcohol.PlayerAlcoholData;
import com.spiritsandstills.dimension.ModDimensions;
import com.spiritsandstills.entity.CaskWardenEntity;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;

public final class ModCommands {
	private ModCommands() {
	}

	public static void register() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
				dispatcher.register(Commands.literal("alcohol")
						.then(Commands.literal("status")
								.executes(ctx -> {
									ServerPlayer player = ctx.getSource().getPlayerOrException();
									PlayerAlcoholData data = ModAttachments.get(player);
									int lostHearts = (int) Math.round(-data.getMaxHealthPenalty() / 2.0);
									ctx.getSource().sendSuccess(() -> Component.literal(String.format(
											"BAC: %.1f%% (%s) | Liver Strain: %.1f%% | Hearts Lost: -%d | Hangover: %ds | Staggered: %.1f HP",
											data.bac(),
											data.getIntoxicationStage().label(),
											data.liverStrain(),
											lostHearts,
											data.hangoverTicks() / 20,
											data.staggeredDamage()
									)).withStyle(ChatFormatting.GOLD), false);
									return 1;
								}))
						.then(Commands.literal("set")
								.requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
								.then(Commands.literal("bac")
										.then(Commands.argument("value", FloatArgumentType.floatArg(0.0f, 100.0f))
												.executes(ctx -> {
													ServerPlayer player = ctx.getSource().getPlayerOrException();
													float val = FloatArgumentType.getFloat(ctx, "value");
													PlayerAlcoholData updated = ModAttachments.get(player).withBac(val);
													ModAttachments.set(player, updated);
													ctx.getSource().sendSuccess(() -> Component.literal(
															String.format("Set BAC to %.1f%% (%s)", updated.bac(), updated.getIntoxicationStage().label())
													), true);
													return 1;
												})))
								.then(Commands.literal("strain")
										.then(Commands.argument("value", FloatArgumentType.floatArg(0.0f, 100.0f))
												.executes(ctx -> {
													ServerPlayer player = ctx.getSource().getPlayerOrException();
													float val = FloatArgumentType.getFloat(ctx, "value");
													PlayerAlcoholData updated = ModAttachments.get(player).withLiverStrain(val);
													ModAttachments.set(player, updated);
													IntoxicationManager.applyMaxHealthPenalty(player, updated);
													int lostHearts = (int) Math.round(-updated.getMaxHealthPenalty() / 2.0);
													ctx.getSource().sendSuccess(() -> Component.literal(
															String.format("Set Liver Strain to %.1f%% (Hearts Lost: -%d)", updated.liverStrain(), lostHearts)
													), true);
													return 1;
												}))))
						.then(Commands.literal("reset")
								.requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
								.executes(ctx -> {
									ServerPlayer player = ctx.getSource().getPlayerOrException();
									ModAttachments.set(player, PlayerAlcoholData.DEFAULT);
									ModAttachments.setReturnLocation(player, ModAttachments.getReturnLocation(player).withTrappedByBlackout(false));
									IntoxicationManager.applyMaxHealthPenalty(player, PlayerAlcoholData.DEFAULT);
									player.removeEffect(ModEffects.TIPSY);
									player.removeEffect(ModEffects.HANGOVER);
									player.removeEffect(ModEffects.ALCOHOL_POISONING);
									player.removeEffect(ModEffects.CIRRHOSIS);
									player.removeEffect(ModEffects.LIQUID_COURAGE);
									ctx.getSource().sendSuccess(() -> Component.literal("Reset alcohol status and restored max hearts."), true);
									return 1;
								}))
						.then(Commands.literal("dimension")
								.requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
								.executes(ctx -> {
									ServerPlayer player = ctx.getSource().getPlayerOrException();
									if (player.level().dimension().equals(ModDimensions.FERMENTIA)) {
										ModDimensions.teleportBackToOverworld(player);
										ctx.getSource().sendSuccess(() -> Component.literal("Returned to the Overworld."), true);
									} else {
										ModDimensions.teleportToFermentia(player, false);
										ctx.getSource().sendSuccess(() -> Component.literal("Teleported to The Fermentia."), true);
									}
									return 1;
								}))
						.then(Commands.literal("boss")
								.requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
								.executes(ctx -> {
									ServerPlayer player = ctx.getSource().getPlayerOrException();
									CaskWardenEntity boss = ModEntities.CASK_WARDEN.create(player.level(), EntitySpawnReason.COMMAND);
									if (boss != null) {
										boss.snapTo(player.getX() + 3.0, player.getY(), player.getZ(), 0.0f, 0.0f);
										player.level().addFreshEntity(boss);
									}
									ctx.getSource().sendSuccess(() -> Component.literal("Summoned The Cask Warden."), true);
									return 1;
								}))
				)
		);
	}
}

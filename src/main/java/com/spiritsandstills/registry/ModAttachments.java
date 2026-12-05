package com.spiritsandstills.registry;

import com.spiritsandstills.SpiritsAndStillsMod;
import com.spiritsandstills.alcohol.IntoxicationManager;
import com.spiritsandstills.alcohol.PlayerAlcoholData;
import com.spiritsandstills.alcohol.ReturnLocation;
import com.spiritsandstills.config.ModConfig;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

public final class ModAttachments {
	public static final AttachmentType<PlayerAlcoholData> PLAYER_ALCOHOL = AttachmentRegistry.create(
			Identifier.fromNamespaceAndPath(SpiritsAndStillsMod.MOD_ID, "player_alcohol_data"),
			builder -> builder
					.initializer(() -> PlayerAlcoholData.DEFAULT)
					.persistent(PlayerAlcoholData.CODEC)
					.syncWith(PlayerAlcoholData.STREAM_CODEC, AttachmentSyncPredicate.targetOnly())
	);

	public static final AttachmentType<ReturnLocation> BLACKOUT_RETURN = AttachmentRegistry.create(
			Identifier.fromNamespaceAndPath(SpiritsAndStillsMod.MOD_ID, "blackout_return"),
			builder -> builder
					.initializer(() -> ReturnLocation.EMPTY)
					.persistent(ReturnLocation.CODEC)
	);

	private ModAttachments() {
	}

	public static PlayerAlcoholData get(ServerPlayer player) {
		return player.getAttachedOrCreate(PLAYER_ALCOHOL);
	}

	public static void set(ServerPlayer player, PlayerAlcoholData data) {
		player.setAttached(PLAYER_ALCOHOL, data);
	}

	public static ReturnLocation getReturnLocation(ServerPlayer player) {
		return player.getAttachedOrCreate(BLACKOUT_RETURN);
	}

	public static void setReturnLocation(ServerPlayer player, ReturnLocation loc) {
		player.setAttached(BLACKOUT_RETURN, loc);
	}

	public static void register() {
		ServerPlayerEvents.COPY_FROM.register((oldPlayer, newPlayer, alive) -> {
			PlayerAlcoholData oldData = oldPlayer.getAttachedOrCreate(PLAYER_ALCOHOL);
			if (alive) {
				set(newPlayer, oldData);
				setReturnLocation(newPlayer, getReturnLocation(oldPlayer));
			} else {
				float keptStrain = ModConfig.get().permanentHeartLoss
						? oldData.liverStrain()
						: (ModConfig.get().retainStrainOnDeath ? oldData.liverStrain() * 0.5f : 0.0f);
				set(newPlayer, new PlayerAlcoholData(0.0f, keptStrain, 0.0f, 0, 0.0f, 0, 0L));
				setReturnLocation(newPlayer, getReturnLocation(oldPlayer).withTrappedByBlackout(false));
			}
			IntoxicationManager.applyMaxHealthPenalty(newPlayer, get(newPlayer));
		});

		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			ServerPlayer player = handler.player;
			IntoxicationManager.applyMaxHealthPenalty(player, get(player));
		});
	}
}

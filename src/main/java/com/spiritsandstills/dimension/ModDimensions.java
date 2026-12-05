package com.spiritsandstills.dimension;

import com.spiritsandstills.SpiritsAndStillsMod;
import com.spiritsandstills.alcohol.IntoxicationManager;
import com.spiritsandstills.alcohol.ReturnLocation;
import com.spiritsandstills.block.AlcoholPortalBlock;
import com.spiritsandstills.registry.ModAttachments;
import com.spiritsandstills.registry.ModBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class ModDimensions {
	public static final ResourceKey<Level> FERMENTIA = ResourceKey.create(
			Registries.DIMENSION,
			Identifier.fromNamespaceAndPath(SpiritsAndStillsMod.MOD_ID, "fermentia")
	);

	public static final ResourceKey<Biome> AMBER_SEA = ResourceKey.create(
			Registries.BIOME, Identifier.fromNamespaceAndPath(SpiritsAndStillsMod.MOD_ID, "amber_sea")
	);
	public static final ResourceKey<Biome> CRIMSON_VINEYARD = ResourceKey.create(
			Registries.BIOME, Identifier.fromNamespaceAndPath(SpiritsAndStillsMod.MOD_ID, "crimson_vineyard")
	);
	public static final ResourceKey<Biome> DISTILLERY_SPIRES = ResourceKey.create(
			Registries.BIOME, Identifier.fromNamespaceAndPath(SpiritsAndStillsMod.MOD_ID, "distillery_spires")
	);
	public static final ResourceKey<Biome> HANGOVER_BADLANDS = ResourceKey.create(
			Registries.BIOME, Identifier.fromNamespaceAndPath(SpiritsAndStillsMod.MOD_ID, "hangover_badlands")
	);

	private static final Map<UUID, Long> PORTAL_COOLDOWN_UNTIL = new ConcurrentHashMap<>();
	private static final long COOLDOWN_TICKS = 80L;

	private ModDimensions() {
	}

	public static boolean canTriggerPortal(ServerPlayer player) {
		long now = player.level().getGameTime();
		Long until = PORTAL_COOLDOWN_UNTIL.get(player.getUUID());
		return until == null || now >= until;
	}

	private static void setPortalCooldown(ServerPlayer player) {
		PORTAL_COOLDOWN_UNTIL.put(player.getUUID(), player.level().getGameTime() + COOLDOWN_TICKS);
	}

	public static void teleportToFermentia(ServerPlayer player, boolean fromBlackout) {
		MinecraftServer server = player.level().getServer();
		if (server == null) {
			return;
		}
		ServerLevel target = server.getLevel(FERMENTIA);
		if (target == null) {
			SpiritsAndStillsMod.LOGGER.error("Dimension {} not loaded!", FERMENTIA.identifier());
			return;
		}

		if (!player.level().dimension().equals(FERMENTIA)) {
			ModAttachments.setReturnLocation(player, new ReturnLocation(
					player.level().dimension().identifier(),
					player.getX(),
					player.getY(),
					player.getZ(),
					fromBlackout
			));
		}

		int targetX = (int) Math.floor(player.getX() / 4.0);
		int targetZ = (int) Math.floor(player.getZ() / 4.0);
		BlockPos landing = ensureSafeLanding(target, targetX, targetZ, !fromBlackout);

		player.teleport(new TeleportTransition(
				target,
				Vec3.atBottomCenterOf(landing),
				Vec3.ZERO,
				player.getYRot(),
				player.getXRot(),
				TeleportTransition.PLAY_PORTAL_SOUND
		));
		setPortalCooldown(player);
		IntoxicationManager.applyMaxHealthPenalty(player, ModAttachments.get(player));
		if (fromBlackout) {
			player.sendSystemMessage(
					Component.translatable("message.spirits_and_stills.blackout_trapped")
							.withStyle(ChatFormatting.DARK_RED),
					false
			);
		} else {
			player.sendSystemMessage(
					Component.translatable("message.spirits_and_stills.entered_fermentia")
							.withStyle(ChatFormatting.GOLD),
					true
			);
		}
	}

	public static boolean isTrappedByBlackout(ServerPlayer player) {
		return player.level().dimension().equals(FERMENTIA)
				&& ModAttachments.getReturnLocation(player).trappedByBlackout();
	}

	public static void notifyTrapped(ServerPlayer player) {
		setPortalCooldown(player);
		player.level().playSound(null, player.blockPosition(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 1.0f, 0.85f);
		player.sendSystemMessage(
				Component.translatable("message.spirits_and_stills.cannot_escape_blackout")
						.withStyle(ChatFormatting.RED),
				true
		);
	}

	public static void releaseFromBlackout(ServerLevel fermentiaLevel, BlockPos bossPos) {
		boolean releasedAny = false;
		for (ServerPlayer player : fermentiaLevel.players()) {
			ReturnLocation loc = ModAttachments.getReturnLocation(player);
			if (loc.trappedByBlackout()) {
				ModAttachments.setReturnLocation(player, loc.withTrappedByBlackout(false));
				player.sendSystemMessage(
						Component.translatable("message.spirits_and_stills.blackout_released")
								.withStyle(ChatFormatting.GREEN),
						false
				);
				releasedAny = true;
			}
		}
		if (releasedAny) {
			buildReturnPortalFrame(fermentiaLevel, bossPos.offset(2, 1, 0));
		}
	}

	public static void teleportBackToOverworld(ServerPlayer player) {
		MinecraftServer server = player.level().getServer();
		if (server == null) {
			return;
		}
		ReturnLocation saved = ModAttachments.getReturnLocation(player).withTrappedByBlackout(false);
		ModAttachments.setReturnLocation(player, saved);
		ResourceKey<Level> returnKey = ResourceKey.create(Registries.DIMENSION, saved.dimension());
		ServerLevel target = server.getLevel(returnKey);
		if (target == null || target.dimension().equals(FERMENTIA)) {
			target = server.overworld();
			BlockPos spawn = target.getRespawnData().pos();
			saved = new ReturnLocation(Level.OVERWORLD.identifier(), spawn.getX() + 0.5, spawn.getY() + 1.0, spawn.getZ() + 0.5, false);
		}

		BlockPos candidate = BlockPos.containing(saved.x(), saved.y(), saved.z());
		target.getChunk(candidate.getX() >> 4, candidate.getZ() >> 4);
		while (!target.getBlockState(candidate).isAir() && candidate.getY() < target.getMaxY() - 2) {
			candidate = candidate.above();
		}

		player.teleport(new TeleportTransition(
				target,
				Vec3.atBottomCenterOf(candidate),
				Vec3.ZERO,
				player.getYRot(),
				player.getXRot(),
				TeleportTransition.PLAY_PORTAL_SOUND
		));
		setPortalCooldown(player);
		IntoxicationManager.applyMaxHealthPenalty(player, ModAttachments.get(player));
	}

	private static BlockPos ensureSafeLanding(ServerLevel level, int x, int z, boolean buildReturnPortal) {
		level.getChunk(x >> 4, z >> 4);
		int surfaceY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);

		BlockPos ground = new BlockPos(x, Math.max(66, surfaceY - 1), z);
		BlockState groundState = level.getBlockState(ground);

		if (!groundState.isSolid() || ground.getY() < 64) {
			int platY = 72;
			for (int dx = -1; dx <= 1; dx++) {
				for (int dz = -1; dz <= 1; dz++) {
					BlockPos p = new BlockPos(x + dx, platY, z + dz);
					level.setBlock(p, ModBlocks.CHARRED_BARREL_STAVES.defaultBlockState(), 3);
					for (int dy = 1; dy <= 4; dy++) {
						level.setBlock(p.above(dy), Blocks.AIR.defaultBlockState(), 3);
					}
				}
			}
			ground = new BlockPos(x, platY, z);
		} else {
			for (int dy = 1; dy <= 3; dy++) {
				if (!level.getBlockState(ground.above(dy)).isAir()) {
					level.setBlock(ground.above(dy), Blocks.AIR.defaultBlockState(), 3);
				}
			}
		}

		if (buildReturnPortal) {
			buildReturnPortalFrame(level, ground.offset(2, 1, 0));
		}
		return ground.above();
	}

	private static void buildReturnPortalFrame(ServerLevel level, BlockPos base) {
		BlockState frame = ModBlocks.CHARRED_BARREL_STAVES.defaultBlockState();
		BlockState portal = ModBlocks.FERMENTIA_PORTAL.defaultBlockState().setValue(AlcoholPortalBlock.AXIS, Direction.Axis.X);
		for (int dy = -1; dy <= 3; dy++) {
			for (int dx = -1; dx <= 2; dx++) {
				BlockPos p = base.offset(dx, dy, 0);
				boolean isEdge = dx == -1 || dx == 2 || dy == -1 || dy == 3;
				level.setBlock(p, isEdge ? frame : portal, 3);
			}
		}
	}
}

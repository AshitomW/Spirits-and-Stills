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
	private static final int SEA_LEVEL = 63;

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
			BlockPos ground = bossPos.below();
			if (!fermentiaLevel.getBlockState(ground).isSolid()) {
				ground = fermentiaLevel.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bossPos).below();
			}
			buildReturnPortalFrame(fermentiaLevel, ground);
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

		int centerX = (int) Math.floor(saved.x());
		int centerZ = (int) Math.floor(saved.z());
		target.getChunk(centerX >> 4, centerZ >> 4);

		BlockPos existingPortal = findExistingPortal(target, centerX, centerZ, 16);
		BlockPos landing;
		if (existingPortal != null) {
			landing = findLandingNear(target, existingPortal, 4);
		} else {
			BlockPos site = findPortalSite(target, centerX, centerZ);
			if (site == null) {
				site = buildFallbackIsland(target, centerX, centerZ);
			}
			landing = buildReturnPortalFrame(target, site);
		}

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
	}

	private static BlockPos ensureSafeLanding(ServerLevel level, int x, int z, boolean buildReturnPortal) {
		BlockPos site = findPortalSite(level, x, z);
		if (site == null) {
			site = buildFallbackIsland(level, x, z);
		}
		return buildReturnPortal ? buildReturnPortalFrame(level, site) : ensureStandingSpot(level, site);
	}

	private static BlockPos findPortalSite(ServerLevel level, int centerX, int centerZ) {
		for (int radius = 0; radius <= 24; radius++) {
			for (int dx = -radius; dx <= radius; dx++) {
				for (int dz = -radius; dz <= radius; dz++) {
					if (Math.max(Math.abs(dx), Math.abs(dz)) != radius) {
						continue;
					}
					BlockPos site = tryPortalSite(level, centerX + dx, centerZ + dz);
					if (site != null) {
						return site;
					}
				}
			}
		}
		return null;
	}

	private static BlockPos tryPortalSite(ServerLevel level, int x, int z) {
		level.getChunk(x >> 4, z >> 4);
		int surfaceY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
		if (surfaceY <= SEA_LEVEL + 1) {
			return null;
		}
		BlockPos ground = new BlockPos(x, surfaceY - 1, z);
		if (!level.getBlockState(ground).isSolid() || !level.getFluidState(ground.above()).isEmpty()) {
			return null;
		}
		for (int dx = -1; dx <= 2; dx++) {
			if (!level.getBlockState(ground.offset(dx, 0, 0)).isSolid()) {
				return null;
			}
		}
		if (!level.getBlockState(ground.above()).isAir()) {
			return null;
		}
		return ground;
	}

	private static BlockPos findExistingPortal(ServerLevel level, int centerX, int centerZ, int radius) {
		for (int dx = -radius; dx <= radius; dx++) {
			for (int dz = -radius; dz <= radius; dz++) {
				int x = centerX + dx;
				int z = centerZ + dz;
				level.getChunk(x >> 4, z >> 4);
				int surfaceY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
				for (int y = surfaceY - 4; y <= surfaceY + 4; y++) {
					BlockPos pos = new BlockPos(x, y, z);
					if (level.getBlockState(pos).is(ModBlocks.FERMENTIA_PORTAL)) {
						return pos;
					}
				}
			}
		}
		return null;
	}

	private static BlockPos findLandingNear(ServerLevel level, BlockPos center, int radius) {
		for (int r = 0; r <= radius; r++) {
			for (int dx = -r; dx <= r; dx++) {
				for (int dz = -r; dz <= r; dz++) {
					if (Math.max(Math.abs(dx), Math.abs(dz)) != r) {
						continue;
					}
					for (int dy = 1; dy >= -1; dy--) {
						BlockPos pos = center.offset(dx, dy, dz);
						if (isStandable(level, pos)) {
							return pos;
						}
					}
				}
			}
		}
		return ensureStandingSpot(level, center);
	}

	private static boolean isStandable(ServerLevel level, BlockPos pos) {
		return level.getBlockState(pos).isAir()
				&& level.getBlockState(pos.above()).isAir()
				&& level.getBlockState(pos.below()).isSolid();
	}

	private static BlockPos ensureStandingSpot(ServerLevel level, BlockPos ground) {
		BlockPos spot = ground.above();
		for (int dy = 1; dy <= 3; dy++) {
			BlockPos p = ground.above(dy);
			if (!level.getBlockState(p).isAir()) {
				level.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
			}
		}
		return spot;
	}

	private static BlockPos buildFallbackIsland(ServerLevel level, int x, int z) {
		int surfaceY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
		int topY = Math.max(SEA_LEVEL + 1, Math.max(64, surfaceY));
		BlockState fill = surfaceBlockFor(level, new BlockPos(x, topY, z));
		for (int dx = -3; dx <= 3; dx++) {
			for (int dz = -3; dz <= 3; dz++) {
				if (dx * dx + dz * dz > 10) {
					continue;
				}
				for (int dy = 0; dy >= -3; dy--) {
					level.setBlock(new BlockPos(x + dx, topY + dy, z + dz), fill, 3);
				}
				for (int dy = 1; dy <= 6; dy++) {
					BlockPos p = new BlockPos(x + dx, topY + dy, z + dz);
					if (!level.getBlockState(p).isAir()) {
						level.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
					}
				}
			}
		}
		return new BlockPos(x, topY, z);
	}

	private static BlockState surfaceBlockFor(ServerLevel level, BlockPos pos) {
		var biomeKey = level.getBiome(pos).unwrapKey().orElse(null);
		if (CRIMSON_VINEYARD.equals(biomeKey)) {
			return ModBlocks.VINEYARD_SOIL.defaultBlockState();
		}
		if (DISTILLERY_SPIRES.equals(biomeKey)) {
			return ModBlocks.COPPER_BASALT.defaultBlockState();
		}
		if (HANGOVER_BADLANDS.equals(biomeKey)) {
			return ModBlocks.CHALK_SALT.defaultBlockState();
		}
		return ModBlocks.AMBER_TURF.defaultBlockState();
	}

	private static BlockPos buildReturnPortalFrame(ServerLevel level, BlockPos ground) {
		BlockState frame = ModBlocks.CHARRED_BARREL_STAVES.defaultBlockState();
		BlockState portal = ModBlocks.FERMENTIA_PORTAL.defaultBlockState().setValue(AlcoholPortalBlock.AXIS, Direction.Axis.X);
		BlockState apron = surfaceBlockFor(level, ground);

		for (int dx = -2; dx <= 3; dx++) {
			for (int dz = -1; dz <= 3; dz++) {
				BlockPos floor = ground.offset(dx, 0, dz);
				if (!level.getBlockState(floor).isSolid()) {
					level.setBlock(floor, apron, 3);
				}
				for (int dy = 1; dy <= 5; dy++) {
					level.setBlock(floor.above(dy), Blocks.AIR.defaultBlockState(), 3);
				}
			}
		}

		for (int dy = 0; dy <= 4; dy++) {
			for (int dx = -1; dx <= 2; dx++) {
				BlockPos p = ground.offset(dx, dy, 0);
				boolean isEdge = dx == -1 || dx == 2 || dy == 0 || dy == 4;
				level.setBlock(p, isEdge ? frame : portal, 3);
			}
		}

		return ensureStandingSpot(level, ground.offset(1, 0, 2));
	}
}

package com.spiritsandstills.block;

import com.spiritsandstills.entity.CaskWardenEntity;
import com.spiritsandstills.registry.ModEntities;
import com.spiritsandstills.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class CaskAltarBlock extends Block {
	public CaskAltarBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected InteractionResult useItemOn(
			ItemStack stack,
			BlockState state,
			Level level,
			BlockPos pos,
			Player player,
			InteractionHand hand,
			BlockHitResult hit
	) {
		if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
			if (stack.is(ModItems.ETHER_YEAST_CRYSTAL) || stack.is(ModItems.VOIDSHINE)) {
				if (!serverPlayer.isCreative()) {
					stack.shrink(1);
				}
				ServerLevel serverLevel = (ServerLevel) level;
				CaskWardenEntity boss = ModEntities.CASK_WARDEN.create(serverLevel, EntitySpawnReason.TRIGGERED);
				if (boss != null) {
					boss.snapTo(pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 0.0f, 0.0f);
					serverLevel.addFreshEntity(boss);
				}
				serverLevel.playSound(null, pos, SoundEvents.END_PORTAL_SPAWN, SoundSource.HOSTILE, 1.0f, 0.6f);
				serverLevel.sendParticles(ParticleTypes.FLAME, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 30, 0.6, 0.8, 0.6, 0.05);
				serverPlayer.sendSystemMessage(Component.literal("The Cask Warden awakens!").withStyle(ChatFormatting.GOLD), false);
				return InteractionResult.SUCCESS;
			}
			serverPlayer.sendSystemMessage(Component.literal("Offer an Ether-Yeast Crystal or 190-Proof Voidshine to summon The Cask Warden.").withStyle(ChatFormatting.YELLOW), true);
		}
		return InteractionResult.SUCCESS;
	}
}

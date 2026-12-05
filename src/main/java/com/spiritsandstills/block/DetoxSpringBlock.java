package com.spiritsandstills.block;

import com.spiritsandstills.alcohol.IntoxicationManager;
import com.spiritsandstills.registry.ModEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class DetoxSpringBlock extends Block {
	public DetoxSpringBlock(Properties properties) {
		super(properties);
	}

	@Override
	public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
		if (!level.isClientSide() && entity instanceof ServerPlayer player && level.getGameTime() % 20L == 0L) {
			IntoxicationManager.reduceStrainAndBac(player, 3.0f, 1.5f);
			player.addEffect(new MobEffectInstance(ModEffects.DETOX, 20 * 10, 0, true, false, true));
			if (level instanceof ServerLevel serverLevel) {
				serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 1.15, pos.getZ() + 0.5, 4, 0.3, 0.15, 0.3, 0.02);
			}
		}
		super.stepOn(level, pos, state, entity);
	}
}

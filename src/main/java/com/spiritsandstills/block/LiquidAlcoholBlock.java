package com.spiritsandstills.block;

import com.spiritsandstills.alcohol.IntoxicationManager;
import com.spiritsandstills.registry.ModEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.redstone.Orientation;

public class LiquidAlcoholBlock extends LiquidBlock {
	public LiquidAlcoholBlock(FlowingFluid fluid, Properties properties) {
		super(fluid, properties);
	}

	@Override
	protected void entityInside(
			BlockState state,
			Level level,
			BlockPos pos,
			Entity entity,
			InsideBlockEffectApplier applier,
			boolean inside
	) {
		if (level.isClientSide()) {
			return;
		}
		if (entity instanceof LivingEntity living) {
			if (level.getGameTime() % 20L == 0L) {
				living.addEffect(new MobEffectInstance(ModEffects.ETHANOL_SOAKED, 20 * 6, 0, true, false, true));
			}
			if (living instanceof ServerPlayer player && level.getGameTime() % 10L == 0L) {
				IntoxicationManager.addAmbientBac(player, 1.0f);
			}
		}
	}

	@Override
	protected void neighborChanged(
			BlockState state,
			Level level,
			BlockPos pos,
			Block neighborBlock,
			Orientation orientation,
			boolean movedByPiston
	) {
		if (!level.isClientSide()) {
			for (Direction dir : Direction.values()) {
				BlockState adj = level.getBlockState(pos.relative(dir));
				if (adj.is(Blocks.FIRE) || adj.is(Blocks.SOUL_FIRE) || adj.is(Blocks.LAVA)) {
					if (level.getBlockState(pos.above()).isAir()) {
						level.setBlock(pos.above(), Blocks.FIRE.defaultBlockState(), 3);
					}
					break;
				}
			}
		}
		super.neighborChanged(state, level, pos, neighborBlock, orientation, movedByPiston);
	}
}

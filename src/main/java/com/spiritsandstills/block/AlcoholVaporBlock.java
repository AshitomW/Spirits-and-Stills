package com.spiritsandstills.block;

import com.spiritsandstills.alcohol.IntoxicationManager;
import com.spiritsandstills.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;

public class AlcoholVaporBlock extends Block {
	public AlcoholVaporBlock(Properties properties) {
		super(properties);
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
		if (!level.isClientSide() && entity instanceof ServerPlayer player && level.getGameTime() % 10L == 0L) {
			IntoxicationManager.addAmbientBac(player, 0.5f);
		}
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
		if (!level.isClientSide() && (stack.is(Items.FLINT_AND_STEEL) || stack.is(ModItems.ETHANOL_IGNITER))) {
			detonate(level, pos);
			return InteractionResult.SUCCESS;
		}
		return super.useItemOn(stack, state, level, pos, player, hand, hit);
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
			for (var dir : net.minecraft.core.Direction.values()) {
				BlockState adj = level.getBlockState(pos.relative(dir));
				if (adj.is(Blocks.FIRE) || adj.is(Blocks.SOUL_FIRE) || adj.is(Blocks.LAVA)) {
					detonate(level, pos);
					break;
				}
			}
		}
		super.neighborChanged(state, level, pos, neighborBlock, orientation, movedByPiston);
	}

	public static void detonate(Level level, BlockPos pos) {
		level.removeBlock(pos, false);
		level.explode(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 2.2f, true, Level.ExplosionInteraction.TNT);
	}
}

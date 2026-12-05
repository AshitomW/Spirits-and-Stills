package com.spiritsandstills.block;

import com.spiritsandstills.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class FermentationBarrelBlock extends Block implements EntityBlock {
	public FermentationBarrelBlock(Properties properties) {
		super(properties);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new FermentationBarrelBlockEntity(pos, state);
	}

	@Override
	@SuppressWarnings("unchecked")
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		if (level.isClientSide() || type != ModBlockEntities.FERMENTATION_BARREL) {
			return null;
		}
		return (lvl, pos, st, be) -> FermentationBarrelBlockEntity.serverTick(lvl, pos, st, (FermentationBarrelBlockEntity) be);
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
		if (level.isClientSide() || !(player instanceof ServerPlayer serverPlayer)) {
			return InteractionResult.SUCCESS;
		}
		if (level.getBlockEntity(pos) instanceof FermentationBarrelBlockEntity barrel) {
			if (barrel.isEmpty()) {
				if (barrel.tryStartFerment(stack, serverPlayer)) {
					return InteractionResult.SUCCESS;
				}
			}
			barrel.tryCollectOrStatus(stack, serverPlayer);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected InteractionResult useWithoutItem(
			BlockState state,
			Level level,
			BlockPos pos,
			Player player,
			BlockHitResult hit
	) {
		if (level.isClientSide() || !(player instanceof ServerPlayer serverPlayer)) {
			return InteractionResult.SUCCESS;
		}
		if (level.getBlockEntity(pos) instanceof FermentationBarrelBlockEntity barrel) {
			barrel.tryCollectOrStatus(ItemStack.EMPTY, serverPlayer);
		}
		return InteractionResult.SUCCESS;
	}
}

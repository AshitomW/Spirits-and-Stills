package com.spiritsandstills.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class CrushingTubBlock extends Block implements EntityBlock {
	private static final VoxelShape SHAPE = Block.box(1.0, 0.0, 1.0, 15.0, 10.0, 15.0);

	public CrushingTubBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new CrushingTubBlockEntity(pos, state);
	}

	@Override
	public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, double fallDistance) {
		super.fallOn(level, state, pos, entity, fallDistance);
		if (!level.isClientSide() && entity instanceof ServerPlayer player && fallDistance >= 0.35) {
			if (level.getBlockEntity(pos) instanceof CrushingTubBlockEntity tub) {
				tub.onStomp(player);
			}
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
		if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
			if (level.getBlockEntity(pos) instanceof CrushingTubBlockEntity tub) {
				tub.handleInteract(stack, serverPlayer);
			}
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
		if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
			if (level.getBlockEntity(pos) instanceof CrushingTubBlockEntity tub) {
				tub.handleInteract(ItemStack.EMPTY, serverPlayer);
			}
		}
		return InteractionResult.SUCCESS;
	}
}

package com.spiritsandstills.item;

import com.spiritsandstills.alcohol.PlayerAlcoholData;
import com.spiritsandstills.block.AlcoholPortalBlock;
import com.spiritsandstills.block.AlcoholVaporBlock;
import com.spiritsandstills.registry.ModAttachments;
import com.spiritsandstills.registry.ModBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.function.Consumer;

public class EthanolIgniterItem extends Item {
	public EthanolIgniterItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
			PlayerAlcoholData data = ModAttachments.get(serverPlayer);
			if (data.bac() < 30.0f) {
				serverPlayer.sendSystemMessage(
						Component.literal("Need at least 30% BAC to breathe fire!").withStyle(ChatFormatting.YELLOW),
						true
				);
				return InteractionResult.PASS;
			}
			ServerLevel serverLevel = (ServerLevel) level;
			Vec3 eye = serverPlayer.getEyePosition();
			Vec3 look = serverPlayer.getLookAngle();
			for (int i = 1; i <= 5; i++) {
				Vec3 p = eye.add(look.scale(i * 0.9));
				serverLevel.sendParticles(ParticleTypes.FLAME, p.x, p.y, p.z, 6, 0.25, 0.25, 0.25, 0.03);
			}
			AABB coneBox = new AABB(eye, eye.add(look.scale(5.5))).inflate(1.2);
			List<LivingEntity> targets = serverLevel.getEntitiesOfClass(
					LivingEntity.class,
					coneBox,
					e -> e != serverPlayer && e.isAlive() && e.getEyePosition().subtract(eye).normalize().dot(look) > 0.65
			);
			for (LivingEntity target : targets) {
				target.igniteForSeconds(4.0f);
				target.hurtServer(serverLevel, serverLevel.damageSources().onFire(), 4.5f);
			}
			serverLevel.playSound(null, serverPlayer.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.9f, 1.0f);
			ModAttachments.set(serverPlayer, data.withBac(data.bac() - 10.0f));
			if (!serverPlayer.isCreative()) {
				serverPlayer.getItemInHand(hand).hurtAndBreak(2, serverPlayer, hand);
			}
			serverPlayer.getCooldowns().addCooldown(serverPlayer.getItemInHand(hand), 30);
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.PASS;
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		Level level = context.getLevel();
		BlockPos clicked = context.getClickedPos();
		if (level.getBlockState(clicked).is(ModBlocks.ALCOHOL_VAPOR)) {
			if (!level.isClientSide()) {
				AlcoholVaporBlock.detonate(level, clicked);
			}
			return InteractionResult.SUCCESS;
		}

		BlockPos interiorPos = clicked.relative(context.getClickedFace());
		if (level.getBlockState(interiorPos).is(ModBlocks.ALCOHOL_VAPOR)) {
			if (!level.isClientSide()) {
				AlcoholVaporBlock.detonate(level, interiorPos);
			}
			return InteractionResult.SUCCESS;
		}

		if (!level.isClientSide()) {
			if (tryLightPortal(level, interiorPos, Direction.Axis.X)
					|| tryLightPortal(level, interiorPos, Direction.Axis.Z)) {
				level.playSound(null, interiorPos, SoundEvents.END_PORTAL_SPAWN, SoundSource.BLOCKS, 0.7f, 1.3f);
				if (context.getPlayer() != null && !context.getPlayer().isCreative()) {
					context.getItemInHand().hurtAndBreak(1, context.getPlayer(), context.getHand());
				}
				return InteractionResult.SUCCESS;
			}
		}
		return InteractionResult.PASS;
	}

	private static boolean tryLightPortal(Level level, BlockPos start, Direction.Axis axis) {
		Direction right = axis == Direction.Axis.X ? Direction.EAST : Direction.SOUTH;
		Direction left = right.getOpposite();

		BlockPos base = start;
		int downSteps = 0;
		while (downSteps < 8 && isEmptyInterior(level, base.below())) {
			base = base.below();
			downSteps++;
		}
		if (!level.getBlockState(base.below()).is(ModBlocks.CHARRED_BARREL_STAVES)) {
			return false;
		}

		int leftSteps = 0;
		while (leftSteps < 8 && isEmptyInterior(level, base.relative(left))) {
			base = base.relative(left);
			leftSteps++;
		}
		if (!level.getBlockState(base.relative(left)).is(ModBlocks.CHARRED_BARREL_STAVES)) {
			return false;
		}

		int width = 0;
		BlockPos cursor = base;
		while (width < 9 && isEmptyInterior(level, cursor)) {
			width++;
			cursor = cursor.relative(right);
		}
		if (width < 2 || width > 8 || !level.getBlockState(cursor).is(ModBlocks.CHARRED_BARREL_STAVES)) {
			return false;
		}

		int height = 0;
		while (height < 9 && isEmptyInterior(level, base.above(height))) {
			height++;
		}
		if (height < 3 || height > 8) {
			return false;
		}

		for (int dy = -1; dy <= height; dy++) {
			for (int dx = -1; dx <= width; dx++) {
				boolean isCorner = (dx == -1 || dx == width) && (dy == -1 || dy == height);
				if (isCorner) continue;

				BlockPos p = base.above(dy).relative(right, dx);
				boolean isFrame = dx == -1 || dx == width || dy == -1 || dy == height;
				if (isFrame) {
					if (!level.getBlockState(p).is(ModBlocks.CHARRED_BARREL_STAVES)) {
						return false;
					}
				} else if (!isEmptyInterior(level, p)) {
					return false;
				}
			}
		}

		BlockState portalState = ModBlocks.FERMENTIA_PORTAL.defaultBlockState().setValue(AlcoholPortalBlock.AXIS, axis);
		for (int dy = 0; dy < height; dy++) {
			for (int dx = 0; dx < width; dx++) {
				level.setBlock(base.above(dy).relative(right, dx), portalState, 3);
			}
		}
		return true;
	}

	private static boolean isEmptyInterior(Level level, BlockPos pos) {
		BlockState state = level.getBlockState(pos);
		return state.isAir() || state.is(ModBlocks.FERMENTIA_PORTAL);
	}

	@Override
	@SuppressWarnings("deprecation")
	public void appendHoverText(
			ItemStack stack,
			TooltipContext context,
			TooltipDisplay display,
			Consumer<Component> tooltipAdder,
			TooltipFlag flag
	) {
		tooltipAdder.accept(Component.literal("Lights Fermentia portals & breathes fire at 30%+ BAC")
				.withStyle(ChatFormatting.GOLD));
	}
}

package com.spiritsandstills.block;

import com.spiritsandstills.registry.ModBlockEntities;
import com.spiritsandstills.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class CrushingTubBlockEntity extends BlockEntity {
	private static final int MAX_INPUTS = 4;
	private static final int STOMPS_REQUIRED = 3;

	private String cropType = "";
	private int inputCount = 0;
	private int stompCount = 0;
	private int readyMashCount = 0;

	public CrushingTubBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.CRUSHING_TUB, pos, state);
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		cropType = input.getStringOr("crop_type", "");
		inputCount = input.getIntOr("input_count", 0);
		stompCount = input.getIntOr("stomp_count", 0);
		readyMashCount = input.getIntOr("ready_mash_count", 0);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.putString("crop_type", cropType);
		output.putInt("input_count", inputCount);
		output.putInt("stomp_count", stompCount);
		output.putInt("ready_mash_count", readyMashCount);
	}

	public boolean handleInteract(ItemStack held, ServerPlayer player) {
		if (readyMashCount > 0) {
			Item mash = resolveMashItem(cropType);
			if (mash != null) {
				ItemStack out = new ItemStack(mash, readyMashCount);
				if (!player.getInventory().add(out)) {
					player.level().addFreshEntity(new ItemEntity(player.level(), player.getX(), player.getY() + 0.5, player.getZ(), out));
				}
				player.sendSystemMessage(Component.literal("Collected " + readyMashCount + "x " + cropType + " mash!").withStyle(ChatFormatting.GREEN), true);
			}
			cropType = "";
			inputCount = 0;
			stompCount = 0;
			readyMashCount = 0;
			setChanged();
			return true;
		}

		String mapped = mapCrop(held.getItem());
		if (mapped != null) {
			if (!cropType.isEmpty() && !cropType.equals(mapped)) {
				player.sendSystemMessage(Component.literal("Tub already holds " + cropType + ".").withStyle(ChatFormatting.RED), true);
				return false;
			}
			if (inputCount >= MAX_INPUTS) {
				player.sendSystemMessage(Component.literal("Tub is full! Jump inside " + (STOMPS_REQUIRED - stompCount) + "x to crush.").withStyle(ChatFormatting.YELLOW), true);
				return false;
			}
			cropType = mapped;
			inputCount++;
			stompCount = 0;
			if (!player.isCreative()) {
				held.shrink(1);
			}
			setChanged();
			player.sendSystemMessage(Component.literal("Added " + mapped + " (" + inputCount + "/" + MAX_INPUTS + "). Jump in tub to stomp!").withStyle(ChatFormatting.GOLD), true);
			return true;
		}

		if (inputCount > 0) {
			player.sendSystemMessage(Component.literal("Jump inside the tub (" + stompCount + "/" + STOMPS_REQUIRED + " stomps) to crush " + cropType + "!").withStyle(ChatFormatting.YELLOW), true);
		} else {
			player.sendSystemMessage(Component.literal("Crushing Tub: add Barley, Wine Grapes, or Apples, then jump on it!").withStyle(ChatFormatting.GRAY), true);
		}
		return false;
	}

	public void onStomp(ServerPlayer player) {
		if (inputCount <= 0 || readyMashCount > 0) {
			return;
		}
		stompCount++;
		player.level().playSound(null, worldPosition, SoundEvents.SLIME_SQUISH, SoundSource.BLOCKS, 0.8f, 0.9f + stompCount * 0.1f);
		if (player.level() instanceof ServerLevel serverLevel) {
			serverLevel.sendParticles(ParticleTypes.SPLASH, worldPosition.getX() + 0.5, worldPosition.getY() + 0.9, worldPosition.getZ() + 0.5, 10, 0.25, 0.1, 0.25, 0.05);
		}
		if (stompCount >= STOMPS_REQUIRED) {
			readyMashCount = inputCount;
			inputCount = 0;
			player.sendSystemMessage(Component.literal("Crushed into " + readyMashCount + "x " + cropType + " mash! Right-click to collect.").withStyle(ChatFormatting.GREEN), true);
		} else {
			player.sendSystemMessage(Component.literal("Stomp " + stompCount + "/" + STOMPS_REQUIRED + "...").withStyle(ChatFormatting.GOLD), true);
		}
		setChanged();
	}

	private static String mapCrop(Item item) {
		if (item == ModItems.BARLEY || item == Items.WHEAT) return "barley";
		if (item == ModItems.WINE_GRAPES || item == Items.SWEET_BERRIES) return "grape";
		if (item == Items.APPLE) return "apple";
		return null;
	}

	private static Item resolveMashItem(String type) {
		return switch (type) {
			case "barley" -> ModItems.BARLEY_MASH;
			case "grape" -> ModItems.GRAPE_MUST;
			case "apple" -> ModItems.APPLE_MUST;
			default -> null;
		};
	}
}

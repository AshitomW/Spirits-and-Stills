package com.spiritsandstills.block;

import com.spiritsandstills.alcohol.AlcoholProfile;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class CopperStillBlockEntity extends BlockEntity {
	public static final int DISTILL_DURATION_TICKS = 20 * 15;

	private int fuelTicks = 0;
	private int distillTicks = 0;
	private String outputId = "";
	private boolean complete = false;

	public CopperStillBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.COPPER_STILL, pos, state);
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		fuelTicks = input.getIntOr("fuel_ticks", 0);
		distillTicks = input.getIntOr("distill_ticks", 0);
		outputId = input.getStringOr("output_id", "");
		complete = input.getBooleanOr("complete", false);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.putInt("fuel_ticks", fuelTicks);
		output.putInt("distill_ticks", distillTicks);
		output.putString("output_id", outputId);
		output.putBoolean("complete", complete);
	}

	public static void serverTick(Level level, BlockPos pos, BlockState state, CopperStillBlockEntity still) {
		boolean shouldBeLit = !still.outputId.isEmpty() && !still.complete && still.fuelTicks > 0;
		if (state.hasProperty(CopperStillBlock.LIT) && state.getValue(CopperStillBlock.LIT) != shouldBeLit) {
			level.setBlock(pos, state.setValue(CopperStillBlock.LIT, shouldBeLit), 3);
		}
		if (!shouldBeLit) {
			return;
		}
		still.fuelTicks--;
		still.distillTicks++;
		if (level.getGameTime() % 15L == 0L && level instanceof ServerLevel serverLevel) {
			serverLevel.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 1, 0.1, 0.08, 0.1, 0.01);
		}
		if (still.distillTicks >= DISTILL_DURATION_TICKS) {
			still.complete = true;
			still.setChanged();
			level.playSound(null, pos, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 0.6f, 1.25f);
		}
	}

	public boolean handleInteract(ItemStack held, ServerPlayer player) {
		int addedFuel = getFuelValue(held.getItem());
		if (addedFuel > 0) {
			fuelTicks += addedFuel;
			if (!player.isCreative()) {
				held.shrink(1);
			}
			setChanged();
			player.sendSystemMessage(
					Component.literal("Added fuel to Copper Still (" + (fuelTicks / 20) + "s heat remaining).")
							.withStyle(ChatFormatting.GOLD),
					true
			);
			return true;
		}

		if (complete && !outputId.isEmpty()) {
			Item item = resolveOutputItem(outputId);
			if (item != null) {
				ItemStack result = new ItemStack(item);
				if (!player.getInventory().add(result)) {
					player.level().addFreshEntity(new ItemEntity(player.level(), player.getX(), player.getY() + 0.5, player.getZ(), result));
				}
				player.level().playSound(null, worldPosition, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.8f, 1.1f);
				player.sendSystemMessage(
						Component.literal("Distilled " + outputId.replace('_', ' ') + "!").withStyle(ChatFormatting.AQUA),
						true
				);
			}
			outputId = "";
			distillTicks = 0;
			complete = false;
			setChanged();
			return true;
		}

		if (outputId.isEmpty()) {
			String mapped = mapInputToOutput(held.getItem());
			if (mapped != null) {
				outputId = mapped;
				distillTicks = 0;
				complete = false;
				if (!player.isCreative()) {
					held.shrink(1);
				}
				setChanged();
				String fuelNote = fuelTicks > 0 ? "Distilling started!" : "Loaded! Add Coal/Charcoal/Ethanol as fuel.";
				player.sendSystemMessage(Component.literal(fuelNote).withStyle(ChatFormatting.YELLOW), true);
				return true;
			}
			player.sendSystemMessage(
					Component.literal("Copper Still: feed Coal/Charcoal fuel and a Tier 1 brew, Cactus, Nectar of the Vat, Sugar/Barley, or Ether-Yeast Crystal.")
							.withStyle(ChatFormatting.GRAY),
					true
			);
			return false;
		}

		int pct = Math.min(99, (distillTicks * 100) / DISTILL_DURATION_TICKS);
		String status = fuelTicks <= 0
				? "Still paused (out of fuel) at " + pct + "%"
				: "Distilling " + outputId.replace('_', ' ') + "... " + pct + "%";
		player.sendSystemMessage(Component.literal(status).withStyle(ChatFormatting.YELLOW), true);
		return true;
	}

	private static int getFuelValue(Item item) {
		if (item == Items.COAL || item == Items.CHARCOAL) return 20 * 30;
		if (item == ModItems.PURE_ETHANOL) return 20 * 60;
		return 0;
	}

	private static String mapInputToOutput(Item item) {
		if (item == ModItems.STOUT_ALE) return AlcoholProfile.BOURBON_WHISKEY.id();
		if (item == ModItems.HARD_CIDER) return AlcoholProfile.FROSTBITE_VODKA.id();
		if (item == ModItems.SPICED_MEAD) return AlcoholProfile.SPICED_RUM.id();
		if (item == ModItems.RED_WINE) return AlcoholProfile.ABSINTHE.id();
		if (item == ModItems.DWARVEN_PORTER) return AlcoholProfile.FIREBRAND_BRANDY.id();
		if (item == ModItems.GOLDEN_SAKE) return AlcoholProfile.PHANTOM_GIN.id();
		if (item == Items.CACTUS) return AlcoholProfile.SUNFIRE_TEQUILA.id();
		if (item == ModItems.BARLEY || item == Items.SUGAR) return "pure_ethanol";
		if (item == ModItems.NECTAR_OF_THE_VAT) return AlcoholProfile.ASTRAL_AMBROSIA.id();
		if (item == ModItems.ETHER_YEAST_CRYSTAL) return AlcoholProfile.VOIDSHINE.id();
		return null;
	}

	private static Item resolveOutputItem(String id) {
		if ("pure_ethanol".equals(id)) {
			return ModItems.PURE_ETHANOL;
		}
		return ModItems.alcoholItemById(id);
	}
}

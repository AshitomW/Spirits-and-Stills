package com.spiritsandstills.block;

import com.spiritsandstills.alcohol.AlcoholProfile;
import com.spiritsandstills.alcohol.DrinkQuality;
import com.spiritsandstills.item.AlcoholDrinkItem;
import com.spiritsandstills.registry.ModBlockEntities;
import com.spiritsandstills.registry.ModDataComponents;
import com.spiritsandstills.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class FermentationBarrelBlockEntity extends BlockEntity {
	public static final int TICKS_TO_FRESH = 20 * 20;
	public static final int TICKS_TO_AGED = 20 * 60;
	public static final int TICKS_TO_VINTAGE = 20 * 120;
	public static final int TICKS_TO_RESERVE = 20 * 180;

	private String targetDrinkId = "";
	private int progressTicks = 0;
	private boolean fromExistingBottle = false;

	public FermentationBarrelBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.FERMENTATION_BARREL, pos, state);
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		targetDrinkId = input.getStringOr("target_drink", "");
		progressTicks = input.getIntOr("progress_ticks", 0);
		fromExistingBottle = input.getBooleanOr("from_bottle", false);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.putString("target_drink", targetDrinkId);
		output.putInt("progress_ticks", progressTicks);
		output.putBoolean("from_bottle", fromExistingBottle);
	}

	public static void serverTick(Level level, BlockPos pos, BlockState state, FermentationBarrelBlockEntity barrel) {
		if (barrel.targetDrinkId.isEmpty()) {
			return;
		}
		boolean inCellar = !level.canSeeSky(pos.above());
		int maxTicks = inCellar ? TICKS_TO_RESERVE : TICKS_TO_VINTAGE;
		if (barrel.progressTicks >= maxTicks) {
			if (level.getGameTime() % 40L == 0L && level instanceof ServerLevel serverLevel) {
				serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5, 2, 0.25, 0.08, 0.25, 0.01);
			}
			return;
		}

		int prev = barrel.progressTicks;
		barrel.progressTicks = Math.min(maxTicks, barrel.progressTicks + (inCellar ? 2 : 1));

		if (crossed(prev, barrel.progressTicks, TICKS_TO_FRESH)
				|| crossed(prev, barrel.progressTicks, TICKS_TO_AGED)
				|| crossed(prev, barrel.progressTicks, TICKS_TO_VINTAGE)
				|| crossed(prev, barrel.progressTicks, TICKS_TO_RESERVE)) {
			barrel.setChanged();
			level.playSound(null, pos, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 0.5f, 1.15f);
		} else if (level.getGameTime() % 20L == 0L && level instanceof ServerLevel serverLevel) {
			var particle = barrel.progressTicks >= TICKS_TO_VINTAGE ? ParticleTypes.HAPPY_VILLAGER : ParticleTypes.BUBBLE_POP;
			serverLevel.sendParticles(particle, pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5, 2, 0.2, 0.05, 0.2, 0.01);
		}
	}

	private static boolean crossed(int prev, int now, int threshold) {
		return prev < threshold && now >= threshold;
	}

	public boolean isEmpty() {
		return targetDrinkId.isEmpty();
	}

	public DrinkQuality getReadyQuality() {
		if (progressTicks < TICKS_TO_FRESH) return null;
		if (progressTicks >= TICKS_TO_RESERVE) return DrinkQuality.RESERVE;
		if (progressTicks >= TICKS_TO_VINTAGE) return DrinkQuality.VINTAGE;
		if (progressTicks >= TICKS_TO_AGED) return DrinkQuality.AGED;
		return DrinkQuality.FRESH;
	}

	public boolean tryStartFerment(ItemStack stack, ServerPlayer player) {
		if (!isEmpty()) {
			return false;
		}
		if (stack.getItem() instanceof AlcoholDrinkItem drinkItem) {
			DrinkQuality currentQuality = AlcoholDrinkItem.getQuality(stack);
			if (currentQuality == DrinkQuality.RESERVE) {
				player.sendSystemMessage(Component.literal("This bottle is already Cellar Reserve quality.").withStyle(ChatFormatting.LIGHT_PURPLE), true);
				return false;
			}
			targetDrinkId = drinkItem.getProfile().id();
			progressTicks = switch (currentQuality) {
				case FRESH -> TICKS_TO_FRESH;
				case AGED -> TICKS_TO_AGED;
				case VINTAGE, RESERVE -> TICKS_TO_VINTAGE;
			};
			fromExistingBottle = true;
			if (!player.isCreative()) {
				stack.shrink(1);
			}
			setChanged();
			player.sendSystemMessage(Component.literal("Placed bottle into barrel to age...").withStyle(ChatFormatting.GOLD), true);
			return true;
		}

		String drinkId = mapIngredientToDrink(stack.getItem());
		if (drinkId == null) {
			return false;
		}
		boolean isMash = stack.getItem() == ModItems.BARLEY_MASH
				|| stack.getItem() == ModItems.GRAPE_MUST
				|| stack.getItem() == ModItems.APPLE_MUST;

		targetDrinkId = drinkId;
		progressTicks = isMash ? (TICKS_TO_FRESH / 2) : 0;
		fromExistingBottle = false;
		if (!player.isCreative()) {
			stack.shrink(1);
		}
		setChanged();
		player.level().playSound(null, worldPosition, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 0.7f, 0.9f);
		String bonus = !player.level().canSeeSky(worldPosition.above()) ? " (Cellar 2x aging active!)" : "";
		player.sendSystemMessage(Component.literal("Fermentation started!" + bonus).withStyle(ChatFormatting.GREEN), true);
		return true;
	}

	public boolean tryCollectOrStatus(ItemStack held, ServerPlayer player) {
		if (isEmpty()) {
			player.sendSystemMessage(
					Component.literal("Empty Barrel: insert Mashes, Barley, Hops, Grapes, Apples, Beetroot, Sugar Cane, Planar Yeast, or a bottle to age.")
							.withStyle(ChatFormatting.GRAY),
					true
			);
			return false;
		}

		DrinkQuality ready = getReadyQuality();
		if (ready == null) {
			int pct = Math.min(99, (progressTicks * 100) / TICKS_TO_FRESH);
			player.sendSystemMessage(
					Component.literal("Fermenting " + formatDrinkName(targetDrinkId) + "... " + pct + "%")
							.withStyle(ChatFormatting.YELLOW),
					true
			);
			return false;
		}

		boolean inCellar = !player.level().canSeeSky(worldPosition.above());
		DrinkQuality maxCap = inCellar ? DrinkQuality.RESERVE : DrinkQuality.VINTAGE;
		if (ready != maxCap && !player.isShiftKeyDown() && !held.is(Items.GLASS_BOTTLE) && !fromExistingBottle) {
			int nextTarget = switch (ready) {
				case FRESH -> TICKS_TO_AGED;
				case AGED -> TICKS_TO_VINTAGE;
				case VINTAGE, RESERVE -> TICKS_TO_RESERVE;
			};
			int speed = inCellar ? 40 : 20;
			int secLeft = Math.max(1, (nextTarget - progressTicks) / speed);
			player.sendSystemMessage(
					Component.literal(formatDrinkName(targetDrinkId) + " is " + ready.displayName()
							+ " (Glass Bottle or Sneak+Click to collect, or wait " + secLeft + "s for " + ready.nextTier().displayName() + ").")
							.withStyle(ready.color()),
					true
			);
			return false;
		}

		boolean needsBottle = !fromExistingBottle;
		if (needsBottle && !held.is(Items.GLASS_BOTTLE) && !player.isCreative()) {
			player.sendSystemMessage(
					Component.literal("Ready (" + ready.displayName() + ")! Right-click with a Glass Bottle to bottle it.")
							.withStyle(ready.color()),
					true
			);
			return false;
		}

		Item outputItem = ModItems.alcoholItemById(targetDrinkId);
		if (outputItem == null) {
			reset();
			return false;
		}

		if (needsBottle && held.is(Items.GLASS_BOTTLE) && !player.isCreative()) {
			held.shrink(1);
		}

		ItemStack result = new ItemStack(outputItem);
		result.set(ModDataComponents.DRINK_QUALITY, ready);
		if (!player.getInventory().add(result)) {
			player.level().addFreshEntity(new net.minecraft.world.entity.item.ItemEntity(player.level(), player.getX(), player.getY() + 0.5, player.getZ(), result));
		}
		player.level().playSound(null, worldPosition, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.8f, 1.0f);
		player.sendSystemMessage(
				Component.literal("Collected " + ready.displayName() + " " + formatDrinkName(targetDrinkId) + "!")
						.withStyle(ready.color()),
				true
		);
		reset();
		return true;
	}

	private void reset() {
		targetDrinkId = "";
		progressTicks = 0;
		fromExistingBottle = false;
		setChanged();
	}

	private static String mapIngredientToDrink(Item item) {
		if (item == ModItems.BARLEY_MASH || item == ModItems.BARLEY || item == Items.WHEAT) return AlcoholProfile.STOUT_ALE.id();
		if (item == ModItems.HOPS || item == Items.HONEY_BOTTLE) return AlcoholProfile.SPICED_MEAD.id();
		if (item == ModItems.GRAPE_MUST || item == ModItems.WINE_GRAPES || item == Items.SWEET_BERRIES) return AlcoholProfile.RED_WINE.id();
		if (item == ModItems.APPLE_MUST || item == Items.APPLE) return AlcoholProfile.HARD_CIDER.id();
		if (item == Items.BEETROOT || item == Items.BROWN_MUSHROOM) return AlcoholProfile.DWARVEN_PORTER.id();
		if (item == Items.SUGAR_CANE || item == Items.BAMBOO) return AlcoholProfile.GOLDEN_SAKE.id();
		if (item == ModItems.PLANAR_YEAST) return AlcoholProfile.NECTAR_OF_THE_VAT.id();
		return null;
	}

	private static String formatDrinkName(String id) {
		return id.replace('_', ' ');
	}
}

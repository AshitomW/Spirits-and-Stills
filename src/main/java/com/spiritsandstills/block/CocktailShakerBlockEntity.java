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
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class CocktailShakerBlockEntity extends BlockEntity {
	private String drink1 = "";
	private String drink2 = "";
	private String garnish = "";

	public CocktailShakerBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.COCKTAIL_SHAKER, pos, state);
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		drink1 = input.getStringOr("drink1", "");
		drink2 = input.getStringOr("drink2", "");
		garnish = input.getStringOr("garnish", "");
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.putString("drink1", drink1);
		output.putString("drink2", drink2);
		output.putString("garnish", garnish);
	}

	public boolean handleInteract(ItemStack held, ServerPlayer player) {
		if (held.getItem() instanceof AlcoholDrinkItem drinkItem) {
			String id = drinkItem.getProfile().id();
			if (drink1.isEmpty()) {
				drink1 = id;
				consume(held, player);
				setChanged();
				player.sendSystemMessage(Component.literal("Added " + id.replace('_', ' ') + " (1/2). Add a second drink!").withStyle(ChatFormatting.GOLD), true);
				return true;
			}
			if (drink2.isEmpty()) {
				drink2 = id;
				consume(held, player);
				setChanged();
				player.sendSystemMessage(Component.literal("Added " + id.replace('_', ' ') + " (2/2). Add a garnish (Blaze/Honey/Berries/Prismarine/Feather) or click empty-handed to shake!").withStyle(ChatFormatting.GREEN), true);
				return true;
			}
		}

		if (garnish.isEmpty() && !drink1.isEmpty() && !drink2.isEmpty() && isGarnish(held.getItem())) {
			if (held.is(Items.BLAZE_POWDER)) garnish = "blaze";
			else if (held.is(Items.PRISMARINE_SHARD)) garnish = "ocean";
			else if (held.is(Items.FEATHER)) garnish = "sky";
			else garnish = "sweet";
			consume(held, player);
			setChanged();
			player.sendSystemMessage(Component.literal("Added garnish! Click empty-handed to shake cocktail.").withStyle(ChatFormatting.AQUA), true);
			return true;
		}

		if (!drink1.isEmpty() && !drink2.isEmpty()) {
			String cocktailId = resolveCocktail(drink1, drink2, garnish);
			Item outItem = ModItems.alcoholItemById(cocktailId);
			if (outItem != null) {
				ItemStack result = new ItemStack(outItem);
				result.set(ModDataComponents.DRINK_QUALITY, DrinkQuality.AGED);
				if (!player.getInventory().add(result)) {
					player.level().addFreshEntity(new ItemEntity(player.level(), player.getX(), player.getY() + 0.5, player.getZ(), result));
				}
				player.level().playSound(null, worldPosition, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 0.8f, 1.3f);
				if (player.level() instanceof ServerLevel serverLevel) {
					serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, worldPosition.getX() + 0.5, worldPosition.getY() + 0.9, worldPosition.getZ() + 0.5, 8, 0.2, 0.2, 0.2, 0.02);
				}
				boolean bad = AlcoholProfile.GUT_ROT.id().equals(cocktailId);
				player.sendSystemMessage(
						Component.literal(bad ? "Ew... mixed a foul Gut-Rot!" : "Shook a fresh " + cocktailId.replace('_', ' ') + "!")
								.withStyle(bad ? ChatFormatting.DARK_RED : ChatFormatting.AQUA),
						true
				);
			}
			drink1 = "";
			drink2 = "";
			garnish = "";
			setChanged();
			return true;
		}

		player.sendSystemMessage(Component.literal("Cocktail Shaker: insert 2 drinks (+ optional Blaze/Honey/Berries/Prismarine/Feather) then shake!").withStyle(ChatFormatting.GRAY), true);
		return false;
	}

	private static boolean isGarnish(Item item) {
		return item == Items.BLAZE_POWDER
				|| item == Items.HONEY_BOTTLE
				|| item == Items.GLOW_BERRIES
				|| item == Items.SWEET_BERRIES
				|| item == Items.PRISMARINE_SHARD
				|| item == Items.FEATHER;
	}

	private static void consume(ItemStack held, ServerPlayer player) {
		if (!player.isCreative()) {
			held.shrink(1);
		}
		player.level().playSound(null, player.blockPosition(), SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 0.6f, 1.2f);
	}

	private static String resolveCocktail(String d1, String d2, String garnish) {
		boolean sameDrink = d1.equals(d2);
		if (sameDrink) {
			return AlcoholProfile.GUT_ROT.id();
		}
		if ("blaze".equals(garnish) || hasPair(d1, d2, AlcoholProfile.BOURBON_WHISKEY.id(), AlcoholProfile.SPICED_RUM.id())) {
			return AlcoholProfile.MOLTEN_MULE.id();
		}
		if ("ocean".equals(garnish)
				|| hasPair(d1, d2, AlcoholProfile.SPICED_RUM.id(), AlcoholProfile.FROSTBITE_VODKA.id())
				|| hasPair(d1, d2, AlcoholProfile.SPICED_RUM.id(), AlcoholProfile.PHANTOM_GIN.id())) {
			return AlcoholProfile.KRAKENS_DEPTH.id();
		}
		if ("sky".equals(garnish)
				|| hasPair(d1, d2, AlcoholProfile.GOLDEN_SAKE.id(), AlcoholProfile.SPICED_MEAD.id())
				|| hasPair(d1, d2, AlcoholProfile.PHANTOM_GIN.id(), AlcoholProfile.HARD_CIDER.id())) {
			return AlcoholProfile.VALKYRIES_KISS.id();
		}
		if ("sweet".equals(garnish) || hasPair(d1, d2, AlcoholProfile.SPICED_MEAD.id(), AlcoholProfile.HARD_CIDER.id())) {
			return AlcoholProfile.AMBER_SUNRISE.id();
		}
		if (hasPair(d1, d2, AlcoholProfile.RED_WINE.id(), AlcoholProfile.ABSINTHE.id())
				|| hasPair(d1, d2, AlcoholProfile.RED_WINE.id(), AlcoholProfile.FROSTBITE_VODKA.id())) {
			return AlcoholProfile.VELVET_FANG.id();
		}
		if (hasPair(d1, d2, AlcoholProfile.STOUT_ALE.id(), AlcoholProfile.HARD_CIDER.id())) {
			return AlcoholProfile.AMBER_SUNRISE.id();
		}
		return AlcoholProfile.GUT_ROT.id();
	}

	private static boolean hasPair(String a, String b, String x, String y) {
		return (a.equals(x) && b.equals(y)) || (a.equals(y) && b.equals(x));
	}
}

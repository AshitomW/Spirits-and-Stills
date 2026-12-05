package com.spiritsandstills.block;

import com.spiritsandstills.alcohol.DrinkQuality;
import com.spiritsandstills.item.AlcoholDrinkItem;
import com.spiritsandstills.registry.ModBlockEntities;
import com.spiritsandstills.registry.ModDataComponents;
import com.spiritsandstills.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.ArrayList;
import java.util.List;

public class BottleRackBlockEntity extends BlockEntity {
	public static final int MAX_SLOTS = 4;

	private final List<String> drinkIds = new ArrayList<>();
	private final List<String> qualities = new ArrayList<>();

	public BottleRackBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.BOTTLE_RACK, pos, state);
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		drinkIds.clear();
		qualities.clear();
		int count = Math.min(MAX_SLOTS, input.getIntOr("count", 0));
		for (int i = 0; i < count; i++) {
			String id = input.getStringOr("id_" + i, "");
			String q = input.getStringOr("q_" + i, "fresh");
			if (!id.isEmpty()) {
				drinkIds.add(id);
				qualities.add(q);
			}
		}
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.putInt("count", drinkIds.size());
		for (int i = 0; i < drinkIds.size(); i++) {
			output.putString("id_" + i, drinkIds.get(i));
			output.putString("q_" + i, qualities.get(i));
		}
	}

	public boolean handleInteract(ItemStack held, ServerPlayer player, Level level, BlockPos pos, BlockState state) {
		if (held.getItem() instanceof AlcoholDrinkItem drinkItem) {
			if (drinkIds.size() >= MAX_SLOTS) {
				player.sendSystemMessage(Component.literal("Bottle Rack is full (4/4).").withStyle(ChatFormatting.YELLOW), true);
				return false;
			}
			DrinkQuality q = AlcoholDrinkItem.getQuality(held);
			drinkIds.add(drinkItem.getProfile().id());
			qualities.add(q.getSerializedName());
			if (!player.isCreative()) {
				held.shrink(1);
			}
			syncState(level, pos, state);
			level.playSound(null, pos, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 0.7f, 1.2f);
			player.sendSystemMessage(Component.literal("Stored bottle (" + drinkIds.size() + "/4).").withStyle(ChatFormatting.GOLD), true);
			return true;
		}

		if (drinkIds.isEmpty()) {
			player.sendSystemMessage(Component.literal("Bottle Rack is empty. Right-click with any alcohol bottle to store.").withStyle(ChatFormatting.GRAY), true);
			return false;
		}

		int idx = drinkIds.size() - 1;
		String id = drinkIds.remove(idx);
		String qName = qualities.remove(idx);
		Item item = ModItems.alcoholItemById(id);
		if (item != null) {
			ItemStack out = new ItemStack(item);
			out.set(ModDataComponents.DRINK_QUALITY, parseQuality(qName));
			if (!player.getInventory().add(out)) {
				level.addFreshEntity(new ItemEntity(level, player.getX(), player.getY() + 0.5, player.getZ(), out));
			}
			level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.6f, 1.2f);
		}
		syncState(level, pos, state);
		return true;
	}

	private void syncState(Level level, BlockPos pos, BlockState state) {
		setChanged();
		if (state.hasProperty(BottleRackBlock.BOTTLES)) {
			level.setBlock(pos, state.setValue(BottleRackBlock.BOTTLES, Math.min(MAX_SLOTS, drinkIds.size())), 3);
		}
	}

	private static DrinkQuality parseQuality(String name) {
		for (DrinkQuality q : DrinkQuality.values()) {
			if (q.getSerializedName().equals(name)) {
				return q;
			}
		}
		return DrinkQuality.FRESH;
	}
}

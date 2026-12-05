package com.spiritsandstills.block;

import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.CropBlock;

import java.util.function.Supplier;

public class AlcoholCropBlock extends CropBlock {
	private final Supplier<ItemLike> seedSupplier;

	public AlcoholCropBlock(Properties properties, Supplier<ItemLike> seedSupplier) {
		super(properties);
		this.seedSupplier = seedSupplier;
	}

	@Override
	protected ItemLike getBaseSeedId() {
		return seedSupplier.get();
	}
}

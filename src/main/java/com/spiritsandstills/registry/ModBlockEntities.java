package com.spiritsandstills.registry;

import com.spiritsandstills.SpiritsAndStillsMod;
import com.spiritsandstills.block.BottleRackBlockEntity;
import com.spiritsandstills.block.CocktailShakerBlockEntity;
import com.spiritsandstills.block.CopperStillBlockEntity;
import com.spiritsandstills.block.CrushingTubBlockEntity;
import com.spiritsandstills.block.FermentationBarrelBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class ModBlockEntities {
	public static final BlockEntityType<FermentationBarrelBlockEntity> FERMENTATION_BARREL = Registry.register(
			BuiltInRegistries.BLOCK_ENTITY_TYPE,
			Identifier.fromNamespaceAndPath(SpiritsAndStillsMod.MOD_ID, "fermentation_barrel"),
			FabricBlockEntityTypeBuilder.create(FermentationBarrelBlockEntity::new, ModBlocks.FERMENTATION_BARREL).build()
	);

	public static final BlockEntityType<CopperStillBlockEntity> COPPER_STILL = Registry.register(
			BuiltInRegistries.BLOCK_ENTITY_TYPE,
			Identifier.fromNamespaceAndPath(SpiritsAndStillsMod.MOD_ID, "copper_still"),
			FabricBlockEntityTypeBuilder.create(CopperStillBlockEntity::new, ModBlocks.COPPER_STILL).build()
	);

	public static final BlockEntityType<CrushingTubBlockEntity> CRUSHING_TUB = Registry.register(
			BuiltInRegistries.BLOCK_ENTITY_TYPE,
			Identifier.fromNamespaceAndPath(SpiritsAndStillsMod.MOD_ID, "crushing_tub"),
			FabricBlockEntityTypeBuilder.create(CrushingTubBlockEntity::new, ModBlocks.CRUSHING_TUB).build()
	);

	public static final BlockEntityType<CocktailShakerBlockEntity> COCKTAIL_SHAKER = Registry.register(
			BuiltInRegistries.BLOCK_ENTITY_TYPE,
			Identifier.fromNamespaceAndPath(SpiritsAndStillsMod.MOD_ID, "cocktail_shaker"),
			FabricBlockEntityTypeBuilder.create(CocktailShakerBlockEntity::new, ModBlocks.COCKTAIL_SHAKER).build()
	);

	public static final BlockEntityType<BottleRackBlockEntity> BOTTLE_RACK = Registry.register(
			BuiltInRegistries.BLOCK_ENTITY_TYPE,
			Identifier.fromNamespaceAndPath(SpiritsAndStillsMod.MOD_ID, "bottle_rack"),
			FabricBlockEntityTypeBuilder.create(BottleRackBlockEntity::new, ModBlocks.BOTTLE_RACK).build()
	);

	private ModBlockEntities() {
	}

	public static void register() {
	}
}

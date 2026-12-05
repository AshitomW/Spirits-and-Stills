package com.spiritsandstills.registry;

import com.spiritsandstills.SpiritsAndStillsMod;
import com.spiritsandstills.block.AlcoholCropBlock;
import com.spiritsandstills.block.AlcoholPortalBlock;
import com.spiritsandstills.block.AlcoholVaporBlock;
import com.spiritsandstills.block.BottleRackBlock;
import com.spiritsandstills.block.CaskAltarBlock;
import com.spiritsandstills.block.CocktailShakerBlock;
import com.spiritsandstills.block.CopperStillBlock;
import com.spiritsandstills.block.CrushingTubBlock;
import com.spiritsandstills.block.DetoxSpringBlock;
import com.spiritsandstills.block.FermentationBarrelBlock;
import com.spiritsandstills.block.LiquidAlcoholBlock;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.function.Function;

public final class ModBlocks {
	public static final Block FERMENTATION_BARREL = registerBlock(
			"fermentation_barrel",
			props -> new FermentationBarrelBlock(props.strength(2.5f).sound(SoundType.WOOD))
	);

	public static final Block COPPER_STILL = registerBlock(
			"copper_still",
			props -> new CopperStillBlock(props.strength(3.0f, 6.0f).sound(SoundType.COPPER).noOcclusion()
					.lightLevel(s -> s.getValue(CopperStillBlock.LIT) ? 13 : 0))
	);

	public static final Block CRUSHING_TUB = registerBlock(
			"crushing_tub",
			props -> new CrushingTubBlock(props.strength(2.0f).sound(SoundType.WOOD).noOcclusion())
	);

	public static final Block COCKTAIL_SHAKER = registerBlock(
			"cocktail_shaker",
			props -> new CocktailShakerBlock(props.strength(1.5f).sound(SoundType.COPPER).noOcclusion())
	);

	public static final Block BOTTLE_RACK = registerBlock(
			"bottle_rack",
			props -> new BottleRackBlock(props.strength(2.0f).sound(SoundType.WOOD).noOcclusion())
	);

	public static final Block CHARRED_BARREL_STAVES = registerBlock(
			"charred_barrel_staves",
			props -> new Block(props.strength(3.0f, 6.0f).sound(SoundType.WOOD))
	);

	public static final Block FERMENTIA_PORTAL = registerBlock(
			"fermentia_portal",
			props -> new AlcoholPortalBlock(props.noCollision().randomTicks().strength(-1.0f).sound(SoundType.GLASS).lightLevel(s -> 12).noLootTable())
	);

	public static final Block LIQUID_ALCOHOL = registerBlock(
			"liquid_alcohol",
			props -> new LiquidAlcoholBlock(ModFluids.STILL_ALCOHOL, props.noCollision().strength(100.0f).noLootTable().replaceable())
	);

	public static final Block BARLEY_CROP = registerBlock(
			"barley_crop",
			props -> new AlcoholCropBlock(props.noCollision().randomTicks().strength(0.0f).sound(SoundType.CROP), () -> ModItems.BARLEY_SEEDS)
	);

	public static final Block HOPS_CROP = registerBlock(
			"hops_crop",
			props -> new AlcoholCropBlock(props.noCollision().randomTicks().strength(0.0f).sound(SoundType.CROP), () -> ModItems.HOPS_SEEDS)
	);

	public static final Block GRAPE_CROP = registerBlock(
			"grape_crop",
			props -> new AlcoholCropBlock(props.noCollision().randomTicks().strength(0.0f).sound(SoundType.CROP), () -> ModItems.GRAPE_SEEDS)
	);

	public static final Block FERMENTED_STONE = registerBlock(
			"fermented_stone",
			props -> new Block(props.strength(1.8f, 6.0f).sound(SoundType.STONE))
	);

	public static final Block AMBER_TURF = registerBlock(
			"amber_turf",
			props -> new Block(props.strength(0.8f).sound(SoundType.GRASS))
	);

	public static final Block VINEYARD_SOIL = registerBlock(
			"vineyard_soil",
			props -> new Block(props.strength(0.7f).sound(SoundType.GRAVEL))
	);

	public static final Block COPPER_BASALT = registerBlock(
			"copper_basalt",
			props -> new Block(props.strength(2.2f, 6.0f).sound(SoundType.BASALT))
	);

	public static final Block CHALK_SALT = registerBlock(
			"chalk_salt",
			props -> new Block(props.strength(0.9f).sound(SoundType.SAND))
	);

	public static final Block ETHER_YEAST_ORE = registerBlock(
			"ether_yeast_ore",
			props -> new Block(props.strength(3.0f, 6.0f).sound(SoundType.AMETHYST).lightLevel(s -> 9))
	);

	public static final Block DETOX_SPRING_BLOCK = registerBlock(
			"detox_spring_block",
			props -> new DetoxSpringBlock(props.strength(2.0f).sound(SoundType.STONE).lightLevel(s -> 11))
	);

	public static final Block ALCOHOL_VAPOR = registerBlock(
			"alcohol_vapor",
			props -> new AlcoholVaporBlock(props.noCollision().replaceable().strength(0.0f).sound(SoundType.WOOL).lightLevel(s -> 3).noOcclusion())
	);

	public static final Block AMBER_OAK_LOG = registerBlock(
			"amber_oak_log",
			props -> new RotatedPillarBlock(props.strength(2.0f).sound(SoundType.WOOD))
	);

	public static final Block AMBER_OAK_LEAVES = registerBlock(
			"amber_oak_leaves",
			props -> new Block(props.strength(0.2f).sound(SoundType.GRASS).noOcclusion())
	);

	public static final Block CRIMSON_VINE_LOG = registerBlock(
			"crimson_vine_log",
			props -> new RotatedPillarBlock(props.strength(2.0f).sound(SoundType.WOOD))
	);

	public static final Block CRIMSON_VINE_LEAVES = registerBlock(
			"crimson_vine_leaves",
			props -> new Block(props.strength(0.2f).sound(SoundType.GRASS).noOcclusion())
	);

	public static final Block CASK_ALTAR = registerBlock(
			"cask_altar",
			props -> new CaskAltarBlock(props.strength(4.0f, 12.0f).sound(SoundType.STONE).lightLevel(s -> 10))
	);

	private ModBlocks() {
	}

	private static Block registerBlock(String name, Function<BlockBehaviour.Properties, Block> factory) {
		Identifier id = Identifier.fromNamespaceAndPath(SpiritsAndStillsMod.MOD_ID, name);
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, id);
		BlockBehaviour.Properties props = BlockBehaviour.Properties.of().setId(key);
		return Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(props));
	}

	public static void register() {
	}
}

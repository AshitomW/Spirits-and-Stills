package com.spiritsandstills.registry;

import com.spiritsandstills.SpiritsAndStillsMod;
import com.spiritsandstills.alcohol.AlcoholProfile;
import com.spiritsandstills.alcohol.DrinkQuality;
import com.spiritsandstills.item.AlcoholDrinkItem;
import com.spiritsandstills.item.BreathalyzerItem;
import com.spiritsandstills.item.BrewersLedgerItem;
import com.spiritsandstills.item.CaskWardenHeartItem;
import com.spiritsandstills.item.ElixirOfRenewalItem;
import com.spiritsandstills.item.EternalTankardItem;
import com.spiritsandstills.item.EthanolIgniterItem;
import com.spiritsandstills.item.LiverCharmItem;
import com.spiritsandstills.item.MolotovItem;
import com.spiritsandstills.item.RecoveryDrinkItem;
import com.spiritsandstills.item.SobrietyTotemItem;
import com.spiritsandstills.item.TavernFoodItem;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.level.block.Block;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

public final class ModItems {
	private static final Consumable ALCOHOL_CONSUMABLE = Consumable.builder()
			.consumeSeconds(1.6f)
			.animation(ItemUseAnimation.DRINK)
			.sound(SoundEvents.GENERIC_DRINK)
			.hasConsumeParticles(false)
			.build();

	private static final Map<String, Item> ALCOHOL_BY_ID = new HashMap<>();

	public static final Item STOUT_ALE = registerAlcohol(AlcoholProfile.STOUT_ALE, Rarity.COMMON);
	public static final Item SPICED_MEAD = registerAlcohol(AlcoholProfile.SPICED_MEAD, Rarity.COMMON);
	public static final Item RED_WINE = registerAlcohol(AlcoholProfile.RED_WINE, Rarity.COMMON);
	public static final Item HARD_CIDER = registerAlcohol(AlcoholProfile.HARD_CIDER, Rarity.COMMON);
	public static final Item DWARVEN_PORTER = registerAlcohol(AlcoholProfile.DWARVEN_PORTER, Rarity.COMMON);
	public static final Item GOLDEN_SAKE = registerAlcohol(AlcoholProfile.GOLDEN_SAKE, Rarity.COMMON);

	public static final Item BOURBON_WHISKEY = registerAlcohol(AlcoholProfile.BOURBON_WHISKEY, Rarity.UNCOMMON);
	public static final Item FROSTBITE_VODKA = registerAlcohol(AlcoholProfile.FROSTBITE_VODKA, Rarity.UNCOMMON);
	public static final Item SPICED_RUM = registerAlcohol(AlcoholProfile.SPICED_RUM, Rarity.UNCOMMON);
	public static final Item ABSINTHE = registerAlcohol(AlcoholProfile.ABSINTHE, Rarity.RARE);
	public static final Item FIREBRAND_BRANDY = registerAlcohol(AlcoholProfile.FIREBRAND_BRANDY, Rarity.UNCOMMON);
	public static final Item PHANTOM_GIN = registerAlcohol(AlcoholProfile.PHANTOM_GIN, Rarity.RARE);
	public static final Item SUNFIRE_TEQUILA = registerAlcohol(AlcoholProfile.SUNFIRE_TEQUILA, Rarity.UNCOMMON);

	public static final Item MOLTEN_MULE = registerAlcohol(AlcoholProfile.MOLTEN_MULE, Rarity.UNCOMMON);
	public static final Item AMBER_SUNRISE = registerAlcohol(AlcoholProfile.AMBER_SUNRISE, Rarity.UNCOMMON);
	public static final Item VELVET_FANG = registerAlcohol(AlcoholProfile.VELVET_FANG, Rarity.RARE);
	public static final Item KRAKENS_DEPTH = registerAlcohol(AlcoholProfile.KRAKENS_DEPTH, Rarity.RARE);
	public static final Item VALKYRIES_KISS = registerAlcohol(AlcoholProfile.VALKYRIES_KISS, Rarity.RARE);
	public static final Item GUT_ROT = registerAlcohol(AlcoholProfile.GUT_ROT, Rarity.COMMON);

	public static final Item NECTAR_OF_THE_VAT = registerAlcohol(AlcoholProfile.NECTAR_OF_THE_VAT, Rarity.RARE);
	public static final Item VOIDSHINE = registerAlcohol(AlcoholProfile.VOIDSHINE, Rarity.EPIC);
	public static final Item ASTRAL_AMBROSIA = registerAlcohol(AlcoholProfile.ASTRAL_AMBROSIA, Rarity.EPIC);

	public static final Item DETOX_TEA = registerItem(
			"detox_tea",
			props -> new RecoveryDrinkItem(
					props.stacksTo(16)
							.usingConvertsTo(Items.GLASS_BOTTLE)
							.component(DataComponents.CONSUMABLE, ALCOHOL_CONSUMABLE),
					RecoveryDrinkItem.Kind.DETOX_TEA
			)
	);

	public static final Item CHARCOAL_TONIC = registerItem(
			"charcoal_tonic",
			props -> new RecoveryDrinkItem(
					props.stacksTo(16)
							.usingConvertsTo(Items.GLASS_BOTTLE)
							.component(DataComponents.CONSUMABLE, ALCOHOL_CONSUMABLE),
					RecoveryDrinkItem.Kind.CHARCOAL_TONIC
			)
	);
	public static final Item ELIXIR_OF_RENEWAL = registerItem(
			"elixir_of_renewal",
			props -> new ElixirOfRenewalItem(
					props.stacksTo(4)
							.rarity(Rarity.EPIC)
							.usingConvertsTo(Items.GLASS_BOTTLE)
							.component(DataComponents.CONSUMABLE, ALCOHOL_CONSUMABLE)
			)
	);

	public static final Item BREATHALYZER = registerItem("breathalyzer", props -> new BreathalyzerItem(props.stacksTo(1)));
	public static final Item BREWERS_LEDGER = registerItem("brewers_ledger", props -> new BrewersLedgerItem(props.stacksTo(1)));
	public static final Item ETHANOL_IGNITER = registerItem("ethanol_igniter", props -> new EthanolIgniterItem(props.stacksTo(1).durability(64).rarity(Rarity.UNCOMMON)));
	public static final Item SOBRIETY_TOTEM = registerItem("sobriety_totem", props -> new SobrietyTotemItem(props.stacksTo(16).rarity(Rarity.RARE)));
	public static final Item MOLOTOV_COCKTAIL = registerItem("molotov_cocktail", props -> new MolotovItem(props.stacksTo(16).rarity(Rarity.UNCOMMON)));
	public static final Item LIQUID_ALCOHOL_BUCKET = registerItem("liquid_alcohol_bucket", props -> new BucketItem(ModFluids.STILL_ALCOHOL, props.craftRemainder(Items.BUCKET).stacksTo(1)));

	public static final Item LIVER_CHARM = registerItem("liver_charm", props -> new LiverCharmItem(props.stacksTo(1).rarity(Rarity.EPIC)));
	public static final Item CASK_WARDEN_HEART = registerItem("cask_warden_heart", props -> new CaskWardenHeartItem(props.stacksTo(16).rarity(Rarity.EPIC)));
	public static final Item ETERNAL_TANKARD = registerItem(
			"eternal_tankard",
			props -> new EternalTankardItem(props.stacksTo(1).rarity(Rarity.EPIC).component(DataComponents.CONSUMABLE, ALCOHOL_CONSUMABLE))
	);

	public static final Item TAVERN_PRETZEL = registerItem(
			"tavern_pretzel",
			props -> new TavernFoodItem(props.food(new FoodProperties(5, 3.0f, false)), 150)
	);
	public static final Item AGED_CHEESE = registerItem(
			"aged_cheese",
			props -> new TavernFoodItem(props.food(new FoodProperties(6, 4.2f, false)), 180)
	);
	public static final Item GREASY_STEW = registerItem(
			"greasy_stew",
			props -> new TavernFoodItem(props.stacksTo(1).usingConvertsTo(Items.BOWL).food(new FoodProperties(8, 6.4f, false)), 240)
	);

	public static final Item BARLEY_SEEDS = registerCropSeed("barley_seeds", ModBlocks.BARLEY_CROP);
	public static final Item BARLEY = registerSimpleItem("barley");
	public static final Item HOPS_SEEDS = registerCropSeed("hops_seeds", ModBlocks.HOPS_CROP);
	public static final Item HOPS = registerSimpleItem("hops");
	public static final Item GRAPE_SEEDS = registerCropSeed("grape_seeds", ModBlocks.GRAPE_CROP);
	public static final Item WINE_GRAPES = registerSimpleItem("wine_grapes");

	public static final Item BARLEY_MASH = registerSimpleItem("barley_mash");
	public static final Item GRAPE_MUST = registerSimpleItem("grape_must");
	public static final Item APPLE_MUST = registerSimpleItem("apple_must");

	public static final Item PURE_ETHANOL = registerItem("pure_ethanol", props -> new Item(props.stacksTo(16)));
	public static final Item PLANAR_YEAST = registerItem("planar_yeast", props -> new Item(props.rarity(Rarity.UNCOMMON)));
	public static final Item DISTILLED_ESSENCE = registerItem("distilled_essence", props -> new Item(props.rarity(Rarity.UNCOMMON)));
	public static final Item ETHER_YEAST_CRYSTAL = registerItem("ether_yeast_crystal", props -> new Item(props.rarity(Rarity.RARE)));

	public static final Item FERMENTATION_BARREL = registerBlockItem("fermentation_barrel", ModBlocks.FERMENTATION_BARREL);
	public static final Item COPPER_STILL = registerBlockItem("copper_still", ModBlocks.COPPER_STILL);
	public static final Item CRUSHING_TUB = registerBlockItem("crushing_tub", ModBlocks.CRUSHING_TUB);
	public static final Item COCKTAIL_SHAKER = registerBlockItem("cocktail_shaker", ModBlocks.COCKTAIL_SHAKER);
	public static final Item BOTTLE_RACK = registerBlockItem("bottle_rack", ModBlocks.BOTTLE_RACK);
	public static final Item CHARRED_BARREL_STAVES = registerBlockItem("charred_barrel_staves", ModBlocks.CHARRED_BARREL_STAVES);
	public static final Item CASK_ALTAR = registerBlockItem("cask_altar", ModBlocks.CASK_ALTAR);
	public static final Item FERMENTED_STONE = registerBlockItem("fermented_stone", ModBlocks.FERMENTED_STONE);
	public static final Item AMBER_TURF = registerBlockItem("amber_turf", ModBlocks.AMBER_TURF);
	public static final Item VINEYARD_SOIL = registerBlockItem("vineyard_soil", ModBlocks.VINEYARD_SOIL);
	public static final Item COPPER_BASALT = registerBlockItem("copper_basalt", ModBlocks.COPPER_BASALT);
	public static final Item CHALK_SALT = registerBlockItem("chalk_salt", ModBlocks.CHALK_SALT);
	public static final Item ETHER_YEAST_ORE = registerBlockItem("ether_yeast_ore", ModBlocks.ETHER_YEAST_ORE);
	public static final Item DETOX_SPRING_BLOCK = registerBlockItem("detox_spring_block", ModBlocks.DETOX_SPRING_BLOCK);
	public static final Item ALCOHOL_VAPOR = registerBlockItem("alcohol_vapor", ModBlocks.ALCOHOL_VAPOR);
	public static final Item AMBER_OAK_LOG = registerBlockItem("amber_oak_log", ModBlocks.AMBER_OAK_LOG);
	public static final Item AMBER_OAK_LEAVES = registerBlockItem("amber_oak_leaves", ModBlocks.AMBER_OAK_LEAVES);
	public static final Item CRIMSON_VINE_LOG = registerBlockItem("crimson_vine_log", ModBlocks.CRIMSON_VINE_LOG);
	public static final Item CRIMSON_VINE_LEAVES = registerBlockItem("crimson_vine_leaves", ModBlocks.CRIMSON_VINE_LEAVES);

	public static final Item FERMENT_SLIME_SPAWN_EGG = registerItem("ferment_slime_spawn_egg", props -> new SpawnEggItem(props.spawnEgg(ModEntities.FERMENT_SLIME)));
	public static final Item SPIRIT_WRAITH_SPAWN_EGG = registerItem("spirit_wraith_spawn_egg", props -> new SpawnEggItem(props.spawnEgg(ModEntities.SPIRIT_WRAITH)));
	public static final Item CASK_WARDEN_SPAWN_EGG = registerItem("cask_warden_spawn_egg", props -> new SpawnEggItem(props.spawnEgg(ModEntities.CASK_WARDEN)));

	public static final CreativeModeTab MAIN_TAB = Registry.register(
			BuiltInRegistries.CREATIVE_MODE_TAB,
			Identifier.fromNamespaceAndPath(SpiritsAndStillsMod.MOD_ID, "main_tab"),
			FabricCreativeModeTab.builder()
					.icon(() -> new ItemStack(BOURBON_WHISKEY))
					.title(Component.translatable("itemGroup.spirits_and_stills.main_tab"))
					.displayItems((params, output) -> {
						output.accept(BREWERS_LEDGER);
						output.accept(STOUT_ALE);
						output.accept(SPICED_MEAD);
						output.accept(RED_WINE);
						output.accept(HARD_CIDER);
						output.accept(DWARVEN_PORTER);
						output.accept(GOLDEN_SAKE);
						output.accept(BOURBON_WHISKEY);
						output.accept(FROSTBITE_VODKA);
						output.accept(SPICED_RUM);
						output.accept(ABSINTHE);
						output.accept(FIREBRAND_BRANDY);
						output.accept(PHANTOM_GIN);
						output.accept(SUNFIRE_TEQUILA);
						output.accept(MOLTEN_MULE);
						output.accept(AMBER_SUNRISE);
						output.accept(VELVET_FANG);
						output.accept(KRAKENS_DEPTH);
						output.accept(VALKYRIES_KISS);
						output.accept(GUT_ROT);
						output.accept(NECTAR_OF_THE_VAT);
						output.accept(VOIDSHINE);
						output.accept(ASTRAL_AMBROSIA);
						output.accept(ETERNAL_TANKARD);
						output.accept(DETOX_TEA);
						output.accept(CHARCOAL_TONIC);
						output.accept(ELIXIR_OF_RENEWAL);
						output.accept(BREATHALYZER);
						output.accept(LIVER_CHARM);
						output.accept(CASK_WARDEN_HEART);
						output.accept(ETHANOL_IGNITER);
						output.accept(SOBRIETY_TOTEM);
						output.accept(MOLOTOV_COCKTAIL);
						output.accept(LIQUID_ALCOHOL_BUCKET);
						output.accept(TAVERN_PRETZEL);
						output.accept(AGED_CHEESE);
						output.accept(GREASY_STEW);
						output.accept(FERMENTATION_BARREL);
						output.accept(COPPER_STILL);
						output.accept(CRUSHING_TUB);
						output.accept(COCKTAIL_SHAKER);
						output.accept(BOTTLE_RACK);
						output.accept(CHARRED_BARREL_STAVES);
						output.accept(CASK_ALTAR);
						output.accept(BARLEY_SEEDS);
						output.accept(BARLEY);
						output.accept(BARLEY_MASH);
						output.accept(HOPS_SEEDS);
						output.accept(HOPS);
						output.accept(GRAPE_SEEDS);
						output.accept(WINE_GRAPES);
						output.accept(GRAPE_MUST);
						output.accept(APPLE_MUST);
						output.accept(PURE_ETHANOL);
						output.accept(PLANAR_YEAST);
						output.accept(DISTILLED_ESSENCE);
						output.accept(ETHER_YEAST_CRYSTAL);
						output.accept(FERMENTED_STONE);
						output.accept(AMBER_TURF);
						output.accept(VINEYARD_SOIL);
						output.accept(COPPER_BASALT);
						output.accept(CHALK_SALT);
						output.accept(ETHER_YEAST_ORE);
						output.accept(DETOX_SPRING_BLOCK);
						output.accept(ALCOHOL_VAPOR);
						output.accept(AMBER_OAK_LOG);
						output.accept(AMBER_OAK_LEAVES);
						output.accept(CRIMSON_VINE_LOG);
						output.accept(CRIMSON_VINE_LEAVES);
						output.accept(FERMENT_SLIME_SPAWN_EGG);
						output.accept(SPIRIT_WRAITH_SPAWN_EGG);
						output.accept(CASK_WARDEN_SPAWN_EGG);
					})
					.build()
	);

	private ModItems() {
	}

	public static Item alcoholItemById(String id) {
		return ALCOHOL_BY_ID.get(id);
	}

	private static Item registerAlcohol(AlcoholProfile profile, Rarity rarity) {
		Item item = registerItem(
				profile.id(),
				props -> new AlcoholDrinkItem(
						props.stacksTo(16)
								.rarity(rarity)
								.usingConvertsTo(Items.GLASS_BOTTLE)
								.component(DataComponents.CONSUMABLE, ALCOHOL_CONSUMABLE)
								.component(ModDataComponents.DRINK_QUALITY, DrinkQuality.FRESH),
						profile
				)
		);
		ALCOHOL_BY_ID.put(profile.id(), item);
		return item;
	}

	private static Item registerSimpleItem(String name) {
		return registerItem(name, Item::new);
	}

	private static Item registerCropSeed(String name, Block cropBlock) {
		return registerItem(name, props -> new BlockItem(cropBlock, props));
	}

	private static Item registerBlockItem(String name, Block block) {
		return registerItem(name, props -> new BlockItem(block, props.useBlockDescriptionPrefix()));
	}

	private static Item registerItem(String name, Function<Item.Properties, Item> factory) {
		Identifier id = Identifier.fromNamespaceAndPath(SpiritsAndStillsMod.MOD_ID, name);
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id);
		Item.Properties properties = new Item.Properties().setId(key);
		return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties));
	}

	public static void register() {
	}
}

# Spirits and Stills — Complete Reference Manual

**Mod ID:** `spirits_and_stills`  
**Version:** `0.4.0`  
**Target:** Minecraft `26.3` · Fabric Loader `>=0.20.1` · Fabric API `0.169.0+26.3` · Java `25`

---

## Table of Contents

1. [Overview & In-Game Discovery](#1-overview--in-game-discovery)
2. [Intoxication, Tolerance, Hangover & Liver Strain Mechanics](#2-intoxication-tolerance-hangover--liver-strain-mechanics)
3. [Complete Alcohol Catalog](#3-complete-alcohol-catalog)
4. [Aging Quality System](#4-aging-quality-system)
5. [Crops, Machines & Tavern Blocks](#5-crops-machines--tavern-blocks)
6. [Recovery Items, Tavern Foods, Combat & Boss Trophies](#6-recovery-items-tavern-foods-combat--boss-trophies)
7. [Status Effects & Inventory Icons](#7-status-effects--inventory-icons)
8. [The Fermentia Dimension & Liquid Alcohol Fluid](#8-the-fermentia-dimension--liquid-alcohol-fluid)
9. [Entities, Boss Fight & Brewmaster Villager](#9-entities-boss-fight--brewmaster-villager)
10. [HUD, Visuals, Audio & Accessibility](#10-hud-visuals-audio--accessibility)
11. [Advancements, Recipes, Commands & Configuration](#11-advancements-recipes-commands--configuration)
12. [Technical Architecture (Minecraft 26.3 Fabric)](#12-technical-architecture-minecraft-263-fabric)

---

## 1. Overview & In-Game Discovery

**Spirits and Stills** adds a full brewing progression loop, physiological intoxication and liver-strain penalties, tavern roleplay systems, combat items, and a multi-biome alcohol dimension (**The Fermentia**).

- **Creative Tab:** `Spirits & Stills` (`itemGroup.spirits_and_stills.main_tab`, icon: Bourbon Whiskey) contains every drink, ingredient, machine, block, tool, boss drop, and spawn egg.
- **In-Game Guidebook:** Craft a **Brewer's Ledger** (`book + glass_bottle + wheat`) and right-click to open a 5-page illustrated reference GUI covering intoxication, stomping/cellar aging, stills/cocktails, combat tricks, and *The Fermentia*.

---

## 2. Intoxication, Tolerance, Hangover & Liver Strain Mechanics

Player state is stored in a persistent, client-synced Fabric Data Attachment (`spirits_and_stills:player_alcohol_data`) and survives relogs, dimension travel, and Milk Bucket use.

### 2.1 Heavy Escalating Acute BAC (`0.0%` – `100.0%`)

Drinking while already intoxicated escalates sharply: BAC gain multiplies by `1 + currentBAC / 65.0` and Liver Strain gain multiplies by `1 + currentBAC / 55.0`.

| BAC Range | Threshold Tier | HUD Color | Active Effects, Camera Chaos & Random Actions |
|---|---|---|---|
| `0.0%` – `0.9%` | **Sober** | Gray (`#AAAAAA`) | Clear-headed. Chronic Liver Strain stays locked when `permanentHeartLoss` is `true` (configurable). |
| `1.0%` – `24.9%` | **Buzzed** | Green (`#7CE06E`) | Drink buffs active; minimal penalties. |
| `25.0%` – `49.9%` | **Tipsy** | Gold (`#F2C94C`) | **Tipsy I**, very subtle sinusoidal camera sway (`0.25°–0.8°` roll / `0.08°–0.24°` pitch); warm edge vignette. |
| `50.0%` – `64.9%` | **Drunk** | Orange (`#F2994A`) | **Tipsy II**, **Slowness I**, gentle dizzy look drift, chat slurring, `+25%` fall damage, passive `+0.18%/s` strain, `+0.18` exhaustion/s, Hangover trigger (`>= 50%` peak), plus occasional **random drunk actions** (`~2%`/s at `50%`, rising to `~7%`/s at `100%`: gentle stumble, small involuntary hop, air-punch swing `*hic*`, loud burp + bubbles, or phantom Creeper/Enderman/Warden sounds). |
| `65.0%` – `79.9%` | **Heavily Drunk** | Orange (`#F2994A`) | **Tipsy III**, **Slowness II**, **Mining Fatigue I**, occasional brief **Nausea** (`70%+`), random **Darkness**, random **hotbar slot slips** (`±1` slot on client), `+0.35` exhaustion/s, and rare **butterfingers** (`1.5%`/s, `3%` while Poisoning) that randomly drops **one real item from your hotbar, offhand, or inventory** (never key tools like Breathalyzer, Ledger, Totem, Liver Charm, and never while actively using an item). |
| `80.0%` – `94.9%` | **Poisoning** | Crimson (`#EB5757`) | **Alcohol Poisoning I** (`1.0 HP` magic damage every 40 ticks, stops at `1.0 HP`) or **Alcohol Poisoning II** (`90%+`, lethal past `1.0 HP`), pulsing crimson vignette, heartbeat thump every 2s. |
| `95.0%` – `100.0%` | **Blackout Risk** | Crimson (`#EB5757`) | Crossing `95%+` outside *The Fermentia* triggers a **Blackout Rift**, inflicting Darkness (5s) and sealing you inside *The Fermentia* until defeating **The Cask Warden**. |

- **Natural BAC Decay:** `0.25%/s` (`bacDecayPerSecond`), doubled (`2x`) while sleeping, tripled (`3x`) while **Detoxifying** (`ModEffects.DETOX`) is active.

### 2.2 Permanent Chronic Liver Strain (`0.0%` – `100.0%`) & Max Heart Loss

Liver Strain builds whenever you drink (scaling heavily via `1 + BAC / 55`, bingeing `3+` drinks, lingering at or above `50%` BAC at `+0.18%/s`, or drinking high-strain spirits like Vodka, Absinthe, Tequila, Astral Ambrosia, Gut-Rot, or Voidshine).

- **Permanent by Default (`permanentHeartLoss: true`):** Once Liver Strain locks maximum hearts (`Cirrhosis`), those lost hearts **do not decay naturally while sober** (`strainDecayPerSecondWhenSober: 0.0`), **are not healed by Detox Tea, Charcoal Tonic, Sobriety Totem, or Detox Springs** (which instead purge acute BAC/Hangover/Poisoning to prevent *further* permanent damage), **persist 100% across death/respawn**, and cannot be removed with Milk Buckets. **To reverse permanent heart loss:** defeat **The Cask Warden** for a **Cask Warden's Heart** and craft an **Elixir of Renewal**, or restore players via `/alcohol reset` / set `"permanentHeartLoss": false`.
- **Safety Clamp:** Maximum health reduction is clamped so total max health never drops below `minMaxHealth` (default `6.0 HP` / **3 hearts**).

| Liver Strain | `MAX_HEALTH` Penalty | Hearts Lost | HUD / Visual Indicator |
|---|---|---|---|
| `0.0%` – `24.9%` | `0.0 HP` | `0` (`Safe`) | No heart penalty |
| `25.0%` – `49.9%` | `-2.0 HP` | `-1 Heart` | `Cirrhosis I` + `-1♥` health-bar badge |
| `50.0%` – `74.9%` | `-4.0 HP` | `-2 Hearts` | `Cirrhosis I` + `-2♥` health-bar badge |
| `75.0%` – `89.9%` | `-6.0 HP` | `-3 Hearts` | `Cirrhosis II` + `-3♥` health-bar badge |
| `90.0%` – `100.0%` | `-10.0 HP` | `-5 Hearts` | `Cirrhosis II` + `-5♥` health-bar badge |

- **On Death:** When `permanentHeartLoss` or `retainStrainOnDeath` is `true`, `100%` of your Liver Strain carries over on respawn (falling back to `50%` only if `permanentHeartLoss` is `false` while `retainStrainOnDeath` is `true`), while acute BAC, binge counter, and hangover reset to `0`.

### 2.3 Binge Tolerance & Hangovers

- **Binge Tolerance (3-minute window):** Each consecutive drink within `180` seconds (`3600` ticks) of the previous drink increments `bingeCounter`:
  - Beneficial buff durations scale by `max(0.35, 1.0 - (binge - 1) * 0.12)`.
  - Below `0.60` tolerance scale, multi-level buffs drop by 1 amplifier tier.
  - At `3+` consecutive drinks, Liver Strain gain ramps up sharply (`(3.5 + (binge - 2) * 2.25) * strainFactor`), and at `4+` a tolerance warning appears.
- **Hangover Onset:** If your session peaked at `>= 55%` BAC, as soon as BAC returns to `0%` you suffer **Hangover** for `30 + (peak - 55) * 1.5` seconds:
  - `-25%` block break speed (`BLOCK_BREAK_SPEED`) and `-15%` melee attack damage (`ATTACK_DAMAGE`).
  - **Sunlight Sensitivity:** Outdoors in bright daytime (`isBrightOutside && !isRaining && canSeeSky`), periodically flickers **Blindness** (1.5s) and **Slowness I** (2.5s).

### 2.4 Multiplicative BAC & Strain Defenses

| Defense | Source | BAC Gain Multiplier | Liver Strain Multiplier |
|---|---|---|---|
| **Full Stomach** | Tavern Pretzel, Aged Cheese, Greasy Stew | `0.65x` (`-35%`) | `0.65x` (`-35%`) |
| **Good Company** | Clinking bottles with another player (`Cheers`) | `1.00x` | `0.50x` (`-50%`) |
| **Alchemist's Liver Charm** | Held anywhere in inventory (Boss drop) | `1.00x` | `0.60x` (`-40%`) |

*(All three stack multiplicatively—combining all three cuts Liver Strain gain to `0.65 * 0.50 * 0.60 = 19.5%`!)*

---

## 3. Complete Alcohol Catalog

All bottled drinks stack to `16`, use 26.3's `Consumable` drink animation (`1.6s`), return an empty `minecraft:glass_bottle` in survival, and carry a `DrinkQuality` component.

### 3.1 Tier 1 — Fermented Brews (Fermentation Barrel or Early-Game Craft)

| Drink | ID | BAC | Strain Factor | Buffs (at Fresh) | Drawbacks / Special Mechanics |
|---|---|---|---|---|---|
| **Stout Ale** | `stout_ale` | `+12%` | `0.85x` | Resistance I (45s), Absorption I (45s) | Heavy sluggishness when Tipsy+ |
| **Spiced Mead** | `spiced_mead` | `+15%` | `0.90x` | Regeneration I (30s), Haste I (50s) | Extra hunger drain while intoxicated |
| **Red Wine** | `red_wine` | `+18%` | `1.10x` | Luck II (75s), Hero of the Village I (60s) | `+3.5` bonus strain per drink when binged (`binge >= 2`) |
| **Hard Cider** | `hard_cider` | `+14%` | `0.85x` | Speed I (50s), Jump Boost I (50s) | `+25%` fall damage while Drunk (`50%+` BAC) |
| **Dwarven Porter** | `dwarven_porter` | `+16%` | `0.95x` | Haste II (45s), Night Vision (60s) | Sluggishness when Drunk+; brewed from Beetroot or Brown Mushrooms |
| **Golden Sake** | `golden_sake` | `+17%` | `0.90x` | Speed I (60s), Absorption II (45s), Regeneration I (25s) | Clean warrior spirit; brewed from Sugar Cane or Bamboo |

### 3.2 Tier 2 — Distilled Spirits (Copper Still Required)

| Drink | ID | BAC | Strain Factor | Buffs | Drawbacks / Special Mechanics |
|---|---|---|---|---|---|
| **Bourbon Whiskey** | `bourbon_whiskey` | `+30%` | `1.35x` | Strength II (55s), **Liquid Courage** (55s) | **Staggered Damage:** Delays `35%` of incoming non-invuln-bypassing damage into a bleeding pool; harsh hangover |
| **Frostbite Vodka** | `frostbite_vodka` | `+32%` | `1.45x` | Haste II (60s), Resistance I (40s) | Immediate **Hunger II** (25s) + `4.0` food exhaustion; steep Liver Strain |
| **Spiced Rum** | `spiced_rum` | `+26%` | `1.25x` | Water Breathing (90s), Dolphin's Grace (60s), Luck I (60s) | Clumsy stumbles on dry land at `50%+` BAC |
| **Absinthe** | `absinthe` | `+38%` | `1.65x` | Night Vision (75s), Speed II (45s) | **Entity Sense:** Grants Glowing (8s) to all living mobs within 18 blocks, Enderman stare audio, emerald vignette at `35%+` BAC |
| **Firebrand Brandy** | `firebrand_brandy` | `+31%` | `1.35x` | Fire Resistance (120s), Strength II (45s), Absorption II (45s) | **Blazing Aura:** Ignites nearby mobs within 4.5 blocks for 4s, but leaves drinker **Ethanol-Soaked** (6s) |
| **Phantom Gin** | `phantom_gin` | `+29%` | `1.30x` | Invisibility (55s), Speed II (55s), Jump Boost II (55s) | **Phantom Chill:** Grants Slow Falling (15s), phantom swoop sound, and `-2.5` food exhaustion |
| **Sunfire Tequila** | `sunfire_tequila` | `+34%` | `1.40x` | Strength II (50s), Speed II (50s), Haste II (50s) | **Desert Heat:** Forward burst leap, applies Glowing (12s) and Hunger (20s) |

### 3.3 Mixed Cocktails (Cocktail Shaker Required — Output at `Aged` Quality)

| Cocktail | ID | BAC | Strain Factor | Buffs (at Fresh base) | How to Mix / Notes |
|---|---|---|---|---|---|
| **Molten Mule** | `molten_mule` | `+30%` | `1.30x` | Fire Resistance (90s), Strength II (50s) | Bourbon + Rum, OR any 2 different drinks + **Blaze Powder** |
| **Kraken's Depth** | `krakens_depth` | `+28%` | `1.20x` | Conduit Power (90s), Dolphin's Grace (90s), Resistance I (60s) | Rum + Vodka/Gin, OR any 2 different drinks + **Prismarine Shard** (clumsy on dry land) |
| **Valkyrie's Kiss** | `valkyries_kiss` | `+26%` | `1.15x` | Jump Boost III (60s), Slow Falling (75s), Speed II (60s), Regen I (30s) | Golden Sake + Mead, Phantom Gin + Cider, OR any 2 different drinks + **Feather** |
| **Amber Sunrise** | `amber_sunrise` | `+24%` | `1.05x` | Regeneration II (25s), Speed II (55s), Absorption II (55s) | Mead + Cider, Stout + Cider, OR any 2 different drinks + **Honey Bottle / Glow Berries / Sweet Berries** |
| **Velvet Fang** | `velvet_fang` | `+34%` | `1.45x` | Night Vision (90s), Strength II (45s), Speed II (45s) | Red Wine + Absinthe, OR Red Wine + Frostbite Vodka (includes 18-block Entity Sense) |
| **Gut-Rot** | `gut_rot` | `+42%` | `2.20x` | *None* | Mixing 2 identical drinks or an incompatible un-garnished pair; inflicts **Nausea II** (15s), **Hunger II** (15s), and `+9.0` extra Liver Strain |

### 3.4 Tier 3 — Planar Spirits & Boss Trophy (Machines Required)

| Drink | ID | BAC | Strain Factor | Buffs | Drawbacks / Special Mechanics |
|---|---|---|---|---|---|
| **Nectar of the Vat** | `nectar_of_the_vat` | `+28%` | `1.10x` | Resistance II (65s), Fire Resistance (90s), Slow Falling (45s) | Fermented from **Planar Yeast** in a Fermentation Barrel |
| **190-Proof Voidshine** | `voidshine` | `+55%` | `2.00x` | Strength III (30s), Haste III (30s), Speed II (30s) | Distilled from **Ether-Yeast Crystal** in a Copper Still; `+16%` Liver Strain, 60s Hangover, Darkness (5s), **Blackout Rift** trap |
| **Astral Ambrosia** | `astral_ambrosia` | `+40%` | `1.55x` | Resistance II (90s), Regen II (35s), Absorption III (90s), Luck III (120s), Night Vision (120s) | Distilled from **Nectar of the Vat** in a Copper Still; grants Slow Falling (45s) + amethyst chime burst |
| **The Eternal Tankard** | `eternal_tankard` | `+10%` | *N/A* | Resistance I (40s), Regeneration I (20s) | Boss trophy dropped by *The Cask Warden*; never consumed, `30s` cooldown |

---

## 4. Aging Quality System

Stored via `spirits_and_stills:drink_quality` (`DataComponentType<DrinkQuality>`).

| Quality Tier | Color | Buff Duration Multiplier | Liver Strain Multiplier | Normal Barrel Time | Cellar Barrel Time (`2x`) |
|---|---|---|---|---|---|
| **Fresh** | Gray | `1.00x` | `1.00x` | `20s` (or `10s` from Mash) | `10s` (or `5s` from Mash) |
| **Aged** | Gold | `1.35x` | `0.85x` | `60s` total | `30s` total |
| **Vintage** | Aqua | `1.75x` | `0.70x` | `120s` total | `60s` total |
| **Cellar Reserve** | Light Purple | `2.10x` | `0.55x` | *Locked (requires roof)* | `90s` total (`180s` base ticks) |

---

## 5. Crops, Machines & Tavern Blocks

### 5.1 Crops & Mashes
- **Barley** (`barley_crop` / `barley_seeds` → `barley`): Ferments into *Stout Ale* or crushes into *Crushed Barley Mash*.
- **Hops** (`hops_crop` / `hops_seeds` → `hops`): Ferments into *Spiced Mead*.
- **Wine Grapes** (`grape_crop` / `grape_seeds` → `wine_grapes`): Ferments into *Red Wine* or crushes into *Crushed Grape Must*.
- *(Seeds are craftable from vanilla crops—see [Recipes](#112-complete-crafting-recipes)—and mature stage-7 crops drop 1 produce + 1–3 seeds.)*

### 5.2 Crushing Tub (`crushing_tub`)
1. Right-click with up to **4** `barley` / `wheat`, `wine_grapes` / `sweet_berries`, or `apple`.
2. **Jump onto the tub 3 times** (`fallDistance >= 0.35`) to stomp contents with squish audio and splash particles.
3. Right-click to collect *Crushed Barley Mash*, *Crushed Grape Must*, or *Crushed Apple Must*—inserting these into a Fermentation Barrel starts fermentation at **50% progress**!

### 5.3 Fermentation Barrel (`fermentation_barrel`)
- **Ferment New Drinks:** Right-click with `barley` / `barley_mash` / `wheat` → *Stout Ale*; `hops` / `honey_bottle` → *Spiced Mead*; `wine_grapes` / `grape_must` / `sweet_berries` → *Red Wine*; `apple` / `apple_must` → *Hard Cider*; `beetroot` / `brown_mushroom` → *Dwarven Porter*; `sugar_cane` / `bamboo` → *Golden Sake*; `planar_yeast` → *Nectar of the Vat*.
- **Age Existing Bottles:** Right-click with any bottled alcohol below *Cellar Reserve* to continue aging it to higher tiers (no extra Glass Bottle needed on collection).
- **Cellar Bonus:** Any solid block above the barrel (`!level.canSeeSky(pos.above())`) doubles aging speed (`2x`) and unlocks **Cellar Reserve**.
- **Visuals:** Bubble particles while fermenting, green/gold sparkles when *Vintage* or *Cellar Reserve* is reached. Right-click with a **Glass Bottle** (or Sneak + Click) to bottle early, or wait for maximum quality.

### 5.4 Copper Still (`copper_still`)
- **Fuel:** Feed `coal` / `charcoal` (`30s` heat) or `pure_ethanol` (`60s` heat).
- **Lit State:** Block updates to `lit=true` (emitting light level `13` and campfire smoke particles) while actively distilling.
- **Distillation (`15s` per batch — only source of Tier 2 & distilled Tier 3 spirits):**
  - `stout_ale` → **Bourbon Whiskey**
  - `hard_cider` → **Frostbite Vodka**
  - `spiced_mead` → **Spiced Rum**
  - `red_wine` → **Absinthe**
  - `dwarven_porter` → **Firebrand Brandy**
  - `golden_sake` → **Phantom Gin**
  - `minecraft:cactus` → **Sunfire Tequila**
  - `barley` or `minecraft:sugar` → **Pure Ethanol** (`pure_ethanol`)
  - `nectar_of_the_vat` → **Astral Ambrosia**
  - `ether_yeast_crystal` → **190-Proof Voidshine** (`voidshine`)

### 5.5 Cocktail Shaker (`cocktail_shaker`)
- Insert **2 alcoholic drinks**, optionally add a garnish (**Blaze Powder** → *Molten Mule*, **Prismarine Shard** → *Kraken's Depth*, **Feather** → *Valkyrie's Kiss*, **Honey Bottle / Glow Berries / Sweet Berries** → *Amber Sunrise*), and click empty-handed to shake and receive an **Aged** cocktail!

### 5.6 Bottle Rack (`bottle_rack`) & Cheers
- **Bottle Rack:** Stores up to **4** alcoholic bottles with their exact `DrinkQuality` preserved (`facing` + `bottles=0..4` blockstates).
- **Cheers / Clink:** In multiplayer, right-click another player while both of you hold an alcoholic drink to clink bottles (glass chime + heart particles) and grant both **Good Company** (60s, `-50%` Liver Strain).

---

## 6. Recovery Items, Tavern Foods, Combat & Boss Trophies

| Item | ID | Function & Exact Effects |
|---|---|---|
| **Herbal Detox Tea** | `detox_tea` | `-25%` BAC, trims Hangover by `60%`, resets binge counter, grants **Detoxifying** (60s, `3x` natural BAC clearance) to prevent further permanent strain (also eases strain by `-15%` if `permanentHeartLoss` is `false`). Returns Glass Bottle. |
| **Activated Charcoal Tonic** | `charcoal_tonic` | `-35%` BAC, immediately cures **Alcohol Poisoning**, resets binge counter, inflicts brief Nausea (4s). Returns Glass Bottle. |
| **Elixir of Renewal** | `elixir_of_renewal` | Crafted from **Cask Warden's Heart**: completely reverses ALL permanent Liver Strain & restores all lost Max Hearts, clears acute BAC/Hangover/Poisoning/Cirrhosis/Tipsy, heals to full HP, and grants **Detox** (60s) + **Regeneration II** (10s). Returns Glass Bottle. |
| **Vanilla Water Bottle** | `minecraft:potion` (`water`) | Reduces Hangover by `20s` and trims `-4%` BAC. |
| **Copper Breathalyzer** | `breathalyzer` | **Hold in either hand** to reveal the detailed Alcohol Status HUD panel; right-click (1s cooldown) to print exact BAC %, Stage, Liver Strain %, Permanent Hearts Lost, Hangover seconds, and Staggered Damage pool. |
| **Sobriety Totem** | `sobriety_totem` | Consumed on use: `-40%` BAC, cures Hangover & Alcohol Poisoning, and teleports you back from *The Fermentia* to your saved Overworld return point. |
| **Brewer's Ledger** | `brewers_ledger` | Opens the 5-page in-game reference manual GUI. |
| **Tavern Pretzel** | `tavern_pretzel` | Food (`5` nutrition, `3.0` sat) + **Full Stomach** (`150s`). |
| **Aged Cheese Wedge** | `aged_cheese` | Food (`6` nutrition, `4.2` sat) + **Full Stomach** (`180s`). |
| **Greasy Tavern Stew** | `greasy_stew` | Food (`8` nutrition, `6.4` sat, returns Bowl) + **Full Stomach** (`240s`). |
| **Molotov Proof Bomb** | `molotov_cocktail` | Throwable flask (`16` stack, 0.75s cooldown): shatters into ground fire patches, deals `4.0` fire damage, ignites for `5s`, and inflicts **Ethanol-Soaked** (`12s`) + **Tipsy II** (`10s`) in a `3.5`-block radius. |
| **Ethanol Igniter** | `ethanol_igniter` | `64` durability tool: **(1)** Lights *Charred Barrel Staves* portals; **(2)** Detonates *Alcohol Vapor* blocks; **(3)** Right-clicking air at `30%+` BAC breathes a `5.5`-block cone of fire (`4.5` fire dmg + `4s` burn, costs `-10%` BAC & `2` durability). |
| **Alchemist's Liver Charm** | `liver_charm` | Boss drop: passively cuts Liver Strain gain by `40%` while anywhere in your inventory. |
| **Cask Warden's Heart** | `cask_warden_heart` | Guaranteed boss drop from *The Cask Warden*: key ingredient used to craft the **Elixir of Renewal**. |
| **The Eternal Tankard** | `eternal_tankard` | Boss drop: reusable drink (`30s` cooldown) granting Resistance I (40s), Regeneration I (20s), and `+10%` BAC. |

---

## 7. Status Effects & Inventory Icons

All 9 custom `MobEffect`s include custom `18x18` inventory status icons (`assets/spirits_and_stills/textures/mob_effect/<id>.png`).

| Effect | ID | Category | Icon | Behavior |
|---|---|---|---|---|
| **Tipsy** | `tipsy` | Neutral | Mug | Intoxication indicator (`I` at `25%+`, `II` at `50%+`, `III` at `65%+` BAC). |
| **Hangover** | `hangover` | Harmful | Dizzy Face | `-25%` mining speed, `-15%` attack damage, sunlight Blindness/Slowness outdoors. |
| **Alcohol Poisoning** | `alcohol_poisoning` | Harmful | Crimson Drop | `1.0 HP` magic damage every 40 ticks; lethal past 1 HP at `90%+` BAC (`amp 1`). |
| **Liver Strain** | `cirrhosis` | Harmful | Pale Heart | Synced indicator when Liver Strain `>= 25%` (`amp 1` at `75%+`); Milk Buckets cannot remove the heart penalty. |
| **Detoxifying** | `detox` | Beneficial | Mint Leaf | Triples (`3x`) acute BAC clearance rate (also triples natural Liver Strain recovery only when `permanentHeartLoss: false`; does not reverse permanent heart loss). |
| **Liquid Courage** | `liquid_courage` | Beneficial | Amber Sword | Delays `35%` of incoming combat damage into the staggered damage pool. |
| **Full Stomach** | `full_stomach` | Beneficial | Pretzel/Bowl | Reduces BAC gain and Liver Strain gain from drinks by `35%`. |
| **Good Company** | `good_company` | Beneficial | Clinking Mugs | Cuts Liver Strain gain from drinks by `50%` (from multiplayer Cheers). |
| **Ethanol-Soaked** | `ethanol_soaked` | Harmful | Flame Drop | Causes entity to take `2.0x` fire damage (`DamageTypeTags.IS_FIRE`). |

---

## 8. The Fermentia Dimension & Liquid Alcohol Fluid

**Dimension ID:** `spirits_and_stills:fermentia` · **Coordinate Scale:** `4.0`

### 8.1 Zero-Water World, Dark Twilight Atmosphere & Liquid Alcohol Fluid
- **Water Evaporates:** `dimension_type/fermentia.json` sets `"minecraft:gameplay/water_evaporates": true`—vanilla water cannot exist in *The Fermentia*.
- **Moody Twilight Palette:** Fixed twilight sky (`has_fixed_time: true`, `ambient_light: 0.04`, `sky_light_factor: 0.25`) with deep indigo-plum sky (`#1a0e22`) and thick dark fog (`#1c1020`, `12`–`92` blocks) over desaturated wine-plum terrain and dark smoky-ruby **Liquid Alcohol**.
- **Real Liquid Alcohol (`spirits_and_stills:liquid_alcohol`):** `noise_settings/fermentia.json` sets `"default_fluid": "spirits_and_stills:liquid_alcohol"`.
  - **Physics:** Swimmable, boatable, sprintable, and drownable (`EntityFluidInteractionRegistry` on `#spirits_and_stills:liquid_alcohol`).
  - **Hazards:** Stepping or swimming in Liquid Alcohol applies **Ethanol-Soaked** (6s) and adds `+1.0%` to `+1.5%` BAC every `10–20` ticks. Adjacent Fire, Soul Fire, or Lava ignites flames above the liquid surface!
  - **Bucket:** Scoopable with an empty bucket into a **Liquid Alcohol Bucket** (`liquid_alcohol_bucket`).

### 8.2 Entering & Leaving *The Fermentia* (Voluntary vs. Blackout Trapped)
1. **Intentional Portal (Free Exit):** Build a closed rectangular frame of **Charred Barrel Staves** (interior `2x3` up to `8x8`, corners optional) and ignite the inside with an **Ethanol Igniter**. Arrival searches outward for solid, standable ground and embeds a matching return portal flush in the terrain (only generating a small natural island if no land is nearby)—players who enter at will can walk back through any `fermentia_portal` or use a **Sobriety Totem** to leave freely anytime.
2. **Blackout Rift (Trapped Until Boss Defeat):** Reach `95%+` BAC or drink **190-Proof Voidshine** to warp directly into *The Fermentia* (your Overworld location is saved in `BLACKOUT_RETURN` with `trapped_by_blackout = true`). While trapped by a Blackout Rift, **Fermentia Portals and Sobriety Totems refuse to let you escape**. To break the seal and escape:
   - Defeat **The Cask Warden** inside *The Fermentia* (unlocks all trapped players and opens a return portal nearby), **or**
   - Drink an **Elixir of Renewal** (also clears the Blackout trap), or die (respawn clears `trapped_by_blackout`, while permanent Liver Strain persists), or use `/alcohol dimension` / `/alcohol reset` (op).

### 8.3 Biomes, Resources & Environmental Hazards

| Biome | ID | Surface Block | Flora & Worldgen Features | Hazards & Rewards |
|---|---|---|---|---|
| **Amber Sea** | `amber_sea` | `amber_turf` | *Amber Oak* trees (`amber_oak_log` / `amber_oak_leaves`), Ether-Yeast Ore | Wide oceans of Liquid Alcohol; wading raises BAC & soaks you in ethanol |
| **Crimson Vineyard** | `crimson_vineyard` | `vineyard_soil` | *Crimson Vine* trees (`crimson_vine_log` / `crimson_vine_leaves`), Sweet Berry patches, *Cask Altars* | Rich crimson foliage & boss summoning altars |
| **Distillery Spires** | `distillery_spires` | `copper_basalt` | Volatile *Alcohol Vapor* vents, *Cask Altars*, rich Ether-Yeast Ore | Touching **Alcohol Vapor** raises BAC; hitting it with Fire, Flint & Steel, or Ethanol Igniter detonates a `2.2`-power explosion |
| **Hangover Badlands** | `hangover_badlands` | `chalk_salt` | *Detox Springs* (`detox_spring_block`), Ether-Yeast Ore | Standing in the biome without **Detox** drains hunger (`0.25/s`); standing on a **Detox Spring** clears `-3%/s` acute BAC and grants **Detox** (10s) to halt new strain (under default `permanentHeartLoss: true`, it does **not** reverse permanently lost hearts; when `false`, it also heals `-1.5%/s` Liver Strain) |

- **Underground Stone & Ore:** Terrain stone is **Fermented Stone** (`fermented_stone`); mining glowing **Ether-Yeast Ore** (`ether_yeast_ore`, light 9) drops **Ether-Yeast Crystals** (`ether_yeast_crystal`).

---

## 9. Entities, Boss Fight & Brewmaster Villager

### 9.1 Dimension Mobs
- **Ferment Slime** (`ferment_slime`): Fully custom modeled hopping yeast blob with bubbling, squash-and-stretch animation and simple ground melee AI. Spawns in *The Fermentia*; melee hits inflict **Tipsy** (8s) and `+8%` BAC. Drops `1–2` **Planar Yeast** (`planar_yeast`).
- **Spirit Wraith** (`spirit_wraith`): Fully custom modeled free-flying spirit with a tattered robe, glowing core, and trailing tendrils; uses flying navigation and melee pursuit rather than vanilla Vex charge AI. Fire-immune; melee hits inflict **Nausea** (5s) and `+10%` BAC. Drops `1–2` **Distilled Essence** (`distilled_essence`).

### 9.2 Boss — The Cask Warden (`cask_warden`)
- **Summoning:** Right-click a **Cask Altar** (`cask_altar`) in *The Fermentia* with an **Ether-Yeast Crystal** or **190-Proof Voidshine** (or run `/alcohol boss`).
- **Stats:** `280.0 HP`, `14.0` attack damage, `0.9` knockback resistance, `200 XP`, color-shifting Boss Bar.
- **4-Form Alcohol Hallucination Shapeshifting:** Every `8–12s` (faster below `45% HP`), the boss glitches with portal particles and flickers rapidly between 4 terrifying hallucination forms—each a distinct part-group of the boss's custom model (colossus frame, floating wither heads, dragon wings/tail, or warden hood/tendrils) with its own attack suite:
  - **Form 0 — Cask Colossus (Golem, Yellow Bar):** Heavy melee slam (`+15%` BAC & **Tipsy III**) + vents **Alcohol Vapor** blocks nearby (ignite with Flint & Steel, Fire, or Ethanol Igniter to blast the boss!).
  - **Form 1 — Wither Delirium (Wither, Purple Bar):** Levitates above targets firing **Wither Skulls** (`Wither` & `Darkness` aura pulses).
  - **Form 2 — Dragon Delirium (Ender Dragon, Red Bar):** Aggressive aerial swoops hurling **Molotov Proof Bombs** and lingering Dragon-Breath clouds (`Tipsy III` + `Alcohol Poisoning`).
  - **Form 3 — Warden Delirium (The Warden, Blue Bar):** Grounded sculk stalker pulsing **Darkness** + heartbeat audio and charging a telegraphed armor-piercing **Sonic Boom** beam (`10.0` sonic damage + heavy knockback + `+10%` BAC).
- **Guaranteed Boss Drops:** **Alchemist's Liver Charm** (`liver_charm`), **Cask Warden's Heart** (`cask_warden_heart`), **The Eternal Tankard** (`eternal_tankard`), and `2–4` **Ether-Yeast Crystals**.

### 9.3 Brewmaster Villager (`spirits_and_stills:brewmaster`)
- **Job Site Block:** **Fermentation Barrel** (`brewmaster_poi`).

| Level | Trades (`Wants` → `Gives`) | Max Uses | XP |
|---|---|---|---|
| **1 (Novice)** | `12x` Barley → `1x` Emerald · `1x` Emerald → `4x` Barley Seeds · `2x` Emerald → `3x` Tavern Pretzel | 16 / 12 / 12 | 2 / 2 / 3 |
| **2 (Apprentice)** | `10x` Wine Grapes → `1x` Emerald · `3x` Emerald → `2x` Aged Cheese · `4x` Emerald → `1x` Stout Ale | 16 / 12 / 10 | 5 / 5 / 6 |
| **3 (Journeyman)** | `2x` Red Wine → `3x` Emerald · `5x` Emerald → `1x` Herbal Detox Tea · `4x` Emerald → `1x` Bottle Rack | 10 / 8 / 8 | 10 |
| **4 (Expert)** | `7x` Emerald → `1x` Bourbon Whiskey · `4x` Emerald → `1x` Greasy Tavern Stew | 6 / 8 | 15 |
| **5 (Master)** | `3x` Emerald → `1x` Brewer's Ledger · `18x` Emerald → `1x` Sobriety Totem | 6 / 4 | 20 / 25 |

---

## 10. HUD, Visuals, Audio & Accessibility

- **Breathalyzer-Gated HUD Side Panel** ([AlcoholHudOverlay.java](src/client/java/com/spiritsandstills/client/AlcoholHudOverlay.java)):
  - Anchored immediately right of the vanilla hotbar (falls back to top-left on narrow GUI scales).
  - **Stays hidden by default** to avoid distracting clutter—only appears while **holding the Copper Breathalyzer** in either hand (or permanently if `alwaysShowHud: true`).
  - Shows **Alcohol % + Stage** with threshold ticks (`25 / 50 / 80 / 95%`), plain-English effect summary, **Liver Strain % + PERMANENT Max HP loss** with threshold ticks (`25 / 50 / 75 / 90%`), active conditions (*Hangover*, *Delayed Dmg*, *Detox*, *Tolerance*), and a **Next Sip** BAC preview when holding a drink in the other hand.
- **Health Bar Badge:** Displays a minimal red `-N♥` badge immediately left of the vanilla health bar whenever max hearts are locked.
- **Screen Vignette, Camera Sway & Client Chaos:** Peripheral amber/crimson/emerald (Absinthe) vignette strips at `25%+` BAC, very subtle sinusoidal roll/pitch sway (`25%+`, `0.25°–0.8°` roll) in [GameRendererMixin.java](src/client/java/com/spiritsandstills/client/mixin/GameRendererMixin.java), and gentle dizzy look drift (`50%+` BAC) + random hotbar slot slips (`65%+` BAC) in [DrunkChaosClientHandler.java](src/client/java/com/spiritsandstills/client/DrunkChaosClientHandler.java).
- **Audio & Chat:** Heartbeat thump every 2s at `80%+` BAC; playful chat slurring (`s` → `sh` at `50%+`, occasional `*hic*` at `70%+` BAC).
- **Accessibility:** Setting `"reducedMotion": true` disables camera sway, dizzy look drift, and keeps vignette opacity static.

---

## 11. Advancements, Recipes, Commands & Configuration

### 11.1 Advancements (8 Total)
- `root` (*Spirits & Stills*) — Craft/obtain a Fermentation Barrel.
  - `first_sip` (*First Pour*) — Drink a Stout Ale.
    - `clean_living` (*Sobering Up*) — Drink Herbal Detox Tea.
  - `mixologist` (*Master Mixologist*) — Craft a Cocktail Shaker.
  - `master_distiller` (*Copper & Fire*) — Craft a Copper Still.
    - `enter_fermentia` (*Through the Vat*) — Enter `spirits_and_stills:fermentia`.
      - `planar_proof` (*190-Proof Madness*, Challenge) — Obtain 190-Proof Voidshine.
      - `cask_warden_slain` (*Last Call*, Challenge) — Defeat The Cask Warden.

### 11.2 Complete Crafting Recipes (24 Total)

*(Tier 2 & Tier 3 spirits, aged drinks, and cocktails must be produced via **Fermentation Barrels**, **Copper Stills**, and **Cocktail Shakers**—only the 4 base Tier 1 Fresh brews have crafting-table entry recipes.)*

| Output | Ingredients / Pattern |
|---|---|
| **Fermentation Barrel** | Shaped: `Oak Planks` + `Iron Ingot` (`PIP` / `P P` / `PIP`) |
| **Copper Still** | Shaped: `Copper Ingot` + `Glass Bottle` + `Furnace` (` C ` / `CGC` / `CFC`) |
| **Crushing Tub** | Shaped: `Oak Planks` + `Iron Ingot` (`P P` / `P P` / `III`) |
| **Cocktail Shaker** | Shaped: `Copper Ingot` + `Glass Bottle` (` C ` / `CGC` / ` C `) |
| **Bottle Rack** | Shaped: `Oak Planks` + `Stick` (`PPP` / `S S` / `PPP`) |
| **Charred Barrel Staves (`x4`)** | Shaped: `Oak Log` + `Charcoal` (`LCL` / `CLC` / `LCL`) |
| **Copper Breathalyzer** | Shaped: `Glass Bottle` + `Copper Ingot` + `Amethyst Shard` (` G ` / `CAC` / ` C `) |
| **Brewer's Ledger** | Shapeless: `Book` + `Glass Bottle` + `Wheat` |
| **Ethanol Igniter** | Shapeless: `Flint and Steel` + `Pure Ethanol` |
| **Sobriety Totem** | Shaped: `Gold Ingot` + `Emerald` + `Herbal Detox Tea` (` G ` / `EDE` / ` G `) |
| **Molotov Proof Bomb (`x2`)** | Shapeless: `Pure Ethanol` + `String` + `Blaze Powder` |
| **Barley Seeds (`x2`)** | Shapeless: `Wheat Seeds` + `Wheat` |
| **Hops Seeds (`x2`)** | Shapeless: `Wheat Seeds` + `Sugar` |
| **Grape Seeds (`x2`)** | Shapeless: `Sweet Berries` + `Wheat Seeds` |
| **Tavern Pretzel (`x2`)** | Shaped: `Wheat` + `Sugar` (` W ` / `WSW` / ` W `) |
| **Aged Cheese (`x2`)** | Shapeless: `Milk Bucket` + `Sugar` |
| **Greasy Tavern Stew** | Shapeless: `Bowl` + `Cooked Beef` + `Baked Potato` |
| **Herbal Detox Tea** | Shapeless: `Glass Bottle` + `Dried Kelp` + `Sugar` + `Sweet Berries` |
| **Activated Charcoal Tonic** | Shapeless: `Glass Bottle` + `2x Charcoal` + `Sugar` |
| **Elixir of Renewal** | Shaped: `Golden Apple` + `2x Herbal Detox Tea` + `Cask Warden's Heart` + `Ether-Yeast Crystal` (` G ` / `DHD` / ` E `) |
| **Stout Ale** | Shapeless: `Glass Bottle` + `2x Wheat` + `Sugar` |
| **Spiced Mead** | Shapeless: `Honey Bottle` + `Sugar` + `Glow Berries` |
| **Red Wine** | Shapeless: `Glass Bottle` + `2x Sweet Berries` + `Sugar` |
| **Hard Cider** | Shapeless: `Glass Bottle` + `2x Apple` + `Sugar` |

*(Distilled Tier 2 spirits, planar Tier 3 spirits, and mixed cocktails are crafted exclusively through the **Copper Still**, **Fermentation Barrel**, and **Cocktail Shaker**.)*

### 11.3 Commands

| Command | Permission | Action |
|---|---|---|
| `/alcohol status` | All Players | Prints BAC %, Stage, Liver Strain %, Hearts Lost, Hangover seconds, and Staggered Damage pool. |
| `/alcohol set bac <0..100>` | Gamemaster (OP 2) | Sets acute BAC immediately. |
| `/alcohol set strain <0..100>` | Gamemaster (OP 2) | Sets Liver Strain and updates max-health penalty immediately. |
| `/alcohol dimension` | Gamemaster (OP 2) | Teleports between Overworld and *The Fermentia*. |
| `/alcohol boss` | Gamemaster (OP 2) | Summons *The Cask Warden* nearby. |
| `/alcohol reset` | Gamemaster (OP 2) | Clears all alcohol state, effects, and restores full max hearts. |

### 11.4 Configuration (`config/spirits_and_stills.json`)

```json
{
  "reducedMotion": false,
  "enableChatSlurring": true,
  "alwaysShowHud": false,
  "permanentHeartLoss": true,
  "minMaxHealth": 6.0,
  "bacDecayPerSecond": 0.25,
  "strainDecayPerSecondWhenSober": 0.0,
  "retainStrainOnDeath": true
}
```

- `minMaxHealth` is clamped to `[2.0, 20.0]`.
- `bacDecayPerSecond` has a minimum of `0.01`.
- `strainDecayPerSecondWhenSober` has a minimum of `0.0`.

---

## 12. Technical Architecture (Minecraft 26.3 Fabric)

Built natively against Minecraft `26.3`'s unobfuscated Mojang-named artifacts (no Yarn mappings, no `remapJar`) with `splitEnvironmentSourceSets()` in `build.gradle`:

- **`src/main/java/com/spiritsandstills/`**
  - `SpiritsAndStillsMod.java` — Main entrypoint registering config, data components, effects, fluids, blocks, block entities, entities, villagers, attachments, items, tick manager, cheers handler, and commands.
  - `alcohol/` — `AlcoholProfile`, `DrinkQuality`, `PlayerAlcoholData`, `ReturnLocation`, `IntoxicationManager`, `CheersHandler`.
  - `block/` — `FermentationBarrelBlock/Entity`, `CopperStillBlock/Entity`, `CrushingTubBlock/Entity`, `CocktailShakerBlock/Entity`, `BottleRackBlock/Entity`, `AlcoholCropBlock`, `AlcoholPortalBlock`, `AlcoholVaporBlock`, `DetoxSpringBlock`, `CaskAltarBlock`, `LiquidAlcoholBlock`.
  - `fluid/` — `LiquidAlcoholFluid` (`Source` & `Flowing`).
  - `entity/` — `FermentSlimeEntity`, `SpiritWraithEntity`, `CaskWardenEntity`, `MolotovProjectileEntity`.
  - `dimension/` — `ModDimensions` (`TeleportTransition` + natural-terrain ground search, embedded return portal, and last-resort island construction).
  - `effect/` — `AlcoholStatusEffect`.
  - `item/` — `AlcoholDrinkItem`, `RecoveryDrinkItem`, `BreathalyzerItem`, `BrewersLedgerItem`, `EthanolIgniterItem`, `SobrietyTotemItem`, `MolotovItem`, `TavernFoodItem`, `LiverCharmItem`, `EternalTankardItem`.
  - `mixin/` — `LivingEntityMixin` (Bourbon staggered damage, Drunk fall fragility, `Ethanol-Soaked` 2x fire damage, Water Bottle hangover relief).
  - `registry/` — `ModAttachments`, `ModBlockEntities`, `ModBlocks`, `ModCommands`, `ModDataComponents`, `ModEffects`, `ModEntities`, `ModFluids`, `ModItems`, `ModVillagers`.
- **`src/client/java/com/spiritsandstills/client/`**
  - `SpiritsAndStillsClient.java` — Registers Breathalyzer HUD overlay, drunk chaos tick handler, chat slur hook, entity renderers (`FermentSlimeRenderer`, `SpiritWraithRenderer`, `CaskWardenRenderer` + `CaskWardenRenderState`, `ThrownItemRenderer`), `FluidRenderingRegistry`, and `BrewersLedgerScreen` opener.
  - `AlcoholHudOverlay.java`, `DrunkChaosClientHandler.java`, `ChatSlurHandler.java`, `screen/BrewersLedgerScreen.java`, `mixin/GameRendererMixin.java`.
- **`src/main/resources/`**
  - `assets/spirits_and_stills/` — `items/*.json` (26.3 item definitions), `models/{block,item}/*.json`, `blockstates/*.json`, `textures/{item,block,entity,mob_effect}/*.png`, `lang/en_us.json`.
  - `data/spirits_and_stills/` — `dimension/`, `dimension_type/`, `worldgen/{biome,feature,material_rule,noise_settings,placed_feature}/`, `tags/fluid/`, `tags/villager_trade/`, `trade_set/`, `villager_trade/`, `loot_table/`, `advancement/`, `recipe/`.


# Spirits and Stills

**Spirits and Stills** (`spirits_and_stills`) is a comprehensive brewing, intoxication, tavern roleplay, and dimension mod for **Minecraft 26.3** built on **Fabric** (Java 25).

It pairs tactile multi-stage brewing and tavern gameplay with real physiological consequences—including Blood Alcohol Content (BAC) thresholds, binge tolerance, hangovers, chronic liver strain that reduces maximum hearts, a water-free Alcohol Dimension (**The Fermentia**) filled with **Liquid Alcohol**, and **The Cask Warden** boss.

---

## Requirements

| Component | Version |
|---|---|
| **Minecraft** | `26.3` |
| **Mod Loader** | Fabric Loader `>=0.20.1` |
| **Fabric API** | `0.169.0+26.3` |
| **Java** | OpenJDK `25` |

---

## Feature Highlights

- **22 Drinks Across 4 Categories:** 6 Tier 1 fermented brews (*Stout Ale*, *Spiced Mead*, *Red Wine*, *Hard Cider*, *Dwarven Porter*, *Golden Sake*), 7 Tier 2 distilled spirits (*Bourbon Whiskey*, *Frostbite Vodka*, *Spiced Rum*, *Absinthe*, *Firebrand Brandy*, *Phantom Gin*, *Sunfire Tequila*), 6 mixed cocktails (*Molten Mule*, *Kraken's Depth*, *Valkyrie's Kiss*, *Amber Sunrise*, *Velvet Fang*, *Gut-Rot*), 3 Tier 3 planar spirits (*Nectar of the Vat*, *190-Proof Voidshine*, *Astral Ambrosia*), plus the reusable boss trophy *The Eternal Tankard* (Tier 2/3 spirits require Fermentation Barrels, Copper Stills, and Cocktail Shakers—no crafting-table bypasses!).
- **Heavy Escalating Intoxication & Permanent Heart Loss:**
  - Drinking while already intoxicated compounds BAC (`1 + BAC / 65`) and Liver Strain (`1 + BAC / 55`).
  - Acute BAC (`0–100%`) escalates across unified thresholds (`AlcoholThresholds`): *Buzzed* (`1%+`) → *Tipsy I* (`25%+`, smooth sway up to `~5°`) → *Drunk / Tipsy II* (`50%+`, Slowness, gentle look drift, chat slurring, random stumbles/hops/swings/burps/phantom sounds) → *Heavily Drunk / Tipsy III* (`65%+`, Mining Fatigue, hotbar slips, butterfingers drops; `70%+` Nausea) → *Alcohol Poisoning* (`80%+`, lethal past 1 HP at `90%+`) → *Blackout Rift* (`95%+`).
  - Chronic **Liver Strain** causes **permanent** max-heart loss up to `-5` hearts (`6.0 HP` / 3-heart floor), persists across death, and cannot be cleared with Milk Buckets (configurable via `permanentHeartLoss`). Defeat **The Cask Warden** for the **Cask Warden's Heart** to craft an **Elixir of Renewal** and completely reverse all permanent damage.
  - Counterplay via *Herbal Detox Tea*, *Activated Charcoal Tonic*, vanilla *Water Bottles*, *Tavern Foods* (*Full Stomach*), multiplayer *Cheers* (*Good Company*), *Alchemist's Liver Charm*, and natural *Detox Springs* to clear acute BAC/Hangover/Poisoning and halt further permanent damage.
- **Tactile Brewing & Tavern Life:**
  - Grow **Barley**, **Hops**, and **Wine Grapes**; jump into a **Crushing Tub** to stomp crops into fast-fermenting mashes; age drinks in a **Fermentation Barrel** (*Fresh* → *Aged* → *Vintage* → *Cellar Reserve* with `2x` speed under a roof); distill in a glowing **Copper Still**; mix drinks in a **Cocktail Shaker**; store bottles on a **Bottle Rack**; and trade with **Brewmaster Villagers**.
- **Combat & Utility:**
  - Throw **Molotov Proof Bombs** (`Ethanol-Soaked` doubles incoming fire damage), breathe flames at `30%+` BAC with an **Ethanol Igniter**, measure stats with a **Copper Breathalyzer**, or read the 5-page **Brewer's Ledger** guidebook in-game.
- **The Fermentia (Dark Twilight Alcohol Dimension):**
  - **Zero Water & Moody Atmosphere:** Water evaporates (`water_evaporates: true`); all lakes and rivers generate as smoky-ruby **Liquid Alcohol** under fixed dark twilight skies (`ambient_light: 0.04`, indigo-plum sky/fog), swimmable, boatable, flammable, raising BAC and applying `Ethanol-Soaked`.
  - **4 Custom Biomes & 4-Form Hallucination Boss:** *Amber Sea*, *Crimson Vineyard*, *Distillery Spires*, and *Hangover Badlands*, featuring custom trees, *Ether-Yeast Ore*, explosive *Alcohol Vapor*, *Detox Springs*, fully custom-modeled *Ferment Slimes* and *Spirit Wraiths*, and **The Cask Warden**—a menacing shapeshifting boss whose single custom model morphs between **Cask Colossus**, **Wither Delirium**, **Dragon Delirium**, and **Warden Delirium** (Darkness + Sonic Boom). Enter at will with a portal to come and go freely; get pulled in by a **Blackout Rift** (`95%+` BAC / Voidshine) and portals & Sobriety Totems seal shut until you defeat **The Cask Warden**!
- **Non-Distracting Breathalyzer HUD & Status Icons:**
  - Detailed HUD status panel (Alcohol %, Permanent Liver Strain %, active conditions, Next-Sip preview) stays hidden until you hold a **Copper Breathalyzer** (or enable `alwaysShowHud`), leaving only a minimal `-N♥` badge near the hearts bar, peripheral vignettes, and `18x18` inventory status icons for all 9 custom effects.

---

## Installation (Players)

1. Install **Fabric Loader** (`0.20.1+`) for **Minecraft 26.3** using Java 25.
2. Download **Fabric API** (`0.169.0+26.3`).
3. Drop `spirits_and_stills-0.4.0.jar` and Fabric API into your `.minecraft/mods/` folder.

---

## Development & Quickstart Commands

```bash
# Optional if Java 25 is not your default JDK:
export JAVA_HOME=/path/to/jdk-25

# Build the mod jar (outputs build/libs/spirits_and_stills-0.4.0.jar)
./gradlew build

# Launch Minecraft 26.3 dev client
./gradlew runClient

# Launch headless Minecraft 26.3 dev server
./gradlew runServer --args="--nogui"
```

For full mechanics, exact numbers, recipes, villager trades, commands, configuration, and technical architecture, see **[DOCUMENTATION.md](./DOCUMENTATION.md)** and **[CHANGELOG.md](./CHANGELOG.md)**.

---

## Release Cycle & Automated Versioning

Releases follow **Semantic Versioning** (`MAJOR.MINOR.PATCH`) and run automatically on pushes to `main` via [release.yml](.github/workflows/release.yml) (or manually with **Run workflow** → `bump: auto | patch | minor | major`, `dry_run`, `prerelease`):

| Commit / Trigger | Version Bump | Example (`0.1.0` →) |
|---|---|---|
| Initial untagged release | `initial` | `0.1.0` (`v0.1.0`) |
| `fix:`, `perf:`, `docs:`, `chore:`, `refactor:` | **Patch** (`+0.0.1`) | `0.1.1` |
| `feat:` | **Minor** (`+0.1.0`) | `0.2.0` |
| `feat!:` / `fix!:` or `BREAKING CHANGE:` in commit body | **Major** (`+1.0.0`) | `1.0.0` |

Each release automatically updates `gradle.properties`, [CHANGELOG.md](./CHANGELOG.md), [README.md](./README.md), and [DOCUMENTATION.md](./DOCUMENTATION.md), verifies assets & builds with JDK 25, creates `chore(release): vX.Y.Z [skip ci]` + annotated tag `vX.Y.Z`, and publishes the GitHub Release with JARs and `SHA256SUMS.txt`.

```bash
# Preview the next release version & changelog locally without modifying files:
python3 scripts/release_version.py --bump auto --dry-run
```


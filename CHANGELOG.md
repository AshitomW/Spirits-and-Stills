# Changelog

All notable changes to **Spirits and Stills** are documented in this file.

The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and [Semantic Versioning](https://semver.org/).

## [Unreleased]

## [v0.4.2] - 2026-12-20

### Maintenance
- AI SLOP disclaimer (`f60ad29`)

## [v0.4.1] - 2026-12-13

### Fixed
- fix: reduce wobble (`51d0ca4`)

## [v0.4.0] - 2026-12-13

### Added & Improved
- feat(entity): give fermentia mobs custom models and ai (`3405ff9`)

### Fixed
- fix(alcohol): stop item duplication and soften drunk effects (`741ca3e`)
- fix(dimension): embed fermentia portals in natural terrain (`eba1099`)

### Maintenance
- docs: document portal, alcohol, and mob rework (`b09116e`)

### Fixed
- Portal arrivals now search for solid, standable ground and embed the return portal in the terrain instead of spawning a floating barrel-stave platform in the sky; a small natural island is only generated as a last resort.
- Drunk "butterfingers" now removes and drops exactly one real item from the hotbar, offhand, or inventory, fixing phantom/duplicate item drops.
- The Cask Warden no longer inherits Iron Golem targeting and will not attack hostile mobs.

### Changed
- Drunk actions are now rare flavor moments (`~2%`/s at 50% BAC up to `~7%`/s at 100%) with much gentler stumble/hop forces; butterfingers is `1.5%`/s (`3%` while Poisoning) and skips actively used items.
- Camera sway and dizzy look drift are roughly halved for a less nauseating experience.
- Ferment Slimes, Spirit Wraiths, and the Cask Warden now use fully custom models, textures, renderers, and distinct AI instead of vanilla re-skins.

## [v0.3.0] - 2026-12-05

### Added & Improved
- feat: unify AlcoholThresholds, enforce machine brewing for Tier 2-3, clarify detox, and add 8 new drinks (`4aa0fb7`)

## [v0.2.2] - 2026-12-05

### Fixed
- fix: tame tipsy camera wobble and trap blackout-rift players in The Fermentia (`a63c067`)

## [v0.2.1] - 2026-12-05

### Maintenance
- Create LICENSE (`67934b1`)

## [v0.2.0] - 2026-12-05

### Added & Improved
- feat: add Cask Warden's Heart drop and Elixir of Renewal to reverse permanent alcohol damage (`9b0d434`)

## [v0.1.0] - 2026-12-05

- Initial Minecraft `26.3` Fabric release baseline with 14+ alcoholic drinks, 4-tier aging quality, crops, Crushing Tub, Fermentation Barrel, Copper Still, Cocktail Shaker, Bottle Rack, Brewer's Ledger, Copper Breathalyzer HUD, permanent Liver Strain penalties, heavy escalating intoxication with random drunk actions, dark twilight *The Fermentia* alcohol dimension (zero water, Liquid Alcohol), and the 4-form shapeshifting **Cask Warden** boss.

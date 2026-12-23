# Changelog

## 2.1.4
- Added pale oak variants on 26.1.2 (oops)
- You can tuck chairs into tables now

## 2.1.3
- Add support for Minecraft 26.1.2 on Fabric and NeoForge
- Frost and cloth now only come off when sneaking and right-clicking with an empty hand

## 2.1.2
- Fix some blocks not being waterloggable
- Fix a duplication bug

## 2.1.1
- Fix bug with iris shaders

## 2.1.0
### Added
- **Minecraft 1.20.1 port** for Fabric and Forge (alongside 1.21.1 Fabric and NeoForge)
- **Bag of Frost** — right-click blocks to cover them in frost (with frosted edge outlines), right-click with an empty hand to scrape it off, plus a `/frost` command for builders
- **Cloths** in all 16 dye colors — lay cloths over blocks with automatic draping sides, and right-click with an empty hand to take them back
- **Placing items on tables and shelves** — display items directly on supported tables and shelves again
- **Entity-based Plushes** — Pig, Cow, and Cat Plushes can now be placed freely and rotated by sneak + right-clicking (previously placed plush blocks remain preserved in existing worlds)
- **Connected Wooden Tables** and standalone **Coffee Table** (previously placed large/industrial tables remain preserved as legacy blocks)
- **Oxidizing & Waxable Copper Ceiling Lamps** — Exposed, Weathered, Oxidized, and Waxed variants (wax with honeycomb, scrape or unwax with an axe)
- **All wood variants** for Sofas (all woods × 16 colors), Barriers, Blackboard Menus, Wall Clocks, and Trash Cans, with registry aliases for seamless migration of existing worlds
- **Two-step placement** with on-screen hints:
  - Extend **Curtains** and set **Table Lamp** height by looking around before clicking to confirm
  - Scroll while placing **Brooms**, **Rakes**, and **Floor Lamp Decorations** to choose their position or arm count
- **Reworked Creative Tab** — unified into a single Unusual Furniture tab with *Furniture*, *Building Blocks*, and *Props* category tabs and collapsible item groups

### Changed
- Frost and cloths now draw in the right place on Sable sub-levels (1.21.1)
- Updated cloth top textures and optimized mod textures/assets
- Improved cross-loader tag support for water buckets and mushrooms (including the Bag of Mushrooms recipe)

### Fixed
- Fixed opening or closing a creative tab group sometimes picking up an item, and preserved scroll position when toggling groups
- Fixed rotation, mirroring, waterlogging, and hitbox issues across curtains, sofas, benches, connected tables, coffee tables, toolboxes, brooms, table lamps, and floor lamp supports
- Fixed seat occupancy cleanup on chunk unload and improved dismount positioning
- Added proper build/interact/spectator permission checks for frost, cloths, plushes, table items, two-step placement, and copper waxing
- Fixed overlay cache cleanup on resource reload and disconnect, plus batched frost/cloth syncing for large builds
- Fixed NeoForge registry aliases resetting on disconnect and Forge/NeoForge startup registry-order crashes

## 2.0.7
- Properly fixed [#11](https://github.com/To0pa/Unusual-Furniture/issues/11)

## 2.0.6
- Fixed [#11](https://github.com/To0pa/Unusual-Furniture/issues/11)

## 2.0.5
- Fixed [#10](https://github.com/To0pa/Unusual-Furniture/issues/10)

## 2.0.4
- Add optional compat with Sable [Modrinth](https://modrinth.com/mod/sable) | [Curseforge](https://www.curseforge.com/minecraft/mc-mods/sable) so furniture can be sat on in moving sub-levels
- Update mod metadata
- Fix table lamps missing a collision box

## 2.0.3
- Add compat with offgrid [Modrinth](https://modrinth.com/mod/offgrid) | [Curseforge](https://www.curseforge.com/minecraft/mc-mods/offgrid)
- Add missing screw recipe
- Add screw to ingredient item group

## 2.0.2
- fix wall clock placement when up or down
- add recipes for plushes

## 2.0.1
- fix server deadlock during spawn chunk generation

## 2.0.0
- Complete mod rewrite

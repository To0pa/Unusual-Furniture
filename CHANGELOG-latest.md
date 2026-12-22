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

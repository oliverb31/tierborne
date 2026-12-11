# Tierborne implementation handoff report

This report describes the current uncommitted workspace state after the armor,
ore, raw-material, tool-progression, XP-progression, naming, and Orc Heart work.
It is intended as context for another ChatGPT or developer continuing the mod.

## Tierborne 1.1.21

- Reduced Fire Mage beam, cast, impact, fireball-core, and fireball-trail particle counts.
- Dungeon exhaustion is reduced to 40% of normal, while Berserkers no longer receive hunger-based natural regeneration at any time.
- Mage skill trees can zoom out to 35%; Arcane Study and Meteor Recovery routes were repositioned to remove overlaps.
- Dungeon invitation names now distinguish Orc Lush and Tartarus, and Party members display their Tierborne level and selected class/general subclasses.
- Ice mobs now award configurable Tierborne XP: 8 standard, 12 Ice Knight minions, and 40 for the Ice Knight.
- Arcane Bolt base damage doubled to 12. Hailstorm field damage doubled to 4 per second and both Hailpiercer size nodes now add 15%.
- Execute now charges in 2 seconds and deals 25% of maximum health (35% after its major damage upgrade), while retaining its low-health instant kill.
- Monk fist knockback was reduced to 15% of normal.
- Crossbowman now receives a Crossbow on unlock, gains 50% base Crossbow damage, and moves at 40% speed while drawing instead of vanilla's 20%.
- Fixed Longbow Handling so its charge-speed nodes actually shorten draw time, and narrowed Fully Charged damage variation from 1–4x to 3–4x.
- Flame Slash no longer destroys blocks. Magic Swordsman burn ticks now use the same non-aggro handling as Fire Mage burns.
- Doctor gains 20% base movement speed and a 1.25-block expanded teammate targeting volume for staff heals.
- Dungeon cleanup now returns all online party members to their saved pre-dungeon positions before removing dungeon entities or blocks.
- Berserker successful attacks, including projectile and other indirect attacks, now consistently trigger lifesteal and clear accumulated Bleed.

## Tierborne 1.1.20

- Reworked the Party screen with a clearer invitation area, online-player name
  shortcuts, Enter-to-invite, distinct member/readiness panels, and an invitation
  decline action that notifies both players.
- Non-raid Orcs now take a mandatory first movement step after spawning, covering
  both overworld and dungeon spawns without changing raid behaviour.
- Basic Lightning Mage Arcane Bolt uses a lighter caster-to-target particle beam
  and no longer creates the large overhead lightning-strike visual.
- Separated the crowded Mage subclass trees into five distant, independent
  attunement branches. Swordsman subclass routes no longer share their pre-class
  progression nodes, and all class/subclass nodes consistently use aqua borders.
- Dungeon durability protection now restores equipped armour and shields as well
  as weapons.
- Orc boss markers activate earlier, are processed first, and retry safely after
  a failed spawn instead of being permanently consumed.
- Killing the Orc Boss is now the Orc dungeon win condition. Completion XP and
  the applicable first-clear reward are granted once, followed by a 10-second
  countdown before the party is returned and the instance is cleaned.
- Fire Mage burn ticks preserve a mob's existing combat target, preventing damage
  over time from stealing aggression after another target has taken control.

## Tierborne 1.1.19

- Full reset now recreates the new-player state with three skill points and a
  fresh Leather armour set; class selection grants Stone rather than Wooden
  melee tools.
- Unified armour and tool tiers as Leather/Stone, Copper, Iron, Tier 4 branches,
  and Tier 5 branches. Chainmail was removed from live progression while its
  old template ID remains hidden for saved-world compatibility.
- Added Smithing Table upgrade paths for bows and Mage Staves through every
  material tier, including speed, looting/magic, damage, and durability branches.
- Fire Mage Arcane Bolt ignition now starts at one second and has two 0.5-second
  duration nodes.
- Added the three-point Bloodied Frenzy Berserker node: below half health while
  Berserk is active, it grants 20% all damage and 20% movement speed.
- Tier 4 armour material effects require Tierborne level 10; Tier 5 effects
  require level 20. Both thresholds are configurable and shown in tooltips.
- Orc dungeon chests guarantee an Iron template and have a separate 30% chance
  for an evenly distributed Silver, Uru, Steel, or Tungsten template.
- Dungeon crafting, smithing, and furnace tabs now open persistent remote menus,
  and weapon durability loss is restored while inside an active dungeon.
- Pillager Outpost spacing was reduced from 34 to 32 chunks.

## Tierborne 1.1.18

- Added the operator-only `/tierborne fullreset <player>` command for online players.
- A full reset returns Tierborne progression to level 1 with zero XP and the
  standard three starting skill points, removes the class, unlocked skills, alternate-attack selections, and
  one-time reward history, and restores movement preferences to their defaults.
- A full reset clears the player's inventory, equipped items, offhand, carried
  cursor item, Ender Chest, magic-item slot, and vanilla experience.
- The command reports success to the operator and tells the affected player who
  reset them. Party membership, advancements, and unrelated vanilla statistics
  are preserved.

## Tierborne 1.1.17

- Expanded every class tree that had not yet received the small-node treatment.
- Added a fourth minor, subclass-independent stat node to every class tree.
- Expanded Crossbowman, Longbowman, Elemental Archer, Monk, Champion, Duelist,
  Berserker, Executioner, Tank, Paladin, Fire Mage, Poison Mage, Lightning Mage,
  and Doctor progression with smaller damage, range, duration, handling, and
  cooldown upgrades.
- Added shared configurable values for minor ability percentage and time nodes.
- Changed large behavior upgrades such as extra projectiles and broad spell
  transformations to cost two skill points while minor upgrades remain one point.

## Tierborne 1.1.16

- Fixed Mob Finder outlines being cleared by normal entity synchronization.
- Mob Finder now keeps a bright aqua through-wall outline active and restores
  each mob's original glow and team state afterward.
- Added cross-shaped crafting recipes that duplicate material upgrade templates:
  four matching ingots around one template produce two templates.

## Tierborne 1.1.15

- Expanded the Ranger tree with small bow-damage, bow-firing-speed, movement,
  Backstep-damage, and Backstep-distance nodes.
- Split Backstep chaining across two nodes: the first adds a second use and the
  second adds a third use before cooldown.
- Added Updraft Backstep, which launches the Ranger upward while looking down.
- Replaced Visual Zoom with Mob Finder: a toggleable 30-block through-wall mob
  outline lasting up to 30 seconds with a 60-second cooldown. Aiming at an
  outlined mob displays its name near the crosshair.
- Alternate Attack 2 now defaults to the X key and remains configurable through
  Minecraft's Controls screen.

## Tierborne 1.1.14

- Expanded Arcane Bolt into four one-point damage nodes, four one-point range
  nodes, and four one-point cooldown nodes.
- Reduced Cryo Prison's base duration to 2 seconds and added three one-point
  0.5-second duration nodes.
- Moved Cryo Prison's radial shards behind the two-point Fracturing Prison
  node, with two later one-point shard-damage nodes.
- Removed knockback from Cryo Prison's initial hit.
- Split Hailpiercer progression into two triangle-size nodes, two Slowness
  strength nodes, and a two-point Hailstorm node that adds damaging snow.
- Added the five-point Versatile Combatant general node, a saved second
  alternate-attack selection, and a separate configurable keybind.
- Passive vanilla mobs stop awarding Tierborne XP once the killer reaches
  level 5.
- All class and general-subclass selection nodes cost two skill points.
- Multiplayer protocol version is 6 because progress synchronization now
  carries both alternate-attack selections.

## Project constraints

- Minecraft 1.19.2
- Forge 43.5.0
- Java 17 target
- Do not migrate to NeoForge/Fabric or use APIs from newer Minecraft versions.
- The working tree is intentionally dirty and contains all changes described
  below. Do not reset or discard it.

## Final material and tier decisions

Armor and tools use different tier numbering.

### Armor progression

| Armor tier | Materials |
| --- | --- |
| 1 | Leather |
| 2 | Copper |
| 3 | Chainmail |
| 4 | Silver, Uru, Steel, Tungsten |
| 5 | Mithril, Runic, Orichalcum, Adamantite |

The correction that applies everywhere is **Uru at the lower custom tier and
Runic at the higher custom tier**. Adamantite is the only accepted spelling;
all `Adamantium` text and helper names were removed or renamed.

### Tool progression

| Tool tier | Materials | Acquisition |
| --- | --- | --- |
| 1 | Wood | Vanilla crafting |
| 2 | Stone | Vanilla crafting |
| 3 | Copper | Vanilla tool shapes using copper ingots |
| 4 | Iron | Smithing upgrade from Copper using an Iron Upgrade Template |
| 5 | Silver, Uru, Steel, Tungsten | Smithing upgrade from the matching iron tool |
| 6 | Mithril, Runic, Orichalcum, Adamantite | Smithing upgrade from the corresponding tier-5 tool |

Strict tier-5 to tier-6 branches are:

- Silver -> Mithril
- Uru -> Runic
- Steel -> Orichalcum
- Tungsten -> Adamantite

Chainmail exists only as armor. The former custom chainmail tools were replaced
with vanilla iron tools. Saved item IDs for `chainmail_sword`,
`chainmail_pickaxe`, `chainmail_axe`, `chainmail_shovel`, and `chainmail_hoe`
are remapped to their vanilla iron equivalents by `LegacyToolMappings`.

Custom swords now follow their material's tool tier and upgrade path. Uru swords
provide innate Looting I and Runic swords provide innate Looting II, replacing
their mining-tool Fortune identity with its combat equivalent.

## Armor crafting and template cleanup

- Removed the generic `tier_2_armor_template` and `tier_3_armor_template` item
  registrations, models, localization, and loot references.
- Replaced their loot references with the real equivalent templates:
  `copper_upgrade_template` and `chainmail_upgrade_template`.
- Orc shamans, spearthrowers, warriors, dungeon chests, and the Orc boss now
  award the corresponding named template instead of a generic tier template.
- Restored vanilla leather armor recipes by deleting the data-pack overrides
  that disabled them.
- Added vanilla-shaped crafting recipes for all four copper armor pieces using
  copper ingots.
- Added vanilla-shaped crafting recipes for all four chainmail armor pieces
  using iron ingots. Iron armor remains disabled, so the iron-ingot armor shapes
  produce chainmail.
- The armor-upgrade screen now uses chainmail as its previous-equipment ghost
  example and is titled `Equipment Upgrade` because the same system handles
  tools.
- Existing named upgrade templates and compatible armor upgrade recipes remain.

## New overworld ores

Eight metals now have stone and deepslate ore blocks, block items, blockstates,
block models, item models, localization, loot tables, Forge ore tags, harvesting
tags, configured features, placed features, and an Overworld biome modifier:

- Common custom tier: Silver, Uru, Steel, Tungsten
- Rare custom tier: Mithril, Runic, Orichalcum, Adamantite

Every metal generates independently. The rarity is per metal rather than a
shared budget across the four metals in a tier.

### Common custom tier generation

Each of Silver, Uru, Steel, and Tungsten copies the Minecraft 1.19.2 diamond
generation profile:

- Seven small attempts per chunk, vein size 4, 50% air-exposure discard chance
- One size-12 attempt per nine chunks on average, 70% discard chance
- Four buried attempts per chunk, vein size 8, 100% discard chance
- Triangular height range equivalent to vanilla diamonds, increasingly common
  toward the bottom of the Overworld
- Requires an iron-level pickaxe

### Rare custom tier generation

Each of Mithril, Runic, Orichalcum, and Adamantite uses ancient-debris-style
scattered generation shifted into the Overworld:

- Main pass: size 3, Y -56 to -40, peak near Y -48
- Sparse pass: size 2, Y -56 to 16
- Both reject blocks touching air
- Requires a diamond or custom tier-5 pickaxe

Only newly generated chunks receive these ores.

## Raw ore and smelting system

Added these raw items:

- `raw_silver`
- `raw_uru`
- `raw_steel`
- `raw_tungsten`
- `raw_mithril`
- `raw_runic`
- `raw_orichalcum`
- `raw_adamantite`

Normal mining drops the matching raw material. Loot follows vanilla raw-iron
behavior: Fortune can increase drops, Silk Touch preserves the ore block, and
explosions apply normal drop decay.

For every metal:

- Raw material -> ingot in a furnace: 200 ticks, 1 XP
- Raw material -> ingot in a blast furnace: 100 ticks, 1 XP
- Stone ore block -> ingot in a furnace or blast furnace
- Deepslate ore block -> ingot in a furnace or blast furnace

The workspace contains 32 custom smelting/blasting recipe files for these eight
metals.

## Tool implementation

- Added `ModToolMaterial`, implementing Forge/Minecraft tool tiers and repair
  ingredients.
- Registered five tools for each custom material: sword, pickaxe, axe, shovel,
  and hoe. This produces 45 custom tools, including Copper.
- Copper tools use vanilla crafting shapes.
- Silver/Uru/Steel/Tungsten tools require the matching iron tool, matching
  upgrade template, and matching ingot in the equipment-upgrade smithing table.
- Mithril/Runic/Orichalcum/Adamantite require the correct corresponding tier-5
  tool, the matching tier-6 template, and matching ingot.
- Tool type must match through an upgrade: a pickaxe only upgrades to a pickaxe,
  for example.
- Smithing preserves arbitrary item NBT and proportional durability wear.
- Custom tools have zero enchantability. Uru and Runic swords provide innate
  Looting I and II without enchantment NBT.
- Repair ingredients are the material's own ingot; iron tools retain vanilla
  iron repair behavior.
- Gold, Diamond, and Netherite tool sets are outside the progression. Their
  recipes are disabled and the items are hidden and removed at runtime.

Current custom base stats are centralized in `RpgBalanceConfig`:

| Tool group | Durability | Mining speed | Attack-damage bonus |
| --- | ---: | ---: | ---: |
| Copper | 190 | 5.0 | 1.5 |
| Tier 5 | 1,561 | 8.0 | 3.0 |
| Tier 6 | 2,300 | 10.0 | 4.5 |

Models reuse vanilla tool silhouettes with the existing material ingot textures.
Recipe advancements were generated for the new crafting and smithing recipes.

## XP and level progression

The old health-based hostile-mob XP calculation, diminishing returns, and hard
level-30 cap were removed.

- Discovering a biome for the first time awards 20 Tierborne XP.
- Killing any vanilla `minecraft` mob awards a flat 5 Tierborne XP. Passive and
  hostile vanilla `Mob` entities are eligible; modded entity namespaces are not.
- Orc raid waves continue to award 20 Tierborne XP by default.
- Levels 1 through 10 require `100 * current level` XP.
- From level 11 onward, the requirement grows by 15% for every level and is
  rounded to the nearest whole XP using exact decimal half-up rounding.
- Examples: level 1 requires 100, level 10 requires 1,000, level 11 requires
  1,150, and level 12 requires 1,323.
- There is no designed hard level cap.

Progression XP and XP-to-next-level values changed from `int` to `long` in saved
data, client state, HUD/menu calculations, and the sync packet. Old integer NBT
saves still load. The network channel protocol version was increased from 2 to
3 because the sync packet wire format changed.

All tunable XP values are grouped in the per-world server config:

```toml
[progression.experience]
biomeDiscovery = 20
vanillaMobKill = 5
orcRaidWave = 20
linearPerLevel = 100
linearLevelCount = 10
growthPercentAfterLinearLevels = 15.0
```

The file is `<world>/serverconfig/tierborne-balance.toml`. The currently open
`run/saves/New World (47)/serverconfig/tierborne-balance.toml` still contains
the previous keys (`biomeDiscoveryExperience = 25` and
`orcRaidWaveExperience = 20`) because that world has not been loaded since the
spec changed. Forge will remove the obsolete keys and write the new section on
the next world load. Back up manual config edits before that migration if they
must be retained.

## Adamantite naming cleanup

- All registry IDs already use `adamantite` and remain unchanged.
- Changed every visible `Adamantium` name to `Adamantite`.
- Updated armor, ingot, upgrade-template, ore, raw-item, and tool localization.
- Renamed `tools/GenerateAdamantiumTextures.java` to
  `tools/GenerateAdamantiteTextures.java`, including its class name, preview
  filename, and preview title.
- Updated third-party asset notes without retaining the inconsistent spelling.
- A case-insensitive repository search outside build caches returns no
  `adamantium` occurrences.

## Orc Heart magic-item slot present in the same workspace

This is a separate feature in the same dirty working tree and should be
preserved while continuing the work:

- Orc Heart is no longer edible and no longer grants a timed Health Boost.
- It stacks to one and can be placed in a custom magic-item slot added to the
  vanilla inventory screen.
- While equipped it grants +4 maximum health, equal to two hearts.
- The item is persisted in player Forge data and survives normal inventory
  interaction.
- It drops separately on ordinary player death and respects the dungeon
  keep-inventory path.
- The client renders a bordered slot with an `M` placeholder when empty.
- An access transformer exposes `AbstractContainerMenu.addSlot` for the injected
  slot.
- Removed the obsolete Orc Heart duration and effect-level config values.

## Main implementation locations

- `src/main/java/com/ollie/tierborne/item/ModItems.java`: items, ore block items,
  raw materials, templates, and custom tools
- `src/main/java/com/ollie/tierborne/registry/ModBlocks.java`: 16 ore blocks
- `src/main/java/com/ollie/tierborne/item/ModToolMaterial.java`: tool stats,
  harvest tiers, and repair ingredients
- `src/main/java/com/ollie/tierborne/item/LegacyToolMappings.java`: old chainmail
  tool ID remapping
- `src/main/java/com/ollie/tierborne/progression/ProgressionRuntime.java`: biome,
  mob, and raid XP awards
- `src/main/java/com/ollie/tierborne/data/PlayerProgress.java`: unlimited
  progression formula and long XP persistence
- `src/main/java/com/ollie/tierborne/config/RpgBalanceConfig.java`: tool defaults
  and editable XP settings
- `src/main/java/com/ollie/tierborne/network/SyncProgressPacket.java`: long XP
  synchronization
- `src/main/java/com/ollie/tierborne/world/inventory/MagicItemInventory.java`:
  Orc Heart equipment storage and health modifier
- `src/main/resources/data/tierborne/worldgen`: configured and placed ore features
- `src/main/resources/data/tierborne/forge/biome_modifier`: Overworld ore injection
- `src/main/resources/data/tierborne/loot_tables/blocks`: raw-ore/Silk Touch drops
- `src/main/resources/data/tierborne/recipes`: armor, tool, smithing, smelting,
  and blasting recipes
- `src/main/resources/data/forge`: conventional ore and raw-material tags
- `src/main/resources/assets/tierborne`: localization, blockstates, and models

## Generators and documentation

Added or updated:

- `tools/generate_early_armor_recipes.py`
- `tools/generate_ore_resources.py`
- `tools/generate_tool_resources.py`
- `tools/inspect_ore_generation.py`
- `tools/validation/ToolProgressionValidation.java`
- `tools/validation/tools.init.gradle`
- `docs/crafting.md`
- `docs/ores.md`
- `docs/tools.md`

Regenerate checked-in resources through the matching generator when changing
their defaults; do not hand-edit only the generated JSON.

## Validation completed

The latest normal build completed successfully:

```text
.\gradlew.bat build
BUILD SUCCESSFUL
```

The isolated Forge dedicated-server validation also completed successfully:

```text
.\gradlew.bat -I tools\validation\tools.init.gradle runServer
PASS: 45 tools including 40 strict smithing upgrades; 12 early armor recipes;
16 ore drops and Silk Touch drops; 8 raw materials with smelting and blasting;
progression XP values, formula, save compatibility, and levels beyond 30.
```

Additional validation performed during implementation:

- A fresh Overworld using seed `20260906` generated 529 sampled chunks.
- Diamonds averaged 14.47 blocks/chunk.
- Each common custom metal averaged 13.78-14.38 blocks/chunk.
- Each rare custom metal averaged 1.69-1.72 blocks/chunk.
- Uru averaged 13.78 and Runic 1.70 after correcting their tiers.
- The client loaded the ore resources without model-loading errors.
- Direct visual inspection of the ore blocks was not completed because the
  window-capture tool reported Minecraft as minimized.

## Working-tree and continuation notes

- None of these changes are committed yet.
- Many new resource files are untracked; a continuation must include them when
  committing, especially worldgen, tags, recipes, advancements, models, and
  loot tables.
- The old generic armor-template models, disabled leather recipes, and old
  Adamantium-named texture generator are intentionally deleted.
- `tools/__pycache__` is generated Python cache output and should normally be
  excluded from a commit.
- Preserve unrelated existing work in the dirty tree and avoid broad resets.
- Run `.\gradlew.bat build` after any further code or resource changes.

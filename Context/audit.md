# Tierborne system audit

Tierborne combines class-based combat, equipment progression, instanced dungeons, and player-run kingdoms. The clearest connection between these systems is the Orc Dungeon boss clear. It unlocks Ruler, which lets a player found a kingdom. A later sponsored Orc run funds the first territorial upgrade.

## Scope and baseline

This audit covers the local Windows workspace as of 12 December 2026 in Australia/Sydney. The checked-out branch is `v1/kingdoms`. Its published baseline is commit `3aaf647` at version 1.2.6. The local `gradle.properties` declares 1.2.7 and the workspace contains additional changes across combat, equipment, dungeon handling, and client UI. Use the local snapshot for the systems in this report. A clone of the published commit has different equipment recipes and feature coverage.

| Area | What to look up |
| --- | --- |
| 2 | Player progression, controls, and class rules |
| 3 | Six combat classes and their subclass identities |
| 4 | Armor, melee tools, bows, staves, ores, and smithing |
| 5 | Village founding, citizenship, government, and construction |
| 6 | Expeditions, treasury, Town Hall levels, and borders |
| 7 | Dungeons, parties, map packaging, loot, and raids |
| 8 | Mob roster, AI, combat collision, animations, and VFX |
| 9 | Architecture, saved records, networking, and extension points |
| 10 | Findings, release checks, and test coverage |

The audit reviews player-facing behavior, source and resource entry points, persistence, and risks at system boundaries. It does not certify every skill, encounter, save migration, or multiplayer permutation. Defaults listed here can be changed in server configuration. Where notes and implementation disagree, the report identifies the code or resources that currently control behavior.

> Project baseline: `AGENTS.md`, `gradle.properties`, `build.gradle`, `Context/kingdom-design.md`, and Git `v1/kingdoms`.

## Player progression and controls

### Character progression

- Tierborne XP is its own progression track. Starting state is level 1 and three skill points. The default next-level cost is 100 × current level through level 10, followed by a 15% increase per level. A normal level gain grants one skill point, with two on levels divisible by five.
- XP hooks cover first biome discovery, mob kills, raid waves and clears, dungeon completion, and the first craft or smithing result in each armor or tool tier. Reward logic has source-specific eligibility and sharing. A first dungeon clear also grants a level and records a one-time activity key. Wood and Stone share one Tier 1 tool crafting reward.
- Death can remove XP toward the next level. Active dungeon and raid checks preserve that XP. Respec refunds spent points, while the operator full reset is a separate destructive character and inventory operation.

### Skill trees and controls

| Control | Default | Behavior |
| --- | --- | --- |
| Skill tree / player menu | B / P | Browse class and General nodes, skills, stats, and player UI |
| Alternate attacks | C / X | Activate selected ability. Slot 2 comes from the General skill Versatile Combatant |
| Subclass utility | Z | Contextual class or subclass action where available |
| Movement speed toggle | V | Toggle modded movement speed preferences |

The server checks class, prerequisites, conflicts, skill points, and ability state. The client renders tree layout, cooldowns, feedback, and targeting visuals. Skill nodes have stable IDs and defined upgrade effects. Each combat class has exclusive subclass routes. The General tree is independent and has exclusive Lumberjack, Miner, Blacksmith, and Explorer choices. Its paths support gathering, crafting and recovery, wall climbing, and creature and structure discovery. Explorer's Mob Finder is a toggleable outline tool. General has no dash skill. Ruler appears after a credited Orc Lush boss clear or an operator grant.

Current command roots include `/rpgprogress`, `/rpgxp <amount>`, `/rpgreset`, and `/tierborne`. Operator commands include `ruler grant`, `skillpoints give`, and `fullreset` under `/tierborne`. The class selection and equipment grants use the saved character profile. Leave vanilla XP and Tierborne XP distinct when extending rewards.

> Source: `data/PlayerProgress.java`, `progression/ProgressionRuntime.java`, `playerclass/GeneralSkillTree.java`, `client/ClientEvents.java`, `TierborneEvents.java`, `config/RpgBalanceConfig.java`.

## Combat classes and abilities

| Class | Subclasses and identity |
| --- | --- |
| Swordsman | Swordmaster adds regular Dash and upgrades Dash Strike. Dual Swordsman uses paired blades, defensive stance, and Multislash. Heavy Swordsman focuses on charged hits and Leap Strike. Rogue uses Cloak and backstabs. Magic Swordsman uses Fireball and Flame Slash. |
| Archer | Crossbowman emphasizes charge speed and Multishot. Longbowman uses Fully Charged and bow handling. Elemental Archer specializes in Fire or Ice arrows and Elemental Shot. Ranger uses Backstep and Nature’s Roots. The base class has a mobility Dash. |
| Fighter | Monk fights unarmed with Pull and Uppercut. Champion builds same-target Combo and arms Chain. Duelist uses Disarm and configurable counterattack upgrades. |
| Barbarian | Berserker disables shield blocking and natural regeneration and can activate a Bleed, lifesteal, and offensive loop. Executioner uses a charged axe finisher with health-based damage and a low-health finish. |
| Shieldbearer | Tank emphasizes mitigation, threat control, Taunt, and Shieldbash. Paladin emphasizes party sustain and damage against unholy foes. The tree also offers shield-based Shatter. |
| Mage | Fire Mage delivers ignition, Blazing Barrage, and Meteor of Doom. Ice Mage uses slowing bolts, Hailpiercer, and Cryo Prison. Poison Mage uses Venom Bolt and Toxic Cloud. Lightning Mage uses Chain Lightning and Thunderstep. Healer converts Arcane Bolt to a healing ray and provides Healing Pulse, Purge, and Adrenaline. |

### Runtime model

Class definitions own the skill graph and IDs. `AlternateAttackDefinition` maps selectable attacks to unlocked skill IDs. `AbilityRuntime` and class-specific combat classes resolve input, charges, cooldowns, targeting, damage, and effects. Player attributes and skill modifiers are recomputed through `TierborneEvents`. Network packets synchronize client animation and HUD state. Per-class particle and animation tuning belongs close to the relevant combat runtime and visual classes.

Balance values in `RpgBalanceConfig` are stronger evidence than old prose or node descriptions when the two diverge. The Archer's Fully Charged text still suggests a higher upper bound without explaining the configured range. The current defaults are 3× to 4×. Elemental interactions include Thermal Shock, combustion on poisoned targets, Conductive lightning interaction, and fire vulnerability for ice mobs. Validate source and ordering when adding new cross-class effects.

> Source: `playerclass/*PlayerClass.java`, `playerclass/AlternateAttackDefinition.java`, `combat/AbilityRuntime.java`, `combat/*Combat.java`, `docs/mage-elemental-interactions.md`, `client/screen/SkillDetailLines.java`.

## Equipment, crafting, and ores

| Tier | Armor | Tools and melee weapons | Upgrade rule |
| --- | --- | --- | --- |
| 1 | Leather | Wood and Stone | Vanilla crafting. Stone feeds the Copper tool upgrade. |
| 2 | Copper | Copper | Leather armor or a matching Stone item, plus Copper template and ingot |
| 3 | Iron | Iron | Matching Copper item, plus Iron template and ingot |
| 4 | Silver, Uru, Steel, Tungsten | Same materials | Iron base item and the destination template and ingot |
| 5 | Mithril, Runic, Orichalcum, Adamantite | Same materials | Silver → Mithril, Uru → Runic, Steel → Orichalcum, Tungsten → Adamantite |

| Branch | Armor per piece, Tier 4 → 5 | Tool and melee effect |
| --- | --- | --- |
| Silver → Mithril | Movement speed +1.5% → +3% | Mining speed +15% → +30%. Sword swing speed is unchanged. |
| Uru → Runic | Magic damage +2.5% → +5% | Innate Looting I → II. The drop hook checks the main-hand item. |
| Steel → Orichalcum | Attack damage +1.5% → +3% | +1 → +2 attack damage above the material tier baseline |
| Tungsten → Adamantite | Damage reduction +1.5% → +3% | 1.5× → 2× normal tier durability |

Tier 4 and 5 armor bonuses stack per eligible piece and unlock by default at Tierborne levels 10 and 20. Ordinary protection still applies below those levels. The 1.2.7 client exposes material details on Shift. The Equipment Upgrade menu uses a template, a matching previous item, and an ingot, and preserves item data and proportional wear. JEI exposes the custom upgrade recipes when present. Template duplication uses a matching material around the existing template. Vanilla equipment restrictions and legacy mappings control which old items survive migration.

The local snapshot already contains Copper-to-Iron and branch upgrades for Bows and Mage Staves. Their special effects are draw or cast speed, damage, Looting, and durability. The latest tier alignment does not alter them. Arcane Bolt has no staff wear call in its normal cast path. Standard crossbows and shields do not follow the smithing branch. Orc loot adds distinct drops such as Orc Bow, Shamanic Robe, Elite Axe, and the boss hammer.

Eight metals generate in stone and deepslate in new Overworld terrain. Tier 4 uses diamond-style generation and Tier 5 uses a scattered ancient-debris-style profile adapted to the Overworld. Raw materials and ore blocks smelt or blast into ingots. Forge tier ordering governs harvest eligibility.

> Source: `item/ModArmorMaterial.java`, `item/ModToolMaterial.java`, `item/WeaponUpgradeMaterial.java`, `world/inventory/ArmorUpgradeMenu.java`, `data/tierborne/recipes`, `docs/ores.md`.

## Kingdom founding and building

### Founding and government

A craftable Town Hall can be placed in a naturally generated vanilla village. Placing it opens the possibility of founding. The player confirms a kingdom name and capital name, must hold Ruler, and must have an eligible villager with a claimed bed inside the candidate area. The server derives the smallest north-aligned square around the generated structure pieces, checks duplicate settlement registration and overlap, and records the territory and initial NPC residents. Territory sets where kingdom construction may take place and ordinary blocks remain editable under normal Minecraft rules.

Each kingdom has one capital and a player ruler. One player can rule one kingdom. Players can join by invitation and count toward population. Villager citizens receive generated names if they lack a custom name. Citizenship, offices, and stable IDs are kept separately. The Government tab offers Construction and Housing, Foreign Affairs, Defence, and Agriculture. Players or NPCs may hold multiple offices. Construction and Housing is the only office with gameplay powers, and construction actions require a player actor. The ruler retains those powers.

The Dashboard provides Show or Hide Border and a replacement Ruler's Staff. Holding the glowing blaze-rod staff shows its bound kingdom border. The resources view presents project reservations. A shared import/export stockpile is a future feature. The current save can retain the kingdom and projects when the Town Hall is unavailable, with a ruler recovery path.

### Build flow

- Pick a Storage House blueprint. Use the temporary plot tool to preview the footprint, rotate it with R, and confirm a plot inside the kingdom. Invalid plots leave the tool active.
- Open the plot in Ongoing Projects. Assign resident villagers, deposit the exact required items, and explicitly start. The crew cap defaults to one slot per 24 blueprint blocks, rounded up and capped at six. One villager can hold one task.
- Placement starts after at least one builder reaches the site. The server places blocks at a default one block per builder per second. The project pauses for unloaded or obstructed sites, missing crews, or unavailable halls. A builder participates visibly around the site. Individual blocks are placed by the server.
- Settlement records own placed buildings and resumed progress. Cancelling returns unused project funds and keeps built blocks. Current Storage Houses have four barrels. The earlier one-barrel variant can remain in old projects. The preview image is still a placeholder.

> Source: `kingdom/KingdomService.java`, `KingdomSavedData.java`, `KingdomVillage.java`, `KingdomBlueprint.java`, `KingdomConstruction.java`, `client/screen/KingdomScreen.java`, `client/screen/KingdomSurvey.java`.

## Kingdom growth and villager AI

### From dungeon clear to town expansion

| Stage | Shipped rule in the local snapshot |
| --- | --- |
| Earn Ruler | First credited Orc Lush boss clear gives Ruler for no skill points. Existing clear records qualify. `/tierborne ruler grant [player]` is an operator test path, independent of the dungeon clear and expedition reward. |
| Found | The Town Hall validates the player, the village, the claimed-home census, and the proposed border. Ruler eligibility gates the confirmation. |
| Commission | The ruler opens Town Progression and commissions one Orc expedition. The ruler then launches the normal Orc Dungeon from an altar. The server attaches a saved commission UUID to that run. |
| Collect | A qualifying sponsored boss clear pays the kingdom once if a participating citizen remains in the run. Default treasury reward is 100 coin. Failed or abandoned runs can release the commission for a retry. |
| Upgrade | Level 2 requires at least three residents including player citizens, a completed Storage House, and 100 coin by default. Treasury coin belongs to the kingdom and the Town Hall level belongs to the settlement. |
| Expand | Choose a direction, preview, and confirm one 16-block strip by default. The server validates the preview and checks the world border and settlement overlap. The resulting territory can be rectangular. |

### Villager behavior

Kingdom residents retain existing professions but stop acquiring new vanilla jobs from workstations. Vanilla villagers outside the kingdom can still use their ordinary job AI. Dispatched villagers skip social behaviors and other villagers stop selecting them for conversation or breeding during duty. Emergency reactions remain available. Releasing the task restores normal social routines. The reusable villager task record is the integration point for future farming, fishing, and guard duty.

Version 1.2.6 fixed a server crash triggered when the nearest-living-entities sensor found nobody nearby. Minecraft clears this memory for an empty result. Tierborne now only wraps the visibility cache when a list exists. The isolated-villager check and the user's original village teleport retest passed. Keep that regression in future AI changes, including when the village is loaded by a spectator.

> Source: `kingdom/KingdomExpedition.java`, `KingdomGrowth.java`, `KingdomVillagerAi.java`, `KingdomSavedData.java`, `dungeon/DungeonManager.java`, `data/PlayerProgress.java`.

## Dungeons, loot, and raids

### Entry, instance lifecycle, and rewards

- Orc Lush uses the Orcish Altar Core with a mangrove-log, slab, and root foundation. The UI offers solo and party entry. Parties handle invitations, acceptance, and a leader start. Accepted participants are checked for range, dimension, and availability. The other documented instance IDs are `tartarus`, `mira`, `ymachi`, and `zeta`.
- The server prepares each run in a 2,048 × 2,048 cell in `tierborne:dungeons`, with separate cell lanes by map type. Manifests and tiles drive staged placement and cleanup. Saved instance progress, party membership, return positions, game mode, and checkpoints support resume and exit. The default block-operation budget is 20,000 per tick.
- Active runs use Adventure mode and instance boundary checks. Dungeon safeguards restrict editing, escapes, and block-damaging effects. Death exits the participant while preserving inventory. The local durability safeguard snapshots the same equipped item identity and restores eligible damage. Dungeon exhaustion has a configurable multiplier, with 40% as the local default.
- The Orc boss is the explicit non-authoring clear condition for Orc Lush. Its death awards completion XP, first-clear credit, and any qualifying expedition payout, then gives a ten-second exit window. Other maps retain the existing finish route. Cleanup returns players and removes encounter entities and allocated blocks in stages.

### Maps, encounter authoring, and raid crossover

Map manifests and structure tiles are present in the local resources. The installer copies and enables the bundled pack at new-world spawn creation. Existing worlds can retain an installed pack and saved markers. Operator edit mode and the Dungeon Marker Wand author exact offsets relative to the source map. Seeded marker resources cover Orc Lush and Tartarus. Markers validate allowed mob families and activate near eligible players or on line of sight. Default marker proximity is 30 blocks and mob vision is 48 blocks. Party size at activation scales encounter health and damage.

Orc Lush loot includes an Iron Upgrade Template per patched chest and a separate configurable 30% roll for an extra Tier 4 template by default. Orc mobs can also provide templates or signature items through the Orc loot table logic. In the Overworld, the Orc replacement subscriber converts eligible illagers and integrates replacements with vanilla raid waves and captain state. Raid saved data tracks reward progress. The custom outpost placement resource is another route into the encounter loop.

> Source: `dungeon/DungeonEvents.java`, `DungeonManager.java`, `DungeonSavedData.java`, `DungeonMarkerManager.java`, `DungeonMapPackInstaller.java`, `OrcDungeonLoot.java`, `raid/OrcPillagerReplacementEvents.java`.

## Mobs and encounter animation

| Family | Registered living mobs | Runtime role |
| --- | --- | --- |
| Orc | Warrior, Spearthrower, Shaman, Elite, Boss | Shared `OrcMob` with variants for close combat, ranged attacks, magic, and boss behavior. Works with Orc Lush markers and selected overworld raid replacements. |
| Tartarus ice mobs | Frostmite, Frozen Blaze, Gnut, Ice Witch, Iceologer, Snowball Spirit, Undead Ice Warrior, Tartarus Yeti | Shared `IceMob` with authored movement and attacks, projectile and freeze effects, and encounter-specific stats. |
| Ice Knight encounter | Ice Knight plus shield, spear, and sword minions | Boss and specialized minion roles. Boss and minion XP use separate defaults. |
| Additional registered roster | Dune Revenant, Frostbound Archer, Runebound Colossus, Abyssal Watcher, Goofy Goblin | Each has a registered entity class. Registration alone does not establish natural spawning, campaign placement, or a complete encounter route. |

Encounter code resolves hit geometry and damage on the server. The hitbox helpers use a standard standing player target volume for authored mob attacks, with distance and line-of-sight checks. Projectile types include mage Fireball, Chain Lightning, Flame Slash, Ice Projectile, and Orc Projectile. Mage visual entities and client renderers handle effects and animations. Target-facing and collision timing are gameplay contracts whenever model animations change.

The Forge-native Blockbench path loads embedded model data and textures. Registries wire entity type, size, attributes, and renderer. A mob change should be checked in idle, walking, and every attack from the target's point of view. Verify body yaw against the real target for the full attack, torso lean, foot crossing, impact timing, and rendering with a live server/client pair where appropriate.

Model and texture provenance matters for public distribution. `THIRD_PARTY_ASSETS.md` records upstream armor and mage art, attribution, and license terms. The dungeon runtime notes give inconsistent accounts of map bundling. The workspace includes bundled tiles and auto-install code. Resolve provenance and packaging for the specific distributable before publishing assets.

> Source: `entity/ModEntities.java`, `entity/OrcMob.java`, `entity/IceMob.java`, client renderers, `docs/combat-hitboxes-and-animation-runtime.md`, `docs/blockbench-mob-animation-guidelines.md`, `THIRD_PARTY_ASSETS.md`.

## Architecture and persistence

Tierborne uses Forge registries for content, Forge event hooks for integration, and a `SimpleChannel` for client intent and server snapshots. Build target is Minecraft 1.19.2, Forge 43.5.0, Java 17, and official 1.19.2 mappings. Current channel version is `12`. Client-only screens and renderers use distribution boundaries. Shared and gameplay state remain server-authoritative. Follow the existing schemas and stable IDs when adding a supported field, tab, ability, or role.

| Saved data | Ownership and contents |
| --- | --- |
| `tierborne_player_progress` | Player UUID, class, level and XP, skill IDs and points, alternate slots, preferences, and one-time reward keys |
| `tierborne_kingdoms` | Kingdom and settlement records, stable IDs, roster and ministries, territory, hall, projects, residents, villager tasks, treasury, and commission status. Current schema version 4 reads legacy square territory. |
| `tierborne_dungeons` | Instance identity and state, placement/cleanup position, participants, return points, checkpoints, and sponsored expedition token |
| `tierborne_dungeon_markers` | Authored offsets by dungeon and marker type. Saved edited markers take precedence over seeds. |
| `tierborne_parties` and `tierborne_orc_raids` | Party membership and related invitation state, plus raid progression and reward tracking |

`TierborneEvents` ties together XP, combat modifiers, equipment restrictions, and menus. `RpgBalanceConfig` holds server values and `ClientVisualConfig` holds client presentation settings. Source resources define smithing recipes, loot tables, biome modifiers, entity assets, descriptions, and default dungeon marker layouts. Optional JEI support connects the custom equipment recipes to recipe browsing. Build artifacts and copied world data are separate from source. Work in a disposable world or isolated run directory for persisted-state experiments.

When expanding a system, keep stable identifiers and allocate new save fields with defaults for older worlds. Assert authority at server entry points and preserve idempotence across retries. If changes depend on mutually consistent state across files, define restart reconciliation. For networking changes, verify packet direction, actual login compatibility, and dedicated-server class loading.

> Source: `Tierborne.java`, `network/ModNetwork.java`, `data/PlayerProgressSavedData.java`, `dungeon/*SavedData.java`, `kingdom/KingdomSavedData.java`, `raid/OrcRaidSavedData.java`, `compat/jei`.

## Audit findings and verification

| Priority | Finding and verification target |
| --- | --- |
| High | **Expedition recovery.** Kingdom dispatch and dungeon instance state use separate save records. The inspected cleanup handles a known token, but a hard interruption between writes can leave a commission marked underway without a matching run. Test mismatched saves and add reconciliation before repeatable missions. This is a source-based risk, not a reproduced failure. |
| High | **Dungeon cleanup wall time.** A block count limits work, while chunk loading can still dominate a tick. An earlier audit recorded a watchdog incident. Profile large maps and restart during both placement and cleanup. Current behavior was not reproduced under load for this report. |
| High | **Map packaging and distribution.** The installer and local resource tree bundle a map pack while the runtime documentation also describes local conversion of licensed structures. Confirm the actual release payload and distribution permissions. Update the setup guide to match that choice. |
| Medium | **Durability.** Dungeon restoration uses snapshots of the same equipped stack. A last-point break can occur between snapshots. Mage Staves register material durability but the ordinary Arcane Bolt path does not consume it. Decide staff wear as a balance change when revisiting ranged branches. |
| Medium | **Test and notes drift.** The historical tool validator still expects pre-1.2.7 Copper crafting and Chainmail paths. The published 1.2.6 commit and local 1.2.7 worktree diverge. Update legacy tests and review a scoped release diff before packaging. |

### Verification and next test pass

- The offline Forge build passed. All 577 resource JSON files parsed. The five bundled map manifests reference 554 structure files, all present. The 1.2.7 JAR includes those 554 tiles and excludes the temporary equipment tooltip check. File presence does not verify placement or encounter playability.
- Earlier runtime evidence includes Forge GameTests for Ruler and the isolated-villager sensor, the user's teleport retest, and the 1.2.7 recipe and Forge client tooltip checks. The full class and mob matrix and two-player loops were not replayed for this audit.
- Highest-value system check is a fresh character through gear, first Orc clear, Ruler, kingdom founding, funded construction, sponsored clear, Level 2, and border expansion. Repeat key transitions with two players, save and reload during construction and dungeon cleanup, then confirm reward records and authority.
- Run the normal Forge build for release candidates. Verify the built JAR and matching client/server handshake. Add save fixtures or focused tests for new failure modes, with a clean world and a migrated world. Preserve the original plans source and separate code behavior from proposed mechanics in future notes.

> Evidence: `docs/code-audit-2026-09-09.md`, `dungeon/DungeonManager.java`, `kingdom/KingdomExpedition.java`, `dungeon/DungeonDurabilityGuard.java`, `item/MageStaffItem.java`, `tools/validation/ToolProgressionValidation.java`, `AGENTS.md`.

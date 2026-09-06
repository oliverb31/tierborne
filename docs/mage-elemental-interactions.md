# Mage elemental interactions

This is the implementation contract for interactions between Mage elements. It
is maintained alongside the code rather than reconstructed after development.

## Design rules

- Reactions are calculated on the logical server.
- Offensive reactions never damage players, preserving Tierborne's existing
  no-friendly-fire behaviour for class abilities.
- A target is considered **Chilled** only when a Mage ice spell marked it, not
  merely because an unrelated source applied vanilla Slowness.
- A target is considered **Toxic** only when a Mage poison spell marked it.
- Reaction bonus damage uses the caster's Magic Damage attribute.
- Consumed statuses are removed before the new element is applied.
- Every reaction emits particles and a sound so the outcome is visible.
- Reaction balance values live in `RpgBalanceConfig` and therefore appear in a
  world's `serverconfig/tierborne-balance.toml` after that world loads.

## Reaction table

| Incoming element | Existing state | Result |
| --- | --- | --- |
| Fire | Chilled or frozen | Thermal Shock bonus damage; Mage chill, freezing, and its Slowness are removed; fire is then applied |
| Ice | Burning | Thermal Shock bonus damage; existing fire is extinguished; chill, Slowness, and freezing are then applied |
| Fire | Toxic | Combustion bonus damage; Mage toxin and its Poison effect are consumed; fire is then applied |
| Lightning | Chilled or Toxic | Conductive bonus damage; the enabling status remains available for subsequent lightning hits |
| Doctor cleanse | Burning, Chilled, Toxic, frozen, or harmful potion effect | Fire, Mage elemental markers, freezing, and harmful effects are removed without hostile damage |

## Enemy affinities

Elemental damage also respects the target's natural type:

| Target | Incoming element | Default result |
| --- | --- | --- |
| Any Tierborne `IceMob`, including the Ice Knight | Fire | `+25%` damage |
| Any Tierborne `IceMob`, including the Ice Knight | Ice | `50%` damage resistance |
| Any entity with vanilla `MobType.UNDEAD` | Poison | `100%` damage resistance |

Affinity multipliers apply to the base spell and reaction bonus damage before
the caster's Magic Damage attribute. Elemental Vulnerability then multiplies the
affinity-adjusted value. This means vulnerability improves a favourable or
resisted hit proportionally but does not bypass complete poison immunity.
Undead targets are not given the Mage Toxic marker or Poison effect, preventing
an immune target from being primed for a later Combustion reaction.

Fire can trigger both Thermal Shock and Combustion on a target carrying both
states. Each reaction is resolved once, and the consumed markers prevent the
same status from being repeatedly detonated.

## Implemented reaction service

`ElementalCombat` owns marker expiry, status consumption, bonus damage, reaction
particles, and reaction sounds. Defaults are:

- Thermal Shock: `4` base magic damage
- Poison Combustion: `3` base magic damage
- Conductive lightning: `+25%` lightning damage

All three pass through the caster's Magic Damage modifier. Thermal Shock and
Combustion also respect the existing Elemental Vulnerability mechanic.

## Spell coverage

- Fire: Fire Mage Arcane Bolt, Blazing Barrage impacts, and Meteor of Doom
- Ice: Ice Mage Arcane Bolt, Hailpiercer, and Cryo Prison
- Poison: Poison Mage Arcane Bolt, Venom Bolt, and every Toxic Cloud damage tick
- Lightning: Lightning Mage Arcane Bolt jumps, Chain Lightning, and both
  Thunderstep impact areas
- Doctor: Purge on every affected player

Fireball and Flame Slash use the shared projectile classes already used by the
Magic Swordsman. Their fire impacts therefore participate in the same reactions,
allowing deliberate cooperation between a Magic Swordsman and a Mage. Normal
weapon Fire Aspect and environmental fire do not directly invoke the reaction
service, although an Ice spell will still recognize and extinguish an entity
that is currently burning from those sources.

Lightning's Conductive modifier is evaluated independently for each Arcane Bolt
jump, each Chain Lightning jump, and each Thunderstep impact. Chill and Toxic are
not consumed, so a sequence of lightning hits can benefit for the marker's
remaining duration.

Purge calls the shared cleanse operation before drawing its cleansing particles.
It removes fire, frozen ticks, Mage Chill, Mage Toxic, and all vanilla harmful
effects. Its undead damage remains separate and does not affect players.

## Awakened Mage visual integration

The purchased SamusDev Awakened Mage models are rendered through a short-lived,
non-interactive `MageVfxEntity`. The entity only synchronises an effect identifier,
variant, orientation, and lifetime. It cannot deal damage, select targets, move a
player, or alter cooldowns. Those decisions remain in `MageCombat` on the logical
server. `MageVfxRenderer` and the projectile renderers are client-only registrations.

The visual mapping is:

| Tierborne ability | Imported animation families |
| --- | --- |
| Mage Staff | Fireball explosion, glacial spike, or thunder strike by subclass |
| Blazing Barrage | One aimed fire circle per cast (cycling through all seven animations), a compact charge, staggered animated fireballs, and an eight-frame explosion at each real impact |
| Meteor of Doom | A targeted 40-tick meteor telegraph followed by the meteor cross, five rupture stages, one rubble effect, and one centred explosion |
| Hailpiercer | An animated glacial projectile establishes the forward vertex, followed by one large falling icicle at that point and two more forming the rear corners of an outward-pointing triangle |
| Cryo Prison | A target-sized ring of upward spike eruptions, an eight-second frozen cage, then twelve damaging glacial shards released in a full circle |
| Chain Lightning | Eight-stage thunder strike, with four animation variants |
| Thunderstep | Ten-stage teleport and ten-stage thunder explosion at departure and arrival |
| Tartarus ranged ice attacks | Animated glacial-spike projectile and impact |

All 52 supplied Blockbench animation models are referenced by these render paths.
The pack's YAML files remain reference material only; Tierborne does not load or
execute MythicMobs or ModelEngine configuration.

Fire and Ice damage timing follows the visible choreography. Blazing Barrage
projectiles deal configurable spherical splash damage at their actual collision
position. Meteor of Doom damages only when its targeted meteor changes from its
two-second charge to impact. Hailpiercer resolves its damage and persistent slow
against the actual projectile-defined triangle described below. Cryo Prison
applies its area damage and cages 24 ticks into the eruption. When each cage
expires it releases a radial glacial shard burst that ignores the caster and
their party. Sparse perimeter particles show area boundaries without covering
the imported models.

## Hailpiercer collision and field contract

Hailpiercer reuses the animated glacial projectile presentation of an Ice Mage's
standard shot, but it has dedicated server-side impact behaviour:

- The default maximum travel range is `18` blocks. Existing worlds retain any
  value already saved under `hailpiercerRangeBlocks`.
- An entity or block collision resolves the spell from the exact collision
  point. The projectile itself deals no contact damage. Entity impacts shift
  the tip `0.55` blocks forward so the directly contacted entity's centre is
  included in the triangle instead of sitting just beyond its vertex.
- On a wall collision, the forward vertex is moved `0.45` blocks back toward the
  caster before the ground search. This keeps the falling icicle on the block in
  front of the wall instead of embedding its carrier inside the wall.
- If nothing is hit, the projectile resolves exactly at maximum range. Impact
  placement searches downward as far as `48` blocks so an aimed shot still
  establishes a ground formation on cliffs and slopes where practical.
- The grounded collision point is the triangle's forward vertex. The rear edge
  is placed behind it relative to the shot's horizontal direction, so the whole
  formation reads as an arrow pointing away from the caster.
- The default triangle is `5` blocks deep and `6` blocks wide. The width setting
  is stored as a `3`-block half-width so both rear corners remain symmetrical.
- The vertex icicle begins falling immediately. Both rear icicles begin four
  ticks later. Their seven-tick falls finish together as a readable formation,
  and the field activates at tick `11` after projectile impact. All three
  embedded meshes remain for the complete slow-field lifetime rather than
  disappearing while their gameplay boundary is still active.
- Field activation deals the configured `12` base Ice damage once, without
  knockback. The field then lasts `4` seconds and refreshes Slowness III every
  ten ticks for entities whose horizontal position remains inside or on the
  triangle. The short `18`-tick refresh permits a brief, intentional grace
  period after leaving its edge.
- The three snowflake edges are redrawn every ten ticks. They are gameplay
  communication for the exact server-side triangle test, not the hitbox itself.
- Piercing Lance increases triangle depth and half-width by `25%` and extends
  the field by two seconds.
- The caster is always excluded. Party members, Creative players, and Spectators
  are also excluded from projectile collision, activation damage, and repeated
  slow checks. Non-party Survival players can be affected.

The slow field is stored in the caster's transient `MageCombat` state. It is
discarded on the same reset/disconnect path as other Mage transient state and is
never trusted to the client.

## Cryo Prison adaptive spike placement

Cryo Prison launches one glacial projectile with a default range of `18` blocks.
It stops at the first valid living entity it collides with and applies the prison
only to that entity; one cast can never trap multiple mobs. The projectile ignores
the caster, their party members, Creative players, and Spectators. Block impacts
and maximum-range misses end the cast without creating a prison and report the
failure to the caster.

Cryo Prison derives its ring from each affected entity's collision width rather
than using one fixed radius. Ring radius is `max(0.8, mobWidth / 2 + 0.5)` blocks.
This places a normal `0.6`-block-wide Husk's icicles at a radius of `0.8` blocks,
where their imported meshes nearly touch. Wider mobs receive a wider ring.

Spike count also scales with circumference to avoid large gaps: the server aims
for approximately `0.85` blocks of arc between carriers, with a minimum of six
and maximum of twelve icicles. Every carrier independently searches for ground,
so the ring follows modest terrain height changes instead of floating as one
rigid plane.

## Configuration keys

The implemented `elementalInteractions` config section defines:

- `thermalShockDamage`
- `poisonCombustionDamage`
- `conductiveLightningBonusPercent`
- `iceMobFireVulnerabilityPercent`
- `iceMobIceResistancePercent`
- `undeadPoisonResistancePercent`

The `iceMage` section additionally exposes Hailpiercer's full geometry and field
contract:

- `iceLanceDamage`
- `hailpiercerRangeBlocks`
- `hailpiercerTriangleDepthBlocks`
- `hailpiercerTriangleHalfWidthBlocks`
- `hailpiercerSlowFieldSeconds`
- `hailpiercerSlowAmplifier`
- `iceLanceCooldownSeconds`
- `cryoPrisonRangeBlocks`

## Status ownership

Mage status expiry times are stored in the target entity's persistent Forge data:

- `tierborne:mage_chilled_until`
- `tierborne:mage_toxic_until`

An expired marker is ignored. Consuming or cleansing a marker removes it. The
vanilla fire, freezing, Slowness, and Poison states continue to provide normal
Minecraft behaviour and visible HUD feedback.

## Validation log

- The first Forge build succeeded after adding the shared reaction service,
  wiring every Mage spell family, integrating Magic Swordsman fire projectiles,
  and exposing reaction descriptions in the skill-detail UI.
- A follow-up interaction review added target affinities and ensured undead are
  never assigned a Toxic marker.
- The second Forge build succeeded after the affinity pass.
- Both builds used the required Minecraft 1.19.2 / Forge 43.5.0 project without
  dependency or version changes.
- The Awakened Mage integration build succeeded after importing all 52 VFX models,
  adapting Mage skill names and descriptions, registering the Runestaff and sounds,
  and replacing vanilla-item projectile rendering with animated models.
- The Forge client reached the main menu and eagerly parsed all 52 imported VFX
  models without a Tierborne model, texture, sound, or resource-loading error.
- The three large Hailpiercer meshes and scaled Cryo Prison ring were exercised
  in a dedicated `Tierborne Ice Mage VFX Test` world. Screenshots confirmed the
  imported meshes render, remain grounded, and can be framed as one formation.
- The final projectile-led Hailpiercer was exercised against the test wall and
  Husk. The three large icicles formed the outward-pointing triangle at the
  collision anchor, stayed visible for the active field, and the server confirmed
  that the Husk inside the triangle received Slowness.
- The final adaptive Cryo Prison was exercised against a Husk. Its six smaller
  imported spike meshes formed the minimum-radius ring and rendered nearly
  touching around the target as intended.
- Runtime evidence is saved as `run/screenshots/tierborne-hailpiercer-triangle-playtest.png`
  and `run/screenshots/tierborne-cryo-adaptive-playtest.png`.

# Explorer and Shieldbearer implementation handoff

## Scope

- Correct the Orc axe orientation so its blade, rather than its back, faces the hit direction.
- Add the Explorer general subclass with movement speed, temporary wall climbing with ledge pull-up,
  faster ladder climbing, visual zoom, longer wall-climb duration, and a final structure-finding ability.
- Refactor the standalone Tank class into Shieldbearer. Shieldbearer improves shield blocking and branches
  into mutually exclusive Tank and Paladin subclasses.
- Preserve Tank's health, mitigation, Shatter, Taunt, and upgrade mechanics beneath its subclass purchase.
- Add Paladin health, mitigation, unholy damage, party healing on successful hits, Shieldbash, and upgrades.
- Do not launch Minecraft for play-testing. Validate through source inspection and a full Forge build.

## Progress

- [x] Read the Forge 1.19.2 project instructions and preserve the existing dirty workspace.
- [x] Create this persistent handoff before implementation.
- [x] Audit the existing general skill tree, player-class registry, player save data, ability input/network flow, rendering hooks,
  combat mitigation, party system, and Orc renderer/model transforms.
- [x] Correct Orc warrior/elite axe weapon-bone orientation with a 180-degree facing correction.
- [x] Implement Explorer tree, passive movement bonus, wall climb, ladder speed, zoom, and structure finder.
- [x] While Visual Zoom is held, locally outline living mobs through walls within a configurable 50-block range.
- [x] Implement Tank as a full class with passive bonuses, mitigation, Shatter, Taunt, and upgrades.
- [x] Add configurable durations, ranges, damage, mitigation, zoom, messages, and node descriptions.
- [x] Run `git diff --check` and `gradlew.bat build` without launching the client.

## Shieldbearer refactor progress

- [x] Confirm Tank is being replaced by a Shieldbearer class with Tank and Paladin subclasses.
- [x] Replace the class definition and migrate the newly introduced legacy Tank save identifiers.
- [x] Move existing Tank passives and abilities behind the Tank subclass.
- [x] Implement Paladin passives, configurable party healing, Shieldbash, and its upgrades.
- [x] Add exact Shieldbearer, Tank, and Paladin values to the skill-detail panel.
- [x] Re-run static checks and the full Forge build without launching Minecraft.

## Current state

Implementation is wired into progression, input, combat events, client FOV, party immunity, and transient-state
cleanup. Structure Finder searches the three vanilla map-discoverable structure groups within a configurable
32-chunk radius, reports the nearest coordinates, and stores its group/X/Z in player persistent data for the
future map.

The final Forge build completed successfully. No client or server was launched, in accordance with the request;
the visual axe orientation and gameplay feel still require the requested manual testing.

## Controls and defaults

- Explorer Wall Climb: hold Z. Default 2.5 seconds, upgraded to 4 seconds, then a 5-second cooldown.
- Explorer Zoom and Structure Finder: unlock and select one in the alternate-attack menu, then use C. Zoom is
  hold-to-use at 25% FOV. Structure Finder searches 32 chunks and has a 60-second cooldown.
- Shieldbearer baseline: shields block 55% of blockable incoming damage.
- Selecting Shieldbearer grants one vanilla shield as starter equipment.
- Tank and Paladin are mutually exclusive Shieldbearer subclasses, each costing one skill point.
- Tank Shatter and Taunt: unlock and select one in the alternate-attack menu, then use C.
- Shatter requires a shield in either hand. Defaults: 8 damage, 5-block radius, 2-second stun, 12-second cooldown.
- Taunt defaults: 20-block range, 30-second duration, 45-second cooldown.
- Tank baseline: +10 maximum health and 10% damage reduction. The health and reduction nodes add +8 health and
  another 8 percentage points. Reinforced Guard raises Shieldbearer blocking from 55% to 60%.
- Paladin baseline: +14 maximum health, 15% damage reduction, +25% damage to undead, and 0.5 health restored per
  successful hit to the Paladin and party members within 6 blocks. Upgrades raise healing to 1.0, radius to 10,
  health by another 10, and damage reduction by another 10 percentage points.
- Paladin Shieldbash: 5 blocks over 0.5 seconds, 100% of a normal attack-damage hit, 1-second stun, and 8-second
  cooldown. Its nodes raise distance to 8 blocks, damage to 140%, and stun to 1.75 seconds.

## Validation

- The full Forge build completed successfully after the Shieldbearer refactor.
- Minecraft was not launched and no playtesting was performed, as requested.

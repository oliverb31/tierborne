# Code audit — 9 September 2026

This review focused on network boundaries, saved progression, dungeon and party
state, equipment handling, projectile persistence, client lifecycle, and resource
consistency. Existing workspace changes were preserved. This is not a guarantee
that every gameplay path is free of bugs.

## Fixes

- Enforce the intended direction for all 19 network packet registrations. Packet
  IDs and payloads remain compatible; client synchronization packets can no
  longer be submitted as serverbound messages.
- Remove dungeon acceptance when a member leaves a party, and filter accepted
  entrants against current membership before starting a dungeon. Reject party
  acceptance while already in a party.
- Validate dungeon invitations before creating them. Players already assigned
  to a dungeon cannot open or accept another dungeon invitation.
- Preserve an assigned dungeon's return location when party invitations are
  cancelled or the player leaves their party.
- Restore durability only on the same equipped ItemStack. Dropping or unequipping
  equipment no longer recreates it, and swapping two items of the same type no
  longer transfers the first item's lower damage value. Switching hotbar slots
  no longer disables offhand and armor restoration.
- Clear cached class, skills, progression, alternate attacks, and movement
  settings when disconnecting.
- Preserve Minecraft's projectile owner and launch flags when saving/loading
  fireballs, flame slashes, chain lightning, ice, and Orc projectiles.
- Run chain-lightning and flame-slash range expiration on the server, where their
  launch position and range are initialized. Client defaults previously caused
  premature disappearance.
- Saturate skill-point awards instead of overflowing into negative values. Guard
  the maximum integer level, normalize negative saved point counts, and avoid
  unnecessary exponentiation when configured XP growth is zero.

## Validation

- Final ./gradlew.bat build passed. The generated tierborne-1.1.21.jar was checked
  to confirm that no development validation classes were included.
- All 569 resource JSON files parsed successfully.
- All literal Tierborne translation keys found in Java were present in en_us.json.
- The isolated Forge server regression suite passed checks for progression
  overflow and rounding; weapon wear, swaps and drops; armor removal and hotbar
  changes; party departure; return-point preservation; and owner save/load for
  all five projectile types.
- The isolated client reached the title screen after resource loading and passed
  its client-progress reset smoke check. It closed without opening a saved world.
- Runtime checks used Minecraft 1.19.2, Forge 43.5.0, and Java 17.

The opt-in regression sources live in tools/audit-validation and are excluded
from normal release builds. Run with:

```powershell
$env:GRADLE_USER_HOME = 'C:/Users/ollie/.gradle'
./gradlew.bat -I tools/audit-validation/audit.init.gradle runServer
./gradlew.bat -I tools/audit-validation/audit.init.gradle runClient
./gradlew.bat build
```

These development runs use build/audit-validation-runtime. They do not use the
local-server world. A development server requires its usual EULA and server
configuration; this run reused the existing development environment's acceptance.

## Remaining verification and limitations

- Projectile appearance, reconnect behavior during live multiplayer play, and
  complete dungeon runs still need in-game verification. No animated mob model
  or animation was changed.
- An existing 1.1.16 watchdog report points to synchronous chunk access during
  dungeon cleanup. Current cleanup still uses a block-count budget, which is not
  a hard wall-clock limit. This review did not reproduce or resolve that older
  large-dungeon performance failure.
- Durability restoration runs between ticks. It does not safely identify an item
  that breaks between snapshots; empty slots are deliberately never repopulated.
  Complete break prevention needs interception at the durability-damage source.
- The older tools/validation suite contains expectations for the former copper
  crafting and chainmail upgrade paths. It was inspected but not run or rewritten
  as part of these regression checks.

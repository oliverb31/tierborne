# Project Instructions

This is a Minecraft Forge mod targeting:

- Minecraft: 1.19.2
- Minecraft Forge: 43.5.0
- Java: 17
- Mod loader: Forge

Do not:
- Upgrade Minecraft.
- Upgrade Forge unless explicitly requested.
- Migrate to NeoForge or Fabric.
- Use APIs from newer Minecraft/Forge versions.
- Change the Java version.

For Forge API questions, prefer the official Forge 1.19.2 documentation:
https://docs.minecraftforge.net/en/1.19.2/

When uncertain whether an API exists in Forge 1.19.2, verify it against
the 1.19.2 documentation or the dependencies/source available in this
Gradle project rather than assuming a modern Forge API is available.

Write all code with commonly accepted good coding practices. Including correct whitelines, variable/method naming, and indentation.

All failed moves or successful moves that are effects and not clear from the player's perspective should have corresponding error and success messages.

## Animated mob regression checks

When adding or changing a Blockbench mob, follow `docs/blockbench-mob-animation-guidelines.md`.
Verify the idle, walk, and every attack animation in-game from the target's viewpoint. Confirm the whole model faces its movement and attack direction, nested torso rotations do not produce an unintended lean, and idle leg rotations do not cross the feet. Keep attack body-facing driven by the real target for the complete attack animation.

## Validation

After making code changes, run:

Windows:
./gradlew.bat build

The build should complete successfully before considering a task finished.

For changes that need runtime testing, use:

./gradlew.bat runClient

# Skill tree layout maintenance

`src/main/resources/assets/tierborne/skill_tree_layout.json` stores display coordinates in
unscaled GUI pixels. `SkillTreeScreen` uses these same coordinates for drawing, hit testing,
root centering and pan bounds. Skill IDs, prerequisites, exclusions, effects and saves are
independent of this file.

1. Export the current runtime definitions with
   `./gradlew.bat -I tools/audit-validation/audit.init.gradle runServer`.
   This uses the isolated audit world, not `local-server/world`.
2. Run `python tools/skill-layout/layout.py` to check the saved layout, or add `--generate`
   to regenerate it. `--previews` writes whole-tree PNG diagrams under `build` (requires
   matplotlib). The checks cover all registered class trees and General, node clearance,
   edges through unrelated nodes, crossings, collinear shared edges, and lines through
   unrelated skill-point badges at supported zoom steps.
3. Run `./gradlew.bat -I tools/skill-layout/preview.init.gradle runClient` for real client
   root and branch screenshots. It verifies every skill has an explicit coordinate and
   writes its result and screenshots to `build/skill-layout-preview`, then closes the client.
4. Run `./gradlew.bat build` without either init script to produce the release jar.

The generator lays out short root branches above the root and larger branches below it.
It reserves a lane for Field Medic and aligns converging prerequisites before placing
their shared skill. These join placements describe the current graph; audit new joins
before adding them. Existing skill definition coordinates are only a fallback for new,
unmapped skills and do not pass the client coverage check.

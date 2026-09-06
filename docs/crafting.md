# Early armor crafting

Tiers 1–3 can all be made at a crafting table using the vanilla armor shapes and
ingredient counts: 5 for a helmet, 8 for a chestplate, 7 for leggings, and 4 for
boots. No upgrade template or previous armor piece is needed for these recipes.

| Tier | Armor | Ingredient |
| --- | --- | --- |
| 1 | Leather | Leather |
| 2 | Copper | Copper ingots |
| 3 | Chainmail | Iron ingots |

The disabled leather recipe overrides were removed, restoring Minecraft's own
recipes. Copper and chainmail recipes unlock when the matching ingot is obtained.
Iron armor remains disabled, so iron-ingot armor patterns produce chainmail.
Existing template-based upgrade recipes remain available as an alternative.

Early tools retain the ordinary vanilla tool shapes: wooden/stone starting tools,
copper tools made with copper ingots, and iron tools made with iron ingots.
Tool tier 5 and higher require smithing; see `docs/tools.md`. Armor and tools use different tier numbering.

Run `python tools/generate_early_armor_recipes.py` to regenerate copper and
chainmail recipe resources. Runtime validation checks all twelve early armor
recipes against Minecraft's actual crafting recipe manager.

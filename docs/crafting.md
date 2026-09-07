# Early armor crafting

Tiers 1–2 can be made at a crafting table using the vanilla armor shapes and
ingredient counts: 5 for a helmet, 8 for a chestplate, 7 for leggings, and 4 for
boots. Tier 3 is the start of smithing-table progression.

| Tier | Armor | Ingredient |
| --- | --- | --- |
| 1 | Leather | Leather |
| 2 | Copper | Copper ingots |
| 3 | Chainmail | Copper armor + Chainmail template + Iron Ingot |

The disabled leather recipe overrides were removed, restoring Minecraft's own
recipes. Copper recipes unlock when Copper Ingots are obtained. Iron armor remains
disabled. Chainmail has no direct crafting recipe; each piece must be upgraded from
the matching tier-2 Copper piece in the smithing table.

Wooden and Stone tools retain their ordinary vanilla shapes. Copper tools begin
smithing-table progression at tool tier 3 and require the matching Stone tool,
Copper Upgrade Template, and Copper Ingot. Iron tools require the matching Copper
tool, Iron Upgrade Template, and Iron Ingot; their vanilla recipes are disabled.
See `docs/tools.md`. Armor and tools use different tier numbering.

Run `python tools/generate_early_armor_recipes.py` to regenerate copper and
chainmail recipe resources. Runtime validation checks all twelve early armor
recipes against Minecraft's actual crafting recipe manager.

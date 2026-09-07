# Tool progression

Tools use six tiers, independently of the five armor tiers. Each custom material
has a sword, pickaxe, axe, shovel, and hoe: 45 custom tools in total.

| Tool tier | Material | How to obtain | Durability | Mining speed |
| --- | --- | --- | --- | --- |
| 1 | Wood | Vanilla crafting recipe | 59 | 2 |
| 2 | Stone | Vanilla crafting recipe | 131 | 4 |
| 3 | Copper | Stone tool + Copper template + Copper Ingot | 190 | 5 |
| 4 | Iron | Copper tool + Iron template + Iron Ingot | 250 | 6 |
| 5 | Silver, Uru, Steel, Tungsten | Iron tool + matching template + ingot | 1,561 | 8 |
| 6 | Mithril, Runic, Orichalcum, Adamantite | Corresponding tier 5 tool + matching template + ingot | 2,300 | 10 |

The tier 5 to tier 6 paths are strict:

- Silver → Mithril
- Uru → Runic
- Steel → Orichalcum
- Tungsten → Adamantite

Tier 3 is the start of tool smithing: a Copper tool requires the matching Stone
tool, a Copper Upgrade Template, and a Copper Ingot. Every upgrade requires the
same tool kind. Tier 4 Iron requires the matching Copper tool, an Iron Upgrade
Template, and an Iron Ingot. A Runic pickaxe needs an Uru pickaxe,
a Runic upgrade template, and a Runic ingot. Other branches, other tool kinds,
missing templates, and incorrect ingots do not produce a result. Tier 3, tier 5,
and tier 6 custom tools have no direct crafting-table recipe.

Use the smithing table's Equipment Upgrade screen. Its inputs are template,
previous equipment, and ingot. The existing three-input recipe system supports
both armor and tools. Upgrading consumes one of each input and preserves item data
and proportional durability wear. Iron tools repair with iron; other tools
repair with their own ingot.

Custom swords use the same material tier, durability, repair ingredient, damage,
and smithing path as the corresponding tool set. Uru swords have innate Looting I
and Runic swords have innate Looting II; this replaces the Fortune identity used
by mining tools because Fortune has no useful sword behavior. The innate Looting
is implemented directly and therefore works while Tierborne's vanilla enchantment
stripping remains enabled.

Gold, Diamond, and Netherite swords, pickaxes, axes, shovels, and hoes are outside
the active progression. They are hidden from creative tabs, removed from entities,
dropped items, inventories, trades, and crafting results, and their vanilla crafting
or smithing recipes are disabled. Wood, Stone, Copper, and Iron remain the valid
early tool tiers around the custom smithing branches.

Copper has stone-level harvesting. Iron has iron-level harvesting and can
mine the common custom ores. Tier 5 pickaxes can mine obsidian and the rare custom
ores; tier 6 improves basic stats further. Forge tier ordering handles harvesting.

Tool defaults are grouped in `RpgBalanceConfig`; vanilla items cache these stats
at registration. Models reuse vanilla silhouettes and existing ingot textures.
Armor retains its own tier numbering and early crafting-table recipes.

## Validation

The opt-in checks in `tools/validation/ToolProgressionValidation.java` cover all
45 custom tools, vanilla wood/stone crafting, all 50 strict smithing upgrades, preserved item data and wear, repairs,
attributes, and harvesting. They also check early armor progression and all
custom raw-ore drops, Silk Touch, smelting, and blasting.

With a local test EULA accepted and local server properties configured in
`build/tool-validation-runtime`, run:

```text
./gradlew.bat --init-script tools/validation/tools.init.gradle runServer
```

The test writes `tool-validation.txt` and stops the isolated server on success.
Its subscriber is excluded from normal builds. Run a normal build afterward to
remove the validation classes from compilation output.

Previously saved chainmail tools are remapped to vanilla iron tools. Chainmail
armor, its recipes, and its upgrade template remain unchanged.

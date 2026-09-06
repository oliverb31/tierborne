# Tool progression

Tools use six tiers, independently of the five armor tiers. Each custom material
has a sword, pickaxe, axe, shovel, and hoe: 45 custom tools in total.

| Tool tier | Material | How to obtain | Durability | Mining speed |
| --- | --- | --- | --- | --- |
| 1 | Wood | Vanilla crafting recipe | 59 | 2 |
| 2 | Stone | Vanilla crafting recipe | 131 | 4 |
| 3 | Copper | Vanilla shapes with copper ingots and sticks | 190 | 5 |
| 4 | Iron | Vanilla crafting recipe with iron ingots | 250 | 6 |
| 5 | Silver, Uru, Steel, Tungsten | Iron tool + matching template + ingot | 1,561 | 8 |
| 6 | Mithril, Runic, Orichalcum, Adamantite | Corresponding tier 5 tool + matching template + ingot | 2,300 | 10 |

The tier 5 to tier 6 paths are strict:

- Silver → Mithril
- Uru → Runic
- Steel → Orichalcum
- Tungsten → Adamantite

Every upgrade requires the same tool kind. A Runic pickaxe needs an Uru pickaxe,
a Runic upgrade template, and a Runic ingot. Other branches, other tool kinds,
missing templates, and incorrect ingots do not produce a result. Tier 5–6 custom
tools have no direct crafting-table recipe.

Use the smithing table's Equipment Upgrade screen. Its inputs are template,
previous equipment, and ingot. The existing three-input recipe system supports
both armor and tools. Upgrading consumes one of each input and preserves item data
and proportional durability wear. Iron tools repair with iron; other tools
repair with their own ingot.

No material-specific buffs are applied. The intended future identities are speed
for Silver/Mithril, fortune for Uru/Runic, damage for Steel/Orichalcum, and durability
for Tungsten/Adamantite. Materials within a tier currently have identical basic
stats and ordinary vanilla tool behavior. Tools have zero enchantability.

Copper has stone-level harvesting. Iron has iron-level harvesting and can
mine the common custom ores. Tier 5 pickaxes can mine obsidian and the rare custom
ores; tier 6 improves basic stats further. Forge tier ordering handles harvesting.

Tool defaults are grouped in `RpgBalanceConfig`; vanilla items cache these stats
at registration. Models reuse vanilla silhouettes and existing ingot textures.
Armor retains its own tier numbering and early crafting-table recipes.

## Validation

The opt-in checks in `tools/validation/ToolProgressionValidation.java` cover all
45 custom tools, vanilla wood/stone/iron crafting, and 40 strict smithing upgrades, preserved item data and wear, repairs,
attributes, and harvesting. They also check twelve early armor recipes and all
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

# Tool progression

Tools and swords use the same five progression tiers as armor. Wood and Stone
share Tier 1. The tool kind stays the same throughout each upgrade.

| Tool tier | Material | How to obtain | Durability | Mining speed |
| --- | --- | --- | --- | --- |
| 1 | Wood | Vanilla crafting recipe | 59 | 2 |
| 1 | Stone | Vanilla crafting recipe | 131 | 4 |
| 2 | Copper | Stone tool + Copper template + Copper Ingot | 190 | 5 |
| 3 | Iron | Copper tool + Iron template + Iron Ingot | 250 | 6 |
| 4 | Silver, Uru, Steel, Tungsten | Iron tool + matching template + ingot | 1,561 base | 8 base |
| 5 | Mithril, Runic, Orichalcum, Adamantite | Corresponding Tier 4 tool + matching template + ingot | 2,300 base | 10 base |

The Tier 4 to Tier 5 paths are strict.

- Silver → Mithril
- Uru → Runic
- Steel → Orichalcum
- Tungsten → Adamantite

Tier 2 is the start of tool smithing. Every upgrade requires the matching tool
kind and the destination material's template and ingot. For example, a Runic
pickaxe needs an Uru pickaxe, a Runic Upgrade Template, and a Runic Ingot.

Use the smithing table's Equipment Upgrade screen. Its inputs are template,
previous equipment, and ingot. The existing three-input recipe system supports
both armor and tools. Upgrading consumes one of each input and preserves item data
and proportional durability wear. Iron tools repair with iron; other tools
repair with their own ingot.

Hold Shift while hovering a Tier 4 or 5 item to see its material bonus. Silver
and Mithril boost mining speed. Uru and Runic apply innate Looting I and II when
held for a kill. Steel and Orichalcum increase attack damage, and Tungsten and
Adamantite increase durability.

Gold, Diamond, and Netherite swords, pickaxes, axes, shovels, and hoes are outside
the active progression. They are hidden from creative tabs, removed from entities,
dropped items, inventories, trades, and crafting results, and their vanilla crafting
or smithing recipes are disabled. Wood, Stone, Copper, and Iron remain the valid
early tool tiers around the custom smithing branches.

Copper has stone-level harvesting. Iron has iron-level harvesting and can
mine the common custom ores. Tier 4 pickaxes can mine obsidian and the rare custom
ores. Tier 5 improves basic stats further. Forge tier ordering handles harvesting.

Tool defaults are grouped in `RpgBalanceConfig`; vanilla items cache these stats
at registration. Models reuse vanilla silhouettes and existing ingot textures.

## Validation

The opt-in `tools/validation/ToolProgressionValidation.java` runner predates
the shared tier numbering and still expects the old early armor recipes.

With a local test EULA accepted and local server properties configured in
`build/tool-validation-runtime`, run:

```text
./gradlew.bat --init-script tools/validation/tools.init.gradle runServer
```

The test writes `tool-validation.txt` and stops the isolated server on success.
Its subscriber is excluded from normal builds. Run a normal build afterward to
remove the validation classes from compilation output.

Previously saved chainmail tools are remapped to vanilla iron tools.

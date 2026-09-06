"""Generate ordinary crafting-table armor recipes for tiers two and three."""

from generate_ore_resources import write_json


PATTERNS = {
    "helmet": ["MMM", "M M"],
    "chestplate": ["M M", "MMM", "MMM"],
    "leggings": ["MMM", "M M", "M M"],
    "boots": ["M M", "M M"],
}


def main():
    # Leather (tier one) uses Minecraft's own recipes, without an override.
    for material, namespace, ingot in (("copper", "tierborne", "copper"),
                                        ("chainmail", "minecraft", "iron")):
        for piece, pattern in PATTERNS.items():
            name = f"{material}_{piece}"
            recipe = f"tierborne:armor/{name}"
            ingredient = f"minecraft:{ingot}_ingot"
            write_json(f"data/tierborne/recipes/armor/{name}.json", {
                "type": "minecraft:crafting_shaped", "pattern": pattern,
                "key": {"M": {"item": ingredient}},
                "result": {"item": f"{namespace}:{name}"}
            })
            write_json(f"data/tierborne/advancements/recipes/armor/{name}.json", {
                "parent": "minecraft:recipes/root", "rewards": {"recipes": [recipe]},
                "criteria": {
                    "has_ingot": {"trigger": "minecraft:inventory_changed",
                                  "conditions": {"items": [{"items": [ingredient]}]}},
                    "has_the_recipe": {"trigger": "minecraft:recipe_unlocked",
                                       "conditions": {"recipe": recipe}}
                },
                "requirements": [["has_ingot", "has_the_recipe"]]
            })


if __name__ == "__main__":
    main()

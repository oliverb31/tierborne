"""Generate the leather-to-copper armor smithing recipes and unlocks."""

from generate_ore_resources import write_json


def main():
    ingredient = "minecraft:copper_ingot"
    for piece in ("helmet", "chestplate", "leggings", "boots"):
        path = f"armor_upgrade/leather_to_copper_{piece}"
        recipe = f"tierborne:{path}"
        write_json(f"data/tierborne/recipes/{path}.json", {
            "type": "tierborne:armor_upgrade",
            "template": {"item": "tierborne:copper_upgrade_template"},
            "base": {"item": f"minecraft:leather_{piece}"},
            "material": {"item": ingredient},
            "result": {"item": f"tierborne:copper_{piece}"}
        })
        write_json(f"data/tierborne/advancements/recipes/armor/copper_{piece}.json", {
            "parent": "minecraft:recipes/root",
            "rewards": {"recipes": [recipe]},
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

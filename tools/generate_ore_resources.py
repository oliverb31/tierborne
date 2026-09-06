"""Generate Tierborne's Forge 1.19.2 ore data and native block models."""

import json
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1] / "src/main/resources"
TIER_4 = ("silver", "uru", "steel", "tungsten")
TIER_5 = ("mithril", "runic", "orichalcum", "adamantite")


def write_json(path, value):
    destination = ROOT / path
    destination.parent.mkdir(parents=True, exist_ok=True)
    destination.write_text(json.dumps(value, indent=2) + "\n", encoding="utf-8")


def write_tag(namespace, registry, name, values):
    write_json(f"data/{namespace}/tags/{registry}/{name}.json",
               {"replace": False, "values": values})


def ore_model(tier):
    """Reuse stone and existing ingot art, with pixel-sized mineral faces."""
    faces = ("down", "up", "north", "south", "west", "east")
    elements = [{"from": [0, 0, 0], "to": [16, 16, 16], "faces": {
        face: {"texture": "#stone", "cullface": face} for face in faces
    }}]
    patches = ([(2, 3, 3, 2), (10, 2, 2, 3), (6, 7, 3, 3),
                (2, 12, 2, 2), (11, 10, 3, 2), (8, 13, 2, 1)] if tier == 4 else
               [(3, 2, 2, 4), (5, 5, 2, 3), (7, 7, 3, 2),
                (10, 8, 2, 4), (12, 11, 2, 3)])
    for x, y, width, height in patches:
        # A tiny offset prevents coplanar flicker against the stone cube.
        for face in faces:
            if face in ("north", "south"):
                z = -0.01 if face == "north" else 16.01
                start, end = [x, y, z], [x + width, y + height, z]
            elif face in ("west", "east"):
                z = -0.01 if face == "west" else 16.01
                start, end = [z, y, x], [z, y + height, x + width]
            else:
                z = -0.01 if face == "down" else 16.01
                start, end = [x, z, y], [x + width, z, y + height]
            elements.append({"from": start, "to": end, "faces": {
                face: {"uv": [7, 7, 10, 10], "texture": "#mineral", "cullface": face}
            }})
    return {"parent": "minecraft:block/block", "textures": {"particle": "#stone"},
            "elements": elements}


def generate_feature(metal, suffix, size, discard, height, frequency=None):
    name = f"ore_{metal}_{suffix}"
    targets = [{"target": {"predicate_type": "minecraft:tag_match",
                            "tag": f"minecraft:{base}_ore_replaceables"},
                "state": {"Name": f"tierborne:{prefix}{metal}_ore"}}
               for base, prefix in (("stone", ""), ("deepslate", "deepslate_"))]
    write_json(f"data/tierborne/worldgen/configured_feature/{name}.json", {
        "type": "minecraft:ore" if metal in TIER_4 else "minecraft:scattered_ore",
        "config": {"size": size, "discard_chance_on_air_exposure": discard,
                   "targets": targets}
    })
    placements = [] if frequency is None else [frequency]
    placements.extend([{"type": "minecraft:in_square"},
                       {"type": "minecraft:height_range", "height": height},
                       {"type": "minecraft:biome"}])
    write_json(f"data/tierborne/worldgen/placed_feature/{name}.json", {
        "feature": f"tierborne:{name}", "placement": placements
    })
    return f"tierborne:{name}"


def raw_ore_model():
    # Uneven mineral chunks built from native model elements and existing ingot art.
    elements = []
    for x, y, width, height, sample in (
        (3, 3, 7, 2, 9), (2, 5, 11, 3, 9), (3, 8, 11, 3, 9), (5, 11, 7, 2, 9),
        (4, 5, 7, 4, 7), (5, 9, 7, 2, 7), (6, 11, 4, 1, 7),
        (4, 8, 3, 2, 8), (7, 10, 3, 1, 8), (10, 6, 2, 2, 7),
    ):
        z = {9: 7.0, 7: 6.9, 8: 6.8}[sample]
        elements.append({"from": [x, y, z], "to": [x + width, y + height, 16 - z],
                         "faces": {face: {"texture": "#mineral", "uv": [sample, sample, sample + 1, sample + 1]}
                                   for face in ("north", "south", "up", "down", "east", "west")}})
    return {"parent": "minecraft:block/block", "gui_light": "front",
            "textures": {"particle": "#mineral"}, "elements": elements,
            "display": {"gui": {"rotation": [0, 0, 0], "scale": [1, 1, 1]},
                        "ground": {"translation": [0, 2, 0], "scale": [0.5, 0.5, 0.5]}}}


def main():
    all_ores, tier_4_ores, tier_5_ores, features = [], [], [], []
    translations = {}
    write_json("assets/tierborne/models/item/raw_ore.json", raw_ore_model())
    for tier in (4, 5):
        write_json(f"assets/tierborne/models/block/tier_{tier}_ore.json", ore_model(tier))
    for metal in TIER_4 + TIER_5:
        tier = 4 if metal in TIER_4 else 5
        raw_item = f"tierborne:raw_{metal}"
        translations[f"item.tierborne.raw_{metal}"] = f"Raw {metal.title()}"
        write_json(f"assets/tierborne/models/item/raw_{metal}.json", {
            "parent": "tierborne:item/raw_ore", "textures": {"mineral": f"tierborne:item/{metal}_ingot"}
        })
        write_tag("forge", "items", f"raw_materials/{metal}", [raw_item])
        variants = []
        for prefix in ("", "deepslate_"):
            name = f"{prefix}{metal}_ore"
            item = f"tierborne:{name}"
            variants.append(item)
            all_ores.append(item)
            (tier_4_ores if tier == 4 else tier_5_ores).append(item)
            translations[f"block.tierborne.{name}"] = name.replace("_", " ").title()
            write_json(f"assets/tierborne/blockstates/{name}.json", {
                "variants": {"": {"model": f"tierborne:block/{name}"}}
            })
            write_json(f"assets/tierborne/models/block/{name}.json", {
                "parent": f"tierborne:block/tier_{tier}_ore",
                "textures": {"stone": "minecraft:block/deepslate" if prefix else "minecraft:block/stone",
                             "mineral": f"tierborne:item/{metal}_ingot"}
            })
            write_json(f"assets/tierborne/models/item/{name}.json", {
                "parent": f"tierborne:block/{name}"
            })
            write_json(f"data/tierborne/loot_tables/blocks/{name}.json", {
                "type": "minecraft:block", "pools": [{"rolls": 1,
                    "entries": [{"type": "minecraft:alternatives", "children": [
                        {"type": "minecraft:item", "name": item, "conditions": [{
                            "condition": "minecraft:match_tool", "predicate": {"enchantments": [{
                                "enchantment": "minecraft:silk_touch", "levels": {"min": 1}}]}}]},
                        {"type": "minecraft:item", "name": raw_item, "functions": [
                            {"function": "minecraft:apply_bonus", "enchantment": "minecraft:fortune",
                             "formula": "minecraft:ore_drops"},
                            {"function": "minecraft:explosion_decay"}]}]}]}]
            })
        for registry in ("blocks", "items"):
            write_tag("forge", registry, f"ores/{metal}", variants)
        for recipe, time in (("smelting", 200), ("blasting", 100)):
            write_json(f"data/tierborne/recipes/{metal}_ingot_from_{recipe}_ore.json", {
                "type": f"minecraft:{recipe}", "group": f"{metal}_ingot",
                "ingredient": {"tag": f"forge:ores/{metal}"},
                "result": f"tierborne:{metal}_ingot", "experience": 1.0, "cookingtime": time
            })
            recipe_name = f"{metal}_ingot_from_{recipe}_raw"
            write_json(f"data/tierborne/recipes/{recipe_name}.json", {
                "type": f"minecraft:{recipe}", "group": f"{metal}_ingot",
                "ingredient": {"item": raw_item}, "result": f"tierborne:{metal}_ingot",
                "experience": 1.0, "cookingtime": time
            })
            write_json(f"data/tierborne/advancements/recipes/raw_materials/{recipe_name}.json", {
                "parent": "minecraft:recipes/root", "rewards": {"recipes": [f"tierborne:{recipe_name}"]},
                "criteria": {"has_raw_material": {"trigger": "minecraft:inventory_changed",
                             "conditions": {"items": [{"items": [raw_item]}]}}},
                "requirements": [["has_raw_material"]]
            })
        if tier == 4:
            # Identical to the three vanilla 1.19.2 diamond placement passes.
            height = {"type": "minecraft:trapezoid", "min_inclusive": {"above_bottom": -80},
                      "max_inclusive": {"above_bottom": 80}, "plateau": 0}
            for suffix, size, discard, frequency in (
                ("small", 4, 0.5, {"type": "minecraft:count", "count": 7}),
                ("large", 12, 0.7, {"type": "minecraft:rarity_filter", "chance": 9}),
                ("buried", 8, 1.0, {"type": "minecraft:count", "count": 4}),
            ):
                features.append(generate_feature(metal, suffix, size, discard, height, frequency))
        else:
            # Ancient debris's two scattered passes, shifted into Overworld bedrock depths.
            features.append(generate_feature(metal, "deep", 3, 1.0, {
                "type": "minecraft:trapezoid", "min_inclusive": {"absolute": -56},
                "max_inclusive": {"absolute": -40}, "plateau": 0
            }))
            features.append(generate_feature(metal, "rare", 2, 1.0, {
                "type": "minecraft:uniform", "min_inclusive": {"absolute": -56},
                "max_inclusive": {"absolute": 16}
            }))
    write_tag("minecraft", "blocks", "mineable/pickaxe", all_ores)
    write_tag("minecraft", "blocks", "needs_iron_tool", tier_4_ores)
    write_tag("minecraft", "blocks", "needs_diamond_tool", tier_5_ores)
    for registry in ("blocks", "items"):
        write_tag("forge", registry, "ores", [f"#forge:ores/{metal}" for metal in TIER_4 + TIER_5])
    write_tag("forge", "items", "raw_materials", [f"#forge:raw_materials/{metal}" for metal in TIER_4 + TIER_5])
    write_json("data/tierborne/forge/biome_modifier/add_overworld_ores.json", {
        "type": "forge:add_features", "biomes": "#minecraft:is_overworld",
        "features": features, "step": "underground_ores"
    })
    # Preserve the existing language file's formatting and unrelated changes.
    language_path = ROOT / "assets/tierborne/lang/en_us.json"
    language = language_path.read_text(encoding="utf-8")
    current = json.loads(language)
    additions = {key: value for key, value in translations.items() if key not in current}
    if additions:
        language = language.rstrip().removesuffix("}").rstrip()
        language += ",\n" + json.dumps(additions, indent=2)[2:]
        language_path.write_text(language + "\n", encoding="utf-8")


if __name__ == "__main__":
    main()

"""Generate tool recipes and native models using existing Minecraft silhouettes."""

import argparse
import io
import json
from pathlib import Path
import zipfile

from PIL import Image

from generate_ore_resources import ROOT, TIER_4, TIER_5, write_json


TOOLS = {
    "sword": ["M", "M", "S"],
    "pickaxe": ["MMM", " S ", " S "],
    "axe": ["MM", "MS", " S"],
    "shovel": ["M", "S", "S"],
    "hoe": ["MM", " S", " S"],
}

PREVIOUS_MATERIAL = {
    "silver": "iron", "uru": "iron", "steel": "iron", "tungsten": "iron",
    "mithril": "silver", "runic": "uru", "orichalcum": "steel", "adamantite": "tungsten",
}


def tool_model(archive, tool, display):
    # Convert the existing vanilla silhouette to pixel-sized native model elements.
    # The wooden handle uses the original texture; metal faces sample our ingot art.
    texture = f"assets/minecraft/textures/item/diamond_{tool}.png"
    source = Image.open(io.BytesIO(archive.read(texture))).convert("RGBA")
    elements = []
    for y in range(16):
        for x in range(16):
            red, green, blue, alpha = source.getpixel((x, y))
            if alpha < 128:
                continue
            mineral = blue > red and green > red
            if mineral:
                sample = (8, 8) if green > 200 else (7, 7) if green > 100 else (9, 9)
                uv = [sample[0], sample[1], sample[0] + 1, sample[1] + 1]
                material = "#mineral"
            else:
                uv = [x, y, x + 1, y + 1]
                material = "#handle"
            faces = {face: {"texture": material, "uv": uv}
                     for face in ("north", "south", "up", "down", "east", "west")}
            elements.append({"from": [x, 15 - y, 7.5], "to": [x + 1, 16 - y, 8.5],
                             "faces": faces})
    return {"gui_light": "front", "textures": {
                "particle": "#mineral", "handle": f"minecraft:item/diamond_{tool}"},
            "display": display, "elements": elements}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--minecraft-assets", type=Path, default=Path.home() /
                        ".gradle/caches/forge_gradle/minecraft_repo/versions/1.19.2/client-extra.jar")
    args = parser.parse_args()
    translations = {}
    with zipfile.ZipFile(args.minecraft_assets) as archive:
        display = json.loads(archive.read("assets/minecraft/models/item/handheld.json"))["display"]
        display.update({
            "gui": {"rotation": [0, 0, 0], "translation": [0, 0, 0], "scale": [1, 1, 1]},
            "ground": {"translation": [0, 2, 0], "scale": [0.5, 0.5, 0.5]},
            "fixed": {"rotation": [0, 180, 0], "scale": [1, 1, 1]},
            "head": {"rotation": [0, 180, 0], "translation": [0, 13, 7], "scale": [1, 1, 1]},
        })
        for tool in TOOLS:
            write_json(f"assets/tierborne/models/item/tool_{tool}.json", tool_model(archive, tool, display))
    for metal in ("copper",) + TIER_4 + TIER_5:
        namespace = "minecraft" if metal == "copper" else "tierborne"
        ingot_metal = metal
        ingot = f"{namespace}:{ingot_metal}_ingot"
        for tool, pattern in TOOLS.items():
            name = f"{metal}_{tool}"
            translations[f"item.tierborne.{name}"] = name.replace("_", " ").title()
            write_json(f"assets/tierborne/models/item/{name}.json", {
                "parent": f"tierborne:item/tool_{tool}",
                "textures": {"mineral": f"{namespace}:item/{ingot_metal}_ingot"}
            })
            recipe = {
                "type": "minecraft:crafting_shaped", "pattern": pattern,
                "key": {"M": {"item": ingot}, "S": {"item": "minecraft:stick"}},
                "result": {"item": f"tierborne:{name}"}
            } if metal == "copper" else {
                "type": "tierborne:armor_upgrade",
                "template": {"item": f"tierborne:{metal}_upgrade_template"},
                "base": {"item": f"{'minecraft' if PREVIOUS_MATERIAL[metal] == 'iron' else 'tierborne'}:{PREVIOUS_MATERIAL[metal]}_{tool}"},
                "material": {"item": ingot},
                "result": {"item": f"tierborne:{name}"}
            }
            write_json(f"data/tierborne/recipes/tools/{name}.json", recipe)
            write_json(f"data/tierborne/advancements/recipes/tools/{name}.json", {
                "parent": "minecraft:recipes/root",
                "rewards": {"recipes": [f"tierborne:tools/{name}"]},
                "criteria": {
                    "has_ingot": {"trigger": "minecraft:inventory_changed",
                                  "conditions": {"items": [{"items": [ingot]}]}},
                    "has_the_recipe": {"trigger": "minecraft:recipe_unlocked",
                                       "conditions": {"recipe": f"tierborne:tools/{name}"}}
                },
                "requirements": [["has_ingot", "has_the_recipe"]]
            })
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

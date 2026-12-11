"""Count ores in fully generated chunks of a saved Java Edition region directory."""

import argparse
from collections import Counter
import gzip
import io
from pathlib import Path
import zlib

from inspect_schematic import read_number, read_payload, read_string


def read_chunks(region):
    data = region.read_bytes()
    for slot in range(1024):
        entry = data[slot * 4:slot * 4 + 4]
        offset = int.from_bytes(entry[:3], "big") * 4096
        if not offset:
            continue
        length = int.from_bytes(data[offset:offset + 4], "big")
        compression = data[offset + 4]
        payload = data[offset + 5:offset + 4 + length]
        if compression == 1:
            payload = gzip.decompress(payload)
        elif compression == 2:
            payload = zlib.decompress(payload)
        elif compression != 3:
            raise ValueError(f"Unsupported region compression {compression}: {region}")
        stream = io.BytesIO(payload)
        tag_type = read_number(stream, "b")
        read_string(stream)
        yield read_payload(stream, tag_type)


def count_ores(directory):
    counts = Counter()
    chunks = 0
    for region in sorted(directory.glob("*.mca")):
        for chunk in read_chunks(region):
            if chunk.get("Status") not in ("full", "minecraft:full"):
                continue
            chunks += 1
            for section in chunk.get("sections", []):
                states = section.get("block_states", {})
                palette = states.get("palette", [])
                wanted = {index: state["Name"] for index, state in enumerate(palette)
                          if state["Name"].endswith("_ore") or state["Name"] == "minecraft:ancient_debris"}
                if not wanted:
                    continue
                if len(palette) == 1:
                    counts[wanted[0]] += 4096
                    continue
                bits = max(4, (len(palette) - 1).bit_length())
                per_long = 64 // bits
                mask = (1 << bits) - 1
                packed = states["data"]
                for index in range(4096):
                    palette_index = (packed[index // per_long] >> ((index % per_long) * bits)) & mask
                    if palette_index in wanted:
                        counts[wanted[palette_index]] += 1
    return chunks, counts


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("region_directory", type=Path)
    args = parser.parse_args()
    chunks, counts = count_ores(args.region_directory)
    if not chunks:
        parser.error("No fully generated chunks found; stop/save the test world first.")
    print(f"Fully generated chunks: {chunks}")
    combined = Counter()
    for block, amount in counts.items():
        combined[block.replace(":deepslate_", ":")] += amount
    for block, amount in sorted(combined.items()):
        print(f"{block}: {amount} blocks ({amount / chunks:.2f} per chunk)")


if __name__ == "__main__":
    main()

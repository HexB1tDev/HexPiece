# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""
HexPiece: the gilded stone of the old world's statues (PieceBlocks), gold leaf laid over plain stone long ago: four faces of what has kept its
leaf and four of what has lost half of it, so that no two blocks of a statue look alike.

Usage: python3 tools/gilt_textures.py [PREVIEW.png]
"""
import json
import math
import os
import random
import sys

from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ASSETS = os.path.join(ROOT, "src", "main", "resources", "assets", "hexhaki")
DATA = os.path.join(ROOT, "src", "main", "resources", "data")
N = 16
FACES = 4
LEAF = [(150, 104, 26), (194, 148, 34), (222, 178, 46), (240, 200, 62), (251, 220, 90), (255, 240, 150)]
STONE = [(94, 87, 76), (118, 110, 97), (136, 128, 112), (152, 144, 127)]


def smooth(rng, size):
    """Soft noise over a face, 0 to 1, {@code size} cells across."""
    grid = [[rng.random() for _ in range(size + 1)] for _ in range(size + 1)]
    out = [[0.0] * N for _ in range(N)]
    for y in range(N):
        for x in range(N):
            u, v = (x + 0.5) * size / N, (y + 0.5) * size / N
            i, j = int(u), int(v)
            a, b = u - i, v - j
            a, b = a * a * (3 - 2 * a), b * b * (3 - 2 * b)
            out[y][x] = (grid[j][i] * (1 - a) + grid[j][i + 1] * a) * (1 - b) + (grid[j + 1][i] * (1 - a) + grid[j + 1][i + 1] * a) * b
    return out


def face(seed, lost, edge):
    """One dressed stone: its leaf holds on the face and goes first along the edges ({@code edge}: how much sooner), {@code lost} of it in all."""
    rng = random.Random(seed)
    broad, fine, wear, chips = smooth(rng, 2), smooth(rng, 5), smooth(rng, 3 if lost > 0.2 else 4), smooth(rng, 7)
    rough = 0.16 if lost > 0.2 else 0.4  # where much is gone it is gone in broad flakes
    worn = {}
    for y in range(N):
        for x in range(N):
            near = min(x, y, N - 1 - x, N - 1 - y)
            across, down = min(x, N - 1 - x), min(y, N - 1 - y)
            corner = max(0.0, 1.0 - math.hypot(across, down) / 5.0)
            worn[x, y] = (1.0 - rough) * wear[y][x] + rough * chips[y][x] + edge * (0.42 * max(0.0, 1.0 - near / 2.6) + 0.36 * corner)
    cut = sorted(worn.values())[int(N * N * (1.0 - lost)) - 1]
    gone = {at: w > cut for at, w in worn.items()}
    img = Image.new("RGB", (N, N))
    for (x, y), bare in gone.items():
        k = rng.random()
        up, down = gone.get((x, y - 1), bare), gone.get((x, y + 1), bare)
        left, right = gone.get((x - 1, y), bare), gone.get((x + 1, y), bare)
        light = (1.0 if y == 0 or x == 0 else 0.0) - (1.0 if y == N - 1 or x == N - 1 else 0.0)
        if bare:
            q = 1.5 + 1.6 * (fine[y][x] - 0.5) + 0.5 * light + (0.6 if k > 0.86 else 0.0) - (1.1 if not up or not left else 0.0)
            c = STONE[max(0, min(3, int(round(q))))]
        else:
            # the sheen lies across the face from its upper left
            q = 3.1 + 1.5 * (0.5 - (x + y) / (2.0 * N - 2)) + 2.0 * (broad[y][x] - 0.5) + 0.8 * (fine[y][x] - 0.5) + 0.6 * light
            q += -1.2 if down or right else 0.7 if up or left else 0.0
            c = LEAF[max(0, min(5, int(round(q))))]
        img.putpixel((x, y), c)
    return img


BLOCKS = {"gilded_stone": (0.05, 1.0), "worn_gilded_stone": (0.38, 0.55)}
SEEDS = {"gilded_stone": [11, 12, 13, 14], "worn_gilded_stone": [51, 52, 44, 61]}
# out of a hundred of them, how many come off with a nugget's worth of leaf; the rest are the stone under it
NUGGETS = 0.06


def write(path, what):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        json.dump(what, f, indent=2)
        f.write("\n")


def main():
    made = {}
    for name, (lost, edge) in BLOCKS.items():
        for k in range(FACES):
            img = face(SEEDS[name][k], lost, edge)
            made[(name, k)] = img
            path = os.path.join(ASSETS, "textures", "block", f"{name}_{k}.png")
            os.makedirs(os.path.dirname(path), exist_ok=True)
            img.save(path, optimize=True)
            write(os.path.join(ASSETS, "models", "block", f"{name}_{k}.json"), {"parent": "minecraft:block/cube_all", "textures": {"all": f"hexhaki:block/{name}_{k}"}})
        write(os.path.join(ASSETS, "blockstates", name + ".json"),
              {"variants": {"": [{"model": f"hexhaki:block/{name}_{k}", **({"y": y} if y else {})} for k in range(FACES) for y in (0, 180)]}})
        write(os.path.join(ASSETS, "models", "item", name + ".json"), {"parent": f"hexhaki:block/{name}_0"})
        write(os.path.join(DATA, "hexhaki", "loot_tables", "blocks", name + ".json"), {"type": "minecraft:block", "pools": [{
            "rolls": 1.0, "bonus_rolls": 0.0,
            "entries": [{"type": "minecraft:alternatives", "children": [
                {"type": "minecraft:item", "name": "hexhaki:" + name, "conditions": [{"condition": "minecraft:match_tool", "predicate": {
                    "enchantments": [{"enchantment": "minecraft:silk_touch", "levels": {"min": 1}}]}}]},
                {"type": "minecraft:item", "name": "minecraft:gold_nugget", "conditions": [{"condition": "minecraft:random_chance", "chance": NUGGETS}]},
                {"type": "minecraft:item", "name": "minecraft:cobblestone", "conditions": [{"condition": "minecraft:survives_explosion"}]}]}]}]})
    write(os.path.join(DATA, "minecraft", "tags", "blocks", "mineable", "pickaxe.json"), {"replace": False, "values": ["hexhaki:" + n for n in BLOCKS]})
    if len(sys.argv) > 1:
        rng = random.Random(4)
        wall = Image.new("RGB", (N * 26, N * 12))
        for x in range(26):
            for y in range(12):
                share = 0.0 if x < 8 else 1.0 if x >= 18 else 0.2
                name = "worn_gilded_stone" if rng.random() < share else "gilded_stone"
                wall.paste(made[(name, rng.randrange(FACES))], (x * N, y * N))
        wall.resize((wall.width * 4, wall.height * 4), Image.NEAREST).save(sys.argv[1])


if __name__ == "__main__":
    main()

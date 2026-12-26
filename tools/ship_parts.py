#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""7.1.9: the parts a ship is built from: their recipes, their unlocks in the recipe book, item models, names and icons, all from one list
(src/main/resources/data/hexhaki/ship_parts.json, which the game reads too: fleet/ShipParts).

A part's recipe is a shaped one at the crafting table; a ship's takes her hull, masts, sails, helm, anchor and a banner of her side (black
for a pirate hull, white for a Marine one), a captains' design her own token in the banner's place (a feather for the Pipit and the Kestrel,
an emerald for the Clover, a crown's gold for the Crownwake). A recipe is told to the recipe book when one of its ingredients that is not a common material
is in the inventory (a part of common materials alone: when one of them is).

The icons are 16 x 16 pixel art drawn here by hand in the fittings' colours (tools/kit_icons.py), one row of pixels a string; the dark
outline round each is drawn by outline(). Written into src/main/resources (run it again after a change of the list or a drawing;
FleetTests compares the recipes with the list).

Usage: python3 tools/ship_parts.py [--preview OUT.png]
"""
import json
import os
import shutil
import sys

from PIL import Image

from kit_icons import PALETTE

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "src", "main", "resources")
LIST = os.path.join(RES, "data", "hexhaki", "ship_parts.json")
# materials anyone carries: having them tells nobody that a ship can be built
COMMON = ("minecraft:stick", "minecraft:string", "#minecraft:planks", "#minecraft:logs", "#minecraft:wool", "minecraft:iron_nugget")

ICONS = {
    # the keel: her backbone, the stem rising at the bow, an iron shoe under it
    "ship_keel": [
        "................",
        "............yy..",
        ".............yo.",
        ".............yo.",
        ".............yo.",
        ".............yo.",
        ".yo..........yo.",
        ".yo.........yyo.",
        ".yo.........yob.",
        ".yo........yyob.",
        ".yyyyyyyyyyyyob.",
        ".ooooooooooooob.",
        ".bBbbbBbbbBbbb..",
        ".wlmmmmmmmmmd...",
        "................",
        "................",
    ],
    # the frame: two ribs one behind the other, joined along the keel
    "ship_frame": [
        "................",
        "....bB.......bB.",
        "....bB.......bB.",
        "....bB.......bB.",
        ".yo.bB....yo.bB.",
        ".yo.bB....yo.bB.",
        ".yo.bB....yo.bB.",
        ".yo.bB....yo.bB.",
        ".yo..bB...yobBB.",
        ".yyo.bbB..yobB..",
        "..yo..bbbyyobB..",
        "..yyo...yyobB...",
        "...yyyyyyoob....",
        "....ooooobb.....",
        "......bbB.......",
        "................",
    ],
    # the planking: three boards, their nails in
    "ship_planking": [
        "................",
        "................",
        "....yyyyyyyyyyy.",
        "....ywyyyyyyywy.",
        "....ooooooooooo.",
        "................",
        "..eeeeeeeeeee...",
        "..ewyyyyyyywy...",
        "..yyyyyyyyyyo...",
        "................",
        "...yyyyyyyyyyy..",
        "...ywyyyyyyywy..",
        "...ooooooooooo..",
        "................",
        "................",
        "................",
    ],
    # a mast: her pole, a yard and the top, a stay to each side
    "ship_mast": [
        ".......g........",
        ".......yo.......",
        ".......yo.......",
        ".....oooooo.....",
        ".....bbbbbb.....",
        ".......yo.......",
        "..yyyyyyyyyyyo..",
        "..ooooooooooob..",
        "..h....yo....H..",
        "..h....yo....H..",
        "...h...yo...H...",
        "...h...yo...H...",
        "....h..yo..H....",
        "....h.mlmm.H....",
        "......mdmd......",
        "................",
    ],
    # a sail filled on her yard
    "ship_sail": [
        "................",
        ".yyyyyyyyyyyyyo.",
        ".oooooooooooooB.",
        "..hccccccccccH..",
        "..hccccccccccH..",
        "..hcccccccccCH..",
        ".hcccccccccccCH.",
        ".hccccccccccCCH.",
        ".hcccccccccccCH.",
        ".hccccccccccCCH.",
        "..hccccccccCCH..",
        "..hcccccccCCCH..",
        "..hCCCCCCCCCCH..",
        "..HHHHHHHHHHHH..",
        "................",
        "................",
    ],
    # the anchor: ring, wooden stock, shank and flukes
    "ship_anchor": [
        "................",
        ".......lm.......",
        "......l..m......",
        "......l..m......",
        ".......lm.......",
        "...yyyyyyyyyo...",
        "...oooooooobb...",
        ".......lm.......",
        ".......lm.......",
        ".w.....lm.....l.",
        ".lw....lm....lm.",
        ".llm...lm...lmd.",
        "..llm..lm..lmd..",
        "...llmmlmmmmd...",
        ".....mmmmdd.....",
        "................",
    ],
    # the hulls, broadside on, the bow to the right: a sloop's open boat, a brig with her cabin, a flagship of two gun decks
    "ship_hull_sloop": [
        "................",
        "................",
        "................",
        "................",
        "................",
        "..............y.",
        ".o...........yy.",
        ".oo.........yyo.",
        ".gggggggggggggo.",
        ".oyyoyyyoyyyoo..",
        "..ooooooooooob..",
        "..obbbobbbobb...",
        "...bbbbbbbbB....",
        "....BBBBBBB.....",
        "................",
        "................",
    ],
    "ship_hull_brig": [
        "................",
        "................",
        "................",
        ".rrrrr..........",
        ".ooooo........g.",
        ".oeoeo.......yy.",
        ".ooooo......yyo.",
        ".gggggggggggggo.",
        ".yyyyyyyyyyyyyo.",
        ".okookookookoo..",
        ".oooooooooooob..",
        "..gggggggggggb..",
        "..bbobbbobbbb...",
        "...bbbbbbbbB....",
        "....BBBBBBB.....",
        "................",
    ],
    "ship_hull_flagship": [
        "................",
        ".rrrr...........",
        ".gggg.........g.",
        ".oeoe........gg.",
        ".oooorrr.....g..",
        ".oeoeooo....yy..",
        ".oooooeo...yyoo.",
        ".gggggggggggggo.",
        ".okookookookoob.",
        ".oooooooooooob..",
        ".ggggggggggggb..",
        "..kookookookb...",
        "..bbobbbobbbb...",
        "...RRRRRRRRR....",
        "....RRRRRRR.....",
        "................",
    ],
}


def wheel():
    """The helm: a wheel of four spokes and eight handles in a brass-bound rim, clear between its spokes."""
    rows = [["."] * 16 for _ in range(16)]
    for y in range(16):
        for x in range(16):
            dx, dy = x - 7.5, y - 7.5
            d = (dx * dx + dy * dy) ** 0.5
            slant = abs(abs(dx) - abs(dy)) < 0.1
            if (abs(dx) < 0.6 or abs(dy) < 0.6) and d < 6.8:
                rows[y][x] = "o" if min(dx, dy) < 0 and abs(min(dx, dy)) < 0.6 or max(dx, dy) < 0.6 else "b"
            elif slant and 5.4 < d < 6.6:
                rows[y][x] = "o"
            if 3.7 <= d < 5.2:
                rows[y][x] = "e" if dy < -2 and dx < 2 else "y" if dy < 2.5 else "o"
            if d < 1.0:
                rows[y][x] = "g"
    return ["".join(r) for r in rows]


ICONS["ship_wheel"] = wheel()


def load():
    with open(LIST, encoding="utf-8") as f:
        return json.load(f)


# ---------------------------------------------------------------------------------------------------------------- recipes

def recipe(pattern, key, result, hull=None):
    used = {}
    for row in pattern:
        for ch in row:
            if ch != " " and ch not in used:
                item = f"hexhaki:{hull}" if ch == "H" else key[ch]
                used[ch] = {"tag": item[1:]} if item.startswith("#") else {"item": item}
    return {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": pattern, "key": used, "result": {"item": result, "count": 1}}


def unlock(rid, made):
    asked = sorted({"#" + v["tag"] if "tag" in v else v["item"] for v in made["key"].values()})
    asked = [a for a in asked if a not in COMMON] or asked
    criteria = {}
    for a in asked:
        items = {"tag": a[1:]} if a.startswith("#") else {"items": [a]}
        criteria["has_" + a.rsplit(":", 1)[1]] = {"trigger": "minecraft:inventory_changed", "conditions": {"items": [items]}}
    criteria["has_the_recipe"] = {"trigger": "minecraft:recipe_unlocked", "conditions": {"recipe": rid}}
    return {"parent": "minecraft:recipes/root", "criteria": criteria, "requirements": [sorted(criteria)], "rewards": {"recipes": [rid]}}


# ---------------------------------------------------------------------------------------------------------------- the icons

def outline(rows):
    """The drawing with a dark pixel round it wherever it meets the clear outside it (the clear within a wheel's rim is left clear)."""
    outside = {(x, y) for x in range(-1, 17) for y in (-1, 16)}
    work = list(outside)
    while work:
        x, y = work.pop()
        for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            at = (x + dx, y + dy)
            if at not in outside and -1 <= at[0] <= 16 and -1 <= at[1] <= 16 and (
                    not (0 <= at[0] < 16 and 0 <= at[1] < 16) or rows[at[1]][at[0]] == "."):
                outside.add(at)
                work.append(at)
    out = [list(r) for r in rows]
    for x, y in outside:
        if 0 <= x < 16 and 0 <= y < 16 and any(0 <= x + dx < 16 and 0 <= y + dy < 16 and rows[y + dy][x + dx] != "."
                                               for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
            out[y][x] = "k"
    return out


def icon(item):
    rows = ICONS[item]
    if len(rows) != 16 or any(len(r) != 16 for r in rows):
        raise ValueError(f"{item}: its drawing is not 16 by 16: {[(i, len(r)) for i, r in enumerate(rows) if len(r) != 16]}")
    im = Image.new("RGBA", (16, 16))
    for y, row in enumerate(outline(rows)):
        for x, ch in enumerate(row):
            if PALETTE[ch]:
                im.putpixel((x, y), PALETTE[ch] + (255,))
    return im


def write(path, data):
    path = os.path.join(RES, path)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        f.write(data)


def main():
    data = load()
    key = data["key"]
    if "--preview" in sys.argv:
        items = [p["id"] for p in data["parts"]]
        sheet = Image.new("RGBA", (6 * 200, (len(items) + 5) // 6 * 220), (139, 139, 139, 255))
        for i, item in enumerate(items):
            x, y = i % 6 * 200, i // 6 * 220
            sheet.alpha_composite(icon(item).resize((192, 192), Image.NEAREST), (x + 4, y + 4))
            sheet.alpha_composite(icon(item), (x + 4, y + 200))
        sheet.save(sys.argv[sys.argv.index("--preview") + 1])
        return
    for old in ("data/hexhaki/recipes/ships", "data/hexhaki/advancements/recipes/ships"):
        shutil.rmtree(os.path.join(RES, old), ignore_errors=True)  # this tool's own output, written again below

    def told(name, made):
        write(f"data/hexhaki/recipes/ships/{name}.json", json.dumps(made, indent=2) + "\n")
        write(f"data/hexhaki/advancements/recipes/ships/{name}.json", json.dumps(unlock(f"hexhaki:ships/{name}", made), indent=1) + "\n")
    names = {}
    for part in data["parts"]:
        pid = part["id"]
        names[f"item.hexhaki.{pid}"] = part["name"]
        told(pid, recipe(part["pattern"], key, f"hexhaki:{pid}"))
        write(f"assets/hexhaki/models/item/{pid}.json", json.dumps(
            {"parent": "minecraft:item/generated", "textures": {"layer0": f"hexhaki:item/fleet/{pid}"}}, indent=2) + "\n")
        icon(pid).save(os.path.join(RES, "assets", "hexhaki", "textures", "item", "fleet", pid + ".png"))
    for ship, made in data["ships"].items():
        told(f"fleet_{ship}", recipe(made["pattern"], key, f"hexhaki:fleet_{ship}", made["hull"]))
    print(json.dumps(names, indent=2))


if __name__ == "__main__":
    main()

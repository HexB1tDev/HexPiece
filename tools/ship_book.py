#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The Sea Living book's Ships tab (assets/hexhaki/cooking/ships.tsv, read by cooking/SeaBook beside book.tsv): every recipe a ship takes, read
from the very recipe files the game loads. The ships and their parts (data/hexhaki/recipes/ships), what is fired, thrown and boarded with
(GEAR), the figureheads and the furniture. Tab-separated, as book.tsv:
  R recipe, makes, count, station, ticks, grid, things   an ingredient that may be any of several is its tag, "#minecraft:planks"
  S item, chapter                                        the tab's list, in this order
  G tag, name, icon                                      what a tag is called and shown as
  N item, name

Usage: python3 tools/ship_book.py JAR   writes the table under src/main/resources from a finished jar; build.py fails if it is not the jar's own.
"""
import json
import os
import sys
import zipfile

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ENTRY = "assets/hexhaki/cooking/ships.tsv"
RECIPES = "data/hexhaki/recipes/"
LANG = "assets/hexhaki/lang/en_us.json"
SHIPS = ("pipit", "cinderfin_sloop", "tern_patrol_cutter", "kestrel", "pirate_brig", "marine_patrol_brig", "clover", "crownwake", "vermilion_wyrm",
         "g8_breakwater", "grand_clover")
PARTS = ("keel", "frame", "planking", "mast", "sail", "wheel", "anchor", "hull_sloop", "hull_brig", "hull_flagship")
GEAR = ("fleet_cannonball", "fleet_boarding_hook", "fleet_crate_spear", "bullet")
GROUPS = {"minecraft:planks": ("Planks (any wood)", "minecraft:oak_planks"), "minecraft:logs": ("Logs (any wood)", "minecraft:oak_log"),
          "minecraft:wool": ("Wool (any colour)", "minecraft:white_wool")}


def short(item):
    return item[8:] if item.startswith("hexhaki:") else item


def cell(ingredient, entry):
    if "tag" in ingredient:
        if ingredient["tag"] not in GROUPS:
            raise RuntimeError(f"The Ships tab has no name for the tag {ingredient['tag']} of {entry}")
        return "#" + ingredient["tag"]
    return short(ingredient["item"])


def rows(entries):
    """The table's lines from {jar entry: bytes}."""
    folder = lambda name: sorted((n for n in entries if n.startswith(RECIPES + name + "/")), key=lambda n: n)
    ships = [RECIPES + f"ships/fleet_{s}.json" for s in SHIPS]
    parts = [RECIPES + f"ships/ship_{p}.json" for p in PARTS]
    if sorted(ships + parts) != folder("ships"):
        raise RuntimeError(f"The Ships tab does not list every ship and part: {sorted(set(folder('ships')) ^ set(ships + parts))}")
    lang = json.loads(entries[LANG].decode("utf-8"))
    chapters = [("ships", ships), ("parts", parts), ("gear", [RECIPES + g + ".json" for g in GEAR])]
    named = lambda e: lang["item." + json.loads(entries[e])["result"]["item"].replace(":", ".")]
    chapters += [("figureheads", sorted(folder("figurehead"), key=named)), ("furniture", sorted(folder("furniture"), key=named))]
    recipes, items, names = [], [], []
    for chapter, files in chapters:
        for entry in files:
            j = json.loads(entries[entry].decode("utf-8"))
            grid, things = "-", ""
            if j["type"] == "minecraft:crafting_shaped":
                keys = {k: cell(v, entry) for k, v in j["key"].items()}
                grid = "/".join(",".join("" if ch == " " else keys[ch] for ch in row) for row in j["pattern"])
            elif j["type"] == "minecraft:crafting_shapeless":
                things = ",".join(cell(i, entry) for i in j["ingredients"])
            else:
                raise RuntimeError(f"The Ships tab cannot show {entry}: {j['type']}")
            made = short(j["result"]["item"])
            recipes.append("\t".join(["R", entry[len(RECIPES):-5], made, str(j["result"].get("count", 1)), j["type"].split(":")[1], "0", grid, things]))
            items.append("\t".join(["S", made, chapter]))
            names.append("\t".join(["N", made, lang["item.hexhaki." + made]]))
    groups = ["\t".join(["G", "#" + tag, name, icon]) for tag, (name, icon) in GROUPS.items()]
    return recipes + items + groups + names


def table(entries):
    return ("\n".join(rows(entries)) + "\n").encode("utf-8")


def main():
    with zipfile.ZipFile(sys.argv[1]) as z:
        data = table({n: z.read(n) for n in z.namelist() if n == LANG or n.startswith(RECIPES)})
    path = os.path.join(ROOT, "src", "main", "resources", ENTRY)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "wb") as f:
        f.write(data)
    print(path, len(data.splitlines()), "lines")


if __name__ == "__main__":
    main()

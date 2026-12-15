#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""6.1.9: the wildlife's data (wild/WildKind holds the same species; WildTests checks they agree):

- their sound events in sounds.json (piece.wild.<id>.<use>, HexPiece's own clips in sounds/piece/wild/<id>_<use>[_<n>].ogg) and the
  folder's SOURCES.txt, their names, spawn eggs' names and subtitles in lang/en_us.json;
- each spawn egg's item model (the game's egg template, tinted by Forge);
- where they spawn: one Forge biome modifier per species and biome tag (data/hexhaki/forge/biome_modifier/wild_<id>_<n>.json),
  by TAGS, so every biome a mod tags so (Biomes O' Plenty, TerraBlender's) has them too, at low weights in small groups;
- what they drop (data/hexhaki/loot_tables/entities/<id>.json).

Usage: python3 tools/wild_data.py   (rewrites all of these; the clips must already be in sounds/piece/wild)
"""
import json
import os

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ASSETS = os.path.join(ROOT, "src", "main", "resources", "assets", "hexhaki")
DATA = os.path.join(ROOT, "src", "main", "resources", "data", "hexhaki")
WILD = os.path.join(ASSETS, "sounds", "piece", "wild")

# a bear's uses and subtitles
BEAR = {"ambient": "Bear grumbles", "hurt": "Bear roars in pain", "death": "Bear dies", "attack": "Bear swipes", "warn": "Bear roars"}

# id: (name, sea, uses with their subtitles, biome tags, weight, (least, most) in a group, drops [(item, least, most)])
SPECIES = {
    "frostfang": ("Frostfang Direwolf", False,
                  {"ambient": "Direwolf growls", "hurt": "Direwolf yelps", "death": "Direwolf dies", "attack": "Direwolf bites",
                   "warn": "Direwolf snarls"},
                  ["#minecraft:is_taiga", "#forge:is_snowy"], 6, (1, 2), [("minecraft:leather", 0, 2), ("minecraft:bone", 1, 2)]),
    "ironhorn": ("Ironhorn Bull", False,
                 {"ambient": "Bull bellows", "hurt": "Bull hurts", "death": "Bull dies", "attack": "Bull charges", "warn": "Bull snorts"},
                 ["#forge:is_plains", "#minecraft:is_hill"], 6, (1, 2), [("minecraft:beef", 2, 4), ("minecraft:leather", 1, 3)]),
    "crownstag": ("Crownwood Elk", False,
                  {"ambient": "Elk bugles", "hurt": "Elk hurts", "death": "Elk dies"},
                  ["#minecraft:is_forest"], 8, (1, 3), [("minecraft:leather", 1, 2), ("minecraft:mutton", 1, 3)]),
    "mossback": ("Mossback Boar", False,
                 {"ambient": "Boar grunts", "hurt": "Boar squeals", "death": "Boar dies", "attack": "Boar gores",
                  "warn": "Boar clacks its tusks"},
                 ["#forge:is_swamp", "#minecraft:is_jungle"], 7, (1, 3), [("minecraft:porkchop", 2, 4)]),
    "sunmane": ("Sunmane Lion", False,
                {"ambient": "Lion roars", "hurt": "Lion hurts", "death": "Lion dies", "attack": "Lion pounces", "warn": "Lion growls"},
                ["#minecraft:is_savanna", "#minecraft:is_badlands"], 5, (1, 2), [("minecraft:leather", 1, 3), ("minecraft:bone", 0, 2)]),
    "cragram": ("Cragback Ram", False,
                {"ambient": "Ram bleats", "hurt": "Ram hurts", "death": "Ram dies", "attack": "Ram headbutts", "warn": "Ram snorts"},
                ["#minecraft:is_mountain", "#minecraft:is_hill"], 7, (1, 3), [("minecraft:mutton", 1, 3), ("minecraft:white_wool", 0, 2)]),
    "riptide": ("Riptide Shark", True,
                {"ambient": "Shark glides", "hurt": "Shark thrashes", "death": "Shark dies", "attack": "Shark snaps"},
                ["#minecraft:has_structure/ocean_ruin_warm"], 4, (1, 1), [("minecraft:cod", 1, 3), ("minecraft:prismarine_shard", 0, 1)]),
    "bluefin": ("Cobalt Bluefin", True,
                {"ambient": "Bluefin swims", "hurt": "Bluefin thrashes", "death": "Bluefin dies"},
                ["#minecraft:is_ocean"], 6, (1, 3), [("minecraft:salmon", 2, 4)]),
    "grouper": ("Old Reef Grouper", True,
                {"ambient": "Grouper booms", "hurt": "Grouper thrashes", "death": "Grouper dies", "attack": "Grouper gulps"},
                ["#minecraft:has_structure/ocean_ruin_warm"], 4, (1, 1), [("minecraft:cod", 2, 4)]),
    "manta": ("Cloudback Manta", True,
              {"ambient": "Manta glides", "hurt": "Manta thrashes", "death": "Manta dies"},
              ["#minecraft:has_structure/ocean_ruin_warm"], 4, (1, 2), [("minecraft:cod", 1, 2)]),
    # 6.2.0: the giants of the land
    "honeypeak_grizzly": ("Honeypeak Grizzly", False, BEAR, ["#minecraft:is_forest", "#minecraft:is_taiga"], 3, (1, 1),
                          [("minecraft:beef", 2, 4), ("minecraft:leather", 1, 3)]),
    "floe_walker_polar_bear": ("Floe Walker Polar Bear", False, BEAR, ["#forge:is_snowy"], 3, (1, 1),
                               [("minecraft:beef", 2, 4), ("minecraft:leather", 1, 3)]),
    "bamboo_valley_panda": ("Bamboo Valley Panda", False, {"ambient": "Panda munches", "hurt": "Panda squeals", "death": "Panda dies"},
                            ["#minecraft:is_jungle"], 3, (1, 2), [("minecraft:bamboo", 2, 6), ("minecraft:leather", 0, 2)]),
    "crescent_chest_moon_bear": ("Crescent Chest Moon Bear", False, BEAR, ["#minecraft:is_mountain"], 3, (1, 1),
                                 [("minecraft:beef", 2, 4), ("minecraft:leather", 1, 3)]),
    "emberback_cave_bear": ("Emberback Cave Bear", False, BEAR, ["#minecraft:is_mountain", "#minecraft:is_taiga"], 2, (1, 1),
                            [("minecraft:beef", 3, 5), ("minecraft:leather", 2, 4)]),
    "basalt_horn_rhino": ("Basalt Horn Rhino", False, {"ambient": "Rhino snorts", "hurt": "Rhino bellows", "death": "Rhino dies",
                                                     "attack": "Rhino charges"},
                          ["#minecraft:is_savanna"], 3, (1, 1), [("minecraft:beef", 2, 4), ("minecraft:leather", 2, 4)]),
    "lotus_river_hippo": ("Lotus River Hippo", False, {"ambient": "Hippo grunts", "hurt": "Hippo roars", "death": "Hippo dies",
                                                     "attack": "Hippo bites"},
                          ["#minecraft:is_river", "#forge:is_swamp"], 3, (1, 2), [("minecraft:porkchop", 2, 5), ("minecraft:leather", 1, 3)]),
    "amber_tusk_mammoth": ("Amber Tusk Mammoth", False, {"ambient": "Mammoth rumbles", "hurt": "Mammoth trumpets", "death": "Mammoth dies",
                                                       "attack": "Mammoth trumpets and stomps"},
                           ["#forge:is_snowy"], 2, (1, 1), [("minecraft:beef", 3, 6), ("minecraft:leather", 3, 6)]),
    "cinder_plains_bison": ("Cinder Plains Bison", False, {"ambient": "Bison grunts", "hurt": "Bison bellows", "death": "Bison dies",
                                                         "attack": "Bison headbutts"},
                            ["#forge:is_plains"], 3, (1, 2), [("minecraft:beef", 2, 4), ("minecraft:leather", 1, 3)]),
    "duskcap_tapir": ("Duskcap Tapir", False, {"ambient": "Tapir whistles", "hurt": "Tapir squeals", "death": "Tapir dies"},
                      ["#minecraft:is_jungle"], 4, (1, 2), [("minecraft:porkchop", 1, 3)]),
    "longbrush_anteater": ("Longbrush Anteater", False, {"ambient": "Anteater snuffles", "hurt": "Anteater hisses", "death": "Anteater dies"},
                           ["#minecraft:is_savanna", "#minecraft:is_jungle"], 4, (1, 1), [("minecraft:leather", 1, 2)]),
    "copperplate_pangolin": ("Copperplate Pangolin", False, {"ambient": "Pangolin snuffles", "hurt": "Pangolin hisses",
                                                           "death": "Pangolin dies"},
                             ["#minecraft:is_savanna", "#minecraft:is_badlands"], 4, (1, 1), [("minecraft:scute", 0, 2)]),
    "canopy_island_tortoise": ("Canopy Island Tortoise", False, {"ambient": "Tortoise breathes", "hurt": "Tortoise hisses",
                                                               "death": "Tortoise dies"},
                               ["#minecraft:is_beach", "#minecraft:is_jungle"], 2, (1, 1), [("minecraft:scute", 1, 3)]),
    "mangrove_crown_crocodile": ("Mangrove Crown Crocodile", False, {"ambient": "Crocodile bellows", "hurt": "Crocodile hisses",
                                                                   "death": "Crocodile dies", "attack": "Crocodile snaps"},
                                 ["#forge:is_swamp", "#minecraft:is_river"], 2, (1, 1), [("minecraft:leather", 2, 4)]),
    "reedcrown_moose": ("Reedcrown Moose", False, {"ambient": "Moose calls", "hurt": "Moose grunts", "death": "Moose dies",
                                                  "attack": "Moose swings its antlers"},
                        ["#minecraft:is_taiga", "#forge:is_swamp"], 3, (1, 1), [("minecraft:beef", 2, 4), ("minecraft:leather", 1, 3)]),
    "laughing_dune_hyena": ("Laughing Dune Hyena", False, {"ambient": "Hyena cackles", "hurt": "Hyena yelps", "death": "Hyena dies",
                                                         "attack": "Hyena bites"},
                            ["#minecraft:is_savanna", "#forge:is_desert"], 4, (1, 3), [("minecraft:bone", 1, 2), ("minecraft:leather", 0, 1)]),
    "redleaf_giant_red_panda": ("Redleaf Giant Red Panda", False, {"ambient": "Red panda chirps", "hurt": "Red panda squeals",
                                                                 "death": "Red panda dies"},
                                ["#minecraft:is_jungle", "#minecraft:is_forest"], 4, (1, 2), [("minecraft:leather", 0, 2)]),
    # 6.2.1: the giant fish, deep oceans only
    "starwake_whale_shark": ("Starwake Whale Shark", True, {"ambient": "Whale shark swims", "hurt": "Whale shark thrashes", "death": "Whale shark dies"},
              ["#minecraft:is_deep_ocean"], 1, (1, 1), [('minecraft:cod', 4, 8), ('minecraft:prismarine_shard', 1, 3)]),
    "ribboncrest_oarfish": ("Ribboncrest Oarfish", True, {"ambient": "Oarfish swims", "hurt": "Oarfish thrashes", "death": "Oarfish dies"},
              ["#minecraft:is_deep_ocean"], 1, (1, 1), [('minecraft:salmon', 3, 6), ('minecraft:prismarine_crystals', 0, 2)]),
    "breakwater_hammerhead": ("Breakwater Hammerhead", True, {"ambient": "Hammerhead swims", "hurt": "Hammerhead thrashes", "death": "Hammerhead dies", "attack": "Hammerhead attacks"},
              ["#minecraft:is_deep_ocean"], 1, (1, 1), [('minecraft:cod', 3, 6), ('minecraft:prismarine_shard', 1, 3)]),
    "sunwheel_mola": ("Sunwheel Mola", True, {"ambient": "Sunfish swims", "hurt": "Sunfish thrashes", "death": "Sunfish dies"},
              ["#minecraft:is_deep_ocean"], 1, (1, 1), [('minecraft:cod', 4, 8)]),
    "lanternjaw_angler": ("Lanternjaw Angler", True, {"ambient": "Anglerfish swims", "hurt": "Anglerfish thrashes", "death": "Anglerfish dies", "attack": "Anglerfish attacks"},
              ["#minecraft:is_deep_ocean"], 1, (1, 1), [('minecraft:cod', 3, 6), ('minecraft:glow_ink_sac', 1, 3)]),
    "azure_sailfish": ("Azure Sailfish", True, {"ambient": "Sailfish swims", "hurt": "Sailfish thrashes", "death": "Sailfish dies", "attack": "Sailfish attacks"},
              ["#minecraft:is_deep_ocean"], 1, (1, 1), [('minecraft:salmon', 3, 6)]),
    "gilded_arowana": ("Gilded Arowana", True, {"ambient": "Arowana swims", "hurt": "Arowana thrashes", "death": "Arowana dies"},
              ["#minecraft:is_deep_ocean"], 1, (1, 1), [('minecraft:salmon', 3, 6), ('minecraft:gold_nugget', 1, 4)]),
    "ironridge_sturgeon": ("Ironridge Sturgeon", True, {"ambient": "Sturgeon swims", "hurt": "Sturgeon thrashes", "death": "Sturgeon dies"},
              ["#minecraft:is_deep_ocean"], 1, (1, 1), [('minecraft:cod', 3, 6)]),
    "festival_giant_koi": ("Festival Giant Koi", True, {"ambient": "Koi swims", "hurt": "Koi thrashes", "death": "Koi dies"},
              ["#minecraft:is_deep_ocean"], 1, (1, 1), [('minecraft:salmon', 3, 6)]),
    "rivergate_alligator_gar": ("Rivergate Alligator Gar", True, {"ambient": "Gar swims", "hurt": "Gar thrashes", "death": "Gar dies", "attack": "Gar attacks"},
              ["#minecraft:is_deep_ocean"], 1, (1, 1), [('minecraft:cod', 3, 6), ('minecraft:scute', 0, 2)]),
    "honeycomb_moray": ("Honeycomb Moray", True, {"ambient": "Moray swims", "hurt": "Moray thrashes", "death": "Moray dies", "attack": "Moray attacks"},
              ["#minecraft:is_deep_ocean"], 1, (1, 1), [('minecraft:cod', 3, 6)]),
    "crownfin_lionfish": ("Crownfin Lionfish", True, {"ambient": "Lionfish swims", "hurt": "Lionfish thrashes", "death": "Lionfish dies", "attack": "Lionfish attacks"},
              ["#minecraft:is_deep_ocean"], 1, (1, 1), [('minecraft:cod', 2, 5), ('minecraft:prismarine_shard', 0, 2)]),
    "midnight_coelacanth": ("Midnight Coelacanth", True, {"ambient": "Coelacanth swims", "hurt": "Coelacanth thrashes", "death": "Coelacanth dies"},
              ["#minecraft:is_deep_ocean"], 1, (1, 1), [('minecraft:cod', 3, 6), ('minecraft:nautilus_shell', 0, 1)]),
    "siltking_catfish": ("Siltking Catfish", True, {"ambient": "Catfish swims", "hurt": "Catfish thrashes", "death": "Catfish dies", "attack": "Catfish attacks"},
              ["#minecraft:is_deep_ocean"], 1, (1, 1), [('minecraft:cod', 4, 7)]),
}

# how far each use carries (blocks): calls far, cries less, the sea's sounds near
DISTANCE = {"ambient": 32, "hurt": 24, "death": 24, "attack": 24, "warn": 28}


def clips(sid, use):
    """The clips of a use, as they lie in the folder (<id>_<use>.ogg or <id>_<use>_1.ogg, _2 ...)."""
    out = sorted(f[:-4] for f in os.listdir(WILD) if f.endswith(".ogg")
                 and (f[:-4] == f"{sid}_{use}" or f[:-4].startswith(f"{sid}_{use}_") and f[:-4][len(f"{sid}_{use}_"):].isdigit()))
    if not out:
        raise SystemExit(f"no clip for {sid} {use} in {WILD}")
    return out


def write_json(path, data, indent=2):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as h:
        json.dump(data, h, indent=indent, ensure_ascii=False)
        h.write("\n")


def main():
    sounds_path = os.path.join(ASSETS, "sounds.json")
    lang_path = os.path.join(ASSETS, "lang", "en_us.json")
    with open(sounds_path, encoding="utf-8") as h:
        sounds = json.load(h)
    with open(lang_path, encoding="utf-8") as h:
        lang = json.load(h)
    for key in [k for k in sounds if k.startswith("piece.wild.")]:
        del sounds[key]
    used = []
    for sid, (name, sea, uses, tags, weight, group, drops) in SPECIES.items():
        lang[f"entity.hexhaki.{sid}"] = name
        lang[f"item.hexhaki.{sid}_spawn_egg"] = f"{name} Spawn Egg"
        for use, subtitle in uses.items():
            event = f"piece.wild.{sid}.{use}"
            names = clips(sid, use)
            used += names
            sounds[event] = {"subtitle": f"subtitles.hexhaki.{event}",
                             "sounds": [{"name": f"hexhaki:piece/wild/{c}", "attenuation_distance": 16 if sea else DISTANCE[use]}
                                        for c in names]}
            lang[f"subtitles.hexhaki.{event}"] = subtitle
        write_json(os.path.join(ASSETS, "models", "item", f"{sid}_spawn_egg.json"), {"parent": "minecraft:item/template_spawn_egg"})
        for n, tag in enumerate(tags, 1):
            write_json(os.path.join(DATA, "forge", "biome_modifier", f"wild_{sid}_{n}.json"), {
                "type": "forge:add_spawns", "biomes": tag,
                "spawners": {"type": f"hexhaki:{sid}", "weight": weight, "minCount": group[0], "maxCount": group[1]}})
        write_json(os.path.join(DATA, "loot_tables", "entities", f"{sid}.json"), {
            "type": "minecraft:entity",
            "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": item, "functions": [
                {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}},
                {"function": "minecraft:looting_enchant", "count": {"type": "minecraft:uniform", "min": 0, "max": 1}}]}]}
                      for item, lo, hi in drops]})
    write_json(sounds_path, sounds)
    write_json(lang_path, lang)
    on_disk = sorted(f[:-4] for f in os.listdir(WILD) if f.endswith(".ogg"))
    unused = sorted(set(on_disk) - set(used))
    if unused:
        raise SystemExit(f"clips no event plays: {unused}")
    with open(os.path.join(WILD, "SOURCES.txt"), "w", encoding="utf-8") as h:
        h.write("HexPiece's own sound effects, created for HexPiece by HexB1tDev (tools/wild_data.py writes their events).\n")
        for c in on_disk:
            h.write(f"{c}.ogg: HexPiece's own sound effect, created for HexPiece by HexB1tDev\n")
    print(f"{sum(len(s[2]) for s in SPECIES.values())} events, {len(on_disk)} clips, {len(SPECIES)} species")


if __name__ == "__main__":
    main()

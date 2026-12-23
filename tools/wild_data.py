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
- where they spawn, by TAGS, so every biome a mod tags so (Biomes O' Plenty, TerraBlender's) has them too: the sea's by one Forge biome
  modifier per species and biome tag (data/hexhaki/forge/biome_modifier/wild_<id>_<n>.json), at low weights in small groups; the
  land's by a biome tag of each species' own (data/hexhaki/tags/worldgen/biome/home/<id>.json), read by server/WildServer, which
  brings them one at a time, inland; the biomes a mod leaves out of the shared tags are named in HexPiece's own wider ones (WIDER,
  data/hexhaki/tags/worldgen/biome/wild/);
- what they drop (data/hexhaki/loot_tables/entities/<id>.json): 6.4.3, HexB1tDev's Sea Living drops (tools/sea_living.py drops(): five
  a species, each its own pool rolled once, a chance and an inclusive count, no Looting bonus), replacing the first placeholder items.

Usage: python3 tools/wild_data.py   (rewrites all of these; the clips must already be in sounds/piece/wild)
"""
import json
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import sea_living  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ASSETS = os.path.join(ROOT, "src", "main", "resources", "assets", "hexhaki")
DATA = os.path.join(ROOT, "src", "main", "resources", "data", "hexhaki")
WILD = os.path.join(ASSETS, "sounds", "piece", "wild")

# a bear's uses and subtitles
BEAR = {"ambient": "Bear grumbles", "hurt": "Bear roars in pain", "death": "Bear dies", "attack": "Bear swipes", "warn": "Bear roars"}

# id: (name, sea, uses with their subtitles, biome tags, weight, (least, most) in a group: the sea's only, the land's come alone)
SPECIES = {
    "frostfang": ("Frostfang Direwolf", False,
                  {"ambient": "Direwolf growls", "hurt": "Direwolf yelps", "death": "Direwolf dies", "attack": "Direwolf bites",
                   "warn": "Direwolf snarls"},
                  ["#minecraft:is_taiga", "#forge:is_snowy"], 6, (1, 2)),
    "ironhorn": ("Ironhorn Bull", False,
                 {"ambient": "Bull bellows", "hurt": "Bull hurts", "death": "Bull dies", "attack": "Bull charges", "warn": "Bull snorts"},
                 ["#forge:is_plains", "#minecraft:is_hill"], 6, (1, 2)),
    "crownstag": ("Crownwood Elk", False,
                  {"ambient": "Elk bugles", "hurt": "Elk hurts", "death": "Elk dies"},
                  ["#minecraft:is_forest"], 8, (1, 3)),
    "mossback": ("Mossback Boar", False,
                 {"ambient": "Boar grunts", "hurt": "Boar squeals", "death": "Boar dies", "attack": "Boar gores",
                  "warn": "Boar clacks its tusks"},
                 ["#forge:is_swamp", "#minecraft:is_jungle"], 7, (1, 3)),
    "sunmane": ("Sunmane Lion", False,
                {"ambient": "Lion roars", "hurt": "Lion hurts", "death": "Lion dies", "attack": "Lion pounces", "warn": "Lion growls"},
                ["#minecraft:is_savanna", "#minecraft:is_badlands"], 5, (1, 2)),
    "cragram": ("Cragback Ram", False,
                {"ambient": "Ram bleats", "hurt": "Ram hurts", "death": "Ram dies", "attack": "Ram headbutts", "warn": "Ram snorts"},
                ["#minecraft:is_mountain", "#minecraft:is_hill"], 7, (1, 3)),
    "riptide": ("Riptide Shark", True,
                {"ambient": "Shark glides", "hurt": "Shark thrashes", "death": "Shark dies", "attack": "Shark snaps"},
                ["#minecraft:has_structure/ocean_ruin_warm"], 4, (1, 1)),
    "bluefin": ("Cobalt Bluefin", True,
                {"ambient": "Bluefin swims", "hurt": "Bluefin thrashes", "death": "Bluefin dies"},
                ["#minecraft:is_ocean"], 6, (1, 3)),
    "grouper": ("Old Reef Grouper", True,
                {"ambient": "Grouper booms", "hurt": "Grouper thrashes", "death": "Grouper dies", "attack": "Grouper gulps"},
                ["#minecraft:has_structure/ocean_ruin_warm"], 4, (1, 1)),
    "manta": ("Cloudback Manta", True,
              {"ambient": "Manta glides", "hurt": "Manta thrashes", "death": "Manta dies"},
              ["#minecraft:has_structure/ocean_ruin_warm"], 4, (1, 2)),
    # 6.2.0: the giants of the land
    "honeypeak_grizzly": ("Honeypeak Grizzly", False, BEAR, ["#minecraft:is_forest", "#minecraft:is_taiga"], 3, (1, 1)),
    "floe_walker_polar_bear": ("Floe Walker Polar Bear", False, BEAR, ["#forge:is_snowy"], 3, (1, 1)),
    "bamboo_valley_panda": ("Bamboo Valley Panda", False, {"ambient": "Panda munches", "hurt": "Panda squeals", "death": "Panda dies"},
                            ["#minecraft:is_jungle"], 3, (1, 2)),
    "crescent_chest_moon_bear": ("Crescent Chest Moon Bear", False, BEAR, ["#minecraft:is_mountain"], 3, (1, 1)),
    "emberback_cave_bear": ("Emberback Cave Bear", False, BEAR, ["#minecraft:is_mountain", "#minecraft:is_taiga"], 2, (1, 1)),
    "basalt_horn_rhino": ("Basalt Horn Rhino", False, {"ambient": "Rhino snorts", "hurt": "Rhino bellows", "death": "Rhino dies",
                                                     "attack": "Rhino charges"},
                          ["#minecraft:is_savanna"], 3, (1, 1)),
    "lotus_river_hippo": ("Lotus River Hippo", False, {"ambient": "Hippo grunts", "hurt": "Hippo roars", "death": "Hippo dies",
                                                     "attack": "Hippo bites"},
                          ["#minecraft:is_river", "#forge:is_swamp"], 3, (1, 2)),
    "amber_tusk_mammoth": ("Amber Tusk Mammoth", False, {"ambient": "Mammoth rumbles", "hurt": "Mammoth trumpets", "death": "Mammoth dies",
                                                       "attack": "Mammoth trumpets and stomps"},
                           ["#forge:is_snowy"], 2, (1, 1)),
    "cinder_plains_bison": ("Cinder Plains Bison", False, {"ambient": "Bison grunts", "hurt": "Bison bellows", "death": "Bison dies",
                                                         "attack": "Bison headbutts"},
                            ["#forge:is_plains"], 3, (1, 2)),
    "duskcap_tapir": ("Duskcap Tapir", False, {"ambient": "Tapir whistles", "hurt": "Tapir squeals", "death": "Tapir dies"},
                      ["#minecraft:is_jungle"], 4, (1, 2)),
    "longbrush_anteater": ("Longbrush Anteater", False, {"ambient": "Anteater snuffles", "hurt": "Anteater hisses", "death": "Anteater dies"},
                           ["#minecraft:is_savanna", "#minecraft:is_jungle"], 4, (1, 1)),
    "copperplate_pangolin": ("Copperplate Pangolin", False, {"ambient": "Pangolin snuffles", "hurt": "Pangolin hisses",
                                                           "death": "Pangolin dies"},
                             ["#minecraft:is_savanna", "#minecraft:is_badlands"], 4, (1, 1)),
    "canopy_island_tortoise": ("Canopy Island Tortoise", False, {"ambient": "Tortoise breathes", "hurt": "Tortoise hisses",
                                                               "death": "Tortoise dies"},
                               ["#minecraft:is_jungle"], 2, (1, 1)),
    "mangrove_crown_crocodile": ("Mangrove Crown Crocodile", False, {"ambient": "Crocodile bellows", "hurt": "Crocodile hisses",
                                                                   "death": "Crocodile dies", "attack": "Crocodile snaps"},
                                 ["#forge:is_swamp", "#minecraft:is_river"], 2, (1, 1)),
    "reedcrown_moose": ("Reedcrown Moose", False, {"ambient": "Moose calls", "hurt": "Moose grunts", "death": "Moose dies",
                                                  "attack": "Moose swings its antlers"},
                        ["#minecraft:is_taiga", "#forge:is_swamp"], 3, (1, 1)),
    "laughing_dune_hyena": ("Laughing Dune Hyena", False, {"ambient": "Hyena cackles", "hurt": "Hyena yelps", "death": "Hyena dies",
                                                         "attack": "Hyena bites"},
                            ["#minecraft:is_savanna", "#forge:is_desert"], 4, (1, 3)),
    "redleaf_giant_red_panda": ("Redleaf Giant Red Panda", False, {"ambient": "Red panda chirps", "hurt": "Red panda squeals",
                                                                 "death": "Red panda dies"},
                                ["#minecraft:is_jungle", "#minecraft:is_forest"], 4, (1, 2)),
    # 6.2.1: the giant fish, deep oceans only
    "starwake_whale_shark": ("Starwake Whale Shark", True, {"ambient": "Whale shark swims", "hurt": "Whale shark thrashes", "death": "Whale shark dies"},
              ["#minecraft:is_deep_ocean"], 1, (1, 1)),
    "ribboncrest_oarfish": ("Ribboncrest Oarfish", True, {"ambient": "Oarfish swims", "hurt": "Oarfish thrashes", "death": "Oarfish dies"},
              ["#minecraft:is_deep_ocean"], 1, (1, 1)),
    "breakwater_hammerhead": ("Breakwater Hammerhead", True, {"ambient": "Hammerhead swims", "hurt": "Hammerhead thrashes", "death": "Hammerhead dies", "attack": "Hammerhead attacks"},
              ["#minecraft:is_deep_ocean"], 1, (1, 1)),
    "sunwheel_mola": ("Sunwheel Mola", True, {"ambient": "Sunfish swims", "hurt": "Sunfish thrashes", "death": "Sunfish dies"},
              ["#minecraft:is_deep_ocean"], 1, (1, 1)),
    "lanternjaw_angler": ("Lanternjaw Angler", True, {"ambient": "Anglerfish swims", "hurt": "Anglerfish thrashes", "death": "Anglerfish dies", "attack": "Anglerfish attacks"},
              ["#minecraft:is_deep_ocean"], 1, (1, 1)),
    "azure_sailfish": ("Azure Sailfish", True, {"ambient": "Sailfish swims", "hurt": "Sailfish thrashes", "death": "Sailfish dies", "attack": "Sailfish attacks"},
              ["#minecraft:is_deep_ocean"], 1, (1, 1)),
    "gilded_arowana": ("Gilded Arowana", True, {"ambient": "Arowana swims", "hurt": "Arowana thrashes", "death": "Arowana dies"},
              ["#minecraft:is_deep_ocean"], 1, (1, 1)),
    "ironridge_sturgeon": ("Ironridge Sturgeon", True, {"ambient": "Sturgeon swims", "hurt": "Sturgeon thrashes", "death": "Sturgeon dies"},
              ["#minecraft:is_deep_ocean"], 1, (1, 1)),
    "festival_giant_koi": ("Festival Giant Koi", True, {"ambient": "Koi swims", "hurt": "Koi thrashes", "death": "Koi dies"},
              ["#minecraft:is_deep_ocean"], 1, (1, 1)),
    "rivergate_alligator_gar": ("Rivergate Alligator Gar", True, {"ambient": "Gar swims", "hurt": "Gar thrashes", "death": "Gar dies", "attack": "Gar attacks"},
              ["#minecraft:is_deep_ocean"], 1, (1, 1)),
    "honeycomb_moray": ("Honeycomb Moray", True, {"ambient": "Moray swims", "hurt": "Moray thrashes", "death": "Moray dies", "attack": "Moray attacks"},
              ["#minecraft:is_deep_ocean"], 1, (1, 1)),
    "crownfin_lionfish": ("Crownfin Lionfish", True, {"ambient": "Lionfish swims", "hurt": "Lionfish thrashes", "death": "Lionfish dies", "attack": "Lionfish attacks"},
              ["#minecraft:is_deep_ocean"], 1, (1, 1)),
    "midnight_coelacanth": ("Midnight Coelacanth", True, {"ambient": "Coelacanth swims", "hurt": "Coelacanth thrashes", "death": "Coelacanth dies"},
              ["#minecraft:is_deep_ocean"], 1, (1, 1)),
    "siltking_catfish": ("Siltking Catfish", True, {"ambient": "Catfish swims", "hurt": "Catfish thrashes", "death": "Catfish dies", "attack": "Catfish attacks"},
              ["#minecraft:is_deep_ocean"], 1, (1, 1)),
}

# shared biome tags widened: Biomes O' Plenty puts these overworld biomes in no land tag, so no animal of any kind would live there.
# An entry of a mod that is not installed is skipped (required: false).
WIDER = {
    "#minecraft:is_forest": ("forest", ["forested_field", "old_growth_woodland"]),
    "#forge:is_plains": ("plains", ["origin_valley", "forested_field"]),
    "#forge:is_snowy": ("snowy", ["wintry_origin_valley"]),
    "#minecraft:is_jungle": ("jungle", ["tropics"]),
    "#minecraft:is_savanna": ("savanna", ["volcanic_plains", "wasteland_steppe"]),
    "#minecraft:is_badlands": ("badlands", ["volcanic_plains", "volcano", "wasteland", "wasteland_steppe"]),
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


def loot(drops):
    """A species' loot table: one pool a drop, rolled once; a share of its kills ({chance} percent: a condition) and an inclusive count."""
    pools = []
    for item, lo, hi, chance in drops:
        count = lo if lo == hi else {"type": "minecraft:uniform", "min": lo, "max": hi}
        pool = {"rolls": 1, "entries": [{"type": "minecraft:item", "name": item,
                                         "functions": [{"function": "minecraft:set_count", "count": count}]}]}
        if chance < 100:
            pool["conditions"] = [{"condition": "minecraft:random_chance", "chance": round(chance / 100.0, 4)}]
        pools.append(pool)
    return {"type": "minecraft:entity", "pools": pools}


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
    for tag, (name, biomes) in WIDER.items():
        write_json(os.path.join(DATA, "tags", "worldgen", "biome", "wild", f"{name}.json"), {
            "replace": False, "values": [tag] + [{"id": f"biomesoplenty:{b}", "required": False} for b in biomes]})
    used = []
    drops_of = sea_living.drops()
    for sid, (name, sea, uses, tags, weight, group) in SPECIES.items():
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
        homes = [f"#hexhaki:wild/{WIDER[tag][0]}" if tag in WIDER else tag for tag in tags]
        if not sea:
            write_json(os.path.join(DATA, "tags", "worldgen", "biome", "home", f"{sid}.json"), {
                "replace": False, "values": [h if h.startswith("#minecraft:") else {"id": h, "required": False} for h in homes]})
        for n, home in enumerate(homes if sea else [], 1):
            write_json(os.path.join(DATA, "forge", "biome_modifier", f"wild_{sid}_{n}.json"), {
                "type": "forge:add_spawns", "biomes": home,
                "spawners": {"type": f"hexhaki:{sid}", "weight": weight, "minCount": group[0], "maxCount": group[1]}})
        write_json(os.path.join(DATA, "loot_tables", "entities", f"{sid}.json"), loot(drops_of[sid]))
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

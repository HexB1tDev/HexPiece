#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""6.4.3: Sea Living, HexB1tDev's kitchen and tailoring pack (input/sea_living/Sea-Living.zip, kept unaltered), made into the game's
items, drops, recipes and the cookbook's table. It replaces every earlier food of HexPiece (the 500 seafood foods are gone).

The pack's catalog.json is the ledger: 885 items (hexhaki:sl_<id>), 860 recipes, 41 animals' five drops each, 30 outfits, 57 legacy
outputs. Here:
- items(): every item but the Grand Fleet's 90 pieces (registered as clothing by armor/GrandFleet) as the cookbook's table
  (assets/hexhaki/cooking/sea_living.tsv, read by cooking/Seafood): its chapter (the catalog's group), how it is had (a drop, crafted,
  cooked or smoked), from what, what it fills (an item with no hunger is no food), a cook's price, its source animal or outfit;
- every item's icon and inventory model (the pack's own; the cookbook's cover is tools/cookbook_icon.py's);
- the recipes, exactly as the pack writes them (data/hexhaki/recipes/sea_living/), each with the recipe book's unlock (learnt with one
  of its ingredients in hand, data/hexhaki/advancements/recipes/sea_living/), but for the 57 legacy outputs' recipes: their
  items, the clothing before the Grand Fleet, were removed in 6.3.2, so nothing could make them (LEGACY_LEFT_OUT, counted in report());
- the language file's names (the pack's integration/en_us.merge.json) and the chapters' names;
- drops(): the 41 animals' drops for tools/wild_data.py, which writes their loot tables (one pool a drop, no Looting bonus).

Usage: python3 tools/sea_living.py [OUT_DIR]   writes the files under OUT_DIR (default build/sea_living) and prints the count report.
"""
import json
import os
import sys
import zipfile

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
PACK = os.path.join(ROOT, "input", "sea_living", "Sea-Living.zip")
BASE = "Sea-Living/"
NS = "hexhaki"

# the cookbook's chapters, in its order: (key, title, the catalog's group); the Grand Fleet's pieces are clothing, not in the table
CHAPTERS = [("harvest", "Harvest", "Harvest"), ("cooked", "Cooked", "Cooked"), ("smoked", "Smoked", "Smoked"),
            ("pantry", "Pantry", "Pantry"), ("galley", "Galley", "Galley"), ("house_specials", "House Specials", "House specials"),
            ("captains_table", "Captain's Table", "Captain\u2019s table"), ("materials", "Materials", "Materials"),
            ("tailoring", "Tailoring", "Tailoring")]
CLOTHING = "Grand Fleet"
# a cook's price for each chapter: {cost} emeralds for {lot}
PRICES = {"harvest": (1, 6), "cooked": (1, 4), "smoked": (1, 3), "pantry": (1, 4), "galley": (1, 2), "house_specials": (1, 1),
          "captains_table": (3, 1), "materials": (1, 4), "tailoring": (2, 1)}
# eaten quickly, as dried kelp is: a rice ball, a piece of sushi, a cracker
SNACKS = {"onigiri", "sushi", "cracker"}
# how a station's recipes make a thing (cooking/Seafood's ways)
WAYS = {"crafting_shaped": "craft", "crafting_shapeless": "craft", "smelting": "cook", "campfire_cooking": "cook", "smoking": "smoke"}
WAY_ORDER = {"crafting_shaped": 0, "crafting_shapeless": 1, "smelting": 2, "campfire_cooking": 3, "smoking": 4}

_CATALOG = []


def catalog(path=PACK):
    if not _CATALOG:
        with zipfile.ZipFile(path) as z:
            _CATALOG.append(json.loads(z.read(BASE + "catalog.json")))
    return _CATALOG[0]


def bare(item_id):
    return item_id.split(":", 1)[1]


def legacy_left_out(cat=None):
    """The recipe ids whose output is a legacy item (the clothing removed in 6.3.2): not installed."""
    cat = cat or catalog()
    return sorted(rid for rid, r in cat["recipes"].items() if r["output"] in cat["legacy"])


def chapter_of(group):
    for key, _, g in CHAPTERS:
        if g == group:
            return key
    raise RuntimeError(f"Sea Living: no chapter for the group {group}")


def drops(cat=None):
    """{entity id (bare): [(item, min, max, chance in percent), ...]} in the pack's order: the 41 animals' 205 drops."""
    cat = cat or catalog()
    return {bare(m["entity"]): [(d["item"], d["min"], d["max"], d["chance"]) for d in m["drops"]] for m in cat["mobs"].values()}


def sources(cat):
    """{item id: (entity id or outfit, what it is)} for every item the animals drop or the outfits name."""
    out = {}
    for key, m in cat["mobs"].items():
        for d in m["drops"]:
            out[d["item"]] = bare(m["entity"])
    return out


def rows(cat=None):
    """The cookbook's table: one row an item (but the Grand Fleet's pieces), tab-separated, in the catalog's order by chapter."""
    cat = cat or catalog()
    dropped = sources(cat)
    made = {}
    for rid in sorted(cat["recipes"], key=lambda r: (WAY_ORDER[cat["recipes"][r]["station"]], r)):
        r = cat["recipes"][rid]
        made.setdefault(r["output"], r)
    mobs = {key: bare(m["entity"]) for key, m in cat["mobs"].items()}
    out = []
    for chapter, _, group in CHAPTERS:
        for item, v in cat["items"].items():
            if v["group"] != group:
                continue
            recipe = made.get(item)
            if item in dropped:
                way, count, ingredients = "catch", 1, []
            elif recipe is not None:
                way, count, ingredients = WAYS[recipe["station"]], recipe["count"], recipe["inputs"]
            else:
                raise RuntimeError(f"Sea Living: {item} is neither dropped nor made")
            ingredients = [i if i.startswith("minecraft:") else bare(i) for i in ingredients]
            flags = []
            if v["hunger"] <= 0:
                flags.append("plain")
            if recipe is not None and "minecraft:bowl" in recipe["inputs"] and v["hunger"] > 0:
                flags.append("bowl")
            if v["art"] in SNACKS and 0 < v["hunger"] <= 5:
                flags.append("snack")
            source = dropped.get(item) or mobs.get(v.get("source", ""), v.get("source", ""))
            cost, lot = PRICES[chapter]
            out.append("\t".join([bare(item), chapter, way, str(count), ",".join(ingredients), str(max(0, v["hunger"])),
                                  f"{float(v['saturation_modifier']):g}", str(cost), str(lot), "0", ",".join(flags) or "-",
                                  source or "-", str(v["stack"]), v["name"].replace("\t", " ")]))
    return out


# the cookbook's own recipe, kept under its id: a book and any fish (the tag: Minecraft's fish and the sea wildlife's raw cuts)
COOKBOOK_RECIPE = {"type": "minecraft:crafting_shapeless", "category": "misc",
                   "ingredients": [{"item": "minecraft:book"}, {"tag": f"{NS}:seafood/fish"}], "result": {"item": f"{NS}:cookbook", "count": 1}}
VANILLA_FISH = ["minecraft:cod", "minecraft:salmon", "minecraft:tropical_fish", "minecraft:pufferfish"]
SEA = {"riptide", "bluefin", "grouper", "manta", "starwake_whale_shark", "ribboncrest_oarfish", "breakwater_hammerhead", "sunwheel_mola",
       "lanternjaw_angler", "azure_sailfish", "gilded_arowana", "ironridge_sturgeon", "festival_giant_koi", "rivergate_alligator_gar",
       "honeycomb_moray", "crownfin_lionfish", "midnight_coelacanth", "siltking_catfish"}


def fish_tag(cat):
    """hexhaki:seafood/fish: Minecraft's fish and every raw cut the sea's wildlife drops."""
    values = list(VANILLA_FISH)
    for sid, items in drops(cat).items():
        if sid in SEA:
            for item, _, _, _ in items:
                if cat["items"][item]["group"] == "Harvest" and item not in values:
                    values.append(item)
    return {"replace": False, "values": values}


# Minecraft 1.20.1's own shapeless recipes of the same kind of things (food and the kitchen's), which no recipe here may take the place of
VANILLA_SHAPELESS = [
    ["minecraft:pumpkin", "minecraft:sugar", "minecraft:egg"], ["minecraft:bowl", "minecraft:brown_mushroom", "minecraft:red_mushroom"],
    ["minecraft:baked_potato", "minecraft:cooked_rabbit", "minecraft:bowl", "minecraft:carrot", "minecraft:brown_mushroom"],
    ["minecraft:baked_potato", "minecraft:cooked_rabbit", "minecraft:bowl", "minecraft:carrot", "minecraft:red_mushroom"],
    ["minecraft:honey_bottle"], ["minecraft:sugar_cane"], ["minecraft:spider_eye", "minecraft:brown_mushroom", "minecraft:sugar"],
    ["minecraft:paper", "minecraft:paper", "minecraft:paper", "minecraft:leather"], ["minecraft:book", "minecraft:ink_sac", "minecraft:feather"],
    ["minecraft:bone"], ["minecraft:wheat", "minecraft:wheat", "minecraft:wheat"],
]


def _ingredient(x):
    if isinstance(x, list):
        return "|".join(sorted(_ingredient(i) for i in x))
    return x["item"] if "item" in x else "#" + x["tag"]


def collisions(cat=None, path=PACK):
    """Pairs of installed crafting recipes one grid could make both of (the same things shapeless, the same grid shaped or mirrored, a
    shaped grid of exactly a shapeless recipe's things), and any that takes the place of Minecraft's own or the cookbook's."""
    cat = cat or catalog(path)
    skip = set(legacy_left_out(cat))
    shapeless, shaped, out = {}, {}, []
    with zipfile.ZipFile(path) as z:
        for rid in cat["recipes"]:
            if rid in skip:
                continue
            j = json.loads(z.read(BASE + "resources/data/" + NS + "/recipes/" + bare(rid) + ".json"))
            if j["type"] == "minecraft:crafting_shapeless":
                key = tuple(sorted(_ingredient(i) for i in j["ingredients"]))
                if key in shapeless:
                    out.append((shapeless[key], rid))
                shapeless[key] = rid
            elif j["type"] == "minecraft:crafting_shaped":
                keys = {k: _ingredient(v) for k, v in j["key"].items()}
                grid = tuple(tuple(keys.get(ch) if ch != " " else None for ch in row) for row in j["pattern"])
                for g in {grid, tuple(tuple(reversed(row)) for row in grid)}:
                    if g in shaped and shaped[g] != rid:
                        out.append((shaped[g], rid))
                    shaped[g] = rid
    for grid, rid in shaped.items():
        things = tuple(sorted(c for row in grid for c in row if c))
        if things in shapeless:
            out.append((shapeless[things], rid))
    fish = set(fish_tag(cat)["values"])
    for things, rid in shapeless.items():
        if list(things) in [sorted(v) for v in VANILLA_SHAPELESS]:
            out.append(("minecraft", rid))
        if len(things) == 2 and "minecraft:book" in things and (set(things) - {"minecraft:book"}) & fish:
            out.append((f"{NS}:seafood/cookbook", rid))
    return out


def unlock(rid, recipe, cat):
    """The recipe book's unlock for {rid}, as Minecraft's own recipes have theirs: the recipe learnt as soon as the player holds one of
    its own ingredients (its Sea Living ones first, at most three; Minecraft's when it takes none of ours), or already knows it."""
    ours = [i for i in dict.fromkeys(recipe["inputs"]) if not i.startswith("minecraft:")]
    keys = (ours or list(dict.fromkeys(recipe["inputs"])))[:3]
    criteria = {f"has_{bare(i)}": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": [i]}]}} for i in keys}
    criteria["has_the_recipe"] = {"trigger": "minecraft:recipe_unlocked", "conditions": {"recipe": rid}}
    return {"parent": "minecraft:recipes/root", "criteria": criteria, "requirements": [list(criteria)], "rewards": {"recipes": [rid]}}


# the biome tags the wildlife spawns by (tools/wild_data.py), as the book names them
HABITATS = {"#forge:is_desert": "Deserts", "#forge:is_plains": "Plains", "#forge:is_snowy": "Snowy lands", "#forge:is_swamp": "Swamps",
            "#minecraft:has_structure/ocean_ruin_warm": "Warm seas by ocean ruins", "#minecraft:is_badlands": "Badlands",
            "#minecraft:is_beach": "Beaches", "#minecraft:is_deep_ocean": "Deep oceans", "#minecraft:is_forest": "Forests",
            "#minecraft:is_hill": "Hills", "#minecraft:is_jungle": "Jungles", "#minecraft:is_mountain": "Mountains",
            "#minecraft:is_ocean": "Oceans", "#minecraft:is_river": "Rivers", "#minecraft:is_savanna": "Savannas",
            "#minecraft:is_taiga": "Taigas"}


def _short(item):
    """An item as the book's table writes it: ours bare (sl_...), Minecraft's whole."""
    return item if item.startswith("minecraft:") else bare(item)


def book_rows(cat=None, path=PACK):
    """The book's own table (assets/hexhaki/cooking/book.tsv, read by cooking/SeaBook), tab-separated:
    R recipe, makes, count, station, ticks, grid (shaped: rows split by '/', cells by ',', an empty cell empty) or '-', things (shapeless);
    M animal (entity id), name, temper, sea (1/0), drops (item:min:max:chance;...), habitats (','), group (min-max), spawn weight, its
      model's size (width,height,length in blocks: the book's plate fits the animal to it);
    O outfit, name, cloth, insignia, chest, legs, feet, mantle (1/0);
    N item, name: the names of the items outside the cookbook's table (the Grand Fleet's pieces)."""
    cat = cat or catalog(path)
    import wild_data
    import animals_bake
    skip = set(legacy_left_out(cat))
    out = []
    with zipfile.ZipFile(path) as z:
        for rid, r in cat["recipes"].items():
            if rid in skip:
                continue
            j = json.loads(z.read(BASE + "resources/data/" + NS + "/recipes/" + bare(rid) + ".json"))
            grid, things = "-", ""
            if j["type"] == "minecraft:crafting_shaped":
                keys = {k: _short(v["item"]) for k, v in j["key"].items()}
                grid = "/".join(",".join(keys.get(ch, "") if ch != " " else "" for ch in row) for row in j["pattern"])
            elif j["type"] == "minecraft:crafting_shapeless":
                things = ",".join(_short(i["item"]) for i in j["ingredients"])
            else:
                things = _short(j["ingredient"]["item"])
            ticks = j.get("cookingtime", 0)
            out.append("\t".join(["R", bare(rid), _short(r["output"]), str(r["count"]), r["station"], str(ticks), grid, things]))
    for key, m in cat["mobs"].items():
        sid = bare(m["entity"])
        name, sea, _, tags, weight, group = wild_data.SPECIES[sid]
        drops = ";".join(f"{_short(d['item'])}:{d['min']}:{d['max']}:{d['chance']}" for d in m["drops"])
        lo, hi = animals_bake.bounds(animals_bake.project(sid))
        size = ",".join(f"{hi[i] - lo[i]:.2f}" for i in range(3))
        out.append("\t".join(["M", sid, m["name"], m["temper"], "1" if sea else "0", drops, ",".join(HABITATS[t] for t in tags),
                               f"{group[0]}-{group[1]}", str(weight), size]))
    for key, o in cat["outfits"].items():
        out.append("\t".join(["O", key, o["name"], _short(o["cloth"]), _short(o["pin"]), _short(o["slots"]["chest"]),
                               _short(o["slots"]["legs"]), _short(o["slots"]["feet"]), "1" if o["mantle"] else "0"]))
    for item, v in cat["items"].items():
        if v["group"] == CLOTHING:
            out.append("\t".join(["N", bare(item), v["name"]]))
    return out


def generate(path=PACK):
    """{jar entry: bytes}: the table, the icons and models (the Grand Fleet's come with its clothing), the recipes, the fish tag."""
    cat = catalog(path)
    clash = collisions(cat, path)
    if clash:
        raise RuntimeError(f"Sea Living: recipes one grid could make both of: {clash}")
    out = {f"assets/{NS}/cooking/sea_living.tsv": ("\n".join(rows(cat)) + "\n").encode("utf-8"),
           # every ingredient is one item: no groups of any of several (cooking/Seafood still reads the file)
           f"assets/{NS}/cooking/groups.tsv": b"",
           f"assets/{NS}/cooking/book.tsv": ("\n".join(book_rows(cat, path)) + "\n").encode("utf-8"),
           f"data/{NS}/recipes/seafood/cookbook.json": (json.dumps(COOKBOOK_RECIPE, indent=2) + "\n").encode("utf-8"),
           f"data/{NS}/tags/items/seafood/fish.json": (json.dumps(fish_tag(cat), indent=2) + "\n").encode("utf-8")}
    skip = set(legacy_left_out(cat))
    with zipfile.ZipFile(path) as z:
        names = set(z.namelist())
        for item, v in cat["items"].items():
            if v["group"] == CLOTHING:
                continue
            icon = BASE + "resources/" + v["texture"]
            model = BASE + f"resources/assets/{NS}/models/item/{bare(item)}.json"
            if icon not in names or model not in names:
                raise RuntimeError(f"Sea Living: {item} has no icon or model in the pack")
            out[v["texture"]] = z.read(icon)
            out[f"assets/{NS}/models/item/{bare(item)}.json"] = z.read(model)
        for rid in cat["recipes"]:
            if rid in skip:
                continue
            entry = BASE + "resources/data/" + NS + "/recipes/" + bare(rid) + ".json"
            if entry not in names:
                raise RuntimeError(f"Sea Living: the recipe {rid} is not in the pack")
            out[f"data/{NS}/recipes/{bare(rid)}.json"] = z.read(entry)
            unlocked = unlock(rid, cat["recipes"][rid], cat)
            out[f"data/{NS}/advancements/recipes/{bare(rid)}.json"] = json.dumps(unlocked, separators=(",", ":")).encode("utf-8")
    return out


def names(path=PACK):
    """The language file's names: the pack's (every item's, the cookbook's: Sea Living) and the chapters'."""
    with zipfile.ZipFile(path) as z:
        out = json.loads(z.read(BASE + "integration/en_us.merge.json"))
    for key, title, _ in CHAPTERS:
        out[f"{NS}.cooking.chapter.{key}"] = title
    return out


def report(path=PACK):
    cat = catalog(path)
    rs = rows(cat)
    food = sum(1 for r in rs if "plain" not in r.split("\t")[10])
    drops_n = sum(len(v) for v in drops(cat).values())
    left = legacy_left_out(cat)
    by = {}
    for r in rs:
        by[r.split("\t")[1]] = by.get(r.split("\t")[1], 0) + 1
    return (f"Sea Living: {len(cat['items'])} items ({len(rs)} in the cookbook's table, {food} of them food; "
            f"{len(cat['items']) - len(rs)} Grand Fleet pieces), {len(cat['recipes'])} recipes ({len(cat['recipes']) - len(left)} installed, "
            f"{len(left)} left out: their legacy outputs were removed in 6.3.2), {len(cat['mobs'])} animals, {drops_n} drops; chapters {by}")


def main():
    dest = sys.argv[1] if len(sys.argv) > 1 else os.path.join(ROOT, "build", "sea_living")
    for name, data in generate().items():
        p = os.path.join(dest, name)
        os.makedirs(os.path.dirname(p), exist_ok=True)
        with open(p, "wb") as h:
            h.write(data)
    print(report())


if __name__ == "__main__":
    main()

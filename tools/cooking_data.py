#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""5.4.7: Cooking in the World Living, the owner's 500 seafood foods (input/food/Hex_Seafood_500_Named_Textures.zip, as they are) made into
the game's items, catches, recipes and cookbook. The owner (2026-12-07): "Your first task is going to be to simply add these foods all to
the world. They are different fish that can be gathered from normal Minecraft fishing, and yeah, all the other foods are going to be
needing a recipe and a cookbook ... They're going to be able to be bought from a cook in a village."

build.py packs what generate() returns (seafood_assets): every food's texture (the owner's PNG, untouched) and item model, the recipes
(data/hexhaki/recipes/seafood/), the ingredient groups (data/hexhaki/tags/items/seafood/), Minecraft's fish catch table with the whole
fish in it (data/minecraft/loot_tables/gameplay/fishing/fish.json), and the cookbook's table (assets/hexhaki/cooking/seafood.tsv and
groups.tsv: cooking/Seafood reads them). names() gives the language file's names.

How a dish is made (no station of its own: the crafting table, the furnace, the smoker and the campfire):
- the whole fish are caught (FISHING: how often each bites);
- a whole fish is cut on the crafting table (CUTS: fillets, steaks, slices);
- a fish or a cut is cooked in a furnace, smoker or campfire into its plain cooked dish (COOKED);
- every other dish is put together on the crafting table, its ingredients read from its name (PROTEINS: the seafood, its group when
  any of several will do; WORDS: Minecraft's own foods standing in for the rest: wheat seeds for rice, dried kelp for nori, wheat for
  flour and noodles, glow berries for lemon...), and no two recipes ever take the same ingredients (resolve()).

Usage: python3 tools/cooking_data.py [OUT_DIR]   writes the generated files under OUT_DIR (default build/cooking) and prints a summary.
"""
import csv
import io
import json
import os
import sys
import zipfile

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ZIP = os.path.join(ROOT, "input", "food", "Hex_Seafood_500_Named_Textures.zip")
NS = "hexhaki"

# the cookbook's chapters, in its order (the pack's categories)
CHAPTERS = ["whole_fish", "raw_cuts", "sushi", "sashimi_salads", "fried_snacks", "grilled_baked", "rice_bowls", "soups_stews",
            "sandwiches_wraps", "international_meals", "preserved_and_other"]
CHAPTER_NAMES = {
    "whole_fish": "The Catch", "raw_cuts": "Cuts", "sushi": "Sushi", "sashimi_salads": "Sashimi & Salads",
    "fried_snacks": "Fried", "grilled_baked": "Grilled & Baked", "rice_bowls": "Rice Bowls", "soups_stews": "Soups & Stews",
    "sandwiches_wraps": "Sandwiches & Wraps", "international_meals": "From Every Sea", "preserved_and_other": "Preserved",
}
# filed under the whole fish in the pack, but a cooked plate and a prepared cut
MOVED = {"grilled_fish_on_black_plate": "grilled_baked", "peeled_shrimp": "raw_cuts"}

# how often each whole fish bites (weights in Minecraft's fish table, whose own cod, salmon, tropical fish and pufferfish keep 60, 25, 2,
# 13): about seven bites in ten are the owner's fish
COMMON, UNCOMMON, RARE, PRIZE = 10, 5, 2, 1
FISHING = {
    "anchovy": COMMON, "sardine": COMMON, "herring": COMMON, "small_brown_fish": COMMON, "small_silver_fish": COMMON,
    "perch": COMMON, "tilapia": COMMON, "mackerel": COMMON, "blue_mackerel": COMMON, "cod": COMMON, "silver_cod": COMMON,
    "catfish": COMMON,
    "salmon": UNCOMMON, "pink_trout": UNCOMMON, "rainbow_trout": UNCOMMON, "sea_bass": UNCOMMON, "flounder": UNCOMMON,
    "red_snapper": UNCOMMON, "scarlet_snapper": UNCOMMON, "shrimp": UNCOMMON, "raw_prawn": UNCOMMON, "clam": UNCOMMON,
    "mussel": UNCOMMON, "oyster": UNCOMMON, "squid": UNCOMMON, "purple_squid": UNCOMMON, "crab": UNCOMMON, "orange_crab": UNCOMMON,
    "eel": UNCOMMON, "brown_eel": UNCOMMON,
    "tuna": RARE, "yellowfin_tuna": RARE, "halibut": RARE, "mahi_mahi": RARE, "lobster": RARE, "red_lobster": RARE, "octopus": RARE,
    "red_octopus": RARE, "pufferfish": RARE, "spotted_pufferfish": RARE, "lionfish": RARE, "koi": RARE, "goldfish": RARE,
    "marlin": PRIZE, "swordfish": PRIZE, "barracuda": PRIZE,
}
VANILLA_FISH = [("minecraft:cod", 60, True), ("minecraft:salmon", 25, True), ("minecraft:tropical_fish", 2, False),
                ("minecraft:pufferfish", 13, False)]

# the ingredient groups (item tags hexhaki:seafood/<group>): any one of them will do
GROUPS = {
    "salmon": ["salmon", "salmon_fillet", "salmon_steak", "salmon_cut", "raw_salmon_slice", "minecraft:salmon"],
    "tuna": ["tuna", "yellowfin_tuna", "tuna_fillet", "tuna_steak", "raw_tuna_steak", "raw_tuna_slice"],
    "cod": ["cod", "silver_cod", "raw_cod_slice", "minecraft:cod"],
    "whitefish": ["cod", "silver_cod", "halibut", "flounder", "sea_bass", "tilapia", "perch", "catfish", "raw_cod_slice",
                  "raw_whitefish_fillet", "whitefish_fillet", "skinless_whitefish_loin", "herb_whitefish_fillet", "silver_fish_fillet",
                  "minecraft:cod"],
    "mackerel": ["mackerel", "blue_mackerel", "mackerel_fillet", "skin_on_mackerel_fillet"],
    "trout": ["pink_trout", "rainbow_trout", "trout_fillet"],
    "snapper": ["red_snapper", "scarlet_snapper", "pink_fish_fillet", "thick_cut_pink_fish_fillet"],
    "small_fish": ["anchovy", "sardine", "herring", "small_brown_fish", "small_silver_fish"],
    "big_fish": ["swordfish", "swordfish_steak", "marlin", "mahi_mahi", "barracuda"],
    "eel": ["eel", "brown_eel"],
    "shrimp": ["shrimp", "raw_prawn", "peeled_shrimp"],
    "crab": ["crab", "orange_crab"],
    "lobster": ["lobster", "red_lobster"],
    "squid": ["squid", "purple_squid"],
    "octopus": ["octopus", "red_octopus"],
    "shellfish": ["clam", "mussel", "oyster"],
    "roe_fish": ["salmon", "pink_trout", "rainbow_trout", "herring"],
}
GROUP_NAMES = {
    "salmon": "Any salmon", "tuna": "Any tuna", "cod": "Any cod", "whitefish": "Any white fish", "mackerel": "Any mackerel",
    "trout": "Any trout", "snapper": "Any snapper", "small_fish": "Any small fish", "big_fish": "Any big game fish",
    "eel": "Any eel", "shrimp": "Any shrimp", "crab": "Any crab", "lobster": "Any lobster", "squid": "Any squid",
    "octopus": "Any octopus", "shellfish": "Any shellfish", "roe_fish": "A fish with roe", "fish": "Any fish",
    "seafood": "Any seafood", "cooked_fish": "Any cooked fish", "cooked_salmon": "Any cooked salmon",
}

# the cuts (crafting): {cut: [(its whole fish or cut, how many go in), how many come out]}; several ways to one cut are listed apart
CUTS = [
    ("salmon_fillet", ["salmon"], 2), ("salmon_fillet", ["minecraft:salmon"], 2), ("salmon_steak", ["salmon", "salmon"], 3),
    ("raw_salmon_slice", ["salmon_fillet"], 3), ("salmon_cut", ["salmon_steak"], 2),
    ("tuna_fillet", ["tuna"], 2), ("tuna_steak", ["tuna", "tuna"], 3), ("raw_tuna_steak", ["yellowfin_tuna"], 2),
    ("raw_tuna_slice", ["tuna_fillet"], 3),
    ("raw_cod_slice", ["cod"], 2), ("raw_cod_slice", ["minecraft:cod"], 2),
    ("raw_whitefish_fillet", ["halibut"], 2), ("whitefish_fillet", ["flounder"], 2), ("skinless_whitefish_loin", ["sea_bass"], 2),
    ("herb_whitefish_fillet", ["raw_whitefish_fillet", "minecraft:seagrass"], 1), ("silver_fish_fillet", ["silver_cod"], 2),
    ("pink_fish_fillet", ["red_snapper"], 2), ("thick_cut_pink_fish_fillet", ["scarlet_snapper"], 2),
    ("trout_fillet", ["rainbow_trout"], 2), ("trout_fillet", ["pink_trout"], 2),
    ("mackerel_fillet", ["mackerel"], 2), ("skin_on_mackerel_fillet", ["blue_mackerel"], 2),
    ("swordfish_steak", ["swordfish"], 3), ("peeled_shrimp", ["shrimp"], 1), ("peeled_shrimp", ["raw_prawn"], 1),
]

# the plain cooked dishes: {dish: the fish or cut it is cooked from} (a furnace, a smoker or a campfire; "smoked" and "dried" ones the
# smoker only)
COOKED = {
    "grilled_fish": "cod", "silver_skinned_grilled_fish": "silver_cod", "chargrilled_fish": "sea_bass",
    "golden_grilled_fish": "tilapia", "dark_chargrilled_whole_fish": "catfish", "golden_whole_grilled_fish": "red_snapper",
    "grilled_fish_on_black_plate": "scarlet_snapper", "steamed_whitefish": "skinless_whitefish_loin",
    "grilled_fish_fillet": "raw_whitefish_fillet", "seared_salmon": "salmon_fillet", "round_salmon_steak": "salmon_steak",
    "roast_salmon_on_plate": "salmon", "grilled_eel_strips": "eel", "herb_roasted_trout": "rainbow_trout",
    "salt_baked_fish": "halibut", "whole_salt_crusted_fish": "flounder", "grilled_fish_on_board": "swordfish_steak",
    "board_grilled_fish": "mahi_mahi", "skin_on_herb_grilled_fish": "skin_on_mackerel_fillet", "herb_grilled_fish": "herb_whitefish_fillet",
    "baked_fish_fillet": "whitefish_fillet", "grilled_whole_fish": "perch", "seared_tuna_steaks": "tuna_steak",
    "seared_tuna_sashimi": "raw_tuna_slice", "seared_fish_slices": "pink_fish_fillet", "chargrilled_eel": None,
    "smoked_whole_fish": "herring", "smoked_salmon": "salmon_cut", "smoked_fish_slices": "silver_fish_fillet",
    "dried_fish_strips": "small_silver_fish", "dark_dried_fish_strips": "small_brown_fish", "dried_fish_sticks": "sardine",
}
COOKED = {k: v for k, v in COOKED.items() if v}
SMOKER_ONLY = ("smoked", "dried")
COOKED_SALMON = ["seared_salmon", "round_salmon_steak", "roast_salmon_on_plate", "smoked_salmon", "minecraft:cooked_salmon"]

# the seafood a dish's name asks for: every one its words name (PROTEINS), else a colour's (COLOURS), else any fish (GENERIC)
PROTEINS = [
    (("unagi", "eel"), "#eel"),
    (("ikura", "roe", "tobiko", "caviar"), "#roe_fish"),
    (("negitoro", "tuna", "maguro"), "#tuna"),
    (("salmon",), "#salmon"),
    (("trout",), "#trout"),
    (("mackerel", "saba"), "#mackerel"),
    (("shrimp", "prawn", "ebi"), "#shrimp"),
    (("crab", "kani", "california"), "#crab"),
    (("lobster",), "#lobster"),
    (("octopus", "tako"), "#octopus"),
    (("squid", "calamari", "ika"), "#squid"),
    (("mussel",), "mussel"),
    (("clam",), "clam"),
    (("oyster",), "oyster"),
    (("shellfish",), "#shellfish"),
    (("sardine", "sardines", "anchovy", "anchovies", "whitebait", "herring"), "#small_fish"),
    (("cod",), "#cod"),
    (("swordfish", "marlin"), "#big_fish"),
    (("whitefish",), "#whitefish"),
    (("snapper",), "#snapper"),
    (("seafood", "mixed", "assorted", "chirashi", "poke", "rainbow", "platter"), "#seafood"),
]
COLOURS = [(("white", "silver"), "#whitefish"), (("pink",), "#snapper")]
GENERIC = (("fish", "fishball", "fishballs", "fishcake", "fishcakes", "naruto", "narutomaki", "kebab", "tempura", "fingers",
            "nuggets", "nugget", "croquettes", "cutlet"), "#fish")
# twice the seafood: a platter, a thick cut
TWICE = {"mixed", "assorted", "platter", "rainbow", "thick", "triple"}
# words that mean it comes cooked (a cooked fish goes in, not a raw one)
COOKED_WORDS = ("grilled", "roast", "roasted", "baked", "seared", "steamed", "chargrilled", "teriyaki", "glazed", "flake", "flakes",
                "cooked", "smoked")
# Minecraft's own foods standing in for the rest, by the words that ask for them (each at most once): wheat seeds for rice, dried kelp
# for nori, kelp for greens and cabbage, seagrass for herbs and scallion, an apple for avocado, a melon slice for mango, glow berries for
# lemon and lime, beetroot for tomato, chili and pepper, a brown mushroom for miso and soy, a honey bottle for a glaze, a milk bucket for
# cream and cheese, wheat for flour, batter and noodles, a sea pickle for tartar sauce, sweet berries for a dip, sugar for a cure
RICE, NORI = "minecraft:wheat_seeds", "minecraft:dried_kelp"
WORDS = {
    "nigiri": [RICE], "maki": [RICE, NORI], "uramaki": [RICE, NORI], "hosomaki": [RICE, NORI], "gunkan": [RICE, NORI],
    "temaki": [RICE, NORI], "onigiri": [RICE, NORI], "rice": [RICE], "don": [RICE], "chirashi": [RICE], "poke": [RICE],
    "risotto": [RICE, "minecraft:milk_bucket"], "paella": [RICE, "minecraft:beetroot"], "curry": [RICE, "minecraft:cocoa_beans"],
    "nori": [NORI], "seaweed": [NORI], "ramen": ["minecraft:wheat", NORI],
    "lettuce": ["minecraft:kelp"], "greens": ["minecraft:kelp"], "salad": ["minecraft:kelp"], "cabbage": ["minecraft:kelp"],
    "green": ["minecraft:kelp"], "vegetable": ["minecraft:carrot"], "vegetables": ["minecraft:carrot"],
    "herb": ["minecraft:seagrass"], "herbs": ["minecraft:seagrass"], "parsley": ["minecraft:seagrass"],
    "scallion": ["minecraft:seagrass"], "negitoro": ["minecraft:seagrass"], "avocado": ["minecraft:apple"],
    "mango": ["minecraft:melon_slice"], "tropical": ["minecraft:melon_slice"], "lemon": ["minecraft:glow_berries"],
    "lime": ["minecraft:glow_berries"], "ceviche": ["minecraft:glow_berries"], "tomato": ["minecraft:beetroot"],
    "chili": ["minecraft:beetroot"], "spicy": ["minecraft:beetroot"], "pepper": ["minecraft:beetroot"],
    "mushroom": ["minecraft:brown_mushroom"], "miso": ["minecraft:brown_mushroom"], "soy": ["minecraft:brown_mushroom"],
    "teriyaki": ["minecraft:brown_mushroom", "minecraft:honey_bottle"], "glazed": ["minecraft:honey_bottle"],
    "honey": ["minecraft:honey_bottle"], "egg": ["minecraft:egg"], "tamago": ["minecraft:egg"], "omelette": ["minecraft:egg"],
    "breakfast": ["minecraft:egg"], "golden": ["minecraft:egg"], "naruto": ["minecraft:wheat", "minecraft:egg"],
    "narutomaki": ["minecraft:wheat", "minecraft:egg"],
    "creamy": ["minecraft:milk_bucket"], "cream": ["minecraft:milk_bucket"], "alfredo": ["minecraft:milk_bucket"],
    "cheese": ["minecraft:milk_bucket"], "chowder": ["minecraft:milk_bucket", "minecraft:potato"],
    "gratin": ["minecraft:milk_bucket", "minecraft:potato"], "bagel": ["minecraft:bread", "minecraft:milk_bucket"],
    "panini": ["minecraft:bread", "minecraft:milk_bucket"], "quiche": ["minecraft:egg", "minecraft:wheat", "minecraft:milk_bucket"],
    "casserole": ["minecraft:potato", "minecraft:milk_bucket"], "bake": ["minecraft:potato"],
    "pie": ["minecraft:wheat", "minecraft:egg"], "pot": ["minecraft:carrot", "minecraft:potato"], "crust": ["minecraft:wheat"],
    "shortcrust": ["minecraft:wheat"], "pastry": ["minecraft:wheat", "minecraft:egg"], "empanada": ["minecraft:wheat", "minecraft:egg"],
    "turnover": ["minecraft:wheat", "minecraft:egg"], "wellington": ["minecraft:wheat", "minecraft:brown_mushroom", "minecraft:egg"],
    "pasta": ["minecraft:wheat", "minecraft:egg"], "spaghetti": ["minecraft:wheat", "minecraft:beetroot"],
    "lasagna": ["minecraft:wheat", "minecraft:milk_bucket", "minecraft:beetroot"],
    "pizza": ["minecraft:wheat", "minecraft:beetroot", "minecraft:milk_bucket"], "flatbread": ["minecraft:wheat", "minecraft:seagrass"],
    "noodle": ["minecraft:wheat"], "dumplings": ["minecraft:wheat"], "gyoza": ["minecraft:wheat", "minecraft:kelp"],
    "shumai": ["minecraft:wheat"], "taco": ["minecraft:wheat", "minecraft:kelp"], "tacos": ["minecraft:wheat", "minecraft:kelp"],
    "burrito": ["minecraft:wheat", "minecraft:carrot"], "wrap": ["minecraft:wheat", "minecraft:kelp"],
    "canape": ["minecraft:bread"], "cracker": ["minecraft:wheat"], "cookies": ["minecraft:wheat", "minecraft:sugar"],
    "tempura": ["minecraft:wheat", "minecraft:egg"], "battered": ["minecraft:wheat", "minecraft:egg"],
    "breaded": ["minecraft:wheat", "minecraft:egg"], "crispy": ["minecraft:wheat", "minecraft:egg"],
    "nugget": ["minecraft:wheat", "minecraft:egg"], "nuggets": ["minecraft:wheat", "minecraft:egg"],
    "fingers": ["minecraft:wheat"], "finger": ["minecraft:wheat"], "sticks": ["minecraft:wheat"],
    "croquette": ["minecraft:potato", "minecraft:wheat", "minecraft:egg"], "croquettes": ["minecraft:potato", "minecraft:wheat",
                                                                                           "minecraft:egg"],
    "cutlet": ["minecraft:wheat", "minecraft:egg"], "fishcake": ["minecraft:potato"], "fishcakes": ["minecraft:potato"],
    "cakes": ["minecraft:potato"], "cake": ["minecraft:potato"], "patty": ["minecraft:wheat"], "fried": ["minecraft:wheat"],
    "bites": ["minecraft:wheat"], "chips": ["minecraft:potato"], "fries": ["minecraft:potato"],
    "bread": ["minecraft:bread"], "burger": ["minecraft:bread", "minecraft:kelp"], "sandwich": ["minecraft:bread"],
    "toast": ["minecraft:bread"], "toasted": ["minecraft:bread"], "baguette": ["minecraft:bread"], "sub": ["minecraft:bread", "minecraft:kelp"],
    "hotdog": ["minecraft:bread", "minecraft:beetroot"], "club": ["minecraft:bread", "minecraft:kelp", "minecraft:beetroot"],
    "skewer": ["minecraft:stick"], "kebab": ["minecraft:stick"], "stick": ["minecraft:stick"],
    "jar": ["minecraft:glass_bottle"], "preserve": ["minecraft:glass_bottle"], "pickled": ["minecraft:glass_bottle"],
    "pate": ["minecraft:glass_bottle"], "paste": ["minecraft:glass_bottle"], "caviar": ["minecraft:glass_bottle"],
    "canned": ["minecraft:iron_nugget"], "foil": ["minecraft:iron_nugget"], "sesame": ["minecraft:pumpkin_seeds"],
    "dip": ["minecraft:sweet_berries"], "sauce": ["minecraft:sweet_berries"], "dipping": ["minecraft:sweet_berries"],
    "tartar": ["minecraft:sea_pickle"], "cured": ["minecraft:sugar"], "purple": ["minecraft:sweet_berries"],
    "leaf": ["#minecraft:leaves"], "banana": ["#minecraft:leaves"], "olive": ["minecraft:sunflower"],
    "bowl": ["minecraft:bowl"], "don": [RICE, "minecraft:bowl"], "soup": ["minecraft:bowl"], "stew": ["minecraft:bowl", "minecraft:potato"],
    "hotpot": ["minecraft:bowl", "minecraft:brown_mushroom"], "broth": ["minecraft:bowl"],
}
# words a dish's chapter reads differently: a sushi roll is rice and nori, a bread roll or a rolled fish is not; fried rice is egg, not
# batter
SUSHI_ONLY = {"roll": [RICE, NORI], "rolls": [RICE, NORI]}
# a category's own: what every dish of it has
CATEGORY_STAPLES = {
    "sushi": [RICE], "rice_bowls": [RICE, "minecraft:bowl"], "soups_stews": ["minecraft:bowl"],
    "fried_snacks": ["minecraft:wheat"], "sandwiches_wraps": [], "international_meals": [], "preserved_and_other": [],
    "grilled_baked": [], "sashimi_salads": [],
}
# never put in twice (what comes back out, or would be silly twice)
NO_TWICE = {"minecraft:bowl", "minecraft:milk_bucket", "minecraft:honey_bottle", "minecraft:glass_bottle", "#minecraft:leaves",
            "minecraft:iron_nugget"}
# more of Minecraft's own foods, to tell two dishes of the same ingredients apart
EXTRA = ["minecraft:carrot", "minecraft:kelp", "minecraft:seagrass", "minecraft:potato", "minecraft:beetroot",
         "minecraft:brown_mushroom", "minecraft:glow_berries", "minecraft:sweet_berries", "minecraft:egg", "minecraft:red_mushroom",
         "minecraft:apple", "minecraft:melon_slice", "minecraft:sugar", "minecraft:pumpkin_seeds", "minecraft:baked_potato",
         "minecraft:cocoa_beans", "minecraft:wheat", "minecraft:dried_kelp", "minecraft:wheat_seeds", "minecraft:beetroot_seeds",
         "minecraft:melon_seeds", "minecraft:sea_pickle"]
# tried first in a chapter (what such a dish would most likely have: cucumber-like kelp, scallion, lemon, sesame on sushi; dill and a
# cure on preserves; vegetables in a pie)
CHAPTER_EXTRA = {
    "sushi": ["minecraft:kelp", "minecraft:seagrass", "minecraft:glow_berries", "minecraft:pumpkin_seeds", "minecraft:egg",
              "minecraft:beetroot", "minecraft:apple", "minecraft:carrot", "minecraft:melon_slice"],
    "sashimi_salads": ["minecraft:kelp", "minecraft:seagrass", "minecraft:glow_berries", "minecraft:pumpkin_seeds", "minecraft:beetroot",
                       "minecraft:carrot", "minecraft:sweet_berries"],
    "preserved_and_other": ["minecraft:sugar", "minecraft:seagrass", "minecraft:glow_berries", "minecraft:kelp", "minecraft:beetroot",
                            "minecraft:sweet_berries", "minecraft:carrot"],
    "rice_bowls": ["minecraft:kelp", "minecraft:seagrass", "minecraft:egg", "minecraft:pumpkin_seeds", "minecraft:carrot",
                   "minecraft:beetroot", "minecraft:glow_berries"],
    "soups_stews": ["minecraft:carrot", "minecraft:potato", "minecraft:kelp", "minecraft:seagrass", "minecraft:brown_mushroom",
                    "minecraft:beetroot"],
    "international_meals": ["minecraft:carrot", "minecraft:potato", "minecraft:brown_mushroom", "minecraft:seagrass",
                            "minecraft:beetroot", "minecraft:kelp", "minecraft:egg"],
    "sandwiches_wraps": ["minecraft:kelp", "minecraft:beetroot", "minecraft:carrot", "minecraft:egg", "minecraft:seagrass",
                         "minecraft:potato"],
    "fried_snacks": ["minecraft:glow_berries", "minecraft:sweet_berries", "minecraft:seagrass", "minecraft:potato", "minecraft:kelp",
                     "minecraft:carrot"],
    "grilled_baked": ["minecraft:glow_berries", "minecraft:seagrass", "minecraft:kelp", "minecraft:carrot", "minecraft:beetroot",
                      "minecraft:potato"],
}
# no two recipes may take the same: Minecraft's own shapeless food recipes too
VANILLA_SHAPELESS = [
    ["minecraft:bowl", "minecraft:brown_mushroom", "minecraft:red_mushroom"],
    ["minecraft:pumpkin", "minecraft:sugar", "minecraft:egg"],
    ["minecraft:spider_eye", "minecraft:brown_mushroom", "minecraft:sugar"],
]

# a dish's food: (hunger it fills, saturation) by chapter
FOOD = {
    "whole_fish": (2, 0.1), "raw_cuts": (2, 0.2), "sushi": (4, 0.5), "sashimi_salads": (4, 0.6), "fried_snacks": (5, 0.6),
    "grilled_baked": (6, 0.8), "rice_bowls": (8, 0.7), "soups_stews": (8, 0.7), "sandwiches_wraps": (7, 0.7),
    "international_meals": (9, 0.8), "preserved_and_other": (4, 0.5),
}
BIG_FISH = {"tuna", "yellowfin_tuna", "marlin", "swordfish", "halibut", "mahi_mahi", "barracuda", "salmon", "lobster", "red_lobster",
            "octopus", "red_octopus", "catfish"}
POISON = {"pufferfish", "spotted_pufferfish", "lionfish"}
# what a cook asks for it (emeralds for how many): by chapter
PRICE = {
    "whole_fish": (1, 6), "raw_cuts": (1, 6), "sushi": (1, 4), "sashimi_salads": (1, 3), "fried_snacks": (1, 3),
    "grilled_baked": (1, 2), "rice_bowls": (1, 1), "soups_stews": (1, 1), "sandwiches_wraps": (1, 2), "international_meals": (2, 1),
    "preserved_and_other": (1, 2),
}


def manifest(path=ZIP):
    """[(id, name, chapter, texture path in the pack)] in the pack's order."""
    with zipfile.ZipFile(path) as z:
        rows = list(csv.DictReader(io.TextIOWrapper(z.open("manifest.csv"), encoding="utf-8")))
    out = []
    for r in rows:
        out.append((r["item_id"], r["food_name"], MOVED.get(r["item_id"], r["category"]), r["texture_path"]))
    return out


def all_groups(foods):
    """Every group's items: GROUPS, plus every fish, every seafood and every cooked fish."""
    ids = {f[0] for f in foods}
    groups = {k: list(v) for k, v in GROUPS.items()}
    shell = set(GROUPS["shrimp"] + GROUPS["crab"] + GROUPS["lobster"] + GROUPS["squid"] + GROUPS["octopus"] + GROUPS["shellfish"])
    raw = [f[0] for f in foods if f[2] in ("whole_fish", "raw_cuts")]
    groups["fish"] = [i for i in raw if i not in shell] + ["minecraft:cod", "minecraft:salmon"]
    groups["seafood"] = raw + ["minecraft:cod", "minecraft:salmon"]
    groups["cooked_fish"] = list(COOKED) + ["minecraft:cooked_cod", "minecraft:cooked_salmon"]
    groups["cooked_salmon"] = list(COOKED_SALMON)
    for name, members in groups.items():
        for m in members:
            if ":" not in m and m not in ids:
                raise ValueError(f"group {name}: no food {m}")
    return groups


def members(slot, groups):
    """The items one ingredient takes (a group's, or the one item)."""
    if slot.startswith("#minecraft:"):
        return {slot}
    if slot.startswith("#"):
        return {m if ":" in m else f"{NS}:{m}" for m in groups[slot[1:]]}
    return {slot if ":" in slot else f"{NS}:{slot}"}


def conflict(a, b, groups):
    """Whether one set of items could fill both shapeless recipes a and b (as many ingredients, each paired with one it overlaps)."""
    if len(a) != len(b):
        return False
    sa = [members(s, groups) for s in a]
    sb = [members(s, groups) for s in b]
    match = [-1] * len(b)

    def augment(i, seen):
        for j in range(len(b)):
            if j not in seen and sa[i] & sb[j]:
                seen.add(j)
                if match[j] < 0 or augment(match[j], seen):
                    match[j] = i
                    return True
        return False

    return all(augment(i, set()) for i in range(len(a)))


def words_of(dish):
    return dish.split("_")


def protein(dish, chapter):
    """The seafood the dish's name asks for, cooked if its name says so (a list: none, one, two or more)."""
    w = words_of(dish)
    ws = set(w)
    found = []
    for keys, slot in PROTEINS:
        if ws & set(keys) and slot not in found:
            found.append(slot)
    if not found:
        for keys, slot in COLOURS:
            if ws & set(keys) and slot not in found:
                found.append(slot)
    if (not found or ("fish" in ws and "and" in ws)) and ws & set(GENERIC[0]):
        found.append(GENERIC[1])
    cooked = chapter == "grilled_baked" or bool(ws & set(COOKED_WORDS))
    out = []
    for slot in found:
        if cooked:
            if slot == "#salmon":
                slot = "#cooked_salmon"
            elif slot == "#eel":
                slot = "grilled_eel_strips"
            elif slot == "#tuna":
                slot = "seared_tuna_steaks"
            elif slot in ("#fish", "#whitefish", "#cod", "#snapper", "#trout", "#mackerel", "#small_fish", "#big_fish"):
                slot = "#cooked_fish"
        if slot not in out:
            out.append(slot)
    if ws & TWICE and out:
        out.append(out[0])  # a platter, a thick cut: twice the seafood
    return out


def staples(dish, chapter):
    w = words_of(dish)
    ws = set(w)
    out = []
    for word in w:
        items = WORDS.get(word, [])
        if chapter == "sushi":
            items = items + SUSHI_ONLY.get(word, [])
        for item in items:
            if item not in out:
                out.append(item)
    if "rice" in ws and "fried" in ws:  # fried rice: egg, no batter
        out = [i for i in out if i != "minecraft:wheat"] + (["minecraft:egg"] if "minecraft:egg" not in out else [])
    if "sashimi" in ws:
        out = [i for i in out if i != RICE]
    for item in CATEGORY_STAPLES.get(chapter, []):
        if item == RICE and "sashimi" in ws:
            continue
        if item == "minecraft:wheat" and ws & {"omelette", "egg", "mushroom", "soup", "rice"}:
            continue
        if item not in out:
            out.append(item)
    if chapter == "sandwiches_wraps" and "minecraft:bread" not in out and "minecraft:wheat" not in out:
        out.append("minecraft:bread")
    return out


def output_count(dish, chapter):
    w = set(words_of(dish))
    if "pair" in w:
        return 2
    if chapter == "sushi":
        return 2
    if w & {"bites", "nuggets", "fingers", "sticks", "fishballs", "dumplings", "shumai", "gyoza", "cookies", "rings"}:
        return 3
    return 1


def derived(dish, ids):
    """A pair made of two of its dish, slices cut from a whole one: (ingredients, how many), or None."""
    if dish.endswith("_pair") and dish[:-5] in ids:
        return [dish[:-5], dish[:-5]], 1
    if dish.endswith("_slice") and dish[:-6] in ids:
        return [dish[:-6]], 4
    return None


def resolve(slots, taken, groups, chapter=None):
    """slots made apart from every recipe in {@code taken}: the seafood, then a staple, put in twice, then another of Minecraft's foods
    added (its chapter's likeliest first), until none is filled by the same items (at most nine)."""
    def free(s):
        return not any(conflict(s, t, groups) for t in taken)

    if free(slots):
        return slots
    likely = CHAPTER_EXTRA.get(chapter, [])
    for extra in [x for x in slots if x not in NO_TWICE] + likely + [e for e in EXTRA if e not in likely]:
        trial = slots + [extra]
        if len(trial) <= 9 and free(trial):
            return trial
    for a in EXTRA:
        for b in EXTRA:
            trial = slots + [a, b]
            if len(trial) <= 9 and free(trial):
                return trial
    raise ValueError(f"no free recipe for {slots}")


def plan(foods):
    """Every recipe: [(recipe name, kind, [ingredients], result, count)], kind 'craft' (shapeless), 'cook' (furnace, smoker and
    campfire), 'smoke' (the smoker and the campfire only); and every food's way: {id: (method, ingredients, count)} (method 'catch',
    'craft', 'cook' or 'smoke'), the cookbook's."""
    groups = all_groups(foods)
    ids = {f[0] for f in foods}
    chapter = {f[0]: f[2] for f in foods}
    recipes, ways, taken = [], {}, [list(v) for v in VANILLA_SHAPELESS]
    for dish, ingredients, count in CUTS:
        assert dish in ids, dish
        for i in ingredients:
            assert ":" in i or i in ids, i
        if any(conflict(ingredients, t, groups) for t in taken):
            raise ValueError(f"cut {dish} {ingredients} is taken")
        name = dish if dish not in ways else dish + "_from_" + ingredients[0].split(":")[-1]
        recipes.append((name, "craft", list(ingredients), dish, count))
        taken.append(list(ingredients))
        ways.setdefault(dish, ("craft", list(ingredients), count))
    cooked_inputs = set()
    for dish, raw in COOKED.items():
        assert dish in ids and raw in ids, (dish, raw)
        assert raw not in cooked_inputs, raw
        cooked_inputs.add(raw)
        kind = "smoke" if dish.split("_")[0] in SMOKER_ONLY else "cook"
        recipes.append((dish, kind, [raw], dish, 1))
        ways[dish] = (kind, [raw], 1)
    for dish, _, ch, _ in foods:
        if dish in FISHING:
            ways[dish] = ("catch", [], 1)
    for ch in CHAPTERS:
        for dish, _, c, _ in foods:
            if c != ch or dish in ways:
                continue
            if ch == "whole_fish":
                raise ValueError(f"{dish}: a whole fish nobody catches")
            base = derived(dish, ids)
            if base:  # two of a dish make its pair; a whole one cuts into slices
                slots, count = base
                if any(conflict(slots, t, groups) for t in taken):
                    raise ValueError(f"{dish}: {slots} is taken")
                taken.append(slots)
                recipes.append((dish, "craft", slots, dish, count))
                ways[dish] = ("craft", slots, count)
                continue
            slots = protein(dish, ch) + staples(dish, ch)
            if not slots:
                raise ValueError(f"{dish}: no ingredients")
            if len(slots) > 9:
                slots = slots[:9]
            slots = resolve(slots, taken, groups, ch)
            taken.append(slots)
            count = output_count(dish, ch)
            recipes.append((dish, "craft", slots, dish, count))
            ways[dish] = ("craft", slots, count)
    missing = ids - set(ways)
    if missing:
        raise ValueError(f"no way to {sorted(missing)}")
    return recipes, ways, groups


def ingredient_json(slot):
    if slot.startswith("#minecraft:"):
        return {"tag": slot[1:]}
    if slot.startswith("#"):
        return {"tag": f"{NS}:seafood/{slot[1:]}"}
    return {"item": slot if ":" in slot else f"{NS}:{slot}"}


def recipe_files(recipes):
    out = {}
    for name, kind, ingredients, result, count in recipes:
        res = result if ":" in result else f"{NS}:{result}"
        base = f"data/{NS}/recipes/seafood/{name}"
        if kind == "craft":
            body = {"type": "minecraft:crafting_shapeless", "category": "misc",
                    "ingredients": [ingredient_json(i) for i in ingredients], "result": {"item": res, "count": count}}
            out[base + ".json"] = body
            continue
        source = ingredient_json(ingredients[0])
        ways = [("smoking", "_smoking", 100), ("campfire_cooking", "_campfire", 600)]
        if kind == "cook":
            ways.insert(0, ("smelting", "", 200))
        for rtype, suffix, time in ways:
            out[base + suffix + ".json"] = {"type": f"minecraft:{rtype}", "category": "food", "ingredient": source, "result": res,
                                            "experience": 0.35, "cookingtime": time}
    return out


def fish_table():
    entries = []
    for item, weight, smelt in VANILLA_FISH:
        e = {"type": "minecraft:item", "name": item, "weight": weight}
        if smelt:
            e["functions"] = [{"function": "minecraft:furnace_smelt", "conditions": [
                {"condition": "minecraft:entity_properties", "entity": "this", "predicate": {"flags": {"is_on_fire": True}}}]}]
        entries.append(e)
    for fish, weight in FISHING.items():
        entries.append({"type": "minecraft:item", "name": f"{NS}:{fish}", "weight": weight})
    return {"type": "minecraft:fishing", "pools": [{"bonus_rolls": 0.0, "entries": entries, "rolls": 1.0}],
            "random_sequence": "minecraft:gameplay/fishing/fish"}


def food_of(dish, chapter):
    hunger, saturation = FOOD[chapter]
    if chapter == "whole_fish" and dish in BIG_FISH:
        hunger, saturation = 3, 0.2
    if dish in POISON:
        hunger, saturation = 1, 0.1
    return hunger, saturation


def flags(dish, chapter, ingredients):
    """What else it is: poison (a pufferfish's, a lionfish's: poison and hunger as Minecraft's pufferfish), snack (eaten quickly, as
    dried kelp is: a piece of sushi), bowl (its bowl comes back when it is eaten, as a stew's)."""
    out = []
    if dish in POISON:
        out.append("poison")
    if chapter == "sushi":
        out.append("snack")
    if "minecraft:bowl" in ingredients:
        out.append("bowl")
    return out


# the cookbook itself: a book and any fish
COOKBOOK = ("cookbook", ["minecraft:book", "#fish"], 1)


def generate(path=ZIP):
    """{jar entry: bytes}: everything the game needs of the cooking (build.py seafood_assets)."""
    foods = manifest(path)
    recipes, ways, groups = plan(foods)
    out = {}
    with zipfile.ZipFile(path) as z:
        for dish, _, _, texture in foods:
            out[f"assets/{NS}/textures/item/seafood/{dish}.png"] = z.read(texture)
            model = {"parent": "minecraft:item/generated", "textures": {"layer0": f"{NS}:item/seafood/{dish}"}}
            out[f"assets/{NS}/models/item/{dish}.json"] = (json.dumps(model, indent=2) + "\n").encode("utf-8")
    name, ingredients, count = COOKBOOK
    if any(conflict(ingredients, r[2], groups) for r in recipes if r[1] == "craft"):
        raise ValueError("the cookbook's recipe is taken")
    recipes = recipes + [(name, "craft", ingredients, name, count)]
    for name, body in recipe_files(recipes).items():
        out[name] = (json.dumps(body, indent=2) + "\n").encode("utf-8")
    for group, items in sorted(groups.items()):
        values = [i if ":" in i else f"{NS}:{i}" for i in items]
        out[f"data/{NS}/tags/items/seafood/{group}.json"] = (json.dumps({"replace": False, "values": values}, indent=2) + "\n").encode()
    out["data/minecraft/loot_tables/gameplay/fishing/fish.json"] = (json.dumps(fish_table(), indent=2) + "\n").encode("utf-8")
    # the cookbook's table: id, chapter, way, how many, ingredients, hunger, saturation, price (emeralds, how many), bite weight, flags
    rows = []
    for dish, _, chapter, _ in foods:
        method, ingredients, count = ways[dish]
        hunger, saturation = food_of(dish, chapter)
        cost, lot = PRICE[chapter]
        rows.append("\t".join([dish, chapter, method, str(count), ",".join(ingredients), str(hunger), f"{saturation:.2f}", str(cost),
                               str(lot), str(FISHING.get(dish, 0)), ",".join(flags(dish, chapter, ingredients)) or "-"]))
    out[f"assets/{NS}/cooking/seafood.tsv"] = ("\n".join(rows) + "\n").encode("utf-8")
    grows = ["\t".join([g, ",".join(groups[g]), GROUP_NAMES[g]]) for g in sorted(groups)]
    out[f"assets/{NS}/cooking/groups.tsv"] = ("\n".join(grows) + "\n").encode("utf-8")
    return out


# The small words Minecraft's own names keep in lower case ("Carrot on a Stick", "Book and Quill").
SMALL_WORDS = {"a", "an", "and", "as", "at", "in", "of", "on", "or", "the", "to", "with"}


def title_case(name):
    """The pack's name as Minecraft writes its own: every word capitalised but the small ones after the first."""
    words = name.split()
    return " ".join(w if i == 0 or w.lower() not in SMALL_WORDS else w.lower() for i, w in enumerate(words))


def names(path=ZIP):
    """The language file's names: every food's (the pack's own), the cookbook's chapters and groups."""
    out = {}
    for dish, name, _, _ in manifest(path):
        out[f"item.{NS}.{dish}"] = title_case(name)
    for chapter, name in CHAPTER_NAMES.items():
        out[f"{NS}.cooking.chapter.{chapter}"] = name
    for group, name in GROUP_NAMES.items():
        out[f"{NS}.cooking.group.{group}"] = name
    return out


def main():
    dest = sys.argv[1] if len(sys.argv) > 1 else os.path.join(ROOT, "build", "cooking")
    files = generate()
    for name, data in files.items():
        p = os.path.join(dest, name)
        os.makedirs(os.path.dirname(p), exist_ok=True)
        with open(p, "wb") as h:
            h.write(data)
    foods = manifest()
    recipes, ways, groups = plan(foods)
    kinds = {}
    for r in recipes:
        kinds[r[1]] = kinds.get(r[1], 0) + 1
    print(f"{len(foods)} foods, {len(recipes)} recipes {kinds}, {len(groups)} groups, {len(files)} files -> {dest}")


if __name__ == "__main__":
    main()

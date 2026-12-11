#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""5.2.5 (the owner, with input/fleet/HexPiece_Figureheads.zip and HexPiece_Colossal_Figureheads.zip: "These are figureheads for the
ships. They can be included, bought, purchased, crafted. They are replacements for the ones in the front that can be like upgradable and
just make sure it looks good and like placed properly. I already added the right measurements and the exact position it goes in. So you
just have to pretty much drop it there and that's it."): the owner's 46 carvings and 8 colossal ones for the jar.

The packs' own instructions (START_HERE.txt): Fitted/<ship>/<carving>.geo.json are "already in ship bind space": their cubes REPLACE the
direct cubes of the ship's `figurehead` bone (the G-8's icebreaker cheeks are in that bone and go with it), on the ship's own 512 fleet
texture, "Apply the ship transform once ... Applying another translation or scale will displace it"; "These ornamental modules have no
independent collision surfaces". So each fitted module goes in as it is, its one bone renamed nothing, its cubes untouched, at
assets/hexpiece/geo/figureheads/<ship>/<carving>.geo.json, drawn by client/fleet/Carving at her origin under her hull's bone (every
hull's `figurehead` bone and its parents pivot at her origin, unturned, and only her `visual` bone moves: checked here) with her
`figurehead` bone hidden.

What it makes: {jar entry: bytes}, {lang key: name}, the carvings' ids:
- data/hexpiece/figureheads.json: the catalogue (id, name, group, colossal, its carving upgraded from, materials, upgrade), what
  fleet/Figureheads reads;
- each carving an item, hexhaki:figurehead_<id>: its model, its icon (the carving fitted to the Vermilion Wyrm drawn on her atlas,
  tools/furniture_icons.py), its name, its crafting recipe (data/hexhaki/recipes/figurehead/<id>.json): a regular carving from three
  logs and two of its own material; a colossal one from its regular carving, four diamonds and four of its own material (its upgrade:
  the same less the carving).
"""
import io
import json
import os
import sys
import zipfile

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import furniture_icons  # noqa: E402
from PIL import Image  # noqa: E402

LOGS = {"tag": "minecraft:logs"}
GROUPS = {"wings": "Wings", "land": "Land", "open_sea": "Open sea", "deep_water": "Deep water", "legend": "Myth & monsters",
          "heraldry": "Heraldry"}
GROUP_ORDER = ["heraldry", "legend", "wings", "open_sea", "deep_water", "land"]

# a regular carving's own material (two of it, over three logs); every one different, so no two recipes are alike
MATERIAL = {
    "crab": "redstone", "kraken": "ink_sac", "lobster": "red_dye", "nautilus": "nautilus_shell",
    "skull": "bone", "sun": "gold_ingot", "trident": "prismarine_shard",
    "bison": "leather", "boar": "porkchop", "bull": "beef", "elk": "brown_dye", "fox": "sweet_berries", "horse": "wheat",
    "lion": "gold_nugget", "mammoth": "packed_ice", "panther": "black_dye", "ram": "white_wool", "rhino": "flint",
    "saber_cat": "yellow_dye", "stag": "spruce_sapling", "tiger": "orange_dye", "unicorn": "amethyst_shard", "walrus": "cod",
    "wolf": "gray_dye",
    "cobra": "spider_eye", "hydra": "slime_ball", "leviathan": "lapis_lazuli", "sea_dragon": "cyan_dye", "wyvern": "blaze_powder",
    "dolphin": "light_blue_dye", "manta": "blue_dye", "narwhal": "quartz", "orca": "coal", "sailfish": "salmon",
    "shark": "light_gray_dye", "turtle": "scute", "whale": "dried_kelp",
    "eagle": "feather", "griffin": "copper_ingot", "heron": "white_dye", "owl": "glow_ink_sac", "pelican": "tropical_fish",
    "phoenix": "blaze_rod", "raven": "charcoal", "swan": "egg", "toucan": "cocoa_beans",
}
# a colossal carving: the regular one it is carved up from, and its own material (four of it, with four diamonds)
COLOSSAL = {
    "cinder_sovereign": ("wyvern", "magma_block"),
    "frostveil_wyvern": ("sea_dragon", "blue_ice"),
    "ossuary_dracolich": ("skull", "bone_block"),
    "tempest_roc": ("eagle", "phantom_membrane"),
    "tempest_hydra": ("hydra", "prismarine_crystals"),
    "abyssal_leviathan": ("leviathan", "dark_prismarine"),
    "sunfire_griffin": ("griffin", "glowstone"),
    "crown_of_thorns": ("stag", "rose_bush"),
}
NAMES = {"saber_cat": "Saber Cat", "sea_dragon": "Sea Dragon", "crown_of_thorns": "Crown of Thorns"}
ICON_SHIP = "vermilion_wyrm"


def name(cid):
    return NAMES.get(cid) or " ".join(w.capitalize() for w in cid.split("_"))


def item(n):
    return {"item": n if ":" in n else "minecraft:" + n}


def recipe(cid):
    """(rows, key) of a carving's crafting recipe."""
    if cid in COLOSSAL:
        base, own = COLOSSAL[cid]
        return ["DMD", "MCM", "DMD"], {"D": item("diamond"), "M": item(own), "C": item("hexhaki:figurehead_" + base)}
    return [" M ", "LML", " L "], {"M": item(MATERIAL[cid]), "L": LOGS}


def materials(rows, key):
    """What a recipe takes, as the shipwright's menu pays it (fleet/Shipwright.Part: "#tag" or an item id, and how many), most first."""
    counts = {}
    for row in rows:
        for ch in row:
            if ch == " ":
                continue
            ing = key[ch]
            mat = "#" + ing["tag"] if "tag" in ing else ing["item"]
            counts[mat] = counts.get(mat, 0) + 1
    return [[m, n] for m, n in sorted(counts.items(), key=lambda e: (-e[1], e[0]))]


def chain(geo, bone):
    """The bone's parents up to her root: [(name, pivot, rotation)]."""
    by = {b["name"]: b for b in geo["bones"]}
    out = []
    while bone:
        b = by[bone]
        out.append((bone, b.get("pivot", [0, 0, 0]), b.get("rotation") or [0, 0, 0]))
        bone = b.get("parent")
    return out


def module(data, ship, cid, size):
    """A fitted module checked and written compact: one bone `figurehead` of cubes, on a texture of her atlas's size."""
    root = json.loads(data)
    geo = root["minecraft:geometry"][0]
    desc = geo["description"]
    if (desc.get("texture_width"), desc.get("texture_height")) != size:
        raise RuntimeError(f"Figurehead {cid} for {ship}: its texture is {desc.get('texture_width')} x {desc.get('texture_height')}, "
                           f"her atlas {size[0]} x {size[1]}")
    bones = geo["bones"]
    if len(bones) != 1 or bones[0]["name"] != "figurehead" or not bones[0].get("cubes"):
        raise RuntimeError(f"Figurehead {cid} for {ship}: not one bone `figurehead` of cubes")
    if any(bones[0].get("pivot", [0, 0, 0])) or any(bones[0].get("rotation") or [0, 0, 0]):
        raise RuntimeError(f"Figurehead {cid} for {ship}: its bone is moved or turned (it is meant in her bind space)")
    for c in bones[0]["cubes"]:
        for f in (c.get("uv") or {}).values():
            (u, v), (w, h) = f["uv"], f["uv_size"]
            if min(u, u + w) < 0 or min(v, v + h) < 0 or max(u, u + w) > size[0] or max(v, v + h) > size[1]:
                raise RuntimeError(f"Figurehead {cid} for {ship}: a face off her atlas")
    desc["identifier"] = f"geometry.hexpiece.figurehead.{ship}.{cid}"
    return json.dumps(root, separators=(",", ":")).encode("utf-8"), geo


def assets(regular, colossal, ships, geos, atlases):
    """{@code regular}, {@code colossal}: the owner's two packs (ZipFile). {@code ships}: every hull's id. {@code geos}: ship -> her built
    model (bytes, her working rig). {@code atlases}: ship -> her atlas (PNG bytes). Returns ({entry: bytes}, {lang: name}, ids)."""
    out, lang = {}, {}
    carvings = []
    for pack, colossal_pack in ((regular, False), (colossal, True)):
        names = pack.namelist()
        found = sorted({n.split("/")[2][:-len(".geo.json")] for n in names if n.startswith("Fitted/") and n.endswith(".geo.json")})
        for cid in found:
            if colossal_pack != (cid in COLOSSAL) or not colossal_pack and cid not in MATERIAL:
                raise RuntimeError(f"Figurehead {cid}: no material or upgrade given for it (tools/figureheads.py)")
            group = "colossal"
            if not colossal_pack:
                group = next((n.split("/")[1] for n in names if n.startswith("Editable/") and n.endswith(f"/{cid}.bbmodel")), None)
                if group not in GROUPS:
                    raise RuntimeError(f"Figurehead {cid}: its group {group} is unknown")
            for ship in ships:
                if f"Fitted/{ship}/{cid}.geo.json" not in names:
                    raise RuntimeError(f"Figurehead {cid}: no fitting for the {ship}")
            carvings.append((cid, group, pack))
    if len([c for c in carvings if c[1] != "colossal"]) != 46 or len([c for c in carvings if c[1] == "colossal"]) != 8:
        raise RuntimeError(f"Figureheads: {len(carvings)} carvings, the owner's packs hold 46 and 8")
    for ship in ships:
        geo = json.loads(geos[ship])["minecraft:geometry"][0]
        for bone, pivot, rot in chain(geo, "figurehead"):
            if any(pivot) or any(rot):
                raise RuntimeError(f"Figureheads: the {ship}'s {bone} bone is moved or turned (a carving drawn at her origin would miss it)")
    order = {g: i for i, g in enumerate(GROUP_ORDER + ["colossal"])}
    carvings.sort(key=lambda c: (order[c[1]], c[0]))
    catalogue = []
    ids = []
    for cid, group, pack in carvings:
        for ship in ships:
            atlas = Image.open(io.BytesIO(atlases[ship]))
            data, _ = module(pack.read(f"Fitted/{ship}/{cid}.geo.json"), ship, cid, atlas.size)
            out[f"assets/hexpiece/geo/figureheads/{ship}/{cid}.geo.json"] = data
        rows, key = recipe(cid)
        entry = {"id": cid, "name": name(cid), "group": group, "group_name": GROUPS.get(group, "Colossal"),
                 "colossal": group == "colossal", "materials": materials(rows, key)}
        if cid in COLOSSAL:
            entry["from"] = COLOSSAL[cid][0]
            entry["upgrade"] = [m for m in entry["materials"] if m[0] != "hexhaki:figurehead_" + COLOSSAL[cid][0]]
        else:
            up = next((c for c, (b, _) in COLOSSAL.items() if b == cid), None)
            if up:
                entry["upgrade_to"] = up
        catalogue.append(entry)
        iid = "figurehead_" + cid
        out[f"data/hexhaki/recipes/figurehead/{cid}.json"] = json.dumps(
            {"type": "minecraft:crafting_shaped", "category": "misc", "pattern": rows, "key": key,
             "result": {"item": "hexhaki:" + iid, "count": 1}}, indent=2).encode()
        out[f"assets/hexhaki/models/item/{iid}.json"] = json.dumps(
            {"parent": "minecraft:item/generated", "textures": {"layer0": f"hexhaki:item/figurehead/{cid}"}}, indent=2).encode()
        icon_geo = out[f"assets/hexpiece/geo/figureheads/{ICON_SHIP}/{cid}.geo.json"]
        out[f"assets/hexhaki/textures/item/figurehead/{cid}.png"] = icon(icon_geo, Image.open(io.BytesIO(atlases[ICON_SHIP])))
        lang["item.hexhaki." + iid] = name(cid) + " Figurehead"
        ids.append(iid)
    out["data/hexpiece/figureheads.json"] = json.dumps({"carvings": catalogue}, indent=1).encode()
    return out, lang, ids


def icon(geo_bytes, atlas):
    """A carving's 64 x 64 icon: as furniture_icons draws a piece (three-quarters from its front, -z), framed on the carving."""
    out = io.BytesIO()
    furniture_icons.render(json.loads(geo_bytes), atlas).save(out, "PNG")
    return out.getvalue()


def main():
    """python3 tools/figureheads.py OUT_DIR [JAR]: every carving's icon on a contact sheet, from the built jar's models and atlases."""
    root = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
    out_dir = sys.argv[1]
    os.makedirs(out_dir, exist_ok=True)
    jar = sys.argv[2] if len(sys.argv) > 2 else max(
        (os.path.join(root, "build", n) for n in os.listdir(os.path.join(root, "build")) if n.startswith("hexpiece-") and n.endswith(".jar")),
        key=os.path.getmtime)
    with zipfile.ZipFile(jar) as z:
        cat = json.loads(z.read("data/hexpiece/figureheads.json"))["carvings"]
        icons = [Image.open(io.BytesIO(z.read(f"assets/hexhaki/textures/item/figurehead/{c['id']}.png"))) for c in cat]
    sheet = Image.new("RGBA", (10 * 72, ((len(icons) + 9) // 10) * 72), (60, 60, 68, 255))
    for i, im in enumerate(icons):
        sheet.paste(im, ((i % 10) * 72 + 4, (i // 10) * 72 + 4), im)
    sheet.save(os.path.join(out_dir, "figurehead-icons.png"))


if __name__ == "__main__":
    main()

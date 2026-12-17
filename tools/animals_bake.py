#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""HexB1tDev's wildlife (6.4.1: the Wildlife Crown edition, input/wildlife_crown, kept unaltered) baked into GeckoLib's own
files: every Blockbench project (Bedrock format, cubes only, its texture embedded) written out as Blockbench's own Bedrock export writes
its geometry (js/formats/bedrock/bedrock.js compileCube and compileGroup: a cube's origin and every pivot mirrored on X, the X and Y of
every rotation turned the other way, the up and down faces' UVs read from their far corner), which is what GeckoLib reads. Their clips'
keyframes are written as the projects keep them: these projects store their keyframes in the Bedrock file's own sense already (turned
the Blockbench way, a bear's upright roar stood it on its head and a fish banking left turned its head to the right while it rolled
left; as stored, the bear stands and the fish turns into its bank, as GeckoLib plays them by npc/beast's own reading, ShipClips):

    assets/hexhaki/geo/wild/<id>.geo.json, assets/hexhaki/animations/wild/<id>.animation.json (its clips as
    animation.<id>.<clip>), assets/hexhaki/textures/entity/wild/<id>.png

Usage: python3 tools/animals_bake.py [OUT_DIR]   (writes the files there to look at; build.py calls assets() itself)
"""
import base64
import io
import json
import os
import re
import sys
import zipfile

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import bbmodel_unpack  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
# 6.4.1: HexB1tDev's Wildlife Crown edition (input/wildlife_crown/Wildlife-Crown-Blockbench.zip) replaces every earlier model. Its
# projects keep the earlier model identifiers' bones and clip names; each adds the species' own display clip (WildKind.display), and its
# size (1.1 to 1.4 times the earlier model's, Wildlife.csv) is baked into its cubes, pivots and position tracks, never applied again.
CROWN = os.path.join(ROOT, "input", "wildlife_crown", "Wildlife-Crown-Blockbench.zip")

# the game's species id: (its folder in the pack, the pack's own id)
_CROWN_FILES = {
    "frostfang": ("Normal", "frostfang"), "ironhorn": ("Normal", "ironhorn"), "crownstag": ("Normal", "crownstag"),
    "mossback": ("Normal", "mossback"), "sunmane": ("Normal", "sunmane"), "cragram": ("Normal", "cragram"),
    "riptide": ("Normal", "riptide"), "bluefin": ("Normal", "bluefin"), "grouper": ("Normal", "grouper"), "manta": ("Normal", "manta"),
    "starwake_whale_shark": ("Giant fish", "whale"), "ribboncrest_oarfish": ("Giant fish", "oar"),
    "breakwater_hammerhead": ("Giant fish", "hammer"), "sunwheel_mola": ("Giant fish", "sun"), "lanternjaw_angler": ("Giant fish", "angler"),
    "azure_sailfish": ("Giant fish", "sail"), "gilded_arowana": ("Giant fish", "arowana"), "ironridge_sturgeon": ("Giant fish", "sturgeon"),
    "festival_giant_koi": ("Giant fish", "koi"), "rivergate_alligator_gar": ("Giant fish", "gar"), "honeycomb_moray": ("Giant fish", "moray"),
    "crownfin_lionfish": ("Giant fish", "lionfish"), "midnight_coelacanth": ("Giant fish", "coel"), "siltking_catfish": ("Giant fish", "cat"),
    "honeypeak_grizzly": ("Giant bears", "grizzly"), "floe_walker_polar_bear": ("Giant bears", "polar"),
    "bamboo_valley_panda": ("Giant bears", "panda"), "crescent_chest_moon_bear": ("Giant bears", "moon"),
    "emberback_cave_bear": ("Giant bears", "ember"),
    "basalt_horn_rhino": ("Island animals", "rhino"), "lotus_river_hippo": ("Island animals", "hippo"),
    "amber_tusk_mammoth": ("Island animals", "mammoth"), "cinder_plains_bison": ("Island animals", "bison"),
    "duskcap_tapir": ("Island animals", "tapir"), "longbrush_anteater": ("Island animals", "anteater"),
    "copperplate_pangolin": ("Island animals", "pangolin"), "canopy_island_tortoise": ("Island animals", "tortoise"),
    "mangrove_crown_crocodile": ("Island animals", "croc"), "reedcrown_moose": ("Island animals", "moose"),
    "laughing_dune_hyena": ("Island animals", "hyena"), "redleaf_giant_red_panda": ("Island animals", "redpanda"),
}
SPECIES = {species: (CROWN, f"{folder}/{pack_id}.bbmodel") for species, (folder, pack_id) in _CROWN_FILES.items()}


def project(species):
    """The Blockbench project of {species}, read from its pack (each pack keeps its files under one folder)."""
    pack, name = SPECIES[species]
    with zipfile.ZipFile(pack) as z:
        entry = next(n for n in z.namelist() if n.endswith("/" + name) or n == name)
        text = z.read(entry).decode("utf-8")
    if text.startswith("<lz>"):
        text = bbmodel_unpack.lzutf8_decompress(bbmodel_unpack.binary_string_decode(text[4:])).decode("utf-8")
    return json.loads(text)


def _num(v):
    return float(v) if not isinstance(v, (int, float)) else float(v)


def _round(v):
    r = round(float(v), 4)
    return 0.0 if r == 0 else r


def geo(data, species, leave_out=()):
    """Its geometry as Blockbench's Bedrock export writes it; cubes named in {leave_out} are not written."""
    cubes = {e["uuid"]: e for e in data["elements"] if e.get("type", "cube") == "cube" and e.get("name") not in leave_out}
    bones = []

    def group(node, parent):
        bone = {"name": node["name"]}
        if parent is not None:
            bone["parent"] = parent
        pivot = [_round(v) for v in node.get("origin", [0, 0, 0])]
        pivot[0] = _round(-pivot[0])
        bone["pivot"] = pivot
        rot = node.get("rotation", [0, 0, 0])
        if any(abs(r) > 1e-9 for r in rot):
            bone["rotation"] = [_round(-rot[0]), _round(-rot[1]), _round(rot[2])]
        out = []
        for child in node.get("children", []):
            if isinstance(child, str):
                c = cubes.get(child)
                if c is not None and c.get("export", True) is not False:
                    out.append(cube(c))
        if out:
            bone["cubes"] = out
        bones.append(bone)
        for child in node.get("children", []):
            if isinstance(child, dict):
                group(child, node["name"])

    def cube(c):
        f, t = c["from"], c["to"]
        size = [_round(t[i] - f[i]) for i in range(3)]
        tpl = {"origin": [_round(-(f[0] + size[0])), _round(f[1]), _round(f[2])], "size": size}
        if c.get("inflate"):
            tpl["inflate"] = _round(c["inflate"])
        rot = c.get("rotation", [0, 0, 0])
        if any(abs(r) > 1e-9 for r in rot):
            o = c.get("origin", [0, 0, 0])
            tpl["pivot"] = [_round(-o[0]), _round(o[1]), _round(o[2])]
            tpl["rotation"] = [_round(-rot[0]), _round(-rot[1]), _round(rot[2])]
        uv = {}
        for key, face in c.get("faces", {}).items():
            if face.get("texture") is None:
                continue
            u = face["uv"]
            entry = {"uv": [_round(u[0]), _round(u[1])], "uv_size": [_round(u[2] - u[0]), _round(u[3] - u[1])]}
            if face.get("rotation"):
                entry["uv_rotation"] = face["rotation"]
            if key in ("up", "down"):
                entry["uv"] = [_round(entry["uv"][0] + entry["uv_size"][0]), _round(entry["uv"][1] + entry["uv_size"][1])]
                entry["uv_size"] = [_round(-entry["uv_size"][0]), _round(-entry["uv_size"][1])]
            uv[key] = entry
        tpl["uv"] = uv
        return tpl

    for node in data["outliner"]:
        if isinstance(node, dict):
            group(node, None)
    lo, hi = bounds(data)
    width = max(hi[0] - lo[0], hi[2] - lo[2]) + 1
    tex = data["textures"][0] if data.get("textures") else {}
    return {"format_version": "1.12.0", "minecraft:geometry": [{
        "description": {"identifier": f"geometry.{species}", "texture_width": tex.get("uv_width", data["resolution"]["width"]),
                        "texture_height": tex.get("uv_height", data["resolution"]["height"]),
                        "visible_bounds_width": _round(width * 1.2), "visible_bounds_height": _round((hi[1] - lo[1]) * 1.2 + 1),
                        "visible_bounds_offset": [0, _round((hi[1] + lo[1]) / 2), 0]},
        "bones": bones}]}


def bounds(data):
    """Its cubes' extent in blocks, as drawn ({lo}, {hi}: x, y, z; x as Blockbench shows it)."""
    lo = [1e9] * 3
    hi = [-1e9] * 3
    for e in data["elements"]:
        if e.get("type", "cube") != "cube":
            continue
        for i in range(3):
            lo[i] = min(lo[i], e["from"][i] / 16.0, e["to"][i] / 16.0)
            hi[i] = max(hi[i], e["from"][i] / 16.0, e["to"][i] / 16.0)
    return lo, hi


def clip_name(name):
    """A clip's own name (its project's "animation.<model>.<clip>": the last part)."""
    return name.split(".")[-1] if name.startswith("animation.") else name


def animations(data, species):
    """Its clips as Blockbench's Bedrock animation export writes them, each named animation.<species>.<clip>."""
    groups = {}

    def walk(node):
        if isinstance(node, dict):
            groups[node["uuid"]] = node["name"]
            for c in node.get("children", []):
                walk(c)

    for n in data["outliner"]:
        walk(n)
    out = {}
    for anim in data.get("animations", []):
        clip = {}
        loop = anim.get("loop", "once")
        if loop == "loop":
            clip["loop"] = True
        elif loop == "hold":
            clip["loop"] = "hold_on_last_frame"
        clip["animation_length"] = _round(anim.get("length", 0))
        bones = {}
        for uuid, animator in (anim.get("animators") or {}).items():
            name = groups.get(uuid, animator.get("name"))
            if animator.get("type", "bone") != "bone" or name is None:
                continue
            channels = {}
            for kf in animator.get("keyframes", []):
                ch = kf["channel"]
                if ch not in ("rotation", "position", "scale"):
                    continue
                if kf.get("interpolation", "linear") not in ("linear", "step", "catmullrom"):
                    raise RuntimeError(f"{species}: a {kf.get('interpolation')} keyframe in {anim['name']}")
                p = kf["data_points"][0]
                # (as stored: these projects keep their keyframes in the Bedrock file's own sense already, see the module's note)
                v = [_round(_num(p["x"])), _round(_num(p["y"])), _round(_num(p["z"]))]
                key = f"{_round(kf['time']):g}"
                if "." not in key:
                    key += ".0"
                if kf.get("interpolation") == "catmullrom":
                    channels.setdefault(ch, {})[key] = {"post": v, "lerp_mode": "catmullrom"}
                else:
                    channels.setdefault(ch, {})[key] = v
            for ch in channels:
                channels[ch] = dict(sorted(channels[ch].items(), key=lambda kv: float(kv[0])))
            if channels:
                bones[name] = channels
        clip["bones"] = bones
        out[f"animation.{species}.{clip_name(anim['name'])}"] = clip
    return {"format_version": "1.8.0", "animations": out}


def texture(data):
    """Its embedded texture (a PNG)."""
    src = data["textures"][0]["source"]
    if not src.startswith("data:image/png;base64,"):
        raise RuntimeError("a texture that is not an embedded PNG")
    return base64.b64decode(src.split(",", 1)[1])


def clips(species):
    """The names of {species}' clips."""
    return [clip_name(a["name"]) for a in project(species).get("animations", [])]


def assets():
    """{jar entry: bytes} for every species."""
    out = {}
    for species in SPECIES:
        data = project(species)
        out[f"assets/hexhaki/geo/wild/{species}.geo.json"] = json.dumps(geo(data, species), separators=(",", ":")).encode("utf-8")
        out[f"assets/hexhaki/animations/wild/{species}.animation.json"] = json.dumps(animations(data, species),
                                                                                     separators=(",", ":")).encode("utf-8")
        out[f"assets/hexhaki/textures/entity/wild/{species}.png"] = texture(data)
    return out


# 6.2.7: HexB1tDev's Kaku hybrid for the Ushi Ushi no Mi, Model: Giraffe (input/kaku, kept unaltered), baked as the wildlife are. The
# two "Side eye corner" cubes are left out: their dark outer faces read as a third and fourth eye from the side.
KAKU = os.path.join(ROOT, "input", "kaku", "HexPiece_Kaku_Unarmed_Heavy_Combat.bbmodel")
KAKU_LEAVE_OUT = ("Side eye corner",)


def kaku_project():
    with open(KAKU, encoding="utf-8") as h:
        text = h.read()
    if text.startswith("<lz>"):
        text = bbmodel_unpack.lzutf8_decompress(bbmodel_unpack.binary_string_decode(text[4:])).decode("utf-8")
    return json.loads(text)


def kaku_assets():
    """{jar entry: bytes} for the Kaku hybrid: assets/hexhaki/{geo,animations,textures/entity}/ushi/kaku.*"""
    data = kaku_project()
    return {
        "assets/hexhaki/geo/ushi/kaku.geo.json": json.dumps(geo(data, "kaku", KAKU_LEAVE_OUT), separators=(",", ":")).encode("utf-8"),
        "assets/hexhaki/animations/ushi/kaku.animation.json": json.dumps(animations(data, "kaku"), separators=(",", ":")).encode("utf-8"),
        "assets/hexhaki/textures/entity/ushi/kaku.png": texture(data),
    }


def main():
    target = sys.argv[1] if len(sys.argv) > 1 else os.path.join(ROOT, "build", "animals")
    for name, data in list(assets().items()) + list(kaku_assets().items()):
        path = os.path.join(target, name)
        os.makedirs(os.path.dirname(path), exist_ok=True)
        with open(path, "wb") as h:
            h.write(data)
    for species in SPECIES:
        lo, hi = bounds(project(species))
        print(f"{species:26} {hi[0] - lo[0]:6.1f} x {hi[1] - lo[1]:5.1f} x {hi[2] - lo[2]:6.1f} blocks  clips: {', '.join(clips(species))}")


if __name__ == "__main__":
    main()

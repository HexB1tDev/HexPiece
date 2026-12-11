#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""5.0.4: a fleet ship's model with every piece she can be fitted with merged in, each piece a bone of its own the game shows or hides
(the owner's pack: "assets/hexpiece/geo/outfits/<hull>/ contains socket-specific gun, bed and chest geometry patches. Add each patch's
cubes to the named bones of the ship"; customization/<hull>_options.json: "match its one bone by name against the base ship and replace
or append its cubes. Keep the existing bone's parent, pivot, animation identity and children").

Every patch bone's cubes go into a new child bone of the base bone it names, with that bone's pivot and no rotation of its own: it moves
with its parent (a gun's slide, a lantern) and draws exactly where the patch put its cubes (a geo cube's origin is in the model's frame,
whatever bone holds it). Names:
  outfit__<socket>__<bone>             a fitted module (a gun, a berth, a chest): shown only when installed
  option__<slot>__<choice>__<bone>     a fitting choice: shown only when chosen
  option__<slot>__default__<bone>      a replaced bone's own cubes (the default figurehead): shown unless another choice is
The base bone keeps its children, pivot and clips. Pure: bytes in, bytes and the bone lists out (build.py, tools/fleet_view.py).
"""
import json


def _geometry(data):
    root = json.loads(data)
    return root, root["minecraft:geometry"][0]


def merged(base, outfits, options):
    """{@code base}: her geo's bytes. {@code outfits}: [(socket, patch bytes)]. {@code options}: [(slot, choice, operation, patch bytes)]
    (operation "replace_cubes" or "append_cubes"). Returns (merged geo bytes, {socket: [bones]}, {slot: {choice: [bones]}})."""
    root, geo = _geometry(base)
    bones = geo["bones"]
    by_name = {b["name"]: b for b in bones}
    size = (geo["description"].get("texture_width"), geo["description"].get("texture_height"))
    outfit_bones = {}
    option_bones = {}

    def child(name, parent, cubes):
        if name in by_name:
            raise ValueError(f"bone {name} twice")
        bone = {"name": name, "parent": parent["name"], "pivot": list(parent.get("pivot", [0.0, 0.0, 0.0])), "cubes": cubes}
        bones.append(bone)
        by_name[name] = bone
        return name

    def patch_bones(what, data):
        _, patch = _geometry(data)
        psize = (patch["description"].get("texture_width"), patch["description"].get("texture_height"))
        if psize != size:
            raise ValueError(f"{what}: its texture is {psize}, the ship's {size}")
        out = []
        for b in patch["bones"]:
            if b["name"] not in by_name:
                raise ValueError(f"{what}: bone {b['name']} is not the ship's")
            if b.get("cubes"):
                out.append(b)
        if not out:
            raise ValueError(f"{what}: no cubes")
        return out

    for socket, data in outfits:
        names = []
        for b in patch_bones(f"outfit {socket}", data):
            names.append(child(f"outfit__{socket}__{b['name']}", by_name[b["name"]], b["cubes"]))
        outfit_bones[socket] = names
    for slot, choice, operation, data in options:
        if operation not in ("replace_cubes", "append_cubes"):
            raise ValueError(f"option {slot}/{choice}: operation {operation}")
        choices = option_bones.setdefault(slot, {})
        names = []
        for b in patch_bones(f"option {slot}/{choice}", data):
            target = by_name[b["name"]]
            if operation == "replace_cubes":
                default = f"option__{slot}__default__{b['name']}"
                if default not in by_name:
                    cubes = target.get("cubes", [])
                    target["cubes"] = []
                    choices.setdefault("default", []).append(child(default, target, cubes))
            names.append(child(f"option__{slot}__{choice}__{b['name']}", target, b["cubes"]))
        choices[choice] = names
    return json.dumps(root, separators=(",", ":")).encode("utf-8"), outfit_bones, option_bones

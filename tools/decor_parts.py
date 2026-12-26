#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The moving parts of the cabin collection's decorations.

The collection's models are one bone each. A decoration that is used moves (fleet/Decor: a teapot tips over its cup, a clock's hands go
round), so the cubes that move together are given a bone of their own, hung from the model's root with no turn of its own: at rest the
model is drawn exactly as the collection has it. tools/dockyard_assets.py splits every model of PARTS as the jar is made.

Usage: python3 tools/decor_parts.py   (checks the table against itself)
"""
import copy

# piece: {bone: (pivot in the model's pixels, the cubes it takes)}; a cube of no bone stays with the root
_STEMS = {"stem_1": (2, 3), "stem_2": (4, 5), "stem_3": (6, 7), "stem_4": (8, 9), "stem_5": (10, 11), "stem_6": (12, 13), "stem_7": (14, 15)}
_POT = (0.0, 4.6, 0.0)
_LEAVES = {bone: (_POT, cubes) for bone, cubes in _STEMS.items()}
PARTS = {
    "tea_service": {"pot": ((2.24, 1.04, 0.0), (1, 2, 3)), "tea": ((-3.68, 1.2, 0.0), (5,))},
    "sandglass": {"glass": ((0.0, 4.8, 0.0), (0, 1, 3, 4, 5, 6, 7, 8)), "sand": ((0.0, 4.8, 0.0), (2,))},
    "spyglass_cradle": {"glass": ((-0.09, 5.2, 0.0), (2, 3, 4))},
    "hanging_pan_rack": {"pan_1": ((3.84, 7.1, -0.25), (1, 4)), "pan_2": ((0.0, 7.1, -0.25), (2, 5)), "pan_3": ((-3.84, 7.1, -0.25), (3, 6))},
    "music_box": {"lid": ((0.92, 4.92, 3.36), (1,)), "crank": ((-3.88, 2.64, 0.0), (2, 3))},
    "life_ring": {"ring": ((0.0, 6.0, 0.0), tuple(range(12)))},
    "log_sawhorse": {"log": ((0.0, 8.93, 0.0), (0,))},
    "bread_and_board": {"loaf": ((4.32, 1.12, 0.0), (1, 2)), "slice": ((-3.68, 1.17, 0.0), (3,))},
    "ships_clock": {"hour": ((0.0, 5.76, -1.2), (2,)), "minute": ((0.0, 5.76, -1.4), (3,)), "pendulum": ((0.0, 5.76, -0.7), (4,))},
    "compass_rose": {"needle": ((0.0, 2.93, 0.0), (2,))},
    "sextant": {"arm": ((0.0, 2.6, 0.0), (1,))},
    "ink_and_quill": {"quill": ((2.2, 2.9, 0.0), (2,))},
    "writing_desk": {"quill": ((-5.9, 17.4, 2.0), (7,))},
    "bound_journals": {"book": ((-0.5, 4.56, 3.0), (3,))},
    "spice_drawers": {"drawer_1": ((2.88, 2.5, -2.4), (1, 5)), "drawer_2": ((2.88, 6.4, -2.4), (2, 6)), "drawer_3": ((-2.88, 2.5, -2.4), (3, 7)),
                      "drawer_4": ((-2.88, 6.4, -2.4), (4, 8))},
    "coat_stand": {"coat": ((2.5, 24.0, 0.0), (3,))},
    "folded_linen": {"towel": ((0.0, 3.2, 0.0), (2,))},
    "sewing_basket": {"needle": ((-1.4, 5.0, 0.0), (3,))},
    "flower_vase": {f"stem_{i + 1}": (_POT, (2 + 3 * i, 3 + 3 * i, 4 + 3 * i)) for i in range(7)},
    "potted_fern": _LEAVES, "galley_herbs": _LEAVES, "bonsai_pine": _LEAVES,
    "flemished_rope": {"coil": ((0.0, 0.0, 0.0), tuple(range(36)))},
    "tackle_block": {"block": ((0.0, 10.4, 0.0), (0, 1, 2, 3))},
    "embroidered_crest": {"cloth": ((0.0, 12.6, 0.0), (1, 2))},
}


def split(pid, geo, parts=None):
    """{geo} (a model read from the collection) with {pid}'s parts in bones of their own; itself if it has none."""
    parts = parts or PARTS.get(pid)
    if not parts:
        return geo
    out = copy.deepcopy(geo)
    bones = out["minecraft:geometry"][0]["bones"]
    if len(bones) != 1 or bones[0].get("rotation"):
        raise RuntimeError(f"Decoration {pid}: its model is no longer one bone")
    root = bones[0]
    cubes = root["cubes"]
    taken = [i for _, own in parts.values() for i in own]
    if len(set(taken)) != len(taken) or max(taken) >= len(cubes):
        raise RuntimeError(f"Decoration {pid}: its parts do not fit its {len(cubes)} cubes")
    for name, (pivot, own) in parts.items():
        bones.append({"name": name, "parent": root["name"], "pivot": list(pivot), "cubes": [cubes[i] for i in own]})
    root["cubes"] = [c for i, c in enumerate(cubes) if i not in taken]
    return out


if __name__ == "__main__":
    for pid, parts in PARTS.items():
        seen = [i for _, own in parts.values() for i in own]
        print(pid, len(parts), "parts,", len(seen), "cubes", "TWICE" if len(set(seen)) != len(seen) else "")

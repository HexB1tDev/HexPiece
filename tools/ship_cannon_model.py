#!/usr/bin/env python3
"""4.4.3: the Ship's Cannon's block model (assets/hexhaki/models/block/ship_cannon.json): a black iron barrel (round: a plus of two boxes along
its length), a muzzle ring, a dark bore and a cascabel knob at the breech, on a wooden carriage
with four wheels and its trunnions. Facing north: the barrel points north (-Z); blockstates/ship_cannon.json turns it.
Judge it with tools/block_model_view.py.

Usage: python3 tools/ship_cannon_model.py [OUT.json]   (default: the game's model file)
"""
import json
import os
import sys

CX, CY = 8.0, 7.6


def el(name, f, t, tex, rot=None, axis="z", origin=None, faces=None):
    faces = faces or {d: {"texture": "#" + tex} for d in ("north", "south", "east", "west", "up", "down")}
    e = {"name": name, "from": [round(v, 3) for v in f], "to": [round(v, 3) for v in t], "faces": faces}
    if rot is not None:
        e["rotation"] = {"origin": origin or [CX, CY, 8], "axis": axis, "angle": rot}
    return e


def main():
    els = []
    # the carriage: two cheeks (sides) on a bed, the axles, four wheels (each a plus of two boxes: round without spikes)
    els.append(el("bed", (4.0, 1.5, 3.0), (12.0, 3.0, 14.5), "wood"))
    els.append(el("cheek", (3.6, 3.0, 4.0), (5.0, 6.6, 14.0), "wood"))
    els.append(el("cheek", (11.0, 3.0, 4.0), (12.4, 6.6, 14.0), "wood"))
    els.append(el("axle", (2.8, 1.3, 4.7), (13.2, 2.3, 5.7), "log"))
    els.append(el("axle", (2.8, 1.3, 11.7), (13.2, 2.3, 12.7), "log"))
    for x0, x1 in ((1.8, 3.4), (12.6, 14.2)):
        for zc in (5.2, 12.2):
            els.append(el("wheel", (x0, 0.6, zc - 1.8), (x1, 3.0, zc + 1.8), "log"))
            els.append(el("wheel", (x0, 0.0, zc - 1.2), (x1, 3.6, zc + 1.2), "log"))
    # the trunnions: short iron pins from the barrel into the cheeks
    els.append(el("trunnion", (4.4, CY - 0.7, 8.8), (11.6, CY + 0.7, 10.2), "barrel"))
    # the barrel along z: a plus of two boxes (round enough at this size, no spikes), a ring at the muzzle, a band at the breech,
    # the cascabel knob
    def round_bar(name, r, z0, z1):
        n = r * 0.62
        els.append(el(name, (CX - r, CY - n, z0), (CX + r, CY + n, z1), "barrel"))
        els.append(el(name, (CX - n, CY - r, z0), (CX + n, CY + r, z1), "barrel"))
    round_bar("barrel", 2.2, 0.8, 14.6)
    round_bar("muzzle ring", 2.8, 0.0, 1.6)
    round_bar("breech band", 2.6, 11.4, 13.2)
    els.append(el("cascabel", (CX - 0.9, CY - 0.9, 14.6), (CX + 0.9, CY + 0.9, 16.0), "barrel"))
    # the bore: dark, a hair in front of the muzzle's face
    els.append(el("bore", (CX - 1.2, CY - 1.2, -0.05), (CX + 1.2, CY + 1.2, 0.2), "bore", faces={"north": {"texture": "#bore"}}))
    model = {"parent": "block/block", "ambientocclusion": False,
             "textures": {"particle": "minecraft:block/polished_blackstone", "barrel": "minecraft:block/polished_blackstone",
                          "bore": "minecraft:block/black_concrete", "wood": "minecraft:block/dark_oak_planks",
                          "log": "minecraft:block/stripped_dark_oak_log", "iron": "minecraft:block/polished_blackstone"},
             "elements": els}
    out = sys.argv[1] if len(sys.argv) > 1 else os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "src", "main",
                                                             "resources", "assets", "hexhaki", "models", "block", "ship_cannon.json")
    json.dump(model, open(out, "w"), indent=1)
    print(out, len(els), "elements")


if __name__ == "__main__":
    main()

#!/usr/bin/env python3
"""4.4.0: the Ship's Helm's block model (assets/hexhaki/models/block/ship_helm.json): a ship's wheel (an octagonal rim, eight spokes
through a hub, each out past the rim as a handle) on an axle into a pedestal behind it, in vanilla wood textures. Facing north: the wheel
on the north side (where the helmsman stands), the pedestal south of it (toward the bow); blockstates/ship_helm.json turns it.
Judge it with tools/block_model_view.py.

Usage: python3 tools/ship_helm_model.py [OUT.json]   (default: the game's model file)
"""
import os
import json, math, sys
CX, CY = 8.0, 9.8
ZF, ZB = 2.9, 4.1   # the wheel's front and back (it stands on the north side; the pedestal behind it, south)
def el(name, f, t, tex, rot=None):
    faces = {d: {"texture": "#" + tex} for d in ("north", "south", "east", "west", "up", "down")}
    e = {"name": name, "from": [round(v, 3) for v in f], "to": [round(v, 3) for v in t], "faces": faces}
    if rot is not None:
        e["rotation"] = {"origin": [CX, CY, 8], "axis": "z", "angle": rot}
    return e
els = []
els.append(el("pedestal foot", (4.5, 0, 5.0), (11.5, 1.5, 12.0), "post"))
els.append(el("pedestal", (6.0, 1.5, 6.5), (10.0, CY - 1.0, 10.5), "post"))
els.append(el("pedestal cap", (5.5, CY - 1.0, 6.0), (10.5, CY + 1.0, 11.0), "hub"))
els.append(el("axle", (7.3, CY - 0.7, ZB), (8.7, CY + 0.7, 6.0), "hub"))
els.append(el("hub", (6.6, CY - 1.4, ZF - 0.5), (9.4, CY + 1.4, ZB + 0.4), "hub"))
d_out, d_in = 5.9, 4.7
half = d_out * math.tan(math.radians(22.5))
for rot, top in [(0, True), (45, True), (-45, True), (0, False), (45, False), (-45, False)]:
    y0, y1 = (CY + d_in, CY + d_out) if top else (CY - d_out, CY - d_in)
    els.append(el("rim", (CX - half, y0, ZF), (CX + half, y1, ZB), "rim", rot if rot else None))
for left in (True, False):
    x0, x1 = (CX - d_out, CX - d_in) if left else (CX + d_in, CX + d_out)
    els.append(el("rim", (x0, CY - half, ZF), (x1, CY + half, ZB), "rim"))
reach = 7.0
w = 0.5
for rot in (0, 45, -45):
    els.append(el("spoke", (CX - w, CY - reach, ZF + 0.25), (CX + w, CY + reach, ZB - 0.25), "spoke", rot if rot else None))
els.append(el("spoke", (CX - reach, CY - w, ZF + 0.25), (CX + reach, CY + w, ZB - 0.25), "spoke"))
g = 0.75
for rot in (0, 45, -45):
    for up in (True, False):
        y0, y1 = (CY + d_out + 0.2, CY + reach + 0.6) if up else (CY - reach - 0.6, CY - d_out - 0.2)
        els.append(el("handle", (CX - g, y0, ZF + 0.1), (CX + g, y1, ZB - 0.1), "handle", rot if rot else None))
for left in (True, False):
    x0, x1 = (CX - reach - 0.6, CX - d_out - 0.2) if left else (CX + d_out + 0.2, CX + reach + 0.6)
    els.append(el("handle", (x0, CY - g, ZF + 0.1), (x1, CY + g, ZB - 0.1), "handle"))
model = {"parent": "block/block", "ambientocclusion": False,
         "textures": {"particle": "minecraft:block/spruce_planks", "post": "minecraft:block/stripped_dark_oak_log",
                      "hub": "minecraft:block/dark_oak_planks", "rim": "minecraft:block/stripped_spruce_log",
                      "spoke": "minecraft:block/spruce_planks", "handle": "minecraft:block/dark_oak_log"},
         "elements": els}
out = sys.argv[1] if len(sys.argv) > 1 else os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))),
                                                         "src", "main", "resources", "assets", "hexhaki", "models", "block", "ship_helm.json")
json.dump(model, open(out, "w"), indent=1)

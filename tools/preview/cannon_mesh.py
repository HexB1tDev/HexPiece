# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The ancient cannons' models as plain faces for the previews: `python3 tools/preview/cannon_mesh.py GEO_FOLDER TEXTURE_FOLDER OUT/ NAME...`.

Writes OUT/NAME.cannon, a line a face: 1 for the barrel (all that is laid up and down), 0 for its carriage, then four corners (x y z in
blocks, the deck at 0, the muzzle toward -z) each with its place on the texture (0 to 1), and OUT/NAME.png.
"""
import json
import os
import shutil
import sys

import numpy as np

sys.path.insert(0, os.path.join(os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__)))), "tools"))
import fleet_view as fv


def main():
    geos, textures, out = sys.argv[1:4]
    for name in sys.argv[4:]:
        geo = json.load(open(os.path.join(geos, name + ".geo.json")))["minecraft:geometry"][0]
        wide, high = geo["description"]["texture_width"], geo["description"]["texture_height"]
        rows = []
        part = {}
        for bone in geo["bones"]:
            up = bone.get("parent")
            part[bone["name"]] = 1 if "barrel" in bone["name"] or part.get(up) == 1 else 0

        def face(pts, idx, uv, tex, step, normal, into):
            u, v = uv["uv"]
            us, vs = uv["uv_size"]
            v0, v1, v2, v3 = (pts[i] for i in idx)
            corners = ((v1, u, v), (v0, u + us, v), (v3, u + us, v + vs), (v2, u, v + vs))
            rows.append(f"{now[0]} " + " ".join(f"{p[0]:.4f} {p[1]:.4f} {p[2]:.4f} {a / wide:.5f} {b / high:.5f}" for p, a, b in corners))

        fv.textured = face
        fv.mean_colour = lambda *_: None
        now = [0]
        for now[0] in (0, 1):
            bones = []
            for bone in geo["bones"]:
                bone = dict(bone, name="sail~" + bone["name"])
                if bone.get("parent"):
                    bone["parent"] = "sail~" + bone["parent"]
                if part[bone["name"][5:]] != now[0]:
                    bone["cubes"] = []
                bones.append(bone)
            fv.triangles({"bones": bones}, np.zeros((high, wide, 4), np.float32), {}, set(), 4)
        with open(os.path.join(out, name + ".cannon"), "w") as h:
            h.write("\n".join(rows) + "\n")
        shutil.copy(os.path.join(textures, name + ".png"), os.path.join(out, name + ".png"))
        print(name, len(rows), "faces")


if __name__ == "__main__":
    main()

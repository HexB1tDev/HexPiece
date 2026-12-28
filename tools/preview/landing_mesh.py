#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""landing_mesh.py CLASSES JAR WORK HULL SEED: a warship of the sea's own, fully fitted, at anchor with her sails in, as a mesh for
tools/preview/LandingShots: WORK/HULL.mesh (a face a line: four corners x y z u v in her frame) and WORK/HULL.png (her atlas, painted by
tools/preview/SeaShipDump)."""
import os
import subprocess
import sys

import numpy as np
from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
sys.path.insert(0, os.path.join(ROOT, "tools"))


def main():
    classes, jar, work, hull, seed = sys.argv[1:6]
    side = sys.argv[6] if len(sys.argv) > 6 else "marine"  # (whose flag she flies)
    laid = sys.argv[7:10] if len(sys.argv) > 9 else ["0", "0", "99"]  # (her guns: trained, laid, seconds since they fired)
    os.environ["HEXPIECE_JAR"] = jar
    import fleet_view as fv
    here = os.path.join(ROOT, "tools", "preview")
    cp = classes + os.pathsep + jar
    subprocess.run(["javac", "-nowarn", "-proc:none", "-cp", cp, "-d", work, os.path.join(here, "FleetDump.java"),
                    os.path.join(here, "SeaShipDump.java")], check=True, capture_output=True)
    run = ["java", "-Dfit=all", "-cp", work + os.pathsep + cp]
    if subprocess.run(run + ["SeaShipDump", work, f"{hull}:{side}:{seed}"], capture_output=True).returncode == 0:
        os.replace(os.path.join(work, f"{hull}-{seed}.png"), os.path.join(work, f"{hull}.png"))
    else:  # (a hull that shares another's atlas: as she is built)
        Image.fromarray((fv.pack(hull)[1] * 255).astype(np.uint8)).save(os.path.join(work, f"{hull}.png"))
    said = subprocess.run(run + ["FleetDump", hull, "0", "0", "0", "1", "0", *laid], check=True, capture_output=True, text=True).stdout
    pose = {p[1]: [float(x) for x in p[2:]] for p in (line.split() for line in said.splitlines()) if p[0] == "B"}
    hidden = {p[1] for p in (line.split() for line in said.splitlines()) if p[0] == "H"}
    if len(sys.argv) > 10:  # (a gun's kit taken off: an ancient cannon stands there)
        hidden |= {b["name"] for b in fv.pack(hull)[0]["bones"] if b["name"].startswith(f"outfit__{sys.argv[10]}__")}
    geo, _ = fv.pack(hull)
    geo, hidden = fv.carved(geo, hidden, hull, "")
    hidden = fv.shell_hidden(hull, hidden, "standard")
    wide, high = Image.open(os.path.join(work, f"{hull}.png")).size
    out = []

    def face(pts, idx, uv, normal):
        v0, v1, v2, v3 = (pts[i] for i in idx)
        u, v = uv["uv"]
        us, vs = uv["uv_size"]
        corners = ((v1, u, v), (v0, u + us, v), (v3, u + us, v + vs), (v2, u, v + vs))
        out.append(" ".join(f"{p[0]:.4f} {p[1]:.4f} {p[2]:.4f} {a / wide:.5f} {b / high:.5f}" for p, a, b in corners))

    # the faces as fleet_view.triangles goes through them, with their places on the atlas kept
    fv.textured = lambda pts, idx, uv, tex, step, normal, into: face(pts, idx, uv, normal)
    fv.mean_colour = lambda *_: None
    tex = np.zeros((high, wide, 4), np.float32)
    for bone in geo["bones"]:
        bone["name"] = "sail~" + bone["name"]  # (every bone's faces the textured way)
        if bone.get("parent"):
            bone["parent"] = "sail~" + bone["parent"]
    fv.triangles(geo, tex, {"sail~" + k: v for k, v in pose.items()}, {"sail~" + k for k in hidden}, 4)
    with open(os.path.join(work, f"{hull}.mesh"), "w") as h:
        h.write("\n".join(out))
    print(hull, len(out), "faces")


if __name__ == "__main__":
    main()

#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The Tori Tori no Mi, Model: Phoenix: HexB1tDev's Marco pack (input/marco_v3/Marco-HexPiece.zip, kept unaltered) packed as it came.

The GeckoLib model, its texture and its clips keep the pack's own resource ids under assets/hexpiece/ (the game reads them there:
phoenix/PhoenixRig, client/phoenix/PhoenixRenderer); the optional full-bright mask (Optional/marco_phoenix_glowmask.png) goes beside the
texture as GeckoLib names a glow mask, marco_phoenix_glowmask.png. The pack is checked against the hash of the one inspected, and every
clip the game plays (phoenix/PhoenixRig.CLIPS) must be in it.

Usage: python3 tools/phoenix_pack.py OUT_DIR   (writes the files under OUT_DIR, for the tests and the previews)
"""
import hashlib
import json
import os
import sys
import zipfile

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
PACK = os.path.join(ROOT, "input", "marco_v3", "Marco-HexPiece.zip")
EXPECTED_SHA256 = "2c56c31329f1845996831a18a7889a7c15dd81b657788b988e9c88fc6cd70d5c"
GEO = "assets/hexpiece/geo/marco_phoenix.geo.json"
ANIMATIONS = "assets/hexpiece/animations/marco_phoenix.animation.json"
TEXTURE = "assets/hexpiece/textures/entity/marco_phoenix.png"
GLOW = "assets/hexpiece/textures/entity/marco_phoenix_glowmask.png"
# {jar entry: the pack's own name for it}
FILES = {GEO: GEO, ANIMATIONS: ANIMATIONS, TEXTURE: TEXTURE, GLOW: "Optional/marco_phoenix_glowmask.png"}
# the clips the game plays (phoenix/PhoenixRig)
CLIPS = ("hover", "slow_flight", "fast_flight", "glide", "ground_idle", "walk", "takeoff", "landing", "beak_open", "charge",
         "talon_kick", "talon_grab", "wingbeat", "air_bite")


def assets():
    """{jar entry: bytes}: the pack's model, clips, texture and glow mask, the pack checked first."""
    with open(PACK, "rb") as handle:
        actual = hashlib.sha256(handle.read()).hexdigest()
    if actual != EXPECTED_SHA256:
        raise RuntimeError(f"{os.path.basename(PACK)} differs from the one inspected: {actual}")
    out = {}
    with zipfile.ZipFile(PACK) as pack:
        names = set(pack.namelist())
        for entry, name in FILES.items():
            if name not in names:
                raise RuntimeError(f"The Marco pack lacks {name}")
            out[entry] = pack.read(name)
    clips = json.loads(out[ANIMATIONS])["animations"]
    missing = [c for c in CLIPS if f"animation.marco_phoenix.{c}" not in clips]
    if missing:
        raise RuntimeError(f"The Marco pack lacks the clips {missing}")
    return out


def write(out_dir):
    """The pack's files under {out_dir} (rewritten only where they differ); returns out_dir."""
    for name, data in assets().items():
        path = os.path.join(out_dir, name)
        if not os.path.exists(path) or open(path, "rb").read() != data:
            os.makedirs(os.path.dirname(path), exist_ok=True)
            with open(path, "wb") as handle:
                handle.write(data)
    return out_dir


if __name__ == "__main__":
    print(write(sys.argv[1] if len(sys.argv) > 1 else os.path.join(ROOT, "build", "preview", "phoenix-res")))

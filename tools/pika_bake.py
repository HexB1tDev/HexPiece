# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The Pika Pika no Mi's visual rework: HexB1tDev's Light pack packed for the game.

The pack (input/pika_v2/HexPiece-Pika-Light-Rework.zip, kept unaltered) holds the rework's runtime resources under
overlay/src/main/resources/ beside the editor's Photon projects, the integration notes and the pack's offline tests. Only the runtime
resources go into the jar:

    assets/hexpiece/fx/pika_gold/*.fx                    the twelve Photon effects (client/pika/SolarPhoton plays them when Photon
                                                         is installed; the light meshes draw without it)
    assets/hexpiece/textures/particle/pika_gold/*.png    the effects' nine particle textures

The glow atlas the pack also carries (assets/hexpiece/textures/particle/radiance/aurora.png) is the same file the Jiki pack carries;
the jar holds the one copy tools/jiki_bake.py packs, and build.py checks that the two are identical. The Photon projects (.fxproj),
the notes and the pack's offline tests never reach the jar.

Usage: python3 tools/pika_bake.py OUT_DIR   (writes the files there and prints each)
"""
import os
import sys
import zipfile

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
PACK = os.path.join(ROOT, "input", "pika_v2", "HexPiece-Pika-Light-Rework.zip")
OVERLAY = "HexPiece-Pika-Light-Rework/overlay/src/main/resources/"
RUNTIME = (("assets/hexpiece/fx/pika_gold/", ".fx"), ("assets/hexpiece/textures/particle/pika_gold/", ".png"))
SHARED = "assets/hexpiece/textures/particle/radiance/aurora.png"


def shared():
    """The glow atlas as this pack carries it (build.py compares it with the Jiki pack's)."""
    with zipfile.ZipFile(PACK) as z:
        return z.read(OVERLAY + SHARED)


def assets():
    """{jar entry: bytes}."""
    out = {}
    with zipfile.ZipFile(PACK) as z:
        for info in z.infolist():
            if info.is_dir() or not info.filename.startswith(OVERLAY):
                continue
            name = info.filename[len(OVERLAY):]
            if any(name.startswith(p) and name.endswith(s) for p, s in RUNTIME):
                out[name] = z.read(info)
    return out


def main():
    if len(sys.argv) < 2:
        raise SystemExit(__doc__)
    out = sys.argv[1]
    for name, data in sorted(assets().items()):
        path = os.path.join(out, name)
        os.makedirs(os.path.dirname(path), exist_ok=True)
        with open(path, "wb") as h:
            h.write(data)
        print(name, len(data))


if __name__ == "__main__":
    main()

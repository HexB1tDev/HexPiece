# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The SandWorm's item icon, from its 2D logo (input/sandworm/2dmodel.zip's picture, sha256 pinned below): the 1254-pixel picture brought
down to the 64-pixel square every fruit logo is, its edge alpha made crisp (an item texture is cut out, not blended), as
tools/bako_icon.py makes the Bakotsu's. Writes src/main/resources/assets/hexhaki/textures/item/worm_worm_no_mi.png and its item model.
Run: python3 tools/worm_icon.py"""
import hashlib
import io
import json
import zipfile
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
ZIP = ROOT / "input/sandworm/2dmodel.zip"
NAME = "Fruto Yokai do Verme de Areia.png"
SHA = "749cf48bd792cfd10f52b96089f14402899f2f7243390dbf6a75109705f9e994"
OUT = ROOT / "src/main/resources/assets/hexhaki/textures/item/worm_worm_no_mi.png"
MODEL = ROOT / "src/main/resources/assets/hexhaki/models/item/worm_worm_no_mi.json"


def main():
    with zipfile.ZipFile(ZIP) as z:
        data = z.read(NAME)
    digest = hashlib.sha256(data).hexdigest()
    if digest != SHA:
        raise SystemExit(f"{NAME} in input/sandworm/2dmodel.zip changed (sha256 {digest}): look at it, then pin it here")
    art = Image.open(io.BytesIO(data)).convert("RGBA")
    # the picture's own box (its transparent margin trimmed), kept square and centred
    box = art.getchannel("A").point(lambda a: 255 if a > 16 else 0).getbbox()
    cx, cy = (box[0] + box[2]) / 2, (box[1] + box[3]) / 2
    side = max(box[2] - box[0], box[3] - box[1]) * 1.04
    art = art.crop((round(cx - side / 2), round(cy - side / 2), round(cx + side / 2), round(cy + side / 2)))
    small = art.resize((64, 64), Image.LANCZOS, reducing_gap=3.0)
    px = small.load()
    for y in range(64):
        for x in range(64):
            r, g, b, a = px[x, y]
            px[x, y] = (r, g, b, 255) if a >= 110 else (0, 0, 0, 0)
    OUT.parent.mkdir(parents=True, exist_ok=True)
    small.save(OUT, optimize=True)
    MODEL.parent.mkdir(parents=True, exist_ok=True)
    MODEL.write_text(json.dumps({"parent": "item/generated", "textures": {"layer0": "hexhaki:item/worm_worm_no_mi"}}, indent=2) + "\n")
    print(f"wrote {OUT.relative_to(ROOT)} and {MODEL.relative_to(ROOT)}")


if __name__ == "__main__":
    main()

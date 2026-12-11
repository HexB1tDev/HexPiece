# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""5.2.8: the Soru Soru no Mi's item icon, from the owner's next.png (input/soru/Rework.zip, sha256 pinned below): the 1254-pixel picture
brought down to the 64-pixel square every fruit logo is (the rework file's New_Item_Logos), its edge alpha made crisp (an item texture is
cut out, not blended). Writes src/main/resources/assets/hexhaki/textures/item/soru_soru_no_mi.png. Run: python3 tools/soru_icon.py"""
import hashlib
import io
import zipfile
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
ZIP = ROOT / "input/soru/Rework.zip"
SHA = "52675b3b0cd65cc041d3dfe64ceb35b924c5d6a2c9df4efcf1730c464ef9e244"
OUT = ROOT / "src/main/resources/assets/hexhaki/textures/item/soru_soru_no_mi.png"


def main():
    data = ZIP.read_bytes()
    digest = hashlib.sha256(data).hexdigest()
    if digest != SHA:
        raise SystemExit(f"input/soru/Rework.zip changed (sha256 {digest}): look at it, then pin it here")
    with zipfile.ZipFile(io.BytesIO(data)) as z:
        art = Image.open(io.BytesIO(z.read("next.png"))).convert("RGBA")
    # the picture's own box (its transparent margin trimmed), kept square and centred
    box = art.getchannel("A").point(lambda a: 255 if a > 16 else 0).getbbox()
    cx, cy = (box[0] + box[2]) / 2, (box[1] + box[3]) / 2
    side = max(box[2] - box[0], box[3] - box[1]) * 1.04
    art = art.crop((round(cx - side / 2), round(cy - side / 2), round(cx + side / 2), round(cy + side / 2)))
    # premultiplied down (no dark fringe), then each pixel kept or cut
    small = art.resize((64, 64), Image.LANCZOS, reducing_gap=3.0)
    px = small.load()
    for y in range(64):
        for x in range(64):
            r, g, b, a = px[x, y]
            px[x, y] = (r, g, b, 255) if a >= 110 else (0, 0, 0, 0)
    OUT.parent.mkdir(parents=True, exist_ok=True)
    small.save(OUT, optimize=True)
    print(f"wrote {OUT.relative_to(ROOT)}")


if __name__ == "__main__":
    main()

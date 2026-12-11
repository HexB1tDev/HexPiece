# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""5.4.9 (the owner: "New gura gura 2d logo"): the Gura Gura no Mi's item icon, from the owner's "Fruto do Tremor em Pixel Art.png"
(input/gura/GuraGura2d.zip, sha256 pinned below), made as tools/soru_icon.py makes the Soul fruit's: the 1254-pixel picture brought down
to the 64-pixel square every fruit logo is, its edge alpha made crisp (an item texture is cut out, not blended). Writes
src/main/logos/gura_gura_no_mi.png, which build.py puts in place of the original's icon (OWNER_LOGO_FILES: the original's own fruits'
icons are replaced only by the owner's logos). Run: python3 tools/gura_icon.py"""
import hashlib
import io
import zipfile
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
ZIP = ROOT / "input/gura/GuraGura2d.zip"
SHA = "3dd7e887333ff523f3f6ea4b4c1ca3d8e1cc75a6bd232b4654955de3a32d0751"
OUT = ROOT / "src/main/logos/gura_gura_no_mi.png"


def main():
    data = ZIP.read_bytes()
    digest = hashlib.sha256(data).hexdigest()
    if digest != SHA:
        raise SystemExit(f"input/gura/GuraGura2d.zip changed (sha256 {digest}): look at it, then pin it here")
    with zipfile.ZipFile(io.BytesIO(data)) as z:
        art = Image.open(io.BytesIO(z.read("Fruto do Tremor em Pixel Art.png"))).convert("RGBA")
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

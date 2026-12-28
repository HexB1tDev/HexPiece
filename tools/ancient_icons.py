#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The ancient cannons' icons (textures/item/ancient_*.png, 64x64), taken from their own models (assets/hexpiece/geo/cannons) as
tools/preview/CannonIcons draws them, large, on black and on white: cut out, fitted to the picture, brought down by the commonest colours of
each pixel's square so its edges stay hard, and outlined.

    python3 tools/ancient_icons.py DRAWN/        (tools/dev/ancient_icons.sh does both steps)
"""
import os
import sys

import numpy as np
from PIL import Image, ImageEnhance

SIZE = 64
ROOT = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "src/main/resources/assets/hexhaki/textures/item")
OF = {"pluton": "tide_regent", "gaon": "ember_maw", "frost": "frost_lance"}
EDGE = {"pluton": (6, 26, 26), "gaon": (34, 14, 10), "frost": (10, 18, 44)}


def cut(folder, name):
    """The cannon alone: opaque where it looks the same on black as on white."""
    dark = np.asarray(Image.open(os.path.join(folder, name + "_dark.png")).convert("RGB")).astype(int)
    light = np.asarray(Image.open(os.path.join(folder, name + "_light.png")).convert("RGB")).astype(int)
    solid = np.abs(dark - light).sum(axis=2) < 40
    rows, cols = np.where(solid.any(axis=1))[0], np.where(solid.any(axis=0))[0]
    top, bottom, left, right = rows[0], rows[-1] + 1, cols[0], cols[-1] + 1
    side = max(bottom - top, right - left)
    out = np.zeros((side, side, 4), np.uint8)
    y, x = (side - (bottom - top)) // 2, (side - (right - left)) // 2
    out[y:y + bottom - top, x:x + right - left, :3] = dark[top:bottom, left:right]
    out[y:y + bottom - top, x:x + right - left, 3] = solid[top:bottom, left:right] * 255
    return Image.fromarray(out)


def small(big, inner):
    """Brought down to {inner} pixels: each pixel the mean of the commonest shade in its square."""
    k = 8
    img = np.asarray(big.resize((inner * k, inner * k), Image.LANCZOS)).astype(float)
    out = np.zeros((inner, inner, 4), np.uint8)
    for y in range(inner):
        for x in range(inner):
            block = img[y * k:y * k + k, x * k:x * k + k].reshape(-1, 4)
            solid = block[block[:, 3] > 128]
            if len(solid) < k * k * 0.45:
                continue
            bands = (solid[:, :3] @ (0.3, 0.6, 0.1) // 28).astype(int)
            most = np.bincount(bands).argmax()
            out[y, x, :3] = solid[bands == most][:, :3].mean(axis=0)
            out[y, x, 3] = 255
    return out


def icon(folder, gun):
    inner = SIZE - 2
    art = small(cut(folder, OF[gun]), inner)
    rgb = ImageEnhance.Contrast(ImageEnhance.Color(Image.fromarray(art[:, :, :3])).enhance(1.12)).enhance(1.12)
    out = np.zeros((SIZE, SIZE, 4), np.uint8)
    out[1:-1, 1:-1, :3] = np.asarray(rgb)
    out[1:-1, 1:-1, 3] = art[:, :, 3]
    solid = out[:, :, 3] > 0
    near = np.zeros_like(solid)
    near[1:] |= solid[:-1]
    near[:-1] |= solid[1:]
    near[:, 1:] |= solid[:, :-1]
    near[:, :-1] |= solid[:, 1:]
    out[near & ~solid] = EDGE[gun] + (255,)
    return Image.fromarray(out)


def main():
    for gun in OF:
        icon(sys.argv[1], gun).save(os.path.join(ROOT, "ancient_" + gun + ".png"), optimize=True)


if __name__ == "__main__":
    main()

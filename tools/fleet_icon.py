#!/usr/bin/env python3
"""4.9.5: the fleet's deeds' icons (assets/hexhaki/textures/piece/fleet/<ship>_item.png): each ship as the owner's model draws her
(tools/fleet_view.py, sails set, at rest), from her port bow and a little above, shrunk to 32 by 32 with a dark outline so she reads on
any slot. Run python3 build.py first (the view runs the game's own pose code)."""
import os
import sys

import numpy as np
from PIL import Image

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import fleet_view as fv  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "src", "main", "resources", "assets", "hexhaki", "textures", "piece", "fleet")
SIZE = 32


def icon(ship):
    geo, tex = fv.pack(ship)
    bones, _, _ = fv.dump(ship, [0, 0, 1, 0, 0, 0, 0, 99])
    faces = fv.triangles(geo, tex, bones)
    fv.VIEWS["icon"] = (-125, 18)
    big = fv.render(faces, [], "icon", size=(512, 512), transparent=True)
    box = big.getbbox()
    big = big.crop(box)
    side = max(big.size)
    square = Image.new("RGBA", (side, side), (0, 0, 0, 0))
    square.paste(big, ((side - big.size[0]) // 2, (side - big.size[1]) // 2))
    small = square.resize((SIZE - 2, SIZE - 2), Image.LANCZOS)
    a = np.asarray(small).astype(np.float32)
    # alpha cut (Minecraft's item layer is cut out), colours kept
    alpha = (a[:, :, 3] > 90).astype(np.float32)
    rgb = a[:, :, :3] / np.maximum(1.0, a[:, :, 3:4]) * 255.0
    rgb = np.clip(rgb, 0, 255)
    out = np.zeros((SIZE, SIZE, 4), np.float32)
    out[1:-1, 1:-1, :3] = rgb
    out[1:-1, 1:-1, 3] = alpha * 255
    # a one-pixel dark outline around her
    solid = out[:, :, 3] > 0
    ring = np.zeros_like(solid)
    for dy, dx in ((1, 0), (-1, 0), (0, 1), (0, -1)):
        ring |= np.roll(np.roll(solid, dy, 0), dx, 1)
    ring &= ~solid
    out[ring] = (22, 16, 14, 255)
    img = Image.fromarray(out.astype(np.uint8), "RGBA")
    os.makedirs(OUT, exist_ok=True)
    path = os.path.join(OUT, f"{ship}_item.png")
    img.save(path)
    return path


def main():
    for ship in ("vermilion_wyrm", "g8_breakwater"):
        print(icon(ship))


if __name__ == "__main__":
    main()

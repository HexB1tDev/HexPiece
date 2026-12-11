#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""4.3.6 (the owner: "I want a gif of every ability on that fuckin bird that has animation"): a GIF of each of the Itsumade form's moves
that moves the bird, frame by frame at the game's 20 ticks a second, from a fixed camera, drawn by tools/preview/ItsuPreview (the
game's own ItsuForm pose; --gif: the charge's ball and the Yokai Beam the game's own art, itsumade/ItsuArt). Bow (X) moves nothing of
the bird (only its lightning) and has none.

Usage: python3 tools/itsu_gifs.py OUT_DIR [name ...]   (python3 build.py first: it reads build/classes)
"""
import os
import shutil
import subprocess
import sys

from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
FPS = 20
W, H = 480, 360
GROUND = "0:5.5:-3"
AIR = "0:6:-2"


def frames(state, start, end, cam, fps=FPS):
    n = int(round((end - start) * fps))
    return ["%s:%.3f:%s" % (state, start + k / fps, cam) for k in range(n + 1)]


# each: file name, caption, shots
MOVES = [
    ("itsumade-z-transform", "[Z] Itsumade: the transformation", frames("form", 1.15, 3.4, "40:8:30:" + GROUND)
     + frames("stand", 3.4, 4.2, "40:8:30:" + GROUND)),
    ("itsumade-z-transform-back", "[Z] again: back to human", frames("stand", 0.0, 0.5, "40:8:30:" + GROUND)
     + frames("unform", 0.0, 1.0, "40:8:30:" + GROUND)),
    ("itsumade-lmb-wind-gust", "[LMB] Wind Gust (on the ground)", frames("stand", 0.0, 0.3, "55:10:32:" + GROUND)
     + frames("gust", 0.0, 2.2, "55:10:32:" + GROUND)),
    ("itsumade-lmb-wind-gust-flying", "[LMB] Wind Gust (hovering)", frames("gusthover", 0.0, 2.2, "40:12:34:" + AIR)),
    ("itsumade-rmb-talons", "[RMB] Talons: the strike, then carrying", frames("grabcarry", 0.0, 4.8, "75:8:32:" + AIR)),
    ("itsumade-c-enormous-bite", "[C] Enormous Bite", frames("stand", 0.0, 0.3, "115:6:22:0:6:-7")
     + frames("bitemove", 0.0, 1.8, "115:6:22:0:6:-7")),
    ("itsumade-v-yokai-beam", "[V] hold: Yokai Beam (charge, then the beam)", frames("beam", 0.0, 6.0, "115:8:18:0:8.5:-9", 15)),
    ("itsumade-v-yokai-beam-flying", "[V] hold: Yokai Beam (in the air)", frames("beamair", 0.0, 6.0, "115:8:20:0:9:-8", 15)),
]


def render(shots, out_dir):
    classes = os.path.join(ROOT, "build", "classes")
    preview = os.path.join(ROOT, "build", "preview")
    os.makedirs(preview, exist_ok=True)
    subprocess.run(["javac", "-nowarn", "-cp", classes, "-d", preview, os.path.join(ROOT, "tools", "preview", "ItsuPreview.java")],
                   check=True, stderr=subprocess.DEVNULL)
    if os.path.isdir(out_dir):
        shutil.rmtree(out_dir)
    os.makedirs(out_dir)
    model = os.path.join(ROOT, "src", "main", "resources", "assets", "hexhaki", "itsumade", "itsumade.sry")
    atlas = os.path.join(ROOT, "src", "main", "resources", "assets", "hexhaki", "textures", "piece", "itsumade", "itsumade.png")
    subprocess.run(["java", "-cp", preview + os.pathsep + classes, "ItsuPreview", model, atlas, out_dir + "/", "--size=%dx%d" % (W, H),
                    "--gif"] + shots, check=True, cwd=ROOT, stderr=subprocess.DEVNULL)
    return [os.path.join(out_dir, f) for f in sorted(os.listdir(out_dir)) if f.endswith(".png")]


def main():
    out = sys.argv[1]
    only = set(sys.argv[2:])
    os.makedirs(out, exist_ok=True)
    for name, caption, shots in MOVES:
        if only and name not in only:
            continue
        # the frame rate: the beam's GIFs are rendered at 15 a second (they run 6 seconds)
        step = 1.0 / 15 if "yokai-beam" in name else 1.0 / FPS
        files = render(shots, os.path.join(out, "_" + name))
        images = []
        for f in files:
            im = Image.open(f).convert("RGB")
            d = ImageDraw.Draw(im)
            d.rectangle((0, 0, W, 22), fill=(15, 15, 25))
            d.text((8, 5), caption, fill=(255, 220, 140))
            images.append(im.convert("P", palette=Image.ADAPTIVE, colors=255))
        path = os.path.join(out, name + ".gif")
        images[0].save(path, save_all=True, append_images=images[1:], duration=int(round(step * 1000)), loop=0, optimize=True,
                       disposal=2)
        shutil.rmtree(os.path.join(out, "_" + name))
        print("%s: %d frames, %.1f s, %d KB" % (path, len(images), len(images) * step, os.path.getsize(path) // 1024))


if __name__ == "__main__":
    main()

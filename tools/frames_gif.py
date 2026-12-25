# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""frames_gif.py FOLDER OUT.gif MILLISECONDS [STEP]: the numbered pictures of a preview scene (tools/dev/fright.sh and the like) as one GIF
in one shared palette, so that no colour flickers from frame to frame."""
import glob
import sys

from PIL import Image


def main():
    folder, out, ms = sys.argv[1], sys.argv[2], int(sys.argv[3])
    step = int(sys.argv[4]) if len(sys.argv) > 4 else 1
    frames = [Image.open(p).convert("RGB") for p in sorted(glob.glob(folder + "/*.png"))[::step]]
    w, h = frames[0].size
    pick = frames[::max(1, len(frames) // 12)]
    sheet = Image.new("RGB", (w, h * len(pick)))
    for i, frame in enumerate(pick):
        sheet.paste(frame, (0, i * h))
    palette = sheet.quantize(128, method=Image.Quantize.MEDIANCUT, dither=Image.Dither.NONE)
    shown = [f.quantize(palette=palette, dither=Image.Dither.NONE) for f in frames]
    shown[0].save(out, save_all=True, append_images=shown[1:], duration=ms, loop=0, optimize=False)
    print(len(shown), "frames")


if __name__ == "__main__":
    main()

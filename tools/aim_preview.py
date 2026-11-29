#!/usr/bin/env python3
"""4.2.1 (the owner: "Holding right click with a gun now focuses in first person and zooms a bit"): the gun aimed in first person
(gun/GunAimView, drawn in game by client/gun/GunHand) seen from the eye as the game's hand camera sees it (70 degrees): the owner's
flintlock mesh (tools/sword_view.py), the arms as renderRightHand / renderLeftHand draw them (tools/draw_preview.py), the lead ball, the
muzzle's flash on the shot, the gun's sight in the middle. Frames: the rise, the shot and its kick, the reload.

Usage: python3 tools/aim_preview.py OUT_DIR [--slim]      (run python3 build.py first)
"""
import json
import os
import subprocess
import sys

import numpy as np
from PIL import Image, ImageDraw

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import draw_preview as dp  # noqa: E402
import sword_view as sv  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SCALE = 0.7 / 16.0


def dump(slim):
    classes = os.path.join(ROOT, "build", "classes")
    preview = os.path.join(ROOT, "build", "preview")
    os.makedirs(preview, exist_ok=True)
    subprocess.run(["javac", "-cp", classes, "-d", preview, os.path.join(ROOT, "tools", "preview", "AimDump.java")], check=True,
                   stderr=subprocess.DEVNULL)
    args = ["java", "-cp", preview + os.pathsep + classes, "AimDump"] + (["slim"] if slim else [])
    return json.loads(subprocess.run(args, check=True, capture_output=True, text=True).stdout)


def sight(img):
    """The gun's sight (client/gun/GunSight at GUI scale 2 on this frame): the dot and four ticks, outlined."""
    d = ImageDraw.Draw(img, "RGBA")
    w, h = img.size
    s = 2
    cx, cy = (w // s - 1) // 2, (h // s - 1) // 2
    gap, length = 2, 4

    def rect(x0, y0, x1, y1, colour):
        d.rectangle((x0 * s, y0 * s, x1 * s - 1, y1 * s - 1), fill=colour)

    ink, edge = (244, 232, 208, 240), (16, 16, 20, 192)
    for colour, grow in ((edge, 1), (ink, 0)):
        rect(cx - grow, cy - grow, cx + 1 + grow, cy + 1 + grow, colour)
        rect(cx - gap - length - grow, cy - grow, cx - gap + grow, cy + 1 + grow, colour)
        rect(cx + 1 + gap - grow, cy - grow, cx + 1 + gap + length + grow, cy + 1 + grow, colour)
        rect(cx - grow, cy - gap - length - grow, cx + 1 + grow, cy - gap + grow, colour)
        rect(cx - grow, cy + 1 + gap - grow, cx + 1 + grow, cy + 1 + gap + length + grow, colour)


def frame(view, w, h, slim, crosshair=True):
    canvas = sv.Canvas(w, h, bg=(150, 190, 235))
    canvas.rgb[int(h * 0.52):, :] = np.array((96, 140, 72)) / 255.0
    cam = sv.EyeCamera(w, h, pitch=0.0, fov=70.0, eye=0.0)
    px = np.diag([SCALE, SCALE, SCALE, 1.0])
    gun = dp.matrix(view["gun"]) @ px
    sv.draw_katana(canvas, cam, "flintlock", gun)
    if view["ballIn"] >= 0:
        t = np.eye(4)
        t[:3, 3] = (0.0, 2.2, -15.1 + 1.3 * view["ballIn"])
        sv.draw_katana(canvas, cam, "lead_ball", gun @ t)
    if view["ball"] is not None:
        b = dp.matrix(view["ball"]) @ np.diag([0.7 / 16, 0.7 / 16, 0.7 / 16, 1.0])
        sv.draw_katana(canvas, cam, "lead_ball", b)
    if view["left"] is not None:
        dp.arm(canvas, cam, view["left"], False, slim)
    dp.arm(canvas, cam, view["right"], True, slim)
    img = canvas.image()
    if view["kick"] > 0.6:
        m = np.array(view["muzzle"])
        s = cam.project([m])[0]
        ImageDraw.Draw(img, "RGBA").ellipse((s[0] - 9, s[1] - 9, s[0] + 9, s[1] + 9), fill=(255, 200, 96, 170))
    if crosshair:
        sight(img)
    ImageDraw.Draw(img).text((4, 2), view["label"], fill=(20, 20, 20))
    return img


def sheet(views, slim, cols, w=384, h=216):
    rows = (len(views) + cols - 1) // cols
    out = Image.new("RGB", (cols * w, rows * h), (20, 20, 20))
    for i, v in enumerate(views):
        out.paste(frame(v, w, h, slim), ((i % cols) * w, (i // cols) * h))
    return out


def main():
    out = sys.argv[1]
    slim = "--slim" in sys.argv
    os.makedirs(out, exist_ok=True)
    data = dump(slim)
    frame(data["rise"][-1], 960, 540, slim).save(os.path.join(out, "aimed.png"))
    sheet(data["rise"], slim, 4).save(os.path.join(out, "rise.png"))
    sheet(data["fire"], slim, 5).save(os.path.join(out, "fire.png"))
    sheet(data["reload"], slim, 5).save(os.path.join(out, "reload.png"))
    print("wrote", out)


if __name__ == "__main__":
    main()

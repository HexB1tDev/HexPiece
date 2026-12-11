#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""4.2.1 (the owner: "Holding right click with a gun now focuses in first person and zooms a bit"): the gun aimed in first person
(gun/GunAimView, drawn in game by client/gun/GunHand) seen from the eye as the game's hand camera sees it (70 degrees): the owner's
flintlock mesh (tools/sword_view.py), the arms as renderRightHand / renderLeftHand draw them (tools/draw_preview.py), the lead ball, the
muzzle's flash on the shot, the gun's sight in the middle. Frames: the rise, the shot and its kick, the reload.

4.9.4: --gun longarm renders the owner's Marine Longarm (gun/RifleAimView: shouldered, both hands; its reload stood on its butt).

Usage: python3 tools/aim_preview.py OUT_DIR [--slim] [--gun KEY]      (run python3 build.py first)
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
# the gun drawn, and its muzzle's centre (model px: gun/Gun.muzzle)
GUN = "flintlock"
MUZZLES = {"flintlock": (0.0, 2.2, -15.1), "longarm": (0.0, 1.38, -30.72)}


def dump(slim, gun="flintlock"):
    classes = os.path.join(ROOT, "build", "classes")
    preview = os.path.join(ROOT, "build", "preview")
    os.makedirs(preview, exist_ok=True)
    subprocess.run(["javac", "-cp", classes, "-d", preview, os.path.join(ROOT, "tools", "preview", "AimDump.java")], check=True,
                   stderr=subprocess.DEVNULL)
    args = ["java", "-cp", preview + os.pathsep + classes, "AimDump", "slim" if slim else "wide", gun]
    return json.loads(subprocess.run(args, check=True, capture_output=True, text=True).stdout)


def rects(cx, cy, gap, length, grow):
    """client/gun/GunSight.sight: the dot, the left, right, upper and lower ticks round the middle pixel, grown by grow (x1, y1 exclusive)."""
    return [(cx - grow, cy - grow, cx + 1 + grow, cy + 1 + grow),
            (cx - gap - length - grow, cy - grow, cx - gap + grow, cy + 1 + grow),
            (cx + 1 + gap - grow, cy - grow, cx + 1 + gap + length + grow, cy + 1 + grow),
            (cx - grow, cy - gap - length - grow, cx + 1 + grow, cy - gap + grow),
            (cx - grow, cy + 1 + gap - grow, cx + 1 + grow, cy + 1 + gap + length + grow)]


INK, EDGE = (244, 232, 208, 240), (16, 16, 20, 192)


def sight(img, scale=2, gap=2):
    """The gun's sight (client/gun/GunSight at GUI scale `scale`): every outline, then the ink; on the game's middle pixel."""
    w, h = img.size
    cx, cy = (w // scale - 15) // 2 + 7, (h // scale - 15) // 2 + 7
    layer = Image.new("RGBA", img.size, (0, 0, 0, 0))
    for colour, grow in ((EDGE, 1), (INK, 0)):
        for x0, y0, x1, y1 in rects(cx, cy, gap, 4, grow):
            box = Image.new("RGBA", ((x1 - x0) * scale, (y1 - y0) * scale), colour)
            layer.alpha_composite(box, (x0 * scale, y0 * scale))
    img.paste(Image.alpha_composite(img.convert("RGBA"), layer).convert("RGB"))


def old_sight(img, scale=2, gap=2):
    """3.8.8's sight (as it was): centred on width / 2, a 2 x 2 dot, the right and lower ticks a pixel further out."""
    w, h = img.size
    cx, cy = w // scale // 2, h // scale // 2
    layer = Image.new("RGBA", img.size, (0, 0, 0, 0))

    def fill(x0, y0, x1, y1, colour):
        layer.alpha_composite(Image.new("RGBA", ((x1 - x0) * scale, (y1 - y0) * scale), colour), (x0 * scale, y0 * scale))

    for colour, grow in ((EDGE, 1), (INK, 0)):
        fill(cx - gap - 4 - grow, cy - grow, cx - gap + grow, cy + 1 + grow, colour)
        fill(cx + gap + 1 - grow, cy - grow, cx + gap + 1 + 4 + grow, cy + 1 + grow, colour)
        fill(cx - grow, cy - gap - 4 - grow, cx + 1 + grow, cy - gap + grow, colour)
        fill(cx - grow, cy + gap + 1 - grow, cx + 1 + grow, cy + gap + 1 + 4 + grow, colour)
    fill(cx - 1, cy - 1, cx + 1, cy + 1, INK)
    img.paste(Image.alpha_composite(img.convert("RGBA"), layer).convert("RGB"))


def sights(out):
    """The old sight and the new at GUI scales 2 and 3, on sky, grass and pale sand, magnified 6 times round the middle; the screen's
    true middle marked by thin red lines (between pixels for an even size)."""
    tiles = []
    for draw, label in ((old_sight, "3.8.8"), (sight, "4.2.1")):
        for scale in (2, 3):
            for bg in ((150, 190, 235), (96, 140, 72), (226, 214, 170)):
                for gap in (2, 4):
                    w, h = 960, 540
                    img = Image.new("RGB", (w, h), bg)
                    draw(img, scale, gap)
                    crop = img.crop((w // 2 - 24, h // 2 - 24, w // 2 + 24, h // 2 + 24)).resize((288, 288), Image.NEAREST)
                    d = ImageDraw.Draw(crop)
                    d.line((144, 0, 144, 287), fill=(220, 40, 40))
                    d.line((0, 144, 287, 144), fill=(220, 40, 40))
                    d.text((4, 2), "%s x%d gap %d" % (label, scale, gap), fill=(20, 20, 20))
                    tiles.append(crop)
    cols = 6
    sheet = Image.new("RGB", (cols * 292, ((len(tiles) + cols - 1) // cols) * 292), (40, 40, 40))
    for i, t in enumerate(tiles):
        sheet.paste(t, ((i % cols) * 292, (i // cols) * 292))
    sheet.save(out)


SLEEVE, SKIN = (40, 150, 150), (204, 153, 122)


def arm(canvas, cam, ops, right, slim):
    """The arm as renderRightHand / renderLeftHand draw it (the part at its pivot, swayed, its 12 px box), in a plain skin's colours:
    the shirt's sleeve to the elbow, bare skin to the fist (the game draws the player's own skin there)."""
    m = dp.matrix(ops)
    pivot = ((-5.0 if right else 5.0), 2.5 if slim else 2.0, 0.0)
    sway = 0.1 if right else -0.1
    t = np.eye(4)
    t[:3, 3] = np.array(pivot) / 16.0
    r = np.eye(4)
    r[0:2, 0:2] = [[np.cos(sway), -np.sin(sway)], [np.sin(sway), np.cos(sway)]]
    part = m @ t @ r
    w = 3.0 if slim else 4.0
    x0, x1 = (-w + 1.0, 1.0) if right else (-1.0, w - 1.0)
    for y0, y1, colour in ((-2.0, 3.0, SLEEVE), (3.0, 10.0, SKIN)):
        corners = [(x, y, z) for x in (x0, x1) for y in (y0, y1) for z in (-2.0, 2.0)]
        p = np.array([(c[0] / 16, c[1] / 16, c[2] / 16, 1.0) for c in corners]) @ part.T
        centre = p[:, :3].mean(axis=0)
        for f in ((0, 1, 3, 2), (4, 5, 7, 6), (0, 1, 5, 4), (2, 3, 7, 6), (0, 2, 6, 4), (1, 3, 7, 5)):
            q = p[list(f), :3]
            n = np.cross(q[1] - q[0], q[3] - q[0])
            n /= np.linalg.norm(n)
            if np.dot(n, q.mean(axis=0) - centre) < 0:
                n = -n
            shade = 0.5 + 0.5 * max(0.0, float(np.dot(n, sv.LIGHT)))
            s = cam.project(q)
            col = tuple(c * shade for c in colour)
            canvas.tri([s[0], s[1], s[2]], col)
            canvas.tri([s[0], s[2], s[3]], col)


def cut_end(cam, ops, right, slim, w, h):
    """Is the arm's cut-off shoulder end (its box's top face, the part's y -2) anywhere on the screen? The first-person arm is a bare
    12 px box: its end must always lie off the view."""
    m = dp.matrix(ops)
    pivot = ((-5.0 if right else 5.0), 2.5 if slim else 2.0, 0.0)
    sway = 0.1 if right else -0.1
    t = np.eye(4)
    t[:3, 3] = np.array(pivot) / 16.0
    r = np.eye(4)
    r[0:2, 0:2] = [[np.cos(sway), -np.sin(sway)], [np.sin(sway), np.cos(sway)]]
    part = m @ t @ r
    wd = 3.0 if slim else 4.0
    x0, x1 = (-wd + 1.0, 1.0) if right else (-1.0, wd - 1.0)
    corners = np.array([(x / 16, -2.0 / 16, z / 16, 1.0) for x in (x0, x1) for z in (-2.0, 2.0)]) @ part.T
    s = cam.project(corners[:, :3])
    return any(s[:, 2] > 0) and any((0 <= p[0] <= w) and (0 <= p[1] <= h) and p[2] > 0 for p in s)


class LookCamera:
    """A camera at {@code eye} looking at {@code at} (view space), fov degrees top to bottom: to see the aim from beside the head."""

    NEAR = 0.02

    def __init__(self, w, h, eye, at, fov=40.0):
        self.eye = np.array(eye, float)
        ahead = np.array(at, float) - self.eye
        self.ahead = ahead / np.linalg.norm(ahead)
        right = np.cross(self.ahead, (0.0, 1.0, 0.0))
        self.right = right / np.linalg.norm(right)
        self.up = np.cross(self.right, self.ahead)
        self.f = (h / 2.0) / np.tan(np.radians(fov) / 2.0)
        self.cx, self.cy = w / 2.0, h / 2.0
        self.rot = np.array([self.right, self.up, -self.ahead])

    def project(self, pts):
        p = np.asarray(pts, float) - self.eye
        x, y, z = p @ self.right, p @ self.up, p @ self.ahead
        zs = np.maximum(z, self.NEAR)
        return np.stack([self.cx + self.f * x / zs, self.cy - self.f * y / zs, np.where(z < self.NEAR, sv.BEHIND, z)], axis=1)


def frame(view, w, h, slim, crosshair=True, cam=None):
    canvas = sv.Canvas(w, h, bg=(150, 190, 235))
    canvas.rgb[int(h * 0.52):, :] = np.array((96, 140, 72)) / 255.0
    side = cam is not None
    cam = cam or sv.EyeCamera(w, h, pitch=0.0, fov=70.0, eye=0.0)
    px = np.diag([SCALE, SCALE, SCALE, 1.0])
    gun = dp.matrix(view["gun"]) @ px
    sv.draw_katana(canvas, cam, GUN, gun)
    if view["ballIn"] >= 0:
        t = np.eye(4)
        mx, my, mz = MUZZLES[GUN]
        t[:3, 3] = (mx, my, mz + 1.3 * view["ballIn"])
        sv.draw_katana(canvas, cam, "lead_ball", gun @ t)
    if view["ball"] is not None:
        b = dp.matrix(view["ball"]) @ np.diag([0.7 / 16, 0.7 / 16, 0.7 / 16, 1.0])
        sv.draw_katana(canvas, cam, "lead_ball", b)
    if view["left"] is not None:
        arm(canvas, cam, view["left"], False, slim)
    arm(canvas, cam, view["right"], True, slim)
    img = canvas.image()
    if side:
        # the eye, and its line of sight
        d = ImageDraw.Draw(img)
        e, f = cam.project([(0.0, 0.0, 0.0), (0.0, 0.0, -3.0)])
        d.line((e[0], e[1], f[0], f[1]), fill=(200, 30, 30))
        d.ellipse((e[0] - 4, e[1] - 4, e[0] + 4, e[1] + 4), outline=(200, 30, 30))
        crosshair = False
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


SIDES = {"side": ((1.6, 0.1, -0.35), (0.0, -0.2, -0.45)), "above": ((0.9, 1.1, 0.5), (0.0, -0.2, -0.45)),
         "behind": ((0.45, 0.35, 1.2), (0.0, -0.15, -0.45))}


def sides(view, slim, w=480, h=360):
    """The aim seen from beside the head, above and behind (the eye a red ring, its line of sight red)."""
    out = Image.new("RGB", (len(SIDES) * w, h), (20, 20, 20))
    for i, (name, (eye, at)) in enumerate(SIDES.items()):
        img = frame(dict(view, label=view["label"] + " / " + name), w, h, slim, cam=LookCamera(w, h, eye, at))
        out.paste(img, (i * w, 0))
    return out


def main():
    global GUN
    out = sys.argv[1]
    slim = "--slim" in sys.argv
    if "--gun" in sys.argv:
        GUN = sys.argv[sys.argv.index("--gun") + 1]
    os.makedirs(out, exist_ok=True)
    data = dump(slim, GUN)
    for kind in ("all",):
        for v in data[kind]:
            for w, h in ((960, 540), (960, 432)):
                cam = sv.EyeCamera(w, h, pitch=0.0, fov=70.0, eye=0.0)
                for ops, right in ((v["right"], True), (v["left"], False)):
                    if ops is not None and cut_end(cam, ops, right, slim, w, h):
                        print("DEFECT: %s: the %s arm's cut end is on a %dx%d screen" % (v["label"], "right" if right else "left", w, h))
    frame(data["rise"][-1], 960, 540, slim).save(os.path.join(out, "aimed.png"))
    frame(data["rise"][-1], 960, 432, slim).save(os.path.join(out, "aimed-phone.png"))
    sides(data["rise"][-1], slim).save(os.path.join(out, "aimed-sides.png"))
    sides(data["reload"][len(data["reload"]) // 2 - 1 if GUN != "flintlock" else 6], slim).save(os.path.join(out, "reload-sides.png"))
    sheet(data["rise"], slim, 4).save(os.path.join(out, "rise.png"))
    sheet(data["fire"], slim, 5).save(os.path.join(out, "fire.png"))
    sheet(data["reload"], slim, 5).save(os.path.join(out, "reload.png"))
    sights(os.path.join(out, "sight.png"))
    print("wrote", out)


if __name__ == "__main__":
    main()

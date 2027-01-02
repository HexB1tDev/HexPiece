#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""Napoleon off-game, as the game draws him: the player (Minecraft's boxes, bent as bendy-lib bends them, posed by a clip at a
tick) with Napoleon's own meshes (soru/SoruArt, dumped by tools/preview/NapoleonDump.java) through the game's own chains:
- worn: the head part, CustomHeadLayer's translateToHead, client/sword/NapoleonDraw.worn (the hat round the head);
- in the hand: client/sword/SwordLayer.hand (the arm, the forearm's bend, the fist, the clip's rightItem wrist, the katanas' grip),
  1/16 (his size is 1), NapoleonDraw.held (held by his brim or his handle, NapoleonRules.held) and NapoleonDraw.hatAtGuard;
- lifted off and set back: the head's frame and the hand's slerped (NapoleonRules.between), as NapoleonDraw.transforming does.
The X's clock is soru/NapoleonRules's, ported here (napoleon() below; SoruTests checks the clip lengths against it).

Usage: python3 tools/napoleon_preview.py out.png <deploy|retract|blade|worn> [ticks comma separated] [--views front,three,side]
       [--dye RRGGBB] [--coat 0..1] [--classes dir]   (the classes: a compile of src/main/java, default build/classes)
"""
import argparse
import math
import os
import subprocess
import sys

import numpy as np
from PIL import Image, ImageDraw

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import anim  # noqa: E402
import sword_rig as rig  # noqa: E402
import sword_view as sv  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
CLIPS = os.path.join(ROOT, "src", "main", "resources", "assets", "hexhaki", "player_animation")

# ------------------------------------------------------------------------------------------------ soru/NapoleonRules, ported
HAT, DEPLOY, BLADE, RETRACT = 0, 1, 2, 3
GRAB, LIFT, ANGRY, SNAP, SHOOT, GRIP, STANCE, DEPLOY_TICKS = 9, 4, 22, 27, 3, 34, 44, 54
SHEATHE, CALM, SET, RETRACT_TICKS = 7, 11, 21, 28
WORN_SCALE = 1.0 / 16.0
WORN_LOOSE = 1.07
GUARD, GUARD_TURN, GUARD_X, GUARD_Y = 0.638, 40.5, -2.0626, 3.3013
SWORD_SCALE = 1.0 / 16.0
HAT_SCALE = SWORD_SCALE * GUARD
SINK = 4.0  # WORN_SINK
LEAN = -22.0
GRIP_AT = (-1.0, 1.18)
PX = SWORD_SCALE * 16.0
KATANA_GRIP = -2.4


def clamp(v):
    return max(0.0, min(1.0, v))


def ease(u):
    return u * u * (3.0 - 2.0 * u)


def shoot(t):
    if t <= 0.0:
        return 0.0
    if t >= SHOOT + 3.0:
        return 1.0
    if t < SHOOT:
        u = t / SHOOT
        return 1.08 * (1.0 - (1.0 - u) * (1.0 - u))
    u = (t - SHOOT) / 3.0
    return 1.08 - 0.08 * u * u * (3.0 - 2.0 * u)


def sheathe(t):
    if t <= 0.0:
        return 1.0
    if t >= SHOOT:
        return 0.0
    u = t / SHOOT
    return 1.0 - u * u


def blade_out(form, age):
    return {DEPLOY: 0.0 if age < SNAP else shoot(age - SNAP), RETRACT: sheathe(age - SHEATHE), BLADE: 1.0}.get(form, 0.0)


def angry(form, age):
    return {DEPLOY: age >= ANGRY, RETRACT: age < CALM, BLADE: True}.get(form, False)


def grim(form, age):
    return {DEPLOY: ease(clamp((age - ANGRY + 3.0) / 4.0)), RETRACT: 1.0 - ease(clamp((age - CALM) / 5.0)), BLADE: 1.0}.get(form, 0.0)


def grip_out(form, age):
    return {DEPLOY: shoot((age - ANGRY) * SHOOT / (SNAP - ANGRY - 1.0)), RETRACT: sheathe((age - SHEATHE) * 0.9), BLADE: 1.0}.get(form, 0.0)


def plume_over(form, age):
    return {DEPLOY: 1.0 - ease(clamp((age - ANGRY) / 4.0)), RETRACT: ease(clamp((age - CALM + 2.0) / 2.0))}.get(form, 0.0)


def snapped(form, age):
    return age - SNAP if form == DEPLOY and age >= SNAP else 1000.0


def in_hand(form, age):
    if form == DEPLOY:
        return ease(clamp((age - GRAB) / LIFT))
    if form == RETRACT:
        return 1.0 - ease(clamp((age - (SET - LIFT)) / LIFT))
    return 1.0 if form == BLADE else 0.0


# ------------------------------------------------------------------------------------------------ the frames (E: blocks)

def head_hat(pose):
    """Hat units -> E: worn (the head part, CustomHeadLayer.translateToHead in px, NapoleonDraw.worn)."""
    m = rig.layer_to_entity(pose) @ rig.part_matrix(pose, "head", (0.0, 0.0, 0.0))
    m = m @ rig.tr(0, -4, 0) @ rig.ry(math.pi) @ rig.sc(10.0, -10.0, -10.0)
    return m @ rig.tr(0, 0.4 - SINK / 16.0 / 0.625, 0) @ rig.ry(math.pi) @ rig.sc(WORN_SCALE / 0.625)


def katana_frame(pose, arm="wide"):
    """Katana model px -> E: SwordLayer.hand with his size 1 (KatanaRenderer.px 1/16)."""
    slide = rig.ch(pose, "rightItem", "y")
    return rig.layer_to_entity(pose) @ rig.fist_frame(pose, "right", arm) @ rig.wrist(pose) @ rig.GRIP_ROT @ rig.tr(0, -(KATANA_GRIP - slide), 0)


BRIM = (-4.6, -0.21, 0.59)
HOLD_TURN = np.array([[-0.14190442, -0.98987934, -0.00142090],
                      [-0.57466287, 0.08354955, -0.81411428],
                      [0.80599362, -0.11470988, -0.58070296]])
REGRIP, REGRIP_BACK = 6, 3


def hold(form, age):
    if form == DEPLOY:
        return 1.0 - ease(clamp((age - GRIP) / REGRIP))
    if form == RETRACT:
        return ease(clamp((age - (SHEATHE - REGRIP_BACK)) / REGRIP_BACK))
    return 0.0 if form == BLADE else 1.0


def size(form, age):
    """NapoleonRules.size: blocks per hat unit while held by his brim."""
    if form == DEPLOY:
        drawn = ease(clamp((age - SNAP) / SHOOT))
    elif form == RETRACT:
        drawn = 1.0 - ease(clamp((age - SHEATHE) / SHOOT))
    else:
        drawn = 1.0 if form == BLADE else 0.0
    return WORN_SCALE + (HAT_SCALE - WORN_SCALE) * drawn


def held(h, s=WORN_SCALE, turn=None):
    """NapoleonRules.held: the blade form's units -> katana px, held h of the way from his handle (0) to his brim (1), at size s."""
    t = np.eye(4)
    t[:3, :3] = HOLD_TURN if turn is None else turn
    handle = rig.tr(0, KATANA_GRIP, 0) @ rig.sc(PX) @ rig.rz(math.radians(LEAN)) @ rig.tr(-GRIP_AT[0], -GRIP_AT[1], 0)
    brim = rig.tr(0, KATANA_GRIP, 0) @ t @ rig.sc(s * 16.0) @ rig.tr(-BRIM[0], -BRIM[1], -BRIM[2]) @ rig.sc(1.0 / GUARD) \
        @ rig.ry(math.pi) @ rig.rz(math.radians(-GUARD_TURN)) @ rig.tr(-GUARD_X, -GUARD_Y, 0)
    return between(handle, brim, clamp(h))


def sword_units(pose, h, s=WORN_SCALE, arm="wide", turn=None):
    """The blade form's units -> E (NapoleonDraw.held)."""
    return katana_frame(pose, arm) @ held(h, s, turn)


def hand_hat(pose, h, s=WORN_SCALE, arm="wide", turn=None):
    """Hat units -> E, the hat in the hand (NapoleonDraw.hatAtGuard of his blade form's frame)."""
    return sword_units(pose, h, s, arm, turn) @ rig.tr(GUARD_X, GUARD_Y, 0) @ rig.rz(math.radians(GUARD_TURN)) @ rig.ry(math.pi) @ rig.sc(GUARD)


def quat(r):
    """A rotation matrix's unit quaternion (x, y, z, w)."""
    t = r[0, 0] + r[1, 1] + r[2, 2]
    if t > 0:
        k = 0.5 / math.sqrt(t + 1.0)
        q = np.array([(r[2, 1] - r[1, 2]) * k, (r[0, 2] - r[2, 0]) * k, (r[1, 0] - r[0, 1]) * k, 0.25 / k])
    elif r[0, 0] > r[1, 1] and r[0, 0] > r[2, 2]:
        k = 2.0 * math.sqrt(1.0 + r[0, 0] - r[1, 1] - r[2, 2])
        q = np.array([0.25 * k, (r[0, 1] + r[1, 0]) / k, (r[0, 2] + r[2, 0]) / k, (r[2, 1] - r[1, 2]) / k])
    elif r[1, 1] > r[2, 2]:
        k = 2.0 * math.sqrt(1.0 + r[1, 1] - r[0, 0] - r[2, 2])
        q = np.array([(r[0, 1] + r[1, 0]) / k, 0.25 * k, (r[1, 2] + r[2, 1]) / k, (r[0, 2] - r[2, 0]) / k])
    else:
        k = 2.0 * math.sqrt(1.0 + r[2, 2] - r[0, 0] - r[1, 1])
        q = np.array([(r[0, 2] + r[2, 0]) / k, (r[1, 2] + r[2, 1]) / k, 0.25 * k, (r[1, 0] - r[0, 1]) / k])
    return q / np.linalg.norm(q)


def qmat(q):
    x, y, z, w = q
    return np.array([[1 - 2 * (y * y + z * z), 2 * (x * y - z * w), 2 * (x * z + y * w)],
                     [2 * (x * y + z * w), 1 - 2 * (x * x + z * z), 2 * (y * z - x * w)],
                     [2 * (x * z - y * w), 2 * (y * z + x * w), 1 - 2 * (x * x + y * y)]])


def between(a, b, u):
    """NapoleonRules.between: the place and size mixed, the turn slerped."""
    sa = abs(np.linalg.det(a[:3, :3])) ** (1 / 3)
    sb = abs(np.linalg.det(b[:3, :3])) ** (1 / 3)
    qa, qb = quat(a[:3, :3] / sa), quat(b[:3, :3] / sb)
    d = qa @ qb
    if d < 0:
        qb, d = -qb, -d
    if d > 0.9995:
        wa, wb = 1 - u, u
    else:
        th = math.acos(min(1.0, d))
        wa, wb = math.sin((1 - u) * th) / math.sin(th), math.sin(u * th) / math.sin(th)
    q = wa * qa + wb * qb
    q /= np.linalg.norm(q)
    m = np.eye(4)
    m[:3, :3] = qmat(q) * (sa + (sb - sa) * u)
    m[:3, 3] = a[:3, 3] + (b[:3, 3] - a[:3, 3]) * u
    return m


# ------------------------------------------------------------------------------------------------ his meshes

_MESH = {}


def classes_dir(given=None):
    return given or os.path.join(ROOT, "build", "classes")


def skin(form):
    """His texture (rows, columns, RGBA 0..1)."""
    if form not in _SKIN:
        name = {"hat": "napoleon_hat", "sword": "napoleon_sword"}[form]
        _SKIN[form] = np.asarray(Image.open(os.path.join(HOMIES, name + ".png")).convert("RGBA"), float) / 255.0
    return _SKIN[form]


_SKIN = {}
HOMIES = os.path.join(ROOT, "src", "main", "resources", "assets", "hexhaki", "textures", "piece", "homies")


def mesh(form, blade=1.0, coat=0.0, dye=-1, pop=0.0, age=10.0, classes=None, grip=1.0, snap=1000.0, scowl=0.0, plume=0.0):
    """(4 corners in his units, 4 places on his texture, 4 colours over it, alpha, his skin, normals) of 'hat' or 'sword'."""
    key = (form, round(blade, 3), round(coat, 3), dye, round(pop, 3), round(age, 1), round(grip, 3), round(snap, 2), round(scowl, 2), round(plume, 2))
    if key not in _MESH:
        preview = os.path.join(ROOT, "build", "preview")
        os.makedirs(preview, exist_ok=True)
        cp = classes_dir(classes)
        src = os.path.join(ROOT, "tools", "preview", "NapoleonDump.java")
        out = os.path.join(preview, "NapoleonDump.class")
        if not os.path.exists(out) or os.path.getmtime(out) < os.path.getmtime(src):
            subprocess.run(["javac", "-nowarn", "-cp", cp, "-d", preview, src], check=True, stderr=subprocess.DEVNULL)
        text = subprocess.run(["java", "-cp", preview + os.pathsep + cp, "NapoleonDump", form, str(blade), str(coat), str(dye), str(pop),
                               str(age), str(grip), str(snap), str(scowl), str(plume)], check=True, capture_output=True, text=True, cwd=ROOT).stdout
        rows = [line.split() for line in text.splitlines()]
        nums = np.array([[float(x) for x in r[:23]] for r in rows])
        c = np.array([[int(x, 16) for x in r[23:27]] for r in rows])
        rgb = np.stack([(c >> 16) & 255, (c >> 8) & 255, c & 255], axis=-1) / 255.0
        _MESH[key] = (nums[:, :12].reshape(-1, 4, 3), rgb, ((c >> 24) & 255) / 255.0, nums[:, 12:20].reshape(-1, 4, 2), skin(form), nums[:, 20:23])
    return _MESH[key]


LIGHTS = (np.array([0.2, 1.0, -0.7]), np.array([-0.2, 1.0, 0.7]))  # the game's two entity lights


def draw_mesh(canvas, cam, quads, m):
    """His quads (his units) at m (his units -> E), textured and lit as the game lights an entity, each in two triangles."""
    q, rgb, alpha, uv, tex, nrm = quads
    pts = np.c_[q.reshape(-1, 3), np.ones(len(q) * 4)] @ m.T
    s = cam.project(pts[:, :3]).reshape(-1, 4, 3)
    n = nrm @ np.linalg.inv(m[:3, :3])
    n /= np.maximum(1e-9, np.linalg.norm(n, axis=1))[:, None]
    lit = np.full(len(n), 0.4)
    for way in LIGHTS:
        lit += 0.6 * np.maximum(0.0, n @ (way / np.linalg.norm(way)))
    lit = np.minimum(1.0, lit)
    th, tw = tex.shape[:2]
    for i in range(len(q)):
        if alpha[i].min() <= 0.05:
            continue
        ext = s[i, :, :2].max(axis=0) - s[i, :, :2].min(axis=0)
        tint = rgb[i].mean(axis=0) * lit[i]
        if max(ext) < 1.6:
            x, y = s[i, :, :2].mean(axis=0).astype(int)
            d = s[i, :, 2].mean()
            if 0 <= x < canvas.w and 0 <= y < canvas.h and sv.BEHIND < d < canvas.z[y, x]:
                u, v = uv[i].mean(axis=0)
                t = tex[min(th - 1, int(v * th)), min(tw - 1, int(u * tw))]
                if t[3] > 0.1:
                    canvas.rgb[y, x] = t[:3] * tint
                    canvas.z[y, x] = d
            continue
        for tri in ((0, 1, 2), (0, 2, 3)):
            canvas.tri(s[i][list(tri)], uv=uv[i][list(tri)], tex=tex, shade=tint)


# ------------------------------------------------------------------------------------------------ one moment of the X

def loose(worn):
    """NapoleonDraw.loose: a little wider round the head while he is worn."""
    w = 1.0 + (WORN_LOOSE - 1.0) * worn
    return np.diag([w, 1.0, w, 1.0])


def napoleon_at(pose, form, age, dye=-1, coat=0.0, classes=None, arm="wide"):
    """[(quads, his units -> E)] for Napoleon {age} ticks into {form}, as SwordLayer/NapoleonDraw would draw him."""
    u = in_hand(form, age)
    h = hold(form, age)
    s = size(form, age)
    if form == HAT or u <= 0.0:
        return [(mesh("hat", dye=dye, classes=classes), head_hat(pose) @ loose(1.0))]
    if u < 1.0:
        return [(mesh("hat", dye=dye, classes=classes, scowl=grim(form, age)), between(head_hat(pose) @ rig.tr(*BRIM), hand_hat(pose, h, s, arm) @ rig.tr(*BRIM), u)
                 @ rig.tr(*(-np.array(BRIM))) @ loose(1.0 - u))]
    if not angry(form, age):
        return [(mesh("hat", dye=dye, classes=classes, scowl=grim(form, age)), hand_hat(pose, h, s, arm))]
    m = sword_units(pose, h, s, arm)
    if form == DEPLOY and age < SNAP + 2:
        a = int(age * 2.0)
        shake = 0.5 * min(1.0, (age - ANGRY) / 2.0)
        rnd = lambda seed: (math.sin(seed * 12.9898 + a * 78.233) * 43758.5453) % 1.0  # noqa: E731 (a stand-in for FireMesh.rand)
        m = m @ rig.tr(shake * (rnd(7) - 0.5) * 2.0, 0, shake * (rnd(11) - 0.5) * 2.0)
    pop = max(0.0, 1.0 - (age - ANGRY) / 6.0) if form == DEPLOY else 0.0
    return [(mesh("sword", blade_out(form, age), coat, dye, pop, classes=classes, grip=grip_out(form, age) * hold(form, age), snap=snapped(form, age),
                  scowl=grim(form, age), plume=plume_over(form, age)), m)]


VIEW_YAW = {"front": 0, "three": 35, "side": 90, "threeback": 145, "back": 180, "left": -90, "threeleft": -35}


def tile(pose, items, view, w=260, h=300, scale=110.0, pitch=10.0, label=None, focus=None):
    cam = sv.Camera(VIEW_YAW[view], pitch, scale, w / 2, h * 0.92)
    if focus is not None:
        cam = sv.Camera(VIEW_YAW[view], pitch, scale, w / 2, h / 2)
        cam.cy += (cam.project(np.array([focus]))[0][1] - h / 2) * -1
    cv = sv.Canvas(w, h)
    sv.draw_figure(cv, cam, pose)
    for quads, m in items:
        draw_mesh(cv, cam, quads, m)
    img = cv.image()
    if label:
        ImageDraw.Draw(img).text((4, 3), label, fill=(50, 50, 50))
    return img


def clip_pose(name, tick):
    a = anim.load(os.path.join(CLIPS, name + ".json"))
    return a.pose(tick)


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("out")
    ap.add_argument("what")
    ap.add_argument("ticks", nargs="?", default="")
    ap.add_argument("--views", default="front,three,side")
    ap.add_argument("--dye", default="-1")
    ap.add_argument("--coat", type=float, default=0.0)
    ap.add_argument("--classes", default=None)
    ap.add_argument("--scale", type=float, default=110.0)
    ap.add_argument("--focus", default=None)
    ap.add_argument("--clip", default=None, help="blade: the clip he is posed by (default his own idle, sword_idle_napoleon)")
    args = ap.parse_args()
    dye = -1 if args.dye == "-1" else int(args.dye, 16)
    views = args.views.split(",")
    if args.what == "deploy":
        form, clip, ticks = DEPLOY, "soru_napoleon", [0, 9, 11, 13, 22, 25, 27, 28, 30, 34, 44, 54]
    elif args.what == "retract":
        form, clip, ticks = RETRACT, "soru_napoleon_back", [0, 5, 7, 9, 11, 15, 17, 19, 21, 24, 28]
    elif args.what == "blade":
        form, clip, ticks = BLADE, args.clip or "sword_idle_napoleon", [0, 35, 70, 105]
    else:
        form, clip, ticks = HAT, None, [0]
    if args.ticks:
        ticks = [float(t) for t in args.ticks.split(",")]
    focus = [float(v) for v in args.focus.split(",")] if args.focus else None
    rows = []
    for t in ticks:
        pose = clip_pose(clip, t) if clip else {}
        # past the X's own end the blade (or the hat) is his; the clip's own end pose holds
        f, age = form, t
        if form == DEPLOY and t >= DEPLOY_TICKS:
            f = BLADE
        if form == RETRACT and t >= SET:
            f, age = HAT, 0  # set on the head at SET (server/NapoleonServer.turnTick)
        items = napoleon_at(pose, f, age, dye, args.coat, args.classes)
        row = [tile(pose, items, v, scale=args.scale, label=f"t{t:g} {v}", focus=focus) for v in views]
        rows.append(row)
    w, h = rows[0][0].size
    sheet = Image.new("RGB", (w * len(views), h * len(rows)), (246, 244, 238))
    for r, row in enumerate(rows):
        for c, img in enumerate(row):
            sheet.paste(img, (c * w, r * h))
    sheet.save(args.out)
    print(args.out, sheet.size)


if __name__ == "__main__":
    main()

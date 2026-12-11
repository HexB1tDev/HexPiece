#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""After 4.8.2: the Itsumade's mane, remade (the owner: "use the model I sent you in it's entirety and change the mane and the flames";
asked, they chose: keep their model as it is, neck, head and body, and remake the mane). tools/itsumade_bb_bake.py leaves out the file's
mane (its sculpted mane, its fine strands and its beard framing sickles) and bakes this one in its place.

The look (the owner's target frame, docs/handoff/owner-requests-4.8.2.md section 5, and their words after it: "Shorten the hair ... the
neck has hair ... the hair is meant to be up, like moved up into the head"): long, straight anime hair growing from the top and the back
half of the head, behind the eye, parted down the middle of the crown; it lies over the skull to the head's widest point and falls
straight down from there on both sides, two curtains as wide as the head, the beak, the eye and the face clear of it; its ends even, a
little past the beak's lowest point; none of it on the neck (no lock hangs from the back of the skull, where the neck comes in). Golden
tan with darker brown locks, its colours read off the owner's own painted mane.

Each lock is a 3D blade (a flat lens of six sides) running from its root at the parting, over the scalp, down the side; thin at the
parting, full over the skull, pointed at its end. Over the skull it is the head's (skinned to the Head bone); from where it leaves the
head it hangs on three bones of its own (Lock.Hair.<side>.<layer>.<n>.01 to .03, under the Head), weighted smoothly between them, so the
game's itsumade/ItsuForm.hair hangs it by its weight and lays it back in the wind of its flight.

The frame: the game's model units (tools/itsumade_bb_bake.py); the head's own at rest: forward along the beak (ItsuForm.BEAK), up, and
across; measured from the brow between its eyes (ItsuForm.EYE).

Usage: imported by tools/itsumade_bb_bake.py; python3 tools/itsumade_mane.py --plot out.png draws the locks over the head's side, top
and back (to judge the layout before a bake).
"""
import math
import sys

import numpy as np

FWD = np.array([0.847, 0.007, -0.53])
FWD = FWD / np.linalg.norm(FWD)
UP = np.array([0.0, 1.0, 0.0]) - FWD * FWD[1]
UP = UP / np.linalg.norm(UP)
SIDE = np.cross(FWD, UP)
EYE = np.array([1.97, 7.73, -1.76])

# the layout (head units, from the brow; forward + toward the beak, up +, across + one side)
FRONT = -0.45          # the foremost root: the eye, the beak and the face stay clear in front of it
BACK = -1.35           # the hindmost hanging lock (behind it the neck comes into the skull: no lock hangs there)
END = -1.55            # where the ends fall to, evenly (the beak's lowest point is -1.47)
PART = 4.0             # how far off the crown's middle each root starts (degrees round the skull)
LAYERS = (             # (name, roots, lift off the scalp, width, thickness, shade toward the dark colour)
    ("A", 10, 0.11, 0.30, 0.12, 0.0),
    ("B", 8, 0.05, 0.30, 0.09, 0.6),
)
RINGS_SCALP = 7
RINGS_HANG = 11
SECTION = [(1.0, 0.0), (0.55, 1.0), (-0.55, 1.0), (-1.0, 0.0), (-0.55, -1.0), (0.55, -1.0)]


def to_local(p):
    q = np.asarray(p, float) - EYE
    return np.stack([q @ FWD, q @ UP, q @ SIDE], axis=-1)


def to_model(fus):
    fus = np.asarray(fus, float)
    return EYE + fus[..., 0:1] * FWD + fus[..., 1:2] * UP + fus[..., 2:3] * SIDE


class Skull:
    """The skull's surface from the painted head's points (local): round each slice across the head, how far out it reaches each way."""

    def __init__(self, head_local):
        self.h = head_local[head_local[:, 0] < -0.15]

    def slice(self, f0, width=0.12):
        sl = self.h[np.abs(self.h[:, 0] - f0) < width]
        if len(sl) < 20:
            sl = self.h[np.abs(self.h[:, 0] - f0) < width * 2.5]
        cs = 0.5 * (sl[:, 2].min() + sl[:, 2].max())
        cu = 0.5 * (sl[:, 1].min() + sl[:, 1].max())
        return sl, cs, cu

    def surface(self, f0, a_deg, sign):
        """The scalp's point at angle {a_deg} round the slice at {f0} (90 the crown, 0 the side {sign}), its distance out, the centre."""
        sl, cs, cu = self.slice(f0)
        a = math.radians(a_deg)
        d = np.array([math.cos(a) * sign, math.sin(a)])  # (across, up)
        rel = np.stack([sl[:, 2] - cs, sl[:, 1] - cu], axis=1)
        dist = np.linalg.norm(rel, axis=1)
        ang = np.degrees(np.arctan2(rel[:, 1], rel[:, 0] * sign))
        near = np.abs(ang - a_deg) < 7.0
        r = float(dist[near].max()) if near.any() else float(np.percentile(dist, 90))
        return np.array([f0, cu + d[1] * r, cs + d[0] * r]), r, (cs, cu)


def smooth(x):
    x = min(1.0, max(0.0, x))
    return x * x * (3.0 - 2.0 * x)


def lock_path(skull, f0, sign, lift, end, curl=0.06):
    """The lock's middle line (local points) and where it leaves the head (the index of its first hanging point)."""
    # over the scalp: from the parting down round the side to the head's widest point there
    best_a, best_s = 90.0, -1e9
    for a in range(90, -31, -3):
        p, _, _ = skull.surface(f0, a, sign)
        if p[2] * sign > best_s:
            best_s, best_a = p[2] * sign, a
    pts = []
    for i in range(RINGS_SCALP):
        a = (90.0 - PART) + (best_a - (90.0 - PART)) * i / (RINGS_SCALP - 1)
        p, r, (cs, cu) = skull.surface(f0, a, sign)
        out = np.array([0.0, p[1] - cu, p[2] - cs])
        out = out / max(1e-6, np.linalg.norm(out))
        # thin at the parting, the lift growing over the crown
        pts.append(p + out * lift * (0.35 + 0.65 * smooth(i / 2.0)))
    hang = len(pts) - 1
    top = pts[-1]
    # then straight down, flaring a little out, to the even ends
    for i in range(1, RINGS_HANG + 1):
        k = i / RINGS_HANG
        u = top[1] + (end - top[1]) * k
        # its end curled a little in under the curtain (the reference's points)
        flare = (0.08 * smooth(k / 0.5) - curl * smooth((k - 0.7) / 0.3)) * sign
        pts.append(np.array([top[0] - 0.04 * k, u, top[2] + flare]))
    return np.array(pts), hang


def width_at(t, w, point=0.66):
    if t < 0.25:
        return w * (0.45 + 0.55 * smooth(t / 0.25))
    if t > point:
        # to a point: narrowing slowly, then fast at the very end
        k = (t - point) / (1.0 - point)
        return w * (1.0 - k) ** 1.6 + 0.003
    return w


def build(head_model_pts, palette, head_bone):
    """The new mane: (bones [(name, parent, origin model)], parts {name: (verts [(pos, nrm, bones4, weights4, col)], quads)}).
    {head_bone} the Head's index; a bone's parent given as an index (the Head) or ("new", i) for one of these bones."""
    skull = Skull(to_local(head_model_pts))
    # the owner's painted mane's colours, pushed to the target's: a golden tan, brown strands half as bright, a light sheen
    s_base, s_dark, s_light = (np.asarray(c, float) for c in palette)
    base = 0.45 * s_base + 0.55 * s_light
    # warmed to the target's gold: the green lifted toward the red's share a golden tan has (about 0.7 of it)
    base[1] = max(base[1], base[0] * 0.69)
    base[2] = max(base[2], base[0] * 0.31)
    dark = np.array([base[0] * 0.56, base[1] * 0.47, base[2] * 0.42])
    light = np.minimum(255.0, np.array([base[0] * 1.14 + 10.0, base[1] * 1.3 + 10.0, base[2] * 1.5 + 8.0]))
    bones = []
    parts = {}
    rng = np.random.RandomState(7)
    for sign, side in ((1.0, "L"), (-1.0, "R")):
        for layer, count, lift, w, th, shade in LAYERS:
            verts, quads = [], []
            for n in range(count):
                k = (n + (0.5 if layer == "B" else 0.0)) / max(1, count - (0 if layer == "B" else 1))
                f0 = FRONT + (BACK - FRONT) * min(1.0, k) + rng.uniform(-0.025, 0.025)
                # the ends even, each its own a little (a longer point now and then)
                end = END + rng.uniform(-0.07, 0.05) - (0.12 if rng.uniform() < 0.25 else 0.0)
                wide = w * rng.uniform(0.8, 1.2)
                point = rng.uniform(0.58, 0.72)
                pts, hang = lock_path(skull, f0, sign, lift, end, rng.uniform(0.03, 0.09))
                # its three bones: where it leaves the head, two fifths and three quarters down the fall
                fall = pts[hang:]
                seg = np.linalg.norm(np.diff(fall, axis=0), axis=1)
                along = np.concatenate([[0.0], np.cumsum(seg)])
                total = along[-1]
                joints_d = [0.0, 0.4 * total, 0.75 * total]
                stem = f"Lock.Hair.{side}.{layer}.{n + 1:02d}"
                ids = []
                for j, dj in enumerate(joints_d):
                    q = np.array([np.interp(dj, along, fall[:, c]) for c in range(3)])
                    ids.append(len(bones))
                    bones.append((f"{stem}.{j + 1:02d}", head_bone if j == 0 else ("new", ids[j - 1]), to_model(q)))
                # its colour: the outer layer golden, every third lock a darker strand, the inner layer darker under it
                tone = base * (1.0 + rng.uniform(-0.07, 0.07))
                if layer == "A" and n % 3 == 1:
                    tone = tone * 0.4 + dark * 0.6
                tone = tone * (1.0 - shade) + dark * shade
                # the blade round its middle line
                m = len(pts)
                length_total = np.concatenate([[0.0], np.cumsum(np.linalg.norm(np.diff(pts, axis=0), axis=1))])
                for i in range(m):
                    t = length_total[i] / length_total[-1]
                    tan = pts[min(m - 1, i + 1)] - pts[max(0, i - 1)]
                    tan = tan / max(1e-9, np.linalg.norm(tan))
                    wdir = np.array([1.0, 0.0, 0.0]) - tan * tan[0]
                    wdir = wdir / max(1e-9, np.linalg.norm(wdir))
                    ndir = np.cross(tan, wdir)
                    # facing out of the head
                    if i < hang:
                        _, _, (cs, cu) = skull.surface(pts[i][0], 45.0, sign)
                        outward = np.array([0.0, pts[i][1] - cu, pts[i][2] - cs])
                    else:
                        outward = np.array([0.0, 0.0, sign])
                    if ndir @ outward < 0:
                        ndir = -ndir
                    ww = width_at(t, wide, point)
                    tt = width_at(t, th, point)
                    # weights: over the scalp the head's; down the fall its three bones, blended about each joint
                    if i < hang:
                        bw = [(head_bone, 1.0)]
                    else:
                        d = along[i - hang]
                        bw = blend(d, total, ids, head_bone)
                    # the shade along it: darker at the root, the sheen a fifth of the way down, the ends a little darker
                    col = tone * (0.78 + 0.22 * smooth(t / 0.12))
                    sheen = math.exp(-((t - 0.24) / 0.08) ** 2)
                    col = col * (1.0 - 0.6 * sheen) + light * 0.6 * sheen
                    col = col * (1.0 - 0.12 * smooth((t - 0.8) / 0.2))
                    col = tuple(int(round(min(255.0, max(0.0, c)))) for c in col)
                    for sx, sy in SECTION:
                        p = pts[i] + wdir * sx * ww * 0.5 + ndir * sy * tt * 0.5
                        nrm = wdir * sx * 0.35 + ndir * sy
                        nrm = nrm / max(1e-9, np.linalg.norm(nrm))
                        verts.append((to_model(p), nrm[0] * FWD + nrm[1] * UP + nrm[2] * SIDE, bw, col))
                base_i = len(verts) - m * len(SECTION)
                for i in range(m - 1):
                    for c in range(len(SECTION)):
                        a0 = base_i + i * len(SECTION) + c
                        a1 = base_i + i * len(SECTION) + (c + 1) % len(SECTION)
                        b0 = a0 + len(SECTION)
                        b1 = a1 + len(SECTION)
                        quads.append([a0, a1, b1, b0])
                # the root closed
                r0 = base_i
                quads.append([r0, r0 + 1, r0 + 2, r0 + 3])
                quads.append([r0, r0 + 3, r0 + 4, r0 + 5])
            parts[f"Mane (remade) / {side} / {'outer' if layer == 'A' else 'inner'}"] = (verts, quads)
    return bones, parts


def blend(d, total, ids, head_bone):
    """A point {d} down a fall of {total}: its bones and weights (the head into the first over the first tenth, then each joint's);
    a new bone as ("new", its index among this mane's bones)."""
    j1 = 0.4 * total
    j2 = 0.75 * total
    b = 0.1 * total
    w = {}
    into = smooth(d / (0.1 * total))
    w[head_bone] = 1.0 - into
    w12 = smooth((d - (j1 - b)) / (2 * b))
    w23 = smooth((d - (j2 - b)) / (2 * b))
    w[("new", ids[0])] = into * (1.0 - w12)
    w[("new", ids[1])] = into * w12 * (1.0 - w23)
    w[("new", ids[2])] = into * w12 * w23
    out = [(k, v) for k, v in w.items() if v > 1e-4]
    s = sum(v for _, v in out)
    return [(k, v / s) for k, v in out]


def plot(path):
    sys.path.insert(0, __file__.rsplit("/", 1)[0])
    import bbmodel_unpack
    import itsumade_bb_bake as bake
    from PIL import Image, ImageDraw
    d = bbmodel_unpack.load(bake.SRC)

    def pts_of(prefix):
        out = []
        for e in d["elements"]:
            if e["name"].split(" • ")[0].strip().startswith(prefix):
                o = np.array(e["origin"], float)
                for v in e["vertices"].values():
                    out.append(bake.to_old(o + np.array(v, float)))
        return np.array(out)

    head = pts_of("Painted Head")
    jaw = pts_of("Painted Jaw")
    neck = pts_of("Continuous neck")
    bones, parts = build(head, ((200, 132, 58), (110, 62, 26), (240, 190, 105)), 0)
    H, Jw, N = to_local(head), to_local(jaw), to_local(neck)
    N = N[(N[:, 0] > -3.2) & (N[:, 1] > -4)]
    scale = 110
    views = [("side (forward right, up)", 0, 1), ("top (forward right, across down)", 0, 2), ("back (across right, up)", 2, 1)]
    sheet = Image.new("RGB", (700 * 3, 600), "white")
    for vi, (title, a, b) in enumerate(views):
        img = Image.new("RGB", (700, 600), "white")
        dr = ImageDraw.Draw(img)
        for k in range(-3, 4):
            dr.line((350 + k * scale, 0, 350 + k * scale, 600), fill=(225, 225, 225))
            dr.line((0, 260 - k * scale, 700, 260 - k * scale), fill=(225, 225, 225))
        for pts, col in ((N, (150, 150, 150)), (H, (215, 120, 60)), (Jw, (60, 160, 60))):
            for p in pts[::2]:
                dr.point((350 + p[a] * scale, 260 - p[b] * scale), fill=col)
        for name, (verts, quads) in parts.items():
            col = (20, 20, 140) if "inner" in name else (40, 90, 255)
            for v in verts[::3]:
                p = to_local(v[0])
                dr.point((350 + p[a] * scale, 260 - p[b] * scale), fill=col)
        dr.ellipse((346, 256, 354, 264), fill="blue")
        dr.text((6, 6), title, fill="black")
        sheet.paste(img, (vi * 700, 0))
    sheet.save(path)
    print(f"{len(bones)} bones, {sum(len(v) for v, _ in parts.values())} vertices, {sum(len(q) for _, q in parts.values())} quads")


if __name__ == "__main__":
    if "--plot" in sys.argv:
        plot(sys.argv[sys.argv.index("--plot") + 1])

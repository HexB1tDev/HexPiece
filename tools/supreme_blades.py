#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""HexB1tDev's Supreme Blades (input/supreme_blades/HexPiece-Supreme-Blades-V2.zip, used as it is): Murakumogiri, a great naginata
worn on the back, and Yakuza Kasen, a straight cane sword worn at the left hip as a katana is.

The pack's meshes (three levels of detail each, in the katanas' frame: the blade up +y, its edge to -x), atlases and icons go into the
jar as they are (build.py, resources()). Yakuza Kasen fights with the katanas' own animations. Murakumogiri plays its own clips, made
here from the pack's:

- every cut: the head left free (no sword animation keys the head), the hips, the bend and the legs driven harder into the blow
  (DRIVE), and the blade turned about its own shaft so the edge leads the cut through its hit window (the pack's clips met the target
  with the back or the flat of the hook in half of them); the turn comes in over the wind-up and goes out over the recovery;
- the guard and the idle as the pack has them, the head left free;
- its right click, written here on the game's rig (tools/sword_anims.py): both fists on the shaft just above the butt, the whole
  naginata cocked high behind (sword_charge_naginata), then brought over the top and down into the ground ahead, edge first, the
  ground struck on the release's second tick (sword_release_naginata, server/SwordServer's slam).

Writes src/main/resources/assets/hexhaki/player_animation/sword_*_naginata.json and src/main/java/com/hexhaki/piece/sword/
SupremePaths.java (every clip's blade, every half tick, as sword/BladePaths has the other blades', and where the release meets the
ground).

Usage: python3 tools/supreme_blades.py [--preview DIR]
"""
import hashlib
import io
import json
import math
import os
import sys
import zipfile

import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from notice import JAVA_HEADER  # noqa: E402  (HexPiece's authorship and disclaimer notice)

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
PACK = os.path.join(ROOT, "input", "supreme_blades", "HexPiece-Supreme-Blades-V2.zip")
EXPECTED_SHA256 = "097c1f68a5cd67f2a7723d36b25dd94c66ee297a5c9ed59ecf4587546a62544b"
INSIDE = "HexPiece/src/main/resources/assets/hexhaki/"
OUT = os.path.join(ROOT, "src/main/resources/assets/hexhaki/player_animation")
JAVA = os.path.join(ROOT, "src/main/java/com/hexhaki/piece/sword/SupremePaths.java")

POLE = "murakumogiri"
CANE = "yakuza_kasen"
KEYS = (POLE, CANE)
# the meshes each blade has (the cane's sheath its saya), each at three levels of detail
MESHES = {POLE: (POLE,), CANE: (CANE, CANE + "_sheath")}
LODS = ("", "_mid", "_far")
# blocks per model px: the naginata as the pack sizes it (as Yoru is, 1.0), the cane as every katana (Katana.SIZE)
SIZE = {POLE: 1.0, CANE: 1.25}
# model px: the naginata's point and where its steel starts (the pack's Motion/murakumogiri.json: tip_xyz, heel_xyz)
TIP = 40.0
TIP_X = 6.61
HEEL = 22.65
# the server sweeps a blade's path from its base to its point and extends it by the blade's reach past the katanas' path
# (sword/Katana.reach): the naginata's path is taken at the same distances from its origin as a katana's (BLADE_BASE and BLADE_TIP
# model px at the katanas' size), its reach the rest of the way to its point
PATH_BASE = 1.0 * 1.25
PATH_TIP = 21.0 * 1.25
# the cuts the naginata plays (the pack's clip, SwordMove's name) and its hit windows (SwordMove's cuts)
CUTS = {
    "kesa": [(5, 6)], "gyaku_kesa": [(5, 6)], "yoko": [(5, 6)], "gyaku_yoko": [(5, 6)], "tsuki": [(5, 7)], "kiriage": [(5, 6)],
    "makko": [(7, 8)], "advancing_cut": [(5, 6)], "pivot_cut": [(5, 10)], "aerial_cross": [(3, 4), (8, 9)],
    "aerial_wheel": [(4, 9)], "plunge": [(6, 9)],
}
# the thrust and the plunge drive the point in: the point leads, never the edge
POINTED = {"tsuki", "plunge"}
# the body driven into every cut: the turn of the hips, the bend, the crouch and the legs' stride, times these about the clip's start
DRIVE = {"yaw": 1.25, "bend": 1.3, "y": 1.3, "leg": 1.18}
WRITE_PARTS = ("body", "torso", "rightArm", "leftArm", "rightLeg", "leftLeg", "rightItem", "leftItem")


def pack():
    data = open(PACK, "rb").read()
    actual = hashlib.sha256(data).hexdigest()
    if actual != EXPECTED_SHA256:
        raise RuntimeError(f"The Supreme Blades pack differs from the one inspected: {actual}")
    return zipfile.ZipFile(io.BytesIO(data))


def resources():
    """{jar entry: bytes}: both blades' meshes (and the cane's sheath) at every level of detail, their atlases and their icons."""
    out = {}
    with pack() as z:
        for key in KEYS:
            for mesh in MESHES[key]:
                for lod in LODS:
                    out[f"assets/hexhaki/katana/{mesh}{lod}.hkm"] = z.read(f"{INSIDE}katana/{mesh}{lod}.hkm")
            out[f"assets/hexhaki/textures/katana/{key}.png"] = z.read(f"{INSIDE}textures/katana/{key}.png")
            out[f"assets/hexhaki/textures/item/katana/{key}_icon.png"] = z.read(f"{INSIDE}textures/item/katana/{key}_icon.png")
    return out


def pack_clip(name):
    with pack() as z:
        return json.loads(z.read(f"{INSIDE}player_animation/hp_{POLE}_{name}.json"))


# --- the off-game rig and views (tools/sword_rig.py, tools/sword_view.py) with the pack's meshes -------------------------------

def register():
    """The pack's meshes and atlases where tools/sword_view.py (and through it the rig's collision checks) finds them."""
    import sword_view as sv
    import katana_mesh as km
    from PIL import Image
    with pack() as z:
        for key in KEYS:
            for name in MESHES[key]:
                if name in sv._MESHES:
                    continue
                v, q, g = km.decode(z.read(f"{INSIDE}katana/{name}.hkm"))
                tris, blade = [], []
                for gname, first, count in g:
                    for quad in q[first:first + count]:
                        for tri in ((quad[0], quad[1], quad[2]), (quad[0], quad[2], quad[3])):
                            if tri[1] != tri[2] and tri[0] != tri[2]:
                                tris.append(tri)
                                blade.append(gname.startswith("01_Blade"))
                sv._MESHES[name] = (np.array(v, float), np.array(tris, int), np.array(blade, bool))
            if key + "_sheath" not in sv._MESHES:
                sv._MESHES[key + "_sheath"] = (np.zeros((0, 8)), np.zeros((0, 3), int), np.zeros(0, bool))
            sv._TEXTURES[key] = np.asarray(Image.open(io.BytesIO(z.read(f"{INSIDE}textures/katana/{key}.png"))).convert("RGBA"),
                                           float) / 255.0


def use(key):
    """Poses the rig with {key} in the hand, at its own size."""
    import sword_rig as rig
    register()
    original = getattr(rig, "_supreme_scale", None) or rig.scale
    rig._supreme_scale = original
    rig.scale = lambda k=None: rig.SCALE * SIZE[key] if (k or rig.SWORD_KEY) in SIZE else original(k)
    rig.set_sword(key)


# --- the cuts -----------------------------------------------------------------------------------------------------------------

def _ry(a):
    c, s = math.cos(a), math.sin(a)
    return np.array([[c, 0, s], [0, 1, 0], [-s, 0, c]])


def _rz(a):
    c, s = math.cos(a), math.sin(a)
    return np.array([[c, -s, 0], [s, c, 0], [0, 0, 1]])


def _wrap(a):
    return (a + math.pi) % (2 * math.pi) - math.pi


def lead_turn(a, t, pointed=False):
    """The turn (radians, about the shaft: model +y) that points the edge (model -x) along the way the steel moves at tick t, across
    the shaft; None where it hardly moves."""
    import sword_rig as rig
    mid = (0.0, HEEL + 0.5 * (TIP - HEEL), 0.0)
    m0, m1, m = rig.blade_matrix(a.pose(t - 0.25)), rig.blade_matrix(a.pose(t + 0.25)), rig.blade_matrix(a.pose(t))
    v = rig.point(m1, mid) - rig.point(m0, mid)
    rot = m[:3, :3]
    vm = np.linalg.solve(rot, v)
    if pointed or math.hypot(vm[0], vm[2]) < 0.02:
        return None
    return math.atan2(vm[2], -vm[0])


def edge_angle(a, t):
    """Degrees between the edge and the steel's way across the shaft at tick t (0: the edge leads)."""
    import sword_rig as rig
    mid = (0.0, HEEL + 0.5 * (TIP - HEEL), 0.0)
    m0, m1, m = rig.blade_matrix(a.pose(t - 0.25)), rig.blade_matrix(a.pose(t + 0.25)), rig.blade_matrix(a.pose(t))
    v = rig.point(m1, mid) - rig.point(m0, mid)
    ax = rig.direction(m, (0, 1, 0))
    e = rig.direction(m, (-1, 0, 0))
    vp = v - ax * (v @ ax)
    n = np.linalg.norm(vp)
    if n < 1e-6:
        return float("nan")
    return math.degrees(math.acos(max(-1.0, min(1.0, (vp @ e) / (n * np.linalg.norm(e))))))


def _smooth(u):
    u = max(0.0, min(1.0, u))
    return u * u * (3 - 2 * u)


def drive(data):
    """The body put harder into the cut: the hips' turn, the bend and the crouch, and the legs' stride, scaled about the clip's first
    frame (where it starts from the guard, so the guard is met as it was)."""
    moves = data["emote"]["moves"]
    first = {}
    for m in moves:
        for part in ("body", "rightLeg", "leftLeg"):
            if part in m and part not in first:
                first[part] = dict(m[part])
    for m in moves:
        if "body" in m:
            b = m["body"]
            for ch, k in (("yaw", DRIVE["yaw"]), ("bend", DRIVE["bend"]), ("y", DRIVE["y"])):
                if ch in b:
                    base = first["body"].get(ch, 0.0)
                    b[ch] = round(base + (b[ch] - base) * k, 4)
        for leg in ("rightLeg", "leftLeg"):
            if leg in m:
                for ch in ("pitch", "bend"):
                    if ch in m[leg]:
                        base = first[leg].get(ch, 0.0)
                        m[leg][ch] = round(base + (m[leg][ch] - base) * DRIVE["leg"], 3)
    return data


def strip_head(data):
    moves = []
    for m in data["emote"]["moves"]:
        m = {k: v for k, v in m.items() if k != "head"}
        if len(m) > 2:
            moves.append(m)
    data["emote"]["moves"] = moves
    return data


def turn_profile(a, windows, end, pointed):
    """The turn about the shaft at every whole tick: each hit window's (the mean of the turns that lead the edge through it), eased in
    over the wind-up from 0 at the start, held through the window, and eased out to 0 by the end."""
    marks = []
    for lo, hi in windows:
        turns = [lead_turn(a, (lo - 1) + k * 0.5, pointed) for k in range(2 * (hi - lo + 1) + 1)]
        turns = [x for x in turns if x is not None]
        if not turns:
            marks.append((lo, hi, 0.0))
            continue
        c = sum(math.cos(x) for x in turns)
        s = sum(math.sin(x) for x in turns)
        marks.append((lo, hi, math.atan2(s, c)))
    out = {}
    for t in range(0, end + 1):
        if t < marks[0][0] - 1:
            w = _smooth(t / max(1.0, marks[0][0] - 1.0))
            phi = marks[0][2] * w
        elif t > marks[-1][1] + 1:
            w = _smooth((end - t) / max(1.0, end - marks[-1][1] - 1.0))
            phi = marks[-1][2] * w
        else:
            phi = marks[0][2]
            for (lo0, hi0, p0), (lo1, hi1, p1) in zip(marks, marks[1:]):
                if hi0 < t < lo1:
                    u = _smooth((t - hi0) / max(1.0, lo1 - hi0))
                    phi = p0 + _wrap(p1 - p0) * u
                elif lo1 <= t:
                    phi = p1
        out[t] = phi
    return out


def turned(data, profile):
    """The clip with the wrist (rightItem) turned about the shaft by profile[tick] at each of its keys, written in the same order
    the game turns it (Z, Y, X) and kept nearest the key before (the game interpolates the numbers)."""
    import sword_rig as rig
    import sword_anims as sa
    prev = None
    for m in data["emote"]["moves"]:
        if "rightItem" not in m:
            continue
        item = m["rightItem"]
        w = rig.zyx(math.radians(item.get("pitch", 0.0)), math.radians(item.get("yaw", 0.0)), math.radians(item.get("roll", 0.0)))
        w = np.array(w)[:3, :3] @ _rz(-profile.get(int(m["tick"]), 0.0))
        z, y, x = sa._euler_zyx(w)
        v = (x, y, z)
        if prev is not None:
            v = sa._nearest_euler(v, prev)
        prev = v
        item["pitch"], item["yaw"], item["roll"] = round(v[0], 3), round(v[1], 3), round(v[2], 3)
    return data


def cut_clip(name):
    import anim
    data = drive(strip_head(pack_clip(name)))
    end = data["emote"]["endTick"]
    a = anim.Anim(data)
    profile = turn_profile(a, CUTS[name], end, name in POINTED)
    data = turned(data, profile)
    data["name"] = f"sword_{name}_naginata"
    data["author"] = "HexPiece"
    data["description"] = f"Murakumogiri: the {name.replace('_', ' ')}, the edge leading through the cut"
    return data


def plain_clip(name, own):
    data = strip_head(pack_clip(name))
    data["name"] = own
    data["author"] = "HexPiece"
    data["description"] = f"Murakumogiri: the {name}"
    return data


# --- the right click, written on the rig ---------------------------------------------------------------------------------------

# model px: where the fists close on the shaft for the right click, just above the butt (its end ring and cap run from -30.6 to -32):
# the left at the bottom, the right a fist above it
RIGHT_AT = -24.0
LEFT_AT = -28.0
# at the blow the right hand alone holds the very end (the left lets go: no arm reaches far enough out in front to hold a level pole
# by its end with both hands without the butt going into the chest), its butt passing out beside the right side
END_AT = -28.0


def _slide(at):
    """The wrist's slide (rightItem y) that puts the right fist's centre at model px {at} along the shaft."""
    return -2.4 - at


def right_click():
    """The charge (held from tick 6, looping) and the release (the ground struck on its second tick)."""
    import anim
    import sword_anims as sa
    from sword_anims import Beat, D, H, Move, leg

    guard = anim.Anim(plain_clip("guard", "sword_guard_naginata")).pose(0)
    g_arm = {k: guard["rightArm"][k] for k in sa.ARM_CH}
    g_wrist = {k: guard["rightItem"][k] for k in ("pitch", "yaw", "roll", "y")}
    g_left = {k: guard["leftArm"][k] for k in sa.ARM_CH}

    def blade(fist, bdir, edir):
        b = np.array(bdir, float)
        b /= np.linalg.norm(b)
        e = np.array(edir, float)
        e = e - b * (e @ b)
        e /= np.linalg.norm(e)
        return (fist, tuple(b), tuple(e))

    def beat(tick, fist, bdir, edir, body, legs, easing="inoutsine", left="pole", at=RIGHT_AT):
        b = Beat(tick, easing, body=body, legs=legs, blade=blade(fist, bdir, edir), left=left)
        b.slide = _slide(at)
        return b

    def from_guard(tick, easing="inoutsine"):
        b = Beat(tick, easing, body={"bend": 0.0}, legs=sa.STANCE, rarm=dict(g_arm), wrist=dict(g_wrist), left=dict(g_left))
        b.slide = g_wrist["y"]
        return b

    wide = {"rightLeg": leg(14, 4, 12), "leftLeg": leg(-20, -4, 20)}
    # held high: the naginata stood up over the right shoulder, leaning back, the blade far overhead, both fists at its butt
    raised = (H(1.5, 1.0, 5.5), D(0.8, 1.0, -0.2), D(-0.2, 0.15, 1.0))
    raised_body = {"yaw": -14.0, "bend": -6.0, "y": -0.05}
    charge = [
        from_guard(0),
        beat(6, *raised, raised_body, wide),
        beat(16, H(1.5, 0.5, 5.5), D(0.8, 1.0, -0.32), D(-0.2, 0.25, 1.0), {"yaw": -16.0, "bend": -8.0, "y": -0.07}, wide),
        beat(26, *raised, raised_body, wide),
    ]
    lunge = {"rightLeg": leg(26, 4, 22), "leftLeg": leg(-36, -4, 36)}
    flung = {"pitch": 35.0, "yaw": 0.0, "roll": -25.0, "bend": -15.0}
    release = [
        beat(0, *raised, raised_body, wide),
        beat(1, H(1.0, 0.5, 6.5), D(0.3, 1.0, 0.6), D(0.0, -0.6, 1.0), {"yaw": -4.0, "bend": 6.0, "y": -0.03}, wide, "linear"),
        # the blow: bent hard over the front knee, the right fist driven down beside it, the shaft forward and down along the
        # forearm into the ground ahead (the body's bend tips the layer's frame: these directions are in it)
        beat(2, H(4.0, 10.0, 5.5), D(0.12, 0.03, 1.0), D(0.0, -1.0, 0.0), {"yaw": 8.0, "bend": 26.0, "y": -0.3}, lunge, "inquad",
             left=flung, at=END_AT),
        beat(5, H(4.0, 9.6, 5.5), D(0.12, 0.05, 1.0), D(0.0, -1.0, 0.0), {"yaw": 7.0, "bend": 25.0, "y": -0.28}, lunge, "outquad",
             left=flung, at=END_AT),
        # brought back up in front, the head rising off the ground on its way back to the guard
        beat(10, H(4.0, 6.0, 5.5), D(0.1, 0.55, 1.0), D(0.0, -1.0, 0.55), {"yaw": 4.0, "bend": 12.0, "y": -0.1}, sa.GUARD_LEGS,
             left=dict(g_left), at=END_AT),
        from_guard(15),
    ]
    return [
        Move("sword_charge", 26, charge, "Murakumogiri: raised high over the right shoulder, both hands at the butt", loop=6),
        Move("sword_release", 15, release, "Murakumogiri: brought over the top into the ground ahead, edge first"),
    ]


def _slides(beats):
    """The in-between beats densify adds carry no slide: each takes it from the keys either side, by tick."""
    keys = [b for b in beats if hasattr(b, "slide")]
    for b in beats:
        if hasattr(b, "slide"):
            continue
        before = max((k for k in keys if k.tick <= b.tick), key=lambda k: k.tick, default=None)
        after = min((k for k in keys if k.tick >= b.tick), key=lambda k: k.tick, default=None)
        if before is None or after is None or after.tick == before.tick:
            b.slide = (before or after).slide
        else:
            u = (b.tick - before.tick) / (after.tick - before.tick)
            b.slide = before.slide + (after.slide - before.slide) * u
    return beats


def solve_right_click(only=None):
    """Solves the right click's charge and release and the naginata's own draw and sheathing (only: just the moves of those names)."""
    import sword_anims as sa
    import sword_rig as rig
    use(POLE)
    sa.PROFILE = sa.Blade("naginata", POLE, "_naginata", TIP, TIP_X, 0.0)
    solve_left = sa.solve_left

    def pole_left(beat, q, seed_l, prev=None, mid=None):
        if beat.left == "pole":
            return rig.solve_left_on_handle(q, along=LEFT_AT, seed=seed_l)
        return solve_left(beat, q, seed_l, prev, mid)

    densify = sa.densify
    sa.solve_left = pole_left
    sa.densify = lambda beats: _slides(densify(beats))
    sa.SOLVE = False
    names = []
    try:
        for move in right_click() + back_moves():
            if only and move.name not in only:
                continue
            sa.write(move)
            name, text, problems = sa.solve_and_write(move)
            names.append(name)
            print(text.strip().splitlines()[-1] if text.strip() else name, problems if problems else "")
    finally:
        sa.solve_left = solve_left
        sa.densify = densify
    return names


# --- worn on the back -------------------------------------------------------------------------------------------------------

# Murakumogiri worn on the back (sword/BackCarry's NAGINATA_*, client/sword/SwordLayer.back), no rope: slung across the back with its
# head up to the sky over the left shoulder and its butt down by the right foot, just off the floor. Its point BACK_AT (model px along
# it) sits at BACK_GUARD, the middle of the back; the naginata's own draw and sheathing ("_naginata", on Yoru's timings) take it from
# there behind the right side of the back.
BACK_GUARD = (0.0, 6.0, 4.4)
BACK_TILT = 140.0
BACK_LEAN = 0.0
BACK_AT = -12.0
# the moves that take it off the back or put it back, by the name the game plays them under (Yoru's: the server keeps Yoru's
# timings), and the naginata's own windows (ticks): the hand closed on the shaft on the back (hold), and the glide between the back
# and the hand (the tick on the back, the tick in the hand), as sword/BladePaths has Yoru's lift and glide
BACK_MOVES = {
    "sword_draw_yoru": {"hold": (8, 10), "glide": (10, 12)},
    "sword_sheathe_yoru": {"hold": (22, 24), "glide": (22, 20)},
    "sword_charge_draw_yoru": {"hold": (2, 3), "glide": (3, 5)},
}
# where the right hand takes the shaft on the back (model px along it): behind the right hip, the torso turned a little right
BACK_GRIP = -18.0
BACK_TURN = {"yaw": -20.0}


def back_frame(q):
    """Naginata model px -> the layer's frame (px): worn on the back, as SwordLayer draws it."""
    import sword_rig as rig
    return (rig.part_matrix(q, "torso", (0.0, 0.0, 0.0)) @ rig.tr(*BACK_GUARD) @ rig.rz(-math.radians(BACK_TILT))
            @ rig.rx(-math.radians(BACK_LEAN)) @ rig.sc(rig.scale() / rig.PX) @ rig.tr(0, -BACK_AT, 0))


def back_moves():
    """The naginata's own draw off the back (44 ticks), its sheathing (36) and its draw straight into the charge (26, looping from 6),
    on Yoru's timings: the torso turns a little right, the right hand reaches behind the right hip and closes on the shaft, pulls the
    naginata off the back out to the right side, its head still up, and carries it up past the right shoulder and down in front into
    the guard, sliding the grip up the shaft to the fighting hold as the left hand joins; the sheathing the same backwards."""
    import anim
    import sword_anims as sa
    import sword_rig as rig
    from sword_anims import Beat, D, H, Move

    guard = anim.Anim(plain_clip("guard", "sword_guard_naginata")).pose(0)
    g_arm = {k: guard["rightArm"][k] for k in sa.ARM_CH}
    g_wrist = {k: guard["rightItem"][k] for k in ("pitch", "yaw", "roll", "y")}
    g_left = {k: guard["leftArm"][k] for k in sa.ARM_CH}
    held = _slide(BACK_GRIP)

    def from_guard(tick, easing="inoutsine"):
        b = Beat(tick, easing, body={"bend": 0.0}, legs=sa.STANCE, rarm=dict(g_arm), wrist=dict(g_wrist), left=dict(g_left))
        b.slide = g_wrist["y"]
        return b

    def relaxed(tick, easing="inoutsine"):
        b = Beat(tick, easing, legs=sa.STANCE, rarm=dict(sa.RELAXED_R), wrist={"pitch": 0.0, "yaw": 0.0, "roll": 0.0},
                 left=dict(sa.RELAXED_L))
        b.slide = held
        return b

    def on_back(tick, easing="inoutsine", turn=None):
        b = Beat(tick, easing, legs=sa.STANCE, torso=dict(turn or BACK_TURN), body={"yaw": -6.0}, left=dict(sa.RELAXED_L))
        m = back_frame(sa.base_pose(b))
        b.blade = (tuple(rig.point(m, (0, BACK_GRIP, 0))), tuple(rig.direction(m, (0, 1, 0))), tuple(rig.direction(m, (-1, 0, 0))))
        b.slide = held
        return b

    def reaching(tick, easing="inoutsine"):
        b = on_back(tick, easing, {"yaw": -10.0})
        b.fist = tuple(np.array(b.blade[0]) + np.array(H(2.0, -1.5, -0.5)))
        b.blade = None
        return b

    def held_beat(tick, fist, bdir, edir, slide, body=None, torso=None, left=None, easing="inoutsine"):
        b = Beat(tick, easing, legs=sa.STANCE, body=body or {}, torso=torso or {},
                 left=left if left is not None else dict(sa.RELAXED_L))
        bb = np.array(bdir, float)
        bb /= np.linalg.norm(bb)
        ee = np.array(edir, float)
        ee = ee - bb * (ee @ bb)
        ee /= np.linalg.norm(ee)
        b.blade = (fist, tuple(bb), tuple(ee))
        b.slide = slide
        return b

    # off the back, out to the right side, the head still up; up past the right shoulder; down in front
    # (the hand stays low on the shaft, by the butt, until the pole is level in the guard: a 4.5-block pole held higher would put
    # its butt through the floor whenever it stands up)
    # (the edge faces back, then up, all the way to the guard, which holds it up: no roll on the way)
    out = (H(7.5, 7.0, -1.5), D(0.2, 1.0, -0.15), D(0.0, 0.0, -1.0))
    over = (H(5.5, 1.0, 3.5), D(0.05, 1.0, 0.1), D(0.0, 0.0, -1.0))
    front = (H(4.5, 5.0, 6.0), D(0.1, 0.5, 1.0), D(0.0, 1.0, -0.5))
    # turning out to the right on its way down into the guard, the hand sliding up the shaft
    level = (H(5.5, 5.0, 6.5), D(0.5, 0.4, 0.55), D(-0.3, 1.0, 0.0))
    draw = Move("sword_draw_naginata", 44, [
        relaxed(0),
        reaching(5),
        on_back(8),
        on_back(10),
        held_beat(12, *out, held, body={"yaw": -4.0}, torso={"yaw": -8.0}),
        held_beat(18, *over, held, body={"yaw": -6.0}),
        held_beat(26, *front, held, body={"yaw": -2.0}, left=dict(g_left)),
        held_beat(31, *level, held * 0.5, left=dict(g_left)),
        from_guard(36),
        from_guard(44),
    ], "Murakumogiri: taken off the back from behind the right hip, carried up past the right shoulder and down in front into its "
       "guard", draw=12)
    sheathe = Move("sword_sheathe_naginata", 36, [
        from_guard(0),
        held_beat(4, *level, held * 0.5, left=dict(g_left)),
        held_beat(8, *front, held, body={"yaw": -2.0}, left=dict(g_left)),
        held_beat(14, *over, held, body={"yaw": -6.0}),
        held_beat(20, *out, held, body={"yaw": -4.0}, torso={"yaw": -8.0}),
        on_back(22),
        on_back(24),
        reaching(28),
        relaxed(36),
    ], "Murakumogiri: carried up past the right shoulder and laid on the back behind the right hip", sheath=22)
    charge_draw = Move("sword_charge_draw_naginata", 26, [
        relaxed(0),
        reaching(1),
        on_back(2, "outsine"),
        on_back(3),
        held_beat(5, *out, held, body={"yaw": -4.0}, torso={"yaw": -8.0}),
    ] + [b for b in right_click()[0].beats if b.tick >= 6], "Murakumogiri: ripped off the back straight into the charge", draw=5, loop=6)
    for move in (draw, sheathe, charge_draw):
        move.keep_name = True
    return [draw, sheathe, charge_draw]


def back_glides():
    """{animation: [tick on the back, tick in the hand, then shift x, y, z px and turn z, y, x degrees every 0.25 tick]}: the naginata's
    frame from the hand's while it glides between the back and the hand, as sword_anims.back_glide makes Yoru's: from where it hangs
    into the hand, its grip riding with the hand."""
    import anim
    import sword_anims as sa
    import sword_rig as rig
    use(POLE)
    out = {}
    for name, windows in BACK_MOVES.items():
        tb, th = windows["glide"]
        with open(os.path.join(OUT, name.replace("_yoru", "_naginata") + ".json"), encoding="utf-8") as handle:
            a = anim.Anim(json.load(handle))
        grip = (0.0, BACK_GRIP, 0.0)
        mb = back_frame(a.pose(tb))
        mh = sa._hand_layer(a.pose(th))
        _, eb = sa._frame(mb)
        _, eh = sa._frame(mh)
        miss = rig.point(mb, grip) - rig.point(sa._hand_layer(a.pose(tb)), grip)
        n = int(round(abs(th - tb) / sa.GLIDE_STEP))
        values = [tb, th]
        for k in range(n + 1):
            t = tb + (th - tb) * k / n
            u = k / n
            w = u * u * (3 - 2 * u)
            ang = sa.slerp_zyx(eb, eh, w)
            hand = sa._hand_layer(a.pose(t))
            # turned about the grip in the fist, not about the model's origin halfway up the shaft: the butt stays by the hand
            want = (rig.tr(*(rig.point(hand, grip) + (1.0 - w) * miss)) @ rig.rz(math.radians(ang[0]))
                    @ rig.ry(math.radians(ang[1])) @ rig.rx(math.radians(ang[2])) @ rig.sc(rig.scale() / rig.PX)
                    @ rig.tr(0.0, -BACK_GRIP, 0.0))
            shift, turn = sa._frame(np.linalg.inv(hand) @ want)
            values += list(shift) + list(turn)
        out[name] = values
    return out


def back_holds():
    """{animation: [tick, 0, tick, 0]}: the ticks the hand holds the naginata where it hangs on the back (drawn there, unlifted), as
    sword/BladePaths.backLift has Yoru's lift."""
    return {name: [float(w["hold"][0]), 0.0, float(w["hold"][1]), 0.0] for name, w in BACK_MOVES.items()}


# --- the paths ---------------------------------------------------------------------------------------------------------------

def path(data):
    """The blade's base and tip every half tick (blocks: right, up, forward of the feet), as sword/BladePaths has them."""
    import anim
    import sword_rig as rig
    a = anim.Anim(data)
    values = []
    for k in range(0, data["emote"]["endTick"] * 2 + 1):
        m = rig.blade_matrix(a.pose(k / 2.0))
        for p in (rig.point(m, (0, PATH_BASE, 0)), rig.point(m, (0, PATH_TIP, 0))):
            values += [p[0], p[1], -p[2]]
    return values


def slam_ahead(data, tick=2):
    """How far ahead of the feet (blocks, along the facing) the naginata's head is as the release meets the ground, and how high."""
    import anim
    import sword_rig as rig
    a = anim.Anim(data)
    # the middle of the head, where the crater opens (the point itself lands a little further on)
    p = rig.point(rig.blade_matrix(a.pose(tick)), (TIP_X * 0.5, HEEL + 0.6 * (TIP - HEEL), 0))
    return float(-p[2]), float(p[1])


def java(paths, ahead, glides, holds):
    cases, bodies = [], []
    for i, (name, values) in enumerate(sorted(paths.items())):
        cases.append(f'            case "{name}" -> p{i}();')
        body = ", ".join(f"{v:.3f}F" for v in values)
        bodies.append(f"    /** {name} */\n    private static float[] p{i}() {{\n        return new float[] {{{body}}};\n    }}\n")
    src = ("package com.hexhaki.piece.sword;\n\n/**\n * Generated by tools/supreme_blades.py (do not edit): Murakumogiri's own clips' blade, every half tick, as sword/BladePaths has\n"
           " * the other blades' (its base and its point, blocks: right, up, forward of the feet, 6 floats a half tick), and how far ahead of\n"
           " * the feet its release meets the ground. BladePaths answers for these names through {@link #of}.\n */\n"
           "public final class SupremePaths {\n    /** Blocks ahead of the feet where the naginata's release meets the ground. */\n"
           f"    public static final double SLAM_AHEAD = {ahead:.2f};\n\n    private SupremePaths() {{\n    }}\n\n"
           "    public static float[] of(String animation) {\n        return switch (animation) {\n" + "\n".join(cases)
           + "\n            default -> null;\n        };\n    }\n\n"
           "    /**\n     * The naginata's frame from the hand's while it glides off the back into the hand (or back), for Yoru's moves that take it\n"
           "     * off the back or put it back: as sword/BladePaths.backGlide (the tick on the back, the tick in the hand, then shift x, y, z model\n"
           "     * px and turn z, y, x degrees every quarter tick); null for any other.\n     */\n"
           "    public static float[] backGlide(String animation) {\n        return switch (animation) {\n"
           + "\n".join(f'            case "{name}" -> new float[] {{' + ", ".join(f"{v:.3f}F" for v in values) + "};"
                       for name, values in sorted(glides.items()))
           + "\n            default -> null;\n        };\n    }\n\n"
           "    /** The ticks the hand holds the naginata where it hangs on the back (as BladePaths.backLift: tick, px lifted pairs). */\n"
           "    public static float[] backLift(String animation) {\n        return switch (animation) {\n"
           + "\n".join(f'            case "{name}" -> new float[] {{' + ", ".join(f"{v:.1f}F" for v in values) + "};"
                       for name, values in sorted(holds.items()))
           + "\n            default -> null;\n        };\n    }\n\n" + "\n".join(bodies) + "}\n")
    with open(JAVA, "w", encoding="utf-8") as handle:
        handle.write(JAVA_HEADER + src)


def write(data):
    with open(os.path.join(OUT, data["name"] + ".json"), "w", encoding="utf-8") as handle:
        json.dump(data, handle, indent=1)
        handle.write("\n")


def solved_names():
    """The right click's and the back moves' clip names, as solve_right_click writes them."""
    return [m.name if getattr(m, "keep_name", False) else m.name + "_naginata" for m in right_click() + back_moves()]


def build(preview=None, solve=True):
    """Writes every naginata clip and SupremePaths; solve=False keeps the solved right click and back moves already written."""
    import anim
    use(POLE)
    paths = {}
    report = []
    for name in CUTS:
        data = cut_clip(name)
        write(data)
        paths[data["name"]] = path(data)
        a = anim.Anim(data)
        for lo, hi in CUTS[name]:
            angles = [edge_angle(a, lo - 1 + k * 0.5) for k in range(2 * (hi - lo + 1) + 1)]
            report.append(f"{name} {lo}-{hi}: edge off the cut " + " ".join(f"{x:.0f}" for x in angles))
    for name, own in (("guard", "sword_guard_naginata"), ("idle", "sword_idle_naginata")):
        data = plain_clip(name, own)
        write(data)
        paths[own] = path(data)
    for name in solve_right_click() if solve else solved_names():
        with open(os.path.join(OUT, name + ".json"), encoding="utf-8") as handle:
            data = json.load(handle)
        paths[name] = path(data)
    with open(os.path.join(OUT, "sword_release_naginata.json"), encoding="utf-8") as handle:
        ahead, height = slam_ahead(json.load(handle))
    java(paths, ahead, back_glides(), back_holds())
    print("\n".join(report))
    print(f"release: the point {ahead:.2f} blocks ahead, {height:.2f} up, as it meets the ground")
    print(f"{JAVA}: {len(paths)} paths")


if __name__ == "__main__":
    build(solve="--no-solve" not in sys.argv)

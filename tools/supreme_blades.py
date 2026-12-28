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

- its cuts, written in tools/naginata_cuts.py: swung with both hands, twice as slow as a katana's, from the shoulder and back up
  onto it, no clip keying a leg or the head;
- its rest, written here on the game's rig: on the move laid back over the right shoulder, the right hand low on the shaft before the
  chest, the head up behind (sword_guard_naginata, the right arm alone: the left swings with the walk); standing still its butt
  planted on the floor beside the right foot (sword_idle_naginata). Every cut starts from that guard and ends in it;
- its right click, written here on the game's rig (tools/sword_anims.py): both fists on the shaft just above the butt, the whole
  naginata cocked high behind (sword_charge_naginata), then brought over the top and down into the ground ahead, edge first, the
  ground struck on the release's second tick (sword_release_naginata, server/SwordServer's slam).

Writes src/main/resources/assets/hexhaki/player_animation/sword_*_naginata.json and src/main/java/com/hexhaki/piece/sword/
SupremePaths.java (every clip's blade, every half tick, as sword/BladePaths has the other blades', and where the release meets the
ground).

Usage: python3 tools/supreme_blades.py [--no-solve] [--only NAME ...]
"""
import copy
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


# --- the rest: upright, the head to the sky -------------------------------------------------------------------------------------

# Murakumogiri at rest always holds its head straight up to the sky. On the move (sword_guard_naginata) it is carried upright in the
# right hand at the right side, the forearm level and the butt well off the floor; standing still (sword_idle_naginata) its butt is
# planted on the floor beside the right foot, the right hand round the shaft at the chest. The guard's fist, blade and edge (layer
# frame: H px from the neck, D directions; the edge forward and a little out, so the blade's flat shows from behind), and where
# along the shaft (model px) each fist holds it.
GUARD_HOLD = ((6.0, 4.6, 6.4), (0.12, 0.74, -0.95), (0.0, 0.95, 0.74))
GUARD_AT = -18.0
IDLE_AT = -14.5
# where the planted butt stands (blocks: right, up, forward of the feet), the way the shaft rises from it and the edge faces (right,
# up, forward)
IDLE_BUTT = (0.47, 0.01, 0.14)
IDLE_LEAN = (0.0, 1.0, 0.04)
IDLE_EDGE = (0.4, 0.0, 1.0)


def _unit(v):
    v = np.array(v, float)
    return v / np.linalg.norm(v)


def _held(fist, bdir, edir):
    """A blade beat's (fist, blade, edge), the edge made square to the blade."""
    b = _unit(bdir)
    e = np.array(edir, float)
    return (tuple(float(x) for x in fist), tuple(b), tuple(_unit(e - b * (e @ b))))


def _naginata():
    """Sets the rig and tools/sword_anims up for the naginata (its mesh, its point, the suffix of its clips)."""
    import sword_anims as sa
    use(POLE)
    sa.PROFILE = sa.Blade("naginata", POLE, "_naginata", TIP, TIP_X, 0.0)
    return sa.PROFILE


def guard_hold():
    """The guard's (fist, blade, edge) in its own layer frame (the guard keys no body: the layer stands straight)."""
    from sword_anims import D, H
    f, b, e = GUARD_HOLD
    return _held(H(*f), D(*b), D(*e))


def guard_beat(tick, easing="inoutsine", left=None):
    """The guard as a beat of another clip, reached along a designed arc: the naginata upright in the right fist at the right side."""
    import sword_anims as sa
    from sword_anims import Beat
    b = Beat(tick, easing, legs=sa.STANCE, blade=guard_hold(), left=dict(left or sa.L_REST))
    b.slide = _slide(GUARD_AT)
    return b


def planted(tick, easing, body, legs, left, lean=IDLE_LEAN, lift=0.0):
    """A beat of the idle: the butt planted at IDLE_BUTT (lifted {lift} blocks off it), the shaft rising from it along {lean}, the
    right fist IDLE_AT up the shaft, the edge along IDLE_EDGE; the fist found from where the butt stands, so it stays put on the floor
    as the body breathes and shifts its weight over it."""
    import sword_anims as sa
    import sword_rig as rig
    from sword_anims import Beat
    b = Beat(tick, easing, body=dict(body), legs=legs, left=dict(left))
    to_layer = np.linalg.inv(rig.layer_to_entity(sa.base_pose(b)))
    butt = (to_layer @ np.array([IDLE_BUTT[0], IDLE_BUTT[1] + lift, -IDLE_BUTT[2], 1.0]))[:3]
    d = _unit(to_layer[:3, :3] @ np.array([lean[0], lean[1], -lean[2]]))
    e = to_layer[:3, :3] @ np.array([IDLE_EDGE[0], IDLE_EDGE[1], -IDLE_EDGE[2]])
    b.blade = _held(butt + d * (rig.scale() / rig.PX) * (IDLE_AT + 32.0), d, e)
    b.slide = _slide(IDLE_AT)
    return b


def rest_moves():
    """The naginata's guard (40 ticks, looping: the right arm alone, the head, the body and the left arm left to the walk) and its idle
    (80 ticks, looping, the head left free: breathing over the planted naginata, the weight shifting, once lifting it a hand off the
    floor and setting it down again with a thump)."""
    import sword_anims as sa
    from sword_anims import Beat, D, H, Move, leg

    f, bd, ed = GUARD_HOLD

    def carried(tick, easing, fist, bdir):
        b = Beat(tick, easing, blade=_held(H(*fist), D(*bdir), D(*ed)), left=dict(sa.L_REST))
        b.slide = _slide(GUARD_AT)
        return b

    walk = [
        carried(0, "linear", f, bd),
        carried(20, "inoutsine", (f[0], f[1] - 0.4, f[2] + 0.2), (bd[0], bd[1], bd[2] + 0.03)),
        carried(40, "inoutsine", f, bd),
    ]
    guard = Move("sword_guard_naginata", 40, walk, "Murakumogiri: carried upright in the right hand at the right side, the head to the "
                 "sky (the right arm alone: walking, looking round and the free arm stay the game's)", parts=sa.RIGHT, loop=0)

    easy = {"yaw": -6.0, "bend": 2.0}
    breath = {"yaw": -7.0, "bend": 3.4}
    shift = {"yaw": -4.0, "bend": 2.5, "roll": 1.5}
    shift_legs = {"rightLeg": leg(-3, 3, 4), "leftLeg": leg(7, -3, 15)}
    l_breath = {"pitch": 3.0, "yaw": 0.0, "roll": -10.0, "bend": -13.0}
    l_sway = {"pitch": 9.0, "yaw": 0.0, "roll": -6.0, "bend": -8.0}
    lean_in = (-0.03, 1.0, 0.05)
    beats = [
        planted(0, "linear", easy, sa.LEGS_EASY, sa.L_REST),
        planted(20, "inoutsine", breath, sa.LEGS_EASY, l_breath, lean=(0.01, 1.0, 0.05)),
        planted(40, "inoutsine", easy, sa.LEGS_EASY, sa.L_REST),
        planted(50, "inoutsine", shift, shift_legs, l_sway, lean=lean_in),
        # lifted a hand off the floor and set down again: the butt meets the floor fast, the weight dropping a little after it
        planted(57, "outsine", shift, shift_legs, l_sway, lean=lean_in, lift=0.22),
        planted(60, "inquad", {"yaw": -4.0, "bend": 3.0, "roll": 1.5}, shift_legs, l_breath, lean=lean_in),
        planted(64, "outsine", {"yaw": -5.0, "bend": 3.6, "roll": 1.0}, shift_legs, l_breath, lean=lean_in),
        planted(80, "inoutsine", easy, sa.LEGS_EASY, sa.L_REST),
    ]
    idle = Move("sword_idle_naginata", 80, beats, "Murakumogiri: standing with its butt planted beside the right foot, the head to the "
                "sky: breathing, the weight shifting, once lifted and set down again (the head left free to look)", parts=sa.NO_HEAD,
                loop=0)
    for move in (guard, idle):
        move.keep_name = True
    return [guard, idle]


def _turn(v):
    """The wrist's turn for (pitch, yaw, roll) degrees, as SwordLayer turns the pose: Rz(roll) Ry(yaw) Rx(pitch)."""
    import sword_rig as rig
    return (rig.rz(math.radians(v[2])) @ rig.ry(math.radians(v[1])) @ rig.rx(math.radians(v[0])))[:3, :3]


def _blend_off(a, b):
    """How far (degrees) the game's frames between two written wrists stray from the plain turn between them: it blends the
    numbers, and two spellings far apart in numbers turn the naginata the long way round."""
    from scipy.spatial.transform import Rotation, Slerp
    ra, rb = _turn(a), _turn(b)
    slerp = Slerp([0.0, 1.0], Rotation.from_matrix(np.stack([ra, rb])))
    worst = 0.0
    for u in (0.25, 0.5, 0.75):
        r = _turn(np.asarray(a) + (np.asarray(b) - np.asarray(a)) * u)
        d = Rotation.from_matrix(r).inv() * slerp([u])[0]
        worst = max(worst, float(np.degrees(d.magnitude())))
    return worst


def _respell(values):
    """A wrist track (pitch, yaw, roll every tick) written so the game, which blends the numbers, turns it only as the naginata turns:
    from the plain spelling of its first tick, each tick written nearest the one before (the same turn has two spellings, pitch + 180,
    180 - yaw, roll + 180, each with whole turns added), and ending on the plain spelling too (the guard after it starts on it, and the
    fade between them blends the numbers): where the nearest chain would end on another, it changes over at the tick where the change
    shows least (near the yaw's quarter turn the two spellings are nearly the same turn)."""
    import sword_anims as sa

    def chain(start, i0, first):
        out = list(start) + [first]
        for v in values[i0 + 1:]:
            out.append(np.array(sa._nearest_euler(v, out[-1]), float))
        return out

    def plain(v):
        return float(np.max(np.abs(v - sa._canonical(v)))) <= 0.5

    track = chain([], 0, np.array(sa._canonical(values[0]), float))
    if plain(track[-1]):
        return track
    best = None
    for i in range(1, len(values)):
        p, y, r = track[i]
        for cand in ((p, y, r), (p + 180.0, 180.0 - y, r + 180.0)):
            for dp in (-360.0, 0.0, 360.0):
                for dy in (-360.0, 0.0, 360.0):
                    for dr in (-360.0, 0.0, 360.0):
                        first = np.array([cand[0] + dp, cand[1] + dy, cand[2] + dr])
                        other = chain(track[:i], i, first)
                        if plain(other[-1]):
                            off = _blend_off(track[i - 1], first)
                            if best is None or off < best[0]:
                                best = (off, other)
    if best is None or best[0] > 25.0:
        raise RuntimeError(f"no clean spelling for the wrist track (the change strays {best[0] if best else None} degrees)")
    return best[1]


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
    """The charge (held from tick 6, looping) and the release (the ground struck on its second tick), from the guard and back into it."""
    import sword_anims as sa
    from sword_anims import Beat, D, H, Move, leg

    def beat(tick, fist, bdir, edir, body, legs, easing="inoutsine", left="pole", at=RIGHT_AT):
        b = Beat(tick, easing, body=body, legs=legs, blade=_held(fist, bdir, edir), left=left)
        b.slide = _slide(at)
        return b

    wide = {"rightLeg": leg(14, 4, 12), "leftLeg": leg(-20, -4, 20)}
    # held high: the naginata stood up over the right shoulder, leaning back, the blade far overhead, both fists at its butt
    raised = (H(1.5, 1.0, 5.5), D(0.8, 1.0, -0.2), D(-0.2, 0.15, 1.0))
    raised_body = {"yaw": -14.0, "bend": -6.0, "y": -0.05}
    charge = [
        guard_beat(0),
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
        # brought back up in front, the head rising off the ground on its way back up into the guard at the right side
        beat(10, H(4.0, 6.0, 5.5), D(0.1, 0.55, 1.0), D(0.0, -1.0, 0.55), {"yaw": 4.0, "bend": 12.0, "y": -0.1}, sa.GUARD_LEGS,
             left=dict(sa.L_REST), at=END_AT),
        guard_beat(15),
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
    """Solves the naginata's guard and idle, the right click's charge and release and its own draw and sheathing (only: just the
    moves of those names)."""
    import sword_anims as sa
    import sword_rig as rig
    _naginata()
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
    moves = rest_moves() + right_click() + back_moves()
    draw, sheathe = (next(m for m in moves if m.name == n) for n in ("sword_draw_naginata", "sword_sheathe_naginata"))
    if only is None or {draw.name, sheathe.name} & set(only):
        # the sheathing once on its own (its lift from the guard), the draw holding that, the sheathing again holding the draw's back
        first = copy.deepcopy(sheathe)
        first.mirror = None
        at = moves.index(draw)
        moves[at:at] = [first]
        moves.remove(sheathe)
        moves.insert(moves.index(draw) + 1, sheathe)
        if only is not None:
            only = list(only) + [draw.name, sheathe.name]
    try:
        for move in moves:
            if only is not None and _written(move) not in only:
                continue
            sa.write(move)
            name, text, problems = sa.solve_and_write(move)
            names.append(name)
            if name in STEADY:
                import broad
                path = os.path.join(sa.OUT, name + ".json")
                with open(path, encoding="utf-8") as handle:
                    data = broad.steady(json.load(handle))
                with open(path, "w", encoding="utf-8") as handle:
                    json.dump(data, handle, indent=1)
                    handle.write("\n")
            print(text.strip().splitlines()[-1] if text.strip() else name, problems if problems else "")
    finally:
        sa.solve_left = solve_left
        sa.densify = densify
    return names


# the clips whose right arm is chosen again for the whole clip at once (tools/broad.py steady): it never turns about itself on the way
STEADY = ("sword_draw_naginata", "sword_sheathe_naginata", "sword_charge_draw_naginata")


# --- worn on the back -------------------------------------------------------------------------------------------------------

# Murakumogiri worn on the back (sword/BackCarry's NAGINATA_*, client/sword/SwordLayer.back), no rope: slung across the back with its
# head up to the sky over the left shoulder and its butt down by the right foot, just off the floor. Its point BACK_AT (model px along
# it) sits at BACK_GUARD, the middle of the back; the naginata's own draw and sheathing ("_naginata", on Yoru's timings) take it from
# there behind the right side of the back. Worn, it is drawn WORN times its size in the hand (it grows into the hand over the glide):
# two thirds of the shaft would else stand over the shoulder, since the butt can go no lower than the floor.
WORN = 0.75
BACK_GUARD = (0.0, 6.0, 4.4)
BACK_TILT = 140.0
BACK_LEAN = 0.0
BACK_AT = -4.3
# the moves that take it off the back or put it back, by the name the game plays them under (Yoru's: the server keeps Yoru's
# timings), and the naginata's own windows (ticks): the hand closed on the shaft on the back (hold), and the glide between the back
# and the hand (the tick on the back, the tick in the hand), as sword/BladePaths has Yoru's lift and glide
BACK_MOVES = {
    "sword_draw_yoru": {"hold": (8, 10), "glide": (10, 12)},
    "sword_sheathe_yoru": {"hold": (22, 24), "glide": (22, 20)},
    "sword_charge_draw_yoru": {"hold": (2, 3), "glide": (3, 5)},
}
# the draw's tick t is the sheathing's tick MIRROR_SUM - t
MIRROR_SUM = 32
# where the right hand takes the shaft on the back (model px along it): behind the right hip, the torso turned a little right
BACK_GRIP = -12.3
# where it holds the shaft once off the back, and brought out to the side (the hand slides down it as it comes)
CARRY_GRIP = -18.0
OUT_GRIP = -14.0
BACK_TURN = {"yaw": -20.0}


def back_frame(q):
    """Naginata model px -> the layer's frame (px): worn on the back, as SwordLayer draws it."""
    import sword_rig as rig
    return (rig.part_matrix(q, "torso", (0.0, 0.0, 0.0)) @ rig.tr(*BACK_GUARD) @ rig.rz(-math.radians(BACK_TILT))
            @ rig.rx(-math.radians(BACK_LEAN)) @ rig.sc(WORN * rig.scale() / rig.PX) @ rig.tr(0, -BACK_AT, 0))


def back_moves():
    """The naginata's own draw off the back (44 ticks), its sheathing (36) and its draw straight into the charge (26, looping from 6),
    on Yoru's timings: the torso turns a little right, the right hand reaches behind the right hip and closes on the shaft, pulls the
    naginata off the back out to the right side, its head still up, lifts it high beside the right shoulder, turning its edge
    forward, and lays it back over the shoulder, into the guard; the sheathing the same backwards."""
    import sword_anims as sa
    import sword_rig as rig
    from sword_anims import Beat, D, H, Move

    held = _slide(BACK_GRIP)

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

    def held_beat(tick, fist, bdir, edir, slide, body=None, torso=None, easing="inoutsine"):
        b = Beat(tick, easing, legs=sa.STANCE, body=body or {}, torso=torso or {}, left=dict(sa.RELAXED_L), blade=_held(fist, bdir, edir))
        b.slide = slide
        return b

    # off the back, out to the right side, the head still up and the edge out to the right (the hand low on the shaft, by the butt:
    # a 4.5-block pole held higher would put its butt through the floor whenever it stands up); lifted beside the right shoulder, the
    # edge turned on round to the front; set down into the guard
    out = (H(8.0, 6.0, 1.0), D(0.2, 1.0, 0.0), D(1.0, 0.0, -0.3))
    raised = (H(7.5, 4.0, 3.0), D(0.06, 1.0, 0.08), D(0.4, 0.0, 1.0))
    draw = Move("sword_draw_naginata", 44, [
        relaxed(0),
        reaching(5),
        on_back(8),
        on_back(10),
        held_beat(12, *out, _slide(OUT_GRIP), body={"yaw": -4.0}, torso={"yaw": -8.0}),
        held_beat(22, *raised, _slide(CARRY_GRIP), body={"yaw": -3.0, "bend": -1.5}),
        guard_beat(32, "outsine"),
        guard_beat(44),
    ], "Murakumogiri: taken off the back from behind the right hip, lifted high beside the right shoulder and laid back over it", draw=12)
    sheathe = Move("sword_sheathe_naginata", 36, [
        guard_beat(0),
        held_beat(10, *raised, _slide(CARRY_GRIP), body={"yaw": -3.0, "bend": -1.5}),
        held_beat(20, *out, _slide(OUT_GRIP), body={"yaw": -4.0}, torso={"yaw": -8.0}),
        on_back(22),
        on_back(24),
        reaching(27),
        relaxed(32),
        relaxed(36),
    ], "Murakumogiri: lifted beside the right shoulder and laid on the back behind the right hip", sheath=22)
    # the draw is the sheathing backwards (tick t of one is tick MIRROR_SUM - t of the other): the arm is solved where it comes
    # cleanly in each (the hand by the shoulder and in the guard as the sheathing reaches them from the guard, on the back as the
    # draw reaches it from the side) and the other holds it there exactly; solve_right_click solves them in that order
    draw.mirror = ("sword_sheathe_naginata", MIRROR_SUM, (12, MIRROR_SUM))
    sheathe.mirror = ("sword_draw_naginata", MIRROR_SUM, (22, MIRROR_SUM))
    charge_draw = Move("sword_charge_draw_naginata", 26, [
        relaxed(0),
        reaching(1),
        on_back(2, "outsine"),
        on_back(3),
        held_beat(5, *out, _slide(OUT_GRIP), body={"yaw": -4.0}, torso={"yaw": -8.0}),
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
                    @ rig.ry(math.radians(ang[1])) @ rig.rx(math.radians(ang[2]))
                    @ rig.sc((WORN + (1.0 - WORN) * u) * rig.scale() / rig.PX)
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

def path(data, slow=1):
    """The blade's base and tip every half tick (blocks: right, up, forward of the feet), as sword/BladePaths has them; slow: how many
    times slower than its move the clip is written."""
    import anim
    import sword_rig as rig
    a = anim.Anim(data)
    values = []
    for k in range(0, data["emote"]["endTick"] * 2 // slow + 1):
        m = rig.blade_matrix(a.pose(k * slow / 2.0))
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


def _written(move):
    """The name a move's clip is written under (sword_anims.write gives it the blade's suffix unless it keeps its own)."""
    return move.name if getattr(move, "keep_name", False) else move.name + "_naginata"


def solved_names():
    """The clip names solve_right_click writes: the guard, the idle, the right click and the back moves."""
    return [_written(m) for m in rest_moves() + right_click() + back_moves()]


def read(name):
    with open(os.path.join(OUT, name + ".json"), encoding="utf-8") as handle:
        return json.load(handle)


def build(solve=True, only=None):
    """Writes the clips made here and SupremePaths (the cuts' clips are tools/naginata_cuts.py's: write those after a change of the
    guard, and then this with --no-solve). solve=False keeps every clip already written and rewrites SupremePaths alone; only: solves
    just the clips of those names, keeping the others as written (several runs can share the work)."""
    import anim
    import naginata_cuts
    use(POLE)
    if solve:
        names = solved_names()
        solve_right_click(None if only is None else [n for n in only if n in names])
    paths = {}
    report = []
    for swing in naginata_cuts.swings():
        data = read(swing.name)
        # the move's own ticks (the server reads it on a clock SLOW times slower): half a tick of it is a whole tick of the clip
        paths[swing.name] = path(data, naginata_cuts.SLOW)
        a = anim.Anim(data)
        for lo, hi in swing.windows:
            angles = [edge_angle(a, t) for t in range(lo, hi + 1)]
            report.append(f"{swing.name} {lo}-{hi}: edge off the cut " + " ".join(f"{x:.0f}" for x in angles))
    for name in solved_names():
        paths[name] = path(read(name))
    ahead, height = slam_ahead(read("sword_release_naginata"))
    java(paths, ahead, back_glides(), back_holds())
    print("\n".join(report))
    print(f"release: the point {ahead:.2f} blocks ahead, {height:.2f} up, as it meets the ground")
    print(f"{JAVA}: {len(paths)} paths")


if __name__ == "__main__":
    args = sys.argv[1:]
    build(solve="--no-solve" not in args, only=args[args.index("--only") + 1:] if "--only" in args else None)

#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The player's rig in Python, the same sums as style/StyleRig (PlayerAnimator and bendy-lib on the player model), for the generators
that solve a pose onto the ground: where any point of the body ends up in the player's frame (blocks; x + the player's left, y up from
the feet, z + forward) for a pose given as the clip generators write it ({"body": {...}, "rightArm": {...}, ...}, degrees and blocks).

grounded() moves a pose so that its lowest point rests on the ground and one chosen point of it stays over a given spot: a body spun
on the floor (Storm Leg's breakdance) turns round the hand or the back it rests on, never sinking into the ground or floating off it.
"""
import math

SCALE = 0.9375
PIVOT = 0.7
CHANNELS = ("x", "y", "z", "pitch", "yaw", "roll", "bend")
# each limb in model px: its pivot (x, y), where its box runs along it (from, to), the box's x middle (style/StyleRig.LIMB)
LIMB = {
    "rightArm": (-5.0, 2.0, -2.0, 10.0, -1.0),
    "leftArm": (5.0, 2.0, -2.0, 10.0, 1.0),
    "rightLeg": (-1.9, 12.0, 0.0, 12.0, 0.0),
    "leftLeg": (1.9, 12.0, 0.0, 12.0, 0.0),
}


def _v(pose, part, channel):
    return float(pose.get(part, {}).get(channel, 0.0))


def turn(x, y, z, pitch, yaw, roll):
    """ModelPart's turn: Z, then Y, then X (rotationZYX), degrees, on a model point."""
    px, py, pz = math.radians(pitch), math.radians(yaw), math.radians(roll)
    y1 = y * math.cos(px) - z * math.sin(px)
    z1 = y * math.sin(px) + z * math.cos(px)
    x2 = x * math.cos(py) + z1 * math.sin(py)
    z2 = -x * math.sin(py) + z1 * math.cos(py)
    x3 = x2 * math.cos(pz) - y1 * math.sin(pz)
    y3 = x2 * math.sin(pz) + y1 * math.cos(pz)
    return [x3, y3, z2]


def carry(pose, p):
    """The body's bend: the head and arms (and the torso's upper half) turned about the mid-torso."""
    b = math.radians(_v(pose, "body", "bend"))
    if abs(b) < 1e-6:
        return p
    y = p[1] - 6.0
    z = p[2]
    return [p[0], 6.0 + y * math.cos(b) - z * math.sin(b), y * math.sin(b) + z * math.cos(b)]


def place(pose, m):
    """A model point (px, y down from the neck, front -z) to the player's frame, then the body's own move, lean and spin."""
    x = m[0] / 16.0 * SCALE
    y = (1.501 - m[1] / 16.0) * SCALE
    z = -m[2] / 16.0 * SCALE
    pitch = math.radians(-_v(pose, "body", "pitch"))
    yaw = math.radians(_v(pose, "body", "yaw"))
    roll = math.radians(-_v(pose, "body", "roll"))
    ry = y - PIVOT
    y1 = ry * math.cos(pitch) - z * math.sin(pitch)
    z1 = ry * math.sin(pitch) + z * math.cos(pitch)
    x2 = x * math.cos(yaw) + z1 * math.sin(yaw)
    z2 = -x * math.sin(yaw) + z1 * math.cos(yaw)
    x3 = x2 * math.cos(roll) - y1 * math.sin(roll)
    y3 = x2 * math.sin(roll) + y1 * math.cos(roll)
    return [x3 - _v(pose, "body", "x"), y3 + PIVOT + _v(pose, "body", "y"), z2 - _v(pose, "body", "z")]


def limb(pose, part, dx, along, dz, bent=None):
    """A point of a limb's box: dx px across it from its middle, along it (0 its top, 1 its end), dz px (model z: + its back)."""
    if bent is None:
        bent = along > 0.5
    l = LIMB[part]
    y = l[2] + (l[3] - l[2]) * along
    mid = (l[2] + l[3]) * 0.5
    x = l[4] + dx
    z = dz
    if bent:
        b = math.radians(_v(pose, part, "bend"))
        ly = y - mid
        y, z = mid + ly * math.cos(b) - z * math.sin(b), ly * math.sin(b) + z * math.cos(b)
    p = turn(x, y, z, _v(pose, part, "pitch"), _v(pose, part, "yaw"), _v(pose, part, "roll"))
    p = [p[0] + l[0], p[1] + l[1], p[2]]
    if part in ("rightArm", "leftArm"):
        p = carry(pose, p)
    return place(pose, p)


def end(pose, part):
    """The hand or foot: the end of the limb's middle line."""
    return limb(pose, part, 0.0, 1.0, 0.0)


def head(pose, x, y, z):
    p = turn(x, y, z, _v(pose, "head", "pitch"), _v(pose, "head", "yaw"), _v(pose, "head", "roll"))
    return place(pose, carry(pose, p))


def torso(pose, x, y, z):
    p = [x, y, z]
    if y < 6.0:
        p = carry(pose, p)
    return place(pose, p)


def corners(pose):
    """Every corner of every box of the body: the torso, the head, each half of each limb."""
    out = []
    for sx in (-4.0, 4.0):
        for sz in (-2.0, 2.0):
            for y in (0.0, 6.0, 12.0):
                out.append(torso(pose, sx, y, sz))
            for y in (-8.0, 0.0):
                out.append(head(pose, sx, y, sz * 2.0))
    for part in LIMB:
        for lower in (False, True):
            a0, a1 = (0.5, 1.0) if lower else (0.0, 0.5)
            for dx in (-2.0, 2.0):
                for along in (a0, a1):
                    for dz in (-2.0, 2.0):
                        out.append(limb(pose, part, dx, along, dz, lower))
    return out


def lowest(pose):
    return min(c[1] for c in corners(pose))


def grounded(pose, anchor, spot=(0.0, 0.0), floor=0.0):
    """The pose moved (its body x, y, z replaced) so that its lowest point rests on the floor and the point anchor(pose) (a function
    of the pose giving a point in the player's frame) stands over spot (x, z)."""
    out = {k: dict(v) for k, v in pose.items()}
    body = out.setdefault("body", {})
    for c in ("x", "y", "z"):
        body[c] = 0.0
    a = anchor(out)
    # placed points take the body's x and z away (place): moving the body by (x, z) moves every point by (-x, -z)
    body["x"] = a[0] - spot[0]
    body["z"] = a[2] - spot[1]
    body["y"] = floor - lowest(out)
    return out

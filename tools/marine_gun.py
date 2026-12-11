#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""5.7.0: a Marine's gun in its hand (client/npc/SeaFighterRenderer: Model.aim and GunInHand, the same chain and numbers), rendered on
the slim player figure (tools/sword_view.py) from four sides: the Flintlock and the Marine Longarm lowered (the game's held-item arm, the
barrel tipped LOWERED_TILT forward of along the fist) and shouldered at three looks (the gun at the right fist on the look; a long gun's
left arm pointed from its shoulder at a point 1.2 px under the right fist, as the game's crossbow is held: a straight arm cannot reach a
rifle's fore-end).

Usage: python3 tools/marine_gun.py <out.png>
"""
import math
import os
import sys

import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import sword_rig as rig  # noqa: E402
import sword_view as sv  # noqa: E402

GUNS = {"flintlock": (np.array([0.0, -0.3, -2.8]), False), "longarm": (np.array([0.0, -0.36, -1.92]), True)}
SCALE = 0.7
GRIP = rig.ry(math.pi) @ rig.rx(math.pi / 2)
LOWERED_TILT = -55.0
FIST_R = np.array([-0.5, 8.5, 0.0])
FIST_L = np.array([0.5, 8.5, 0.0])
PIV_R = np.array([-5.0, 2.0, 0.0])
PIV_L = np.array([5.0, 2.0, 0.0])


def arm(piv, pitch, yaw):
    return rig.tr(*piv) @ rig.zyx(pitch, yaw, 0.0)


def reach(pitch, yaw, hp, hy):
    """Model.reach: the left arm pointed at 1.2 px under the right fist."""
    fist = rig.point(arm(PIV_R, pitch, yaw), FIST_R)
    under = rig.direction(rig.ry(hy) @ rig.rx(hp), np.array([0.0, 1.0, 0.0]))
    d = fist + under * 1.2 - PIV_L
    d = d / np.linalg.norm(d)
    a = -math.acos(max(-1.0, min(1.0, d[1])))
    s = math.sin(a)
    return a, math.atan2(d[0] / s, d[2] / s)


def shot(key, aimed, hp_deg=0.0, hy_deg=0.0):
    trig, two = GUNS[key]
    hp, hy = math.radians(hp_deg), math.radians(hy_deg)
    if not aimed:
        pitch, yaw = -math.pi / 10.0, 0.0
        finger = GRIP[:3, :3] @ (SCALE * trig)
        gun = arm(PIV_R, pitch, yaw) @ rig.tr(*FIST_R) @ rig.tr(*finger) @ rig.rx(math.radians(LOWERED_TILT)) @ GRIP @ rig.sc(SCALE) \
            @ rig.tr(*(-trig))
        return {"rightArm": {"pitch": math.degrees(pitch)}}, gun
    pitch = -math.pi / 2 + hp + (0.1 if two else 0.0)
    yaw = hy + (-0.3 if two else -0.1)
    q = {"rightArm": {"pitch": math.degrees(pitch), "yaw": math.degrees(yaw)}}
    if two:
        lp, ly = reach(pitch, yaw, hp, hy)
        q["leftArm"] = {"pitch": math.degrees(lp), "yaw": math.degrees(ly)}
    fist = rig.point(arm(PIV_R, pitch, yaw), FIST_R)
    gun = rig.tr(*fist) @ rig.ry(hy) @ rig.rx(hp) @ rig.rz(math.pi) @ rig.sc(SCALE) @ rig.tr(*(-trig))
    return q, gun


def main():
    from PIL import Image, ImageDraw
    out = sys.argv[1]
    shots = [("Flintlock lowered", "flintlock", False, 0), ("Flintlock shouldered", "flintlock", True, 0),
             ("Flintlock shouldered, looking up 30", "flintlock", True, -30), ("Longarm lowered", "longarm", False, 0),
             ("Longarm shouldered", "longarm", True, 0), ("Longarm shouldered, looking down 25", "longarm", True, 25)]
    w, h = 300, 320
    views = (35, 90, 0, 215)
    img = Image.new("RGB", (w * len(views), (h + 18) * len(shots)), (236, 234, 228))
    d = ImageDraw.Draw(img)
    for r, (label, key, aimed, hp) in enumerate(shots):
        q, gun = shot(key, aimed, hp)
        d.text((4, r * (h + 18) + 3), label, fill=(20, 20, 20))
        for c, yaw in enumerate(views):
            cam = sv.Camera(yaw, 10.0, 130.0, w / 2, h * 0.93)
            cv = sv.Canvas(w, h)
            sv.draw_figure(cv, cam, q, arm="slim")
            sv.draw_katana(cv, cam, key, rig.layer_to_entity({}) @ gun)
            img.paste(cv.image(), (c * w, r * (h + 18) + 18))
    img.save(out)
    print("saved", out)


if __name__ == "__main__":
    main()

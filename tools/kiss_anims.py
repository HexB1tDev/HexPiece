#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The kisses and the embrace of the romance (npc/Gesture, server/RomanceActs): both bodies posed together, so that lips, hands and arms
meet. The player's half is written as clips (src/main/resources/assets/hexhaki/player_animation/kiss_<name>.json, the whole body: these are
scenes, not attacks), the partner's as a table for npc/GesturePose (src/main/java/com/hexhaki/piece/npc/KissTable.java: an NPC has no
elbows and no knees, so its limbs stay straight). Each is posed twice, for a partner of a man's size and of a woman's (npc/Stature), and
each has clips of the player's of its own: kiss_<name>.json and kiss_<name>_her.json.

The two stand FACE blocks apart, facing one another: the player at the origin facing -z, the partner at -z facing back. Every pose is
authored in each one's own frame; meet() moves the partner's body until the two named spots touch, hand() reaches an arm to a place on
the other one.

Usage: python3 tools/kiss_anims.py [--sheet out.png [NAME ...]] [--ticks out.png NAME TICK,TICK,... [him]] [--lint]
"""
import concurrent.futures
import json
import math
import os
import re
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import numpy as np  # noqa: E402
import anim  # noqa: E402
import style_rig  # noqa: E402
import sword_rig as rig  # noqa: E402
from notice import JAVA_HEADER  # noqa: E402
from style_anims import OUT, PARTS, arm, leg, mirror, p  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
JAVA = os.path.join(ROOT, "src/main/java/com/hexhaki/piece/npc/KissTable.java")

# how big an NPC is drawn (npc/Stature)
STATURE = {k: float(v) for k, v in re.findall(r"float (\w+) = ([\d.]+)F;", open(os.path.join(ROOT, "src/main/java/com/hexhaki/piece/npc/Stature.java"),
                                                                              encoding="utf-8").read())}
HIS_SIZE = {"tall": STATURE["MAN"], "wide": STATURE["MAN"]}
HER_SIZE = {"tall": STATURE["WOMAN"], "wide": STATURE["WOMAN"] * STATURE["SLENDER"]}
# whether the partner being posed is a woman (scenes)
her = False

# how far apart the two stand (blocks): server/RomanceActs brings the partner here
FACE = 0.62
# the partner's frame in the player's: turned about, FACE ahead
THEIRS = np.array([[-1, 0, 0, 0], [0, 1, 0, 0], [0, 0, -1, -FACE], [0, 0, 0, 1]], float)
MINE = np.eye(4)

# which way the player's right is
RIGHT = 1.0 if (rig.layer_to_entity({}) @ np.array([rig.ARM_PIVOT["rightArm"][0], 0.0, 0.0, 1.0]))[0] > 0 else -1.0

# spots on a head (model px in the head's own frame, -z its face, -x its right side)
MOUTH = (0.0, -2.0, -4.0)
BROW = (0.0, -6.6, -4.0)
RIGHT_CHEEK = (-4.0, -2.6, -1.6)
LEFT_CHEEK = (4.0, -2.6, -1.6)


def copy(q):
    return {k: dict(v) for k, v in q.items()}


def head_point(q, spot):
    m = rig.layer_to_entity(q) @ rig.part_matrix(q, "head", (0, 0, 0))
    return np.array(rig.point(m, spot))


def torso_point(q, spot):
    m = rig.layer_to_entity(q) @ rig.part_matrix(q, "torso", (0, 0, 0))
    return np.array(rig.point(m, spot))


def fist(q, side):
    m = rig.layer_to_entity(q) @ rig.fist_frame(q, side)
    return np.array(rig.point(m, (0, 0, 0)))


def seen(point, frame):
    """A point of one's own frame in the player's."""
    return (frame @ np.append(point, 1.0))[:3]


def own(point, frame):
    """A point of the player's frame in one's own."""
    return (np.linalg.inv(frame) @ np.append(point, 1.0))[:3]


def grounded(q, up=0.0):
    """The pose with its lowest point {up} blocks off the ground."""
    q = copy(q)
    body = q.setdefault("body", {})
    low = min(c[1] for _, box in rig.boxes(q) for c in box)
    body["y"] = body.get("y", 0.0) + up - low
    return q


def meet(player, partner, mine=MOUTH, theirs=MOUTH, gap=0.012, rise=0.0):
    """The partner's body moved along the ground (and up by {rise} at most) until its spot is on the player's, {gap} blocks short."""
    a = head_point(player, mine)
    b = seen(head_point(partner, theirs), THEIRS)
    way = own(a, THEIRS) - own(b, THEIRS)
    q = copy(partner)
    body = q.setdefault("body", {})
    body["x"] = body.get("x", 0.0) + way[0]
    body["z"] = body.get("z", 0.0) + way[2] + gap
    body["y"] = body.get("y", 0.0) + max(-rise, min(rise, way[1]))
    return q


def hand(q, side, target, frame, stiff=0.004):
    """{side}'s hand on {target} (the player's frame), the arm near the one the pose already has; an NPC's arm stays straight."""
    part = side + "Arm"
    goal = own(np.asarray(target, float), frame)
    straight = frame is THEIRS
    seed = q.get(part, {})
    x0 = [seed.get("pitch", 0.0), seed.get("yaw", 0.0), seed.get("roll", 0.0)] + ([] if straight else [seed.get("bend", 0.0)])

    def posed(v):
        out = copy(q)
        out[part] = {"pitch": v[0], "yaw": v[1], "roll": v[2], "bend": 0.0 if straight else v[3]}
        return out

    def cost(v):
        d = fist(posed(v), side) - goal
        c = float(d @ d) * 256.0 + stiff * sum((a - b) ** 2 for a, b in zip(v, x0)) / 10.0
        if not straight:
            c += 0.05 * max(0.0, v[3] - 0.0) ** 2 + 0.05 * max(0.0, -135.0 - v[3]) ** 2
        return c

    v = np.array(x0, float)
    best = cost(v)
    step = 16.0
    while step > 0.05:
        moved = False
        for i in range(len(v)):
            for s in (step, -step):
                w = v.copy()
                w[i] += s
                c = cost(w)
                if c < best - 1e-9:
                    v, best, moved = w, c, True
        if not moved:
            step *= 0.5
    return posed(v)


def stooped(make, they, mine, theirs, rise=0.0, most=60.0):
    """{make}(how far the player bends down) with the player's spot as high as theirs, which may come up {rise} blocks itself."""
    want = head_point(they, theirs)[1] + rise
    low, high = 0.0, most
    if head_point(make(0.0), mine)[1] <= want:
        return make(0.0)
    for _ in range(24):
        mid = 0.5 * (low + high)
        if head_point(make(mid), mine)[1] > want:
            low = mid
        else:
            high = mid
    return make(high)


def of(q, spot, frame):
    """A spot of a chest (model px: y 0 the neck, 12 the hips, z 2 the back) in the player's frame."""
    return seen(torso_point(q, spot), frame)


# -------------------------------------------------------------------------------------------------------------------------- the poses

# up on the toes for a kiss, at most (blocks): a woman's, who has the player bend down to her
def toes():
    return 0.035 if her else 0.09


STAND = p(rightArm=arm(0, 0, 4, -4), leftArm=arm(0, 0, -4, -4), rightLeg=leg(0, 1, 2), leftLeg=leg(0, -1, 2))
BY = p(rightArm=arm(0, 0, 3), leftArm=arm(0, 0, -3), rightLeg=leg(0, 1), leftLeg=leg(0, -1))


def lips(sway=0.0, pop=0.0, near=1.0, long=0.0):
    """Lips on lips: the player's arms round their waist, theirs round the player's neck, the heads tipped to opposite sides."""
    lean = 5.0 + 2.5 * long

    def bent(down):
        return grounded(p(STAND, body={"pitch": -lean * 0.4, "bend": lean + down, "roll": 1.6 * sway},
                          head={"pitch": -9 - lean * 0.4 - 0.35 * down, "roll": 13 + 2 * sway, "yaw": 3},
                          rightArm=arm(-50, -20, 14, -42), leftArm=arm(-46, 18, -16, -46), rightLeg=leg(-9, 3, 6), leftLeg=leg(8, -3, 3)))

    they = p(THEM, body={"pitch": -lean, "roll": -1.6 * sway}, head={"pitch": -8 + lean * 0.3 - (12 if her else 0), "roll": 13 + 2 * sway, "yaw": 3},
             rightArm=arm(-112, -8, 0), leftArm=arm(-115, 8, 0), rightLeg=leg(-lean * 0.7, 1), leftLeg=leg(-lean * 0.7 + 52 * pop, -2))
    they = grounded(they, 0.0)
    you = stooped(bent, they, MOUTH, MOUTH, toes()) if her else bent(0.0)
    they = meet(you, they, gap=0.012 + 0.16 * (1.0 - near), rise=toes())
    you = hand(you, "right", of(they, (4.6, 8.6, 1.6), THEIRS), MINE)
    you = hand(you, "left", of(they, (-3.6, 5.4, 2.6), THEIRS), MINE)
    they = hand(they, "right", of(you, (5.4, -0.6, 2.5), MINE), THEIRS)
    they = hand(they, "left", of(you, (-5.4, -0.6, 2.5), MINE), THEIRS)
    return you, they


def deeper(side=1.0, lean=0.0, pop=1.0, near=1.0, hair=1.0, sway=0.0):
    """A kiss held longer: the heads tipped to {side} (1, -1; 0 on their way across), {lean} how far the player bends them back (below 0
    they bend the player back), {hair} the player's hand up at the side of their head (0: round their back), {pop} their foot up behind."""
    back = max(0.0, lean)
    over = max(0.0, -lean)

    def bent(down):
        return grounded(p(STAND, body={"pitch": -7 * back + 13 * over - 2, "bend": 7 + 17 * back - 9 * over + down, "roll": 2.2 * sway},
                          head={"pitch": -10 + 5 * back - 9 * over - 0.35 * down, "roll": 14 * side + 2 * sway, "yaw": 4 * side},
                          rightArm=arm(-70, -18, 12, -40), leftArm=arm(-52, 16, -14, -44), rightLeg=leg(-10 - 14 * back + 6 * over, 4 + 11 * back, 10 + 24 * back),
                          leftLeg=leg(10 + 12 * back - 4 * over, -4, 4 + 10 * back + 10 * over)))

    they = p(THEM, body={"pitch": 36 * back - 13 * over - 5, "roll": -2.2 * sway}, head={"pitch": -8 - 10 * back + 4 * over - (12 if her else 0) * (1.0 - back), "roll": 14 * side + 2 * sway,
             "yaw": 4 * side}, rightArm=arm(-112, -8, 0), leftArm=arm(-115, 8, 0), rightLeg=leg(14 * back - 8 * over - 4, 1), leftLeg=leg(4 * back - 8 * over - 4 + 50 * pop * (1.0 - min(1.0, back * 1.6)), -2 + 5 * back))
    they = grounded(they, 0.0)
    you = stooped(bent, they, MOUTH, MOUTH, toes())
    they = meet(you, they, gap=0.012 + 0.16 * (1.0 - near), rise=toes())
    up = seen(head_point(they, (4.9, -3.2, 1.0)), THEIRS)
    round_ = np.asarray(of(they, (4.4, 6.0, 2.4), THEIRS))
    you = hand(you, "right", round_ + (up - round_) * hair, MINE)
    you = hand(you, "left", of(they, (-3.4, 9.0, 2.7), THEIRS), MINE)
    neck = [np.asarray(of(you, (5.4 * s, -0.6, 2.5), MINE)) for s in (1, -1)]
    head = [np.asarray(head_point(you, (4.9 * s, -3.0, 1.2))) for s in (1, -1)]
    held = min(1.0, over * 3.0)
    they = hand(they, "right", neck[0] + (head[0] - neck[0]) * held, THEIRS)
    they = hand(they, "left", neck[1] + (head[1] - neck[1]) * held, THEIRS)
    return you, they


def swept(up=1.0, near=1.0, kick=1.0, sway=0.0):
    """Lifted off the ground in the middle of a kiss, the feet swung up behind."""
    you, they = lift(up, near, kick)
    for q, s in ((you, 1.0), (they, -1.0)):
        q["body"]["roll"] = q["body"].get("roll", 0.0) + 2.0 * sway * s
        q["head"]["roll"] = 12.0 + 2.0 * sway
    they = meet(you, they, MOUTH, MOUTH, 0.012 + 0.16 * (1.0 - near), 0.16)
    you = hand(you, "right", of(they, (3.4, 10.4, 2.8), THEIRS), MINE)
    you = hand(you, "left", of(they, (-3.4, 9.0, 2.8), THEIRS), MINE)
    they = hand(they, "right", of(you, (5.4, -0.8, 2.4), MINE), THEIRS)
    they = hand(they, "left", of(you, (-5.4, -0.8, 2.4), MINE), THEIRS)
    return you, they


def longer():
    """What a kiss on the lips grows into, held on past its first round (74 ticks): drawn closer, a hand in the hair, the heads changing
    sides; and from 134 on, round and round: bent back, up again, the player bent back, lifted off the feet."""
    wild = deeper(1.0, 0.34, 0.9, hair=0.0)
    return [(84, "inoutsine", deeper(1.0, 0.04, 0.8)), (95, "inoutsine", deeper(1.0, 0.1, 1.0, sway=0.7)), (101, "inoutsine", deeper(0.0, 0.04, 0.5, 0.9)),
            (108, "outsine", deeper(-1.0, 0.1, 0.8)), (120, "inoutsine", deeper(-1.0, 0.18, 1.0, sway=-0.7)), (127, "inoutsine", deeper(0.0, 0.1, 0.5, 0.9, 0.5)),
            (134, "outsine", wild), (146, "inoutsine", deeper(1.0, 0.95, 0.8, hair=0.0)), (159, "inoutsine", deeper(1.0, 0.85, 0.8, hair=0.0, sway=1.0)),
            (168, "inoutsine", deeper(0.0, 0.06, 0.4, 0.9)), (175, "outsine", deeper(-1.0, -0.3, 0.8, hair=0.6)), (187, "inoutsine", deeper(-1.0, -0.5, 1.0, hair=0.3, sway=-0.7)),
            (194, "inoutsine", deeper(0.0, -0.05, 0.4, 0.9, 0.0)), (203, "outsine", swept(0.7, 1.0, 0.7)), (214, "inoutsine", swept(0.85, 1.0, 1.0, 1.0)),
            (225, "inoutsine", swept(0.35, 1.0, 0.5)), (234, "inoutsine", wild)]


def cheek(touch=1.0):
    """Their lips on the player's right cheek: up on the toes, a hand on the player's shoulder; the player turns the cheek to them."""
    def bent(down):
        return grounded(p(STAND, body={"pitch": 0, "bend": 3 + down, "roll": -3}, head={"pitch": 2 - 0.3 * down, "yaw": 20, "roll": -9},
                          rightArm=arm(-30, -16, 10, -40), leftArm=arm(4, 0, -6, -12), rightLeg=leg(-3, 3, 4), leftLeg=leg(4, -3, 4)))

    they = p(THEM, body={"pitch": -9, "yaw": -24}, head={"pitch": -14, "roll": 9, "yaw": -14}, rightArm=arm(-88, 0, 0), leftArm=arm(24, 0, 10),
             rightLeg=leg(-9, 1), leftLeg=leg(22, -2))
    they = grounded(they, 0.0 if her else 0.05)
    you = stooped(bent, they, RIGHT_CHEEK, MOUTH, toes()) if her else bent(0.0)
    they = meet(you, they, RIGHT_CHEEK, MOUTH, 0.012 + 0.2 * (1.0 - touch), toes())
    you = hand(you, "right", of(they, (4.0, 9.0, 1.5), THEIRS), MINE)
    they = hand(they, "right", of(you, (5.0, -0.4, 0.0), MINE), THEIRS)
    return you, they


def brow(touch=1.0):
    """The player's lips on their brow: their face between the player's hands, their arms round the player's waist."""
    you = p(STAND, body={"pitch": -3, "bend": 6}, head={"pitch": 8}, rightArm=arm(-92, -16, 4, -36), leftArm=arm(-92, 16, -4, -36),
            rightLeg=leg(-8, 3, 6), leftLeg=leg(9, -3, 3))
    you = grounded(you, 0.045)
    they = p(THEM, body={"pitch": -7}, head={"pitch": 15}, rightArm=arm(-58, -14, 0), leftArm=arm(-58, 14, 0), rightLeg=leg(-7, 2), leftLeg=leg(-7, -2))
    they = grounded(they)
    if her:
        # her brow as high as the player's lips: her head bowed or lifted to it
        they["head"]["pitch"] = min(range(-24, 34), key=lambda v: abs(head_point(p(they, head={"pitch": v}), BROW)[1] - head_point(you, MOUTH)[1]))
    they = meet(you, they, MOUTH, BROW, 0.012 + 0.16 * (1.0 - touch), 0.02 if her else 0.0)
    you = hand(you, "right", seen(head_point(they, (5.4, -1.0, 0.4)), THEIRS), MINE)
    you = hand(you, "left", seen(head_point(they, (-5.4, -1.0, 0.4)), THEIRS), MINE)
    they = hand(they, "right", of(you, (5.8, 9.0, 1.5), MINE), THEIRS)
    they = hand(they, "left", of(you, (-5.8, 9.0, 1.5), MINE), THEIRS)
    return you, they


def reach(q, part, target, pole):
    """tools/nika_wake_anims.py's: a foot on a place of the ground (model units, y down, the ground at 24)."""
    from nika_wake_anims import reach as solve
    return solve(q, part, target, pole)


def fingers(q, side):
    """The end of a straight arm's hand, a little toward its back (the frame of its own)."""
    part = side + "Arm"
    m = rig.layer_to_entity(q) @ rig.part_matrix(q, part, rig.ARM_PIVOT[part])
    return np.array(rig.point(m, (1.0 if side == "left" else -1.0, 10.0, -0.6)))


def knelt(bow=0.0, up=0.0):
    """The player down on the left knee, their hand in the player's right one, the player's lips brought down to it by {bow}, the eyes
    lifted to them by {up}."""
    def down(lean):
        you = p(body={"pitch": -4 - 3 * lean, "bend": 5 + 13 * lean, "y": -0.36}, head={"pitch": -16 * up + 5 * lean},
                rightArm=arm(-70, 0, 6, -40), leftArm=arm(-22, -10, -8, -52))
        you = reach(you, "rightLeg", (-2.6, 23.4, -6.6), (0.0, 0.0, -1.0))
        you = reach(you, "leftLeg", (2.4, 22.4, 8.2), (0.0, 0.6, -1.0))
        return grounded(you)

    # their hand held out level with the lips of a bowed head, just before them
    lips = head_point(down(1.0), MOUTH)
    they = None
    for pitch in range(-100, -40):
        q = grounded(p(THEM, body={"pitch": 2}, head={"pitch": 17, "roll": -8 * up}, leftArm=arm(pitch, 12, 0), rightArm=arm(-98, -52, 0),
                       rightLeg=leg(3, 1), leftLeg=leg(-2, -2)))
        if they is None or abs(fingers(q, "left")[1] - lips[1]) < abs(fingers(they, "left")[1] - lips[1]):
            they = q
    way = own(lips, THEIRS) - fingers(they, "left")
    they["body"]["x"] = they["body"].get("x", 0.0) + way[0]
    they["body"]["z"] = they["body"].get("z", 0.0) + way[2] + 0.015
    you = down(bow)
    you = hand(you, "right", seen(fist(they, "left"), THEIRS) + np.array([0.0, -0.13, 0.03]), MINE)
    return you, they


def dip(down=1.0, touch=1.0):
    """The partner laid back over the player's arm, one leg up, the player leaning over them."""
    you = p(STAND, body={"pitch": -15 * down, "bend": 6 + 22 * down, "z": -0.02}, head={"pitch": -4 + 12 * down, "roll": 10, "yaw": 0},
            rightArm=arm(-60, -14, 8, -30), leftArm=arm(-66, 14, -8, -30), rightLeg=leg(-26 * down - 6, 5, 44 * down), leftLeg=leg(24 * down + 6, -5, 12 * down))
    you = grounded(you)
    they = p(THEM, body={"pitch": 46 * down - 4, "y": 0.0}, head={"pitch": -12 * down - 6, "roll": 10}, rightArm=arm(-126, -6, 0), leftArm=arm(-118, 10, 0),
             rightLeg=leg(18 * down, 2), leftLeg=leg(-46 * down, -3))
    they = grounded(they)
    they = meet(you, they, MOUTH, MOUTH, 0.012 + 0.16 * (1.0 - touch), 0.3)
    you = hand(you, "right", of(they, (4.4, 7.4, 2.6), THEIRS), MINE)
    you = hand(you, "left", of(they, (-3.8, 2.4, 2.8), THEIRS), MINE)
    they = hand(they, "right", of(you, (5.4, -0.4, 2.2), MINE), THEIRS)
    they = hand(they, "left", of(you, (-5.4, -0.4, 2.2), MINE), THEIRS)
    return you, they


def lift(up=1.0, touch=1.0, kick=1.0, turn=0.0):
    """The partner held up off the ground in the player's arms, their legs swung back, looking down at the player."""
    you = p(STAND, body={"pitch": 4 * up, "bend": -3}, head={"pitch": -26 * up - 6, "roll": 6}, rightArm=arm(-74, -14, 8, -40), leftArm=arm(-74, 14, -8, -40),
            rightLeg=leg(-6, 5, 8), leftLeg=leg(4, -5, 4))
    you = grounded(you)
    they = p(THEM, body={"pitch": -12 * up, "y": (0.48 if her else 0.36) * up}, head={"pitch": 22 * up - 4, "roll": 6}, rightArm=arm(-80, -8, 0), leftArm=arm(-80, 8, 0),
             rightLeg=leg(24 * kick, 2), leftLeg=leg(38 * kick, -2))
    they = meet(you, they, MOUTH, MOUTH, 0.012 + 0.16 * (1.0 - touch), 0.16)
    you = hand(you, "right", of(they, (3.4, 10.4, 2.8), THEIRS), MINE)
    you = hand(you, "left", of(they, (-3.4, 9.0, 2.8), THEIRS), MINE)
    they = hand(they, "right", of(you, (5.4, -0.8, 2.4), MINE), THEIRS)
    they = hand(they, "left", of(you, (-5.4, -0.8, 2.4), MINE), THEIRS)
    return you, they


def hug(sway=0.0):
    """Chest to chest, each one's chin over the other's right shoulder."""
    you = p(STAND, body={"pitch": -2, "bend": 5, "roll": 2.4 * sway}, head={"pitch": 6, "roll": -13, "yaw": -8}, rightArm=arm(-62, -20, 8, -40),
            leftArm=arm(-58, 20, -10, -44), rightLeg=leg(-5, 3, 4), leftLeg=leg(5, -3, 3))
    you = grounded(you)
    they = p(THEM, body={"pitch": -5, "roll": -2.4 * sway}, head={"pitch": 6, "roll": -13, "yaw": -8}, rightArm=arm(-104, -14, 0), leftArm=arm(-70, 16, 0),
             rightLeg=leg(-5, 1), leftLeg=leg(-5, -1))
    they = grounded(they)
    they["body"]["z"] = they["body"].get("z", 0.0) - (FACE - (0.34 if her else 0.36))
    they["body"]["x"] = they["body"].get("x", 0.0) + 0.2
    you = hand(you, "right", of(they, (3.0, 8.0, 3.2), THEIRS), MINE)
    you = hand(you, "left", of(they, (-3.0, 4.6, 3.4), THEIRS), MINE)
    they = hand(they, "right", of(you, (3.6, 0.6, 3.4), MINE), THEIRS)
    they = hand(they, "left", of(you, (-4.6, 7.0, 3.2), MINE), THEIRS)
    return you, they


def brows(near=1.0):
    """After a kiss: brow to brow, the arms still round one another."""
    you, they = lips()
    you["head"] = {"pitch": 9.0, "roll": 0.0, "yaw": 0.0}
    they["head"] = {"pitch": 9.0, "roll": 0.0, "yaw": 0.0}
    return you, meet(you, they, BROW, BROW, 0.012 + 0.12 * (1.0 - near))


def stepping(side):
    """The step they take to one another."""
    s = 1.0 if side else -1.0
    return (p(STAND, body={"bend": 2}, rightLeg=leg(-6 * s, 1, 8), leftLeg=leg(6 * s, -1, 8), rightArm=arm(-16, 0, 8, -20), leftArm=arm(-16, 0, -8, -20)),
            p(THEM, body={"y": 0.02}, rightLeg=leg(16 * s, 1), leftLeg=leg(-16 * s, -1), rightArm=arm(-30, 0, 12), leftArm=arm(-30, 0, -12)))


def glad(bounce=0.0, tip=1.0):
    """Kissed: their hands clasped at the chest, up on the toes; the player easy again."""
    you = p(STAND, head={"pitch": 3, "roll": -5 * tip}, body={"bend": -2})
    they = p(THEM, body={"y": 0.13 * bounce, "z": 0.12}, head={"roll": 12 * tip, "pitch": -2}, rightArm=arm(-60, -26, -22), leftArm=arm(-60, 26, 22))
    return you, they


def opened():
    """On the way to the clasp: the arms down in front, clear of the chest."""
    you = p(STAND, body={"bend": 1}, rightArm=arm(-18, 0, 12, -24), leftArm=arm(-18, 0, -12, -24))
    they = p(THEM, body={"z": 0.1}, head={"pitch": 2, "roll": 5}, rightArm=arm(-58, 0, 6), leftArm=arm(-58, 0, -6))
    return you, they


def touched():
    """Kissed on the cheek: the player's hand comes up to it; they stand back with their hands behind them, swaying."""
    you = p(STAND, head={"pitch": 4, "yaw": 4, "roll": 6}, body={"bend": 1}, rightArm=arm(-112, 14, 10, -96))
    you = hand(you, "right", head_point(you, (-5.6, -1.6, -1.2)), MINE)
    they = p(THEM, body={"z": 0.2, "roll": 3}, head={"pitch": 6, "roll": 12}, rightArm=arm(30, 0, -12), leftArm=arm(30, 0, 12))
    return you, they


def wary(press=0.0, turn=0.0):
    """Leaned in on, and not having it: they bend back from it with wide eyes, both palms on the player's chest ({press}: the arms straightening),
    the face turned aside by {turn}."""
    you = p(STAND, body={"pitch": -2 + 4 * press, "bend": 7 - 4 * press, "z": 0.05 * press}, head={"pitch": -7 + 5 * press, "roll": 11 * (1.0 - press), "yaw": 2},
            rightArm=arm(-46, -14, 14, -40), leftArm=arm(-42, 14, -16, -44), rightLeg=leg(-8, 3, 6), leftLeg=leg(8, -3, 3))
    they = p(THEM, body={"pitch": 9 - 7 * press}, head={"pitch": 3 - (9 if her else 0), "yaw": 30 * turn, "roll": -7 * turn}, rightArm=arm(-70, -10, 0), leftArm=arm(-70, 10, 0),
             rightLeg=leg(12, 1), leftLeg=leg(-8 - 6 * press, -2))
    you, they = grounded(you), back(grounded(they), 0.1 + 0.05 * press)
    they = hand(they, "right", of(you, (3.0, 3.6, -2.6), MINE), THEIRS)
    they = hand(they, "left", of(you, (-3.0, 3.6, -2.6), MINE), THEIRS)
    return you, they


def thrust(far=1.0, flail=1.0):
    """Shoved off: their arms straight out with the whole body behind them, the player thrown back a step, the arms flying."""
    you = p(STAND, body={"pitch": 15 * flail, "bend": 9 * flail, "z": 0.36 * far}, head={"pitch": 20 * flail - 4, "roll": -6 * flail},
            rightArm=arm(-64 * flail - 6, 16, 34 * flail, -24), leftArm=arm(-78 * flail - 6, -16, -30 * flail, -18),
            rightLeg=leg(32 * flail, 4, 10), leftLeg=leg(-34 * flail, -4, 14 * flail))
    they = p(THEM, body={"pitch": -11 * flail, "z": 0.06}, head={"pitch": 2, "roll": 4}, rightArm=arm(-90, -7, 0), leftArm=arm(-90, 7, 0),
             rightLeg=leg(20 * flail, 2), leftLeg=leg(-18 * flail, -2))
    return grounded(you), grounded(they)


def staggers(side=1.0, far=1.0):
    """The player catching their feet again, a step this way and that."""
    you = p(STAND, body={"pitch": -3, "bend": 8, "z": 0.36 * far, "roll": 4 * side}, head={"pitch": 2, "roll": -5 * side},
            rightArm=arm(-22, 8, 26 + 8 * side, -30), leftArm=arm(-22, -8, -26 + 8 * side, -30), rightLeg=leg(14 * side, 4, 12), leftLeg=leg(-14 * side, -4, 12))
    return grounded(you), cross()[1]


def cross(away=1.0, stamp=0.0):
    """Their arms folded, the chin up, turned half away; the player with both hands raised, the palms out: all right, all right."""
    you = p(STAND, body={"pitch": -4 - 2 * stamp, "bend": 3, "z": 0.34}, head={"pitch": 8 + 5 * stamp, "roll": -6 + 9 * stamp}, rightArm=arm(-34 - 7 * stamp, 6, 24, -92), leftArm=arm(-34 - 7 * stamp, -6, -24, -92),
            rightLeg=leg(6, 4, 5), leftLeg=leg(-5, -3, 5))
    you = grounded(you)
    they = p(THEM, body={"yaw": 30 * away, "pitch": 3, "z": 0.08}, head={"pitch": -9, "yaw": -24 * away, "roll": 5}, rightArm=arm(-54, -40, 0), leftArm=arm(-62, 40, 0),
             rightLeg=leg(-4 - 12 * stamp, 3), leftLeg=leg(4, -4))
    return you, grounded(they)


def swung(way, struck=0.0, back_=1.0):
    """A slap: {way} 1 the arm flung out behind for it, 0 the palm on the player's left cheek, -1 past it; {struck}: the player's head thrown round by it."""
    wound = max(0.0, way)
    past = max(0.0, -way)
    you = p(STAND, body={"pitch": -2 + 2 * struck, "bend": 7 - 2 * struck, "yaw": -24 * struck, "roll": 10 * struck, "z": 0.14 * struck},
            head={"pitch": -7 + 15 * struck, "roll": 11 - 2 * struck, "yaw": 2 + 58 * struck},
            rightArm=arm(-46 + 26 * struck, -14 + 10 * struck, 14 + 20 * struck, -40), leftArm=arm(-42 + 10 * struck, 14, -16 - 24 * struck, -44),
            rightLeg=leg(-8 + 30 * struck, 3 + 5 * struck, 6 + 10 * struck), leftLeg=leg(8 - 26 * struck, -3, 3 + 12 * struck))
    you = grounded(you)
    they = p(THEM, body={"yaw": 30 * past - 34 * wound, "pitch": 7 * wound - 8 * past}, head={"yaw": 30 * past - 30 * wound, "pitch": 3 - (9 if her else 0)},
             rightArm=arm(-100 - 12 * past, 74 * wound - 38 * past, 0), leftArm=arm(-24 * back_, 0, -22 - 20 * past), rightLeg=leg(12 * wound - 10 * past, 2), leftLeg=leg(-10 * wound + 12 * past, -2))
    they = back(grounded(they), 0.14)
    if way == 0.0:
        they = hand(they, "right", head_point(you, LEFT_CHEEK), THEIRS)
    return you, they


def smarts(scold=0.0):
    """Slapped: the player's hand on the cheek, the head still turned; they shake a finger at the player, the other fist at the hip."""
    you = p(STAND, body={"bend": 7, "yaw": -10, "z": 0.1}, head={"pitch": 9, "yaw": -9, "roll": 10}, leftArm=arm(-104, -14, -10, -84), rightArm=arm(4, 0, 8, -14), rightLeg=leg(5, 4, 6), leftLeg=leg(-4, -3, 6))
    you = grounded(you)
    you = hand(you, "left", head_point(you, (6.2, -3.6, -3.0)), MINE)
    they = p(THEM, body={"pitch": -7, "z": 0.16}, head={"pitch": 4 - (8 if her else 0), "roll": 7 * scold}, rightArm=arm(-82 + 15 * scold, -10, 0), leftArm=arm(24, 0, -34), rightLeg=leg(-6, 2), leftLeg=leg(7, -3))
    return you, grounded(they)


def turned(pair, degrees):
    """Both turned about the player's own middle by {degrees} (to the left), as one."""
    you, they = copy(pair[0]), copy(pair[1])
    you.setdefault("body", {})["yaw"] = you.get("body", {}).get("yaw", 0.0) + degrees
    body = they.setdefault("body", {})
    # their place in the player's frame, swung round it
    at = seen(np.array([body.get("x", 0.0), 0.0, body.get("z", 0.0)]), THEIRS)
    a = math.radians(degrees)
    swung = np.array([at[0] * math.cos(a) + at[2] * math.sin(a), 0.0, -at[0] * math.sin(a) + at[2] * math.cos(a)])
    mine = own(swung, THEIRS)
    body["x"], body["z"] = float(mine[0]), float(mine[2])
    body["yaw"] = body.get("yaw", 0.0) + degrees
    return you, they


def spun():
    """The lift: picked up, carried twice round, kissed, set down."""
    beats = [(0, "linear", (STAND, THEM)), (4, "inoutsine", stepping(True)), (8, "insine", lift(0.0, 0.2, 0.1)), (14, "outsine", lift(1.0, 0.0))]
    held = lift(1.0, 0.0)
    # a beat every eighth of a turn, so their place stays on the circle
    for i in range(1, 17):
        t = 14 + i * 2
        beats.append((t, "linear", turned(held, 45 * i)))
    end = 46
    beats += [(end + 4, "inoutsine", turned(lift(1.0, 1.0), 720)), (end + 20, "inoutsine", turned(lift(0.96, 1.0, 0.8), 720)),
              (end + 25, "insine", turned(lift(0.0, 0.3, 0.0), 720)), (end + 31, "inoutsine", turned(opened(), 720)),
              (end + 36, "outsine", turned(glad(1.0), 720)), (end + 40, "insine", turned(glad(), 720)), (end + 46, "inoutsine", turned(glad(0.0, 0.5), 720))]
    return beats


# ---------------------------------------------------------------------------------------------------- hand in hand, and what comes of it

# how much farther than FACE they stand while they only hold hands (blocks)
OFF = 0.13
NOSE = (0.0, -3.4, -4.0)
LEFT_EAR = (4.0, -4.0, 0.0)


def back(q, z, x=0.0):
    """{q} moved {z} blocks away from the player ({x} to its own left)."""
    q = copy(q)
    body = q.setdefault("body", {})
    body["z"] = body.get("z", 0.0) + z
    body["x"] = body.get("x", 0.0) + x
    return q


def easy(sway=0.0, nod=0.0):
    """The player as they stand hand in hand: at ease, the elbows down by the sides, the eyes on the partner."""
    return p(STAND, body={"roll": 1.8 * sway, "bend": 2}, head={"pitch": (8 if her else 1) + nod, "roll": -5 * sway, "yaw": 2 * sway},
             rightArm=arm(-14, 6, 8, -46), leftArm=arm(-14, -6, -8, -46), rightLeg=leg(-3, 3, 5), leftLeg=leg(4, -3, 4))


def fond(sway=0.0, nod=0.0):
    """The partner as they stand hand in hand: the arms down before them, looking up at the player."""
    return p(THEM, body={"roll": -1.8 * sway, "pitch": -2}, head={"pitch": (-9 if her else -1) + nod, "roll": -6 * sway, "yaw": 2 * sway},
             rightArm=arm(-34, 0, 2), leftArm=arm(-34, 0, -2), rightLeg=leg(1, 1), leftLeg=leg(-3, -1))


def clasped(you, they, right=True, left=True):
    """The player's hands on the partner's: theirs are where their straight arms have them."""
    if right:
        you = hand(you, "right", seen(fist(they, "left"), THEIRS) + np.array([0.0, 0.0, 0.03]), MINE)
    if left:
        you = hand(you, "left", seen(fist(they, "right"), THEIRS) + np.array([0.0, 0.0, 0.03]), MINE)
    return you


def hold(sway=0.0, swing=0.0, nod=0.0):
    """Hand in hand, face to face, swaying; {swing} takes the hands out to one side and back."""
    you, they = grounded(easy(sway, nod)), back(grounded(fond(sway, -nod)), OFF)
    they["rightArm"] = arm(-34 - 5 * abs(swing), 8 * swing, 2 + 9 * swing)
    they["leftArm"] = arm(-34 - 5 * abs(swing), 8 * swing, -2 + 9 * swing)
    return clasped(you, they), they


def stroke(down=0.0, sway=0.0):
    """Their head laid on the player's shoulder, the player's right hand going down their hair from the crown ({down} 0) to the nape (1)."""
    you = p(STAND, body={"pitch": -1, "bend": 4, "roll": 1.6 * sway}, head={"pitch": 10, "roll": -11, "yaw": -14}, rightArm=arm(-88, -20, 10, -60),
            leftArm=arm(-58, 20, -10, -44), rightLeg=leg(-5, 3, 4), leftLeg=leg(5, -3, 3))
    you = grounded(you)
    they = p(THEM, body={"pitch": -7, "roll": -1.6 * sway}, head={"pitch": 13 + 2 * down, "roll": -20, "yaw": -10}, rightArm=arm(-58, -10, 0), leftArm=arm(-62, 16, 0),
             rightLeg=leg(-7, 1), leftLeg=leg(-7, -1))
    they = grounded(they)
    they = back(they, -(FACE - (0.36 if her else 0.38)), 0.21)
    behind_ = head_point(they, (1.0, (-7.0 if her else -5.4) + (6.0 if her else 4.4) * down, 5.6 - 0.8 * down))
    you = around(you, "right", seen(behind_, THEIRS), they, ((-95, -20, 20, -70), (-110, 10, 40, -80)), 2)
    you = hand(you, "left", of(they, (-3.0, 6.0, 3.4), THEIRS), MINE)
    they = hand(they, "right", of(you, (4.6, 8.4, 3.0), MINE), THEIRS)
    they = hand(they, "left", of(you, (-4.6, 8.0, 3.0), MINE), THEIRS)
    return you, they


def boop(near=1.0, wince=0.0):
    """The player's finger on the tip of their nose; {wince}: they start back from it."""
    you = p(easy(), body={"bend": 4}, head={"pitch": 7 if her else 1, "roll": 6}, rightArm=arm(-92, -8, 0, -26))
    you = grounded(you)
    they = p(fond(), head={"pitch": -5 - 9 * wince, "roll": 4 * wince}, body={"pitch": 5 * wince}, rightArm=arm(-34 + 4 * wince, 0, 2), leftArm=arm(-12 - 30 * wince, 0, -8 - 10 * wince))
    they = back(grounded(they), 0.1)
    you = hand(you, "right", seen(head_point(they, (0.0, NOSE[1], NOSE[2] - 0.7)), THEIRS) - np.array([0.0, 0.03, 0.0]) - np.array([0.0, 0.0, -0.17 * (1.0 - near)]) * -1.0, MINE)
    return clasped(you, they, right=False), they


def boopback(near=1.0, wince=0.0):
    """... and theirs on the player's: the arm straight out, up on the toes."""
    you = p(easy(), body={"bend": 1 - 5 * wince}, head={"pitch": (4 if her else 0) - 8 * wince, "roll": -5 * wince}, rightArm=arm(-20, 0, 12, -30))
    you = grounded(you)
    they = p(fond(), body={"yaw": -14}, head={"pitch": -10 if her else -3, "yaw": 12, "roll": -10}, rightArm=arm(-34, 0, 2), leftArm=arm(-108, 24, 0))
    they = grounded(they, 0.03)
    # the arm is straight: they stand as far off as it is long
    goal = head_point(you, (0.0, NOSE[1], NOSE[2] - 0.8))
    best = min((float(np.linalg.norm(seen(fist(hand(back(they, z), "left", goal, THEIRS), "left"), THEIRS) - goal)), z) for z in np.arange(-0.04, 0.3, 0.02))
    they = back(they, best[1])
    they = hand(they, "left", goal + np.array([0.0, -0.05, 0.2]) * (1.0 - near), THEIRS)
    return clasped(you, they, right=False), they


def squish(press=1.0, wag=0.0):
    """Their cheeks between the player's hands, squeezed; their own arms flap out at the sides."""
    you = p(easy(), body={"bend": 5}, head={"pitch": 9 if her else 2, "roll": -5 * wag}, rightArm=arm(-92, -16, 4, -36), leftArm=arm(-92, 16, -4, -36))
    you = grounded(you)
    they = p(fond(), body={"roll": 2 * wag}, head={"pitch": -6 if her else 2, "roll": 9 * wag}, rightArm=arm(-16, 0, 26 + 14 * press), leftArm=arm(-16, 0, -26 - 14 * press))
    they = back(grounded(they), 0.0)
    wide = 6.3 - 1.5 * press
    you = hand(you, "right", seen(head_point(they, (wide, -2.2, -1.6)), THEIRS), MINE)
    you = hand(you, "left", seen(head_point(they, (-wide, -2.2, -1.6)), THEIRS), MINE)
    return you, they


def whisper(near=1.0, giggle=0.0):
    """The player's lips by their ear, a hand held up beside them; they lean to it, and a hand comes up over their smile."""
    def bent(down):
        return grounded(p(STAND, body={"bend": 5 + down, "roll": 0}, head={"pitch": 2 - 0.3 * down, "yaw": -24 * near, "roll": 5}, rightArm=arm(-20, 0, 8, -40),
                          leftArm=arm(-60, 12, -8, -96), rightLeg=leg(-6, 3, 6), leftLeg=leg(7, -3, 3)))

    they = grounded(p(THEM, body={"pitch": -3, "roll": -2}, head={"pitch": 3 + 6 * giggle, "yaw": 13, "roll": -9 - 5 * giggle}, rightArm=arm(-24, 0, 4), leftArm=arm(-20, 0, -6),
                      rightLeg=leg(-3, 1), leftLeg=leg(-3, -1)))
    you = stooped(bent, they, MOUTH, LEFT_EAR, 0.0, 34.0) if her else bent(0.0)
    they = meet(you, they, MOUTH, LEFT_EAR, 0.0)
    they = back(they, 0.05 + 0.05 * (1.0 - near), 0.03)
    if giggle:
        they = hand(they, "right", seen(head_point(they, (-1.0, -1.2, -6.0)), THEIRS), THEIRS)
    # the hand beside the lips, on the side the world is on
    you = hand(you, "left", head_point(you, (3.4, -1.8, -6.4)), MINE)
    you = hand(you, "right", seen(torso_point(they, (4.6, 7.0, 0.4)), THEIRS), MINE)
    return you, they


def noses(wag=0.0, near=1.0):
    """Brow to brow and nose to nose, one tipped one way and the other the other, both hands held between them."""
    you, they = hold()
    you["head"] = {"pitch": 11.0, "roll": 9.0 * wag, "yaw": 0.0}
    they["head"] = {"pitch": 7.0 if her else 11.0, "roll": 9.0 * wag, "yaw": 0.0}
    if her:
        def bent(down):
            return grounded(p(you, body={"bend": 4 + down}, head={"pitch": 11 - 0.4 * down}))
        you = stooped(bent, they, BROW, BROW, 0.03)
    they = meet(you, they, (0.0, -5.0, -4.0), (0.0, -5.0, -4.0), 0.012 + 0.12 * (1.0 - near), 0.03)
    return clasped(you, they), they


# an arm's middle line (px of its own frame, x inward), the lower half's from the elbow on, and how thick it is about it
UPPER = np.array([(-1.0, y, 0.0, 1.0) for y in (0.0, 2.0, 4.0)]).T
LOWER = np.array([(-1.0, y, 0.0, 1.0) for y in (4.0, 5.5, 7.0, 8.5, 10.0)]).T
THICK = 1.9
SOLID = {"head": ((-4.0, -8.0, -4.0), (4.0, 0.0, 4.0)), "torso": ((-4.0, 0.0, -2.0), (4.0, 12.0, 2.0))}


def solids(q, frame):
    """The head and the chest of {q} as boxes: the way from the player's frame into each one's own px, its corners."""
    out = []
    for part, (low, high) in SOLID.items():
        m = frame @ rig.layer_to_entity(q) @ rig.part_matrix(q, part, (0, 0, 0))
        out.append((np.linalg.inv(m), np.array(low), np.array(high)))
    return out


def around(q, side, target, others, seeds=((-60, 0, 0, -60),), free=1):
    """{side}'s hand of the player on {target}, the arm clear of both heads and chests ({others}: the partner) but for its last {free}
    points, the elbow never above the line from the shoulder to the hand."""
    part = side + "Arm"
    goal = np.asarray(target, float)
    s = 1.0 if side == "right" else -1.0
    flip = np.diag([s, 1.0, 1.0, 1.0])
    layer = rig.layer_to_entity(q)
    boxes = solids(q, MINE) + solids(others, THEIRS)

    def posed(v):
        out = copy(q)
        out[part] = {"pitch": v[0], "yaw": v[1] * s, "roll": v[2] * s, "bend": v[3]}
        return out

    def cost(v, seed):
        out = posed(v)
        m = layer @ rig.part_matrix(out, part, rig.ARM_PIVOT[part])
        line = np.hstack([m @ flip @ UPPER, m @ rig.forearm_bend(out, part) @ flip @ LOWER])
        d = np.array(rig.point(m @ rig.forearm_bend(out, part), rig.FIST["wide"] if side == "right" else rig.LEFT_FIST["wide"])) - goal
        c = float(d @ d) * 256.0 * 4.0 + 0.0004 * sum((a - b) ** 2 for a, b in zip(v, seed))
        shoulder, elbow, wrist_ = line[1, 0], line[1, 3], line[1, 7]
        c += 60.0 * max(0.0, elbow - 0.5 * (shoulder + wrist_) - 0.02) * 16.0
        for k, (inv, low, high) in enumerate(boxes):
            at = (inv @ line)[:3].T
            if k == 1:
                at = at[3:]  # (the upper arm hangs by one's own chest)
            elif k >= 2 and free:
                at = at[:-free]
            depth = np.minimum(at - low, high - at).min(axis=1) + THICK
            c += 3.0 * float(np.square(np.maximum(0.0, depth)).sum())
        c += 0.05 * max(0.0, v[3]) ** 2 + 0.05 * max(0.0, -135.0 - v[3]) ** 2 + 0.02 * max(0.0, abs(v[1]) - 70.0) ** 2 + 0.02 * max(0.0, abs(v[2]) - 80.0) ** 2
        return c

    found = None
    for seed in seeds:
        v = np.array(seed, float)
        best = cost(v, seed)
        step = 18.0
        while step > 0.2:
            moved = False
            for i in range(4):
                for way in (step, -step):
                    w = v.copy()
                    w[i] += way
                    c = cost(w, seed)
                    if c < best - 1e-7:
                        v, best, moved = w, c, True
            if not moved:
                step *= 0.5
        if found is None or best < found[0]:
            found = (best, v)
    if os.environ.get("ARMS"):
        print(f"    {side} arm: {found[0]:.2f} at", [round(float(x)) for x in found[1]])
    return posed(found[1])


def about(they, way):
    """The partner turned {way} degrees about themselves."""
    q = copy(they)
    q["body"]["yaw"] = q["body"].get("yaw", 0.0) + way
    return q


def behind(sway=0.0, round_=1.0, close=1.0):
    """They have turned about and lean back against the player, whose arms go round their waist and whose chin is over their shoulder."""
    you = p(STAND, body={"bend": 4, "pitch": -2, "roll": 2.2 * sway - 2}, head={"pitch": 9 if her else 5, "roll": -11, "yaw": -9}, rightArm=arm(-40, 10, 14, -66),
            leftArm=arm(-40, -10, -14, -66), rightLeg=leg(-5, 3, 5), leftLeg=leg(6, -3, 3))
    you = grounded(you)
    they = p(THEM, body={"pitch": 3 * close, "roll": 2.2 * sway + 2 * close}, head={"pitch": 9 * close, "roll": 10 * close, "yaw": -14 * close}, rightArm=arm(-30, -26, 0),
             leftArm=arm(-30, 26, 0), rightLeg=leg(3, 1), leftLeg=leg(3, -1))
    they = about(grounded(they), 180.0 * round_)
    they = back(they, -(FACE - 0.36) * close, 0.22 * close)
    if close > 0.5:
        you = around(you, "right", seen(torso_point(they, (-1.2, 9.4, -3.6)), THEIRS), they, ((-40, 10, 14, -66), (-50, -20, 30, -60)), 2)
        you = around(you, "left", seen(torso_point(they, (1.6, 8.4, -3.8)), THEIRS), they, ((-40, 10, 14, -66), (-50, -20, 30, -60)), 2)
        they = hand(they, "right", seen(torso_point(they, (0.4, 9.6, -4.4)), THEIRS), THEIRS)
        they = hand(they, "left", seen(torso_point(they, (-0.6, 9.8, -4.6)), THEIRS), THEIRS)
    return you, they


def twirled(way, out=1.0):
    """They turn on their toes before the player, {way} degrees round so far, the arms flung out by it ({out}); the player's hand has sent
    them round and stays up."""
    you = p(easy(), body={"bend": -2, "yaw": 0}, head={"pitch": 4 if her else 1, "roll": 6}, rightArm=arm(-58, 34, 16, -30), leftArm=arm(-8, 0, -14, -24))
    you = grounded(you)
    they = p(THEM, head={"pitch": -9, "roll": -7}, rightArm=arm(-12, 0, 14 + 34 * out), leftArm=arm(-12, 0, -14 - 34 * out), rightLeg=leg(5, 3), leftLeg=leg(-6, -3))
    return you, about(back(grounded(they, 0.03), 0.3), way)


def twirl():
    whole = lambda pair: (pair[0], about(pair[1], 720.0))
    beats = [(0, "linear", hold()), (6, "inoutsine", hold(0.0, 1.0)), (12, "inoutsine", twirled(-14.0, 0.0)), (16, "insine", twirled(45.0, 0.5))]
    for i in range(2, 17):
        beats.append((16 + round((i - 1) * 1.8), "linear", twirled(45.0 * i, min(1.0, 0.5 + i * 0.1))))
    end = 43
    return beats + [(end + 6, "outsine", whole(opened())), (end + 13, "outsine", whole(hug())), (end + 24, "inoutsine", whole(hug(0.8))), (end + 34, "inoutsine", whole(hug())),
                    (end + 40, "inoutsine", whole(opened())), (end + 51, "inoutsine", whole(hold()))]


def let():
    """The hands lifted between them, pressed, and let go."""
    you, they = grounded(easy(0.0, 3.0)), back(grounded(fond(0.0, 6.0)), 0.06)
    they["rightArm"], they["leftArm"] = arm(-66, -16, 0), arm(-66, 16, 0)
    return clasped(you, they), they


# they end hand in hand, and the player's half waits there for the next of them (npc/Gesture.WAITS as long: no arm drops meanwhile)
WAITS = ("stroke", "boop", "squish", "whisper", "noses", "behind", "twirl")


def near():
    """The scenes that begin and end hand in hand, as {scenes} has its own."""
    round_ = [(24, "inoutsine", hold(1.0, 0.4)), (48, "inoutsine", hold(-1.0, -0.4, 1.0)), (60, "inoutsine", hold(0.0, 0.0, 3.0)), (72, "inoutsine", hold(0.7, 1.0)),
              (84, "inoutsine", hold(-0.7, -1.0)), (100, "inoutsine", hold())]
    return {
        "hands": ("HANDS", 114, 14, [(0, "linear", END), (4, "inoutsine", stepping(True)), (14, "inoutsine", hold())] + [(t + 14, e, q) for t, e, q in round_]),
        "hold": ("HOLD", 100, 0, [(0, "linear", hold())] + round_),
        "stroke": ("STROKE", 98, None, [(0, "linear", hold()), (6, "inoutsine", opened()), (14, "outsine", stroke()), (26, "inoutsine", stroke(1.0, 0.6)), (34, "inoutsine", stroke(0.0, 0.2)),
                                        (46, "inoutsine", stroke(1.0, -0.6)), (54, "inoutsine", stroke(0.0, -0.2)), (68, "inoutsine", stroke(1.0, 0.5)),
                                        (78, "inoutsine", stroke(0.6)), (86, "inoutsine", opened()), (98, "inoutsine", hold())]),
        "boop": ("BOOP", 66, None, [(0, "linear", hold()), (8, "inoutsine", boop(0.0)), (12, "insine", boop()), (15, "outsine", boop(0.9, 1.0)), (22, "inoutsine", boop(0.0, 0.6)),
                                    (32, "inoutsine", boopback(0.0)), (37, "insine", boopback()), (40, "outsine", boopback(0.9, 1.0)), (48, "inoutsine", boopback(0.0, 0.4)),
                                    (66, "inoutsine", hold())]),
        "squish": ("SQUISH", 68, None, [(0, "linear", hold()), (9, "inoutsine", squish(0.0)), (13, "outback", squish()), (19, "inoutsine", squish(0.4, 1.0)),
                                        (25, "inoutsine", squish(1.0, -1.0)), (31, "inoutsine", squish(0.4, 1.0)), (37, "inoutsine", squish(1.0, -1.0)),
                                        (43, "inoutsine", squish(1.0, 0.0)), (50, "inoutsine", squish(0.0)), (68, "inoutsine", hold())]),
        "whisper": ("WHISPER", 84, None, [(0, "linear", hold()), (12, "inoutsine", whisper(0.0)), (17, "outsine", whisper()), (30, "linear", whisper()), (37, "inoutsine", whisper(1.0, 1.0)),
                                          (56, "linear", whisper(1.0, 1.0)), (64, "inoutsine", whisper(0.0)), (84, "inoutsine", hold())]),
        "noses": ("NOSES", 78, None, [(0, "linear", hold()), (10, "inoutsine", noses(0.0, 0.2)), (14, "outsine", noses()), (21, "inoutsine", noses(1.0)), (29, "inoutsine", noses(-1.0)),
                                      (37, "inoutsine", noses(1.0)), (45, "inoutsine", noses(-1.0)), (52, "inoutsine", noses()), (62, "linear", noses()), (78, "inoutsine", hold())]),
        "behind": ("BEHIND", 118, None, [(0, "linear", hold()), (7, "inoutsine", behind(0.0, 0.25, 0.0)), (14, "linear", behind(0.0, 0.75, 0.2)), (19, "outsine", behind(0.0, 1.0, 0.45)),
                                         (26, "inoutsine", behind()), (42, "inoutsine", behind(1.0)), (60, "inoutsine", behind(-1.0)), (78, "inoutsine", behind(1.0)),
                                         (90, "inoutsine", behind()), (97, "insine", behind(0.0, 1.0, 0.45)), (103, "linear", behind(0.0, 0.5, 0.1)), (118, "inoutsine", hold())]),
        "twirl": ("TWIRL", 94, None, twirl()),
        "let": ("LETGO", 40, None, [(0, "linear", hold()), (8, "inoutsine", let()), (16, "linear", let()), (22, "inoutsine", opened()), (27, "outsine", glad(0.8)), (31, "insine", glad()),
                                    (40, "inoutsine", END)]),
    }


def scenes(woman):
    """Every scene with a partner of that size: the partner's gesture, how long it lasts, where it comes round again (None: it ends), its beats."""
    global her, THEM, END
    her = woman
    THEM = p(BY, size=HER_SIZE if woman else HIS_SIZE)
    END = (STAND, THEM)
    return {
        "lips": ("LIPS", 234, 134, [(0, "linear", END), (4, "inoutsine", stepping(True)), (9, "inoutsine", lips(near=0.0)), (13, "outsine", lips()),
                                  (20, "outback", lips(0.4, 1.0)), (26, "inoutsine", lips(0.0, 1.0, 1.0, 0.5)), (38, "inoutsine", lips(1.0, 0.9, 1.0, 0.7)),
                                  (50, "inoutsine", lips(0.0, 1.0, 1.0, 0.8)), (62, "inoutsine", lips(-1.0, 0.9, 1.0, 0.7)),
                                  (74, "inoutsine", lips(0.0, 1.0, 1.0, 0.5))] + longer()),
        "lips_end": ("PARTED", 52, None, [(0, "linear", lips(0.0, 1.0, 1.0, 0.5)), (5, "outsine", lips(0.0, 0.3, 0.3)), (11, "inoutsine", brows()),
                                          (24, "inoutsine", brows()), (31, "inoutsine", opened()), (36, "outsine", glad(1.0)), (40, "insine", glad()),
                                          (46, "inoutsine", glad(0.0, 0.6)), (52, "inoutsine", END)]),
        "cheek": ("CHEEK", 60, None, [(0, "linear", END), (4, "inoutsine", stepping(True)), (10, "inoutsine", cheek(0.0)), (14, "outsine", cheek()),
                                      (25, "linear", cheek()), (30, "inoutsine", cheek(0.0)), (38, "inoutsine", touched()), (52, "linear", touched()),
                                      (60, "inoutsine", END)]),
        "brow": ("BROW", 66, None, [(0, "linear", END), (4, "inoutsine", stepping(True)), (11, "inoutsine", brow(0.0)), (16, "outsine", brow()),
                                    (34, "linear", brow()), (40, "inoutsine", brow(0.0)), (47, "inoutsine", opened()), (52, "outsine", glad(0.6)),
                                    (56, "insine", glad()), (66, "inoutsine", END)]),
        "hand": ("HAND", 76, None, [(0, "linear", END), (12, "inoutsine", knelt(0.0, 0.6)), (18, "linear", knelt(0.0, 0.6)), (26, "inoutsine", knelt(1.0)),
                                    (42, "linear", knelt(1.0)), (49, "inoutsine", knelt(0.0, 1.0)), (60, "linear", knelt(0.0, 1.0)), (68, "inoutsine", glad()),
                                    (76, "inoutsine", END)]),
        "dip": ("DIP", 88, None, [(0, "linear", END), (4, "inoutsine", stepping(True)), (10, "inoutsine", dip(0.0, 0.2)), (14, "linear", dip(0.0, 0.2)),
                                  (24, "inoutsine", dip(1.0, 0.1)), (30, "outsine", dip()), (54, "linear", dip()), (58, "insine", dip(1.0, 0.2)),
                                  (67, "inoutsine", dip(0.0, 0.2)), (74, "inoutsine", opened()), (78, "outsine", glad(0.8)), (82, "insine", glad()),
                                  (88, "inoutsine", END)]),
        "lift": ("LIFT", 92, None, spun()),
        "shoved": ("SHOVE", 74, None, [(0, "linear", END), (4, "inoutsine", stepping(True)), (10, "inoutsine", wary()), (14, "linear", wary(0.15, 0.5)), (18, "insine", wary(0.0, 1.0)),
                                       (21, "outsine", thrust()), (26, "inoutsine", thrust(1.1, 0.8)), (33, "inoutsine", staggers(1.0)), (40, "inoutsine", staggers(-0.6, 0.9)),
                                       (48, "inoutsine", cross()), (54, "inoutsine", cross(1.0, 1.0)), (60, "inoutsine", cross()), (64, "linear", cross()), (74, "inoutsine", END)]),
        "slapped": ("SLAP", 76, None, [(0, "linear", END), (4, "inoutsine", stepping(True)), (10, "inoutsine", wary()), (13, "linear", wary(0.1, 0.0)), (17, "outsine", swung(1.0)),
                                       (19, "insine", swung(0.0)), (21, "outsine", swung(-1.0, 1.0)), (29, "inoutsine", swung(-0.8, 0.85)), (37, "inoutsine", smarts()),
                                       (42, "inoutsine", smarts(1.0)), (47, "inoutsine", smarts(-0.3)), (52, "inoutsine", smarts(1.0)), (57, "inoutsine", smarts()), (76, "inoutsine", END)]),
        "hug": ("EMBRACE", 70, None, [(0, "linear", END), (4, "inoutsine", stepping(True)), (11, "outsine", hug(0.0)), (22, "inoutsine", hug(1.0)),
                                      (36, "inoutsine", hug(-1.0)), (50, "inoutsine", hug(0.6)), (56, "inoutsine", hug(0.0)), (63, "inoutsine", opened()),
                                      (70, "inoutsine", END)]),
    } | near()


with concurrent.futures.ProcessPoolExecutor(2) as pool:
    SCENES = dict(zip((False, True), pool.map(scenes, (False, True))))


def between(beats, t, whose):
    """The pose of one of the two {t} ticks into {beats}."""
    if t <= beats[0][0]:
        return beats[0][2][whose]
    for (a, _, one), (b, easing, two) in zip(beats, beats[1:]):
        if t <= b:
            k = anim.ease(easing, (t - a) / (b - a))
            out = {}
            for part in PARTS:
                for c in PARTS[part]:
                    u, v = one[whose].get(part, {}).get(c, 0.0), two[whose].get(part, {}).get(c, 0.0)
                    out.setdefault(part, {})[c] = u + (v - u) * k
            if "size" in one[whose]:
                out["size"] = one[whose]["size"]
            return out
    return beats[-1][2][whose]


WHAT = {
    "lips": "a kiss on the lips, held as long as they like", "lips_end": "the kiss ending, brow to brow, then let go",
    "cheek": "kissed on the cheek, a hand up to it after", "brow": "a kiss on the brow, their face between the hands",
    "hand": "down on one knee, a kiss on the hand", "dip": "laid back over an arm and kissed", "lift": "lifted, carried twice round and kissed",
    "hug": "held close, swaying", "hands": "taking one another's hands, swaying, as long as they like", "hold": "hand in hand again after anything else",
    "shoved": "leaned in on and not having it: shoved off a step", "slapped": "leaned in on and not having it: a slap, and a finger shaken",
    "stroke": "their head on the player's shoulder, a hand going down their hair", "boop": "a finger on the nose, and one back", "squish": "their cheeks squeezed between the hands",
    "whisper": "something whispered in the ear, a hand over the smile", "noses": "brow to brow, nose rubbed against nose",
    "behind": "held from behind, leaning back, swaying", "twirl": "sent twice round on the toes, the arms flung out, and caught", "let": "the hands pressed and let go",
}
# the easings of npc/KissTable, by number
EASES = ("linear", "inoutsine", "insine", "outsine", "outback")
# the partner's row: the body's place and turn, then each limb's turn
ROW = (("body", ("x", "y", "z", "pitch", "yaw", "roll")), ("head", ("pitch", "yaw", "roll")), ("rightArm", ("pitch", "yaw", "roll")),
       ("leftArm", ("pitch", "yaw", "roll")), ("rightLeg", ("pitch", "yaw", "roll")), ("leftLeg", ("pitch", "yaw", "roll")))


def clip(name, woman):
    """The player's half, a clip of the whole body, with a partner of that size; its name."""
    _, ticks, again, beats = SCENES[woman][name]
    called = "kiss_" + name + ("_her" if woman else "")
    moves = []
    whole = 0.0
    for tick, easing, (you, _) in beats:
        for part, channels in PARTS.items():
            for c in channels:
                value = you.get(part, {}).get(c, 0.0)
                eased = easing
                if part == "body" and c == "yaw" and value >= 720.0:
                    # the turns done: back to nothing at once, on the same facing
                    if whole < 720.0:
                        moves.append({"tick": tick, "easing": easing, part: {c: 720.0}})
                        moves.append({"tick": tick + 1, "easing": "constant", part: {c: round(value - 720.0, 3)}})
                        whole = 720.0
                        continue
                    value -= 720.0
                moves.append({"tick": tick, "easing": eased, part: {c: round(float(value), 3)}})
    moves.sort(key=lambda m: m["tick"])
    data = {"version": 3, "name": called, "author": "HexB1tDev", "description": "Romance: " + WHAT[name] + ".",
            "emote": {"beginTick": 0, "endTick": ticks, "stopTick": ticks + (0 if again else 200 if name in WAITS else 4), "isLoop": again is not None,
                      "returnTick": again or 0, "degrees": True, "easeBeforeKeyframe": True, "moves": moves}}
    with open(os.path.join(OUT, called + ".json"), "w", encoding="utf-8") as handle:
        json.dump(data, handle, indent=1)
        handle.write("\n")
    return called


def joints(name, woman):
    """How the player's elbows point through a scene: the furthest up and the furthest in toward the other arm any of them is off the line from
    its shoulder to its hand (model px; a person's points down, out or back), and when."""
    worst = [(-9.0, 0, ""), (-9.0, 0, "")]
    _, ticks, _, beats = SCENES[woman][name]
    for t in range(ticks + 1):
        q = between(beats, t, 0)
        m = rig.layer_to_entity(q)
        for side in ("right", "left"):
            part = side + "Arm"
            at = m @ rig.part_matrix(q, part, rig.ARM_PIVOT[part])
            shoulder, elbow, end = np.array(rig.point(at, (0, 0, 0))), np.array(rig.point(at, (0, 4, 0))), fist(q, side)
            line = end - shoulder
            off = (elbow - shoulder - line * float((elbow - shoulder) @ line) / float(line @ line)) * 16.0
            across = (m[:3, :3] @ np.array([1.0 if side == "right" else -1.0, 0, 0]))
            for i, v in enumerate((float(off[1]), float(off @ across) / float(np.linalg.norm(across)))):
                worst[i] = max(worst[i], (round(v, 2), t, side))
    return worst


DOWN = ("shoved", "slapped")


def table():
    """The partner's half, for npc/GesturePose."""
    out = [JAVA_HEADER.rstrip("\n"), "package com.hexhaki.piece.npc;", "", "/**",
           " * Written by tools/kiss_anims.py (never by hand): the partner's half of every kiss and of the embrace, posed against the player's clips",
           " * (kiss_*.json) so that the two of them meet. A row a beat: its tick, its easing (0 linear, 1 in and out, 2 in, 3 out, 4 out past the",
           " * mark and back), the body's place (blocks) and turn, then the head's, the right and left arms' and the right and left legs' (degrees).",
           " */", "final class KissTable {", "    /** How far apart the two stand (blocks). */", f"    static final double FACE = {FACE};", ""]
    # (one class holds no more numbers than a method of it has room for: those turned down have a class of their own)
    for woman, name in [(w, n) for w in (False, True) for n in SCENES[w] if n not in DOWN] + [(None, None)] + [(w, n) for w in (False, True) for n in DOWN]:
        if name is None:
            out += ["", "    /** A kiss turned down. */", "    static final class Down {", "        private Down() {", "        }", ""]
            continue
        gesture, ticks, again, beats = SCENES[woman][name]
        out.append(f"    /** {WHAT[name][0].upper() + WHAT[name][1:]}: {ticks} ticks" + (f", round again from {again}" if again else "")
                   + (" (a woman's). */" if woman else ". */"))
        out.append(f"    static final float[][] {gesture}{'_HER' if woman else ''} = {{")
        for tick, easing, (_, they) in beats:
            row = [f"{they.get(part, {}).get(c, 0.0):.3f}F" for part, channels in ROW for c in channels]
            row = [v.replace("-0.000F", "0.0F").replace(".000F", ".0F") for v in row]
            line = f"{{{tick}, {EASES.index(easing)}, " + ", ".join(row) + "},"
            while len(line) > 124:
                cut = line.rfind(" ", 0, 124)
                out.append("        " + line[:cut])
                line = "    " + line[cut + 1:]
            out.append("        " + line)
        out.append("    };")
    out += ["    }", ""]
    for woman in (False, True):
        out.append("    /** Where the lips are through a kiss on them (blocks: right, up, ahead of the player), a row a beat: tick, easing, place"
                   + (" (with a woman). */" if woman else ". */"))
        out.append(f"    static final float[][] MOUTHS{'_HER' if woman else ''} = {{")
        for tick, easing, (you, _) in SCENES[woman]["lips"][3]:
            at = head_point(you, MOUTH)
            out.append(f"        {{{tick}, {EASES.index(easing)}, {RIGHT * at[0]:.3f}F, {at[1]:.3f}F, {-at[2]:.3f}F}},")
        out.append("    };")
    out += ["", "    private KissTable() {", "    }", "}", ""]
    with open(JAVA, "w", encoding="utf-8") as handle:
        handle.write("\n".join(out))


def main():
    if "--sheet" in sys.argv:
        at = sys.argv.index("--sheet")
        strips(sys.argv[at + 1], sys.argv[at + 2:] or list(SCENES[True]))
        return
    if "--ticks" in sys.argv:
        out, name, ticks = sys.argv[sys.argv.index("--ticks") + 1:][:3]
        beats = SCENES["him" not in sys.argv][name][3]
        draw(out, [(f"{name} {t}", (between(beats, int(t), 0), between(beats, int(t), 1))) for t in ticks.split(",")], ((90, 4), (270, 4), (35, 12), (200, 14)), (230, 230), 100.0)
        return
    for woman in (False, True):
        for name in SCENES[woman]:
            called = clip(name, woman)
            problems = anim.lint(anim.load(os.path.join(OUT, called + ".json")))
            print("wrote", called, problems[:3], len(problems), "elbows up, in:", *joints(name, woman))
    table()


def strips(out, names):
    from PIL import Image
    rows = []
    for woman, name in [(w, n) for n in names for w in (False, True)]:
        _, ticks, _, beats = SCENES[woman][name]
        every = max(3, ticks // 14)
        rows.append([(f"{name} {t}", (between(beats, t, 0), between(beats, t, 1))) for t in range(0, ticks + 1, every)])
    sheets = []
    for row in rows:
        for view in ((90, 4), (40, 14)):
            draw(out, row, (view,), (150, 160), 66.0)
            tall = Image.open(out)
            n = len(row)
            flat = Image.new("RGB", (150 * n, 160), (255, 255, 255))
            for i in range(n):
                flat.paste(tall.crop((0, 160 * i, 150, 160 * (i + 1))), (150 * i, 0))
            sheets.append(flat)
    img = Image.new("RGB", (max(i.width for i in sheets), 160 * len(sheets)), (255, 255, 255))
    for i, sheet in enumerate(sheets):
        img.paste(sheet, (0, 160 * i))
    img.save(out)


def draw(out, pairs, views=((90, 4), (45, 14), (0, 10), (200, 30)), size=(250, 250), scale=108.0):
    from PIL import Image, ImageDraw
    import sword_view as sv

    class Placed:
        def __init__(self, cam, frame):
            self.cam, self.frame = cam, frame

        def project(self, pts):
            q = np.asarray(pts, float)
            return self.cam.project(q @ self.frame[:3, :3].T + self.frame[:3, 3])

    tw, th = size
    img = Image.new("RGB", (tw * len(views), th * len(pairs)), (255, 255, 255))
    theirs = {"torso": (190, 84, 140), "head": (242, 206, 178), "rightArm": (150, 60, 120), "leftArm": (232, 130, 180),
              "rightLeg": (90, 60, 90), "leftLeg": (130, 90, 130)}
    for r, (name, (you, they)) in enumerate(pairs):
        for c, (yaw, pitch) in enumerate(views):
            cam = sv.Camera(yaw, pitch, scale, tw / 2, th * 0.9)
            middle = Placed(cam, np.array([[1, 0, 0, 0], [0, 1, 0, 0], [0, 0, 1, FACE / 2], [0, 0, 0, 1]], float))
            cv = sv.Canvas(tw, th)
            sv.draw_figure(cv, middle, you)
            kept = dict(sv.COLORS)
            sv.COLORS.update(theirs)
            sv.draw_figure(cv, Placed(middle, THEIRS), they)
            sv.COLORS.update(kept)
            im = cv.image()
            ImageDraw.Draw(im).text((4, 3), name, fill=(60, 60, 60))
            img.paste(im, (c * tw, r * th))
    img.save(out)


if __name__ == "__main__":
    main()

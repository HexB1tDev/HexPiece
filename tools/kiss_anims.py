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

Usage: python3 tools/kiss_anims.py [--sheet out.png [NAME ...]] [--lint]
"""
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


def scenes(woman):
    """Every scene with a partner of that size: the partner's gesture, how long it lasts, where it comes round again (None: it ends), its beats."""
    global her, THEM, END
    her = woman
    THEM = p(BY, size=HER_SIZE if woman else HIS_SIZE)
    END = (STAND, THEM)
    return {
        "lips": ("LIPS", 74, 26, [(0, "linear", END), (4, "inoutsine", stepping(True)), (9, "inoutsine", lips(near=0.0)), (13, "outsine", lips()),
                                  (20, "outback", lips(0.4, 1.0)), (26, "inoutsine", lips(0.0, 1.0, 1.0, 0.5)), (38, "inoutsine", lips(1.0, 0.9, 1.0, 0.7)),
                                  (50, "inoutsine", lips(0.0, 1.0, 1.0, 0.8)), (62, "inoutsine", lips(-1.0, 0.9, 1.0, 0.7)),
                                  (74, "inoutsine", lips(0.0, 1.0, 1.0, 0.5))]),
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
        "hug": ("EMBRACE", 70, None, [(0, "linear", END), (4, "inoutsine", stepping(True)), (11, "outsine", hug(0.0)), (22, "inoutsine", hug(1.0)),
                                      (36, "inoutsine", hug(-1.0)), (50, "inoutsine", hug(0.6)), (56, "inoutsine", hug(0.0)), (63, "inoutsine", opened()),
                                      (70, "inoutsine", END)]),
    }


SCENES = {False: scenes(False), True: scenes(True)}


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
    "hug": "held close, swaying",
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
            "emote": {"beginTick": 0, "endTick": ticks, "stopTick": ticks + (0 if again else 4), "isLoop": again is not None,
                      "returnTick": again or 0, "degrees": True, "easeBeforeKeyframe": True, "moves": moves}}
    with open(os.path.join(OUT, called + ".json"), "w", encoding="utf-8") as handle:
        json.dump(data, handle, indent=1)
        handle.write("\n")
    return called


def table():
    """The partner's half, for npc/GesturePose."""
    out = [JAVA_HEADER.rstrip("\n"), "package com.hexhaki.piece.npc;", "", "/**",
           " * Written by tools/kiss_anims.py (never by hand): the partner's half of every kiss and of the embrace, posed against the player's clips",
           " * (kiss_*.json) so that the two of them meet. A row a beat: its tick, its easing (0 linear, 1 in and out, 2 in, 3 out, 4 out past the",
           " * mark and back), the body's place (blocks) and turn, then the head's, the right and left arms' and the right and left legs' (degrees).",
           " */", "final class KissTable {", "    /** How far apart the two stand (blocks). */", f"    static final double FACE = {FACE};", ""]
    for woman, name in [(w, n) for w in (False, True) for n in SCENES[w]]:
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
    out += ["", "    private KissTable() {", "    }", "}", ""]
    with open(JAVA, "w", encoding="utf-8") as handle:
        handle.write("\n".join(out))


def main():
    if "--sheet" in sys.argv:
        at = sys.argv.index("--sheet")
        strips(sys.argv[at + 1], sys.argv[at + 2:] or list(SCENES[True]))
        return
    for woman in (False, True):
        for name in SCENES[woman]:
            called = clip(name, woman)
            problems = anim.lint(anim.load(os.path.join(OUT, called + ".json")))
            print("wrote", called, problems[:3], len(problems))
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

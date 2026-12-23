#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""Visual Haki's dodges (haki/Dodge names them, haki/DodgeRules chooses, server/ObservationServer orders, client/haki/DodgeFx plays).

Two kinds. A shot is let by with the part of the body it would have struck, at the very moment it arrives: the head tilts, the chest turns
edge on, the body bends back under it, a leg lifts. A blow is left behind: the body goes somewhere else, in a step, a spin round whoever
struck, a cartwheel, a flip or a twist; how far it travels and how high it rises are the rules' (haki/DodgeRules.path), so the clips hold
the turning and the limbs alone, and what a planted hand needs ("y").

Calm all the way through: the arms loose, no guard raised, a soft landing. A clip keys only the parts it moves, so a head can tilt out of
a sprint without the legs missing a step. A full turn ends on 360 degrees and is set back to 0 at once a tick later, where both look the
same, so nothing unwinds as the clip fades.

Usage: python3 tools/observation_anims.py            writes src/main/resources/assets/hexhaki/player_animation/visual_*.json
       python3 tools/observation_anims.py --film DIR  draws each along its path as well
"""
import json
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

from anim_hand import spine  # noqa: E402
from style_anims import OUT, PARTS, arm, leg, mirror, mirror_pose, p  # noqa: E402

UPPER = ("body", "torso", "head", "rightArm", "leftArm")
WHOLE = UPPER + ("rightLeg", "leftLeg")
LOOSE = arm(4, 0, 9, -14)
CALM = p(rightArm=LOOSE, leftArm=mirror(LOOSE), rightLeg=leg(0, 0, 0), leftLeg=leg(0, 0, 0), head={"pitch": 0, "yaw": 0, "roll": 0},
         body={"x": 0, "y": 0, "z": 0, "pitch": 0, "yaw": 0, "roll": 0, "bend": 0})
# hands thrown over the head; knees drawn to the chest, the hands at the shins
REACH = arm(-172, 0, 8, -6)
TUCK = p(rightArm=arm(-62, 0, -8, -62), leftArm=mirror(arm(-62, 0, -8, -62)), rightLeg=leg(-104, 3, 118), leftLeg=leg(-104, -3, 118),
         head={"pitch": 24}, body={"bend": 24})
# a landing taken in the knees, the arms settling late
LAND = p(CALM, body={"bend": 14, "y": -0.1}, rightLeg=leg(-34, 3, 58), leftLeg=leg(-34, -3, 58), rightArm=arm(14, 0, 26, -26),
         leftArm=mirror(arm(14, 0, 26, -26)), head={"pitch": -8})
WRITTEN = {}


def write(name, beats, parts, description, turn=None):
    """{beats}: (tick, easing, pose). {turn}: (channel, [(tick, easing, degrees)]), the body's full turn, keyed apart from the poses."""
    moves = []
    end = beats[-1][0]
    for tick, easing, q in beats:
        q = spine(q)
        for part in parts:
            for channel in PARTS[part]:
                if turn and part == "body" and channel == turn[0]:
                    continue
                moves.append({"tick": tick, "easing": easing, part: {channel: round(float(q.get(part, {}).get(channel, 0.0)), 3)}})
    if turn:
        keys = list(turn[1])
        keys.append((keys[-1][0] + 1, "constant", 0.0))
        for tick, easing, value in keys:
            moves.append({"tick": tick, "easing": easing, "body": {turn[0]: value}})
    moves.sort(key=lambda m: m["tick"])
    data = {"version": 3, "name": name, "author": "HexB1tDev", "description": description,
            "emote": {"beginTick": 0, "endTick": end, "stopTick": end + 3, "isLoop": False, "returnTick": 0, "degrees": True,
                      "easeBeforeKeyframe": True, "moves": moves}}
    WRITTEN[name] = data
    with open(os.path.join(OUT, name + ".json"), "w", encoding="utf-8") as handle:
        json.dump(data, handle, indent=1)
        handle.write("\n")


def both(name, beats, parts, description, turn=None):
    """The clip to the player's left, and its mirror to the right."""
    write(name + "_left", beats, parts, description.format("left"), turn)
    other = None
    if turn:
        flip = -1 if turn[0] in ("yaw", "roll") else 1
        other = (turn[0], [(t, e, v * flip) for t, e, v in turn[1]])
    write(name + "_right", [(t, e, mirror_pose(q)) for t, e, q in beats], parts, description.format("right"), other)


# ------------------------------------------------------------------------------------------------------------ a shot let by

def shots():
    """There on the first tick, held while it goes past, let go lazily."""
    head = p(CALM, body={"roll": 15, "x": -0.09, "yaw": 4}, head={"roll": 30, "yaw": 9, "pitch": 3}, rightArm=arm(6, 0, 20, -20),
             leftArm=mirror(arm(2, 0, 2, -10)))
    both("visual_head", [(1, "outexpo", head), (4, "linear", p(head, head={"roll": 33})), (10, "inoutsine", CALM)], UPPER,
         "Visual Haki: a shot at the head let by, the head tilted to the {}.")

    back = p(CALM, body={"pitch": 19, "z": -0.1}, head={"pitch": -20}, rightArm=arm(-16, 0, 14, -24), leftArm=mirror(arm(-10, 0, 14, -20)))
    write("visual_head_back", [(1, "outexpo", back), (4, "linear", p(back, head={"pitch": -24})), (10, "inoutsine", CALM)], UPPER,
          "Visual Haki: a shot crossing before the face let by, the head drawn back.")

    bow = p(CALM, body={"bend": 44, "pitch": -10}, head={"pitch": 12}, rightArm=arm(-12, 0, 10, -20), leftArm=mirror(arm(-12, 0, 10, -20)))
    write("visual_bow", [(1, "outexpo", bow), (4, "linear", p(bow, body={"bend": 47})), (11, "inoutsine", CALM)], UPPER,
          "Visual Haki: a shot from behind or across let over, the head and shoulders bowed under it.")

    # edge on: the near shoulder drawn back, the hips turning with it, the eyes still on whoever shot
    chest = p(CALM, body={"yaw": 74, "x": -0.17, "roll": 7}, head={"yaw": 66, "roll": -4}, rightArm=arm(34, 0, 16, -30),
              leftArm=mirror(arm(-14, 0, 8, -30)), rightLeg=leg(10, 6, 8), leftLeg=leg(-12, -4, 14))
    both("visual_chest", [(1, "outexpo", chest), (5, "linear", p(chest, body={"yaw": 78})), (12, "inoutsine", CALM)], WHOLE,
         "Visual Haki: a shot at the chest let by, the body turned edge on to the {}.")

    # bent back under it, the knees giving, the arms flung wide
    lean = p(CALM, body={"pitch": 62, "y": -0.12, "z": 0.1}, rightLeg=leg(24, 7, 58), leftLeg=leg(20, -7, 56), head={"pitch": 16},
             rightArm=arm(24, 0, 68, -14), leftArm=mirror(arm(24, 0, 68, -14)))
    write("visual_lean", [(1, "outexpo", lean), (6, "linear", p(lean, body={"pitch": 66, "y": -0.14})), (15, "inoutsine", CALM)], WHOLE,
          "Visual Haki: a shot let over, the body bent right back under it from the knees.")

    lift = p(CALM, body={"roll": 9, "x": -0.05}, leftLeg=leg(-4, -5, 10), rightLeg=leg(-82, 12, 104), rightArm=arm(8, 0, 30, -26),
             leftArm=mirror(arm(4, 0, 24, -20)))
    write("visual_leg_right", [(1, "outexpo", lift), (4, "linear", p(lift, rightLeg={"pitch": -86})), (10, "inoutsine", CALM)],
          ("body", "rightArm", "leftArm", "rightLeg", "leftLeg"), "Visual Haki: a shot at the right leg let by, the knee drawn up.")
    write("visual_leg_left", [(1, "outexpo", mirror_pose(lift)), (4, "linear", mirror_pose(p(lift, rightLeg={"pitch": -86}))),
                              (10, "inoutsine", CALM)],
          ("body", "rightArm", "leftArm", "rightLeg", "leftLeg"), "Visual Haki: a shot at the left leg let by, the knee drawn up.")

    hop = p(CALM, body={"y": 0.42, "bend": 16}, rightLeg=leg(-78, 5, 108), leftLeg=leg(-70, -5, 104), rightArm=arm(-8, 0, 52, -20),
            leftArm=mirror(arm(-8, 0, 52, -20)))
    write("visual_hop", [(1, "outexpo", hop), (4, "linear", p(hop, body={"y": 0.45})), (8, "insine", LAND), (13, "inoutsine", CALM)], WHOLE,
          "Visual Haki: a low shot let under, both feet off the ground.")

    low = p(CALM, body={"bend": 40, "y": -0.39, "pitch": -6}, rightLeg=leg(-92, 10, 132), leftLeg=leg(-74, -8, 120), rightArm=arm(-4, 0, 16, -30),
            leftArm=mirror(arm(-20, 0, 12, -24)), head={"pitch": -22})
    write("visual_duck", [(1, "outexpo", low), (7, "linear", p(low, body={"y": -0.41})), (15, "inoutsine", CALM)], WHOLE,
          "Visual Haki: a blow let over, dropped low on the spot.")


# ------------------------------------------------------------------------------------------------------------- a blow left behind

def blows():
    # a step aside so quick the body only leans: the far leg drives, the feet cross, the near one catches it
    drive = p(CALM, body={"roll": 27, "yaw": -14, "bend": 8, "y": -0.01}, rightLeg=leg(4, 34, 4), leftLeg=leg(-26, -4, 52),
              rightArm=arm(10, 0, 44, -22), leftArm=mirror(arm(20, 0, -4, -40)), head={"roll": -18, "yaw": 6})
    cross = p(drive, body={"roll": 20}, rightLeg=leg(-18, -14, 30), leftLeg=leg(12, -20, 14))
    catch = p(CALM, body={"roll": -8, "bend": 10, "y": -0.05}, rightLeg=leg(-10, 6, 26), leftLeg=leg(-18, -22, 34),
              rightArm=arm(-4, 0, 26, -30), leftArm=mirror(arm(6, 0, 30, -20)), head={"roll": 5})
    both("visual_step", [(1, "outexpo", drive), (4, "inoutsine", cross), (8, "outsine", catch), (15, "inoutsine", CALM)], WHOLE,
         "Visual Haki: a blow left behind, a step to the {} too quick to follow.")

    # round whoever struck: a whole turn on the ball of the foot, the arms drawn in and let out again
    wind = p(CALM, body={"roll": 12, "bend": 10, "y": -0.07}, rightArm=arm(-46, 0, -16, -84), leftArm=mirror(arm(-38, 0, -20, -92)),
             rightLeg=leg(-16, 4, 34), leftLeg=leg(6, -8, 26), head={"pitch": 4})
    open_ = p(CALM, body={"roll": -4, "bend": 8, "y": -0.08}, rightArm=arm(8, 0, 62, -16), leftArm=mirror(arm(0, 0, 54, -20)),
              rightLeg=leg(-14, 12, 30), leftLeg=leg(10, -14, 24))
    both("visual_spin", [(1, "outsine", wind), (6, "linear", wind), (10, "outsine", open_), (17, "inoutsine", CALM)], WHOLE,
         "Visual Haki: a blow left behind, spun past whoever struck by the {}.", ("yaw", [(1, "linear", -20.0), (9, "outsine", -360.0)]))

    # hand over hand, the legs wide
    lunge = p(CALM, body={"y": -0.02, "x": -0.05}, leftArm=mirror(arm(-162, 0, -14, -6)), rightArm=arm(-152, 0, -20, -10),
              leftLeg=leg(-10, -26, 22), rightLeg=leg(4, 30, 2))
    side = p(lunge, body={"y": 0.24}, leftArm=mirror(REACH), rightArm=arm(-170, 0, -10, -4), leftLeg=leg(2, -38, 6), rightLeg=leg(-2, 40, 4))
    top = p(side, body={"y": 0.74}, rightArm=REACH, leftLeg=leg(4, -42, 8), rightLeg=leg(-4, 42, 8))
    down = p(side, body={"y": 0.3}, leftArm=mirror(arm(-152, 0, -20, -10)), rightArm=REACH, rightLeg=leg(-12, 30, 26))
    stand = p(LAND, body={"bend": 8, "y": -0.05}, leftLeg=leg(-8, -20, 20), rightLeg=leg(-26, 8, 44), leftArm=mirror(arm(-10, 0, 56, -16)),
              rightArm=arm(4, 0, 34, -20))
    both("visual_cartwheel", [(1, "outsine", lunge), (4, "linear", side), (7, "outsine", top), (10, "insine", down), (13, "outsine", stand),
                              (20, "inoutsine", CALM)], WHOLE,
         "Visual Haki: a blow left behind, a cartwheel to the {}.", ("roll", [(1, "linear", 24.0), (7, "linear", 180.0), (13, "outsine", 360.0)]))

    # no hands: up, tucked over sideways, down on both feet
    spring = p(CALM, body={"y": 0.05}, rightArm=arm(-152, 0, -14, -20), leftArm=mirror(arm(-124, 0, -14, -30)), rightLeg=leg(6, 16, 4),
               leftLeg=leg(-40, -6, 60))
    ball = p(TUCK, body={"y": 0.24}, rightLeg=leg(-96, 14, 112), leftLeg=leg(-88, -14, 108))
    both("visual_sideflip", [(1, "outsine", spring), (4, "outsine", ball), (8, "linear", ball), (12, "outsine", LAND), (19, "inoutsine", CALM)],
         WHOLE, "Visual Haki: a blow left behind, a side flip to the {}, no hands.",
         ("roll", [(1, "linear", 18.0), (10, "linear", 340.0), (12, "outsine", 360.0)]))

    # laid out flat in the air and spun about its own length, head first past it
    leap = p(CALM, body={"roll": 34, "y": 0.06}, rightArm=arm(-120, 0, 40, -30), leftArm=mirror(arm(-140, 0, 20, -16)), rightLeg=leg(14, 16, 6),
             leftLeg=leg(-30, -4, 50))
    flat = p(CALM, body={"roll": 82, "y": 0.42}, rightArm=arm(-34, 0, -22, -92), leftArm=mirror(arm(-34, 0, -22, -92)), rightLeg=leg(10, 7, 16),
             leftLeg=leg(-6, -7, 10), head={"pitch": -6})
    out = p(CALM, body={"roll": 40, "y": 0.2}, rightArm=arm(-20, 0, 74, -14), leftArm=mirror(arm(-30, 0, 70, -14)), rightLeg=leg(-30, 16, 40),
            leftLeg=leg(-44, -12, 40))
    both("visual_twist", [(2, "outsine", leap), (4, "outsine", flat), (9, "linear", flat), (11, "insine", out), (13, "outsine", LAND),
                          (20, "inoutsine", CALM)], WHOLE,
         "Visual Haki: a blow left behind, a flat twist through the air to the {}.", ("yaw", [(2, "linear", -30.0), (11, "linear", -360.0)]))

    # up and back over, tucked, the eyes on it again as the feet come down
    throw = p(CALM, body={"y": 0.06, "bend": -8}, rightArm=REACH, leftArm=mirror(REACH), rightLeg=leg(12, 3, 6), leftLeg=leg(12, -3, 6), head={"pitch": -20})
    roll = p(TUCK, body={"y": 0.22})
    open_up = p(CALM, body={"y": 0.05}, rightArm=arm(-40, 0, 50, -20), leftArm=mirror(arm(-40, 0, 50, -20)), rightLeg=leg(-30, 4, 26),
                leftLeg=leg(-30, -4, 26), head={"pitch": -10})
    write("visual_backflip", [(1, "outsine", throw), (4, "outsine", roll), (8, "linear", roll), (11, "insine", open_up), (13, "outsine", LAND),
                              (20, "inoutsine", CALM)], WHOLE,
          "Visual Haki: a blow left behind, a back flip.", ("pitch", [(1, "linear", 16.0), (10, "linear", 335.0), (13, "outsine", 360.0)]))

    # a handspring back, then a flip off it
    arch = p(CALM, body={"bend": -22, "y": 0.2}, rightArm=REACH, leftArm=mirror(REACH), rightLeg=leg(16, 3, 24), leftLeg=leg(16, -3, 24), head={"pitch": -34})
    planted = p(arch, body={"y": 0.72, "bend": -14}, rightLeg=leg(4, 3, 10), leftLeg=leg(4, -3, 10))
    snap = p(CALM, body={"y": 0.22, "bend": 22}, rightArm=arm(-150, 0, 14, -10), leftArm=mirror(arm(-150, 0, 14, -10)), rightLeg=leg(-46, 3, 20),
             leftLeg=leg(-46, -3, 20))
    write("visual_backspring", [(1, "outsine", throw), (4, "linear", arch), (6, "outsine", planted), (9, "insine", snap), (11, "outsine", throw),
                                (14, "outsine", roll), (17, "linear", roll), (20, "outsine", LAND), (28, "inoutsine", CALM)], WHOLE,
          "Visual Haki: a heavy blow left behind, a back handspring into a back flip.",
          ("pitch", [(1, "linear", 18.0), (6, "linear", 180.0), (10, "linear", 360.0), (19, "linear", 705.0), (20, "outsine", 720.0)]))

    # clean over the head of whoever struck, coming down behind them
    dive = p(CALM, body={"y": 0.05, "bend": 18}, rightArm=arm(-130, 0, 14, -20), leftArm=mirror(arm(-130, 0, 14, -20)), rightLeg=leg(-50, 3, 80),
             leftLeg=leg(20, -3, 20))
    write("visual_over", [(2, "outsine", dive), (5, "outsine", p(TUCK, body={"y": 0.2})), (10, "linear", p(TUCK, body={"y": 0.2})),
                          (14, "insine", open_up), (16, "outsine", LAND), (23, "inoutsine", CALM)], WHOLE,
          "Visual Haki: a blow left behind, a front flip clean over whoever struck.",
          ("pitch", [(2, "linear", -26.0), (14, "linear", -345.0), (16, "outsine", -360.0)]))


def film(folder):
    """Each clip drawn along its path (haki/DodgeRules.path's numbers, in blocks: along, up), the ticks side by side."""
    import anim
    from PIL import Image, ImageDraw
    reach = {"step": (2.6, 0, 9), "spin": (3.0, 0, 10), "cartwheel": (4.4, 0, 13), "sideflip": (4.6, 0.8, 12), "twist": (6.0, 0.7, 13),
             "backflip": (4.4, 0.9, 13), "backspring": (7.5, 0.25, 20), "over": (4.6, 2.3, 16)}
    scale = 3.2
    os.makedirs(folder, exist_ok=True)
    for name, data in WRITTEN.items():
        a = anim.Anim(data)
        kind = name.split("_")[1]
        far, high, ticks = reach.get(kind, (0, 0, 0))
        shown = list(range(0, (ticks or 10) + 2)) if ticks else [0, 1, 2, 4, 6, 8, 10]
        rows = ("side", "front")
        cell = 104
        img = Image.new("RGB", (cell * len(shown) + 6, 2 * 210 + 16), (238, 236, 230))
        d = ImageDraw.Draw(img)
        d.text((4, 2), name, fill=(20, 20, 20))
        for r, view in enumerate(rows):
            floor = 16 + r * 210 + 190
            d.line([(0, floor), (img.width, floor)], fill=(150, 150, 150))
            for i, t in enumerate(shown):
                part = min(1.0, t / ticks) if ticks else 0.0
                up = high * 4 * part * (1 - part)
                x0 = i * cell + cell / 2
                d.text((i * cell + 3, 16 + r * 210), f"t{t}", fill=(90, 90, 90))
                anim.draw(d, a.pose(t), (x0, floor - 24 * scale - up * 16 * scale), scale, view)
        img.save(os.path.join(folder, name + ".png"))


def main():
    shots()
    blows()
    print("wrote " + ", ".join(sorted(WRITTEN)))
    if "--film" in sys.argv:
        film(sys.argv[sys.argv.index("--film") + 1])


if __name__ == "__main__":
    main()

#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The Magu Magu no Mi's animations.

Writes src/main/resources/assets/hexhaki/player_animation/magu_<move>.json and their keyframes for client/npc/MaguPoses (StylePoser
samples them: the swelling fist of magma sits where the pose puts the fist). Akainu's way: upright and heavy, every blow thrown from the
shoulder: the fist drawn back low and driven out (Dai Funka), cocked at the hip and thrust straight through (Meigo), punched up at the sky
(Ryusei Kazan), both arms thrust out to let the hound loose (Inugami Guren), both fists brought down on the ground from over the head
(Bakuretsu Kazan), the arms hanging as he melts and thrown open as he rises out of the magma (Magma Flow). Every strike lands on the tick
server/MaguMoves lands it (the tap's on 2, the giant fist's on 1, Meigo's on 1 and its burst on 10, the sky's on 3, the hound's on 3, the ground's on 4). No
clip keys a leg, the head, nor the body's place or pitch (tools/gura_anims.write_parts: the arms and the upper body only); no stance. These
bodies have no waist, so nobody stoops: the back bends a few degrees at the most.

Usage: python3 tools/magu_anims.py
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from gura_anims import ARMS, REST, tremble, write_parts  # noqa: E402
from style_anims import WRITTEN, arm, java_poses, mirror, p  # noqa: E402

DRAWN = p(rightArm=arm(34, -10, 20, -98), leftArm=arm(-66, -12, -12, -14), body={"yaw": -30, "bend": -2})
LOW = p(rightArm=arm(28, -4, 16, -90), leftArm=arm(-44, -10, -12, -18), body={"yaw": -22, "bend": 0})


def dai_funka():
    strike = p(rightArm=arm(-92, 6, 4, -4), leftArm=arm(18, 0, -14, -46), body={"yaw": 26, "bend": 4})
    write_parts("magu_punch", 10, [
        (0, "linear", REST),
        (1, "insine", LOW),
        (2, "outexpo", strike),
        (4, "outback", p(strike, rightArm={"pitch": -98, "bend": -2}, body={"yaw": 30})),
        (6, "outsine", p(strike, rightArm={"pitch": -88}, body={"yaw": 24})),
        (10, "inoutsine", REST),
    ], "Magu Magu: Dai Funka tapped: a fist of magma shot out of the fist, the other arm swung back against it.", ARMS)
    beats = [(0, "linear", REST), (6, "outexpo", DRAWN)]
    # the heavier the fist, the lower it hangs and the harder it shakes
    beats += tremble(DRAWN, 8, 120, 3, lambda b, s: p(b, rightArm={"roll": 20 + 2.5 * s, "pitch": 36 + 1.5 * s}, body={"roll": 1.2 * s, "yaw": -31 + s}))
    write_parts("magu_charge", 120, beats, "Magu Magu: the fist drawn back, swelling into a giant fist of magma.", ARMS)
    punch = p(rightArm=arm(-95, 4, 2, 0), leftArm=arm(16, 0, -16, -46), body={"yaw": 33, "bend": 6})
    write_parts("magu_release", 14, [
        (0, "constant", DRAWN),
        (1, "outexpo", punch),
        (4, "outback", p(punch, rightArm={"pitch": -101}, body={"yaw": 38, "bend": 7})),
        (8, "outsine", p(punch, rightArm={"pitch": -84}, body={"yaw": 28, "bend": 4})),
        (14, "inoutsine", REST),
    ], "Magu Magu: Dai Funka let go: the giant fist of magma driven out, the whole shoulder behind it.", ARMS)


def meigo():
    # the arm held out to the side as it turns to magma, then drawn back low with the whole shoulder behind it
    turns = p(rightArm=arm(-22, 0, 34, -52), leftArm=arm(-30, 0, -20, -40), body={"yaw": -12, "bend": -2})
    cocked = p(rightArm=arm(46, -2, 20, -84), leftArm=arm(-70, -8, -16, -16), body={"yaw": -40, "bend": 1})
    write_parts("magu_meigo_wind", 28, [(0, "linear", REST), (2, "outsine", turns), (5, "outexpo", cocked), (28, "constant", cocked)],
                "Magu Magu: Meigo: the arm turning to magma, drawn back low for the lunge.", ARMS)
    thrust = p(rightArm=arm(-91, 0, 2, 0), leftArm=arm(30, 0, -20, -52), body={"yaw": 36, "bend": 6})
    beats = [(0, "constant", cocked), (1, "outexpo", thrust), (3, "outback", p(thrust, rightArm={"pitch": -96}, body={"yaw": 42, "bend": 7}))]
    # they hang on it: the arm shakes as the magma runs down it (MeigoArt.HOLD ticks after the blow it bursts)
    beats += [(t, "linear", p(thrust, rightArm={"pitch": -93 + 2.0 * s, "roll": 2 + 2.0 * s}, body={"yaw": 39 + 1.2 * s, "roll": 0.9 * s, "bend": 7}))
              for t, s in ((5, 1), (7, -1), (9, 1))]
    # thrown back by the burst, the arm up and out, and let down as it cools
    kick = p(rightArm=arm(-122, 0, 16, -22), leftArm=arm(14, 0, -30, -30), body={"yaw": 6, "bend": -6})
    write_parts("magu_meigo", 24, beats + [
        (10, "linear", p(thrust, rightArm={"pitch": -91}, body={"yaw": 38, "bend": 6})),
        (12, "outexpo", kick),
        (16, "outsine", p(rightArm=arm(-52, 0, 20, -34), leftArm=arm(4, 0, -18, -26), body={"yaw": 2, "bend": -2})),
        (24, "inoutsine", REST),
    ], "Magu Magu: Meigo: the arm of magma driven straight through them, held there, and thrown back by its fist's burst.", ARMS)


def ryusei():
    # the raised fist up and out to the right of the head, never in it (with the arm up a positive roll tips it over the head)
    up = p(rightArm=arm(-168, 0, -22, -10), leftArm=arm(-10, 0, -26, -34), body={"bend": -7, "yaw": 10})
    # a punch up at tick 3 and every 6 ticks after, 15 in all (MaguMoves.THROW_FIRST, THROW_EVERY, THROWS_MOST), the fist drawn back to the
    # shoulder between them; held up after
    pulled = p(up, rightArm=arm(-104, 0, -12, -64), leftArm=arm(-34, 0, -22, -20), body={"bend": 0, "yaw": -8})
    beats = [(0, "linear", REST), (2, "insine", p(rightArm=arm(10, 0, 14, -90), body={"bend": 3, "yaw": -10})), (3, "outexpo", up)]
    for k in range(1, 15):
        t = 3 + 6 * k
        beats.append((t - 3, "inoutsine", pulled))
        beats.append((t, "outexpo", up))
    beats.append((96, "linear", up))
    write_parts("magu_sky", 96, beats, "Magu Magu: Ryusei Kazan: fist after fist of magma punched up at the sky while X is held.", ARMS)
    # let go: the arm swung down and out at where they will fall
    call = p(rightArm=arm(-78, 10, 6, -6), leftArm=arm(4, 0, -16, -34), body={"yaw": 16, "bend": 4})
    write_parts("magu_sky_end", 14, [(0, "constant", up), (3, "outexpo", call), (7, "outsine", p(call, rightArm={"pitch": -72})), (14, "inoutsine", REST)],
                "Magu Magu: the arm brought down, the fists of magma called down with it.", ARMS)


def hound():
    gather = p(rightArm=arm(34, 0, 18, -96), leftArm=mirror(arm(34, 0, 18, -96)), body={"bend": -4})
    loose = p(rightArm=arm(-88, -14, 8, -6), leftArm=mirror(arm(-88, -14, 8, -6)), body={"bend": 7})
    write_parts("magu_hound", 18, [
        (0, "linear", REST),
        (2, "insine", gather),
        (3, "outexpo", loose),
        (5, "outback", p(loose, rightArm={"pitch": -94}, leftArm={"pitch": -94}, body={"bend": 9})),
        # the arms opened as it tears away from them
        (10, "outsine", p(loose, rightArm={"pitch": -80, "yaw": -34, "roll": 34}, leftArm={"pitch": -80, "yaw": 34, "roll": -34}, body={"bend": 2})),
        (18, "inoutsine", REST),
    ], "Magu Magu: Inugami Guren: both arms thrust out, the hound of magma let loose.", ARMS)


def ground():
    up = p(rightArm=arm(-170, 0, 14, -34), leftArm=mirror(arm(-170, 0, 14, -34)), body={"bend": -9})
    down = p(rightArm=arm(-36, -10, 6, 0), leftArm=mirror(arm(-36, -10, 6, 0)), body={"bend": 9})
    pressed = p(down, rightArm={"pitch": -31}, leftArm={"pitch": -31}, body={"bend": 8})
    write_parts("magu_erupt", 22, [
        (0, "linear", REST),
        (2, "insine", up),
        (4, "outexpo", down),
        (6, "outsine", pressed),
        # held down while the ground gives, shaking with it
        (8, "linear", p(pressed, rightArm={"roll": 9}, leftArm={"roll": -3}, body={"roll": 1.5})),
        (10, "linear", p(pressed, rightArm={"roll": 3}, leftArm={"roll": -9}, body={"roll": -1.5})),
        (12, "linear", p(pressed, rightArm={"roll": 8}, leftArm={"roll": -4}, body={"roll": 1})),
        (14, "linear", pressed),
        (22, "inoutsine", REST),
    ], "Magu Magu: Bakuretsu Kazan: both fists brought down from over the head, held to the ground as it boils.", ARMS)
    slump = p(rightArm=arm(-4, 0, 24, -14), leftArm=mirror(arm(-4, 0, 24, -14)), body={"bend": 8})
    write_parts("magu_melt", 8, [(0, "linear", REST), (4, "insine", slump), (8, "constant", slump)],
                "Magu Magu: melting into magma, the arms gone heavy.", ARMS)
    risen = p(rightArm=arm(-14, 0, 112, -12), leftArm=mirror(arm(-14, 0, 112, -12)), body={"bend": -8})
    write_parts("magu_rise", 16, [(0, "constant", slump), (3, "outexpo", risen), (7, "outsine", p(risen, rightArm={"roll": 98}, leftArm={"roll": -98})),
                                  (16, "inoutsine", REST)],
                "Magu Magu: rising out of the magma, the arms thrown open.", ARMS)


def main():
    dai_funka()
    meigo()
    ryusei()
    hound()
    ground()
    names = sorted(n for n in WRITTEN if n.startswith("magu_"))
    java_poses(names, "MaguPoses", "tools/magu_anims.py", "the Magma fruit's animations' keyframes, for the swelling fist of magma")
    print(f"wrote {len(names)} Magma animations and their poses")


if __name__ == "__main__":
    main()

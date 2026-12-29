#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The Magu Magu no Mi's clips: every blow thrown with the whole turn of the shoulders and the arm's full length. Dai Funka's fists of magma
from either hand in turn, or one swelling low behind the hip and hurled round and out with the whole body; Meigo's arm cocked behind and
driven straight through; Ryusei Kazan punched up at the sky by both fists in turn and called down with both arms; Inugami Guren's jaws, one
arm over the other, thrust out and snapped shut; both fists brought down from over the head (Bakuretsu Kazan); the arms hanging as he melts
and thrown open as he rises (Magma Flow). A blow aims where the eyes do: the arm is turned back by as much as the body turns. Every strike
lands on the tick server/MaguMoves lands it (magu/LavaArms: a fist leaves the arm on 3, tapped or hurled; Meigo's on 1 and its burst on 10;
the sky's on 3 and every 6 after; the hound's on 3; the ground's on 4). No clip keys a leg, the head, nor the body's place or pitch
(tools/gura_anims.write_parts: the arms and the upper body only); no stance. These bodies have no waist, so nobody stoops: the back bends a
few degrees at the most.

Usage: python3 tools/magu_anims.py
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from gura_anims import ARMS, REST, tremble, write_parts  # noqa: E402
from style_anims import WRITTEN, arm, java_poses, mirror, p  # noqa: E402

TURN = 33


def other(q):
    """A pose with the sides changed."""
    out = {}
    for part, v in q.items():
        name = {"rightArm": "leftArm", "leftArm": "rightArm"}.get(part, part)
        out[name] = {k: -n if k in ("yaw", "roll") else n for k, n in v.items()}
    return out


# the fist at the ribs, the other arm out ahead; the blow, the shoulders gone all the way round
COCKED = p(rightArm=arm(44, -4, 20, -88), leftArm=arm(-76, -TURN, -6, -8), body={"yaw": -TURN, "bend": -2})
STRUCK = p(rightArm=arm(-91, TURN, 3, 0), leftArm=arm(44, 0, -16, -84), body={"yaw": TURN, "bend": 4})
# the giant fist hanging low behind the hip on a nearly straight arm
HAULED = p(rightArm=arm(50, 0, 30, -16), leftArm=arm(-78, -TURN, -6, -6), body={"yaw": -36, "bend": -3})


def both_hands(name, duration, beats, description):
    """A clip of the right hand's, and the same from the left (Dai Funka comes from either in turn)."""
    write_parts(name, duration, beats, description, ARMS)
    write_parts(name + "_l", duration, [(t, e, q if q is REST else other(q)) for t, e, q in beats], description[:-1] + ", off the left hand.", ARMS)


def dai_funka():
    beats = [
        (0, "constant", COCKED),
        (1, "linear", COCKED),
        (3, "outexpo", STRUCK),
        (5, "outsine", p(STRUCK, rightArm={"pitch": -95, "yaw": TURN + 5}, body={"yaw": TURN + 5, "bend": 5})),
        (8, "inoutsine", p(STRUCK, rightArm=arm(-70, 16, 6, -26), leftArm=arm(24, 0, -10, -48), body={"yaw": 16, "bend": 2})),
        (13, "inoutsine", REST),
    ]
    both_hands("magu_punch", 13, beats, "Magu Magu: Dai Funka tapped: a fist of magma shot off the fist, the shoulders all the way round.")
    beats = [(0, "linear", REST), (6, "outcubic", HAULED)]
    # the heavier the fist, the farther out it hangs and the harder it shakes
    beats += tremble(HAULED, 8, 120, 3, lambda b, s: p(b, rightArm={"roll": 35 + 1.6 * s, "pitch": 48 + 1.4 * s}, body={"roll": 1.0 * s, "yaw": -37 + s}))
    both_hands("magu_charge", 120, beats, "Magu Magu: the fist hauled low behind the hip, swelling into a giant fist of magma.")
    out = p(rightArm=arm(-22, 0, 80, -12), leftArm=arm(-60, -10, -18, -20), body={"yaw": -14, "bend": 0})
    both_hands("magu_release", 22, [
        (0, "constant", p(HAULED, rightArm={"roll": 35})),
        (1, "insine", out),
        (3, "outsine", p(STRUCK, rightArm=arm(-92, 36, 4, 0), body={"yaw": 36, "bend": 6})),
        (6, "outsine", p(STRUCK, rightArm=arm(-88, 26, -4, 0), leftArm=arm(52, 0, -22, -70), body={"yaw": 44, "bend": 8})),
        (11, "inoutsine", p(STRUCK, rightArm=arm(-66, 18, 0, -18), leftArm=arm(30, 0, -14, -50), body={"yaw": 28, "bend": 4})),
        (22, "inoutsine", REST),
    ], "Magu Magu: Dai Funka let go: the giant fist hurled round from behind and out ahead, the whole body behind it.")


def meigo():
    # the arm held out to the side as it turns to magma, then drawn back low with the whole shoulder behind it
    turns = p(rightArm=arm(-18, 0, 46, -40), leftArm=arm(-40, -12, -14, -30), body={"yaw": -14, "bend": -2})
    cocked = p(rightArm=arm(54, 0, 24, -62), leftArm=arm(-80, -38, -6, -6), body={"yaw": -38, "bend": 0})
    write_parts("magu_meigo_wind", 28, [(0, "linear", REST), (2, "outsine", turns), (5, "outcubic", cocked), (28, "constant", cocked)],
                "Magu Magu: Meigo: the arm turning to magma, drawn back low for the lunge.", ARMS)
    thrust = p(rightArm=arm(-90, 35, 2, 0), leftArm=arm(48, 0, -18, -76), body={"yaw": 35, "bend": 6})
    beats = [(0, "constant", cocked), (1, "outexpo", thrust), (3, "outsine", p(thrust, rightArm={"pitch": -93, "yaw": 38}, body={"yaw": 38, "bend": 7}))]
    # they hang on it: the arm shakes as the magma runs down it (MeigoArt.HOLD ticks after the blow it bursts)
    beats += [(t, "linear", p(thrust, rightArm={"pitch": -92 + 1.5 * s, "yaw": 38, "roll": 2 + 1.5 * s}, body={"yaw": 38 + 0.8 * s, "roll": 0.8 * s, "bend": 7}))
              for t, s in ((5, 1), (7, -1), (9, 1))]
    # thrown back by the burst, the arm up and out, and let down as it cools
    kick = p(rightArm=arm(-134, 14, -10, -14), leftArm=arm(20, 0, -34, -30), body={"yaw": 4, "bend": -7})
    write_parts("magu_meigo", 24, beats + [
        (10, "linear", p(thrust, rightArm={"pitch": -91, "yaw": 37}, body={"yaw": 37, "bend": 6})),
        (12, "outexpo", kick),
        (16, "inoutsine", p(rightArm=arm(-60, 6, 14, -30), leftArm=arm(8, 0, -16, -26), body={"yaw": 2, "bend": -2})),
        (24, "inoutsine", REST),
    ], "Magu Magu: Meigo: the arm of magma driven straight through them, held there, and thrown back by its fist's burst.", ARMS)


def ryusei():
    # one fist straight up beside the head, the other drawn down to the ribs (with the arm up a positive roll tips it over the head)
    up = p(rightArm=arm(-172, 0, -13, -2), leftArm=arm(36, 0, -20, -98), body={"bend": -6, "yaw": 16, "roll": -3})
    # as they change: the one coming down before the chest, the other starting up from under it
    change = p(rightArm=arm(-84, 0, 16, -84), leftArm=arm(-14, 0, -22, -122), body={"bend": 1, "yaw": -4})
    beats = [(0, "linear", REST), (1, "outsine", other(up) | {"leftArm": arm(-20, 0, -16, -60)}), (3, "outexpo", up)]
    # a punch up at tick 3 and every 6 ticks after, right and left in turn, 15 in all (MaguMoves.THROW_FIRST, THROW_EVERY, THROWS_MOST)
    for k in range(1, 15):
        t = 3 + 6 * k
        right = k % 2 == 0
        beats.append((t - 4, "outsine", other(up) if right else up))
        beats.append((t - 2, "insine", other(change) if right else change))
        beats.append((t, "outcubic", up if right else other(up)))
    beats.append((96, "linear", up))
    write_parts("magu_sky", 96, beats, "Magu Magu: Ryusei Kazan: fist after fist of magma punched up at the sky, right and left in turn, while X is held.", ARMS)
    # let go: both arms flung up and brought down together at where they will fall
    raised = p(rightArm=arm(-166, 0, -16, -8), leftArm=mirror(arm(-166, 0, -16, -8)), body={"bend": -9})
    call = p(rightArm=arm(-64, 14, 10, -4), leftArm=mirror(arm(-64, 14, 10, -4)), body={"bend": 9})
    write_parts("magu_sky_end", 15, [(0, "constant", raised), (1, "linear", raised), (4, "outcubic", call),
                                     (8, "outsine", p(call, rightArm={"pitch": -56}, leftArm={"pitch": -56}, body={"bend": 7})), (15, "inoutsine", REST)],
                "Magu Magu: both arms brought down, the fists of magma called down with them.", ARMS)


def hound():
    # its jaws: the right hand over the left, thrust out open, snapped shut, thrown open as it tears loose
    gather = p(rightArm=arm(-46, 10, 34, -122), leftArm=arm(24, 0, -26, -104), body={"bend": -5, "yaw": -8})
    jaws = p(rightArm=arm(-122, -16, 0, -6), leftArm=arm(-54, 18, 0, -8), body={"bend": 6})
    shut = p(rightArm=arm(-98, -18, 0, -4), leftArm=arm(-80, 20, 0, -4), body={"bend": 8})
    write_parts("magu_hound", 18, [
        (0, "linear", REST),
        (2, "outsine", gather),
        (3, "outexpo", jaws),
        (5, "insine", shut),
        (8, "outcubic", p(rightArm=arm(-126, 6, 0, -6), leftArm=arm(-44, -6, 0, -8), body={"bend": 1})),
        (11, "linear", p(rightArm=arm(-118, 8, 2, -10), leftArm=arm(-40, -8, -4, -12), body={"bend": 0})),
        (18, "inoutsine", REST),
    ], "Magu Magu: Inugami Guren: both arms thrust out as jaws and snapped shut, the hound of magma let loose.", ARMS)


def ground():
    up = p(rightArm=arm(-176, 0, 9, -24), leftArm=mirror(arm(-176, 0, 9, -24)), body={"bend": -10})
    down = p(rightArm=arm(-34, -13, 4, 0), leftArm=mirror(arm(-34, -13, 4, 0)), body={"bend": 11})
    pressed = p(down, rightArm={"pitch": -28}, leftArm={"pitch": -28}, body={"bend": 10})
    write_parts("magu_erupt", 22, [
        (0, "linear", REST),
        (2, "outsine", up),
        (4, "incubic", down),
        (6, "outsine", pressed),
        # held down while the ground gives, shaking with it
        (8, "linear", p(pressed, rightArm={"roll": 7}, leftArm={"roll": -1}, body={"roll": 1.5})),
        (10, "linear", p(pressed, rightArm={"roll": 1}, leftArm={"roll": -7}, body={"roll": -1.5})),
        (12, "linear", p(pressed, rightArm={"roll": 6}, leftArm={"roll": -2}, body={"roll": 1})),
        (14, "linear", pressed),
        (22, "inoutsine", REST),
    ], "Magu Magu: Bakuretsu Kazan: both fists brought down from over the head, held to the ground as it boils.", ARMS)
    slump = p(rightArm=arm(-46, -34, 0, -40), leftArm=mirror(arm(-46, -34, 0, -40)), body={"bend": 10})
    write_parts("magu_melt", 8, [(0, "linear", REST), (4, "insine", slump), (8, "constant", slump)],
                "Magu Magu: melting into magma, the arms folding in heavy.", ARMS)
    risen = p(rightArm=arm(-28, 0, 116, -8), leftArm=mirror(arm(-28, 0, 116, -8)), body={"bend": -9})
    write_parts("magu_rise", 18, [(0, "constant", slump), (3, "outcubic", risen), (8, "outsine", p(risen, rightArm={"roll": 104}, leftArm={"roll": -104}, body={"bend": -7})),
                                  (18, "inoutsine", REST)],
                "Magu Magu: rising out of the magma, both arms thrown open.", ARMS)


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

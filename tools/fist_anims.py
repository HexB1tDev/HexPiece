#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""Kingbreaker's clips and those of two fists meeting (fist/KingRules, fist/MeetRules).

- fist_hold: M held: wound up like a pitcher: the elbow drawn back at the shoulder's height, the fist cocked beside the ear, the left arm out
  ahead at the target, the chest opened; it sinks further back as it fills and shakes harder;
- fist_tap: M tapped: a short wind-up and a straight right on tick 5 (KingRules.TAP_AT);
- fist_throw: M let go of: out of the hold, the straight right on tick 3 (KingRules.HELD_AT), driven through;
- fist_gather: the meeting's first act: the leap back, the fist cocked beside the ear, and held so through the run at each other (the legs are
  the game's own: whoever runs, runs);
- fist_press: the two fists against each other: the right arm locked out ahead, the left drawn in, both straining;
- fist_give: the bar at the other side: the arm buckling at the elbow;
- fist_win: the winner's fist driven through.
Everybody stands upright (the body's bend within a few degrees); no leg, no head is keyed (tools/gura_anims.write_parts).

Writes src/main/resources/assets/hexhaki/player_animation/fist_<name>.json and their keyframes for client/npc/KingPoses (StylePoser samples
them: the force on the fist is drawn where the posed fist is, client/FirstPersonLight.fist).
Usage: python3 tools/fist_anims.py      (then judge: tools/anim_preview.py, tools/dev/moves.sh KingShots)
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import anim  # noqa: E402
from gura_anims import ANIM_DIR, ARMS, REST, write_parts  # noqa: E402
from style_anims import WRITTEN, arm, java_poses, p  # noqa: E402

FULL = 30
TAP_AT = 5
HELD_AT = 3
GATHER = 26
BREAKS = 16

DRAWN = p(rightArm=arm(-19, 42, 86, -67), leftArm=arm(-80, 14, -6, -14), body={"yaw": -36, "bend": -4})
# full: the shoulder turned further away, the fist a hand's breadth further back
FULLY = p(rightArm=arm(-17, 39, 91, -62), leftArm=arm(-84, 22, -6, -6), body={"yaw": -46, "bend": -7})
STRIKE = p(rightArm=arm(-93, 5, 3, 0), leftArm=arm(22, 0, -16, -62), body={"yaw": 34, "bend": 3})
LOW = p(FULLY, leftArm=arm(-66, 16, -10, -34), body={"yaw": -40, "bend": -2})
# the fist coming past the cheek, the shoulder brought round
PAST = p(rightArm=arm(-18, 10, 78, -112), leftArm=arm(-46, 10, -12, -56), body={"yaw": -8, "bend": 0})
# the arm locked out at the middle between the two: turned in with the shoulder, so that two right fists meet knuckle to knuckle
PRESS = p(rightArm=arm(-90, 3, 0, -4), leftArm=arm(20, 0, -22, -78), body={"yaw": 30, "bend": 4})


def between(a, b, k):
    """The pose {k} (0 to 1) of the way from {a} to {b} (the same parts and channels in both)."""
    return {part: {c: v + (b[part][c] - v) * k for c, v in values.items()} for part, values in a.items()}


def shaken(base, start, end, every, grows, to=None, by=1):
    """{base} trembling from {start} to {end}, harder the further {grows}(tick) says (0 to 1); on the way to {to} until {by}."""
    beats = []
    sign = 1
    for t in range(start, end + 1, every):
        k = grows(t)
        q = base if to is None else between(base, to, min(1.0, (t - start) / max(1, by - start)))
        a = q["rightArm"]
        beats.append((t, "inoutsine", p(q, rightArm={"roll": a["roll"] + 2.4 * k * sign, "bend": a["bend"] - 2.5 * k * sign},
                                        body={"roll": 1.1 * k * sign})))
        sign = -sign
    return beats


def hold():
    wind = p(rightArm=arm(-22, 22, 44, -74), leftArm=arm(-44, 4, -8, -30), body={"yaw": -16, "bend": 0})
    beats = [(0, "linear", REST), (3, "insine", wind), (7, "outback", DRAWN)]
    beats += shaken(DRAWN, 9, 119, 2, lambda t: 0.25 + 0.75 * min(1.0, t / FULL), FULLY, FULL)
    write_parts("fist_hold", 120, beats, "Kingbreaker held: the fist cocked beside the ear, the other arm out ahead, sinking back and shaking as it fills.", ARMS)


def tap():
    wind = p(rightArm=arm(34, -10, 20, -94), leftArm=arm(-58, -10, -10, -18), body={"yaw": -26, "bend": -2})
    write_parts("fist_tap", 17, [
        (0, "linear", REST),
        (3, "outsine", wind),
        (TAP_AT, "outexpo", STRIKE),
        (8, "outback", p(STRIKE, rightArm={"pitch": -96}, body={"yaw": 37})),
        (17, "inoutsine", REST),
    ], "Kingbreaker tapped: a short wind-up and a straight right.", ARMS)


def throw():
    write_parts("fist_throw", 22, [
        (0, "constant", FULLY),
        (1, "insine", p(FULLY, rightArm={"bend": -70}, body={"yaw": -49})),
        (2, "outsine", PAST),
        (HELD_AT, "outexpo", STRIKE),
        (6, "outback", p(STRIKE, rightArm={"pitch": -98}, body={"yaw": 42, "bend": 5})),
        (12, "linear", p(STRIKE, rightArm={"pitch": -97}, body={"yaw": 41, "bend": 5})),
        (22, "inoutsine", REST),
    ], "Kingbreaker let go of: out of the hold, a straight right driven through.", ARMS)


def gather():
    beats = [(0, "linear", REST), (3, "outsine", p(rightArm=arm(-40, 14, 32, -84), leftArm=arm(-52, -4, -10, -70), body={"yaw": -6, "bend": 2})),
             (9, "outback", LOW)]
    beats += shaken(LOW, 11, 119, 2, lambda t: 0.3 + 0.7 * min(1.0, t / GATHER))
    write_parts("fist_gather", 120, beats, "Two fists about to meet: the leap back, the fist cocked beside the ear, held through the run.", ARMS)


def press():
    beats = [(0, "constant", p(PRESS, rightArm={"pitch": -92, "bend": 0}, body={"yaw": 34})),
             (2, "outexpo", p(PRESS, rightArm={"pitch": -88, "bend": -14}, body={"yaw": 25})), (5, "outsine", PRESS)]
    beats += shaken(PRESS, 7, 299, 2, lambda t: 0.8)
    write_parts("fist_press", 300, beats, "Two fists against each other: the arm locked out ahead, straining.", ARMS)


def give():
    write_parts("fist_give", 40, [
        (0, "constant", PRESS),
        (4, "outsine", p(PRESS, rightArm={"pitch": -80, "bend": -34}, body={"yaw": 18, "bend": 0})),
        (6, "inoutsine", p(PRESS, rightArm={"pitch": -83, "bend": -28}, body={"yaw": 20, "bend": 0})),
        (BREAKS, "insine", p(rightArm=arm(-62, 10, 8, -76), leftArm=arm(-8, 0, -30, -40), body={"yaw": 2, "bend": -5})),
        (BREAKS + 3, "outexpo", p(rightArm=arm(-46, 40, 58, -20), leftArm=arm(-46, -40, -58, -20), body={"yaw": -6, "bend": -8})),
        (40, "inoutsine", REST),
    ], "Two fists against each other: the arm giving way.", ARMS)


def win():
    write_parts("fist_win", 44, [
        (0, "constant", PRESS),
        (4, "outsine", p(PRESS, rightArm={"pitch": -91, "bend": -8}, body={"yaw": 26})),
        (BREAKS - 3, "insine", p(PRESS, rightArm={"pitch": -86, "bend": -24}, body={"yaw": 16})),
        (BREAKS, "outexpo", p(STRIKE, rightArm={"pitch": -94}, body={"yaw": 42, "bend": 5})),
        (BREAKS + 14, "linear", p(STRIKE, rightArm={"pitch": -95}, body={"yaw": 43, "bend": 5})),
        (44, "inoutsine", REST),
    ], "Two fists against each other: the winner's driven through.", ARMS)


def fist(q):
    """Where the right fist's end is, from the feet: {to the right, up, ahead} (blocks)."""
    full = {part: {c: 0.0 for c in channels} for part, channels in anim.CHANNELS.items()}
    for part, values in q.items():
        full[part].update(values)
    end = anim.skeleton(full)["rightArm"][-1]
    return tuple(round(v / 16 * 0.9375, 3) for v in (-end[0], 24 - end[1], -end[2]))


def main():
    hold()
    tap()
    throw()
    gather()
    press()
    give()
    win()
    java_poses([n for n in WRITTEN if n.startswith("fist_")], "KingPoses", "tools/fist_anims.py", "Kingbreaker's animations' keyframes, for the force drawn on the fist")
    print("fist: held", fist(DRAWN), "thrown", fist(STRIKE), "gathered", fist(LOW), "pressed", fist(PRESS), ANIM_DIR)


if __name__ == "__main__":
    main()

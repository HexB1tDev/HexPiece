#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""6.5.7: the Mera Mera no Mi's animations.

Writes src/main/resources/assets/hexhaki/player_animation/mera_<move>.json and their keyframes for client/npc/MeraPoses (StylePoser
samples them: the arm of fire is drawn from the posed shoulder to the posed fist, client/mera/MeraFx). Ace's way: the right arm held
straight out at the foe while it catches fire, trembling as the fire grows, and the fist of fire driven out of it (Flaming Fist); the arm
flung out ahead, open, scattering the fireflies (Fireflies); a twist of the body as the flames carry it away (Ace); both arms drawn back
over the shoulders and swept forward one after the other, a lance from each (Flaming Lances); one arm raised straight up under the Sun as
it grows, and brought down to throw it (The Sun). Every beat lands on the tick server/MeraMoves lands it (the fist on 0 of mera_fist, the
fireflies on 3, the lances on 3 and 5, the Sun on 0 of mera_sun_throw). No clip keys a leg, nor the body's place or pitch
(tools/gura_anims.write_parts: the arms and the upper body only); never the head; no stance. These bodies have no waist, so nobody stoops:
the back bends a few degrees at the most.

Usage: python3 tools/mera_anims.py
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from gura_anims import ARMS, REST, tremble, write_parts  # noqa: E402
from style_anims import WRITTEN, arm, java_poses, mirror, p  # noqa: E402

# the right arm straight out at the foe, the left drawn back to the side for balance
POINTED = p(rightArm=arm(-90, 4, 2, -2), leftArm=arm(-18, 0, -18, -36), body={"yaw": 20, "bend": 1})
# the arm straight up under the Sun, a little out from the head; the left out low for balance
RAISED = p(rightArm=arm(-172, 0, -12, -2), leftArm=arm(-14, 0, -26, -18), body={"bend": -4, "yaw": 6})


def fist():
    # the fist drawn in to the shoulder as it catches, then thrust out at the foe, burning
    drawn = p(rightArm=arm(-34, -8, 16, -92), leftArm=arm(-40, -6, -10, -22), body={"yaw": -16, "bend": -1})
    beats = [(0, "linear", REST), (3, "outsine", drawn), (6, "outback", POINTED)]
    # the fire building in the arm: a tremble that grows to the moment the fist goes (MeraMoves.FIST_CHARGE, 40)
    beats += tremble(POINTED, 8, 40, 2, lambda b, s: p(b, rightArm={"roll": 2 + 2.5 * s, "pitch": -90 + 1.2 * s},
                                                      body={"roll": 0.8 * s}))
    write_parts("mera_fist_charge", 44, beats, "Mera Mera: Flaming Fist: the arm held out at the foe, catching fire.", ARMS)
    punch = p(rightArm=arm(-92, 6, 2, 0), leftArm=arm(22, 0, -16, -52), body={"yaw": 33, "bend": 5})
    write_parts("mera_fist", 16, [
        (0, "constant", p(POINTED, rightArm=arm(-78, 0, 8, -46), body={"yaw": 2, "bend": -1})),
        (1, "outexpo", punch),
        # its kick runs back up the arm
        (3, "outsine", p(punch, rightArm={"pitch": -104, "bend": -10}, body={"yaw": 26, "bend": -2})),
        (6, "outback", p(punch, rightArm={"pitch": -96, "bend": -2}, body={"yaw": 30, "bend": 2})),
        (9, "outsine", p(punch, rightArm={"pitch": -84, "bend": -8}, leftArm=arm(6, 0, -14, -34), body={"yaw": 22, "bend": 1})),
        (16, "inoutsine", REST),
    ], "Mera Mera: Flaming Fist: the fist of fire driven out of the burning arm, its kick running back up it.", ARMS)


def fireflies():
    wound = p(rightArm=arm(-46, -30, 14, -76), leftArm=arm(-14, 0, -20, -34), body={"yaw": -20, "bend": 1})
    flung = p(rightArm=arm(-96, 30, -6, 0), leftArm=arm(6, 0, -26, -36), body={"yaw": 24, "bend": 3})
    write_parts("mera_fireflies", 18, [
        (0, "linear", REST),
        (2, "outsine", wound),
        (3, "outexpo", flung),
        # the open hand carried on round with them, then left hanging a moment
        (7, "outsine", p(flung, rightArm={"yaw": 48, "pitch": -88}, body={"yaw": 30, "bend": 2})),
        (11, "inoutsine", p(flung, rightArm={"yaw": 42, "pitch": -76, "bend": -10}, leftArm=arm(-2, 0, -14, -24), body={"yaw": 20, "bend": 1})),
        (18, "inoutsine", REST),
    ], "Mera Mera: Fireflies: the arm swept out ahead, the hand open, scattering little flames far and wide.", ARMS)


def ace():
    # come back out of the flames: the arms thrown open and settling, the body unwinding from a twist
    open_ = p(rightArm=arm(-24, 0, 72, -12), leftArm=mirror(arm(-24, 0, 72, -12)), body={"yaw": -22, "bend": -4})
    write_parts("mera_ace", 14, [
        (0, "constant", p(rightArm=arm(-8, 0, 26, -44), leftArm=mirror(arm(-8, 0, 26, -44)), body={"yaw": 34, "bend": 5})),
        (2, "outexpo", open_),
        (5, "outsine", p(open_, rightArm={"roll": 60, "bend": -18}, leftArm={"roll": -60, "bend": -18}, body={"yaw": -14, "bend": -3})),
        (14, "inoutsine", REST),
    ], "Mera Mera: Ace: gone in a burst of flame and back where the eyes were, the arms thrown open.", ARMS)


def lances():
    # both hands drawn back low behind the hips, open, then swept forward one after the other: the right's lance on 3, the left's
    # on 5 (a swipe from below and behind never crosses the head)
    back = p(rightArm=arm(48, 10, 28, -30), leftArm=mirror(arm(48, 10, 28, -30)), body={"bend": -5})
    right = p(back, rightArm=arm(-90, -10, 2, -2), body={"yaw": 24, "bend": 3})
    both = p(right, rightArm=arm(-58, -14, 6, -24), leftArm=mirror(arm(-90, -10, 2, -2)), body={"yaw": -24, "bend": 4})
    write_parts("mera_lances", 20, [
        (0, "linear", REST),
        (2, "outsine", back),
        (3, "outexpo", right),
        (5, "outexpo", both),
        (8, "outsine", p(both, rightArm={"pitch": -40, "bend": -30}, leftArm={"pitch": -78, "yaw": 16, "bend": -6}, body={"yaw": -20, "bend": 2})),
        (20, "inoutsine", REST),
    ], "Mera Mera: Flaming Lances: both arms swept forward, one after the other, a lance of fire hurled from each.", ARMS)


def sun():
    beats = [(0, "linear", REST), (2, "outsine", p(rightArm=arm(14, 0, 16, -86), body={"bend": 2, "yaw": -10})), (5, "outback", RAISED)]
    # held up while B is (MeraMoves.SUN_HOLD_MOST, 200): the arm braced under the growing fire, sinking a little under it and pushing back
    beats += tremble(RAISED, 8, 200, 4, lambda b, s: p(b, rightArm={"roll": -12 + 1.5 * s, "bend": -5 - 3 * s}, body={"roll": 0.8 * s, "bend": -4 + 0.8 * s}))
    write_parts("mera_sun", 204, beats, "Mera Mera: The Sun: the arm raised, a sun of fire gathering over the hand.", ARMS)
    thrown = p(rightArm=arm(-76, 8, 6, -4), leftArm=arm(24, 0, -20, -40), body={"bend": 5, "yaw": 26})
    write_parts("mera_sun_throw", 20, [
        (0, "constant", p(RAISED, rightArm=arm(-184, 0, -14, -24), body={"bend": -7, "yaw": -8})),
        (2, "outexpo", thrown),
        (5, "outsine", p(thrown, rightArm={"pitch": -58}, body={"bend": 6, "yaw": 30})),
        (10, "inoutsine", p(thrown, rightArm=arm(-38, 4, 8, -20), leftArm=arm(8, 0, -16, -30), body={"bend": 4, "yaw": 18})),
        (20, "inoutsine", REST),
    ], "Mera Mera: The Sun: the arm hurled down, the Sun thrown.", ARMS)


def main():
    fist()
    fireflies()
    ace()
    lances()
    sun()
    names = sorted(n for n in WRITTEN if n.startswith("mera_"))
    java_poses(names, "MeraPoses", "tools/mera_anims.py", "the Mera fruit's animations' keyframes, for the arm of fire")
    print(f"wrote {len(names)} Mera animations and their poses")


if __name__ == "__main__":
    main()

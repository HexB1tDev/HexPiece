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
(tools/gura_anims.write_parts: the arms and the upper body only); never the head; no stance.

Usage: python3 tools/mera_anims.py
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from gura_anims import ARMS, REST, tremble, write_parts  # noqa: E402
from style_anims import WRITTEN, arm, java_poses, mirror, p  # noqa: E402

# the right arm straight out at the foe, the left drawn back to the side for balance
POINTED = p(rightArm=arm(-90, 4, 2, -2), leftArm=arm(-18, 0, -18, -36), body={"yaw": 18, "bend": 4})
# the arm straight up under the Sun, a little out from the head; the left out low for balance
RAISED = p(rightArm=arm(-172, 0, -12, -2), leftArm=arm(-14, 0, -26, -18), body={"bend": -6, "yaw": 4})


def fist():
    beats = [(0, "linear", REST), (4, "outexpo", POINTED)]
    # the fire building in the arm: a tremble that grows to the moment the fist goes (MeraMoves.FIST_CHARGE, 40)
    beats += tremble(POINTED, 6, 40, 2, lambda b, s: p(b, rightArm={"roll": 2 + 2.5 * s, "pitch": -90 + 1.2 * s},
                                                      body={"roll": 0.8 * s}))
    write_parts("mera_fist_charge", 44, beats, "Mera Mera: Flaming Fist: the arm held out at the foe, catching fire.", ARMS)
    punch = p(rightArm=arm(-92, 6, 2, 0), leftArm=arm(8, 0, -16, -44), body={"yaw": 30, "bend": 8})
    write_parts("mera_fist", 14, [
        (0, "constant", p(POINTED, rightArm={"bend": -24}, body={"yaw": 10})),
        (1, "outexpo", punch),
        (5, "outback", p(punch, rightArm={"pitch": -97}, body={"yaw": 33})),
        (14, "inoutsine", REST),
    ], "Mera Mera: Flaming Fist: the fist of fire driven out of the burning arm.", ARMS)


def fireflies():
    wound = p(rightArm=arm(-40, -30, 18, -70), leftArm=arm(-10, 0, -20, -30), body={"yaw": -14, "bend": 4})
    flung = p(rightArm=arm(-96, 24, -6, 0), leftArm=arm(-20, 0, -24, -30), body={"yaw": 20, "bend": 6})
    write_parts("mera_fireflies", 16, [
        (0, "linear", REST),
        (2, "insine", wound),
        (3, "outexpo", flung),
        (7, "outsine", p(flung, rightArm={"yaw": 34, "pitch": -92}, body={"yaw": 24})),
        (16, "inoutsine", REST),
    ], "Mera Mera: Fireflies: the arm flung out ahead, open, scattering little flames far and wide.", ARMS)


def ace():
    # come back out of the flames: the arms thrown open and settling, the body unwinding from a twist
    open_ = p(rightArm=arm(-30, 0, 70, -10), leftArm=mirror(arm(-30, 0, 70, -10)), body={"yaw": -20, "bend": -4})
    write_parts("mera_ace", 12, [
        (0, "constant", p(rightArm=arm(-8, 0, 30, -40), leftArm=mirror(arm(-8, 0, 30, -40)), body={"yaw": 30, "bend": 10})),
        (2, "outexpo", open_),
        (12, "inoutsine", REST),
    ], "Mera Mera: Ace: gone in a burst of flame and back where the eyes were, the arms thrown open.", ARMS)


def lances():
    # both hands drawn back low behind the hips, open, then swept forward one after the other: the right's lance on 3, the left's
    # on 5 (a swipe from below and behind never crosses the head)
    back = p(rightArm=arm(44, 10, 28, -26), leftArm=mirror(arm(44, 10, 28, -26)), body={"bend": -4})
    right = p(back, rightArm=arm(-86, -16, 2, -2), body={"yaw": 16, "bend": 6})
    both = p(right, leftArm=mirror(arm(-86, -16, 2, -2)), body={"yaw": -12, "bend": 10})
    write_parts("mera_lances", 18, [
        (0, "linear", REST),
        (2, "insine", back),
        (3, "outexpo", right),
        (5, "outexpo", both),
        (9, "outsine", p(both, rightArm={"pitch": -66, "yaw": -24}, leftArm={"pitch": -66, "yaw": 24}, body={"yaw": 0, "bend": 12})),
        (18, "inoutsine", REST),
    ], "Mera Mera: Flaming Lances: both arms swept forward, a lance of fire hurled from each.", ARMS)


def sun():
    beats = [(0, "linear", REST), (2, "insine", p(rightArm=arm(10, 0, 14, -80), body={"bend": 4})), (5, "outexpo", RAISED)]
    # held up while B is (MeraMoves.SUN_HOLD_MOST, 200): the arm braced under the growing fire
    beats += tremble(RAISED, 8, 200, 4, lambda b, s: p(b, rightArm={"roll": -12 + 1.5 * s}, body={"roll": 0.6 * s}))
    write_parts("mera_sun", 204, beats, "Mera Mera: The Sun: the arm raised, a sun of fire gathering over the hand.", ARMS)
    thrown = p(rightArm=arm(-70, 10, 8, -6), leftArm=arm(10, 0, -18, -30), body={"bend": 16, "yaw": 16})
    write_parts("mera_sun_throw", 16, [
        (0, "constant", RAISED),
        (2, "outexpo", thrown),
        (6, "outsine", p(thrown, rightArm={"pitch": -60}, body={"bend": 18})),
        (16, "inoutsine", REST),
    ], "Mera Mera: The Sun: the arm brought down, the Sun thrown.", ARMS)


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

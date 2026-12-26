#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The Suna Suna no Mi's attack animations.

Writes src/main/resources/assets/hexhaki/player_animation/suna_<move>.json for the moves the arms make: the right arm raised while the
sand hones itself along it (gather) and cut down (Desert Spada, Desert La Spada), swept from the right round to the left (Barjan), the
palm held out under the little vortex (Sables) and the throw of it or of the ball (throw, pesado), the hand driven down at the ground and
the sand drawn in under it (Desert Girasole). Ground Death, Sand Flight, the reforming and the settling are the pack's own
(tools/suna_bake.py). Every beat lands on the tick server/SunaMoves lands it (Suna.STRIKE: 4, 6, 6, 10; a held move one later). No clip
keys a leg, nor the body's place or pitch (tools/gura_anims.write_parts), never the head. These bodies have no waist, so nobody stoops:
the back bends a few degrees at the most.

Usage: python3 tools/suna_anims.py
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from gura_anims import ARMS, REST, tremble, write_parts  # noqa: E402
from style_anims import WRITTEN, arm, p  # noqa: E402

# the arm raised, the sand honing itself into a blade along it; the left hand low for balance
RAISED = p(rightArm=arm(-138, 0, 10, -14), leftArm=arm(-12, 0, -20, -26), body={"yaw": -12, "bend": -3})
# the palm held out ahead at the height of the chest, the vortex standing over it
PALM = p(rightArm=arm(-74, 4, 8, -20), leftArm=arm(4, 0, -12, -16), body={"yaw": 8, "bend": -1})


def spada():
    beats = [(0, "linear", REST), (4, "outback", RAISED)]
    beats += tremble(RAISED, 7, 61, 3, lambda b, s: p(b, rightArm={"roll": 10 + 1.4 * s, "bend": -14 - 1.5 * s}, body={"roll": 0.6 * s}))
    write_parts("suna_gather", 64, beats, "Suna Suna: Desert Spada: the arm raised, the sand honing itself into a blade along it.", ARMS)
    # cut down in front of the shoulder, the shoulder driven in behind it
    over = p(rightArm=arm(-168, 0, 6, -24), leftArm=arm(-30, 0, -12, -20), body={"yaw": -16, "bend": -6})
    cut = p(rightArm=arm(-58, 6, 2, -2), leftArm=arm(24, 0, -18, -34), body={"yaw": 28, "bend": 6})
    write_parts("suna_spada", 15, [
        (0, "constant", RAISED),
        (2, "outsine", over),
        (4, "outexpo", cut),
        (6, "outsine", p(cut, rightArm={"pitch": -34, "bend": -4}, body={"yaw": 33, "bend": 6})),
        (9, "inoutsine", p(cut, rightArm={"pitch": -26, "bend": -10}, leftArm=arm(12, 0, -12, -26), body={"yaw": 24, "bend": 3})),
        (15, "inoutsine", REST),
    ], "Suna Suna: Desert Spada: the arm cut down, a blade of sand leaving it.", ARMS)
    # the great one: cut from high on the right down and across low, four blades fanning out of the sweep
    wide = p(rightArm=arm(-140, 0, 20, -16), leftArm=arm(-34, 0, -10, -24), body={"yaw": -26, "bend": -6})
    fan = p(rightArm=arm(-62, -14, 4, -2), leftArm=arm(30, 0, -26, -34), body={"yaw": 34, "bend": 7})
    write_parts("suna_la_spada", 20, [
        (0, "constant", RAISED),
        (3, "outsine", wide),
        (5, "outexpo", fan),
        (8, "outsine", p(fan, rightArm={"pitch": -36, "yaw": -18, "bend": -6}, body={"yaw": 40, "bend": 7})),
        (13, "inoutsine", p(fan, rightArm=arm(-24, -8, 4, -14), leftArm=arm(14, 0, -14, -28), body={"yaw": 26, "bend": 3})),
        (20, "inoutsine", REST),
    ], "Suna Suna: Desert La Spada: the arm swept down from the right, four blades of sand fanning out of it.", ARMS)


def barjan():
    drawn = p(rightArm=arm(-30, 0, 74, -18), leftArm=arm(-26, 0, -8, -30), body={"yaw": -34, "bend": -3})
    round_ = p(rightArm=arm(-90, 0, 4, -4), leftArm=arm(14, 0, -16, -28), body={"yaw": 6, "bend": 2})
    past = p(rightArm=arm(-86, -34, 2, -8), leftArm=arm(26, 0, -24, -30), body={"yaw": 38, "bend": 4})
    write_parts("suna_barjan", 23, [
        (0, "linear", REST),
        (5, "outsine", drawn),
        (8, "insine", round_),
        (11, "outexpo", past),
        (15, "outsine", p(past, rightArm={"pitch": -66, "yaw": -30, "bend": -18}, body={"yaw": 30, "bend": 3})),
        (23, "inoutsine", REST),
    ], "Suna Suna: Barjan: the arm swept from the right round to the left, a crescent of sand flung round with it.", ARMS)


def sables():
    beats = [(0, "linear", REST), (5, "outback", PALM)]
    for t, s in zip(range(12, 67, 9), (1, -1) * 4):
        beats.append((t, "inoutsine", p(PALM, rightArm={"pitch": -74 - 3 * s, "bend": -20 + 4 * s}, body={"roll": 0.8 * s})))
    beats.append((66, "inoutsine", PALM))
    write_parts("suna_sables", 66, beats, "Suna Suna: Sables: the palm held out, a little vortex of sand turning over it.", ARMS)
    drawn = p(rightArm=arm(-46, -8, 22, -84), leftArm=arm(-44, -6, -8, -22), body={"yaw": -22, "bend": -3})
    thrown = p(rightArm=arm(-96, 4, 2, 0), leftArm=arm(22, 0, -18, -40), body={"yaw": 30, "bend": 5})
    write_parts("suna_throw", 16, [
        (0, "constant", PALM),
        (3, "outsine", drawn),
        (6, "outexpo", thrown),
        (9, "outsine", p(thrown, rightArm={"pitch": -80, "bend": -8}, body={"yaw": 26, "bend": 3})),
        (16, "inoutsine", REST),
    ], "Suna Suna: Sables: the vortex thrown out of the palm.", ARMS)
    heavy = p(drawn, rightArm=arm(-34, -8, 28, -92), body={"yaw": -30, "bend": -5})
    write_parts("suna_pesado", 21, [
        (0, "constant", PALM),
        (4, "outsine", heavy),
        (7, "outexpo", p(thrown, body={"yaw": 36, "bend": 7})),
        # the push of it runs back up the arm
        (9, "outsine", p(thrown, rightArm={"pitch": -106, "bend": -14}, body={"yaw": 28, "bend": -2})),
        (13, "inoutsine", p(thrown, rightArm={"pitch": -82, "bend": -8}, leftArm=arm(8, 0, -14, -30), body={"yaw": 22, "bend": 2})),
        (21, "inoutsine", REST),
    ], "Suna Suna: Sables Pesado: the ball of pressed sand hurled off the palm.", ARMS)


def girasole():
    high = p(rightArm=arm(-158, 0, 12, -20), leftArm=arm(-20, 0, -16, -24), body={"yaw": -14, "bend": -5})
    down = p(rightArm=arm(-36, 2, 6, 0), leftArm=arm(16, 0, -26, -30), body={"yaw": 20, "bend": 8})
    beats = [(0, "linear", REST), (6, "outsine", high), (10, "outexpo", down)]
    beats += tremble(down, 13, 22, 3, lambda b, s: p(b, rightArm={"pitch": -38 - 2 * s, "roll": 6 + 2 * s}, body={"roll": 0.8 * s}))
    beats += [
        # the hand closed and drawn up: the ground pulled in under it
        (31, "inoutsine", p(rightArm=arm(-58, 6, 8, -58), leftArm=arm(4, 0, -12, -20), body={"yaw": -10, "bend": -2})),
        (44, "inoutsine", REST),
    ]
    write_parts("suna_girasole", 44, beats, "Suna Suna: Desert Girasole: the hand driven down at the ground, the sand drawn in under it.", ARMS)


def main():
    spada()
    barjan()
    sables()
    girasole()
    print(f"wrote {len([n for n in WRITTEN if n.startswith('suna_')])} Suna animations")


if __name__ == "__main__":
    main()

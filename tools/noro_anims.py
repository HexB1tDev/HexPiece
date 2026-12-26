#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The Noro Noro no Mi's animations.

Writes src/main/resources/assets/hexhaki/player_animation/noro_<move>.json: both palms thrust out together for a burst (photon), held out
for the beam and the great wave and let go (beam, spread, end), the mirror drawn in the air and sent off with a push of the palm (mirror,
send), the fingers snapped above the shoulder (snap), the arms thrown open for the field and drawn in to call it back (field, fold).
Every beat lands on the tick server/NoroMoves lands it. No clip keys a leg, nor the body's place or pitch
(tools/gura_anims.write_parts), never the head. These bodies have no waist, so nobody stoops: the back bends a few degrees at the most.

Usage: python3 tools/noro_anims.py
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from gura_anims import ARMS, REST, tremble, write_parts  # noqa: E402
from style_anims import WRITTEN, arm, p  # noqa: E402

# both palms out ahead, side by side at the height of the chest: what everything pours out of
PALMS = p(rightArm=arm(-88, -20, 0, -5), leftArm=arm(-88, 20, 0, -5), body={"yaw": 0, "bend": 3})
# the hands drawn back to the ribs, elbows out
DRAWN = p(rightArm=arm(-34, 8, 14, -84), leftArm=arm(-34, -8, -14, -84), body={"yaw": 0, "bend": -5})


def photon():
    write_parts("noro_photon", 11, [
        (0, "linear", REST),
        (2, "outsine", DRAWN),
        (3, "outexpo", PALMS),
        (5, "outsine", p(PALMS, rightArm={"pitch": -96, "bend": -16}, leftArm={"pitch": -96, "bend": -16}, body={"bend": -2})),
        (11, "inoutsine", REST),
    ], "Noro Noro: Noroma Photon: both palms thrust out, a burst of photons leaving them.", ARMS)


def pour(name, ticks, text, wide):
    held = p(PALMS, rightArm={"yaw": -20 + wide, "bend": -8}, leftArm={"yaw": 20 - wide, "bend": -8})
    beats = [(0, "linear", REST), (2, "outsine", DRAWN), (5, "outback", held)]
    beats += tremble(held, 8, ticks - 3, 3, lambda b, s: p(b, rightArm={"pitch": -88 + 1.1 * s, "bend": -9 - 1.6 * s}, leftArm={"pitch": -88 - 1.1 * s, "bend": -9 + 1.6 * s},
                                                          body={"bend": 2 + 0.6 * s}))
    write_parts(name, ticks, beats, text, ARMS)


def end():
    write_parts("noro_end", 11, [
        (0, "constant", PALMS),
        (2, "outexpo", p(rightArm=arm(-98, -2, 12, -30), leftArm=arm(-98, 2, -12, -30), body={"yaw": 0, "bend": -5})),
        (5, "inoutsine", p(rightArm=arm(-52, 0, 10, -22), leftArm=arm(-52, 0, -10, -22), body={"yaw": 0, "bend": -2})),
        (11, "inoutsine", REST),
    ], "Noro Noro: the light let go: the hands thrown up off it and lowered.", ARMS)


def mirror():
    # the right palm draws the glass from low on the left up to the right, the left hand steadies it
    low = p(rightArm=arm(-52, -40, 0, -22), leftArm=arm(-40, 14, -6, -36), body={"yaw": -14, "bend": 2})
    high = p(rightArm=arm(-112, 4, 12, -6), leftArm=arm(-66, 18, -4, -22), body={"yaw": 12, "bend": -3})
    write_parts("noro_mirror", 17, [
        (0, "linear", REST),
        (3, "outsine", low),
        (6, "outback", high),
        (9, "outsine", p(high, rightArm={"pitch": -108, "bend": -9}, body={"yaw": 14, "bend": -2})),
        (17, "inoutsine", REST),
    ], "Noro Noro: Noroma Mirror: the palm drawing a mirror in the air ahead.", ARMS)
    back = p(rightArm=arm(-26, 6, 16, -92), leftArm=arm(-54, 14, -6, -20), body={"yaw": -24, "bend": -4})
    push = p(rightArm=arm(-90, -4, 2, -2), leftArm=arm(16, 0, -14, -34), body={"yaw": 24, "bend": 4})
    write_parts("noro_send", 13, [
        (0, "linear", REST),
        (2, "outsine", back),
        (3, "outexpo", push),
        (6, "outsine", p(push, rightArm={"pitch": -94, "bend": -6}, body={"yaw": 27, "bend": 3})),
        (13, "inoutsine", REST),
    ], "Noro Noro: Noroma Mirror sent off: a push of the palm.", ARMS)


def snap():
    up = p(rightArm=arm(-140, 0, -16, -26), leftArm=arm(-8, 0, -14, -22), body={"yaw": -8, "bend": -4})
    write_parts("noro_snap", 17, [
        (0, "linear", REST),
        (3, "outback", up),
        (4, "outexpo", p(up, rightArm={"pitch": -130, "yaw": 0, "roll": -20, "bend": -44}, body={"yaw": -3, "bend": -1})),
        (9, "inoutsine", p(up, rightArm={"pitch": -132, "yaw": 0, "roll": -19, "bend": -38}, body={"yaw": -4, "bend": -2})),
        (17, "inoutsine", REST),
    ], "Noro Noro: Time's Up: the fingers snapped above the shoulder.", ARMS)


def field():
    crossed = p(rightArm=arm(-58, -44, 0, -40), leftArm=arm(-66, 44, 0, -40), body={"yaw": 0, "bend": 4})
    open_ = p(rightArm=arm(-34, 0, 74, -8), leftArm=arm(-34, 0, -74, -8), body={"yaw": 0, "bend": -7})
    write_parts("noro_field", 21, [
        (0, "linear", REST),
        (3, "outsine", crossed),
        (5, "outexpo", open_),
        (9, "outsine", p(open_, rightArm={"roll": 80, "bend": -12}, leftArm={"roll": -80, "bend": -12}, body={"bend": -5})),
        (13, "inoutsine", p(open_, rightArm={"pitch": -24, "roll": 66}, leftArm={"pitch": -24, "roll": -66}, body={"bend": -3})),
        (21, "inoutsine", REST),
    ], "Noro Noro: Slow Field: the arms thrown open, the field opening round the body.", ARMS)
    write_parts("noro_fold", 17, [
        (0, "linear", REST),
        (3, "outsine", open_),
        (8, "inoutsine", p(rightArm=arm(-78, -34, 0, -30), leftArm=arm(-84, 34, 0, -30), body={"yaw": 0, "bend": 5})),
        (11, "outsine", p(rightArm=arm(-80, -36, 0, -34), leftArm=arm(-86, 36, 0, -34), body={"yaw": 0, "bend": 6})),
        (17, "inoutsine", REST),
    ], "Noro Noro: Slow Field called back: the arms closing on the light.", ARMS)


if __name__ == "__main__":
    photon()
    pour("noro_beam", 78, "Noro Noro: Noroma Photon held: the beam pouring out of both palms.", 0)
    pour("noro_spread", 90, "Noro Noro: Noroma Spread held: the palms turned outward, the great wave pouring out of them.", 9)
    end()
    mirror()
    snap()
    field()
    print("noro clips:", ", ".join(sorted(WRITTEN)))

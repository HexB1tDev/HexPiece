#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The Nika fruit's base form (server/GomuMoves), its body in each move: the arms a move stretches are drawn by client/gomu/GomuFx in place of
the model's own, so the clips carry the body and the arm that is free. No clip keys the head or a leg.

Writes src/main/resources/assets/hexhaki/player_animation/gomu_<move>.json:
- gomu_jet_wind (and _left): the shoulder drawn back, the free hand held out ahead to aim, the body quivering with it; holds round and round.
- gomu_jet_punch (and _left): the shoulder thrown through as the fist goes, held while it is out, rocked back as the arm snaps in.
- gomu_rocket: both hands flung out, the body braced back against the pull until it flies.
- gomu_rocket_hit: thrown back off the blow, arms wide, the body folded, then loose.
- gomu_gatling: leaning in, the shoulders drumming from side to side; round and round.
- gomu_swing (and _left): hanging from the arm, the free arm trailing; round and round.
- gomu_swing_off: the grip let go, both arms thrown wide, then loose.

Usage: python3 tools/gomu_anims.py
"""
import json
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from gura_anims import write_parts  # noqa: E402
from style_anims import OUT as ANIM_DIR, arm, mirror, p  # noqa: E402

PARTS = ("body", "torso", "rightArm", "leftArm")
LOOSE = p(rightArm=arm(0, 0, 4, -4), leftArm=mirror(arm(0, 0, 4, -4)), body={"yaw": 0, "bend": 0})


def swap(q):
    """The same pose for the other arm."""
    out = {}
    for part, values in q.items():
        to = {"rightArm": "leftArm", "leftArm": "rightArm"}.get(part, part)
        out[to] = {k: (-v if k in ("yaw", "roll", "x") else v) for k, v in values.items()}
    return out


def clip(name, length, beats, description, loop=None, parts=PARTS):
    """The clip written; {loop}: the tick it goes round from."""
    write_parts(name, length, beats, description, parts, 0 if loop is not None else 3)
    if loop is not None:
        path = os.path.join(ANIM_DIR, name + ".json")
        with open(path, encoding="utf-8") as handle:
            data = json.load(handle)
        data["emote"]["isLoop"] = True
        data["emote"]["returnTick"] = loop
        with open(path, "w", encoding="utf-8") as handle:
            json.dump(data, handle, indent=1)
            handle.write("\n")


def both_sides(name, length, beats, description, loop=None):
    clip(name, length, beats, description, loop)
    clip(name + "_left", length, [(t, e, swap(q)) for t, e, q in beats], description + " The left arm's.", loop)


def main():
    # the right arm is the one pressed in: its own pose shows only where the stretched arm is not drawn (the inventory's portrait)
    drawn = arm(26, -8, 16, -112)
    aim = arm(-84, 14, -10, -14)

    def wound(sign):
        return p(rightArm=drawn, leftArm=dict(aim, pitch=-84 + sign), body={"yaw": -34 + sign * 1.2, "bend": 7})
    both_sides("gomu_jet_wind", 13, [(0, "linear", LOOSE), (5, "outback", wound(0)), (7, "inoutsine", wound(1)), (9, "inoutsine", wound(-1)),
                                     (11, "inoutsine", wound(1)), (13, "inoutsine", wound(0))],
               "Nika: Jet Pistol wound up, the shoulder drawn back and the free hand held out to aim.", 5)
    through = p(rightArm=arm(-90, 4, 0, 0), leftArm=arm(38, 8, -20, -78), body={"yaw": 34, "bend": 13})
    held = p(rightArm=arm(-90, 4, 0, 0), leftArm=arm(32, 6, -18, -70), body={"yaw": 30, "bend": 10})
    rocked = p(rightArm=arm(20, 0, 14, -96), leftArm=arm(-22, 4, -16, -40), body={"yaw": -14, "bend": -6})
    both_sides("gomu_jet_punch", 26, [(0, "linear", wound(0)), (2, "outexpo", through), (10, "inoutsine", held), (15, "inoutsine", rocked),
                                      (20, "inoutsine", p(rocked, body={"yaw": -4, "bend": 2})), (26, "inoutsine", LOOSE)],
               "Nika: Jet Pistol let go, the shoulder thrown through after the fist and rocked back as the arm snaps in.")
    out = arm(-92, 6, 4, 0)
    clip("gomu_rocket", 40, [(0, "linear", LOOSE),
                             (1, "outsine", p(rightArm=arm(24, 0, 14, -100), leftArm=mirror(arm(24, 0, 14, -100)), body={"bend": -8})),
                             (3, "outexpo", p(rightArm=out, leftArm=mirror(out), body={"bend": 14})),
                             (7, "outback", p(rightArm=out, leftArm=mirror(out), body={"bend": -14})),
                             (12, "inoutsine", p(rightArm=out, leftArm=mirror(out), body={"bend": 6})),
                             (40, "linear", p(rightArm=out, leftArm=mirror(out), body={"bend": 6}))],
         "Nika: Rocket, both hands flung out to the target, the body braced back, then drawn in along the arms.")
    wide = arm(-34, -18, 92, -16)
    clip("gomu_rocket_hit", 16, [(0, "linear", p(rightArm=out, leftArm=mirror(out), body={"bend": 24})),
                                 (3, "outback", p(rightArm=wide, leftArm=mirror(wide), body={"bend": -14})),
                                 (9, "inoutsine", p(rightArm=arm(-12, -6, 42, -18), leftArm=mirror(arm(-12, -6, 42, -18)), body={"bend": 8})),
                                 (16, "inoutsine", LOOSE)],
         "Nika: Rocket's blow, the user thrown back off it with the arms wide.")
    guard = arm(-62, 10, 8, -72)

    def drum(side):
        return p(rightArm=guard, leftArm=mirror(guard), body={"yaw": 9 * side, "bend": 12})
    clip("gomu_gatling", 7, [(0, "linear", LOOSE), (3, "outback", drum(1)), (5, "inoutsine", drum(-1)), (7, "inoutsine", drum(1))],
         "Nika: Gatling, leaning in behind the fists, the shoulders drumming.", 3)

    def hang(s):
        return p(rightArm=arm(-176, 0, 4, 0), leftArm=arm(16 + 10 * s, 4, -24 - 6 * s, -24), body={"yaw": -14 - 3 * s, "bend": -5 + 3 * s})
    both_sides("gomu_swing", 28, [(0, "linear", LOOSE), (4, "outback", hang(0)), (10, "inoutsine", hang(1)), (22, "inoutsine", hang(-1)),
                                  (28, "inoutsine", hang(0))],
               "Nika: Swing, hanging from the stretched arm, the other trailing.", 4)
    flung = arm(-120, -10, 58, -10)
    clip("gomu_swing_off", 14, [(0, "linear", p(rightArm=flung, leftArm=mirror(flung), body={"bend": -8})),
                                (3, "outback", p(rightArm=arm(-70, -12, 84, -14), leftArm=mirror(arm(-70, -12, 84, -14)), body={"bend": -12})),
                                (14, "inoutsine", LOOSE)],
         "Nika: Swing's grip let go, the arms thrown wide.")


if __name__ == "__main__":
    main()

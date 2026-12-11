#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""5.3.4: Conquest of the Sea's swing (sword_conquest), Napoleon's right click let go with the Conqueror's Haki and Ryou on.

The owner: "It's a slow move that is a huge blast". From Thunder Bagua's held charge (sword_charge_napoleon_haki: both fists on the
handle's base, the blade low behind the right hip, the body wound right), the blade is drawn further back and up in both hands as the
power gathers (the owner's let-go recording is already roaring), then in one great, heavy horizontal swing it comes round from behind
through the front at the chest, the left hand flung out against it, and stops level, pointing out along the look at the tick the
tornado leaves it (soru/ConquestRules.LAUNCH, 12); held out there, pushing, while the tornado rolls away; then home to his stance by
the end (ConquestRules.SWING, 34). No head and no legs keyed (the player walks and looks as they will; server/ConquestServer plants the
feet). Written with tools/sword_anims.py's solver for the Kanabo's blade, then fitted for Napoleon's great guard with
tools/napoleon_clips.py (the sword arm and wrist eased just enough to keep him off the head and the body, every pose natural).

Usage: python3 tools/conquest_clip.py [--classes dir]   (a compile of src/main/java; default build/classes)
"""
import argparse
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import napoleon_clips as nc  # noqa: E402
import sword_anims as sa  # noqa: E402
from sword_anims import D, H, L_OUT, Move, b, direct, held, stance_beat  # noqa: E402

NAME = "sword_conquest"
SWING = 34
LAUNCH = 12


def edge(blade, e):
    return D(*sa._edge(blade, e))


def conquest():
    sa.PROFILE = sa.MACE
    # Thunder Bagua's held charge (where the click was let go)
    cocked_blade = (0.6, -0.3, -0.74)
    cocked = held(H(2.0, 9.0, 4.0), D(*cocked_blade), edge(cocked_blade, (0.8, 0.0, 0.55)))
    wound = {"yaw": -34, "bend": 12}
    # gathering: the blade drawn back and up behind the right shoulder in both hands, the body wound further round
    back_blade = (0.7, 0.06, -0.71)
    back = held(H(3.6, 7.6, 2.6), D(*back_blade), edge(back_blade, (0.71, 0.0, 0.7)))
    # the swing coming round: the blade out to the right, level, the left hand let go and flung out
    round_blade = (0.9, 0.05, -0.42)
    coming = held(H(7.2, 6.2, 3.8), D(*round_blade), edge(round_blade, (0.42, 0.0, 0.9)))
    # let go: level across the front at the chest, the arm out (the tornado leaves it), stopped a little past the look to the left
    out_blade = (-0.42, 0.0, 0.91)
    launch = held(H(3.0, 9.4, 7.0), D(*out_blade), edge(out_blade, (-0.91, 0.0, -0.42)))
    over_blade = (-0.62, -0.1, 0.78)
    pushed = held(H(1.6, 10.6, 6.0), D(*over_blade), edge(over_blade, (-0.78, 0.0, -0.62)))
    beats = [
        b(0, "linear", cocked, "two", wound),
        b(5, "inoutsine", back, "two", {"yaw": -46, "bend": 15}),
        b(9, "inoutsine", back, "two", {"yaw": -50, "bend": 16}),
        # the great swing: slow to start, then all its weight
        b(11, "insine", coming, L_OUT, {"yaw": -18, "bend": 16}),
        b(LAUNCH, "outexpo", launch, L_OUT, {"yaw": 10, "bend": 14}),
        direct(b(14, "outsine", pushed, L_OUT, {"yaw": 14, "bend": 12})),
        direct(b(21, "inoutsine", pushed, L_OUT, {"yaw": 10, "bend": 10})),
        stance_beat(SWING),
    ]
    m = Move(NAME, SWING, beats, "Napoleon with the Conqueror's Haki and Ryou: Conquest of the Sea let go: the blade drawn back and up in "
             "both hands as the power gathers, then one great slow horizontal swing round from behind through the front, stopped level "
             "along the look as the tornado leaves it, held out pushing, then home.", free_legs=True)
    m.keep_name = True
    sa.write(m)


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--classes", default=None)
    args = ap.parse_args()
    sa.ONLY = {NAME}
    conquest()
    results = sa.run_pending()
    for name, _text, problems in results:
        if problems:
            print(f"{name} (the Kanabo's blade): {len(problems)} problems, first {problems[:3]}")
    guard = nc.Guard(args.classes)
    worst, most = nc.make(guard, NAME, out=NAME, note=(
        "(5.3.4, Napoleon's own, tools/conquest_clip.py: written for the Kanabo, his sword arm eased out so his great guard clears the "
        "head and the body) " + sa.MOVES[NAME].description))
    print(f"{NAME}: deepest {worst:+.2f} px (off when negative), the arm eased at most {most:.1f} degrees")


if __name__ == "__main__":
    main()

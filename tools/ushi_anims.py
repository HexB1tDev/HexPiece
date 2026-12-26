#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The Ushi Ushi no Mi's human moves (the Six Powers of a government agent), on player clips.

Writes src/main/resources/assets/hexhaki/player_animation/ushi_<move>.json, each blow on the tick server/UshiMoves lands it (UshiTests
checks the ticks):
- ushi_shigan, ushi_shigan_l (X, and again): Six Powers' Finger Pistols (style_six_powers_finger_r and _l) reused, the other hand behind the
  back; the finger in on 3;
- ushi_rankyaku, ushi_rankyaku_l (C, and again): the standing Storm Leg (style_six_powers_blade) reused, and the same with the other leg;
  the leg swept up across the front, the crescent thrown as it extends on 7 (a kick: its legs keyed, as the Six Powers' kicks key theirs);
- ushi_soru (V): upright, both arms thrown back as the ground is kicked, held through the dash's four ticks, then a braking skid;
- ushi_one_two (B): a jab and a cross from the guard, the jab in on 2 and the cross five ticks after, on 7.
No clip keys the head; only the kicks key the legs (the rest leave them to the game, walking or dashing).

Usage: python3 tools/ushi_anims.py
"""
import json
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

from gura_anims import ARMS, REST, write_parts  # noqa: E402
from style_anims import OUT, WRITTEN, arm, mirror, p  # noqa: E402

SHIGAN_AT = 3
RANKYAKU_AT = 7
JAB_AT = 2
CROSS_AT = 7


SWAP = {"rightArm": "leftArm", "leftArm": "rightArm", "rightLeg": "leftLeg", "leftLeg": "rightLeg"}


def mirrored(move):
    """One keyframe for the other side: right and left swapped, every turn to the side turned the other way."""
    out = {"tick": move["tick"], "easing": move["easing"]}
    for part, values in move.items():
        if part not in ("tick", "easing"):
            out[SWAP.get(part, part)] = {c: -v if c in ("yaw", "roll", "x") else v for c, v in values.items()}
    return out


def copied(source, name, description, other=False):
    """A clip of the styles' reused whole under the fruit's own name, without the head; {other}: with the other side of the body."""
    with open(os.path.join(OUT, source + ".json"), encoding="utf-8") as handle:
        data = json.load(handle)
    emote = data["emote"]
    emote["moves"] = [mirrored(m) if other else m for m in emote["moves"] if "head" not in m]
    data["name"] = name
    data["author"] = "HexPiece 1.7.7"
    data["description"] = description
    WRITTEN[name] = data
    with open(os.path.join(OUT, name + ".json"), "w", encoding="utf-8") as handle:
        json.dump(data, handle, indent=1)
        handle.write("\n")


def soru():
    away = p(rightArm=arm(52, 0, 18, -20), leftArm=arm(44, 0, -18, -20), body={"bend": 9, "yaw": 8})
    drive = p(away, rightArm={"pitch": 60}, leftArm={"pitch": 38}, body={"bend": 9, "yaw": 12})
    skid = p(rightArm=arm(10, 0, 42, -24), leftArm=arm(-26, 0, -30, -34), body={"bend": -5, "yaw": -8})
    write_parts("ushi_soru", 11, [(0, "linear", REST), (1, "outexpo", away), (4, "linear", drive), (6, "outsine", skid), (7, "linear", skid),
                                  (11, "inoutsine", REST)],
                "Ushi Ushi: Soru, the arms thrown back as the ground is kicked ten times in a blink, then a braking skid.", ARMS)


IF = p(rightArm=arm(-62, -22, 12, -112), leftArm=mirror(arm(-70, -18, 12, -104)), body={"yaw": -12})


def one_two():
    jab = p(IF, leftArm=arm(-94, -14, -4, -1), rightArm=arm(-72, -30, 5, -96), body={"yaw": -22, "bend": 5})
    cocked = p(IF, rightArm=arm(-46, -10, 26, -118), leftArm=arm(-78, 6, -4, -78), body={"yaw": -34, "bend": -4})
    cross = p(IF, rightArm=arm(-94, 20, 4, -2), leftArm=arm(-56, 26, -4, -112), body={"yaw": 32, "bend": 8})
    write_parts("ushi_one_two", 16, [
        (0, "linear", REST),
        (1, "insine", p(IF, leftArm=arm(-80, 12, 10, -64), body={"yaw": 6})),
        (JAB_AT, "outexpo", jab),
        (3, "linear", jab),
        (5, "inoutsine", cocked),
        (6, "linear", p(cocked, rightArm={"pitch": -40})),
        (CROSS_AT, "outexpo", cross),
        (10, "outsine", p(cross, rightArm={"pitch": -93, "bend": -8}, body={"yaw": 36})),
        (16, "inoutsine", REST),
    ], "Ushi Ushi: Heavy One-Two, a short left jab, the right cocked behind it and five ticks later a heavy cross.", ARMS)


def main():
    copied("style_six_powers_finger_r", "ushi_shigan", "Ushi Ushi: Shigan, a finger driven in like a bullet, the other hand behind the back.")
    copied("style_six_powers_finger_l", "ushi_shigan_l", "Ushi Ushi: Shigan again, the other hand's finger.")
    copied("style_six_powers_blade", "ushi_rankyaku", "Ushi Ushi: Rankyaku, a standing kick swept up across the front that throws a "
           "crescent of air.")
    copied("style_six_powers_blade", "ushi_rankyaku_l", "Ushi Ushi: Rankyaku again, the other leg swept up the other way.", other=True)
    soru()
    one_two()
    names = sorted(n for n in WRITTEN if n.startswith("ushi_"))
    print(f"wrote {len(names)} Ushi Ushi animations: {', '.join(names)}")


if __name__ == "__main__":
    main()

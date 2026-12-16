#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""6.2.7: the Ushi Ushi no Mi's human moves (Kaku's: the government's agent's Six Powers), on player clips.

Writes src/main/resources/assets/hexhaki/player_animation/ushi_<move>.json, each blow on the tick server/UshiMoves lands it (UshiTests
checks the ticks):
- ushi_shigan (X): Six Powers' Finger Pistol (style_six_powers_finger_r) reused, the other hand behind the back; its finger in on 3;
- ushi_rankyaku (C): the standing Storm Leg (style_six_powers_blade) reused, the leg swept up across the front, the crescent thrown
  as it extends on 7 (a kick: its legs keyed, as the Six Powers' kicks key theirs);
- ushi_soru (V): the sprint pose of the dash, bent low with the arms thrown back, held through its four ticks;
- ushi_one_two (B): Iron Fist's jab and cross from the guard (style_brawler_m1_jab and m1_straight), the jab in on 2 and the cross five
  ticks after, on 7.
No clip keys the head; only the kick keys the legs (the rest leave them to the game, walking or dashing).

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


def copied(source, name, description, drop=("head",)):
    """A clip of the styles' reused whole under the fruit's own name, without the parts in {drop}."""
    with open(os.path.join(OUT, source + ".json"), encoding="utf-8") as handle:
        data = json.load(handle)
    emote = data["emote"]
    emote["moves"] = [m for m in emote["moves"] if not any(part in m for part in drop)]
    data["name"] = name
    data["author"] = "HexPiece 6.2.7"
    data["description"] = description
    WRITTEN[name] = data
    with open(os.path.join(OUT, name + ".json"), "w", encoding="utf-8") as handle:
        json.dump(data, handle, indent=1)
        handle.write("\n")


def soru():
    low = p(rightArm=arm(46, 0, 16, -30), leftArm=arm(46, 0, -16, -30), body={"bend": 24})
    low2 = p(low, rightArm={"pitch": 52}, leftArm={"pitch": 40}, body={"bend": 26})
    write_parts("ushi_soru", 10, [(0, "linear", REST), (1, "outexpo", low), (3, "linear", low2), (5, "linear", low), (10, "inoutsine", REST)],
                "Ushi Ushi: Soru, bent low with the arms thrown back as the ground is kicked ten times in a blink.", ARMS)


IF = p(rightArm=arm(-62, -22, 12, -112), leftArm=mirror(arm(-70, -18, 12, -104)), body={"yaw": -12})


def one_two():
    jab = p(IF, leftArm=arm(-106, 6, 13, -1), rightArm=arm(-72, -45, 5, -86), body={"yaw": -22, "bend": 9})
    cross = p(IF, rightArm=arm(-104, 7, 14, -3), leftArm=arm(-68, 45, 0, -85), body={"yaw": 30, "bend": 15})
    write_parts("ushi_one_two", 14, [
        (0, "linear", REST),
        (1, "insine", p(IF, leftArm=arm(-80, 12, 10, -64), body={"yaw": -16})),
        (JAB_AT, "outexpo", jab),
        (4, "outsine", p(jab, leftArm={"pitch": -98, "bend": -26})),
        (6, "insine", p(IF, rightArm=arm(-66, -30, 14, -100), body={"yaw": -18})),
        (CROSS_AT, "outexpo", cross),
        (9, "outsine", p(cross, rightArm={"pitch": -96, "bend": -22})),
        (14, "inoutsine", REST),
    ], "Ushi Ushi: Heavy One-Two, a short left jab and five ticks later a heavy right cross.", ARMS)


def main():
    copied("style_six_powers_finger_r", "ushi_shigan", "Ushi Ushi: Shigan, a finger driven in like a bullet, the other hand behind the back.")
    copied("style_six_powers_blade", "ushi_rankyaku", "Ushi Ushi: Rankyaku, a standing kick swept up across the front that throws a "
           "crescent of air.")
    soru()
    one_two()
    names = sorted(n for n in WRITTEN if n.startswith("ushi_"))
    print(f"wrote {len(names)} Ushi Ushi animations: {', '.join(names)}")


if __name__ == "__main__":
    main()

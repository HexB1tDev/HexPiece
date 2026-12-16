#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""6.2.8: the Neko Neko no Mi's human moves (Rob Lucci's Six Powers), on player clips.

Writes src/main/resources/assets/hexhaki/player_animation/lucci_<move>.json, each blow on the tick server/LucciMoves lands it
(LucciTests checks the ticks against lucci/LucciRules):
- lucci_shigan (X): Six Powers' Finger Pistol (style_six_powers_finger_r) reused: the arm pulled in, snapped forward once, in on 3;
- lucci_rankyaku (C): the standing Storm Leg (style_six_powers_blade) reused: one sharp kick, the blade thrown as the foot cuts across
  the body on 7;
- lucci_soru (V): a low launch, the arms thrown back through the dash, then a short skid leaning back (the legs the game's own);
- lucci_tekkai (B): Tekkai Breaker: the elbows tucked in, the torso locked low, the right foot raised and stomped down on 8 (rested on
  the floor beat by beat);
- lucci_kamie (N): Kami-e Counter's answer: the body stepped off the line as one rigid unit, then the finger thrust in on 4;
- lucci_cross_cut (M): Rankyaku: Cross Cut: the right Storm Leg kick (its blade on 7), the left one mirrored after it (its blade on
  16), then a braced landing.
No clip keys the head; only the kicks and the stomp key the legs.

Usage: python3 tools/lucci_anims.py
"""
import json
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

from gura_anims import ARMS, REST, write_parts  # noqa: E402
from style_anims import OUT, PARTS, WRITTEN, arm, leg, mirror, p, rest, squat  # noqa: E402

SHIGAN_AT = 3
RANKYAKU_AT = 7
TEKKAI_AT = 8
KAMIE_AT = 4
CROSS_FIRST = 7
CROSS_SECOND = 16
CROSS_LENGTH = 30
AUTHOR = "HexPiece 6.2.8"


def source(name):
    with open(os.path.join(OUT, name + ".json"), encoding="utf-8") as handle:
        return json.load(handle)


def save(name, data, description):
    data["name"] = name
    data["author"] = AUTHOR
    data["description"] = description
    WRITTEN[name] = data
    with open(os.path.join(OUT, name + ".json"), "w", encoding="utf-8") as handle:
        json.dump(data, handle, indent=1)
        handle.write("\n")


def copied(src, name, description):
    """A Six Powers clip reused whole under the fruit's own name, without the head."""
    data = source(src)
    data["emote"]["moves"] = [m for m in data["emote"]["moves"] if "head" not in m]
    save(name, data, description)


SWAP = {"rightArm": "leftArm", "leftArm": "rightArm", "rightLeg": "leftLeg", "leftLeg": "rightLeg"}


def mirrored(move):
    """One keyframe for the other side: right and left swapped, every turn to the side turned the other way."""
    out = {"tick": move["tick"], "easing": move["easing"]}
    for part, values in move.items():
        if part in ("tick", "easing"):
            continue
        v = dict(values)
        for c in ("yaw", "roll", "x"):
            if c in v:
                v[c] = -v[c]
        out[SWAP.get(part, part)] = v
    return out


def keyframes(tick, easing, q, parts):
    """Every channel of {parts} of the pose {q} keyed on {tick}."""
    out = []
    for part in parts:
        values = q.get(part, {})
        for channel in PARTS[part]:
            out.append({"tick": tick, "easing": easing, part: {channel: round(float(values.get(channel, 0.0)), 3)}})
    return out


LIMBS = ("body", "torso", "rightArm", "leftArm", "rightLeg", "leftLeg")


def emote(name, duration, moves, description, stop_extra=3):
    moves = [m for m in moves if "head" not in m]
    moves.sort(key=lambda m: m["tick"])
    save(name, {"version": 3, "emote": {"beginTick": 0, "endTick": duration, "stopTick": duration + stop_extra, "isLoop": False,
                                        "returnTick": 0, "degrees": True, "easeBeforeKeyframe": True, "moves": moves}}, description)


def soru():
    low = p(rightArm=arm(50, 0, 18, -26), leftArm=arm(50, 0, -18, -26), body={"bend": 28})
    drive = p(low, rightArm={"pitch": 58}, leftArm={"pitch": 44}, body={"bend": 30, "yaw": 6})
    skid = p(rightArm=arm(20, 0, 34, -20), leftArm=arm(14, 0, -34, -20), body={"bend": -6, "roll": 4})
    write_parts("lucci_soru", 10, [(0, "linear", REST), (1, "outexpo", low), (3, "linear", drive), (5, "insine", skid),
                                   (7, "linear", skid), (10, "inoutsine", REST)],
                "Neko Neko: Soru, a low launch with the arms thrown back, one driving burst, then a short skid.", ARMS)
    data = source("lucci_soru")
    save("lucci_soru", data, data["description"])


TUCK = p(rightArm=arm(-38, -14, 8, -118), leftArm=mirror(arm(-38, -14, 8, -118)))


def tekkai():
    brace = rest(p(TUCK, squat(0.16, 6.0), body={"bend": 10}))
    lift = rest(p(TUCK, body={"bend": 16, "roll": -5}, rightLeg=leg(-104, 8, 112), leftLeg=leg(-26, -6, 50)))
    stomp = rest(p(TUCK, body={"bend": 20}, rightArm={"bend": -126}, leftArm={"bend": -126}, rightLeg=leg(-30, 12, 34),
                   leftLeg=leg(-24, -10, 44)))
    hold = rest(p(stomp, body={"bend": 13}))
    beats = [(0, "linear", REST), (3, "outsine", brace), (6, "insine", lift), (TEKKAI_AT, "outexpo", stomp), (11, "linear", hold),
             (14, "inoutsine", REST)]
    moves = []
    for tick, easing, q in beats:
        moves += keyframes(tick, easing, q, LIMBS)
    emote("lucci_tekkai", 14, moves, "Neko Neko: Tekkai Breaker, braced like iron with the elbows tucked in, one foot stomped down.")


def kamie():
    slip = p(rightArm=arm(-44, -12, 12, -70), leftArm=mirror(arm(-34, -10, 10, -60)), body={"yaw": 28, "roll": -14, "bend": 8})
    thrust = p(rightArm=arm(-92, 6, 2, -2), leftArm=mirror(arm(12, 0, 16, -24)), body={"yaw": -14, "roll": -6, "bend": 10})
    write_parts("lucci_kamie", 12, [(0, "linear", REST), (2, "outexpo", slip), (3, "linear", p(slip, rightArm={"bend": -96})),
                                    (KAMIE_AT, "outexpo", thrust), (6, "linear", thrust), (12, "inoutsine", REST)],
                "Neko Neko: Kami-e Counter, the body stepped off the line like paper in the wind, then a finger thrust in.", ARMS)


def cross_cut():
    blade = source("style_six_powers_blade")["emote"]["moves"]
    cut = CROSS_SECOND - CROSS_FIRST
    first = [m for m in blade if m["tick"] <= cut]
    second = []
    for m in blade:
        if m["tick"] < cut + RANKYAKU_AT - CROSS_FIRST + 1 and m["tick"] >= 0:
            mm = mirrored(m)
            mm["tick"] = m["tick"] + cut
            if mm["tick"] > cut:
                second.append(mm)
    land = rest(p(squat(0.2, 8.0, 4.0), rightArm=arm(-20, 0, 34, -30), leftArm=arm(-20, 0, -34, -30), body={"bend": 14}))
    settle = rest(p(squat(0.1, 6.0, 2.0), rightArm=arm(-10, 0, 14, -20), leftArm=arm(-10, 0, -14, -20), body={"bend": 6}))
    moves = first + second + keyframes(21, "outsine", land, LIMBS) + keyframes(25, "linear", land, LIMBS) \
        + keyframes(CROSS_LENGTH, "inoutsine", settle, LIMBS)
    emote("lucci_cross_cut", CROSS_LENGTH, moves, "Neko Neko: Rankyaku: Cross Cut, two sweeping kicks crossing their blades, then a"
          " braced landing.", stop_extra=5)


def main():
    copied("style_six_powers_finger_r", "lucci_shigan", "Neko Neko: Shigan, the arm pulled in and snapped forward once like a bullet.")
    copied("style_six_powers_blade", "lucci_rankyaku", "Neko Neko: Rankyaku, one sharp kick across the body throwing a great blade of"
           " air.")
    soru()
    tekkai()
    kamie()
    cross_cut()
    names = sorted(n for n in WRITTEN if n.startswith("lucci_"))
    print(f"wrote {len(names)} Neko Neko animations: {', '.join(names)}")


if __name__ == "__main__":
    main()

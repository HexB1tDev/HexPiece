#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The Bajrang Gun's animations (server/BajrangGun plays them; bajrang/BajrangClock holds the beats).

Writes src/main/resources/assets/hexhaki/player_animation/bajrang_<part>.json in tools/style_anims.py's conventions. The right arm is
not the model's through the move: client/bajrang/BajrangFx hides it and draws the stretched arm and the ballooned fist from the
shoulder along bajrang/BajrangPath, so the clips carry the rest of the body round it. As every attack clip, no clip keys a leg or the
head (the legs and the look are the player's own), and the body only by its turn, its side tilt and its bend at the waist (bendy-lib:
the upper body only), kept small so the shoulder the stretched arm grows from stays where the path has it.
<ul>
  bajrang_rise (BajrangClock.TOP ticks): the coil (the waist bent, the free arm swung back) and the leap (thrown back, the free arm out
  for balance), arriving in the hold.
  bajrang_hold (looping): held in the sky under the fist, the free arm clenched out to the side, the body swaying a little.
  bajrang_gather (BajrangClock.GATHER ticks, a perfect run): arched back as the fist is drawn back behind, the free arm braced ahead.
  bajrang_slam (BajrangClock.TURN ticks and held): the arm arched slowly over the front, the body hunched forward over the
  fist, held as it sinks and through the hang.
  bajrang_down (BajrangClock.DOWN ticks): let down, straightening, the free arm back at the side.
</ul>

Usage: python3 tools/bajrang_anims.py
"""
import json
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from anim_hand import spine  # noqa: E402
from style_anims import OUT as ANIM_DIR, PARTS, arm, p  # noqa: E402

BODY = ("yaw", "roll", "bend")
KEYED = ("body", "torso", "rightArm", "leftArm")
# bajrang/BajrangClock's beats
CROUCH = 8
TOP = 48
GATHER = 16
TURN = 52
DOWN = 55
WRITTEN = {}


def write(name, duration, beats, description, loop=False, hold=3):
    """The clip keyed at every beat (never the head, never a leg; of the body only its BODY channels); {hold}: ticks its last pose is
    held after its end before it lets go."""
    moves = []
    for tick, easing, q in beats:
        q = spine(q)
        for part in KEYED:
            values = q.get(part, {})
            for channel in PARTS[part]:
                if part == "body" and channel not in BODY:
                    continue
                moves.append({"tick": tick, "easing": easing, part: {channel: round(float(values.get(channel, 0.0)), 3)}})
    moves.sort(key=lambda m: m["tick"])
    data = {"version": 3, "name": name, "author": "HexPiece 6.8.9", "description": description,
            "emote": {"beginTick": 0, "endTick": duration, "stopTick": duration + (0 if loop else hold), "isLoop": loop,
                      "returnTick": 0, "degrees": True, "easeBeforeKeyframe": True, "moves": moves}}
    WRITTEN[name] = data
    with open(os.path.join(ANIM_DIR, name + ".json"), "w", encoding="utf-8") as handle:
        json.dump(data, handle, indent=1)
        handle.write("\n")


# the right arm straight up (hidden: the stretched arm is drawn in its place), the free left arm clenched out to the side
UP = arm(-172, 0, 6, 0)
FREE = arm(-28, -8, -64, -38)
HOLD = p(body={"bend": -4, "roll": 0, "yaw": 0}, rightArm=UP, leftArm=FREE)


def rise():
    coil = p(body={"bend": 22, "yaw": 4}, rightArm=arm(38, 0, 10, -8), leftArm=arm(34, 0, -16, -28))
    thrown = p(body={"bend": -12, "yaw": -2}, rightArm=arm(-176, 0, 4, 0), leftArm=arm(26, 0, -36, -8))
    opening = p(body={"bend": -7}, rightArm=UP, leftArm=arm(-12, -4, -70, -18))
    beats = [
        (0, "linear", p(body={"bend": 0}, rightArm=arm(0, 0, 4, -4), leftArm=arm(0, 0, -4, -4))),
        (CROUCH - 2, "outquad", coil),
        (CROUCH, "linear", coil),
        (CROUCH + 3, "outcubic", thrown),
        (CROUCH + 12, "inoutsine", opening),
        (TOP, "inoutsine", HOLD),
    ]
    write("bajrang_rise", TOP, beats, "The Bajrang Gun: the coil and the leap into the sky, the right arm thrown up.", hold=8)


def hold():
    sway = lambda s: p(body={"bend": -5 + s, "roll": 2.5 * s}, rightArm=UP, leftArm=arm(-28 + 4 * s, -8, -64 - 5 * s, -38))
    beats = [(0, "inoutsine", HOLD), (8, "inoutsine", sway(1)), (16, "inoutsine", HOLD), (24, "inoutsine", sway(-1)),
             (32, "inoutsine", HOLD)]
    write("bajrang_hold", 32, beats, "The Bajrang Gun: held in the sky under the fist while the keys run.", loop=True)


def gather():
    arched = p(body={"bend": -16, "roll": -2}, rightArm=UP, leftArm=arm(-64, 6, -38, -52))
    beats = [(0, "linear", HOLD), (10, "outcubic", arched), (GATHER, "linear", arched)]
    write("bajrang_gather", GATHER, beats, "The Bajrang Gun: arched back as the fist is drawn back to its fullest.", hold=12)


def slam():
    over = p(body={"bend": -14}, rightArm=UP, leftArm=arm(-50, 4, -46, -40))
    down = p(body={"bend": 30, "yaw": 3}, rightArm=arm(-80, 0, 6, 0), leftArm=arm(44, 0, -30, -22))
    held = p(body={"bend": 26, "yaw": 2}, rightArm=arm(-82, 0, 6, 0), leftArm=arm(36, 0, -34, -26))
    beats = [(0, "linear", over), (12, "inoutsine", over), (TURN, "inoutsine", down), (TURN + 6, "inoutsine", held)]
    # held through the descent and the hang (server/BajrangGun plays bajrang_down when the fist lets go)
    write("bajrang_slam", TURN + 6, beats, "The Bajrang Gun: the arm arched slowly over the front, hunched over the fist as "
          "it sinks.", hold=200)


def down():
    held = p(body={"bend": 26, "yaw": 2}, rightArm=arm(-82, 0, 6, 0), leftArm=arm(36, 0, -34, -26))
    easing = p(body={"bend": 8}, rightArm=arm(-20, 0, 8, -6), leftArm=arm(10, 0, -12, -10))
    rest = p(body={"bend": 0}, rightArm=arm(0, 0, 4, -4), leftArm=arm(0, 0, -4, -4))
    beats = [(0, "linear", held), (DOWN // 2, "inoutsine", easing), (DOWN, "inoutsine", rest)]
    write("bajrang_down", DOWN, beats, "The Bajrang Gun: let down after the blast, straightening.", hold=90)


def main():
    rise()
    hold()
    gather()
    slam()
    down()
    for name in WRITTEN:
        print("wrote", name)


if __name__ == "__main__":
    main()

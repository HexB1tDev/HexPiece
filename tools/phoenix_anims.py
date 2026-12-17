#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The Tori Tori no Mi, Model: Phoenix's player clips.

Writes src/main/resources/assets/hexhaki/player_animation/phoenix_<name>.json, each beat on the tick server/PhoenixMoves acts on
(PhoenixTests checks them against phoenix/PhoenixRules):
- phoenix_bullets (X, the human): one arm pointed straight forward on 4 and held, trembling with each bullet, while the volley scatters
  (to 20), then let down;
- phoenix_blue_flames (C, the human): the arm swung round a circle out in front (right, up, left, down) and thrust forward on 9 as the
  vortex leaves it, held while it runs, let down;
- phoenix_majestic (X, the half form): the right knee drawn up and the arms flung back as the leg turns to flame (to 12), the leg driven
  down and forward as a talon through the dash, straight out at the kick (22), then drawn back into the flight;
- phoenix_semi_hover, phoenix_semi_fly, phoenix_semi_fast, phoenix_semi_glide: the half form's flight (client/phoenix/PhoenixFlight picks
  them by how it moves): it never walks, so the legs hang or stream behind and the body leans into the flight; the arms ride with the
  great wings' beats (the model's own, on the back).
No clip keys the head; only the kick and the flight key the legs (the half form cannot walk: its legs are never the walk's).

Usage: python3 tools/phoenix_anims.py
"""
import json
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

from gura_anims import ARMS, REST, write_parts  # noqa: E402
from style_anims import OUT, PARTS, WRITTEN, arm, leg, mirror, p  # noqa: E402
import pika_anims  # noqa: E402

BULLETS_AT = 4
BULLETS_END = 20
BULLETS_LENGTH = 28
FLAMES_AT = 9
FLAMES_LENGTH = 30
KICK_IGNITE = 12
KICK_HIT = 22
KICK_END = 38
AUTHOR = "HexPiece"
FLY_PARTS = ("body", "torso", "rightArm", "leftArm", "rightLeg", "leftLeg")
LIMBS = ("body", "torso", "rightArm", "leftArm", "rightLeg", "leftLeg")


def save(name, data, description):
    data["name"] = name
    data["author"] = AUTHOR
    data["description"] = description
    WRITTEN[name] = data
    with open(os.path.join(OUT, name + ".json"), "w", encoding="utf-8") as handle:
        json.dump(data, handle, indent=1)
        handle.write("\n")


def source(name):
    with open(os.path.join(OUT, name + ".json"), encoding="utf-8") as handle:
        return json.load(handle)


def keyframes(tick, easing, q, parts):
    """Every channel of {parts} of the pose {q} keyed on {tick}."""
    out = []
    for part in parts:
        values = q.get(part, {})
        for channel in PARTS[part]:
            out.append({"tick": tick, "easing": easing, part: {channel: round(float(values.get(channel, 0.0)), 3)}})
    return out


def emote(name, duration, moves, description, stop_extra=4):
    moves = [m for m in moves if "head" not in m]
    moves.sort(key=lambda m: m["tick"])
    save(name, {"version": 3, "emote": {"beginTick": 0, "endTick": duration, "stopTick": duration + stop_extra, "isLoop": False,
                                        "returnTick": 0, "degrees": True, "easeBeforeKeyframe": True, "moves": moves}}, description)


def bullets():
    point = p(rightArm=arm(-90, 4, 2, -2), leftArm=arm(14, 0, -18, -24), body={"yaw": 14, "bend": 2})
    kick = p(point, rightArm={"pitch": -96, "bend": -8}, body={"yaw": 15, "bend": 3})
    beats = [(0, "linear", REST), (2, "insine", p(rightArm=arm(-30, 0, 18, -40), body={"yaw": 6})), (BULLETS_AT, "outexpo", point)]
    sign = 1
    for t in range(BULLETS_AT + 2, BULLETS_END + 1, 2):
        beats.append((t, "inoutsine", kick if sign > 0 else point))
        sign = -sign
    beats += [(BULLETS_END + 1, "inoutsine", point), (BULLETS_LENGTH, "inoutsine", REST)]
    write_parts("phoenix_bullets", BULLETS_LENGTH, beats, "Tori Tori, Model: Phoenix: Phoenix Bullets, one arm pointed straight"
                " forward as blue and yellow bullets of fire scatter from it.", ARMS)
    save("phoenix_bullets", source("phoenix_bullets"), WRITTEN["phoenix_bullets"]["description"])


def blue_flames():
    out_right = p(rightArm=arm(-92, 0, 30, -6), leftArm=arm(10, 0, -16, -20), body={"yaw": 10})
    up = p(rightArm=arm(-128, 0, 6, -6), body={"yaw": 6, "bend": -4})
    in_left = p(rightArm=arm(-96, -10, -24, -8), body={"yaw": -6})
    down = p(rightArm=arm(-62, 0, 4, -8), body={"yaw": 2, "bend": 6})
    thrust = p(rightArm=arm(-90, 6, 4, -2), leftArm=arm(18, 0, -22, -24), body={"yaw": 18, "bend": 4})
    held = p(thrust, rightArm={"pitch": -92}, body={"yaw": 17, "bend": 5})
    write_parts("phoenix_blue_flames", FLAMES_LENGTH, [
        (0, "linear", REST),
        (2, "outsine", out_right),
        (4, "linear", up),
        (6, "linear", in_left),
        (8, "linear", down),
        (FLAMES_AT, "outexpo", thrust),
        (13, "linear", held),
        (20, "inoutsine", held),
        (FLAMES_LENGTH, "inoutsine", REST),
    ], "Tori Tori, Model: Phoenix: Blue Flames, the arm swung round a circle out in front and thrust forward as a vortex of blue flame"
       " leaves it.", ARMS)
    save("phoenix_blue_flames", source("phoenix_blue_flames"), WRITTEN["phoenix_blue_flames"]["description"])


# the half form in the air: the legs hanging together, the arms riding back with the wings
HANG = {"rightLeg": leg(6, 2, 10), "leftLeg": leg(10, -2, 14)}
HOVER_BODY = {"body": {"pitch": -6, "bend": 2, "y": 0.0, "roll": 0, "yaw": 0}}


def majestic():
    flying = p(HANG, HOVER_BODY, rightArm=arm(16, 0, 14, -10), leftArm=mirror(arm(16, 0, 14, -10)))
    coil = p(flying, rightArm=arm(40, 0, 34, -24), leftArm=mirror(arm(40, 0, 34, -24)), rightLeg=leg(-96, 4, 104),
             leftLeg=leg(14, -4, 18), body={"pitch": 4, "bend": 10})
    coiled = p(coil, rightLeg=leg(-104, 6, 112), body={"pitch": 6, "bend": 12})
    drive = p(rightArm=arm(56, 0, 28, -10), leftArm=mirror(arm(56, 0, 28, -10)), rightLeg=leg(-70, 2, 34), leftLeg=leg(22, -4, 12),
              body={"pitch": -18, "bend": 0, "y": 0.0, "roll": 0, "yaw": 0})
    strike = p(rightArm=arm(30, 0, 64, -6), leftArm=mirror(arm(30, 0, 64, -6)), rightLeg=leg(-92, 0, 0), leftLeg=leg(26, -4, 10),
               body={"pitch": 14, "bend": -6, "y": 0.0, "roll": 0, "yaw": 0})
    after = p(strike, rightLeg=leg(-80, 0, 8), body={"pitch": 10, "bend": -4})
    beats = [(0, "linear", flying), (4, "outsine", coil), (KICK_IGNITE, "linear", coiled), (KICK_IGNITE + 6, "insine", drive),
             (KICK_HIT, "outexpo", strike), (KICK_HIT + 5, "linear", after), (KICK_END, "inoutsine", flying)]
    moves = []
    for tick, easing, q in beats:
        moves += keyframes(tick, easing, q, LIMBS)
    emote("phoenix_majestic", KICK_END, moves, "Tori Tori, Model: Phoenix: Majestic Kick, the knee drawn up as the leg becomes a talon of"
          " blue flame, driven at the foe through the dash and kicked straight out as it lands.")


def flight():
    """The half form's four loops: hovering upright, the legs hanging and drawn up a little with each of the great wings' beats; flying
    on leant into the flight, the legs trailing; sprinting all but flat, the legs streaming behind; gliding, the body swaying slowly.
    The arms ride with the wings, out and back. Each lasts as long as the model's own loop it goes with (hover 1.8 s, flight 1.6 s,
    fast flight 1.8 s, glide 3.2 s), so the body's bob keeps time with the wings."""
    arms_a = {"rightArm": arm(14, 0, 12, -10), "leftArm": mirror(arm(14, 0, 12, -10))}
    arms_b = {"rightArm": arm(22, 0, 20, -16), "leftArm": mirror(arm(22, 0, 20, -16))}
    up = {"body": {"pitch": -6, "bend": 2, "y": 0.0, "roll": 0, "yaw": 0}}
    lifted = {"body": {"pitch": -8, "bend": 4, "y": 0.07, "roll": 0, "yaw": 0}}
    drawn = {"rightLeg": leg(-2, 2, 18), "leftLeg": leg(4, -2, 22)}
    a = p(arms_a, HANG, up)
    pika_anims.write_loop("phoenix_semi_hover", 36, [
        (0, "inoutsine", a),
        (12, "inquad", p(arms_b, drawn, lifted)),
        (24, "outsine", p(arms_a, HANG, up)),
        (36, "inoutsine", a),
    ], "Tori Tori, Model: Phoenix: the half form hovering, upright, the legs hanging, lifted with each beat of the wings.", FLY_PARTS)
    lean = {"body": {"pitch": -38, "bend": 2, "y": 0.0, "roll": 0, "yaw": 0}}
    lean_lift = {"body": {"pitch": -41, "bend": 5, "y": 0.05, "roll": 0, "yaw": 0}}
    trail = {"rightLeg": leg(16, 2, 8), "leftLeg": leg(22, -2, 12)}
    trail_b = {"rightLeg": leg(10, 2, 4), "leftLeg": leg(16, -2, 8)}
    swept = {"rightArm": arm(34, 0, 16, -8), "leftArm": mirror(arm(34, 0, 16, -8))}
    swept_b = {"rightArm": arm(42, 0, 22, -12), "leftArm": mirror(arm(42, 0, 22, -12))}
    a = p(swept, trail, lean)
    pika_anims.write_loop("phoenix_semi_fly", 32, [
        (0, "inoutsine", a),
        (11, "inquad", p(swept_b, trail_b, lean_lift)),
        (22, "outsine", p(swept, trail, lean)),
        (32, "inoutsine", a),
    ], "Tori Tori, Model: Phoenix: the half form flying on, leant into the flight, the legs trailing.", FLY_PARTS)
    flat = {"body": {"pitch": -64, "bend": 0, "y": 0.0, "roll": 0, "yaw": 0}}
    flat_lift = {"body": {"pitch": -66, "bend": 3, "y": 0.04, "roll": 0, "yaw": 0}}
    stream = {"rightLeg": leg(8, 2, 2), "leftLeg": leg(12, -2, 4)}
    tucked = {"rightArm": arm(52, 0, 10, -4), "leftArm": mirror(arm(52, 0, 10, -4))}
    tucked_b = {"rightArm": arm(58, 0, 14, -6), "leftArm": mirror(arm(58, 0, 14, -6))}
    a = p(tucked, stream, flat)
    pika_anims.write_loop("phoenix_semi_fast", 36, [
        (0, "inoutsine", a),
        (12, "inquad", p(tucked_b, stream, flat_lift)),
        (24, "outsine", p(tucked, stream, flat)),
        (36, "inoutsine", a),
    ], "Tori Tori, Model: Phoenix: the half form sprinting through the air, all but flat, the legs streaming behind.", FLY_PARTS)
    sway_l = {"body": {"pitch": -32, "bend": 2, "y": 0.0, "roll": -6, "yaw": 0}}
    sway_r = {"body": {"pitch": -32, "bend": 2, "y": 0.0, "roll": 6, "yaw": 0}}
    open_arms = {"rightArm": arm(20, 0, 34, -6), "leftArm": mirror(arm(20, 0, 34, -6))}
    glide_legs = {"rightLeg": leg(12, 2, 8), "leftLeg": leg(16, -2, 12)}
    a = p(open_arms, glide_legs, sway_l)
    pika_anims.write_loop("phoenix_semi_glide", 64, [
        (0, "inoutsine", a),
        (32, "inoutsine", p(open_arms, glide_legs, sway_r)),
        (64, "inoutsine", a),
    ], "Tori Tori, Model: Phoenix: the half form gliding down on still wings, swaying slowly from side to side.", FLY_PARTS)
    for name in ("phoenix_semi_hover", "phoenix_semi_fly", "phoenix_semi_fast", "phoenix_semi_glide"):
        save(name, source(name), WRITTEN[name]["description"])


def main():
    bullets()
    blue_flames()
    majestic()
    flight()
    names = sorted(n for n in WRITTEN if n.startswith("phoenix_"))
    print(f"wrote {len(names)} Phoenix animations: {', '.join(names)}")


if __name__ == "__main__":
    main()

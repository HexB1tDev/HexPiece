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
- phoenix_burst (C again, the human): the fist shut and drawn in, then flung open as the vortex goes off;
- phoenix_majestic (X, the half form): the right knee drawn up and the arms flung back as the leg turns to flame (to 12), the leg driven
  down and forward as a talon through the dash, straight out at the kick (22), then drawn back into the flight;
- phoenix_semi_hover, phoenix_semi_fly, phoenix_semi_quick, phoenix_semi_fast: the half form's flight (client/phoenix/PhoenixFlight
  picks them by its speed and lays the whole body along its flight): it never walks, so the legs hang or trail behind; the arms are
  the wings (the model's own wings laid down the arms), posed every frame by phoenix/SemiFlight.wing, beating faster the faster it
  flies.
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
BURST_LENGTH = 16
# Majestic Kick's beats (phoenix/KickScene)
KICK_LIGHT = 10
KICK_RISE = 34
KICK_APEX = 46
KICK_DIVE = 58
KICK_CONTACT = 66
KICK_HIT = 70
KICK_CLEAR = 86
KICK_OVER = 108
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


def emote(name, duration, moves, description, stop_extra=4, whole=False):
    """A clip from its keys; the head keyed only where the {whole} body is the scene's."""
    moves = [m for m in moves if whole or "head" not in m]
    moves.sort(key=lambda m: m["tick"])
    save(name, {"version": 3, "emote": {"beginTick": 0, "endTick": duration, "stopTick": duration + stop_extra, "isLoop": False,
                                        "returnTick": 0, "degrees": True, "easeBeforeKeyframe": True, "moves": moves}}, description)


def bullets():
    point = p(rightArm=arm(-90, 4, 2, -2), leftArm=arm(12, 0, -14, -30), body={"yaw": 16})
    kick = p(point, rightArm={"pitch": -99, "bend": -16}, leftArm={"pitch": 16}, body={"yaw": 19, "bend": -1})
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
    up = p(rightArm=arm(-128, 0, 6, -6), body={"yaw": 6, "bend": -2})
    in_left = p(rightArm=arm(-96, -10, -24, -8), body={"yaw": -6})
    down = p(rightArm=arm(-62, 0, 4, -8), body={"yaw": 2, "bend": 2})
    thrust = p(rightArm=arm(-91, 6, 4, -2), leftArm=arm(20, 0, -20, -34), body={"yaw": 22, "bend": 2})
    held = p(thrust, rightArm={"pitch": -88, "bend": -6}, body={"yaw": 19, "bend": 1})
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


def burst():
    """C again: the hand still out toward the vortex, its fist shut and drawn in, then flung open as the vortex goes off along itself."""
    shut = p(rightArm=arm(-72, -8, 8, -78), leftArm=arm(8, 0, -12, -22), body={"yaw": -8})
    flung = p(rightArm=arm(-94, 6, 14, -2), leftArm=arm(18, 0, -20, -30), body={"yaw": 16, "bend": -1})
    write_parts("phoenix_burst", BURST_LENGTH, [
        (0, "linear", REST),
        (2, "outsine", shut),
        (4, "outexpo", flung),
        (8, "linear", p(flung, rightArm={"pitch": -91})),
        (BURST_LENGTH, "inoutsine", REST),
    ], "Tori Tori, Model: Phoenix: Blue Flames set off, the fist shut and drawn in, then flung open.", ARMS)
    save("phoenix_burst", source("phoenix_burst"), WRITTEN["phoenix_burst"]["description"])


# the half form in the air: the legs hanging together, the arms riding back with the wings
HANG = {"rightLeg": leg(6, 2, 10), "leftLeg": leg(10, -2, 14)}
HOVER_BODY = {"body": {"pitch": -6, "bend": 2, "y": 0.0, "roll": 0, "yaw": 0}}


def majestic():
    """Majestic Kick (phoenix/KickScene has its beats and turns the whole body: client/phoenix/PhoenixFlight.lean): the limbs and the head.
    The arms are the wings."""
    def wings(pitch, yaw, roll):
        return {"rightArm": arm(pitch, yaw, roll, 0), "leftArm": mirror(arm(pitch, yaw, roll, 0))}

    def body(pitch=0.0, bend=0.0):
        return {"body": {"pitch": pitch, "bend": bend, "y": 0.0, "roll": 0, "yaw": 0}}

    def head(pitch):
        return {"head": {"pitch": pitch, "yaw": 0, "roll": 0}}
    flying = p(HANG, wings(-16, 0, 90), body(), head(0))
    flare = p(wings(-48, 0, 106), body(bend=8), head(12), rightLeg=leg(-34, 3, 46), leftLeg=leg(-14, -3, 34))
    settle = p(wings(-10, 0, 78), body(bend=2), head(6), rightLeg=leg(-26, 3, 44), leftLeg=leg(8, -3, 16))
    drawn = p(wings(4, 0, 62), body(bend=8), head(14), rightLeg=leg(-98, 5, 112), leftLeg=leg(12, -4, 20))
    held = p(wings(10, 0, 56), body(bend=11), head(4), rightLeg=leg(-106, 5, 118), leftLeg=leg(14, -4, 24))
    gather = p(wings(-30, 0, 122), body(bend=16), head(-6), rightLeg=leg(-92, 5, 116), leftLeg=leg(-20, -4, 50))
    launch = p(wings(14, 0, 22), body(bend=-6), head(-22), rightLeg=leg(10, 2, 8), leftLeg=leg(16, -2, 22))
    top = p(wings(-20, 0, 128), body(bend=-4), head(26), rightLeg=leg(-18, 3, 26), leftLeg=leg(4, -3, 40))
    tuck = p(wings(-62, 0, 44), body(bend=30), head(34), rightLeg=leg(-112, 5, 124), leftLeg=leg(-104, -5, 120))
    spear = p(wings(34, 0, 66), body(bend=6), head(46), rightLeg=leg(-3, 0, 0), leftLeg=leg(-74, -6, 112))
    drive = p(wings(46, 0, 48), body(bend=8), head(50), rightLeg=leg(-6, 0, 0), leftLeg=leg(-82, -6, 118))
    contact = p(wings(18, 0, 84), body(bend=20), head(48), rightLeg=leg(-10, 0, 16), leftLeg=leg(-88, -6, 122))
    through = p(wings(6, 0, 96), body(bend=4), head(44), rightLeg=leg(2, 0, 0), leftLeg=leg(-70, -6, 108))
    off = p(wings(-52, 0, 60), body(bend=26), head(24), rightLeg=leg(-100, 5, 116), leftLeg=leg(-94, -5, 112))
    opened = p(wings(-26, 0, 118), body(bend=-4), head(10), rightLeg=leg(-10, 3, 22), leftLeg=leg(4, -3, 30))
    beats = [
        (0, "linear", flying),
        (4, "outcubic", flare),
        (KICK_LIGHT, "inoutsine", settle),
        (KICK_LIGHT + 12, "inoutsine", drawn),
        (KICK_RISE - 5, "inoutsine", held),
        (KICK_RISE, "outsine", gather),
        (KICK_RISE + 4, "outcubic", launch),
        (KICK_APEX, "inoutsine", top),
        (KICK_APEX + 5, "inoutsine", tuck),
        (KICK_DIVE - 3, "linear", tuck),
        (KICK_DIVE, "outcubic", spear),
        (KICK_CONTACT - 1, "linear", drive),
        (KICK_CONTACT, "linear", contact),
        (KICK_HIT, "linear", contact),
        (KICK_HIT + 1, "outcubic", through),
        (KICK_HIT + 3, "linear", through),
        (KICK_HIT + 6, "inoutsine", off),
        (KICK_HIT + 10, "linear", off),
        (KICK_CLEAR, "outsine", opened),
        (KICK_CLEAR + 8, "inoutsine", settle),
        (KICK_OVER, "inoutsine", flying),
    ]
    moves = []
    for tick, easing, q in beats:
        moves += keyframes(tick, easing, q, LIMBS + ("head",))
    emote("phoenix_majestic", KICK_OVER, moves, "Tori Tori, Model: Phoenix: Majestic Kick, the wings flared to a stop, the knee drawn up as the"
          " leg becomes a talon of blue flame, over at the top of the climb and down on the foe foot first, and back off it.", whole=True)


def flight():
    """The half form's four loops: the body and the legs. The arms ARE the wings (client/phoenix/PhoenixFx lays each wing of the model
    down its arm) and client/phoenix/PhoenixFlight poses them every frame (phoenix/SemiFlight.wing): level with the world, reaching
    forward, beating up and down across the line of flight, quicker the faster it flies, whatever way the body leans; the arms keyed here
    (spread level, reaching forward) are only what the clip would show on its own. The body is never leant or lifted by a clip:
    client/phoenix/PhoenixFlight turns the whole body along its flight as an elytra's flier lies (upright hanging, flat at speed, head
    first in a dive), and the wings are levelled against that lean alone. Hanging in the air the legs hang together, drawn up a little
    and let down again; flying on, they trail along the body, closer together the faster it goes. The loop's length: hanging 1.5 s,
    flying on 1.1 s, quicker 0.75 s, fast 0.5 s."""
    spread = {"rightArm": arm(-16, 0, 90, 0), "leftArm": mirror(arm(-16, 0, 90, 0))}
    still = {"body": {"pitch": 0, "bend": 0, "y": 0.0, "roll": 0, "yaw": 0}}
    drawn = {"rightLeg": leg(-2, 2, 14), "leftLeg": leg(4, -2, 18)}
    pika_anims.write_loop("phoenix_semi_hover", 30, [
        (0, "inoutsine", p(spread, HANG, still)),
        (15, "inoutsine", p(spread, drawn, still)),
        (30, "inoutsine", p(spread, HANG, still)),
    ], "Tori Tori, Model: Phoenix: the half form hovering, upright, its arms spread as the wings, the legs hanging together, drawn up and "
       "let down.", FLY_PARTS)

    def trailing(name, length, spread_legs, about):
        trail = {"rightLeg": leg(6, spread_legs, 4), "leftLeg": leg(10, -spread_legs, 6)}
        trail_b = {"rightLeg": leg(2, spread_legs, 2), "leftLeg": leg(6, -spread_legs, 4)}
        pika_anims.write_loop(name, length, [
            (0, "inoutsine", p(spread, trail, still)),
            (round(length * 0.5), "inoutsine", p(spread, trail_b, still)),
            (length, "inoutsine", p(spread, trail, still)),
        ], about, FLY_PARTS)
    trailing("phoenix_semi_fly", 22, 2,
             "Tori Tori, Model: Phoenix: the half form flying on, its body along its flight, its legs trailing along it.")
    trailing("phoenix_semi_quick", 15, 1.5,
             "Tori Tori, Model: Phoenix: the half form flying faster, its legs trailing closer together.")
    trailing("phoenix_semi_fast", 10, 1,
             "Tori Tori, Model: Phoenix: the half form at full speed, flat along its flight, its legs trailing straight behind.")
    for name in ("phoenix_semi_hover", "phoenix_semi_fly", "phoenix_semi_quick", "phoenix_semi_fast"):
        save(name, source(name), WRITTEN[name]["description"])


def main():
    bullets()
    blue_flames()
    burst()
    majestic()
    flight()
    names = sorted(n for n in WRITTEN if n.startswith("phoenix_"))
    print(f"wrote {len(names)} Phoenix animations: {', '.join(names)}")


if __name__ == "__main__":
    main()

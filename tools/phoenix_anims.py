#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""3.7.0 (the owner: "improve it so the players body slowly becomes the phoenix, arms become the wings and etc."): the Tori Tori no
Mi, Model: Phoenix's change: the arms rising out to the sides as wings while the fire runs up them (phoenix_form: out level by tick 10,
up a little past level by 15, held while the human is fire and then the phoenix); going, held out while the phoenix closes back into
the human, let down by 26 (phoenix_unform). phoenix/PhoenixForm.armRaise is the same beats (the figure of fire's arms follow it).

Writes src/main/resources/assets/hexhaki/player_animation/phoenix_form.json and phoenix_unform.json. No clip keys a leg or the head
(tools/gura_anims.write_parts).

Usage: python3 tools/phoenix_anims.py
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

from gura_anims import REST, write_parts  # noqa: E402
import pika_anims  # noqa: E402
from style_anims import arm, leg, mirror, p  # noqa: E402

LEVEL = p(rightArm=arm(-6, 0, 88, -6), leftArm=mirror(arm(-6, 0, 88, -6)), body={"yaw": 0, "bend": -3})
WINGS = p(rightArm=arm(-8, 0, 102, -8), leftArm=mirror(arm(-8, 0, 102, -8)), body={"yaw": 0, "bend": -7})
PARTS = ("body", "torso", "rightArm", "leftArm")


STAND = p(REST, rightLeg=leg(0, 0, 0), leftLeg=leg(0, 0, 0))
ALL = ("body", "torso", "rightArm", "leftArm", "rightLeg", "leftLeg")


# (tools/anim.skeleton: the body's pitch + leans it back, its bend + forward; an arm's pitch + back, a leg's - forward)


def fuji():
    """X Fujiazami (phoenix/PhoenixMoveArt.FUJI_*). After 4.8.2 (the owner: "give every move some love, same idea but better and more
    graceful"): the charge 5 ticks (was 8), the dash 6, the throw at 11: coiled into a lunge, turned a little, the arms swept back and out
    like folded wings while the fire gathers; driven forward low, the arms swept further back, the back leg trailing; uncoiled with the
    throw, the arms flung forward and up after the one thrown (up into the air in front), a follow-through; let back up."""
    charge = p(rightArm=arm(50, 0, 38, -10), leftArm=mirror(arm(50, 0, 38, -10)), rightLeg=leg(-28, 2, 44), leftLeg=leg(22, -2, 26),
               body={"yaw": 8, "bend": 14, "pitch": -6})
    dash = p(rightArm=arm(76, 0, 30, -4), leftArm=mirror(arm(76, 0, 30, -4)), rightLeg=leg(10, 0, 34), leftLeg=leg(38, 0, 16),
             body={"yaw": 0, "bend": 20, "pitch": -16})
    throw = p(rightArm=arm(-112, 0, 16, -4), leftArm=mirror(arm(-104, 0, 22, -4)), rightLeg=leg(-16, 2, 16), leftLeg=leg(16, -2, 8),
              body={"yaw": -6, "bend": 2, "pitch": 4})
    follow = p(rightArm=arm(-96, 0, 26, -10), leftArm=mirror(arm(-90, 0, 30, -10)), rightLeg=leg(-10, 2, 12), leftLeg=leg(10, -2, 8),
               body={"yaw": -3, "bend": 4, "pitch": 0})
    pika_anims.write_parts("phoenix_fuji", 27, [
        (0, "linear", STAND),
        (4, "outsine", charge),
        (5, "linear", charge),
        (7, "outexpo", dash),
        (11, "linear", dash),
        (13, "outexpo", throw),
        (17, "outsine", follow),
        (27, "inoutsine", STAND),
    ], "Tori Tori, Model: Phoenix: Fujiazami: coiled into a lunge, the arms swept back like wings, the dash, the arms flung up after the"
       " one thrown.", ALL)


TALON_CROUCH, TALON_RISE, TALON_HANG = 3, 9, 5  # phoenix/PhoenixMoveArt's (the leg's keys below are its talonLeg)


def talon_leg(t):
    """phoenix/PhoenixMoveArt.talonLeg: the right leg's pitch at clip tick t (the burning leg is drawn there)."""
    def smooth(x):
        x = max(0.0, min(1.0, x))
        return x * x * (3 - 2 * x)
    top = TALON_CROUCH + TALON_RISE
    if t < top - 4:
        return -20.0 * smooth((t - TALON_CROUCH) / 6.0)
    if t < top + TALON_HANG:
        return -20.0 - 100.0 * smooth((t - top + 4) / (TALON_HANG + 2.0))
    return -120.0 + 140.0 * smooth((t - top - TALON_HANG) / 4.0)


def talon():
    """C Talon Slam (phoenix/PhoenixMoveArt.TALON_*). After 4.8.2: crouch 3, rise 9, hang 5 (were 4, 12, 8), the slam about 4 after: the
    crouch, the arms gathered low and back; the leap, the arms beating down and out like wings (no longer crossed over the head); at the
    top spread level, leaning back, the right leg raised high in front (talon_leg: its keys at 8, 16 and 21 are PhoenixMoveArt.talonLeg's);
    the leg driven down with the slam, the arms swept down and back; the landing crouch; up."""
    top = TALON_CROUCH + TALON_RISE
    crouch = p(rightArm=arm(38, 0, 24, -18), leftArm=mirror(arm(38, 0, 24, -18)), rightLeg=leg(-32, 3, 62), leftLeg=leg(-32, -3, 62),
               body={"yaw": 0, "bend": 16, "pitch": -6})
    leap = p(rightArm=arm(-10, 0, 128, -10), leftArm=mirror(arm(-10, 0, 128, -10)), rightLeg=leg(-12, 2, 24), leftLeg=leg(14, -2, 34),
             body={"yaw": 0, "bend": -6, "pitch": 2})
    spread = p(rightArm=arm(-8, 0, 98, -6), leftArm=mirror(arm(-8, 0, 98, -6)), rightLeg=leg(-60, 4, 10), leftLeg=leg(14, -2, 44),
               body={"yaw": 0, "bend": -6, "pitch": 6})
    raised = p(rightArm=arm(-14, 0, 104, -6), leftArm=mirror(arm(-14, 0, 104, -6)), rightLeg=leg(-120, 4, 0), leftLeg=leg(16, -2, 46),
               body={"yaw": 0, "bend": -8, "pitch": 8})
    slam = p(rightArm=arm(48, 0, 42, -10), leftArm=mirror(arm(48, 0, 42, -10)), rightLeg=leg(20, 2, 6), leftLeg=leg(-12, -2, 54),
             body={"yaw": 0, "bend": 18, "pitch": -10})
    land = p(rightArm=arm(30, 0, 56, -20), leftArm=mirror(arm(30, 0, 56, -20)), rightLeg=leg(-30, 3, 68), leftLeg=leg(-30, -3, 68),
             body={"yaw": 0, "bend": 18, "pitch": -8})
    k1, k2, k3 = top - 4, top + TALON_HANG - 1, top + TALON_HANG + 4
    pika_anims.write_parts("phoenix_talon", 36, [
        (0, "linear", STAND),
        (TALON_CROUCH, "outsine", crouch),
        (6, "outexpo", leap),
        (k1, "linear", p(leap, rightLeg={"pitch": round(talon_leg(k1), 2)})),
        (top, "outsine", p(spread, rightLeg={"pitch": round(talon_leg(top), 2)})),
        (k2, "inoutsine", p(raised, rightLeg={"pitch": round(talon_leg(k2), 2)})),
        (k3, "inexpo", p(slam, rightLeg={"pitch": round(talon_leg(k3), 2)})),
        (k3 + 3, "outsine", land),
        (k3 + 6, "linear", land),
        (36, "inoutsine", STAND),
    ], "Tori Tori, Model: Phoenix: Talon Slam: the crouch, the leap on beating wings, the right leg raised high and lit, driven down in"
       " the slam, the landing.", ALL)


INFERNO_FORM, INFERNO_KICKS, INFERNO_EVERY = 5, 14, 2  # phoenix/PhoenixMoveArt's
INFERNO_LAST = INFERNO_FORM + INFERNO_KICKS * INFERNO_EVERY
INFERNO_FLIP = INFERNO_LAST + 10
INFERNO_LAND = INFERNO_FLIP + 8


def inferno():
    """V Phoenix Inferno (phoenix/PhoenixMoveArt.INFERNO_*). After 4.8.2: the wings form by 5 (was 8); fourteen kicks every 2 ticks
    (were twelve every 3), the right leg out at each, high and middle by turns, the body turning into them, chambered between; the last
    kick up at 33; the backflip to 43 (the body's pitch round a whole turn, legs tucked: it lands as it ends, PhoenixMoveArt.INFERNO_FLIP);
    the landing; up by 51."""
    stance = p(rightArm=arm(-20, 0, 64, -20), leftArm=mirror(arm(-30, 0, 54, -30)), rightLeg=leg(-40, 4, 70), leftLeg=leg(6, -4, 22),
               body={"yaw": 24, "bend": -4, "pitch": 4})
    chamber = p(stance, rightLeg=leg(-58, 4, 84))
    beats = [(0, "linear", STAND), (INFERNO_FORM - 1, "outsine", stance)]
    for k in range(INFERNO_KICKS):
        t = INFERNO_FORM + INFERNO_EVERY * k
        high = k % 2 == 0
        out = p(stance, rightLeg=leg(-100 if high else -80, 4, 2), body={"yaw": 32 if high else 26, "bend": -6, "pitch": 7 if high else 4},
                rightArm=arm(-24, 0, 70 if high else 60, -20))
        beats.append((t, "outexpo", out))
        beats.append((t + 1, "insine", chamber))
    up = p(stance, rightLeg=leg(-150, 4, 0), leftLeg=leg(4, -4, 10), rightArm=arm(10, 0, 74, -10), leftArm=mirror(arm(10, 0, 74, -10)),
           body={"yaw": 10, "bend": -10, "pitch": 14})
    tuck = p(rightArm=arm(-40, 0, 40, -60), leftArm=mirror(arm(-40, 0, 40, -60)), rightLeg=leg(-70, 4, 100), leftLeg=leg(-70, -4, 100),
             body={"yaw": 0, "bend": 10})
    land = p(rightArm=arm(30, 0, 52, -20), leftArm=mirror(arm(30, 0, 52, -20)), rightLeg=leg(-30, 3, 64), leftLeg=leg(-30, -3, 64),
             body={"yaw": 0, "bend": 16, "pitch": -6})
    last = INFERNO_LAST
    beats += [
        (last, "outexpo", up),
        (last + 1, "linear", p(up, body={"pitch": 20})),
        (last + 4, "linear", p(tuck, body={"pitch": 150})),
        (last + 7, "linear", p(tuck, body={"pitch": 280})),
        (INFERNO_FLIP, "outsine", p(tuck, body={"pitch": 360})),
        (INFERNO_FLIP + 2, "outsine", p(land, body={"pitch": 360})),
        (INFERNO_LAND, "inoutsine", p(STAND, body={"pitch": 360})),
    ]
    pika_anims.write_parts("phoenix_inferno", INFERNO_LAND, beats,
                           "Tori Tori, Model: Phoenix: Phoenix Inferno: fourteen burning kicks of the right leg, high and middle, the last"
                           " one up, a backflip, the landing.", ALL)


def bluebird():
    """B Bluebird (held: PhoenixMoveArt.BLUE_MOST 40, was 60): the hands cupped in front of the chest round the growing ball, opening
    wider as it grows, the body leaning back a little under it, trembling with its weight; let go (phoenix_bluebird_throw): both arms
    thrust out after it, then let down."""
    cup = p(rightArm=arm(-72, 18, 6, -30), leftArm=mirror(arm(-72, 18, 6, -30)), body={"yaw": 0, "bend": 4})
    full = p(rightArm=arm(-70, 18, 22, -22), leftArm=mirror(arm(-70, 18, 22, -22)), body={"yaw": 0, "bend": 1})
    beats = [(0, "linear", REST), (5, "outsine", cup)]
    for k in range(7):
        t = 10 + 5 * k
        f = min(1.0, t / 40.0)
        roll = 6 + 16 * f
        bend = 4 - 3 * f
        wob = 2 if k % 2 else -2
        beats.append((t, "inoutsine", p(cup, rightArm={"pitch": -72 + wob, "roll": roll}, leftArm={"pitch": -72 - wob, "roll": -roll},
                                        body={"bend": bend})))
    beats.append((44, "linear", full))
    write_parts("phoenix_bluebird", 44, beats, "Tori Tori, Model: Phoenix: Bluebird: the hands cupped round the ball of fire, opening as"
                " it grows, held.", PARTS)
    thrust = p(rightArm=arm(-92, 4, 6, -2), leftArm=mirror(arm(-92, 4, 6, -2)), body={"yaw": 0, "bend": 8})
    write_parts("phoenix_bluebird_throw", 16, [
        (0, "linear", full),
        (2, "outexpo", thrust),
        (7, "linear", thrust),
        (16, "inoutsine", REST),
    ], "Tori Tori, Model: Phoenix: Bluebird let go: both arms thrust out after the ball.", PARTS)


def glide():
    # 4.8.2 (the owner: "fly in a badass way with it"): the human's flight (server/PhoenixMoves.fly): the arms (the wings) spread wide,
    # beating slowly, the body leaning into the flight; 40 ticks, played again every 40 while they fly
    import math
    beats = [(0, "linear", WINGS)]
    for t in range(4, 41, 4):
        f = math.sin(t / 40.0 * 2.0 * math.pi * 2.0)
        beats.append((t, "inoutsine", p(WINGS, rightArm={"roll": WINGS["rightArm"]["roll"] + 14 * f},
                                        leftArm={"roll": WINGS["leftArm"]["roll"] - 14 * f}, body={"bend": 10})))
    write_parts("phoenix_glide", 40, beats, "Tori Tori, Model: Phoenix: flying as a human: the arms spread as wings, beating slowly.", PARTS)


FLY_PARTS = ("body", "torso", "rightArm", "leftArm", "rightLeg", "leftLeg")


def wings(roll, pitch, bend):
    """Both arms as the wings, mirrored: {roll} up from the sides (90 level), {pitch} forward (-) or back (+), the elbows {bend}."""
    return {"rightArm": arm(pitch, 0, roll, bend), "leftArm": mirror(arm(pitch, 0, roll, bend))}


def flight():
    """After 4.8.2 (the owner: "we need better flying animations for the SEMI-Transformed state"): the human flying on the phoenix's
    wings (server/PhoenixMoves.fly), four loops the client picks by how they fly (client/phoenix/PhoenixFlightClient), faded between.
    4.8.4 (the owner: "the hovering animations are atrocious ... the flying animation ... the wings aren't even beating, bro. And the
    character is looking down at the floor"): every one beats as a bird beats: the downstroke driven hard and quick, down and forward,
    the wings straight and spread (the elbows all but straight), the body lifted by it; the recovery slower, the wings swept back and up
    with the elbows bent (folded a little, as a bird lifts its wings edge-on), then spread again at the top; the legs following late.
      phoenix_fly_hover   hanging in the air, upright: big full strokes (a second each), the legs dangling, kicking a little after each
      phoenix_fly_cruise  flying on, leant into the flight: strong strokes (0.8 s), the legs trailing
      phoenix_fly_fast    sprinting, all but flat: quick powerful strokes (0.7 s) swept well back, the legs streaming behind
      phoenix_fly_glide   coming down without a beat, the wings held level, the body swaying slowly from side to side
    The head is never keyed: client/phoenix/PhoenixFlightClient tips it up by the body's lean, so the player's own look stays theirs and
    a level look looks ahead (the clips lean the whole body over: the head went with it, down at the floor)."""
    # hover: 20 ticks, the downstroke 0 -> 7 (quick), the recovery 7 -> 20 (folded at 14). 4.9.2 (the owner: "the flapping is
    # attrocious"): a stroke a bird makes, not a clap: the top 34 degrees over level (the wing's own rise over the arm took the old 52
    # up past upright, the wings all but meeting over the head), the bottom 30 under; on the way up the wing folds back at its wrist
    # (PhoenixForm.fold, as fast as the arm rises)
    top = wings(124, 10, -14)
    bottom = wings(60, -26, -2)
    recover = wings(94, 36, -38)
    hang = {"rightLeg": leg(4, 2, 14), "leftLeg": leg(12, -2, 20)}
    kick = {"rightLeg": leg(-6, 2, 8), "leftLeg": leg(2, -2, 12)}
    drift = {"rightLeg": leg(8, 2, 18), "leftLeg": leg(16, -2, 24)}
    upright = {"body": {"pitch": -4, "bend": 2, "y": 0.0, "roll": 0, "yaw": 0}}
    lifted = {"body": {"pitch": -9, "bend": 8, "y": 0.09, "roll": 0, "yaw": 0}}
    settling = {"body": {"pitch": -2, "bend": 0, "y": 0.04, "roll": 0, "yaw": 0}}
    a = p(top, hang, upright)
    pika_anims.write_loop("phoenix_fly_hover", 20, [
        (0, "inoutsine", a),
        (7, "inquad", p(bottom, kick, lifted)),
        (14, "outsine", p(recover, drift, settling)),
        (20, "inoutsine", a),
    ], "Tori Tori, Model: Phoenix: hovering as a human on the wings: big full strokes driven down and forward, recovered swept back"
       " and folded, the legs dangling.", FLY_PARTS)
    # cruise: 16 ticks, leant into the flight
    lean = {"body": {"pitch": -40, "bend": 2, "y": 0.0, "roll": 0, "yaw": 0}}
    lean_lift = {"body": {"pitch": -44, "bend": 6, "y": 0.06, "roll": 0, "yaw": 0}}
    lean_rec = {"body": {"pitch": -38, "bend": 0, "y": 0.03, "roll": 0, "yaw": 0}}
    trail = {"rightLeg": leg(14, 2, 8), "leftLeg": leg(20, -2, 14)}
    trail_kick = {"rightLeg": leg(8, 2, 4), "leftLeg": leg(14, -2, 10)}
    a = p(wings(120, 18, -14), trail, lean)
    pika_anims.write_loop("phoenix_fly_cruise", 16, [
        (0, "inoutsine", a),
        (6, "inquad", p(wings(62, -22, -2), trail_kick, lean_lift)),
        (11, "outsine", p(wings(96, 38, -36), trail, lean_rec)),
        (16, "inoutsine", a),
    ], "Tori Tori, Model: Phoenix: flying on as a human: leant into the flight, strong strokes, the legs trailing.", FLY_PARTS)
    # fast: 14 ticks, all but flat, the stroke swept well back
    flat = {"body": {"pitch": -66, "bend": 0, "y": 0.0, "roll": 0, "yaw": 0}}
    flat_lift = {"body": {"pitch": -68, "bend": 4, "y": 0.05, "roll": 0, "yaw": 0}}
    streaming = {"rightLeg": leg(6, 2, 2), "leftLeg": leg(10, -2, 6)}
    a = p(wings(116, 30, -12), streaming, flat)
    pika_anims.write_loop("phoenix_fly_fast", 14, [
        (0, "inoutsine", a),
        (5, "inquad", p(wings(66, -4, -2), streaming, flat_lift)),
        (9, "outsine", p(wings(94, 46, -34), streaming, flat)),
        (14, "inoutsine", a),
    ], "Tori Tori, Model: Phoenix: sprinting through the air as a human: all but flat, quick powerful strokes swept back.", FLY_PARTS)
    sway_l = {"body": {"pitch": -36, "bend": 2, "y": 0.0, "roll": -5, "yaw": 0}}
    sway_r = {"body": {"pitch": -36, "bend": 2, "y": 0.0, "roll": 5, "yaw": 0}}
    glide_legs = {"rightLeg": leg(10, 2, 8), "leftLeg": leg(14, -2, 12)}
    a = p({"rightArm": arm(4, 0, 98, -6), "leftArm": mirror(arm(4, 0, 90, -6))}, glide_legs, sway_l)
    pika_anims.write_loop("phoenix_fly_glide", 40, [
        (0, "inoutsine", a),
        (20, "inoutsine", p({"rightArm": arm(4, 0, 90, -6), "leftArm": mirror(arm(4, 0, 98, -6))}, glide_legs, sway_r)),
        (40, "inoutsine", a),
    ], "Tori Tori, Model: Phoenix: gliding down as a human: the wings held level, the body swaying slowly.", FLY_PARTS)


def main():
    glide()
    flight()
    write_parts("phoenix_form", 40, [
        (0, "linear", REST),
        (10, "outsine", LEVEL),
        (15, "inoutsine", WINGS),
        (40, "linear", WINGS),
    ], "Tori Tori, Model: Phoenix: the arms rise out to the sides as wings while the blue fire runs up them.", PARTS)
    write_parts("phoenix_unform", 26, [
        (0, "linear", WINGS),
        (16, "inoutsine", LEVEL),
        (26, "inoutsine", REST),
    ], "Tori Tori, Model: Phoenix: the arms held out as the phoenix closes back into the human, then let down.", PARTS)
    fuji()
    talon()
    inferno()
    bluebird()
    print("wrote phoenix_form, phoenix_unform, phoenix_fuji, phoenix_talon, phoenix_inferno, phoenix_bluebird, phoenix_bluebird_throw")


if __name__ == "__main__":
    main()

#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The Ito Ito no Mi's own animations. The hand does the work, never a sword's swing: the strings are whipped out of the fingers by a cocked
hand flicked out straight (the elbow snapping open), forehand then backhand; a finger levelled for the string bullets; the hand raised high
and raked down for Goshikito's five strings; one arm pointed straight ahead while Overheat winds itself in front of the fist; a
puppeteer's two hands for Parasite, hauled back and thrown to fling who hangs from them; the web drawn out between the hands and shoved
away; the arm straight up at the sky while the Birdcage's strings pour up, then the hand yanked down to close it; both hands hauling a
wave of string over the head and throwing it down, or flung open and driven ahead with sixteen lances, for the Awakening.

Writes src/main/resources/assets/hexhaki/player_animation/ito_<move>.json and client/npc/ItoPoses (StylePoser samples them: the
gathering rope sits on the posed fist). Every strike lands on the tick server/ItoMoves lands it (a lash on 2, Goshikito's rake on 5).
No clip keys a leg, the head, nor the body's place or pitch (tools/gura_anims.write_parts: the arms and the upper body only); no stance.

Usage: python3 tools/ito_anims.py
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import json  # noqa: E402

from gura_anims import ANIM_DIR, ARMS, REST, RIGHT, tremble, write_parts  # noqa: E402
from style_anims import WRITTEN, arm, java_poses, leg, mirror, p  # noqa: E402


# ------------------------------------------------------------------------------------------------------ LMB: String Slash

def slash():
    # forehand: the hand cocked back by the right shoulder (the elbow bent and up), then flicked out across to the left, the elbow
    # snapping straight: a whip cracked, not a blade swung (server/ItoMoves lands it on tick 2)
    cocked = p(rightArm=arm(-70, 62, 30, -70), leftArm=arm(-18, 0, -14, -26), body={"yaw": -20, "bend": -2})
    flick = p(rightArm=arm(-92, -32, 6, -2), leftArm=arm(10, 0, -16, -20), body={"yaw": 18, "bend": 5})
    write_parts("ito_slash_1", 10, [
        (0, "linear", REST),
        (1, "insine", cocked),
        (2, "outexpo", flick),
        (4, "outsine", p(flick, rightArm={"yaw": -44, "pitch": -84})),
        (10, "inoutsine", REST),
    ], "Ito Ito: String Slash: the hand cocked by the shoulder and flicked out across, strings lashing from the fingers.", ARMS)
    # backhand: the forearm folded across the chest, the hand by the left shoulder, then flung open out to the right
    folded = p(rightArm=arm(-42, -32, 4, -84), leftArm=arm(-10, 0, -14, -24), body={"yaw": 20, "bend": 2})
    flung = p(rightArm=arm(-90, 52, 10, -2), leftArm=arm(14, 0, -16, -20), body={"yaw": -18, "bend": 4})
    write_parts("ito_slash_2", 10, [
        (0, "linear", REST),
        (1, "insine", folded),
        (2, "outexpo", flung),
        (4, "outsine", p(flung, rightArm={"yaw": 62, "roll": 14})),
        (10, "inoutsine", REST),
    ], "Ito Ito: String Slash: a backhand, the folded arm flung open, strings lashing out to the side.", ARMS)


# ------------------------------------------------------------------------------------------------------ RMB: Tamaito

FINGER = p(rightArm=arm(-90, -6, 4, -2), leftArm=arm(8, 0, -14, -22), body={"yaw": 12, "bend": 1})


def tamaito():
    # one finger levelled at the crosshair, the hand jolting up as the ball of string leaves it
    jolt = p(FINGER, rightArm=arm(-103, -4, 6, -16), body={"yaw": 8, "bend": -3})
    write_parts("ito_shot", 9, [
        (0, "linear", p(FINGER, rightArm={"bend": -26})),
        (1, "outexpo", jolt),
        (4, "outsine", FINGER),
        (9, "inoutsine", REST),
    ], "Ito Ito: Tamaito: a finger levelled, the hand jolted up as the string bullet leaves it.", ARMS)
    # held: shot after shot, one every four ticks, right and left hand by turns
    both = p(rightArm=arm(-90, -6, 4, -2), leftArm=mirror(arm(-90, -6, 4, -2)), body={"bend": 1})
    beats = [(0, "linear", p(both, leftArm=mirror(arm(-60, 0, 14, -40))))]
    for k in range(6):
        up = arm(-103, -4, 6, -16)
        beats.append((4 * k + 1, "outexpo", p(both, **({"leftArm": mirror(up)} if k % 2 == 0 else {"rightArm": up}), body={"yaw": -7 if k % 2 == 0 else 7, "bend": -2})))
        beats.append((4 * k + 4, "outsine", both))
    beats.append((30, "inoutsine", REST))
    write_parts("ito_burst", 30, beats, "Ito Ito: Tamaito held: string bullets off both hands by turns.", ARMS)


# ------------------------------------------------------------------------------------------------------ Z: Goshikito

def goshiki():
    # the hand raised high, fingers to the sky (five strings standing up out of them), then raked down in front: the five strings come
    # down onto everything ahead on tick 5
    raised = p(rightArm=arm(-166, 10, -14, -12), leftArm=arm(-14, 0, -16, -20), body={"yaw": -10, "bend": -6})
    raked = p(rightArm=arm(-58, -22, 6, -4), leftArm=arm(16, 0, -18, -16), body={"yaw": 14, "bend": 8})
    write_parts("ito_goshiki", 18, [
        (0, "linear", REST),
        (3, "outback", raised),
        (4, "linear", p(raised, rightArm={"pitch": -170})),
        (5, "outexpo", raked),
        (9, "outsine", p(raked, rightArm={"pitch": -50})),
        (18, "inoutsine", REST),
    ], "Ito Ito: Goshikito: the hand raised high, then raked down, five strings coming down onto everything ahead.", ARMS)


# ------------------------------------------------------------------------------------------------------ X: Overheat

POINTED = p(rightArm=arm(-90, -10, 6, -2), leftArm=arm(14, 0, -14, -22), body={"yaw": 14, "bend": 4})


def overheat():
    # held: one arm pointed straight ahead at the crosshair, the string winding itself in front of the fist (it trembles harder as it
    # heats); let go: the arm is thrown back past the shoulder and lashed out after the whip, then comes down
    beats = [(0, "linear", REST), (4, "outsine", POINTED)]
    beats += tremble(POINTED, 6, 96, 4, lambda b, s: p(b, rightArm={"pitch": -90 + 1.2 * s, "yaw": -10 - 0.8 * s}))
    write_parts("ito_heat_charge", 96, beats,
                "Ito Ito: Overheat held: one arm pointed straight ahead, the red-hot string winding itself in front of the fist.", ARMS)
    lash = p(POINTED, rightArm=arm(-78, -24, 4, 0), leftArm=arm(26, 0, -18, -24), body={"yaw": 22, "bend": 7})
    kick = p(POINTED, rightArm=arm(-112, 6, 2, -24), body={"yaw": 2, "bend": -7})
    write_parts("ito_heat_fire", 14, [
        (0, "constant", POINTED),
        (1, "outexpo", kick),
        (3, "outexpo", lash),
        (7, "outsine", p(lash, rightArm={"pitch": -70})),
        (14, "inoutsine", REST),
    ], "Ito Ito: Overheat let go: the arm jolted up by the kick, then lashed out after the whip.", ARMS)


# ------------------------------------------------------------------------------------------------------ C: Parasite

def parasite():
    # both hands thrown out, the threads sinking in; then a puppeteer's hands, high and loose, one tugging after the other
    out = p(rightArm=arm(-92, -8, 8, -2), leftArm=mirror(arm(-92, -8, 8, -2)), body={"bend": 3})
    high = p(rightArm=arm(-78, 4, 16, -34), leftArm=mirror(arm(-78, 4, 16, -34)), body={"bend": -3})
    beats = [(0, "linear", REST), (2, "outexpo", out), (5, "outback", high)]
    for k in range(9):
        right = k % 2 == 0
        tug = arm(-94, 2, 14, -52)
        ease = arm(-66, 6, 20, -26)
        beats.append((10 + 10 * k, "inoutsine", p(high, rightArm=tug if right else ease, leftArm=mirror(ease if right else tug),
                                                  body={"yaw": 6 if right else -6, "bend": -3})))
    beats.append((104, "inoutsine", REST))
    write_parts("ito_parasite", 104, beats, "Ito Ito: Parasite: a puppeteer's hands, one tugging at its threads after the other.", ARMS)
    # let go: both hands hauled back over the shoulder and thrown forward, and what hangs from them with it
    back = p(rightArm=arm(-150, 12, -10, -46), leftArm=mirror(arm(-128, 10, -4, -52)), body={"yaw": -12, "bend": -7})
    thrown = p(rightArm=arm(-74, -18, 6, 0), leftArm=mirror(arm(-70, -10, 8, -4)), body={"yaw": 12, "bend": 8})
    write_parts("ito_fling", 14, [
        (0, "linear", high),
        (2, "outsine", back),
        (4, "outexpo", thrown),
        (8, "outsine", p(thrown, rightArm={"pitch": -60}, leftArm={"pitch": -56})),
        (14, "inoutsine", REST),
    ], "Ito Ito: Parasite let go: both hands hauled back and thrown forward, the puppet flung with them.", ARMS)


# ------------------------------------------------------------------------------------------------------ V: Spider's Web

def web():
    # the hands crossed before the chest and torn apart, the web drawn out between them; again: both palms driven forward
    crossed = p(rightArm=arm(-72, -34, 0, -48), leftArm=mirror(arm(-72, -34, 0, -48)), body={"bend": 3})
    spread = p(rightArm=arm(-86, 38, 14, -8), leftArm=mirror(arm(-86, 38, 14, -8)), body={"bend": -5})
    write_parts("ito_web", 16, [
        (0, "linear", REST),
        (2, "outsine", crossed),
        (4, "outexpo", spread),
        (10, "outsine", p(spread, rightArm={"yaw": 42}, leftArm={"yaw": -42})),
        (16, "inoutsine", REST),
    ], "Ito Ito: Spider's Web: the crossed hands torn apart, the web drawn out between them.", ARMS)
    drawn = p(rightArm=arm(-64, 10, 18, -86), leftArm=mirror(arm(-64, 10, 18, -86)), body={"bend": -6})
    driven = p(rightArm=arm(-92, -4, 6, 0), leftArm=mirror(arm(-92, -4, 6, 0)), body={"bend": 8})
    write_parts("ito_web_throw", 14, [
        (0, "linear", REST),
        (1, "outsine", drawn),
        (3, "outexpo", driven),
        (8, "outsine", driven),
        (14, "inoutsine", REST),
    ], "Ito Ito: Spider's Web thrown: both palms driven forward, the web flying off them.", ARMS)


# ------------------------------------------------------------------------------------------------------ N: Birdcage

SKY = p(rightArm=arm(-172, 4, -12, -2), leftArm=arm(-10, 0, -18, -24), body={"bend": -8})


def birdcage():
    # held: the arm straight up at the sky, the stream of strings pouring out of the hand
    beats = [(0, "linear", REST), (4, "outback", SKY)]
    beats += tremble(SKY, 6, 96, 4, lambda b, s: p(b, rightArm={"pitch": -172 + 1.0 * s, "roll": -12 - 1.2 * s}))
    write_parts("ito_cage_charge", 96, beats, "Ito Ito: Birdcage held: the arm straight up at the sky, strings pouring up out of the hand.",
                ARMS)
    flung = p(SKY, rightArm=arm(-160, 4, -30, -4), body={"bend": -9})
    write_parts("ito_cage_cast", 14, [
        (0, "constant", SKY),
        (2, "outexpo", flung),
        (6, "outsine", SKY),
        (14, "inoutsine", REST),
    ], "Ito Ito: Birdcage let go: the hand flung open, the strings spreading into the cage.", ARMS)
    # recast: the raised hand clenched and yanked down to the chest, pulling the cage shut
    pulled = p(rightArm=arm(-26, -8, 14, -38), leftArm=arm(-6, 0, -16, -24), body={"yaw": 8, "bend": 8})
    write_parts("ito_cage_close", 16, [
        (0, "linear", REST),
        (3, "outsine", p(SKY, rightArm={"roll": -30, "yaw": 14})),
        (5, "outexpo", pulled),
        (12, "constant", pulled),
        (16, "inoutsine", REST),
    ], "Ito Ito: Birdcage recast: the raised hand clenched and yanked down, the cage closing.", ARMS)


# ------------------------------------------------------------------------------------------------------ B: Black Knight

def knight():
    # the hand held out low, then drawn up as if lifting somebody by their strings: weaving it, or (pressed again) bursting it
    out = p(rightArm=arm(-48, 22, 18, -6), body={"yaw": -6, "bend": 2})
    lifted = p(rightArm=arm(-104, 26, 6, -48), body={"yaw": -10, "bend": -5})
    write_parts("ito_knight", 16, [
        (0, "linear", REST),
        (2, "outsine", out),
        (9, "inoutsine", lifted),
        (11, "outback", p(lifted, rightArm={"pitch": -112, "bend": -66})),
        (16, "inoutsine", REST),
    ], "Ito Ito: Black Knight: the hand held out low, then drawn up as if lifting somebody by their strings.", RIGHT)


# ------------------------------------------------------------------------------------------------------ M: Awakening

def breaker():
    # both hands hauled up from low at the sides to over the head, the wave rearing up with them; hung there a moment; thrown down ahead,
    # the wave coming down with them on tick 11 (ito/ItoAwaken.CRASH)
    low = p(rightArm=arm(26, 8, 24, -16), leftArm=mirror(arm(26, 8, 24, -16)), body={"bend": 3})
    over = p(rightArm=arm(-160, 16, -10, -20), leftArm=mirror(arm(-160, 16, -10, -20)), body={"bend": -7})
    down = p(rightArm=arm(-68, -10, 8, -3), leftArm=mirror(arm(-68, -10, 8, -3)), body={"bend": 5})
    write_parts("ito_breaker", 24, [
        (0, "linear", REST),
        (2, "outsine", low),
        (7, "outcubic", over),
        (8, "linear", p(over, rightArm={"pitch": -166}, leftArm={"pitch": -166})),
        (11, "incubic", down),
        (15, "outsine", p(down, rightArm={"pitch": -62}, leftArm={"pitch": -62})),
        (24, "inoutsine", REST),
    ], "Ito Ito: Awakening: both hands hauled up over the head and thrown down ahead, a wave of string rearing and falling with them.", ARMS)


def sixteen():
    # the arms crossed before the chest, then flung wide open, the lances winding themselves behind (ito/ItoAwaken.seat); held; the right
    # arm driven at the crosshair on 13 and jolted by each pair that leaves, one every other tick; the hand closed and pulled in on 38 as
    # all sixteen let go
    crossed = p(rightArm=arm(-66, -34, 2, -56), leftArm=mirror(arm(-60, -30, 2, -62)), body={"bend": 3})
    wide = p(rightArm=arm(-70, 58, 34, -10), leftArm=mirror(arm(-70, 58, 34, -10)), body={"bend": -6})
    aim = p(rightArm=arm(-91, -8, 4, 0), leftArm=mirror(arm(-52, 46, 30, -24)), body={"yaw": 12, "bend": 2})
    beats = [(0, "linear", REST), (3, "outsine", crossed), (7, "outback", wide), (10, "linear", p(wide, rightArm={"pitch": -73}, leftArm={"pitch": -73})), (12, "linear", wide)]
    for k in range(8):
        beats.append((13 + 2 * k, "outexpo", aim))
        beats.append((14 + 2 * k, "outsine", p(aim, rightArm=arm(-97, -7, 4, -9), body={"yaw": 9, "bend": -1})))
    beats += [
        (35, "outsine", aim),
        (38, "outexpo", p(rightArm=arm(-46, -18, 10, -74), leftArm=mirror(arm(-14, 6, 18, -30)), body={"yaw": 4, "bend": -2})),
        (41, "linear", p(rightArm=arm(-44, -18, 10, -74), leftArm=mirror(arm(-12, 6, 18, -28)), body={"yaw": 4, "bend": -2})),
        (48, "inoutsine", REST),
    ]
    write_parts("ito_sixteen", 48, beats,
                "Ito Ito: Awakening with Haki: the arms flung open as sixteen black lances wind themselves behind, driven ahead as they are thrown, closed as they burst.", ARMS)


# ------------------------------------------------------------------------------------------------------ Sky Road (the air jump)

# Sky Road: a run in the air, so the legs are keyed here (it is running): long, easy strides, the arms spread loosely; the lean and the bank
# into turns are the body's momentum, turned by client/ito/SkyRoad round the hips (never keyed: they follow the speed and the turn).
# Loops; never the head.
SKY_PARTS = {"body": ("yaw", "roll", "bend"), "rightArm": ("pitch", "yaw", "roll", "bend"), "leftArm": ("pitch", "yaw", "roll", "bend"),
             "rightLeg": ("pitch", "yaw", "roll", "bend"), "leftLeg": ("pitch", "yaw", "roll", "bend")}


def write_loop(name, duration, beats, description):
    moves = []
    for tick, easing, q in beats:
        for part, channels in SKY_PARTS.items():
            values = q.get(part, {})
            for channel in channels:
                moves.append({"tick": tick, "easing": easing, part: {channel: round(float(values.get(channel, 0.0)), 3)}})
    moves.sort(key=lambda m: m["tick"])
    data = {"version": 3, "name": name, "author": "HexPiece", "description": description,
            "emote": {"beginTick": 0, "endTick": duration, "stopTick": duration + 3, "isLoop": True, "returnTick": 0,
                      "degrees": True, "easeBeforeKeyframe": True, "moves": moves}}
    WRITTEN[name] = data
    with open(os.path.join(ANIM_DIR, name + ".json"), "w", encoding="utf-8") as handle:
        json.dump(data, handle, indent=1)
        handle.write("\n")


def sky():
    # a long bound: the front leg reaching far forward from a high knee, the back leg trailing with its shin kicked up behind; the arms
    # spread loosely out to the sides, swaying against the stride; the chest a little forward
    def stride(front_right, reach, trail, arms_out, sway):
        f = leg(-reach, 0, 24)
        b = leg(trail, 0, 82)
        ra = arm(-8 * sway, 0, arms_out, -12)
        la = mirror(arm(8 * sway, 0, arms_out, -12))
        return p(rightLeg=f if front_right else b, leftLeg=mirror(b) if front_right else mirror(f), rightArm=ra, leftArm=la,
                 body={"yaw": 7 * sway, "bend": 8})
    a = stride(True, 78, 42, 52, 1)
    b = stride(False, 78, 42, 52, -1)
    write_loop("ito_sky_run", 16, [(0, "inoutsine", a), (8, "inoutsine", b), (16, "inoutsine", a)],
               "Ito Ito: Sky Road: running through the air in long bounds, the arms spread loosely, carried by strings.")
    # faster and longer: the steps drawn out like a skater's, the arms swept back and out
    def skate(front_right, sway):
        f = leg(-96, 0, 12)
        b = leg(58, 0, 64)
        ra = arm(26 - 6 * sway, 0, 40, -6)
        la = mirror(arm(26 + 6 * sway, 0, 40, -6))
        return p(rightLeg=f if front_right else b, leftLeg=mirror(b) if front_right else mirror(f), rightArm=ra, leftArm=la,
                 body={"yaw": 5 * sway, "bend": 12})
    a = skate(True, 1)
    b = skate(False, -1)
    write_loop("ito_sky_sprint", 10, [(0, "inoutsine", a), (5, "inoutsine", b), (10, "inoutsine", a)],
               "Ito Ito: Sky Road at speed: an aggressive sprint through the sky, the steps long as a skater's.")
    # hanging at rest on the strings: upright, one leg slightly bent, the arms loose at the sides, swaying a little
    h0 = p(rightLeg=leg(-12, 0, 30), leftLeg=mirror(leg(4, 0, 6)), rightArm=arm(4, 0, 14, -8), leftArm=mirror(arm(4, 0, 14, -8)),
           body={"roll": 1.5, "bend": 0})
    h1 = p(rightLeg=leg(-16, 0, 36), leftLeg=mirror(leg(2, 0, 4)), rightArm=arm(2, 0, 18, -10), leftArm=mirror(arm(6, 0, 12, -6)),
           body={"roll": -1.5, "bend": 2})
    write_loop("ito_sky_hover", 40, [(0, "inoutsine", h0), (20, "inoutsine", h1), (40, "inoutsine", h0)],
               "Ito Ito: Sky Road at rest: hanging easy on the strings, one leg slightly bent, the arms loose at the sides.")


# The hang from one string and the tricks client/ito/SkyRoad plays between strides. The tricks turn the whole body (its pitch: the flip, the
# swing), so they key it.
TRICK_PARTS = dict(SKY_PARTS, body=("pitch", "yaw", "roll", "bend"))
# the right hand straight up, gripping a string over the head: raised out by the side (from the run's arms out it never crosses the face)
UP_RIGHT = arm(-6, 0, 152, -4)


def write_trick(name, duration, beats, description, loop=False):
    moves = []
    for tick, easing, q in beats:
        for part, channels in TRICK_PARTS.items():
            values = q.get(part, {})
            for channel in channels:
                moves.append({"tick": tick, "easing": easing, part: {channel: round(float(values.get(channel, 0.0)), 3)}})
    moves.sort(key=lambda m: m["tick"])
    data = {"version": 3, "name": name, "author": "HexPiece", "description": description,
            "emote": {"beginTick": 0, "endTick": duration, "stopTick": duration + 3, "isLoop": loop, "returnTick": 0,
                      "degrees": True, "easeBeforeKeyframe": True, "moves": moves}}
    WRITTEN[name] = data
    with open(os.path.join(ANIM_DIR, name + ".json"), "w", encoding="utf-8") as handle:
        json.dump(data, handle, indent=1)
        handle.write("\n")


def tricks():
    run = p(rightLeg=leg(-40, 0, 30), leftLeg=mirror(leg(30, 0, 60)), rightArm=arm(0, 0, 50, -12), leftArm=mirror(arm(0, 0, 50, -12)),
            body={"bend": 8})
    # the backflip and the leap play as a swing lets go of its string or a leap leaves the hang: they start from the grip (the right
    # hand still up on the string, the left reaching ahead, the knees bent)
    letgo = p(rightArm=UP_RIGHT, leftArm=mirror(arm(-64, 0, 28, -16)), rightLeg=leg(-24, 0, 42), leftLeg=mirror(leg(-12, 0, 30)),
              body={"bend": 2})
    # the hang: one hand up on a string, the other arm loose and swinging, the legs dangling and pedalling slowly, the body turning a
    # little on the string and swaying
    def hang(k):
        return p(rightArm=UP_RIGHT, leftArm=mirror(arm(10 * k, 0, 14 + 4 * k, -16 + 6 * k)),
                 rightLeg=leg(-14 * k, 0, 24 + 8 * k), leftLeg=mirror(leg(10 * k, 0, 10 - 6 * k)),
                 body={"yaw": 7 * k, "roll": 2.5 * k, "bend": 2})
    write_trick("ito_sky_hang", 48, [(0, "inoutsine", hang(1)), (12, "inoutsine", hang(0)), (24, "inoutsine", hang(-1)),
                                     (36, "inoutsine", hang(0)), (48, "inoutsine", hang(1))],
                "Ito Ito: Sky Road at rest: hanging by one hand from a string, the other arm and the legs swinging easy.", loop=True)
    # the backflip to another string: tucked, a whole turn back, opening with the right hand thrown up to catch the next string; the
    # turn stepped back to 0 on the last tick (360 is 0 seen: the fade out never unwinds it)
    tuck = dict(rightLeg=leg(-112, 0, 118), leftLeg=mirror(leg(-108, 0, 122)), rightArm=arm(-46, 0, 14, -64), leftArm=mirror(arm(-46, 0, 14, -64)))
    write_trick("ito_sky_backflip", 14, [
        (0, "linear", letgo),
        (2, "outsine", p(tuck, body={"pitch": 50, "bend": 14})),
        (5, "linear", p(tuck, body={"pitch": 190, "bend": 16})),
        (8, "linear", p(tuck, body={"pitch": 300, "bend": 10})),
        (11, "outsine", p(rightLeg=leg(-8, 0, 14), leftLeg=mirror(leg(4, 0, 8)), rightArm=UP_RIGHT, leftArm=mirror(arm(-10, 0, 46, -10)),
                          body={"pitch": 360, "bend": 0})),
        (13, "linear", p(rightLeg=leg(-8, 0, 14), leftLeg=mirror(leg(4, 0, 8)), rightArm=UP_RIGHT, leftArm=mirror(arm(-10, 0, 46, -10)),
                         body={"pitch": 360})),
        (14, "constant", p(rightLeg=leg(-8, 0, 14), leftLeg=mirror(leg(4, 0, 8)), rightArm=UP_RIGHT, leftArm=mirror(arm(-10, 0, 46, -10)),
                           body={"pitch": 0})),
    ], "Ito Ito: Sky Road: a tucked backflip from one string to the next, the hand thrown up to catch it.")
    # the leap: a flying split from string to string, the arms flung wide, the body arched; then gathered, the hand up for the next
    split = p(rightLeg=leg(-96, 0, 0), leftLeg=mirror(leg(64, 0, 6)), rightArm=arm(-20, 0, 112, -6), leftArm=mirror(arm(-20, 0, 112, -6)),
              body={"bend": -10})
    write_trick("ito_sky_leap", 12, [
        (0, "linear", letgo), (3, "outback", split), (8, "linear", p(split, body={"bend": -12})),
        (12, "inoutsine", p(rightLeg=leg(-20, 0, 30), leftLeg=mirror(leg(10, 0, 20)), rightArm=UP_RIGHT, leftArm=mirror(arm(-20, 0, 40, -10)),
                            body={"bend": 4})),
    ], "Ito Ito: Sky Road: a flying split leap from one string to the next.")
    # the skip: a knee driven high, the other foot kicked up behind, the opposite arm pumped up; then the other way round
    def skip(k):
        right = k > 0
        high = leg(-102, 0, 96)
        back = leg(28, 0, 104)
        pump = arm(-18, 0, 138, -12)
        low = arm(36, 0, 18, -20)
        return p(rightLeg=high if right else back, leftLeg=mirror(back if right else high), rightArm=low if right else pump,
                 leftArm=mirror(pump if right else low), body={"roll": 5 * k, "yaw": -8 * k, "bend": -4})
    write_trick("ito_sky_skip", 10, [(0, "linear", run), (3, "outback", skip(1)), (6, "inoutsine", skip(-1)), (10, "inoutsine", run)],
                "Ito Ito: Sky Road: a skip from string to string, a knee high, the other foot kicked up behind.")
    # the swing: the right hand catches a string overhead and the body swings under it like a pendulum (back, then far forward, the feet
    # leading), lets go at the top of the swing and flies on to the next
    grip = dict(rightArm=UP_RIGHT, leftArm=mirror(arm(-10, 0, 70, -10)))
    write_trick("ito_sky_swing", 20, [
        (0, "linear", run),
        (3, "outsine", p(grip, rightLeg=leg(10, 0, 30), leftLeg=mirror(leg(16, 0, 40)), body={"pitch": -28, "bend": -6})),
        (10, "inoutsine", p(grip, rightLeg=leg(-40, 0, 8), leftLeg=mirror(leg(-34, 0, 12)), body={"pitch": 36, "bend": 6})),
        (14, "outsine", p(grip, rightLeg=leg(-58, 0, 10), leftLeg=mirror(leg(-50, 0, 16)), body={"pitch": 44, "bend": 8})),
        (17, "inoutsine", p(rightArm=arm(-60, 0, 40, -10), leftArm=mirror(arm(-40, 0, 56, -10)), rightLeg=leg(-30, 0, 30),
                            leftLeg=mirror(leg(-10, 0, 40)), body={"pitch": 12, "bend": 4})),
        (20, "inoutsine", run),
    ], "Ito Ito: Sky Road: a string caught overhead, a swing under it like a pendulum, let go at the top to fly on.")


# The swing on one string (client/ito/SkyRoad turns the whole body along the string round the hand, so the clip keeps the body upright: the
# hand straight up on the string, the left hand reaching ahead for the next one, the legs pumping), the climb up steps of string like
# stairs (a step every 5 ticks: the knee driven up onto the next step, the other leg pushing off, the arms swinging loose), and the drop
# (Shift: arms flung up, legs dangling).
def swing_climb_drop():
    def swinging(k):
        return p(rightArm=UP_RIGHT, leftArm=mirror(arm(-70 - 8 * k, 0, 26 + 4 * k, -14)),
                 rightLeg=leg(-26 * k if k > 0 else 14, 0, 44 if k > 0 else 22), leftLeg=mirror(leg(-16 if k > 0 else 20, 0, 30 if k > 0 else 36)),
                 body={"bend": 4 * k, "roll": 2 * k})
    write_loop("ito_sky_swinging", 24, [(0, "inoutsine", swinging(1)), (12, "inoutsine", swinging(-1)), (24, "inoutsine", swinging(1))],
               "Ito Ito: Sky Road: swinging on one string like a pendulum, the hand straight up on it, the other reaching for the next.")

    def stepping(right):
        up = leg(-78, 0, 92)
        push = leg(14, 0, 8)
        back = arm(30, 0, 18, -8)
        front = arm(-46, 0, 20, -26)
        k = 1 if right else -1
        return p(rightLeg=up if right else push, leftLeg=mirror(push if right else up), rightArm=back if right else front,
                 leftArm=mirror(front if right else back), body={"yaw": 6 * k, "bend": 10})

    def planting(right):
        down = leg(-26, 0, 30)
        lift = leg(26, 0, 50)
        k = 1 if right else -1
        return p(rightLeg=down if right else lift, leftLeg=mirror(lift if right else down), rightArm=arm(14, 0, 18, -10),
                 leftArm=mirror(arm(-14, 0, 18, -16)) if right else mirror(arm(14, 0, 18, -10)), body={"yaw": 3 * k, "bend": 12})
    write_loop("ito_sky_climb", 10, [(0, "outsine", stepping(True)), (3, "inoutsine", planting(True)), (5, "outsine", stepping(False)),
                                     (8, "inoutsine", planting(False)), (10, "outsine", stepping(True))],
               "Ito Ito: Sky Road: climbing up steps of string like stairs, a knee driven up onto each step.")

    def dropping(k):
        return p(rightArm=arm(-12 - 6 * k, 0, 128 + 8 * k, -10), leftArm=mirror(arm(-12 + 6 * k, 0, 128 - 8 * k, -10)),
                 rightLeg=leg(-10 - 6 * k, 0, 18 + 8 * k), leftLeg=mirror(leg(8 + 6 * k, 0, 8)), body={"bend": -5})
    write_loop("ito_sky_drop", 16, [(0, "inoutsine", dropping(1)), (8, "inoutsine", dropping(-1)), (16, "inoutsine", dropping(1))],
               "Ito Ito: Sky Road: dropping through the air, the arms flung up, the legs dangling.")


def main():
    slash()
    tamaito()
    goshiki()
    overheat()
    parasite()
    web()
    birdcage()
    knight()
    breaker()
    sixteen()
    sky()
    tricks()
    swing_climb_drop()
    names = sorted(n for n in WRITTEN if n.startswith("ito_"))
    java_poses(names, "ItoPoses", "tools/ito_anims.py", "the String fruit's animations' keyframes, for the strings on the fist")
    print(f"wrote {len(names)} Ito animations and their poses")


if __name__ == "__main__":
    main()

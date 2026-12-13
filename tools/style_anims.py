#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""2.1.1: the fighting styles' animations: custom movesets, choreographed move by move.

Writes src/main/resources/assets/hexhaki/player_animation/style_<style>_<move>.json for every StyleMove (and the Shark Skin Counter's
answering palm). Every move's strike lands on the very tick the server lands its blow (StyleMove's hits; StyleTests checks the
animation has a keyframe there and lasts as long as the move), anticipated by a wind-up, followed through with an overshoot, recovered
into the style's stance. The spine rule of tools/anim_hand.py holds: leans are the body bend (head and arms carried), never a torso
pitch. Whole turns snap back to 0 on a "constant" keyframe once the turn is done (the same facing), so no fade ever unwinds a spin.

Conventions (PlayerAnimator + bendy-lib, degrees): arm pitch - raises forward (-90 level, -180 straight up), + swings back; right arm
roll + out to the side (left -); a raised right arm's yaw + swings it out (left -); elbow bend - flexes; leg pitch - forward; knee bend +
flexes; head pitch + looks down; body yaw + turns left (the right shoulder comes forward); body z - moves forward; body y + up (blocks);
body bend + hunches forward.

Usage: python3 tools/style_anims.py
"""
import json
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from notice import JAVA_HEADER  # noqa: E402  (HexPiece's authorship and disclaimer notice)
from anim_hand import arms, legs, pose, spine  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "src/main/resources/assets/hexhaki/player_animation")
PARTS = {
    "body": ("x", "y", "z", "pitch", "yaw", "roll", "bend"),
    "torso": ("pitch", "yaw", "roll", "bend"),
    "head": ("pitch", "yaw", "roll"),
    "rightArm": ("pitch", "yaw", "roll", "bend"),
    "leftArm": ("pitch", "yaw", "roll", "bend"),
    "rightLeg": ("pitch", "yaw", "roll", "bend"),
    "leftLeg": ("pitch", "yaw", "roll", "bend"),
}
WRITTEN = {}


def arm(pitch=0.0, yaw=0.0, roll=0.0, bend=0.0):
    return {"pitch": pitch, "yaw": yaw, "roll": roll, "bend": bend}


def leg(pitch=0.0, roll=0.0, bend=0.0, yaw=0.0):
    return {"pitch": pitch, "roll": roll, "bend": bend, "yaw": yaw}


def mirror(a):
    """A right arm or leg pose for the left side."""
    return {"pitch": a.get("pitch", 0.0), "yaw": -a.get("yaw", 0.0), "roll": -a.get("roll", 0.0), "bend": a.get("bend", 0.0)}


def p(*pieces, **parts):
    """A pose: the pieces merged in order, then the parts given (each replaces only the channels it names)."""
    out = {}
    for piece in pieces:
        for part, values in (piece or {}).items():
            out.setdefault(part, {}).update(values)
    for part, values in parts.items():
        out.setdefault(part, {}).update(values)
    return out


# 2.1.3: the arms stay naturally lowered when idle, walking or sprinting, and choosing a style never locks an attacking pose. The arms
# rise only through a blow's wind-up, strike and recovery, then blend back into normal movement, and a blow that allows movement keeps
# the legs' own:
# EASE_IN: no keyframe on tick 0, so every animated part eases out of whatever the player was doing (arms swinging as they walk, a
#   stance below, the blow before) into the wind-up, and back to it after the recovery (stopTick 5 ticks on).
# FREE_LEGS: the legs are left out of the file, so the game keeps walking, sprinting or standing them; the body is never raised or
#   lowered (it would lift or sink the walking feet), its turn, lean and the arms carry the blow. Kicks, the knee, the ground punch
#   and the shoulder charge keep their legs.
# 3.5.7: Fishman Karate's clips were removed with the style, and Iron Fist's old ones with its old moves (it was remade from 3.5.8 on)
PUNCHES = ("style_six_powers_finger_r", "style_six_powers_finger_l", "style_six_powers_palm",
           # Iron Fist's four-punch combo and the Fist of Love leave the legs to the game
           "style_brawler_m1_jab", "style_brawler_m1_straight", "style_brawler_m1_hook", "style_brawler_m1_hammer", "style_brawler_love")
# 2.4.4: the Brick Fist eases in like a punch but plants its legs (it is stepped into, so it reads as strong)
EASE_IN = set(PUNCHES)
FREE_LEGS = set(PUNCHES)


def write(name, duration, beats, description, stop_extra=3):
    moves = []
    if name in EASE_IN:
        beats = [beat for beat in beats if beat[0] > 0]
        stop_extra = max(stop_extra, 5)
    for tick, easing, q in beats:
        q = spine(q)
        if name in FREE_LEGS:
            # the legs walk on their own, so nothing may tip the whole body over them: its height, pitch and roll would sink, lift or
            # skate the feet; a lean back or forward goes into the bend (which carries the head and arms and leaves the legs)
            q = {part: dict(values) for part, values in q.items() if part not in ("rightLeg", "leftLeg")}
            body = q.setdefault("body", {})
            body["bend"] = body.get("bend", 0.0) - body.get("pitch", 0.0)
            body["y"] = body["pitch"] = body["roll"] = 0.0
        for part, channels in PARTS.items():
            if name in FREE_LEGS and part in ("rightLeg", "leftLeg"):
                continue
            values = q.get(part, {})
            for channel in channels:
                moves.append({"tick": tick, "easing": easing, part: {channel: round(float(values.get(channel, 0.0)), 3)}})
    moves.sort(key=lambda m: m["tick"])
    data = {"version": 3, "name": name, "author": "HexPiece 2.1.3" if name in EASE_IN else "HexPiece 2.1.1", "description": description,
            "emote": {"beginTick": 0, "endTick": duration, "stopTick": duration + stop_extra, "isLoop": False, "returnTick": 0,
                      "degrees": True, "easeBeforeKeyframe": True, "moves": moves}}
    WRITTEN[name] = data
    with open(os.path.join(OUT, name + ".json"), "w", encoding="utf-8") as handle:
        json.dump(data, handle, indent=1)
        handle.write("\n")


def write_stance(name, duration, beats, description):
    """2.1.2: a combat-mode stance (R): a loop of the ARMS only. Every other part is left out of the file, so the game keeps animating it
    (walking, sneaking, looking round); the stance plays on its own layer under every move (client/StanceLayer), which eases in from it
    and back into it. The first and last beats are the same pose, so the loop has no seam."""
    assert beats[0][2] == beats[-1][2] and beats[-1][0] == duration, name + ": a loop ends where it starts"
    moves = []
    for tick, easing, q in beats:
        for part in ("rightArm", "leftArm"):
            values = q[part]
            for channel in PARTS[part]:
                moves.append({"tick": tick, "easing": easing, part: {channel: round(float(values.get(channel, 0.0)), 3)}})
    moves.sort(key=lambda m: m["tick"])
    data = {"version": 3, "name": name, "author": "HexPiece 2.1.2", "description": description,
            "emote": {"beginTick": 0, "endTick": duration, "stopTick": duration, "isLoop": True, "returnTick": 0,
                      "degrees": True, "easeBeforeKeyframe": True, "moves": moves}}
    WRITTEN[name] = data
    with open(os.path.join(OUT, name + ".json"), "w", encoding="utf-8") as handle:
        json.dump(data, handle, indent=1)
        handle.write("\n")


def breath(arms_pose, lift=1.0):
    """The stance breathing in: the shoulders rise a little, the elbows ease (degrees scaled by lift)."""
    out = {}
    for part, values in arms_pose.items():
        v = dict(values)
        side = 1.0 if part == "rightArm" else -1.0
        v["pitch"] = v.get("pitch", 0.0) - 1.6 * lift
        v["roll"] = v.get("roll", 0.0) + 1.2 * lift * side
        v["bend"] = v.get("bend", 0.0) + 3.0 * lift
        out[part] = v
    return out


def stances():
    """2.1.2: the combat stances, held while combat mode is on (R), a slow breath (40 ticks, 2 s) each: Black Leg's hands and Six
    Powers' one hand behind the back (relaxed poses, not attacking ones)."""
    def loop(name, arms_pose, description, lift=1.0):
        held = {k: dict(v) for k, v in arms_pose.items()}
        write_stance(name, 40, [(0, "linear", held), (20, "inoutsine", breath(held, lift)), (40, "inoutsine", held)], description)

    loop("style_black_leg_stance", BL_STANCE,
         "Black Leg combat stance: the hands clasped behind the back, as a cook keeps them out of the fight.", lift=0.5)
    loop("style_six_powers_stance", SP_STANCE,
         "Six Powers combat stance: upright and correct, the left hand behind the back, the right loose at the side.", lift=0.7)
    # 2.1.3: Fishman Karate and Iron Fist hold no stance: their arms hang and swing as the game's do until a blow raises them.


def shake(base, ticks, amp, parts=(("body", "roll"),)):
    beats = []
    for i, t in enumerate(ticks):
        q = p(base)
        for part, channel in parts:
            q.setdefault(part, {})
            q[part][channel] = q[part].get(channel, 0.0) + (amp if i % 2 == 0 else -amp)
        beats.append((t, "inoutsine", q))
    return beats


# ------------------------------------------------------------------------------------------------------------- Black Leg
# Hands clasped behind the back the whole time; the weight on the back leg, the kicking leg light.
# 2.1.2: the hands truly clasped at the small of the back (solved on the model: the hands meet behind the spine, the elbows out behind,
# no arm through the torso), where 2.1.1 only hung them at the back of each hip.
BACK_HAND = arm(94, -48, -75, -81)
BL_HANDS = {"rightArm": BACK_HAND, "leftArm": mirror(BACK_HAND)}
BL = p(BL_HANDS, rightLeg=leg(4, 2, 8), leftLeg=leg(-6, -2, 12), body={"y": -0.03, "yaw": -8}, head={"pitch": -2})
BL_STANCE = p(BL_HANDS)


def black_leg():
    s = "style_black_leg_"
    # 6.0.1: the string after the show's kick course (Collier, Epaule, Cotelette, Selle, Poitrine, Gigot, Mouton Shot), every blow aimed at
    # the cut it is named for on a standing foe (chest 1.15, shoulder 1.3, ribs 1.05, back 0.95, face 1.5, knees 0.45 blocks up), the
    # foot solved onto it on the rig (style/StyleRig); the hands stay in the pockets behind the back, the right leg kicks (it is the one
    # Diable Jambe lights). A turn is unwound with a constant beat where it is a whole turn, so no clip spins back as it ends.

    # Poitrine: the knee drawn up high, then the sole stabbed straight into the chest, the body leaning back over the standing leg
    write(s + "poitrine", 9, [
        (0, "linear", BL),
        (2, "inoutsine", p(BL, body={"y": 0.0, "z": -0.04, "pitch": 8, "yaw": -6}, rightLeg=leg(-124, 8, 118), leftLeg=leg(2, -2, 22))),
        (4, "outexpo", p(BL, body={"y": 0.04, "z": -0.14, "pitch": 18, "yaw": -4}, rightLeg=leg(-108, 18, 0), leftLeg=leg(6, -2, 14))),
        (5, "outback", p(BL, body={"y": 0.04, "z": -0.15, "pitch": 19, "yaw": -4}, rightLeg=leg(-110, 18, 0), leftLeg=leg(6, -2, 14))),
        (7, "inoutsine", p(BL, body={"y": 0.0, "z": -0.08, "pitch": 8, "yaw": -6}, rightLeg=leg(-96, 8, 104), leftLeg=leg(2, -2, 20))),
        (9, "inoutsine", BL),
    ], "Black Leg: Poitrine, the knee drawn up and the sole stabbed straight into the chest.")
    # Epaule: the leg swung up and round from the right, high over their shoulder, then chopped down onto it as the body leans in
    write(s + "epaule", 11, [
        (0, "linear", BL),
        (2, "inoutsine", p(BL, body={"y": -0.04, "yaw": -24, "pitch": 4}, rightLeg=leg(-38, 76, 30), leftLeg=leg(-4, -2, 26))),
        (4, "insine", p(BL, body={"y": 0.14, "yaw": -16, "pitch": 18}, rightLeg=leg(-130, -12, 8), leftLeg=leg(6, -2, 10))),
        (6, "outexpo", p(BL, body={"y": 0.06, "z": -0.08, "yaw": 6, "pitch": -4}, rightLeg=leg(-138, 4, 4), leftLeg=leg(2, -2, 18))),
        (7, "outback", p(BL, body={"y": -0.08, "z": -0.1, "yaw": 10, "pitch": -12}, rightLeg=leg(-104, 4, 10, -6), leftLeg=leg(-2, -2, 32))),
        (9, "inoutsine", p(BL, body={"y": -0.06, "z": -0.06, "yaw": 2, "pitch": -4}, rightLeg=leg(-26, 2, 18), leftLeg=leg(2, -2, 22))),
        (11, "inoutsine", BL),
    ], "Black Leg: Epaule, the leg swung high over the shoulder and chopped down onto it.")
    # Cotelette and Selle: dropped onto one hand (the left, planted where the feet stood, the arm upright under the shoulder and the body
    # tipped a little off it so the head stays clear of the ground), upside down, the right leg whipped round into the ribs; then the
    # spin turned back the other way, the leg driven into the small of the back. The body is moved round the planted hand as it spins
    # (each beat's x and z keep the hand still), as a body spinning on one hand turns about it.
    plant = {"leftArm": arm(-160, 0, 0, 0)}
    spun = {-20: (0.26, 0.31), 46: (0.39, -0.11), 90: (0.20, -0.35), 112: (0.05, -0.40), 124: (-0.03, -0.40), 76: (0.28, -0.29),
            58: (0.36, -0.19)}

    def inverted(yaw, right, left=leg(0, -24, 30)):
        x, z = spun[yaw]
        return p(BL, plant, body={"x": x, "z": z, "y": 0.44, "pitch": -160, "yaw": yaw}, rightLeg=right, leftLeg=left, head={"pitch": 24})
    write(s + "cotelette", 16, [
        (0, "linear", BL),
        (2, "inoutsine", p(BL, body={"y": -0.16, "pitch": -56, "yaw": -30, "x": 0.12, "z": 0.12}, leftArm=arm(-96, 0, 10, 0),
                           rightLeg=leg(34, 4, 40), leftLeg=leg(-40, -2, 70), head={"pitch": 24})),
        (4, "outsine", inverted(-20, leg(-4, 96, 96))),
        (6, "insine", inverted(46, leg(-4, 96, 44))),
        (7, "outexpo", inverted(90, leg(-4, 96, 4))),
        (8, "outback", inverted(112, leg(-4, 94, 4))),
        (9, "inoutsine", inverted(124, leg(-4, 90, 78))),
        (11, "outexpo", inverted(76, leg(-4, 106, 4))),
        (12, "outback", inverted(58, leg(-4, 104, 6))),
        (14, "inoutsine", p(BL, body={"y": -0.14, "pitch": -30, "yaw": 20, "x": 0.16, "z": -0.06}, leftArm=arm(-50, 0, 18, 0),
                            rightLeg=leg(-26, 8, 50), leftLeg=leg(-30, -2, 60), head={"pitch": 12})),
        (16, "inoutsine", BL),
    ], "Black Leg: Cotelette and Selle, upside down on one hand, the leg whipped into the ribs, then back the other way into the back.")
    # Mouton Shot: the weight loaded, a hop and a turn that puts the back to them, the knee tucked to the chest, then the whole body's
    # strength driven back through the right leg into the face, the body bowed away over the standing leg; the turn carried on round to
    # face them again (a whole turn, unwound at its end by a constant beat)
    write(s + "mouton", 16, [
        (0, "linear", BL),
        (2, "inoutsine", p(BL, body={"y": -0.12, "yaw": -40}, rightLeg=leg(-10, 4, 46), leftLeg=leg(-20, -2, 52))),
        (5, "insine", p(BL, body={"y": 0.06, "yaw": 110, "pitch": -16}, rightLeg=leg(-56, 4, 118), leftLeg=leg(-8, -2, 30),
                        head={"yaw": 40})),
        (7, "insine", p(BL, body={"y": 0.06, "z": -0.06, "yaw": 176, "pitch": -40}, rightLeg=leg(-40, 4, 126), leftLeg=leg(-40, 6, 22),
                        head={"yaw": 62, "pitch": -12})),
        (9, "outexpo", p(BL, body={"y": 0.06, "z": -0.12, "yaw": 180, "pitch": -52}, rightLeg=leg(80, -4, 4, 6), leftLeg=leg(-50, 8, 16),
                         head={"yaw": 70, "pitch": -24})),
        (10, "outback", p(BL, body={"y": 0.05, "z": -0.12, "yaw": 180, "pitch": -54}, rightLeg=leg(84, -4, 2, 6), leftLeg=leg(-52, 8, 16),
                          head={"yaw": 70, "pitch": -24})),
        (12, "inoutsine", p(BL, body={"y": -0.04, "z": -0.06, "yaw": 210, "pitch": -20}, rightLeg=leg(30, 4, 30), leftLeg=leg(-22, 4, 30),
                            head={"yaw": 40})),
        (15, "inoutsine", p(BL, body={"y": -0.03, "yaw": 352}, head={"pitch": -2})),
        (16, "constant", BL),
    ], "Black Leg: Mouton Shot, a turn that puts the back to them and the whole body's strength driven back through one leg into the face.")
    # Collier Shoot (the heavy blow): a crouch and a jump, both knees tucked as the body rises, the right knee carried out to the side,
    # then at the top of the jump the hips turned through and the leg whipped round flat into the neck (the jump lifts the body some
    # 0.77 blocks by the hit, so the foot at hip height meets a standing neck), the turn carried on past them and the body brought
    # down into a crouch where it lands
    write(s + "collier", 18, [
        (0, "linear", BL),
        (2, "inoutsine", p(BL, body={"y": -0.14, "yaw": -20, "pitch": 4}, rightLeg=leg(-16, 4, 50), leftLeg=leg(-26, -2, 56))),
        (4, "outsine", p(BL, body={"y": 0.02, "yaw": -30}, rightLeg=leg(-70, 30, 116), leftLeg=leg(-64, -2, 110), head={"pitch": 4})),
        (6, "insine", p(BL, body={"y": 0.04, "yaw": 10, "pitch": -4}, rightLeg=leg(-38, 74, 96), leftLeg=leg(-60, -2, 100),
                        head={"yaw": -10})),
        (8, "outexpo", p(BL, body={"y": 0.04, "yaw": 70, "pitch": -6}, rightLeg=leg(-26, 90, 4), leftLeg=leg(-50, -4, 96),
                         head={"yaw": -60})),
        (9, "outback", p(BL, body={"y": 0.04, "yaw": 104, "pitch": -6}, rightLeg=leg(-28, 88, 6), leftLeg=leg(-50, -4, 96),
                         head={"yaw": -86})),
        (11, "insine", p(BL, body={"y": 0.0, "yaw": 60, "pitch": 2}, rightLeg=leg(-40, 20, 70), leftLeg=leg(-40, -2, 70),
                         head={"yaw": -50})),
        (13, "outsine", p(BL, body={"y": -0.16, "yaw": 10, "pitch": 6}, rightLeg=leg(-20, 4, 56), leftLeg=leg(-30, -2, 60))),
        (18, "inoutsine", BL),
    ], "Black Leg: Collier Shoot, a jump and a roundhouse whipped into the neck that sends them skyward.")
    # Gigot: a running start (the dash carries the body in), two strides leaning into the run, then the body dropped low over a deeply
    # bent left leg and the right leg swept round flat at the height of the kneecaps, from out on the right through the front and on
    # past them, the legs kicked out from under them; up again out of the crouch
    write(s + "gigot", 16, [
        (0, "linear", BL),
        (2, "inoutsine", p(BL, body={"y": -0.04, "pitch": -14}, rightLeg=leg(36, 3, 24), leftLeg=leg(-54, -3, 80), head={"pitch": -10})),
        (4, "inoutsine", p(BL, body={"y": -0.02, "pitch": -16}, rightLeg=leg(-56, 3, 84), leftLeg=leg(34, -3, 22), head={"pitch": -12})),
        (7, "insine", p(BL, body={"y": -0.24, "pitch": -10, "yaw": -30}, rightLeg=leg(-62, 84, 30), leftLeg=leg(-52, -4, 90),
                        head={"yaw": 30, "pitch": -6})),
        (9, "outexpo", p(BL, body={"y": -0.28, "pitch": -10, "yaw": 60}, rightLeg=leg(-36, 96, 4), leftLeg=leg(-78, 12, 100),
                         head={"yaw": -56, "pitch": -4})),
        (10, "outback", p(BL, body={"y": -0.28, "pitch": -10, "yaw": 90}, rightLeg=leg(-48, 88, 4, 6), leftLeg=leg(-78, 12, 100),
                          head={"yaw": -84, "pitch": -4})),
        (12, "inoutsine", p(BL, body={"y": -0.18, "pitch": -4, "yaw": 60}, rightLeg=leg(-30, 30, 50), leftLeg=leg(-50, 4, 80),
                            head={"yaw": -40})),
        (14, "inoutsine", p(BL, body={"y": -0.08, "yaw": 10}, rightLeg=leg(-10, 4, 30), leftLeg=leg(-20, -2, 40))),
        (16, "inoutsine", BL),
    ], "Black Leg: Gigot, a running sweep at the kneecaps that kicks the legs out from under them.")
    # Concasse: a deep crouch and a leap straight up (the leap lifts the body some four blocks and drives it down from tick 18), the body
    # tucked tight and flipped forward twice to gather speed (two whole turns, unwound at the top of the leap by a constant beat in the
    # same tucked pose), then opened out at the top, the right leg raised straight up overhead, and the heel brought down with the fall
    # onto the head below; it lands in a crouch over the leg that struck
    tuck = {"rightLeg": leg(-120, 4, 130), "leftLeg": leg(-120, -4, 130), "head": {"pitch": 20}}
    write(s + "concasse", 28, [
        (0, "linear", BL),
        (2, "inoutsine", p(BL, body={"y": -0.2, "pitch": -10}, rightLeg=leg(-34, 4, 70), leftLeg=leg(-40, -2, 76), head={"pitch": -8})),
        (4, "outexpo", p(BL, body={"y": 0.04, "pitch": 6}, rightLeg=leg(10, 2, 6), leftLeg=leg(8, -2, 8), head={"pitch": -14})),
        (6, "insine", p(BL, tuck, body={"pitch": -90})),
        (8, "linear", p(BL, tuck, body={"pitch": -300})),
        (10, "linear", p(BL, tuck, body={"pitch": -510})),
        (12, "outsine", p(BL, tuck, body={"pitch": -720})),
        (13, "constant", p(BL, tuck, body={"pitch": 0})),
        (15, "outsine", p(BL, body={"pitch": 14}, rightLeg=leg(-140, 6, 0), leftLeg=leg(10, -2, 24), head={"pitch": -10})),
        (18, "insine", p(BL, body={"pitch": 22}, rightLeg=leg(-148, 6, 0), leftLeg=leg(12, -2, 20), head={"pitch": -4})),
        (20, "outexpo", p(BL, body={"y": -0.1, "pitch": -20, "z": -0.08}, rightLeg=leg(-44, 6, 10), leftLeg=leg(-26, -4, 70),
                          head={"pitch": 16})),
        (21, "outback", p(BL, body={"y": -0.14, "pitch": -18, "z": -0.08}, rightLeg=leg(-50, 6, 30), leftLeg=leg(-26, -4, 76),
                          head={"pitch": 14})),
        (23, "outsine", p(BL, body={"y": -0.26, "pitch": -10, "z": -0.04}, rightLeg=leg(-80, 4, 80), leftLeg=leg(-28, -4, 90),
                          head={"pitch": 6})),
        (25, "inoutsine", p(BL, body={"y": -0.08}, rightLeg=leg(-10, 4, 24), leftLeg=leg(-6, -2, 26))),
        (28, "inoutsine", BL),
    ], "Black Leg: Concasse, a leap high into the air, two flips to gather speed, then the heel brought down on their head.")
    # Party Table Kick Course: a short dive forward onto both hands (straight arms, the hands on the ground, the body upright on them),
    # the legs split wide like the blades of a propeller and the body spun round on the hands, a leg crossing the front every half turn
    # (on the beats the blows land: yaw 90 puts the right leg in front, 270 the left), the last kick the hardest; three whole turns,
    # unwound by a constant beat, then the body walked over forward onto its feet (a whole turn of pitch, unwound the same way)
    hands = {"rightArm": arm(-180, 0, 0, 0), "leftArm": arm(-180, 0, 0, 0)}
    split = {"rightLeg": leg(0, 72, 0), "leftLeg": leg(0, -72, 0)}

    def table(yaw, ease):
        return ease, p(BL, hands, split, body={"y": 0.48, "pitch": -180, "yaw": yaw})
    write(s + "party", 28, [
        (0, "linear", BL),
        (2, "inoutsine", p(BL, body={"y": -0.14, "pitch": -20}, rightArm=arm(-60, 0, 0, 0), leftArm=arm(-60, 0, 0, 0),
                           rightLeg=leg(-26, 4, 50), leftLeg=leg(-30, -2, 56), head={"pitch": -10})),
        (4, "insine", p(BL, hands, body={"y": 0.24, "pitch": -110}, rightLeg=leg(0, 6, 20), leftLeg=leg(0, -6, 20))),
        (6, "outsine", p(BL, hands, split, body={"y": 0.48, "pitch": -180, "yaw": 0})),
        (9,) + table(90, "insine"),
        (12,) + table(270, "linear"),
        (15,) + table(450, "linear"),
        (18,) + table(630, "linear"),
        (21,) + table(810, "linear"),
        (24,) + table(1080, "outsine"),
        (25,) + table(0, "constant"),
        (26, "insine", p(BL, hands, body={"y": 0.24, "pitch": -290}, rightLeg=leg(-10, 6, 30), leftLeg=leg(-10, -6, 30))),
        (27, "outsine", p(BL, body={"y": -0.12, "pitch": -360}, rightLeg=leg(-24, 4, 44), leftLeg=leg(-28, -2, 50))),
        (28, "constant", p(BL, body={"y": -0.12, "pitch": 0}, rightLeg=leg(-24, 4, 44), leftLeg=leg(-28, -2, 50))),
    ], "Black Leg: Party Table Kick Course, onto the hands with the legs split and spun round, everything round kicked again and again.")
    # Anti-Manner Kick Course: the power gathered low, the body sunk over a bent front leg with the right leg drawn back behind it, then
    # the right leg swung up from behind through a full half circle, straight up past the chin, the body leaning back under it, the
    # sole driving up through them and sending them into the sky; the leg lowered and the body back into the stance
    write(s + "anti", 20, [
        (0, "linear", BL),
        (3, "inoutsine", p(BL, body={"y": -0.22, "pitch": -14, "yaw": -10}, rightLeg=leg(4, 8, 40), leftLeg=leg(-72, -8, 80),
                           head={"pitch": -10})),
        (6, "insine", p(BL, body={"y": -0.26, "pitch": -20, "yaw": -10}, rightLeg=leg(0, 8, 50), leftLeg=leg(-84, -8, 90),
                        head={"pitch": -14})),
        (8, "linear", p(BL, body={"y": -0.08, "pitch": 10, "yaw": -4}, rightLeg=leg(-90, 4, 10), leftLeg=leg(-6, 0, 30),
                        head={"pitch": -10})),
        (9, "outexpo", p(BL, body={"y": 0.0, "pitch": 30}, rightLeg=leg(-146, 2, 0), leftLeg=leg(24, 0, 20), head={"pitch": 6})),
        (10, "outback", p(BL, body={"y": -0.02, "pitch": 32}, rightLeg=leg(-150, 2, 0), leftLeg=leg(26, 0, 20), head={"pitch": 6})),
        (13, "inoutsine", p(BL, body={"y": -0.04, "pitch": 10}, rightLeg=leg(-60, 4, 40), leftLeg=leg(-6, 0, 30))),
        (16, "inoutsine", p(BL, body={"y": -0.06}, rightLeg=leg(-10, 4, 30), leftLeg=leg(-8, -2, 26))),
        (20, "inoutsine", BL),
    ], "Black Leg: Anti-Manner Kick Course, the power gathered low, then one leg swung a full half circle straight up through them.")
    # Diable Jambe: Premier Hachis: spun round twice on the standing foot with the right leg held out wide (the friction sets it alight;
    # two whole turns, unwound by a constant beat as it stops with the leg burning), a push off into a running jump (the jump lifts the
    # body near a block), the body laid back in the air and both legs driven in turn into the stomach, a kick every tick, then both
    # legs together in a last drive that sends them flying; it lands in a crouch
    hot = p(BL, rightLeg=leg(-8, 84, 6), leftLeg=leg(-4, -4, 26), body={"y": -0.08})
    tucked_r, tucked_l = leg(-100, 2, 110), leg(-100, -2, 110)
    beats = [
        (0, "linear", BL),
        (2, "inoutsine", p(BL, body={"y": -0.12, "yaw": -40}, rightLeg=leg(-10, 30, 50), leftLeg=leg(-6, -3, 40))),
        (3, "insine", p(hot, body={"y": -0.08, "yaw": 0})),
        (5, "linear", p(hot, body={"y": -0.08, "yaw": 290})),
        (7, "linear", p(hot, body={"y": -0.08, "yaw": 580})),
        (8, "outsine", p(hot, body={"y": -0.08, "yaw": 712})),
        (9, "constant", p(hot, body={"y": -0.08, "yaw": -8})),
        (10, "inoutsine", p(BL, body={"y": -0.14, "pitch": -16}, rightLeg=leg(-30, 4, 60), leftLeg=leg(-40, -2, 70), head={"pitch": -10})),
        (11, "outsine", p(BL, body={"pitch": 40}, rightLeg=tucked_r, leftLeg=tucked_l, head={"pitch": 30})),
    ]
    for tick in range(12, 19):
        right = tick % 2 == 0
        beats.append((tick, "outexpo", p(BL, body={"pitch": 40 + (2 if right else -2), "yaw": -6 if right else 6},
                                         rightLeg=leg(-28, 0, 0) if right else tucked_r, leftLeg=tucked_l if right else leg(-28, 0, 0),
                                         head={"pitch": 30})))
    beats += [
        (19, "outexpo", p(BL, body={"pitch": 58}, rightLeg=leg(-12, -2, 0), leftLeg=leg(-12, 2, 0), head={"pitch": 44})),
        (20, "outback", p(BL, body={"pitch": 60}, rightLeg=leg(-10, -2, 0), leftLeg=leg(-10, 2, 0), head={"pitch": 46})),
        (22, "outsine", p(BL, body={"y": -0.2, "pitch": -6}, rightLeg=leg(-40, 4, 70), leftLeg=leg(-44, -2, 74), head={"pitch": 4})),
        (25, "inoutsine", p(BL, body={"y": -0.06}, rightLeg=leg(-8, 4, 24), leftLeg=leg(-10, -2, 28))),
        (28, "inoutsine", BL),
    ]
    write(s + "hachis", 28, beats, "Black Leg: Diable Jambe Premier Hachis, a spin that sets the leg alight, a running jump and a storm of "
                                   "kicks with both legs into the stomach.")
    # Diable Jambe lit (N): one quick turn on the standing foot, the right leg swung out wide through it as the friction sets it
    # alight, then drawn up bent before the body to show it burning, and back into the stance
    lit = p(BL, rightLeg=leg(-12, 70, 10), leftLeg=leg(-4, -4, 24), body={"y": -0.08})
    write(s + "ignite", 16, [
        (0, "linear", BL),
        (3, "inoutsine", p(BL, body={"y": -0.12, "yaw": -40}, rightLeg=leg(-8, 26, 46), leftLeg=leg(-6, -3, 36))),
        (5, "insine", p(lit, body={"y": -0.08, "yaw": 0})),
        (7, "linear", p(lit, body={"y": -0.08, "yaw": 180})),
        (9, "outsine", p(lit, body={"y": -0.06, "yaw": 360})),
        (10, "constant", p(BL, body={"y": -0.06, "yaw": 0}, rightLeg=leg(-44, 8, 70), leftLeg=leg(-2, -3, 16))),
        (12, "inoutsine", p(BL, body={"y": -0.04, "pitch": 4}, rightLeg=leg(-52, 6, 80), leftLeg=leg(-2, -3, 14), head={"pitch": 12})),
        (16, "inoutsine", BL),
    ], "Black Leg: Diable Jambe, a quick turn on the standing foot that sets the leg alight, the burning leg drawn up to show it.")
    # Sky Walk as a passive (blackleg/SkyWalk): the jump pressed again in the air, a running stride up the air itself, the stamping leg
    # driven down and far back, the other knee driven high, the body leaning into the run; legs and body only, alternating legs
    for name, flip in (("skywalk", False), ("skywalk_l", True)):
        def stride(stamp, drive, pitch):
            a = {"rightLeg": stamp, "leftLeg": drive} if not flip else {"rightLeg": drive, "leftLeg": stamp}
            return p(a, body={"pitch": pitch, "y": 0.04})
        write(s + name, 7, [
            (0, "linear", stride(leg(-8, 3, 24), leg(-10, -3, 26), 0)),
            (1, "outexpo", stride(leg(44, 3, 8), leg(-84, -3, 100), -12)),
            (3, "outsine", stride(leg(30, 3, 30), leg(-62, -3, 86), -9)),
            (7, "inoutsine", stride(leg(-6, 3, 32), leg(-20, -3, 40), -3)),
        ], "Black Leg: Sky Walk, a running stride up the air itself.")


# ------------------------------------------------------------------------------------------------------------- Six Powers
# Upright and correct: the left hand behind the back, the right relaxed at the side, ready.
SP = p(arms(right=arm(-8, 0, 6, -14), left=mirror(BACK_HAND)), legs(6, 2.5), body={"yaw": -6})
SP_STANCE = p(arms(right=arm(-8, 0, 6, -14), left=mirror(BACK_HAND)))


def six_powers():
    s = "style_six_powers_"
    for side, name in (("right", "finger_r"), ("left", "finger_l")):
        right = side == "right"
        hand = "rightArm" if right else "leftArm"
        other = "leftArm" if right else "rightArm"
        turn = 1 if right else -1
        pulled = arm(22, 0, 8 * turn, -92)
        thrust = arm(-90, -4 * turn, 2 * turn, -2)
        rest_other = SP[other] if right else arm(-8, 0, -6, -14)
        write(s + name, 8, [
            (0, "linear", SP),
            (1, "outsine", p(SP, **{hand: pulled if right else mirror(pulled), other: rest_other}, body={"yaw": -14 * turn, "y": -0.03},
                             rightLeg=leg(-2, 2, 14), leftLeg=leg(-10, -2, 18))),
            (3, "outexpo", p(SP, **{hand: thrust, other: rest_other}, body={"yaw": 20 * turn, "z": -0.08, "y": -0.04, "bend": 4},
                             rightLeg=leg(6, 2, 12), leftLeg=leg(-16, -2, 20), head={"yaw": -10 * turn})),
            (4, "outback", p(SP, **{hand: arm(-93, -4 * turn, 2 * turn, 0), other: rest_other}, body={"yaw": 23 * turn, "z": -0.1, "y": -0.04, "bend": 5},
                             rightLeg=leg(6, 2, 12), leftLeg=leg(-16, -2, 20), head={"yaw": -11 * turn})),
            (6, "inoutsine", p(SP, **{hand: arm(-40, 0, 6 * turn, -60), other: rest_other}, body={"yaw": 6 * turn, "y": -0.02})),
            (8, "inoutsine", SP),
        ], "Six Powers: a finger driven in like a bullet.")
    write(s + "storm", 12, [
        (0, "linear", SP),
        (2, "inoutsine", p(SP, body={"yaw": 34, "y": -0.04}, rightLeg=leg(-42, 22, 92), leftLeg=leg(0, -2, 20))),
        (6, "outexpo", p(SP, body={"yaw": -28, "roll": -10, "y": 0.0}, rightLeg=leg(-112, 40, 2), leftLeg=leg(4, -3, 10), head={"yaw": 18})),
        (7, "outback", p(SP, body={"yaw": -36, "roll": -12, "y": 0.0}, rightLeg=leg(-116, 44, 0), leftLeg=leg(4, -3, 10), head={"yaw": 20})),
        (9, "inoutsine", p(SP, body={"yaw": -10, "y": -0.03}, rightLeg=leg(-40, 14, 70), leftLeg=leg(0, -2, 16))),
        (12, "inoutsine", SP),
    ], "Six Powers: a kick fast enough to cut the air in front of it.")
    write(s + "palm", 14, [
        (0, "linear", SP),
        (2, "inoutsine", p(SP, arms(right=arm(26, 0, 10, -100), left=arm(26, 0, -10, -100)), body={"y": -0.08},
                           rightLeg=leg(8, 3, 24), leftLeg=leg(-20, -3, 28))),
        (5, "insine", p(SP, arms(right=arm(18, 0, 10, -104), left=arm(18, 0, -10, -104)), body={"y": -0.08, "z": -0.14},
                        rightLeg=leg(10, 3, 22), leftLeg=leg(-28, -3, 30))),
        (7, "outexpo", p(SP, arms(right=arm(-88, -8, 2, -2), left=arm(-88, 8, -2, -2)), body={"y": -0.06, "z": -0.26, "bend": 8},
                         rightLeg=leg(14, 3, 16), leftLeg=leg(-30, -3, 26), head={"pitch": -6})),
        (8, "outback", p(SP, arms(right=arm(-92, -8, 2, 0), left=arm(-92, 8, -2, 0)), body={"y": -0.06, "z": -0.28, "bend": 10},
                         rightLeg=leg(14, 3, 16), leftLeg=leg(-30, -3, 26), head={"pitch": -7})),
        (11, "inoutsine", p(SP, arms(right=arm(-40, 0, 8, -50), left=arm(-40, 0, -8, -50)), body={"y": -0.03, "z": -0.1})),
        (14, "inoutsine", SP),
    ], "Six Powers: both palms driven into the chest with the whole body behind them.")
    run_a = p(SP, arms(right=arm(48, 0, 12, -40), left=arm(48, 0, -12, -40)), body={"bend": 26, "y": -0.1},
              rightLeg=leg(-52, 2, 60), leftLeg=leg(32, -2, 44), head={"pitch": -18})
    write(s + "shave", 10, [
        (0, "linear", SP),
        (1, "outexpo", p(run_a, body={"bend": 22, "y": -0.16}, rightLeg=leg(-20, 2, 70), leftLeg=leg(-10, -2, 70))),
        (3, "linear", run_a),
        (4, "linear", p(run_a, rightLeg=leg(30, 2, 44), leftLeg=leg(-52, -2, 60))),
        (6, "outexpo", p(SP, arms(right=arm(-90, -6, 4, -4), left=arm(26, 0, -10, -90)), body={"bend": 10, "y": -0.06, "z": -0.1, "yaw": 22},
                         rightLeg=leg(10, 3, 18), leftLeg=leg(-26, -3, 24))),
        (7, "outback", p(SP, arms(right=arm(-93, -6, 4, -2), left=arm(26, 0, -10, -90)), body={"bend": 11, "y": -0.06, "z": -0.12, "yaw": 24},
                         rightLeg=leg(10, 3, 18), leftLeg=leg(-26, -3, 24))),
        (10, "inoutsine", SP),
    ], "Six Powers: Shave, the ground kicked ten times in a blink: gone, and there, with a palm.")
    write(s + "blade", 16, [
        (0, "linear", SP),
        (3, "inoutsine", p(SP, body={"yaw": -58, "y": -0.06}, rightLeg=leg(-30, 20, 96), leftLeg=leg(-4, -3, 26))),
        (7, "outexpo", p(SP, body={"yaw": 40, "roll": -16, "y": 0.0}, rightLeg=leg(-124, 22, 0), leftLeg=leg(4, -3, 8), head={"yaw": -14})),
        (8, "outback", p(SP, body={"yaw": 46, "roll": -18}, rightLeg=leg(-128, 24, 0), leftLeg=leg(4, -3, 8), head={"yaw": -15})),
        (11, "inoutsine", p(SP, body={"yaw": 12, "y": -0.04}, rightLeg=leg(-40, 10, 70), leftLeg=leg(0, -2, 18))),
        (16, "inoutsine", SP),
    ], "Six Powers: a high kick that sends a crescent of cut air flying.")
    # Storm Leg charged (sixpowers/Rankyaku): up onto the right hand, upside down and tilted, the left arm out for balance, spun round
    # on it like a breakdancer, the legs split wide in the air and swept round with every turn, for as long as the key is held (to its
    # longest, 200); then the release: sprung down out of the spin and one sweep of the right leg from low across the body up to high
    # on the right, throwing the blade at its height (4).
    down = p(arms(right=arm(-176, 0, 8, -4), left=arm(-118, 0, -72, -16)), body={"y": 0.46, "pitch": -164, "roll": 12},
             head={"pitch": 18}, rightLeg=leg(-4, 60, 10), leftLeg=leg(-4, -60, 10))
    beats = [(0, "linear", SP), (3, "inoutsine", p(SP, body={"y": -0.4, "bend": 34}, rightArm=arm(-60, 0, 10, -40), leftArm=arm(-30, 0, -20, -30),
                                                   rightLeg=leg(-40, 6, 80), leftLeg=leg(-40, -6, 80), head={"pitch": 24}))]
    t = 6
    turn = 0
    while t <= 204:
        split = 58 + 6 * ((t // 2) % 2)
        beats.append((t, "linear", p(down, body={"yaw": turn, "y": 0.46 + 0.03 * ((t // 4) % 2)},
                                      rightLeg=leg(-4 - 6 * ((t // 2) % 2), split, 6), leftLeg=leg(-4 + 6 * ((t // 2) % 2), -split, 6))))
        t += 2
        turn += 90
    write(s + "rankyaku_charge", 204, beats, "Six Powers: Storm Leg charged, spun low on one hand like a breakdancer, the legs swept round.")
    write(s + "rankyaku", 16, [
        (0, "linear", p(down, body={"yaw": 0})),
        (2, "outsine", p(SP, body={"yaw": -56, "y": -0.12, "bend": 10}, rightLeg=leg(-26, 22, 70), leftLeg=leg(-6, -3, 30))),
        (4, "outexpo", p(SP, body={"yaw": 44, "roll": -18, "y": 0.0}, rightLeg=leg(-128, 26, 0), leftLeg=leg(4, -3, 8), head={"yaw": -16})),
        (5, "outback", p(SP, body={"yaw": 50, "roll": -20}, rightLeg=leg(-132, 28, 0), leftLeg=leg(4, -3, 8), head={"yaw": -17})),
        (9, "inoutsine", p(SP, body={"yaw": 14, "y": -0.04}, rightLeg=leg(-40, 10, 70), leftLeg=leg(0, -2, 18))),
        (16, "inoutsine", SP),
    ], "Six Powers: Storm Leg let go, sprung up out of the spin into one sweep of the leg that throws the blade.")
    brace = p(arms(right=arm(-78, -46, 10, -72), left=arm(-74, 46, -10, -72)), legs(36, 17), body={"y": -0.16, "bend": 6},
              head={"pitch": 9})
    write(s + "iron", 40, [(0, "linear", SP), (3, "outexpo", p(brace, body={"y": -0.2, "bend": 8})), (5, "outback", brace)]
          + shake(brace, list(range(7, 36, 2)), 0.9, (("body", "roll"), ("head", "roll")))
          + [(37, "inoutsine", brace), (40, "inoutsine", SP)],
          "Six Powers: Iron Body, every muscle locked, arms crossed and legs planted, trembling with the strain.")


# ------------------------------------------------------------------------------------------------------------- Iron Fist (3.5.8)
# Garp's boxing. A guard with both fists up; every big blow thrown with the whole body (the
# legs planted and driven, the hips and shoulders turned through it). Beats as ironfist/IronMove has them.
IF = p(arms(right=arm(-62, -22, 12, -112), left=mirror(arm(-70, -18, 12, -104))), legs(12, 6), body={"y": -0.04, "yaw": -12})


def iron_fist():
    s = "style_brawler_"
    HOOK_OUT = (-84, 62, 0, -70)  # the hook drawn out wide to the right (pitch, yaw, roll, bend)
    HOOK_IN = (-88, -45, -50, -92)  # landed: the upper arm forward, the forearm folded across in front
    # LMB: the four-punch combo on ironfist/IronMove's beats (PUNCH_HITS): a right jab, a left straight, a right hook swung in from the
    # side, and the Iron Hammer, a straight right with the whole body turned and leaned into it (body yaw + turns the right shoulder on)
    jab = p(IF, rightArm=arm(-90, -6, 4, -2), leftArm=mirror(arm(-62, -24, 12, -112)), body={"yaw": 20, "bend": 4})
    write(s + "m1_jab", 6, [(1, "insine", p(IF, rightArm=arm(-64, -14, 14, -96))), (2, "outexpo", jab),
                            (4, "outsine", p(jab, rightArm={"pitch": -86})), (6, "inoutsine", IF)],
          "Iron Fist: the combo's first punch, a right jab.")
    straight = p(IF, leftArm=mirror(arm(-92, -8, 4, 0)), rightArm=arm(-58, -28, 12, -118), body={"yaw": -28, "bend": 6})
    write(s + "m1_straight", 7, [(1, "insine", p(IF, leftArm=mirror(arm(-60, -12, 14, -96)), body={"yaw": 8})), (2, "outexpo", straight),
                                 (4, "outsine", p(straight, leftArm={"pitch": -88})), (7, "inoutsine", IF)],
          "Iron Fist: the combo's second punch, a left straight.")
    hook_out = p(IF, rightArm=arm(HOOK_OUT[0], HOOK_OUT[1], HOOK_OUT[2], HOOK_OUT[3]), body={"yaw": -22, "bend": 2})
    hook = p(IF, rightArm=arm(HOOK_IN[0], HOOK_IN[1], HOOK_IN[2], HOOK_IN[3]), leftArm=mirror(arm(-60, -26, 12, -116)),
             body={"yaw": 50, "bend": 8})
    write(s + "m1_hook", 8, [(1, "insine", hook_out), (3, "outexpo", hook), (5, "outsine", p(hook, body={"yaw": 38})),
                             (8, "inoutsine", IF)],
          "Iron Fist: the combo's third punch, a right hook swung in from the side.")
    cocked = p(IF, rightArm=arm(-30, 10, 18, -118), leftArm=mirror(arm(-84, -12, 8, -40)), body={"yaw": -34, "bend": -4, "z": 0.06})
    hammer = p(IF, rightArm=arm(-93, -4, 2, 0), leftArm=mirror(arm(-24, -10, 30, -96)), body={"yaw": 30, "bend": 16, "z": -0.32})
    write(s + "m1_hammer", 14, [(3, "inoutsine", cocked), (4, "inoutsine", p(cocked, body={"yaw": -36})), (5, "outexpo", hammer),
                                (8, "outsine", p(hammer, rightArm={"pitch": -90}, body={"bend": 18})), (14, "inoutsine", IF)],
          "Iron Fist: the combo's finisher, the Iron Hammer: a straight right with the whole body behind it.")
    # RMB: Fist of Love: the fist up overhead (by the side, never through the face) and straight down on the head, the body bent into it
    up = p(IF, rightArm=arm(-24, 0, 150, -70), body={"yaw": -6, "bend": -4})
    down = p(IF, rightArm=arm(-62, -12, 8, -8), leftArm=mirror(arm(-40, -10, 12, -70)), body={"yaw": 10, "bend": 18})
    write(s + "love", 8, [(1, "insine", up), (2, "outexpo", down), (4, "outsine", p(down, body={"bend": 20})), (8, "inoutsine", IF)],
          "Iron Fist: Fist of Love, the fist raised overhead and brought straight down on their head.")
    # Z held: Meteor Fist's wind-up, a pitcher's: the left leg forward, the upper body turned back, the cannonball behind the head
    windup = p(rightArm=arm(18, 0, 118, -104), leftArm=mirror(arm(-84, -28, 12, -8)), rightLeg=leg(18, 4, 24), leftLeg=leg(-38, -4, 30),
               body={"yaw": -42, "bend": -6, "y": -0.06}, head={"yaw": 30})
    beats = [(0, "linear", IF), (6, "outsine", windup)]
    sign = 1
    for t in range(10, 81, 6):
        beats.append((t, "inoutsine", p(windup, rightArm={"pitch": 18 + 2 * sign}, body={"yaw": -42 - sign})))
        sign = -sign
    write(s + "meteor_hold", 80, beats, "Iron Fist: Meteor Fist held, a pitcher's wind-up, the iron cannonball behind the head.")
    thrown = p(rightArm=arm(-72, -14, 10, -4), leftArm=mirror(arm(22, 0, 20, -40)), rightLeg=leg(46, 6, 30), leftLeg=leg(-30, -4, 40),
               body={"yaw": 40, "bend": 24, "y": -0.12, "z": -0.18}, head={"yaw": -16})
    write(s + "meteor_throw", 12, [(0, "constant", windup), (2, "insine", p(windup, rightArm=arm(-30, 0, 140, -60), body={"yaw": -10})),
                                   (3, "outexpo", thrown), (6, "outsine", p(thrown, rightArm={"pitch": -56}, body={"bend": 28})),
                                   (12, "inoutsine", IF)],
          "Iron Fist: Meteor Fist, the cannonball hurled like a fastball, the whole body following through.")
    # X: Mountain Crusher: low and wide, the fist clenched at the waist; one huge step, the hips and shoulders turned into an uppercut
    coil = p(legs(70, 18), rightArm=arm(24, 0, 16, -104), leftArm=mirror(arm(-70, -20, 10, -60)), body={"y": -0.42, "yaw": -30, "bend": 14})
    upper = p(rightArm=arm(-108, -4, 42, -58), leftArm=mirror(arm(16, 0, 18, -50)), rightLeg=leg(24, 6, 20), leftLeg=leg(-46, -6, 36),
              body={"y": -0.08, "yaw": 34, "bend": -6, "z": -0.32})
    beats = [(0, "linear", IF), (4, "outsine", coil)]
    for t, sgn in ((6, 1), (8, -1), (10, 1)):
        beats.append((t, "inoutsine", p(coil, rightArm={"pitch": 24 + 2 * sgn}, body={"yaw": -30 - sgn})))
    beats += [(12, "insine", p(coil, rightArm=arm(-10, 0, 40, -100), body={"z": -0.2, "y": -0.36}, leftLeg=leg(-40, -6, 60))),
              (13, "outexpo", upper),
              (17, "outsine", p(upper, rightArm={"pitch": -112}, body={"bend": -10})), (24, "inoutsine", IF)]
    write(s + "crusher", 24, beats, "Iron Fist: Mountain Crusher, a devastating uppercut stepped into from low and wide.")
    # C: Blue Hole: an uppercut that, when it lands, is followed into the air and ends in a throw into the ground. A quick low coil, the uppercut on tick 6 (IronMove
    # HOLE_HIT), the leap after them from tick 8 (legs tucked, the right arm reaching up), the face grabbed at the top on 14, wound back
    # over the head by the side (never through the face) by 17, thrown straight down on 18 with the whole body bent into it, the fall,
    # landing low on 29 at the hole's edge, then leaning over it looking down. A miss clears the clip right after the uppercut.
    crouch = p(legs(54, 14), rightArm=arm(22, 0, 16, -102), leftArm=mirror(arm(-70, -20, 10, -60)), body={"y": -0.32, "yaw": -26, "bend": 12})
    jump = p(rightArm=arm(-160, 16, 0, -18), leftArm=mirror(arm(-28, 0, 44, -34)), rightLeg=leg(-74, 6, 104), leftLeg=leg(-34, -6, 78),
             body={"yaw": 8, "bend": -6})
    grab = p(jump, rightArm=arm(-146, 14, 0, -36), leftArm=mirror(arm(-46, -10, 40, -20)), rightLeg=leg(-60, 6, 90), leftLeg=leg(-10, -6, 50))
    wound = p(grab, rightArm=arm(-22, 0, 150, -72), leftArm=mirror(arm(-70, -22, 18, -8)), body={"yaw": -16, "bend": -16})
    throw = p(rightArm=arm(-34, -12, 10, -6), leftArm=mirror(arm(32, 0, 32, -30)), rightLeg=leg(-46, 6, 64), leftLeg=leg(24, -6, 34),
              body={"yaw": 22, "bend": 40})
    drop = p(rightArm=arm(-40, -4, 36, -24), leftArm=mirror(arm(-34, -4, 40, -28)), rightLeg=leg(-12, 6, 30), leftLeg=leg(6, -6, 24),
             body={"bend": 10})
    landed = p(legs(66, 14), rightArm=arm(8, 0, 30, -34), leftArm=mirror(arm(-44, -10, 30, -46)), body={"y": -0.42, "yaw": 6, "bend": 28})
    look = p(IF, legs(22, 10), body={"bend": 24, "y": -0.08}, head={"pitch": 30})
    write(s + "blue_hole", 35, [(0, "linear", IF), (3, "outsine", crouch),
                                (5, "insine", p(crouch, rightArm=arm(-12, 0, 40, -100), body={"z": -0.16, "y": -0.3}, leftLeg=leg(-40, -6, 58))),
                                (6, "outexpo", upper), (9, "outsine", p(upper, rightArm={"pitch": -124, "roll": 8}, body={"bend": -12, "y": 0.0})),
                                (11, "outsine", jump), (13, "inoutsine", p(jump, rightArm={"pitch": -158})), (14, "outback", grab),
                                (17, "inoutsine", wound), (18, "outexpo", throw), (21, "outsine", p(throw, body={"bend": 44})),
                                (26, "inoutsine", drop), (29, "outexpo", landed), (31, "outsine", p(landed, body={"bend": 30, "y": -0.44})),
                                (34, "inoutsine", look), (35, "linear", look)],
          "Iron Fist: Blue Hole, an uppercut; if it lands, a leap after them, a grab in the air and a throw straight down into the ground.")
    # V: Galaxy Divide: knees bent, launched up at them, the fist pulled back behind the shoulder in the air; a straight punch that
    # fires the beam (ironfist/IronMove.DIVIDE_PUNCH, tick 20)
    low = p(IF, legs(80, 12), body={"y": -0.5, "bend": 22})
    air = p(rightArm=arm(40, 0, 64, -112), leftArm=mirror(arm(-88, -22, 10, -12)), rightLeg=leg(-62, 6, 86), leftLeg=leg(-24, -6, 96),
            body={"yaw": -36, "bend": -6})
    punch = p(rightArm=arm(-96, -8, 4, -2), leftArm=mirror(arm(30, 0, 22, -40)), rightLeg=leg(-30, 6, 50), leftLeg=leg(10, -6, 40),
              body={"yaw": 36, "bend": 10, "z": -0.2})
    beats = [(0, "linear", IF), (5, "outsine", low), (8, "outexpo", air)]
    for t, sgn in ((11, 1), (14, -1), (17, 1)):
        beats.append((t, "inoutsine", p(air, rightArm={"pitch": 40 + 2 * sgn}, body={"yaw": -36 - 1.5 * sgn})))
    beats += [(19, "insine", p(air, body={"yaw": -40})), (20, "outexpo", punch), (24, "outsine", p(punch, rightArm={"pitch": -92})),
              (30, "inoutsine", IF)]
    write(s + "divide", 30, beats, "Iron Fist: Galaxy Divide, a leap with the fist loaded behind the shoulder, then a straight punch that fires the beam.")
    # B: Infinitum Explosion: a wide stance, both fists up; left and right faster and faster on the barrage's own beats; the right
    # pulled all the way back and one devastating punch to finish
    wide = p(legs(40, 16), arms(right=arm(-70, -20, 14, -100), left=mirror(arm(-70, -20, 14, -100))), body={"y": -0.24, "yaw": 0, "bend": 8})
    beats = [(0, "linear", IF), (8, "outsine", wide)]
    tick = 10
    k = 0
    while tick < 70:
        right = k % 2 == 0
        hit = p(wide, rightArm=arm(-92, -6, 4, -2) if right else arm(-60, -22, 14, -100),
                leftArm=mirror(arm(-92, -6, 4, -2)) if not right else mirror(arm(-60, -22, 14, -100)),
                body={"yaw": 18 if right else -18, "bend": 10})
        beats.append((tick, "outexpo", hit))
        k += 1
        nxt = max(1.0, 4.0 - (k - 1) * 0.12)
        tick = int(round(10 + sum(max(1.0, 4.0 - i * 0.12) for i in range(k))))
    cocked = p(wide, rightArm=arm(40, 0, 30, -112), leftArm=mirror(arm(-84, -24, 10, -10)), body={"yaw": -46, "bend": 2, "y": -0.3})
    finish = p(rightArm=arm(-94, -6, 4, 0), leftArm=mirror(arm(30, 0, 24, -40)), rightLeg=leg(30, 6, 24), leftLeg=leg(-44, -6, 40),
               body={"yaw": 42, "bend": 14, "z": -0.34, "y": -0.2})
    beats += [(72, "inoutsine", wide), (78, "outsine", cocked), (79, "inoutsine", p(cocked, body={"yaw": -48})), (80, "outexpo", finish),
              (86, "outsine", p(finish, rightArm={"pitch": -90})), (94, "inoutsine", IF)]
    write(s + "infinitum", 94, beats, "Iron Fist: Infinitum Explosion, a barrage too fast to follow, ended by one devastating punch.")
    # N: Galaxy Impact (ironfist/IronMove's beats): the right fist raised before the face and looked at, clenched tighter three times
    # (6 to 21); crouched deep, the fist drawn to the waist (26 to 29); the leap fist first (30), the legs drawn up on the way (46); in
    # the sky the reach (58): the right arm thrust straight up into the galaxy overhead, the fist at its heart, the back arched, the head
    # thrown back to the fist, the left arm out and down, a knee up and the other leg hanging; held, trembling with the strain, while
    # the keys run (to its longest, 400). The punch is a clip of its own from the moment the run ends: a perfect run's (the fist drawn
    # back over the head as the galaxy is poured into it, then the whole body turned over into one punch straight down at the world
    # below, held through the dome, down to land) or a broken run's (thrown at once, held a shorter while, down).
    # body pitch leans the whole body back about the hips when positive (StyleRig.place), forward when negative
    # the reach leans the body away from the raised arm (roll): the right shoulder lifted, the head clear of the fist
    REACH = -170.0  # the right arm's pitch thrust up into the galaxy
    DIVE = -68.0  # its pitch in the punch down, the body pitched forward over it
    look = p(IF, rightArm=arm(-85, -15, 0, -70), leftArm=mirror(arm(-8, 0, 12, -18)), body={"yaw": -6, "bend": 2},
             head={"pitch": 8, "yaw": -30})
    gather = p(legs(96, 16), rightArm=arm(28, 0, 14, -104), leftArm=mirror(arm(-36, 0, 44, -10)), body={"y": -0.56, "bend": 30})
    leap = p(legs(4, 6), rightArm=arm(-176, 2, -6, -2), leftArm=mirror(arm(16, 0, 22, -14)), body={"bend": -6},
             head={"pitch": -24})
    pose = p(rightArm=arm(REACH, 4, -26, -2), leftArm=mirror(arm(-12, -10, 30, -18)), rightLeg=leg(-72, 4, 92), leftLeg=leg(16, -12, 18),
             body={"pitch": 2, "yaw": -10, "roll": 13, "bend": -10}, head={"pitch": -42, "yaw": 8})
    blow = p(rightArm=arm(DIVE, 0, 6, 0), leftArm=mirror(arm(36, 0, 40, -24)), rightLeg=leg(24, 6, 46), leftLeg=leg(4, -4, 14),
             body={"pitch": -48, "yaw": 8, "bend": 14}, head={"pitch": 6})
    beats = [(0, "linear", IF), (6, "outback", look)]
    for t, k in ((9, 1), (12, 0), (15, 1), (18, 0), (21, 1)):
        beats.append((t, "inoutsine", p(look, rightArm={"bend": -70 - 6 * k, "pitch": -85 - 2 * k})))
    beats += [(26, "inoutsine", gather), (29, "inoutsine", p(gather, body={"y": -0.6, "bend": 32})), (30, "outexpo", leap),
              (46, "inoutsine", p(leap, legs(34, 8))), (58, "inoutsine", pose)]
    sign = 1
    for t in range(62, 401, 4):
        beats.append((t, "inoutsine", p(pose, rightArm={"pitch": REACH + 1.5 * sign}, body={"yaw": -10 - 1.5 * sign, "pitch": 2 + sign})))
        sign = -sign
    write(s + "impact", 400, beats, "Iron Fist: Galaxy Impact, the fist looked at, a leap into the sky and the fist raised into the galaxy.")
    land = [(0, "inoutsine", p(IF, legs(30, 10), rightArm=arm(-30, -10, 10, -20), body={"bend": 4})),
            (4, "outsine", p(IF, legs(60, 12), body={"y": -0.3, "bend": 14})), (8, "inoutsine", IF)]

    def after(t0, rows):
        return [(t0 + t, e, q) for t, e, q in rows]
    wound = p(pose, rightArm=arm(REACH - 12, 6, -18, -30), body={"pitch": 14, "yaw": -14, "bend": -18}, head={"pitch": -44, "yaw": 6})
    beats = [(0, "linear", pose), (4, "inoutsine", p(pose, rightArm={"bend": -20}, body={"bend": -16})), (10, "inoutsine", wound),
             (11, "inoutsine", p(wound, body={"bend": -20})), (12, "outexpo", blow), (16, "outsine", p(blow, body={"pitch": -46})),
             (58, "inoutsine", p(blow, body={"pitch": -40}))]
    beats += after(80, land)
    write(s + "impact_punch", 88, beats, "Iron Fist: Galaxy Impact, perfect: the galaxy gathered into the fist and one punch at the world below.")
    beats = [(0, "linear", pose), (3, "outexpo", p(blow, body={"pitch": -46})), (7, "outsine", p(blow, body={"pitch": -42})),
             (27, "inoutsine", p(blow, body={"pitch": -36}))]
    beats += after(49, land)
    write(s + "impact_snap", 57, beats, "Iron Fist: Galaxy Impact, broken: the punch thrown at once, far weaker.")


# ------------------------------------------------------------------------------------------------------------- clash recoils
# 2.3.6: every move can clash, and a clash has its own impact frame: a blow met by another's (server/
# Clashes) stops dead and the fighter is knocked back from it: the arms (or Black Leg's kicking leg) flung up and back by the shock,
# the head snapped back, the body leaning away and the feet stepping back to catch it, then the stance found again. ClashRules.RECOIL
# ticks (the stagger); the first beat is the instant after the blows met, the peak two ticks on.
RECOIL = 12


def clash_recoils():
    def bare(base, name, description, left_behind=False):
        def flung(a, b):
            """The right arm (the lead) and the left flung by the shock (each pitch, yaw, roll out, bend; the left mirrored); Six
            Powers' left hand stays behind the back."""
            return {"rightArm": arm(*a), "leftArm": base["leftArm"] if left_behind else mirror(arm(*b))}
        # the striking fist bounced back to the shoulder, its elbow thrown out wide; the other arm out for balance
        write(name, RECOIL, [
            (0, "linear", p(base, flung((-74, 0, 46, -92), (-46, 0, 40, -30)), body={"z": 0.08, "bend": -8, "yaw": 5},
                            head={"pitch": -12}, rightLeg=leg(10, 4, 12), leftLeg=leg(-12, -3, 12))),
            (2, "outexpo", p(base, flung((-92, 4, 64, -108), (-52, 0, 58, -22)), body={"z": 0.22, "y": -0.03, "bend": -16, "yaw": 12},
                             head={"pitch": -20}, rightLeg=leg(28, 5, 24), leftLeg=leg(-22, -3, 20))),
            (5, "inoutsine", p(base, flung((-58, 0, 30, -78), (-40, 0, 30, -48)), body={"z": 0.16, "y": -0.13, "bend": 8, "yaw": 4},
                               head={"pitch": 6}, rightLeg=leg(24, 4, 48), leftLeg=leg(-26, -3, 44))),
            (8, "inoutsine", p(base, body={"z": 0.06, "y": -0.07, "bend": 4}, head={"pitch": 2}, rightLeg=leg(12, 3, 26),
                               leftLeg=leg(-12, -3, 24))),
            (RECOIL, "inoutsine", base),
        ], description)

    bare(SP, "style_six_powers_clash", "Six Powers: the blow met and stopped dead, knocked back, the left hand still behind the back.",
         left_behind=True)
    # Black Leg: the hands stay behind the back; the kicking leg is thrown back down and the body hops back off it
    write("style_black_leg_clash", RECOIL, [
        (0, "linear", p(BL, rightLeg=leg(-42, 6, 18), leftLeg=leg(-6, -2, 16), body={"z": 0.08, "bend": -10, "yaw": -4},
                        head={"pitch": -14})),
        (2, "outexpo", p(BL, rightLeg=leg(14, 8, 36), leftLeg=leg(-18, -2, 30), body={"z": 0.24, "y": 0.04, "bend": -18, "yaw": -12,
                                                                                       "roll": 5}, head={"pitch": -22})),
        (5, "inoutsine", p(BL, rightLeg=leg(30, 4, 56), leftLeg=leg(-26, -3, 50), body={"z": 0.18, "y": -0.16, "bend": 10, "yaw": -6},
                           head={"pitch": 8})),
        (8, "inoutsine", p(BL, rightLeg=leg(12, 3, 28), leftLeg=leg(-14, -3, 26), body={"z": 0.06, "y": -0.08, "bend": 4, "yaw": -8})),
        (RECOIL, "inoutsine", BL),
    ], "Black Leg: the kick met and stopped dead, the leg thrown back down, a hop back, the hands still behind the back.")


EASINGS = ["linear", "constant", "insine", "outsine", "inoutsine", "inquad", "outquad", "inoutquad", "incubic", "outcubic", "inoutcubic",
           "inexpo", "outexpo", "inoutexpo", "inback", "outback", "inoutback"]
POSE_PARTS = ["body", "head", "rightArm", "leftArm", "rightLeg", "leftLeg"]
POSE_CHANNELS = ["x", "y", "z", "pitch", "yaw", "roll", "bend"]


def java_poses(names=None, cls="StylePoses", tool="tools/style_anims.py", what="every fighting-style animation's keyframes, for NPCs"):
    """The same animations for NPCs (PlayerAnimator only animates players): client/npc/StylePoses.java, one packed array each. 2.8.8:
    also the Light fruit's (tools/pika_anims.py: client/npc/PikaPoses.java, for its clones of light)."""
    out = ["package com.hexhaki.piece.client.npc;", "", "/**",
           f" * Generated by {tool} (do not edit): {what}. Each array packs, per",
           " * animated channel: part (" + ", ".join(POSE_PARTS) + "), channel (" + ", ".join(POSE_CHANNELS) + "), the keyframe count, then",
           " * tick, value (degrees, or blocks for body x/y/z), easing (" + ", ".join(EASINGS) + ") for each keyframe.",
           " */", f"final class {cls} {{", f"    private {cls}() {{", "    }", ""]
    names = sorted(WRITTEN if names is None else names)
    out.append("    static float[] of(String name) {")
    out.append("        return switch (name) {")
    for i, name in enumerate(names):
        out.append(f'            case "{name}" -> a{i}();')
    out.append("            default -> null;")
    out.append("        };")
    out.append("    }")
    out.append("")
    for i, name in enumerate(names):
        tracks = {}
        for move in WRITTEN[name]["emote"]["moves"]:
            for part in POSE_PARTS:
                if part in move:
                    for channel, value in move[part].items():
                        if channel in POSE_CHANNELS:
                            tracks.setdefault((part, channel), {})[move["tick"]] = (value, move["easing"])
        values = []
        for (part, channel), frames in sorted(tracks.items()):
            if all(abs(v) < 1e-6 for v, _ in frames.values()):
                continue
            values += [POSE_PARTS.index(part), POSE_CHANNELS.index(channel), len(frames)]
            for tick in sorted(frames):
                value, easing = frames[tick]
                values += [tick, round(value, 3), EASINGS.index(easing) if easing in EASINGS else 0]
        body = ", ".join(f"{v}F" if isinstance(v, float) else str(v) for v in values)
        out.append(f"    /** {name} ({WRITTEN[name]['emote']['endTick']} ticks) */")
        out.append(f"    private static float[] a{i}() {{")
        out.append(f"        return new float[] {{{body}}};")
        out.append("    }")
        out.append("")
    out.append("}")
    path = os.path.join(ROOT, f"src/main/java/com/hexhaki/piece/client/npc/{cls}.java")
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as handle:
        handle.write(JAVA_HEADER + "\n".join(out) + "\n")


# ------------------------------------------------------------------------------------------------------------- 2.8.4: the extras
# Three more moves per style on C, V and B in combat mode, each a move of the show's, with its first-person view.


def extras():
    s = "style_six_powers_"
    # Spotted Finger Pistol: square to the foe, knees bent, the hands driven in turn faster than the eye, the body twisting a little
    # with each, then the right drawn back and driven in with the whole arm behind it
    def jab(right, deep):
        turn = 1 if right else -1
        shot = arm(-90, -4 * turn, 2 * turn, -2)
        back = arm(10, 0, 8 * turn, -96)
        if right:
            hands = {"rightArm": shot, "leftArm": mirror(back)}
        else:
            hands = {"leftArm": mirror(arm(-90, -4, 2, -2)), "rightArm": back}
        return p(SP, **hands, body={"yaw": (10 + deep) * turn, "y": -0.06, "z": -0.04}, rightLeg=leg(4, 2, 16), leftLeg=leg(-18, -2, 24),
                 head={"yaw": -6 * turn})
    beats = [(0, "linear", SP), (2, "outsine", p(SP, arms(right=arm(10, 0, 8, -96), left=mirror(arm(10, 0, 8, -96))), body={"y": -0.06},
                                                  rightLeg=leg(4, 2, 16), leftLeg=leg(-18, -2, 24)))]
    for k, tick in enumerate(range(4, 19, 2)):
        beats.append((tick, "outexpo", jab(k % 2 == 0, 0)))
    beats += [
        (20, "outsine", p(SP, arms(right=arm(26, 0, 10, -100), left=mirror(arm(-40, 0, 6, -60))), body={"yaw": -24, "y": -0.08},
                          rightLeg=leg(4, 2, 18), leftLeg=leg(-20, -2, 26), head={"yaw": 14})),
        (22, "outexpo", p(SP, arms(right=arm(-92, -6, 2, 0), left=mirror(arm(10, 0, 8, -96))), body={"yaw": 28, "z": -0.12, "y": -0.07,
                          "bend": 6}, rightLeg=leg(8, 2, 12), leftLeg=leg(-26, -2, 26), head={"yaw": -14})),
        (24, "outback", p(SP, arms(right=arm(-94, -6, 2, 0), left=mirror(arm(10, 0, 8, -96))), body={"yaw": 30, "z": -0.13, "y": -0.07,
                          "bend": 6}, rightLeg=leg(8, 2, 12), leftLeg=leg(-26, -2, 26), head={"yaw": -15})),
        (28, "inoutsine", SP),
    ]
    write(s + "spotted", 28, beats, "Six Powers: Spotted Finger Pistol, a storm of finger pistols and a last one driven in with the whole arm.")
    # Moon Walk as a passive (sixpowers/Geppo): the jump pressed again in the air, one leg stamped down and back against the air, the
    # other knee drawn up, the body tipped a little forward; legs and body only (the arms stay the player's own), alternating legs.
    for name, flip in (("geppo", False), ("geppo_l", True)):
        def kick(stamp, tuck, pitch):
            a = {"rightLeg": stamp, "leftLeg": tuck} if not flip else {"rightLeg": tuck, "leftLeg": stamp}
            return p(a, body={"pitch": pitch, "y": 0.04})
        write(s + name, 7, [
            (0, "linear", kick(leg(-8, 3, 24), leg(-10, -3, 26), 0)),
            (1, "outexpo", kick(leg(32, 3, 4), leg(-72, -3, 94), -6)),
            (3, "outsine", kick(leg(20, 3, 26), leg(-52, -3, 80), -3)),
            (7, "inoutsine", kick(leg(-10, 3, 30), leg(-18, -3, 36), 0)),
        ], "Six Powers: Moon Walk, a kick off the air itself in mid-flight.")
    # Paper Art: limp as a sheet of paper, the body drifting and folding away from every blow, the arms loose
    limp = p(arms(right=arm(-6, 0, 14, -22), left=arm(-6, 0, -14, -22)), legs(18, 6), body={"y": -0.05})
    sway = [(0, "linear", SP), (3, "outsine", limp)]
    side = 1
    for k, tick in enumerate(range(7, 37, 5)):
        side = -side
        sway.append((tick, "inoutsine", p(limp, arms(right=arm(-14 - 6 * side, 0, 18 + 16 * side, -30), left=arm(-14 + 6 * side, 0, -18 + 16 * side, -30)),
                                          body={"x": 0.18 * side, "roll": 16 * side, "yaw": 14 * side, "bend": 8 + 4 * (k % 2), "y": -0.06},
                                          head={"roll": -8 * side, "yaw": -8 * side},
                                          rightLeg=leg(-6, 4 + 6 * side, 22), leftLeg=leg(4, -4 + 6 * side, 22))))
    sway += [(38, "inoutsine", limp), (40, "inoutsine", SP)]
    write(s + "paper", 40, sway, "Six Powers: Paper Art, the body as limp as paper, drifting and folding away from every blow.")
    # Six King Gun: both fists drawn to the hips, the stance sunk, then pressed together into them and the whole body's force let go
    drawn = p(SP, arms(right=arm(24, 0, 10, -104), left=arm(24, 0, -10, -104)), legs(34, 16), body={"y": -0.14, "yaw": 0})
    pressed = p(SP, arms(right=arm(-88, -16, 2, -10), left=arm(-88, 16, -2, -10)), legs(30, 14), body={"y": -0.12, "z": -0.26, "bend": 8, "yaw": 0},
                head={"pitch": -4})
    write(s + "king", 24, [(0, "linear", SP), (4, "inoutsine", drawn), (7, "insine", p(drawn, body={"y": -0.16, "bend": 4})),
                           (10, "outsine", p(pressed, body={"z": -0.2})), (13, "insine", pressed),
                           (14, "outexpo", p(pressed, arms(right=arm(-90, -16, 2, -2), left=arm(-90, 16, -2, -2)), body={"z": -0.3, "bend": 10}))]
          + shake(p(pressed, arms(right=arm(-90, -16, 2, -2), left=arm(-90, 16, -2, -2)), body={"z": -0.3, "bend": 10}), [15, 16, 17, 18], 1.2,
                  (("body", "roll"), ("head", "roll")))
          + [(21, "inoutsine", p(SP, body={"y": -0.05})), (24, "inoutsine", SP)],
          "Six Powers: Six King Gun, both fists pressed against them and the whole body's force let go at once.")


def main():
    black_leg()
    six_powers()
    iron_fist()
    extras()
    clash_recoils()
    stances()
    java_poses()
    print(f"wrote {len(WRITTEN)} style animations and their NPC poses")


if __name__ == "__main__":
    main()

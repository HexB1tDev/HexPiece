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
import math
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from notice import JAVA_HEADER  # noqa: E402  (HexPiece's authorship and disclaimer notice)
from anim_hand import arms, legs, pose, spine  # noqa: E402
import style_rig  # noqa: E402  (the player's rig, to rest a pose on the ground)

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
PUNCHES = ("style_six_powers_finger_r", "style_six_powers_finger_l", "style_six_powers_bachi",
           # Iron Fist's four-punch combo and the Fist of Love leave the legs to the game
           "style_brawler_m1_jab", "style_brawler_m1_straight", "style_brawler_m1_hook", "style_brawler_m1_hammer", "style_brawler_love")
# 2.4.4: the Brick Fist eases in like a punch but plants its legs (it is stepped into, so it reads as strong)
EASE_IN = set(PUNCHES)
# 6.0.6: the Iron Hammer, the chain's finisher, plants its legs in a lunge (stepped into like the Brick Fist, so it reads as the
# heaviest blow of the four)
FREE_LEGS = set(PUNCHES) - {"style_brawler_m1_hammer"}


# Clips that stand on the ground: every beat outside the given airborne tick ranges is moved up or down so its lowest point rests on
# the floor (rest()), so no crouch, lunge or landing sinks the legs into the ground.
GROUNDED = {
    "style_brawler_meteor_hold": (), "style_brawler_meteor_throw": (), "style_brawler_crusher": (),
    "style_brawler_blue_hole": ((9, 26),), "style_brawler_divide": ((8, 24),), "style_brawler_infinitum": (),
    "style_brawler_impact": ((30, 400),), "style_brawler_impact_punch": ((0, 79),), "style_brawler_impact_snap": ((0, 48),),
    "style_brawler_m1_hammer": (),
}
FLOOR = -0.03


def rest(q, floor=FLOOR):
    """A pose standing on the ground: its height moved so its lowest point (any box of it, tools/style_rig.py) is on the floor."""
    out = {k: dict(v) for k, v in q.items()}
    body = out.setdefault("body", {})
    body["y"] = body.get("y", 0.0) + floor - style_rig.lowest(out)
    return out


# 6.0.6: the eyes stay on the target. In the three styles' blows the head is turned back against the body's turn, and tipped back
# against its lean where a beat leaves the head level, so a turned or leaning body still looks at what it strikes; a beat that turns
# the head itself, a whole spin (more than 100 degrees) and a body upside down keep their own.
ON_TARGET = ("style_black_leg_", "style_six_powers_", "style_brawler_")
HEAD_TURN = 0.7
HEAD_TIP = 0.6


def on_target(q):
    """A beat whose head turns back against the body's turn and lean (ON_TARGET)."""
    out = {k: dict(v) for k, v in q.items()}
    body = out.get("body", {})
    head = out.setdefault("head", {})
    yaw = body.get("yaw", 0.0)
    pitch = body.get("pitch", 0.0)
    if abs(pitch) > 60:
        return out
    if "yaw" not in head and abs(yaw) <= 100:
        head["yaw"] = -HEAD_TURN * yaw
    # the face tipped up by a lean back (body pitch +) or down by a hunch (body bend +): head pitch + looks down
    tip = pitch - body.get("bend", 0.0)
    if abs(head.get("pitch", 0.0)) <= 3 and 8 <= abs(tip) <= 60:
        head["pitch"] = head.get("pitch", 0.0) + HEAD_TIP * tip
    return out


def write(name, duration, beats, description, stop_extra=3):
    moves = []
    if name in EASE_IN:
        beats = [beat for beat in beats if beat[0] > 0]
        stop_extra = max(stop_extra, 5)
    for beat in beats:
        tick, easing, q = beat[:3]
        # a fourth item gives some channels their own easing ({(part, channel): easing}): a spin's turn unwound by a constant beat
        # while the rest of the body moves on
        own = beat[3] if len(beat) > 3 else {}
        if name.startswith(ON_TARGET):
            q = on_target(q)
        q = spine(q)
        if name in GROUNDED and not any(a <= tick <= b for a, b in GROUNDED[name]):
            q = rest(q)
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
                moves.append({"tick": tick, "easing": own.get((part, channel), easing),
                              part: {channel: round(float(values.get(channel, 0.0)), 3)}})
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


# The air step, Moon Walk (sixpowers/Geppo), shared by the Six Powers and Black Leg since 6.2.9: a kick off the air is a whole-body
# effort, the arms driven as hard as the legs, never the legs alone. After the kick the body holds its float until the feet land
# (client/sixpowers/SixFx ends the clip then), so it never drops back into a standing pose in mid-air.
AIR_HOLD = 100
AIR_SETTLED = 9


def air_step(name, flip, gather, stamp, follow, floats, description):
    """An air step's clip: gathered (tick 0), the stamp (2), its follow-through (4), settled into the float (9), then the float
    breathing between its two poses every 10 ticks to the clip's end; flip gives the other leg's (the whole pose mirrored)."""
    side = mirror_pose if flip else (lambda q: q)
    beats = [(0, "linear", side(gather)), (2, "outexpo", side(stamp)), (4, "outsine", side(follow)),
             (AIR_SETTLED, "inoutsine", side(floats[0]))]
    tick, i = AIR_SETTLED, 1
    while tick + 10 < AIR_HOLD:
        tick += 10
        beats.append((tick, "inoutsine", side(floats[i % 2])))
        i += 1
    write(name, AIR_HOLD, beats, description)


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
    # Epaule: an axe kick. The leg swung up and round from the right to its height, the foot held a moment level with the face
    # (1.52 blocks up, up on the toes of the standing foot, 5), then chopped straight down through the shoulder (1.21 at the blow,
    # 6) and on down nearly to the floor in front (0.44, 7) as the body leans in after it
    write(s + "epaule", 11, [
        (0, "linear", BL),
        (2, "inoutsine", p(BL, body={"y": -0.06, "yaw": -24, "pitch": 4}, rightLeg=leg(-38, 76, 30), leftLeg=leg(-4, -2, 30))),
        (4, "outsine", p(BL, body={"y": 0.12, "yaw": -18, "pitch": 12}, rightLeg=leg(-138, 18, 6), leftLeg=leg(6, -2, 10))),
        (5, "insine", p(BL, body={"y": 0.16, "yaw": -14, "pitch": 10}, rightLeg=leg(-150, -4, 2), leftLeg=leg(8, -2, 8))),
        (6, "outexpo", p(BL, body={"y": 0.06, "z": -0.14, "yaw": 6, "pitch": -6}, rightLeg=leg(-136, 4, 2), leftLeg=leg(2, -2, 20))),
        (7, "outback", p(BL, body={"y": -0.06, "z": -0.14, "yaw": 10, "pitch": -14}, rightLeg=leg(-92, 4, 10, -6), leftLeg=leg(-2, -2, 34))),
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


# ------------------------------------------------------------------------------------------------------------- Six Powers
# Upright and correct: the left hand behind the back, the right relaxed at the side, ready.
SP = p(arms(right=arm(-8, 0, 6, -14), left=mirror(BACK_HAND)), legs(6, 2.5), body={"yaw": -6})
SP_STANCE = p(arms(right=arm(-8, 0, 6, -14), left=mirror(BACK_HAND)))


def squat(drop, spread=4.0, lead=0.0):
    """Both legs bent so the feet stay flat on the ground under a body lowered by {drop} blocks: each thigh tipped forward and the
    knee bent twice as far, so the shin comes back upright over the foot ({spread}: the feet apart, degrees; {lead}: the left foot
    stepped forward and the right back, degrees of thigh)."""
    import math
    reach = max(0.2, (0.75 - drop) / (0.75 * math.cos(math.radians(spread))))
    knee = math.degrees(math.acos(min(1.0, reach)))
    return {"rightLeg": leg(-knee + lead, spread, 2 * knee), "leftLeg": leg(-knee - lead, -spread, 2 * knee)}


# Storm Leg's breakdance (the charge of sixpowers/Rankyaku): the routine of a breaker on the floor, each pose solved on the player's
# rig (tools/style_rig.py) and rested on the ground tick by tick, so that the hands, back or feet it lies on touch the floor without
# sinking into it and the body turns round the point it rests on. No pose tips the body over sideways with its roll: the rig rolls the
# body about the world's forward line after its turn, so a roll would tip a turned body the wrong way.
# Down low: crouched on both hands, the feet under the hips.
BD_GATHER = p(arms(right=arm(-66, 0, 13, -18), left=arm(-66, 0, -13, -18)), body={"pitch": -35, "bend": 30},
              rightLeg=leg(-95, 5, 150), leftLeg=leg(-95, -5, 150), head={"pitch": -30})
# a kick-out of the footwork: on the right hand and the right foot, the left leg shot out straight along the floor to the side
BD_KICK = p(rightArm=arm(-54, 0, -10, 0), leftArm=arm(-30, 0, -80, -15), body={"pitch": -35, "bend": 30},
            rightLeg=leg(-120, 0, 150), leftLeg=leg(-5, -83, 0), head={"pitch": -20, "yaw": 15})
# the flare: leant back on both straight arms, the hips held up, the legs split in a wide V and swung round over the floor
BD_FLARE = p(arms(right=arm(83, 0, 35, 0), left=arm(83, 0, -35, 0)), body={"pitch": 75, "bend": -20},
             rightLeg=leg(-78, 52, 0), leftLeg=leg(-78, -52, 0), head={"pitch": 10})
# the backspin: on the back, the knees hugged to the chest (fast), and opened out (slower)
BD_BACK = p(arms(right=arm(-85, 0, 10, -80), left=arm(-85, 0, -10, -80)), body={"pitch": 80},
            rightLeg=leg(-126, 8, 110), leftLeg=leg(-126, -8, 110), head={"pitch": 45})
BD_BACK_OPEN = p(BD_BACK, arms(right=arm(-60, 0, 40, -30), left=arm(-60, 0, -40, -30)), rightLeg=leg(-110, 34, 40),
                 leftLeg=leg(-110, -34, 40))
# the hand glide (Kaku's spin on one hand): flat over the floor on the right hand, its elbow set in the hip, the left hand pushing
# the turn along, the legs straight and clear of the ground, the head up
BD_GLIDE = p(rightArm=arm(-53, 0, -2, -76), leftArm=arm(-109, 0, -57, -27), body={"pitch": -81},
             rightLeg=leg(4, 18, 6), leftLeg=leg(4, -18, 6), head={"pitch": -30})


def mirror_pose(q):
    """A whole pose for the other side: right and left swapped, every turn to the side turned the other way."""
    swap = {"rightArm": "leftArm", "leftArm": "rightArm", "rightLeg": "leftLeg", "leftLeg": "rightLeg"}
    out = {}
    for part, values in q.items():
        v = dict(values)
        for c in ("yaw", "roll", "x"):
            if c in v:
                v[c] = -v[c]
        out[swap.get(part, part)] = v
    return out


def blend_pose(a, b, w):
    """The pose w of the way from a to b (every channel straight across; a channel one of them leaves out counts as 0)."""
    out = {}
    for part in set(a) | set(b):
        va, vb = a.get(part, {}), b.get(part, {})
        out[part] = {c: va.get(c, 0.0) * (1.0 - w) + vb.get(c, 0.0) * w for c in set(va) | set(vb)}
    return out


BD_ANCHOR = {
    "hips": lambda q: style_rig.torso(q, 0.0, 12.0, 0.0),
    "back": lambda q: style_rig.torso(q, 0.0, 5.0, 0.0),
    "hand": lambda q: style_rig.end(q, "rightArm"),
}


def breakdance_pose(q, anchor, yaw, weight=None, other=None):
    """q turned by yaw and rested on the ground: its lowest point on the floor, its anchor (BD_ANCHOR's: the hips, the back, the
    right hand; or a blend of two, weight of the way to other) over the spot it started from."""
    q = p(q, body={"yaw": yaw})
    if other is None:
        point = BD_ANCHOR[anchor]
    else:
        point = lambda r: [u * (1.0 - weight) + v * weight for u, v in zip(BD_ANCHOR[anchor](r), BD_ANCHOR[other](r))]
    return style_rig.grounded(q, point)


def _turned(axis, degrees):
    """A rotation about one axis (0 x, 1 y, 2 z) as a 3x3 matrix (right-handed, column vectors)."""
    c, n = math.cos(math.radians(degrees)), math.sin(math.radians(degrees))
    if axis == 0:
        return [[1.0, 0.0, 0.0], [0.0, c, -n], [0.0, n, c]]
    if axis == 1:
        return [[c, 0.0, n], [0.0, 1.0, 0.0], [-n, 0.0, c]]
    return [[c, -n, 0.0], [n, c, 0.0], [0.0, 0.0, 1.0]]


def _times(a, b):
    return [[sum(a[i][k] * b[k][j] for k in range(3)) for j in range(3)] for i in range(3)]


def body_frame(pitch, yaw, roll):
    """The body's turn as style_rig.place makes it from its channels: the pitch first, then the yaw, then the roll."""
    return _times(_turned(2, -roll), _times(_turned(1, yaw), _turned(0, -pitch)))


def body_channels(frame, near):
    """The body's (pitch, yaw, roll) whose body_frame is frame, of its two solutions the one closest to near (each channel taken the
    whole turns nearest to near's, so a run of them changes smoothly from one tick to the next)."""
    yaw = math.asin(max(-1.0, min(1.0, -frame[2][0])))
    best = None
    for b in (yaw, math.pi - yaw):
        cb = math.cos(b)
        found = (-math.degrees(math.atan2(frame[2][1] / cb, frame[2][2] / cb)), math.degrees(b),
                 -math.degrees(math.atan2(frame[1][0] / cb, frame[0][0] / cb)))
        found = tuple(v + 360.0 * round((r - v) / 360.0) for v, r in zip(found, near))
        gap = sum(abs(v - r) for v, r in zip(found, near))
        if best is None or gap < best[0]:
            best = (gap, found)
    return best[1]


def spun_pose(q, anchor, spin, near):
    """q (its body's pitch and roll its own lean, with no yaw) spun by spin degrees round the upright and rested on the ground with
    its anchor (BD_ANCHOR's) over the spot it started from. The lean is turned with the body, so whatever side the body leans to (the
    side of the hand it stands on) goes round with it; style_rig.place's roll comes after its yaw, so the channels are solved from the
    spun frame (near keeps them continuous). Returns the pose and its unwrapped (pitch, yaw, roll)."""
    body = q.get("body", {})
    frame = _times(_turned(1, spin), body_frame(body.get("pitch", 0.0), 0.0, body.get("roll", 0.0)))
    channels = body_channels(frame, near)
    turned = p(q, body={"pitch": channels[0], "yaw": channels[1], "roll": channels[2]})
    return style_rig.grounded(turned, BD_ANCHOR[anchor]), channels


def six_powers():
    """6.0.2: Six Powers rebuilt on the techniques of the show. The string: Finger Pistol (Shigan) with the right hand, then the left (the
    other hand kept behind the back, as the government's agents fight), a close Storm Leg (Rankyaku) kicked high across the body, and
    Flying Finger Pistol: Plectrum (Tobu Shigan: Bachi), the fingers strummed across to fire bullets of air. The heavy blow is Shave
    (Soru): the ground kicked ten times in a blink, gone, and a Finger Pistol from where they stand."""
    s = "style_six_powers_"
    for side, name in (("right", "finger_r"), ("left", "finger_l")):
        right = side == "right"
        turn = 1 if right else -1
        hand, other = ("rightArm", "leftArm") if right else ("leftArm", "rightArm")

        def arm_of(a):
            return a if right else mirror(a)
        # the other hand goes (or stays) behind the back while this one fires
        tucked = mirror(BACK_HAND) if right else BACK_HAND

        def beat(a, body, head=None):
            return p(SP, **{hand: arm_of(a), other: tucked}, body={k: v * (turn if k in ("yaw", "x") else 1) for k, v in body.items()},
                     head={k: v * (turn if k in ("yaw", "roll") else 1) for k, v in (head or {}).items()})
        write(s + name, 8, [
            (0, "linear", SP),
            # the hand drawn back beside the ribs, the shoulder turned away: a finger cocked like a hammer
            (1, "outsine", beat(arm(34, 0, 12, -104), {"yaw": -18, "bend": 2}, {"yaw": 12})),
            # driven straight in at the chest, the shoulder and hip turned through it
            # 6.0.6: the upper body thrown in behind the finger (bend 12), the eyes kept on the target
            (3, "outexpo", beat(arm(-92, 6, 4, 0), {"yaw": 30, "bend": 12}, {"yaw": -16})),
            (4, "linear", beat(arm(-94, 6, 4, 0), {"yaw": 33, "bend": 13}, {"yaw": -17})),
            # pulled out as fast as it went in
            (5, "outexpo", beat(arm(-36, 0, 10, -86), {"yaw": 8, "bend": 6}, {"yaw": -4})),
            (8, "inoutsine", SP),
        ], "Six Powers: Finger Pistol, a finger driven into them like a bullet and pulled out as fast.")

    # Storm Leg, close: the weight onto the left leg, the right drawn back low, then whipped up and across the body at head height so
    # fast the air it passes through is cut; the right arm out for balance, the left behind the back
    planted = leg(-10, -4, 18)
    write(s + "storm", 12, [
        (0, "linear", SP),
        (2, "insine", p(SP, rightArm=arm(-30, 0, 40, -30), body={"yaw": -30, "y": -0.04, "roll": 4},
                        rightLeg=leg(30, 18, 50), leftLeg=planted, head={"yaw": 24})),
        (5, "outexpo", p(SP, rightArm=arm(-20, 0, 64, -20), body={"yaw": -6, "roll": -14, "y": -0.04},
                         rightLeg=leg(-138, -8, 0), leftLeg=leg(-4, -6, 10), head={"yaw": 6, "roll": 10})),
        (6, "linear", p(SP, rightArm=arm(-18, 0, 70, -18), body={"yaw": 16, "roll": -16, "y": -0.05},
                        rightLeg=leg(-132, 12, 0), leftLeg=leg(-4, -6, 10), head={"yaw": -12, "roll": 12})),
        (7, "outsine", p(SP, rightArm=arm(-16, 0, 70, -18), body={"yaw": 32, "roll": -14, "y": -0.04},
                         rightLeg=leg(-124, 40, 4), leftLeg=leg(-4, -6, 10), head={"yaw": -24, "roll": 10})),
        (9, "inoutsine", p(SP, rightArm=arm(-20, 0, 30, -26), body={"yaw": 12, "y": -0.03},
                           rightLeg=leg(-46, 4, 74), leftLeg=leg(-6, -4, 18), head={"yaw": -8})),
        (12, "inoutsine", SP),
    ], "Six Powers: Storm Leg, a kick whipped across at head height so fast it cuts the air.")

    # Flying Finger Pistol: Plectrum: the right hand drawn across to the left of the chest like a hand on a plectrum, then strummed out
    # across the body, the fingers flicked: bullets of air fly from them
    write(s + "bachi", 14, [
        (0, "linear", SP),
        (3, "outsine", p(SP, rightArm=arm(-58, 0, 52, -104), body={"yaw": 20, "bend": -2}, head={"yaw": -14})),
        (5, "insine", p(SP, rightArm=arm(-62, 0, 56, -108), body={"yaw": 24, "bend": -3}, head={"yaw": -16})),
        (7, "outexpo", p(SP, rightArm=arm(-78, -12, -8, -8), body={"yaw": -16, "bend": 4}, head={"yaw": 10})),
        (8, "outback", p(SP, rightArm=arm(-76, -16, -10, -6), body={"yaw": -19, "bend": 5}, head={"yaw": 12})),
        (11, "inoutsine", p(SP, rightArm=arm(-40, -6, 6, -50), body={"yaw": -6, "bend": 2})),
        (14, "inoutsine", SP),
    ], "Six Powers: Flying Finger Pistol: Plectrum, the fingers strummed across the body, firing bullets of air.")

    # Shave: crouched and gone, the ground kicked again and again faster than the eye, there again with the hand drawn back, and a
    # Finger Pistol driven in from where they stand
    run = p(SP, rightArm=arm(30, 0, 12, -100), body={"y": -0.12, "bend": 26}, head={"pitch": -20})
    write(s + "shave", 10, [
        (0, "linear", SP),
        (1, "outexpo", p(run, rightLeg=leg(36, 3, 20), leftLeg=leg(-60, -3, 96))),
        (2, "linear", p(run, rightLeg=leg(-60, 3, 96), leftLeg=leg(36, -3, 20))),
        (3, "linear", p(run, rightLeg=leg(36, 3, 20), leftLeg=leg(-60, -3, 96))),
        (4, "linear", p(run, rightLeg=leg(-60, 3, 96), leftLeg=leg(36, -3, 20))),
        (5, "outsine", p(SP, squat(0.08, 6, 4), rightArm=arm(34, 0, 12, -104), body={"y": -0.08, "yaw": -18, "bend": 4}, head={"yaw": 12})),
        (6, "outexpo", p(SP, squat(0.07, 6, 4), rightArm=arm(-90, 6, 2, 0), body={"y": -0.07, "yaw": 26, "bend": 14}, head={"yaw": -14})),
        (7, "linear", p(SP, squat(0.07, 6, 4), rightArm=arm(-92, 6, 2, 0), body={"y": -0.07, "yaw": 29, "bend": 15}, head={"yaw": -15})),
        (8, "outexpo", p(SP, squat(0.04, 5, 2), rightArm=arm(-36, 0, 10, -86), body={"y": -0.04, "yaw": 8, "bend": 3})),
        (10, "inoutsine", SP),
    ], "Six Powers: Shave, the ground kicked ten times in a blink: gone, and there, with a Finger Pistol.")
    # Storm Leg charged (sixpowers/Rankyaku), for as long as the key is held (to its longest, 200): down onto the hands like a breaker,
    # then a routine on the floor, every move turning the body round faster: footwork (kick-outs, a leg shot out along the floor on each
    # side in turn, the body turning round), flares (leant back on both hands, the legs split wide and swung round), a backspin (on the
    # back, the knees hugged in, opened out, hugged in again), up through a crouch into the hand glide (flat over the floor on one hand,
    # spun round it), footwork again and flares to the end. Every tick is rested on the ground (breakdance_pose). The turn is unwound by
    # a whole turn with a constant beat each time it passes half a turn, so it is never more than half a turn from facing forward and the
    # release's fade never spins it back round.
    import math

    def smooth(u):
        u = max(0.0, min(1.0, u))
        return u * u * (3.0 - 2.0 * u)
    kick_r = mirror_pose(BD_KICK)

    def footwork(t, yaw):
        order = [BD_GATHER, BD_KICK, BD_GATHER, kick_r]
        k = math.floor(t / 3.0)
        return blend_pose(order[k % 4], order[(k + 1) % 4], smooth(t / 3.0 - k))

    def flare(t, yaw):
        a = math.radians(2.0 * yaw)
        return p(BD_FLARE, body={"pitch": 75 + 5.0 * math.sin(a)}, rightLeg=leg(-78 + 6 * math.sin(a), 52 + 8 * math.cos(a), 0),
                 leftLeg=leg(-78 - 6 * math.sin(a), -52 - 8 * math.cos(a), 0))

    def backspin(t, yaw):
        return blend_pose(BD_BACK, BD_BACK_OPEN, smooth((t - 6) / 5.0) - smooth((t - 17) / 5.0))

    def glide(t, yaw):
        a = t * 0.9
        return p(BD_GLIDE, leftArm=arm(-109 + 14 * math.sin(a), 0, -57, -27), rightLeg=leg(4 + 6 * math.sin(a * 0.5), 18, 6),
                 leftLeg=leg(4 - 6 * math.sin(a * 0.5), -18, 6))

    def gathered(t, yaw):
        return BD_GATHER
    # (from, to, the pose a number of ticks into it, what it rests on, how fast it turns: degrees a tick); between two, one blends into
    # the next
    routine = [(5, 23, footwork, "hips", 12.0), (27, 62, flare, "hips", 40.0), (66, 92, backspin, "back", 48.0),
               (96, 98, gathered, "hips", 10.0), (102, 138, glide, "hand", 36.0), (142, 160, footwork, "hips", 12.0),
               (164, 204, flare, "hips", 40.0)]
    crouch = p(SP, squat(0.3, 6), body={"bend": 34}, rightArm=arm(-60, 0, 10, -40), leftArm=arm(-30, 0, -20, -30), head={"pitch": 24})
    beats = [(0, "linear", SP), (2, "insine", breakdance_pose(blend_pose(SP, crouch, 0.6), "hips", 0.0)),
             (3, "outsine", breakdance_pose(crouch, "hips", 0.0))]
    turned = 0.0
    shown = 0.0
    for t in range(5, 205):
        now = [i for i, seg in enumerate(routine) if seg[0] <= t <= seg[1]]
        if now:
            start, _, move, rest, speed = routine[now[0]]
            q = move(t - start, turned)
        else:
            k = max(i for i, seg in enumerate(routine) if seg[1] < t)
            a, b = routine[k], routine[k + 1]
            w = smooth((t - a[1]) / float(b[0] - a[1]))
            qa, qb = a[2](t - a[0], turned), b[2](t - b[0], turned)
            q = blend_pose(qa, qb, w)
            # the chin kept tucked through the change as far as the more tucked of the two, so rolling down onto the back from the
            # flares never lays the head on the floor
            q["head"]["pitch"] = max(qa["head"].get("pitch", 0.0), qb["head"].get("pitch", 0.0))
            speed = a[4] * (1.0 - w) + b[4] * w
            rest = (a[3], b[3], w)
        wrapped = (turned + 180.0) % 360.0 - 180.0
        own = {("body", "yaw"): "constant"} if wrapped < shown else {}
        shown = wrapped
        if isinstance(rest, tuple):
            q = breakdance_pose(q, rest[0], wrapped, rest[2], rest[1])
        else:
            q = breakdance_pose(q, rest, wrapped)
        beats.append((t, "linear", q, own))
        turned += speed
    # 6.6.1: Storm Leg charged on one hand. A crouch and a backflip (the body goes over backward, tucked, rising half a block), landing
    # upside down on the right hand on tick Rankyaku.FLIP with the whole body lifted on that one arm, the legs split and the left arm
    # out, leaning over toward that hand so the hand is the lowest of the body and the head is clear of the floor; then the body spins
    # round on its hand, the hand kept on its spot (style_rig.grounded) and the lean turned with the body (spun_pose), faster and
    # faster (Rankyaku.spin: SPIN_LEAST degrees a tick as it lands, SPIN_MOST at a full charge, FULL ticks in). As it speeds up the left
    # arm draws in and the legs open wider, and at a full charge it is a blur in the white tornado (sixpowers/SixArt.tornado). In the
    # air the same spin is held on the air itself (server/SixPowers, client/sixpowers/SixFx hold the body up).
    flip_at, full_at, most_at = 12, 140, 240
    spin_least, spin_most = 8.0, 72.0

    def spin(held):
        t = max(0.0, held - flip_at)
        span = float(full_at - flip_at)
        if t <= span:
            return spin_least * t + (spin_most - spin_least) * t ** 3 / (3.0 * span * span)
        return spin_least * span + (spin_most - spin_least) * span / 3.0 + spin_most * (t - span)

    crouch = p(SP, arms(right=arm(40, 0, 14, -30), left=arm(40, 0, -14, -30)), body={"y": -0.3, "bend": 22},
               rightLeg=leg(-62, 4, 100), leftLeg=leg(-62, -4, 100), head={"pitch": 10})
    sprung = p(SP, arms(right=arm(-170, 0, 16, -6), left=arm(-170, 0, 20, -6)), body={"pitch": 50, "y": 0.55},
               rightLeg=leg(-40, 4, 60), leftLeg=leg(-40, -4, 60), head={"pitch": -20})
    over = p(SP, arms(right=arm(-178, 0, 12, -4), left=arm(-160, 0, 10, -10)), body={"pitch": 125, "y": 0.75},
             rightLeg=leg(-96, 6, 112), leftLeg=leg(-96, -6, 112), head={"pitch": -26})

    def hand_pose(u):
        """Upside down on the right hand, u of the way to a full charge: the left arm drawn in, the legs opened wider."""
        return p(SP, rightArm=arm(-180, 0, -15, 0), leftArm=arm(-20 + 6 * u, 0, -84 + 64 * u, -16 - 40 * u),
                 body={"pitch": 180, "roll": -30}, rightLeg=leg(0, 46 + 18 * u, 8 - 8 * u),
                 leftLeg=leg(0, -46 - 18 * u, 8 - 8 * u), head={"pitch": 10, "roll": 20})

    landing = breakdance_pose(p(hand_pose(0.0), rightLeg=leg(-30, 30, 50), leftLeg=leg(-30, -30, 50)), "hand", 0.0)
    beats = [(0, "linear", SP), (3, "outsine", crouch), (6, "outsine", sprung), (9, "linear", over), (11, "insine", landing)]
    # the spin solved tick by tick with the lean turned along with the body: its pitch winds a whole turn a turn (the yaw and roll
    # rock), kept within a half turn either way of upright by a whole turn taken off on a constant beat, so the release (begun from
    # the hand) never unwinds a pile of turns
    near = (180.0, 0.0, -30.0)
    off = 0.0
    for t in range(flip_at, most_at + 5):
        u = min(1.0, max(0.0, (t - flip_at) / float(full_at - flip_at)))
        q, near = spun_pose(hand_pose(u), "hand", spin(t), near)
        own = {}
        while near[0] + off < -180.0 - 1e-6:
            off += 360.0
            own = {("body", c): "constant" for c in ("x", "y", "z", "pitch", "yaw", "roll")}
        q = p(q, body={"pitch": near[0] + off})
        beats.append((t, "linear", q, own))
    write(s + "rankyaku_charge", most_at + 4, beats, "Six Powers: Storm Leg charged: a backflip onto one hand, the whole body lifted on it "
          "and spun round faster and faster until it is a small white tornado.")
    inverted = breakdance_pose(hand_pose(1.0), "hand", 0.0)
    # the release: from low on the hands, sprung up into a crouch with the right leg drawn low across to the left, then swept up and
    # across the front to the right at chest height (the blade leaves it on Rankyaku.KICK, at Rankyaku.LAUNCH), the right arm out for
    # balance; solved on the rig
    balance = arm(-24, 0, 62, -20)
    sweep = [
        (2, "outsine", p(SP, rightArm=arm(-30, 0, 40, -30), body={"yaw": 40, "y": -0.1, "roll": 4}, rightLeg=leg(-106, 2, 80, -18),
                         leftLeg=leg(-30, -4, 60), head={"yaw": -30})),
        (3, "linear", p(SP, rightArm=balance, body={"yaw": 24, "roll": -10, "y": -0.02}, rightLeg=leg(-118, 46, 20), leftLeg=leg(-12, -4, 24),
                        head={"yaw": -20, "roll": 8})),
        (4, "outexpo", p(SP, rightArm=balance, body={"yaw": 0, "roll": -14, "y": -0.04}, rightLeg=leg(-134, 26, 0), leftLeg=leg(-2, -2, 12),
                         head={"yaw": 0, "roll": 10})),
        (5, "outsine", p(SP, rightArm=balance, body={"yaw": -28, "roll": -14, "y": -0.04}, rightLeg=leg(-138, 6, 0), leftLeg=leg(-2, -2, 12),
                         head={"yaw": 22, "roll": 10})),
        (6, "linear", p(SP, rightArm=balance, body={"yaw": -32, "roll": -13, "y": -0.04}, rightLeg=leg(-136, 4, 4), leftLeg=leg(-2, -2, 12),
                        head={"yaw": 24, "roll": 9})),
        (9, "inoutsine", p(SP, rightArm=arm(-20, 0, 30, -26), body={"yaw": -10, "y": -0.03}, rightLeg=leg(-40, 4, 70), leftLeg=leg(-4, -3, 16))),
        (16, "inoutsine", SP),
    ]
    write(s + "rankyaku", 16, [
        (0, "linear", inverted),
        (1, "outsine", p(SP, arms(right=arm(-40, 0, 50, -20), left=arm(-40, 0, -50, -20)), body={"pitch": -50, "y": 0.25, "yaw": 20},
                         rightLeg=leg(-60, 4, 90), leftLeg=leg(-60, -4, 90))),
    ] + sweep, "Six Powers: Storm Leg let go, turned upright out of the spin into one sweep of the leg across the front that throws the blade.")
    # the same sweep thrown from standing (the marines who fight with Six Powers: StyleMove.SP_BLADE, its blade on tick 7)
    write(s + "blade", 16, [(0, "linear", SP), (1, "insine", p(SP, body={"yaw": 16, "y": -0.04}, rightLeg=leg(-20, 2, 40)))]
          + [(t + 3, e, q) for t, e, q in sweep if t + 3 < 16] + [(16, "inoutsine", SP)],
          "Six Powers: Storm Leg, one sweep of the leg across the front that throws a blade of cut air.")
    # Iron Body: every muscle tensed hard as iron, the user still as a statue: the feet set wide, both fists clenched down at the sides
    # and held a little out from the body, the chest out and the chin down; a slow flex runs through it now and then, never a shiver
    brace = p(squat(0.08, 14), arms(right=arm(6, 0, 20, -18), left=arm(6, 0, -20, -18)), body={"y": -0.08, "bend": -3}, head={"pitch": 7})
    flex = p(brace, arms(right=arm(4, 0, 24, -24), left=arm(4, 0, -24, -24)), body={"y": -0.09, "bend": -4})
    beats = [(0, "linear", SP), (3, "outexpo", p(brace, body={"y": -0.1, "bend": -5})), (5, "outback", brace)]
    for t in (9, 17, 25, 33):
        beats += [(t, "insine", flex), (t + 3, "outsine", brace)]
    write(s + "iron", 40, beats + [(38, "inoutsine", brace), (40, "inoutsine", SP)],
          "Six Powers: Iron Body, every muscle tensed hard as iron, the feet set wide and the fists clenched at the sides.")


# ------------------------------------------------------------------------------------------------------------- Iron Fist (3.5.8)
# Garp's boxing. A guard with both fists up; every big blow thrown with the whole body (the
# legs planted and driven, the hips and shoulders turned through it). Beats as ironfist/IronMove has them.
IF = p(arms(right=arm(-62, -22, 12, -112), left=mirror(arm(-70, -18, 12, -104))), legs(12, 6), body={"y": -0.04, "yaw": -12})


def iron_fist():
    s = "style_brawler_"
    # LMB: a boxer's four-blow chain from the orthodox stance (IF: the left side forward, both fists up), on ironfist/IronMove's beats
    # (PUNCH_HITS). Every fist is solved onto its target with the rig (tools/style_rig.py): 1, the left jab snapped straight out from
    # the lead shoulder at chin height; 2, the right cross, the hips and shoulders turned to drive the rear hand straight through; 3, the
    # left hook, loaded with a small turn to the left, the fist out wide, then swung across at chin height as the whole body turns
    # right; 4, the Iron Hammer, an overhand right: the fist cocked high beside the head, then brought over and down through the target
    # with the body leaning in. The free hand keeps the chin covered through every blow. Body yaw + turns the right shoulder forward.
    # 6.0.6: every blow of the chain leant into (the bend), the head kept on the target (on_target)
    jab = p(IF, leftArm=arm(-106, 6, 13, -1), rightArm=arm(-72, -45, 5, -86), body={"yaw": -22, "bend": 9})
    write(s + "m1_jab", 6, [(1, "insine", p(IF, leftArm=arm(-80, 12, 10, -64), body={"yaw": -16})), (2, "outexpo", jab),
                            (4, "outsine", p(jab, leftArm={"pitch": -98, "bend": -26})), (6, "inoutsine", IF)],
          "Iron Fist: the chain's first blow, the left jab snapped out from the lead shoulder.")
    cross = p(IF, rightArm=arm(-104, 7, 14, -3), leftArm=arm(-68, 45, 0, -85), body={"yaw": 30, "bend": 15})
    write(s + "m1_straight", 7, [(1, "insine", p(IF, rightArm=arm(-66, -30, 14, -100), body={"yaw": -18})), (2, "outexpo", cross),
                                 (4, "outsine", p(cross, rightArm={"pitch": -96, "bend": -22})), (7, "inoutsine", IF)],
          "Iron Fist: the chain's second blow, the right cross driven straight through with the hips and shoulders.")
    hook_load = p(IF, leftArm=arm(-78, 9, 41, -75), rightArm=arm(-59, -9, 13, -125), body={"yaw": 18, "bend": 2})
    hook = p(IF, leftArm=arm(-78, 9, -1, -75), rightArm=arm(-83, -45, 23, -85), body={"yaw": -42, "bend": 11})
    write(s + "m1_hook", 8, [(1, "insine", hook_load), (3, "outexpo", hook), (5, "outsine", p(hook, body={"yaw": -46})),
                             (8, "inoutsine", IF)],
          "Iron Fist: the chain's third blow, the left hook swung across at chin height with the whole body turning.")
    # 6.0.6: the legs planted (FREE_LEGS leaves this one out, GROUNDED rests every beat on the floor): the weight rocked back onto the
    # rear leg as the fist is cocked, then the lead foot stepped in and the body dropped into a lunge under the blow, the rear leg
    # driven out straight behind it
    cocked = p(IF, rightArm=arm(-124, 0, -7, -55), leftArm=arm(-84, 20, 8, -40), body={"yaw": -30, "bend": -4},
               rightLeg=leg(10, 6, 34), leftLeg=leg(-18, -6, 12))
    hammer = p(IF, rightArm=arm(-95, 10, 16, -12), leftArm=arm(-45, 45, 0, -112), body={"yaw": 30, "bend": 22, "z": -0.16},
               rightLeg=leg(26, 6, 6), leftLeg=leg(-34, -6, 44))
    write(s + "m1_hammer", 14, [(3, "inoutsine", cocked), (4, "inoutsine", p(cocked, body={"yaw": -33, "bend": -6})), (5, "outexpo", hammer),
                                (8, "outsine", p(hammer, rightArm=arm(-72, 3, -9, -30), body={"yaw": 34, "bend": 26, "z": -0.2},
                                                 rightLeg=leg(30, 6, 4), leftLeg=leg(-38, -6, 50))),
                                (14, "inoutsine", IF)],
          "Iron Fist: the chain's finisher, the Iron Hammer: an overhand right brought over and down with the whole body behind it.")
    # RMB: Fist of Love, the fist a grandfather brings down on a grandson's head: the right fist brought up before the mouth and
    # breathed on (2 to 3: client/ironfist/IronFx blows the breath onto it), raised straight up beside the head while the left hand
    # reaches out to the target (5), then brought straight down on the head in front with the body bent into it (6: IronMove.LOVE_HIT).
    # The fists solved onto their targets with the rig: before the mouth (-0.06, 1.52, 0.3), overhead (-0.33, 1.87, 0), the blow on
    # the head in front (-0.09, 1.6, 0.58) and driven on down through it (-0.02, 1.11, 0.7).
    breathe = p(IF, rightArm=arm(-78, -50, 7, -82), leftArm=arm(-40, 32, -10, -126), body={"yaw": -6, "bend": 4}, head={"pitch": 10})
    raised = p(IF, rightArm=arm(-164, -14, -1, -4), leftArm=arm(-76, 9, -19, -25), body={"yaw": -10, "bend": -8}, head={"pitch": -6})
    down = p(IF, rightArm=arm(-138, -12, 8, 0), leftArm=arm(-40, 43, -10, -130), body={"yaw": 12, "bend": 14}, head={"pitch": 6})
    driven = p(down, rightArm=arm(-88, -8, 21, -30), body={"yaw": 16, "bend": 30}, head={"pitch": 12})
    write(s + "love", 12, [(2, "outsine", breathe), (3, "inoutsine", p(breathe, rightArm={"pitch": -80}, head={"pitch": 12})),
                           (5, "outback", raised), (6, "outexpo", down), (8, "outsine", driven), (12, "inoutsine", IF)],
          "Iron Fist: Fist of Love, the fist breathed on, raised straight up and brought down on the target's head.")
    # Z held: Meteor Fist, the cannonball thrown by hand like a fastball (Garp hurls cannonballs by hand, more precise than a cannon).
    # The wind-up is a pitcher's cocking: the left leg striding forward, the body turned so the left shoulder points at the target and
    # leant back a little, the glove arm pointed straight at it (the hand at (0.2, 1.4, 0.75)), the throwing elbow up at the shoulder
    # and the cannonball held behind and above the head (the hand at (-0.45, 1.7, -0.28)), the eyes on the target.
    windup = p(rightArm=arm(-127, 0, -18, -45), leftArm=arm(-88, -41, 4, -30), rightLeg=leg(18, 4, 24), leftLeg=leg(-38, -4, 30),
               body={"yaw": -50, "bend": -6, "y": -0.06}, head={"yaw": 38})
    beats = [(0, "linear", IF), (6, "outsine", windup)]
    sign = 1
    for t in range(10, 81, 6):
        beats.append((t, "inoutsine", p(windup, rightArm={"pitch": -127 + 2 * sign}, body={"yaw": -50 - sign})))
        sign = -sign
    write(s + "meteor_hold", 80, beats, "Iron Fist: Meteor Fist held, a pitcher's cocking, the iron cannonball behind the head and "
          "the other arm pointed at the target.")
    thrown = p(rightArm=arm(-72, -14, 10, -4), leftArm=mirror(arm(22, 0, 20, -40)), rightLeg=leg(46, 6, 30), leftLeg=leg(-30, -4, 40),
               body={"yaw": 40, "bend": 24, "y": -0.12, "z": -0.18}, head={"yaw": -16})
    write(s + "meteor_throw", 12, [(0, "constant", windup), (2, "insine", p(windup, rightArm=arm(-168, 0, -12, -30), body={"yaw": -14})),
                                   (3, "outexpo", thrown), (6, "outsine", p(thrown, rightArm={"pitch": -56}, body={"bend": 28})),
                                   (12, "inoutsine", IF)],
          "Iron Fist: Meteor Fist, the cannonball hurled like a fastball, the whole body following through.")
    # X: Mountain Crusher: low and wide, the fist clenched at the waist; one huge step, the hips and shoulders turned into an uppercut
    coil = p(legs(70, 18), rightArm=arm(24, 0, 16, -104), leftArm=mirror(arm(-70, -20, 10, -60)), body={"y": -0.42, "yaw": -30, "bend": 14})
    # the uppercut driven all the way up past the face, the arm straight at the top (the fist at about (-0.15, 1.82, 0.36)), the body
    # rising out of the crouch and leaning back into it
    upper = p(rightArm=arm(-147, 4, 6, -4), leftArm=mirror(arm(16, 0, 18, -50)), rightLeg=leg(24, 6, 20), leftLeg=leg(-46, -6, 36),
              body={"y": -0.08, "yaw": 34, "bend": -8, "z": -0.32})
    beats = [(0, "linear", IF), (4, "outsine", coil)]
    for t, sgn in ((6, 1), (8, -1), (10, 1)):
        beats.append((t, "inoutsine", p(coil, rightArm={"pitch": 24 + 2 * sgn}, body={"yaw": -30 - sgn})))
    beats += [(12, "insine", p(coil, rightArm=arm(-10, 0, 40, -100), body={"z": -0.2, "y": -0.36}, leftLeg=leg(-40, -6, 60))),
              (13, "outexpo", upper),
              (17, "outsine", p(upper, rightArm={"pitch": -156}, body={"bend": -11})), (24, "inoutsine", IF)]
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
                                (6, "outexpo", upper), (9, "outsine", p(upper, rightArm={"pitch": -156, "roll": 8}, body={"bend": -12, "y": 0.0})),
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
    # thrown back to the fist, the left fist clenched and drawn hard into the ribs, a knee up and the other leg hanging; held, trembling
    # with the strain, while the keys run (to its longest, 400). The punch is a clip of its own from the moment the run ends: a perfect run's (the fist drawn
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
    pose = p(rightArm=arm(REACH, 4, -26, -2), leftArm=mirror(arm(34, 0, 34, -112)), rightLeg=leg(-72, 4, 92), leftLeg=leg(16, -12, 18),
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
POSE_PIECE = 3000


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
        def literal(part):
            return ", ".join(f"{v}F" if isinstance(v, float) else str(v) for v in part)
        out.append(f"    /** {name} ({WRITTEN[name]['emote']['endTick']} ticks) */")
        # a long clip (Storm Leg's breakdance) is packed in pieces: one method's code may not pass 64 KB
        pieces = [values[k:k + POSE_PIECE] for k in range(0, len(values), POSE_PIECE)] or [[]]
        if len(pieces) == 1:
            out.append(f"    private static float[] a{i}() {{")
            out.append(f"        return new float[] {{{literal(pieces[0])}}};")
            out.append("    }")
            out.append("")
            continue
        out.append(f"    private static float[] a{i}() {{")
        out.append(f"        float[][] pieces = {{" + ", ".join(f"a{i}p{k}()" for k in range(len(pieces))) + "};")
        out.append(f"        float[] all = new float[{len(values)}];")
        out.append("        int at = 0;")
        out.append("        for (float[] piece : pieces) {")
        out.append("            System.arraycopy(piece, 0, all, at, piece.length);")
        out.append("            at += piece.length;")
        out.append("        }")
        out.append("        return all;")
        out.append("    }")
        out.append("")
        for k, piece in enumerate(pieces):
            out.append(f"    private static float[] a{i}p{k}() {{")
            out.append(f"        return new float[] {{{literal(piece)}}};")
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
    # Spotted Finger Pistol (Shigan: Madara): square to them, the feet set wide, both hands driving finger pistols in turn faster than
    # the eye can follow, each at another spot (the chest, the stomach, the shoulder), the other hand drawn back to the ribs between;
    # then the right drawn far back and driven in with the whole arm behind it. Each blow's hand solved on the rig.
    stance = p(SP, squat(0.08, 12), body={"y": -0.08})
    shots = {"chest": arm(-100, -6, 22, 0), "stomach": arm(-74, -6, -20, 0), "shoulder": arm(-114, 0, 30, 0)}
    cocked = arm(30, 0, 12, -100)

    def jab(right, spot):
        turn = 1 if right else -1
        shot = shots[spot]
        hands = {"rightArm": shot, "leftArm": mirror(cocked)} if right else {"leftArm": mirror(shot), "rightArm": cocked}
        return p(stance, hands, body={"yaw": 18 * turn, "bend": 4}, head={"yaw": -12 * turn})
    beats = [(0, "linear", SP), (2, "outsine", p(stance, arms(right=cocked, left=mirror(cocked)), body={"bend": 3}))]
    spots = ("chest", "stomach", "shoulder", "chest", "stomach", "chest", "shoulder", "stomach")
    for k, tick in enumerate(range(4, 19, 2)):
        beats.append((tick, "outexpo", jab(k % 2 == 0, spots[k])))
    beats += [
        (20, "outsine", p(stance, arms(right=arm(34, 0, 12, -104), left=mirror(arm(-40, 0, 6, -60))), body={"yaw": -24, "bend": 2},
                          head={"yaw": 16})),
        (22, "outexpo", p(stance, arms(right=arm(-100, -6, 22, 0), left=mirror(cocked)), body={"yaw": 30, "bend": 7}, head={"yaw": -18})),
        (24, "outback", p(stance, arms(right=arm(-102, -6, 22, 0), left=mirror(cocked)), body={"yaw": 32, "bend": 8}, head={"yaw": -19})),
        (28, "inoutsine", SP),
    ]
    write(s + "spotted", 28, beats, "Six Powers: Spotted Finger Pistol, finger pistols with both hands faster than the eye, each at another "
          "spot, and a last one driven in with the whole arm.")
    # Moon Walk as a passive (sixpowers/Geppo): the jump pressed again in the air, a stamp straight down against the air itself. Gathered
    # with the stamping knee drawn up and both arms swung down and back, then the leg driven straight down while the other knee is driven
    # up and both arms are swung up overhead for the lift, the chin up; then a balanced float, the arms out to the sides, held until the
    # feet land. Alternating legs.
    up_arm = arm(-172, 0, -26, 8)
    low_arm = arm(40, 0, 12, -18)
    mw_gather = p(arms(right=low_arm, left=mirror(low_arm)), rightLeg=leg(-70, 3, 100), leftLeg=leg(-20, -3, 40),
                  body={"pitch": -10, "y": 0.02}, head={"pitch": 8})
    mw_stamp = p(arms(right=up_arm, left=mirror(up_arm)), rightLeg=leg(6, 3, 0), leftLeg=leg(-92, -3, 110), body={"pitch": 6, "y": 0.1},
                 head={"pitch": -12})
    top_arm = arm(-178, 0, -22, 6)
    mw_follow = p(arms(right=top_arm, left=mirror(top_arm)), rightLeg=leg(12, 3, 10), leftLeg=leg(-84, -3, 106), body={"pitch": 4, "y": 0.08},
                  head={"pitch": -10})
    out_a = arm(-30, 0, 48, -20)
    out_b = arm(-22, 0, 54, -16)
    mw_float = [p(arms(right=out_a, left=mirror(out_a)), rightLeg=leg(14, 3, 34), leftLeg=leg(-50, -3, 76), body={"pitch": -4, "y": 0.04},
                  head={"pitch": 2}),
                p(arms(right=out_b, left=mirror(out_b)), rightLeg=leg(20, 3, 40), leftLeg=leg(-40, -3, 66), body={"pitch": -2, "y": 0.04})]
    for name, flip in (("geppo", False), ("geppo_l", True)):
        air_step(s + name, flip, mw_gather, mw_stamp, mw_follow, mw_float,
                 "Six Powers: Moon Walk, a stamp off the air itself in mid-flight, both arms swung up for the lift.")
    # Paper Art (Kami-e): the body as light as a sheet of paper, carried away by the very wind of each blow: both hands kept behind the
    # back, it sways to one side, arches back, sways to the other, folds forward, every time the feet staying where they are (a sway is
    # the body rolled over the legs rolled back, so the feet stay flat)
    both = {"rightArm": BACK_HAND, "leftArm": mirror(BACK_HAND)}
    limp = p(SP, both, squat(0.04, 6), body={"y": -0.04}, head={"pitch": 4})

    def sway(roll, bend, shift):
        legs_back = squat(0.05, 6)
        legs_back["rightLeg"]["roll"] -= roll
        legs_back["leftLeg"]["roll"] -= roll
        return p(limp, legs_back, body={"roll": roll, "bend": bend, "x": shift, "y": -0.05}, head={"roll": -roll * 0.5, "pitch": -bend * 0.4})
    paper = [(0, "linear", SP), (3, "outsine", limp), (7, "inoutsine", sway(14, 4, 0.08)), (12, "inoutsine", sway(0, -30, 0.0)),
             (17, "inoutsine", sway(-14, 4, -0.08)), (22, "inoutsine", sway(0, 32, 0.0)), (27, "inoutsine", sway(16, -12, 0.09)),
             (32, "inoutsine", sway(-16, 12, -0.09)), (36, "inoutsine", limp), (40, "inoutsine", SP)]
    write(s + "paper", 40, paper, "Six Powers: Paper Art, the body as light as paper, swaying, arching and folding away on the wind of every blow.")
    # Six King Gun (Rokuogan): the feet set wide and low, both fists drawn back to the hips; closing in, the fists brought together in
    # front of the chest and pressed against them, knuckles side by side; then the whole body's force let go through both at once, a
    # jolt that runs through the body, and the shock goes out of the fists (StyleShow.special)
    gather = p(SP, squat(0.12, 14), arms(right=arm(30, 0, 12, -100), left=mirror(arm(30, 0, 12, -100))), body={"y": -0.12, "yaw": 0},
               head={"pitch": 4})
    together = arm(-74, -24, -20, -10)
    pressed = p(SP, squat(0.14, 14), arms(right=together, left=mirror(together)), body={"y": -0.14, "bend": 6, "yaw": 0}, head={"pitch": 2})
    let_go = p(pressed, arms(right=arm(-78, -24, -20, -4), left=mirror(arm(-78, -24, -20, -4))), body={"bend": 10, "y": -0.15})
    write(s + "king", 24, [(0, "linear", SP), (4, "inoutsine", gather), (7, "insine", p(gather, squat(0.16, 14), body={"y": -0.16, "bend": 4})),
                           (10, "outsine", p(pressed, body={"bend": 3})), (13, "insine", pressed), (14, "outexpo", let_go),
                           (16, "outsine", p(let_go, body={"bend": 7})), (18, "inoutsine", let_go),
                           (21, "inoutsine", p(SP, squat(0.04, 6), body={"y": -0.04})), (24, "inoutsine", SP)],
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

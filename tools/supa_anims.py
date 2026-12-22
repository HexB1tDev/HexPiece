#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The Supa Supa no Mi's animations: a body whose forearms are blades, moving like a dancer with two swords and no hilts.

Writes src/main/resources/assets/hexhaki/player_animation/supa_<move>.json and their keyframes for client/npc/SupaPoses (StylePoser samples
them: the trails behind the blades' edges are drawn from where the clip puts them, supa/SupaRig). Every swing leads with the edge: the arm
blade stands out of the outer side of the forearm, so the arm blades cut backhanded, out of a coil across the chest; the finger blades hook
down from the back of the hand, so they rake from above or haul up from below. The claw combination is one movement in four clips: each
starts where the one before it is when it is cut short ({CHAIN} ticks in). No clip keys a head or a leg but the skating, whose whole subject
is the legs; Spar Break and the combination's last blow turn the whole body.

Usage: python3 tools/supa_anims.py
"""
import json
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from gura_anims import ANIM_DIR, ARMS, REST, tremble  # noqa: E402
from style_anims import PARTS, WRITTEN, arm, java_poses, leg, mirror, mirror_pose, p, spine  # noqa: E402

BODY = ("yaw", "roll", "bend")
LEGS = ("rightLeg", "leftLeg")
SKATING = ("supa_skate", "supa_stride")
# the claw combination: a blow every so many ticks (server/SupaMoves.CLAW_EVERY)
CHAIN = 6


def save(name, duration, beats, description, parts=ARMS, stop_extra=3):
    """As tools/gura_anims.write_parts; a beat's fourth item gives single channels an easing of their own ({(part, channel): easing}): a
    whole turn is taken back to 0 by a constant key while the arms move on."""
    assert "head" not in parts and (name in SKATING or not set(parts) & set(LEGS)), name
    moves = []
    for beat in beats:
        tick, easing, q = beat[:3]
        own = beat[3] if len(beat) > 3 else {}
        q = spine(q)
        for part in parts:
            values = q.get(part, {})
            for channel in PARTS[part]:
                if part == "body" and channel not in BODY and not (name in SKATING and channel == "y"):
                    continue
                moves.append({"tick": tick, "easing": own.get((part, channel), easing),
                              part: {channel: round(float(values.get(channel, 0.0)), 3)}})
    moves.sort(key=lambda m: m["tick"])
    WRITTEN[name] = {"version": 3, "name": name, "author": "HexPiece 7.0.1", "description": description,
                     "emote": {"beginTick": 0, "endTick": duration, "stopTick": duration + stop_extra, "isLoop": False, "returnTick": 0,
                               "degrees": True, "easeBeforeKeyframe": True, "moves": moves}}
    with open(os.path.join(ANIM_DIR, name + ".json"), "w", encoding="utf-8") as handle:
        json.dump(WRITTEN[name], handle, indent=1)
        handle.write("\n")


def both(a, **body):
    return p(rightArm=a, leftArm=mirror(a), body=body)


# ---------------------------------------------------------------------------------------------------------- LMB: Spar Claw

RAKE_UP = p(rightArm=arm(-134, 18, 20, -46), leftArm=arm(18, 0, -20, -36), body={"yaw": -24, "bend": -4})
RAKE_DOWN = p(rightArm=arm(-34, -38, 0, -14), leftArm=arm(26, 0, -28, -46), body={"yaw": 30, "bend": 15})


def claws():
    save("supa_claw_1", 14, [
        (0, "linear", REST),
        (1, "linear", RAKE_UP),
        (4, "outcubic", RAKE_DOWN),
        (CHAIN, "linear", p(RAKE_DOWN, body={"yaw": 32})),
        (14, "inoutsine", REST),
    ], "Supa Supa: Spar Claw, the first blow: the right hand's blades raked down across.")
    left_up = mirror_pose(RAKE_UP)
    left_down = mirror_pose(RAKE_DOWN)
    save("supa_claw_2", 14, [
        (0, "linear", p(RAKE_DOWN, body={"yaw": 32})),
        (1, "linear", p(left_up, rightArm=arm(-10, -10, 8, -40), body={"yaw": 20})),
        (4, "outcubic", left_down),
        (CHAIN, "linear", p(left_down, body={"yaw": -32})),
        (14, "inoutsine", REST),
    ], "Supa Supa: Spar Claw, the second blow: the left hand's, back the other way.")
    low = both(arm(34, 0, 24, -34), yaw=0, bend=20)
    high = both(arm(-138, -22, 4, -20), yaw=0, bend=-12)
    save("supa_claw_3", 14, [
        (0, "linear", p(left_down, body={"yaw": -32})),
        (1, "linear", low),
        (4, "outcubic", high),
        (CHAIN, "linear", p(high, rightArm={"pitch": -142}, leftArm={"pitch": -142})),
        (14, "inoutsine", REST),
    ], "Supa Supa: Spar Claw, the third blow: both hands hauled up from below.")
    hug = both(arm(-72, -44, 0, -84), yaw=-34, bend=12)
    wide = both(arm(-14, 0, 88, -4), yaw=360, bend=4)
    save("supa_claw_4", 18, [
        (0, "linear", p(high, rightArm={"pitch": -142}, leftArm={"pitch": -142})),
        (1, "linear", hug),
        (3, "linear", p(wide, body={"yaw": 215})),
        (7, "outcubic", wide),
        (8, "linear", p(wide, body={"yaw": 0}), {("body", "yaw"): "constant"}),
        (18, "inoutsine", REST),
    ], "Supa Supa: Spar Claw, the last blow: the whole body turned once round, both hands' blades out level.")


# ------------------------------------------------------------------------------------------------------ RMB: Flying Slash

COIL = p(rightArm=arm(-74, -64, 0, -76), leftArm=arm(22, 0, -22, -40), body={"yaw": 34, "bend": 8})
CUT = p(rightArm=arm(-90, 52, 8, -4), leftArm=arm(30, 0, -34, -30), body={"yaw": -26, "bend": 4})
DEEP = p(rightArm=arm(-70, -60, 0, -80), leftArm=arm(-52, 30, -10, -88), body={"yaw": 42, "bend": 16})


def slashes():
    beats = [
        (0, "linear", REST),
        (1, "linear", COIL),
        (4, "outcubic", CUT),
        (7, "outsine", p(CUT, rightArm={"yaw": 58}, body={"yaw": -30})),
        (14, "inoutsine", REST),
    ]
    save("supa_slash_r", 14, beats, "Supa Supa: a flying slash off the right arm's blade, backhanded out of the chest.")
    save("supa_slash_l", 14, [(t, e, mirror_pose(q)) for t, e, q in beats],
         "Supa Supa: a flying slash off the left arm's blade, backhanded out of the chest.")
    held = [(0, "linear", REST), (5, "outcubic", DEEP)]
    held += tremble(DEEP, 9, 141, 4, lambda b, s: p(b, rightArm={"yaw": -60 + 1.2 * s}, body={"bend": 16 + 0.8 * s}))
    save("supa_draw", 141, held, "Supa Supa: a flying slash held: coiled round the blade while it grows.")
    full = p(rightArm=arm(-94, 66, 12, 0), leftArm=arm(36, 0, -52, -18), body={"yaw": -42, "bend": 2})
    save("supa_release", 18, [
        (0, "constant", DEEP),
        (1, "insine", p(DEEP, body={"yaw": 48})),
        (4, "outcubic", full),
        (9, "outsine", p(full, rightArm={"yaw": 72}, body={"yaw": -46})),
        (18, "inoutsine", REST),
    ], "Supa Supa: the held slash let go: the whole body uncoiled behind the blade.")


# --------------------------------------------------------------------------------------------------------- Z: Atomic Spar

def atomic_spar():
    cross = p(both(arm(-84, -34, 40, -74), yaw=0, bend=10), leftArm=mirror(arm(-74, -28, 40, -70)))
    tight = p(both(arm(-86, -42, 50, -82), yaw=0, bend=17), leftArm=mirror(arm(-74, -36, 50, -78)))
    rip = both(arm(-52, 54, 26, -4), yaw=0, bend=-10)
    save("supa_spar", 20, [
        (0, "linear", REST),
        (3, "outback", cross),
        (4, "insine", tight),
        (7, "outcubic", rip),
        (11, "outsine", p(rip, rightArm={"yaw": 60}, leftArm={"yaw": -60}, body={"bend": -12})),
        (20, "inoutsine", REST),
    ], "Supa Supa: Atomic Spar: the arm blades crossed before the face and ripped apart.")


# ------------------------------------------------------------------------------------------------------- X: Spiral Hollow

DRILLING = both(arm(-94, -16, 2, -4), yaw=0, bend=36)


def spiral_hollow():
    back = both(arm(38, 0, 16, -104), yaw=0, bend=8)
    save("supa_drill", 40, [
        (0, "linear", REST),
        (3, "outsine", back),
        (5, "outexpo", DRILLING),
        (40, "constant", DRILLING),
    ], "Supa Supa: Spiral Hollow: both drills drawn back, then driven ahead of the body.")
    thrust = p(rightArm=arm(-96, 6, 0, 0), leftArm=arm(40, 0, -22, -100), body={"yaw": 34, "bend": 22})
    save("supa_drill_end", 16, [
        (0, "constant", DRILLING),
        (1, "insine", p(DRILLING, rightArm=arm(-50, -6, 14, -70), body={"yaw": -20, "bend": 24})),
        (4, "outcubic", thrust),
        (8, "outsine", p(thrust, body={"yaw": 37})),
        (16, "inoutsine", REST),
    ], "Supa Supa: Spiral Hollow, its end: the right drill driven through and out.")


# -------------------------------------------------------------------------------------------------------- C: Atomic Spurt

SKATE_STEP = 9
# the blades under the feet stand the body up this much (blocks)
LIFT = 0.15


def skate():
    """Long skating strides: the weight on one bent leg, the other pushed out behind and to its side, the arms swung across it."""
    right = p(rightArm=arm(34, 0, 34, -24), leftArm=arm(-46, 16, -10, -44), rightLeg=leg(-26, 2, 46), leftLeg=leg(34, -28, 14),
              body={"yaw": 10, "roll": 0, "bend": 26, "y": LIFT})
    left = mirror_pose(right)
    beats = [(0, "linear", p(REST, body={"y": LIFT})), (4, "outcubic", right)]
    t = 4
    side = left
    while t + SKATE_STEP <= 40:
        t += SKATE_STEP
        beats.append((t, "inoutsine", side))
        side = right if side is left else left
    save("supa_skate", 40, beats, "Supa Supa: Atomic Spurt: skating on the blades of the feet in long strides.", ARMS + LEGS)
    # and on, from the stride the first clip ends in back to the same one: played again and again while the skates are out
    on = [(0, "constant", right)] + [(SKATE_STEP * i, "inoutsine", left if i % 2 else right) for i in range(1, 5)]
    save("supa_stride", 4 * SKATE_STEP, on, "Supa Supa: Atomic Spurt: the strides that follow.", ARMS + LEGS)


# --------------------------------------------------------------------------------------------------------------- V: Spider

def spider():
    guard = both(arm(-84, -46, 0, -88), yaw=0, bend=20)
    out = both(arm(14, 0, 40, -16), yaw=0, bend=-12)
    save("supa_spider", 18, [
        (0, "linear", REST),
        (4, "outsine", guard),
        (7, "outcubic", out),
        (11, "outsine", p(out, body={"bend": -9})),
        (18, "inoutsine", REST),
    ], "Supa Supa: Spider: drawn in, then opened out as the body turns to steel.")
    curl = both(arm(-60, -50, 0, -104), yaw=0, bend=34)
    burst = both(arm(-28, 0, 92, 0), yaw=0, bend=-16)
    save("supa_burst", 18, [
        (0, "linear", REST),
        (3, "outsine", curl),
        (6, "outcubic", burst),
        (10, "outsine", p(burst, body={"bend": -12})),
        (18, "inoutsine", REST),
    ], "Supa Supa: Spider let out: curled up, then thrown wide as the steel gives back every blow it took.")


# ----------------------------------------------------------------------------------------------------- B: Sparkling Daisy

SHEATHED = p(rightArm=arm(-46, -66, 0, -62), leftArm=arm(36, 0, -20, -20), body={"yaw": 38, "bend": 32})


def daisy():
    save("supa_daisy", 40, [
        (0, "linear", REST),
        (3, "outcubic", SHEATHED),
        (40, "constant", SHEATHED),
    ], "Supa Supa: Sparkling Daisy: running low, the blade held across the body.")
    through = p(rightArm=arm(-84, 62, 14, 0), leftArm=arm(48, 0, -40, -8), body={"yaw": -34, "bend": 26})
    save("supa_daisy_cut", 26, [
        (0, "constant", SHEATHED),
        (3, "outcubic", through),
        (13, "outsine", p(through, rightArm=arm(-62, 60, 26, -4), body={"yaw": -30, "bend": 18})),
        (16, "outsine", p(through, rightArm=arm(-30, 30, 26, -10), body={"yaw": -18, "bend": 8})),
        (26, "inoutsine", REST),
    ], "Supa Supa: Sparkling Daisy, the cut: past them, the back turned, still, then the blade let fall.")


# --------------------------------------------------------------------------------------------------------- N: Spar Break

# the whirl: it starts, ends (server/SupaMoves.BREAK_FROM, BREAK_TICKS), and how many turns it makes
WHIRL = (4, 30, 6)


def spar_break():
    coil = both(arm(-70, -48, 0, -86), yaw=-58, bend=16)
    # the turn is to the left: the right arm sweeps forward and the left one back, so each is laid out with its own edge leading
    level = p(rightArm=arm(84, -86, 0, -4), leftArm=arm(-86, -88, 0, -4), body={"yaw": 0, "bend": 4})
    start, end, turns = WHIRL
    beats = [(0, "linear", REST), (start, "outsine", coil)]
    # slow, fast, slow again: the turn's own easing is in the keys, so the edges' trails close into rings
    whole = turns * 360.0
    steps = 13
    for i in range(1, steps + 1):
        s = i / steps
        turned = s * s * (3 - 2 * s) * 0.35 + s * 0.65
        tilt = 6 if i % 4 < 2 else -6
        beats.append((start + (end - start) * i / steps, "linear", p(level, body={"yaw": -58 + (whole + 58) * turned, "roll": 0},
                                                                    rightArm={"roll": tilt}, leftArm={"roll": tilt})))
    done = p(level, body={"yaw": 0, "bend": -10})
    beats.append((end + 1, "linear", done, {("body", "yaw"): "constant"}))
    beats.append((end + 5, "outsine", p(done, body={"bend": -8})))
    beats.append((end + 12, "inoutsine", REST))
    save("supa_break", end + 12, [(round(t), *rest) for t, *rest in beats],
         "Supa Supa: Spar Break: the whole body whirled round, the arm blades out level, and stopped dead.")


def main():
    claws()
    slashes()
    atomic_spar()
    spiral_hollow()
    skate()
    spider()
    daisy()
    spar_break()
    names = sorted(n for n in WRITTEN if n.startswith("supa_"))
    java_poses(names, "SupaPoses", "tools/supa_anims.py", "the Supa fruit's animations' keyframes, for the trails behind its blades")
    print(f"wrote {len(names)} Supa animations and their poses")


if __name__ == "__main__":
    main()

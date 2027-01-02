# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The stolen tremor's clips (the Yami Yami no Mi awakened): written by tools/yami_anims.py with the darkness's own, yami_quake_<move>.json.

The right hand is the darkness's, the left one the quake's: the right drags in, the left breaks. Every beat lands on the tick
server/TremorMoves lands it (yami/TremorClock). Every blow is struck with the whole body: the feet set for whoever stands still (on the move
the legs are the walk's, style/WalkLegs), the head left to look where it looks. In the sky, and in the scenes, the clip has the head as well.
"""
import json
import math
import os

import style_rig  # noqa: E402
from anim_hand import spine  # noqa: E402
from gura_anims import ARMS, REST, tremble  # noqa: E402
from style_anims import OUT, PARTS, WRITTEN, arm, leg, mirror, p, rest, squat  # noqa: E402

LIMBS = ARMS + ("rightLeg", "leftLeg")
FLYING = LIMBS + ("head",)
SOLE = style_rig.lowest(REST)


def feet(front, back, apart=7.0, right=True):
    """The feet set: one leg out before him, its knee bent over it, the other straight behind him; {right}: which is before."""
    a = leg(-front, apart if right else -apart, front * 1.05)
    b = leg(back, -apart if right else apart, back * 0.35)
    return {"rightLeg": a if right else b, "leftLeg": b if right else a}


# the left fist drawn back behind the shoulder, the right hand out before it
# The bubble is closed round the left fist and nothing else: wherever there is one the arm is held well out from him, all but straight, so
# that the glass never reaches his head, his body or his elbow (test YamiTests.bubbled measures it on every tick).
BACK_ARM = arm(34, 0, -50, -46)
HIGH_ARM = arm(16, 0, -124, -16) # (turned up past the side of him, never up before his face)
COCKED = p(feet(30, 26), rightArm=arm(-62, -14, 10, -40), leftArm=BACK_ARM, body={"yaw": 38, "bend": -3, "pitch": 3})
# the open palm before the chest, turned up; and shut
PALM = p(squat(0.03, 6), rightArm=arm(-8, 0, 12, -22), leftArm=arm(-62, -2, -40, -34), body={"yaw": -6, "bend": 2})
CLENCHED = p(squat(0.06, 9), rightArm=arm(-14, 0, 16, -40), leftArm=arm(-52, 0, -46, -40), body={"yaw": 4, "bend": 4})
DRIVEN = p(feet(46, 38, 6, False), rightArm=arm(6, 0, 24, -74), leftArm=arm(-92, -6, 0, 0), body={"yaw": -40, "bend": 9, "pitch": -7})
# somebody held up off the ground by the neck, at the arm's length
HELD = p(rightArm=arm(-121, 4, 0, 0), leftArm=arm(10, 0, -9, -14), body={"yaw": 16, "bend": -2})


def write_parts(name, length, beats, text, parts, back=None):
    """A scene's clip, which has the head as well: {parts} alone are keyed."""
    moves = []
    for tick, easing, q in beats:
        q = spine(q)
        for part in parts:
            for channel in PARTS[part]:
                moves.append({"tick": tick, "easing": easing, part: {channel: round(float(q.get(part, {}).get(channel, 0.0)), 3)}})
    moves.sort(key=lambda m: m["tick"])
    data = {"version": 3, "name": name, "author": "HexPiece 2.9.0", "description": text,
            "emote": {"beginTick": 0, "endTick": length, "stopTick": length + 3, "isLoop": back is not None, "returnTick": back or 0, "degrees": True, "easeBeforeKeyframe": True, "moves": moves}}
    WRITTEN[name] = data
    with open(os.path.join(OUT, name + ".json"), "w", encoding="utf-8") as handle:
        json.dump(data, handle, indent=1)
        handle.write("\n")


def sole(q, side):
    """How high the lowest corner of a foot is."""
    return min(style_rig.limb(q, side, dx, 1.0, dz, True)[1] for dx in (-2.0, 2.0) for dz in (-2.0, 2.0))


def planted(q):
    """Both feet on the ground: the leg behind him swung from the hip until its foot is as low as the one before him."""
    q = p(REST, q)
    front, back = sorted(("rightLeg", "leftLeg"), key=lambda side: q[side]["pitch"])
    if q[back]["pitch"] - q[front]["pitch"] > 15.0:
        share = q[back]["bend"] / q[back]["pitch"] if q[back]["pitch"] > 1.0 else 0.0
        floor = sole(q, front)
        pitch = min((a * 0.5 for a in range(0, 141)), key=lambda a: abs(sole(p(q, {back: {"pitch": a, "bend": a * share}}), back) - floor))
        q = p(q, {back: {"pitch": pitch, "bend": pitch * share}})
    return rest(q, SOLE)


def struck(name, length, beats, text, parts=LIMBS, stands=True, lifts=()):
    """A blow's clip, its legs in it: at every beat he {stands} with both feet on the ground, but for the ticks of {lifts}, where one is off it."""
    write_parts("yami_" + name, length, [(t, e, p(REST, q) if not stands else rest(p(REST, q), SOLE) if t in lifts else planted(q)) for t, e, q in beats], "Yami Yami: " + text, parts)


def shaking(base, first, last, step, much):
    left = base["leftArm"]
    return tremble(base, first, last, step, lambda b, s: p(b, leftArm={"pitch": left["pitch"] + 1.5 * much * s, "roll": left["roll"] + 1.8 * much * s}, body={"roll": 0.7 * much * s}))


def main(write):
    struck("quake_jab", 14, [
        (0, "linear", CLENCHED), (1, "outsine", p(feet(18, 20), rightArm=arm(-30, 0, 10, -60), leftArm=arm(30, 0, -48, -46), body={"yaw": 26, "bend": -3, "pitch": 3})),
        (3, "outexpo", p(DRIVEN, feet(40, 34, 5, False), body={"yaw": -34, "bend": 6})), (7, "outsine", p(DRIVEN, feet(36, 32, 5, False), leftArm={"pitch": -88, "bend": -4}, body={"yaw": -30, "bend": 5})),
        (14, "inoutsine", REST),
    ], "Black Quake: the left fist through the air.")
    # the open palm brought up before him, shut on the quake, and the fist drawn back with it, sinking into it
    deep = p(COCKED, feet(42, 32, 8), body={"yaw": 44, "bend": -6, "pitch": 5})
    beats = [(0, "linear", REST), (4, "outexpo", PALM), (7, "linear", p(PALM, leftArm={"pitch": -66})), (9, "outexpo", CLENCHED), (11, "linear", p(CLENCHED, body={"roll": 1.2})), (16, "outcubic", COCKED)]
    beats += shaking(COCKED, 18, 60, 3, 0.5) + shaking(deep, 66, 150, 3, 1.1)
    struck("quake_charge", 152, beats, "Black Quake: the palm shut on the quake, and the fist drawn back with it.")
    lunge = p(DRIVEN, feet(56, 44, 6, False))
    struck("quake_blow", 28, [
        (0, "constant", deep), (1, "insine", p(deep, feet(34, 36, 9), body={"yaw": 54, "bend": -9, "pitch": 8})),
        (3, "outexpo", p(lunge, body={"yaw": -46, "bend": 12, "pitch": -12})), (4, "linear", p(lunge, body={"yaw": -52, "bend": 15, "pitch": -14, "roll": 1.5})),
        (6, "linear", p(lunge, body={"yaw": -48, "bend": 13, "pitch": -12, "roll": -1.2})), (14, "outsine", p(lunge, leftArm={"pitch": -90, "bend": -2}, body={"yaw": -44, "bend": 10, "pitch": -9})),
        (28, "inoutsine", REST),
    ], "Black Quake: the blow.")
    # the fist behind the head, the elbow high, all of him on the back foot; the front one stamped down, and the whole back thrown in behind it
    wound = p(leftLeg=leg(16, -14, 46), rightLeg=leg(-34, 12, 20), rightArm=arm(-64, 0, 30, -22), leftArm=HIGH_ARM, body={"yaw": 42, "bend": -12, "pitch": 9})
    struck("quake_wind", 72, [
        (0, "linear", REST), (3, "outsine", p(squat(0.10, 9), rightArm=arm(-20, 0, 16, -30), leftArm=arm(14, 0, -58, -30), body={"yaw": 16, "bend": 8, "pitch": -3})), (8, "outback", wound),
    ] + tremble(wound, 11, 70, 3, lambda b, s: p(b, leftArm={"pitch": 16 + 1.8 * s, "roll": -124 + 1.8 * s}, body={"roll": 1.1 * s, "bend": -12 - 0.6 * s})), "Earthrender: the left fist drawn back behind the head.")
    thrown = p(rightLeg=leg(-66, 9, 74), leftLeg=leg(46, -12, 10), rightArm=arm(44, 0, 36, -40), leftArm=arm(-46, 0, -34, 0), body={"yaw": -30, "bend": 30, "pitch": -12})
    struck("quake_rend", 38, [
        (0, "constant", wound), (1, "insine", p(wound, rightLeg=leg(-78, 10, 88), leftLeg=leg(10, -10, 30), body={"yaw": 50, "bend": -18, "pitch": 13})), (4, "inexpo", thrown),
        (5, "linear", p(thrown, body={"yaw": -36, "bend": 36, "roll": 2})), (7, "linear", p(thrown, body={"yaw": -33, "bend": 33, "roll": -1.6})), (9, "linear", p(thrown, body={"yaw": -34, "bend": 34, "roll": 0.8})),
        (22, "outsine", p(thrown, leftArm={"pitch": -44}, rightArm=arm(30, 0, 30, -40), body={"yaw": -30, "bend": 28, "pitch": -10})), (38, "inoutsine", REST),
    ], "Earthrender: the fist thrown down past the hip.", lifts=(1,))
    # the darkness in the right hand hauls them in, the left fist is drawn back for them
    braced = feet(24, 24, 9)
    hauling = p(feet(14, 36, 10), rightArm=arm(-88, -6, 6, -6), leftArm=arm(20, 0, -46, -46), body={"yaw": 30, "bend": -4, "pitch": 6})
    shut = p(braced, rightArm=arm(-88, 0, 2, -34), leftArm=arm(28, 0, -48, -46), body={"yaw": 24, "bend": -2})
    gripped = p(HELD, feet(20, 20, 9), leftArm=BACK_ARM, body={"yaw": 22, "bend": -4})
    struck("quake_haul", 64, [
        (0, "linear", REST), (2, "outexpo", p(feet(34, 24, 7), rightArm=arm(-94, 2, 0, 0), leftArm=arm(8, 0, -36, -44), body={"yaw": 20, "bend": 5, "pitch": -5})), (6, "insine", hauling), (9, "outexpo", shut), (15, "outback", gripped),
    ] + tremble(gripped, 18, 63, 3, lambda b, s: p(b, rightArm={"pitch": -121 + 0.8 * s}, leftArm={"pitch": 34 + 1.4 * s, "roll": -50 + 1.6 * s}, body={"roll": 0.9 * s})),
           "Void Breaker: taken by the neck in the one hand, the other drawn back.")
    # taken up again on the ground while it is held: the fist is shut on it already
    struck("quake_brace", 152, [(0, "constant", CLENCHED), (6, "outcubic", COCKED)] + shaking(COCKED, 9, 42, 3, 0.5) + shaking(deep, 48, 150, 3, 1.1),
           "Black Quake: the ground under him again, the fist drawn back.")
    horizon()
    in_the_sky()
    worlds_end()
    ruin()
    theft()
    idle()
    # both hands up before the chest, the dark on the right one, the quake on the left: what he owns now
    write("quake_shown", 40, [(0, "linear", REST), (10, "outback", SHOWN), (40, "linear", SHOWN)], "both hands, and what is in them.")


# the open hand flung up and shut on the air; and hauling at it, the elbow giving, all of him hung back from it
TAKEN = p(feet(30, 26, 8, False), rightArm=arm(28, 0, 30, -62), leftArm=arm(-166, 0, 24, -2), body={"yaw": -14, "bend": -7, "pitch": -3, "roll": -3})
HAULING = p(leftLeg=leg(-40, -11, 50), rightLeg=leg(26, 11, 34), rightArm=arm(-30, 0, 38, -50), leftArm=arm(-160, 0, 34, -20), body={"yaw": 8, "bend": -17, "pitch": 9, "roll": 6})


def gripping(base, first, last, step, much):
    """The fist held still by the sky and everything beneath it straining, harder and harder."""
    left = base["leftArm"]
    out = []
    for n, t in enumerate(range(first, last + 1, step)):
        s, more = (1 if n % 2 else -1), much * (0.5 + 0.5 * (t - first) / max(1, last - first))
        out.append((t, "inoutsine", p(base, leftArm={"pitch": left["pitch"] + 1.4 * s * more, "roll": left["roll"] + 1.5 * s * more, "bend": left["bend"] - 1.6 * s * more},
                                      rightArm={"roll": base["rightArm"]["roll"] + 1.5 * s * more}, body={"roll": base["body"].get("roll", 0.0) + 1.1 * s * more, "bend": base["body"]["bend"] - 1.0 * s * more})))
    return out


def horizon():
    """Horizon Breaker: a fold of the sky taken hold of high overhead, hauled at, and ripped down past the hip with the whole body under it."""
    struck("quake_seize", 72, [
        (0, "linear", REST), (3, "outsine", p(squat(0.13, 9), rightArm=arm(-24, 0, 16, -34), leftArm=arm(20, 0, -34, -34), body={"yaw": 20, "bend": 12, "pitch": -4})),
        (7, "outexpo", p(TAKEN, leftArm={"pitch": -172, "roll": 18, "bend": 0}, body={"yaw": -20, "bend": -3})), (10, "outsine", TAKEN)] + gripping(TAKEN, 12, 18, 3, 0.5)
           + [(36, "inoutsine", HAULING)] + gripping(HAULING, 39, 70, 3, 1.3), "Horizon Breaker: the left hand takes hold of the air, and hauls at it.")
    ripped = p(rightLeg=leg(-74, 11, 86), leftLeg=leg(44, -13, 14), rightArm=arm(-58, 0, 46, -34), leftArm=arm(18, 0, -36, -8), body={"yaw": 36, "bend": 40, "pitch": -8, "roll": -5})
    struck("quake_tear", 36, [
        (0, "constant", HAULING), (1, "insine", p(HAULING, rightLeg=leg(10, 9, 12), leftLeg=leg(-22, -9, 24), leftArm=arm(-170, 0, 26, -2), body={"yaw": -18, "bend": -18, "pitch": 7})), (4, "inexpo", ripped),
        (5, "linear", p(ripped, body={"yaw": 42, "bend": 46, "roll": -8})), (7, "linear", p(ripped, body={"yaw": 38, "bend": 42, "roll": -3})), (9, "linear", p(ripped, body={"yaw": 40, "bend": 44, "roll": -6})),
        (21, "outsine", p(ripped, leftArm={"pitch": 15}, rightArm=arm(-44, 0, 38, -34), body={"yaw": 32, "bend": 34, "pitch": -6, "roll": -3})), (36, "inoutsine", REST),
    ], "Horizon Breaker: the sky ripped down.", lifts=(1,))


# with nothing under him: curled up round it, hanging there, the blow's own legs, and falling
CURLED = {"rightLeg": leg(-118, 12, 122), "leftLeg": leg(-88, -12, 118)}
HUNG = {"rightLeg": leg(-110, 10, 114), "leftLeg": leg(20, -9, 96)}
LEAPT = {"rightLeg": leg(54, 8, 26), "leftLeg": leg(-106, -8, 112)}
THROWN_BACK = {"rightLeg": leg(-62, 10, 58), "leftLeg": leg(-94, -10, 88)}
FALLS = p(rightLeg=leg(-52, 6, 74), leftLeg=leg(4, -6, 36), rightArm=arm(-10, 0, 26, -20), leftArm=arm(-10, 0, -26, -20), body={"bend": 4, "pitch": -2})


def in_the_sky():
    """Black Quake and Earthrender with no ground under him: no stance, the whole body hangs from the blow and is thrown round by it."""
    coil = p(HUNG, rightArm=arm(-82, -16, 12, -14), leftArm=arm(40, 0, -56, -40), body={"yaw": 54, "bend": -9, "pitch": 9, "roll": -7})
    beats = [(0, "constant", p(CLENCHED, CURLED, body={"yaw": 8, "bend": 20, "pitch": -8})), (4, "outsine", p(CLENCHED, CURLED, body={"yaw": 4, "bend": 24, "pitch": -10})), (12, "outback", coil)]
    for n, t in enumerate(range(15, 151, 3)): # he hangs there, and the quake shakes him, more and more
        s, more, drift = (1 if n % 2 else -1), 0.35 + 1.0 * n / 45.0, math.sin(t * 0.17)
        beats.append((t, "inoutsine", p(coil, rightLeg=leg(-110 + 6 * drift, 10, 114 + 7 * drift), leftLeg=leg(20 - 6 * drift, -9, 96 - 9 * drift), rightArm={"pitch": -82 + 3 * drift},
                                        leftArm={"pitch": 40 + 1.6 * s * more, "roll": -56 + 2.0 * s * more}, body={"yaw": 54 + 8 * n / 45.0, "bend": -9 - 5 * n / 45.0, "roll": -7 + 1.2 * s * more + 2 * drift, "y": 0.05 * drift})))
    struck("quake_sky_charge", 152, beats, "Black Quake in the air: hanging there, all of him wound up behind the fist.", stands=False)

    def blow(name, at, lean, arms, text):
        """The blow from there: {lean} how far he goes over into it, and thrown back off it after."""
        hit = p(LEAPT, rightArm=arm(56, 0, 48, -34), leftArm=arms, body={"yaw": -50, "bend": 20, "pitch": lean, "roll": 4})
        off = p(THROWN_BACK, rightArm=arm(-34, 0, 54, -22), leftArm=p(hit, leftArm={"pitch": arms["pitch"] + 12})["leftArm"], body={"yaw": -26, "bend": 24, "pitch": lean * 0.4 + 8, "roll": -2})
        struck(name, 28, [
            (0, "constant", at), (1, "insine", p(at, leftLeg=leg(40, -9, 98), body={"yaw": 70, "bend": -20, "pitch": 15})), (3, "outexpo", hit), (4, "linear", p(hit, body={"yaw": -56, "bend": 24, "roll": 6})),
            (6, "linear", p(hit, body={"yaw": -52, "bend": 21, "roll": 2})), (7, "linear", p(hit, body={"yaw": -56, "bend": 25, "roll": 5})), (12, "outexpo", off), (18, "outsine", p(off, body={"bend": 18})),
            (28, "inoutsine", FALLS)], text, stands=False)
    blow("quake_sky_blow", coil, -16, arm(-92, -6, 0, 0), "Black Quake in the air: the blow.")
    blow("quake_sky_down", coil, -58, arm(-96, -6, 0, 0), "Black Quake in the air: the blow, down at whoever is beneath.")
    quick = p(LEAPT, rightArm=arm(40, 0, 36, -50), leftArm=arm(-92, -6, 0, 0), body={"yaw": -38, "bend": 12, "pitch": -12})
    struck("quake_sky_jab", 14, [
        (0, "linear", p(CLENCHED, CURLED)), (1, "outsine", p(HUNG, rightArm=arm(-30, 0, 10, -60), leftArm=arm(30, 0, -48, -46), body={"yaw": 30, "bend": -6, "pitch": 5})), (3, "outexpo", quick),
        (7, "outsine", p(quick, leftArm={"pitch": -88, "bend": -4}, body={"yaw": -32, "bend": 9})), (14, "inoutsine", FALLS)], "Black Quake in the air: the left fist through it.", stands=False)
    # Earthrender: over on his side with the fist behind the head; and thrown down past the hip, his legs going the other way
    wound = p(HUNG, rightArm=arm(-96, -8, 22, -10), leftArm=HIGH_ARM, body={"yaw": 46, "bend": -16, "pitch": 12, "roll": 9})
    struck("quake_sky_wind", 72, [(0, "linear", p(REST, CURLED, rightArm=arm(-20, 0, 16, -30), leftArm=arm(14, 0, -58, -30), body={"yaw": 16, "bend": 12})), (8, "outback", wound)]
           + tremble(wound, 11, 70, 3, lambda b, s: p(b, leftArm={"pitch": 16 + 1.8 * s, "roll": -124 + 1.8 * s}, body={"roll": 9 + 1.2 * s})), "Earthrender in the air: the fist drawn back behind the head.", stands=False)
    down = p(rightLeg=leg(40, 8, 50), leftLeg=leg(-112, -10, 118), rightArm=arm(50, 0, 50, -30), leftArm=arm(-46, 0, -34, 0), body={"yaw": -36, "bend": 34, "pitch": -28, "roll": -6})
    struck("quake_sky_rend", 38, [
        (0, "constant", wound), (1, "insine", p(wound, body={"yaw": 56, "bend": -22, "pitch": 16})), (4, "inexpo", down), (5, "linear", p(down, body={"yaw": -42, "bend": 40, "roll": -9})),
        (7, "linear", p(down, body={"yaw": -38, "bend": 36, "roll": -4})), (9, "linear", p(down, body={"yaw": -40, "bend": 38, "roll": -7})), (20, "outsine", p(down, body={"bend": 28, "pitch": -16})),
        (38, "inoutsine", FALLS)], "Earthrender in the air: the fist thrown down.", stands=False)
    # Horizon Breaker: hung from the sky by the one hand, swaying; hauled up to it, and all of him thrown down with it
    hung = p(rightLeg=leg(-30, 8, 62), leftLeg=leg(14, -7, 34), rightArm=arm(14, 0, 40, -36), leftArm=arm(-176, 0, 18, -2), body={"yaw": -12, "bend": -8, "pitch": 4, "roll": 7})
    beats = [(0, "linear", p(REST, CURLED, leftArm=arm(-20, 0, -40, -50), rightArm=arm(-20, 0, 16, -40), body={"yaw": 16, "bend": 16, "pitch": -6})), (7, "outexpo", p(hung, leftArm={"pitch": -180, "bend": 0}, body={"bend": -14}))]
    for n, t in enumerate(range(9, 70, 3)):
        s, more, sway = (1 if n % 2 else -1), 0.3 + 0.9 * n / 20.0, math.sin(t * 0.16)
        beats.append((t, "inoutsine", p(hung, rightLeg=leg(-30 - 9 * sway, 8, 62 + 8 * sway), leftLeg=leg(14 + 9 * sway, -7, 34 - 7 * sway), rightArm={"roll": 40 + 5 * sway}, leftArm={"pitch": -176 + 1.2 * s * more, "roll": 18 + 8 * n / 20.0, "bend": -2 - 14 * n / 20.0},
                                        body={"roll": 7 + 5 * sway + s * more, "bend": -8 - 5 * n / 20.0})))
    struck("quake_sky_seize", 72, beats, "Horizon Breaker in the air: hanging from the sky by one hand.", stands=False)
    drawn = p(CURLED, rightArm=arm(-40, 0, 24, -60), leftArm=arm(-168, 0, 30, -34), body={"yaw": -20, "bend": 10, "pitch": 10, "roll": 4})
    flung = p(rightLeg=leg(46, 8, 54), leftLeg=leg(-104, -11, 108), rightArm=arm(-62, 0, 56, -26), leftArm=arm(4, 0, -36, -6), body={"yaw": 38, "bend": 38, "pitch": -36, "roll": -8})
    struck("quake_sky_tear", 36, [
        (0, "constant", beats[-1][2]), (1, "insine", drawn), (4, "inexpo", flung), (5, "linear", p(flung, body={"yaw": 44, "bend": 44, "roll": -11})), (7, "linear", p(flung, body={"yaw": 40, "bend": 39, "roll": -6})),
        (9, "linear", p(flung, body={"yaw": 42, "bend": 42, "roll": -9})), (20, "outsine", p(flung, rightLeg=leg(10, 8, 60), leftLeg=leg(-70, -10, 90), body={"yaw": 26, "bend": 26, "pitch": -18})),
        (36, "inoutsine", FALLS)], "Horizon Breaker in the air: the sky ripped down, and all of him with it.", stands=False)


def worlds_end():
    """The whole scene (yami/TremorScenes): down on his knees, up like a shot, over in the air as if he weighed nothing, head first with the fist drawn
    back, the fist pressed into the sky a notch at a time until it gives, and the long drift down onto his feet; and borne down, for whoever ends
    in the air after all."""
    low = rest(p(squat(0.26, 10), rightArm=arm(24, 0, 26, -34), leftArm=arm(24, 0, -26, -34), body={"bend": 20, "pitch": -8}, head={"pitch": 2, "yaw": 0, "roll": 0}), SOLE)
    deep = rest(p(squat(0.40, 12), rightArm=arm(52, 0, 34, -18), leftArm=arm(52, 0, -34, -18), body={"bend": 32, "pitch": -12}, head={"pitch": -16, "yaw": 0, "roll": 0}), SOLE)
    shot = p(rightLeg=leg(12, 3, 10), leftLeg=leg(-70, -4, 112), rightArm=arm(-174, 0, 12, -6), leftArm=arm(26, 0, -34, -18), body={"yaw": 14, "bend": -12, "pitch": 4}, head={"pitch": -34, "yaw": 0, "roll": 0})
    # at the top: laid open, the arms out, weightless; and over, slowly
    opened = p(rightLeg=leg(-22, 8, 40), leftLeg=leg(16, -10, 46), rightArm=arm(-22, 0, 74, -22), leftArm=arm(-10, 0, -78, -22), body={"yaw": -6, "bend": -14, "pitch": 16}, head={"pitch": -22, "yaw": 0, "roll": 0})
    over = p(rightLeg=leg(-46, 9, 74), leftLeg=leg(22, -9, 60), rightArm=arm(-52, 0, 48, -26), leftArm=arm(8, 0, -66, -36), body={"yaw": 8, "bend": 4, "pitch": -44}, head={"pitch": 4, "yaw": 0, "roll": 0})
    prone = p(rightLeg=leg(-58, 9, 92), leftLeg=leg(26, -9, 52), rightArm=arm(-96, -6, 34, -20), leftArm=BACK_ARM, body={"yaw": 20, "bend": 2, "pitch": -84}, head={"pitch": -8, "yaw": 16, "roll": 0})
    still = p(prone, rightLeg=leg(-64, 9, 98), leftLeg=leg(20, -9, 58), body={"yaw": 24, "bend": 0, "pitch": -98}, head={"pitch": -4, "yaw": 18, "roll": 0})
    # head first: the open hand before him, the fist drawn back, one knee up, the other leg straight behind
    dive = p(rightLeg=leg(-74, 8, 112), leftLeg=leg(12, -5, 12), rightArm=arm(-158, -4, 10, -8), leftArm=BACK_ARM, body={"yaw": 30, "bend": -4, "pitch": -158}, head={"pitch": -30, "yaw": 20, "roll": 0})
    wound = p(dive, rightArm=arm(-146, -8, 14, -14), leftArm=arm(40, 0, -58, -40), body={"yaw": 50, "bend": -14, "pitch": -152}, head={"pitch": -26, "yaw": 34, "roll": 0})
    smite = p(rightLeg=leg(24, 7, 30), leftLeg=leg(-62, -8, 96), rightArm=arm(40, 0, 52, -30), leftArm=arm(-172, -4, 0, 0), body={"yaw": -44, "bend": 12, "pitch": -164}, head={"pitch": -24, "yaw": -30, "roll": 0})

    def drift(t, q, k=1.0):
        a = math.sin(t * 0.19) * k
        return p(q, rightLeg={"pitch": q["rightLeg"]["pitch"] + 5 * a}, leftLeg={"pitch": q["leftLeg"]["pitch"] - 5 * a}, body={"roll": 2.5 * a})

    def shakes(t, q, s, more):
        left = q["leftArm"]
        return p(drift(t, q, 0.6), leftArm={"pitch": left["pitch"] + 1.8 * s * more, "roll": left["roll"] + 2.0 * s * more}, body={"roll": 1.2 * s * more})
    beats = [(0, "linear", p(REST, LEVEL)), (5, "outsine", low), (9, "inoutsine", deep), (11, "linear", p(deep, body={"bend": 36})),
             (13, "outexpo", shot), (22, "linear", p(shot, body={"yaw": 22, "bend": -8}, leftLeg=leg(-62, -4, 104))), (38, "inoutsine", opened)]
    beats += [(45, "linear", drift(45, p(opened, body={"pitch": 4, "bend": -10}))), (54, "linear", drift(54, over)), (62, "linear", drift(62, prone)), (70, "linear", shakes(70, p(prone, body={"pitch": -91}), 1, 0.4)),
              (76, "linear", shakes(76, still, -1, 0.5)), (88, "inoutsine", dive)]
    for n, t in enumerate(range(91, 113, 3)): # the quake in the fist, harder and harder to hold
        beats.append((t, "inoutsine", shakes(t, p(dive, body={"yaw": 30 + 1.2 * n, "bend": -4 - 0.8 * n}), 1 if n % 2 else -1, 0.6 + 0.12 * n)))
    beats += [(115, "insine", wound), (116.5, "linear", p(wound, body={"yaw": 54, "bend": -17})), (118, "outexpo", smite)]
    # the fist in the air, and the air holding it: between the notches he hauls back an inch and everything on him shakes; with each he is through a bit
    # more of it, the right hand over on the left wrist from the second on, and the legs kick behind him
    braced = p(smite, rightArm=arm(-150, 34, 4, -58), body={"yaw": -30, "bend": 16}, head={"pitch": -28, "yaw": -18, "roll": 0})
    presses = [0, 10, 19, 27, 33, 37, 40]
    for i in range(6):
        held = smite if i == 0 else braced
        k = i / 5.0
        kick = p(held, rightLeg=leg(24 - 40 * k, 7, 30 + 34 * k), leftLeg=leg(-62 + 48 * k, -8, 96 - 40 * k)) if i % 2 else p(held, rightLeg=leg(24 + 10 * k, 7, 30 - 10 * k), leftLeg=leg(-62 - 20 * k, -8, 96 + 14 * k))
        driven = p(kick, body={"yaw": held["body"]["yaw"] - 5 - 10 * k, "bend": 14 + 12 * k}, leftArm={"pitch": -176})
        hauls = p(kick, body={"yaw": held["body"]["yaw"] + 6 * k, "bend": 8 - 4 * k}, leftArm={"pitch": -168, "bend": -5 - 9 * k})
        t0, t1 = 118 + presses[i], 118 + presses[i + 1]
        if i:
            beats.append((t0 + 1.5, "outexpo", driven))
        n, t = 0, t0 + 3.5
        while t < t1 - 0.4:
            f = (t - t0) / (t1 - t0)
            s = 1 if n % 2 else -1
            much = 0.7 + 1.9 * k
            q = {part: {c: v + (hauls[part][c] - v) * f for c, v in channels.items()} for part, channels in driven.items()} if i else kick
            beats.append((t, "linear", p(q, leftArm={"roll": q["leftArm"]["roll"] + 1.1 * s * much}, rightArm={"roll": q["rightArm"]["roll"] - 0.8 * s * much}, body={"roll": 0.8 * s * much, "pitch": -164 + 0.7 * s * much},
                                         head={"roll": 1.4 * s * much})))
            n, t = n + 1, t + 1.5
    # through it: thrown over by his own blow, upright again with everything flung out, and down he drifts as if he weighed nothing
    through = p(smite, rightArm=arm(66, 0, 58, -20), body={"yaw": -58, "bend": 26, "pitch": -156}, head={"pitch": -16, "yaw": -34, "roll": 0})
    flung = p(rightLeg=leg(-96, 10, 104), leftLeg=leg(-58, -10, 88), rightArm=arm(24, 0, 70, -24), leftArm=arm(-96, 0, -30, -14), body={"yaw": -30, "bend": 24, "pitch": -84}, head={"pitch": 10, "yaw": 0, "roll": 0})
    righted = p(rightLeg=leg(-44, 8, 52), leftLeg=leg(18, -8, 40), rightArm=arm(-14, 0, 82, -20), leftArm=arm(-26, 0, -84, -18), body={"yaw": -10, "bend": -10, "pitch": 12}, head={"pitch": 14, "yaw": 0, "roll": 0})
    borne = p(rightLeg=leg(-36, 6, 62), leftLeg=leg(10, -6, 24), rightArm=arm(-8, 0, 52, -26), leftArm=arm(-4, 0, -58, -22), body={"yaw": 0, "bend": -5, "pitch": 4}, head={"pitch": 24, "yaw": 0, "roll": 0})
    spread = p(rightLeg=leg(-20, 7, 44), leftLeg=leg(-8, -8, 50), rightArm=arm(2, 0, 70, -16), leftArm=arm(4, 0, -74, -14), body={"yaw": 6, "bend": -9, "pitch": 9}, head={"pitch": 18, "yaw": 0, "roll": 0})
    other = p(rightLeg=leg(8, 6, 26), leftLeg=leg(-38, -6, 64), rightArm=arm(-6, 0, 50, -24), leftArm=arm(-10, 0, -54, -28), body={"yaw": -5, "bend": -4, "pitch": 3}, head={"pitch": 26, "yaw": 0, "roll": 0})
    reach = p(rightLeg=leg(-14, 5, 20), leftLeg=leg(4, -5, 12), rightArm=arm(6, 0, 46, -22), leftArm=arm(6, 0, -50, -22), body={"yaw": 0, "bend": -2, "pitch": 2}, head={"pitch": 24, "yaw": 0, "roll": 0})
    touch = rest(p(feet(20, 16, 9), rightArm=arm(2, 0, 40, -24), leftArm=arm(2, 0, -44, -24), body={"yaw": 0, "bend": 4}, head={"pitch": 14, "yaw": 0, "roll": 0}), SOLE)
    sinks = rest(p(squat(0.13, 9), rightArm=arm(10, 0, 30, -30), leftArm=arm(10, 0, -34, -30), body={"bend": 13, "pitch": -4}, head={"pitch": 8, "yaw": 0, "roll": 0}), SOLE)
    tall = rest(p(feet(12, 12, 9), rightArm=arm(8, 0, 16, -18), leftArm=arm(8, 0, -18, -24), body={"yaw": 0, "bend": -5}, head={"pitch": -4, "yaw": 0, "roll": 0}), SOLE)

    def sways(t, q):
        a = math.sin((t - 178) * 0.085 + 0.5)
        return p(q, rightArm={"roll": q["rightArm"]["roll"] + 5 * math.sin(t * 0.13)}, leftArm={"roll": q["leftArm"]["roll"] - 5 * math.sin(t * 0.13)}, body={"roll": 4.0 * a, "pitch": q["body"]["pitch"] - 1.5 * a})
    beats += [(158, "linear", p(braced, body={"yaw": -46, "bend": 26, "pitch": -165})), (160, "outexpo", through), (166, "inoutsine", flung), (174, "inoutsine", righted), (182, "inoutsine", sways(182, righted))]
    for t, q in ((196, spread), (212, borne), (228, other), (244, spread), (260, borne), (274, other), (286, reach)):
        beats.append((t, "inoutsine", sways(t, q)))
    beats += [(297, "inoutsine", p(reach, rightLeg=leg(-8, 5, 12), leftLeg=leg(2, -5, 8))), (299, "outsine", touch), (304, "inoutsine", sinks), (312, "inoutsine", tall), (322, "inoutsine", p(REST, LEVEL))]
    struck("quake_end", 322, beats, "World's End.", FLYING, False)
    # the same drift for whoever has nothing under them but the sky, round and round
    beats = [(0, "constant", righted)]
    for t, q in ((14, spread), (30, borne), (46, other), (62, spread), (78, borne), (94, other), (110, spread)):
        beats.append((t, "inoutsine", sways(t, q)))
    struck("quake_drift", 112, beats, "The stolen tremor: drifting down out of the broken sky.", FLYING, False)
    smitten = p(rightLeg=leg(46, 7, 26), leftLeg=leg(-100, -7, 108), rightArm=arm(58, 0, 46, -30), leftArm=arm(-102, -4, 0, 0), body={"yaw": -46, "bend": 24, "pitch": -34}, head={"pitch": -6, "yaw": 30, "roll": 0})
    # back upright, the arms out from his sides, one knee a little up: he comes down as if he weighed nothing
    borne = p(rightLeg=leg(-36, 6, 62), leftLeg=leg(10, -6, 24), rightArm=arm(-8, 0, 44, -26), leftArm=arm(-4, 0, -50, -22), body={"yaw": 0, "bend": -5, "pitch": 4}, head={"pitch": 26, "yaw": 0, "roll": 0})
    beats = [(0, "constant", smitten), (7, "inoutsine", p(borne, rightLeg=leg(-10, 6, 40), leftLeg=leg(-20, -6, 50), body={"yaw": -16, "bend": 6, "pitch": -12})), (16, "inoutsine", borne)]
    for n, t in enumerate(range(28, 109, 10)):
        s = 1 if n % 2 else -1
        beats.append((t, "inoutsine", p(borne, rightLeg=leg(-36 + 5 * s, 6, 62 - 6 * s), leftLeg=leg(10 - 4 * s, -6, 24 + 5 * s), rightArm={"roll": 44 + 5 * s}, leftArm={"roll": -50 - 5 * s}, body={"roll": 2.0 * s, "pitch": 4 - s})))
    struck("quake_borne", 112, beats, "The stolen tremor: borne down out of the air.", FLYING, False)
    down = p(rightLeg=leg(-74, 8, 104), leftLeg=leg(-22, -12, 88), rightArm=arm(-22, 0, 28, -18), leftArm=arm(-46, 0, -14, -10), body={"bend": 26, "pitch": -10, "yaw": -14})
    struck("quake_land", 20, [(0, "constant", p(squat(0.06, 6), rightArm=borne["rightArm"], leftArm=borne["leftArm"])), (3, "outexpo", down), (7, "outsine", p(down, body={"bend": 22})), (20, "inoutsine", REST)],
           "The stolen tremor: the ground under him again.")


SHOWN = p(rightArm=arm(-42, 30, 36, -48), leftArm=mirror(arm(-42, 30, 36, -48)), body={"bend": -4})
WHOLE = ARMS + ("head",)
# the head held level with the body as it is: a scene's clip has the head too
LEVEL = p(REST, head={"pitch": 0, "yaw": 0, "roll": 0})


def ruin():
    """The full charge's own scene (yami/TremorScenes): pressed in the fist, the eyes up, the blow, and the air that holds it."""
    low = p(COCKED, feet(40, 30, 9), leftArm=arm(-50, 0, -52, -42), body={"yaw": 46, "bend": 6, "pitch": -3}, head={"pitch": 10, "yaw": 34, "roll": 0})
    up = p(feet(26, 24, 10), rightArm=arm(-6, 0, 26, -38), leftArm=BACK_ARM, body={"yaw": 30, "bend": -1}, head={"pitch": 11, "yaw": 30, "roll": -3})
    drawn = p(COCKED, leftLeg=leg(20, -14, 52), rightLeg=leg(-52, 10, 58), leftArm=arm(42, 0, -62, -40), rightArm=arm(-78, -14, 4, -20), body={"yaw": 62, "bend": -14, "pitch": 10}, head={"pitch": 0, "yaw": 46, "roll": 0})
    through = p(DRIVEN, feet(62, 46, 7, False), rightArm=arm(34, 0, 34, -60), body={"yaw": -50, "bend": 14, "pitch": -13}, head={"pitch": -2, "yaw": -32, "roll": 0})

    def tight(b, s):
        left = b["leftArm"]
        return p(b, leftArm={"pitch": left["pitch"] + 1.8 * s, "roll": left["roll"] + 2.0 * s}, body={"roll": 1.0 * s})
    beats = [
        (0, "linear", p(COCKED, body={"yaw": 42, "bend": -5}, head={"pitch": 0, "yaw": 24, "roll": 0})), (4, "outsine", low),
    ] + tremble(low, 6, 18, 2, tight) + [(19, "constant", up)] + tremble(up, 21, 35, 2, tight) + [
        (39, "insine", drawn), (42, "outexpo", through),
    ] + tremble(p(through, body={"bend": 15}), 44, 56, 2, lambda b, s: p(b, leftArm={"roll": 0.9 * s}, body={"roll": 0.5 * s})) + [
        (58, "outexpo", p(through, leftArm=arm(-88, -10, 0, 0), body={"yaw": -62, "bend": 20, "pitch": -15}, head={"pitch": -4, "yaw": -40, "roll": 0})),
        (84, "outsine", p(through, leftArm=arm(-84, -6, -4, -6), body={"yaw": -46, "bend": 11, "pitch": -9}, head={"pitch": 0, "yaw": -30, "roll": 0})), (104, "inoutsine", LEVEL),
    ]
    struck("quake_ruin", 104, beats, "Black Quake: the full charge.", FLYING)
    # the same blow with nothing under him
    hangs = []
    for t, ease, q in beats:
        drift = math.sin(t * 0.17)
        legs = {"rightLeg": leg(-110 + 6 * drift, 10, 114 + 7 * drift), "leftLeg": leg(20 - 6 * drift, -9, 96 - 9 * drift)} if t < 39 else LEAPT if 42 <= t < 100 else FALLS if t >= 100 else HUNG
        hangs.append((t, ease, p(q, rightLeg=legs["rightLeg"], leftLeg=legs["leftLeg"])))
    struck("quake_sky_ruin", 104, hangs, "Black Quake in the air: the full charge.", FLYING, False)


def laughing(base, first, last, far=1.0):
    """The head back, the shoulders going with it."""
    beats = []
    for n, t in enumerate(range(first, last + 1, 3)):
        s = 1 if n % 2 == 0 else -1
        right = base["rightArm"]
        left = base["leftArm"]
        beats.append((t, "inoutsine", p(base, rightArm={"pitch": right["pitch"] - 2.5 * s * far}, leftArm={"pitch": left["pitch"] - 2.5 * s * far},
                                        body={"bend": base["body"].get("bend", 0) - 3.0 * s * far}, head={"pitch": base["head"]["pitch"] - 3.5 * s * far})))
    return beats


def theft():
    """The thief's whole scene, and the robbed one's (yami/TremorScenes)."""
    crouched = p(rightArm=arm(10, 0, 18, -20), leftArm=arm(10, 0, -18, -20), body={"bend": 14}, head={"pitch": 16, "yaw": 0, "roll": 0})
    stare = p(rightArm=arm(4, 0, 10, -14), leftArm=arm(4, 0, -10, -14), body={"bend": 0}, head={"pitch": 8, "yaw": 0, "roll": 0})
    low = p(rightArm=arm(16, -20, 34, -58), leftArm=arm(-10, 0, -20, -30), body={"yaw": -34, "bend": 8}, head={"pitch": 6, "yaw": -26, "roll": 0})
    over = p(rightArm=arm(-128, 18, 20, -8), leftArm=arm(-112, -14, -22, -14), body={"yaw": 22, "bend": -6}, head={"pitch": -14, "yaw": 14, "roll": 0})
    wide = p(rightArm=arm(-6, 0, 78, -34), leftArm=mirror(arm(-6, 0, 78, -34)), body={"bend": -4}, head={"pitch": 14, "yaw": 0, "roll": 0})
    proud = p(wide, rightArm=arm(-10, 0, 92, -30), leftArm=mirror(arm(-10, 0, 92, -30)), body={"bend": -7}, head={"pitch": -2, "yaw": 0, "roll": 0})
    done = p(rightArm=arm(6, 0, 12, -18), leftArm=arm(6, 0, -12, -18), body={"bend": -2}, head={"pitch": 4, "yaw": 0, "roll": 0})
    back = p(proud, body={"bend": -13}, head={"pitch": -24, "yaw": 0, "roll": 0})
    write_parts("yami_theft", 226, [
        (0, "constant", crouched), (11, "outsine", stare), (15, "insine", low), (20, "inexpo", p(over, body={"yaw": -6})), (24, "outexpo", over),
        (38, "inoutsine", p(rightArm=arm(-70, 0, 20, -40), leftArm=arm(-70, 0, -20, -40), body={"bend": 8}, head={"pitch": 10, "yaw": 0, "roll": 0})),
        (118, "linear", p(rightArm=arm(-20, 0, 10, -70), leftArm=arm(-20, 0, -10, -70), body={"bend": 16}, head={"pitch": 26, "yaw": 0, "roll": 0})),
        (128, "outexpo", wide), (140, "inoutsine", proud), (143, "outsine", back),
    ] + laughing(back, 146, 185) + [
        (188, "inoutsine", proud), (194, "inoutsine", done), (214, "inoutsine", p(done, head={"pitch": 2, "yaw": 0, "roll": 0})), (226, "inoutsine", LEVEL),
    ], "Yami Yami: the theft: the cloth over the two of them, and what comes out from under it.", WHOLE)
    limp = p(rightArm=arm(-6, 0, 3, -6), leftArm=arm(-5, 0, -3, -8), rightLeg=leg(2, 2, 6), leftLeg=leg(-2, -2, 5), body={"bend": 13}, head={"pitch": 38, "yaw": 6, "roll": 7})

    def sway(s):
        return p(limp, rightArm={"pitch": -6 + 2 * s, "roll": 3 + s}, leftArm={"pitch": -5 - 2 * s, "roll": -3 + s}, body={"roll": 1.2 * s})
    beats = [(0, "constant", p(limp, body={"bend": 6}, head={"pitch": 16, "yaw": 0, "roll": 0})), (9, "inoutsine", limp)]
    beats += [(t, "inoutsine", sway(1 if n % 2 else -1)) for n, t in enumerate(range(20, 189, 12))]
    write_parts("yami_robbed", 226, beats + [
        (196, "insine", p(limp, rightLeg=leg(-10, 2, 30), leftLeg=leg(-16, -2, 42), body={"bend": 20, "y": -0.1}, head={"pitch": 46, "yaw": 10, "roll": 12})), (226, "linear", p(limp, body={"bend": 20})),
    ], "Yami Yami: the theft: dead on their feet.", WHOLE + ("rightLeg", "leftLeg"))


def idle():
    """Both hands up, each looked at in its turn, closed and opened again; and the laugh."""
    calm = p(SHOWN, head={"pitch": 6, "yaw": 0, "roll": 0})
    right = p(SHOWN, rightArm=arm(-54, 32, 30, -52), leftArm=mirror(arm(-36, 30, 38, -46)), body={"bend": -2, "yaw": 5}, head={"pitch": 17, "yaw": 33, "roll": -4})
    left = p(SHOWN, leftArm=mirror(arm(-54, 32, 30, -52)), rightArm=arm(-36, 30, 38, -46), body={"bend": -2, "yaw": -5}, head={"pitch": 17, "yaw": -33, "roll": 4})
    back = p(SHOWN, rightArm=arm(-44, 28, 46, -46), leftArm=mirror(arm(-44, 28, 46, -46)), body={"bend": -10}, head={"pitch": -20, "yaw": 0, "roll": 0})
    beats = [(0, "linear", LEVEL), (12, "outback", calm), (24, "inoutsine", p(calm, body={"bend": -3})),
             (34, "inoutsine", right), (46, "inoutsine", p(right, rightArm={"pitch": -58, "bend": -56})), (58, "inoutsine", right),
             (70, "inoutsine", left), (82, "inoutsine", p(left, leftArm={"pitch": -58, "bend": -56})), (94, "inoutsine", left), (106, "inoutsine", calm), (110, "outsine", back)]
    beats += laughing(back, 113, 146, 0.8) + [(154, "inoutsine", calm), (168, "inoutsine", p(calm, body={"bend": -3})), (180, "inoutsine", calm)]
    write_parts("yami_quake_idle", 180, beats, "Yami Yami: at rest: both hands, and what is in them.", WHOLE, back=12)

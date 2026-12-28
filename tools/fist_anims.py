#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""Kingbreaker's clips and those of two fists meeting (fist/KingRules, fist/MeetRules).

- fist_hold: M held: wound up like a pitcher: the elbow drawn back at the shoulder's height, the fist cocked beside the ear, the left arm out
  ahead at the target, the chest opened; it sinks further back as it fills and shakes harder;
- fist_tap: M tapped: a short wind-up and a straight right on tick 5 (KingRules.TAP_AT);
- fist_throw: M let go of: out of the hold, the straight right on tick 3 (KingRules.HELD_AT), driven through;
- fist_gather: the meeting's first act: the leap back, landing low, a breath drawn in with the fist swung round to the ear, the coil;
- fist_dash: the charge: the whole body leaning into it, the left arm pumping with the legs, the fist dragged along behind;
- fist_swing: the charge's last SWING ticks: off the ground in the last stride, the fist over the shoulder and into the other one;
- fist_press: the two fists against each other: thrown back by the shock, then both leaning in, shoving again and again, the left fist
  shaking at the hip; the right fist never leaves the middle between them (held(): the arm is solved for it at every beat);
- fist_give: the bar at the other side: the arm buckling at the elbow, the body driven back;
- fist_win: the winner's fist driven through, his weight behind it, held, let down.
In the charge the body leans from the feet up, as a sprinter's does, never at the waist. The legs are the game's own throughout: fist/MeetRules
gives them their stride and, while the fists hold, a wide stance, which the body sinks into (SUNK).
The body's own bend stays within a few degrees; no leg, no head is keyed (tools/gura_anims.write_parts).

Writes src/main/resources/assets/hexhaki/player_animation/fist_<name>.json and their keyframes for client/npc/KingPoses (StylePoser samples
them: the force on the fist is drawn where the posed fist is, client/FirstPersonLight.fist).
Usage: python3 tools/fist_anims.py      (then judge: tools/anim_preview.py, tools/dev/moves.sh KingShots)
"""
import math
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import anim  # noqa: E402
from gura_anims import ANIM_DIR, ARMS, REST, write_parts  # noqa: E402
from style_anims import WRITTEN, arm, java_poses, p  # noqa: E402

FULL = 30
TAP_AT = 5
HELD_AT = 3
# fist/MeetRules: GATHER, SWING, BREAKS, and the ticks of one whole stride (two steps) at its pace
GATHER = 26
SWING = 7
BREAKS = 16
STRIDE = 6.5
# the body in a wide stance: how far its feet would hang over the ground (blocks)
SUNK = -0.10
WHOLE = ("x", "y", "z", "pitch", "yaw", "roll", "bend")

DRAWN = p(rightArm=arm(-19, 42, 86, -67), leftArm=arm(-80, 14, -6, -14), body={"yaw": -36, "bend": -4})
# full: the shoulder turned further away, the fist a hand's breadth further back
FULLY = p(rightArm=arm(-17, 39, 91, -62), leftArm=arm(-84, 22, -6, -6), body={"yaw": -46, "bend": -7})
STRIKE = p(rightArm=arm(-93, 5, 3, 0), leftArm=arm(22, 0, -16, -62), body={"yaw": 34, "bend": 3})
# the fist coming past the cheek, the shoulder brought round
PAST = p(rightArm=arm(-18, 10, 78, -112), leftArm=arm(-46, 10, -12, -56), body={"yaw": -8, "bend": 0})
# the middle between the two, where a right fist meets a right fist: to the right, up, ahead of the feet (blocks)
MIDDLE = (0.02, 1.27, 0.709)
# the fist dragged behind, through the charge
DRAGGED = arm(60, -4, 20, -22)


def between(a, b, k):
    """The pose {k} (0 to 1) of the way from {a} to {b} (the same parts and channels in both)."""
    return {part: {c: v + (b[part][c] - v) * k for c, v in values.items()} for part, values in a.items()}


def shaken(base, start, end, every, grows, to=None, by=1):
    """{base} trembling from {start} to {end}, harder the further {grows}(tick) says (0 to 1); on the way to {to} until {by}."""
    beats = []
    sign = 1
    for t in range(start, end + 1, every):
        k = grows(t)
        q = base if to is None else between(base, to, min(1.0, (t - start) / max(1, by - start)))
        a = q["rightArm"]
        beats.append((t, "inoutsine", p(q, rightArm={"roll": a["roll"] + 2.4 * k * sign, "bend": a["bend"] - 2.5 * k * sign},
                                        body={"roll": 1.1 * k * sign})))
        sign = -sign
    return beats


def hold():
    wind = p(rightArm=arm(-22, 22, 44, -74), leftArm=arm(-44, 4, -8, -30), body={"yaw": -16, "bend": 0})
    beats = [(0, "linear", REST), (3, "insine", wind), (7, "outback", DRAWN)]
    beats += shaken(DRAWN, 9, 119, 2, lambda t: 0.25 + 0.75 * min(1.0, t / FULL), FULLY, FULL)
    write_parts("fist_hold", 120, beats, "Kingbreaker held: the fist cocked beside the ear, the other arm out ahead, sinking back and shaking as it fills.", ARMS)


def tap():
    wind = p(rightArm=arm(34, -10, 20, -94), leftArm=arm(-58, -10, -10, -18), body={"yaw": -26, "bend": -2})
    write_parts("fist_tap", 17, [
        (0, "linear", REST),
        (3, "outsine", wind),
        (TAP_AT, "outexpo", STRIKE),
        (8, "outback", p(STRIKE, rightArm={"pitch": -96}, body={"yaw": 37})),
        (17, "inoutsine", REST),
    ], "Kingbreaker tapped: a short wind-up and a straight right.", ARMS)


def throw():
    write_parts("fist_throw", 22, [
        (0, "constant", FULLY),
        (1, "insine", p(FULLY, rightArm={"bend": -70}, body={"yaw": -49})),
        (2, "outsine", PAST),
        (HELD_AT, "outexpo", STRIKE),
        (6, "outback", p(STRIKE, rightArm={"pitch": -98}, body={"yaw": 42, "bend": 5})),
        (12, "linear", p(STRIKE, rightArm={"pitch": -97}, body={"yaw": 41, "bend": 5})),
        (22, "inoutsine", REST),
    ], "Kingbreaker let go of: out of the hold, a straight right driven through.", ARMS)


def gather():
    air = p(rightArm=arm(-46, 20, 52, -58), leftArm=arm(-58, -10, -46, -46), body={"yaw": -4, "bend": 2, "pitch": -7})
    low = p(rightArm=arm(40, -4, 26, -26), leftArm=arm(-52, 12, -14, -34), body={"yaw": -20, "bend": 5, "pitch": -9, "y": SUNK})
    # the breath: the chest thrown open, the fist on its way round behind the shoulder
    breath = p(rightArm=arm(4, 30, 104, -34), leftArm=arm(-30, -14, -58, -30), body={"yaw": -30, "bend": -9, "pitch": 5, "y": SUNK * 0.6})
    aimed = p(FULLY, leftArm=arm(-60, 16, -8, -10), body={"yaw": -44, "bend": -4, "pitch": 3, "y": SUNK})
    coiled = p(FULLY, rightArm={"yaw": 42, "roll": 94}, leftArm=arm(-44, 20, -10, -34), body={"yaw": -56, "bend": -6, "pitch": 7, "y": SUNK})
    beats = [(0, "linear", REST), (2, "outsine", p(REST, body={"y": -0.06, "pitch": -5, "bend": 3})), (5, "outsine", air), (9, "insine", low),
             (10, "outsine", p(low, body={"y": SUNK * 1.3, "bend": 7})), (14, "inoutsine", breath), (17, "outback", aimed)]
    beats += shaken(aimed, 18, GATHER - 2, 1, lambda t: 0.4 + 0.8 * (t - 18) / (GATHER - 20), coiled, GATHER - 3)
    beats += shaken(coiled, GATHER - 1, GATHER + 14, 1, lambda t: 1.2)
    write_parts("fist_gather", GATHER + 14, beats, "Two fists about to meet: the leap back, a breath, the fist wound up behind the ear.", ARMS, body=WHOLE)


def charging(t):
    """The body {t} ticks into the charge; at 0 the right leg is behind and pushes off."""
    turn = 2 * math.pi * t / STRIDE
    c, off = math.cos(turn), min(1.0, t / 2.0)
    lean = -20 + 3 * min(1.0, max(0.0, t - 2) / 3.0)
    left = arm(-36 + 64 * c, 8 - 6 * c, -9, -80 + 14 * c)
    right = dict(DRAGGED, pitch=DRAGGED["pitch"] + 5 * math.cos(turn + 0.7), roll=DRAGGED["roll"] + 3 * math.sin(turn), bend=DRAGGED["bend"] + 3 * math.sin(2.7 * t))
    run = p(rightArm=right, leftArm=left, body={"yaw": -17 + 9 * c, "roll": 3.0 * math.sin(turn), "pitch": lean, "bend": 3, "y": 0.075 * abs(math.sin(turn))})
    push = p(rightArm=arm(18, 6, 48, -50), leftArm=arm(-20, 14, -10, -60), body={"yaw": -40, "bend": 0, "pitch": -6, "y": SUNK * 0.5, "roll": 0})
    return between(push, run, off)


def dash():
    beats = [(t, "constant" if t == 0 else "linear", charging(t)) for t in range(0, 34)]
    write_parts("fist_dash", 33, beats, "Two fists about to meet: the charge, the body leaning into it, the fist dragged along behind.", ARMS, body=WHOLE)


def swing():
    from_run = p(rightArm=DRAGGED, leftArm=arm(-64, 10, -9, -80), body={"yaw": -24, "roll": 0, "pitch": -16, "bend": 2, "y": 0.02})
    rising = p(rightArm=arm(8, 26, 78, -58), leftArm=arm(-92, 12, -6, -26), body={"yaw": -40, "roll": 3, "pitch": -7, "bend": -4, "y": 0.13})
    wound = p(FULLY, rightArm={"yaw": 42, "roll": 96}, leftArm=arm(-90, 22, -2, -6), body={"yaw": -54, "roll": 4, "pitch": -2, "bend": -8, "y": 0.18})
    past = p(PAST, leftArm=arm(-40, 8, -16, -66), body={"yaw": -6, "roll": 0, "pitch": -10, "bend": 0, "y": 0.10})
    hit = held(p(leftArm=arm(30, 0, -18, -88), body={"yaw": 38, "roll": -2, "pitch": -13, "bend": 4, "y": SUNK}), -2)
    write_parts("fist_swing", SWING + 7, [
        (0, "constant", from_run),
        (2, "outsine", rising),
        (4, "outsine", wound),
        (SWING - 1, "insine", past),
        (SWING, "outexpo", hit),
        (SWING + 7, "linear", hit),
    ], "Two fists about to meet: the charge's last stride, the fist over the shoulder and into the other one.", ARMS, body=WHOLE)


def leaning(pitch, yaw, elbow, more=0.0):
    """Against the other's fist: the lean, the shoulder's turn, the elbow, a shudder."""
    return held(p(leftArm=arm(30 + 2 * more, 0, -20 - more, -96 + 4 * more), body={"yaw": yaw, "roll": 0.9 * more, "pitch": pitch, "bend": 2, "y": SUNK}), elbow)


def press():
    beats = [(0, "constant", leaning(-13, 38, -3)), (2, "outexpo", leaning(1, 18, -52, 2)), (6, "outsine", leaning(-13, 32, -8, -1))]
    # a shove every second or so: drawn in, then driven at the other with the whole back
    shoves = [18, 37, 60, 78, 101, 121, 146, 163, 186, 209, 227, 250, 270]
    for t in range(8, 300):
        near = min(((t - s) for s in shoves if t >= s - 5), default=99, key=lambda k: abs(k))
        drawn = max(0.0, 1.0 - abs(near + 1.5) / 3.5) if near < 1 else 0.0
        driven = max(0.0, 1.0 - near / 9.0) if near >= 1 else 0.0
        shudder = (1 if t % 2 else -1) * (0.55 + 0.75 * driven + 0.4 * drawn)
        beats.append((t, "linear", leaning(-10 + 6 * drawn - 7 * driven, 28 - 10 * drawn + 9 * driven, -14 - 26 * drawn + 10 * driven + shudder, shudder)))
    write_parts("fist_press", 299, beats, "Two fists against each other: thrown back by the shock, leaning in, shoving again and again.", ARMS, body=WHOLE)


def give():
    write_parts("fist_give", 40, [
        (0, "constant", leaning(-10, 28, -14)),
        (3, "outsine", leaning(-3, 20, -44, 2)),
        (6, "inoutsine", leaning(-8, 25, -26, -2)),
        (10, "insine", leaning(0, 16, -58, 2)),
        (13, "insine", leaning(5, 8, -76, -2)),
        (BREAKS, "insine", p(rightArm=arm(-62, 10, 8, -84), leftArm=arm(-18, 0, -40, -40), body={"yaw": 0, "bend": -5, "pitch": 9, "y": SUNK * 0.5})),
        (BREAKS + 3, "outexpo", p(rightArm=arm(-46, 40, 58, -20), leftArm=arm(-46, -40, -58, -20), body={"yaw": -6, "bend": -8, "pitch": 12, "y": 0})),
        (40, "inoutsine", REST),
    ], "Two fists against each other: the arm giving way.", ARMS, body=WHOLE)


def win():
    through = p(STRIKE, rightArm={"pitch": -111, "yaw": 16}, leftArm=arm(44, 0, -26, -58), body={"yaw": 46, "roll": -3, "pitch": -17, "bend": 5, "y": SUNK})
    write_parts("fist_win", 48, [
        (0, "constant", leaning(-10, 28, -14)),
        (4, "outsine", leaning(-14, 34, -6, 1)),
        (7, "inoutsine", leaning(-9, 27, -20, -1)),
        (BREAKS - 4, "insine", leaning(-2, 12, -62)),
        (BREAKS - 2, "insine", leaning(-6, 13, -66, 2)),
        (BREAKS, "outexpo", through),
        (BREAKS + 3, "outsine", p(through, rightArm={"pitch": -114}, body={"yaw": 50, "pitch": -19})),
        (BREAKS + 13, "linear", p(through, rightArm={"pitch": -112}, body={"yaw": 48, "pitch": -18})),
        # let down: straight again, the fist sinking to the side, one breath
        (BREAKS + 21, "inoutsine", p(rightArm=arm(-16, 0, 10, -34), leftArm=arm(6, 0, -10, -26), body={"yaw": 8, "roll": 0, "pitch": 2, "bend": -4, "y": 0})),
        (48, "inoutsine", REST),
    ], "Two fists against each other: the winner's driven through, the whole weight behind it.", ARMS, body=WHOLE)


def exact(q):
    """Where the right fist's end is, from the feet: {to the right, up, ahead} (blocks)."""
    full = {part: {c: 0.0 for c in channels} for part, channels in anim.CHANNELS.items()}
    for part, values in q.items():
        full[part].update(values)
    end = anim.skeleton(full)["rightArm"][-1]
    return tuple(v / 16 * 0.9375 for v in (-end[0], 24 - end[1], -end[2]))


def fist(q):
    return tuple(round(v, 3) for v in exact(q))


def held(q, elbow, target=MIDDLE):
    """
    {q} with its right fist at {target}, the elbow bent {elbow}: the shoulder's pitch and yaw and how far back the body stands, found by
    Newton's steps. A body that leans in harder stands further back, so the arm stays long.
    """
    v = [-88.0, 3.0, 0.0]

    def made(at):
        return p(q, rightArm=arm(at[0], at[1], 0.0, elbow), body={"z": at[2]})

    def off(at):
        return [a - b for a, b in zip(exact(made(at)), target)]

    for _ in range(30):
        e = off(v)
        if max(abs(k) for k in e) < 0.0004:
            return made(v)
        steps = (0.25, 0.25, 0.01)
        m = [[0.0] * 3 + [e[i]] for i in range(3)]
        for j in range(3):
            moved = off([v[i] + (steps[j] if i == j else 0.0) for i in range(3)])
            for i in range(3):
                m[i][j] = (moved[i] - e[i]) / steps[j]
        for i in range(3):
            best = max(range(i, 3), key=lambda k: abs(m[k][i]))
            m[i], m[best] = m[best], m[i]
            for k in range(3):
                if k != i:
                    f = m[k][i] / m[i][i]
                    m[k] = [x - f * y for x, y in zip(m[k], m[i])]
        for i in range(3):
            most = 12.0 if i < 2 else 0.2
            v[i] -= max(-most, min(most, m[i][3] / m[i][i]))
    raise SystemExit(f"the fist never reaches the middle: {q}")


def main():
    hold()
    tap()
    throw()
    gather()
    dash()
    swing()
    press()
    give()
    win()
    java_poses([n for n in WRITTEN if n.startswith("fist_")], "KingPoses", "tools/fist_anims.py", "Kingbreaker's animations' keyframes, for the force drawn on the fist")
    print("fist: held", fist(DRAWN), "thrown", fist(STRIKE), "pressed", fist(leaning(-10, 28, -14)), ANIM_DIR)


if __name__ == "__main__":
    main()

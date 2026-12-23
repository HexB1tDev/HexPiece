# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The Nika fruit's awakening (server/NikaAwakening plays it; gear/NikaWake holds the beats): the body between its death and Gear 5.

Writes src/main/resources/assets/hexhaki/player_animation/nika_<part>.json in tools/style_anims.py's conventions. Unlike an attack clip
these key every part: the body is out of its player's hands from the fall to the transformation.
<ul>
  nika_fallen (NikaWake.FALL ticks, then held): the knees give way, over backwards and flat on the back, the limbs thrown out.
  nika_wake (NikaWake.RISE ticks, then held): pulled up by the chest like rubber, whipped upright past itself and down into the
  crouch of Gear 2: the legs wide, one fist planted on the ground, the other hand on its knee.
</ul>
  nika_turn (NikaWake.BURST_CLIP ticks): Gear 5 bursting out of the body, at the end of the awakening and on its key ever after: no head
    and no leg, so its user walks, runs or jumps right through it.

Usage: python3 tools/nika_wake_anims.py
"""
import math
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import anim  # noqa: E402
import style_anims  # noqa: E402
from gura_anims import write_parts  # noqa: E402
from style_anims import arm, leg, mirror, p, rest, write  # noqa: E402

# gear/NikaWake's beats
FALL = 14
LIES = 200
RISE = 24
HELD = 60
# Gear 5's burst: the body flings itself open (NikaWake.OPEN), and the whole of it (NikaWake.BURST_CLIP)
OPEN = 3
BURST = 26

STAND = p(rightArm=arm(0, 0, 4, -4), leftArm=arm(0, 0, -4, -4), rightLeg=leg(0, 1, 2), leftLeg=leg(0, -1, 2))
# flat on the back: the limbs thrown out, one knee a little up, the face to the sky (the back on the ground, the deeper head sunk in it)
FLAT = rest(p(body={"pitch": 90}, head={"pitch": -4, "yaw": 0, "roll": 0}, rightArm=arm(-4, 0, 62, -14), leftArm=arm(-6, 0, -48, -26),
              rightLeg=leg(0, 14, 6), leftLeg=leg(-10, -12, 22)), floor=-0.12)

# the middle of each limb's end and its two halves' lengths (model units, tools/anim.py)
UPPER = {"rightArm": 4.5, "leftArm": 4.5, "rightLeg": 6.0, "leftLeg": 6.0}
LOWER = {"rightArm": 5.5, "leftArm": 5.5, "rightLeg": 6.0, "leftLeg": 6.0}


def unit(v):
    length = math.sqrt(sum(c * c for c in v)) or 1.0
    return tuple(c / length for c in v)


def cross(a, b):
    return (a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0])


def reach(q, part, target, pole):
    """{q} with {part}'s hand or foot on {target} (model units, y down with the ground at 24, -z ahead), its elbow or knee toward {pole}."""
    is_arm = part.endswith("Arm")
    q = {k: dict(v) for k, v in q.items()}
    body = {c: q.get("body", {}).get(c, 0.0) for c in anim.CHANNELS["body"]}
    whole = anim.zyx(-body["pitch"], -body["yaw"], body["roll"])
    carry = anim.mul(whole, anim.rot_x(math.radians(body["bend"]))) if is_arm else whole
    back = tuple(zip(*carry))
    aim = target
    for _ in range(8):
        full = {k: {c: q.get(k, {}).get(c, 0.0) for c in anim.CHANNELS[k]} for k in anim.PARTS}
        sk = anim.skeleton(full)
        at = sk[part + "_pivot"] if is_arm else sk["hips"][0 if part.startswith("right") else 1]
        way = tuple(aim[i] - at[i] for i in range(3))
        a, c = UPPER[part], LOWER[part]
        d = max(abs(a - c) + 0.05, min(a + c - 0.02, math.sqrt(sum(v * v for v in way))))
        way = unit(way)
        side = unit(tuple(pole[i] - way[i] * sum(pole[k] * way[k] for k in range(3)) for i in range(3)))
        cos = max(-1.0, min(1.0, (a * a + d * d - c * c) / (2 * a * d)))
        sin = math.sqrt(1 - cos * cos)
        up = tuple(way[i] * cos + side[i] * sin for i in range(3))
        low = unit(tuple(way[i] * d - up[i] * a for i in range(3)))
        dot = max(-1.0, min(1.0, sum(up[i] * low[i] for i in range(3))))
        bend = math.acos(dot)
        z = unit(tuple(low[i] - up[i] * dot for i in range(3)))
        if is_arm:
            z, bend = tuple(-v for v in z), -bend
        x = cross(up, z)
        m = anim.mul(back, tuple((x[i], up[i], z[i]) for i in range(3)))
        q[part] = {"pitch": math.degrees(math.atan2(m[2][1], m[2][2])), "yaw": math.degrees(math.asin(max(-1.0, min(1.0, -m[2][0])))),
                   "roll": math.degrees(math.atan2(m[1][0], m[0][0])), "bend": math.degrees(bend)}
        full[part] = {ch: q[part].get(ch, 0.0) for ch in anim.CHANNELS[part]}
        end = anim.skeleton(full)[part][2]
        aim = tuple(aim[i] + (target[i] - end[i]) * 0.8 for i in range(3))
    return q


def gear_two(hips, lean, hunch, face, fist=-10.5):
    """Gear 2's crouch, the hips {hips} model units off the ground: the legs wide, the right fist on the ground, the left hand on its knee."""
    q = p(body={"pitch": -lean, "bend": hunch}, head={"pitch": -face})
    full = {k: {c: q.get(k, {}).get(c, 0.0) for c in anim.CHANNELS[k]} for k in anim.PARTS}
    sk = anim.skeleton(full)
    low = (sk["hips"][0][1] + sk["hips"][1][1]) / 2
    ahead = (sk["hips"][0][2] + sk["hips"][1][2]) / 2
    q["body"]["y"] = (low - (24 - hips)) / 16.0
    q["body"]["z"] = -ahead / 16.0
    q = reach(q, "rightLeg", (-8.6, 23.2, 1.0), (-0.75, 0.0, -1.0))
    q = reach(q, "leftLeg", (8.6, 23.2, -1.5), (0.75, 0.0, -1.0))
    q = reach(q, "rightArm", (-2.6, 23.2, fist), (-1.0, 0.0, 0.5))
    knee = anim.skeleton({k: {c: q.get(k, {}).get(c, 0.0) for c in anim.CHANNELS[k]} for k in anim.PARTS})["leftLeg"][1]
    return reach(q, "leftArm", (knee[0] - 0.6, knee[1] - 2.6, knee[2] + 1.2), (1.0, -0.5, 0.6))


GEAR_TWO = gear_two(6.4, 47, 33, 62, -10.0)


def fallen():
    buckled = rest(p(body={"pitch": 6, "bend": 10}, head={"pitch": 18}, rightArm=arm(6, 0, 10, -8), leftArm=arm(4, 0, -10, -8),
                     rightLeg=leg(-30, 4, 52), leftLeg=leg(-24, -4, 44)))
    over = p(body={"pitch": 52, "y": -0.24, "bend": -6}, head={"pitch": -16}, rightArm=arm(-62, 0, 34, -10),
             leftArm=arm(-70, 0, -30, -16), rightLeg=leg(-22, 8, 26), leftLeg=leg(-30, -8, 40))
    thump = p(FLAT, body={"y": FLAT["body"]["y"] + 0.05, "pitch": 84}, rightArm=arm(-16, 0, 66, -8), leftArm=arm(-20, 0, -56, -12),
              rightLeg=leg(-10, 14, 14), leftLeg=leg(-20, -12, 34))
    return [(0, "linear", STAND), (4, "outsine", buckled), (8, "insine", over), (10, "inquad", FLAT), (12, "outsine", thump),
            (FALL, "insine", FLAT), (LIES, "linear", FLAT)]


def wake():
    chest = p(body={"pitch": 74, "y": -0.16, "bend": -46}, head={"pitch": -34}, rightArm=arm(34, 0, 40, -4), leftArm=arm(30, 0, -36, -8),
              rightLeg=leg(-6, 10, 52), leftLeg=leg(-10, -10, 58))
    pulled = p(body={"pitch": 40, "y": 0.16, "bend": -52}, head={"pitch": -38}, rightArm=arm(56, 0, 22, -4), leftArm=arm(52, 0, -22, -4),
               rightLeg=leg(22, 6, 34), leftLeg=leg(26, -6, 40))
    tall = p(body={"pitch": 2, "y": 0.46, "bend": -20}, head={"pitch": -14}, rightArm=arm(-150, 0, 24, -6), leftArm=arm(-146, 0, -24, -6),
             rightLeg=leg(8, 6, 4), leftLeg=leg(10, -6, 6))
    dropping = p(body={"pitch": -16, "y": 0.24, "bend": 14}, head={"pitch": -24}, rightArm=arm(-150, 0, 10, -30),
                 leftArm=arm(-60, 0, -40, -40), rightLeg=leg(-40, 26, 40, 10), leftLeg=leg(-40, -26, 40, -10))
    deep = gear_two(4.9, 50, 39, 62, -9.0)
    swell = gear_two(7.3, 45, 29, 60, -10.2)
    beats = [(0, "linear", FLAT), (6, "inoutsine", chest), (11, "insine", pulled), (15, "outquad", tall), (18, "insine", dropping),
             (20, "outquad", deep), (RISE, "outback", GEAR_TWO)]
    # breathing hard, the blood pumped twice through the planted legs, a beat of the song apart (NikaWake.PUMPS)
    for tick in (RISE + 8, RISE + 23):
        beats += [(tick, "inoutsine", swell), (tick + 3, "inquad", deep), (tick + 8, "outback", GEAR_TWO)]
    beats.append((RISE + HELD, "inoutsine", GEAR_TWO))
    return beats


def turn():
    """Curled up tight on itself, flung wide open past its own reach, rung out like rubber, then loose in Gear 5's stance."""
    curled = p(rightArm=arm(-62, 40, -26, -112), leftArm=mirror(arm(-62, 40, -26, -112)), body={"bend": 42})
    star = p(rightArm=arm(-152, 0, -44, 0), leftArm=mirror(arm(-152, 0, -44, 0)), body={"bend": -26})
    back = p(rightArm=arm(-118, 6, -66, -22), leftArm=mirror(arm(-118, 6, -66, -22)), body={"bend": -10, "yaw": 7})
    ring = p(rightArm=arm(-140, 0, -54, -8), leftArm=mirror(arm(-140, 0, -54, -8)), body={"bend": -20, "yaw": -6})
    drop = p(rightArm=arm(-22, 8, 52, -26), leftArm=mirror(arm(-22, 8, 52, -26)), body={"bend": 9})
    loose = p(rightArm=arm(-6, 4, 16, -14), leftArm=mirror(arm(-6, 4, 16, -14)), body={"bend": 3})
    return [(0, "linear", curled), (OPEN, "insine", p(curled, body={"bend": 48})), (OPEN + 2, "outexpo", star), (OPEN + 6, "inoutsine", back),
            (OPEN + 10, "inoutsine", ring), (OPEN + 16, "inoutsine", drop), (BURST, "outback", loose)]


def main():
    write_parts("nika_turn", BURST, turn(), "Nika: Gear 5 bursting out of the body: curled up, flung wide open, loose as rubber.",
                ("body", "torso", "rightArm", "leftArm"), 6)
    write("nika_fallen", LIES, fallen(), "Nika's awakening: the body gives way and falls flat on its back.", stop_extra=12)
    write("nika_wake", RISE + HELD, wake(), "Nika's awakening: pulled up off the ground like rubber into the crouch of Gear 2.", stop_extra=6)
    for name in style_anims.WRITTEN:
        print("wrote", name)


if __name__ == "__main__":
    main()

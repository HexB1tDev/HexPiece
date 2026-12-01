#!/usr/bin/env python3
"""3.5.5, rebuilt in 3.6.3 on the reference's moveset (the old moves and their clips are gone): the Mochi Mochi no Mi's own animations
(Charlotte Katakuri's way: a still, upright fighter whose arms do the work, the mochi stretching out of them): the straight punch from
the shoulder, one arm then the other; Grilled Mochi's pointed arm swelling, then kicking as the fist flies; Lotus Mochi Combo's fling,
hold and thrust; Mochi Muddle's arms out and the dive; Chestnut Mochi's fling up; the Anemone's point; Buzz Cut Mochi from the wheel
to the slam; the Awakening's arms pressed down.

Writes src/main/resources/assets/hexhaki/player_animation/mochi_<move>.json and client/npc/MochiPoses (StylePoser samples them). Every
strike lands on the tick server/MochiMoves lands it. No clip keys a leg, the head, nor the body's place or pitch
(tools/gura_anims.write_parts: the arms and the upper body only); no stance.

Usage: python3 tools/mochi_anims.py
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

from gura_anims import ARMS, REST, tremble, write_parts  # noqa: E402
from style_anims import WRITTEN, arm, java_poses, mirror, p  # noqa: E402

# the right arm straight out at the crosshair, the left drawn back by the hip (and the other way round)
RIGHT_OUT = p(rightArm=arm(-90, -6, 4, -2), leftArm=arm(22, 0, -16, -34), body={"yaw": 18, "bend": 4})
LEFT_OUT = p(leftArm=mirror(arm(-90, -6, 4, -2)), rightArm=mirror(arm(22, 0, -16, -34)), body={"yaw": -18, "bend": 4})


# ------------------------------------------------------------------------------------------------------ LMB: Mochi Punch

def punch():
    # the fist chambered by the ribs, then driven straight out from the shoulder (the mochi arm stretches on out of it on tick 3);
    # held a beat while the arm snaps back, then let down
    # 4.8.2 (the owner: "a slower M1 that reaches like further"): on mochi/MochiDraw's new beats: drawn back over 3 ticks, driven out
    # (the mochi arm lands on tick 7), held through its quiver, let down as the arm is hauled back in (17)
    chamber_r = p(rightArm=arm(-30, 0, 14, -96), leftArm=arm(-40, 0, -12, -60), body={"yaw": -16, "bend": 3})
    write_parts("mochi_punch_1", 17, [
        (0, "linear", REST),
        (3, "insine", chamber_r),
        (6, "outexpo", RIGHT_OUT),
        (10, "outsine", p(RIGHT_OUT, rightArm={"pitch": -86})),
        (17, "inoutsine", REST),
    ], "Mochi Mochi: Mochi Punch: the right fist driven straight out from the shoulder, the arm stretching on as mochi.", ARMS)
    chamber_l = p(leftArm=mirror(arm(-30, 0, 14, -96)), rightArm=mirror(arm(-40, 0, -12, -60)), body={"yaw": 16, "bend": 3})
    write_parts("mochi_punch_2", 17, [
        (0, "linear", REST),
        (3, "insine", chamber_l),
        (6, "outexpo", LEFT_OUT),
        (10, "outsine", p(LEFT_OUT, leftArm={"pitch": -86})),
        (17, "inoutsine", REST),
    ], "Mochi Mochi: Mochi Punch: the left fist driven straight out, the arm stretching on as mochi.", ARMS)


# ------------------------------------------------------------------------------------------------------ C: Lotus Mochi Combo

def claw():
    # 4.8.2: X, the claw: the right hand thrust down at the spot looked at (the puddle spreads), then flung up as the claw bursts out of
    # it (MochiDraw.CLAW_RISE, 8); the right arm and the body only
    down = p(rightArm=arm(-50, 0, 8, -6), body={"yaw": 10, "bend": 8})
    up = p(rightArm=arm(-150, 0, 12, -4), body={"yaw": 6, "bend": -6})
    write_parts("mochi_claw", 18, [
        (0, "linear", REST),
        (3, "outexpo", down),
        (7, "linear", down),
        (9, "outexpo", up),
        (12, "linear", up),
        (18, "inoutsine", REST),
    ], "Mochi Mochi: the claw: the hand thrust down at the spot, then flung up as the spiked claw bursts out of the ground.",
        ("body", "rightArm"))


def lotus():
    # 4.8.2 (mochi/LotusArm, the move redone: the right arm itself is the armored mochi arm, hidden and drawn): the body drives it: drawn
    # back (3), twisted into the punch as the fist lands (7), leaning back with the uppercut (15), small jolts with the blows in the air
    # (18, 23, 28), rising onto the slam (32 to 37), bent down into it as they hit the ground (41), let down (53); the left arm counters
    wind = p(rightArm=arm(-30, 0, 14, -80), leftArm=arm(-30, 0, -14, -50), body={"yaw": -18, "bend": 3})
    punch = p(rightArm=arm(-88, -4, 6, -2), leftArm=arm(24, 0, -18, -34), body={"yaw": 20, "bend": 6})
    upper = p(rightArm=arm(-140, 0, 10, -2), leftArm=arm(18, 0, -22, -30), body={"yaw": 10, "bend": -6})
    jolt_l = p(upper, body={"yaw": 4, "bend": -4})
    jolt_r = p(upper, body={"yaw": 16, "bend": -5})
    over = p(rightArm=arm(-165, 0, 10, -2), leftArm=arm(10, 0, -24, -30), body={"yaw": 6, "bend": -8})
    slam = p(rightArm=arm(-60, 0, 8, -2), leftArm=arm(30, 0, -20, -40), body={"yaw": 8, "bend": 14})
    write_parts("mochi_lotus", 53, [
        (0, "linear", REST),
        (3, "insine", wind),
        (7, "outexpo", punch),
        (15, "outsine", upper),
        (18, "outsine", jolt_l),
        (23, "outsine", jolt_r),
        (28, "outsine", jolt_l),
        (32, "inoutsine", over),
        (37, "linear", over),
        (41, "inexpo", slam),
        (45, "linear", slam),
        (53, "inoutsine", REST),
    ], "Mochi Mochi: Lotus Mochi Combo: the right arm shot out as armored mochi, the uppercut, the blows in the air and the slam driven"
       " from the body.", ARMS)

# ------------------------------------------------------------------------------------------------------ X: Mochi Muddle

def muddle():
    # 3.6.3, on the reference's beats (mochi/MochiDraw.MUDDLE_*, the splash on 28): both arms out to the sides gathering (to 22), swung
    # up and forward (24), thrown down and ahead with the body leaning into the dive (27), held low in the pool, then back up
    out = p(rightArm=arm(-10, 0, 80, -10), leftArm=mirror(arm(-10, 0, 80, -10)), body={"yaw": 0, "bend": -2})
    beats = [(0, "linear", REST), (4, "outsine", out)]
    beats += tremble(out, 8, 21, 3, lambda b, s: p(b, rightArm={"roll": 80 + 2.0 * s}, leftArm={"roll": -80 - 2.0 * s}))
    beats += [
        (24, "insine", p(rightArm=arm(-115, 0, 35, -10), leftArm=mirror(arm(-115, 0, 35, -10)), body={"yaw": 0, "bend": -6})),
        (27, "outexpo", p(rightArm=arm(-55, 0, 14, -4), leftArm=mirror(arm(-55, 0, 14, -4)), body={"yaw": 0, "bend": 24})),
        (40, "linear", p(rightArm=arm(-50, 0, 16, -6), leftArm=mirror(arm(-50, 0, 16, -6)), body={"yaw": 0, "bend": 20})),
        (50, "inoutsine", REST),
    ]
    write_parts("mochi_muddle", 50, beats, "Mochi Mochi: Mochi Muddle: the arms out gathering, then the dive down into the splash of dough.",
                ARMS)


# ------------------------------------------------------------------------------------------------------ V: Chestnut Mochi

def chestnut():
    # 3.6.3, on the reference's beats (mochi/MochiDraw.CHESTNUT_*): the right arm drawn down and back, flung straight up throwing the
    # comet of dough (4), held up while the disc forms over the head (to 12), let down
    up = p(rightArm=arm(-130, 0, 50, -6), body={"yaw": 6, "bend": -6})
    write_parts("mochi_chestnut", 22, [
        (0, "linear", REST),
        (2, "insine", p(rightArm=arm(30, 0, 10, -40), body={"yaw": 10, "bend": 4})),
        (4, "outexpo", up),
        (12, "linear", up),
        (22, "inoutsine", REST),
    ], "Mochi Mochi: Chestnut Mochi: the right arm flings a comet of dough straight up, held while the spiked disc forms overhead.",
        ("body", "torso", "rightArm"))


# ------------------------------------------------------------------------------------------------------ N: Buzz Cut Mochi

def buzz():
    # 4.8.2 (the owner: "the buzzcut mochi needed an animation as well while the thing is spinning ... just the hands like in a combat
    # ready posture, like one arm to the side and then one arm in the air spinning that thing"): from the catch on (mochi/MochiDraw.BUZZ_*;
    # the mace comes out of the right hand, MochiDraw.buzzArm): the right arm straight up in the air, the left out to the side, braced,
    # through the whole whirl (to 120); the right arm along the mace as it is raised (130) and hung (to 170), driven down with the slam
    # (173), the body bent into it; let down (193)
    ready = p(rightArm=arm(-174, 0, -10, -2), leftArm=arm(-12, 0, -78, -18), body={"bend": 6})
    raised = p(rightArm=arm(-160, 0, -8, -2), leftArm=arm(-12, 0, -70, -18), body={"bend": 2})
    slam = p(rightArm=arm(-50, 0, 8, -2), leftArm=arm(28, 0, -36, -24), body={"bend": 14})
    beats = [(0, "linear", REST), (5, "outsine", ready)]
    # braced and bobbing a little with the whirl's pull
    for t in range(20, 120, 20):
        beats.append((t, "inoutsine", p(ready, body={"bend": 6 + (2 if (t // 20) % 2 else -1)})))
    beats += [
        (120, "linear", ready),
        (130, "outsine", raised),
        (170, "linear", raised),
        (173, "inexpo", slam),
        (183, "linear", slam),
        (193, "inoutsine", REST),
    ]
    write_parts("mochi_buzz", 193, beats, "Mochi Mochi: Buzz Cut Mochi: the right arm up in the air whirling the mace out of its hand, the"
                " left out to the side, braced; raised overhead and slammed down.", ("body", "rightArm", "leftArm"))

# ------------------------------------------------------------------------------------------------------ Z: Grilled Mochi

# 3.6.3 (the owner: "C Move, should be held, the longer its held the bigger the explosion, only 1 arm should be pointed, no other part of
# the body should be animated"): the right arm alone, pointed straight out at the crosshair while the mochi swells round it
POINTED = p(rightArm=arm(-90, 0, 4, -2))


def yaki():
    # held (to MochiMoves.YAKI_MOST, 100 ticks): the arm raised to point in 4 ticks, then a fine tremble as the pressure builds; the arm
    # alone is keyed (no body, no other limb)
    beats = [(0, "linear", REST), (4, "outsine", POINTED)]
    beats += tremble(POINTED, 8, 100, 3, lambda b, s: p(b, rightArm={"pitch": -90 + 1.1 * s, "yaw": 0.7 * s}))
    write_parts("mochi_yaki_charge", 100, beats,
                "Mochi Mochi: Yaki Mochi held: the right arm pointed straight out while the mochi swells round it.", ("rightArm",))
    # let go: the arm kicks up with the fist's burst, then down
    write_parts("mochi_yaki_fire", 10, [
        (0, "constant", POINTED),
        (2, "outexpo", p(POINTED, rightArm={"pitch": -104})),
        (5, "outsine", p(POINTED, rightArm={"pitch": -94})),
        (10, "inoutsine", REST),
    ], "Mochi Mochi: Yaki Mochi let go: the pointed arm kicks as the swollen fist bursts away on its jet of fire.", ("rightArm",))


# ------------------------------------------------------------------------------------------------------ M: the Awakening

def awaken():
    # both arms flung out and down, palms to the ground as it turns to mochi round the feet, the chest up
    spread = p(rightArm=arm(-20, 0, 52, -6), leftArm=mirror(arm(-20, 0, 52, -6)), body={"bend": -10})
    pressed = p(rightArm=arm(-30, 0, 34, -4), leftArm=mirror(arm(-30, 0, 34, -4)), body={"bend": 14})
    write_parts("mochi_awaken", 18, [
        (0, "linear", REST),
        (3, "outback", spread),
        (6, "outexpo", pressed),
        (12, "outsine", p(pressed, body={"bend": 12})),
        (18, "inoutsine", REST),
    ], "Mochi Mochi: Awakening: the arms flung out and pressed down, the ground round the feet turning to mochi.", ARMS)


# ------------------------------------------------------------------------------------------------------ B: Mochi Anemone

def donuts():
    # the right arm pointed at the target, the left drawn back; a jab of the pointed fist with each giant fist (every 4 ticks from 6)
    aim = p(rightArm=arm(-90, -8, 4, -4), leftArm=arm(18, 0, -20, -36), body={"yaw": 18, "bend": 4})
    beats = [(0, "linear", REST), (4, "outsine", aim)]
    for k in range(5):
        t = 6 + 4 * k
        beats += [(t, "outexpo", p(aim, rightArm={"pitch": -94, "bend": 0}, body={"bend": 7})), (t + 2, "outsine", aim)]
    beats += [(32, "inoutsine", REST)]
    write_parts("mochi_donuts", 32, beats,
                "Mochi Mochi: Mochi Anemone: pointing at the place as Haki fists punch down out of the donuts over it, one after another.",
                ARMS)


# ------------------------------------------------------------------------------------------------------ awakened LMB: Trident Lacerations

# 3.6.4, on the reference's beats (docs/handoff/next-ai-3.6.3.md P; mochi/MochiV2.TRIDENT_*: each swing strikes on tick 3): Mogura held
# out of the right fist's front as the game holds a tool (MochiV2.mogura), so the arm's yaw sweeps it level round and its pitch lifts
# it: a thrust, a level slash from right to left, a full spin, a rising diagonal slash, a low sweep up that launches. The left arm out
# for balance; no head, no leg; the arm's roll kept near 0 (a raised arm's roll swings it into the head).
BALANCE = mirror(arm(-14, 0, 28, -18))


def trident():
    swings = [
        # 1: the thrust: chambered back and turned right, driven out and in
        [(0, "linear", REST),
         (2, "insine", p(rightArm=arm(25, 10, 2, 0), leftArm=BALANCE, body={"yaw": -25, "bend": 2})),
         (3, "outexpo", p(rightArm=arm(-12, -5, 2, 0), leftArm=BALANCE, body={"yaw": 15, "bend": 10})),
         (6, "outsine", p(rightArm=arm(-8, -5, 2, 0), leftArm=BALANCE, body={"yaw": 12, "bend": 8})),
         (10, "inoutsine", REST)],
        # 2: the level slash, right to left through the one ahead
        [(0, "linear", REST),
         (1, "insine", p(rightArm=arm(-12, 85, 2, 0), leftArm=BALANCE, body={"yaw": -30, "bend": 2})),
         (3, "outsine", p(rightArm=arm(-15, 0, 2, 0), leftArm=BALANCE, body={"yaw": 5, "bend": 6})),
         (5, "outexpo", p(rightArm=arm(-12, -75, 2, 0), leftArm=BALANCE, body={"yaw": 40, "bend": 6})),
         (10, "inoutsine", REST)],
        # 3: the spin: the whole body turned once round, Mogura out to the right sweeping level all round (the turn's last part a
        # jump from 300 to its equal -60 under a constant key, so the clip ends facing the way it began without turning back)
        [(0, "linear", REST),
         (1, "insine", p(rightArm=arm(-10, 60, 2, 0), leftArm=BALANCE, body={"yaw": 0, "bend": 4})),
         (3, "linear", p(rightArm=arm(-10, 60, 2, 0), leftArm=BALANCE, body={"yaw": 150, "bend": 4})),
         (5, "linear", p(rightArm=arm(-10, 60, 2, 0), leftArm=BALANCE, body={"yaw": 300, "bend": 4})),
         (6, "constant", p(rightArm=arm(-10, 60, 2, 0), leftArm=BALANCE, body={"yaw": -60, "bend": 4})),
         (7, "outsine", p(rightArm=arm(-10, 40, 2, 0), leftArm=BALANCE, body={"yaw": 0, "bend": 4})),
         (10, "inoutsine", REST)],
        # 4: the rising diagonal, low on the right up high to the left
        [(0, "linear", REST),
         (1, "insine", p(rightArm=arm(35, 60, 2, 0), leftArm=BALANCE, body={"yaw": -25, "bend": 6})),
         (3, "outsine", p(rightArm=arm(-40, 0, 2, 0), leftArm=BALANCE, body={"yaw": 10, "bend": 2})),
         (5, "outexpo", p(rightArm=arm(-100, -20, 2, 0), leftArm=BALANCE, body={"yaw": 30, "bend": -6})),
         (10, "inoutsine", REST)],
        # 5: the low sweep up that throws them into the sky
        [(0, "linear", REST),
         (1, "insine", p(rightArm=arm(45, 15, 2, 0), leftArm=BALANCE, body={"yaw": -15, "bend": 8})),
         (3, "outsine", p(rightArm=arm(-45, 5, 2, 0), leftArm=BALANCE, body={"yaw": 5, "bend": 0})),
         (5, "outexpo", p(rightArm=arm(-110, 0, 2, 0), leftArm=BALANCE, body={"yaw": 8, "bend": -8})),
         (10, "inoutsine", REST)],
    ]
    names = ["the thrust", "the level slash", "the spin", "the rising diagonal", "the low sweep up that launches"]
    for k, beats in enumerate(swings):
        write_parts("mochi_trident_%d" % (k + 1), 10, beats, "Mochi Mochi: awakened, Trident Lacerations: Mogura's " + names[k] + ".", ARMS)


# ------------------------------------------------------------------------------------------------------ awakened V: Power Mochi

def power():
    # 3.6.6 (the reference's Power Dough, frames 15 to 25): both arms flung out and down to the sides as the cream splashes and the
    # fireballs burst there (tick 3), held, let down; each punch a short point of the arm on that side at the one aimed at, the donut
    # beside it firing its fist (the right on tick 2)
    out = p(rightArm=arm(-30, 0, 60, -6), leftArm=mirror(arm(-30, 0, 60, -6)), body={"yaw": 0, "bend": -8})
    write_parts("mochi_power", 14, [
        (0, "linear", REST),
        (1, "insine", p(rightArm=arm(-10, 0, 20, -40), leftArm=mirror(arm(-10, 0, 20, -40)), body={"yaw": 0, "bend": 6})),
        (3, "outexpo", out),
        (9, "linear", p(out, body={"bend": -6})),
        (14, "inoutsine", REST),
    ], "Mochi Mochi: awakened, Power Mochi: the arms flung out as the burning donuts burst out at the shoulders.", ARMS)
    point_r = p(rightArm=arm(-80, 10, 4, -4), body={"yaw": 10, "bend": 3})
    write_parts("mochi_power_1", 7, [
        (0, "linear", REST), (2, "outexpo", point_r), (4, "linear", point_r), (7, "inoutsine", REST),
    ], "Mochi Mochi: awakened, Power Mochi: the right arm points as the right donut's fist fires.", ("body", "torso", "rightArm"))
    point_l = p(leftArm=mirror(arm(-80, 10, 4, -4)), body={"yaw": -10, "bend": 3})
    write_parts("mochi_power_2", 7, [
        (0, "linear", REST), (2, "outexpo", point_l), (4, "linear", point_l), (7, "inoutsine", REST),
    ], "Mochi Mochi: awakened, Power Mochi: the left arm points as the left donut's fist fires.", ("body", "torso", "leftArm"))


# ------------------------------------------------------------------------------------------------------ awakened Z: Grilled Lance

def lance():
    # 3.6.6 (the reference's Grilled Lance, frames 14 to 33): held (to MochiV2.LANCE_MOST, 60 ticks): the right arm (Mogura in its hand)
    # thrust out at the crosshair in 4 ticks, the body turned a little into it, then a tremble as the ball of mochi swells round it;
    # let go: drawn back an instant and driven out as the ball is launched
    aim = p(rightArm=arm(-88, 4, 6, -4), body={"yaw": 14, "bend": 4})
    beats = [(0, "linear", REST), (4, "outexpo", aim)]
    beats += tremble(aim, 8, 60, 3, lambda b, s: p(b, rightArm={"pitch": -88 + 1.2 * s, "yaw": 4 + 0.8 * s}))
    write_parts("mochi_lance_charge", 60, beats,
                "Mochi Mochi: awakened, Grilled Lance held: the right arm thrust out while the mochi swells into a ball round it.",
                ("body", "torso", "rightArm"))
    write_parts("mochi_lance_fire", 10, [
        (0, "constant", aim),
        (1, "outsine", p(aim, rightArm={"pitch": -74}, body={"yaw": 22})),
        (3, "outexpo", p(aim, rightArm={"pitch": -98}, body={"yaw": 4, "bend": 8})),
        (6, "outsine", p(aim, rightArm={"pitch": -92})),
        (10, "inoutsine", REST),
    ], "Mochi Mochi: awakened, Grilled Lance let go: the arm drawn back and driven out as the ball is launched.",
        ("body", "torso", "rightArm"))


# ------------------------------------------------------------------------------------------------------ awakened X: Elastic Lasso

def lasso():
    # 4.8.2 (the owner: "While swinging while holding the key, the lasso should be like above the player ... on top of the player, like
    # the arm like pointed up, and also swinging a little bit, like in the same direction that the lasso is going"): held, the right arm
    # straight up, its hand circling with the loop (mochi/MochiV2.LASSO_SPIN radians a tick: out to the right, round to the front, as
    # MochiV2.lassoWhirl turns it), up to MochiV2.LASSO_MOST (120) ticks
    import math
    spin = 0.62
    beats = [(0, "linear", REST), (4, "outsine", p(rightArm=arm(-170, 4, -18, -4), body={"yaw": 4}))]
    for t in range(6, 121, 2):
        a = t * spin
        beats.append((t, "linear", p(rightArm=arm(-170 + 8 * math.sin(a), 4, -18 - 8 * math.cos(a), -4), body={"yaw": 4})))
    write_parts("mochi_lasso_hold", 120, beats,
                "Mochi Mochi: awakened, Elastic Lasso held: the right arm straight up, its hand circling with the lasso whirled overhead.",
                ("body", "rightArm"))
    # let go: thrown forward from overhead, held out while the band flies (up to MochiV2.lassoShoot, about 12 ticks at 100 blocks),
    # then hauled back with the body leaning into it as they are yanked in
    up = p(rightArm=arm(-170, 4, -18, -4), body={"yaw": 4})
    throw = p(rightArm=arm(-82, 0, 6, -4), body={"yaw": 18, "bend": 8})
    haul = p(rightArm=arm(-40, 10, 20, -60), body={"yaw": -6, "bend": -8})
    write_parts("mochi_lasso", 30, [
        (0, "linear", up),
        (2, "outexpo", throw),
        (12, "linear", throw),
        (17, "insine", haul),
        (23, "linear", haul),
        (30, "inoutsine", REST),
    ], "Mochi Mochi: awakened, Elastic Lasso thrown: whipped forward from overhead, the one it catches hauled back in.",
        ("body", "torso", "rightArm"))


# ------------------------------------------------------------------------------------------------------ awakened C: Oblivion

def oblivion():
    # 3.6.6 (the reference's Oblivion, frames 14 to 24): a stomp, shown in the body and arms (the house never keys a leg: the legs are
    # the player's own): the body rising, the arms lifted out, then on tick 3 the weight driven down, the arms flung down and back;
    # held, then let go
    up = p(rightArm=arm(-40, 0, 40, -30), leftArm=mirror(arm(-40, 0, 40, -30)), body={"yaw": 0, "bend": -6})
    down = p(rightArm=arm(30, 0, 30, -10), leftArm=mirror(arm(30, 0, 30, -10)), body={"yaw": 0, "bend": 14})
    write_parts("mochi_oblivion", 22, [
        (0, "linear", REST),
        (2, "outsine", up),
        (3, "inexpo", down),
        (12, "linear", p(down, body={"bend": 10})),
        (22, "inoutsine", REST),
    ], "Mochi Mochi: awakened, Oblivion: the stomp that sends the surge of mochi out.", ("body", "torso", "rightArm", "leftArm"))


# ------------------------------------------------------------------------------------------------------ awakened B: Blazing Storm

def storm():
    # 3.6.6 (the reference's Blazing Storm, frames 16 to 112): the arms flung back and out as the six arms of mochi sprout (to 6), then
    # both thrust at the point aimed at, the body leaning into the barrage, a small shake with every volley (to 80); the last strike
    # (84) driven further in, held, let go after the explosion
    sprout = p(rightArm=arm(-20, 0, 70, -10), leftArm=mirror(arm(-20, 0, 70, -10)), body={"yaw": 0, "bend": -8})
    drive = p(rightArm=arm(-84, 10, 14, -4), leftArm=mirror(arm(-84, 10, 14, -4)), body={"yaw": 0, "bend": 10})
    beats = [(0, "linear", REST), (3, "outexpo", sprout), (8, "outsine", drive)]
    t = 10
    k = 0
    while t < 80:
        beats.append((t, "linear", p(drive, rightArm={"pitch": -84 + (5 if k % 2 == 0 else -3)}, leftArm={"pitch": -84 + (-3 if k % 2 == 0 else 5)},
                                      body={"bend": 10 + (2 if k % 2 == 0 else 0)})))
        t += 4
        k += 1
    last = p(drive, rightArm={"pitch": -92}, leftArm={"pitch": -92}, body={"bend": 16})
    beats += [(84, "outexpo", last), (98, "linear", last), (110, "inoutsine", REST)]
    write_parts("mochi_storm", 110, beats,
                "Mochi Mochi: awakened, Blazing Storm: the arms thrust at the point aimed at while six burning Haki arms batter it.",
                ("body", "torso", "rightArm", "leftArm"))


def main():
    punch()
    lotus()
    muddle()
    claw()
    chestnut()
    buzz()
    yaki()
    awaken()
    donuts()
    trident()
    power()
    lance()
    lasso()
    oblivion()
    storm()
    names = sorted(n for n in WRITTEN if n.startswith("mochi_"))
    java_poses(names, "MochiPoses", "tools/mochi_anims.py", "the Mochi fruit's animations' keyframes")
    print(f"wrote {len(names)} Mochi animations and their poses")


if __name__ == "__main__":
    main()

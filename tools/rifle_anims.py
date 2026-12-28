#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""4.9.4: the owner's Marine Longarm's animations (the owner: "I want this rifle added to the game with ambient / proper big rifle
holding, same as the pistol, this one however takes longer to load"), written as playerAnimator clips under player_animation/ and
played by client/gun/GunClient as gun/GunAnims names them (the "rifle_" set, GunRules.LONGARM's numbers):

  rifle_idle     standing still: at the ready in both hands, low across the body, the right fist round the wrist of its stock by the lower
                 ribs, the left under the fore-end, the muzzle ahead to the left and a little down; the breath slow (a loop)
  rifle_walk     walking: the same, rocking with the steps
  rifle_run      sprinting: drawn up across the chest in both hands, the muzzle up to the left
  rifle_spin     standing still now and then (the pistol's spin's place): brought up, the lock tipped to the eye and looked over
  rifle_draw     taken in hand: swung up from the side, the left hand meeting it
  rifle_aim_N    right click held (N the look's pitch bucket, as the pistol's): shouldered and aimed, the breath slow (a loop);
                 rifle_shot_N the shot out of it
  rifle_fire_N   M1 out of the carry: in AIM ticks the rifle is shouldered, the butt in the right shoulder, the left fist under the
                 fore-end, the barrel along the look; the shot; the kick rocks the body back and the muzzle up; it settles, held to
                 the reload (the left arm keyed: it holds the fore-end)
  rifle_reload   the rifle stood up before the body, the right fist low at the thigh, the muzzle up before the face; the left hand
                 takes a ball from the belt, carries it up before the body and presses it into the muzzle; it takes the barrel and the
                 rifle is knocked down once to seat the ball; the rifle comes half up before the chest and the left thumb draws the
                 hammer back; the rifle back into the hold

None keys a leg or the head. The rifle is held as client/gun/GunLayer holds every gun: its trigger on the right finger (gun/Gun.finger),
the grip in the palm (gun_anims.GRIP); the left hand is solved onto the rifle (sword_rig.solve_left_at through gun_anims.left_to) at
every beat it holds it. Previews: --preview <dir> (tools/sword_view.py, the owner's rifle in the hands).

Usage: python3 tools/rifle_anims.py [--preview <dir>]
"""
import functools
import math
import multiprocessing
import os
import sys

import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gun_anims as ga  # noqa: E402
import sword_rig as rig  # noqa: E402

# --- the rifle in the hands (gun/Gun.LONGARM: model px) ------------------------------------------------------------------------------
TRIGGER = np.array([0.0, -0.36, -1.92])
MUZZLE = np.array([0.0, 1.38, -30.72])
FORE = np.array([0.0, 0.3, -13.5])
BUTT = np.array([0.0, -2.1, 4.4])
HAMMER = np.array([-0.85, 2.2, -2.6])
BARREL_MID = np.array([0.0, 0.4, -17.0])
FINGER = ga.GRIP[:3, :3] @ (ga.SCALE * TRIGGER)
# where the left fist holds the fore-end shouldered (model px, its underside just ahead of the lock: the game's arms are short beside a
# 1.55 block rifle, and the left one reaches no further out): its fingertips (gun_anims.FINGERTIP) UNDER px under it, the wood in the fist
HOLD = np.array([0.0, -0.05, -4.2])
UNDER = 1.2

# --- gun/GunRules.LONGARM and gun/GunAnims (the same numbers) ----------------------------------------------------------------------
AIM = 5
RELOAD_FROM = 8
RELOAD = 56
FIRE_TICKS = AIM + RELOAD_FROM
DRAW_TICKS = 20
FIDGET_TICKS = 60
BALL_FROM = 9
BALL_AT = 22
BALL_HOME = 26
THUMP_AT = 33
COCK_AT = 46
# where the ball leaves the muzzle from the eye (blocks: ahead along the look, right, down): GunRules.LONGARM's muzzleAhead/Right/Down
EYE = np.array([0.0, 1.62, 0.0])


def gun_matrix(pose, arm="wide"):
    """Rifle model px -> E (blocks): GunLayer's chain with the Longarm's finger and trigger."""
    return rig.layer_to_entity(pose) @ rig.fist_frame(pose, "right", arm) @ rig.tr(*(FINGER + ga.item_shift(pose))) @ rig.wrist(pose) \
        @ ga.GRIP @ rig.sc(ga.SCALE) @ rig.tr(*(-TRIGGER))


def at(pose, model):
    return rig.point(gun_matrix(pose), model)


def way(pose):
    d = rig.direction(gun_matrix(pose), (0.0, 0.0, -1.0))
    return d / np.linalg.norm(d)


def top(pose):
    u = rig.direction(gun_matrix(pose), (0.0, 1.0, 0.0))
    return u / np.linalg.norm(u)


def unit(v):
    v = np.asarray(v, float)
    return v / np.linalg.norm(v)


def slid(q, held):
    """The item's move (fist px) that puts the rifle's model point held in the right fist where its trigger goes (the rifle slid through
    the fist: GunLayer applies the move before the wrist's turn)."""
    out = ga.channels(q)
    if held is None:
        out["rightItem"].update({"x": 0.0, "y": 0.0, "z": 0.0})
        return out
    it = out["rightItem"]
    w = (rig.rz(math.radians(it["roll"])) @ rig.ry(math.radians(it["yaw"])) @ rig.rx(math.radians(it["pitch"])))[:3, :3]
    move = -(w @ ga.GRIP[:3, :3] @ (ga.SCALE * (np.asarray(held, float) - TRIGGER)))
    it["x"], it["y"], it["z"] = float(move[0]), float(move[1]), float(move[2])
    return out


def solve(base, direction, up_hint=None, points=(), seed=None, keep=None, dir_weight=900.0, held=None):
    """The right arm (pitch, yaw, roll, bend) and the item's turn (pitch, yaw, roll) for which the barrel lies along direction (E), its
    top as near up_hint as it may, each (model point, E target, weight) of points met, the arm natural (sword_rig's strain); held: the
    rifle's model point in the fist (the trigger's when None)."""
    base = ga.channels(base)
    keep = keep or {}
    seed = seed or [-60.0, 0.0, 0.0, -40.0, 0.0, 0.0, 0.0]

    def pose_of(v):
        q = ga.channels(base)
        q["rightArm"] = {"pitch": v[0], "yaw": v[1], "roll": v[2], "bend": v[3]}
        q["rightItem"] = {"pitch": v[4], "yaw": v[5], "roll": v[6], "x": 0.0, "y": 0.0, "z": 0.0}
        return slid(q, held)

    def cost(v):
        q = pose_of(v)
        m = gun_matrix(q)
        d = unit(rig.direction(m, (0.0, 0.0, -1.0)))
        c = dir_weight * float(np.sum((d - direction) ** 2))
        if up_hint is not None:
            u = unit(rig.direction(m, (0.0, 1.0, 0.0)))
            c += 60.0 * float(np.sum((u - up_hint) ** 2))
        for model, target, weight in points:
            c += weight * float(np.sum((rig.point(m, model) - target) ** 2))
        for i, (value, weight) in keep.items():
            c += weight * (v[i] - value) ** 2
        # the wrist turns a held rifle little: the arm does the work
        c += 0.02 * (v[5] ** 2 + v[6] ** 2) + 0.004 * v[4] ** 2
        c += rig.strain_cost(q, "right")
        return c

    best_v, best = None, None
    seeds = [seed] + [list(np.array(seed) + np.array(dv)) for dv in ((25, 0, 0, 0, 0, 0, 0), (-25, 0, 0, 0, 0, 0, 0),
                                                                      (0, 25, 0, -25, 0, 0, 0), (0, -25, 25, 25, 0, 0, 0),
                                                                      (0, 0, -30, 0, 20, 0, 0), (0, 0, 0, 0, -30, 15, 0))]
    for s0 in seeds:
        v, c = rig._solve(cost, s0, 16.0, 6000)
        if best is None or c < best:
            best_v, best = v, c
    return pose_of(best_v), best


def hold_at(pitch=0.0):
    """Where the left fist holds the fore-end (model px) aimed at pitch: nearer the lock the steeper the aim (the arm reaches less far
    up or down)."""
    return HOLD + np.array([0.0, 0.0, 2.5 * max(0.0, min(1.0, (abs(pitch) - 20.0) / 40.0))])


def hold_left(q, seed=None, pitch=0.0):
    """The left fist under the fore-end (its fingertips UNDER px below the wood's underside, the wood in the fist)."""
    m = gun_matrix(q)
    target = rig.point(m, hold_at(pitch) + np.array([0.0, -UNDER, 0.0]))
    q2, err = ga.left_to(q, target, seed or [-60.0, 10.0, -20.0, -30.0])
    return q2, err


def hold_near(q, arm, pitch=0.0, where=None):
    """hold_left kept by the arm's own shape in the pose before (arm: its pitch, yaw, roll, bend): of all the arms that reach the wood the one
    nearest it, so an elbow never snaps from one bend to another between two beats."""
    target = rig.layer_from_entity(q, rig.point(gun_matrix(q), (hold_at(pitch) if where is None else where) + np.array([0.0, -UNDER, 0.0])))
    model = rig._Arm(q, "left", "wide")
    v = np.array(arm, float)
    q2 = ga.channels(q)
    for _ in range(4):
        q2["leftArm"] = dict(zip(("pitch", "yaw", "roll", "bend"), (float(x) for x in v)))
        fist = target - rig.fist_frame(q2, "left")[:3, :3] @ ga.FINGERTIP

        def cost(w):
            m, fore, f = model.frames(w)
            return 40.0 * float(np.sum((f[:3, 3] - fist) ** 2)) + 0.02 * float(np.sum((np.array(w) - arm) ** 2)) + model.strain(w, m, fore)

        v, _ = rig._solve(cost, list(v), 8.0, 3000)
    q2["leftArm"] = {k: round(float(x), 2) for k, x in zip(("pitch", "yaw", "roll", "bend"), v)}
    return q2


def left_at(q, model, seed=None):
    """The left fingertips at a point of the rifle (model px)."""
    return ga.left_to(q, at(q, model), seed or [-60.0, 10.0, -20.0, -30.0])


def seed_of(q):
    return [q["leftArm"][k] for k in ("pitch", "yaw", "roll", "bend")]


# --- the poses -------------------------------------------------------------------------------------------------------------------------
BASE = {
    "body": {"bend": 1.0},
    "torso": {"yaw": -2.0, "roll": 0.5},
    "leftArm": {"pitch": 3.0, "yaw": 0.0, "roll": -5.0, "bend": -10.0},
}


# where the left fist holds the fore-end while the rifle is only carried (model px): further out than shouldered, the arms apart
CARRY_HOLD = np.array([0.0, -0.05, -7.6])


def across(grip, d, seed, torso):
    """The rifle carried in both hands before the body: the right fist round the wrist of the stock at grip, the barrel along d, the left
    fist under the fore-end, both elbows easy at the sides."""
    base = ga.channels(BASE)
    base["torso"] = torso
    up = np.array([0.0, 1.0, 0.0])
    q, _ = solve(base, d, unit(up - d * (up @ d)), points=((TRIGGER, np.asarray(grip, float), 3000.0),), seed=seed, dir_weight=2500.0)
    target = rig.point(gun_matrix(q), CARRY_HOLD + np.array([0.0, -UNDER, 0.0]))
    held = [ga.left_to(q, target, s0) for s0 in ([-50.0, 30.0, -10.0, -50.0], [-35.0, 35.0, -5.0, -60.0], [-65.0, 30.0, -20.0, -35.0])]
    return min(held, key=lambda h: h[1] * 60.0 + 0.3 * rig.strain_cost(h[0], "left"))[0]


def carry():
    """At the ready, relaxed: the stock's wrist in the right fist by the lower ribs, the rifle across the belly, its muzzle ahead to the left
    and a little down, the left fist under the fore-end."""
    return across([0.25, 0.92, -0.27], unit([-0.60, -0.22, -0.76]), [-20.0, 0.0, 0.0, -55.0, -20.0, 20.0, 0.0],
                  {"pitch": 0.0, "yaw": 10.0, "roll": 0.0})


def trail():
    """Sprinting: the same hold drawn up across the chest, the muzzle a little up to the left."""
    return across([0.24, 0.98, -0.27], unit([-0.74, 0.26, -0.62]), [-25.0, 0.0, 0.0, -65.0, -20.0, 30.0, 0.0],
                  {"pitch": 0.0, "yaw": 8.0, "roll": 0.0})


def look(pitch):
    return ga.look(pitch)


MUZZLE_AHEAD, MUZZLE_RIGHT, MUZZLE_DOWN = 1.46, 0.15, 0.20


def muzzle_target(pitch):
    d = look(pitch)
    right = np.array([1.0, 0.0, 0.0])
    up = np.cross(right, d)
    return EYE + d * MUZZLE_AHEAD + right * MUZZLE_RIGHT - up * MUZZLE_DOWN


@functools.lru_cache(maxsize=None)
def _fire_pose(bucket):
    pitch = ga.HIGHEST + bucket * ga.STEP
    base = ga.channels(BASE)
    base["torso"] = {"pitch": 0.0, "yaw": 14.0, "roll": 0.0}
    base["body"] = {"bend": 3.0 + (0.05 if pitch < 0 else 0.1) * pitch}
    d = look(pitch)
    up = np.array([0.0, 1.0, 0.0])
    up = unit(up - d * (up @ d))
    # aimed down, or steeply up, the muzzle is let further along its line (the wrist cannot fold the rifle that far at the shoulder):
    # the barrel's way first
    steep = pitch > 0 or pitch <= -40
    q, _ = solve(base, d, up, points=((MUZZLE, muzzle_target(pitch), 600.0 if steep else 4000.0),),
                 seed=[-55.0 + pitch, -25.0, 10.0, -75.0, -20.0, 0.0, 0.0], keep={3: (-100.0, 0.15)}, dir_weight=6000.0)
    # the left elbow bent and under the wood, never a straight arm across the chest
    held = [hold_left(q, seed, pitch) for seed in ([-60.0 + pitch, 34.0, -10.0, -60.0], [-85.0 + pitch, 30.0, -40.0, -45.0],
                                                   [-70.0 + pitch, 40.0, -25.0, -40.0])]
    return min(held, key=lambda h: h[1] * 60.0 + 0.3 * rig.strain_cost(h[0], "left") + 0.6 * max(0.0, 40.0 + h[0]["leftArm"]["bend"]))[0]


def fire_pose(bucket):
    """Shouldered at a fire bucket's pitch: the barrel along the look, the muzzle where the ball leaves it (GunRules.LONGARM), the butt in
    the right shoulder, both elbows bent, the left fist under the fore-end just ahead of the lock, the body turned a little side on."""
    return ga.channels(_fire_pose(bucket))


def kicked(q, k, pitch=0.0):
    """The kick k of the way (1 at its height): the body rocked back, the rifle's muzzle up, both arms with it (the left re-solved
    under the fore-end)."""
    arm = 9.0 * (1.0 - 0.6 * max(0.0, -pitch) / 60.0)
    q2 = ga.nudge(q, {("rightArm", "pitch"): -arm * k, ("rightArm", "bend"): -6.0 * k, ("body", "bend"): -3.5 * k,
                      ("torso", "yaw"): 3.0 * k})
    return hold_near(q2, seed_of(q), pitch)


# the reload's hold of the right fist: up the rifle on its fore-end (model px), as a musket is stood on its butt to be loaded
STAND_HELD = np.array([0.0, 0.5, -15.0])


def stand():
    """The reload's hold: the rifle stood on its butt before the body, the right fist slid up to its fore-end at the chest, the muzzle up
    before the left of the face."""
    base = ga.channels(BASE)
    base["torso"] = {"pitch": 0.0, "yaw": -6.0, "roll": 0.0}
    base["body"] = {"bend": 6.0}
    fist = np.array([0.10, 0.98, -0.32])
    d = unit([-0.30, 0.95, -0.06])
    q, _ = solve(base, d, unit([0.2, 0.05, -0.98]), points=((STAND_HELD, fist, 3000.0),), seed=[-40.0, 20.0, 10.0, -70.0, 0.0, 0.0, 0.0],
                 held=STAND_HELD)
    return q


def cock_pose():
    """Half up before the chest: the barrel forward and a little up to the left, the lock's side to the left hand."""
    base = ga.channels(BASE)
    base["torso"] = {"pitch": 0.0, "yaw": 2.0, "roll": 0.0}
    base["body"] = {"bend": 3.0}
    grip = np.array([0.12, 1.02, -0.32])
    d = unit([-0.30, 0.32, -0.90])
    q, _ = solve(base, d, unit([0.0, 1.0, 0.25]), points=((TRIGGER, grip, 3000.0),), seed=[-60.0, 10.0, 0.0, -50.0, 0.0, 0.0, 0.0])
    return q


# --- the clips -------------------------------------------------------------------------------------------------------------------------
CARRY = None
RUN_CARRY = None


def inspected():
    """The rifle brought up before the chest in both hands, its lock turned up to the eye."""
    return across([0.18, 1.04, -0.34], unit([-0.66, 0.30, -0.68]), seed_right(CARRY), {"pitch": 0.0, "yaw": 5.0, "roll": 0.0})


def seed_right(q):
    return [q["rightArm"][k] for k in ("pitch", "yaw", "roll", "bend")] + [q["rightItem"][k] for k in ("pitch", "yaw", "roll")]


def held(q, near):
    """The left fist back on the fore-end where the carry has it, the arm kept as it was in near."""
    return hold_near(q, seed_of(near), where=CARRY_HOLD)


def idle_beats():
    """80 ticks: the breath and the weight shifting, the rifle rising and sinking a little with it in both hands."""
    beats = []
    for t in range(0, 81, 10):
        a = 2 * math.pi * t / 80.0
        b = math.sin(a)
        c = math.sin(2 * a)
        q = held(ga.nudge(CARRY, {("body", "bend"): 0.8 * c, ("torso", "yaw"): 1.5 * b, ("torso", "roll"): 0.6 * b,
                                  ("rightArm", "pitch"): -1.6 * c}), CARRY)
        beats.append((t, "inoutsine", q if 0 < t < 80 else ga.channels(CARRY)))
    return beats


def walk_beats(carry, rise, sway):
    """20 ticks, two steps: the rifle rocking in both hands with them."""
    beats = []
    for t in range(0, 21, 5):
        a = 2 * math.pi * t / 20.0
        q = held(ga.nudge(carry, {("rightArm", "pitch"): -rise * math.sin(2 * a + 0.6), ("torso", "yaw"): sway * math.sin(a),
                                  ("torso", "roll"): 0.3 * sway * math.sin(a)}), carry)
        beats.append((t, "inoutsine", q))
    beats[-1] = (20, "inoutsine", ga.channels(beats[0][2]))
    return beats


def fidget_beats():
    """60 ticks: the rifle brought up before the chest, its lock tipped to the eye and looked over, and back down into the hold."""
    look_at = inspected()
    turned = held(ga.nudge(look_at, {("torso", "yaw"): -4.0, ("rightItem", "roll"): 14.0}), look_at)
    return [(0, "linear", CARRY), (13, "inoutsine", look_at), (27, "inoutsine", turned),
            (42, "inoutsine", look_at), (57, "inoutsine", held(ga.nudge(CARRY, {("rightArm", "pitch"): 2.0}), CARRY)), (FIDGET_TICKS, "outsine", CARRY)]


def draw_beats():
    """Taken in hand: swung up from low at the right side, the left hand meeting the fore-end as it comes round."""
    low = ga.nudge(CARRY, {("rightArm", "pitch"): 26.0, ("rightArm", "bend"): 50.0, ("rightArm", "yaw"): 14.0})
    low["leftArm"] = {"pitch": 4.0, "yaw": 8.0, "roll": -8.0, "bend": -20.0}
    over = held(ga.nudge(CARRY, {("rightArm", "pitch"): -5.0, ("rightArm", "bend"): -4.0}), CARRY)
    return [(0, "linear", low), (11, "inoutsine", over), (DRAW_TICKS, "inoutsine", CARRY)]


def fire_beats(bucket):
    aim = fire_pose(bucket)
    pitch = ga.HIGHEST + bucket * ga.STEP
    up = hold_near(ga.mix(CARRY, aim, 0.75), seed_of(aim), pitch)
    beats = [(0, "linear", CARRY), (2, "outquad", up), (AIM, "outquad", aim)]
    beats.append((AIM + 1, "outexpo", kicked(aim, 1.0, pitch)))
    beats.append((AIM + 3, "inoutsine", kicked(aim, 0.55, pitch)))
    beats.append((AIM + 6, "inoutsine", kicked(aim, 0.1, pitch)))
    beats.append((FIRE_TICKS, "inoutsine", aim))
    return beats


def aim_beats(bucket):
    """1.4.9: shouldered and aimed for as long as it is wanted: the fire bucket's aim, breathing (40 ticks, a loop)."""
    aim = fire_pose(bucket)
    pitch = ga.HIGHEST + bucket * ga.STEP
    beats = []
    for t in range(0, 41, 10):
        b = math.sin(2 * math.pi * t / 40.0)
        q = hold_near(ga.nudge(aim, {("rightArm", "pitch"): -0.5 * b, ("body", "bend"): 0.4 * b}), seed_of(aim), pitch)
        beats.append((t, "inoutsine", q if b * b > 1.0e-6 else aim))
    return beats


def shot_beats(bucket):
    """1.4.9: fired out of the aim held already: the shot and its kick at the ticks of fire_beats."""
    return [(0, "linear", fire_pose(bucket))] + [b for b in fire_beats(bucket) if b[0] >= AIM]


def reload_beats():
    hold = stand()
    m = gun_matrix(hold)
    mouth = rig.point(m, MUZZLE) + way(hold) * 0.02
    d = way(hold)
    # 0..7 the rifle comes up from the hold (the client fades it over them) and is stood on its butt, the right fist sliding up it to the fore-end; the left hand leaves for the belt
    belt = np.array([-0.28, 0.82, -0.18])
    q, _ = ga.left_to(hold, belt, [10.0, 0.0, -10.0, -40.0])
    beats = [(0, "linear", q), (BALL_FROM, "inoutsine", q)]
    # 9..22 the ball carried up before the body to over the mouth, then down into it
    above = mouth + d * 0.12
    start = ga.fingertip(q)
    path = [start + (above - start) * f + np.array([0.0, 0.0, -0.10 * math.sin(math.pi * f)]) for f in (0.3, 0.6, 0.85)] + [above]
    solved = ga.left_path(hold, path, seed_of(q))
    for t, sq in zip((12, 15, 18, BALL_AT - 1), solved):
        beats.append((t, "linear" if t < 18 else "outquad", sq))
    press, _ = ga.left_to(hold, mouth, seed_of(solved[-1]))
    beats.append((BALL_AT, "outquad", press))
    pressed, _ = ga.left_to(hold, mouth - d * 0.05, seed_of(press))
    beats.append((BALL_HOME, "inquad", pressed))
    # 26..30 the left hand takes the barrel above the right; 30..36 the rifle lifted and knocked down on its butt, seating the ball
    take, _ = left_at(hold, BARREL_MID, seed_of(pressed))
    beats.append((30, "inoutsine", take))
    lift = ga.nudge(hold, {("rightArm", "pitch"): -6.0, ("rightArm", "bend"): -6.0})
    lift, _ = left_at(lift, BARREL_MID, seed_of(take))
    beats.append((THUMP_AT - 1, "outquad", lift))
    knock = ga.nudge(hold, {("rightArm", "pitch"): 4.0, ("rightArm", "bend"): 5.0, ("body", "bend"): 2.0})
    knock, _ = left_at(knock, BARREL_MID, seed_of(take))
    beats.append((THUMP_AT, "inexpo", knock))
    beats.append((36, "inoutsine", take))
    # 36..41 up before the chest, the right fist sliding back down to the wrist of the stock, the left under the fore-end; 41..44 the
    # left hand to the lock; 44..46 the thumb draws the hammer back
    cock = cock_pose()
    under, _ = hold_left(cock, seed_of(take))
    beats.append((41, "inoutsine", under))
    on, _ = left_at(cock, HAMMER, seed_of(under))
    beats.append((44, "inoutsine", on))
    drawn, _ = ga.left_to(cock, at(cock, HAMMER) - way(cock) * 0.04, seed_of(on))
    beats.append((COCK_AT, "outquad", drawn))
    # 46..56 the left hand back under the fore-end, the rifle down into the hold
    away = held(ga.mix(cock, CARRY, 0.4), CARRY)
    beats.append((51, "inoutsine", away))
    beats.append((RELOAD, "inoutsine", CARRY))
    return beats


def _bucket(b):
    """One look's clips (its own process: every look is solved by itself)."""
    return fire_beats(b), aim_beats(b), shot_beats(b)


def clips():
    global CARRY, RUN_CARRY
    CARRY = carry()
    RUN_CARRY = trail()
    out = {}
    out["rifle_idle"] = (idle_beats(), 80, True, "Rifle: standing still, held at the ready in both hands, low across the body; the breath slow.", None)
    both = {"body": ("bend",), "torso": ("pitch", "yaw", "roll"), "rightArm": ("pitch", "yaw", "roll", "bend"),
            "leftArm": ("pitch", "yaw", "roll", "bend"), "rightItem": ("x", "y", "z", "pitch", "yaw", "roll")}
    out["rifle_walk"] = (walk_beats(CARRY, 2.2, 2.0), 20, True, "Rifle: walking, the rifle rocking in both hands with the steps.", both)
    out["rifle_run"] = (walk_beats(RUN_CARRY, 5.0, 5.0), 20, True, "Rifle: sprinting, the rifle drawn up across the chest in both hands.", both)
    out["rifle_spin"] = (fidget_beats(), FIDGET_TICKS, False, "Rifle: brought up before the chest, the lock tipped up to the eye and "
                         "looked over, then back down into the hold.", None)
    out["rifle_draw"] = (draw_beats(), DRAW_TICKS, False, "Rifle: taken in hand, swung up from the side into both hands.", None)
    with multiprocessing.get_context("fork").Pool(max(1, min(4, (os.cpu_count() or 2) - 1))) as pool:
        looks = pool.map(_bucket, range(ga.BUCKETS), chunksize=1)
    for b, (fired, aimed, shot) in enumerate(looks):
        out[f"rifle_fire_{b}"] = (fired, FIRE_TICKS, False, f"Rifle: shouldered and fired at a look {ga.HIGHEST + b * ga.STEP} "
                                  "degrees: the butt in the right shoulder, the left fist under the fore-end, the barrel along the look; "
                                  "the shot; the kick rocks the body back; it settles.", None)
        out[f"rifle_aim_{b}"] = (aimed, 40, True, f"Rifle: shouldered and aimed at a look {ga.HIGHEST + b * ga.STEP} degrees for as "
                                 "long as it is wanted, the breath slow.", None)
        out[f"rifle_shot_{b}"] = (shot, FIRE_TICKS, False, f"Rifle: fired out of the held aim at a look {ga.HIGHEST + b * ga.STEP} "
                                  "degrees: the kick rocks the body back; it settles.", None)
    out["rifle_reload"] = (reload_beats(), RELOAD, False, "Rifle: stood up before the body, a ball from the belt pressed into the muzzle, "
                           "the rifle knocked down to seat it, the hammer drawn back by the left thumb, then back into the hold.",
                           None)
    return out


def check(all_clips):
    problems = []
    for name, (beats, end, *_rest) in all_clips.items():
        if name.startswith(("rifle_fire_", "rifle_aim_", "rifle_shot_")):
            b = int(name.rsplit("_", 1)[1])
            pitch = ga.HIGHEST + b * ga.STEP
            q = ga.pose_at(beats, AIM)
            off = math.degrees(math.acos(max(-1.0, min(1.0, float(way(q) @ look(pitch))))))
            if off > 4.0:
                problems.append(f"{name}: the barrel is {off:.1f} degrees off the look at the shot")
            # aimed down or steeply up the barrel's way comes first (fire_pose): the drawn muzzle within half a block of where the ball
            # leaves it (the ball flies 5 to 22 blocks a tick), else within 0.12
            relaxed = pitch > 0 or pitch <= -40
            gap = float(np.linalg.norm(at(q, MUZZLE) - muzzle_target(pitch)))
            if gap > (0.45 if relaxed else 0.12):
                problems.append(f"{name}: the muzzle is {gap:.2f} blocks from where the ball leaves it")
            # the left fist round the wood: within 3.2 px of its place, a fist's width (4.8) aimed steeply (the arm at its reach)
            reach = 0.3 if abs(pitch) >= 40 else 0.2
            for t, _, bq in beats:
                if t >= AIM or name.startswith("rifle_aim_"):  # (before it the hand is still closing on the wood)
                    hand = ga.fingertip(bq)
                    want = at(bq, hold_at(pitch) + np.array([0.0, -UNDER, 0.0]))
                    if np.linalg.norm(hand - want) > reach:
                        problems.append(f"{name} t{t}: the left hand {np.linalg.norm(hand - want) * 16:.1f} px off the fore-end")
        for t in range(0, end + 1):
            q = ga.pose_at(beats, t)
            for side in ("right", "left"):
                for what, by in rig.arm_strain(q, side):
                    # 16: the reload's slides of the fist along the rifle pass a little past the wrist's ease between their beats
                    if by > (16.0 if name == "rifle_reload" else 14.0):
                        problems.append(f"{name} t{t}: {side} {what} by {by:.1f}")
        if name.startswith(("rifle_fire_", "rifle_aim_", "rifle_shot_")):
            settled = [bq["leftArm"]["bend"] for t, _, bq in beats if t >= AIM or name.startswith("rifle_aim_")]
            if max(settled) - min(settled) > 30.0:
                problems.append(f"{name}: the left elbow goes from {min(settled):.0f} to {max(settled):.0f} degrees while the rifle is held")
    beats = all_clips["rifle_reload"][0]
    q = ga.pose_at(beats, BALL_AT)
    gap = float(np.linalg.norm(ga.fingertip(q) - (at(q, MUZZLE) + way(q) * 0.02)))
    if gap > 0.06:
        problems.append(f"rifle_reload: the ball is {gap * 16:.1f} px from the muzzle's mouth when it gets there")
    for b in range(ga.BUCKETS - 1):
        for part in (0.25, 0.5, 0.75):
            q = ga.mix(all_clips[f"rifle_aim_{b}"][0][0][2], all_clips[f"rifle_aim_{b + 1}"][0][0][2], part)
            off = math.degrees(math.acos(max(-1.0, min(1.0, float(way(q) @ look(ga.HIGHEST + (b + part) * ga.STEP))))))
            if off > 5.0:
                problems.append(f"rifle_aim_{b}: {part} of the way to the next the barrel is {off:.1f} degrees off the look")
    return problems


def preview(all_clips, folder):
    import sword_view as sv
    from PIL import Image, ImageDraw
    os.makedirs(folder, exist_ok=True)
    for name, (beats, end, *_rest) in all_clips.items():
        ticks = sorted(set([0] + [b[0] for b in beats] + [end]))
        if len(ticks) > 10:
            ticks = [round(end * i / 9) for i in range(10)]
        w, h = 190, 250
        views = ("three", "side", "front")
        img = Image.new("RGB", (w * len(ticks), h * len(views) + 16), (236, 234, 228))
        d = ImageDraw.Draw(img)
        d.text((4, 2), name, fill=(20, 20, 20))
        for c, t in enumerate(ticks):
            q = ga.pose_at(beats, t)
            for r, view in enumerate(views):
                yaw = {"three": 35, "side": 90, "front": 0}[view]
                cam = sv.Camera(yaw, 10.0, 88.0, w / 2, h * 0.93)
                cv = sv.Canvas(w, h)
                sv.draw_figure(cv, cam, q)
                sv.draw_katana(cv, cam, "longarm", gun_matrix(q))
                if name == "rifle_reload" and BALL_FROM <= t < BALL_AT:
                    sv.draw_katana(cv, cam, "lead_ball", ga.ball_matrix(q))
                tile = cv.image()
                ImageDraw.Draw(tile).text((3, 3), f"t{t}", fill=(80, 80, 80))
                img.paste(tile, (c * w, 16 + r * h))
        img.save(os.path.join(folder, name + ".png"))


def main():
    all_clips = clips()
    problems = check(all_clips)
    for p in problems:
        print("PROBLEM", p)
    for name, (beats, end, loop, description, written) in all_clips.items():
        ga.write(name, beats, end, loop, description, written)
    if "--preview" in sys.argv:
        preview(all_clips, sys.argv[sys.argv.index("--preview") + 1])
    if problems:
        sys.exit(1)


if __name__ == "__main__":
    main()

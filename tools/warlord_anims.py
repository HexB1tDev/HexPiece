#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""
The warlords' own clips and the table their renderer reads (client/npc/WarlordRenderer: an NPC's limbs are straight, so no elbow or knee is
keyed here and what is keyed is what is drawn):

  warlord_charge   the Conqueror's Haki gathered: chest out, both arms down and off the body, a heavy breath (loops)
  warlord_clash    his will against another's: the open left hand thrust at the foe, the weapon held back, leaning in, straining (loops)
  warlord_proud    the clash won: the weapon thrust at the sky, then let down as he stands tall
  warlord_broken   the clash lost: flung back, then down on one knee, held up by his weapon

  warlord_fist     his fist against a player's: the leap back and the fist wound up (loops); warlord_rush: the charge (loops); warlord_swing:
                   the blow; warlord_press: held against the other one, straining (loops); "_tall" for those who tower over a player

Each of the first four has a "_naginata" form, the hand higher on the long shaft. Writes src/main/resources/assets/hexhaki/player_animation/warlord_*.json and
src/main/java/com/hexhaki/piece/client/npc/WarlordPoses.java: those, and every sword and fist clip of npc/WarlordRules made straight.

A sword clip is made for arms with elbows. Made straight (straight()), each tick of it points the whole arm from the shoulder at
where the bent one's fist is, turned as little as that needs, and the wrist takes up the rest, so the weapon lies along the very line the
clip's own swing gives it.

Conventions (degrees): an arm's pitch - raises it forward (-90 level, -180 straight up); the right arm's roll + goes out to the side, the
left's -; the body's yaw + turns left, its bend + leans forward; the wrist's (rightItem) pitch - turns the blade up, + down.

  python3 tools/warlord_anims.py
"""
import json
import math
import os
import re
import sys

import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import sword_rig as rig  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "src/main/resources/assets/hexhaki/player_animation")
JAVA = os.path.join(ROOT, "src/main/java/com/hexhaki/piece")
PARTS = ("body", "head", "rightArm", "leftArm", "rightLeg", "leftLeg", "rightItem", "leftItem")
CHANNELS = ("x", "y", "z", "pitch", "yaw", "roll", "bend")
EASINGS = ("linear", "constant", "insine", "outsine", "inoutsine", "inquad", "outquad", "inoutquad", "incubic", "outcubic", "inoutcubic",
           "inexpo", "outexpo", "inoutexpo", "inback", "outback", "inoutback")
# how far (degrees; blocks for the body's place, px for the hand's on the handle) a dropped keyframe may be from the line between those kept
NEAR = {"x": 0.004, "y": 0.004, "z": 0.004}


def turn(pitch=0.0, yaw=0.0, roll=0.0):
    return {"pitch": float(pitch), "yaw": float(yaw), "roll": float(roll)}


def body(bend=0.0, yaw=0.0, y=0.0, z=0.0):
    return {"y": float(y), "z": float(z), "yaw": float(yaw), "bend": float(bend)}


def item(pitch=0.0, yaw=0.0, roll=0.0, y=0.0):
    return {"y": float(y), "pitch": float(pitch), "yaw": float(yaw), "roll": float(roll)}


def beat(tick, easing, b, right, left, wrist, legs=None):
    move = {"tick": tick, "easing": easing, "body": b, "rightArm": right, "leftArm": left, "rightItem": wrist}
    if legs:
        move["rightLeg"], move["leftLeg"] = legs
    return move


def clips(pole):
    """name: (length, the tick its loop goes back to or None, its beats)."""
    if pole:
        low, held = (turn(-24, 0, 16), item(-66, 0, -16, 17)), (turn(-30, 0, 18), item(-60, 0, -18, 17))
        back = (turn(24, 0, 34), item(-100, 0, -58, 8))
        strain = (turn(27, 0, 37), item(-104, 0, -62, 8))
        sky, crutch = (turn(-164, 0, -14), item(74, 0, 0, 2)), (turn(-62, 14, 0), item(-22, 0, 0, 20))
    else:
        low, held = (turn(8, 0, 24), item(10, 24, 0)), (turn(11, 0, 28), item(6, 27, 0))
        back = (turn(30, 0, 44), item(-26, 62, 0))
        strain = (turn(34, 0, 48), item(-30, 66, 0))
        sky, crutch = (turn(-164, 0, -14), item(74, 0, 0)), (turn(-38, 10, 6), item(56, 10, 0))
    out = {}
    out["warlord_charge"] = (48, 8, [
        beat(8, "outquad", body(-5, 0), low[0], turn(8, 0, -24), low[1]),
        beat(28, "inoutsine", body(-9, 0), held[0], turn(11, 0, -29), held[1]),
        beat(48, "inoutsine", body(-5, 0), low[0], turn(8, 0, -24), low[1])])
    push = (body(17, -18), back[0], turn(-104, 14, 0), back[1])
    more = (body(21, -20), strain[0], turn(-109, 15, 0), strain[1])
    out["warlord_clash"] = (46, 6, [
        beat(6, "outquad", *push), beat(16, "inoutsine", *more), beat(26, "inoutsine", *push), beat(36, "inoutsine", *more),
        beat(46, "inoutsine", *push)])
    out["warlord_proud"] = (90, None, [
        beat(0, "linear", *push),
        beat(9, "outcubic", body(-8, 10), sky[0], turn(14, 0, -34), sky[1]),
        beat(34, "inoutsine", body(-6, 8), sky[0], turn(12, 0, -30), sky[1]),
        beat(48, "inoutsine", body(-3, 0), low[0], turn(4, 0, -14), low[1]),
        beat(90, "inoutsine", body(-2, 0), low[0], turn(4, 0, -12), low[1])])
    stand, split = (turn(0, 0, 0), turn(0, 0, 0)), (turn(52, 0, 4), turn(-72, 0, -5))
    out["warlord_broken"] = (72, 32, [
        beat(0, "linear", *push, stand),
        beat(5, "outquad", body(-22, 12, 0, 0.12), turn(30, 0, 46), turn(-40, 0, -58), item(20, 0, 0, 8 if pole else 0), (turn(-14, 0, 2), turn(8, 0, -2))),
        beat(20, "inquad", body(20, 0, -0.32), crutch[0], turn(-14, 0, -8), crutch[1], split),
        beat(32, "inoutsine", body(24, 0, -0.33), crutch[0], turn(-18, 0, -8), crutch[1], split),
        beat(52, "inoutsine", body(19, 0, -0.32), crutch[0], turn(-14, 0, -9), crutch[1], split),
        beat(72, "inoutsine", body(24, 0, -0.33), crutch[0], turn(-18, 0, -8), crutch[1], split)])
    return out


def commander_clips():
    """Those of the commanders who fight with their fists (name -> clips' own shape): the guard they hold, falling from the sky, coming down."""
    guard = (turn(-62, 18, 6), turn(-74, -10, -10))
    breath = (turn(-58, 18, 7), turn(-70, -10, -11))
    stance = (turn(18, 0, 5), turn(-16, 0, -5))
    sky = (turn(-28, 0, 78), turn(-34, 0, -86))
    windy = (turn(-38, 0, 88), turn(-24, 0, -76))
    tucked = (turn(-48, 0, 6), turn(22, 0, -6))
    blow = (turn(-58, -14, -6), turn(46, 0, -40))
    kneel = (turn(48, 0, 5), turn(-92, 0, -6))
    out = {}
    out["warlord_fists"] = (48, 8, [
        beat(8, "outquad", body(8, -20, -0.05), *guard, item(), stance), beat(28, "inoutsine", body(5, -18, -0.02), *breath, item(), stance),
        beat(48, "inoutsine", body(8, -20, -0.05), *guard, item(), stance)])
    out["warlord_fall"] = (16, 0, [
        beat(0, "linear", body(24, 0), *sky, item(), tucked), beat(8, "inoutsine", body(28, 4), *windy, item(), tucked),
        beat(16, "inoutsine", body(24, 0), *sky, item(), tucked)])
    out["warlord_lands"] = (60, None, [
        beat(0, "linear", body(24, 0), *sky, item(), tucked),
        beat(3, "outcubic", body(52, -14, -0.36, 0.06), *blow, item(), kneel),
        beat(22, "inoutsine", body(49, -13, -0.35, 0.06), *blow, item(), kneel),
        beat(40, "inoutcubic", body(-6, 0), turn(16, 0, 26), turn(16, 0, -26), item(), (turn(6, 0, 7), turn(-6, 0, -7))),
        beat(60, "inoutsine", body(8, -20, -0.05), *guard, item(), stance)])
    return out


# two fists meeting (server/FistClash): how high they meet, and how far out from a body of a player's size (fist/MeetRules, tools/fist_anims.py)
MEET_UP, MEET_OUT, KNUCKLES = 1.27, 0.78, 0.07
# one whole stride of the charge (ticks: tools/fist_anims.py, fist/MeetRules.pace)
STRIDE = 6.5


def met(b, size):
    """The right arm that holds its fist where the two meet, the body as in {b}, of somebody {size} times a player's size."""
    into = np.linalg.inv(body_frame({"body": b}))
    at = (into @ np.array([0.0, MEET_UP / size, -(MEET_OUT - KNUCKLES / size), 1.0]))[:3] - np.array(rig.ARM_PIVOT["rightArm"], float)
    # (the middle of the arm's end, a pixel off its pivot)
    pitch, yaw, roll = angles(least_turn(np.array([-1.0, 10.0, 0.0]), at), (-90.0, 0.0, 0.0))
    return turn(round(pitch, 2), round(yaw, 2), round(roll, 2)), float(np.linalg.norm(at)) - math.hypot(1.0, 10.0)


def shifted(b, **more):
    return {**b, **{k: round(float(v), 3) for k, v in more.items()}}


def blended(a, b, u):
    """The pose {u} (0 to 1) of the way from one [body, right arm, left arm] to another."""
    return [{k: p.get(k, 0.0) + (q.get(k, 0.0) - p.get(k, 0.0)) * u for k in {**p, **q}} for p, q in zip(a, b)]


# wound up behind him, as the leap back ends and the charge begins
COILED = [body(3, -50, -0.10), turn(70, -10, 44), turn(-42, 16, -12)]


def rushing(t):
    """A warlord {t} ticks into the charge (tools/fist_anims.charging for straight arms): leaning into it, the left arm driving, the fist dragged along."""
    turned = 2.0 * math.pi * t / STRIDE
    c, s = math.cos(turned), math.sin(turned)
    b = shifted(body(3, -24 + 9 * c, 0.07 * abs(s)), pitch=-17 + 3 * min(1.0, max(0.0, t - 2) / 3.0), roll=3.0 * s)
    return blended(COILED, [b, turn(56 + 6 * math.cos(turned + 0.7), -6, 28 + 4 * s), turn(-22 + 58 * c, 4 - 4 * c, -12)], min(1.0, t / 3.0))


def fist_clips():
    """
    A warlord's fist against a player's, beat for beat with the player's own (tools/fist_anims.py), no leg keyed but in the last: warlord_fist, the
    leap back, a breath, the fist wound up behind him; warlord_rush, the charge; warlord_swing, round and into the other one's; warlord_press,
    locked against it, straining. The tall ones sink into a long step and punch down at it.
    """
    out = {}
    for suffix, size, lock, legs in (("", 1.06, (6.0, 28.0, 0.0), (turn(16, 0, 4), turn(-14, 0, -4))),
                                     ("_tall", 1.5, (14.0, 33.0, -0.2), (turn(42, 0, 5), turn(-44, 0, -5)))):
        low = [body(9, -18, -0.10), turn(40, 0, 30), turn(-46, 8, -16)]
        aimed = [body(-4, -38, -0.08), turn(56, -8, 40), turn(-62, 12, -10)]
        beats = [beat(0, "linear", body(0, 0), turn(0, 0, 6), turn(0, 0, -6), item()), beat(2, "outsine", body(4, 0, -0.06), turn(6, 0, 10), turn(6, 0, -10), item()),
                 beat(5, "outsine", shifted(body(3, -4), pitch=-6), turn(-50, 14, 46), turn(-56, -8, -44), item()), beat(9, "insine", *low, item()),
                 beat(10, "outsine", shifted(low[0], y=-0.13, bend=11), *low[1:], item()),
                 beat(14, "inoutsine", body(-11, -28, -0.06), turn(24, 12, 78), turn(-28, -12, -58), item()), beat(17, "outquad", *aimed, item())]
        for tick in range(18, 41):
            u = max(0.0, min(1.0, (tick - 20) / 5.0))
            shake = (0.5 + 1.1 * u) * (1 if tick % 2 else -1)
            pose = blended(aimed, COILED, u)
            beats.append(beat(tick, "linear", shifted(pose[0], yaw=pose[0]["yaw"] + 0.5 * shake), shifted(pose[1], pitch=pose[1]["pitch"] + shake), shifted(pose[2], roll=pose[2]["roll"] - 0.6 * shake), item()))
        out["warlord_fist" + suffix] = (40, 30, beats)
        out["warlord_rush" + suffix] = (39, 26, [beat(t, "constant" if t == 0 else "linear", *rushing(t), item()) for t in range(0, 40)])
        first = shifted(body(lock[0], lock[1] + 5.0, lock[2]))
        hit, _ = met(first, size)
        out["warlord_swing" + suffix] = (7, None, [
            beat(0, "constant", shifted(body(3, -30), pitch=-13), turn(58, -6, 34), turn(-50, 6, -14), item()),
            beat(3, "outsine", shifted(body(-4, -42, 0.10), pitch=-4), turn(34, 8, 88), turn(-66, 10, -12), item()),
            beat(5, "insine", shifted(body(2, -8, 0.06), pitch=-8), turn(-40, 10, 62), turn(-20, 0, -26), item()),
            beat(7, "linear", shifted(first, pitch=0.0), hit, turn(25, 0, -30), item())])
        beats = []
        for tick in (0, 4, *range(6, 27, 2)):
            more = 5.0 if tick == 0 else -3.0 if tick == 4 else 1.6 * math.sin(2.0 * math.pi * (tick - 10) / 16.0) + 0.9 * (1 if tick % 4 else -1)
            b = body(lock[0] + (0 if tick < 6 else 0.5 * more), lock[1] + more, lock[2])
            arm, miss = met(b, size)
            if tick >= 6 and abs(miss) > 0.9:
                raise SystemExit(f"warlord_press{suffix} at {tick}: the fist {miss:.1f} px off")
            beats.append(beat(tick, "constant" if tick == 0 else "outquad" if tick == 4 else "inoutsine", b, arm, turn(20 + more, 0, -30), item(), legs))
        out["warlord_press" + suffix] = (26, 10, beats)
    return out


def write():
    names = []
    for name, (end, back, beats) in fist_clips().items():
        emote = {"beginTick": 0, "endTick": end, "stopTick": end, "isLoop": back is not None, "returnTick": back or 0, "degrees": True, "easeBeforeKeyframe": True, "moves": beats}
        with open(os.path.join(OUT, name + ".json"), "w", encoding="utf-8") as handle:
            json.dump({"version": 3, "name": name, "author": "HexPiece", "description": "A warlord's fist against a player's.", "emote": emote}, handle, indent=1)
            handle.write("\n")
        names.append(name)
    for name, (end, back, beats) in commander_clips().items():
        emote = {"beginTick": 0, "endTick": end, "stopTick": end, "isLoop": back is not None, "returnTick": back or 0, "degrees": True,
                 "easeBeforeKeyframe": True, "moves": beats}
        with open(os.path.join(OUT, name + ".json"), "w", encoding="utf-8") as handle:
            json.dump({"version": 3, "name": name, "author": "HexPiece", "description": "A commander's own way of coming and standing.", "emote": emote},
                      handle, indent=1)
            handle.write("\n")
        names.append(name)
    for suffix in ("", "_naginata"):
        for name, (end, back, beats) in clips(suffix != "").items():
            emote = {"beginTick": 0, "endTick": end, "stopTick": end, "isLoop": back is not None, "returnTick": back or 0, "degrees": True,
                     "easeBeforeKeyframe": True, "moves": beats}
            data = {"version": 3, "name": name + suffix, "author": "HexPiece", "description": "A warlord's Conqueror's Haki.", "emote": emote}
            with open(os.path.join(OUT, name + suffix + ".json"), "w", encoding="utf-8") as handle:
                json.dump(data, handle, indent=1)
                handle.write("\n")
            names.append(name + suffix)
    return names


# ---------------------------------------------------------------------------------------------------- a sword clip made straight

def body_frame(pose):
    """The model's frame (px, y down, the front -z) to the entity's blocks as an NPC's body is drawn: its lean about the hips half its bend."""
    b = {c: rig.ch(pose, "body", c) for c in CHANNELS}
    m = rig.tr(b["x"], b["y"], b["z"]) @ rig.tr(0, 0.7, 0) @ rig.rz(rig.rad(b["roll"])) @ rig.ry(rig.rad(b["yaw"]))
    return m @ rig.rx(rig.rad(b["pitch"] - b["bend"] * 0.5)) @ rig.tr(0, -0.7, 0) @ rig.tr(0, 1.501 * 0.9375, 0) @ rig.sc(-rig.PX * 0.9375, -rig.PX * 0.9375, rig.PX * 0.9375)


def angles(r, prev):
    """The pitch, yaw and roll (degrees) of a rotation Rz Ry Rx, of its two spellings and all their turns the one nearest {prev}."""
    yaw = math.asin(max(-1.0, min(1.0, -r[2, 0])))
    pitch, roll = math.atan2(r[2, 1], r[2, 2]), math.atan2(r[1, 0], r[0, 0])
    best = None
    for one in ((pitch, yaw, roll), (pitch + math.pi, math.pi - yaw, roll + math.pi)):
        d = [math.degrees(a) for a in one]
        d = [a - 360.0 * round((a - p) / 360.0) for a, p in zip(d, prev)]
        far = sum(abs(a - p) for a, p in zip(d, prev))
        if best is None or far < best[0] - 1e-9:
            best = (far, d)
    return best[1]


def least_turn(a, b):
    """The smallest rotation that takes direction a to b."""
    a, b = a / np.linalg.norm(a), b / np.linalg.norm(b)
    v, c = np.cross(a, b), float(a @ b)
    if c < -0.999999:
        side = np.cross(a, (1.0, 0.0, 0.0) if abs(a[0]) < 0.9 else (0.0, 1.0, 0.0))
        side /= np.linalg.norm(side)
        return 2.0 * np.outer(side, side) - np.eye(3)
    k = np.array([[0, -v[2], v[1]], [v[2], 0, -v[0]], [-v[1], v[0], 0]])
    return np.eye(3) + k + k @ k / (1.0 + c)


def unscaled(m):
    r = m[:3, :3]
    return r / np.linalg.norm(r, axis=0)


def posed(emote, tick):
    """The clip's channels at {tick}, eased as PlayerAnimator eases them."""
    import warlord_preview as wp
    out = {}
    for part, channels in emote.items():
        for channel, frames in channels.items():
            v = frames[-1][1] if tick > frames[-1][0] else frames[0][1]
            for (t0, v0, _), (t1, v1, e1) in zip(frames, frames[1:]):
                if t0 <= tick <= t1:
                    v = v0 + (v1 - v0) * wp.ease(e1, (tick - t0) / (t1 - t0) if t1 > t0 else 1.0)
                    break
            out.setdefault(part, {})[channel] = v
    return out


def straight(name):
    """{(part, channel): {tick: (value, easing)}} of a sword clip for straight arms, a keyframe each half tick."""
    with open(os.path.join(OUT, name + ".json"), encoding="utf-8") as handle:
        emote = json.load(handle)["emote"]
    raw, starts = {}, {}
    for move in emote["moves"]:
        for part, channels in move.items():
            if isinstance(channels, dict):
                for channel, value in channels.items():
                    raw.setdefault(part, {}).setdefault(channel, []).append((move["tick"], value, move.get("easing", "linear")))
                    starts[part] = min(starts.get(part, 1e9), move["tick"])
    for channels in raw.values():
        for frames in channels.values():
            frames.sort(key=lambda f: f[0])
    tracks = {}
    for part in ("body", "head", "rightLeg", "leftLeg", "leftItem"):
        for channel, frames in raw.get(part, {}).items():
            if channel in CHANNELS:
                tracks[(part, channel)] = {t: (v, e) for t, v, e in frames}
    prev = {}
    end = int(emote["endTick"])
    for half in range(end * 2 + 1):
        tick = half / 2.0
        pose = posed(raw, tick)
        npc = body_frame(pose)
        into = np.linalg.inv(npc)
        for side in ("right", "left"):
            part = side + "Arm"
            if part not in raw or tick < starts[part]:
                continue
            fist = rig.layer_to_entity(pose) @ rig.fist_frame(pose, side)
            upper = rig.layer_to_entity(pose) @ rig.part_matrix(pose, part, rig.ARM_PIVOT[part])
            own = np.linalg.inv(unscaled(npc)) @ unscaled(upper)
            # the fist's middle on the arm's own axis: the arm's length, not its breadth, is pointed at it
            to = (into @ fist @ np.array([-rig.FIST["wide"][0] if side == "right" else -rig.LEFT_FIST["wide"][0], 0, 0, 1.0]))[:3] - np.array(rig.ARM_PIVOT[part])
            if np.linalg.norm(to) < 2.0:
                to = own @ np.array([0.0, 1.0, 0.0])
            r = least_turn(own @ np.array([0.0, 1.0, 0.0]), to) @ own
            if part not in prev:
                prev[part] = [rig.ch(pose, part, c) for c in ("pitch", "yaw", "roll")]
            prev[part] = angles(r, prev[part])
            for c, v in zip(("pitch", "yaw", "roll"), prev[part]):
                tracks.setdefault((part, c), {})[tick] = (v, "linear")
            if side == "right":
                blade = rig.layer_to_entity(pose) @ rig.fist_frame(pose, "right") @ rig.wrist(pose)
                w = (unscaled(npc) @ r).T @ unscaled(blade)
                if "rightItem" not in prev:
                    prev["rightItem"] = [rig.ch(pose, "rightItem", c) for c in ("pitch", "yaw", "roll")]
                prev["rightItem"] = angles(w, prev["rightItem"])
                for c, v in zip(("pitch", "yaw", "roll"), prev["rightItem"]):
                    tracks.setdefault(("rightItem", c), {})[tick] = (v, "linear")
                if "y" in raw.get("rightItem", {}):
                    tracks.setdefault(("rightItem", "y"), {})[tick] = (rig.ch(pose, "rightItem", "y"), "linear")
    return tracks


def packed(name, made=None):
    with open(os.path.join(OUT, name + ".json"), encoding="utf-8") as handle:
        emote = json.load(handle)["emote"]
    tracks = made or {}
    for move in emote["moves"] if made is None else ():
        for part in PARTS:
            for channel, value in (move.get(part) or {}).items():
                if channel in CHANNELS:
                    tracks.setdefault((part, channel), {})[move["tick"]] = (value, move["easing"])
    values = []
    for (part, channel), frames in sorted(tracks.items()):
        if all(abs(v) < 1e-6 for v, _ in frames.values()):
            # a part held at nothing is still held: one keyframe says so (its weight)
            if channel != "pitch":
                continue
        # what the straight line between two kept keyframes already says is left out
        ticks = sorted(frames)
        keep, last = [ticks[0]], 0
        for i in range(1, len(ticks)):
            if i == len(ticks) - 1:
                keep.append(ticks[i])
                break
            t0, t1 = ticks[last], ticks[i + 1]
            line = all(frames[ticks[k]][1] == "linear" for k in range(last + 1, i + 2)) and all(
                abs(frames[t0][0] + (frames[t1][0] - frames[t0][0]) * (ticks[k] - t0) / (t1 - t0) - frames[ticks[k]][0]) < NEAR.get(channel, 0.35)
                for k in range(last + 1, i + 1))
            if not line:
                keep.append(ticks[i])
                last = i
        values += [PARTS.index(part), CHANNELS.index(channel), len(keep)]
        for tick in keep:
            value, easing = frames[tick]
            values += [int(tick) if tick == int(tick) else float(tick), round(float(value), 2), EASINGS.index(easing) if easing in EASINGS else 0]
    return values, (int(emote["endTick"]), int(emote.get("returnTick", 0)) if emote.get("isLoop") else -1)


def java(own):
    with open(os.path.join(JAVA, "npc/WarlordRules.java"), encoding="utf-8") as handle:
        used = set(re.findall(r'"((?:sword|style_brawler)_[a-z0-9_]+)"', handle.read()))
    names = sorted(own) + sorted(used)
    out = ["package com.hexhaki.piece.client.npc;", "", "/**",
           " * Generated by tools/warlord_anims.py (do not edit): every clip the warlords use, made for their straight arms, packed as SwordPoses packs",
           " * its own (part, channel, keyframe count, then tick, value, easing each); parts " + ", ".join(PARTS) + ".",
           " */", "final class WarlordPoses {", "    private WarlordPoses() {", "    }", "", "    static float[] of(String name) {",
           "        return switch (name) {"]
    out += [f'            case "{n}" -> w{i}();' for i, n in enumerate(names)] + ["            default -> null;", "        };", "    }", ""]
    timing = {}
    for i, n in enumerate(names):
        values, timing[n] = packed(n, straight(n) if n in used else None)
        text = ", ".join(f"{v}F" if isinstance(v, float) else str(v) for v in values)
        out += [f"    /** {n} ({timing[n][0]} ticks) */", f"    private static float[] w{i}() {{", f"        return new float[] {{{text}}};", "    }", ""]
    out += ["    /** {its length (ticks), the tick its loop goes back to (-1: no loop)} of each clip the warlords use, or null. */",
            "    static int[] timing(String name) {", "        return switch (name) {"]
    out += [f'            case "{n}" -> new int[] {{{a}, {b}}};' for n, (a, b) in sorted(timing.items())]
    out += ["            default -> null;", "        };", "    }", "}"]
    with open(os.path.join(ROOT, "tools/npc_skins.py"), encoding="utf-8") as handle:
        notice = [line for line in handle.read().split("\n")[:9] if line.startswith("#") and not line.startswith("#!")]
    head = "/*\n" + "\n".join((" * " + line[1:].strip()).rstrip() for line in notice) + "\n */\n"
    path = os.path.join(JAVA, "client/npc/WarlordPoses.java")
    with open(path, "w", encoding="utf-8") as handle:
        handle.write(head + "\n".join(out) + "\n")
    print(path, len(names), "clips,", os.path.getsize(path), "bytes")


if __name__ == "__main__":
    java(write())

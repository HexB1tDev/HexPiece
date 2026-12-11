#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""5.2.8: the Soru Soru no Mi's animations (the owner's input/soru spec: "Simple player animations except X's; they end the instant the
ability ends").

Writes src/main/resources/assets/hexhaki/player_animation/soru_<move>.json in tools/gura_anims.py's conventions (no leg, never the head;
the body only by its turn, side tilt and waist bend):
- soru_beam: M1 held, Prometheus's fire: a swipe of the right hand across (commanding him), then the arm held out pointing where the
  fire goes (held as long as M1 is: server/SoruMoves clears it the tick the fire stops, the owner: "no lingering poses ... no
  additional recovery animations");
- soru_point: the right click, Zeus's barrage: the left hand reaches up and grabs Zeus, swings him forward and holds him out pointed
  at the foes (the owner: "the player grabs Zeus and points him ... left arm extended"), a kick of the arm with each bolt;
- soru_grab / soru_pull: Soul Pocus (the owner: "arm fully forward, like on their face, basically, and then just the
  animation that is on the Guruguranomi end move that the arm bends a little ... when it bends, it's pulling the soul out"): the arm
  thrust out at the face, then the Gura ultimate's release pose (the arm dropping to -80 and its elbow giving) tugging, held while the
  soul comes out (twenty seconds at most, a player's, after 5.3.7), cleared the tick it ends;
- soru_heaven (5.2.9): V, Heavenly Fire: the arm raised as Prometheus swells over the head, then thrown forward, pointing while he flies;
- soru_blitz (5.3.1): N, Heavenly Feuer Blitz (the owner: "Extend both arms forward"): both arms thrust out at the storm and held,
  straining, as long as it rages (server/SoruMoves clears it the tick it ends);
- soru_napoleon, soru_napoleon_back (5.3.2): X, Napoleon: the spec's eight steps (hat off the head, looked at, his blade snapping out,
  a start back, the grip, the Kanabo's stance) and back again, the right wrist keyed (rightItem) as the swords' clips key it;
- soru_ride (5.3.0): B, Thundercloud Rider (the owner: "Simple standing or riding pose"): standing on Zeus, the arms a little out from
  the sides for balance and the body leaning a touch into the flight, a slow sway, looped as long as the ride lasts (cleared the tick
  the rider gets off; the legs are the player's own, their stride stilled by client/soru/SoruFx).

Usage: python3 tools/soru_anims.py
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

from gura_anims import ARMS, REST, write_parts  # noqa: E402
from style_anims import WRITTEN, arm, p  # noqa: E402

RIGHT = ("body", "torso", "rightArm")
LEFT = ("body", "torso", "leftArm")


def beam():
    across = p(rightArm=arm(-70, -48, -18, -30), body={"yaw": -22, "bend": 4})
    swept = p(rightArm=arm(-84, 34, 8, -6), body={"yaw": 16, "bend": 6})
    point = p(rightArm=arm(-90, 4, 4, -4), body={"yaw": 10, "bend": 4})
    beats = [(0, "linear", REST), (3, "outsine", across), (6, "outexpo", swept), (11, "inoutsine", point)]
    # held out as long as the fire pours (its hand steady, a slight push with Prometheus's roar)
    t = 11
    sign = 1
    while t < 120:
        t += 8
        beats.append((t, "inoutsine", p(point, rightArm={"pitch": -90 - 2 * sign}, body={"bend": 4 + sign})))
        sign = -sign
    write_parts("soru_beam", 124, beats + [(124, "inoutsine", REST)],
                "Soru Soru: Prometheus's fire: a swipe across, then the arm held out pointing where it burns.", RIGHT)


def point():
    reach = p(leftArm=arm(-160, 22, -10, -20), body={"yaw": 18, "bend": 2})
    grabbed = p(leftArm=arm(-150, 10, -8, -46), body={"yaw": 14, "bend": 4})
    out = p(leftArm=arm(-92, -6, -4, -4), body={"yaw": -18, "bend": 6})
    kick = p(out, leftArm={"pitch": -100, "bend": -12}, body={"yaw": -20, "bend": 8})
    beats = [(0, "linear", REST), (4, "outsine", reach), (7, "insine", grabbed), (11, "outexpo", out)]
    # a kick of the arm with each bolt (server/SoruMoves.Barrage: on 12, 15, 18, 21, 24)
    for t in (12, 15, 18, 21, 24):
        beats.append((t, "outexpo", kick))
        beats.append((t + 2, "inoutsine", out))
    beats.append((34, "inoutsine", REST))
    write_parts("soru_point", 34, beats, "Soru Soru: Zeus grabbed by the left hand and pointed at the foes, a kick with each bolt.", LEFT)


GRAB = p(rightArm=arm(-96, 6, 4, -2), body={"yaw": 24, "bend": 10})


def pocus():
    wind = p(rightArm=arm(-40, 10, 10, -50), body={"yaw": -10, "bend": 2})
    write_parts("soru_grab", 8, [(0, "linear", REST), (2, "insine", wind), (5, "outexpo", GRAB), (8, "inoutsine", p(GRAB, rightArm={"pitch": -94}))],
                "Soru Soru: Soul Pocus: the hand thrust out onto the face.", RIGHT)
    # the Gura ultimate's end (gura_ult_release ticks 2 to 14: the arm out, dropping to -80 and -78) with the elbow giving: the pull
    pulled = p(GRAB, rightArm={"pitch": -80, "bend": -34}, body={"yaw": 30, "bend": 18})
    beats = [(0, "constant", p(GRAB, rightArm={"pitch": -94})), (5, "outback", pulled)]
    t = 5
    sign = 1
    while t < 400:
        t += 5
        beats.append((t, "inoutsine", p(pulled, rightArm={"pitch": -78 - 3 * sign, "bend": -34 - 6 * sign}, body={"bend": 18 + 2 * sign})))
        sign = -sign
    # 5.3.7: held as long as the longest pull (twenty seconds from a player: the owner's "double the time")
    write_parts("soru_pull", 404, beats + [(404, "inoutsine", pulled)],
                "Soru Soru: Soul Pocus: the elbow gives and the soul is pulled out, tugging.", RIGHT)


def heaven():
    """5.2.9, V, Heavenly Fire (the owner: "Raise one arm upwards before pointing it forward"): the right arm thrown up to the sky as
    Prometheus rises and swells (5), held, straining, as the sun grows over the head; a wind back over the shoulder (22) and the throw,
    the arm pointing where he goes (25), held while he flies (server/SoruMoves clears it the tick he lands)."""
    up = p(rightArm=arm(-172, 6, 10, -4), body={"yaw": -6, "bend": -4})
    strain = p(up, rightArm={"pitch": -176, "roll": 12}, body={"bend": -5})
    wind = p(rightArm=arm(-196, 10, 14, -26), body={"yaw": -14, "bend": -7})
    thrown = p(rightArm=arm(-92, 4, 4, -4), body={"yaw": 12, "bend": 8})
    beats = [(0, "linear", REST), (5, "outback", up)]
    t = 5
    sign = 1
    while t < 19:
        t += 4
        beats.append((t, "inoutsine", strain if sign > 0 else up))
        sign = -sign
    beats += [(22, "inoutsine", wind), (25, "outexpo", thrown)]
    # held pointing while he flies (up to SoruRules.HEAVEN_FLIGHT_MOST ticks), a settle and the slightest push
    beats += [(32, "inoutsine", p(thrown, rightArm={"pitch": -90}, body={"bend": 6})), (60, "inoutsine", p(thrown, rightArm={"pitch": -88}, body={"bend": 5}))]
    write_parts("soru_heaven", 60, beats, "Soru Soru: Heavenly Fire: the arm raised as Prometheus swells, then thrown forward, pointing.", RIGHT)


def blitz():
    thrust = p(rightArm=arm(-88, 10, 4, -6), leftArm=arm(-88, -10, -4, -6), body={"bend": 7})
    wound = p(rightArm=arm(-70, 14, 10, -40), leftArm=arm(-70, -14, -10, -40), body={"bend": 2})
    beats = [(0, "linear", REST), (4, "insine", wound), (8, "outexpo", thrust)]
    # held at the storm the whole time (soru/SoruRules.blitzLength: 152 ticks), straining against it
    t = 8
    sign = 1
    while t < 150:
        t += 10
        beats.append((t, "inoutsine", p(thrust, rightArm={"pitch": -88 - 3 * sign}, leftArm={"pitch": -88 + 3 * sign},
                                        body={"bend": 7 + sign})))
        sign = -sign
    write_parts("soru_blitz", 156, beats + [(156, "inoutsine", REST)],
                "Soru Soru: Heavenly Feuer Blitz: both arms thrust at the storm and held, straining, as long as it rages.", ARMS)


def ride():
    stance = p(rightArm=arm(-10, 4, 20, -16), leftArm=arm(-10, -4, -20, -16), body={"bend": 4})
    sway_r = p(stance, rightArm={"roll": 23, "pitch": -12}, leftArm={"roll": -17, "pitch": -8}, body={"roll": 2, "bend": 5})
    sway_l = p(stance, rightArm={"roll": 17, "pitch": -8}, leftArm={"roll": -23, "pitch": -12}, body={"roll": -2, "bend": 5})
    beats = [(0, "linear", REST), (8, "outsine", stance), (18, "inoutsine", sway_r), (28, "inoutsine", stance), (38, "inoutsine", sway_l),
             (48, "inoutsine", stance)]
    write_parts("soru_ride", 48, beats, "Soru Soru: Thundercloud Rider: standing on Zeus, arms a little out for balance, a slow sway (looped).",
                ARMS)
    # looped from the stance (tick 8) for as long as the ride lasts: server/SoruMoves clears it the tick the rider gets off
    data = WRITTEN["soru_ride"]
    data["emote"]["isLoop"] = True
    data["emote"]["returnTick"] = 8
    import json
    path = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources", "assets", "hexhaki", "player_animation",
                        "soru_ride.json")
    with open(path, "w", encoding="utf-8") as handle:
        json.dump(data, handle, indent=1)
        handle.write("\n")


ITEM = ("pitch", "yaw", "roll", "y")
# 5.3.2: the Kanabo's idle, first frame (sword_idle_mace.json, tick 0): Napoleon's X ends exactly on it, where the Kanabo's own
# animations take over (the owner's spec: "Transition directly into the existing Kanabo heavy weapon combat stance")
MACE_IDLE = p(rightArm=arm(-49.06, 7.94, 14.5, -105.03), leftArm=arm(9, 0, -6, -8), body={"yaw": -4, "bend": 1},
              rightItem={"pitch": 10, "yaw": 16, "roll": 9.03, "y": 0})


def napoleon_idle():
    """5.3.3: Napoleon's own idle's first frame (sword_idle_napoleon.json, tools/napoleon_clips.py: the Kanabo's, his sword arm eased
    out so his great guard clears the head): the X ends on it, as the client plays it for him."""
    path = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources", "assets", "hexhaki",
                        "player_animation", "sword_idle_napoleon.json")
    sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
    import anim
    first = anim.load(path).pose(0.0)
    arm_now = {k: round(first["rightArm"][k], 2) for k in ("pitch", "yaw", "roll", "bend")}
    item = {k: round(first["rightItem"][k], 2) for k in ("pitch", "yaw", "roll")}
    item["y"] = 0
    return p(MACE_IDLE, rightArm=arm_now, rightItem=item)


def write_held(name, duration, beats, description, parts):
    """write_parts with the right wrist keyed too (client/sword/SwordLayer.hand turns what the hand holds by rightItem): Napoleon in the
    hand through his X. No beat on tick 0: every part eases out of whatever the player was doing (tools/style_anims.py's EASE_IN)."""
    write_parts(name, duration, beats, description, parts)
    data = WRITTEN[name]
    moves = data["emote"]["moves"]
    for tick, easing, q in beats:
        item = q.get("rightItem", {})
        for channel in ITEM:
            moves.append({"tick": tick, "easing": easing, "rightItem": {channel: round(float(item.get(channel, 0.0)), 3)}})
    moves.sort(key=lambda m: m["tick"])
    import json
    path = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources", "assets", "hexhaki", "player_animation",
                        name + ".json")
    with open(path, "w", encoding="utf-8") as handle:
        json.dump(data, handle, indent=1)
        handle.write("\n")


# 5.3.2: Napoleon in the hand through his X (solved with tools/napoleon_preview.py's chains, the fist holding his brim over the
# right ear as soru/NapoleonRules.BRIM and HOLD_TURN lay it): N_GRAB takes him on the head (the arm straight up beside it, the wrist
# straight: the worn hat as it lies in the fist, 1.5 cm off); N_LIFT has him off the head, out to the right; N_LOOK holds him up
# before the face, his skull to the eyes; N_SETTLE holds him by the brim at his fighting size, his blade up, his skull out to the
# right as the Kanabo's stance has it; N_HANDLE has the fist on his handle with him about where N_SETTLE held him (his guard 3 cm
# off), so the regrip slides the hand and leaves him nearly still
N_GRAB = p(rightArm=arm(-180.3, -35.5, 8.1, 0.4), leftArm=arm(0, 0, -4, -4), body={"yaw": 0, "bend": 0},
           rightItem={"pitch": 0.0, "yaw": 0.0, "roll": 0.0})
N_LIFT = p(N_GRAB, rightArm=arm(-176.9, -31.2, -12.3, -1.0), rightItem={"pitch": 1.6, "yaw": -2.9, "roll": 1.1})
N_LOOK = p(rightArm=arm(-124.6, 4.3, 101.9, -9.9), leftArm=arm(0, 0, -4, -4), body={"yaw": 0, "bend": 3},
           rightItem={"pitch": 1.6, "yaw": -71.6, "roll": 62.0})
# N_SWING: between N_LIFT and N_LOOK, the arm let down out to the side before it brings him across before the face (a straight blend
# of the two swings the forearm through the head: tools/anim.lint, build.py's check_animations); the wrist halfway turned
N_SWING = p(rightArm=arm(-135.5, -9.9, 11.2, -6.3), leftArm=arm(0, 0, -4, -4), body={"yaw": 0, "bend": 1.5},
            rightItem={"pitch": 1.6, "yaw": -44.1, "roll": 37.6})
N_SETTLE = p(rightArm=arm(-28.7, -22.0, 3.0, -67.7), leftArm=arm(-8, 4, -8, -14), body={"yaw": 2, "bend": -2},
             rightItem={"pitch": -73.2, "yaw": -21.7, "roll": 74.8})
N_HANDLE = p(N_SETTLE, rightArm=arm(-54.8, -22.9, 5.8, -0.6), leftArm=arm(4, 2, -6, -10),
             rightItem={"pitch": 0.8, "yaw": 14.4, "roll": 18.0})


def napoleon():
    """5.3.2, X, the hat into the blade (the owner's spec, eight steps; soru/NapoleonRules's clock, 54 ticks): (1) the right hand up to
    the head; (2) it takes him by his brim over the right ear at 9 and lifts him off over 4; (3) he is held up before the face and
    looked at; (4) a tremble as his face turns angry (22 to 27); (5, 6) a jolt as his blade shoots out with the snap (27); (7) a start backwards, the
    upper body pulled back, him turned out (to 34); (8) the hand slides from his brim to his handle (34 to 40); (9) into the Kanabo's
    stance, ending exactly on its idle's first frame (54)."""
    reach = p(rightArm=arm(-150, -30, 4, -30), leftArm=arm(0, 0, -4, -4), body={"yaw": 0, "bend": -1},
              rightItem={"pitch": 0, "yaw": 0, "roll": 0})
    beats = [(5, "insine", reach), (9, "outsine", N_GRAB), (13, "inoutsine", N_LIFT), (16, "inoutsine", N_SWING),
             (18, "inoutsine", N_LOOK),
             (20, "inoutsine", p(N_LOOK, rightItem={"pitch": 4.6}, rightArm={"pitch": -123.1})), (22, "inoutsine", N_LOOK)]
    # (4) his face turning angry: the hand shudders with him
    sign = 1
    for t in (23, 24, 25, 26):
        beats.append((t, "inoutsine", p(N_LOOK, rightItem={"roll": 62.0 + 4 * sign, "pitch": 1.6 - 2 * sign},
                                        rightArm={"pitch": -124.6 + 1.5 * sign})))
        sign = -sign
    # (5, 6) the blade shoots out: the arm kicked down by it; (7) the start backwards, him turned out
    jolt = p(N_LOOK, rightArm={"pitch": -116.6, "bend": -14}, body={"bend": -2})
    start = p(rightArm=arm(-76.7, -8.9, 52.5, -38.8), leftArm=arm(-24, 10, -14, -34), body={"yaw": 4, "bend": -8},
              rightItem={"pitch": -35.8, "yaw": -46.7, "roll": 68.4})
    idle = napoleon_idle()  # 5.3.3: his own Kanabo stance (tools/napoleon_clips.py)
    beats += [(27, "outexpo", jolt), (30, "outback", start), (34, "inoutsine", N_SETTLE), (40, "inoutsine", N_HANDLE),
              (44, "inoutsine", p(idle, rightArm={"pitch": idle["rightArm"]["pitch"] - 1, "bend": -80}, body={"bend": 1})),
              (54, "inoutsine", idle)]
    # 5.3.3: the last frame held CLIP_HOLD (10) ticks past the X's 54: the server lets the clip go once the Kanabo's stance is under it
    # (soru/NapoleonRules.HANDOVER), so it never runs out first (the owner: "it flashes forward ... Just one frame")
    write_held("soru_napoleon", 54 + 10, beats, "Soru Soru: Napoleon's X: the hat taken off the head by the brim, looked at, his blade "
               "snapping out, a start back, the grip taken on his handle, into the Kanabo's stance.", ARMS)


def napoleon_back():
    """5.3.2, X again, the blade into the hat (soru/NapoleonRules: 28 ticks): from the Kanabo's stance he is brought up before him by
    his handle (4), the hand slides to his brim (4 to 7), his blade goes back into his crown (7 to 10) as he grows back to the worn
    size and is turned to the face, calm at 11; the arm drops out to the side (15) and lifts him over the head (17) and sets him on
    it, letting go at 21; the arm comes away out to the side (24) and down by 28, never through the head."""
    reach = p(rightArm=arm(-150, -30, 4, -30), leftArm=arm(0, 0, -4, -4), body={"yaw": 0, "bend": -1},
              rightItem={"pitch": 0, "yaw": 0, "roll": 0})
    beats = [(4, "inoutsine", N_HANDLE), (7, "inoutsine", N_SETTLE), (11, "inoutsine", N_LOOK), (14, "inoutsine", N_LOOK),
             (15, "inoutsine", N_SWING), (17, "inoutsine", N_LIFT), (21, "inoutsine", N_GRAB), (24, "inoutsine", reach),
             (28, "inoutsine", REST)]
    write_held("soru_napoleon_back", 28, beats, "Soru Soru: Napoleon's X again: taken by the brim, his blade back into his crown, "
               "turned to the face, set back on the head by the brim, the arm down.", ARMS)


def main():
    napoleon()
    napoleon_back()
    beam()
    point()
    pocus()
    heaven()
    ride()
    blitz()
    names = sorted(n for n in WRITTEN if n.startswith("soru_"))
    print(f"wrote {len(names)} Soru animations: {', '.join(names)}")


if __name__ == "__main__":
    main()

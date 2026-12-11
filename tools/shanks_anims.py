#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""4.6.5: Shanks's own Conqueror clips (the owner, of the players' clips on him: "How the fuck can you say that shit looks good ... Have
you seen the fucking body"). The players' clips are made for a body with elbows and two arms; an NPC is drawn without bendy-lib (each
limb straight at its pitch plus 45% of its bend: client/npc/SeaFighterRenderer), and Shanks has no left arm: on him the players' charge
laid a straight arm across his face and the friendly win pushed a block of an arm at the camera over his chest. These are made for his
body as it is drawn: the RIGHT ARM ONLY (no left arm, it is never drawn), the body's bend and turn, never the head (POINT ONE: the upper
body only), no elbow bend (what is keyed is what is drawn).

  shanks_charge  standing his ground: chest out, the arm a little back and out, a slow breath (loops)
  shanks_clash   pushing his will: the open hand thrust at the foe, the right shoulder in, leaning into it, straining (loops)
  shanks_win     the hand raised beside his head (his easy greeting), standing tall, turned a touch: the chest and the cloak seen
  shanks_lose    blown back: leaning back from the blast, the arm flung back and out

Writes src/main/resources/assets/hexhaki/player_animation/shanks_*.json, then client/npc/ConquerorPoses.java (tools/conqueror_poses.py).
Conventions (PlayerAnimator, degrees): arm pitch - raises forward (-90 level, -180 straight up), + swings back; right arm roll + out to
the side while it hangs, IN toward the head once it is raised past level (so a raised hand goes out with roll -); body yaw + turns left (the right shoulder comes forward); body bend + hunches forward.

Usage: python3 tools/shanks_anims.py
"""
import json
import os
import subprocess
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "src/main/resources/assets/hexhaki/player_animation")


def arm(pitch=0.0, yaw=0.0, roll=0.0):
    return {"pitch": float(pitch), "yaw": float(yaw), "roll": float(roll), "bend": 0.0}


def body(bend=0.0, yaw=0.0):
    return {"bend": float(bend), "yaw": float(yaw)}


def write(name, end, beats, description, loop_from=None):
    moves = []
    for tick, easing, b, a in beats:
        moves.append({"tick": tick, "easing": easing, "body": b, "rightArm": a})
    emote = {"beginTick": 0, "endTick": end, "stopTick": end, "isLoop": loop_from is not None,
             "returnTick": loop_from if loop_from is not None else 0, "degrees": True, "easeBeforeKeyframe": True, "moves": moves}
    data = {"version": 3, "name": name, "author": "HexPiece 4.6.5", "description": description, "emote": emote}
    with open(os.path.join(OUT, name + ".json"), "w", encoding="utf-8") as handle:
        json.dump(data, handle, indent=1)
        handle.write("\n")


REST = (body(), arm())


def main():
    stand = (body(-4, 6), arm(12, 0, 14))
    breath = (body(-6, 6), arm(14, 0, 15))
    write("shanks_charge", 48, [
        (0, "linear", *REST),
        (8, "outquad", *stand),
        (28, "inoutsine", *breath),
        (48, "inoutsine", *stand),
    ], "Shanks charging his Conqueror's Haki: standing his ground, chest out, the arm a little back and out, a slow breath.", loop_from=8)
    push = (body(16, 14), arm(-92, 4, 2))
    strain = (body(19, 16), arm(-97, 4, 3))
    write("shanks_clash", 46, [
        (0, "linear", *REST),
        (6, "outquad", *push),
        (16, "inoutsine", *strain),
        (26, "inoutsine", *push),
        (36, "inoutsine", *strain),
        (46, "inoutsine", *push),
    ], "Shanks in a Conqueror's clash: the open hand thrust at the foe, the right shoulder in, leaning into it, straining.", loop_from=6)
    write("shanks_win", 76, [
        (0, "linear", body(16, 14), arm(-92, 4, 2)),
        (7, "outquad", body(-4, 12), arm(-150, 0, -34)),
        (12, "inoutsine", body(-3, 12), arm(-146, 0, -30)),
        (60, "inoutsine", body(-3, 12), arm(-148, 0, -32)),
        (76, "inoutsine", body(0, 8), arm(-10, 0, 10)),
    ], "Shanks winning a Conqueror's clash: the hand raised beside his head, standing tall, turned a touch toward the one he beat.")
    write("shanks_lose", 60, [
        (0, "linear", body(16, 14), arm(-92, 4, 2)),
        (4, "outquad", body(-18, -10), arm(34, 0, 46)),
        (14, "inoutsine", body(-14, -8), arm(26, 0, 38)),
        (60, "inoutsine", body(-10, -6), arm(18, 0, 26)),
    ], "Shanks losing a Conqueror's clash: blown back, leaning back from the blast, the arm flung back and out.")
    subprocess.run([sys.executable, os.path.join(ROOT, "tools", "conqueror_poses.py")], check=True)


if __name__ == "__main__":
    main()

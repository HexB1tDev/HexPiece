#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""4.8.4: the human's flight on the phoenix's wings posed by its own clips, for tools/preview/PhoenixPreview's f-* scenes (--frames=):
each frame the figure's boxes (tools/sword_rig.py, the game's chain: bendy-lib's halves), each arm's frame (blocks: x across as the
arm's own x, y down it, z behind) and the body's, as client/phoenix/PhoenixFx.armWings and tail draw from, in the preview's world (E:
the player facing -z, its right +x, blocks), and the model's down in each arm's frame (the wings' droop).

Usage: python3 tools/phoenix_flight_frames.py <out.txt> <clip> <first tick> <last tick> <step> [head]
  <clip> a player_animation name (src/main/resources/assets/hexhaki/player_animation/<clip>.json); [head] the head's extra pitch
  (degrees) as client/phoenix/PhoenixFlightClient's lean keeps it looking ahead ("lean": the body's own pitch, else a number)

Each line: tick, then 3 frames (left arm, right arm, body) of 12 numbers (3 x 4 row-major), the two droops (downX, downZ each), then
the boxes: count, then per box its part (0 head, 1 torso, 2 right arm, 3 left arm, 4 right leg, 5 left leg) and 8 corners."""
import os
import sys

import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import anim  # noqa: E402
import sword_rig as rig  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
CLIPS = os.path.join(ROOT, "src", "main", "resources", "assets", "hexhaki", "player_animation")
PART_ID = {"head": 0, "torso": 1, "rightArm": 2, "leftArm": 3, "rightLeg": 4, "leftLeg": 5}


def frames(pose):
    layer = rig.layer_to_entity(pose)
    out = []
    downs = []
    model_down = layer[:3, :3] @ np.array([0.0, 1.0, 0.0])
    for name in ("leftArm", "rightArm"):
        m = layer @ rig.part_matrix(pose, name, rig.ARM_PIVOT[name]) @ rig.sc(16.0)
        out.append(m[:3, :4])
        local = np.linalg.inv(m[:3, :3]) @ model_down
        local /= max(1e-9, np.linalg.norm(local))
        downs.append((local[0], local[2]))
    body = layer @ rig.part_matrix(pose, "torso", (0, 0, 0)) @ rig.sc(16.0)
    out.append(body[:3, :4])
    return out, downs


def main():
    out_path, clip, first, last, step = sys.argv[1], sys.argv[2], float(sys.argv[3]), float(sys.argv[4]), float(sys.argv[5])
    head = sys.argv[6] if len(sys.argv) > 6 else None
    a = anim.load(os.path.join(CLIPS, clip + ".json"))
    lines = []
    t = first
    while t <= last + 1e-9:
        tick = t % a.length() if a.loop and a.length() > 0 else t
        pose = a.pose(tick)
        if head is not None:
            extra = pose.get("body", {}).get("pitch", 0.0) if head == "lean" else float(head)
            pose["head"]["pitch"] = pose["head"].get("pitch", 0.0) + extra
        fs, downs = frames(pose)
        nums = [t]
        for m in fs:
            nums += list(np.asarray(m).reshape(-1))
        for d in downs:
            nums += list(d)
        boxes = rig.boxes(pose, "wide")
        nums.append(len(boxes))
        for part, corners in boxes:
            nums.append(PART_ID[part])
            for c in corners:
                nums += list(c)
        lines.append(" ".join(f"{float(v):.5f}" for v in nums))
        t += step
    with open(out_path, "w", encoding="utf-8") as h:
        h.write("\n".join(lines) + "\n")
    print(f"{len(lines)} frames of {clip}")


if __name__ == "__main__":
    main()

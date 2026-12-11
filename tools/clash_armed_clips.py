#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The owner (after 4.8.2: "If you're holding a weapon, there should be no animation of in terms of the arms ... on the Conqueror's clash
... So just animate the legs and the body, just leave the arms in the position alone, so that it can have the blades like normal
animations"): each clash clip (the clash, the two will's winning poses, the overwhelmed one) written again as <name>_armed.json with
every arm's key left out (the body, the torso and the legs as they are); server/ConquerorClash plays those to a player with anything in
the hand.

Usage: python3 tools/clash_armed_clips.py
"""
import json
import os

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DIR = os.path.join(ROOT, "src", "main", "resources", "assets", "hexhaki", "player_animation")
CLIPS = ("conqueror_clash", "conqueror_will_friendly", "conqueror_will_dark", "conqueror_clash_overwhelmed")
ARMS = ("rightArm", "leftArm", "rightItem", "leftItem")


def main():
    for name in CLIPS:
        with open(os.path.join(DIR, name + ".json"), encoding="utf-8") as h:
            data = json.load(h)
        moves = []
        for m in data["emote"]["moves"]:
            kept = {k: v for k, v in m.items() if k not in ARMS}
            if any(k not in ("tick", "easing", "turn") for k in kept):
                moves.append(kept)
        data["emote"]["moves"] = moves
        data["name"] = name + "_armed"
        data["description"] = data.get("description", "") + " (A weapon in hand: the arms left to it.)"
        with open(os.path.join(DIR, name + "_armed.json"), "w", encoding="utf-8") as h:
            json.dump(data, h, indent=1)
            h.write("\n")
        print("wrote", name + "_armed", len(moves), "keys")


if __name__ == "__main__":
    main()

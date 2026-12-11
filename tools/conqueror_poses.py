#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""4.6.5: the players' own Conqueror clips for an NPC (Shanks: npc/ShanksRules.CLIPS), as tools/style_anims.java_poses packs a style's:
client/npc/ConquerorPoses.java, read from src/main/resources/assets/hexhaki/player_animation/<clip>.json exactly as the players play them
(upper body: tools/conqueror_anims.py writes them), with each clip's length and loop (endTick, returnTick) for the renderer.

Usage: python3 tools/conqueror_poses.py
"""
import json
import os
import re
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import style_anims as sa  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
CLIPS_JAVA = os.path.join(ROOT, "src/main/java/com/hexhaki/piece/npc/ShanksRules.java")


def clips():
    text = open(CLIPS_JAVA, encoding="utf-8").read()
    body = re.search(r"CLIPS = \{(.*?)\};", text, re.S).group(1)
    return [n for n in re.findall(r'"([^"]*)"', body) if n]


def main():
    names = clips()
    timing = {}
    for name in names:
        with open(os.path.join(sa.OUT, name + ".json"), encoding="utf-8") as handle:
            data = json.load(handle)
        sa.WRITTEN[name] = data
        emote = data["emote"]
        timing[name] = (int(emote["endTick"]), int(emote.get("returnTick", 0)) if emote.get("isLoop") else -1)
    sa.java_poses(names, "ConquerorPoses", "tools/conqueror_poses.py",
                  "Shanks's own Conqueror clips (npc/ShanksRules.CLIPS, tools/shanks_anims.py), for NPCs")
    path = os.path.join(ROOT, "src/main/java/com/hexhaki/piece/client/npc/ConquerorPoses.java")
    text = open(path, encoding="utf-8").read().rstrip()
    assert text.endswith("}")
    method = ["", "    /** {its length (ticks), the tick its loop goes back to (-1: no loop)} of each clip, or null. */",
              "    static int[] timing(String name) {", "        return switch (name) {"]
    for name in names:
        end, back = timing[name]
        method.append(f'            case "{name}" -> new int[] {{{end}, {back}}};')
    method += ["            default -> null;", "        };", "    }", "}"]
    with open(path, "w", encoding="utf-8") as handle:
        handle.write(text[:-1].rstrip() + "\n" + "\n".join(method) + "\n")
    print(path, timing)


if __name__ == "__main__":
    main()

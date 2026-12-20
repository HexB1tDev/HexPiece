# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The Suna Suna no Mi: HexB1tDev's Suna pack packed for the game.

The pack (input/suna/HexPiece-Suna-Suna-no-Mi-Complete.zip, kept unaltered) holds the fruit's runtime resources under
overlay/src/main/resources/ beside the editor's Photon projects, a motion preview and the integration notes. Only the runtime
resources go into the jar:

    assets/hexhaki/player_animation/suna_*.json   the twelve player clips, each head key left out (the player's head always follows
                                                  the look: no clip of a fruit keys it); the legs only where the body kneels or
                                                  braces (Desert Girasole and Ground Death), as they came
    assets/hexhaki/sounds/piece/suna/*.ogg        the eleven sounds (sounds.json names them piece.suna.*)
    assets/hexpiece/fx/suna/*.fx                  the seventeen Photon effects (client/suna/SandPhoton plays them when Photon is
                                                  installed; the sand meshes draw without it)
    assets/hexpiece/textures/particle/suna/*.png  the effects' eight particle textures

The fruit's icon and item model live in src/main/resources as every fruit's do. The Photon projects (.fxproj), the resource pack zip,
the preview video, the notes and the pack's offline tests never reach the jar.

Usage: python3 tools/suna_bake.py OUT_DIR   (writes the files there and prints each)
"""
import json
import os
import sys
import zipfile

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
PACK = os.path.join(ROOT, "input", "suna", "HexPiece-Suna-Suna-no-Mi-Complete.zip")
OVERLAY = "overlay/src/main/resources/"
CLIPS = "assets/hexhaki/player_animation/"
# What the bake takes from the overlay (prefix, suffix)
RUNTIME = ((CLIPS + "suna_", ".json"), ("assets/hexhaki/sounds/piece/suna/", ".ogg"), ("assets/hexpiece/fx/suna/", ".fx"),
           ("assets/hexpiece/textures/particle/suna/", ".png"))
# The clips whose legs stay keyed: the body kneels (Ground Death) or braces low over the pit (Desert Girasole)
LEGS = ("suna_ground_death", "suna_girasole")
LEG_PARTS = ("leftLeg", "rightLeg")


def headless(data, legs):
    """A player clip's bytes with every head key left out (and every leg key unless {@code legs}), a move keying nothing else dropped,
    its keys and their order kept."""
    clip = json.loads(data.decode("utf-8"))
    emote = clip.get("emote", clip)
    dropped = ("head",) if legs else ("head",) + LEG_PARTS
    moves = []
    for move in emote.get("moves", []):
        move = {k: v for k, v in move.items() if k not in dropped}
        if any(k not in ("tick", "easing", "turn") for k in move):
            moves.append(move)
    emote["moves"] = moves
    return json.dumps(clip, separators=(",", ":")).encode("utf-8")


def assets():
    """{jar entry: bytes}."""
    out = {}
    with zipfile.ZipFile(PACK) as z:
        for info in z.infolist():
            if info.is_dir() or not info.filename.startswith(OVERLAY):
                continue
            name = info.filename[len(OVERLAY):]
            if not any(name.startswith(p) and name.endswith(s) for p, s in RUNTIME):
                continue
            data = z.read(info)
            if name.startswith(CLIPS):
                clip = name[len(CLIPS):-len(".json")]
                data = headless(data, clip in LEGS)
            out[name] = data
    return out


def main():
    if len(sys.argv) < 2:
        raise SystemExit(__doc__)
    out = sys.argv[1]
    for name, data in sorted(assets().items()):
        path = os.path.join(out, name)
        os.makedirs(os.path.dirname(path), exist_ok=True)
        with open(path, "wb") as h:
            h.write(data)
        print(name, len(data))


if __name__ == "__main__":
    main()

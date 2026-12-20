# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The Jiki Jiki no Mi: HexB1tDev's Jiki pack packed for the game.

The pack (input/jiki_v2/HexPiece-Jiki-Jiki-no-Mi.zip, kept unaltered) holds the fruit's runtime resources under
overlay/src/main/resources/ beside the editor archive, the Photon projects, the integration notes and the pack's offline tests. Only
the runtime resources go into the jar:

    assets/hexhaki/player_animation/scrap_*.json         the eleven player clips, each head key left out (the player's head always
                                                         follows the look: no clip of a fruit keys it); no clip keys a leg
    assets/hexhaki/player_animation/scrap_boots.json     Rocket Boots' flight pose, made here (BOOTS below): the pack has none
    assets/hexhaki/sounds/piece/jiki/*.ogg               the twelve sounds (sounds.json names them piece.jiki.*)
    assets/hexpiece/fx/jiki_flux/*.fx                    the eight Photon effects (client/jiki/ScrapPhoton plays them when Photon is
                                                         installed; the scrap meshes draw without it)
    assets/hexpiece/textures/particle/jiki_flux/*.png    the effects' particle textures
    assets/hexpiece/textures/particle/radiance/*.png     the shared glow atlas (client/radiance/PrismPass)
    assets/hexpiece/jiki/foundry.bin                     the scrap arm, cannon and loose parts (jiki/Foundry)

The fruit's icon and item model live in src/main/resources as every fruit's do. The editor archive, the Photon projects (.fxproj),
the notes and the pack's offline tests never reach the jar.

Usage: python3 tools/jiki_bake.py OUT_DIR   (writes the files there and prints each)
"""
import json
import os
import sys
import zipfile

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
PACK = os.path.join(ROOT, "input", "jiki_v2", "HexPiece-Jiki-Jiki-no-Mi.zip")
OVERLAY = "HexPiece-Jiki-Jiki-no-Mi/overlay/src/main/resources/"
CLIPS = "assets/hexhaki/player_animation/"
RUNTIME = ((CLIPS + "scrap_", ".json"), ("assets/hexhaki/sounds/piece/jiki/", ".ogg"), ("assets/hexpiece/fx/jiki_flux/", ".fx"),
           ("assets/hexpiece/textures/particle/jiki_flux/", ".png"), ("assets/hexpiece/textures/particle/radiance/", ".png"),
           ("assets/hexpiece/jiki/foundry.bin", ".bin"))


def headless(data):
    """A player clip's bytes with every head key left out, a move keying nothing else dropped, its keys and their order kept."""
    clip = json.loads(data.decode("utf-8"))
    emote = clip.get("emote", clip)
    moves = []
    for move in emote.get("moves", []):
        move = {k: v for k, v in move.items() if k != "head"}
        if any(k not in ("tick", "easing", "turn") for k in move):
            moves.append(move)
    emote["moves"] = moves
    return json.dumps(clip, separators=(",", ":")).encode("utf-8")


# Rocket Boots' flight pose (degrees; + pitch swings an arm back, + roll the right arm out, - roll the left; a negative bend folds the
# elbow; the body's bend hunches the torso forward). The arms sweep back and a little out over the first six ticks, then the pose sways
# gently on the boots' thrust from tick 6 to 30 and loops there for as long as the flight lasts. The torso's hunch stays under eight
# degrees, so a skin's jacket drawn straight still covers it.
BOOTS = (
    (0, {"rightArm": (0, 0, 4, -4), "leftArm": (0, 0, -4, -4), "body": (0, 0, 0, 0)}),
    (6, {"rightArm": (34, 0, 16, -12), "leftArm": (36, 0, -18, -14), "body": (0, 0, 0, 6)}),
    (18, {"rightArm": (40, 3, 13, -16), "leftArm": (31, -3, -21, -11), "body": (0, -2, 2, 7)}),
    (30, {"rightArm": (34, 0, 16, -12), "leftArm": (36, 0, -18, -14), "body": (0, 0, 0, 6)}),
)


def boots():
    """The flight pose as a looping player clip: arms and torso only (pitch, yaw, roll, bend), never a leg or the head."""
    moves = []
    for tick, parts in BOOTS:
        for part, (pitch, yaw, roll, bend) in parts.items():
            moves.append({"tick": tick, "easing": "inoutsine", part: {"pitch": pitch, "yaw": yaw, "roll": roll, "bend": bend}})
    clip = {"version": 3, "name": "scrap_boots", "author": "HexPiece", "emote": {"beginTick": 0, "endTick": 30, "stopTick": 32, "isLoop": True, "returnTick": 6, "degrees": True,
                                    "easeBeforeKeyframe": True, "moves": moves}}
    return json.dumps(clip, separators=(",", ":")).encode("utf-8")


def assets():
    """{jar entry: bytes}."""
    out = {CLIPS + "scrap_boots.json": boots()}
    with zipfile.ZipFile(PACK) as z:
        for info in z.infolist():
            if info.is_dir() or not info.filename.startswith(OVERLAY):
                continue
            name = info.filename[len(OVERLAY):]
            if not any(name.startswith(p) and name.endswith(s) for p, s in RUNTIME):
                continue
            data = z.read(info)
            if name.startswith(CLIPS):
                data = headless(data)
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

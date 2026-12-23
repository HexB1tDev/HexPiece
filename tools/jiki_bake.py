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

    assets/hexhaki/player_animation/scrap_*.json         the pack's player clips, each head key left out (the player's head always
                                                         follows the look: no clip of a fruit keys it); none of them keys a leg
    assets/hexhaki/player_animation/scrap_fire.json      Damned Punk's: the pack's clip cut where its beam ended (tick 32), then shaking
    assets/hexhaki/player_animation/scrap_fold.json      with the beam for as long as it fires (SHAKE below); the rest of the pack's
                                                         clip, the cannon folded away, is the second one, played as the beam explodes
    assets/hexhaki/player_animation/scrap_boots.json     Rocket Boots' flight pose, made here (BOOTS below): the pack has none; as a
                                                         flight clip it holds the legs and leans the body
    assets/hexhaki/sounds/piece/jiki/*.ogg               the eight sounds played (sounds.json names them piece.jiki.*)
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
# The pack's entries left out: the punch's iron slam, played by no move since the attack button is the game's own; Damned Punk's charge,
# beam and blast, replaced by HexB1tDev's own recordings (tools/owner_sounds.py: punk_*).
LEFT_OUT = {f"assets/hexhaki/sounds/piece/jiki/{name}.ogg" for name in ("strike", "charge", "beam", "burst")}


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


# Rocket Boots' flight pose (degrees; on the arms and legs + pitch swings a limb back, - forward; + roll the right limb out, - the
# left; a negative bend folds an elbow, a positive one a knee; the body's pitch leans the whole figure, negative into the flight).
# The figure leans into the thrust, the legs held together and trailing a little behind it with the knees soft (never the walking
# swing: a flight clip keys the legs, as the Light fruit's does), the arms swept back along the sides. Over the first six ticks it rises
# into the pose, then sways gently on the boots' thrust from tick 6 to 30 and loops there for as long as the flight lasts.
BOOTS = (
    (0, {"rightArm": (0, 0, 4, -4), "leftArm": (0, 0, -4, -4), "body": (0, 0, 0, 0),
         "rightLeg": (0, 0, 0, 0), "leftLeg": (0, 0, 0, 0)}),
    (6, {"rightArm": (24, 0, 10, -10), "leftArm": (26, 0, -10, -12), "body": (-24, 0, 0, -4),
         "rightLeg": (10, 0, 1, 10), "leftLeg": (14, 0, -1, 14)}),
    (18, {"rightArm": (28, 2, 12, -12), "leftArm": (22, -2, -12, -9), "body": (-27, 0, 1.5, -4),
          "rightLeg": (13, 0, 1, 14), "leftLeg": (9, 0, -1, 9)}),
    (30, {"rightArm": (24, 0, 10, -10), "leftArm": (26, 0, -10, -12), "body": (-24, 0, 0, -4),
          "rightLeg": (10, 0, 1, 10), "leftLeg": (14, 0, -1, 14)}),
)


# Damned Punk's beam fires for as long as its charge was held: the pack's clip is cut at the tick its own beam ended, and from there the
# body shakes with the cannon's light kicks (jiki/ScrapArt.cannonTick: seven ticks each), round and round until the beam explodes:
# tick after the cut -> the added degrees, {part: {channel: degrees}}.
CUT = 32
SHAKE = ((0, {}), (2, {"body": {"bend": -1.6}, "leftArm": {"pitch": -3.0, "bend": 3.0}, "rightArm": {"pitch": 1.4}}),
         (5, {"body": {"bend": 0.5}, "leftArm": {"pitch": 0.9, "bend": -1.0}, "rightArm": {"pitch": -0.4}}), (7, {}))


def split(data):
    """The pack's firing clip as two: {"fire": held shaking while the beam lasts, "fold": the cannon folded away after it}."""
    clip = json.loads(data.decode("utf-8"))
    moves = clip["emote"]["moves"]
    parts = ("body", "leftArm", "rightArm")
    held = {p: next(m[p] for m in moves if m["tick"] == CUT and p in m) for p in parts}
    fire = [m for m in moves if m["tick"] <= CUT]
    for after, added in SHAKE[1:]:
        for p in parts:
            keys = {k: round(v + added.get(p, {}).get(k, 0.0), 4) for k, v in held[p].items()}
            fire.append({"tick": CUT + after, "easing": "inoutsine", p: keys})
    fold = [dict(m, tick=m["tick"] - CUT) for m in moves if m["tick"] >= CUT]
    last = SHAKE[-1][0]
    ends = {"fire": dict(endTick=CUT + last, stopTick=CUT + last + 4, isLoop=True, returnTick=CUT),
            "fold": dict(endTick=clip["emote"]["endTick"] - CUT, stopTick=clip["emote"]["stopTick"] - CUT, isLoop=False, returnTick=0)}
    out = {}
    for name, keys in (("fire", fire), ("fold", fold)):
        one = dict(clip, name="scrap_" + name, emote=dict(clip["emote"], moves=keys, **ends[name]))
        out[name] = json.dumps(one, separators=(",", ":")).encode("utf-8")
    return out


def boots():
    """The flight pose as a looping player clip: arms, legs and the body (pitch, yaw, roll, bend), never the head."""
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
            if name in LEFT_OUT or not any(name.startswith(p) and name.endswith(s) for p, s in RUNTIME):
                continue
            data = z.read(info)
            if name.startswith(CLIPS):
                data = headless(data)
                if name == CLIPS + "scrap_fire.json":
                    for half, clip in split(data).items():
                        out[f"{CLIPS}scrap_{half}.json"] = clip
                    continue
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

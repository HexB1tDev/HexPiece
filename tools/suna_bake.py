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

    assets/hexhaki/player_animation/suna_*.json   four of the player clips (Ground Death, Sand Flight, reforming, settling), each head
                                                  key left out (the player's head always follows the look: no clip of a fruit keys
                                                  it); the legs only where the body kneels (Ground Death). The attacks' clips are
                                                  tools/suna_anims.py's, the sounds tools/fruit_sounds.py's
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
RUNTIME = ((CLIPS + "suna_ground_death", ".json"), (CLIPS + "suna_flight", ".json"), (CLIPS + "suna_reform", ".json"),
           (CLIPS + "suna_recover", ".json"), ("assets/hexpiece/fx/suna/", ".fx"), ("assets/hexpiece/textures/particle/suna/", ".png"))
# The clip whose legs stay keyed: the body kneels
LEGS = ("suna_ground_death",)
LEG_PARTS = ("leftLeg", "rightLeg")
# The game bends a limb as a mitre (bendy-lib): the bent half is pushed out by tan(bend / 2) times its depth, so a bend near 180 degrees
# stretches the limb without end. Ground Death's kneel folds the knees to 165 and 172: they are held at the deepest bend the game draws
# cleanly, the thighs lowered to keep the shins off the floor.
MOST_BEND = 130.0
# Ground Death's hold (ticks 14 to 80) folded both knees flat under the body, which the game cannot draw: it is held as a one-knee kneel
# instead, the right knee on the floor with its shin laid back along it, the left foot planted ahead, the body let down only as far as
# puts the knee on the floor. The back is kept nearly upright over it, the right arm reaching straight down with the palm over the ground
# the sand runs into, the left forearm resting on the raised knee.
KNEEL = {("rightLeg", "pitch"): 8, ("rightLeg", "bend"): 92, ("leftLeg", "pitch"): -80, ("leftLeg", "bend"): 82, ("body", "y"): -0.254,
         ("body", "bend"): 14, ("body", "roll"): 0, ("rightArm", "pitch"): -36, ("rightArm", "yaw"): 4, ("rightArm", "roll"): 6,
         ("rightArm", "bend"): 0, ("leftArm", "pitch"): -52, ("leftArm", "yaw"): 0, ("leftArm", "roll"): -8, ("leftArm", "bend"): -34}
KNEEL_TICKS = range(14, 81)
# On the way down and up again the back bends no further than this, and in flight no further than the second.
MOST_STOOP = {"suna_ground_death": 14, "suna_flight": 6}
# Sand Flight rises into its pose by tick 6 and holds it (swaying) to 26, then let the arms down by 36: in the game it loops on the held
# pose (6 to 26) for as long as the flight lasts, and the server settles the body when it lands (server/SunaMoves.flight).
FLIGHT_LOOP = (6, 26)


def headless(data, legs, kneel=False, stoop=None):
    """A player clip's bytes with every head key left out (and every leg key unless {@code legs}), a move keying nothing else dropped,
    its keys and their order kept."""
    clip = json.loads(data.decode("utf-8"))
    emote = clip.get("emote", clip)
    dropped = ("head",) if legs else ("head",) + LEG_PARTS
    moves = []
    for move in emote.get("moves", []):
        move = {k: v for k, v in move.items() if k not in dropped}
        for part, keys in move.items():
            if not isinstance(keys, dict):
                continue
            if kneel and move.get("tick") in KNEEL_TICKS:
                for key in keys:
                    keys[key] = KNEEL.get((part, key), keys[key])
            if part == "body" and stoop is not None and "bend" in keys:
                keys["bend"] = max(-stoop, min(stoop, keys["bend"]))
            if isinstance(keys.get("bend"), (int, float)) and emote.get("degrees", False):
                keys["bend"] = max(-MOST_BEND, min(MOST_BEND, keys["bend"]))
        if any(k not in ("tick", "easing", "turn") for k in move):
            moves.append(move)
    emote["moves"] = moves
    return json.dumps(clip, separators=(",", ":")).encode("utf-8")


def looped(data, start, end):
    """A player clip's bytes made to loop from {@code end} back to {@code start}, its keys past {@code end} left out."""
    clip = json.loads(data.decode("utf-8"))
    emote = clip.get("emote", clip)
    emote["moves"] = [m for m in emote["moves"] if m.get("tick", 0) <= end]
    emote["isLoop"] = True
    emote["returnTick"] = start
    emote["endTick"] = end
    emote["stopTick"] = end + 2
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
                data = headless(data, clip in LEGS, clip == "suna_ground_death", MOST_STOOP.get(clip))
                if clip == "suna_flight":
                    data = looped(data, *FLIGHT_LOOP)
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

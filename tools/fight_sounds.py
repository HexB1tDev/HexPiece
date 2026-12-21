# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""6.0.5: the sound events of the fighting styles (Black Leg, Six Powers, Iron Fist) and of the Swordsman's blades.

Every clip is HexPiece's own sound effect, created for the mod by HexB1tDev and kept in the repository as mono 44.1 kHz Ogg Vorbis:
sounds/piece/fight (the styles' blows, swings, flames and air techniques, and Iron Fist's cannonball, smashes and quakes) and
sounds/piece/blade (the blades' draw, ring, guard click, sheathe, swings, cuts, clashes and the ring of steel after a clean cut). They
were mixed for the game: a bass boost on the blows (most of their weight under 150 Hz, a clear crack in the mids), a short room
reverb on every one, and a level matched to the mod's other sounds (tools/sound_mix.py).

This script writes their events into sounds.json (and the new events' subtitles into en_us.json), writes each folder's SOURCES.txt,
and deletes the old sword folder's clips that no event plays any more.

Usage: python3 tools/fight_sounds.py
"""
import json
import os

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ASSETS = os.path.join(ROOT, "src", "main", "resources", "assets", "hexhaki")
SOUNDS = os.path.join(ASSETS, "sounds.json")
LANG = os.path.join(ASSETS, "lang", "en_us.json")
PIECE = os.path.join(ASSETS, "sounds", "piece")
FOLDERS = ("fight", "blade", "quake")
CREDIT = "HexPiece's own sound effect, created for HexPiece by HexB1tDev"


def clips(folder, name, count):
    return [f"{folder}/{name}{i}" for i in range(1, count + 1)]


# event: (clips under sounds/piece, attenuation distance, subtitle or None to keep the one it has)
EVENTS = {
    # the styles' blows (style/FightSounds, server/StyleCombat)
    "piece.fight.punch": (clips("fight", "punch", 4), 20, "Punch lands"),
    "piece.fight.punch_heavy": (clips("fight", "punch_heavy", 3), 28, "Heavy punch lands"),
    "piece.fight.kick": (clips("fight", "kick", 3), 20, "Kick lands"),
    "piece.fight.kick_heavy": (clips("fight", "kick_heavy", 3), 28, "Heavy kick lands"),
    "piece.fight.haki_hit": (clips("fight", "haki_hit", 3), 28, "Armament blow lands"),
    "piece.fight.whoosh": (clips("fight", "whoosh", 4), 12, "Blow swings"),
    "piece.fight.whoosh_heavy": (clips("fight", "whoosh_heavy", 3), 16, "Heavy blow swings"),
    # Black Leg's Diable Jambe
    "piece.fight.flame_ignite": (clips("fight", "flame_ignite", 2), 16, "Leg bursts into flame"),
    "piece.fight.flame_kick": (clips("fight", "flame_kick", 3), 28, "Flaming kick lands"),
    "piece.fight.flame_whoosh": (clips("fight", "flame_whoosh", 3), 16, "Flaming leg swings"),
    "piece.fight.flame_out": (clips("fight", "flame_out", 2), 12, "Leg's flames go out"),
    "piece.fight.flame_crackle": (clips("fight", "flame_crackle", 2), 8, "Leg burns"),
    # Six Powers
    "piece.fight.air_shot": (clips("fight", "air_shot", 2), 24, "Finger Pistol fires"),
    "piece.fight.air_blade": (clips("fight", "air_blade", 2), 32, "Blade of air flies"),
    "piece.fight.air_step": (clips("fight", "air_step", 2), 16, "Air kicked"),
    "piece.fight.shave": (clips("fight", "shave", 2), 16, "Shave"),
    # Iron Fist (ironfist/IronSounds)
    "piece.iron.swing": (clips("fight", "whoosh", 4), 16, None),
    "piece.iron.punch": (clips("fight", "punch", 4), 24, None),
    "piece.iron.heavy": (clips("fight", "punch_heavy", 3), 32, "Iron Fist lands"),
    "piece.iron.haki": (clips("fight", "haki_hit", 3), 32, "Armament fist lands"),
    "piece.iron.iron": (clips("fight", "catch", 1), 24, None),
    "piece.iron.throw": (clips("fight", "throw", 2), 24, None),
    "piece.iron.boom": (clips("fight", "boom", 2), 96, None),
    "piece.iron.charge": (clips("fight", "charge", 1), 24, None),
    "piece.iron.smash": (clips("fight", "smash", 2), 64, None),
    "piece.iron.dash": (clips("fight", "dash", 1), 24, None),
    "piece.iron.slam": (clips("fight", "slam", 2), 64, None),
    "piece.iron.rumble": (clips("fight", "rumble", 1), 96, None),
    # the Swordsman's blades (sword/SwordSounds); the Haki slash flies as a blade of air
    "piece.sword.draw": (clips("blade", "draw", 2), 16, None),
    "piece.sword.draw_ring": (clips("blade", "draw_ring", 1), 16, None),
    "piece.sword.guard_click": (clips("blade", "click", 2), 12, None),
    "piece.sword.sheathe": (clips("blade", "sheathe", 2), 12, None),
    "piece.sword.swing": (clips("blade", "swing", 3), 16, None),
    "piece.sword.swing_heavy": (clips("blade", "swing_heavy", 3), 20, None),
    "piece.sword.shing": (clips("blade", "shing", 2), 24, None),
    "piece.sword.clash": (clips("blade", "clash", 3), 32, None),
    "piece.sword.slash": (clips("fight", "air_blade", 2), 32, None),
    "piece.sword.cut": (clips("blade", "cut", 3), 16, "Blade cuts"),
    # 6.8.5: Yakuza Kasen's cane: its hidden seam clicking open and shut, the blade gliding out of the wood and back into it
    "piece.sword.cane_click": (clips("blade", "cane_click", 2), 12, "Cane clicks"),
    "piece.sword.cane_draw": (clips("blade", "cane_draw", 1), 16, "Blade slides out of a cane"),
    "piece.sword.cane_sheathe": (clips("blade", "cane_sheathe", 2), 12, "Blade slides into a cane"),
    # 6.1.7: the Gura Gura no Mi (gura/GuraSounds): the air shattering, the ground quaking, deep and reverberant
    "piece.gura.boom": (clips("quake", "boom", 2), 80, None),
    "piece.gura.crack": (clips("quake", "crack", 2), 48, None),
    "piece.gura.rumble": (clips("quake", "rumble", 1), 48, None),
    "piece.gura.charge": (clips("quake", "charge", 1), 32, None),
    "piece.gura.quake": (clips("quake", "quake", 2), 96, None),
    "piece.gura.crumble": (clips("quake", "crumble", 2), 48, None),
    "piece.gura.wave": (clips("quake", "wave", 2), 64, None),
    "piece.gura.whoosh": (clips("quake", "whoosh", 2), 24, None),
    "piece.gura.hit": (clips("quake", "hit", 2), 24, None),
}


def main():
    with open(SOUNDS, encoding="utf-8") as h:
        sounds = json.load(h)
    with open(LANG, encoding="utf-8") as h:
        lang = json.load(h)
    for event, (names, distance, subtitle) in EVENTS.items():
        for name in names:
            if not os.path.exists(os.path.join(PIECE, name + ".ogg")):
                raise SystemExit(f"{event}: sounds/piece/{name}.ogg is missing")
        old = sounds.get(event, {})
        sounds[event] = {"subtitle": old.get("subtitle", f"subtitles.hexhaki.{event}"),
                         "sounds": [{"name": f"hexhaki:piece/{name}", "attenuation_distance": distance} for name in names]}
        if subtitle is not None:
            lang[f"subtitles.hexhaki.{event}"] = subtitle
        elif f"subtitles.hexhaki.{event}" not in lang:
            raise SystemExit(f"{event}: no subtitle")
    with open(SOUNDS, "w", encoding="utf-8") as h:
        json.dump(sounds, h, indent=2, ensure_ascii=False)
        h.write("\n")
    with open(LANG, "w", encoding="utf-8") as h:
        json.dump(lang, h, indent=2, ensure_ascii=False)
        h.write("\n")
    for folder in FOLDERS:
        names = sorted(f for f in os.listdir(os.path.join(PIECE, folder)) if f.endswith(".ogg"))
        with open(os.path.join(PIECE, folder, "SOURCES.txt"), "w", encoding="utf-8") as h:
            h.write("HexPiece's own sound effects, created for HexPiece by HexB1tDev (tools/fight_sounds.py writes their events).\n")
            for name in names:
                h.write(f"{name}: {CREDIT}\n")
    # the old sword clips no event plays any more: gone, their folder with them once it is empty
    text = json.dumps(sounds)
    old = os.path.join(PIECE, "sword")
    gone = []
    if os.path.isdir(old):
        for name in sorted(os.listdir(old)):
            if name.endswith(".ogg") and f'"hexhaki:piece/sword/{name[:-4]}"' not in text:
                os.remove(os.path.join(old, name))
                gone.append(name)
        if not any(n.endswith(".ogg") for n in os.listdir(old)):
            for name in os.listdir(old):
                os.remove(os.path.join(old, name))
            os.rmdir(old)
    print(f"{len(EVENTS)} events written; deleted: {', '.join(gone) or 'none'}")


if __name__ == "__main__":
    main()

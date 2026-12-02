#!/usr/bin/env python3
"""After 4.8.2 (the owner, of the mace with Haki: "M1, way faster M1s but no stun only massive knockbacks"): every mace cut that is
written MACE_SLOW times longer than a katana's (tools/sword_anims.py slow_clip; sword/SwordAnims.slowed) copied at a katana's pace as
<name>_haki.json: the same keyframes, every tick (and its end, stop and return) MACE_SLOW times sooner. With Armament Haki the client
plays these (client/sword/SwordClient) and the server reads the cut on a blade's clock (server/SwordServer.slow: hakiMace); the blade's
path and the beats are the move's own ticks, the same for both.

Usage: python3 tools/mace_haki_clips.py   (after tools/sword_anims.py)
"""
import glob
import json
import os

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
CLIPS = os.path.join(ROOT, "src/main/resources/assets/hexhaki/player_animation")
MACE_SLOW = 2
KEEP = ("sword_guard", "sword_idle", "sword_charge", "sword_release", "sword_clash", "sword_quick")


def main():
    written = []
    for path in sorted(glob.glob(os.path.join(CLIPS, "*_mace.json"))):
        name = os.path.basename(path)[:-5]
        if name.startswith(KEEP):
            continue
        with open(path, encoding="utf-8") as handle:
            data = json.load(handle)
        emote = data["emote"]
        for m in emote["moves"]:
            m["tick"] = m["tick"] / MACE_SLOW if m["tick"] % MACE_SLOW else m["tick"] // MACE_SLOW
        for k in ("endTick", "stopTick", "returnTick"):
            emote[k] = emote[k] // MACE_SLOW
        prefix = "(" + str(MACE_SLOW) + " times slower than a katana's) "
        desc = data.get("description", "")
        data["description"] = "(Armament Haki: a katana's pace) " + (desc[len(prefix):] if desc.startswith(prefix) else desc)
        data["name"] = name + "_haki"
        out = os.path.join(CLIPS, name + "_haki.json")
        with open(out, "w", encoding="utf-8") as handle:
            json.dump(data, handle, indent=1)
            handle.write("\n")
        written.append(name + "_haki")
    print(f"wrote {len(written)}: {', '.join(written)}")


if __name__ == "__main__":
    main()

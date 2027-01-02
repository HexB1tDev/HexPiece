#!/bin/bash
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# The two finished fruits stay as they are: Hito Hito no Mi, Model: Nika and Soru Soru no Mi. Every file of theirs, every sound event
# they play and the shared art they are drawn with is compared with the version they were finished in: 1.5.6, and for the files of the
# Soru Soru no Mi 2.7.2, which has its new looks, its first person, Napoleon in the third, and its Maser Cannon.
# Usage: tools/dev/locked.sh   (ends with "locked: ok", or names what differs)
cd "$(dirname "$0")/../.." || exit 1
BASE=${BASE:-dcd4f9a}
OURS='/(gear|nika|gomu|bajrang)/|/(Nika|Gomu|Bajrang|StarGun|GiantThrow|Rubber)[A-Za-z]*\.java$'
OURS="$OURS"'|/C2S(Bajrang|Gomu|Nika)[A-Za-z]*\.java$|player_animation/(gear5?|nika|gomu|bajrang)_|sounds/piece/(gear|nika|theme)/'
SOUL='/soru/|/(Soru|Homie|BlockHomie|HomieTalk|Napoleon|Ikoku|Maser|Conquest|SoulBar|SoulMotes|SoulArms|SoulView|SoulCamera)[A-Za-z]*\.java$'
SOUL="$SOUL"'|player_animation/soru_|textures/piece/homies/|soul_?bar'
SOULBASE=${SOULBASE:-$(git log -1 --format=%h --grep='^HexPiece 2\.7\.2:')}
SHARED='/radiance/Prism\.java$|/dragon/FireMesh\.java$|/client/fx/Glow\.java$|/client/radiance/PrismPass\.java$|/client/LoopSound\.java$'
# The one change made since (2.0.9): the Bajrang Gun never touches a sea, a lake or a river, neither its water nor its bed
# (bajrang/BajrangWater), and crushes the ships it lands on. Its files as they were left then, by their contents: any further change
# to them is reported like every other.
SEA='33e3a9578ce5 src/main/java/com/hexhaki/piece/bajrang/BajrangBlast.java
2861f8b3b1d0 src/main/java/com/hexhaki/piece/bajrang/BajrangGround.java
8b1bd3b044b0 src/main/java/com/hexhaki/piece/bajrang/BajrangPath.java
45f47d266211 src/main/java/com/hexhaki/piece/bajrang/BajrangScene.java
28fed9137555 src/main/java/com/hexhaki/piece/bajrang/BajrangWater.java
a41714edadec src/main/java/com/hexhaki/piece/client/bajrang/BajrangFx.java
683484e542be src/main/java/com/hexhaki/piece/server/BajrangGun.java
46c699a0613d src/main/java/com/hexhaki/piece/server/BajrangPit.java'
# The other (2.4.0): the world's clock and a frame's part of a tick are added in full precision, so that nothing of theirs stutters on a
# server that has run for days. Six files, and in them nothing but that one word: with it taken out they are what they were.
CLOCK='src/main/java/com/hexhaki/piece/client/gear/(NikaPistolArm|NikaPow|NikaSkinClient|NikaWhipClient|RubberWorldDraw|StarBend)\.java'
plain() { sed -E 's/(m_46467_|now)\(\) \+ \(double\) /\1() + /'; }
bad=0
changed=$( (git diff --name-only "$BASE" -- src patch input; git ls-files --others --exclude-standard src patch) | grep -E "$OURS|$SHARED" | grep -v '^src/test/')
changed=$(for f in $changed; do [ -f "$f" ] && grep -qxF "$(git hash-object "$f" | cut -c1-12) $f" <<< "$SEA" || echo "$f"; done)
changed=$(for f in $changed; do grep -qxE "$CLOCK" <<< "$f" && [ "$(plain < "$f" | git hash-object --stdin)" = "$(git show "$BASE:$f" | plain | git hash-object --stdin)" ] || echo "$f"; done)
# The lists of their sounds' origins are named in small letters since 2.4.3 (the game takes no other file names); every word in them stands.
changed=$(for f in $changed; do [ "$(basename "$f")" = sources.txt ] && [ "$(git hash-object "$f")" = "$(git rev-parse "$BASE:$(dirname "$f")/SOURCES.txt")" ] || echo "$f"; done)
if [ -n "$changed" ]; then
  echo "changed since $BASE:"; echo "$changed"; bad=1
fi
if [ -n "$SOULBASE" ]; then
  souls=$( (git diff --name-only "$SOULBASE" -- src patch input; git ls-files --others --exclude-standard src patch) | grep -E "$SOUL" | grep -v '^src/test/')
  if [ -n "$souls" ]; then
    echo "changed since $SOULBASE:"; echo "$souls"; bad=1
  fi
fi
BASE=$BASE python3 - <<'P' || bad=1
import json, os, re, subprocess, sys
path = "src/main/resources/assets/hexhaki/sounds.json"
old = json.loads(subprocess.run(["git", "show", os.environ["BASE"] + ":" + path], capture_output=True, text=True, check=True).stdout)
new = json.load(open(path, encoding="utf-8"))
files = subprocess.run(["git", "ls-files", "src/main/java"], capture_output=True, text=True, check=True).stdout.split()
theirs = [f for f in files if re.search(r"/(gear|gomu|bajrang|soru)/|/(Nika|Gomu|Bajrang|Soru|StarGun|GiantThrow|Homie|BlockHomie)[A-Za-z]*\.java$", f)]
names = {}
for f in files:
    if f.endswith("Sounds.java"):
        for k, v in re.findall(r'String (\w+) = "([a-z0-9_.]+)"', open(f, encoding="utf-8").read()):
            names[os.path.basename(f)[:-5] + "." + k] = v
played = {k for k in old if re.match(r"(gear|nika|piece\.(gear|soru|gomu|nika))", k)}
for f in theirs:
    text = open(f, encoding="utf-8").read()
    played |= {names[n] for n in re.findall(r"\b(\w+Sounds\.\w+)\b", text) if n in names} | {s for s in re.findall(r'"([a-z0-9_.]+)"', text) if s in old}
wrong = sorted(k for k in played if old.get(k) != new.get(k))
clips = {(s["name"] if isinstance(s, dict) else s).split(":")[-1] for k in played for s in (old.get(k) or {}).get("sounds", [])}
moved = subprocess.run(["git", "diff", "--name-only", os.environ["BASE"], "--"] + [f"src/main/resources/assets/hexhaki/sounds/{c}.ogg" for c in sorted(clips)],
                       capture_output=True, text=True, check=True).stdout.split()
print(f"{len(theirs)} sources, {len(played)} sound events, {len(clips)} clips compared")
if wrong or moved:
    print("sounds changed:", wrong, moved)
    sys.exit(1)
P
[ $bad = 0 ] && echo "locked: ok"
exit $bad

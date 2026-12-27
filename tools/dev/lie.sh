#!/bin/bash
# Finds of the old world set into hilly, wooded land by the game's own works (ruin/Groundwork): tools/dev/lie.sh OUT.png "chapel tower" [yaws, "28,-150"]
# [-Drise=7 (how much the land rises and falls)] [-Dwoods=0.012 (trees to a square block)] [-Dweather=GREEN|SAND|SNOW] [-Dpx=900] [-Dpitch=18] [-Dzoom=1] [-Dseed=11] [-Dmargin=40] [-Dwhat=RAISED|CLEARED|ONCE|ROUND|NONE]
set -e
out=$(realpath -m "$1"); names=$2; yaws=${3:-28}; shift; shift; [ $# -gt 0 ] && shift
root=$(cd "$(dirname "$0")/../.." && pwd); work=$(mktemp -d)
mkdir "$work/classes" "$work/shots"; javac -nowarn -d "$work/classes" -sourcepath "$root/tools/preview/ruin:$root/src/test/java:$root/src/main/java:$root/stubs" "$root/tools/preview/ruin/Lie.java"
cd "$work/shots"; java "$@" -cp "$work/classes" Lie "${names// /,}" "$yaws"
python3 - "$out" <<'P'
import glob, sys
from PIL import Image
f = sorted(glob.glob('lie-*.png'))
c = 1 if len(f) == 1 else 2
w, h = Image.open(f[0]).size
s = Image.new('RGB', ((w + 4) * c, (h + 4) * ((len(f) + c - 1) // c)))
for i, k in enumerate(f):
    s.paste(Image.open(k), (i % c * (w + 4), i // c * (h + 4)))
s.save(sys.argv[1])
P

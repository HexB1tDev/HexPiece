#!/bin/bash
# The old world's sculptures and buildings (src/main/java/com/hexhaki/piece/ruin) drawn block by block, as the game shapes the blocks, on a
# piece of ground with a figure beside them, by their keys in ruin/Find: tools/dev/ruins.sh OUT.png "temple steps" [yaws, "28,-150"] [-Dpx=800] [-Dpitch=14] [-Dzoom=1.4]
# [-Dseed=11] [-Drise=0 (how much the ground rises and falls)] [-Dk=1.25 (size)] [-Dat=x,y,z (what to look at)] [-Dmeant=true (in gold itself)]. Needs only a JDK and Pillow: the package is pure.
set -e
out=$(realpath -m "$1"); names=$2; yaws=${3:-24}; shift; shift; [ $# -gt 0 ] && shift
root=$(cd "$(dirname "$0")/../.." && pwd); work=$(mktemp -d)
mkdir "$work/classes"; javac -nowarn -d "$work/classes" -sourcepath "$root/tools/preview/ruin:$root/src/main/java:$root/stubs" "$root/tools/preview/ruin/Shots.java"
mkdir "$work/shots"; cd "$work/shots"
java -Dfaces="$root/src/main/resources/assets/hexhaki/textures/block" "$@" -cp "$work/classes" Shots "${names// /,}" "$yaws"
python3 - "$out" <<'P'
import glob, sys
from PIL import Image
f = sorted(glob.glob('out-*.png'))
c = 1 if len(f) == 1 else 2 if len(f) <= 4 else 3
px = Image.open(f[0]).size[0]
s = Image.new('RGB', ((px + 4) * c, (px + 4) * ((len(f) + c - 1) // c)))
for i, k in enumerate(f):
    s.paste(Image.open(k), (i % c * (px + 4), i // c * (px + 4)))
s.save(sys.argv[1])
P

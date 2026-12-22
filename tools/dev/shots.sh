#!/bin/bash
# shots.sh OUT.png COLUMNS WxH SHOT...: tools/preview/FxPreview's shots on one sheet, after quick.sh and one full build. NIGHT=1: at
# night. A shot is "place|kind:time...", or "kind:time..." alone (the shots of tools/preview/{Gomu,Bajrang,Star,Nika,Bolt}Shots).
. "$(dirname "$0")/env.sh"; cd "$R"; P=$W/shots; mkdir -p $P/cls; rm -rf $P/out; mkdir -p $P/out
D=$(dirname "$(ls -t "$W"/full/build/dragon-cache/*/seiryu.sry | head -1)")
J=$G/classes:$G/stubs:$JAR:$G/base.jar
javac -nowarn -encoding UTF-8 -proc:none -cp $J -sourcepath tools/preview -d $P/cls tools/preview/FxPreview.java tools/preview/DragonPreview.java \
  tools/preview/*Shots.java 2>&1 | q | head -20
out=$1; cols=$2; size=$3; shift 3; i=0
for s in "$@"; do i=$((i+1)); case "$s" in *"|"*) ;; *) s="e:0:0:1:0:0:0|$s";; esac
 java -cp src/main/resources:$P/cls:$J FxPreview $D/seiryu.sry $D/seiryu.png $P/out/s_$(printf %02d $i).png ${NIGHT:+--night} --size=$size "$s" 2>&1 | q | grep -iv "quads\|^$" | tail -3 &
 if (( i % 4 == 0 )); then wait; fi; done; wait
python3 - "$P/out" "$cols" "$out" <<'PY'
import glob, sys
from PIL import Image
ims = [Image.open(f) for f in sorted(glob.glob(sys.argv[1] + '/*.png'))]
c = min(int(sys.argv[2]), len(ims)); w, h = ims[0].size
o = Image.new('RGB', (w * c, h * ((len(ims) + c - 1) // c)))
for i, im in enumerate(ims):
    o.paste(im, (i % c * w, i // c * h))
o.save(sys.argv[3])
PY

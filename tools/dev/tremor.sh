#!/bin/bash
# tremor.sh SHOTS OUT.png WxH COLUMNS MOVE:T ... : stills of a preview's moves side by side (SHOTS: TremorShots for a scene seen from outside,
# QuakeEyes for a clip in the first person, T in half ticks there), two drawn at a time. tremor.sh gif OUT.gif STEP MOVE:FROM-TO : a move filmed.
. "$(dirname "$0")/env.sh"
cd "$R"; d=$(mktemp -d)
if [ "$1" = gif ]; then
  nice -n 10 bash tools/dev/moves.sh TremorShots ${4%%:*} $d/ 1280x800 ${4#*:}:$3
  ffmpeg -v error -y -framerate $((20/$3)) -pattern_type glob -i "$d/*.png" -vf "scale=640:400:flags=area,split[a][b];[a]palettegen=max_colors=160[p];[b][p]paletteuse=dither=bayer:bayer_scale=5:diff_mode=rectangle" -loop 0 "$2"
  rm -rf $d; exit
fi
shots=$1; out=$2; size=$3; across=$4; shift 4; i=10
for a in "$@"; do i=$((i+1)); t=${a#*:}; bash tools/dev/moves.sh $shots ${a%%:*} $d/$i/ $size $t-$t:1 & [ $i = 11 ] && wait; (( i % 2 == 0 )) && wait; done; wait
python3 - $d "$out" $across <<'PY'
import glob, sys
from PIL import Image
ims = [Image.open(f) for f in sorted(glob.glob(sys.argv[1] + '/*/*.png'))]
n = int(sys.argv[3]); w, h = ims[0].size
o = Image.new('RGB', (n * w, h * ((len(ims) + n - 1) // n)))
for i, im in enumerate(ims):
    o.paste(im, (i % n * w, i // n * h))
o.save(sys.argv[2])
PY
rm -rf $d

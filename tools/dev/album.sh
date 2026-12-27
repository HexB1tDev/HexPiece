#!/bin/bash
# The album's pictures of the old world's finds (ui/FindsView), drawn by tools/preview/ruin/Album from the code that builds them and joined
# in the order of ruin/Find into two sheets, seven to a row: textures/gui/finds.png (found) and finds_dark.png (not yet, a shape in the mist).
# Run it again after a find is added or changed. Needs a JDK and Pillow.
set -e
root=$(cd "$(dirname "$0")/../.." && pwd); work=$(mktemp -d); mkdir "$work/classes" "$work/a"
javac -nowarn -d "$work/classes" "$root"/tools/preview/ruin/*.java $(ls "$root"/src/main/java/com/hexhaki/piece/ruin/*.java | grep -v "/OldWorld\|/RuinLoot")
java -cp "$work/classes" Album "$work/a" | grep -v Picked > "$work/keys"
python3 - "$work" "$root/src/main/resources/assets/hexhaki/textures/gui" <<'P'
import sys
from PIL import Image
work, out = sys.argv[1:]
keys = open(f'{work}/keys').read().split()
for name, tail, colours in (('finds', '', 256), ('finds_dark', '_dark', 64)):
    pictures = [Image.open(f'{work}/a/{k}{tail}.png').convert('RGB') for k in keys]
    w, h = pictures[0].size
    sheet = Image.new('RGB', (w * 7, h * ((len(keys) + 6) // 7)))
    for i, p in enumerate(pictures):
        sheet.paste(p, (i % 7 * w, i // 7 * h))
    sheet.quantize(colours, Image.Quantize.MEDIANCUT, dither=Image.Dither.FLOYDSTEINBERG).save(f'{out}/{name}.png', optimize=True)
    open(f'{out}/{name}.png.mcmeta', 'w').write('{"texture": {"blur": true, "clamp": true}}\n')
    print(name, sheet.size)
P
rm -r "$work"

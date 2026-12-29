#!/bin/bash
# ui.sh OUT.png COLUMNS PAGE PICTURE...: the menus drawn by tools/preview/UiPreview from quick.sh's classes (run that first), the named
# pictures of PAGE (masteries: also the bank, the market, the map, the deed, the helm and the crossing) joined into one. ASCII: the game's own
# font sheet (textures/font/ascii.png of a game jar) when there is one at hand; without it the letters are the preview's. ITEMS: that jar's textures/item, for the game's own items. BEHIND: a folder of
# pictures to stand behind the conversations (PICTURE.png each, people.sh's talk: shots).
. "$(dirname "$0")/env.sh"; cd "$R"; out=$(realpath -m "$1"); cols=$2; page=$3; shift 3; U=$W/ui; J=$G/classes:$G/stubs:$JAR:$G/base.jar
rm -rf "$U"; mkdir -p "$U/classes" "$U/pictures"
javac -nowarn -encoding UTF-8 -proc:none -cp "$J" -sourcepath tools/preview -d "$U/classes" tools/preview/UiPreview.java 2>&1 | q | head -10
timeout 100 java ${ASCII:+-Dascii=$ASCII} ${ITEMS:+-Dmcassets=$ITEMS} ${BEHIND:+-Dbehind=$BEHIND} -cp "src/main/resources:$U/classes:$J" UiPreview "$U/pictures" "$page" 2>&1 | q | tail -5
python3 - "$U/pictures" "$out" "$cols" "$@" <<'P'
import sys
from PIL import Image
folder, out, cols, *names = sys.argv[1:]
cols = int(cols)
images = [Image.open(f"{folder}/{n}.png").convert("RGB") for n in names]
w = max(i.width for i in images)
h = max(i.height for i in images)
rows = (len(images) + cols - 1) // cols
sheet = Image.new("RGB", (w * cols + 4 * (cols - 1), h * rows + 4 * (rows - 1)), (40, 40, 40))
for k, i in enumerate(images):
    sheet.paste(i, (k % cols * (w + 4), k // cols * (h + 4)))
sheet.save(out)
print(sheet.size)
P

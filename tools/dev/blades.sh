#!/bin/bash
# blades.sh SCENE OUT/ WxH FROM-TO:STEP: the blades and their clips as the game draws them (tools/preview/BladeShots), after quick.sh. SCENE: rack:KEY,KEY… or clip:NAME:KEY:VIEW
. "$(dirname "$0")/env.sh"; cd "$R"; P=$W/awe; B=$W/blades; mkdir -p "$P" "$B"
J=$G/classes:$G/stubs:$G/base.jar:$JAR
[ -f "$B/done" ] && [ -z "$(find art/atelier art/deckhands tools/deckhands.py tools/crownforge.py tools/katana_mesh.py -newer "$B/done" | head -1)" ] || python3 - "$B" <<'PY'
import os, sys
sys.path[:0] = [".", "tools"]
import build, deckhands, supreme_blades
entries = {**build.atelier_assets(), **build.legend_assets(), **build.mace_assets(), **supreme_blades.resources(), **deckhands.assets()}
for name, data in entries.items():
    path = os.path.join(sys.argv[1], name)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    open(path, "wb").write(data)
open(os.path.join(sys.argv[1], "done"), "w").close()
PY
[ "$P/BladeShots.class" -nt $G/classes ] && [ -z "$(find tools/preview -name '*.java' -newer "$P/BladeShots.class" | head -1)" ] || javac -nowarn -encoding UTF-8 -proc:none -cp $J -sourcepath tools/preview -d "$P" tools/preview/BladeShots.java 2>&1 | q | head -20
java -cp src/main/resources:"$P":"$B":$J BladeShots "$@" 2>&1 | q | head -20

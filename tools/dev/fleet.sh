#!/bin/bash
# fleet.sh: the ships', furniture's and figureheads' assets of the working tree (build.py fleet_assets) laid over the newest finished jar as
# $W/full/build/hexpiece-dev.jar, which every script here then takes as the newest one (about a minute; seconds when no ship changed)
. "$(dirname "$0")/env.sh"; cd "$R"
# (what earlier full builds made of the ships is taken over, never made twice)
export HEXPIECE_BUILD_DIR=$W/fleet; mkdir -p "$HEXPIECE_BUILD_DIR"
for c in "$W"/full/build/{*-cache,hull-shells,rig-models}; do [ -d "$c" ] && cp -r --update=none "$c" "$HEXPIECE_BUILD_DIR/"; done
python3 - "$JAR" "$W/full/build/hexpiece-dev.jar" <<'PY'
import json, os, sys, zipfile
sys.path.insert(0, "."); sys.path.insert(0, "tools")
import build
new = build.fleet_assets()
for ship, other in build.SHARED_ATLASES.items():
    for livery in ("", "_alternate"):
        new.pop(f"assets/hexpiece/textures/entity/ship/{ship}{livery}.png", None)
names = {**build.fleet_names(new), **build.DOCKYARD_LANG, **build.FIGUREHEAD_LANG}
src, dst = sys.argv[1:3]
part = dst + ".part"
with zipfile.ZipFile(src) as z, zipfile.ZipFile(part, "w", zipfile.ZIP_STORED) as out:
    lang = json.loads(z.read(build.LANG))
    lang.update(names)
    new[build.LANG] = json.dumps(lang, ensure_ascii=False).encode()
    for info in z.infolist():
        if info.filename not in new:
            out.writestr(info, z.read(info), zipfile.ZIP_STORED)
    for name, data in new.items():
        out.writestr(name, data)
os.replace(part, dst)
print(len(new), "entries of the fleet's over", os.path.basename(src))
PY

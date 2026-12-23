#!/bin/bash
# static.sh: build.py's static checks on the working tree, after quick.sh, side by side (about a minute). Run before every commit: a
# missing proof line or notice is found here, not nine minutes into the full build.
. "$(dirname "$0")/env.sh"; cd "$W/checks"
rm -rf build/classes build/stubs src verify tools; cp -r $G/classes $G/stubs build/
ln -sfn "$R/input" input; ln -sfn "$R/art" art
for d in src verify tools .github; do cp -r "$R/$d" .; done; cp "$R"/build.py "$R"/*.md .; [ -n "$JAR" ] && cp "$JAR" "build/hexpiece-$(sed -n 's/^VERSION = "\(.*\)"/\1/p' build.py).jar"
# the working tree's own resources and classes into that jar: the checks read them from it, and the last full build's may be older
J="$W"/checks/build/hexpiece-"$(sed -n 's/^VERSION = "\(.*\)"/\1/p' "$R/build.py")".jar
(cd "$R/src/main/resources" && zip -q -r -1 "$J" . -x '*.ogg'); (cd "$G/classes" && zip -q -r -1 "$J" .)
for c in version notices srg_shapes forge_patches impact_fields imu leopard old_phoenix yokai old_ships old_lord animations sword_poses blade_tips; do
 ( a=""; [ $c = version ] && a="build.VERSION"; out=$(python3 -c "import build; build.check_$c($a)" 2>&1 | q | tail -4); echo "$c: ${out:-ok}" ) &
done > "$W/checks/said.txt"; wait
cat "$W/checks/said.txt"; ! grep -q "Error\|not read" "$W/checks/said.txt" # a check that failed fails the script

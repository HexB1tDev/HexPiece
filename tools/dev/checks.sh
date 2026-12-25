#!/bin/bash
# checks.sh [proofs]: every check of the working tree short of the full build, one after another (about 5 minutes; maps.sh once and quick.sh
# before it): the proofs in verify/ made anew (srg-shapes.txt, forge-patches.txt) and prove.sh ("proofs": these alone, under a minute), every
# test suite, static.sh. What each says is in $W/checks/*.txt; how each ended is printed. DragonTests and WildTests fail here (they want
# the finished jar) and pass in full.sh's build.
. "$(dirname "$0")/env.sh"; cd "$R"; O=$W/checks
tools/dev/shapes.sh > "$O/shapes.txt" 2>&1; echo "shapes $?"
rm -rf "$O/stubs"; cp -r stubs "$O/"
(cd "$O" && python3 tools/forge_patches.py > patches.txt 2>&1; echo "patches $?") && cp "$O/verify/forge-patches.txt" verify/
tools/dev/prove.sh 25 > "$O/prove.txt" 2>&1; echo "prove $?"
[ "$1" = proofs ] && exit
tools/dev/tests.sh all > "$O/tests.txt" 2>&1; grep -v '^0' "$W/tests/done.txt"
tools/dev/static.sh > "$O/static.txt" 2>&1; echo "static $?"

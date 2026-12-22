#!/bin/bash
# shapes.sh: verify/srg-shapes.txt made again for the working tree's Minecraft references, after quick.sh and maps.sh
. "$(dirname "$0")/env.sh"; cd "$W/checks"
rm -rf build/classes build/stubs verify tools; cp -r $G/classes $G/stubs build/; cp -r "$R/verify" "$R/tools" .
python3 tools/srg_shapes.py "$W/srg/joined.tsrg" && cp verify/srg-shapes.txt "$R/verify/"

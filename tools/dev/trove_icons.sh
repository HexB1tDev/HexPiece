#!/bin/bash
# trove_icons.sh: the named treasures' icons from their meshes (tools/preview/TroveIcons, tools/trove_icons.py), after quick.sh
. "$(dirname "$0")/env.sh"; cd "$R"; P=$W/landing/troves; mkdir -p $P
J=$G/classes:$G/stubs:$G/base.jar
javac -nowarn -encoding UTF-8 -proc:none -cp $J -sourcepath tools/preview -d $P tools/preview/TroveIcons.java 2>&1 | q | head -20
java -cp $P:$J TroveIcons $P/drawn 2>&1 | q
python3 tools/trove_icons.py $P/drawn $P/sheet.png && echo $P/sheet.png

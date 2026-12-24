#!/bin/bash
# near.sh OUT COLUMNS WxH SHOT...: hand in hand with a partner, both bodies as the game has them (tools/preview/NearShots), after quick.sh;
# OUT a PNG, or a folder of frames when it ends in "/"
. "$(dirname "$0")/env.sh"; cd "$R"; P=$W/near; mkdir -p $P
J=$G/classes:$G/stubs:$JAR:$G/base.jar
javac -nowarn -encoding UTF-8 -proc:none -cp $J -sourcepath tools/preview -d $P tools/preview/NearShots.java 2>&1 | q | grep -v "^Note\|warning" | head -20
java -cp src/main/resources:$P:$J NearShots "$@" 2>&1 | q | head -20

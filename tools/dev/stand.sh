#!/bin/bash
# stand.sh OUT COLUMNS WxH LOOK SHOT...: two on their feet, one in the other's arms (tools/preview/StandShots), after quick.sh
. "$(dirname "$0")/env.sh"; cd "$R"; P=$W/people; mkdir -p $P
J=$G/classes:$G/stubs:$G/base.jar
javac -nowarn -encoding UTF-8 -proc:none -cp $J -sourcepath tools/preview:src/main/java/ -d $P src/main/java/com/hexhaki/piece/cosy/*.java tools/preview/StandShots.java 2>&1 | q | head -20
java ${STAND_OPTS:-} -cp src/main/resources:$P:$J StandShots "$@" 2>&1 | q | head -20

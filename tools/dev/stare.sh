#!/bin/bash
# stare.sh OUT COLUMNS WxH SHOT...: a staring contest (tools/preview/StareShots), after quick.sh
. "$(dirname "$0")/env.sh"; cd "$R"; P=$W/people; mkdir -p $P
J=$G/classes:$G/stubs:$G/base.jar
javac -nowarn -encoding UTF-8 -proc:none -cp $J -sourcepath tools/preview:src/main/java/ -d $P src/main/java/com/hexhaki/piece/cosy/*.java src/main/java/com/hexhaki/piece/stare/*.java src/main/java/com/hexhaki/piece/ui/*HudView.java tools/preview/StareShots.java 2>&1 | q | head -20
java ${STARE_OPTS:-} -cp src/main/resources:$P:$J StareShots "$@" 2>&1 | q | head -20

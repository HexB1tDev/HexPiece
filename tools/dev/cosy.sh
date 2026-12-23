#!/bin/bash
# cosy.sh OUT COLUMNS WxH SHOT...: the scenes in bed through the player's eyes (tools/preview/CosyShots), after quick.sh
. "$(dirname "$0")/env.sh"; cd "$R"; P=$W/people; mkdir -p $P
J=$G/classes:$G/stubs:$G/base.jar
javac -nowarn -encoding UTF-8 -proc:none -cp $J -sourcepath tools/preview:src/main/java/ -d $P src/main/java/com/hexhaki/piece/cosy/*.java src/main/java/com/hexhaki/piece/ui/CosyHudView.java tools/preview/CosyShots.java 2>&1 | q | head -20
java ${COSY_OPTS:-} -cp src/main/resources:$P:$J CosyShots "$@" 2>&1 | q | head -20

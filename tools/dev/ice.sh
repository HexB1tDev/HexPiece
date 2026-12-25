#!/bin/bash
# ice.sh MOVE OUT/ WxH FROM-TO:STEP: an Ice fruit move whole (partisan, ball, pheasant, age, glove, road: tools/preview/IceShots), after quick.sh
. "$(dirname "$0")/env.sh"; cd "$R"; P=$W/awe; mkdir -p $P
J=$G/classes:$G/stubs:$G/base.jar
javac -nowarn -encoding UTF-8 -proc:none -cp $J -sourcepath tools/preview -d $P tools/preview/IceShots.java 2>&1 | q | head -20
java -cp src/main/resources:$P:$J IceShots "$@" 2>&1 | q | head -20

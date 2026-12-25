#!/bin/bash
# awe.sh WILL OUT/ WxH FROM-TO:STEP: a street under a player's Conqueror's Haki of that will (tools/preview/AweShots), after quick.sh
. "$(dirname "$0")/env.sh"; cd "$R"; P=$W/awe; mkdir -p $P
J=$G/classes:$G/stubs:$G/base.jar
javac -nowarn -encoding UTF-8 -proc:none -cp $J -sourcepath tools/preview -d $P tools/preview/AweShots.java 2>&1 | q | head -20
java -cp src/main/resources:$P:$J AweShots "$@" 2>&1 | q | head -20

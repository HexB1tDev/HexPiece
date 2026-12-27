#!/bin/bash
# bond.sh OUT/ WxH FROM-TO:STEP: a player's own as somebody comes for the player (tools/preview/BondShots), after quick.sh; SHOW=HomeShots: a family told to go home; SHOW=ShieldShots: two men before a woman and a child
. "$(dirname "$0")/env.sh"; cd "$R"; P=$W/bond; mkdir -p $P
J=$G/classes:$G/stubs:$G/base.jar
javac -nowarn -encoding UTF-8 -proc:none -cp $J -sourcepath tools/preview -d $P tools/preview/BondShots.java tools/preview/HomeShots.java tools/preview/ShieldShots.java 2>&1 | q | head -20
java -cp src/main/resources:$P:$J ${SHOW:-BondShots} "$@" 2>&1 | q | head -20

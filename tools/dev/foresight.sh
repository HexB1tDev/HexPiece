#!/bin/bash
# foresight.sh SCENE OUT/ WxH FROM-TO:STEP: Visual Haki's foresight through its user's eyes (tools/preview/ForesightShots), after quick.sh. SCENE: fight, short, held, arrow, behind, or AHEAD_10_fight
. "$(dirname "$0")/env.sh"; cd "$R"; P=$W/awe; mkdir -p $P
J=$G/classes:$G/stubs:$G/base.jar:$JAR
[ "$P/ForesightShots.class" -nt $G/classes ] && [ "$P/ForesightShots.class" -nt tools/preview/ForesightShots.java ] || javac -nowarn -encoding UTF-8 -proc:none -cp $J -sourcepath tools/preview -d $P tools/preview/ForesightShots.java 2>&1 | q | head -20
java -cp src/main/resources:$P:$J ForesightShots "$@" 2>&1 | q | head -20

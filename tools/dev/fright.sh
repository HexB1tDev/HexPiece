#!/bin/bash
# fright.sh street|marine OUT/ WxH FROM-TO:STEP...: the frightened street, or the lone Marine (tools/preview/FrightShots), after quick.sh
. "$(dirname "$0")/env.sh"; cd "$R"; P=$W/fright; mkdir -p $P
J=$G/classes:$G/stubs:$G/base.jar
javac -nowarn -encoding UTF-8 -proc:none -cp $J -sourcepath tools/preview -d $P tools/preview/FrightShots.java 2>&1 | q | head -20
java -cp src/main/resources:$P:$J FrightShots "$@" 2>&1 | q | head -20

#!/bin/bash
# stroll.sh OUT/ WxH FROM-TO:STEP FIND [SEED]: a family out walking with their player up to a find (tools/preview/StrollShots), after quick.sh
. "$(dirname "$0")/env.sh"; cd "$R"; P=$W/stroll; mkdir -p $P
J=$G/classes:$G/stubs:$G/base.jar
javac -nowarn -encoding UTF-8 -proc:none -cp $J -sourcepath tools/preview:tools/preview/ruin:src/test/java -d $P tools/preview/StrollShots.java 2>&1 | q | grep -v "^Note" | head -20
java -Xmx5g ${RISE:+-Drise=$RISE} -cp src/main/resources:$P:$J StrollShots "$@" 2>&1 | q | head -20

#!/bin/bash
# release.sh WILL OUT/ WxH FROM-TO:STEP: a held Conqueror's release, the hold before tick 0 and the burst after it (tools/preview/ReleaseShots), after quick.sh
. "$(dirname "$0")/env.sh"; cd "$R"; P=$W/awe; mkdir -p $P
J=$G/classes:$G/stubs:$G/base.jar
javac -nowarn -encoding UTF-8 -proc:none -cp $J -sourcepath tools/preview -d $P tools/preview/ReleaseShots.java 2>&1 | q | head -20
java -cp src/main/resources:$P:$J ReleaseShots "$@" 2>&1 | q | head -20

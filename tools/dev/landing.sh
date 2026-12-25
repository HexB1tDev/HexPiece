#!/bin/bash
# landing.sh OUT/ WxH HULL beach|plank|march FROM-TO:STEP: a warship's Marines come ashore (tools/preview/LandingShots), after quick.sh
. "$(dirname "$0")/env.sh"; cd "$R"; P=$W/landing; mkdir -p $P
J=$G/classes:$G/stubs:$G/base.jar
[ -f $P/$3.mesh ] || python3 tools/preview/landing_mesh.py $G/classes $JAR $P $3 7 2>&1 | q
javac -nowarn -encoding UTF-8 -proc:none -cp $J -sourcepath tools/preview -d $P tools/preview/LandingShots.java 2>&1 | q | head -20
java -cp src/main/resources:$P:$J:$JAR LandingShots $P "$@" 2>&1 | q | head -20

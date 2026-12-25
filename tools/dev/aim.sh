#!/bin/bash
# aim.sh sheet OUT.png | marines OUT/ WxH FROM-TO:STEP | lesson OUT/ WxH FROM-TO:STEP[,FROM-TO:STEP]: somebody taught to shoot (tools/preview/AimShots), after quick.sh
. "$(dirname "$0")/env.sh"; cd "$R"; P=$W/aim; mkdir -p $P
J=$G/classes:$G/stubs:$G/base.jar
javac -nowarn -encoding UTF-8 -proc:none -cp $J -sourcepath tools/preview -d $P tools/preview/AimShots.java 2>&1 | q | head -20
java -cp src/main/resources:$P:$J:$JAR AimShots "$@" 2>&1 | q | head -20

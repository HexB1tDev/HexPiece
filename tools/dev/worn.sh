#!/bin/bash
# worn.sh OUT WxH COLUMNS FROM-TO:STEP VIEW WORN...: the auras and the head effects on a person (tools/preview/WornShots), after quick.sh
. "$(dirname "$0")/env.sh"; cd "$R"; P=$W/worn; mkdir -p $P
J=$G/classes:$G/stubs:$G/base.jar
javac -nowarn -encoding UTF-8 -proc:none -cp $J -sourcepath tools/preview -d $P tools/preview/WornShots.java 2>&1 | q | head -20
java -cp src/main/resources:$P:$J:$JAR WornShots "$@" 2>&1 | q | head -20

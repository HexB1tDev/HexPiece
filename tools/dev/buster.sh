#!/bin/bash
# [BUSTER="-Dshore=120 -Doff=150"] buster.sh OUT/ WxH SEED FROM-TO:STEP "x,z,up" "x,z,up" [FOV]: a Buster Call on a town, two warships off its harbour (tools/preview/BusterShots), after quick.sh
. "$(dirname "$0")/env.sh"; cd "$R"; P=$W/buster; mkdir -p $P/c
J=$G/classes:$G/stubs:$G/base.jar
[ -f $P/g8_breakwater.mesh ] || python3 tools/preview/landing_mesh.py $G/classes $JAR $P g8_breakwater 7 marine 2>&1 | q
javac -nowarn -encoding UTF-8 -proc:none -cp $J -sourcepath tools/preview:tools/preview/ruin:src/test/java -d $P/c tools/preview/BusterShots.java 2>&1 | q | head -20
java -Xmx4g $BUSTER -cp src/main/resources:$P/c:$J:$JAR BusterShots $P "$@" 2>&1 | q | head -20

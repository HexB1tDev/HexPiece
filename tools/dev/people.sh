#!/bin/bash
# people.sh OUT COLUMNS WxH SHOT...: the sea's people as the game draws them (tools/preview/PeopleShots), after quick.sh; OUT a PNG, or a
# folder of frames when it ends in "/"
. "$(dirname "$0")/env.sh"; cd "$R"; P=$W/people; mkdir -p $P
J=$G/classes:$G/stubs:$G/base.jar
javac -nowarn -encoding UTF-8 -proc:none -cp $J -sourcepath tools/preview -d $P tools/preview/PeopleShots.java 2>&1 | q | head -20
java -cp src/main/resources:$P:$J PeopleShots "$@" 2>&1 | q | head -20

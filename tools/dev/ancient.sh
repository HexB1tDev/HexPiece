#!/bin/bash
# [ANCIENT="-Dwhich=port_1 -Dgun=yaw,pitch"] ancient.sh OUT/ WxH HULL FOE PLUTON|GAON|FROST FROM-TO:STEP [GUN]: an ancient cannon in the place of GUN
# (port_1) fired from a ship at another (tools/preview/AncientSeaShots), after quick.sh
. "$(dirname "$0")/env.sh"; cd "$R"; g=${7:-port_1}; P=$W/landing/$3-$g; mkdir -p $P
J=$G/classes:$G/stubs:$G/base.jar
[ -f $P/$3.mesh ] || python3 tools/preview/landing_mesh.py $G/classes $JAR $P $3 7 pirate 0 0 99 gun__$g 2>&1 | q
[ -f $P/$4.mesh ] || python3 tools/preview/landing_mesh.py $G/classes $JAR $P $4 7 marine 2>&1 | q
A=src/main/resources/assets/hexpiece; python3 tools/preview/cannon_mesh.py $A/geo/cannons $A/textures/entity/cannons $P tide_regent ember_maw frost_lance > /dev/null
javac -nowarn -encoding UTF-8 -proc:none -cp $J -sourcepath tools/preview -d $P tools/preview/AncientSeaShots.java 2>&1 | q | head -20
java $ANCIENT -Dwhich=$g -cp src/main/resources:$P:$J:$JAR AncientSeaShots $P "${@:1:6}" 2>&1 | q | head -20

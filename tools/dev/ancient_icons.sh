#!/bin/bash
# ancient_icons.sh: the ancient cannons' icons from their models (tools/preview/CannonIcons, tools/ancient_icons.py), after quick.sh
. "$(dirname "$0")/env.sh"; cd "$R"; P=$W/landing/icons; mkdir -p $P
J=$G/classes:$G/stubs:$G/base.jar; A=src/main/resources/assets/hexpiece
python3 tools/preview/cannon_mesh.py $A/geo/cannons $A/textures/entity/cannons $P tide_regent ember_maw frost_lance > /dev/null
javac -nowarn -encoding UTF-8 -proc:none -cp $J -sourcepath tools/preview -d $P tools/preview/CannonIcons.java 2>&1 | q | head -20
java -cp $P:$J CannonIcons $P $P/drawn tide_regent ember_maw frost_lance 2>&1 | q
python3 tools/ancient_icons.py $P/drawn

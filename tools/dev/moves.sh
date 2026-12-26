#!/bin/bash
# moves.sh SHOTS MOVE OUT/ WxH FROM-TO:STEP: a fruit's move whole, frame by frame, after quick.sh. SHOTS: IceShots (partisan, ball, pheasant,
# age, glove, road), QuakeShots (tap, kaishin, shima, kabutowari, gekishin, split, tsunami, ultimate), LavaShots (tap, funka, meigo, ryusei, hound, erupt, flow), FlameShots (fist,
# flies, ace, lances, sun, body), SandShots (spada, laspada, air, barjan, sables, loose, pesado, girasole, erupt, death, flight, dodge, own,
# ownpalm); the rest by tools/preview/MoveScene.
. "$(dirname "$0")/env.sh"; cd "$R"; P=$W/awe; mkdir -p $P; C=$1; shift
J=$G/classes:$G/stubs:$G/base.jar
[ $P/$C.class -nt tools/preview/$C.java ] && [ $P/$C.class -nt $G/classes ] || javac -nowarn -encoding UTF-8 -proc:none -cp $J -sourcepath tools/preview -d $P tools/preview/$C.java 2>&1 | q | head -20
java -cp src/main/resources:$P:$J $C "$@" 2>&1 | q | head -20

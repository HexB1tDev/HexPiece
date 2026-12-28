#!/bin/bash
# moves.sh SHOTS MOVE OUT/ WxH FROM-TO:STEP: a fruit's move whole, frame by frame, after quick.sh. SHOTS: IceShots (partisan, ball, pheasant,
# age, glove, road), QuakeShots (tap, kaishin, shima, kabutowari, gekishin, split, tsunami, ultimate), LavaShots (tap, funka, meigo, ownmeigo, ryusei, hound, erupt, flow), FlameShots (fist,
# flies, ace, lances, sun, body),
# WillClashShots (clash_160, watch_160, eyes_160, beaten_160, near_160, far_160), PhotonShots (tap, beam, spread, mirror, send, field, fold, snap, held, ownbeam, ownspread, ownmirror, ownsnap), MagnetShots (saws, lob, field, crush, punch, grab, boots, punk, burst …), ToriShots (bullets, flames, chain, rush, twister, sun, pool, ownflames, ownchain, regen), DinoShots (shift, grow, bites, combo, calibur, roar, crush, twin, quake, stampede), CatShots (shigan, rankyaku, soru, tekkai, kamie, cross, shift, barrage, rake, pounce, wheel, guard, king, awaken, six, pistol, sonic, drive), GiraffeShots (shigan, rankyaku, soru, onetwo, grow, shrink, punches, bigan, cannon, sweep, sky, axe, dive), CookShots (convert, sweep, meal, feast, own, dome), FindShots (cuffs, bound, dial, own), WillShots (<will>_hold, _let, _tap, _face, _eyes); the rest by tools/preview/MoveScene.
. "$(dirname "$0")/env.sh"; cd "$R"; P=$W/awe; mkdir -p $P; C=$1; shift
J=$G/classes:$G/stubs:$G/base.jar:$JAR # (the models the build bakes come out of the last finished jar)
[ $P/$C.class -nt $G/classes ] && [ -z "$(find tools/preview -name '*.java' -newer $P/$C.class | head -1)" ] || javac -nowarn -encoding UTF-8 -proc:none -cp $J -sourcepath tools/preview -d $P tools/preview/$C.java 2>&1 | q | head -20
[ -d $P/pack ] || python3 tools/jiki_bake.py $P/pack > /dev/null # (the Magnet fruit's arm and the pack's clips)
java -cp src/main/resources:$P:$P/pack:$J $C "$@" 2>&1 | q | head -20

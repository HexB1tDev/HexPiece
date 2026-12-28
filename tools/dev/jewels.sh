#!/bin/bash
# jewels.sh WHAT OUT ARGS...: the jewelry one can wear, drawn by the game's own code, after quick.sh.
#   art OUT.png COLS WxH SHOT...: pieces close up (tools/preview/JewelShots): neck|head|ear|hand:SKIN:TURN:PIECE, as ear:civilian_3:70:pearl_earrings
#   gift OUT[.png|/] WxH SKIN SWIM WORN GIVEN FROM-TO:STEP VIEW LAST [GASP WORD THANKS]: a piece given to a partner (tools/preview/GiftShots),
#        as civilian_7 1 gold_hoops+sun_cuff ruby_heart_necklace 0-280:28 near hug
#   sellers OUT.png: a town's four jewelers with their own pieces (tools/preview/Jewelers)
#   body OUT.png ARGS...: on a posed player (tools/grand_fleet_view.py has the arguments: --jewels=A,B --poses=stand,clip:NAME@TICK --bounce=1.0).
#        One at a time: its runs share a file.
. "$(dirname "$0")/env.sh"; cd "$R"; P=$W/jewels; mkdir -p "$P"; what=$1; shift
J=$P:$G/classes:$G/stubs:$G/base.jar:$JAR
case $what in art) C=JewelShots;; gift) C=GiftShots;; sellers) C=Jewelers;; body) exec python3 tools/grand_fleet_view.py "$@" --classes="$G/classes:$G/stubs:$G/base.jar:$JAR";; *) sed -n 2,9p "$0"; exit 1;; esac
[ "$C" = GiftShots ] && [ $# = 9 ] && set -- "$@" "FOR ME?" "..." "THANK YOU!"
javac -nowarn -encoding UTF-8 -proc:none -cp "$J" -sourcepath tools/preview -d "$P" tools/preview/$C.java 2>&1 | q | head -20
java -cp "src/main/resources:$J" $C "$@" 2>&1 | q | head -20

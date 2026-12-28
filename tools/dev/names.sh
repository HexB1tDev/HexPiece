#!/bin/bash
# names.sh OUT.png ITEM...: items beside their names as their tooltips show them (tools/preview/NamePreview), from quick.sh's classes. ASCII: the
# game's own letters (textures/font/ascii.png of a game jar), which are not kept here.
. "$(dirname "$0")/env.sh"; cd "$R"; out=$(realpath -m "$1"); shift; U=$W/names; J=$G/classes:$G/stubs:$G/base.jar
mkdir -p "$U"; javac -nowarn -encoding UTF-8 -proc:none -cp "$J" -sourcepath tools/preview -d "$U" tools/preview/NamePreview.java 2>&1 | q | head -10
java -cp "src/main/resources:$U:$J" NamePreview "$out" "$ASCII" "$@" 2>&1 | q | tail -5

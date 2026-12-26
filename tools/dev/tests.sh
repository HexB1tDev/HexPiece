#!/bin/bash
# tests.sh Suite...: the named test suites against quick.sh's classes, side by side. tests.sh all: every suite, TAP (2) at a time, each
# one's output in $W/tests; the lines printed at the end are the suites that failed.
. "$(dirname "$0")/env.sh"; cd "$R"; T=$G/test; rm -rf $T; mkdir -p $T "$W/tests"; rm -f "$W"/tests/*
if [ "$1" = all ]; then set -- $(cd src/test/java/com/hexhaki/piece; find . -name "*Tests.java" | sed 's#^\./##; s#/#.#g; s#\.java$##' | sort); fi
rm -rf $G/tested; cp -r $G/classes $G/tested
F=(); for t in "$@"; do F+=("src/test/java/com/hexhaki/piece/${t//.//}.java"); done
javac --release 17 -nowarn -encoding UTF-8 -proc:none -cp $G/tested:$G/base.jar:$G/stubs -sourcepath src/test/java -d $T "${F[@]}" 2>&1 | q | head -20
# they run in a tree of links to the repository with the newest finished jar as its build/, for the suites that look into the jar itself
V=$W/tree; rm -rf "$V"; mkdir -p "$V/build"; for f in "$R"/* "$R/.github"; do [ "$(basename "$f")" = build ] || ln -s "$f" "$V/"; done; [ -n "$JAR" ] && ln -s "$JAR" "$V/build/"; cd "$V"
printf '%s\n' "$@" | nice -n 10 xargs -P ${TAP:-2} -I{} bash -c 'timeout 900 java -ea -cp '"$T:$G/tested:src/main/resources:$G/base.jar:$G/stubs:$JAR"' com.hexhaki.piece.{} > '"$W"'/tests/{}.txt 2>&1; echo "$? {}" >> '"$W"'/tests/done.txt'
echo "$(grep -c '^0 ' "$W/tests/done.txt") of $# suites pass"
for t in $(grep -v '^0 ' "$W/tests/done.txt" | cut -d' ' -f2); do echo "FAILED $t"; tail -4 "$W/tests/$t.txt" | cut -c1-400; done

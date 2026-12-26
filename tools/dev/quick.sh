#!/bin/bash
# quick.sh: the working tree patched, compiled, guarded and linked by the JVM's verifier, without its assets (about 25 seconds)
. "$(dirname "$0")/env.sh"; cd "$R"
rm -rf $G/tools $G/classes $G/stubs $G/base.jar; mkdir -p $G/tools $G/classes $G/stubs
(javac $E -nowarn -d $G/tools patch/*.java 2>&1 | q; java $E -cp $G/tools PiecePatch input/hexhaki-2.1.0.jar $G/base.jar 6.9.0 2>&1 | q) &
(javac --release 17 -nowarn -encoding UTF-8 -proc:none -d $G/stubs $(find stubs -name '*.java') 2>&1 | q) & wait
[ -f $G/base.jar ] || { echo "PATCH FAILED"; exit 1; }
javac -encoding UTF-8 -proc:none -Xlint:all -Xlint:-options -Xlint:-classfile -Xlint:-serial -Xlint:-processing -Werror --release 17 -cp $G/base.jar:$G/stubs -d $G/classes $(find src/main/java -name '*.java') > $G/javac.log 2>&1 || { q < $G/javac.log | head -40; echo "COMPILE FAILED"; exit 1; }
java $E -cp $G/tools Guarded $G/classes $G/guarded.txt 2>&1 | q
python3 - <<PY
import zipfile,os
G='$G'; z=zipfile.ZipFile(G+'/base.jar'); o=zipfile.ZipFile(G+'/out.jar','w',zipfile.ZIP_STORED)
for n in z.namelist():
    if n.endswith('.class'): o.writestr(n,z.read(n))
for d,_,fs in os.walk(G+'/classes'):
    for f in fs:
        p=os.path.join(d,f); o.write(p,os.path.relpath(p,G+'/classes'))
o.close()
PY
java $E -cp $G/tools LoopVerify $G/out.jar 2>&1 | q | cut -c1-260 | head -12 &
java $E -cp $G/tools Guarded --check $G/out.jar 2>&1 | q | head -12 &
java -cp $G/tools JvmVerify $G/out.jar $G/stubs $G/guarded.txt 2>&1 | q | cut -c1-900 | tail -12 &
wait

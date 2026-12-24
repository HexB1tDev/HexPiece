#!/bin/bash
# prove.sh [lines]: every outside reference of the working tree proven (patch/PieceVerify), after quick.sh
. "$(dirname "$0")/env.sh"; cd "$R"
python3 - <<PY
import zipfile
a=zipfile.ZipFile('$G/out.jar'); b=zipfile.ZipFile('input/hexhaki-2.1.0.jar'); m={i.filename:i.CRC for i in b.infolist()}
open('$G/changed.txt','w').write(''.join(i.filename+'\n' for i in a.infolist() if i.filename.endswith('.class') and m.get(i.filename)!=i.CRC))
PY
java $E -cp $G/tools PieceVerify $G/out.jar input/hexhaki-2.1.0.jar $G/stubs $G/changed.txt verify/api-allowlist.txt verify/hexghoul-allowlist.txt 2>&1 | grep -v "Picked up" | tail -${1:-25} | cut -c1-300
proof=${PIPESTATUS[0]}
python3 - <<PY
import sys; sys.path.insert(0,'.')
import build
g=set()
for f in ('$G/guarded.txt','$G/guarded-all.txt'):
    try: g|=set(open(f).read().split())
    except OSError: pass
old=set(__import__('zipfile').ZipFile('input/hexhaki-2.1.0.jar').namelist())
bad=[c for c in open('$G/changed.txt').read().split() if c in old and c not in build.PATCHED and c not in g]
print('scope:', bad or 'ok')
PY
[ "$proof" = 0 ] || { echo "PROOF FAILED"; exit 1; }

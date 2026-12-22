# Sourced by the scripts beside it. R: the repository; W: the work folder (HEXWORK, else ~/hexwork), never inside the repository.
R=$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)
W=${HEXWORK:-$HOME/hexwork}
G=$W/quick
mkdir -p "$W/full" "$W/checks/build" "$G"
E=""; for p in "" .tree .tree.analysis .util .commons; do E="$E --add-exports java.base/jdk.internal.org.objectweb.asm$p=ALL-UNNAMED"; done
q() { grep -v "Picked up"; }
JAR=$(ls -t "$W"/full/build/hexpiece-*.jar 2>/dev/null | head -1)

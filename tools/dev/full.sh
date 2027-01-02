#!/bin/bash
# full.sh LOG [REV]: the whole build.py on a committed revision (HEAD) in its own tree, its caches kept from build to build, in the
# background (about 9 minutes, 20 the first time). Green only when LOG ends with "Verified hexpiece-<version>.jar ... suites pass."
. "$(dirname "$0")/env.sh"; log=$(realpath -m "$1")
# what build.py writes the jar with (build.yml installs the same): missing, it is only found out at the very end
python3 -c "import numpy, PIL, oxipng, deflate" 2>/dev/null || python3 -m pip install --quiet numpy pillow pyoxipng==9.1.1 deflate==0.9.0 || exit 1
cd "$W/full" && find . -mindepth 1 -maxdepth 1 ! -name build -exec rm -rf {} + && git -C "$R" archive "${2:-HEAD}" | tar xf - || exit 1
nohup python3 -u build.py > "$log" 2>&1 &
echo "building $(git -C "$R" rev-parse --short "${2:-HEAD}") -> $log"

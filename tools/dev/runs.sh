#!/bin/bash
# runs.sh: waits up to 100 seconds for the newest "Build HexPiece" run on main, then prints its commit, how it stands, and the latest release
for i in $(seq 1 7); do
    r=$(gh api "repos/HexB1tDev/HexPiece/actions/runs?branch=main&per_page=1" --jq '.workflow_runs[0]|"\(.head_sha[0:7]) \(.status) \(.conclusion)"')
    case "$r" in *completed*) break;; esac
    sleep 14
done
echo "$r $(gh api repos/HexB1tDev/HexPiece/releases/latest --jq .tag_name)"

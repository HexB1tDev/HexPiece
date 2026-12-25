#!/bin/bash
# maps.sh: the mappings tools/srg_prove.py, tools/srg_shapes.py and tools/srg_names.py read, into $W/srg (never into the repository)
. "$(dirname "$0")/env.sh"; mkdir -p "$W/srg"
curl -sfL https://raw.githubusercontent.com/MinecraftForge/MCPConfig/master/versions/release/1.20.1/joined.tsrg -o "$W/srg/joined.tsrg"
curl -sfL https://raw.githubusercontent.com/FabricMC/intermediary/master/mappings/1.20.1.tiny -o "$W/srg/inter.tiny"
python3 - "$W/srg/client.txt" <<'P'
import json, sys, urllib.request
get = lambda url: urllib.request.urlopen(url, timeout=60).read()
versions = json.loads(get("https://piston-meta.mojang.com/mc/game/version_manifest_v2.json"))["versions"]
version = json.loads(get(next(v["url"] for v in versions if v["id"] == "1.20.1")))
open(sys.argv[1], "wb").write(get(version["downloads"]["client_mappings"]["url"]))
P
wc -c "$W/srg/joined.tsrg" "$W/srg/inter.tiny" "$W/srg/client.txt"

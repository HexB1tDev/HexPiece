#!/bin/bash
# maps.sh: the mappings tools/srg_prove.py and tools/srg_shapes.py read, into $W/srg
. "$(dirname "$0")/env.sh"; mkdir -p "$W/srg"
curl -sfL https://raw.githubusercontent.com/MinecraftForge/MCPConfig/master/versions/release/1.20.1/joined.tsrg -o "$W/srg/joined.tsrg"
curl -sfL https://raw.githubusercontent.com/FabricMC/intermediary/master/mappings/1.20.1.tiny -o "$W/srg/inter.tiny"
wc -c "$W/srg/joined.tsrg" "$W/srg/inter.tiny"

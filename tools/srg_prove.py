#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""4.3.8: the SRG name of a Minecraft member and its evidence for verify/api-allowlist.txt, from three mappings (nothing of Minecraft
itself can be downloaded here; GitHub raw files can):
  - FabricMC yarn 1.20.1 (raw.githubusercontent.com/FabricMC/yarn/1.20.1/mappings/<yarn path>.mapping): yarn name -> intermediary;
  - FabricMC intermediary 1.20.1.tiny (obfuscated -> intermediary, with the obfuscated descriptor);
  - MCPConfig 1.20.1 joined.tsrg (obfuscated -> SRG).
The Mojang class names (what the code and the allowlist use) are not in any of them: give the class's Mojang name; the descriptor's
classes are printed with their yarn names to be written in Mojang names by hand (and checked against what the project already uses).

Usage: python3 tools/srg_prove.py MAPS_DIR <yarn class path> <member yarn name> [more member names ...]
  e.g. python3 tools/srg_prove.py scratchpad/maps net/minecraft/entity/Entity updatePassengerPosition canAddPassenger
MAPS_DIR holds inter.tiny and joined.tsrg; the yarn files are fetched into MAPS_DIR/yarn/.
"""
import os
import re
import sys
import urllib.request

YARN = "https://raw.githubusercontent.com/FabricMC/yarn/1.20.1/mappings/"


def yarn_file(maps, path):
    local = os.path.join(maps, "yarn", path + ".mapping")
    if not os.path.exists(local):
        os.makedirs(os.path.dirname(local), exist_ok=True)
        with urllib.request.urlopen(YARN + path + ".mapping", timeout=60) as r:
            data = r.read()
        with open(local, "wb") as h:
            h.write(data)
    return open(local, encoding="utf-8").read().splitlines()


def parse_yarn(lines):
    """{(inner class path), {'class': intermediary, 'methods': [(inter, yarn, desc)], 'fields': [...]}} for the file's classes."""
    classes = {}
    stack = []
    for line in lines:
        depth = len(line) - len(line.lstrip("\t"))
        parts = line.strip().split()
        if not parts:
            continue
        if parts[0] == "CLASS":
            stack = stack[:depth]
            inter = parts[1]
            name = parts[2] if len(parts) > 2 else parts[1]
            stack.append((inter, name))
            key = "$".join(n for _, n in stack)
            full = "$".join(i.split("/")[-1] if k else i for k, (i, _) in enumerate(stack))
            classes[key] = {"class": full, "methods": [], "fields": []}
        elif parts[0] in ("METHOD", "FIELD") and stack:
            cur = classes["$".join(n for _, n in stack[:depth])] if depth <= len(stack) else None
            if cur is None:
                continue
            inter = parts[1]
            if parts[0] == "METHOD":
                name = parts[2] if len(parts) > 3 else inter
                desc = parts[-1]
                cur["methods"].append((inter, name, desc))
            else:
                name = parts[2] if len(parts) > 3 else inter
                desc = parts[-1]
                cur["fields"].append((inter, name, desc))
    return classes


def main():
    maps = sys.argv[1]
    path = sys.argv[2]
    wanted = sys.argv[3:]
    classes = parse_yarn(yarn_file(maps, path.split("$")[0]))
    inter_obf = {}
    members = {}
    yarn_of = {}
    for line in open(os.path.join(maps, "inter.tiny"), encoding="utf-8"):
        p = line.rstrip("\n").split("\t")
        if p[0] == "CLASS":
            inter_obf[p[2]] = p[1]
            yarn_of[p[1]] = p[2]
        elif p[0] in ("METHOD", "FIELD"):
            members[(p[1], p[4])] = (p[0], p[3], p[2])
    tsrg = {}
    cur = None
    for line in open(os.path.join(maps, "joined.tsrg"), encoding="utf-8"):
        if line.startswith("tsrg2"):
            continue
        if not line.startswith("\t"):
            cur = line.split()[0]
            continue
        if line.startswith("\t\t"):
            continue
        p = line.split()
        if len(p) >= 3 and p[2].startswith(("m_", "f_")) or len(p) >= 2 and p[1].startswith("f_"):
            if len(p) >= 3 and p[1].startswith("("):
                tsrg[(cur, p[0], p[1])] = p[2]
            else:
                tsrg[(cur, p[0], None)] = p[1]
    key = path.split("/")[-1]
    for k, c in classes.items():
        if k == key or k.endswith("$" + key.split("$")[-1]) and "$" in key:
            cls = c
            break
    else:
        cls = classes[list(classes)[0]]
    obf_class = inter_obf.get(cls["class"])
    print("class %s: intermediary %s, obfuscated %s" % (path, cls["class"], obf_class))
    for name in wanted:
        found = False
        for kind, entries in (("METHOD", cls["methods"]), ("FIELD", cls["fields"])):
            for inter, yname, desc in entries:
                if yname != name:
                    continue
                m = members.get((obf_class, inter))
                if m is None:
                    print("  %s %s: intermediary %s not in inter.tiny under %s" % (kind, name, inter, obf_class))
                    continue
                _, obf_name, obf_desc = m
                srg = tsrg.get((obf_class, obf_name, obf_desc if kind == "METHOD" else None))
                readable = re.sub(r"L([^;]+);", lambda g: "L" + yarn_of.get(g.group(1), g.group(1)) + ";", obf_desc)
                print("  %s %s -> %s   obf %s %s   intermediary %s   desc (intermediary classes) %s" % (
                    kind, name, srg, obf_name, obf_desc, inter, readable))
                print("    evidence: [srg] %s: joined.tsrg %s \"%s %s %s\"; intermediary %s %s %s %s (yarn %s)" % (
                    name, obf_class, obf_name, obf_desc if kind == "METHOD" else "", srg, kind, obf_class, obf_desc, inter, name))
                found = True
        if not found:
            print("  %s: not found in %s" % (name, path))


if __name__ == "__main__":
    main()

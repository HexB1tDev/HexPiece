# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""srg_names.py Class|Class#member[#(params)] ...: the lines of verify/api-allowlist.txt for members of the game by their official names, with the
evidence (Mojang's own mappings joined with MCPConfig's); tools/dev/maps.sh fetches both into $HEXWORK/srg first."""
import os
import re
import sys

FOLDER = os.path.join(os.environ.get("HEXWORK", os.path.expanduser("~/hexwork")), "srg")
PRIMITIVES = {"int": "I", "boolean": "Z", "float": "F", "double": "D", "long": "J", "byte": "B", "short": "S", "char": "C", "void": "V"}


def official():
    names, members, current = {}, {}, None
    for line in open(os.path.join(FOLDER, "client.txt")):
        if line.startswith("#"):
            continue
        if not line.startswith(" "):
            current, short = line.strip().rstrip(":").split(" -> ")
            names[current], members[current] = short, []
        else:
            m = re.match(r"(?:\d+:\d+:)?(\S+) ([^\s(]+)(\([^)]*\))? -> (\S+)", line.strip())
            members[current].append((m[1], m[2], m[3], m[4]))
    return names, members


def searge():
    out, current = {}, None
    for line in open(os.path.join(FOLDER, "joined.tsrg")):
        line = line.rstrip("\n")
        if line.startswith("\t\t") or line.startswith("tsrg2"):
            continue
        part = line.strip().split(" ")
        if not line.startswith("\t"):
            current = out.setdefault(part[0], {})
        elif part[1].startswith("("):
            current.setdefault((part[0], part[1]), part[2])
        else:
            current[(part[0], None)] = part[1]
    return out


def descriptor(kind, names=None):
    depth = kind.count("[]")
    base = kind.replace("[]", "")
    named = names.get(base, base) if names is not None else base
    return "[" * depth + PRIMITIVES.get(base, "L" + named.replace(".", "/") + ";")


def main():
    names, members = official()
    joined = searge()
    for asked in sys.argv[1:]:
        name, member, *params = (asked + "#" * ("#" not in asked)).split("#")
        for full in (k for k in names if k == name or k.endswith("." + name)):
            if not member:
                print(f'C {full.replace(".", "/")}   # [srg] {full}: joined.tsrg {names[full]}')
                continue
            for returns, called, takes, short in members[full]:
                if called != member or params and params[0] != (takes or ""):
                    continue
                of = [x for x in takes[1:-1].split(",") if x] if takes else []
                hidden = "(" + "".join(descriptor(x, names) for x in of) + ")" + descriptor(returns, names) if takes else None
                real = "(" + "".join(descriptor(x) for x in of) + ")" + descriptor(returns) if takes else descriptor(returns)
                srg = joined.get(names[full].replace(".", "/"), {}).get((short, hidden), called if called == "<init>" else "?")
                print(f'{"M" if takes else "F"} {full.replace(".", "/")} {srg} {real}   # [srg] {called}: joined.tsrg {names[full]} '
                      f'"{short} {hidden + " " if hidden else ""}{srg}"')


if __name__ == "__main__":
    main()

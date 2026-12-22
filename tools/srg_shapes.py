#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""2.5.1: the real shape of every obfuscated (SRG) member HexPiece's own classes reference, from MCPConfig's joined.tsrg for 1.20.1.

Why (the owner's crash on Ryou, 2.5.0): RyouGlow called RenderTarget.m_83961_(int, int, boolean) for blitToScreen; in 1.20.1 m_83961_
is RenderTarget's c (Z)V and blitToScreen(int, int, boolean) is m_83957_. The stub and the allowlist both had the wrong name, so the
build passed and the game threw NoSuchMethodError. Each SRG id names exactly one member, so a reference whose descriptor differs from
the id's own in joined.tsrg is wrong. This writes verify/srg-shapes.txt (each referenced SRG method's descriptor as joined.tsrg has it,
obfuscated; each referenced field), and build.py (check_srg_shapes) checks every reference against it, offline.

Run it when build.py says a reference is not in the file (needs GitHub raw files, or a joined.tsrg given):
  python3 tools/srg_shapes.py [path/to/joined.tsrg]      (after a build: it reads build/classes)
"""
import functools
import os
import re
import subprocess
import sys
import urllib.request

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
URL = "https://raw.githubusercontent.com/MinecraftForge/MCPConfig/master/versions/release/1.20.1/joined.tsrg"
OUT = os.path.join(ROOT, "verify", "srg-shapes.txt")
REF = re.compile(r"// (?:Method|InterfaceMethod|Field) ([\w/$]+)\.(m_\d+_|f_\d+_):(\S+)")


def javap(commands):
    """What javap says for each of the argument lists, in their order: as many at once as there are processors, four at most."""
    from concurrent.futures import ThreadPoolExecutor
    with ThreadPoolExecutor(max(1, min(4, os.cpu_count() or 1))) as pool:
        return list(pool.map(lambda args: subprocess.run(["javap"] + args, capture_output=True, text=True, check=True).stdout, commands))


@functools.lru_cache(maxsize=None)
def references(classes):
    """Every SRG member referenced by HexPiece's classes under classes: {(name, descriptor)}. Read once a run: the build asks twice."""
    files = []
    for base, _, names in os.walk(os.path.join(classes, "com", "hexhaki", "piece")):
        files += [os.path.join(base, n) for n in names if n.endswith(".class")]
    found = set()
    parts = [files[i:i + 200] for i in range(0, len(files), 200)]
    for out in javap([["-c", "-p"] + part for part in parts]):
        for _, name, desc in REF.findall(out):
            found.add((name, desc))
    # 4.9.5: and every SRG-named method HexPiece's classes declare (an override of Minecraft's: a wrong id would override nothing)
    for out in javap([["-p", "-s"] + part for part in parts]):
        for name, desc in MEMBER.findall(out):
            found.add((name, desc))
    # 4.9.5: the mixins (com/hexhaki/piece/mixin, no refmap): their targets are SRG names in annotation strings, and their @Shadow
    # members are SRG-named fields and methods of their own; each must exist in 1.20.1 as written
    mixins = [f for f in files if os.sep + "mixin" + os.sep in f]
    for out in javap([["-v", "-p", f] for f in mixins]):
        for name, desc in MIXIN_TARGET.findall(out):
            found.add((name, desc))
        for name in FIELD_TARGET.findall(out):
            found.add((name, ""))
        for name, desc in MEMBER.findall(out):
            found.add((name, desc))
    return frozenset(found)


# a mixin's field named in its annotations (an @Accessor's target): "f_46017_"
FIELD_TARGET = re.compile(r"= Utf8\s+(f_\d+_)$", re.M)
# a mixin's target in its annotations: "m_20272_(Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/Vec3;" or an INVOKE target
# "Lnet/minecraft/...;m_134129_(D)D"
MIXIN_TARGET = re.compile(r"= Utf8\s+(?:L[\w/$]+;)?(m_\d+_)(\([^)\s]*\)\S+)")
# an SRG-named member a class declares (an override, a mixin's @Shadow; not a lambda named after one): its declaration, its descriptor
MEMBER = re.compile(r"\n  [^\n(]* (m_\d+_|f_\d+_)[(;][^\n]*\n    descriptor: (\S+)")


def shape(desc):
    return re.sub(r"L[^;]+;", "L;", desc)


def main():
    text = open(sys.argv[1], encoding="utf-8").read() if len(sys.argv) > 1 else urllib.request.urlopen(URL).read().decode("utf-8")
    methods = {}
    fields = set()
    for line in text.splitlines():
        if line.startswith("\t") and not line.startswith("\t\t"):
            parts = line.strip().split(" ")
            if len(parts) == 4 and parts[2].startswith("m_"):
                methods.setdefault(parts[2], set()).add(parts[1])
            elif len(parts) == 3 and parts[1].startswith("f_"):
                fields.add(parts[1])
    refs = references(os.environ.get("HEXPIECE_CLASSES", os.path.join(ROOT, "build", "classes")))  # or a fast compile's own
    lines = []
    wrong = []
    for name in sorted({n for n, _ in refs}):
        if name.startswith("m_"):
            if name not in methods:
                wrong.append(f"{name}: no such method in joined.tsrg")
                continue
            lines += [f"{name} {d}" for d in sorted(methods[name])]
            for n, d in refs:
                if n == name and shape(d) not in {shape(x) for x in methods[name]}:
                    wrong.append(f"{name} {d}: joined.tsrg has {', '.join(sorted(methods[name]))}")
        else:
            if name not in fields:
                wrong.append(f"{name}: no such field in joined.tsrg")
                continue
            lines.append(name)
    with open(OUT, "w", encoding="utf-8") as handle:
        handle.write("# SRG members HexPiece references, as MCPConfig's 1.20.1 joined.tsrg has them (method: id, obfuscated descriptor; "
                     "field: id). Written by tools/srg_shapes.py; checked by build.py.\n")
        handle.write("\n".join(lines) + "\n")
    print(f"{OUT}: {len(lines)} members")
    for w in wrong:
        print("WRONG", w)
    sys.exit(1 if wrong else 0)


if __name__ == "__main__":
    main()

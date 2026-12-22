#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""5.2.2 (the owner's crash on start, every version from 5.1.8 to 5.2.1: "STILL CRASHING", Mixin's critical injection failure as
Minecraft's Entity loaded during its registries' bootstrap): what Forge's own patches change in the Minecraft classes HexPiece touches.

Why: every name was proven against vanilla 1.20.1 (joined.tsrg, verify/srg-shapes.txt), but the game runs Minecraft as Forge patches it.
Forge's Entity patch removes vanilla's playMuffledStepSound m_280568_ (BlockState)V (and re-signs its caller with block positions:
playCombinationStepSounds(BlockState, BlockState, BlockPos, BlockPos), playMuffledStepSound(BlockState, BlockPos), Forge's own names); 5.1.8's
mixin injected into m_280568_ with require 1, so the game could not start. This reads Forge's patch (MinecraftForge's 1.20.1 branch,
patches/minecraft/<class>.java.patch, GitHub raw) of every Minecraft class HexPiece's classes reference or its mixins target, and of each
one's superclasses as the stubs give them, and writes verify/forge-patches.txt:

  scanned <class> <sha256 of its patch | none>
  removed <class> <member> <declaration as vanilla had it>      (a declaration of an SRG member Forge takes out or changes)
  added <class> <name> <declaration as Forge has it>            (a declaration Forge adds under its own name: a mixin may target it)

build.py (check_forge_patches) checks, offline, that no reference or mixin target of HexPiece's names a removed member, that every
Minecraft class referenced was scanned, and that every mixin target that is not an SRG name is one Forge adds to that class.

Run it when build.py says a class was not scanned (needs GitHub raw files):  python3 tools/forge_patches.py   (after a build: build/classes)
"""
import functools
import hashlib
import os
import re
import subprocess
import sys
import urllib.error
import urllib.request
from concurrent.futures import ThreadPoolExecutor

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
BRANCH = "1.20.1"
URL = "https://raw.githubusercontent.com/MinecraftForge/MinecraftForge/" + BRANCH + "/patches/minecraft/{}.java.patch"
OUT = os.path.join(ROOT, "verify", "forge-patches.txt")
MODIFIERS = r"(?:(?:public|protected|private|static|final|abstract|synchronized|native|default|transient|volatile)\s+)*"
METHOD = re.compile(r"^([-+])\s+(?:@\w+(?:\([^)]*\))?\s+)*" + MODIFIERS + r"(?:<[^>]*>\s+)?([\w.$\[\]<>?, ]+?)\s+([A-Za-z_$][\w$]*)\s*\(([^)]*)\)\s*(?:throws [\w., ]+)?\s*[{;]?\s*$")
FIELD = re.compile(r"^([-+])\s+(?:@\w+(?:\([^)]*\))?\s+)*" + MODIFIERS + r"([\w.$\[\]<>?, ]+?)\s+(f_\d+_)\s*(?:=.*)?;\s*$")
EXTENDS = re.compile(r"^(?:public |final |abstract |protected |private |static )*class com\.hexhaki\.piece\.[\w.$]+(?:<.*?>)? extends (net\.minecraft\.[\w.$]+)", re.M)
KEYWORDS = {"return", "new", "else", "throw", "if", "for", "while", "switch", "case", "catch", "synchronized"}


def params(text):
    """A parameter list's types alone ("BlockState p_1, BlockPos pos" -> "BlockState,BlockPos"): generics, annotations, final dropped."""
    out = []
    depth = 0
    cur = ""
    for ch in text:
        depth += ch == "<"
        depth -= ch == ">"
        if ch == "," and depth == 0:
            out.append(cur)
            cur = ""
        else:
            cur += ch
    if cur.strip():
        out.append(cur)
    types = []
    for p in out:
        p = re.sub(r"@\w+(\([^)]*\))?", "", p).replace("final ", "").strip()
        p = re.sub(r"<.*>", "", p)
        parts = p.split()
        types.append(parts[0] if len(parts) > 1 else p)
    return ",".join(types)


def kind_of(text):
    """A declaration's type, its generics dropped ("Map<K, V>" -> "Map"), or None where there is none."""
    words = re.sub(r"<.*>", "", text).split()
    return words[-1] if words else None


def declarations(patch):
    """[(sign, kind, name, declaration)] of every method or field declaration a patch removes (-) or adds (+)."""
    found = []
    for line in patch.splitlines():
        if not line.startswith(("-", "+")) or line.startswith(("---", "+++")):
            continue
        m = METHOD.match(line)
        ret = kind_of(m.group(2)) if m else None
        if ret and m.group(3) not in KEYWORDS and ret not in KEYWORDS and "=" not in m.group(2) and "." not in m.group(3):
            found.append((m.group(1), "method", m.group(3), f"{ret} {m.group(3)}({params(m.group(4))})"))
            continue
        f = FIELD.match(line)
        ftype = kind_of(f.group(2)) if f else None
        if ftype:
            found.append((f.group(1), "field", f.group(3), f"{ftype} {f.group(3)}"))
    return found


def changes(patch):
    """(removed, added): removed {name: declaration} of SRG members a patch takes out or re-signs (a - declaration with no + of the same
    declaration); added {name: [declaration]} of the declarations it adds under names that are not SRG ids (Forge's own)."""
    decls = declarations(patch)
    plus = {d for s, _, _, d in decls if s == "+"}
    removed = {}
    added = {}
    for s, _, name, d in decls:
        if s == "-" and re.fullmatch(r"[mf]_\d+_", name) and d not in plus:
            removed[name] = d
        if s == "+" and not re.fullmatch(r"[mf]_\d+_", name):
            added.setdefault(name, []).append(d)
    return removed, added


REF = re.compile(r"// (?:Method|InterfaceMethod|Field) (net/minecraft/[\w/$]+)\.([\w$<>]+):")
MIXIN_ANNOTATION = re.compile(r"Lorg/spongepowered/asm/mixin/Mixin;")


def outer(name):
    return name.split("$", 1)[0]


def referenced(classes):
    """{Minecraft class (outer, slashes)}: every one HexPiece's classes reference by a member, and every mixin's target."""
    files = []
    for base, _, names in os.walk(os.path.join(classes, "com", "hexhaki", "piece")):
        files += [os.path.join(base, n) for n in names if n.endswith(".class")]
    owners = set()
    import srg_shapes
    for out in srg_shapes.javap([["-c", "-p"] + files[i:i + 200] for i in range(0, len(files), 200)]):
        for owner, _ in REF.findall(out):
            owners.add(outer(owner))
        # a Minecraft class one of ours extends, though no SRG member of it is called: its overrides only work if Forge's patch keeps
        # what they override
        for sup in EXTENDS.findall(out):
            owners.add(outer(sup.replace(".", "/")))
    for f in files:
        if os.sep + "mixin" + os.sep in f:
            for target in mixin_targets(f)[0]:
                owners.add(outer(target))
    return owners


def mixin_targets(path):
    """([target classes], [(method or field name, descriptor or "")]) of one mixin class, from its annotations (javap -v)."""
    out = subprocess.run(["javap", "-v", "-p", path], capture_output=True, text=True, check=True).stdout
    targets = [t.replace(".", "/") for t in re.findall(r"value=\[class L?(net[./]minecraft[./][\w./$]+?);?\]", out)]
    names = []
    for m in re.findall(r"= Utf8\s+(?:L[\w/$]+;)?([A-Za-z_$][\w$]*)(\([^)\s]*\)\S+)\s*$", out, re.M):
        names.append(m)
    return targets, names


@functools.lru_cache(maxsize=None)
def parent(cls, stubs):
    """The Minecraft class {@code cls} extends, as the stubs give it (they mirror Minecraft's own: what HexPiece compiles against)."""
    path = os.path.join(stubs, cls + ".class")
    if not os.path.exists(path):
        return None
    text = subprocess.run(["javap", "-p", path], capture_output=True, text=True).stdout
    m = re.search(r"class [\w.$]+(?:<.*?>)? extends (net\.minecraft\.[\w.$]+)", text)
    return outer(m.group(1).replace(".", "/")) if m else None


def supers(cls, stubs):
    """{cls's superclasses}."""
    out = set()
    while (cls := parent(cls, stubs)) is not None and cls not in out:
        out.add(cls)
    return out


def fetch(cls):
    """Forge's patch of {@code cls} (None: Forge leaves it as it is), kept under build/forge-patches once fetched."""
    cache = os.path.join(ROOT, "build", "forge-patches", cls + ".patch")
    if os.path.exists(cache):
        text = open(cache, encoding="utf-8").read()
        return None if text == "none" else text
    try:
        with urllib.request.urlopen(URL.format(cls), timeout=30) as r:
            text = r.read().decode("utf-8")
    except urllib.error.HTTPError as e:
        if e.code != 404:
            raise
        text = None
    os.makedirs(os.path.dirname(cache), exist_ok=True)
    with open(cache, "w", encoding="utf-8") as f:
        f.write("none" if text is None else text)
    return text


def main():
    classes = os.path.join(ROOT, "build", "classes")
    stubs = os.path.join(ROOT, "build", "stubs")
    owners = referenced(classes)
    with ThreadPoolExecutor(4) as pool:
        for more in pool.map(lambda o: supers(o, stubs), sorted(owners)):
            owners = owners | more
        list(pool.map(fetch, sorted(owners)))  # every patch at hand first, four at a time
    lines = ["# tools/forge_patches.py: what Forge's 1.20.1 patches change in the Minecraft classes HexPiece touches (build.py check_forge_patches)"]
    for cls in sorted(owners):
        patch = fetch(cls)
        if patch is None:
            lines.append(f"scanned {cls} none")
            continue
        lines.append(f"scanned {cls} {hashlib.sha256(patch.encode()).hexdigest()}")
        removed, added = changes(patch)
        for name, d in sorted(removed.items()):
            lines.append(f"removed {cls} {name} {d}")
        for name, ds in sorted(added.items()):
            for d in sorted(set(ds)):
                lines.append(f"added {cls} {name} {d}")
    with open(OUT, "w", encoding="utf-8") as f:
        f.write("\n".join(lines) + "\n")
    print(f"{OUT}: {sum(l.startswith('scanned') for l in lines)} classes, {sum(l.startswith('removed') for l in lines)} members Forge removes")


if __name__ == "__main__":
    sys.exit(main())

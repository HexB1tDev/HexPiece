#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""HexPiece's authorship and disclaimer notice: the header every Java and Python source file of HexPiece starts with.

build.py (check_notices) fails if a source file is missing it. The tools that write Java sources put JAVA_HEADER at their top.

Usage: python3 tools/notice.py   (adds the notice to every source file that does not have it yet)
"""
import os
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))

LINES = (
    "HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.",
    "Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.",
    "",
    "HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,",
    "characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source",
    "material and claims no rights to it.",
    "NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.",
    "See LICENSE, LEGAL.md and CREDITS.md.",
)
JAVA_HEADER = "/*\n" + "".join((" * " + line).rstrip() + "\n" for line in LINES) + " */\n"
PY_HEADER = "".join(("# " + line).rstrip() + "\n" for line in LINES)
MARK = LINES[1]

# The sources the notice is checked on: HexPiece's own code. stubs/ (compile-only copies of Minecraft and Forge signatures) and
# build/ are not HexPiece's work and are left alone.
JAVA_ROOTS = ("src/main/java", "src/test/java", "patch", "tools/preview")
PY_ROOTS = ("tools",)
PY_FILES = ("build.py",)


def java_files():
    for top in JAVA_ROOTS:
        for folder, _dirs, files in os.walk(os.path.join(ROOT, top)):
            for name in sorted(files):
                if name.endswith(".java"):
                    yield os.path.join(folder, name)


def python_files():
    for name in PY_FILES:
        yield os.path.join(ROOT, name)
    for top in PY_ROOTS:
        for folder, dirs, files in os.walk(os.path.join(ROOT, top)):
            dirs[:] = [d for d in dirs if d != "__pycache__"]
            for name in sorted(files):
                if name.endswith(".py"):
                    yield os.path.join(folder, name)


def has_notice(path):
    with open(path, encoding="utf-8") as handle:
        return MARK in handle.read(2000)


def missing():
    return [os.path.relpath(p, ROOT) for p in list(java_files()) + list(python_files()) if not has_notice(p)]


def add(path):
    with open(path, encoding="utf-8") as handle:
        text = handle.read()
    if MARK in text[:2000]:
        return False
    if path.endswith(".java"):
        text = JAVA_HEADER + text
    else:
        lines = text.splitlines(keepends=True)
        keep = 0
        while keep < len(lines) and keep < 2 and (lines[keep].startswith("#!") or "coding" in lines[keep] and lines[keep].startswith("#")):
            keep += 1
        text = "".join(lines[:keep]) + PY_HEADER + "".join(lines[keep:])
    with open(path, "w", encoding="utf-8") as handle:
        handle.write(text)
    return True


def main():
    done = [p for p in list(java_files()) + list(python_files()) if add(p)]
    print(f"notice added to {len(done)} files")
    return 0


if __name__ == "__main__":
    sys.exit(main())

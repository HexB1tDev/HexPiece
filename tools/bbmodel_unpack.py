#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""4.3.4: Blockbench's compressed project files ("<lz>" then the JSON compressed by LZUTF8 and stored as its "StorageBinaryString": 15
bits a character) read back to their JSON. Usage: python3 tools/bbmodel_unpack.py IN.bbmodel [OUT.json]; or import load(path)."""
import json
import sys


def binary_string_decode(text):
    """lzutf8's BinaryString: 15 bits in each character; a character of 0x8000 | (length is odd) ends a block."""
    out = bytearray()
    state = 0
    overflow = 0
    for ch in text:
        value = ord(ch)
        if value == 0x8002:
            value = 0  # StorageBinaryString keeps no NULs: 0x8002 stands for one
        if value >= 0x8000:
            if value == (0x8000 | 1):
                out.pop()
            state = 0
            continue
        if state == 0:
            overflow = value
        else:
            word = (overflow << state) | (value >> (15 - state))
            out.append((word >> 8) & 0xFF)
            out.append(word & 0xFF)
            overflow = value & ((1 << (15 - state)) - 1)
        state = 0 if state == 15 else state + 1
    return bytes(out)


def lzutf8_decompress(data):
    """lzutf8's decompressor: bytes as they are, but 110lllll 0ddddddd and 111lllll 0ddddddd dddddddd copy l bytes from d back (a lead
    byte followed by a 10xxxxxx byte is plain UTF-8)."""
    out = bytearray()
    i = 0
    n = len(data)
    while i < n:
        v = data[i]
        if v >> 6 != 3 or i + 1 >= n or data[i + 1] >> 7 == 1:
            out.append(v)
            i += 1
            continue
        length = v & 31
        if v >> 5 == 6:
            distance = data[i + 1]
            i += 2
        else:
            distance = (data[i + 1] << 8) | data[i + 2]
            i += 3
        start = len(out) - distance
        for k in range(length):
            out.append(out[start + k])
    return bytes(out)


def load(path):
    if path.endswith(".gz"):
        # the owner's file kept gzipped in the repository (its text exactly as they saved it)
        import gzip
        with gzip.open(path, "rt", encoding="utf-8", newline="") as h:
            text = h.read()
    else:
        with open(path, "r", encoding="utf-8", newline="") as h:  # (no newline translation: the packed text holds carriage returns)
            text = h.read()
    if text.startswith("<lz>"):
        text = lzutf8_decompress(binary_string_decode(text[4:])).decode("utf-8")
    return json.loads(text)


if __name__ == "__main__":
    model = load(sys.argv[1])
    if len(sys.argv) > 2:
        with open(sys.argv[2], "w", encoding="utf-8") as h:
            json.dump(model, h)
    print(list(model.keys()))

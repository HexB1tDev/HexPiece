#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""4.9.4: a pure-Python reader for the owner's .blend files (Blender is not in the cloud sessions, nor its Python module): the file's
blocks and its own struct catalogue (SDNA), so any struct of the file can be read by its field names, whatever Blender version wrote it.
Uncompressed files only (Blender 4.x writes zstd-compressed files only when asked; the owner's Marine Longarm is plain).

    from blend_read import Blend
    b = Blend("input/rifle/Marine_Longarm.blend")
    for ob in b.blocks("OB"): print(b.get(ob, "id.name"))

Usage: python3 tools/blend_read.py <file.blend>        (lists the objects, their meshes, materials and the material nodes)
"""
import re
import struct
import sys


class Blend:
    def __init__(self, path):
        with open(path, "rb") as f:
            self.data = f.read()
        head = self.data[:12]
        if not head.startswith(b"BLENDER"):
            raise ValueError("not an uncompressed .blend file")
        self.ptr = 8 if head[7:8] == b"-" else 4
        self.end = "<" if head[8:9] == b"v" else ">"
        self.version = head[9:12].decode()
        self.heads = []
        self.by_addr = {}
        pos = 12
        bh = self.end + ("4siQii" if self.ptr == 8 else "4siIii")
        size = struct.calcsize(bh)
        while pos + size <= len(self.data):
            code, length, old, sdna, nr = struct.unpack_from(bh, self.data, pos)
            block = {"code": code.rstrip(b"\0").decode("latin-1"), "len": length, "old": old, "sdna": sdna, "nr": nr,
                     "at": pos + size}
            self.heads.append(block)
            if old:
                self.by_addr[old] = block
            if block["code"] == "ENDB":
                break
            pos += size + length
        dna = next(b for b in self.heads if b["code"] == "DNA1")
        self._dna(dna["at"])

    # ------------------------------------------------------------------------------------------------------------------ SDNA
    def _dna(self, at):
        d = self.data
        assert d[at:at + 4] == b"SDNA"
        p = at + 4

        def take(tag, p):
            assert d[p:p + 4] == tag, (tag, d[p:p + 4])
            return p + 4

        p = take(b"NAME", p)
        n = struct.unpack_from(self.end + "i", d, p)[0]
        p += 4
        self.names = []
        for _ in range(n):
            e = d.index(b"\0", p)
            self.names.append(d[p:e].decode("latin-1"))
            p = e + 1
        p = (p + 3) & ~3
        p = take(b"TYPE", p)
        n = struct.unpack_from(self.end + "i", d, p)[0]
        p += 4
        self.types = []
        for _ in range(n):
            e = d.index(b"\0", p)
            self.types.append(d[p:e].decode("latin-1"))
            p = e + 1
        p = (p + 3) & ~3
        p = take(b"TLEN", p)
        self.tlen = list(struct.unpack_from(self.end + "%dh" % n, d, p))
        p += 2 * n
        p = (p + 3) & ~3
        p = take(b"STRC", p)
        n = struct.unpack_from(self.end + "i", d, p)[0]
        p += 4
        self.structs = []
        self.struct_of = {}
        for i in range(n):
            t, nf = struct.unpack_from(self.end + "hh", d, p)
            p += 4
            fields = []
            off = 0
            for _ in range(nf):
                ft, fn = struct.unpack_from(self.end + "hh", d, p)
                p += 4
                name = self.names[fn]
                fsize = self._field_size(ft, name)
                fields.append((self.types[ft], name, off, fsize))
                off += fsize
            self.structs.append((self.types[t], fields))
            self.struct_of[self.types[t]] = i

    def _field_size(self, t, name):
        count = 1
        for m in re.findall(r"\[(\d+)\]", name):
            count *= int(m)
        if name.startswith("*") or name.startswith("(*"):
            return self.ptr * count
        return self.tlen[t] * count

    def fields(self, type_name):
        return self.structs[self.struct_of[type_name]][1]

    def type_of(self, block):
        return self.structs[block["sdna"]][0]

    # ------------------------------------------------------------------------------------------------------------------ reading
    def blocks(self, code):
        return [b for b in self.heads if b["code"] == code]

    def field(self, type_name, path):
        """(offset, type, name, size) of a dotted field path within struct type_name."""
        off = 0
        t = type_name
        parts = path.split(".")
        for i, part in enumerate(parts):
            for ft, fname, foff, fsize in self.fields(t):
                bare = re.sub(r"\[.*", "", fname).lstrip("*")
                if bare == part:
                    off += foff
                    if i == len(parts) - 1:
                        return off, ft, fname, fsize
                    t = ft
                    break
            else:
                raise KeyError("%s has no %s (%s)" % (t, part, path))
        raise KeyError(path)

    def get(self, block, path, at=None, type_name=None):
        """A field's value from a block (or from struct type_name at file offset at): ints, floats, pointers, char arrays as str,
        number arrays as lists."""
        t = type_name or self.type_of(block)
        base = at if at is not None else block["at"]
        off, ft, fname, size = self.field(t, path)
        p = base + off
        if fname.startswith("*") or fname.startswith("(*"):
            if "[" in fname:
                n = size // self.ptr
                return list(struct.unpack_from(self.end + ("%dQ" % n if self.ptr == 8 else "%dI" % n), self.data, p))
            return struct.unpack_from(self.end + ("Q" if self.ptr == 8 else "I"), self.data, p)[0]
        fmt = {"char": "b", "uchar": "B", "short": "h", "ushort": "H", "int": "i", "uint": "I", "float": "f", "double": "d",
               "int8_t": "b", "uint8_t": "B", "int16_t": "h", "uint16_t": "H", "int32_t": "i", "uint32_t": "I", "int64_t": "q",
               "uint64_t": "Q"}.get(ft)
        if fmt is None:
            return p  # a nested struct: its file offset
        if ft in ("char", "uchar") and "[" in fname:
            raw = self.data[p:p + size]
            return raw.split(b"\0", 1)[0].decode("utf-8", "replace")
        n = size // struct.calcsize(fmt)
        vals = struct.unpack_from(self.end + "%d%s" % (n, fmt), self.data, p)
        return vals[0] if n == 1 else list(vals)

    def deref(self, addr):
        """The block an old pointer names (None for null or unknown)."""
        return self.by_addr.get(addr) if addr else None

    def array(self, addr, fmt, count):
        """count values of struct fmt (e.g. 'f', '3f', 'i') read from the block at the old pointer addr."""
        b = self.deref(addr)
        if b is None:
            return None
        one = struct.calcsize(self.end + fmt)
        return [struct.unpack_from(self.end + fmt, self.data, b["at"] + k * one) for k in range(count)]

    def listbase(self, block, path, type_name):
        """The blocks of a ListBase (first/last pointers) field, walked by each element's next."""
        lb = self.get(block, path)  # offset of the ListBase
        first = struct.unpack_from(self.end + ("Q" if self.ptr == 8 else "I"), self.data, lb)[0]
        out = []
        seen = set()
        while first and first not in seen:
            seen.add(first)
            b = self.deref(first)
            if b is None:
                break
            out.append(b)
            first = self.get(b, "next", type_name=type_name)
        return out


def main():
    b = Blend(sys.argv[1])
    print("Blender", b.version, "blocks", len(b.heads))
    for ob in b.blocks("OB"):
        name = b.get(ob, "id.name")[2:]
        data = b.deref(b.get(ob, "data"))
        parent = b.deref(b.get(ob, "parent"))
        print("OB", name, "data", b.type_of(data) if data else None, b.get(data, "id.name")[2:] if data and b.type_of(data) == "Mesh" else "",
              "parent", b.get(parent, "id.name")[2:] if parent else "")
    for ma in b.blocks("MA"):
        print("MA", b.get(ma, "id.name")[2:], "rgb", [round(v, 3) for v in (b.get(ma, "r"), b.get(ma, "g"), b.get(ma, "b"))])


if __name__ == "__main__":
    main()

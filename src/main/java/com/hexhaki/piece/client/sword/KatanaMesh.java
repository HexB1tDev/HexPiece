/*
 * HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
 * Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
 *
 * HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
 * characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
 * material and claims no rights to it.
 * NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
 * See LICENSE, LEGAL.md and CREDITS.md.
 */
package com.hexhaki.piece.client.sword;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;

/**
 * 2.1.4: one of the owner's katana or saya meshes, whole (every face of input/Hex_Katana_Atelier_1.20.1.zip's OBJ), as
 * tools/katana_mesh.py packs it ({@code assets/hexhaki/katana/<name>.hkm}): positions in model pixels (the guard at y 0, the blade up
 * +y, its edge to -x), uvs, normals, quads, and the named parts. Read once from the mod's own jar (a plain class-path resource, no
 * Minecraft API), on the client only.
 */
public final class KatanaMesh {
    final float[] pos;
    final float[] uv;
    final float[] nrm;
    final int[] quads;
    /** The quads of the blade (part 01_Blade...), drawn again for its highlight. */
    final int bladeFirst;
    final int bladeCount;
    /** 3.8.9: every named part (the clothes' body parts): its name, its first quad and how many. */
    public String[] groupNames = new String[0];
    public int[] groupFirst = new int[0];
    public int[] groupCount = new int[0];

    private KatanaMesh(float[] pos, float[] uv, float[] nrm, int[] quads, int bladeFirst, int bladeCount) {
        this.pos = pos;
        this.uv = uv;
        this.nrm = nrm;
        this.quads = quads;
        this.bladeFirst = bladeFirst;
        this.bladeCount = bladeCount;
    }

    /** 3.8.9: the vertices' positions (x, y, z model px each), texture coordinates and normals, and the quads (4 vertex indices each). */
    public float[] positions() {
        return this.pos;
    }

    public float[] uvs() {
        return this.uv;
    }

    public float[] normals() {
        return this.nrm;
    }

    /** Four vertices' numbers a quad. */
    public int[] corners() {
        return this.quads;
    }

    public int quadCount() {
        return this.quads.length / 4;
    }

    /** 2.7.4: {@code count} values from three byte planes (low, middle, high) of zigzag differences (tools/katana_mesh.py planes). */
    static int[] planes(ByteBuffer b, int count) {
        int at = b.position();
        int[] out = new int[count];
        int previous = 0;
        for (int i = 0; i < count; i++) {
            int z = Byte.toUnsignedInt(b.get(at + i)) | Byte.toUnsignedInt(b.get(at + count + i)) << 8
                | Byte.toUnsignedInt(b.get(at + 2 * count + i)) << 16;
            previous += (z >>> 1) ^ -(z & 1);
            out[i] = previous;
        }
        b.position(at + 3 * count);
        return out;
    }

    /** Every mesh asked for so far, by its file (the drawing thread's own table; what it holds is read on the models' own thread). */
    private static final java.util.Map<String, com.hexhaki.piece.Shelf<KatanaMesh>> SHELVES = new java.util.HashMap<>();
    private static final String[] DISTANCES = {"_mid", "_far", ""};

    private static com.hexhaki.piece.Shelf<KatanaMesh> shelf(String file) {
        return SHELVES.computeIfAbsent(file, f -> new com.hexhaki.piece.Shelf<>(f + ".hkm", in -> read(in, f)));
    }

    /**
     * The mesh {@code file} ("/assets/hexhaki/katana/sunfire") for a distance ("", "_mid" or "_far"). No frame waits for one: while it is
     * being read, the one of another distance that is there is drawn in its place, or else the far one, the smallest, read at once.
     */
    public static KatanaMesh at(String file, String distance) {
        KatanaMesh wanted = shelf(file + distance).ready();
        if (wanted != null) {
            return wanted;
        }
        for (String other : DISTANCES) {
            com.hexhaki.piece.Shelf<KatanaMesh> there = SHELVES.get(file + other);
            KatanaMesh mesh = there == null ? null : there.peek();
            if (mesh != null) {
                return mesh;
            }
        }
        return shelf(file + "_far").get();
    }

    /** A mesh of one distance alone (the lead ball). */
    public static KatanaMesh only(String file) {
        return shelf(file).get();
    }

    /** The far mesh of {@code file} read ahead: with it there, {@link #at} never reads one itself. */
    public static void ahead(String file) {
        shelf(file + "_far").ahead();
    }

    /** 3.8.8: a mesh packed the same way anywhere in the jar (the guns': {@code /assets/hexhaki/gun/<name>.hkm}). */
    public static KatanaMesh read(String resource, String name) throws IOException {
        try (InputStream in = KatanaMesh.class.getResourceAsStream(resource)) {
            if (in == null) {
                throw new IOException("missing mesh " + name);
            }
            return read(in, name);
        }
    }

    static KatanaMesh read(InputStream in, String name) throws IOException {
        ByteBuffer b = ByteBuffer.wrap(com.hexhaki.piece.Packed.open(in).readAllBytes()).order(ByteOrder.LITTLE_ENDIAN);
        // format 2: tools/katana_mesh.py (the columns as zigzag differences in byte planes); 3: tools/packed.py mesh, which the build makes
        // of format 2 for the jar; 1 still read
        byte m0 = b.get();
        byte m1 = b.get();
        byte m2 = b.get();
        byte m3 = b.get();
        int version = b.getInt();
        if (m0 != 'H' || m1 != 'K' || m2 != 'M' || version < 1 || version > 3 || m3 != '0' + version) {
            throw new IOException("not a katana mesh: " + name);
        }
        float[] offset = {b.getFloat(), b.getFloat(), b.getFloat()};
        float[] scale = {b.getFloat(), b.getFloat(), b.getFloat()};
        int vertices = b.getInt();
        int quadCount = b.getInt();
        int groups = b.getInt();
        int bladeFirst = 0;
        int bladeCount = 0;
        String[] names = new String[groups];
        int[] firsts = new int[groups];
        int[] counts = new int[groups];
        for (int g = 0; g < groups; g++) {
            byte[] raw = new byte[Short.toUnsignedInt(b.getShort())];
            b.get(raw);
            String part = new String(raw, StandardCharsets.UTF_8);
            int first = b.getInt();
            int count = b.getInt();
            names[g] = part;
            firsts[g] = first;
            counts[g] = count;
            if (part.startsWith("01_Blade")) {
                bladeFirst = first;
                bladeCount = count;
            }
        }
        float[] pos = new float[vertices * 3];
        float[] uv = new float[vertices * 2];
        float[] nrm = new float[vertices * 3];
        int[] quads = new int[quadCount * 4];
        if (version == 3) {
            told(b, offset, scale, pos, uv, nrm, quads);
            KatanaMesh mesh = new KatanaMesh(pos, uv, nrm, quads, bladeFirst, bladeCount);
            mesh.groupNames = names;
            mesh.groupFirst = firsts;
            mesh.groupCount = counts;
            return mesh;
        }
        if (version == 2) {
            for (int k = 0; k < 5; k++) {
                int[] column = planes(b, vertices);
                for (int i = 0; i < vertices; i++) {
                    if (k < 3) {
                        pos[i * 3 + k] = offset[k] + column[i] / 32767.0F * scale[k];
                    } else {
                        uv[i * 2 + k - 3] = column[i] / 65535.0F;
                    }
                }
            }
            for (int k = 0; k < 3; k++) {
                for (int i = 0; i < vertices; i++) {
                    nrm[i * 3 + k] = b.get() / 127.0F;
                }
            }
            int[] flat = planes(b, quads.length);
            System.arraycopy(flat, 0, quads, 0, quads.length);
            KatanaMesh mesh = new KatanaMesh(pos, uv, nrm, quads, bladeFirst, bladeCount);
            mesh.groupNames = names;
            mesh.groupFirst = firsts;
            mesh.groupCount = counts;
            return mesh;
        }
        for (int i = 0; i < vertices; i++) {
            for (int k = 0; k < 3; k++) {
                pos[i * 3 + k] = offset[k] + b.getShort() / 32767.0F * scale[k];
            }
            uv[i * 2] = Short.toUnsignedInt(b.getShort()) / 65535.0F;
            uv[i * 2 + 1] = Short.toUnsignedInt(b.getShort()) / 65535.0F;
            for (int k = 0; k < 3; k++) {
                nrm[i * 3 + k] = b.get() / 127.0F;
            }
            b.get();
        }
        for (int i = 0; i < quads.length; i++) {
            quads[i] = Short.toUnsignedInt(b.getShort());
        }
        return new KatanaMesh(pos, uv, nrm, quads, bladeFirst, bladeCount);
    }

    /**
     * Format 3 (tools/packed.py mesh): each corner of each quad in turn, a new vertex or how many vertices back it was laid down. A new
     * one stands where an earlier one stood or elsewhere; its place, texture point and normal are told by their difference from what the
     * quad so far foretells: the corner before it, the fourth from the other three, a quad's first from the last new vertex.
     */
    static void told(ByteBuffer b, float[] offset, float[] scale, float[] pos, float[] uv, float[] nrm, int[] quads) throws IOException {
        int vertices = nrm.length / 3;
        int[] corner = numbers(b, quads.length, false);
        int[] same = numbers(b, vertices, false);
        int places = b.getInt();
        int[][] place = {numbers(b, places, true), numbers(b, places, true), numbers(b, places, true)};
        int[][] point = {numbers(b, vertices, true), numbers(b, vertices, true)};
        byte[][] turn = new byte[3][vertices];
        for (byte[] axis : turn) {
            b.get(axis);
        }
        int[] whole = new int[vertices * 5];
        byte[] normal = new byte[vertices * 3];
        int made = 0;
        int placed = 0;
        for (int i = 0; i < quads.length; i++) {
            if (corner[i] != 0) {
                quads[i] = made - corner[i];
                continue;
            }
            int k = i & 3;
            int v = made++;
            quads[i] = v;
            int twin = same[v] == 0 ? -1 : v - same[v];
            int before = k == 0 ? v - 1 : quads[i - 1];
            int lean = twin >= 0 ? twin : before;
            for (int j = 0; j < 5; j++) {
                if (j < 3 && twin >= 0) {
                    whole[v * 5 + j] = whole[twin * 5 + j];
                    continue;
                }
                int foretold = before < 0 ? 0 : whole[before * 5 + j];
                if (k == 3) {
                    foretold += whole[quads[i - 3] * 5 + j] - whole[quads[i - 2] * 5 + j];
                }
                whole[v * 5 + j] = foretold + (j < 3 ? place[j][placed] : point[j - 3][v]);
            }
            if (twin < 0) {
                placed++;
            }
            for (int j = 0; j < 3; j++) {
                int z = turn[j][v] & 0xFF;
                normal[v * 3 + j] = (byte) ((lean < 0 ? 0 : normal[lean * 3 + j]) + (z >>> 1 ^ -(z & 1)));
            }
        }
        if (made != vertices || placed != places || b.hasRemaining()) {
            throw new IOException("a mesh of " + vertices + " vertices told " + made);
        }
        for (int v = 0; v < vertices; v++) {
            for (int j = 0; j < 3; j++) {
                pos[v * 3 + j] = offset[j] + whole[v * 5 + j] / 32767.0F * scale[j];
                nrm[v * 3 + j] = normal[v * 3 + j] / 127.0F;
            }
            uv[v * 2] = whole[v * 5 + 3] / 65535.0F;
            uv[v * 2 + 1] = whole[v * 5 + 4] / 65535.0F;
        }
    }

    /** {@code count} numbers in three byte planes, the lowest first; {@code folded}: 0, 1, 2, 3 stand for 0, -1, 1, -2. */
    private static int[] numbers(ByteBuffer b, int count, boolean folded) {
        int at = b.position();
        int[] out = new int[count];
        for (int i = 0; i < count; i++) {
            int z = b.get(at + i) & 0xFF | (b.get(at + count + i) & 0xFF) << 8 | (b.get(at + 2 * count + i) & 0xFF) << 16;
            out[i] = folded ? z >>> 1 ^ -(z & 1) : z;
        }
        b.position(at + 3 * count);
        return out;
    }
}

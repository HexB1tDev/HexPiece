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
package com.hexhaki.piece.soru;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.zip.GZIPInputStream;

/**
 * 5.2.8: the owner's six forms of Big Mom's homies (input/soru/Rework.zip's "Big Moms Homies Rev 5.blend", baked by tools/soru_bake.py into
 * {@code assets/hexhaki/soru/homies.hom}): Prometheus calm and enraged, Zeus calm and enraged, Napoleon the hat and the longsword. Each a
 * list of parts, a part one material of one of the file's objects: its vertices (the form's own space, Blender's units: +y up, the face
 * toward +z), their normals and colours (sRGB), its triangles, and what it is ({@link #light} and {@link #motion}: how soru/SoruArt lights
 * it and brings it to life). Pure: the game, the tests and tools/preview read the same file the same way.
 */
public final class HomieModel {
    static final float EXTENT = 16.0F;

    public static final String PROMETHEUS_CALM = "prometheus_calm";
    public static final String PROMETHEUS_ENRAGED = "prometheus_enraged";
    public static final String ZEUS_CALM = "zeus_calm";
    public static final String ZEUS_ENRAGED = "zeus_enraged";
    public static final String NAPOLEON_HAT = "napoleon_hat";
    public static final String NAPOLEON_SWORD = "napoleon_sword";

    /** Lights: lit by the world and cel-shaded; cel-shaded, never darkened (the suns); the colour itself (fire, rays, lightning). */
    public static final int SHADED = 0;
    public static final int BRIGHT = 1;
    public static final int FLAT = 2;

    /** Motions (tools/soru_bake.py's). */
    public static final int RIGID = 0;
    public static final int SURFACE = 1;
    public static final int FLAME = 2;
    public static final int RAY = 3;
    public static final int EYE = 4;
    public static final int PUPIL = 5;
    public static final int EMBER = 6;
    public static final int ARC = 7;
    public static final int MOUTH = 8;
    public static final int BROW = 9;
    public static final int CAP = 10;
    public static final int DYE = 11;
    public static final int BLADE = 12;
    /** The mouth's pieces (the upper teeth and lip are {@link #MOUTH}), told apart but held still: the owner's grins are kept as they are
     * ("revert the smile and just make them blink"): the lower jaw, the dark inside, the corners, the cheeks. */
    public static final int JAW = 13;
    public static final int CAVITY = 14;
    public static final int CORNER = 15;
    public static final int CHEEK = 16;

    /** One material of one of the owner's objects. */
    public static final class Part {
        public final String name;
        public final int light;
        public final int motion;
        /** The middle of its box (the form's space). */
        public final float cx;
        public final float cy;
        public final float cz;
        public final float[] pos;
        public final float[] nrm;
        /** RGB per vertex. */
        public final int[] col;
        public final int[] tri;
        /** Its index among its form's parts (a seed for its own motion). */
        public final int index;

        Part(String name, int light, int motion, float cx, float cy, float cz, float[] pos, float[] nrm, int[] col, int[] tri, int index) {
            this.name = name;
            this.light = light;
            this.motion = motion;
            this.cx = cx;
            this.cy = cy;
            this.cz = cz;
            this.pos = pos;
            this.nrm = nrm;
            this.col = col;
            this.tri = tri;
            this.index = index;
        }

        public int vertices() {
            return this.pos.length / 3;
        }

        public int triangles() {
            return this.tri.length / 3;
        }
    }

    /** A form: its parts and its box. */
    public static final class Form {
        public final String name;
        public final Part[] parts;
        public final float[] lo = {Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE};
        public final float[] hi = {-Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};

        Form(String name, Part[] parts) {
            this.name = name;
            this.parts = parts;
            for (Part p : parts) {
                for (int v = 0; v < p.pos.length; v += 3) {
                    for (int k = 0; k < 3; k++) {
                        this.lo[k] = Math.min(this.lo[k], p.pos[v + k]);
                        this.hi[k] = Math.max(this.hi[k], p.pos[v + k]);
                    }
                }
            }
        }

        public int triangles() {
            int n = 0;
            for (Part p : this.parts) {
                n += p.triangles();
            }
            return n;
        }

        /** The first part whose name holds {@code text}, or null. */
        public Part part(String text) {
            for (Part p : this.parts) {
                if (p.name.contains(text)) {
                    return p;
                }
            }
            return null;
        }
    }

    public final Map<String, Form> forms;

    private HomieModel(Map<String, Form> forms) {
        this.forms = forms;
    }

    public Form form(String name) {
        return this.forms.get(name);
    }

    public static HomieModel read(InputStream raw) throws IOException {
        DataInputStream in = new DataInputStream(new BufferedInputStream(new GZIPInputStream(raw), 1 << 16));
        byte[] magic = new byte[4];
        in.readFully(magic);
        if (magic[0] != 'H' || magic[1] != 'O' || magic[2] != 'M' || magic[3] != 'I') {
            throw new IOException("not the homies' model");
        }
        int version = in.readInt();
        if (version != 1) {
            throw new IOException("the homies' model, version " + version);
        }
        int nf = in.readInt();
        Map<String, Form> forms = new LinkedHashMap<>();
        for (int f = 0; f < nf; f++) {
            String name = in.readUTF();
            int np = in.readInt();
            Part[] parts = new Part[np];
            for (int p = 0; p < np; p++) {
                String pn = in.readUTF();
                int light = in.readByte();
                int motion = in.readByte();
                float cx = in.readFloat();
                float cy = in.readFloat();
                float cz = in.readFloat();
                int nv = in.readInt();
                int nt = in.readInt();
                float[] pos = new float[nv * 3];
                float[] nrm = new float[nv * 3];
                int[] col = new int[nv];
                for (int v = 0; v < nv; v++) {
                    for (int k = 0; k < 3; k++) {
                        pos[v * 3 + k] = in.readShort() / 32767.0F * EXTENT;
                    }
                    float nx = in.readByte();
                    float ny = in.readByte();
                    float nz = in.readByte();
                    float len = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
                    if (len < 1.0E-3F) {
                        ny = 1.0F;
                        len = 1.0F;
                    }
                    nrm[v * 3] = nx / len;
                    nrm[v * 3 + 1] = ny / len;
                    nrm[v * 3 + 2] = nz / len;
                    col[v] = in.readUnsignedByte() << 16 | in.readUnsignedByte() << 8 | in.readUnsignedByte();
                }
                int[] tri = new int[nt * 3];
                for (int t = 0; t < tri.length; t++) {
                    tri[t] = in.readUnsignedShort();
                }
                parts[p] = new Part(pn, light, motion, cx, cy, cz, pos, nrm, col, tri, p);
            }
            forms.put(name, new Form(name, parts));
        }
        return new HomieModel(forms);
    }
}

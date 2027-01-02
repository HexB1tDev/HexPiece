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

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The homies' models as the jar carries them (soru/homies.rig, tools/homies_bake.py): Prometheus and Zeus each calm and enraged, Napoleon's
 * bicorne and his longsword. Every one is bones, textured cubes on them and the clips its faces, flames, clouds and blade move by. Read once;
 * a {@link Stance} holds where the bones of one drawing are, so that any number of them share the model. Pure: the sink is given textured
 * quads, which the game puts into its own buffers (client/soru/HomieDraw) and tools/preview draws off-game.
 */
public final class HomieRig {
    public static final String PROMETHEUS_CALM = "prometheus_calm";
    public static final String PROMETHEUS_ENRAGED = "prometheus_enraged";
    public static final String ZEUS_CALM = "zeus_calm";
    public static final String ZEUS_ENRAGED = "zeus_enraged";
    public static final String NAPOLEON_HAT = "napoleon_hat";
    public static final String NAPOLEON_SWORD = "napoleon_sword";

    /** What a bone's cubes are: as they are painted; the felt that takes a dye; lightning, its own light; the blade that takes the coat. */
    public static final int PLAIN = 0;
    public static final int DYE = 1;
    public static final int BRIGHT = 2;
    public static final int STEEL = 3;

    /** A clip's channels. */
    public static final int TURN = 0;
    public static final int MOVE = 1;
    public static final int SIZE = 2;

    /** Where a form's quads go: four corners, a place on its texture and a colour (ARGB, over the texture) for each, the face's normal (not
     * of length one), and whether it is its own light. The arrays are the caller's, filled again for the next. */
    public interface Sink {
        void quad(double[] xyz, float[] uv, double nx, double ny, double nz, int[] argb, boolean bright);
    }

    /** One clip: what each of its tracks moves, and its keys (ticks, three numbers each). */
    public static final class Clip {
        public final String name;
        public final float ticks;
        public final boolean loop;
        final int[] bone;
        final int[] channel;
        final float[][] at;
        final float[][] value;

        Clip(String name, float ticks, boolean loop, int tracks) {
            this.name = name;
            this.ticks = ticks;
            this.loop = loop;
            this.bone = new int[tracks];
            this.channel = new int[tracks];
            this.at = new float[tracks][];
            this.value = new float[tracks][];
        }

        /** A track's three numbers at {@code t} ticks, into {@code out}: straight from key to key, as the clips are made. */
        void sample(int track, float t, float[] out) {
            float[] keys = this.at[track];
            float[] v = this.value[track];
            int n = keys.length;
            int hi = 0;
            while (hi < n && keys[hi] <= t) {
                hi++;
            }
            if (hi == 0 || hi == n) {
                int k = (hi == 0 ? 0 : n - 1) * 3;
                out[0] = v[k];
                out[1] = v[k + 1];
                out[2] = v[k + 2];
                return;
            }
            float u = (t - keys[hi - 1]) / (keys[hi] - keys[hi - 1]);
            for (int a = 0; a < 3; a++) {
                out[a] = v[hi * 3 - 3 + a] + (v[hi * 3 + a] - v[hi * 3 - 3 + a]) * u;
            }
        }
    }

    /** One homie in one of its shapes. */
    public static final class Form {
        public final String name;
        /** Units per pixel of the model, the pixel that is the units' middle, and the turn about z that stands it upright (degrees). */
        final float size;
        final float[] middle;
        final float lean;
        final String[] bones;
        final int[] parent;
        final int[] kind;
        final float[] pivot;
        final float[] rest;
        /** The quads: twelve numbers of corners, eight of texture, three of normal and a bone each, in pixels. */
        final float[] pos;
        final float[] uv;
        final float[] nrm;
        final int[] on;
        final Map<String, Clip> clips = new LinkedHashMap<>();
        final Map<String, Integer> names = new HashMap<>();
        /** What the whole form takes up at rest, in its units. */
        public final float[] lo = {Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE};
        public final float[] hi = {-Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};

        Form(String name, float size, float[] middle, float lean, int bones, int quads) {
            this.name = name;
            this.size = size;
            this.middle = middle;
            this.lean = lean;
            this.bones = new String[bones];
            this.parent = new int[bones];
            this.kind = new int[bones];
            this.pivot = new float[bones * 3];
            this.rest = new float[bones * 3];
            this.pos = new float[quads * 12];
            this.uv = new float[quads * 8];
            this.nrm = new float[quads * 3];
            this.on = new int[quads];
        }

        /** His sword is worn the other way out (mirrored front to back): his skull looks away from whoever wields him, his edge leading. */
        double deep() {
            return this.name.equals(NAPOLEON_SWORD) ? -this.size : this.size;
        }

        public int quads() {
            return this.on.length;
        }

        public int bones() {
            return this.bones.length;
        }

        /** A bone's number, -1 when there is none of that name. */
        public int bone(String bone) {
            Integer i = this.names.get(bone);
            return i == null ? -1 : i;
        }

        public Clip clip(String clip) {
            return this.clips.get(clip);
        }

        /** The bone a quad hangs on, what that bone's cubes are ({@link #PLAIN} to {@link #STEEL}), a quad's four places on the texture
         * (into {@code uv}) and how high one of its corners is in the model at rest (pixels). */
        int on(int quad) {
            return this.on[quad];
        }

        int kind(int bone) {
            return this.kind[bone];
        }

        float[] texture(int quad, float[] uv) {
            System.arraycopy(this.uv, quad * 8, uv, 0, 8);
            return uv;
        }

        double height(int quad, int corner) {
            return this.pos[quad * 12 + corner * 3 + 1];
        }

        /** All of it in its own units as {@code stance} has it, its felt {@code dye} (RGB), nothing else coloured. */
        public void draw(Stance stance, Sink sink, int dye) {
            double[] xyz = new double[12];
            double[] n = new double[3];
            float[] t = new float[8];
            int[] argb = new int[4];
            for (int q = 0; q < this.on.length; q++) {
                int kind = this.kind[this.on[q]];
                if (stance.gone(this.on[q])) {
                    continue;
                }
                stance.corner(q, xyz, n);
                java.util.Arrays.fill(argb, 0xFF000000 | (kind == DYE ? dye : 0xFFFFFF));
                sink.quad(xyz, this.texture(q, t), n[0], n[1], n[2], argb, kind == BRIGHT);
            }
        }
    }

    /** Where a form's bones are in one drawing of it: what the clips and the acting add, then the frames they come to. */
    public static final class Stance {
        private Form form;
        private float[] add = new float[0];
        private double[] m = new double[0];
        private final float[] got = new float[3];
        private final double[] place = new double[12];
        private final double[] a = new double[12];

        /** Everything at rest. */
        public Stance rest(Form form) {
            this.form = form;
            int n = form.bones.length;
            if (this.add.length < n * 9) {
                this.add = new float[n * 9];
                this.m = new double[n * 12];
            }
            for (int i = 0; i < n * 9; i++) {
                this.add[i] = i % 9 < 6 ? 0.0F : 1.0F;
            }
            return this;
        }

        /** Lays {@code clip} over what is there, {@code t} ticks into it, {@code weight} (0 to 1) of it; a clip the form has not does nothing. */
        public Stance play(String clip, double t, double weight) {
            Clip c = this.form.clips.get(clip);
            if (c == null || weight <= 0.001) {
                return this;
            }
            float at = (float) (c.loop ? t - Math.floor(t / c.ticks) * c.ticks : Math.max(0.0, Math.min(c.ticks, t)));
            float w = (float) Math.min(1.0, weight);
            for (int k = 0; k < c.bone.length; k++) {
                c.sample(k, at, this.got);
                int o = c.bone[k] * 9 + c.channel[k] * 3;
                for (int j = 0; j < 3; j++) {
                    if (c.channel[k] == SIZE) {
                        this.add[o + j] *= 1.0F + (this.got[j] - 1.0F) * w;
                    } else {
                        this.add[o + j] += this.got[j] * w;
                    }
                }
            }
            return this;
        }

        /** Turns (degrees), moves (pixels) or sizes (times) one bone by hand; a bone the form has not is left alone. */
        public Stance put(String bone, int channel, double x, double y, double z) {
            int b = this.form.bone(bone);
            if (b >= 0) {
                int o = b * 9 + channel * 3;
                if (channel == SIZE) {
                    this.add[o] *= (float) x;
                    this.add[o + 1] *= (float) y;
                    this.add[o + 2] *= (float) z;
                } else {
                    this.add[o] += (float) x;
                    this.add[o + 1] += (float) y;
                    this.add[o + 2] += (float) z;
                }
            }
            return this;
        }

        /** The bones' frames, each from its parent's: from the model's pixels to the form's units. */
        public Stance set() {
            return this.set(false);
        }

        /** {@code own}: Napoleon as his owner sees him in the hand, his sword turned face about, so his skull looks at them with his edge still leading;
         * his hat the other way round across, as it comes to lie on that sword. */
        public Stance set(boolean own) {
            Form f = this.form;
            double deep = own && f.deep() < 0.0 ? -f.deep() : f.deep();
            double c = Math.cos(Math.toRadians(f.lean)) * f.size;
            double s = Math.sin(Math.toRadians(f.lean)) * f.size;
            double[] p = this.place;
            p[0] = c;
            p[1] = -s;
            p[2] = 0.0;
            p[3] = -c * f.middle[0] + s * f.middle[1];
            p[4] = s;
            p[5] = c;
            p[6] = 0.0;
            p[7] = -s * f.middle[0] - c * f.middle[1];
            p[8] = 0.0;
            p[9] = 0.0;
            p[10] = deep;
            p[11] = -deep * f.middle[2];
            if (own && f.deep() > 0.0) {
                for (int k = 0; k < 4; k++) {
                    p[k] = -p[k];
                }
            }
            for (int b = 0; b < f.bones.length; b++) {
                int o = b * 9;
                turned(f.rest[b * 3] + this.add[o], f.rest[b * 3 + 1] + this.add[o + 1], f.rest[b * 3 + 2] + this.add[o + 2], this.a);
                for (int r = 0; r < 3; r++) {
                    for (int k = 0; k < 3; k++) {
                        this.a[r * 4 + k] *= this.add[o + 6 + k];
                    }
                    this.a[r * 4 + 3] = f.pivot[b * 3 + r] + this.add[o + 3 + r]
                        - (this.a[r * 4] * f.pivot[b * 3] + this.a[r * 4 + 1] * f.pivot[b * 3 + 1] + this.a[r * 4 + 2] * f.pivot[b * 3 + 2]);
                }
                int up = f.parent[b];
                for (int r = 0; r < 3; r++) {
                    for (int k = 0; k < 4; k++) {
                        double v = 0.0;
                        for (int j = 0; j < 3; j++) {
                            v += (up < 0 ? p[r * 4 + j] : this.m[up * 12 + r * 4 + j]) * this.a[j * 4 + k];
                        }
                        this.m[b * 12 + r * 4 + k] = k == 3 ? v + (up < 0 ? p[r * 4 + 3] : this.m[up * 12 + r * 4 + 3]) : v;
                    }
                }
            }
            return this;
        }

        /** Where a bone's own pivot, moved by {@code dx}, {@code dy}, {@code dz} pixels, is now (units, into {@code out}); false: no such bone. */
        public boolean where(String bone, double dx, double dy, double dz, double[] out) {
            int b = this.form.bone(bone);
            if (b < 0) {
                return false;
            }
            double x = this.form.pivot[b * 3] + dx;
            double y = this.form.pivot[b * 3 + 1] + dy;
            double z = this.form.pivot[b * 3 + 2] + dz;
            for (int r = 0; r < 3; r++) {
                int o = b * 12 + r * 4;
                out[r] = this.m[o] * x + this.m[o + 1] * y + this.m[o + 2] * z + this.m[o + 3];
            }
            return true;
        }

        /** A quad's corners (units, into {@code xyz}) and its normal (not of length one, into {@code n}). */
        void corner(int quad, double[] xyz, double[] n) {
            Form f = this.form;
            int o = f.on[quad] * 12;
            double[] d = this.m;
            for (int k = 0; k < 4; k++) {
                double x = f.pos[quad * 12 + k * 3];
                double y = f.pos[quad * 12 + k * 3 + 1];
                double z = f.pos[quad * 12 + k * 3 + 2];
                xyz[k * 3] = d[o] * x + d[o + 1] * y + d[o + 2] * z + d[o + 3];
                xyz[k * 3 + 1] = d[o + 4] * x + d[o + 5] * y + d[o + 6] * z + d[o + 7];
                xyz[k * 3 + 2] = d[o + 8] * x + d[o + 9] * y + d[o + 10] * z + d[o + 11];
            }
            double x = f.nrm[quad * 3];
            double y = f.nrm[quad * 3 + 1];
            double z = f.nrm[quad * 3 + 2];
            n[0] = d[o] * x + d[o + 1] * y + d[o + 2] * z;
            n[1] = d[o + 4] * x + d[o + 5] * y + d[o + 6] * z;
            n[2] = d[o + 8] * x + d[o + 9] * y + d[o + 10] * z;
        }

        /** Whether a bone is drawn out to nothing (a blade still in its hat): none of its quads are worth drawing. */
        boolean gone(int bone) {
            int o = bone * 12;
            return Math.abs(this.m[o]) + Math.abs(this.m[o + 1]) + Math.abs(this.m[o + 2]) + Math.abs(this.m[o + 4]) + Math.abs(this.m[o + 5])
                + Math.abs(this.m[o + 6]) < 0.02 * this.form.size;
        }
    }

    private final Map<String, Form> forms = new LinkedHashMap<>();

    private HomieRig() {
    }

    public Form form(String name) {
        return this.forms.get(name);
    }

    /** A turn about x, then y, then z (degrees) as a 3 x 4 frame's rows. */
    static void turned(double x, double y, double z, double[] out) {
        double cx = Math.cos(Math.toRadians(x));
        double sx = Math.sin(Math.toRadians(x));
        double cy = Math.cos(Math.toRadians(y));
        double sy = Math.sin(Math.toRadians(y));
        double cz = Math.cos(Math.toRadians(z));
        double sz = Math.sin(Math.toRadians(z));
        out[0] = cz * cy;
        out[1] = cz * sy * sx - sz * cx;
        out[2] = cz * sy * cx + sz * sx;
        out[3] = 0.0;
        out[4] = sz * cy;
        out[5] = sz * sy * sx + cz * cx;
        out[6] = sz * sy * cx - cz * sx;
        out[7] = 0.0;
        out[8] = -sy;
        out[9] = cy * sx;
        out[10] = cy * cx;
        out[11] = 0.0;
    }

    /**
     * A cube's six faces as tools/homies_bake.py names them (north, the model's front, is +z here): each its four corners (bit 0: x high,
     * 1: y high, 2: z high) from the texture's upper left, then upper right, lower right and lower left, and the way it looks.
     */
    private static final int[][] CORNERS = {{6, 7, 5, 4}, {3, 2, 0, 1}, {2, 6, 4, 0}, {7, 3, 1, 5}, {2, 3, 7, 6}, {4, 5, 1, 0}};
    private static final int[][] WAYS = {{0, 0, 1}, {0, 0, -1}, {-1, 0, 0}, {1, 0, 0}, {0, 1, 0}, {0, -1, 0}};

    /** Napoleon's hat is cut closer than its model: his brims past {@link #BRIM} of a pixel each way and his crown and plume past
     * {@link #CROWN} up drawn in to these parts of their reach, his face as it is. */
    private static final java.util.Set<String> FELT = java.util.Set.of("hat", "dye_felt", "plume");
    private static final double BRIM = 6.0;
    private static final double BRIM_KEPT = 0.62;
    private static final double CROWN = 8.0;
    private static final double CROWN_KEPT = 0.8;

    private static void trimmed(float[] at, boolean guard) {
        double c = guard ? Math.cos(Math.toRadians(NapoleonRules.GUARD_TURN)) : 1.0;
        double s = guard ? Math.sin(Math.toRadians(NapoleonRules.GUARD_TURN)) : 0.0;
        double k = guard ? NapoleonRules.GUARD : 1.0;
        double dx = guard ? at[0] - NapoleonRules.GUARD_X : at[0];
        double dy = guard ? at[1] - NapoleonRules.GUARD_Y : at[1];
        double x = (c * dx + s * dy) / k;
        double y = (c * dy - s * dx) / k;
        x = Math.abs(x) > BRIM ? Math.signum(x) * (BRIM + (Math.abs(x) - BRIM) * BRIM_KEPT) : x;
        y = y > CROWN ? CROWN + (y - CROWN) * CROWN_KEPT : y;
        at[0] = (float) ((c * x - s * y) * k + (guard ? NapoleonRules.GUARD_X : 0.0));
        at[1] = (float) ((s * x + c * y) * k + (guard ? NapoleonRules.GUARD_Y : 0.0));
    }

    public static HomieRig read(InputStream raw) throws IOException {
        DataInputStream in = new DataInputStream(com.hexhaki.piece.Packed.open(raw));
        if (in.readInt() != 0x48524947 || in.readInt() != 1) {
            throw new IOException("not the homies' models");
        }
        HomieRig rig = new HomieRig();
        for (int forms = in.readInt(); forms > 0; forms--) {
            Form f = form(in);
            rig.forms.put(f.name, f);
        }
        return rig;
    }

    private static float[] floats(DataInputStream in, int n) throws IOException {
        float[] out = new float[n];
        for (int i = 0; i < n; i++) {
            out[i] = in.readFloat();
        }
        return out;
    }

    private static Form form(DataInputStream in) throws IOException {
        String name = in.readUTF();
        float size = in.readFloat();
        float[] middle = floats(in, 3);
        float lean = in.readFloat();
        int bones = in.readInt();
        String[] called = new String[bones];
        int[] parent = new int[bones];
        int[] kind = new int[bones];
        float[] pivot = new float[bones * 3];
        float[] rest = new float[bones * 3];
        for (int b = 0; b < bones; b++) {
            called[b] = in.readUTF();
            parent[b] = in.readShort();
            kind[b] = in.readByte();
            System.arraycopy(floats(in, 3), 0, pivot, b * 3, 3);
            System.arraycopy(floats(in, 3), 0, rest, b * 3, 3);
        }
        int cubes = in.readInt();
        int room = cubes * 6;
        float[] pos = new float[room * 12];
        float[] uv = new float[room * 8];
        float[] nrm = new float[room * 3];
        int[] on = new int[room];
        int quads = 0;
        double[] turn = new double[12];
        float[][] corner = new float[8][3];
        for (int c = 0; c < cubes; c++) {
            int bone = in.readShort();
            float[] box = floats(in, 6);
            float[] about = floats(in, 3);
            float[] by = floats(in, 3);
            turned(by[0], by[1], by[2], turn);
            for (int k = 0; k < 8; k++) {
                double x = box[0] + ((k & 1) != 0 ? box[3] : 0.0F) - about[0];
                double y = box[1] + ((k & 2) != 0 ? box[4] : 0.0F) - about[1];
                double z = box[2] + ((k & 4) != 0 ? box[5] : 0.0F) - about[2];
                for (int r = 0; r < 3; r++) {
                    corner[k][r] = (float) (turn[r * 4] * x + turn[r * 4 + 1] * y + turn[r * 4 + 2] * z + about[r]);
                }
            }
            if (name.startsWith("napoleon") && FELT.contains(called[bone])) {
                for (float[] k : corner) {
                    trimmed(k, name.equals(NAPOLEON_SWORD));
                }
            }
            int mask = in.readByte();
            for (int face = 0; face < 6; face++) {
                if ((mask & 1 << face) == 0) {
                    continue;
                }
                float[] t = floats(in, 4);
                for (int k = 0; k < 4; k++) {
                    System.arraycopy(corner[CORNERS[face][k]], 0, pos, quads * 12 + k * 3, 3);
                    uv[quads * 8 + k * 2] = t[0] + (k == 1 || k == 2 ? t[2] : 0.0F);
                    uv[quads * 8 + k * 2 + 1] = t[1] + (k >= 2 ? t[3] : 0.0F);
                }
                int[] w = WAYS[face];
                for (int r = 0; r < 3; r++) {
                    nrm[quads * 3 + r] = (float) (turn[r * 4] * w[0] + turn[r * 4 + 1] * w[1] + turn[r * 4 + 2] * w[2]);
                }
                on[quads++] = bone;
            }
        }
        int faces = in.readInt(); // what is no cube: the blade ground to an edge (tools/napoleon_blade.py)
        if (faces > 0) {
            pos = java.util.Arrays.copyOf(pos, (quads + faces) * 12);
            uv = java.util.Arrays.copyOf(uv, (quads + faces) * 8);
            nrm = java.util.Arrays.copyOf(nrm, (quads + faces) * 3);
            on = java.util.Arrays.copyOf(on, quads + faces);
        }
        for (; faces > 0; faces--) {
            on[quads] = in.readShort();
            System.arraycopy(floats(in, 12), 0, pos, quads * 12, 12);
            System.arraycopy(floats(in, 8), 0, uv, quads * 8, 8);
            System.arraycopy(floats(in, 3), 0, nrm, quads * 3, 3);
            quads++;
        }
        Form f = new Form(name, size, middle, lean, bones, quads);
        System.arraycopy(called, 0, f.bones, 0, bones);
        System.arraycopy(parent, 0, f.parent, 0, bones);
        System.arraycopy(kind, 0, f.kind, 0, bones);
        System.arraycopy(pivot, 0, f.pivot, 0, bones * 3);
        System.arraycopy(rest, 0, f.rest, 0, bones * 3);
        System.arraycopy(pos, 0, f.pos, 0, quads * 12);
        System.arraycopy(uv, 0, f.uv, 0, quads * 8);
        System.arraycopy(nrm, 0, f.nrm, 0, quads * 3);
        System.arraycopy(on, 0, f.on, 0, quads);
        for (int b = 0; b < bones; b++) {
            f.names.put(called[b], b);
        }
        for (int clips = in.readInt(); clips > 0; clips--) {
            String clip = in.readUTF();
            float ticks = in.readFloat();
            boolean loop = in.readByte() != 0;
            int tracks = in.readInt();
            Clip c = new Clip(clip, ticks, loop, tracks);
            for (int k = 0; k < tracks; k++) {
                c.bone[k] = in.readShort();
                c.channel[k] = in.readByte();
                int keys = in.readInt();
                c.at[k] = new float[keys];
                c.value[k] = new float[keys * 3];
                for (int i = 0; i < keys; i++) {
                    c.at[k][i] = in.readFloat();
                    System.arraycopy(floats(in, 3), 0, c.value[k], i * 3, 3);
                }
            }
            f.clips.put(clip, c);
        }
        Stance still = new Stance().rest(f).set();
        double[] xyz = new double[12];
        double[] n = new double[3];
        for (int q = 0; q < quads; q++) {
            still.corner(q, xyz, n);
            for (int i = 0; i < 12; i++) {
                f.lo[i % 3] = Math.min(f.lo[i % 3], (float) xyz[i]);
                f.hi[i % 3] = Math.max(f.hi[i % 3], (float) xyz[i]);
            }
        }
        return f;
    }
}

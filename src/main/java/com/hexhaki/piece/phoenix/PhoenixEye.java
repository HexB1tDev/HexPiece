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
package com.hexhaki.piece.phoenix;

import com.hexhaki.piece.dragon.DragonModel;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * 5.7.0 (the owner: "the Phoenix eyes have to be redone. And I asked it to just change the model's eyes, and it just decided to paint over
 * them"): the full phoenix's own eyes (its "Eye | eye line" part, the owner's mesh) reworked on the model, in memory (the file is never
 * changed), in place of 5.6.7's painted triangles (gone). Each side's pieces, found by the owner's colours: the heavy upper lid, the
 * lower rim, the white, the iris and the pupil.
 * <ul>
 * <li>Its colours: the white and the iris molten gold (pale at the back, deep amber toward the beak), a burning orange ring round a black
 * pupil, the lid and the rim near black: a hard contour on the blue head.</li>
 * <li>Its glare: the eye's top edge cut down toward the beak (the lid with it), so it narrows into a scowl at its inner corner.</li>
 * <li>Its blink: now and then (every four to six seconds, its own rhythm; a double blink now and then) the lid comes down to the rim and
 * the eye closes under it in a sixth of a second, and opens again.</li>
 * </ul>
 * Every piece stays the owner's: the same vertices and faces, moved only up and down the head's side (and a hair off it), skinned to the
 * head as before
 * (PhoenixForm.skin), shaded as the rest of the bird (client/phoenix/PhoenixFx.emit; tools/preview/PhoenixPreview the same). Pure.
 */
public final class PhoenixEye {
    /** The owner's colours of the pieces (as the file holds them). */
    static final float[] OWNER_LINE = {0.28F, 0.44F, 0.57F};
    static final float[] OWNER_WHITE = {0.86F, 0.98F, 0.98F};
    static final float[] OWNER_IRIS = {0.31F, 0.75F, 0.83F};
    static final float[] OWNER_PUPIL = {0.2F, 0.34F, 0.43F};

    static final int OTHER = 0;
    static final int LID = 1;
    static final int RIM = 2;
    static final int WHITE = 3;
    static final int IRIS = 4;
    static final int PUPIL = 5;
    static final int GLINT = 6;
    /** The owner's glint (in the bill's part), kept white. */
    static final float[] OWNER_GLINT = {0.92F, 1.0F, 1.0F};
    /**
     * How far every piece of the eye is lifted off the head (model units, outward: the gold would show where the head's surface poked
     * through the owner's pale white), all alike so they keep their order.
     */
    static final float LIFT = 0.008F;
    /** How far its lid and rim close into the line it shuts to (a share of their height). */
    static final float SHUT = 0.9F;

    /** The new colours: the lid and rim, the white's back and front, the iris ring, the pupil. */
    static final float[] LINE = {0.05F, 0.06F, 0.12F};
    static final float[] GOLD_BACK = {1.0F, 0.86F, 0.38F};
    static final float[] GOLD_FRONT = {1.0F, 0.56F, 0.08F};
    static final float[] RING = {0.93F, 0.27F, 0.03F};
    static final float[] BLACK = {0.02F, 0.015F, 0.02F};
    /** How open the eye stays at its inner corner (toward the beak) and at its back (shares of its height): the scowl. */
    public static final float INNER_OPEN = 0.62F;
    public static final float OUTER_OPEN = 1.0F;
    /** How far past the white's ends the lid's drop fades out (model units). */
    static final float FADE = 0.1F;

    /** The eye's rework (found once: its pieces in each part it lies in, and each side's lines). */
    public static final class Rig {
        /** The parts the eye lies in (the eye part; 5.7.0: its inner corner baked into the bill's part) and each vertex's piece in them. */
        final int[] parts;
        final int[][] role;
        /** Each inner vertex's height in its eye (0 its bottom line, 1 its top). */
        final float[][] share;
        /**
         * Each side's edges of its white over z (model units): its bottom and its top (the lower and upper hulls of its vertices, z and y
         * by turns, z rising) and its ends (z).
         */
        final float[][] bottom = new float[2][];
        final float[][] top = new float[2][];
        final float[][] span = new float[2][2];

        Rig(DragonModel m, int[] parts) {
            this.parts = parts;
            this.role = new int[parts.length][];
            this.share = new float[parts.length][];
            for (int i = 0; i < parts.length; i++) {
                this.role[i] = new int[m.parts[parts[i]].vertices()];
                this.share[i] = new float[m.parts[parts[i]].vertices()];
            }
        }

        /** Which of its parts part {@code index} is (-1: none of the eye in it). */
        public int slot(int index) {
            for (int i = 0; i < this.parts.length; i++) {
                if (this.parts[i] == index) {
                    return i;
                }
            }
            return -1;
        }
    }

    private static final Map<DragonModel, Rig> RIGS = new WeakHashMap<>();

    private PhoenixEye() {
    }

    /**
     * The eye's rework over model {@code m}'s eye part and its bill's part (-1 none), found (and the parts recoloured) the first time it
     * is asked for; null when there is not the owner's eye.
     */
    public static synchronized Rig of(DragonModel m, int eyePart, int billPart) {
        if (eyePart < 0 || m.parts[eyePart].col == null) {
            return null;
        }
        if (RIGS.containsKey(m)) {
            return RIGS.get(m);
        }
        int[] parts = billPart >= 0 && m.parts[billPart].col != null ? new int[] {eyePart, billPart} : new int[] {eyePart};
        Rig rig = find(m, parts);
        if (rig != null) {
            for (int i = 0; i < parts.length; i++) {
                paint(m.parts[parts[i]], rig, i);
            }
        }
        RIGS.put(m, rig);
        return rig;
    }

    static int side(DragonModel.Part eye, int v) {
        return eye.pos[v * 3] < 0.0F ? 0 : 1;
    }

    /**
     * The pieces by the owner's colours, each side's lines through its white (in every part), then each line piece the lid or the rim by
     * whether it lies over or under the white's middle.
     */
    static Rig find(DragonModel m, int[] parts) {
        Rig rig = new Rig(m, parts);
        int found = 0;
        for (int i = 0; i < parts.length; i++) {
            DragonModel.Part part = m.parts[parts[i]];
            for (int v = 0; v < part.vertices(); v++) {
                rig.role[i][v] = is(part, v, OWNER_LINE) ? RIM : is(part, v, OWNER_WHITE) ? WHITE : is(part, v, OWNER_IRIS) ? IRIS
                    : is(part, v, OWNER_PUPIL) ? PUPIL : is(part, v, OWNER_GLINT) ? GLINT : OTHER;
                found += rig.role[i][v] == WHITE ? 1 : 0;
            }
        }
        if (found < 6) {
            return null;
        }
        for (int s = 0; s < 2; s++) {
            edges(m, rig, s);
        }
        for (int i = 0; i < parts.length; i++) {
            DragonModel.Part part = m.parts[parts[i]];
            int[] group = groups(part);
            Map<Integer, double[]> mean = new java.util.HashMap<>();
            for (int v = 0; v < part.vertices(); v++) {
                if (rig.role[i][v] == RIM) {
                    // over or under its side's middle line, summed over its piece
                    double[] g = mean.computeIfAbsent(group[v], k -> new double[2]);
                    int sd = side(part, v);
                    float z = part.pos[v * 3 + 2];
                    g[0] += part.pos[v * 3 + 1] - 0.5F * (at(rig.bottom[sd], z) + at(rig.top[sd], z));
                    g[1]++;
                }
            }
            for (int v = 0; v < part.vertices(); v++) {
                if (rig.role[i][v] == RIM && mean.get(group[v])[0] > 0.0) {
                    rig.role[i][v] = LID;
                }
                if (inner(rig.role[i][v])) {
                    int s = side(part, v);
                    float z = part.pos[v * 3 + 2];
                    float lo = at(rig.bottom[s], z);
                    float hi = at(rig.top[s], z);
                    rig.share[i][v] = hi - lo < 1.0E-4F ? 0.0F : (part.pos[v * 3 + 1] - lo) / (hi - lo);
                }
            }
        }
        return rig;
    }

    static boolean inner(int role) {
        return role == WHITE || role == IRIS || role == PUPIL;
    }

    static boolean is(DragonModel.Part eye, int v, float[] c) {
        return Math.abs(eye.col[v * 3] - c[0]) < 0.02F && Math.abs(eye.col[v * 3 + 1] - c[1]) < 0.02F && Math.abs(eye.col[v * 3 + 2] - c[2]) < 0.02F;
    }

    /** Which piece each vertex is in (joined through the faces). */
    static int[] groups(DragonModel.Part eye) {
        int n = eye.vertices();
        int[] up = new int[n];
        for (int v = 0; v < n; v++) {
            up[v] = v;
        }
        int[] q = eye.quads;
        for (int f = 0; f + 3 < q.length; f += 4) {
            for (int k = 1; k < 4; k++) {
                int a = root(up, q[f]);
                int b = root(up, q[f + k]);
                if (a != b) {
                    up[a] = b;
                }
            }
        }
        for (int v = 0; v < n; v++) {
            up[v] = root(up, v);
        }
        return up;
    }

    static int root(int[] up, int v) {
        while (up[v] != v) {
            up[v] = up[up[v]];
            v = up[v];
        }
        return v;
    }

    /** Side {@code s}'s white in every part: its ends and its edges (its lower and upper hulls over z: the almond is round). */
    static void edges(DragonModel m, Rig rig, int s) {
        java.util.List<float[]> pts = new java.util.ArrayList<>();
        for (int i = 0; i < rig.parts.length; i++) {
            DragonModel.Part part = m.parts[rig.parts[i]];
            for (int v = 0; v < part.vertices(); v++) {
                if (rig.role[i][v] == WHITE && side(part, v) == s) {
                    pts.add(new float[] {part.pos[v * 3 + 2], part.pos[v * 3 + 1]});
                }
            }
        }
        pts.sort((p, q) -> p[0] != q[0] ? Float.compare(p[0], q[0]) : Float.compare(p[1], q[1]));
        rig.span[s][0] = pts.isEmpty() ? 0.0F : pts.get(0)[0];
        rig.span[s][1] = pts.isEmpty() ? 0.0F : pts.get(pts.size() - 1)[0];
        rig.bottom[s] = hull(pts, -1.0F);
        rig.top[s] = hull(pts, 1.0F);
    }

    /** The points' hull over z (their z rising): the upper ({@code up} 1) or the lower (-1), as z and y by turns. */
    static float[] hull(java.util.List<float[]> pts, float up) {
        java.util.List<float[]> h = new java.util.ArrayList<>();
        for (float[] p : pts) {
            while (h.size() >= 2) {
                float[] a = h.get(h.size() - 2);
                float[] b = h.get(h.size() - 1);
                float cross = (b[0] - a[0]) * (p[1] - a[1]) - (b[1] - a[1]) * (p[0] - a[0]);
                if (cross * up >= 0.0F) {
                    h.remove(h.size() - 1); // b lies inside: under the upper hull, over the lower
                } else {
                    break;
                }
            }
            h.add(p);
        }
        float[] out = new float[h.size() * 2];
        for (int i = 0; i < h.size(); i++) {
            out[i * 2] = h.get(i)[0];
            out[i * 2 + 1] = h.get(i)[1];
        }
        return out;
    }

    /** An edge's height at {@code z} (straight between its corners, held past its ends). */
    static float at(float[] edge, float z) {
        int n = edge.length / 2;
        if (n == 0) {
            return 0.0F;
        }
        if (z <= edge[0] || n == 1) {
            return edge[1];
        }
        for (int i = 1; i < n; i++) {
            if (z <= edge[i * 2]) {
                float z0 = edge[i * 2 - 2];
                float z1 = edge[i * 2];
                float t = z1 - z0 < 1.0E-6F ? 1.0F : (z - z0) / (z1 - z0);
                return edge[i * 2 - 1] + (edge[i * 2 + 1] - edge[i * 2 - 1]) * t;
            }
        }
        return edge[n * 2 - 1];
    }

    /** How far along the white from its inner corner (0, toward the beak: the head toward -z) to its back (1). */
    static float along(Rig rig, int s, float z) {
        float lo = rig.span[s][0];
        float hi = rig.span[s][1];
        return hi - lo < 1.0E-4F ? 0.5F : Math.max(0.0F, Math.min(1.0F, (z - lo) / (hi - lo)));
    }

    /** A part's new colours (each vertex's, in place of the owner's: by its piece). */
    static void paint(DragonModel.Part eye, Rig rig, int slot) {
        for (int v = 0; v < eye.vertices(); v++) {
            float[] c;
            switch (rig.role[slot][v]) {
                case LID, RIM -> c = LINE;
                case WHITE -> {
                    float u = along(rig, side(eye, v), eye.pos[v * 3 + 2]);
                    c = mix(GOLD_FRONT, GOLD_BACK, (float) Math.pow(u, 0.7));
                }
                case IRIS -> c = RING;
                case PUPIL -> c = BLACK;
                default -> c = null;
            }
            if (c != null) {
                System.arraycopy(c, 0, eye.col, v * 3, 3);
            }
        }
    }

    static float[] mix(float[] a, float[] b, float t) {
        return new float[] {a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t};
    }

    /** How open the eye is at depth {@code z} (its scowl: narrower toward the beak), its blink {@code blink} closing it (0 open, 1 shut). */
    static float open(Rig rig, int s, float z, float blink) {
        float u = along(rig, s, z);
        return (INNER_OPEN + (OUTER_OPEN - INNER_OPEN) * u) * (1.0F - blink);
    }

    /**
     * A part's rest positions with the eye reworked ({@code slot}: which of the eye's parts it is, Rig.slot; {@code out}, 3 a vertex): the white, iris and pupil laid from the eye's bottom line up to
     * how open it is there; the lid come down with the eye's top (faded out past the white's ends); the rim and the rest as the owner
     * made them. {@code blink}: 0 open, 1 shut.
     */
    public static void shape(Rig rig, int slot, DragonModel.Part eye, float blink, float[] out) {
        float shut = Math.max(0.0F, Math.min(1.0F, blink));
        System.arraycopy(eye.pos, 0, out, 0, eye.vertices() * 3);
        for (int v = 0; v < eye.vertices(); v++) {
            int role = rig.role[slot][v];
            if (role == OTHER) {
                continue;
            }
            int s = side(eye, v);
            float z = eye.pos[v * 3 + 2];
            float zc = Math.max(rig.span[s][0], Math.min(rig.span[s][1], z));
            float y = out[v * 3 + 1];
            // its scowl: the eye's top cut down toward the beak, the lid come down with it (its drop faded out past the white's ends)
            if (inner(role)) {
                float b = at(rig.bottom[s], z);
                y = b + rig.share[slot][v] * (at(rig.top[s], z) - b) * open(rig, s, z, 0.0F);
            } else if (role == LID) {
                float past = Math.abs(z - zc);
                float fade = past >= FADE ? 0.0F : 1.0F - past / FADE;
                y -= height(rig, s, zc) * (1.0F - open(rig, s, zc, 0.0F)) * fade * fade * (3.0F - 2.0F * fade);
            }
            // its blink: the whole eye pressed shut about its middle, into one dark line (its glint gone into it)
            if (shut > 0.0F) {
                float middle = at(rig.bottom[s], zc) + 0.5F * height(rig, s, zc) * open(rig, s, zc, 0.0F);
                y = middle + (y - middle) * (1.0F - shut * (role == GLINT || inner(role) ? 1.0F : SHUT));
            }
            out[v * 3 + 1] = y;
            // shut, its gold sinks under its lid's dark line
            float lift = role == GLINT || inner(role) ? LIFT * (1.0F - 2.5F * shut) : LIFT;
            out[v * 3] += eye.pos[v * 3] < 0.0F ? -lift : lift;
        }
    }

    /** The white's height at {@code z} (model units). */
    static float height(Rig rig, int s, float z) {
        return at(rig.top[s], z) - at(rig.bottom[s], z);
    }

    /** How shut its eyes are at {@code seconds} (0 open, 1 shut), its own rhythm by {@code seed}. */
    public static float blink(double seconds, int seed) {
        double period = 4.2 + 1.8 * frac(Math.sin(seed * 12.9898) * 43758.5453);
        double s = seconds + seed * 0.731;
        long n = (long) Math.floor(s / period);
        double p = s - n * period;
        boolean twice = frac(Math.sin((n + seed) * 78.233) * 12345.678) < 0.25;
        float b = lid(p);
        if (twice) {
            b = Math.max(b, lid(p - 0.26));
        }
        return b;
    }

    static float lid(double p) {
        if (p < 0.0 || p > 0.19) {
            return 0.0F;
        }
        if (p < 0.07) {
            return (float) (p / 0.07);
        }
        if (p < 0.11) {
            return 1.0F;
        }
        return (float) (1.0 - (p - 0.11) / 0.08);
    }

    static double frac(double v) {
        return v - Math.floor(v);
    }
}

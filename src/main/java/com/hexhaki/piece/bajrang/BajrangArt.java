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
package com.hexhaki.piece.bajrang;

import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.gomu.GomuArm;

/**
 * The Bajrang Gun's drawn shapes in the fruits' style (POINT ONE: 3D meshes in flat bands, depth-tested). Pure, previewable
 * (tools/preview/BajrangShots).
 * <p>The fist is one solid clenched right hand ({@link BajrangHand}: its parts melted together where flesh meets, creased where the
 * fingers press on each other), lit in four soft cel bands from its true surface ways. Bare, it is Gear 5's white rubber, its outline
 * shaded toward a warm grey; the Armament coat ({@code coat}, 0 to 1) spreads over it from the knuckles back to the wrist and up the
 * forearm as an extremely deep, steel-cold black with a cold slate glint, its spreading edge and the fist's outline lit in the Haki
 * colour of the Ryou (when it is on). The stretched rubber arm runs from the shoulder and flares into the wrist.
 */
public final class BajrangArt {
    /** Gear 5's bare white rubber, lit to shadowed. */
    public static final int[] SKIN = {0xFFFFFF, 0xDDD6CD, 0xB4AA9E, 0x877C71};
    /** The Armament coat: an extremely deep black with a cold steel sheen in its light, never a white mark. */
    public static final int[] STEEL = {0x343842, 0x1C1E23, 0x0D0E11, 0x040405};
    /** The coat's sheen: a cold slate glint where the light glances off the black toward the eye (never white). */
    public static final int SHEEN = 0x4E5868;
    /** The bare rubber's outline. */
    public static final int CONTOUR = 0x6E6359;
    /** The light's way (world, unit): high and a little to the side. */
    static double lx = 0.33;
    static double ly = 0.86;
    static double lz = 0.39;

    static {
        light(0.33, 0.86, 0.39);
    }

    private BajrangArt() {
    }

    public static void light(double x, double y, double z) {
        double l = Math.sqrt(x * x + y * y + z * z);
        lx = x / l;
        ly = y / l;
        lz = z / l;
    }

    /** The fist's frame: knuckles {@link #F}, back of the hand {@link #U}, thumb side {@link #S}. */
    static final double[] F = new double[3];
    static final double[] U = new double[3];
    static final double[] S = new double[3];
    static double coat;
    static int rim;

    /** The knuckles' front and the wrist's back along the knuckles' way (times the radius): the coat runs from the one to the other. */
    static final double FRONT = BajrangHand.FRONT;
    static final double REAR = BajrangHand.WRIST + 0.05;

    /**
     * The fist, its middle at ({@code x}, {@code y}, {@code z}) (relative to the eye: faces toward it read their outline), the knuckles
     * toward {@code f}, the back of the hand toward {@code u} (made square to the first), {@code r} its radius (blocks), a right hand.
     * {@code coat}: how far the Armament has spread (0 bare, 1 the whole fist); {@code rim}: the Ryou's colour (RGB) lighting the coat's
     * outline and its spreading edge, or 0 for none. {@code fine}: more faces (a big fist near the eye). About 2,600 quads (fine 7,200).
     */
    public static void fist(FireMesh.Sink sink, double x, double y, double z, double[] f, double[] u, double r, double coat, int rim, boolean fine) {
        fist(sink, x, y, z, f, u, r, coat, rim, BajrangHand.mesh(fine), false);
    }

    /** As above from {@code mesh}, a right hand or (mirrored) a {@code left} one. */
    public static void fist(FireMesh.Sink sink, double x, double y, double z, double[] f, double[] u, double r, double coat, int rim,
                            BajrangHand.Mesh mesh, boolean left) {
        if (r < 0.01 || !frame(f, u)) {
            return;
        }
        if (left) {
            S[0] = -S[0];
            S[1] = -S[1];
            S[2] = -S[2];
        }
        int count = mesh.vertices();
        if (gridC.length < count) {
            gridP = new double[count * 3];
            gridC = new int[count];
        }
        BajrangArt.coat = coat;
        BajrangArt.rim = rim;
        double[] p = mesh.points;
        double[] n = mesh.normals;
        for (int v = 0; v < count; v++) {
            double a = p[v * 3];
            double b = p[v * 3 + 1];
            double c = p[v * 3 + 2];
            double px = x + (F[0] * a + U[0] * b + S[0] * c) * r;
            double py = y + (F[1] * a + U[1] * b + S[1] * c) * r;
            double pz = z + (F[2] * a + U[2] * b + S[2] * c) * r;
            gridP[v * 3] = px;
            gridP[v * 3 + 1] = py;
            gridP[v * 3 + 2] = pz;
            double na = n[v * 3];
            double nb = n[v * 3 + 1];
            double nc = n[v * 3 + 2];
            gridC[v] = colour(F[0] * na + U[0] * nb + S[0] * nc, F[1] * na + U[1] * nb + S[1] * nc, F[2] * na + U[2] * nb + S[2] * nc,
                px, py, pz, a, b, c);
        }
        // the mesh turns counter-clockwise in its own frame, which is mirrored in the world's: drawn the other way round
        // (a left hand is mirrored once more)
        int[] quads = mesh.quads;
        for (int q = 0; q < quads.length; q += 4) {
            put(left ? 3 : 0, quads[q + 3]);
            put(left ? 2 : 1, quads[q + 2]);
            put(left ? 1 : 2, quads[q + 1]);
            put(left ? 0 : 3, quads[q]);
            sink.quad(Q, C);
        }
    }

    /** The frame from the knuckles' way and the back of the hand's into {@link #F}, {@link #U}, {@link #S}; false if they are not two ways. */
    static boolean frame(double[] f, double[] u) {
        return frame(f, u, F, U, S);
    }

    /** The frame from the knuckles' way {@code f} and the back of the hand's {@code u} into {@code fo}, {@code uo} and {@code so}. */
    private static boolean frame(double[] f, double[] u, double[] fo, double[] uo, double[] so) {
        double fl = Math.sqrt(f[0] * f[0] + f[1] * f[1] + f[2] * f[2]);
        if (fl < 1.0E-9) {
            return false;
        }
        fo[0] = f[0] / fl;
        fo[1] = f[1] / fl;
        fo[2] = f[2] / fl;
        double d = u[0] * fo[0] + u[1] * fo[1] + u[2] * fo[2];
        uo[0] = u[0] - fo[0] * d;
        uo[1] = u[1] - fo[1] * d;
        uo[2] = u[2] - fo[2] * d;
        double ul = Math.sqrt(uo[0] * uo[0] + uo[1] * uo[1] + uo[2] * uo[2]);
        if (ul < 1.0E-6) {
            double[] t = Math.abs(fo[1]) < 0.9 ? new double[] {0, 1, 0} : new double[] {1, 0, 0};
            d = t[0] * fo[0] + t[1] * fo[1] + t[2] * fo[2];
            uo[0] = t[0] - fo[0] * d;
            uo[1] = t[1] - fo[1] * d;
            uo[2] = t[2] - fo[2] * d;
            ul = Math.sqrt(uo[0] * uo[0] + uo[1] * uo[1] + uo[2] * uo[2]);
        }
        uo[0] /= ul;
        uo[1] /= ul;
        uo[2] /= ul;
        // a right hand: the thumb on the left of knuckles-forward, back-of-the-hand-up
        so[0] = -(fo[1] * uo[2] - fo[2] * uo[1]);
        so[1] = -(fo[2] * uo[0] - fo[0] * uo[2]);
        so[2] = -(fo[0] * uo[1] - fo[1] * uo[0]);
        return true;
    }

    /** The thumb side's way (unit) of a right fist whose knuckles point along {@code f}, the back of the hand toward {@code u}. */
    public static double[] thumb(double[] f, double[] u) {
        double[] side = new double[3]; // (worked out in arrays of its own: the server asks while a frame draws the fist)
        return frame(f, u, new double[3], new double[3], side) ? side : null;
    }

    static final double[] Q = new double[12];
    static final int[] C = new int[4];
    /** The fist's vertices this frame: their places and colours. */
    static double[] gridP = new double[0];
    static int[] gridC = new int[0];

    static void put(int k, int v) {
        Q[k * 3] = gridP[v * 3];
        Q[k * 3 + 1] = gridP[v * 3 + 1];
        Q[k * 3 + 2] = gridP[v * 3 + 2];
        C[k] = gridC[v];
    }

    /** How lit a way is, in three soft cel steps (1 lit, 0 the deepest shadow): the anime's bands with their edges softened. */
    static double cel(double lit) {
        double a = smoothstep(-0.38, -0.22, lit);
        double b = smoothstep(0.05, 0.2, lit);
        double c = smoothstep(0.5, 0.62, lit);
        return (a + b + c) / 3.0;
    }

    static double smoothstep(double e0, double e1, double x) {
        double t = Math.max(0.0, Math.min(1.0, (x - e0) / (e1 - e0)));
        return t * t * (3.0 - 2.0 * t);
    }

    /** One of four bands' colours at {@code light} (1 the lit band, 0 the deepest), blended between the bands it falls between. */
    static int ramp(int[] bands, double light) {
        double k = (1.0 - Math.max(0.0, Math.min(1.0, light))) * (bands.length - 1);
        int i = Math.min(bands.length - 2, (int) k);
        return FireMesh.mix(bands[i], bands[i + 1], k - i);
    }

    /** How far into the spreading coat a place in the fist is (1 and more: coated; below 0: ahead of it), its edge a narrow blend. */
    static double spread(double along, double up, double side) {
        double k = (FRONT - along) / (FRONT - REAR) + 0.07 * FireMesh.noise(along * 2.3, up * 2.3 + 3.1, side * 2.3, 41);
        return (coat * 1.12 - k) / 0.025;
    }

    /**
     * A corner's colour: its light; the coat's black where the coat has reached ({@code along}, {@code up}, {@code side}: its place in the
     * fist, times the radius), the Ryou's colour along the coat's spreading edge and round the fist's outline ({@code mx}, {@code my},
     * {@code mz}: the corner relative to the eye).
     */
    static int colour(double nx, double ny, double nz, double mx, double my, double mz, double along, double up, double side) {
        double light = cel(nx * lx + ny * ly + nz * lz);
        int skin = ramp(SKIN, light);
        double el = Math.sqrt(mx * mx + my * my + mz * mz);
        double facing = el > 1.0E-6 ? Math.abs(nx * mx + ny * my + nz * mz) / el : 1.0;
        // the bare rubber's contour: a warm grey toward its outline, so the white shape reads against a bright sky
        skin = FireMesh.mix(skin, CONTOUR, 0.6 * smoothstep(0.32, 0.04, facing));
        if (coat <= 0.0) {
            return 0xFF000000 | skin;
        }
        int steel = ramp(STEEL, light);
        if (el > 1.0E-6) {
            // the glint: the light's way and the way to the eye halved, a narrow soft band where the skin faces it
            double hx = lx - mx / el;
            double hy = ly - my / el;
            double hz = lz - mz / el;
            double hl = Math.sqrt(hx * hx + hy * hy + hz * hz);
            if (hl > 1.0E-6) {
                double glint = smoothstep(0.88, 0.97, (nx * hx + ny * hy + nz * hz) / hl);
                steel = FireMesh.mix(steel, SHEEN, 0.85 * glint);
            }
        }
        if (rim != 0) {
            // the outline: the Ryou's colour round the black (as round a coated fist)
            steel = FireMesh.mix(steel, rim, 0.9 * smoothstep(0.34, 0.08, facing));
        }
        double in = coat >= 1.0 ? 1.0 : spread(along, up, side);
        if (in >= 1.0) {
            return 0xFF000000 | steel;
        }
        // the spreading edge, a band ahead of the black: lit in the Ryou's colour (or darkening) as the Haki pushes forward
        int edge = rim != 0 ? FireMesh.mix(STEEL[1], rim, 0.75) : FireMesh.mix(skin, STEEL[2], 0.65);
        if (in >= 0.0) {
            return 0xFF000000 | FireMesh.mix(edge, steel, in);
        }
        double ahead = 1.0 + in / 2.0;
        return 0xFF000000 | (ahead > 0.0 ? FireMesh.mix(skin, edge, ahead) : skin);
    }

    // ------------------------------------------------------------------------------------------------------ in the player's skin

    /**
     * The fist wearing the player's own skin: the hand's end of the right arm's texture stretched over it, its sides round the hand as
     * they go round the arm and the end of the arm over the knuckles' face. As {@link #fist}, {@code slim} for a skin with three texel
     * arms, {@code outer} for its sleeve's layer. Lit in the same soft bands as the coat.
     */
    public static void skin(GomuArm.Skin sink, double x, double y, double z, double[] f, double[] u, double r, boolean slim, boolean outer,
                            BajrangHand.Mesh mesh) {
        if (r < 0.01 || !frame(f, u)) {
            return;
        }
        place(mesh, x, y, z, outer ? r * 1.02 : r);
        double[] n = mesh.normals;
        for (int v = 0; v < mesh.vertices(); v++) {
            gridC[v] = bare(F[0] * n[v * 3] + U[0] * n[v * 3 + 1] + S[0] * n[v * 3 + 2], F[1] * n[v * 3] + U[1] * n[v * 3 + 1] + S[1] * n[v * 3 + 2],
                F[2] * n[v * 3] + U[2] * n[v * 3 + 1] + S[2] * n[v * 3 + 2], gridP[v * 3], gridP[v * 3 + 1], gridP[v * 3 + 2]);
        }
        int[] quads = mesh.quads;
        byte[] sides = mesh.sides();
        for (int q = 0; q < quads.length; q += 4) {
            for (int k = 0; k < 4; k++) {
                int v = quads[q + 3 - k];
                put(k, v);
                texel(mesh.points[v * 3], mesh.points[v * 3 + 1], mesh.points[v * 3 + 2], sides[q / 4], slim, outer, UV, k);
            }
            sink.quad(Q, UPWARD, UV, C);
        }
    }

    /** The coat over that skin: only where it has spread to (and its lit edge ahead of it), a hair over the hand. */
    public static void coat(FireMesh.Sink sink, double x, double y, double z, double[] f, double[] u, double r, double coat, int rim,
                            BajrangHand.Mesh mesh) {
        if (r < 0.01 || coat <= 0.0 || !frame(f, u)) {
            return;
        }
        BajrangArt.coat = coat;
        BajrangArt.rim = rim;
        place(mesh, x, y, z, coat >= 1.0 ? r : r * 1.025);
        double[] p = mesh.points;
        double[] n = mesh.normals;
        for (int v = 0; v < mesh.vertices(); v++) {
            double a = p[v * 3];
            double b = p[v * 3 + 1];
            double c = p[v * 3 + 2];
            int col = colour(F[0] * n[v * 3] + U[0] * n[v * 3 + 1] + S[0] * n[v * 3 + 2], F[1] * n[v * 3] + U[1] * n[v * 3 + 1] + S[1] * n[v * 3 + 2],
                F[2] * n[v * 3] + U[2] * n[v * 3 + 1] + S[2] * n[v * 3 + 2], gridP[v * 3], gridP[v * 3 + 1], gridP[v * 3 + 2], a, b, c);
            double in = coat >= 1.0 ? 1.0 : spread(a, b, c);
            // opaque where the black is, fading out over the edge's own light ahead of it
            int alpha = in >= 0.0 ? 255 : (int) (255.0 * Math.max(0.0, 1.0 + in / 2.0));
            gridC[v] = alpha << 24 | col & 0xFFFFFF;
        }
        int[] quads = mesh.quads;
        for (int q = 0; q < quads.length; q += 4) {
            put(0, quads[q + 3]);
            put(1, quads[q + 2]);
            put(2, quads[q + 1]);
            put(3, quads[q]);
            if (((C[0] | C[1] | C[2] | C[3]) >>> 24) != 0) {
                sink.quad(Q, C);
            }
        }
    }

    /** The mesh's vertices where the frame ({@link #frame}) puts them, into {@link #gridP}. */
    static void place(BajrangHand.Mesh mesh, double x, double y, double z, double r) {
        int count = mesh.vertices();
        if (gridC.length < count) {
            gridP = new double[count * 3];
            gridC = new int[count];
        }
        double[] p = mesh.points;
        for (int v = 0; v < count; v++) {
            double a = p[v * 3];
            double b = p[v * 3 + 1];
            double c = p[v * 3 + 2];
            gridP[v * 3] = x + (F[0] * a + U[0] * b + S[0] * c) * r;
            gridP[v * 3 + 1] = y + (F[1] * a + U[1] * b + S[1] * c) * r;
            gridP[v * 3 + 2] = z + (F[2] * a + U[2] * b + S[2] * c) * r;
        }
    }

    /** How the skin is lit where it faces ({@code nx}, {@code ny}, {@code nz}), its corner relative to the eye: the bands, darker at its outline. */
    static int bare(double nx, double ny, double nz, double mx, double my, double mz) {
        double el = Math.sqrt(mx * mx + my * my + mz * mz);
        double facing = el > 1.0E-6 ? Math.abs(nx * mx + ny * my + nz * mz) / el : 1.0;
        return 0xFF000000 | FireMesh.mix(ramp(SKIN, cel(nx * lx + ny * ly + nz * lz)), CONTOUR, 0.45 * smoothstep(0.28, 0.04, facing));
    }

    /** The rows of the arm's texture: how far down it the arm's own end is, the hand's start and its end. */
    static final double WRIST_ROW = 9.6;
    static final double HAND_ROW = 10.0;
    static final double END_ROW = 12.0;
    /** Where the hand begins along the fist (its radii behind the middle; behind this the sleeve's end shows). */
    static final double HEEL = -1.2;
    static final float[] UV = new float[8];
    static final double[] UPWARD = {0, 1, 0, 0, 1, 0, 0, 1, 0, 0, 1, 0};

    /**
     * The texel (0 to 64 each way, into {@code uv} at {@code k}) of the fist's place ({@code a}, {@code b}, {@code c}) on {@code side} of the
     * hand: 0 its little finger's side (the arm's outer side), 1 its back (the arm's front), 2 its thumb's side, 3 its palm, 4 its knuckles.
     */
    public static void texel(double a, double b, double c, int side, boolean slim, boolean outer, float[] uv, int k) {
        double wide = slim ? 3.0 : 4.0;
        double toThumb = Math.max(0.02, Math.min(0.98, (c + 1.0) * 0.5));
        double toBack = Math.max(0.02, Math.min(0.98, (b + 0.66) / 1.18));
        double row = a < HEEL ? HAND_ROW - 0.5 * Math.min(1.0, (HEEL - a) / 0.4)
            : Math.min(END_ROW - 0.03, HAND_ROW + (END_ROW - HAND_ROW) * (a - HEEL) / (BajrangHand.FRONT - HEEL));
        double u = switch (side) {
            case 0 -> 4.0 * toBack;
            case 1 -> 4.0 + wide * toThumb;
            case 2 -> 4.0 + wide + 4.0 * (1.0 - toBack);
            case 3 -> 8.0 + wide + wide * (1.0 - toThumb);
            default -> 4.0 + wide + wide * toThumb;
        };
        double v = side == 4 ? 4.0 * toBack : 4.0 + row;
        uv[k * 2] = (float) (40.0 + u);
        uv[k * 2 + 1] = (float) ((outer ? 32.0 : 16.0) + v);
    }

    // ------------------------------------------------------------------------------------------------------ the arm

    /** Round the arm: five faces to each of its four sides, from the middle of the edge between its palm's and its inner side. */
    static final int AROUND = 20;
    /** The arm's rings at most, and the walk along its curve: forward, up, the way there (forward, up) and how far along. */
    static final int SPAN = 90;
    static final double[] WALK = new double[(SPAN + 1) * 5];
    /** How much of the arm the coat climbs, from the wrist (the forearm, flaring into the fist, and on past the elbow). */
    static final double CLIMB = 0.8;
    static final double[] RING_A = new double[AROUND * 3];
    static final double[] RING_B = new double[AROUND * 3];
    static final double[] NORM_A = new double[AROUND * 3];
    static final double[] NORM_B = new double[AROUND * 3];

    /**
     * The stretched rubber arm from the shoulder ({@code sx}, {@code sy}, {@code sz}, relative to the eye), in the upright plane of the
     * facing ({@code fx}, {@code fz}), along {@code curve} (bajrang/BajrangPath.curve: a Bezier curve's four points, each forward of the
     * shoulder and up from it) into the wrist. An arm's width at the shoulder (never thinner than a couple of pixels however far off)
     * swelling toward the ballooned fist's wrist ({@code wrist}: its radius there).
     * <p>Either in the player's own skin ({@code skin} given, else null): the right arm's texture stretched evenly over its whole
     * length, {@code slim} for a skin with three texel arms, {@code outer} for its sleeve's layer, up to where the coat covers it. Or the
     * coat alone ({@code sink}): it climbs the forearm from the wrist once the fist is coated ({@code coat} past 0.8), its edge in the
     * Ryou's colour ({@code rim}, or 0).
     */
    public static void arm(FireMesh.Sink sink, GomuArm.Skin skin, boolean slim, boolean outer, double sx, double sy, double sz, double fx, double fz,
                           double[] curve, double wrist, double coat, int rim) {
        double climb = Math.max(0.0, Math.min(1.0, (coat - 0.8) / 0.2)) * CLIMB;
        if (skin == null && climb <= 0.0) {
            return;
        }
        // the curve walked: its points, its ways and how far along each is
        double rough = 0.0;
        for (int i = 2; i < 8; i += 2) {
            rough += Math.hypot(curve[i] - curve[i - 2], curve[i + 1] - curve[i - 1]);
        }
        if (rough < 0.05) {
            return;
        }
        int along = Math.max(12, Math.min(SPAN, (int) (rough / 0.8)));
        double len = 0.0;
        for (int j = 0; j <= along; j++) {
            double t = j / (double) along;
            double v = 1.0 - t;
            double b0 = v * v * v;
            double b1 = 3.0 * v * v * t;
            double b2 = 3.0 * v * t * t;
            double b3 = t * t * t;
            double o = b0 * curve[0] + b1 * curve[2] + b2 * curve[4] + b3 * curve[6];
            double h = b0 * curve[1] + b1 * curve[3] + b2 * curve[5] + b3 * curve[7];
            double wo = v * v * (curve[2] - curve[0]) + 2.0 * v * t * (curve[4] - curve[2]) + t * t * (curve[6] - curve[4]);
            double wh = v * v * (curve[3] - curve[1]) + 2.0 * v * t * (curve[5] - curve[3]) + t * t * (curve[7] - curve[5]);
            double wl = Math.hypot(wo, wh);
            if (j > 0) {
                len += Math.hypot(o - WALK[(j - 1) * 5], h - WALK[(j - 1) * 5 + 1]);
            }
            WALK[j * 5] = o;
            WALK[j * 5 + 1] = h;
            WALK[j * 5 + 2] = wl < 1.0E-9 ? 0.0 : wo / wl;
            WALK[j * 5 + 3] = wl < 1.0E-9 ? 1.0 : wh / wl;
            WALK[j * 5 + 4] = len;
        }
        double[] prev = RING_A;
        double[] prevN = NORM_A;
        double[] cur = RING_B;
        double[] curN = NORM_B;
        for (int j = 0; j <= along; j++) {
            double t = WALK[j * 5 + 4] / len;
            // the swell toward the fist: an arm's width along most of the arm, flaring into the wrist over its last two and a half
            // wrist radii (at most most of the arm), a funnel of rubber
            double funnel = Math.max(1.0E-3, Math.min(2.5 * wrist, 0.85 * len));
            double near = Math.max(0.0, 1.0 - (1.0 - t) * len / funnel);
            double flare = near * near;
            double px = sx + fx * WALK[j * 5];
            double py = sy + WALK[j * 5 + 1];
            double pz = sz + fz * WALK[j * 5];
            double shoulder = Math.max(0.13, Math.min(0.4, 0.0016 * Math.sqrt(px * px + py * py + pz * pz)));
            double r = shoulder + (Math.max(shoulder, wrist) - shoulder) * flare;
            r = skin == null ? r * 1.03 + 0.01 : outer ? r * 1.015 + 0.01 : r;
            // the arm's way here, and the ring round it: square to it in the upright plane, and across it (one way round throughout,
            // so the rings follow the arch without twisting)
            double sn = WALK[j * 5 + 2];
            double cs = WALK[j * 5 + 3];
            double ux = fx * sn;
            double uy = cs;
            double uz = fz * sn;
            // the radius's change along the arm tilts the faces' way back toward the shoulder
            double slope = 2.0 * near * (Math.max(shoulder, wrist) - shoulder) / funnel;
            for (int i = 0; i < AROUND; i++) {
                double a = (i - AROUND / 8.0) * Math.PI * 2.0 / AROUND;
                double ox = fx * cs * Math.cos(a) + fz * Math.sin(a);
                double oy = -sn * Math.cos(a);
                double oz = fz * cs * Math.cos(a) - fx * Math.sin(a);
                cur[i * 3] = px + ox * r;
                cur[i * 3 + 1] = py + oy * r;
                cur[i * 3 + 2] = pz + oz * r;
                double nl = Math.sqrt(1.0 + slope * slope);
                curN[i * 3] = (ox - ux * slope) / nl;
                curN[i * 3 + 1] = (oy - uy * slope) / nl;
                curN[i * 3 + 2] = (oz - uz * slope) / nl;
            }
            if (j > 0) {
                double from = WALK[(j - 1) * 5 + 4] / len;
                double tm = 0.5 * (from + t);
                boolean coated = climb > 0.0 && 1.0 - tm < climb;
                boolean edge = !coated && climb > 0.0 && climb < CLIMB && 1.0 - tm < climb + 0.04;
                if (skin == null ? coated || edge : climb <= 0.0 || 1.0 - from > climb - 0.02) {
                    for (int i = 0; i < AROUND; i++) {
                        int i2 = (i + 1) % AROUND;
                        Q[0] = prev[i * 3];
                        Q[1] = prev[i * 3 + 1];
                        Q[2] = prev[i * 3 + 2];
                        Q[3] = prev[i2 * 3];
                        Q[4] = prev[i2 * 3 + 1];
                        Q[5] = prev[i2 * 3 + 2];
                        Q[6] = cur[i2 * 3];
                        Q[7] = cur[i2 * 3 + 1];
                        Q[8] = cur[i2 * 3 + 2];
                        Q[9] = cur[i * 3];
                        Q[10] = cur[i * 3 + 1];
                        Q[11] = cur[i * 3 + 2];
                        if (skin != null) {
                            C[0] = bare(prevN[i * 3], prevN[i * 3 + 1], prevN[i * 3 + 2], Q[0], Q[1], Q[2]);
                            C[1] = bare(prevN[i2 * 3], prevN[i2 * 3 + 1], prevN[i2 * 3 + 2], Q[3], Q[4], Q[5]);
                            C[2] = bare(curN[i2 * 3], curN[i2 * 3 + 1], curN[i2 * 3 + 2], Q[6], Q[7], Q[8]);
                            C[3] = bare(curN[i * 3], curN[i * 3 + 1], curN[i * 3 + 2], Q[9], Q[10], Q[11]);
                            wrap(i, slim, outer, from * WRIST_ROW, t * WRIST_ROW);
                            skin.quad(Q, UPWARD, UV, C);
                            continue;
                        }
                        // each corner lit by its own ring's way, so the tube shades smoothly round
                        C[0] = armColour(prevN, i, Q[0], Q[1], Q[2], edge, rim);
                        C[1] = armColour(prevN, i2, Q[3], Q[4], Q[5], edge, rim);
                        C[2] = armColour(curN, i2, Q[6], Q[7], Q[8], edge, rim);
                        C[3] = armColour(curN, i, Q[9], Q[10], Q[11], edge, rim);
                        sink.quad(Q, C);
                    }
                }
            }
            double[] swap = prev;
            prev = cur;
            cur = swap;
            swap = prevN;
            prevN = curN;
            curN = swap;
        }
    }

    /**
     * The texels of the arm's face {@code i} round, between the rows {@code from} and {@code to}: its palm's side first (the arm's back), then
     * its inner side, its front (the back of the hand) and its outer side, each {@link #AROUND} / 4 faces wide.
     */
    static void wrap(int i, boolean slim, boolean outer, double from, double to) {
        int each = AROUND / 4;
        double wide = slim ? 3.0 : 4.0;
        double k0 = (i % each) / (double) each;
        double k1 = k0 + 1.0 / each;
        // the texture runs the other way round: outer side, front, inner side, back
        double end = switch (i / each) {
            case 0 -> 8.0 + 2.0 * wide;
            case 1 -> 8.0 + wide;
            case 2 -> 4.0 + wide;
            default -> 4.0;
        };
        double across = (i / each & 1) == 0 ? wide : 4.0;
        float u0 = (float) (40.0 + end - across * k0);
        float u1 = (float) (40.0 + end - across * k1);
        double top = outer ? 36.0 : 20.0;
        UV[0] = u0;
        UV[1] = (float) (top + from);
        UV[2] = u1;
        UV[3] = (float) (top + from);
        UV[4] = u1;
        UV[5] = (float) (top + to);
        UV[6] = u0;
        UV[7] = (float) (top + to);
    }

    /** One corner of the arm's coat: its ring's way {@code k} in {@code normals}, its place relative to the eye, at the coat's edge. */
    static int armColour(double[] normals, int k, double mx, double my, double mz, boolean edge, int rim) {
        double nx = normals[k * 3];
        double ny = normals[k * 3 + 1];
        double nz = normals[k * 3 + 2];
        if (edge) {
            return 0xFF000000 | (rim != 0 ? FireMesh.mix(STEEL[1], rim, 0.75) : STEEL[2]);
        }
        double el = Math.sqrt(mx * mx + my * my + mz * mz);
        double facing = el < 1.0E-6 ? 1.0 : Math.abs(nx * mx + ny * my + nz * mz) / el;
        int col = ramp(STEEL, cel(nx * lx + ny * ly + nz * lz));
        return 0xFF000000 | (rim != 0 ? FireMesh.mix(col, rim, 0.9 * smoothstep(0.34, 0.08, facing)) : col);
    }
}

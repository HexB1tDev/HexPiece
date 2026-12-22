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

    /** The frame from the knuckles' way and the back of the hand's; false if they are not two ways. */
    static boolean frame(double[] f, double[] u) {
        double fl = Math.sqrt(f[0] * f[0] + f[1] * f[1] + f[2] * f[2]);
        if (fl < 1.0E-9) {
            return false;
        }
        F[0] = f[0] / fl;
        F[1] = f[1] / fl;
        F[2] = f[2] / fl;
        double d = u[0] * F[0] + u[1] * F[1] + u[2] * F[2];
        U[0] = u[0] - F[0] * d;
        U[1] = u[1] - F[1] * d;
        U[2] = u[2] - F[2] * d;
        double ul = Math.sqrt(U[0] * U[0] + U[1] * U[1] + U[2] * U[2]);
        if (ul < 1.0E-6) {
            double[] t = Math.abs(F[1]) < 0.9 ? new double[] {0, 1, 0} : new double[] {1, 0, 0};
            d = t[0] * F[0] + t[1] * F[1] + t[2] * F[2];
            U[0] = t[0] - F[0] * d;
            U[1] = t[1] - F[1] * d;
            U[2] = t[2] - F[2] * d;
            ul = Math.sqrt(U[0] * U[0] + U[1] * U[1] + U[2] * U[2]);
        }
        U[0] /= ul;
        U[1] /= ul;
        U[2] /= ul;
        // a right hand: the thumb on the left of knuckles-forward, back-of-the-hand-up
        S[0] = -(F[1] * U[2] - F[2] * U[1]);
        S[1] = -(F[2] * U[0] - F[0] * U[2]);
        S[2] = -(F[0] * U[1] - F[1] * U[0]);
        return true;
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
        double k = (FRONT - along) / (FRONT - REAR) + 0.07 * FireMesh.noise(along * 2.3, up * 2.3 + 3.1, side * 2.3, 41);
        // how far into the coat the corner is (1 and more: coated), its edge a narrow blend
        double in = (coat * 1.12 - k) / 0.025;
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
        if (in >= 1.0 || coat >= 1.0) {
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

    // ------------------------------------------------------------------------------------------------------ the arm

    static final int AROUND = 20;
    /** How much of the arm the coat climbs, from the wrist (the forearm, flaring into the fist, and on past the elbow). */
    static final double CLIMB = 0.8;
    static final double[] RING_A = new double[AROUND * 3];
    static final double[] RING_B = new double[AROUND * 3];
    static final double[] NORM_A = new double[AROUND * 3];
    static final double[] NORM_B = new double[AROUND * 3];

    /**
     * The stretched rubber arm from the shoulder ({@code sx}, {@code sy}, {@code sz}, relative to the eye), in the upright plane of the
     * facing ({@code fx}, {@code fz}): leaving the shoulder at angle {@code start} (from straight up toward the facing) and turning
     * evenly by {@code turn} over its {@code len} into the wrist (bajrang/BajrangClock.arc: straight, or arched up and over). An arm's
     * width at the shoulder swelling toward the ballooned fist's wrist ({@code wrist}: its radius there), cel-banded; the coat climbs the
     * forearm from the wrist once the fist is coated ({@code coat} past 0.8), its edge in the Ryou's colour ({@code rim}, or 0).
     */
    public static void arm(FireMesh.Sink sink, double sx, double sy, double sz, double fx, double fz, double start, double turn, double len,
                           double wrist, double coat, int rim) {
        if (len < 0.05) {
            return;
        }
        double[] at = new double[3];
        double shoulder = 0.13;
        double climb = Math.max(0.0, Math.min(1.0, (coat - 0.8) / 0.2)) * CLIMB;
        int along = Math.max(8, Math.min(48, (int) Math.max(len / 0.6, Math.abs(turn) * 12.0)));
        double[] prev = RING_A;
        double[] prevN = NORM_A;
        double[] cur = RING_B;
        double[] curN = NORM_B;
        for (int j = 0; j <= along; j++) {
            double t = j / (double) along;
            // the swell toward the fist: an arm's width along most of the arm, flaring into the wrist over its last two and a half
            // wrist radii (at most most of the arm), a funnel of rubber
            double funnel = Math.max(1.0E-3, Math.min(2.5 * wrist, 0.85 * len));
            double near = Math.max(0.0, 1.0 - (1.0 - t) * len / funnel);
            double flare = near * near;
            double r = shoulder + (Math.max(shoulder, wrist) - shoulder) * flare;
            BajrangClock.arc(start, turn, len, t, at);
            double px = sx + fx * at[0];
            double py = sy + at[1];
            double pz = sz + fz * at[0];
            // the arm's way here, and the ring round it: square to it in the upright plane, and across it (one way round throughout,
            // so the rings follow the arch without twisting)
            double sn = Math.sin(at[2]);
            double cs = Math.cos(at[2]);
            double ux = fx * sn;
            double uy = cs;
            double uz = fz * sn;
            // the radius's change along the arm tilts the faces' way back toward the shoulder
            double slope = 2.0 * near * (Math.max(shoulder, wrist) - shoulder) / funnel;
            for (int i = 0; i < AROUND; i++) {
                double a = i * Math.PI * 2.0 / AROUND;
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
                double tm = (j - 0.5) / along;
                boolean coated = climb > 0.0 && 1.0 - tm < climb;
                boolean edge = !coated && climb > 0.0 && climb < CLIMB && 1.0 - tm < climb + 0.04;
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
                    // each corner lit by its own ring's way, so the tube shades smoothly round
                    C[0] = armColour(prevN, i, Q[0], Q[1], Q[2], coated, edge, rim);
                    C[1] = armColour(prevN, i2, Q[3], Q[4], Q[5], coated, edge, rim);
                    C[2] = armColour(curN, i2, Q[6], Q[7], Q[8], coated, edge, rim);
                    C[3] = armColour(curN, i, Q[9], Q[10], Q[11], coated, edge, rim);
                    sink.quad(Q, C);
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

    /** One corner of the arm: its ring's way {@code k} in {@code normals}, its place relative to the eye, coated, at the coat's edge. */
    static int armColour(double[] normals, int k, double mx, double my, double mz, boolean coated, boolean edge, int rim) {
        double nx = normals[k * 3];
        double ny = normals[k * 3 + 1];
        double nz = normals[k * 3 + 2];
        double el = Math.sqrt(mx * mx + my * my + mz * mz);
        double facing = el < 1.0E-6 ? 1.0 : Math.abs(nx * mx + ny * my + nz * mz) / el;
        double light = cel(nx * lx + ny * ly + nz * lz);
        int col;
        if (coated) {
            col = ramp(STEEL, light);
            if (rim != 0) {
                col = FireMesh.mix(col, rim, 0.9 * smoothstep(0.34, 0.08, facing));
            }
        } else if (edge) {
            col = rim != 0 ? FireMesh.mix(STEEL[1], rim, 0.75) : FireMesh.mix(ramp(SKIN, light), STEEL[2], 0.65);
        } else {
            col = FireMesh.mix(ramp(SKIN, light), CONTOUR, 0.6 * smoothstep(0.32, 0.04, facing));
        }
        return 0xFF000000 | col;
    }
}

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
package com.hexhaki.piece.gura;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * What the Gura Gura no Mi breaks: the air, which shatters as a pane of thick glass does (every piece of it a facet that catches the light on
 * its own, hair-thin cracks running on past it, then all of it flung out along the blow), and the ground, which heaves up in tilted slabs of
 * its own colours, throws its rubble and lies down again. Also the Splitter's blade, a crescent of that same broken air. Pure art into
 * {@link FireMesh.Sink}, the camera at the origin; {@link GuraArt} keeps the bubble, the shock, the rift, the water and the wave of the
 * ultimate.
 */
public final class QuakeArt {
    static final int WHITE = 0xFFFFFF;
    static final int PALE = 0xE4F7FF;
    static final int BLUE = 0x9FDCF5;
    static final int DEEP = 0x5FB4DC;
    private static final double TURN = Math.PI * 2.0;
    private static final double[] B = new double[6];

    private QuakeArt() {
    }

    private static double clamp(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }

    private static double rand(int seed, int i) {
        return FireMesh.rand(seed, i);
    }

    /** Out fast, a little past where it ends, and back to it. */
    private static double pop(double t) {
        double u = clamp(t) - 1.0;
        return 1.0 + 2.4 * u * u * u + 1.4 * u * u;
    }

    private static double smooth(double v) {
        double t = clamp(v);
        return t * t * (3.0 - 2.0 * t);
    }

    /** A line from A to B turned to the eye, {@code wa} across at A and {@code wb} at B, its colours {@code ca} and {@code cb}. */
    private static void hair(FireMesh.Sink sink, double ax, double ay, double az, double bx, double by, double bz, double wa, double wb, int ca, int cb) {
        double dx = bx - ax;
        double dy = by - ay;
        double dz = bz - az;
        double mx = (ax + bx) * 0.5;
        double my = (ay + by) * 0.5;
        double mz = (az + bz) * 0.5;
        double sx = dy * mz - dz * my;
        double sy = dz * mx - dx * mz;
        double sz = dx * my - dy * mx;
        double l = Math.sqrt(sx * sx + sy * sy + sz * sz);
        if (l < 1.0E-9) {
            return;
        }
        // never thinner than a line the eye can follow, so a far one does not flicker
        double least = 0.0011 * Math.sqrt(mx * mx + my * my + mz * mz);
        double a = Math.max(wa, wa > 0.0 ? least : 0.0) * 0.5 / l;
        double b = Math.max(wb, wb > 0.0 ? least : 0.0) * 0.5 / l;
        FireMesh.quad(sink, ax - sx * a, ay - sy * a, az - sz * a, ca, bx - sx * b, by - sy * b, bz - sz * b, cb, bx + sx * b, by + sy * b, bz + sz * b,
            cb, ax + sx * a, ay + sy * a, az + sz * a, ca);
    }

    // ------------------------------------------------------------------------------------------------------ the air, broken like glass

    /** Its cracks run out over this, it hangs broken until that, and the last of its pieces is gone by the third (ticks). */
    public static final double GLASS_GROW = GuraArt.CRACK_GROW;
    public static final double GLASS_HOLD = GuraArt.CRACK_HOLD;
    public static final double GLASS_LIFE = GuraArt.CRACK_LIFE;
    static final int SPOKES = 13;
    static final double[] BANDS = {0.05, 0.17, 0.36, 0.64, 1.0};
    static final int RUNNERS = 6;
    /** One pane's corners: [spoke][band] in the plane (across, up), a share of the radius, and how far along the crack has to be. */
    private static final double[] U = new double[SPOKES * BANDS.length];
    private static final double[] V = new double[SPOKES * BANDS.length];
    private static final double[] LONG = new double[SPOKES];
    private static final double[] GROWN = new double[SPOKES];

    private static void web(int seed, double age) {
        for (int i = 0; i < SPOKES; i++) {
            double a = TURN * (i + 0.62 * (rand(seed, i) - 0.5)) / SPOKES;
            LONG[i] = 0.58 + 0.42 * rand(seed, 20 + i);
            for (int k = 0; k < BANDS.length; k++) {
                double bent = a + (k == 0 ? 0.0 : 0.2 * (rand(seed, 40 + i * 5 + k) - 0.5));
                double r = BANDS[k] * LONG[i] * (0.86 + 0.28 * rand(seed, 120 + i * 5 + k));
                U[i * BANDS.length + k] = Math.cos(bent) * r;
                V[i * BANDS.length + k] = Math.sin(bent) * r;
            }
            // each crack sets off on its own and runs in little jumps, a pause between each, as glass gives
            double start = 2.5 * rand(seed, 200 + i);
            double t = clamp((age - start) / (GLASS_GROW - 2.5 - 2.0 * rand(seed, 220 + i))) * 6.0;
            double hop = Math.floor(t);
            GROWN[i] = Math.min(1.0, (hop + smooth((t - hop) * 3.0)) / 6.0);
        }
    }

    private static final double[] Q = new double[12];

    /**
     * The air broken at ({@code x}, {@code y}, {@code z}) in the plane square to ({@code nx}, {@code ny}, {@code nz}) (unit: the way it was
     * struck), {@code radius} across, {@code age} ticks old: a flash; the cracks jumping out from the heart, the panes between them slipping
     * out of true as the cracks pass so each catches the light its own way; a glare passing over it once; from {@link #GLASS_HOLD} every pane
     * comes away at once, flung on along the blow, turning and falling.
     */
    public static void glass(FireMesh.Sink sink, double x, double y, double z, double nx, double ny, double nz, double radius, double age, int seed) {
        if (age < 0.0 || age > GLASS_LIFE || radius < 0.05) {
            return;
        }
        FireMesh.basis(nx, ny, nz, B);
        web(seed, age);
        double u = age - GLASS_HOLD;
        if (age < 7.0) {
            double f = clamp(1.0 - age / 7.0);
            double hot = clamp(1.0 - age / 3.5);
            double out = 1.0 - (1.0 - age / 7.0) * (1.0 - age / 7.0);
            FireMesh.shell(sink, x, y, z, radius * (0.2 + 0.25 * out), WHITE, 0.95 * hot, 0.2 * hot);
            FireMesh.shell(sink, x, y, z, radius * (0.35 + 1.0 * out), PALE, 0.0, 0.5 * f * f);
            FireMesh.ring(sink, x, y, z, nx, ny, nz, radius * (0.3 + 1.3 * out), radius * 0.09, radius * 0.05, WHITE, 0.8 * f);
        }
        if (u > 0.0 && u < 5.0) {
            double f = 1.0 - u / 5.0;
            FireMesh.shell(sink, x, y, z, radius * (0.5 + 0.16 * u), PALE, 0.22 * f, 0.4 * f);
        }
        panes(sink, x, y, z, nx, ny, nz, radius, age, u, seed);
        double shows = u <= 0.0 ? 1.0 : clamp(1.0 - u / 4.0);
        if (shows > 0.0) {
            cracks(sink, x, y, z, nx, ny, nz, radius * (1.0 + 0.05 * Math.max(0.0, u)), shows, age, seed);
        }
    }

    /** The point ({@code a}, {@code b}) of the plane through the origin, {@code out} along the normal. */
    private static void place(double a, double b, double out, double nx, double ny, double nz, int k) {
        Q[k * 3] = B[0] * a + B[3] * b + nx * out;
        Q[k * 3 + 1] = B[1] * a + B[4] * b + ny * out;
        Q[k * 3 + 2] = B[2] * a + B[5] * b + nz * out;
    }

    private static void panes(FireMesh.Sink sink, double x, double y, double z, double nx, double ny, double nz, double radius, double age, double u, int seed) {
        int w = BANDS.length;
        double glare = -1.5 + (age - 11.0) * 0.24;
        for (int i = 0; i < SPOKES; i++) {
            int n = (i + 1) % SPOKES;
            double grown = Math.min(GROWN[i], GROWN[n]);
            for (int k = 0; k < w - 1; k++) {
                int id = seed * 31 + i * 7 + k;
                double shown = clamp((grown - BANDS[k]) / Math.max(0.05, BANDS[k + 1] - BANDS[k]));
                if (shown <= 0.0 || k == w - 2 && rand(id, 1) < 0.16) {
                    continue; // not cracked yet, or a gap in its ragged edge
                }
                int[] corner = {i * w + k, n * w + k, n * w + k + 1, i * w + k + 1};
                double cu = 0.0;
                double cv = 0.0;
                for (int c : corner) {
                    cu += U[c] * 0.25;
                    cv += V[c] * 0.25;
                }
                double slip = radius * 0.05 * shown;
                double light = rand(id, 2);
                double at = cu * 0.8 + cv * 0.6;
                double shine = clamp(1.0 - Math.abs(at - glare) / 0.3);
                double alpha = (light > 0.72 ? 0.5 : light > 0.38 ? 0.27 : 0.14) + 0.42 * shine;
                double px = 0.0;
                double py = 0.0;
                double pz = 0.0;
                double turn = 0.0;
                double size = 0.965;
                if (u > 0.0) {
                    double lasts = (GLASS_LIFE - GLASS_HOLD) * (0.62 + 0.38 * rand(id, 3));
                    if (u >= lasts) {
                        continue;
                    }
                    double drag = 1.0 - Math.exp(-0.16 * u);
                    double on = radius * (0.5 + 1.5 * rand(id, 4)) * drag;
                    double off = radius * (0.25 + 0.9 * rand(id, 5)) * drag / Math.max(0.15, Math.hypot(cu, cv));
                    px = (B[0] * cu + B[3] * cv) * off + nx * on;
                    py = (B[1] * cu + B[4] * cv) * off + ny * on - 0.012 * u * u * (0.7 + 0.6 * rand(id, 6));
                    pz = (B[2] * cu + B[5] * cv) * off + nz * on;
                    turn = u * (0.16 + 0.34 * rand(id, 7)) * (rand(id, 8) < 0.5 ? -1.0 : 1.0);
                    size *= clamp((lasts - u) / (lasts * 0.45));
                    // turning, it flashes whenever it faces the light
                    double flash = Math.sin(turn * 2.0 + light * 6.0);
                    alpha = Math.max(0.3 * clamp(1.0 - u / 4.0) + 0.3, 0.8 * flash * flash);
                }
                double cos = Math.cos(turn);
                double sin = Math.sin(turn);
                for (int c = 0; c < 4; c++) {
                    double du = (U[corner[c]] - cu) * radius * size;
                    double dv = (V[corner[c]] - cv) * radius * size;
                    // turned about the pane's own longer way, so it shows its edge and then its face
                    double lean = slip * (rand(id, 10 + c) - 0.5) * 2.0;
                    place(cu * radius + du * cos, cv * radius + dv, lean + du * sin, nx, ny, nz, c);
                    Q[c * 3] += x + px;
                    Q[c * 3 + 1] += y + py;
                    Q[c * 3 + 2] += z + pz;
                }
                int lit = FireMesh.argb(Math.min(0.95, alpha * 1.25), light > 0.38 ? WHITE : PALE);
                int dim = FireMesh.argb(alpha * 0.55, light > 0.5 ? BLUE : DEEP);
                // two facets, one in the light: a pane, not a patch of fog
                FireMesh.quad(sink, Q[0], Q[1], Q[2], lit, Q[3], Q[4], Q[5], lit, Q[6], Q[7], Q[8], lit, Q[6], Q[7], Q[8], lit);
                FireMesh.quad(sink, Q[0], Q[1], Q[2], dim, Q[6], Q[7], Q[8], dim, Q[9], Q[10], Q[11], dim, Q[9], Q[10], Q[11], dim);
                if (u > 0.0) {
                    double edge = clamp(size * 1.4);
                    int rim = FireMesh.argb(0.85 * edge, WHITE);
                    hair(sink, Q[0], Q[1], Q[2], Q[9], Q[10], Q[11], radius * 0.012, radius * 0.012, rim, rim);
                }
            }
        }
    }

    /** The cracks themselves: hair-thin, white, a little wider at the heart; some run on past the panes, forking, to nothing. */
    private static void cracks(FireMesh.Sink sink, double x, double y, double z, double nx, double ny, double nz, double radius, double shows, double age, int seed) {
        int w = BANDS.length;
        double thick = Math.max(0.012, radius * 0.017);
        for (int i = 0; i < SPOKES; i++) {
            int n = (i + 1) % SPOKES;
            double fromU = 0.0;
            double fromV = 0.0;
            double was = 0.0;
            for (int k = 0; k < w; k++) {
                double t = clamp((GROWN[i] - was) / (BANDS[k] - was));
                if (t <= 0.0) {
                    break;
                }
                double toU = fromU + (U[i * w + k] - fromU) * t;
                double toV = fromV + (V[i * w + k] - fromV) * t;
                line(sink, x, y, z, nx, ny, nz, radius, fromU, fromV, toU, toV, thick * (1.0 - 0.72 * was), thick * (1.0 - 0.72 * BANDS[k]),
                    shows * (1.0 - 0.25 * was), true);
                fromU = U[i * w + k];
                fromV = V[i * w + k];
                was = BANDS[k];
            }
            for (int k = 1; k < w - 1; k++) {
                double closed = clamp((Math.min(GROWN[i], GROWN[n]) - BANDS[k]) / 0.12);
                if (closed > 0.0 && rand(seed, 300 + i * 5 + k) > 0.2) {
                    double au = U[i * w + k];
                    double av = V[i * w + k];
                    line(sink, x, y, z, nx, ny, nz, radius, au, av, au + (U[n * w + k] - au) * closed, av + (V[n * w + k] - av) * closed, thick * 0.55, thick * 0.4,
                        shows * 0.85, false);
                }
            }
        }
        for (int r = 0; r < RUNNERS; r++) {
            int i = (int) (SPOKES * (r + 0.8 * rand(seed, 400 + r)) / RUNNERS) % SPOKES;
            double grown = clamp((age - 5.0 - 3.0 * rand(seed, 410 + r)) / 6.0);
            if (grown <= 0.0) {
                continue;
            }
            double pu = U[i * w + w - 1];
            double pv = V[i * w + w - 1];
            double a = Math.atan2(pv, pu);
            double step = (0.12 + 0.09 * rand(seed, 420 + r));
            for (int s = 0; s < 4; s++) {
                double t = clamp(grown * 4.0 - s);
                if (t <= 0.0) {
                    break;
                }
                a += 0.75 * (rand(seed, 430 + r * 9 + s) - 0.5);
                double qu = pu + Math.cos(a) * step * t;
                double qv = pv + Math.sin(a) * step * t;
                double wide = thick * 0.34;
                line(sink, x, y, z, nx, ny, nz, radius, pu, pv, qu, qv, wide * (1.0 - 0.22 * s), wide * (0.78 - 0.24 * s), shows * (0.95 - 0.17 * s), false);
                if (s == 1 && t >= 1.0) {
                    double fork = a + (rand(seed, 480 + r) < 0.5 ? 0.8 : -0.8);
                    line(sink, x, y, z, nx, ny, nz, radius, qu, qv, qu + Math.cos(fork) * step * 0.8 * grown, qv + Math.sin(fork) * step * 0.8 * grown, wide * 0.6, 0.0,
                        shows * 0.7, false);
                }
                pu = qu;
                pv = qv;
            }
        }
    }

    private static void line(FireMesh.Sink sink, double x, double y, double z, double nx, double ny, double nz, double radius, double au, double av, double bu,
                             double bv, double wa, double wb, double alpha, boolean lit) {
        place(au * radius, av * radius, 0.0, nx, ny, nz, 0);
        place(bu * radius, bv * radius, 0.0, nx, ny, nz, 1);
        double ax = x + Q[0];
        double ay = y + Q[1];
        double az = z + Q[2];
        double bx = x + Q[3];
        double by = y + Q[4];
        double bz = z + Q[5];
        if (lit) {
            int glow = FireMesh.argb(0.24 * alpha, BLUE);
            hair(sink, ax, ay, az, bx, by, bz, wa * 3.4, wb * 3.4, glow, glow);
        }
        int core = FireMesh.argb(alpha, WHITE);
        hair(sink, ax, ay, az, bx, by, bz, wa, wb, core, core);
    }

    /** A piece of broken air {@code size} across at ({@code x}, {@code y}, {@code z}), turned by {@code spin}: four corners, two facets. */
    static void piece(FireMesh.Sink sink, double x, double y, double z, double size, double spin, double alpha, int seed) {
        if (size < 0.02 || alpha < 0.01) {
            return;
        }
        double yaw = rand(seed, 1) * TURN + spin * 0.6;
        double tip = rand(seed, 2) * TURN + spin;
        double cy = Math.cos(yaw);
        double sy = Math.sin(yaw);
        double ct = Math.cos(tip);
        double st = Math.sin(tip);
        for (int k = 0; k < 4; k++) {
            double a = TURN * (k + 0.5 * rand(seed, 3 + k)) / 4.0;
            double r = size * (0.32 + 0.3 * rand(seed, 7 + k));
            double p = Math.cos(a) * r;
            double q = Math.sin(a) * r;
            Q[k * 3] = x + p * cy - q * ct * sy;
            Q[k * 3 + 1] = y + q * st;
            Q[k * 3 + 2] = z + p * sy + q * ct * cy;
        }
        double facing = Math.abs(Math.sin(spin * 1.7 + rand(seed, 12) * 6.0));
        int lit = FireMesh.argb(alpha * (0.45 + 0.55 * facing), WHITE);
        int dim = FireMesh.argb(alpha * 0.45, BLUE);
        FireMesh.quad(sink, Q[0], Q[1], Q[2], lit, Q[3], Q[4], Q[5], lit, Q[6], Q[7], Q[8], lit, Q[6], Q[7], Q[8], lit);
        FireMesh.quad(sink, Q[0], Q[1], Q[2], dim, Q[6], Q[7], Q[8], dim, Q[9], Q[10], Q[11], dim, Q[9], Q[10], Q[11], dim);
    }

    // ------------------------------------------------------------------------------------------------------ the ground, heaved up

    /** How many slabs a blow heaves up, how many the island's tilt does, and how many lie round whoever holds it. */
    public static final int BLOW_SLABS = 20;
    public static final int WAVE_SLABS = 64;
    public static final int HELD_SLABS = 22;
    static final int INNER = 8;
    /** A landing heaves up only the inner ring of them. */
    public static final int LAND_SLABS = INNER;
    /** How long a blow's slabs stand, how long they take to lie down again, and all of it (ticks). */
    static final double STANDS = 24.0;
    static final double LIES_DOWN = 12.0;
    public static final double BLOW_LIFE = 48.0;
    /** A colour for ground no one looked at. */
    static final int EARTH = 0x7A6A55;

    /** Where a blow's {@code k}th slab lies: {angle, its middle's distance, half its width, half its length} (blocks); two rings of them. */
    public static double[] blowSlab(int seed, int k, double radius) {
        boolean in = k < INNER;
        int n = in ? INNER : BLOW_SLABS - INNER;
        int i = in ? k : k - INNER;
        double a = TURN * (i + (in ? 0.0 : 0.5) + 0.5 * (rand(seed, 600 + k) - 0.5)) / n;
        double d = radius * (in ? 0.5 + 0.06 * rand(seed, 630 + k) : 0.78 + 0.14 * rand(seed, 630 + k));
        double wide = d * Math.PI / n * (0.62 + 0.28 * rand(seed, 660 + k));
        return new double[] {a, d, Math.min(1.5, wide), Math.min(1.3, radius * (in ? 0.13 : 0.09) * (0.8 + 0.5 * rand(seed, 690 + k)))};
    }

    /** Where the tilting island's {@code k}th slab lies, scattered over all of it, as {@link #blowSlab}. */
    public static double[] waveSlab(int seed, int k, double radius) {
        double a = k * 2.399963 + 0.5 * rand(seed, 600 + k);
        double d = 2.6 + (radius * 0.94 - 2.6) * Math.sqrt((k + rand(seed, 630 + k)) / WAVE_SLABS);
        double size = (0.75 + 0.95 * rand(seed, 660 + k)) * (0.75 + 0.45 * d / radius);
        return new double[] {a, d, size, size * (0.65 + 0.35 * rand(seed, 690 + k))};
    }

    /** Where the {@code k}th slab round whoever holds the island lies, as {@link #blowSlab}: close round them, then farther out. */
    public static double[] heldSlab(int seed, int k, double radius) {
        double a = k * 2.399963 + 0.4 * rand(seed, 600 + k);
        double d = 1.9 + Math.min(9.0, radius * 0.4) * Math.sqrt((k + 0.5 * rand(seed, 630 + k)) / HELD_SLABS);
        double size = 0.5 + 0.55 * rand(seed, 660 + k);
        return new double[] {a, d, size, size * (0.7 + 0.3 * rand(seed, 690 + k))};
    }

    private static int shade(int rgb, double k) {
        return 0xFF000000 | (int) Math.min(255.0, (rgb >> 16 & 255) * k) << 16 | (int) Math.min(255.0, (rgb >> 8 & 255) * k) << 8
            | (int) Math.min(255.0, (rgb & 255) * k);
    }

    private static final double[] S = new double[24];

    /**
     * One slab of ground, its inner edge {@code d - len} out along {@code a} from ({@code x}, {@code z}), hinged up there by {@code tilt}
     * radians so its outer edge stands off the ground ({@code y}), sunk {@code sunk} into it, {@code thick} deep: {@code top} its face's
     * colour, {@code side} what it is made of underneath.
     */
    public static void slab(FireMesh.Sink sink, double x, double y, double z, double a, double d, double half, double len, double tilt, double sunk, double thick,
                     int top, int side, int seed) {
        double rx = Math.cos(a);
        double rz = Math.sin(a);
        double ct = Math.cos(tilt);
        double st = Math.sin(tilt);
        for (int k = 0; k < 8; k++) {
            boolean outer = (k & 1) == 1;
            double t = ((k & 2) == 0 ? -1.0 : 1.0) * half * (outer ? 0.85 + 0.3 * rand(seed, 1 + k % 4) : 0.6 + 0.25 * rand(seed, 1 + k % 4));
            double s = outer ? len * (1.8 + 0.4 * rand(seed, 5 + k % 4)) : 0.0;
            double deep = (k & 4) == 0 ? 0.0 : thick * (0.8 + 0.4 * rand(seed, 9 + k));
            double out = d - len + s * ct + deep * st;
            S[k * 3] = x + rx * out - rz * t;
            S[k * 3 + 1] = y - sunk + s * st - deep * ct;
            S[k * 3 + 2] = z + rz * out + rx * t;
        }
        // its face, lit the more it lies open to the sky; its broken edge and its two sides
        face(sink, 0, 1, 3, 2, shade(top, 0.8 + 0.3 * ct));
        face(sink, 1, 3, 7, 5, shade(side, 0.72 + 0.1 * rx));
        face(sink, 0, 1, 5, 4, shade(side, 0.6 - 0.08 * rz));
        face(sink, 2, 3, 7, 6, shade(side, 0.6 + 0.08 * rz));
    }

    private static void face(FireMesh.Sink sink, int a, int b, int c, int d, int rgb) {
        FireMesh.quad(sink, S[a * 3], S[a * 3 + 1], S[a * 3 + 2], rgb, S[b * 3], S[b * 3 + 1], S[b * 3 + 2], rgb, S[c * 3], S[c * 3 + 1], S[c * 3 + 2], rgb,
            S[d * 3], S[d * 3 + 1], S[d * 3 + 2], rgb);
    }

    private static double height(double[] heights, int k) {
        return heights == null ? 0.0 : k < heights.length ? heights[k] : Double.NaN;
    }

    private static int colour(int[] ground, int k) {
        return ground == null || ground.length == 0 ? EARTH : ground[k % ground.length];
    }

    /**
     * The ground struck at ({@code x}, {@code y}, {@code z}): a ring of shock over it, its slabs thrown up all round the blow as the shock
     * passes under them, rubble on arcs, a bank of dust rolling out low; then the slabs lie down again. {@code strength} 0 to 1;
     * {@code heights} the ground's height under each slab (off {@code y}; not a number: none there; null: level), {@code ground} the
     * colours there, two a slab: what lies on top and what lies under it.
     */
    public static void blow(FireMesh.Sink sink, double x, double y, double z, double radius, double strength, double age, int seed, double[] heights, int[] ground) {
        if (age < 0.0 || age > BLOW_LIFE) {
            return;
        }
        double pw = 0.35 + 0.65 * clamp(strength);
        double u = clamp(age / 9.0);
        if (u < 1.0) {
            double out = radius * 1.25 * (1.0 - (1.0 - u) * (1.0 - u));
            FireMesh.ring(sink, x, y + 0.25, z, 0, 1, 0, 0.5 + out, 0.35 + radius * 0.08, 0.3 + 0.12 * radius, WHITE, 0.75 * (1.0 - u) * pw);
            FireMesh.shell(sink, x, y + 0.2, z, 0.5 + radius * 0.4 * u, WHITE, 0.7 * clamp(1.0 - age / 4.0) * pw, 0.35 * (1.0 - u));
        }
        double steep = 0.34 + 0.4 * pw;
        for (int k = 0; k < BLOW_SLABS; k++) {
            double h = height(heights, k);
            if (Double.isNaN(h)) {
                continue;
            }
            double[] p = blowSlab(seed, k, radius);
            double since = age - p[1] / 2.4 - 0.8 * rand(seed, 700 + k);
            double stands = STANDS + 5.0 * rand(seed, 720 + k);
            if (since <= 0.0 || since >= stands + LIES_DOWN) {
                continue;
            }
            double up = since < stands ? pop(since / 4.0) : 1.0 - smooth((since - stands) / LIES_DOWN);
            double tilt = steep * (0.7 + 0.6 * rand(seed, 740 + k)) * (k < INNER ? 1.15 : 0.8) * up;
            slab(sink, x, y + h, z, p[0], p[1], p[2], p[3], tilt, 0.05 + 0.3 * (1.0 - clamp(up)), 0.45 + 0.25 * rand(seed, 760 + k), colour(ground, k * 2),
                colour(ground, k * 2 + 1), seed + k * 17);
        }
        rubble(sink, x, y, z, radius, pw, age, 8 + (int) Math.round(10.0 * pw), seed, ground);
        dust(sink, x, y, z, radius * 1.3, 0.8 + 0.26 * radius, 0.6 + 0.3 * pw, age, 26.0, seed, light(ground));
    }

    /** Rubble thrown out of a blow on arcs: it lands, hops once, lies there and crumbles away. */
    static void rubble(FireMesh.Sink sink, double x, double y, double z, double radius, double pw, double age, int count, int seed, int[] ground) {
        double gone = clamp((BLOW_LIFE - 6.0 - age) / 12.0);
        if (gone <= 0.0) {
            return;
        }
        for (int k = 0; k < count; k++) {
            int s = seed * 13 + 800 + k;
            double a = k * 2.399963 + rand(s, 1);
            double up = (0.28 + 0.34 * rand(s, 2)) * (0.6 + 0.5 * pw);
            double along = radius * (0.022 + 0.045 * rand(s, 3));
            double flight = up / 0.033;
            double t = Math.min(age, flight);
            double h = up * t - 0.033 * t * t;
            double d = 0.4 + along * t;
            if (age > flight) {
                double hop = Math.min(age - flight, 7.0);
                h = Math.max(0.0, 0.1 * hop - 0.0143 * hop * hop);
                d += along * 0.4 * hop;
                t += hop;
            }
            double size = (0.14 + 0.3 * rand(s, 4) * rand(s, 5)) * (0.7 + 0.5 * pw) * gone;
            FireMesh.shard(sink, x + Math.cos(a) * d, y + h + size * 0.3, z + Math.sin(a) * d, size, t * (0.25 + 0.2 * rand(s, 6)), s, colour(ground, k), 1.0);
        }
    }

    static final int DUST_LIGHT = 0xF0E6CF;
    static final int DUST_MID = 0xDCCFB2;
    static final int DUST_SHADE = 0xA8987B;
    static final int VEIL = 36;

    /**
     * How light it is where the ground's colours were taken (0 to 1): the top byte of any of them (client/fx/GroundTone), 1 when they carry
     * none. The dust of that ground stands in the same light as its slabs.
     */
    public static double light(int[] ground) {
        if (ground != null) {
            for (int c : ground) {
                if (c >>> 24 != 0) {
                    return (c >>> 24) / 255.0;
                }
            }
        }
        return 1.0;
    }

    /** Dust driven out of a blow to {@code reach}, veil after veil, each lower and slower than the one before it, settling over {@code life} ticks. */
    public static void dust(FireMesh.Sink sink, double x, double y, double z, double reach, double tall, double alpha, double age, double life, int seed) {
        dust(sink, x, y, z, reach, tall, alpha, age, life, seed, 1.0);
    }

    /** As above, in {@code light} (0 to 1). */
    public static void dust(FireMesh.Sink sink, double x, double y, double z, double reach, double tall, double alpha, double age, double life, int seed, double light) {
        for (int k = 0; k < 4; k++) {
            double t = clamp((age - 0.8 * k) / (life - 2.0 * k));
            if (t <= 0.0 || t >= 1.0) {
                continue;
            }
            double out = reach * (1.0 - 0.23 * k) * (1.0 - Math.pow(1.0 - t, 2.8));
            double high = tall * (1.0 - 0.14 * k) * Math.min(1.0, 0.35 + 4.0 * t) * (1.0 - 0.45 * t);
            veil(sink, x, y, z, 0.6 + out, high, alpha * Math.pow(1.0 - t, 0.8), age + 7.0 * k, seed + 3 * k, 0.0, TURN, light);
        }
    }

    /**
     * A veil of dust standing on the ground round ({@code x}, {@code y}, {@code z}) at {@code out} blocks, {@code tall} high: ragged and
     * rolling along its top, thick at its foot and clear above.
     */
    static void veil(FireMesh.Sink sink, double x, double y, double z, double out, double tall, double alpha, double time, int seed) {
        veil(sink, x, y, z, out, tall, alpha, time, seed, 0.0, TURN, 1.0);
    }

    /** As above, only from {@code from} on over {@code sweep} radians; a part of a ring thins out to its ends. */
    static void veil(FireMesh.Sink sink, double x, double y, double z, double out, double tall, double alpha, double time, int seed, double from, double sweep) {
        veil(sink, x, y, z, out, tall, alpha, time, seed, from, sweep, 1.0);
    }

    /** As above, in {@code light} (0 to 1). */
    static void veil(FireMesh.Sink sink, double x, double y, double z, double out, double tall, double alpha, double time, int seed, double from, double sweep,
                     double light) {
        if (alpha < 0.01 || out < 0.6) {
            return;
        }
        int n = sweep >= TURN ? VEIL : (int) Math.max(8, VEIL * sweep / TURN * 1.6);
        int clear = FireMesh.argb(0.0, shade(DUST_LIGHT, light));
        int low = shade(DUST_SHADE, light);
        int middle = shade(DUST_MID, light);
        for (int i = 0; i < n; i++) {
            double a = from + sweep * i / n;
            double b = from + sweep * (i + 1) / n;
            double here = sweep >= TURN ? alpha : alpha * Math.min(1.0, 4.0 * i / n * (1.0 - (double) i / n));
            double there = sweep >= TURN ? alpha : alpha * Math.min(1.0, 4.0 * (i + 1.0) / n * (1.0 - (i + 1.0) / n));
            int foot = FireMesh.argb(here * 0.55, low);
            int body = FireMesh.argb(here, middle);
            int foot2 = FireMesh.argb(there * 0.55, low);
            int body2 = FireMesh.argb(there, middle);
            double ha = tall * ragged(a, time, seed);
            double hb = tall * ragged(b, time, seed);
            double ax = Math.cos(a);
            double az = Math.sin(a);
            double bx = Math.cos(b);
            double bz = Math.sin(b);
            double mid = out + 0.18 * tall;
            double top = out - 0.12 * tall;
            FireMesh.quad(sink, x + ax * out, y - 0.1, z + az * out, foot, x + ax * mid, y + ha * 0.34, z + az * mid, body, x + bx * mid, y + hb * 0.34, z + bz * mid,
                body2, x + bx * out, y - 0.1, z + bz * out, foot2);
            FireMesh.quad(sink, x + ax * mid, y + ha * 0.34, z + az * mid, body, x + ax * top, y + ha, z + az * top, clear, x + bx * top, y + hb, z + bz * top, clear,
                x + bx * mid, y + hb * 0.34, z + bz * mid, body2);
        }
    }

    private static double ragged(double a, double time, int seed) {
        return 0.62 + 0.24 * Math.sin(a * 5.0 + seed + time * 0.22) + 0.2 * Math.sin(a * 11.0 - seed * 1.7 - time * 0.31) + 0.12 * Math.sin(a * 17.0 + time * 0.4);
    }

    /** How long the landing's quake shows (ticks). */
    public static final double LAND_LIFE = 30.0;

    /** A landing's quake round the feet: the ground jumping up under them, a ring of shock, dust. {@code heights}, {@code ground} as {@link #blow}. */
    public static void land(FireMesh.Sink sink, double x, double y, double z, double radius, double age, int seed, double[] heights, int[] ground) {
        if (age < 0.0 || age > LAND_LIFE) {
            return;
        }
        double u = clamp(age / 8.0);
        if (u < 1.0) {
            FireMesh.ring(sink, x, y + 0.15, z, 0, 1, 0, 0.4 + radius * (1.0 - (1.0 - u) * (1.0 - u)), 0.4, 0.35, WHITE, 0.6 * (1.0 - u));
        }
        for (int k = 0; k < INNER; k++) {
            double h = height(heights, k);
            if (Double.isNaN(h)) {
                continue;
            }
            double[] p = blowSlab(seed, k, radius);
            double since = age - 0.5 - rand(seed, 700 + k);
            if (since > 0.0 && since < 24.0) {
                double up = since < 13.0 ? pop(since / 3.5) : 1.0 - smooth((since - 13.0) / 11.0);
                slab(sink, x, y + h, z, p[0], p[1], p[2] * 0.8, p[3], (0.26 + 0.2 * rand(seed, 740 + k)) * up, 0.05 + 0.25 * (1.0 - clamp(up)), 0.35,
                    colour(ground, k * 2), colour(ground, k * 2 + 1), seed + k * 17);
            }
        }
        dust(sink, x, y, z, radius * 1.2, 0.5 + 0.2 * radius, 0.75, age, 18.0, seed, light(ground));
    }

    // ------------------------------------------------------------------------------------------------------ the island held, and tilted

    /**
     * The island held, {@code held} ticks in, round the feet at ({@code x}, {@code y}, {@code z}): every {@code every} ticks the ground lurches,
     * its slabs kicked up all round, each lurch higher than the last, stones hopping off it, a pulse of shock going out and dust jumping.
     */
    public static void held(FireMesh.Sink sink, double x, double y, double z, double radius, double held, int every, int seed, double[] heights, int[] ground) {
        double since = held - 6.0;
        if (since < 0.0) {
            return;
        }
        double grip = clamp(held / 60.0);
        double beat = since % every;
        int lurch = (int) (since / every);
        double kick = Math.exp(-beat * 0.42) * Math.min(1.0, beat * 1.4);
        double pulse = beat / every;
        FireMesh.ring(sink, x, y + 0.15, z, 0, 1, 0, 0.8 + radius * 0.55 * (1.0 - (1.0 - pulse) * (1.0 - pulse)), 0.5, 0.25 + 0.3 * grip, WHITE,
            (0.25 + 0.3 * grip) * (1.0 - pulse));
        for (int k = 0; k < HELD_SLABS; k++) {
            double h = height(heights, k);
            if (Double.isNaN(h)) {
                continue;
            }
            double[] p = heldSlab(seed, k, radius);
            double far = clamp((p[1] - 1.9) / 9.0);
            double raised = clamp((since - 1.2 * p[1]) / 14.0);
            if (raised > 0.0) {
                double tilt = (0.12 + 0.3 * grip) * (1.0 - 0.45 * far) * raised + 0.3 * kick * (0.4 + 0.6 * grip) * (0.5 + 0.5 * rand(seed + lurch, 40 + k));
                slab(sink, x, y + h, z, p[0], p[1], p[2], p[3], tilt, 0.05 + 0.2 * (1.0 - raised), 0.4, colour(ground, k * 2), colour(ground, k * 2 + 1), seed + k * 17);
            }
            // stones hopping off the ground beside it at every lurch
            double leap = (0.25 + 0.75 * grip) * (0.5 + 0.7 * rand(seed + lurch * 7, 80 + k));
            double t = beat / (0.8 * every);
            double hop = t < 1.0 ? 4.0 * leap * t * (1.0 - t) : 0.0;
            double a = p[0] + 0.45;
            double d = p[1] + 0.5 * rand(seed, 90 + k);
            FireMesh.shard(sink, x + Math.cos(a) * d, y + h + 0.04 + hop, z + Math.sin(a) * d, 0.1 + 0.13 * rand(seed, 110 + k), held * 0.06 + (lurch * 0.9 + t), seed + k,
                colour(ground, k), 1.0);
        }
        double out = 1.0 - (1.0 - pulse) * (1.0 - pulse);
        veil(sink, x, y, z, 1.0 + (3.0 + 6.0 * grip) * out, 0.35 + 0.75 * grip, (0.45 + 0.3 * grip) * (1.0 - pulse), held, seed + lurch, 0.0, TURN, light(ground));
    }

    /**
     * The island tilted: the ground thrown up slab after slab as the wave passes under it from ({@code x}, {@code y}, {@code z}) out to
     * {@code radius} at {@code speed} blocks a tick, a bank of dust behind the front, a wall of shock on it.
     */
    public static void tilted(FireMesh.Sink sink, double x, double y, double z, double radius, double power, double speed, double age, int seed, double[] heights,
                              int[] ground) {
        double front = speed * age;
        double pw = 0.4 + 0.6 * clamp(power);
        double fades = clamp(1.0 - (front - radius * 0.7) / (radius * 0.5));
        if (fades > 0.0) {
            double at = Math.min(front, radius * 1.2);
            FireMesh.ring(sink, x, y + 0.4, z, 0, 1, 0, 0.6 + at, 0.8, 0.9 + 0.9 * pw, WHITE, 0.6 * fades * pw);
            FireMesh.ring(sink, x, y + 0.2, z, 0, 1, 0, 0.6 + at * 0.88, 1.5, 0.3, BLUE, 0.35 * fades * pw);
        }
        double fall = clamp(1.0 - age / (radius / speed + 14.0));
        double lags = Math.max(0.0, Math.min(front, radius * 1.05) - 1.2);
        veil(sink, x, y, z, lags, 1.4 + 2.6 * pw, 0.9 * pw * fall, age, seed, 0.0, TURN, light(ground));
        veil(sink, x, y, z, lags * 0.72, 1.0 + 1.8 * pw, 0.7 * pw * fall, age + 9.0, seed + 5, 0.0, TURN, light(ground));
        for (int k = 0; k < WAVE_SLABS; k++) {
            double h = height(heights, k);
            if (Double.isNaN(h)) {
                continue;
            }
            double[] p = waveSlab(seed, k, radius);
            double since = age - p[1] / speed;
            if (since <= 0.0) {
                continue;
            }
            double lasts = 9.0 + 6.0 * rand(seed, 720 + k);
            if (since < lasts + 9.0) {
                double up = since < lasts ? pop(since / 3.5) : 1.0 - smooth((since - lasts) / 9.0);
                // thrown right off the ground at first, then leaning on its edge
                double leap = pw * (0.4 + 0.8 * rand(seed, 730 + k)) * Math.max(0.0, Math.sin(Math.PI * Math.min(1.0, since / 7.0)));
                slab(sink, x, y + h + leap, z, p[0], p[1], p[2], p[3], (0.35 + 0.45 * rand(seed, 740 + k)) * pw * up, 0.05 + 0.3 * (1.0 - clamp(up)), 0.5,
                    colour(ground, k * 2), colour(ground, k * 2 + 1), seed + k * 17);
            }
        }
    }

    /** How long the island's tilt shows (ticks). */
    public static double tiltLife(double radius, double speed) {
        return radius / speed + 26.0;
    }

    // ------------------------------------------------------------------------------------------------------ the Splitter's blade

    /** How long the blade's pieces take to fall away once it has ended (ticks). */
    public static final double BLADE_ENDS = 12.0;
    static final int BLADE = 16;
    private static final double[] EDGE = new double[(BLADE + 1) * 12];

    /**
     * The Splitter's blade: a crescent of broken air standing upright on its line from ({@code x}, {@code y}, {@code z}) along ({@code dx},
     * {@code dy}, {@code dz}) (unit) at {@code speed} blocks a tick to {@code length}, {@code half} from its middle to each tip. White-hot
     * along its bow, clear glass behind it; cracks jump out of it into the air it cuts, and the air it has cut hangs behind in pieces, falling.
     * Where it ends the whole crescent comes apart.
     */
    public static void blade(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double length, double half, double speed, double age,
                             int seed) {
        double ends = length / speed;
        if (age < 0.0 || age > ends + BLADE_ENDS) {
            return;
        }
        // up along the blade, square to its way
        double ux = -dx * dy;
        double uy = 1.0 - dy * dy;
        double uz = -dz * dy;
        double l = Math.sqrt(ux * ux + uy * uy + uz * uz);
        if (l < 1.0E-4) {
            ux = 1.0;
            uy = 0.0;
            uz = 0.0;
        } else {
            ux /= l;
            uy /= l;
            uz /= l;
        }
        double sx = dy * uz - dz * uy;
        double sy = dz * ux - dx * uz;
        double sz = dx * uy - dy * ux;
        double went = Math.min(length, age * speed);
        double grown = half * (0.35 + 0.65 * pop(age / 4.0));
        // what it has cut: pieces of the air let go where the bow passed, falling away to either side
        int first = (int) Math.floor(age) - 11;
        for (int t = Math.max(0, first); t <= Math.min(Math.floor(age), ends); t++) {
            double since = age - t;
            for (int k = 0; k < 4; k++) {
                int s = seed * 7 + t * 11 + k;
                double lasts = 7.0 + 4.0 * rand(s, 20);
                if (since > lasts) {
                    continue;
                }
                double v = 2.0 * rand(s, 21) - 1.0;
                double on = t * speed + speed * rand(s, 22) + half * 0.5 * (1.0 - v * v) - 0.6;
                double side = (rand(s, 23) < 0.5 ? -1.0 : 1.0) * (0.06 + 0.16 * since * rand(s, 24));
                double px = x + dx * on + ux * v * half * 0.9 + sx * side;
                double py = y + dy * on + uy * v * half * 0.9 + sy * side - 0.012 * since * since;
                double pz = z + dz * on + uz * v * half * 0.9 + sz * side;
                piece(sink, px, py, pz, (0.3 + 0.4 * rand(s, 25)) * half * 0.4 * clamp((lasts - since) / (lasts * 0.6)), since * (0.3 + 0.3 * rand(s, 26)), 0.85, s);
            }
        }
        double u = age - ends;
        if (u > 0.0) {
            for (int k = 0; k < 26; k++) {
                int s = seed * 5 + 300 + k;
                double v = 2.0 * (k + rand(s, 1)) / 26.0 - 1.0;
                double lasts = BLADE_ENDS * (0.6 + 0.4 * rand(s, 2));
                if (u >= lasts) {
                    continue;
                }
                double on = went + half * 0.5 * (1.0 - v * v) + (0.4 + 1.6 * rand(s, 3)) * half * (1.0 - Math.exp(-0.3 * u)) * 0.6;
                double side = (rand(s, 4) - 0.5) * half * 1.6 * (1.0 - Math.exp(-0.25 * u));
                double up = v * half * (1.0 + 0.05 * u);
                piece(sink, x + dx * on + ux * up + sx * side, y + dy * on + uy * up + sy * side - 0.014 * u * u, z + dz * on + uz * up + sz * side,
                    half * (0.16 + 0.2 * rand(s, 5)) * clamp((lasts - u) / (lasts * 0.6)), u * 0.5, 0.95, s);
            }
            return;
        }
        for (int i = 0; i <= BLADE; i++) {
            double v = 2.0 * i / BLADE - 1.0;
            double full = Math.max(0.0, 1.0 - v * v);
            double bow = went + grown * 0.62 * full - grown * 0.25;
            double jag = 0.05 * half * (rand(seed + (int) (age * 0.7), 60 + i) - 0.5);
            double deep = grown * 0.62 * Math.pow(full, 0.7);
            double thick = grown * 0.11 * full;
            double up = v * grown;
            for (int k = 0; k < 4; k++) {
                // 0 the bow, 1 and 2 its two cheeks, 3 its hollow back
                double on = bow + jag - (k == 0 ? 0.0 : k == 3 ? deep : deep * 0.3);
                double side = k == 1 ? thick : k == 2 ? -thick : 0.0;
                EDGE[i * 12 + k * 3] = x + dx * on + ux * up + sx * side;
                EDGE[i * 12 + k * 3 + 1] = y + dy * on + uy * up + sy * side;
                EDGE[i * 12 + k * 3 + 2] = z + dz * on + uz * up + sz * side;
            }
        }
        int hot = FireMesh.argb(0.98, WHITE);
        int cheek = FireMesh.argb(0.72, PALE);
        int clear = FireMesh.argb(0.06, DEEP);
        for (int i = 0; i < BLADE; i++) {
            for (int side = 1; side <= 2; side++) {
                strip(sink, i, 0, side, hot, cheek);
                strip(sink, i, side, 3, FireMesh.argb(i % 2 == 0 ? 0.6 : 0.4, i % 2 == 0 ? PALE : BLUE), clear);
            }
            int a = i * 12;
            int b = a + 12;
            hair(sink, EDGE[a], EDGE[a + 1], EDGE[a + 2], EDGE[b], EDGE[b + 1], EDGE[b + 2], 0.05 * half, 0.05 * half, hot, hot);
            if (i % 2 == 1) {
                int vein = FireMesh.argb(0.75, WHITE);
                hair(sink, EDGE[a], EDGE[a + 1], EDGE[a + 2], EDGE[a + 9], EDGE[a + 10], EDGE[a + 11], 0.022 * half, 0.0, vein, FireMesh.argb(0.2, WHITE));
            }
        }
        // cracks jumping out of it into the air, new ones every other tick
        int jump = (int) (age * 0.5);
        for (int k = 0; k < 8; k++) {
            int s = seed + jump * 17 + k;
            double v = 2.0 * rand(s, 30) - 1.0;
            double on = went + grown * 0.62 * (1.0 - v * v) - grown * 0.3;
            double up = v * grown;
            double side = 0.0;
            double alpha = 0.95;
            double a = rand(s, 31) * TURN;
            for (int j = 0; j < 4; j++) {
                double toOn = on - (0.1 + 0.25 * rand(s, 32 + j)) * half * 0.5;
                double toUp = up + Math.sin(a + rand(s, 36 + j) - 0.5) * half * 0.2;
                double toSide = side + Math.cos(a + rand(s, 40 + j) - 0.5) * half * 0.2;
                int c = FireMesh.argb(alpha, WHITE);
                hair(sink, x + dx * on + ux * up + sx * side, y + dy * on + uy * up + sy * side, z + dz * on + uz * up + sz * side, x + dx * toOn + ux * toUp + sx * toSide,
                    y + dy * toOn + uy * toUp + sy * toSide, z + dz * toOn + uz * toUp + sz * toSide, (0.03 - 0.007 * j) * half, (0.023 - 0.007 * j) * half, c, c);
                on = toOn;
                up = toUp;
                side = toSide;
                alpha -= 0.2;
            }
        }
        FireMesh.ring(sink, x + dx * went, y + dy * went, z + dz * went, dx, dy, dz, grown * 0.75, grown * 0.2, 0.0, PALE, 0.3);
    }

    private static void strip(FireMesh.Sink sink, int i, int from, int to, int near, int far) {
        int a = i * 12 + from * 3;
        int b = i * 12 + to * 3;
        int c = b + 12;
        int d = a + 12;
        FireMesh.quad(sink, EDGE[a], EDGE[a + 1], EDGE[a + 2], near, EDGE[b], EDGE[b + 1], EDGE[b + 2], far, EDGE[c], EDGE[c + 1], EDGE[c + 2], far, EDGE[d], EDGE[d + 1],
            EDGE[d + 2], near);
    }
}

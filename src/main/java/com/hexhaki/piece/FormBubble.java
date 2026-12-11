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
package com.hexhaki.piece;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * 5.8.8: the change of the yokai forms: a black bubble forms round the player, covers it whole, and when it bursts the player is the
 * creature (the change forces third person). The yokai (itsumade/ItsuForm, bakotsu/BakoForm), both ways. A film of black ink rises out of
 * the ground round the body and closes over it ({@link #GROW}); closed, the bubble churns and swells as something inside pushes at it
 * ({@link #HOLD}); it bursts ({@link #BURST}) into shards of its film and black smoke, and the other body stands there. Going back, the
 * same bubble closes over the creature, and the human stands where it burst. The server and every client keep the same times; {@link
 * #draw} is its art (FireMesh quads round a point given from the camera, as every fruit's art is).
 */
public final class FormBubble {
    /** Ticks the film takes to rise and close over the body. */
    public static final int GROW = 14;
    /** Ticks it churns closed. */
    public static final int HOLD = 12;
    /** The tick it bursts: the other body is there from it. */
    public static final int BURST = GROW + HOLD;
    /** Ticks its shards and smoke fly. */
    public static final int SHARDS = 16;
    /** The change's whole length (ticks). */
    public static final int TICKS = BURST + SHARDS;
    /** From when the body inside is hidden (the film closed over its head). */
    public static final float HIDE = GROW - 2.0F;
    /** Its radius over a human (blocks), and the height its middle stands over the feet as a share of the radius. */
    public static final double HUMAN_RADIUS = 1.35;
    public static final double LIFT = 0.82;

    /** The ink's colours: the film's black, its sheen's violet, the edge's light violet, the veins' crimson. */
    static final int INK = 0x07050C;
    static final int SHEEN = 0x3B1458;
    static final int EDGE = 0x9A4FD0;
    static final int VEIN = 0x6E0F24;
    /** The smoke it bursts into, soot black to dusk violet (FireMesh bands, coolest first). */
    public static final int[] SMOKE = {0x040306, 0x09060D, 0x0F0A15, 0x16101E, 0x1F1629, 0x2A1E36, 0x362744, 0x433153};
    static final int AROUND = 30;
    static final int UP = 18;
    static final int PIECES = 54;
    static final double[] LIGHT = {0.35, 0.8, -0.45};

    private FormBubble() {
    }

    /** Whether the body inside is hidden {@code ticks} into the change (the film closed and not yet burst). */
    public static boolean hides(float ticks) {
        return ticks >= HIDE && ticks < BURST;
    }

    /** Whether it has burst {@code ticks} into the change. */
    public static boolean burst(float ticks) {
        return ticks >= BURST;
    }

    /**
     * Whether the creature is drawn {@code ticks} into the change: forming, from the burst on; going back, until the film has closed
     * over it.
     */
    public static boolean creatureShown(boolean forming, float ticks) {
        return forming ? ticks >= BURST : ticks < HIDE;
    }

    /** Whether the human is hidden {@code ticks} into the change: forming, once the film has closed over it; going back, until it bursts. */
    public static boolean humanHidden(boolean forming, float ticks) {
        return forming ? ticks >= HIDE : ticks < BURST;
    }

    /**
     * The bubble's radius {@code ticks} into the change from a body it fits at {@code from} to one it fits at {@code to}: it closes round
     * the first, swells (or shrinks) in heaves to fit the other while it churns closed, and bursts round that one.
     */
    public static double radius(double ticks, double from, double to) {
        if (ticks <= GROW) {
            return from;
        }
        if (ticks >= BURST) {
            return to;
        }
        double u = (ticks - GROW) / HOLD;
        // three heaves, each a quick push and a stall, as if something inside shoved at the film
        double x = u * 3.0;
        int k = (int) Math.floor(x);
        double f = x - k;
        double push = 1.0 - Math.pow(1.0 - Math.min(1.0, f / 0.5), 3);
        double grown = Math.min(1.0, (k + push) / 3.0);
        return from + (to - from) * grown;
    }

    /** How far the film has risen (0 at the ground to 1 closed over the top). */
    public static double closed(double ticks) {
        double u = Math.max(0.0, Math.min(1.0, ticks / GROW));
        return 1.0 - Math.pow(1.0 - u, 2.2);
    }

    /** How much its radius is of its own ({@code ticks} in): rising from the body, a slight overshoot as it closes, swelling to the burst. */
    public static double size(double ticks) {
        double u = Math.max(0.0, Math.min(1.0, ticks / GROW));
        double back = 1.0 + 2.2 * Math.pow(u - 1.0, 3) + 1.2 * Math.pow(u - 1.0, 2);
        double swell = ticks <= GROW ? 0.0 : Math.pow(Math.max(0.0, Math.min(1.0, (ticks - GROW) / HOLD)), 2.5) * 0.12;
        return 0.72 + 0.28 * back + swell;
    }

    /**
     * The bubble {@code ticks} into the change over the feet at ({@code x}, {@code y}, {@code z}) (from the camera), {@code radius} round
     * its middle ({@link #LIFT} radii up), {@code seed} its own: the film rising and closing, churning, then its burst.
     */
    public static void draw(FireMesh.Sink sink, double x, double y, double z, double radius, double ticks, int seed) {
        if (ticks < 0.0 || ticks > TICKS || radius <= 0.01) {
            return;
        }
        double cx = x;
        double cy = y + radius * LIFT;
        double cz = z;
        if (ticks < BURST) {
            film(sink, cx, cy, cz, radius, ticks, seed);
        } else {
            burstOf(sink, cx, cy, cz, y, radius, ticks - BURST, seed);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the film

    static final double[] P = new double[(AROUND + 1) * (UP + 1) * 3];
    static final double[] N = new double[(AROUND + 1) * (UP + 1) * 3];
    static final int[] C = new int[(AROUND + 1) * (UP + 1)];

    static void film(FireMesh.Sink sink, double cx, double cy, double cz, double radius, double ticks, int seed) {
        double close = closed(ticks);
        double top = Math.PI * close; // the film covers from the bottom pole (0) up to here
        double r0 = radius * size(ticks);
        // how hard it churns: a little as it rises, more closed, hardest just before it bursts
        double churn = 0.025 + 0.05 * Math.max(0.0, Math.min(1.0, (ticks - GROW) / HOLD))
            + 0.06 * Math.max(0.0, (ticks - (BURST - 5)) / 5.0);
        double tremble = ticks > BURST - 5 ? 0.02 * Math.sin(ticks * 4.7 + seed) : 0.0;
        double[] l = norm(LIGHT[0], LIGHT[1], LIGHT[2]);
        for (int j = 0; j <= UP; j++) {
            double th = top * j / UP;
            for (int i = 0; i <= AROUND; i++) {
                double ph = Math.PI * 2.0 * i / AROUND;
                double sx = Math.sin(th) * Math.cos(ph);
                double sy = -Math.cos(th);
                double sz = Math.sin(th) * Math.sin(ph);
                double n = noise(sx * 2.1, sy * 2.1 + ticks * 0.06, sz * 2.1, seed) * 0.6 + noise(sx * 4.3 - ticks * 0.05, sy * 4.3, sz * 4.3, seed + 7) * 0.4;
                double r = r0 * (1.0 + churn * n + tremble);
                // the rising edge curls in a little, a lip of ink
                double lip = j == UP && close < 0.999 ? 0.94 : 1.0;
                int k = j * (AROUND + 1) + i;
                P[k * 3] = cx + sx * r * lip;
                P[k * 3 + 1] = cy + sy * r;
                P[k * 3 + 2] = cz + sz * r * lip;
                N[k * 3] = sx;
                N[k * 3 + 1] = sy;
                N[k * 3 + 2] = sz;
            }
        }
        for (int j = 0; j <= UP; j++) {
            for (int i = 0; i <= AROUND; i++) {
                int k = j * (AROUND + 1) + i;
                double px = P[k * 3];
                double py = P[k * 3 + 1];
                double pz = P[k * 3 + 2];
                double[] v = norm(-px, -py, -pz); // toward the eye (the camera at the origin)
                double nx = N[k * 3];
                double ny = N[k * 3 + 1];
                double nz = N[k * 3 + 2];
                double facing = Math.abs(nx * v[0] + ny * v[1] + nz * v[2]);
                double rim = Math.pow(1.0 - facing, 2.0);
                double[] h = norm(l[0] + v[0], l[1] + v[1], l[2] + v[2]);
                double spec = Math.pow(Math.max(0.0, nx * h[0] + ny * h[1] + nz * h[2]), 160.0);
                // veins of dark crimson drifting round it
                double th = top * j / UP;
                double ph = Math.PI * 2.0 * i / AROUND;
                double vein = Math.sin(ph * 5.0 + th * 3.0 - ticks * 0.21 + seed) + 0.6 * noise(nx * 3.0, ny * 3.0, nz * 3.0 + ticks * 0.04, seed + 3);
                double veinK = Math.max(0.0, (vein - 0.95) / 0.65) * 0.55;
                int rgb = mix(INK, SHEEN, rim * 0.85);
                rgb = mix(rgb, VEIN, veinK);
                if (j >= UP - 1 && close < 0.999) {
                    rgb = mix(rgb, EDGE, 0.55); // the lip catches the light
                }
                rgb = mix(rgb, 0xE9DDF5, Math.min(0.8, spec * 0.95 + rim * rim * 0.1));
                double alpha = 0.97 - 0.1 * rim * (1.0 - close);
                C[k] = argb(alpha, rgb);
            }
        }
        double[] q = new double[12];
        int[] c = new int[4];
        for (int j = 0; j < UP; j++) {
            for (int i = 0; i < AROUND; i++) {
                int a = j * (AROUND + 1) + i;
                int b = a + 1;
                int d = a + AROUND + 1;
                int e = d + 1;
                put(q, 0, a);
                put(q, 1, b);
                put(q, 2, e);
                put(q, 3, d);
                c[0] = C[a];
                c[1] = C[b];
                c[2] = C[e];
                c[3] = C[d];
                sink.quad(q, c);
            }
        }
    }

    static void put(double[] q, int corner, int k) {
        q[corner * 3] = P[k * 3];
        q[corner * 3 + 1] = P[k * 3 + 1];
        q[corner * 3 + 2] = P[k * 3 + 2];
    }

    // ------------------------------------------------------------------------------------------------------ the burst

    static void burstOf(FireMesh.Sink sink, double cx, double cy, double cz, double groundY, double radius, double age, int seed) {
        double u = Math.max(0.0, Math.min(1.0, age / SHARDS));
        double r0 = radius * size(BURST);
        java.util.Random rng = new java.util.Random(seed * 31L + 977);
        double[] q = new double[12];
        int[] c = new int[4];
        // the film's pieces flung out, turning, shrinking, gone
        for (int k = 0; k < PIECES; k++) {
            double th = Math.acos(1.0 - 2.0 * rng.nextDouble());
            double ph = rng.nextDouble() * Math.PI * 2.0;
            double nx = Math.sin(th) * Math.cos(ph);
            double ny = -Math.cos(th);
            double nz = Math.sin(th) * Math.sin(ph);
            double speed = r0 * (0.10 + 0.08 * rng.nextDouble());
            // flung hard, slowed by the air: how far it has gone
            double out = r0 + speed * SHARDS * 0.42 * (1.0 - Math.pow(1.0 - u, 2.4));
            double drop = 0.012 * age * age;
            double px = cx + nx * out;
            double py = cy + ny * out - drop;
            double pz = cz + nz * out;
            double size = r0 * (0.16 + 0.14 * rng.nextDouble()) * (1.0 - u * 0.85);
            double spin = age * (0.25 + 0.3 * rng.nextDouble()) + rng.nextDouble() * 6.0;
            double alpha = Math.pow(1.0 - u, 1.4) * 0.95;
            if (alpha < 0.01 || size < 0.01) {
                continue;
            }
            // a curved sliver of the film: a fan of three corners round its middle, in the plane across its flight
            double[] b = new double[6];
            FireMesh.basis(nx, ny, nz, b);
            double ca = Math.cos(spin);
            double sa = Math.sin(spin);
            double ux = b[0] * ca + b[3] * sa;
            double uy = b[1] * ca + b[4] * sa;
            double uz = b[2] * ca + b[5] * sa;
            double vx = -b[0] * sa + b[3] * ca;
            double vy = -b[1] * sa + b[4] * ca;
            double vz = -b[2] * sa + b[5] * ca;
            double bow = size * 0.25; // bowed out as the bubble's skin was
            q[0] = px + ux * size;
            q[1] = py + uy * size;
            q[2] = pz + uz * size;
            q[3] = px - ux * size * 0.5 + vx * size * 0.86;
            q[4] = py - uy * size * 0.5 + vy * size * 0.86;
            q[5] = pz - uz * size * 0.5 + vz * size * 0.86;
            q[6] = px + nx * bow;
            q[7] = py + ny * bow;
            q[8] = pz + nz * bow;
            q[9] = px - ux * size * 0.5 - vx * size * 0.86;
            q[10] = py - uy * size * 0.5 - vy * size * 0.86;
            q[11] = pz - uz * size * 0.5 - vz * size * 0.86;
            int edge = argb(alpha, mix(INK, EDGE, 0.22));
            int middle = argb(alpha, INK);
            c[0] = edge;
            c[1] = edge;
            c[2] = middle;
            c[3] = edge;
            sink.quad(q, c);
        }
        // a burst of black smoke where it was, rolling out and thinning
        FireMesh.palette(SMOKE);
        try {
            for (int k = 0; k < 9; k++) {
                double a = Math.PI * 2.0 * k / 9 + seed * 0.37;
                double reach = r0 * (0.35 + 0.75 * (1.0 - Math.pow(1.0 - u, 2.0)));
                double px = cx + Math.cos(a) * reach;
                double py = cy - r0 * 0.25 + Math.sin(a * 2.0 + seed) * r0 * 0.25 + u * r0 * 0.35;
                double pz = cz + Math.sin(a) * reach;
                double size = r0 * (0.55 + 0.35 * u);
                FireMesh.puff(sink, px, py, pz, size, Math.cos(a) * 0.2, 0.12, Math.sin(a) * 0.2, 1.1, 0.25, 0.35, 0.3, false,
                    0.95 * Math.pow(1.0 - u, 1.3), age + seed, seed + k);
            }
        } finally {
            FireMesh.palette(FireMesh.BAND);
        }
        // the ring of its burst along the ground, violet into nothing
        double ring = r0 * (1.0 + 1.1 * (1.0 - Math.pow(1.0 - u, 2.0)));
        FireMesh.ring(sink, cx, groundY + 0.08, cz, 0.0, 1.0, 0.0, ring, r0 * 0.22 * (1.0 - u * 0.6), 0.05, EDGE, 0.75 * (1.0 - u));
    }

    // ------------------------------------------------------------------------------------------------------ helpers

    static double[] norm(double x, double y, double z) {
        double l = Math.sqrt(x * x + y * y + z * z);
        return l < 1.0E-9 ? new double[] {0.0, 1.0, 0.0} : new double[] {x / l, y / l, z / l};
    }

    static int mix(int a, int b, double k) {
        k = Math.max(0.0, Math.min(1.0, k));
        int r = (int) Math.round(((a >> 16) & 255) * (1.0 - k) + ((b >> 16) & 255) * k);
        int g = (int) Math.round(((a >> 8) & 255) * (1.0 - k) + ((b >> 8) & 255) * k);
        int bl = (int) Math.round((a & 255) * (1.0 - k) + (b & 255) * k);
        return (r << 16) | (g << 8) | bl;
    }

    static int argb(double alpha, int rgb) {
        int a = (int) Math.round(Math.max(0.0, Math.min(1.0, alpha)) * 255.0);
        return (a << 24) | (rgb & 0xFFFFFF);
    }

    /** A smooth value noise in -1 to 1. */
    static double noise(double x, double y, double z, int seed) {
        int x0 = (int) Math.floor(x);
        int y0 = (int) Math.floor(y);
        int z0 = (int) Math.floor(z);
        double fx = x - x0;
        double fy = y - y0;
        double fz = z - z0;
        double ux = fx * fx * (3 - 2 * fx);
        double uy = fy * fy * (3 - 2 * fy);
        double uz = fz * fz * (3 - 2 * fz);
        double v = 0.0;
        for (int dz = 0; dz <= 1; dz++) {
            for (int dy = 0; dy <= 1; dy++) {
                for (int dx = 0; dx <= 1; dx++) {
                    double w = (dx == 0 ? 1 - ux : ux) * (dy == 0 ? 1 - uy : uy) * (dz == 0 ? 1 - uz : uz);
                    v += w * hash(x0 + dx, y0 + dy, z0 + dz, seed);
                }
            }
        }
        return v;
    }

    static double hash(int x, int y, int z, int seed) {
        int h = x * 374761393 + y * 668265263 + z * 2147483647 + seed * 1274126177;
        h = (h ^ (h >>> 13)) * 1274126177;
        h ^= h >>> 16;
        return (h & 0xFFFFFF) / (double) 0x7FFFFF - 1.0;
    }
}

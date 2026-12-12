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
package com.hexhaki.piece.sandworm;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * The SandWorm's drawn effects, in the house style (3D meshes cut into flat colour bands, alpha blended, depth tested): the abyss under
 * the ground. Its black maw, the blood crimson that bleeds white-hot through every fissure, its sand and earth and torn-up stone.
 * The suction vortex (a spiral funnel of wind and sand round a black throat, a sand whirlpool under the maw), the repulsive blast, the
 * rupture's fissures with slabs of earth heaved out of them, the ground breaking over the worm under it, the eruption's sand geyser,
 * the shockwaves with rings of stone thrust up as they pass, and the dark energy gathering on a raised hand. Pure: every point
 * relative to the eye (at the origin, as the game's level pass and tools/preview/FxPreview both have it), every quad into a
 * {@link FireMesh.Sink}.
 */
public final class WormArt {
    private WormArt() {
    }

    /** The abyss's colours: black, its crimson and deep blood, ember, the white-hot heart of a fissure, earth, rock, sand, warped air. */
    public static final int BLACK = 0x0A0608;
    public static final int CRIMSON = 0xC0142C;
    public static final int BLOOD = 0x6A0A16;
    public static final int EMBER = 0xFF5A3A;
    public static final int HOT = 0xFFD9C2;
    public static final int EARTH = 0x4A3423;
    public static final int ROCK = 0x6E6358;
    public static final int SAND = 0xC8AC88;
    public static final int PALE = 0xE6D3B3;
    public static final int AIR = 0xE8E0D0;
    /** Dust in cel bands, darkest first (FireMesh.puff's palette while a cloud of earth is drawn). */
    public static final int[] DUST = {0x3B2A1A, 0x4F3923, 0x654A2E, 0x7D5D3B, 0x977552, 0xB0906C, 0xC8AC88, 0xDDC6A5};
    /** A thrown rock's fall (blocks a tick, each tick). */
    static final double GRAVITY = 0.045;

    static double clamp(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }

    static double smooth(double t) {
        double u = clamp(t);
        return u * u * (3.0 - 2.0 * u);
    }

    /** Fast out, slow in (0 to 1). */
    static double ease(double t) {
        double u = clamp(t);
        return 1.0 - (1.0 - u) * (1.0 - u);
    }

    static double r(int seed, int i) {
        return FireMesh.rand(seed, i);
    }

    // ------------------------------------------------------------------------------------------------------------ pieces

    /** A cloud of earth at ({@code x}, {@code y}, {@code z}), {@code r} round: banded dust, {@code light} its band (0 dark to 1 pale). */
    public static void dust(FireMesh.Sink sink, double x, double y, double z, double r, double light, double alpha, double time, int seed) {
        if (alpha < 0.004 || r < 0.03) {
            return;
        }
        FireMesh.palette(DUST);
        FireMesh.puff(sink, x, y, z, r, 0.0, 1.0, 0.0, 0.25, 0.12, 0.15 + 0.7 * clamp(light), 0.2, false, alpha, time, seed);
        FireMesh.palette(FireMesh.BAND);
    }

    /** A rock thrown from ({@code x}, {@code y}, {@code z}) at ({@code vx}, {@code vy}, {@code vz}) a tick, {@code age} ticks into its flight. */
    static void thrown(FireMesh.Sink sink, double x, double y, double z, double vx, double vy, double vz, double size, double age, int seed,
                       int rgb, double alpha) {
        double px = x + vx * age;
        double py = y + vy * age - 0.5 * GRAVITY * age * age;
        double pz = z + vz * age;
        if (py < y - 0.6) {
            return; // back in the ground
        }
        FireMesh.shard(sink, px, py, pz, size, age * 0.25 + seed % 7, seed, rgb, alpha);
    }

    /**
     * A band facing the eye from A to B, {@code width} wide: {@code rgb} at {@code alpha} along its middle, clear at its edges (the eye at
     * the origin, so the band's side is square to the segment and to the line of sight).
     */
    static void ribbon(FireMesh.Sink sink, double ax, double ay, double az, double bx, double by, double bz, double width, int rgb, double alpha) {
        if (alpha < 0.004) {
            return;
        }
        double dx = bx - ax;
        double dy = by - ay;
        double dz = bz - az;
        double mx = (ax + bx) * 0.5;
        double my = (ay + by) * 0.5;
        double mz = (az + bz) * 0.5;
        double sx = dy * mz - dz * my;
        double sy = dz * mx - dx * mz;
        double sz = dx * my - dy * mx;
        double sl = Math.sqrt(sx * sx + sy * sy + sz * sz);
        if (sl < 1.0E-9) {
            return;
        }
        double h = width * 0.5 / sl;
        sx *= h;
        sy *= h;
        sz *= h;
        int c = FireMesh.argb(alpha, rgb);
        int e = FireMesh.argb(0.0, rgb);
        FireMesh.quad(sink, ax + sx, ay + sy, az + sz, e, bx + sx, by + sy, bz + sz, e, bx, by, bz, c, ax, ay, az, c);
        FireMesh.quad(sink, ax, ay, az, c, bx, by, bz, c, bx - sx, by - sy, bz - sz, e, ax - sx, ay - sy, az - sz, e);
    }

    /**
     * A crackle of the abyss's lightning from A to B: a jagged line in {@code n} kinks up to {@code jitter} off its way, a white-hot core
     * in a crimson halo.
     */
    static void crackle(FireMesh.Sink sink, double ax, double ay, double az, double bx, double by, double bz, int n, double jitter,
                        double width, double alpha, int seed) {
        if (alpha < 0.004) {
            return;
        }
        double px = ax;
        double py = ay;
        double pz = az;
        for (int i = 1; i <= n; i++) {
            double t = i / (double) n;
            double qx = ax + (bx - ax) * t;
            double qy = ay + (by - ay) * t;
            double qz = az + (bz - az) * t;
            if (i < n) {
                qx += (r(seed, i) - 0.5) * 2.0 * jitter;
                qy += (r(seed, 20 + i) - 0.5) * 2.0 * jitter;
                qz += (r(seed, 40 + i) - 0.5) * 2.0 * jitter;
            }
            ribbon(sink, px, py, pz, qx, qy, qz, width * 4.0, CRIMSON, 0.45 * alpha);
            ribbon(sink, px, py, pz, qx, qy, qz, width, HOT, alpha);
            px = qx;
            py = qy;
            pz = qz;
        }
    }

    static final double[] SLAB = new double[24];
    static final int[][] SIDES = {{0, 1, 3, 2}, {4, 6, 7, 5}, {0, 4, 5, 1}, {2, 3, 7, 6}, {0, 2, 6, 4}, {1, 5, 7, 3}};

    /**
     * A slab of earth heaved up out of the ground at ({@code x}, {@code y}, {@code z}), leaning out along ({@code ox}, {@code oz}) by
     * {@code tilt} radians: {@code w} across, {@code h} tall, {@code t} thick, its jagged top sand-coloured; {@code rise} (0 to 1) how
     * far it has come up out of the ground.
     */
    static void slab(FireMesh.Sink sink, double x, double y, double z, double ox, double oz, double w, double h, double t, double tilt,
                     double rise, int seed, double alpha) {
        if (alpha < 0.004 || rise <= 0.01) {
            return;
        }
        double ol = Math.max(1.0E-6, Math.sqrt(ox * ox + oz * oz));
        ox /= ol;
        oz /= ol;
        double st = Math.sin(tilt);
        double ct = Math.cos(tilt);
        double ax = -oz;
        double az = ox;
        double vx = ox * st;
        double vy = ct;
        double vz = oz * st;
        double nx = ox * ct;
        double ny = -st;
        double nz = oz * ct;
        double under = (1.0 - rise) * h + 0.35;
        for (int k = 0; k < 8; k++) {
            double u = ((k & 1) == 0 ? -0.5 : 0.5) * w * (0.8 + 0.4 * r(seed, k));
            double v = ((k & 2) == 0 ? 0.0 : h * (0.65 + 0.35 * r(seed, 10 + k))) - under;
            double n = ((k & 4) == 0 ? -0.5 : 0.5) * t * (0.8 + 0.4 * r(seed, 20 + k));
            SLAB[k * 3] = x + ax * u + vx * v + nx * n;
            SLAB[k * 3 + 1] = y + vy * v + ny * n;
            SLAB[k * 3 + 2] = z + az * u + vz * v + nz * n;
        }
        int side = r(seed, 30) < 0.4 ? ROCK : EARTH;
        for (int f = 0; f < SIDES.length; f++) {
            int[] s = SIDES[f];
            double ex = SLAB[s[1] * 3] - SLAB[s[0] * 3];
            double ey = SLAB[s[1] * 3 + 1] - SLAB[s[0] * 3 + 1];
            double ez = SLAB[s[1] * 3 + 2] - SLAB[s[0] * 3 + 2];
            double fx = SLAB[s[3] * 3] - SLAB[s[0] * 3];
            double fy = SLAB[s[3] * 3 + 1] - SLAB[s[0] * 3 + 1];
            double fz = SLAB[s[3] * 3 + 2] - SLAB[s[0] * 3 + 2];
            double cx = ey * fz - ez * fy;
            double cy = ez * fx - ex * fz;
            double cz = ex * fy - ey * fx;
            double cl = Math.max(1.0E-9, Math.sqrt(cx * cx + cy * cy + cz * cz));
            double lit = 0.45 + 0.55 * Math.abs(cy / cl);
            int rgb = f == 3 ? FireMesh.mix(EARTH, SAND, 0.75) : side;
            int col = FireMesh.argb(alpha, FireMesh.mix(0, rgb, lit));
            FireMesh.quad(sink, SLAB[s[0] * 3], SLAB[s[0] * 3 + 1], SLAB[s[0] * 3 + 2], col, SLAB[s[1] * 3], SLAB[s[1] * 3 + 1],
                SLAB[s[1] * 3 + 2], col, SLAB[s[2] * 3], SLAB[s[2] * 3 + 1], SLAB[s[2] * 3 + 2], col, SLAB[s[3] * 3], SLAB[s[3] * 3 + 1],
                SLAB[s[3] * 3 + 2], col);
        }
    }

    static final double[] PATH = new double[2 * 40];

    /**
     * A fissure torn in the ground from ({@code x}, {@code y}, {@code z}) along ({@code ux}, {@code uz}) (flat, unit), {@code length} long
     * and {@code width} wide at its start (narrowing to its end), jagged, drawn out to {@code drawn} of its length: black lips, the
     * abyss's light welling up its middle ({@code glow} 0 to 1: crimson to white-hot), a blood-red halo round it and that light
     * standing up out of it in a sheet {@code bleed} tall.
     */
    public static void fissure(FireMesh.Sink sink, double x, double y, double z, double ux, double uz, double length, double width, double drawn,
                               double glow, double bleed, double alpha, int seed) {
        if (drawn <= 0.0 || alpha < 0.004 || length < 0.1) {
            return;
        }
        int n = Math.max(3, Math.min(39, (int) (length / 0.9)));
        double px = -uz;
        double pz = ux;
        for (int i = 0; i <= n; i++) {
            double s = length * i / n;
            double j = i == 0 ? 0.0 : (r(seed, 60 + i) - 0.5) * width * 2.6;
            PATH[i * 2] = x + ux * s + px * j;
            PATH[i * 2 + 1] = z + uz * s + pz * j;
        }
        int core = FireMesh.argb(0.95 * alpha * Math.max(0.35, glow), FireMesh.mix(CRIMSON, HOT, glow * 0.9));
        int dark = FireMesh.argb(0.92 * alpha, BLACK);
        int halo = FireMesh.argb(0.4 * Math.max(0.3, glow) * alpha, CRIMSON);
        int clear = FireMesh.argb(0.0, CRIMSON);
        int sheet = FireMesh.argb(0.5 * glow * alpha, FireMesh.mix(CRIMSON, EMBER, glow * 0.5));
        int sheetTop = FireMesh.argb(0.0, CRIMSON);
        double reach = drawn * n;
        for (int i = 0; i < n && i < reach; i++) {
            double part = Math.min(1.0, reach - i);
            double ax = PATH[i * 2];
            double az = PATH[i * 2 + 1];
            double bx = ax + (PATH[i * 2 + 2] - ax) * part;
            double bz = az + (PATH[i * 2 + 3] - az) * part;
            double dx = bx - ax;
            double dz = bz - az;
            double dl = Math.max(1.0E-6, Math.sqrt(dx * dx + dz * dz));
            double nx = -dz / dl;
            double nz = dx / dl;
            double wa = width * (1.0 - 0.75 * i / n);
            double wb = width * (1.0 - 0.75 * (i + part) / n);
            for (int s = -1; s <= 1; s += 2) {
                FireMesh.quad(sink, ax, y + 0.03, az, halo, ax + nx * wa * 3.0 * s, y + 0.03, az + nz * wa * 3.0 * s, clear,
                    bx + nx * wb * 3.0 * s, y + 0.03, bz + nz * wb * 3.0 * s, clear, bx, y + 0.03, bz, halo);
            }
            FireMesh.quad(sink, ax + nx * wa * 0.5, y + 0.05, az + nz * wa * 0.5, dark, bx + nx * wb * 0.5, y + 0.05, bz + nz * wb * 0.5, dark,
                bx - nx * wb * 0.5, y + 0.05, bz - nz * wb * 0.5, dark, ax - nx * wa * 0.5, y + 0.05, az - nz * wa * 0.5, dark);
            FireMesh.quad(sink, ax + nx * wa * 0.2, y + 0.07, az + nz * wa * 0.2, core, bx + nx * wb * 0.2, y + 0.07, bz + nz * wb * 0.2, core,
                bx - nx * wb * 0.2, y + 0.07, bz - nz * wb * 0.2, core, ax - nx * wa * 0.2, y + 0.07, az - nz * wa * 0.2, core);
            if (bleed > 0.05 && glow > 0.05) {
                double ha = bleed * (0.6 + 0.4 * r(seed, 120 + i)) * (1.0 - 0.5 * i / n);
                double hb = bleed * (0.6 + 0.4 * r(seed, 121 + i)) * (1.0 - 0.5 * (i + part) / n);
                FireMesh.quad(sink, ax, y + 0.05, az, sheet, bx, y + 0.05, bz, sheet, bx, y + hb, bz, sheetTop, ax, y + ha, az, sheetTop);
            }
        }
    }

    /** A thin wisp of the dark red energy leaking up out of a fracture at ({@code x}, {@code y}, {@code z}). */
    static void leak(FireMesh.Sink sink, double x, double y, double z, double height, double alpha, double time, int seed) {
        if (alpha < 0.004) {
            return;
        }
        double sway = Math.sin(time * 0.3 + seed) * 0.15;
        FireMesh.streak(sink, x + sway, y + height * 0.5, z - sway, 0.0, 1.0, 0.0, height, 0.09, CRIMSON, 0.8 * alpha);
        FireMesh.shell(sink, x, y + 0.15, z, 0.45, CRIMSON, 0.0, 0.4 * alpha);
    }

    /** A flat band on the ground round ({@code x}, {@code y}, {@code z}) from {@code r0} to {@code r1}: {@code inner} alpha to {@code outer}. */
    static void disc(FireMesh.Sink sink, double x, double y, double z, double r0, double r1, int rgb, double inner, double outer) {
        if (Math.max(inner, outer) < 0.004 || r1 <= r0) {
            return;
        }
        int steps = Math.max(20, Math.min(96, (int) (r1 * 5.0)));
        int ci = FireMesh.argb(inner, rgb);
        int co = FireMesh.argb(outer, rgb);
        double lift = y + 0.04;
        for (int i = 0; i < steps; i++) {
            double p = i * 6.283185307 / steps;
            double q = (i + 1) * 6.283185307 / steps;
            FireMesh.quad(sink, x + Math.cos(p) * r0, lift, z + Math.sin(p) * r0, ci, x + Math.cos(p) * r1, lift, z + Math.sin(p) * r1, co,
                x + Math.cos(q) * r1, lift, z + Math.sin(q) * r1, co, x + Math.cos(q) * r0, lift, z + Math.sin(q) * r0, ci);
        }
    }

    /**
     * A wall of shock round ({@code x}, {@code y}, {@code z}): a ring {@code radius} out standing {@code height} tall, {@code rgb} at
     * {@code alpha} at its foot and clear at its top, flaring a little outward as it rises.
     */
    static void wall(FireMesh.Sink sink, double x, double y, double z, double radius, double height, int rgb, double alpha) {
        if (alpha < 0.004 || radius < 0.05 || height < 0.02) {
            return;
        }
        int steps = Math.max(20, Math.min(96, (int) (radius * 5.0)));
        int foot = FireMesh.argb(alpha, rgb);
        int top = FireMesh.argb(0.0, rgb);
        double flare = radius + height * 0.22;
        for (int i = 0; i < steps; i++) {
            double a0 = i * 6.283185307 / steps;
            double a1 = (i + 1) * 6.283185307 / steps;
            FireMesh.quad(sink, x + Math.cos(a0) * radius, y, z + Math.sin(a0) * radius, foot, x + Math.cos(a1) * radius, y,
                z + Math.sin(a1) * radius, foot, x + Math.cos(a1) * flare, y + height, z + Math.sin(a1) * flare, top, x + Math.cos(a0) * flare,
                y + height, z + Math.sin(a0) * flare, top);
        }
    }

    /**
     * Stone torn out of the ground at ({@code x}, {@code y}, {@code z}) and thrown up and out ({@code speed} blocks a tick), {@code count}
     * pieces up to {@code size} across, falling back to that ground and lying there as they fade.
     */
    static void rocks(FireMesh.Sink sink, double x, double y, double z, double size, double speed, double age, double life, int count, int seed) {
        if (age < 0.0 || age > life) {
            return;
        }
        double show = clamp((life - age) / 10.0);
        for (int i = 0; i < count; i++) {
            double a = r(seed, 200 + i) * 6.283;
            double up = 0.45 + 0.5 * r(seed, 230 + i);
            double v = speed * (0.45 + 0.75 * r(seed, 260 + i));
            double vx = Math.cos(a) * v * (1.0 - up * 0.6);
            double vz = Math.sin(a) * v * (1.0 - up * 0.6);
            double vy = v * up * 1.6;
            double t = age;
            double hy = vy * t - 0.04 * t * t;
            double landed = vy / 0.04;
            if (hy < 0.0) {
                t = landed;
                hy = 0.0;
            }
            double s = size * (0.35 + 0.65 * r(seed, 290 + i));
            FireMesh.shard(sink, x + vx * t, y + hy + s * 0.3, z + vz * t, s, (hy > 0.0 ? age : landed) * 0.25 + i, seed + 300 + i,
                i % 3 == 0 ? ROCK : EARTH, show);
        }
    }

    /** Sand thrown up in a jet from ({@code x}, {@code y}, {@code z}), {@code tall} high at its peak, {@code age} ticks in. */
    static void jet(FireMesh.Sink sink, double x, double y, double z, double tall, double age, double life, int seed) {
        if (age < 0.0 || age > life) {
            return;
        }
        double u = age / life;
        double up = tall * ease(u * 2.2) * (1.0 - 0.35 * clamp(u * 2.0 - 1.0));
        double show = 1.0 - smooth(u * 1.3 - 0.3);
        for (int k = 0; k < 5; k++) {
            double a = r(seed, k) * 6.283;
            double lean = 0.12 * r(seed, 10 + k);
            double h = up * (0.55 + 0.45 * r(seed, 20 + k));
            FireMesh.streak(sink, x + Math.cos(a) * lean * h, y + h * 0.5, z + Math.sin(a) * lean * h, Math.cos(a) * lean, 1.0,
                Math.sin(a) * lean, h, 0.12 + 0.08 * tall / 4.0, k % 2 == 0 ? SAND : PALE, 0.8 * show);
        }
        dust(sink, x, y + up * 0.9, z, 0.35 + tall * 0.08 + age * 0.015, 0.75, 0.4 * show, age, seed + 40);
        dust(sink, x, y + 0.3, z, 0.45 + age * 0.02, 0.35, 0.3 * show, age, seed + 41);
    }

    // ------------------------------------------------------------------------------------------------------------ the suction vortex

    /**
     * A suction vortex out of ({@code x}, {@code y}, {@code z}) (the hand, or the maw) along ({@code ux}, {@code uy}, {@code uz}) (unit),
     * {@code reach} deep, {@code age} ticks in, the ground {@code ground} (its height from the eye): for its first {@code charge} ticks the
     * dark gathers at its mouth into a black throat ringed in crimson, its lightning crackling round it and the air starting to bend;
     * after, a spiral funnel of wind and sand turns inward along the cone, rings of warped air close on its mouth, sand streams in over
     * the ground, dust and torn-up rocks are drawn in spiralling. The maw's (a reach over 25) turns the ground under it into a sinking
     * whirlpool of sand. {@code on} its strength (0 to 1); {@code wide} the cosine of its half angle.
     */
    public static void vortex(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double reach, double wide,
                              double ground, double age, double charge, double on, int seed) {
        if (on < 0.004 || age < 0.0) {
            return;
        }
        double[] b = new double[6];
        FireMesh.basis(ux, uy, uz, b);
        double tan = Math.tan(Math.acos(Math.max(0.2, Math.min(0.999, wide))));
        double gather = smooth(age / Math.max(1.0, charge));
        double suck = clamp((age - charge) / 6.0) * on;
        double big = reach / 20.0;
        boolean maw = reach > 25.0;
        // the throat: a black heart, a crimson disc of light turning round it, its lightning crackling
        double core = (0.35 + 0.65 * gather) * (maw ? 1.6 : 0.75) * (0.92 + 0.08 * Math.sin(age * 0.9));
        FireMesh.shell(sink, x, y, z, core, BLACK, 0.95 * on, 0.5 * on);
        FireMesh.shell(sink, x, y, z, core * 2.2, CRIMSON, 0.35 * on, 0.0);
        for (int k = 0; k < 3; k++) {
            FireMesh.ring(sink, x + ux * 0.1 * k, y + uy * 0.1 * k, z + uz * 0.1 * k, ux, uy, uz, core * (1.5 + 0.6 * k), core * (0.5 + 0.2 * k),
                -0.2 * core, k == 0 ? HOT : k == 1 ? EMBER : CRIMSON, (0.75 - 0.2 * k) * on * Math.max(0.35, gather));
        }
        int bolts = maw ? 4 : 3;
        for (int k = 0; k < bolts; k++) {
            int s = seed + 500 + k * 31 + (int) (age / 3.0) * 7;
            double a = r(s, 1) * 6.283;
            double d = core * (2.0 + 2.5 * r(s, 2)) * (1.0 + gather);
            double ex = x + (b[0] * Math.cos(a) + b[3] * Math.sin(a)) * d + ux * d * 0.4;
            double ey = y + (b[1] * Math.cos(a) + b[4] * Math.sin(a)) * d + uy * d * 0.4;
            double ez = z + (b[2] * Math.cos(a) + b[5] * Math.sin(a)) * d + uz * d * 0.4;
            crackle(sink, x, y, z, ex, ey, ez, 5, d * 0.18, maw ? 0.09 : 0.05, (0.5 + 0.5 * gather) * on * (0.6 + 0.4 * r(s, 3)), s);
        }
        // the spiral funnel: bands of wind and sand wound round the cone, turning inward
        int bands = maw ? 5 : 4;
        double show = Math.max(suck, 0.45 * gather * on);
        double drawn = Math.max(0.25, suck); // while it charges, only the part near the mouth
        int steps = 26;
        for (int k = 0; k < bands; k++) {
            double start = k * 6.283 / bands - age * (maw ? 0.16 : 0.22);
            double turns = 1.25 + 0.2 * r(seed, 600 + k);
            double prevX = 0;
            double prevY = 0;
            double prevZ = 0;
            double prevIX = 0;
            double prevIY = 0;
            double prevIZ = 0;
            for (int i = 0; i <= steps; i++) {
                double t = i / (double) steps * drawn;
                double depth = reach * t;
                double rad = Math.max(core * 1.2, depth * tan);
                double a = start + turns * 6.283 * t;
                double cos = Math.cos(a);
                double sin = Math.sin(a);
                double ox = b[0] * cos + b[3] * sin;
                double oy = b[1] * cos + b[4] * sin;
                double oz = b[2] * cos + b[5] * sin;
                // the band lies across the cone's skin (its width round the axis), so it shows from behind the mouth as from the side
                double half = 0.15 + depth * (0.05 + 0.025 * big);
                double tx = -b[0] * sin + b[3] * cos;
                double ty = -b[1] * sin + b[4] * cos;
                double tz = -b[2] * sin + b[5] * cos;
                double cx = x + ux * depth + ox * rad;
                double cy = y + uy * depth + oy * rad;
                double cz = z + uz * depth + oz * rad;
                double ix = cx - tx * half - ux * half * 0.3;
                double iy = cy - ty * half - uy * half * 0.3;
                double iz = cz - tz * half - uz * half * 0.3;
                double jx = cx + tx * half + ux * half * 0.3;
                double jy = cy + ty * half + uy * half * 0.3;
                double jz = cz + tz * half + uz * half * 0.3;
                if (i > 0) {
                    double tt = (i - 0.5) / steps;
                    double fade = Math.sin(Math.PI * clamp(tt)) * show;
                    int c = FireMesh.argb((k % 2 == 0 ? 0.55 : 0.4) * fade, FireMesh.mix(BLOOD, k % 2 == 0 ? SAND : FireMesh.mix(SAND, AIR, 0.5),
                        clamp(tt * 1.4)));
                    int e = FireMesh.argb(0.0, SAND);
                    FireMesh.quad(sink, prevIX, prevIY, prevIZ, e, prevX, prevY, prevZ, c, jx, jy, jz, c, ix, iy, iz, e);
                }
                prevX = jx;
                prevY = jy;
                prevZ = jz;
                prevIX = ix;
                prevIY = iy;
                prevIZ = iz;
            }
        }
        // wind trails racing in along the cone
        int trails = (int) Math.round((maw ? 40 : 22) * (0.35 + 0.65 * Math.max(suck, gather * 0.4)));
        double cycle = 14.0;
        for (int k = 0; k < trails; k++) {
            double phase = ((age + r(seed, k) * cycle) % cycle) / cycle; // 0 far, 1 at the mouth
            double depth = reach * (0.15 + 0.85 * r(seed, 30 + k)) * (1.0 - phase);
            if (suck <= 0.0 && depth > reach * 0.3) {
                continue; // only close in while it charges
            }
            double a = r(seed, 60 + k) * 6.283 + phase * 2.6; // spiralling in
            double rad = depth * tan * Math.sqrt(r(seed, 90 + k));
            double px = x + ux * depth + (b[0] * Math.cos(a) + b[3] * Math.sin(a)) * rad;
            double py = y + uy * depth + (b[1] * Math.cos(a) + b[4] * Math.sin(a)) * rad;
            double pz = z + uz * depth + (b[2] * Math.cos(a) + b[5] * Math.sin(a)) * rad;
            double strength = Math.sin(Math.PI * phase) * Math.max(suck, 0.5 * gather * on);
            FireMesh.streak(sink, px, py, pz, x - px, y - py, z - pz, 2.0 + 2.2 * big, 0.07 + 0.05 * big, k % 3 == 0 ? SAND : AIR,
                0.75 * strength);
        }
        if (suck <= 0.0) {
            return;
        }
        // rings of warped air closing on its mouth
        for (int k = 0; k < 5; k++) {
            double phase = (age * 0.05 + k * 0.2) % 1.0;
            double depth = reach * 0.9 * (1.0 - phase);
            double rad = Math.max(0.4, depth * tan * 0.85);
            FireMesh.ring(sink, x + ux * depth, y + uy * depth, z + uz * depth, ux, uy, uz, rad, 0.35 + 0.35 * big, -0.5, k % 2 == 0 ? AIR : SAND,
                0.22 * suck * Math.sin(Math.PI * phase));
        }
        // dust and rocks drawn in
        int bits = maw ? 30 : 14;
        for (int k = 0; k < bits; k++) {
            double life = 22.0 + 10.0 * r(seed, 120 + k);
            double phase = ((age + r(seed, 130 + k) * life) % life) / life;
            double depth = reach * (0.3 + 0.6 * r(seed, 140 + k)) * (1.0 - phase);
            double a = r(seed, 150 + k) * 6.283 + phase * 3.0;
            double rad = depth * tan * 0.7 * r(seed, 160 + k);
            double px = x + ux * depth + (b[0] * Math.cos(a) + b[3] * Math.sin(a)) * rad;
            double py = y + uy * depth + (b[1] * Math.cos(a) + b[4] * Math.sin(a)) * rad - 0.6 * (1.0 - phase);
            double pz = z + uz * depth + (b[2] * Math.cos(a) + b[5] * Math.sin(a)) * rad;
            double s = suck * Math.sin(Math.PI * phase);
            if (k % 2 == 0) {
                FireMesh.shard(sink, px, py, pz, (0.25 + 0.4 * r(seed, 170 + k)) * (maw ? 1.6 : 1.0), age * 0.3 + k, seed + k,
                    k % 4 == 0 ? ROCK : EARTH, s);
            } else {
                dust(sink, px, py, pz, 0.5 + 0.6 * big * r(seed, 180 + k), 0.6, 0.5 * s, age, seed + k);
            }
        }
        // sand streaming in over the ground under the cone
        double fl = Math.sqrt(ux * ux + uz * uz);
        if (fl < 1.0E-3) {
            return;
        }
        double fx = ux / fl;
        double fz = uz / fl;
        double side = Math.min(0.9, tan);
        int streams = maw ? 26 : 16;
        for (int k = 0; k < streams; k++) {
            double life = 18.0 + 8.0 * r(seed, 700 + k);
            double phase = ((age + r(seed, 710 + k) * life) % life) / life;
            double d = reach * (0.2 + 0.75 * r(seed, 720 + k)) * (1.0 - phase) + 1.0;
            double lat = (r(seed, 730 + k) - 0.5) * 2.0 * side * d * (1.0 - 0.6 * phase);
            double px = x + fx * d - fz * lat;
            double pz = z + fz * d + fx * lat;
            FireMesh.streak(sink, px, ground + 0.25, pz, x - px, 0.0, z - pz, 1.6 + 1.4 * big, 0.08 + 0.05 * big, SAND,
                0.7 * suck * Math.sin(Math.PI * phase));
        }
        if (maw) {
            whirlpool(sink, x + fx * reach * 0.38, ground, z + fz * reach * 0.38, reach * 0.26, age, suck, seed + 800);
        }
    }

    /** A whirlpool of sand sinking into the ground at ({@code x}, {@code y}, {@code z}), {@code radius} round, turning in to a black pit. */
    static void whirlpool(FireMesh.Sink sink, double x, double y, double z, double radius, double age, double on, int seed) {
        if (on < 0.004) {
            return;
        }
        disc(sink, x, y, z, 0.0, radius * 0.22, BLACK, 0.95 * on, 0.85 * on);
        disc(sink, x, y + 0.005, z, radius * 0.2, radius * 0.45, EARTH, 0.85 * on, 0.0);
        disc(sink, x, y - 0.005, z, radius * 0.4, radius * 1.05, SAND, 0.35 * on, 0.0);
        int arms = 6;
        int steps = 20;
        for (int k = 0; k < arms; k++) {
            double start = k * 6.283 / arms + age * 0.14;
            double pxA = 0;
            double pzA = 0;
            double pxB = 0;
            double pzB = 0;
            for (int i = 0; i <= steps; i++) {
                double t = i / (double) steps;
                double rad = radius * (0.18 + 0.85 * t);
                double a = start + 4.2 * (1.0 - t);
                double w = (0.25 + 0.75 * t) * radius * 0.09;
                double cx = x + Math.cos(a) * rad;
                double cz = z + Math.sin(a) * rad;
                double nx = Math.cos(a) * w;
                double nz = Math.sin(a) * w;
                if (i > 0) {
                    int c = FireMesh.argb(0.75 * on * Math.sin(Math.PI * Math.min(1.0, t * 1.1)), FireMesh.mix(EARTH, PALE, t));
                    FireMesh.quad(sink, pxA, y + 0.06, pzA, c, cx - nx, y + 0.06, cz - nz, c, cx + nx, y + 0.06, cz + nz, c, pxB, y + 0.06, pzB, c);
                }
                pxA = cx - nx;
                pzA = cz - nz;
                pxB = cx + nx;
                pzB = cz + nz;
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------------ the repulsive blast

    /**
     * The repulsive blast at ({@code x}, {@code y}, {@code z}) facing ({@code ux}, {@code uz}) (flat), {@code reach} round, {@code age}
     * ticks into {@code life}: a white-hot flash in a black burst, a shell of shock, rings of it flung forward in a cone with rays of
     * crimson and wind tearing out ahead, its lightning thrown out, dust and stone blown forward.
     */
    public static void blast(FireMesh.Sink sink, double x, double y, double z, double ux, double uz, double reach, double age, double life,
                             int seed) {
        if (age < 0.0 || age > life) {
            return;
        }
        double l = Math.max(1.0E-4, Math.sqrt(ux * ux + uz * uz));
        double fx = ux / l;
        double fz = uz / l;
        double u = clamp(age / 14.0);
        double out = ease(age / 8.0);
        double gone = clamp((life - age) / (life - 8.0));
        if (age < 5.0) {
            double f = 1.0 - age / 5.0;
            FireMesh.shell(sink, x, y, z, 0.8 + age * 0.45, HOT, 0.9 * f, 0.0);
            FireMesh.shell(sink, x, y, z, 1.8 + age * 0.9, CRIMSON, 0.45 * f, 0.0);
        }
        double dark = 1.0 - clamp(age / 6.0);
        FireMesh.shell(sink, x, y, z, 0.7 + 1.4 * out, BLACK, 0.85 * dark, 0.4 * dark);
        FireMesh.shell(sink, x + fx * reach * 0.3 * out, y, z + fz * reach * 0.3 * out, reach * 0.7 * out + 0.5, AIR, 0.0,
            0.6 * (1.0 - u) * gone);
        for (int k = 0; k < 4; k++) {
            double d = reach * out * (0.35 + 0.42 * k);
            FireMesh.ring(sink, x + fx * d, y, z + fz * d, fx, 0.0, fz, 0.9 + d * 0.6, 0.9 - 0.12 * k, 0.6, k % 2 == 0 ? CRIMSON : AIR,
                (0.7 - 0.1 * k) * (1.0 - u) * gone);
        }
        double[] b = new double[6];
        FireMesh.basis(fx, 0.0, fz, b);
        for (int k = 0; k < 16; k++) {
            double a = r(seed, 300 + k) * 6.283;
            double spread = 0.25 + 0.55 * r(seed, 310 + k);
            double dx = fx + (b[0] * Math.cos(a) + b[3] * Math.sin(a)) * spread;
            double dy = (b[1] * Math.cos(a) + b[4] * Math.sin(a)) * spread * 0.7;
            double dz = fz + (b[2] * Math.cos(a) + b[5] * Math.sin(a)) * spread;
            double dl = Math.sqrt(dx * dx + dy * dy + dz * dz);
            double len = reach * (1.1 + 1.1 * r(seed, 320 + k)) * out;
            FireMesh.ray(sink, x, y, z, dx / dl, dy / dl, dz / dl, len, 0.16 + 0.1 * r(seed, 330 + k), 2, age * 0.15 + r(seed, 340 + k),
                k % 3 == 0 ? EMBER : k % 3 == 1 ? CRIMSON : AIR, 0.8 * (1.0 - u * 0.8) * gone);
        }
        if (age < 10.0) {
            for (int k = 0; k < 4; k++) {
                int s = seed + 400 + k * 17;
                double a = r(s, 1) * 6.283;
                double d = reach * (0.7 + 0.6 * r(s, 2));
                double ex = x + fx * d * 0.8 + (b[0] * Math.cos(a) + b[3] * Math.sin(a)) * d * 0.5;
                double ey = y + (b[1] * Math.cos(a) + b[4] * Math.sin(a)) * d * 0.4;
                double ez = z + fz * d * 0.8 + (b[2] * Math.cos(a) + b[5] * Math.sin(a)) * d * 0.5;
                crackle(sink, x, y, z, ex, ey, ez, 6, d * 0.12, 0.06, 1.0 - age / 10.0, s);
            }
        }
        for (int k = 0; k < 6; k++) {
            double a = r(seed, k) * 6.283;
            double e = (r(seed, 20 + k) - 0.3) * 1.2;
            double d = reach * out * (0.7 + 0.9 * r(seed, 40 + k));
            double px = x + (fx * 0.8 + Math.cos(a) * 0.5) * d;
            double py = y + e * d * 0.3;
            double pz = z + (fz * 0.8 + Math.sin(a) * 0.5) * d;
            dust(sink, px, py, pz, 0.45 + 0.4 * u, 0.6, 0.4 * gone * (1.0 - 0.6 * u), age, seed + k);
        }
        for (int k = 0; k < 8; k++) {
            double a = (r(seed, 60 + k) - 0.5) * 1.6;
            double c = Math.cos(a);
            double s = Math.sin(a);
            double vx = (fx * c - fz * s) * (0.35 + 0.25 * r(seed, 70 + k));
            double vz = (fz * c + fx * s) * (0.35 + 0.25 * r(seed, 70 + k));
            thrown(sink, x, y, z, vx, 0.12 + 0.15 * r(seed, 80 + k), vz, 0.2 + 0.3 * r(seed, 90 + k), age, seed + 100 + k,
                k % 2 == 0 ? ROCK : EARTH, gone);
        }
    }

    // ------------------------------------------------------------------------------------------------------------ the rupture

    /**
     * One stretch of Subterranean Rupture: its middle ({@code x}, {@code y}, {@code z}) on the ground, its way ({@code wx}, {@code wz}),
     * {@code length} along it and {@code width} across, {@code age} ticks into {@code life}: a fissure tearing open along it, white-hot
     * at its heart, its light bleeding up out of it in a crimson sheet, branches splitting off it; slabs of earth heaved up and
     * leaning out from its lips; sand blasted up in jets as it opens, stone thrown up and raining back, dust rolling, the dark red energy
     * leaking out of it as it cools.
     */
    public static void crack(FireMesh.Sink sink, double x, double y, double z, double wx, double wz, double length, double width, double age,
                             double life, int seed) {
        if (age < 0.0 || age > life) {
            return;
        }
        double wl = Math.max(1.0E-4, Math.sqrt(wx * wx + wz * wz));
        double fx = wx / wl;
        double fz = wz / wl;
        double sx = -fz;
        double sz = fx;
        double open = smooth(age / 4.0);
        double alpha = clamp((life - age) / 16.0);
        double glow = (0.45 + 0.55 * Math.max(0.0, 1.0 - age / 30.0)) * alpha;
        double bleed = (1.0 + 2.6 * Math.max(0.0, 1.0 - age / 24.0)) * (0.85 + 0.15 * Math.sin(age * 0.7 + seed));
        // the main fissure along the way (from its start a little before this stretch, so the stretches join), branches off it
        fissure(sink, x - fx * length * 0.6, y, z - fz * length * 0.6, fx, fz, length * 1.2, width * 0.16, open, glow, bleed, alpha, seed);
        for (int k = 0; k < 2; k++) {
            double along = (r(seed, 10 + k) - 0.5) * length;
            double side = k == 0 ? -1.0 : 1.0;
            double a = Math.atan2(fz, fx) + side * (0.7 + 0.5 * r(seed, 30 + k));
            fissure(sink, x + fx * along, y, z + fz * along, Math.cos(a), Math.sin(a), width * (0.4 + 0.25 * r(seed, 40 + k)), width * 0.07,
                open, glow * 0.8, bleed * 0.4, alpha, seed + 50 * (k + 1));
        }
        // slabs of earth heaved up from its lips, leaning out
        double rise = ease(age / 5.0) * (1.0 - smooth((age - (life - 22.0)) / 20.0));
        for (int k = 0; k < 2; k++) {
            double side = (k == 0 ? -1.0 : 1.0);
            double along = (r(seed, 60 + k) - 0.5) * length * 0.6;
            double across = side * width * (0.28 + 0.1 * r(seed, 70 + k));
            slab(sink, x + fx * along + sx * across, y, z + fz * along + sz * across, sx * side + fx * (r(seed, 75 + k) - 0.5) * 0.6,
                sz * side + fz * (r(seed, 75 + k) - 0.5) * 0.6, length * (0.55 + 0.3 * r(seed, 80 + k)), 1.2 + 1.0 * r(seed, 85 + k),
                0.45, 0.35 + 0.35 * r(seed, 90 + k), rise, seed + 95 + k, 1.0);
        }
        // sand blasted up as it opens (from every other stretch)
        if (r(seed, 99) < 0.5) {
                jet(sink, x + fx * (r(seed, 100) - 0.5) * length, y, z + fz * (r(seed, 100) - 0.5) * length, 3.5 + 2.0 * r(seed, 101), age, 26.0,
                seed + 102);
        }
        // stone thrown up and raining back
        for (int k = 0; k < 5; k++) {
            double along = (r(seed, 110 + k) - 0.5) * length;
            double across = (r(seed, 120 + k) - 0.5) * width * 0.5;
            double up = 0.4 + 0.3 * r(seed, 130 + k);
            double outward = (r(seed, 140 + k) - 0.5) * 0.18;
            thrown(sink, x + fx * along + sx * across, y + 0.3, z + fz * along + sz * across, sx * outward, up, sz * outward,
                0.3 + 0.4 * r(seed, 150 + k), age, seed + 160 + k, k % 3 == 0 ? ROCK : EARTH, 1.0);
        }
        // the dust rolling up off it
        double dustAlpha = clamp((age - 4.0) / 6.0) * clamp((life - age) / 24.0);
        double along0 = (r(seed, 170) - 0.5) * length;
        double across0 = (r(seed, 180) < 0.5 ? -0.5 : 0.5) * width;
        dust(sink, x + fx * along0 + sx * across0, y + 0.3 + Math.min(1.2, age * 0.03), z + fz * along0 + sz * across0, 0.5 + 0.02 * age,
            0.3, 0.3 * dustAlpha, age, seed + 190);
        // the dark red energy leaking up out of it as it cools
        for (int k = 0; k < 2; k++) {
            double along = (r(seed, 200 + k) - 0.5) * length;
            leak(sink, x + fx * along, y, z + fz * along, 1.0 + 1.2 * r(seed, 210 + k), glow * open, age, seed + k);
        }
    }

    /**
     * The ground breaking over the worm running under it at ({@code x}, {@code y}, {@code z}), its way ({@code wx}, {@code wz}),
     * {@code size} across, {@code age} ticks into {@code life}: the ground heaving up in a ring of slabs and falling back, a star of
     * glowing cracks under them, sand sprayed up and clods hopping out, a puff of dirt.
     */
    public static void fracture(FireMesh.Sink sink, double x, double y, double z, double wx, double wz, double size, double age, double life,
                                int seed) {
        if (age < 0.0 || age > life) {
            return;
        }
        double alpha = clamp((life - age) / 20.0);
        double angle = Math.atan2(wz, wx);
        double open = smooth(age / 3.0);
        double glow = 0.4 + 0.6 * Math.max(0.0, 1.0 - age / 18.0);
        disc(sink, x, y, z, 0.0, size * 0.5, BLOOD, 0.45 * glow * alpha, 0.0);
        for (int k = 0; k < 5; k++) {
            double a = angle + Math.PI + (k - 2) * 0.75 + (r(seed, k) - 0.5) * 0.5;
            fissure(sink, x, y, z, Math.cos(a), Math.sin(a), size * (0.6 + 0.5 * r(seed, 10 + k)), 0.28, open, glow * alpha, 0.8 * glow, alpha,
                seed + 40 * k);
        }
        double heave = Math.sin(Math.PI * clamp(age / 18.0));
        for (int k = 0; k < 5; k++) {
            double a = k * 1.2566 + r(seed, 60 + k) * 0.6;
            double rr = size * (0.22 + 0.12 * r(seed, 70 + k));
            slab(sink, x + Math.cos(a) * rr, y, z + Math.sin(a) * rr, Math.cos(a), Math.sin(a), size * (0.3 + 0.15 * r(seed, 80 + k)),
                size * (0.2 + 0.12 * r(seed, 90 + k)), 0.3, 0.6 + 0.4 * r(seed, 95 + k), heave, seed + 100 + k, alpha);
        }
        jet(sink, x, y, z, size * 0.9, age, 18.0, seed + 120);
        for (int k = 0; k < 5; k++) {
            double a = r(seed, 20 + k) * 6.283;
            thrown(sink, x, y + 0.2, z, Math.cos(a) * 0.08, 0.28 + 0.18 * r(seed, 30 + k), Math.sin(a) * 0.08, 0.2 + 0.2 * r(seed, 40 + k),
                age, seed + k, EARTH, 1.0);
        }
    }

    // ------------------------------------------------------------------------------------------------------------ the eruption

    /**
     * Subterranean Horror's eruption at ({@code x}, {@code y}, {@code z}), {@code radius} round, {@code age} ticks into {@code life}: a
     * white-hot flash in a black burst, the ground split open in crimson fissures out to its edge round a black crater, a wall of shock
     * racing out, a ring of slabs thrust up and leaning out, a geyser of sand towering out of the crater and spreading at its top,
     * stone hurled up and raining back, its lightning thrown out.
     */
    public static void eruption(FireMesh.Sink sink, double x, double y, double z, double radius, double age, double life, int seed) {
        if (age < 0.0 || age > life) {
            return;
        }
        double u = age / life;
        double alpha = clamp((life - age) / 18.0);
        double open = ease(age / 6.0);
        double glow = (0.45 + 0.55 * Math.max(0.0, 1.0 - age / 25.0)) * alpha;
        if (age < 7.0) {
            double f = 1.0 - age / 7.0;
            FireMesh.shell(sink, x, y + 1.5, z, 2.0 + age * 0.8, HOT, 0.8 * f, 0.0);
            FireMesh.shell(sink, x, y + 1.5, z, 4.0 + age * 1.6, CRIMSON, 0.35 * f, 0.0);
            FireMesh.shell(sink, x, y + 1.0, z, 1.5 + age * 0.6, BLACK, 0.8 * f, 0.3 * f);
        }
        disc(sink, x, y, z, 0.0, radius * 0.3, BLACK, 0.9 * alpha, 0.6 * alpha);
        disc(sink, x, y, z, radius * 0.28, radius * 0.55, EARTH, 0.7 * alpha, 0.0);
        for (int k = 0; k < 12; k++) {
            double a = k * 6.283 / 12 + r(seed, k) * 0.4;
            fissure(sink, x + Math.cos(a) * radius * 0.25, y, z + Math.sin(a) * radius * 0.25, Math.cos(a), Math.sin(a),
                radius * (0.6 + 0.45 * r(seed, 10 + k)), 0.4, open, glow, 1.8 * glow, alpha, seed + 30 * k);
        }
        double front = radius * 1.25 * ease(age / 10.0);
        double wv = 1.0 - clamp((age - 10.0) / 8.0);
        wall(sink, x, y, z, front, 3.5 * (1.0 - 0.5 * clamp(age / 10.0)), SAND, 0.6 * wv);
        wall(sink, x, y, z, front * 0.95, 1.8, CRIMSON, 0.4 * wv);
        double rise = ease(age / 5.0) * (1.0 - smooth((age - (life - 18.0)) / 16.0));
        for (int k = 0; k < 10; k++) {
            double a = k * 6.283 / 10 + r(seed, 400 + k) * 0.4;
            double rr = radius * (0.38 + 0.12 * r(seed, 410 + k));
            slab(sink, x + Math.cos(a) * rr, y, z + Math.sin(a) * rr, Math.cos(a), Math.sin(a), 2.2 + 1.4 * r(seed, 420 + k),
                2.4 + 2.0 * r(seed, 430 + k), 0.7, 0.45 + 0.35 * r(seed, 440 + k), rise, seed + 450 + k, 1.0);
        }
        // the geyser: a column of sand towering out of the crater, spreading at its top as it falls back
        double column = ease(age / 9.0);
        double fall = clamp((age - 18.0) / (life - 18.0));
        double tall = radius * 1.7 * column * (1.0 - 0.45 * fall);
        double cs = 1.0 - smooth(fall * 1.3);
        if (tall > 0.3 && cs > 0.0) {
            FireMesh.tube(sink, x, y, z, x, y + tall, z, radius * 0.34, radius * 0.2, EARTH, PALE, SAND, 0.5, 0.85 * cs, 0.35, age, seed + 500);
            FireMesh.tube(sink, x, y, z, x, y + tall * 0.7, z, radius * 0.12, radius * 0.05, CRIMSON, EMBER, HOT, 0.6, 0.55 * cs * glow, 0.2,
                age, seed + 501);
            for (int k = 0; k < 6; k++) {
                double a = k * 1.047 + r(seed, 510 + k);
                double spread = radius * (0.2 + 0.5 * fall + 0.15 * column);
                dust(sink, x + Math.cos(a) * spread, y + tall - 0.4 * fall * tall * r(seed, 520 + k), z + Math.sin(a) * spread,
                    radius * (0.25 + 0.15 * column + 0.2 * fall), 0.7, 0.75 * cs, age, seed + 530 + k);
            }
        }
        rocks(sink, x, y + 0.5, z, 1.4, 0.5 + radius * 0.03, age, life, 22, seed + 600);
        if (age < 12.0) {
            for (int k = 0; k < 6; k++) {
                int s = seed + 700 + k * 13;
                double a = k * 1.047 + r(s, 1);
                double d = radius * (0.8 + 0.6 * r(s, 2));
                crackle(sink, x, y + 2.0, z, x + Math.cos(a) * d, y + 1.0 + 4.0 * r(s, 3), z + Math.sin(a) * d, 7, 1.0, 0.12, 1.0 - age / 12.0, s);
            }
        }
        for (int k = 0; k < 10; k++) {
            double a = k * 6.283 / 10 + r(seed, 800 + k);
            double d = front * (0.85 + 0.15 * r(seed, 810 + k));
            dust(sink, x + Math.cos(a) * d, y + 0.6, z + Math.sin(a) * d, 1.2 + 0.04 * age, 0.55, 0.55 * alpha * (1.0 - 0.6 * u), age,
                seed + 820 + k);
        }
    }

    // ------------------------------------------------------------------------------------------------------------ shockwaves

    /**
     * A shockwave over the ground from ({@code x}, {@code y}, {@code z}) out to {@code reach} over {@code spread} ticks, fading by
     * {@code life}: a wall of shock with a band of earth at its foot and dust rolling at its front, stone flung up as it passes. The
     * body slam's ({@code slam}) heavier: a white-hot flash in a black burst, a black crater, crimson fissures racing out under it, two
     * rings of slabs thrust up as it passes and leaning out (sinking back as it fades), sand blasted up in jets, its lightning thrown
     * out.
     */
    public static void wave(FireMesh.Sink sink, double x, double y, double z, double reach, double spread, double age, double life,
                            boolean slam, int seed) {
        if (age < 0.0 || age > life) {
            return;
        }
        double u = clamp(age / spread);
        double front = reach * ease(u);
        double fadeOut = clamp((life - age) / Math.max(1.0, life - spread));
        double wv = 1.0 - clamp((age - spread) / 8.0);
        wall(sink, x, y, z, front, (slam ? 5.5 : 3.5) * (1.0 - 0.6 * u), SAND, 0.65 * wv);
        wall(sink, x, y, z, front * 0.95, slam ? 2.6 : 1.6, slam ? CRIMSON : AIR, 0.4 * wv);
        disc(sink, x, y, z, Math.max(0.0, front - 2.0), front, EARTH, 0.0, 0.6 * wv);
        if (u < 1.0) {
            int puffs = Math.max(10, (int) (front * 1.2));
            for (int k = 0; k < puffs; k++) {
                double a = k * Math.PI * 2.0 / puffs + r(seed, k) * 0.3;
                dust(sink, x + Math.cos(a) * front, y + 0.6, z + Math.sin(a) * front, 0.8 + 0.7 * r(seed, 70 + k), 0.5, 0.55 * (1.0 - u), age,
                    seed + k);
            }
        }
        rocks(sink, x, y, z, slam ? 1.2 : 0.8, slam ? 0.55 : 0.4, age, life, slam ? 24 : 12, seed + 900);
        if (!slam) {
            return;
        }
        if (age < 7.0) {
            double f = 1.0 - age / 7.0;
            FireMesh.shell(sink, x, y + 1.2, z, 3.0 + age * 1.0, HOT, 0.7 * f, 0.0);
            FireMesh.shell(sink, x, y + 1.2, z, 6.0 + age * 2.0, CRIMSON, 0.3 * f, 0.0);
            FireMesh.shell(sink, x, y + 0.8, z, 2.0 + age * 0.8, BLACK, 0.75 * f, 0.3 * f);
        }
        double glow = (0.5 + 0.5 * Math.max(0.0, 1.0 - age / 30.0)) * fadeOut;
        disc(sink, x, y, z, 0.0, reach * 0.2, BLACK, 0.85 * fadeOut, 0.4 * fadeOut);
        for (int k = 0; k < 14; k++) {
            double a = k * Math.PI * 2.0 / 14 + r(seed, 200 + k) * 0.4;
            double length = reach * (0.6 + 0.4 * r(seed, 210 + k));
            fissure(sink, x, y, z, Math.cos(a), Math.sin(a), length, 0.42, Math.min(front, length) / Math.max(1.0E-3, length), glow,
                1.6 * glow, fadeOut, seed + 220 + k);
        }
        // the two rings of slabs, thrust up as the front passes them
        double[] rings = {0.42, 0.82};
        int[] counts = {8, 14};
        for (int ring = 0; ring < 2; ring++) {
            double at = spread * (1.0 - Math.sqrt(1.0 - rings[ring])) + 0.5;
            double rise = ease((age - at) / 4.0) * (1.0 - smooth((age - (life - 20.0)) / 18.0));
            if (rise <= 0.0) {
                continue;
            }
            for (int k = 0; k < counts[ring]; k++) {
                double a = k * 6.283 / counts[ring] + r(seed, 1100 + ring * 20 + k) * 0.3 + ring * 0.4;
                double rr = reach * rings[ring] * (0.92 + 0.16 * r(seed, 1150 + ring * 20 + k));
                double tall = (ring == 0 ? 3.6 : 2.6) * (0.7 + 0.5 * r(seed, 1200 + ring * 20 + k));
                slab(sink, x + Math.cos(a) * rr, y, z + Math.sin(a) * rr, Math.cos(a), Math.sin(a), tall * 0.8, tall, 0.6,
                    0.4 + 0.35 * r(seed, 1250 + ring * 20 + k), rise, seed + 1300 + ring * 20 + k, 1.0);
            }
        }
        for (int k = 0; k < 6; k++) {
            double a = k * 1.047 + r(seed, 1400 + k);
            double d = reach * (0.3 + 0.5 * r(seed, 1410 + k));
            double at = spread * (1.0 - Math.sqrt(1.0 - d / reach));
            jet(sink, x + Math.cos(a) * d, y, z + Math.sin(a) * d, 4.0 + 3.0 * r(seed, 1420 + k), age - at, 26.0, seed + 1430 + k);
        }
        if (age < 14.0) {
            for (int k = 0; k < 5; k++) {
                int s = seed + 1500 + k * 19 + (int) (age / 4.0) * 3;
                double a = r(s, 1) * 6.283;
                double d = front * (0.6 + 0.4 * r(s, 2));
                crackle(sink, x, y + 1.5, z, x + Math.cos(a) * d, y + 0.3 + 3.0 * r(s, 3), z + Math.sin(a) * d, 8, 1.2, 0.13, 1.0 - age / 14.0, s);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------------ the raised hand

    /**
     * Dark red energy gathering on a raised hand at ({@code x}, {@code y}, {@code z}) over the ground {@code ground} (its height from the
     * eye), {@code age} ticks into {@code life}: an orb of it swelling and pulsing round a black heart, two rings of it turning round
     * the orb, its lightning crackling off it, streams of it drawn up out of the ground round the body into the hand, and a ring of
     * cracks glowing open in the ground underfoot.
     */
    public static void glow(FireMesh.Sink sink, double x, double y, double z, double ground, double age, double life, int seed) {
        if (age < 0.0 || age > life + 2.0) {
            return;
        }
        double u = clamp(age / life);
        double end = clamp((life + 2.0 - age) / 2.0);
        double pulse = 0.85 + 0.15 * Math.sin(age * (0.5 + 0.7 * u));
        double orb = (0.2 + 0.26 * u) * pulse;
        FireMesh.shell(sink, x, y, z, orb, BLACK, 0.95 * end, 0.5 * end);
        FireMesh.shell(sink, x, y, z, orb * 1.8, CRIMSON, 0.55 * (0.4 + 0.6 * u) * end, 0.0);
        FireMesh.shell(sink, x, y, z, orb * 2.6, BLOOD, 0.18 * u * end, 0.0);
        for (int k = 0; k < 2; k++) {
            double tilt = k == 0 ? 0.5 : -0.7;
            double spin = age * (0.25 + 0.1 * k) + k * 1.3;
            double ax = Math.cos(spin) * Math.sin(tilt);
            double ay = Math.cos(tilt);
            double az = Math.sin(spin) * Math.sin(tilt);
            FireMesh.ring(sink, x, y, z, ax, ay, az, orb * (1.8 + 0.4 * k), 0.12 + 0.06 * u, 0.0, k == 0 ? EMBER : CRIMSON,
                0.85 * (0.3 + 0.7 * u) * end);
        }
        int bolts = 1 + (int) (3 * u);
        for (int k = 0; k < bolts; k++) {
            int s = seed + 50 + k * 11 + (int) (age / 2.0) * 5;
            double a = r(s, 1) * 6.283;
            double e = (r(s, 2) - 0.5) * 1.6;
            double d = orb * (2.5 + 2.5 * r(s, 3));
            crackle(sink, x, y, z, x + Math.cos(a) * d, y + e * d, z + Math.sin(a) * d, 4, d * 0.2, 0.04, 0.9 * end, s);
        }
        // streams drawn up out of the ground round the body into the hand
        int streams = 6 + (int) (10 * u);
        for (int k = 0; k < streams; k++) {
            double phase = (age * 0.05 + r(seed, k)) % 1.0;
            double a = r(seed, 20 + k) * 6.283 + phase * 1.8;
            double rad = (1.6 + 1.6 * r(seed, 40 + k)) * (1.0 - phase);
            double px = x + Math.cos(a) * rad;
            double py = ground + (y - ground) * phase;
            double pz = z + Math.sin(a) * rad;
            FireMesh.streak(sink, px, py, pz, x - px, (y - ground) * 0.6, z - pz, 0.9, 0.06, k % 2 == 0 ? CRIMSON : EMBER,
                0.85 * Math.sin(Math.PI * phase) * end);
        }
        // the ground underfoot cracking open in a ring of crimson light
        double fx = x;
        double fz = z;
        disc(sink, fx, ground, fz, 0.0, 1.0 + 1.6 * u, BLOOD, 0.5 * u * end, 0.0);
        for (int k = 0; k < 6; k++) {
            double a = k * 1.047 + r(seed, 60 + k) * 0.5;
            fissure(sink, fx + Math.cos(a) * 0.4, ground, fz + Math.sin(a) * 0.4, Math.cos(a), Math.sin(a), 1.4 + 1.4 * r(seed, 70 + k), 0.16,
                smooth(u * 1.4), 0.4 + 0.6 * u, 0.5 * u, end, seed + 80 + k);
        }
    }
}

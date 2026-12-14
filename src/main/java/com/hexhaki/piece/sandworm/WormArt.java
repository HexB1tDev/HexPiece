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
 * ring of stone fangs snapping shut, the ambush's sinking whirlpool, the bulge of sand over the worm swimming under it (where it is,
 * never a trail), the eruption's sand geyser, the shockwaves with rings of stone thrust up as they pass, and the dark energy gathering
 * on a raised hand. Pure: every point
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
        // the drawn funnel is narrower than the cone it pulls from, so it reads as a funnel out ahead and never wraps round its user
        boolean maw = reach > 25.0;
        double tan = (maw ? 0.8 : 0.55) * Math.tan(Math.acos(Math.max(0.2, Math.min(0.999, wide))));
        double gather = smooth(age / Math.max(1.0, charge));
        double suck = clamp((age - charge) / 6.0) * on;
        double big = reach / 20.0;
        // the throat: a small black heart in the palm (in the maw, as wide as the mouth), a crimson glow and a thin hot disc turning
        // round it facing out, its lightning crackling close round it
        double core = (maw ? 0.7 + 0.5 * gather : 0.07 + 0.11 * gather) * (0.92 + 0.08 * Math.sin(age * 0.9));
        double lead = maw ? 0.8 : 0.3; // the funnel starts this far out ahead of the throat
        FireMesh.shell(sink, x, y, z, core, BLACK, 0.95 * on, 0.6 * on);
        FireMesh.shell(sink, x, y, z, core * 2.1, CRIMSON, 0.4 * on, 0.0);
        for (int k = 0; k < 3; k++) {
            FireMesh.ring(sink, x + ux * 0.04 * k, y + uy * 0.04 * k, z + uz * 0.04 * k, ux, uy, uz, core * (1.5 + 0.55 * k), core * (0.3 + 0.12 * k),
                -0.15 * core, k == 0 ? HOT : k == 1 ? EMBER : CRIMSON, (0.8 - 0.2 * k) * on * Math.max(0.35, gather));
        }
        if (maw && suck < 1.0) {
            // while it gathers: rings of crimson closing on the maw from round the head, so the charge shows from behind it too
            for (int k = 0; k < 3; k++) {
                double ph = (age * 0.1 + k / 3.0) % 1.0;
                FireMesh.ring(sink, x, y, z, ux, uy, uz, core * (5.5 - 4.0 * ph), core * 0.45, 0.3 * core, k % 2 == 0 ? CRIMSON : EMBER,
                    0.6 * (1.0 - suck) * Math.sin(Math.PI * ph) * on);
            }
        }
        int bolts = maw ? 4 : 3;
        for (int k = 0; k < bolts; k++) {
            int s = seed + 500 + k * 31 + (int) (age / 3.0) * 7;
            double a = r(s, 1) * 6.283;
            double d = core * (2.0 + 2.0 * r(s, 2)) * (1.0 + 0.5 * gather);
            double ex = x + (b[0] * Math.cos(a) + b[3] * Math.sin(a)) * d + ux * d * 0.5;
            double ey = y + (b[1] * Math.cos(a) + b[4] * Math.sin(a)) * d + uy * d * 0.5;
            double ez = z + (b[2] * Math.cos(a) + b[5] * Math.sin(a)) * d + uz * d * 0.5;
            crackle(sink, x, y, z, ex, ey, ez, 5, d * 0.18, maw ? 0.08 : 0.025, (0.5 + 0.5 * gather) * on * (0.6 + 0.4 * r(s, 3)), s);
        }
        // the spiral funnel: bands of wind and sand wound round the cone, turning inward
        int bands = maw ? 6 : 4;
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
                double depth = lead + (reach - lead) * t;
                double rad = Math.max(core * 1.4, depth * tan);
                double a = start + turns * 6.283 * t;
                double cos = Math.cos(a);
                double sin = Math.sin(a);
                double ox = b[0] * cos + b[3] * sin;
                double oy = b[1] * cos + b[4] * sin;
                double oz = b[2] * cos + b[5] * sin;
                // the band lies across the cone's skin (its width round the axis), so it shows from behind the mouth as from the side
                double half = (maw ? 0.35 : 0.04) + depth * (0.07 + 0.03 * big);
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
                    // the maw's: sand and dark earth in turn, so the spiral stands out against the sky and the ground alike
                    int far = maw ? (k % 2 == 0 ? FireMesh.mix(SAND, PALE, 0.4) : EARTH) : k % 2 == 0 ? SAND : FireMesh.mix(SAND, PALE, 0.5);
                    int c = FireMesh.argb((maw ? 0.95 : k % 2 == 0 ? 0.85 : 0.7) * fade, FireMesh.mix(BLOOD, far, clamp(tt * 2.0)));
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
            FireMesh.streak(sink, px, py, pz, x - px, y - py, z - pz, 2.0 + 2.2 * big, 0.1 + 0.07 * big, k % 3 == 0 ? AIR : SAND,
                0.9 * strength);
        }
        if (suck <= 0.0) {
            return;
        }
        // rings of warped air closing on its mouth
        for (int k = 0; k < 5; k++) {
            double phase = (age * 0.05 + k * 0.2) % 1.0;
            double depth = reach * 0.9 * (1.0 - phase);
            if (depth < lead + 1.0) {
                continue; // they close out ahead, never round the user
            }
            double rad = depth * tan * 0.85;
            FireMesh.ring(sink, x + ux * depth, y + uy * depth, z + uz * depth, ux, uy, uz, rad, 0.35 + 0.35 * big, -0.5, k % 2 == 0 ? AIR : SAND,
                0.22 * suck * Math.sin(Math.PI * phase));
        }
        // dust and rocks drawn in
        int bits = maw ? 36 : 20;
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
            // what nears the throat shrinks into it, and no cloud hangs in front of its user's view
            double near = clamp((depth - lead) / (maw ? 6.0 : 3.0));
            if (k % 2 == 0) {
                FireMesh.shard(sink, px, py, pz, (0.25 + 0.4 * r(seed, 170 + k)) * (maw ? 1.6 : 1.0) * (0.2 + 0.8 * near), age * 0.3 + k, seed + k,
                    k % 4 == 0 ? ROCK : EARTH, s);
            } else {
                dust(sink, px, py, pz, 0.6 + 0.7 * big * r(seed, 180 + k), 0.6, 0.75 * s * near * near, age, seed + k);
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
            FireMesh.ring(sink, x + fx * d, y, z + fz * d, fx, 0.0, fz, 0.9 + d * 0.6, 1.3 - 0.15 * k, 0.6, k % 2 == 0 ? CRIMSON : SAND,
                (0.95 - 0.12 * k) * (1.0 - u) * gone);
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
        // a burst of sand blown out ahead in a cone
        for (int k = 0; k < 14; k++) {
            double a = r(seed, k) * 6.283;
            double e = (r(seed, 20 + k) - 0.3) * 1.2;
            double d = reach * out * (0.35 + 1.1 * r(seed, 40 + k));
            double px = x + (fx * 0.85 + Math.cos(a) * 0.45) * d;
            double py = y + e * d * 0.3;
            double pz = z + (fz * 0.85 + Math.sin(a) * 0.45) * d;
            dust(sink, px, py, pz, 0.6 + 0.9 * u + 0.25 * r(seed, 50 + k), 0.55 + 0.3 * r(seed, 60 + k), 0.75 * gone * (1.0 - 0.55 * u), age,
                seed + k);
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

    // ------------------------------------------------------------------------------------------------------------ the fangs

    static final double[] HORN = new double[4 * 5 * 3 + 3];
    static final double[] HORN_C = new double[4 * 3];

    /**
     * A great fang of stone out of the ground at ({@code x}, {@code y}, {@code z}), leaning in along ({@code ox}, {@code oz}) (flat, unit)
     * by {@code tilt} radians from upright and curling in another {@code curl} toward its tip: {@code length} long and {@code thick} round at
     * its root, five-sided, {@code rise} (0 to 1) how much of it is out; earth at its root to bone-pale at its point, lit from above.
     */
    static void horn(FireMesh.Sink sink, double x, double y, double z, double ox, double oz, double tilt, double curl, double length,
                     double thick, double rise, int seed, double alpha) {
        if (alpha < 0.004 || rise <= 0.01) {
            return;
        }
        double len = length * rise;
        double cx = x;
        double cy = y - 0.15;
        double cz = z;
        double sx = -oz;
        double sz = ox;
        int rings = 4;
        for (int j = 0; j < rings; j++) {
            double t = j / (double) rings;
            double a = tilt + curl * t;
            // the local way along the fang: up, leaning in by a
            double ux = ox * Math.sin(a);
            double uy = Math.cos(a);
            double uz = oz * Math.sin(a);
            // a frame square to it: the side (sx, 0, sz) and n = side x way
            double nx = uy * sz;
            double ny = uz * sx - ux * sz;
            double nz = -uy * sx;
            double rad = thick * Math.pow(1.0 - t, 0.85) * (0.9 + 0.2 * r(seed, j));
            for (int i = 0; i < 5; i++) {
                double q = i * 1.2566 + r(seed, 10 + i) * 0.2;
                double c = Math.cos(q) * rad;
                double s = Math.sin(q) * rad;
                int k = (j * 5 + i) * 3;
                HORN[k] = cx + sx * c + nx * s;
                HORN[k + 1] = cy + ny * s;
                HORN[k + 2] = cz + sz * c + nz * s;
            }
            HORN_C[j * 3] = cx;
            HORN_C[j * 3 + 1] = cy;
            HORN_C[j * 3 + 2] = cz;
            cx += ux * len / rings;
            cy += uy * len / rings;
            cz += uz * len / rings;
        }
        int tip = rings * 5 * 3;
        HORN[tip] = cx;
        HORN[tip + 1] = cy;
        HORN[tip + 2] = cz;
        for (int j = 0; j < rings; j++) {
            double t0 = j / (double) rings;
            double t1 = (j + 1) / (double) rings;
            int c0 = t0 < 0.25 ? FireMesh.mix(EARTH, ROCK, t0 * 4.0) : FireMesh.mix(ROCK, PALE, (t0 - 0.25) / 0.75);
            int c1 = t1 < 0.25 ? FireMesh.mix(EARTH, ROCK, t1 * 4.0) : FireMesh.mix(ROCK, PALE, (t1 - 0.25) / 0.75);
            for (int i = 0; i < 5; i++) {
                int a0 = (j * 5 + i) * 3;
                int a1 = (j * 5 + (i + 1) % 5) * 3;
                boolean last = j == rings - 1;
                int b0 = last ? tip : ((j + 1) * 5 + i) * 3;
                int b1 = last ? tip : ((j + 1) * 5 + (i + 1) % 5) * 3;
                // its facet's light: its normal (turned outward from the axis) against a light from above and a little ahead
                double ex = HORN[a1] - HORN[a0];
                double ey = HORN[a1 + 1] - HORN[a0 + 1];
                double ez = HORN[a1 + 2] - HORN[a0 + 2];
                double fx = HORN[b0] - HORN[a0];
                double fy = HORN[b0 + 1] - HORN[a0 + 1];
                double fz = HORN[b0 + 2] - HORN[a0 + 2];
                double nx = ey * fz - ez * fy;
                double ny = ez * fx - ex * fz;
                double nz = ex * fy - ey * fx;
                double ox2 = HORN[a0] - HORN_C[j * 3];
                double oy2 = HORN[a0 + 1] - HORN_C[j * 3 + 1];
                double oz2 = HORN[a0 + 2] - HORN_C[j * 3 + 2];
                if (nx * ox2 + ny * oy2 + nz * oz2 < 0.0) {
                    nx = -nx;
                    ny = -ny;
                    nz = -nz;
                }
                double nl = Math.max(1.0E-9, Math.sqrt(nx * nx + ny * ny + nz * nz));
                double lit = 0.42 + 0.58 * Math.max(0.0, (nx * 0.35 + ny * 0.85 + nz * 0.4) / (nl * 1.0));
                int ca = FireMesh.argb(alpha, FireMesh.mix(0, c0, lit));
                int cb = FireMesh.argb(alpha, FireMesh.mix(0, c1, lit));
                FireMesh.quad(sink, HORN[a0], HORN[a0 + 1], HORN[a0 + 2], ca, HORN[a1], HORN[a1 + 1], HORN[a1 + 2], ca, HORN[b1], HORN[b1 + 1],
                    HORN[b1 + 2], cb, HORN[b0], HORN[b0 + 1], HORN[b0 + 2], cb);
            }
        }
    }

    /**
     * Sandworm Fangs at ({@code x}, {@code y}, {@code z}) on the ground, {@code radius} round, {@code age} ticks into {@code life}: for
     * its first ticks the ground darkens in a ring and the abyss's crimson wells up round it; then a ring of great stone fangs bursts out
     * of it leaning outward like a gaping maw and, {@code snap} ticks in, slams shut over its middle (a white-hot flash where the points
     * meet, a ring of shock, sand blasted up, stone thrown); they stand locked, then crumble back into the ground. All of it where it
     * strikes: nothing runs to it over the ground.
     */
    public static void fangs(FireMesh.Sink sink, double x, double y, double z, double radius, double snap, double age, double life, int seed) {
        if (age < 0.0 || age > life) {
            return;
        }
        double warn = smooth(age / 2.0);
        double gone = clamp((life - age) / 12.0);
        double glow = (0.5 + 0.5 * Math.max(0.0, 1.0 - Math.max(0.0, age - snap) / 18.0)) * gone;
        // the ground giving way: a dark ring with the crimson welling up round it, the middle sinking black
        disc(sink, x, y, z, 0.0, radius * 0.55, BLACK, 0.75 * warn * gone, 0.35 * warn * gone);
        disc(sink, x, y + 0.004, z, radius * 0.5, radius * 1.15, BLOOD, 0.55 * warn * glow, 0.0);
        disc(sink, x, y + 0.008, z, radius * 0.75, radius * 1.0, CRIMSON, 0.5 * warn * glow, 0.0);
        int teeth = 9;
        // out (leaning outward, open) from tick 1.5, then shut over the middle on the snap, sinking back as it fades
        double out = ease((age - 1.5) / (snap - 1.5));
        double shut = smooth((age - (snap - 1.2)) / 1.4);
        double sink0 = 1.0 - smooth((age - (life - 12.0)) / 10.0);
        double rise = out * sink0;
        for (int k = 0; k < teeth; k++) {
            double a = k * 6.283 / teeth + (r(seed, k) - 0.5) * 0.25;
            double rr = radius * (0.95 + 0.1 * r(seed, 20 + k));
            double bx = x + Math.cos(a) * rr;
            double bz = z + Math.sin(a) * rr;
            double length = radius * (1.05 + 0.3 * r(seed, 40 + k));
            double tilt = -0.3 + (0.95 + 0.12 * r(seed, 60 + k)) * shut;
            horn(sink, bx, y, bz, -Math.cos(a), -Math.sin(a), tilt, 0.35 + 0.25 * shut, length, radius * (0.17 + 0.05 * r(seed, 80 + k)), rise,
                seed + 100 + k, 1.0);
            // a heap of torn earth round each root
            dust(sink, bx, y + 0.3, bz, 0.5 + 0.25 * radius * rise, 0.25, 0.45 * rise * gone, age, seed + 120 + k);
        }
        // the snap: a white-hot flash where the points meet, a ring of shock out of it, the crimson flaring up out of the pit
        double since = age - snap;
        if (since >= 0.0 && since < 7.0) {
            double f = 1.0 - since / 7.0;
            double top = y + radius * 0.75;
            FireMesh.shell(sink, x, top, z, 0.8 + since * 0.5, HOT, 0.85 * f, 0.0);
            FireMesh.shell(sink, x, top, z, 1.8 + since * 1.1, CRIMSON, 0.45 * f, 0.0);
            FireMesh.ring(sink, x, top, z, 0.0, 1.0, 0.0, radius * (0.4 + 0.25 * since), 0.5, 0.2, AIR, 0.6 * f);
            wall(sink, x, y, z, radius * (1.0 + 0.3 * since), 2.2 * f + 0.2, SAND, 0.5 * f);
        }
        if (since >= 0.0) {
            jet(sink, x, y, z, radius * 1.3, since, 24.0, seed + 300);
            rocks(sink, x, y + 0.4, z, 0.8, 0.45, since, life - snap, 12, seed + 320);
            // the abyss's light still welling up between the shut fangs
            FireMesh.shell(sink, x, y + radius * 0.3, z, radius * 0.55, CRIMSON, 0.0, 0.3 * glow);
            if (since < 10.0) {
                for (int k = 0; k < 4; k++) {
                    int s = seed + 400 + k * 13;
                    double a = k * 1.571 + r(s, 1);
                    double d = radius * (1.0 + 0.6 * r(s, 2));
                    crackle(sink, x, y + radius * 0.7, z, x + Math.cos(a) * d, y + 0.3, z + Math.sin(a) * d, 6, 0.6, 0.07,
                        1.0 - since / 10.0, s);
                }
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------------ the ambush's pit

    /**
     * The Abyssal Ambush's whirlpool at ({@code x}, {@code y}, {@code z}), {@code radius} round, {@code age} ticks into {@code life},
     * pulling for {@code pull} ticks: the ground caves into a great turning pit of sand, arms of it spiralling into a black throat with the
     * abyss's crimson burning at its bottom, a lip of sand heaved up round its edge, dust and stone drawn round and in, sand pouring over
     * the rim; it closes over once the worm bursts out of it.
     */
    public static void pit(FireMesh.Sink sink, double x, double y, double z, double radius, double pull, double age, double life, int seed) {
        if (age < 0.0 || age > life) {
            return;
        }
        double open = ease(age / 6.0);
        double on = open * clamp((life - age) / 10.0);
        double r = radius * (0.35 + 0.65 * open);
        // the bowl: churned sand, darker and darker in to the throat
        disc(sink, x, y - 0.01, z, r * 0.3, r * 1.05, SAND, 0.0, 0.0);
        disc(sink, x, y - 0.012, z, r * 0.6, r * 1.08, PALE, 0.8 * on, 0.0);
        disc(sink, x, y - 0.008, z, r * 0.25, r * 0.65, SAND, 0.9 * on, 0.8 * on);
        disc(sink, x, y - 0.004, z, 0.0, r * 0.3, EARTH, 0.95 * on, 0.9 * on);
        whirlpool(sink, x, y, z, r, age * 1.4, on, seed);
        whirlpool(sink, x, y + 0.01, z, r * 0.92, age * 1.4 + 9.0, 0.8 * on, seed + 1);
        // the throat: black, the crimson burning at its bottom
        FireMesh.shell(sink, x, y - 0.3, z, r * 0.2, BLACK, 0.9 * on, 0.6 * on);
        FireMesh.shell(sink, x, y + 0.2, z, r * 0.35, CRIMSON, 0.3 * on, 0.0);
        disc(sink, x, y + 0.01, z, r * 0.15, r * 0.45, BLOOD, 0.55 * on, 0.0);
        // the lip of sand heaved up round its edge
        wall(sink, x, y, z, r * 1.02, 1.2 + 0.6 * Math.sin(age * 0.4), SAND, 0.45 * on);
        for (int k = 0; k < 12; k++) {
            double a = k * 0.5236 + age * 0.05 + r(seed, 500 + k) * 0.3;
            dust(sink, x + Math.cos(a) * r, y + 0.5, z + Math.sin(a) * r, 0.9 + 0.4 * r(seed, 510 + k), 0.6, 0.45 * on, age, seed + 520 + k);
        }
        // sand pouring in over the rim in spiralling streams
        for (int k = 0; k < 28; k++) {
            double lifeK = 14.0 + 6.0 * r(seed, 600 + k);
            double phase = ((age + r(seed, 610 + k) * lifeK) % lifeK) / lifeK;
            double a = r(seed, 620 + k) * 6.283 + phase * 3.2;
            double rad = r * (1.05 - 0.9 * phase);
            double px = x + Math.cos(a) * rad;
            double pz = z + Math.sin(a) * rad;
            double ta = a + 1.2;
            FireMesh.streak(sink, px, y + 0.25 - 0.4 * phase, pz, Math.cos(ta) * rad - (px - x) * 0.6, -0.15, Math.sin(ta) * rad - (pz - z) * 0.6,
                1.8 + 1.2 * (1.0 - phase), 0.12, k % 3 == 0 ? PALE : SAND, 0.8 * on * Math.sin(Math.PI * phase));
        }
        // stone drawn round and in, sinking
        for (int k = 0; k < 10; k++) {
            double lifeK = 18.0 + 8.0 * r(seed, 700 + k);
            double phase = ((age + r(seed, 710 + k) * lifeK) % lifeK) / lifeK;
            double a = r(seed, 720 + k) * 6.283 + phase * 4.0;
            double rad = r * (0.95 - 0.8 * phase);
            FireMesh.shard(sink, x + Math.cos(a) * rad, y + 0.3 - 0.8 * phase, z + Math.sin(a) * rad, 0.35 + 0.4 * r(seed, 730 + k),
                age * 0.3 + k, seed + 740 + k, k % 3 == 0 ? ROCK : EARTH, on * Math.sin(Math.PI * phase));
        }
        // the abyss's lightning flickering in its throat while it pulls
        if (age < pull) {
            for (int k = 0; k < 2; k++) {
                int s = seed + 800 + k * 7 + (int) (age / 3.0) * 11;
                double a = r(s, 1) * 6.283;
                double d = r * (0.3 + 0.4 * r(s, 2));
                crackle(sink, x, y - 0.2, z, x + Math.cos(a) * d, y + 1.5 + 2.0 * r(s, 3), z + Math.sin(a) * d, 5, 0.5, 0.06, 0.8 * on, s);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------------ the worm under the ground

    /**
     * Where the SandWorm swims under the ground, at ({@code x}, {@code y}, {@code z}) heading ({@code fx}, {@code fz}) (flat, unit), drawn
     * where it is now and nothing behind it: the ground heaving in a long ridge over its back, the black crown of its skull cutting up
     * through the sand like a fin with the crimson glowing at its roots, sand breaking in a bow wave ahead and sprayed off both flanks,
     * stones tumbling on the ridge. {@code time} in ticks.
     */
    public static void mound(FireMesh.Sink sink, double x, double y, double z, double fx, double fz, double time, int seed) {
        double fl = Math.max(1.0E-4, Math.sqrt(fx * fx + fz * fz));
        fx /= fl;
        fz /= fl;
        double sx = -fz;
        double sz = fx;
        disc(sink, x - fx * 1.0, y, z - fz * 1.0, 0.0, 4.6, EARTH, 0.65, 0.0);
        disc(sink, x, y + 0.005, z, 0.0, 2.0, BLOOD, 0.45, 0.0);
        disc(sink, x + fx * 0.6, y + 0.01, z + fz * 0.6, 0.0, 3.0, SAND, 0.8, 0.0);
        // the ridge: churning sand heaped over its back, highest over the skull
        for (int k = 0; k < 10; k++) {
            double along = 2.6 - k * 0.85;
            double hump = 1.0 - Math.abs(along - 0.8) / 6.0;
            double wob = Math.sin(time * 0.5 + k * 1.7) * 0.25;
            double lift = 0.35 + 0.5 * hump + 0.12 * Math.sin(time * 0.6 + k);
            dust(sink, x + fx * along + sx * wob, y + lift, z + fz * along + sz * wob, 0.75 + 0.75 * hump, 0.55 + 0.25 * hump, 0.7, time,
                seed + k);
        }
        // the crown cutting up through the sand: black spines leaning back, crimson at their roots
        FireMesh.shell(sink, x + fx * 0.4, y + 0.6, z + fz * 0.4, 2.2, CRIMSON, 0.22, 0.0);
        for (int k = 0; k < 5; k++) {
            double along = 1.6 - k * 0.75;
            double off = (k % 2 == 0 ? 0.0 : (k % 4 == 1 ? 0.7 : -0.7));
            double tall = (4.8 - 0.6 * k) * (0.85 + 0.15 * Math.sin(time * 0.45 + k * 1.3));
            double bx = x + fx * along + sx * off;
            double bz = z + fz * along + sz * off;
            double mx = bx - fx * tall * 0.25 + sx * off * 0.2;
            double mz = bz - fz * tall * 0.25 + sz * off * 0.2;
            double tx = bx - fx * tall * 0.65 + sx * off * 0.5;
            double tz = bz - fz * tall * 0.65 + sz * off * 0.5;
            FireMesh.tube(sink, bx, y - 0.2, bz, mx, y + tall * 0.55, mz, 0.6 - 0.05 * k, 0.34 - 0.03 * k, BLOOD, BLACK, CRIMSON, 0.35, 1.0,
                0.12, time, seed + 40 + k);
            FireMesh.tube(sink, mx, y + tall * 0.55, mz, tx, y + tall, tz, 0.34 - 0.03 * k, 0.03, BLACK, BLACK, BLOOD, 0.3, 1.0, 0.1, time,
                seed + 50 + k);
        }
        // the sand breaking in a bow wave ahead of it
        for (int k = 0; k < 11; k++) {
            double a = (k - 5) * 0.24;
            double px = x + fx * 3.4 * Math.cos(a) + sx * 3.4 * Math.sin(a);
            double pz = z + fz * 3.4 * Math.cos(a) + sz * 3.4 * Math.sin(a);
            double lift = 0.9 + 0.4 * Math.sin(time * 0.8 + k * 2.1);
            FireMesh.streak(sink, px, y + lift * 0.5, pz, fx * Math.cos(a) + sx * Math.sin(a), 1.4, fz * Math.cos(a) + sz * Math.sin(a), lift + 0.8,
                0.22, k % 2 == 0 ? PALE : SAND, 0.85);
        }
        for (int k = 0; k < 3; k++) {
            double a = (k - 1) * 0.6;
            dust(sink, x + fx * 3.0 * Math.cos(a) + sx * 3.0 * Math.sin(a), y + 0.7, z + fz * 3.0 * Math.cos(a) + sz * 3.0 * Math.sin(a), 0.9, 0.8,
                0.55, time, seed + 70 + k);
        }
        // sand sprayed off both flanks as it ploughs through
        for (int k = 0; k < 24; k++) {
            double lifeK = 9.0 + 4.0 * r(seed, 60 + k);
            double phase = ((time + r(seed, 90 + k) * lifeK) % lifeK) / lifeK;
            double side = k % 2 == 0 ? 1.0 : -1.0;
            double start = 2.4 - 3.0 * r(seed, 120 + k);
            double px = x + fx * (start - phase * 1.2) + sx * side * (1.6 + 3.0 * phase);
            double pz = z + fz * (start - phase * 1.2) + sz * side * (1.6 + 3.0 * phase);
            double py = y + 0.4 + 2.4 * phase * (1.0 - phase) * 2.0;
            FireMesh.streak(sink, px, py, pz, sx * side - fx * 0.3, 0.6 - 1.2 * phase, sz * side - fz * 0.3, 1.4, 0.13, k % 3 == 0 ? PALE : SAND,
                0.8 * Math.sin(Math.PI * phase));
        }
        // stones tumbling on the ridge
        for (int k = 0; k < 6; k++) {
            double along = 2.0 - k * 1.0;
            double bob = Math.abs(Math.sin(time * 0.35 + k * 1.9));
            FireMesh.shard(sink, x + fx * along + sx * (r(seed, 150 + k) - 0.5) * 3.0, y + 0.6 + 0.9 * bob, z + fz * along + sz * (r(seed, 150 + k)
                - 0.5) * 3.0, 0.3 + 0.2 * r(seed, 160 + k), time * 0.2 + k, seed + 170 + k, k % 2 == 0 ? ROCK : EARTH, 1.0);
        }
    }

    // ------------------------------------------------------------------------------------------------------------ the form's blows

    /**
     * The jaws slamming shut at ({@code x}, {@code y}, {@code z}) facing ({@code fx}, {@code fy}, {@code fz}), {@code size} the maw's
     * radius, {@code age} ticks into {@code life}: a white-hot flash in crimson round a black heart, the two rows of teeth thrown as
     * crescents of shock closing on the middle, a ring of shock round the head racing out wider than it (so it shows from behind the
     * SandWorm as from in front), sand and stone blown out of the bite, its lightning crackling off it.
     */
    public static void snap(FireMesh.Sink sink, double x, double y, double z, double fx, double fy, double fz, double size, double age,
                            double life, int seed) {
        if (age < 0.0 || age > life) {
            return;
        }
        double fl = Math.max(1.0E-6, Math.sqrt(fx * fx + fy * fy + fz * fz));
        fx /= fl;
        fy /= fl;
        fz /= fl;
        // up across the facing, and the side
        double ux = -fx * fy;
        double uy = 1.0 - fy * fy;
        double uz = -fz * fy;
        double ul = Math.sqrt(ux * ux + uy * uy + uz * uz);
        if (ul < 1.0E-4) {
            ux = 1.0;
            uy = 0.0;
            uz = 0.0;
        } else {
            ux /= ul;
            uy /= ul;
            uz /= ul;
        }
        double sx = fy * uz - fz * uy;
        double sy = fz * ux - fx * uz;
        double sz = fx * uy - fy * ux;
        double fade = clamp((life - age) / (life * 0.6));
        if (age < 5.0) {
            double f = 1.0 - age / 5.0;
            FireMesh.shell(sink, x, y, z, size * (0.45 + 0.2 * age), HOT, 0.85 * f, 0.0);
            FireMesh.shell(sink, x, y, z, size * (0.8 + 0.4 * age), CRIMSON, 0.4 * f, 0.0);
            FireMesh.shell(sink, x, y, z, size * 0.3, BLACK, 0.85 * f, 0.4 * f);
        }
        // the teeth: two crescents of shock, above and below, closing on the middle in two ticks and flung out after
        double shut = ease(age / 2.0);
        double out = ease(clamp((age - 2.0) / (life - 2.0)));
        for (int jaw = -1; jaw <= 1; jaw += 2) {
            double off = jaw * size * 0.9 * (1.0 - shut);
            double rad = size * (1.05 + 1.6 * out);
            double cx = x + ux * off + fx * size * 0.5 * out;
            double cy = y + uy * off + fy * size * 0.5 * out;
            double cz = z + uz * off + fz * size * 0.5 * out;
            crescent(sink, cx, cy, cz, fx, fy, fz, ux * jaw, uy * jaw, uz * jaw, sx, sy, sz, rad, size * (0.35 - 0.2 * out), 2.2, PALE,
                0.9 * fade);
            crescent(sink, cx, cy, cz, fx, fy, fz, ux * jaw, uy * jaw, uz * jaw, sx, sy, sz, rad * 1.08, size * 0.18, 2.0, CRIMSON, 0.7 * fade);
        }
        // the ring of shock round the head, racing out past it
        double ring = size * (1.2 + 2.4 * ease(age / (life * 0.55)));
        FireMesh.ring(sink, x, y, z, fx, fy, fz, ring, size * 0.5 * (1.0 - 0.5 * out), -size * 0.25, AIR, 0.55 * fade);
        FireMesh.ring(sink, x, y, z, fx, fy, fz, ring * 0.9, size * 0.22, -size * 0.2, CRIMSON, 0.5 * fade);
        // sand and stone blown out of the bite, forward and round
        for (int k = 0; k < 18; k++) {
            double a = r(seed, 900 + k) * 6.283;
            double cos = Math.cos(a);
            double sin = Math.sin(a);
            double vx = fx * 0.5 + (ux * cos + sx * sin) * 0.8;
            double vy = fy * 0.5 + (uy * cos + sy * sin) * 0.8;
            double vz = fz * 0.5 + (uz * cos + sz * sin) * 0.8;
            double v = size * (0.22 + 0.2 * r(seed, 920 + k));
            double t = age;
            double px = x + vx * v * t;
            double py = y + vy * v * t - 0.5 * GRAVITY * t * t;
            double pz = z + vz * v * t;
            if (k % 3 == 0) {
                FireMesh.shard(sink, px, py, pz, size * (0.1 + 0.08 * r(seed, 940 + k)), age * 0.3 + k, seed + k, k % 2 == 0 ? ROCK : EARTH,
                    fade);
            } else {
                FireMesh.streak(sink, px, py, pz, vx, vy - GRAVITY * t / Math.max(0.1, v), vz, size * 0.6, size * 0.05, k % 2 == 0 ? PALE : SAND,
                    0.85 * fade);
            }
        }
        for (int k = 0; k < 5; k++) {
            double a = k * 1.2566 + r(seed, 960 + k);
            double d = size * (0.6 + 0.9 * ease(age / life));
            dust(sink, x + (ux * Math.cos(a) + sx * Math.sin(a)) * d + fx * size * 0.3, y + (uy * Math.cos(a) + sy * Math.sin(a)) * d,
                z + (uz * Math.cos(a) + sz * Math.sin(a)) * d + fz * size * 0.3, size * (0.35 + 0.25 * ease(age / life)), 0.6, 0.55 * fade,
                age, seed + 970 + k);
        }
        if (age < 8.0) {
            for (int k = 0; k < 4; k++) {
                int s = seed + 980 + k * 17;
                double a = k * 1.5708 + 0.6 * r(s, 1);
                double d = size * (1.8 + 1.4 * r(s, 2));
                crackle(sink, x, y, z, x + (ux * Math.cos(a) + sx * Math.sin(a)) * d + fx * d * 0.3, y + (uy * Math.cos(a) + sy * Math.sin(a)) * d,
                    z + (uz * Math.cos(a) + sz * Math.sin(a)) * d + fz * d * 0.3, 6, size * 0.25, size * 0.05, 1.0 - age / 8.0, s);
            }
        }
    }

    /**
     * A crescent round the axis ({@code ax}, {@code ay}, {@code az}) at ({@code x}, {@code y}, {@code z}): its middle toward ({@code ux},
     * {@code uy}, {@code uz}), {@code sweep} radians end to end through ({@code sx}, {@code sy}, {@code sz}), {@code width} wide at its middle
     * and nothing at its ends, its ends bent back {@code width} along the axis (a bite's row of teeth).
     */
    static void crescent(FireMesh.Sink sink, double x, double y, double z, double ax, double ay, double az, double ux, double uy, double uz,
                         double sx, double sy, double sz, double radius, double width, double sweep, int rgb, double alpha) {
        if (alpha < 0.004 || width < 0.01) {
            return;
        }
        int steps = 18;
        double pix = 0;
        double piy = 0;
        double piz = 0;
        double pox = 0;
        double poy = 0;
        double poz = 0;
        int c = FireMesh.argb(alpha, rgb);
        int e = FireMesh.argb(0.0, rgb);
        for (int i = 0; i <= steps; i++) {
            double t = i / (double) steps;
            double a = (t - 0.5) * sweep;
            double cos = Math.cos(a);
            double sin = Math.sin(a);
            double ox = ux * cos + sx * sin;
            double oy = uy * cos + sy * sin;
            double oz = uz * cos + sz * sin;
            double w = width * Math.sin(Math.PI * t);
            double back = -width * (2.0 * t - 1.0) * (2.0 * t - 1.0);
            double ix = x + ox * (radius - w * 0.5) + ax * back;
            double iy = y + oy * (radius - w * 0.5) + ay * back;
            double iz = z + oz * (radius - w * 0.5) + az * back;
            double qx = x + ox * (radius + w * 0.5) + ax * back;
            double qy = y + oy * (radius + w * 0.5) + ay * back;
            double qz = z + oz * (radius + w * 0.5) + az * back;
            if (i > 0) {
                FireMesh.quad(sink, pix, piy, piz, e, pox, poy, poz, c, qx, qy, qz, c, ix, iy, iz, e);
            }
            pix = ix;
            piy = iy;
            piz = iz;
            pox = qx;
            poy = qy;
            poz = qz;
        }
    }

    /**
     * The tail's sweep round ({@code x}, {@code y}, {@code z}) (the SandWorm's feet) facing ({@code fx}, {@code fz}) (flat), its tip passing
     * {@code from} to {@code to} degrees from the facing (180 behind, more to the left) in the first four of {@code life} ticks: the swept
     * smear of the tail in the air from {@code inner} to {@code outer} blocks out, brightest at its leading edge, a curtain of sand torn
     * up along the tip's path and thrown on the way it swings, dust and stone flung off it. Nothing is left lying on the ground.
     */
    public static void sweep(FireMesh.Sink sink, double x, double y, double z, double fx, double fz, double inner, double outer, double from,
                             double to, double age, double life, int seed) {
        if (age < 0.0 || age > life) {
            return;
        }
        double fl = Math.max(1.0E-6, Math.sqrt(fx * fx + fz * fz));
        fx /= fl;
        fz /= fl;
        double lx = fz;
        double lz = -fx;
        double way = Math.signum(to - from);
        double swing = ease(age / 4.0);
        double lead = from + (to - from) * swing;
        double fade = clamp((life - age) / (life - 4.0));
        double tail = Math.min(Math.abs(to - from), 45.0); // how far back of the leading edge the smear reaches
        int steps = 16;
        for (int i = 0; i < steps; i++) {
            double a0 = lead - way * tail * (1.0 - i / (double) steps);
            double a1 = lead - way * tail * (1.0 - (i + 1) / (double) steps);
            if ((a0 - from) * way < 0.0) {
                continue; // not swept yet
            }
            double w0 = i / (double) steps;
            double w1 = (i + 1) / (double) steps;
            double c0 = Math.cos(Math.toRadians(a0));
            double s0 = Math.sin(Math.toRadians(a0));
            double c1 = Math.cos(Math.toRadians(a1));
            double s1 = Math.sin(Math.toRadians(a1));
            double d0x = fx * c0 + lx * s0;
            double d0z = fz * c0 + lz * s0;
            double d1x = fx * c1 + lx * s1;
            double d1z = fz * c1 + lz * s1;
            // the smear: a fan in the air at the tail's height
            int ca = FireMesh.argb(0.4 * w0 * w0 * fade, FireMesh.mix(SAND, PALE, w0));
            int cb = FireMesh.argb(0.4 * w1 * w1 * fade, FireMesh.mix(SAND, PALE, w1));
            FireMesh.quad(sink, x + d0x * inner, y + 1.2, z + d0z * inner, FireMesh.argb(0.0, SAND), x + d0x * outer, y + 1.2, z + d0z * outer, ca,
                x + d1x * outer, y + 1.2, z + d1z * outer, cb, x + d1x * inner, y + 1.2, z + d1z * inner, FireMesh.argb(0.0, SAND));
            // the curtain of sand torn up along the tip's path
            double rr = outer * 0.94;
            double h0 = 7.5 * w0;
            double h1 = 7.5 * w1;
            int ka = FireMesh.argb(0.75 * w0 * fade, FireMesh.mix(EARTH, SAND, w0));
            int kb = FireMesh.argb(0.75 * w1 * fade, FireMesh.mix(EARTH, SAND, w1));
            FireMesh.quad(sink, x + d0x * rr, y + 0.4, z + d0z * rr, ka, x + d1x * rr, y + 0.4, z + d1z * rr, kb, x + d1x * (rr + 2.0), y + 0.4 + h1,
                z + d1z * (rr + 2.0), FireMesh.argb(0.0, PALE), x + d0x * (rr + 2.0), y + 0.4 + h0, z + d0z * (rr + 2.0), FireMesh.argb(0.0, PALE));
        }
        // a white edge where the tail's tip is now
        if (age < 6.0) {
            double c = Math.cos(Math.toRadians(lead));
            double s = Math.sin(Math.toRadians(lead));
            double dx = fx * c + lx * s;
            double dz = fz * c + lz * s;
            ribbon(sink, x + dx * inner, y + 1.2, z + dz * inner, x + dx * outer * 1.02, y + 1.6, z + dz * outer * 1.02, 0.9, AIR,
                0.7 * (1.0 - age / 6.0));
        }
        // sand, dust and stone thrown off the tip on the way it swings
        for (int k = 0; k < 34; k++) {
            double at = from + (to - from) * r(seed, 1000 + k);
            double when = 4.0 * Math.sqrt(Math.max(0.0, (at - from) / (to - from))); // when the tip passed it
            double t = age - when;
            if (t < 0.0) {
                continue;
            }
            double c = Math.cos(Math.toRadians(at));
            double s = Math.sin(Math.toRadians(at));
            double dx = fx * c + lx * s;
            double dz = fz * c + lz * s;
            // the swing's way at that point (square to the radius, toward the end of the sweep), and out
            double tx = (-fx * s + lx * c) * way;
            double tz = (-fz * s + lz * c) * way;
            double rr = outer * (0.75 + 0.25 * r(seed, 1030 + k));
            double v = 0.45 + 0.35 * r(seed, 1060 + k);
            double vx = (tx * 0.8 + dx * 0.4) * v;
            double vz = (tz * 0.8 + dz * 0.4) * v;
            double vy = 0.6 + 0.55 * r(seed, 1090 + k); // thrown high: up into the rider's view over the body
            double px = x + dx * rr + vx * t;
            double py = y + 0.6 + vy * t - 0.5 * GRAVITY * t * t;
            double pz = z + dz * rr + vz * t;
            if (py < y) {
                continue;
            }
            double show = fade * clamp(1.0 - t / 22.0);
            if (k % 4 == 0) {
                FireMesh.shard(sink, px, py, pz, 0.3 + 0.3 * r(seed, 1120 + k), age * 0.3 + k, seed + k, k % 8 == 0 ? ROCK : EARTH, show);
            } else if (k % 4 == 1) {
                dust(sink, px, py + 0.6, pz, 1.1 + 0.1 * t, 0.65, 0.6 * show, age, seed + 1150 + k);
            } else {
                FireMesh.streak(sink, px, py, pz, vx, vy - GRAVITY * t, vz, 2.4, 0.16, k % 3 == 0 ? PALE : SAND, 0.85 * show);
            }
        }
    }

    /**
     * The tail lash round ({@code x}, {@code y}, {@code z}) (the SandWorm's feet) facing ({@code fx}, {@code fz}): the tail's tip whipping
     * across behind it ({@link #sweep}) to the side it lashes toward ({@code side}: 1 its left, -1 its right), and as it cracks, a sheet
     * of sand flung off the whole flank on that side ({@link #flank}), out where its rider sees it. {@code age} ticks into {@code life}.
     */
    public static void lash(FireMesh.Sink sink, double x, double y, double z, double fx, double fz, double side, double age, double life,
                            int seed) {
        double from = side < 0.0 ? 166.0 : 194.0;
        double to = side < 0.0 ? 196.0 : 164.0;
        sweep(sink, x, y, z, fx, fz, 10.0, 25.0, from, to, age, life, seed);
        flank(sink, x, y, z, fx, fz, side, age - 3.0, life - 3.0, seed + 77);
    }

    /**
     * A sheet of sand flung off the SandWorm's flank on its {@code side} (1 its left, -1 its right) from its feet at ({@code x}, {@code y},
     * {@code z}) facing ({@code fx}, {@code fz}): three crescents of sand in the air along the body, from a little ahead of its skull to
     * its tail, flying out and up from its side over the first seven of {@code life} ticks and coming apart, sand streaming off their
     * edges, dust and stones thrown with them. Nothing lies along the ground.
     */
    public static void flank(FireMesh.Sink sink, double x, double y, double z, double fx, double fz, double side, double age, double life,
                             int seed) {
        if (age < 0.0 || age > life) {
            return;
        }
        double fl = Math.max(1.0E-6, Math.sqrt(fx * fx + fz * fz));
        fx /= fl;
        fz /= fl;
        double ox = fz * side;
        double oz = -fx * side;
        double u = ease(age / 7.0);
        double fade = clamp((life - age) / (life * 0.55));
        int segs = 16;
        for (int layer = 0; layer < 3; layer++) {
            double h = 0.9 + layer * 1.7 + u * (1.2 + 1.4 * layer);
            double out = 2.2 + 10.5 * u * (1.0 - 0.12 * layer);
            double w = (2.6 - 0.45 * layer) * (1.0 + 0.7 * u);
            int mid = layer == 0 ? FireMesh.mix(EARTH, SAND, 0.5) : layer == 1 ? SAND : PALE;
            double alpha = (0.92 - 0.1 * layer) * fade * (1.0 - 0.35 * u);
            double px = 0;
            double pz = 0;
            double pa = 0;
            for (int i = 0; i <= segs; i++) {
                double t = i / (double) segs;
                double along = 5.0 - 27.0 * t;
                double bow = out * (0.7 + 0.3 * Math.sin(Math.PI * t)) + 0.5 * Math.sin(t * 9.0 + layer * 2.0 + age * 0.3);
                double cx = x + fx * along + ox * bow;
                double cz = z + fz * along + oz * bow;
                double a = alpha * Math.sin(Math.PI * t);
                if (i > 0) {
                    int c0 = FireMesh.argb(pa, mid);
                    int c1 = FireMesh.argb(a, mid);
                    int e = FireMesh.argb(0.0, mid);
                    // the band's lower and upper halves, clear at their edges
                    FireMesh.quad(sink, px, y + h - w * 0.5, pz, e, cx, y + h - w * 0.5, cz, e, cx, y + h, cz, c1, px, y + h, pz, c0);
                    FireMesh.quad(sink, px, y + h, pz, c0, cx, y + h, cz, c1, cx + ox * w * 0.4, y + h + w * 0.5, cz + oz * w * 0.4, e,
                        px + ox * w * 0.4, y + h + w * 0.5, pz + oz * w * 0.4, e);
                }
                px = cx;
                pz = cz;
                pa = a;
            }
        }
        // sand streaming off it, dust riding it, stones thrown with it
        for (int k = 0; k < 40; k++) {
            double along = 5.0 - 27.0 * r(seed, 1300 + k);
            double v = 0.9 + 0.8 * r(seed, 1330 + k);
            double vy = 0.25 + 0.45 * r(seed, 1360 + k);
            double t = age;
            double d = 2.0 + v * 10.0 * ease(t / 9.0);
            double py = y + 0.8 + 3.0 * r(seed, 1390 + k) + vy * t - 0.5 * GRAVITY * t * t;
            if (py < y) {
                continue;
            }
            double px = x + fx * along + ox * d;
            double pz = z + fz * along + oz * d;
            double show = fade * clamp(1.0 - t / 20.0);
            if (k % 5 == 0) {
                FireMesh.shard(sink, px, py, pz, 0.35 + 0.35 * r(seed, 1420 + k), age * 0.3 + k, seed + 1450 + k, k % 2 == 0 ? ROCK : EARTH, show);
            } else if (k % 5 == 1 || k % 5 == 3) {
                dust(sink, px, py, pz, 1.1 + 0.12 * t, 0.65, 0.6 * show, age, seed + 1480 + k);
            } else {
                FireMesh.streak(sink, px, py, pz, ox, vy - GRAVITY * t, oz, 2.2, 0.15, k % 3 == 0 ? PALE : SAND, 0.85 * show);
            }
        }
    }

    /**
     * The gust of the tail's sweep all round ({@code x}, {@code y}, {@code z}): a ring of wind and sand in the air racing out to
     * {@code radius} over the first six of {@code life} ticks, sand streaming out off it.
     */
    public static void gust(FireMesh.Sink sink, double x, double y, double z, double radius, double age, double life, int seed) {
        if (age < 0.0 || age > life) {
            return;
        }
        double u = ease(age / 6.0);
        double fade = clamp((life - age) / (life - 4.0));
        double rad = radius * (0.25 + 0.75 * u);
        FireMesh.ring(sink, x, y + 1.4, z, 0, 1, 0, rad, 1.8, 0.6, AIR, 0.45 * fade);
        FireMesh.ring(sink, x, y + 1.1, z, 0, 1, 0, rad * 0.97, 1.0, 0.3, SAND, 0.55 * fade);
        FireMesh.ring(sink, x, y + 2.3, z, 0, 1, 0, rad * 0.9, 0.6, 0.4, PALE, 0.35 * fade);
        for (int k = 0; k < 28; k++) {
            double a = k * 6.283 / 28 + r(seed, 1200 + k) * 0.2;
            double rr = rad * (0.92 + 0.12 * r(seed, 1230 + k));
            double px = x + Math.cos(a) * rr;
            double pz = z + Math.sin(a) * rr;
            double py = y + 0.8 + 1.6 * r(seed, 1260 + k);
            if (k % 5 == 0) {
                dust(sink, px, py, pz, 0.9 + 0.06 * age, 0.6, 0.45 * fade, age, seed + 1290 + k);
            } else {
                FireMesh.streak(sink, px, py, pz, Math.cos(a), 0.1, Math.sin(a), 1.8, 0.11, k % 2 == 0 ? PALE : SAND, 0.8 * fade);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------------ the eruption

    /**
     * The eruption out of the ground (the Sand Dive's breach, the Abyssal Ambush) at ({@code x}, {@code y}, {@code z}), {@code radius} round, {@code age} ticks into {@code life}: a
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
        // the crown of sand flung up round what bursts out: petals of sand thrown up and out in a ring, hollow so that the SandWorm
        // rising out of its middle is never hidden, spreading and falling back
        double column = ease(age / 9.0);
        double fall = clamp((age - 18.0) / (life - 18.0));
        double tall = radius * 1.35 * column * (1.0 - 0.45 * fall);
        double cs = 1.0 - smooth(fall * 1.3);
        if (tall > 0.3 && cs > 0.0) {
            int petals = 16;
            double foot = radius * 0.34;
            double top = radius * (0.62 + 0.4 * fall + 0.1 * column);
            for (int k = 0; k < petals; k++) {
                double a0 = (k + 0.1 * r(seed, 500 + k)) * 6.283 / petals;
                double a1 = a0 + 6.283 / petals * 0.85;
                double h = tall * (0.75 + 0.35 * r(seed, 520 + k));
                int low = FireMesh.argb(0.8 * cs, EARTH);
                int mid = FireMesh.argb(0.65 * cs, SAND);
                int high = FireMesh.argb(0.0, PALE);
                double am = (a0 + a1) * 0.5;
                double rm = (foot + top) * 0.5 + radius * 0.06;
                FireMesh.quad(sink, x + Math.cos(a0) * foot, y, z + Math.sin(a0) * foot, low, x + Math.cos(a1) * foot, y, z + Math.sin(a1) * foot, low,
                    x + Math.cos(a1) * rm, y + h * 0.55, z + Math.sin(a1) * rm, mid, x + Math.cos(a0) * rm, y + h * 0.55, z + Math.sin(a0) * rm, mid);
                FireMesh.quad(sink, x + Math.cos(a0) * rm, y + h * 0.55, z + Math.sin(a0) * rm, mid, x + Math.cos(a1) * rm, y + h * 0.55,
                    z + Math.sin(a1) * rm, mid, x + Math.cos(am + 0.05) * top, y + h, z + Math.sin(am + 0.05) * top, high, x + Math.cos(am - 0.05) * top,
                    y + h, z + Math.sin(am - 0.05) * top, high);
                FireMesh.streak(sink, x + Math.cos(am) * rm, y + h * (0.5 + 0.4 * column), z + Math.sin(am) * rm, Math.cos(am) * 0.4, 1.0 - fall * 1.6,
                    Math.sin(am) * 0.4, radius * 0.35, radius * 0.025, k % 2 == 0 ? PALE : SAND, 0.8 * cs);
            }
            for (int k = 0; k < 8; k++) {
                double a = k * 0.785 + r(seed, 540 + k);
                dust(sink, x + Math.cos(a) * top, y + tall * (0.85 - 0.35 * fall), z + Math.sin(a) * top, radius * (0.13 + 0.08 * column + 0.12 * fall),
                    0.7, 0.65 * cs, age, seed + 550 + k);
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

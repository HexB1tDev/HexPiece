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
package com.hexhaki.piece.sixpowers;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * Six Powers' art in 3D (FireMesh geometry, eye-centred: every point is relative to the camera), pure so the tests and the previews draw
 * it as the game does: Moon Walk's ring of kicked air ({@link #geppo}), the wind round the breakdance while Storm Leg is charged
 * ({@link #charge}) and Storm Leg's blade of cut air in flight ({@link #blade}). Air is drawn pale and cool; with Armament Haki on it
 * is steel-blue at its heart with a white edge. Nothing is laid along the ground: every piece lives in the air where it is made.
 */
public final class SixArt {
    private SixArt() {
    }

    /** Air: its white edge, its pale body, its cool haze; with Haki: the steel heart. */
    public static final int EDGE = 0xFFFFFF;
    public static final int AIR = 0xDDF2FF;
    public static final int HAZE = 0x9CCBEA;
    public static final int STEEL = 0x4A63A8;
    public static final int STEEL_HAZE = 0x7088C8;

    static final double[] B = new double[6];

    static double clamp(double v) {
        return v < 0.0 ? 0.0 : v > 1.0 ? 1.0 : v;
    }

    static double smooth(double v) {
        double u = clamp(v);
        return u * u * (3.0 - 2.0 * u);
    }

    /** A small hash in [0, 1). */
    static double rnd(int seed, int k) {
        int h = seed * 0x9E3779B1 + k * 0x85EBCA77;
        h ^= h >>> 15;
        h *= 0x2C1B3C6D;
        h ^= h >>> 12;
        return (h >>> 8) / (double) (1 << 24);
    }

    // ------------------------------------------------------------------------------------------------------ Moon Walk

    /**
     * Moon Walk's kick at the feet (x, y, z), {@code age} ticks after it: a flat ring of air punched out under the soles and racing
     * outward, a second, quicker one inside it, a flash of compressed air at the sole, and short streaks of air blown down and out.
     * {@code step} (0 the first) turns the streaks so no two kicks look alike.
     */
    public static void geppo(FireMesh.Sink sink, double x, double y, double z, double age, int step, boolean haki, int seed) {
        double life = Geppo.LIFE;
        if (age < 0.0 || age > life) {
            return;
        }
        double u = age / life;
        double out = 1.0 - (1.0 - u) * (1.0 - u);
        double fade = 1.0 - smooth((u - 0.25) / 0.75);
        int body = haki ? STEEL_HAZE : AIR;
        double sole = y - 0.05;
        // the ring punched out under the soles: a low cone opening downward, so it reads from the side as well as from above
        FireMesh.ring(sink, x, sole, z, 0, 1, 0, 0.35 + 1.55 * out, 0.42 - 0.2 * u, -0.22, EDGE, 0.75 * fade);
        FireMesh.ring(sink, x, sole - 0.04, z, 0, 1, 0, 0.3 + 1.7 * out, 0.9 - 0.4 * u, -0.3, body, 0.32 * fade);
        double quick = Math.min(1.0, age / (life * 0.45));
        FireMesh.ring(sink, x, sole + 0.02, z, 0, 1, 0, 0.2 + 0.9 * quick, 0.22, -0.1, EDGE, 0.6 * (1.0 - quick));
        // the compressed air at the sole, for a moment
        if (age < 3.0) {
            double flash = 1.0 - age / 3.0;
            FireMesh.shell(sink, x, sole, z, 0.28 + 0.25 * (1.0 - flash), haki ? STEEL_HAZE : EDGE, 0.35 * flash, 0.55 * flash);
        }
        // streaks of air blown down and out from the sole
        int n = 6;
        double turn = step * 0.7 + rnd(seed, 1) * Math.PI;
        for (int i = 0; i < n; i++) {
            double a = turn + i * Math.PI * 2.0 / n + (rnd(seed, i + 3) - 0.5) * 0.5;
            double dx = Math.cos(a) * 0.85;
            double dz = Math.sin(a) * 0.85;
            double dy = -0.52;
            double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
            double reach = 0.25 + 1.1 * out;
            FireMesh.ray(sink, x + dx / len * reach, sole + dy / len * reach, z + dz / len * reach, dx / len, dy / len, dz / len,
                0.55 + 0.35 * (1.0 - u), 0.07, 0, 0.0, EDGE, 0.55 * fade);
        }
    }

    // ------------------------------------------------------------------------------------------------------ Storm Leg's charge

    /**
     * The wind round the breakdance at the feet (x, y, z) while Storm Leg is charged ({@code charge} 0 to 1), {@code time} in ticks:
     * crescents of air whipped round the body at the height of the legs swept round overhead, more, wider and brighter as it charges,
     * and at a full charge a ring of air pulsing out at the hips.
     */
    /** The lowest and highest the breakdance's wind is whipped round (blocks over the feet). */
    public static final double WIND_LEAST = 0.5;
    public static final double WIND_MOST = 1.3;

    public static void charge(FireMesh.Sink sink, double x, double y, double z, double charge, double time, boolean haki, int seed) {
        charge(sink, x, y, z, charge, time, haki, seed, 0.9);
    }

    /**
     * The same, the wind whipped round at {@code legs} blocks over the feet: where the legs sweep at that moment of the routine (high
     * through the flares, low through the backspin and the hand glide), never lower than {@link #WIND_LEAST} so it stays in the air
     * round the body and never runs along the floor.
     */
    public static void charge(FireMesh.Sink sink, double x, double y, double z, double charge, double time, boolean haki, int seed,
                              double legs) {
        double c = clamp(charge);
        double lift = Math.max(WIND_LEAST, Math.min(WIND_MOST, legs));
        int arcs = 2 + (int) Math.round(3.0 * c);
        double spin = time * 0.75;
        int body = haki ? STEEL : AIR;
        for (int k = 0; k < arcs; k++) {
            double r = 0.95 + 0.9 * c + 0.28 * k;
            double h = y + lift + 0.2 * (k - 1) + 0.08 * Math.sin(time * 0.4 + k);
            double start = -(spin + k * 2.1 + rnd(seed, k) * 0.6);
            double sweep = -(1.6 + 0.9 * c);
            double a = (0.3 + 0.35 * c) * (1.0 - 0.12 * k);
            FireMesh.arc(sink, x, h, z, 0, 1, 0, r, 0.16 + 0.22 * c, start, sweep, 0.12, EDGE, a);
            FireMesh.arc(sink, x, h - 0.03, z, 0, 1, 0, r - 0.05, 0.36 + 0.4 * c, start + 0.12, sweep * 0.9, 0.1, body, a * 0.55);
        }
        if (c >= 0.999) {
            double pulse = (time % 10.0) / 10.0;
            FireMesh.ring(sink, x, y + lift, z, 0, 1, 0, 1.4 + 2.2 * pulse, 0.3, 0.12, haki ? STEEL_HAZE : EDGE, 0.4 * (1.0 - pulse));
        }
    }

    // ------------------------------------------------------------------------------------------------------ Storm Leg's blade

    /**
     * Storm Leg's blade with its centre at (x, y, z), flying along (dx, dy, dz) (unit) with its span along (ax, ay, az) (unit, square to
     * the flight), {@code width} across at its fullest; {@code age} ticks in flight, {@code fade} 0 to 1 as it dies at its end. A crescent
     * lying flat across its flight, its rounded belly leading and its tips swept back (so from behind and above it is an arch flying
     * away): small as it leaves the foot and opening as it goes, its leading edge white and keen, its body pale air swelling behind the
     * edge and thinning to clear at its trailing edge, a short wake of torn air behind it and streaks of air from both tips.
     * Steel-blue at its heart with Armament Haki on.
     */
    public static void blade(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double ax, double ay,
                             double az, double width, double age, double fade, boolean haki, int seed) {
        double live = 1.0 - clamp(fade);
        if (live < 0.02 || width < 0.05) {
            return;
        }
        double w = width * Rankyaku.open(age);
        // the third axis, square to the span and the flight (up, for a blade thrown level)
        double ux = ay * dz - az * dy;
        double uy = az * dx - ax * dz;
        double uz = ax * dy - ay * dx;
        // the blade's plane leans its belly up off the flight by PITCH: (fx, fy, fz) is the way its belly points within its plane,
        // (nx, ny, nz) square to its plane, tipped back toward the thrower
        double lean = Math.toRadians(Rankyaku.PITCH);
        double c = Math.cos(lean);
        double sn = Math.sin(lean);
        double fx = dx * c + ux * sn;
        double fy = dy * c + uy * sn;
        double fz = dz * c + uz * sn;
        double nx = ux * c - dx * sn;
        double ny = uy * c - dy * sn;
        double nz = uz * c - dz * sn;
        int steps = Math.max(14, Math.min(44, (int) (w * 3.5)));
        int heart = haki ? STEEL : AIR;
        int haze = haki ? STEEL_HAZE : HAZE;
        double rim = 0.035 + 0.004 * w;
        double[] prev = null;
        for (int i = 0; i <= steps; i++) {
            double s = -1.0 + 2.0 * i / steps;
            double across = s * w * 0.5;
            double lead = Rankyaku.lead(s, w);
            double m = Rankyaku.moon(s, w);
            double t = Rankyaku.thickness(s) * Math.min(1.0, 0.4 + w / 10.0) * 0.5;
            double lx = x + ax * across + fx * lead;
            double ly = y + ay * across + fy * lead;
            double lz = z + az * across + fz * lead;
            double back = m * 0.35;
            double wake = m + 0.5 + 0.1 * w;
            double[] cur = {
                lx, ly, lz, // the leading edge
                lx - fx * back + nx * t, ly - fy * back + ny * t, lz - fz * back + nz * t, // the body's swell, over
                lx - fx * back - nx * t, ly - fy * back - ny * t, lz - fz * back - nz * t, // and under
                lx - fx * m, ly - fy * m, lz - fz * m, // the trailing edge
                lx - fx * m - dx * (wake - m), ly - fy * m - dy * (wake - m), lz - fz * m - dz * (wake - m), // the wake's end
                live * (1.0 - Math.abs(s) * 0.4)};
            if (prev != null) {
                double ea = prev[15];
                double eb = cur[15];
                int edgeA = FireMesh.argb(0.95 * ea, EDGE);
                int edgeB = FireMesh.argb(0.95 * eb, EDGE);
                int bodyA = FireMesh.argb(0.5 * ea, heart);
                int bodyB = FireMesh.argb(0.5 * eb, heart);
                int tailA = FireMesh.argb(0.1 * ea, heart);
                int tailB = FireMesh.argb(0.1 * eb, heart);
                int hazeA = FireMesh.argb(0.22 * ea, haze);
                int hazeB = FireMesh.argb(0.22 * eb, haze);
                int clearA = FireMesh.argb(0.0, haze);
                int clearB = FireMesh.argb(0.0, haze);
                for (int side = 3; side <= 6; side += 3) {
                    // over and under: from the keen white edge out to the swell, then thinning back to the clear trailing edge
                    FireMesh.quad(sink, prev[0], prev[1], prev[2], edgeA, cur[0], cur[1], cur[2], edgeB, cur[side], cur[side + 1],
                        cur[side + 2], bodyB, prev[side], prev[side + 1], prev[side + 2], bodyA);
                    FireMesh.quad(sink, prev[side], prev[side + 1], prev[side + 2], bodyA, cur[side], cur[side + 1], cur[side + 2], bodyB,
                        cur[9], cur[10], cur[11], tailB, prev[9], prev[10], prev[11], tailA);
                }
                // the leading edge itself, a white rim standing square to the blade so it reads edge-on as well
                FireMesh.quad(sink, prev[0] + nx * rim, prev[1] + ny * rim, prev[2] + nz * rim, edgeA, cur[0] + nx * rim, cur[1] + ny * rim,
                    cur[2] + nz * rim, edgeB, cur[0] - nx * rim, cur[1] - ny * rim, cur[2] - nz * rim, edgeB, prev[0] - nx * rim,
                    prev[1] - ny * rim, prev[2] - nz * rim, edgeA);
                // the wake of torn air trailing from the trailing edge
                FireMesh.quad(sink, prev[9], prev[10], prev[11], hazeA, cur[9], cur[10], cur[11], hazeB, cur[12], cur[13], cur[14], clearB,
                    prev[12], prev[13], prev[14], clearA);
            }
            prev = cur;
        }
        // streaks of air from both tips, trailing back along the flight
        for (int side = -1; side <= 1; side += 2) {
            double s = side * 0.97;
            double across = s * w * 0.5;
            double lead = Rankyaku.lead(s, w);
            FireMesh.ray(sink, x + ax * across + fx * lead, y + ay * across + fy * lead, z + az * across + fz * lead, -dx, -dy, -dz,
                0.9 + 0.12 * w, 0.05 + 0.006 * w, 0, 0.0, EDGE, 0.55 * live);
        }
        // and from the body, broken streaks of air dragged along behind it
        for (int k = 0; k < 3; k++) {
            double s = -0.5 + 0.5 * k + (rnd(seed, k + (int) age * 7) - 0.5) * 0.2;
            double across = s * w * 0.5;
            double lead = Rankyaku.lead(s, w) - Rankyaku.moon(s, w) * 0.6;
            FireMesh.ray(sink, x + ax * across + fx * lead, y + ay * across + fy * lead, z + az * across + fz * lead, -dx, -dy, -dz,
                0.8 + 0.1 * w, 0.05, 2, age * 0.5, AIR, 0.35 * live);
        }
    }

    /**
     * Where Storm Leg's blade cut through a body (x, y, z), flying along (dx, dy, dz), {@code age} ticks after: a white slash across the
     * cut along the blade's span (ax, ay, az), a ring of torn air square to the flight, and a puff of air blown on through.
     */
    public static void cut(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double ax, double ay, double az,
                           double age, boolean haki, int seed) {
        double life = 8.0;
        if (age < 0.0 || age > life) {
            return;
        }
        double u = age / life;
        double fade = 1.0 - smooth(u);
        double len = 1.4 + 0.8 * u;
        FireMesh.ray(sink, x, y, z, ax, ay, az, len, 0.12 * fade + 0.02, 0, 0.0, EDGE, 0.9 * fade);
        FireMesh.ray(sink, x, y, z, -ax, -ay, -az, len, 0.12 * fade + 0.02, 0, 0.0, EDGE, 0.9 * fade);
        FireMesh.ring(sink, x, y, z, dx, dy, dz, 0.3 + 1.4 * (1.0 - (1.0 - u) * (1.0 - u)), 0.3, 0.2, haki ? STEEL_HAZE : AIR, 0.55 * fade);
        if (age < 3.0) {
            FireMesh.shell(sink, x + dx * 0.4, y + dy * 0.4, z + dz * 0.4, 0.35 + 0.2 * age, haki ? STEEL_HAZE : EDGE, 0.2 * (1.0 - age / 3.0),
                0.4 * (1.0 - age / 3.0));
        }
    }
}

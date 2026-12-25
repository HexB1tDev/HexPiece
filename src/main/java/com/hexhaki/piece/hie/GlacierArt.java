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
package com.hexhaki.piece.hie;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * The Hie Hie no Mi's ice as it strikes: heavy, hard and quick. Spires with a deep blue heart burst out of whatever is hit, stand for a
 * moment and break; a six-armed snowflake flashes over every freeze, the fruit's own mark; cold lies in thick low clouds and snow drifts
 * down after it. The pheasant is a bird, all blades: a neck and a beak, a swept crest, wings that beat, a long train of plumes.
 *
 * <p>Pure, as hie/HieArt is (whose cut crystal every spire is made of): every point relative to the eye at the origin, every quad into a
 * {@link FireMesh.Sink}, nothing allocated a frame. Everything is drawn where it happens, in the air or out of what was struck.
 */
public final class GlacierArt {
    /** From the heart of the ice to its frosted tips. */
    public static final int DEEP = 0x0F4C86;
    public static final int BLUE = 0x2A86C8;
    public static final int SKY = 0x7CCBF2;
    public static final int PALE = 0xD2F1FF;
    public static final int WHITE = 0xFFFFFF;
    /** The cold's clouds: lit, half lit, in shade. */
    static final int FOG_LIGHT = 0xF7FCFF;
    static final int FOG_MID = 0xD3E8F5;
    static final int FOG_SHADE = 0x9DC0DA;
    /** The clouds are drawn at this share of the effects' detail. */
    static final double FOG_DETAIL = 0.2;
    /** A cloud is never wider than this share of how far it is from the eyes. */
    static final double FOG_WIDE = 0.22;

    private GlacierArt() {
    }

    private static double clamp(double v) {
        return v < 0.0 ? 0.0 : v > 1.0 ? 1.0 : v;
    }

    private static double rand(int seed, int i) {
        return FireMesh.rand(seed, i);
    }

    // ------------------------------------------------------------------------------------------------------ spires

    /**
     * One spire of ice from ({@code x}, {@code y}, {@code z}) along ({@code ux}, {@code uy}, {@code uz}) (unit), {@code length} long and
     * {@code radius} round at its foot: a clear cut crystal round a deep blue heart, frosted white at its point.
     */
    public static void spire(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double length, double radius, double alpha,
                             int seed) {
        if (length < 0.04 || radius < 0.01 || alpha < 0.01) {
            return;
        }
        double far = Math.sqrt(x * x + y * y + z * z);
        boolean near = far < 20.0 * Math.max(0.35, FireMesh.quality) + length * 3.0;
        if (near) {
            heart(sink, x, y, z, ux, uy, uz, length * 0.86, radius * 0.56, alpha, seed);
        }
        HieArt.crystal(sink, x, y, z, ux, uy, uz, length, radius, 0.86, near ? 6 : 4, 0.52, 0.0, alpha * (near ? 0.62 : 0.9), near, seed);
    }

    /** The heart of a spire: a dark core, blue toward its point (four faces, solid). */
    private static void heart(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double length, double radius, double alpha,
                              int seed) {
        FireMesh.basis(ux, uy, uz, BASIS);
        double turn = rand(seed, 3) * 6.283;
        double tx = x + ux * length;
        double ty = y + uy * length;
        double tz = z + uz * length;
        int foot = FireMesh.argb(alpha, DEEP);
        int tip = FireMesh.argb(alpha, SKY);
        for (int k = 0; k < 4; k++) {
            double a = turn + k * 1.5708;
            double b = a + 1.5708;
            int body = FireMesh.argb(alpha, k % 2 == 0 ? BLUE : FireMesh.mix(BLUE, DEEP, 0.45));
            double ax = (BASIS[0] * Math.cos(a) + BASIS[3] * Math.sin(a)) * radius;
            double ay = (BASIS[1] * Math.cos(a) + BASIS[4] * Math.sin(a)) * radius;
            double az = (BASIS[2] * Math.cos(a) + BASIS[5] * Math.sin(a)) * radius;
            double bx = (BASIS[0] * Math.cos(b) + BASIS[3] * Math.sin(b)) * radius;
            double by = (BASIS[1] * Math.cos(b) + BASIS[4] * Math.sin(b)) * radius;
            double bz = (BASIS[2] * Math.cos(b) + BASIS[5] * Math.sin(b)) * radius;
            double mx = x + ux * length * 0.45;
            double my = y + uy * length * 0.45;
            double mz = z + uz * length * 0.45;
            FireMesh.quad(sink, x + ax, y + ay, z + az, foot, x + bx, y + by, z + bz, foot, mx + bx, my + by, mz + bz, body, mx + ax, my + ay, mz + az, body);
            FireMesh.quad(sink, mx + ax, my + ay, mz + az, body, mx + bx, my + by, mz + bz, body, tx, ty, tz, tip, tx, ty, tz, tip);
        }
    }

    private static final double[] BASIS = new double[6];
    private static final double[] CONE = new double[6];

    /** How long after its {@code hold} a burst of spires takes to be gone (ticks). */
    public static final double BREAKS = 16.0;

    /**
     * Ice bursting out of ({@code x}, {@code y}, {@code z}) along ({@code nx}, {@code ny}, {@code nz}) (unit): {@code count} spires up to
     * {@code size} long shoot out within a cone {@code spread} wide (0 a lance, 1 half a ball), the longest down its middle, each a moment
     * after the one before, overshooting and settling; after {@code hold} ticks they crack and break into falling splinters.
     */
    public static void bloom(FireMesh.Sink sink, double x, double y, double z, double nx, double ny, double nz, double size, double spread, int count,
                             double hold, double age, int seed) {
        if (age < 0.0 || age > hold + BREAKS) {
            return;
        }
        FireMesh.basis(nx, ny, nz, CONE);
        double c0 = CONE[0];
        double c1 = CONE[1];
        double c2 = CONE[2];
        double c3 = CONE[3];
        double c4 = CONE[4];
        double c5 = CONE[5];
        for (int k = 0; k < count; k++) {
            double share = count < 2 ? 0.0 : (double) k / (count - 1);
            double turn = k * 2.39996 + rand(seed, 700 + k) * 0.6;
            double lean = spread * 1.35 * Math.sqrt(share) * (0.85 + 0.3 * rand(seed, 720 + k));
            double cl = Math.cos(lean);
            double sl = Math.sin(lean);
            double ca = Math.cos(turn) * sl;
            double sa = Math.sin(turn) * sl;
            double ux = nx * cl + c0 * ca + c3 * sa;
            double uy = ny * cl + c1 * ca + c4 * sa;
            double uz = nz * cl + c2 * ca + c5 * sa;
            double born = 1.6 * share + 0.5 * rand(seed, 740 + k);
            double length = size * (1.0 - 0.52 * share) * (0.75 + 0.4 * rand(seed, 760 + k));
            double end = hold + 2.0 * rand(seed, 780 + k);
            if (age < end) {
                double grown = HieArt.snap((age - born) / 2.6);
                if (age > born) {
                    spire(sink, x, y, z, ux, uy, uz, length * grown, length * 0.15 + 0.03, 1.0, seed + 11 * k);
                }
                double cracks = clamp((age - end + 4.0) / 4.0);
                if (cracks > 0.0 && k % 2 == 0) {
                    HieArt.crackLine(sink, x + ux * length * 0.2, y + uy * length * 0.2, z + uz * length * 0.2, ux, uy, uz, length * 0.13, 5, cracks,
                        0.02 + length * 0.012, 0.9, seed + 11 * k);
                }
            } else {
                splinters(sink, x, y, z, ux, uy, uz, length, age - end, seed + 11 * k);
            }
        }
    }

    /** What a spire breaks into: three splinters along it, tumbling down and gone. */
    private static void splinters(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double length, double age, int seed) {
        double left = 1.0 - clamp(age / (BREAKS - 2.0));
        if (left <= 0.0) {
            return;
        }
        for (int k = 0; k < 3; k++) {
            double at = length * (0.18 + 0.3 * k);
            double dx = (rand(seed, 800 + k) - 0.5) * 0.12;
            double dz = (rand(seed, 810 + k) - 0.5) * 0.12;
            double px = x + ux * at + (ux * 0.05 + dx) * age;
            double py = y + uy * at + (0.05 + 0.06 * rand(seed, 820 + k)) * age - 0.022 * age * age;
            double pz = z + uz * at + (uz * 0.05 + dz) * age;
            double spin = age * (0.18 + 0.2 * rand(seed, 830 + k));
            double sx = ux + Math.sin(spin) * 0.9;
            double sy = uy + Math.cos(spin) - 1.0;
            double sz = uz + Math.sin(spin * 0.7 + k) * 0.9;
            double sl = Math.max(1.0E-6, Math.sqrt(sx * sx + sy * sy + sz * sz));
            double len = length * (0.34 - 0.06 * k) * (0.35 + 0.65 * left);
            HieArt.crystal(sink, px, py, pz, sx / sl, sy / sl, sz / sl, len, len * 0.24, 0.8, 4, 0.45, 0.3, 0.95 * Math.min(1.0, left * 2.5), k == 0, seed + k);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the snowflake

    /**
     * The fruit's mark: a six-armed snowflake {@code size} across at ({@code x}, {@code y}, {@code z}), turned to the eye and by
     * {@code roll}, its arms and their branches grown {@code grown} (0 to 1).
     */
    public static void flake(FireMesh.Sink sink, double x, double y, double z, double size, double roll, double grown, double alpha) {
        double far = Math.sqrt(x * x + y * y + z * z);
        if (alpha < 0.01 || size < 0.01 || grown <= 0.0 || far < 0.3) {
            return;
        }
        FireMesh.basis(-x / far, -y / far, -z / far, BASIS);
        double r = size * 0.5;
        int in = FireMesh.argb(alpha, WHITE);
        int out = FireMesh.argb(alpha * 0.9, PALE);
        int glow = FireMesh.argb(alpha * 0.55, SKY);
        int none = FireMesh.argb(0.0, SKY);
        for (int k = 0; k < 6; k++) {
            double a = roll + k * 1.0471976;
            double reach = r * clamp(grown * 1.4);
            bar(sink, x, y, z, a, 0.0, 0.0, reach, r * 0.05, in, out);
            soft(sink, x, y, z, a, reach, r * 0.17, glow, none);
            for (int b = 0; b < 2; b++) {
                double at = r * (0.42 + 0.27 * b);
                double long1 = r * (0.34 - 0.12 * b) * clamp(grown * 2.0 - 0.7 - 0.25 * b);
                if (long1 > 0.0 && at < reach) {
                    double px = Math.cos(a) * at;
                    double py = Math.sin(a) * at;
                    bar(sink, x, y, z, a + 0.95, px, py, long1, r * 0.036, in, out);
                    bar(sink, x, y, z, a - 0.95, px, py, long1, r * 0.036, in, out);
                }
            }
        }
    }

    /** A tapering bar in the plane of {@link #BASIS} from ({@code px}, {@code py}) along the angle {@code a}. */
    private static void bar(FireMesh.Sink sink, double x, double y, double z, double a, double px, double py, double length, double half, int in, int out) {
        double ca = Math.cos(a);
        double sa = Math.sin(a);
        double qx = px + ca * length;
        double qy = py + sa * length;
        double mx = px + ca * length * 0.7;
        double my = py + sa * length * 0.7;
        double wx = -sa * half;
        double wy = ca * half;
        plane(px - wx * 0.6, py - wy * 0.6, 0, x, y, z);
        plane(px + wx * 0.6, py + wy * 0.6, 1, x, y, z);
        plane(mx + wx, my + wy, 2, x, y, z);
        plane(mx - wx, my - wy, 3, x, y, z);
        plane(qx, qy, 4, x, y, z);
        FireMesh.quad(sink, PX[0], PY[0], PZ[0], in, PX[1], PY[1], PZ[1], in, PX[2], PY[2], PZ[2], out, PX[3], PY[3], PZ[3], out);
        FireMesh.quad(sink, PX[3], PY[3], PZ[3], out, PX[2], PY[2], PZ[2], out, PX[4], PY[4], PZ[4], in, PX[4], PY[4], PZ[4], in);
    }

    /** The cold light along an arm: bright down its middle, gone at its sides. */
    private static void soft(FireMesh.Sink sink, double x, double y, double z, double a, double length, double half, int in, int none) {
        double ca = Math.cos(a);
        double sa = Math.sin(a);
        plane(0.0, 0.0, 0, x, y, z);
        plane(ca * length * 1.12, sa * length * 1.12, 1, x, y, z);
        plane(ca * length * 0.6 - sa * half, sa * length * 0.6 + ca * half, 2, x, y, z);
        plane(ca * length * 0.6 + sa * half, sa * length * 0.6 - ca * half, 3, x, y, z);
        FireMesh.quad(sink, PX[0], PY[0], PZ[0], in, PX[2], PY[2], PZ[2], none, PX[1], PY[1], PZ[1], none, PX[1], PY[1], PZ[1], none);
        FireMesh.quad(sink, PX[0], PY[0], PZ[0], in, PX[1], PY[1], PZ[1], none, PX[3], PY[3], PZ[3], none, PX[3], PY[3], PZ[3], none);
    }

    private static final double[] PX = new double[5];
    private static final double[] PY = new double[5];
    private static final double[] PZ = new double[5];

    private static void plane(double u, double v, int k, double x, double y, double z) {
        PX[k] = x + BASIS[0] * u + BASIS[3] * v;
        PY[k] = y + BASIS[1] * u + BASIS[4] * v;
        PZ[k] = z + BASIS[2] * u + BASIS[5] * v;
    }

    /** How long the mark of a freeze shows (ticks). */
    public static final double MARK_LIFE = 13.0;

    /** The mark flashing over something frozen or struck: shot open in two ticks, turning slowly, then gone outward. */
    public static void mark(FireMesh.Sink sink, double x, double y, double z, double size, double age, int seed) {
        if (age < 0.0 || age > MARK_LIFE) {
            return;
        }
        double u = age / MARK_LIFE;
        double grown = clamp(age / 2.5);
        double out = 1.0 - clamp((u - 0.45) / 0.55);
        if (age < 3.5) {
            FireMesh.shell(sink, x, y, z, size * (0.22 + 0.1 * age), WHITE, 0.75 * (1.0 - age / 3.5), 0.0);
        }
        flake(sink, x, y, z, size * (0.75 + 0.25 * HieArt.snap(age / 3.0) + 0.18 * u), rand(seed, 5) + 0.35 * u, grown, out);
    }

    // ------------------------------------------------------------------------------------------------------ snow and fog

    /**
     * Snow in the air round ({@code x}, {@code y}, {@code z}): {@code count} little flakes within {@code radius}, thrown out in their first
     * ticks, then drifting down for {@code life} ticks.
     */
    public static void snow(FireMesh.Sink sink, double x, double y, double z, double radius, int count, double age, double life, int seed) {
        if (age < 0.0 || age > life) {
            return;
        }
        int n = (int) Math.round(count * Math.max(0.4, FireMesh.quality));
        for (int k = 0; k < n; k++) {
            double lasts = life * (0.55 + 0.45 * rand(seed, 900 + k));
            double left = 1.0 - age / lasts;
            if (left <= 0.0) {
                continue;
            }
            double a = 6.283 * rand(seed, 940 + k);
            double b = rand(seed, 980 + k) * 1.5 - 0.35;
            double go = radius * (0.35 + 0.65 * rand(seed, 1020 + k)) * (1.0 - Math.exp(-age * 0.35));
            double px = x + Math.cos(a) * go + 0.16 * Math.sin(age * 0.16 + k);
            double py = y + b * go - 0.022 * age * (0.6 + 0.8 * rand(seed, 1060 + k));
            double pz = z + Math.sin(a) * go + 0.16 * Math.cos(age * 0.13 + k * 1.7);
            crumb(sink, px, py, pz, 0.05 + 0.06 * rand(seed, 1100 + k), age * 0.12 + k, Math.min(1.0, left * 3.0) * 0.95);
        }
    }

    /** One snowflake seen small: three crossed bars turned to the eye. */
    private static void crumb(FireMesh.Sink sink, double x, double y, double z, double size, double roll, double alpha) {
        double far = Math.sqrt(x * x + y * y + z * z);
        if (far < 0.4) {
            return;
        }
        FireMesh.basis(-x / far, -y / far, -z / far, BASIS);
        double wide = Math.max(size * 0.1, far * 0.0011);
        int c = FireMesh.argb(alpha, WHITE);
        for (int k = 0; k < 3; k++) {
            double a = roll + k * 1.0471976;
            double ca = Math.cos(a);
            double sa = Math.sin(a);
            plane(ca * size - sa * wide, sa * size + ca * wide, 0, x, y, z);
            plane(ca * size + sa * wide, sa * size - ca * wide, 1, x, y, z);
            plane(-ca * size + sa * wide, -sa * size - ca * wide, 2, x, y, z);
            plane(-ca * size - sa * wide, -sa * size + ca * wide, 3, x, y, z);
            FireMesh.quad(sink, PX[0], PY[0], PZ[0], c, PX[1], PY[1], PZ[1], c, PX[2], PY[2], PZ[2], c, PX[3], PY[3], PZ[3], c);
        }
    }

    /**
     * The cold itself, as thick white clouds: {@code count} of them driven out {@code reach} blocks from ({@code x}, {@code y}, {@code z})
     * along the ground, close enough to be one bank, sinking and shrinking over {@code life} ticks.
     */
    public static void fog(FireMesh.Sink sink, double x, double y, double z, double size, double reach, int count, double age, double life, int seed) {
        double p = age / life;
        if (p <= 0.0 || p >= 1.0) {
            return;
        }
        double quality = FireMesh.quality;
        FireMesh.quality = quality * FOG_DETAIL;
        try {
            double out = reach * (1.0 - Math.pow(1.0 - p, 2.6));
            for (int k = 0; k < count; k++) {
                double a = 6.283 * (k + 0.6 * rand(seed, 1200 + k)) / count;
                double lasts = 0.62 + 0.38 * rand(seed, 1220 + k);
                double left = clamp((lasts - p) / (lasts * 0.75));
                double r = size * (0.7 + 0.6 * rand(seed, 1240 + k)) * Math.min(1.0, 0.35 + p * 6.0) * left * (2.0 - left);
                puff(sink, x + Math.cos(a) * out * (0.8 + 0.35 * rand(seed, 1260 + k)), y + 0.35 * r - 0.35 * size * (1.0 - left),
                    z + Math.sin(a) * out * (0.8 + 0.35 * rand(seed, 1260 + k)), r, age, seed + k);
            }
        } finally {
            FireMesh.quality = quality;
        }
    }

    /** One cloud of cold {@code r} round, never so near the eyes that it fills the view. */
    static void puff(FireMesh.Sink sink, double x, double y, double z, double r, double age, int seed) {
        double round = Math.min(r, (Math.sqrt(x * x + y * y + z * z) - 0.5) * FOG_WIDE);
        if (round > 0.03) {
            FireMesh.cloud(sink, x, y, z, round, 0.4, FOG_LIGHT, FOG_MID, FOG_SHADE, 1.0, age, seed);
        }
    }

    // ------------------------------------------------------------------------------------------------------ a blow of ice

    /** How long a blow of ice {@code size} big lasts, from its first spire to its last flake (ticks). */
    public static double blowLife(double size) {
        return holds(size) + BREAKS + 8.0;
    }

    private static double holds(double size) {
        return 9.0 + Math.min(9.0, size * 2.0);
    }

    /**
     * A blow of ice landing at ({@code x}, {@code y}, {@code z}), driven along ({@code nx}, {@code ny}, {@code nz}) (unit): the mark flashes,
     * spires burst out of what was struck up to {@code size} long, a ring of frost goes out with them (and off the ground a bank of cold), and as
     * they break
     * snow drifts down.
     */
    public static void blow(FireMesh.Sink sink, double x, double y, double z, double nx, double ny, double nz, double size, double spread, double age,
                            int seed) {
        double life = blowLife(size);
        if (age < 0.0 || age > life) {
            return;
        }
        int count = (int) Math.round(6 + Math.min(12.0, size * 2.6));
        bloom(sink, x, y, z, nx, ny, nz, size, spread, count, holds(size), age, seed);
        mark(sink, x + nx * size * 0.3, y + ny * size * 0.3, z + nz * size * 0.3, 0.9 + size * 0.75, age, seed);
        double u = clamp(age / 8.0);
        FireMesh.ring(sink, x, y, z, nx, ny, nz, size * (0.25 + 1.25 * HieArt.ease(u)), 0.12 + size * 0.14, size * 0.05, PALE, 0.8 * (1.0 - u));
        if (ny > 0.55) { // the cold lies on the ground: a blow driven through the air leaves only snow
            fog(sink, x, y, z, 0.15 + size * 0.075, 0.25 + size * 0.62, 9 + (int) Math.min(7.0, size * 2.0), age, 15.0, seed + 71);
        }
        snow(sink, x, y, z, 0.5 + size * 0.9, 8 + (int) (size * 5.0), age - 1.0, life - 1.0, seed + 72);
    }

    // ------------------------------------------------------------------------------------------------------ the partisan

    /**
     * Ice Block: Partisan: a real one, its middle at ({@code x}, {@code y}, {@code z}), pointing along ({@code ux}, {@code uy}, {@code uz})
     * (unit), {@code length} long: a slim cut shaft with a collar and a spike at its butt, a long blade with a deep blue spine and the
     * two short wings a partisan has at its foot. {@code grown} 0 to 1 as it takes shape, from the butt to the point; {@code spin} radians
     * round its own axis.
     */
    public static void partisan(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double length, double grown, double spin,
                                double alpha, int seed) {
        if (grown <= 0.01 || alpha < 0.01) {
            return;
        }
        FireMesh.basis(ux, uy, uz, CONE);
        double cs = Math.cos(spin);
        double sn = Math.sin(spin);
        double wx = CONE[0] * cs + CONE[3] * sn;
        double wy = CONE[1] * cs + CONE[4] * sn;
        double wz = CONE[2] * cs + CONE[5] * sn;
        double tx = CONE[3] * cs - CONE[0] * sn;
        double ty = CONE[4] * cs - CONE[1] * sn;
        double tz = CONE[5] * cs - CONE[2] * sn;
        double bx = x - ux * length * 0.5;
        double by = y - uy * length * 0.5;
        double bz = z - uz * length * 0.5;
        double shaft = length * 0.6 * clamp(grown * 2.0);
        HieArt.crystal(sink, bx, by, bz, ux, uy, uz, shaft, length * 0.017, 1.0, 5, 0.02, 0.14, alpha, true, seed);
        double head = HieArt.snap(clamp(grown * 2.0 - 0.9));
        if (head <= 0.02) {
            return;
        }
        double fx = bx + ux * length * 0.57;
        double fy = by + uy * length * 0.57;
        double fz = bz + uz * length * 0.57;
        HieArt.crystal(sink, fx - ux * length * 0.035, fy - uy * length * 0.035, fz - uz * length * 0.035, ux, uy, uz, length * 0.07, length * 0.034 * head, 1.0, 6,
            0.3, 0.3, alpha, true, seed + 2);
        blade(sink, fx, fy, fz, ux, uy, uz, wx, wy, wz, tx, ty, tz, length * 0.43 * head, length * 0.062 * head, length * 0.022, BLUE, PALE, alpha);
        for (int side = -1; side <= 1; side += 2) {
            double sx = ux * 0.55 + wx * side * 0.835;
            double sy = uy * 0.55 + wy * side * 0.835;
            double sz = uz * 0.55 + wz * side * 0.835;
            double ox = wx * 0.55 - ux * side * 0.835;
            double oy = wy * 0.55 - uy * side * 0.835;
            double oz = wz * 0.55 - uz * side * 0.835;
            blade(sink, fx + wx * side * length * 0.015, fy + wy * side * length * 0.015, fz + wz * side * length * 0.015, sx, sy, sz, ox, oy, oz, tx, ty, tz,
                length * 0.13 * head, length * 0.028 * head, length * 0.012, BLUE, WHITE, alpha);
        }
    }

    /**
     * A blade of ice from its root along (u), {@code half} wide to each side along (w), its spine raised {@code thick} along (t) on both
     * faces: eight faces, dark at the root and the spine, bright at the edges and the point.
     */
    static void blade(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double wx, double wy, double wz, double tx, double ty,
                      double tz, double length, double half, double thick, int root, int edge, double alpha) {
        double mx = x + ux * length * 0.34;
        double my = y + uy * length * 0.34;
        double mz = z + uz * length * 0.34;
        double px = x + ux * length;
        double py = y + uy * length;
        double pz = z + uz * length;
        int tip = FireMesh.argb(alpha, WHITE);
        int foot = FireMesh.argb(alpha, FireMesh.mix(root, DEEP, 0.5));
        for (int face = -1; face <= 1; face += 2) {
            double sx = mx + tx * thick * face;
            double sy = my + ty * thick * face;
            double sz = mz + tz * thick * face;
            for (int side = -1; side <= 1; side += 2) {
                double ex = mx + wx * half * side;
                double ey = my + wy * half * side;
                double ez = mz + wz * half * side;
                // the lit half of each face, and the half in shade
                boolean lit = (tx * face * HieArt.LX + ty * face * HieArt.LY + tz * face * HieArt.LZ) + (wx * side * HieArt.LX + wy * side * HieArt.LY
                    + wz * side * HieArt.LZ) * 0.5 > 0.0;
                int spine = FireMesh.argb(alpha, lit ? FireMesh.mix(root, SKY, 0.45) : root);
                int rim = FireMesh.argb(alpha, lit ? WHITE : edge);
                FireMesh.quad(sink, x, y, z, foot, sx, sy, sz, spine, px, py, pz, tip, ex, ey, ez, rim);
            }
        }
    }

    /**
     * What a thing of ice sheds as it flies along ({@code fx}, {@code fy}, {@code fz}) (unit) at ({@code x}, {@code y}, {@code z}),
     * {@code radius} round: streaks of cold drawn out behind it and flakes left turning in the air close after it.
     */
    public static void wake(FireMesh.Sink sink, double x, double y, double z, double fx, double fy, double fz, double radius, double length, double age,
                            int seed) {
        FireMesh.basis(fx, fy, fz, CONE);
        double shown = Math.min(length, 0.4 + age * 2.0);
        for (int k = 0; k < 5; k++) {
            double a = k * 1.2566 + age * 0.55 + rand(seed, 20 + k);
            double r = radius * (0.7 + 0.5 * rand(seed, 30 + k));
            double ox = (CONE[0] * Math.cos(a) + CONE[3] * Math.sin(a)) * r;
            double oy = (CONE[1] * Math.cos(a) + CONE[4] * Math.sin(a)) * r;
            double oz = (CONE[2] * Math.cos(a) + CONE[5] * Math.sin(a)) * r;
            double drawn = shown * (0.6 + 0.4 * rand(seed, 50 + k));
            double back = drawn * 0.5;
            FireMesh.streak(sink, x + ox - fx * back, y + oy - fy * back, z + oz - fz * back, fx, fy, fz, drawn,
                0.02 + radius * 0.06, k % 2 == 0 ? PALE : SKY, 0.75);
        }
        for (int k = 0; k < 9; k++) {
            double t = (age * 0.16 + rand(seed, 60 + k)) % 1.0;
            double back = shown * t * 1.3;
            double a = 6.283 * rand(seed, 70 + k) + t * 2.0;
            double r = radius * (0.6 + 2.2 * t);
            crumb(sink, x - fx * back + (CONE[0] * Math.cos(a) + CONE[3] * Math.sin(a)) * r, y - fy * back + (CONE[1] * Math.cos(a) + CONE[4] * Math.sin(a)) * r
                - 0.25 * t * t, z - fz * back + (CONE[2] * Math.cos(a) + CONE[5] * Math.sin(a)) * r, 0.05 + 0.05 * rand(seed, 80 + k),
                age * 0.3 + k, 1.0 - t);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the pheasant

    private static final double[] F = new double[3];
    private static final double[] U = new double[3];
    private static final double[] R = new double[3];
    private static final double[] O = new double[3];
    private static final double[] Q = new double[3];

    /** The point {@code r} to its right, {@code u} up and {@code f} ahead of the bird's middle, into {@link #Q}. */
    private static void at(double r, double u, double f, double scale) {
        for (int i = 0; i < 3; i++) {
            Q[i] = O[i] + (R[i] * r + U[i] * u + F[i] * f) * scale;
        }
    }

    /** A blade from a point in the bird's frame along ({@code dr}, {@code du}, {@code df}), its flat across ({@code wr}, {@code wu}, {@code wf}). */
    private static void plume(FireMesh.Sink sink, double r, double u, double f, double dr, double du, double df, double wr, double wu, double wf, double length,
                              double half, double thick, double scale, int root, int edge) {
        double dl = Math.sqrt(dr * dr + du * du + df * df);
        dr /= dl;
        du /= dl;
        df /= dl;
        double k = wr * dr + wu * du + wf * df;
        wr -= dr * k;
        wu -= du * k;
        wf -= df * k;
        double wl = Math.max(1.0E-6, Math.sqrt(wr * wr + wu * wu + wf * wf));
        wr /= wl;
        wu /= wl;
        wf /= wl;
        double tr = du * wf - df * wu;
        double tu = df * wr - dr * wf;
        double tf = dr * wu - du * wr;
        at(r, u, f, scale);
        blade(sink, Q[0], Q[1], Q[2], R[0] * dr + U[0] * du + F[0] * df, R[1] * dr + U[1] * du + F[1] * df, R[2] * dr + U[2] * du + F[2] * df,
            R[0] * wr + U[0] * wu + F[0] * wf, R[1] * wr + U[1] * wu + F[1] * wf, R[2] * wr + U[2] * wu + F[2] * wf, R[0] * tr + U[0] * tu + F[0] * tf,
            R[1] * tr + U[1] * tu + F[1] * tf, R[2] * tr + U[2] * tu + F[2] * tf, length * scale, half * scale, thick * scale, root, edge, 1.0);
    }

    private static void bone(FireMesh.Sink sink, double r, double u, double f, double dr, double du, double df, double length, double radius, double tip, double back,
                             int sides, double scale, int seed) {
        double dl = Math.sqrt(dr * dr + du * du + df * df);
        at(r, u, f, scale);
        HieArt.crystal(sink, Q[0], Q[1], Q[2], (R[0] * dr + U[0] * du + F[0] * df) / dl, (R[1] * dr + U[1] * du + F[1] * df) / dl,
            (R[2] * dr + U[2] * du + F[2] * df) / dl, length * scale, radius * scale, 1.0, sides, tip, back, 1.0, true, seed);
    }

    /**
     * Ice Block: Pheasant Beak: the bird, its middle at ({@code x}, {@code y}, {@code z}), flying along ({@code fx}, {@code fy},
     * {@code fz}), {@code scale} its size (its wings about 3.4 times that across), {@code age} ticks into its flight. Cut from ice: a deep-chested
     * body, a neck stretched forward, a long hooked beak, a crest swept back, two rows of blades to each beating wing and a pheasant's own
     * train of long plumes waving after it.
     */
    public static void pheasant(FireMesh.Sink sink, double x, double y, double z, double fx, double fy, double fz, double scale, double age, int seed) {
        double fl = Math.sqrt(fx * fx + fy * fy + fz * fz);
        if (fl < 1.0E-6 || scale < 0.05) {
            return;
        }
        F[0] = fx / fl;
        F[1] = fy / fl;
        F[2] = fz / fl;
        // right: level; up: square to both
        double hl = Math.max(1.0E-6, Math.sqrt(F[0] * F[0] + F[2] * F[2]));
        R[0] = hl < 1.0E-3 ? 1.0 : -F[2] / hl;
        R[1] = 0.0;
        R[2] = hl < 1.0E-3 ? 0.0 : F[0] / hl;
        U[0] = R[1] * F[2] - R[2] * F[1];
        U[1] = R[2] * F[0] - R[0] * F[2];
        U[2] = R[0] * F[1] - R[1] * F[0];
        O[0] = x;
        O[1] = y;
        O[2] = z;
        double s = scale * HieArt.snap(age / 4.0);
        double beat = Math.sin(age * 0.62);
        // the body, deep in the chest, its heart showing blue
        bone(sink, 0.0, -0.02, 0.46, 0.0, 0.1, -1.0, 1.05, 0.26, 0.62, 0.22, 7, s, seed);
        at(0.0, -0.05, 0.42, s);
        heart(sink, Q[0], Q[1], Q[2], -F[0], -F[1], -F[2], 0.8 * s, 0.17 * s, 1.0, seed + 1);
        // the neck, two joints of it, and the head
        bone(sink, 0.0, 0.05, 0.3, 0.0, 0.5, 0.8, 0.42, 0.14, 0.25, 0.1, 6, s, seed + 2);
        bone(sink, 0.0, 0.22, 0.56, 0.0, 0.32, 0.9, 0.34, 0.1, 0.2, 0.1, 6, s, seed + 3);
        bone(sink, 0.0, 0.3, 0.76, 0.0, 0.02, 1.0, 0.3, 0.115, 0.4, 0.3, 6, s, seed + 4);
        // the beak: the upper half hooked over the lower
        plume(sink, 0.0, 0.325, 0.98, 0.0, -0.08, 1.0, 1.0, 0.0, 0.0, 0.42, 0.045, 0.05, s, SKY, WHITE);
        plume(sink, 0.0, 0.28, 0.97, 0.0, -0.2, 1.0, 1.0, 0.0, 0.0, 0.26, 0.035, 0.03, s, BLUE, PALE);
        for (int side = -1; side <= 1; side += 2) {
            at(0.085 * side, 0.335, 0.92, s);
            FireMesh.shell(sink, Q[0], Q[1], Q[2], 0.05 * s, DEEP, 1.0, 0.6);
        }
        // the crest
        for (int k = 0; k < 4; k++) {
            plume(sink, 0.0, 0.38, 0.84 - 0.05 * k, 0.05 * (k % 2 == 0 ? 1 : -1), 0.75 - 0.14 * k, -0.7, 0.0, 0.5, 0.6, 0.3 + 0.05 * k, 0.03, 0.012, s, BLUE, WHITE);
        }
        // the wings: the arm of each, then its blades fanned from it, a short row over a long one
        for (int side = -1; side <= 1; side += 2) {
            double lift = 0.42 + 0.62 * beat;
            double wrist = 0.2 + 0.72 * Math.sin(age * 0.62 - 0.5);
            double c1 = Math.cos(lift);
            double s1 = Math.sin(lift);
            double c2 = Math.cos(wrist);
            double s2 = Math.sin(wrist);
            double er = 0.14 * side + 0.52 * c1 * side;
            double eu = 0.1 + 0.52 * s1;
            bone(sink, 0.14 * side, 0.1, 0.2, c1 * side, s1, 0.12, 0.56, 0.075, 0.1, 0.1, 5, s, seed + 5 + side);
            bone(sink, er, eu, 0.26, c2 * side, s2, -0.1, 0.62, 0.055, 0.5, 0.1, 5, s, seed + 8 + side);
            for (int row = 0; row < 2; row++) {
                int n = row == 0 ? 10 : 7;
                for (int k = 0; k < n; k++) {
                    double t = (k + 0.5) / n;
                    boolean hand = t > 0.45;
                    double w = hand ? (t - 0.45) / 0.55 : t / 0.45;
                    double pr = hand ? er + 0.6 * w * c2 * side : 0.14 * side + 0.52 * w * c1 * side;
                    double pu = hand ? eu + 0.6 * w * s2 : 0.1 + 0.52 * w * s1;
                    double pf = hand ? 0.26 - 0.06 * w : 0.2 + 0.06 * w;
                    // swept back near the body, spread out to the side at the wing's end
                    double open = 0.18 + 1.25 * t * t;
                    double out = Math.sin(open);
                    double ar = (hand ? c2 : c1) * side;
                    double au = hand ? s2 : s1;
                    double long1 = (row == 0 ? 0.62 + 0.5 * t : 0.32 + 0.16 * t) * (0.94 + 0.12 * rand(seed, 60 + k));
                    plume(sink, pr, pu + 0.02 * row, pf, ar * out, au * out - 0.05 - 0.12 * beat * t, -Math.cos(open), ar, au, 0.0, long1, 0.065 - 0.012 * row, 0.014, s,
                        row == 0 ? BLUE : DEEP, row == 0 ? PALE : SKY);
                }
            }
        }
        // the train: long plumes in three joints, waving, and a short fan at its root
        for (int k = 0; k < 7; k++) {
            double spread = (k - 3) * 0.085;
            double r0 = spread * 0.2;
            double u0 = 0.04;
            double f0 = -0.5;
            double each = (0.62 - 0.05 * Math.abs(k - 3)) * 0.95;
            for (int j = 0; j < 3; j++) {
                double wave = 0.22 * Math.sin(age * 0.5 - j * 0.9 + k * 0.4);
                double dr = spread * (1.0 + 0.35 * j);
                double du = wave - 0.05 * j;
                double dl = Math.sqrt(dr * dr + du * du + 1.0);
                plume(sink, r0, u0, f0, dr, du, -1.0, 1.0, 0.0, 0.0, each * 1.22, 0.06 - 0.012 * j, 0.012, s, j == 0 ? DEEP : SKY, j == 2 ? WHITE : PALE);
                r0 += dr / dl * each;
                u0 += du / dl * each;
                f0 -= each / dl;
            }
        }
        for (int k = 0; k < 6; k++) {
            double spread = (k - 2.5) * 0.24;
            plume(sink, spread * 0.12, 0.06, -0.42, spread, 0.12, -1.0, 1.0, 0.0, 0.0, 0.46, 0.06, 0.014, s, BLUE, WHITE);
        }
    }

    // ------------------------------------------------------------------------------------------------------ Ice Age

    /** How many clusters of spires Ice Age raises. */
    public static final int AGE_SPIRES = 38;
    /** How long each stands before it breaks (ticks). */
    static final double AGE_STANDS = 46.0;
    /** The last of Ice Age's spires is gone so long after the front has passed (ticks). */
    public static final double AGE_AFTER = AGE_STANDS + 14.0 + BREAKS;

    /** A great spire is at least this far round: a block and its corners stand inside it. */
    static final double GREAT_ROUND = 1.0;
    /** Every so many of them is a great one, standing round a core of real ice. */
    static final int AGE_GREAT = 3;

    /**
     * Where Ice Age's {@code k}th spire stands: {angle off the middle (radians), distance (blocks), height, lean outward}, within
     * {@code half} radians each side and {@code reach} blocks, scattered, never on the caster. The great ones stand nearly straight; the
     * others grow with the distance.
     */
    public static double[] ageSpire(int seed, int k, double half, double reach) {
        double far = 3.2 + (reach - 4.0) * Math.sqrt((k + rand(seed, 2000 + k)) / AGE_SPIRES);
        double side = ((k * 0.6180339 + rand(seed, 2100 + k) * 0.12) % 1.0) * 2.0 - 1.0;
        boolean great = ageCore(k, far) > 0;
        double tall = great ? 3.6 + 1.7 * rand(seed, 2200 + k) : (0.9 + 1.9 * far / reach) * (0.7 + 0.6 * rand(seed, 2200 + k));
        return new double[] {side * half * 0.96, far, tall, great ? 0.04 + 0.08 * rand(seed, 2300 + k) : 0.25 + 0.4 * rand(seed, 2300 + k)};
    }

    /** How many blocks of real ice stand in the heart of the {@code k}th spire, {@code far} blocks out (server/HieMoves lays them): 0 none. */
    public static int ageCore(int k, double far) {
        return k % AGE_GREAT != 0 || far < 6.0 ? 0 : far < 14.0 ? 1 : 2;
    }

    /** How long a spire of Ice Age stands once the front has raised it (ticks); its core goes with it. */
    public static double ageStands(int seed) {
        return AGE_STANDS + 14.0 * rand(seed, 1);
    }

    /**
     * One of Ice Age's spires, its foot at ({@code x}, {@code y}, {@code z}), leaning along ({@code ox}, {@code oz}) (unit, level), {@code age}
     * ticks since the front reached it: a great spire and two or three lesser ones round its foot thrown up out of the ground, cold rolling
     * off them, and at their end cracked and broken. A {@code great} one is thick enough to hold the ice its core is made of.
     */
    public static void ageCluster(FireMesh.Sink sink, double x, double y, double z, double ox, double oz, double tall, double lean, boolean great, double age,
                                  int seed) {
        double stands = ageStands(seed);
        if (age < 0.0 || age > stands + BREAKS) {
            return;
        }
        double l = Math.sqrt(1.0 + lean * lean);
        if (great) {
            double grown = HieArt.snap(age / 3.0);
            double round = GREAT_ROUND + 0.32 * rand(seed, 4);
            if (age < stands) {
                HieArt.crystal(sink, x, y - 0.15, z, ox * lean / l, 1.0 / l, oz * lean / l, tall * grown, round * Math.min(1.0, grown), 1.0, 6, 0.46, 0.0, 0.84, true,
                    seed);
                HieArt.crackLine(sink, x + ox * round, y + tall * 0.12, z + oz * round, -ox * 0.3, 1.0, -oz * 0.3, tall * 0.07, 7, clamp((age - stands + 6.0) / 6.0), 0.05,
                    0.9, seed);
            } else {
                splinters(sink, x, y, z, ox * lean / l, 1.0 / l, oz * lean / l, tall, age - stands, seed);
            }
            for (int k = 0; k < 4; k++) {
                double a = 6.283 * (k + 0.6 * rand(seed, 10 + k)) / 4.0;
                double size = tall * (0.3 + 0.2 * rand(seed, 14 + k));
                double out = 0.55 + 0.25 * rand(seed, 18 + k);
                double sl = Math.sqrt(1.0 + out * out);
                bloom(sink, x + Math.cos(a) * 0.6, y - 0.1, z + Math.sin(a) * 0.6, Math.cos(a) * out / sl, 1.0 / sl, Math.sin(a) * out / sl, size, 0.0, 1, stands - 1.0,
                    age - 1.0 - 0.5 * k, seed + 40 + k);
            }
        } else {
            bloom(sink, x, y - 0.15, z, ox * lean / l, 1.0 / l, oz * lean / l, tall, 0.62, 3 + (int) (2.0 * rand(seed, 2)), stands, age, seed);
        }
        if (age < 12.0) {
            fog(sink, x, y, z, 0.16 + tall * 0.07, 0.3 + tall * 0.3, 5, age, 12.0, seed + 5);
        }
    }

    /**
     * The freeze running out at Ice Age's front: at each of {@code count} points ({@code points}, eye-relative, on the ground) a crest of
     * spikes surging up, wind and snow driven on ahead of it, {@code strength} 1 as it leaves the palm, less as it spreads; {@code base} and {@code half} the way it
     * runs and half its width (radians).
     */
    public static void ageFront(FireMesh.Sink sink, double[] points, int count, double base, double half, double strength, double age, int seed) {
        double st = clamp(strength);
        for (int i = 0; i < count; i++) {
            double ang = base - half + 2.0 * half * i / Math.max(1, count - 1);
            double ux = Math.cos(ang);
            double uz = Math.sin(ang);
            double x = points[i * 3];
            double y = points[i * 3 + 1];
            double z = points[i * 3 + 2];
            // a crest of spikes surging up under the front and sinking again behind it
            for (int k = 0; k < 4; k++) {
                double wide = (k - 1.5) * 0.25 * between(points, count, i);
                double beat = (age * 0.34 + rand(seed + i, k)) % 1.0;
                double rise = Math.sin(Math.PI * beat);
                double back = 1.7 * beat - 0.4;
                double lean = 0.35 + 0.3 * rand(seed + i, 5 + k);
                double l = Math.sqrt(1.0 + lean * lean);
                double tall = (0.6 + 0.9 * rand(seed + i, 8 + k)) * (0.6 + 0.4 * st) * rise;
                HieArt.crystal(sink, x - ux * back - uz * wide, y - 0.1, z - uz * back + ux * wide, ux * lean / l, 1.0 / l, uz * lean / l, tall, 0.06 + tall * 0.16, 0.8, 4,
                    0.55, 0.0, 0.95, k % 2 == 0, seed + i * 5 + k);
            }
            for (int k = 0; k < 2; k++) {
                double h = 0.25 + 0.8 * k + 0.4 * rand(seed + i, 10 + k);
                FireMesh.streak(sink, x + ux * 0.8, y + h, z + uz * 0.8, ux, 0.06, uz, 1.6 + 1.6 * st, 0.05 + 0.04 * st, k == 0 ? PALE : SKY, 0.85 * st);
            }
            for (int k = 0; k < 3; k++) {
                double t = (age * 0.3 + rand(seed + i, 20 + k)) % 1.0;
                crumb(sink, x - ux * 1.5 * t, y + 0.3 + 1.3 * Math.sin(t * 2.6) * (0.5 + 0.5 * rand(seed + i, 30 + k)), z - uz * 1.5 * t, 0.09, age * 0.3 + k, 1.0 - t);
            }
        }
    }

    /** How far apart the front's points are at {@code i} (blocks). */
    private static double between(double[] points, int count, int i) {
        int j = i + 1 < count ? i + 1 : i - 1;
        return count < 2 ? 1.0 : Math.sqrt(Math.pow(points[i * 3] - points[j * 3], 2) + Math.pow(points[i * 3 + 2] - points[j * 3 + 2], 2));
    }

    // ------------------------------------------------------------------------------------------------------ the glove's blow

    /** How long the Ice Glove's blow is seen (ticks). */
    public static final double GLOVE_LIFE = 34.0;

    /**
     * The Ice Glove's blow from the fist at ({@code x}, {@code y}, {@code z}) along ({@code lx}, {@code ly}, {@code lz}) (unit): the mark over
     * the fist, a thicket of spires driven out of it into the air ahead, three rings of frost thrown out along it, and everything breaking at
     * once into snow.
     */
    public static void gloveBlow(FireMesh.Sink sink, double x, double y, double z, double lx, double ly, double lz, double reach, double age, int seed) {
        if (age < 0.0 || age > GLOVE_LIFE) {
            return;
        }
        double ll = Math.max(1.0E-6, Math.sqrt(lx * lx + ly * ly + lz * lz));
        lx /= ll;
        ly /= ll;
        lz /= ll;
        bloom(sink, x, y, z, lx, ly, lz, reach * 0.62, 0.42, 13, 9.0, age, seed);
        mark(sink, x + lx * 0.6, y + ly * 0.6, z + lz * 0.6, 2.6, age, seed);
        for (int k = 0; k < 3; k++) {
            double a = age - k * 1.4;
            if (a > 0.0 && a < 9.0) {
                double go = HieArt.ease(a / 9.0);
                double d = 0.5 + reach * go;
                FireMesh.ring(sink, x + lx * d, y + ly * d, z + lz * d, lx, ly, lz, 0.5 + d * 0.5, 0.3 + 0.2 * d * 0.5, 0.3, k == 1 ? SKY : PALE, 0.8 * (1.0 - a / 9.0));
            }
        }
        snow(sink, x + lx * reach * 0.4, y + ly * reach * 0.4, z + lz * reach * 0.4, reach * 0.42, 34, age - 1.0, GLOVE_LIFE - 1.0, seed + 90);
    }

    // ------------------------------------------------------------------------------------------------------ the orb

    /**
     * The Ice Ball's orb at ({@code x}, {@code y}, {@code z}), {@code radius} round: a hard star of spikes about a deep blue heart, turning, a
     * snowflake held in it, snow falling off it.
     */
    public static void orb(FireMesh.Sink sink, double x, double y, double z, double radius, double age, int seed) {
        double turn = age * 0.28;
        double c = Math.cos(turn);
        double n = Math.sin(turn);
        for (int k = 0; k < 14; k++) {
            double b = 1.0 - (k + 0.5) * 2.0 / 14.0;
            double r = Math.sqrt(1.0 - b * b);
            double a = k * 2.39996;
            double px = Math.cos(a) * r;
            double pz = Math.sin(a) * r;
            double ux = px * c - pz * n;
            double uz = px * n + pz * c;
            double len = radius * (0.9 + 0.3 * rand(seed, k)) * (0.94 + 0.06 * Math.sin(age * 0.9 + k));
            HieArt.crystal(sink, x + ux * radius * 0.12, y + b * radius * 0.12, z + uz * radius * 0.12, ux, b, uz, len, radius * 0.3, 1.0, 5, 0.6, 0.0, 0.8, true, seed + k);
        }
        FireMesh.shell(sink, x, y, z, radius * 0.5, BLUE, 0.9, 0.2);
        FireMesh.shell(sink, x, y, z, radius * 1.5, SKY, 0.28, 0.0);
        flake(sink, x, y, z, radius * 2.7, turn * 0.7, 1.0, 0.75);
    }

    /**
     * The orb gathering between the hands at ({@code x}, {@code y}, {@code z}), {@code age} ticks in: splinters and flakes torn out of the air all
     * round and drawn in to it on a curl, the star growing spike by spike.
     */
    public static void gather(FireMesh.Sink sink, double x, double y, double z, double radius, double age, int seed) {
        orb(sink, x, y, z, radius * (0.15 + 0.85 * HieArt.snap(age / 7.0)), age, seed);
        for (int k = 0; k < 16; k++) {
            double t = (age * 0.15 + rand(seed, 700 + k)) % 1.0;
            double b = (rand(seed, 710 + k) - 0.5) * 1.6;
            double a = 6.283 * rand(seed, 720 + k) + 2.6 * t;
            double c = Math.sqrt(Math.max(0.0, 1.0 - b * b * 0.8));
            double d = radius * (1.0 + 4.6 * (1.0 - t) * (1.0 - t));
            double dx = Math.cos(a) * c;
            double dz = Math.sin(a) * c;
            if (k % 2 == 0) {
                double len = radius * (0.5 + 0.4 * rand(seed, 730 + k));
                double l = Math.max(1.0E-6, Math.sqrt(dx * dx + b * b + dz * dz));
                HieArt.crystal(sink, x + dx * d, y + b * d, z + dz * d, -dx / l, -b / l, -dz / l, len, len * 0.2, 0.8, 4, 0.5, 0.3, Math.min(1.0, t * 2.5), true, seed + 740 + k);
            } else {
                crumb(sink, x + dx * d, y + b * d, z + dz * d, radius * 0.3, age * 0.2 + k, Math.min(1.0, t * 2.5));
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ ice on the fist

    /**
     * The Ice Glove's gauntlet in a hand's grip frame (the frame held weapons are drawn in: the fist at the origin, the forearm up +y),
     * {@code grow} 0 to 1 as it forms: a great cut block of ice with a dark heart over the fist and wrist, long spikes driven out of its
     * knuckles and a collar of shorter ones up the forearm; {@code shimmer} (0 to 1) runs a glint round it.
     */
    public static void glove(FireMesh.Sink sink, double grow, double shimmer) {
        double g = HieArt.snap(grow);
        if (g < 0.02) {
            return;
        }
        heart(sink, 0.0, 0.42 * g, 0.0, 0.0, -1.0, 0.0, 0.82 * g, 0.24 * g, 1.0, 41);
        HieArt.crystal(sink, 0.0, 0.5 * g, 0.0, 0.0, -1.0, 0.0, 0.98 * g, 0.37 * g, 1.0, 7, 0.34, 0.16, 0.72, true, 41);
        for (int k = 0; k < 11; k++) {
            boolean front = k < 4;
            double a = front ? k * 1.5708 + 0.5 : (k - 4) * 0.8976 + 0.2;
            double out = front ? 0.28 : 0.95 + 0.25 * rand(41, k);
            double ux = Math.cos(a) * out;
            double uz = Math.sin(a) * out;
            double l = Math.sqrt(ux * ux + 1.0 + uz * uz);
            double len = (front ? 0.62 : 0.4 + 0.16 * rand(42, k)) * HieArt.snap(grow * 1.4 - 0.4 - k * 0.02);
            double at = front ? 0.12 : 0.25;
            spire(sink, Math.cos(a) * at * g, (front ? -0.22 : -0.08) * g, Math.sin(a) * at * g, ux / l, -1.0 / l, uz / l, len, len * 0.2, 1.0, 40 + k);
        }
        for (int k = 0; k < 6; k++) {
            double a = k * 1.0472 + 0.8;
            double len = (0.26 + 0.12 * rand(43, k)) * HieArt.snap(grow * 1.3 - 0.3);
            HieArt.crystal(sink, Math.cos(a) * 0.3 * g, (0.2 + 0.05 * (k % 3)) * g, Math.sin(a) * 0.3 * g, Math.cos(a) * 0.72, 0.69, Math.sin(a) * 0.72, len, len * 0.24, 0.8, 5,
                0.5, 0.0, 0.92, true, 60 + k);
        }
        double turn = shimmer * 6.283;
        FireMesh.shell(sink, Math.cos(turn) * 0.34 * g, -0.1 * g, Math.sin(turn) * 0.34 * g, 0.12 * g, WHITE, 0.7, 0.0);
    }

    /**
     * The fist sheathed in ice at ({@code x}, {@code y}, {@code z}), driven along ({@code ux}, {@code uy}, {@code uz}) (unit): a cut block with a
     * dark heart and spikes swept forward from its knuckles; {@code size} 1 for a fist, {@code age} ticks since it began to form.
     */
    public static void coat(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double size, double age, int seed) {
        double g = HieArt.snap(age / 4.0) * size;
        if (g < 0.02) {
            return;
        }
        HieArt.crystal(sink, x - ux * 0.24 * g, y - uy * 0.24 * g, z - uz * 0.24 * g, ux, uy, uz, 0.52 * g, 0.2 * g, 1.0, 6, 0.4, 0.2, 0.8, true, seed);
        FireMesh.basis(ux, uy, uz, CONE);
        for (int k = 0; k < 6; k++) {
            double a = k * 1.0472 + 0.4;
            double ox = CONE[0] * Math.cos(a) + CONE[3] * Math.sin(a);
            double oy = CONE[1] * Math.cos(a) + CONE[4] * Math.sin(a);
            double oz = CONE[2] * Math.cos(a) + CONE[5] * Math.sin(a);
            double out = k % 2 == 0 ? 0.35 : 0.8;
            double l = Math.sqrt(1.0 + out * out);
            double len = (k % 2 == 0 ? 0.34 : 0.22) * g;
            HieArt.crystal(sink, x + (ux * 0.04 + ox * 0.1) * g, y + (uy * 0.04 + oy * 0.1) * g, z + (uz * 0.04 + oz * 0.1) * g, (ux + ox * out) / l, (uy + oy * out) / l,
                (uz + oz * out) / l, len, len * 0.24, 0.9, 5, 0.5, 0.0, 0.95, true, seed + 3 + k);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the skate

    /**
     * What a body skating the Ice Road throws up, drawn where it is ({@code x}, {@code y}, {@code z} its feet), going ({@code vx}, {@code vz})
     * a tick, {@code height} tall: a rooster tail of snow and splinters off the skates to both sides, wind streaming past the body and
     * flakes whirling in its lee. Nothing of it is left behind on the ground.
     */
    public static void skate(FireMesh.Sink sink, double x, double y, double z, double vx, double vz, double height, double age, int seed) {
        double sp = Math.sqrt(vx * vx + vz * vz);
        double fx = sp > 1.0E-3 ? vx / sp : 0.0;
        double fz = sp > 1.0E-3 ? vz / sp : 1.0;
        double pace = clamp(sp / 1.1) * clamp(age / 3.0);
        if (pace < 0.03) {
            return;
        }
        double sx = -fz;
        double sz = fx;
        for (int k = 0; k < 10; k++) {
            double t = (age * 0.17 + rand(seed, k)) % 1.0;
            double side = (rand(seed, 40 + k) - 0.5) * 1.3;
            FireMesh.streak(sink, x - fx * (0.2 + 2.4 * t) + sx * side, y + height * (0.1 + 0.85 * rand(seed, 20 + k)), z - fz * (0.2 + 2.4 * t) + sz * side, -fx, 0.0, -fz,
                1.0 + 1.5 * pace, 0.035 + 0.02 * rand(seed, 60 + k), k % 3 == 0 ? SKY : PALE, 0.8 * pace * (1.0 - t));
        }
        double quality = FireMesh.quality;
        FireMesh.quality = quality * FOG_DETAIL;
        for (int k = 0; k < 14; k++) {
            double t = (age * 0.15 + k / 14.0) % 1.0;
            double side = (k % 2 == 0 ? -1.0 : 1.0) * (0.12 + (0.3 + 0.5 * rand(seed, 90 + k)) * t);
            double r = (0.05 + 0.1 * Math.sin(Math.PI * t)) * (0.7 + 0.6 * rand(seed, 95 + k)) * pace;
            puff(sink, x - fx * (0.2 + 1.5 * t) + sx * side, y + 0.06 + 1.3 * t - 1.35 * t * t, z - fz * (0.2 + 1.5 * t) + sz * side, r, age, seed + 80 + k);
        }
        FireMesh.quality = quality;
        for (int k = 0; k < 14; k++) {
            double t = (age * 0.15 + rand(seed, 100 + k)) % 1.0;
            double side = (k % 2 == 0 ? -1.0 : 1.0) * (0.35 + 0.9 * t * (0.6 + 0.6 * rand(seed, 110 + k)));
            double up = 2.1 * t - 2.3 * t * t;
            double ux = -fx * 0.7 + sx * side;
            double uz = -fz * 0.7 + sz * side;
            double uy = 1.5 - 3.0 * t;
            double ul = Math.sqrt(ux * ux + uy * uy + uz * uz);
            double len = 0.1 + 0.18 * rand(seed, 120 + k);
            HieArt.crystal(sink, x - fx * (0.2 + 1.5 * t) + sx * side, y + 0.05 + Math.max(0.0, up), z - fz * (0.2 + 1.5 * t) + sz * side, ux / ul, uy / ul, uz / ul, len,
                len * 0.26, 0.8, 4, 0.5, 0.3, 0.95 * pace * Math.min(1.0, 3.0 - 3.0 * t), true, seed + 130 + k);
        }
        for (int k = 0; k < 10; k++) {
            double t = (age * 0.1 + rand(seed, 140 + k)) % 1.0;
            double a = 6.283 * rand(seed, 150 + k) + age * 0.25;
            crumb(sink, x - fx * (0.3 + 2.2 * t) + Math.cos(a) * 0.7 * t * sx, y + 0.3 + height * 0.7 * rand(seed, 160 + k) + 0.2 * Math.sin(a), z - fz * (0.3 + 2.2 * t)
                + Math.cos(a) * 0.7 * t * sz, 0.08, age * 0.3 + k, pace * (1.0 - t));
        }
    }

    // ------------------------------------------------------------------------------------------------------ the body of ice

    /** How long the body of ice takes to break under a blow and be whole again (ticks). */
    public static final double SCATTER_LIFE = 13.0;

    /**
     * A blow passing through the body of ice ({@code x}, {@code y}, {@code z} its middle, {@code height} tall): it breaks apart along the shape
     * of a body, splinters hang turning about it and are drawn back into place, the mark flashing where they close.
     */
    public static void scatter(FireMesh.Sink sink, double x, double y, double z, double height, double age, int seed) {
        if (age < 0.0 || age > SCATTER_LIFE) {
            return;
        }
        double u = age / SCATTER_LIFE;
        double out = Math.sin(Math.PI * Math.pow(u, 0.7));
        for (int k = 0; k < 22; k++) {
            double up = (rand(seed, 4010 + k) - 0.5) * height * 0.95;
            double wide = Math.abs(up) < height * 0.28 ? 0.42 : 0.2;
            double a = 6.283 * rand(seed, 4000 + k) + out * 0.8;
            double far = wide + out * (0.35 + 0.75 * rand(seed, 4040 + k));
            double dx = Math.cos(a);
            double dz = Math.sin(a);
            double tilt = age * 0.3 + k;
            double ux = dx * Math.cos(tilt);
            double uy = 0.6 + 0.4 * Math.sin(tilt);
            double uz = dz * Math.cos(tilt);
            double ul = Math.sqrt(ux * ux + uy * uy + uz * uz);
            double len = 0.2 + 0.26 * rand(seed, 4070 + k);
            HieArt.crystal(sink, x + dx * far, y + up + out * 0.15, z + dz * far, ux / ul, uy / ul, uz / ul, len, len * 0.3, 0.8, 5, 0.45, 0.3, 0.95 * (1.0 - u * u * u),
                k % 2 == 0, seed + k);
        }
        if (u > 0.45) {
            flake(sink, x, y, z, height * 0.8 * (1.3 - 0.4 * u), u, 1.0, 0.8 * Math.sin(Math.PI * (u - 0.45) / 0.55));
        }
        snow(sink, x, y, z, 1.1, 10, age, SCATTER_LIFE, seed + 60);
    }

    // ------------------------------------------------------------------------------------------------------ the cold about its user

    /** How long one breath hangs in the air (ticks), and how often one is let out. */
    public static final double BREATH = 26.0;
    public static final int BREATHES = 64;

    /** A breath seen in the cold, {@code age} ticks old, let out at ({@code x}, {@code y}, {@code z}) along ({@code lx}, {@code lz}) (unit, level). */
    public static void breath(FireMesh.Sink sink, double x, double y, double z, double lx, double lz, double age, int seed) {
        if (age < 0.0 || age > BREATH) {
            return;
        }
        double u = age / BREATH;
        for (int k = 0; k < 3; k++) {
            double go = (0.12 + 0.42 * HieArt.ease(u)) * (0.6 + 0.3 * k);
            FireMesh.shell(sink, x + lx * go + 0.04 * (rand(seed, k) - 0.5), y + 0.16 * u + 0.03 * k, z + lz * go + 0.04 * (rand(seed, 5 + k) - 0.5), 0.05 + 0.13 * u + 0.02 * k,
                WHITE, 0.34 * (1.0 - u) * clamp(age / 2.0), 0.0);
        }
    }

    /** A few flakes always falling close about the body of ice ({@code x}, {@code y}, {@code z} its feet, {@code height} tall). */
    public static void chill(FireMesh.Sink sink, double x, double y, double z, double height, double clock, int seed) {
        for (int k = 0; k < 7; k++) {
            double t = (clock * (0.011 + 0.006 * rand(seed, k)) + rand(seed, 10 + k)) % 1.0;
            double a = 6.283 * rand(seed, 20 + k) + clock * 0.012;
            double r = 0.45 + 0.35 * rand(seed, 30 + k);
            crumb(sink, x + Math.cos(a) * r, y + height * (1.05 - t), z + Math.sin(a) * r, 0.045, clock * 0.06 + k, Math.min(1.0, 4.0 * Math.min(t, 1.0 - t)) * 0.9);
        }
    }
}

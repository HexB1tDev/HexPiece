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
package com.hexhaki.piece.yami;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * The darkness itself (pure: no game class; {@link Ink} takes what is drawn): black ink, flat and without a light in it, its edge flowing
 * and torn and breaking up into sprayed grain. Everything here is put together out of the tiles of one picture: masses of it that boil,
 * tongues of black fire, streams, a sea of it on the ground, the eight-bladed vortex, the twister, the ball. All points are from the eye;
 * {@code time} is in ticks.
 */
public final class DarkArt {
    /** How many pictures of it go by in a tick: drawn by hand, not poured. */
    private static final double BEAT = 0.5;
    private static final double[] Q = new double[12];
    private static final float[] UV = new float[8];
    private static final double[] RIGHT = new double[3];
    private static final double[] UP = new double[3];
    private static final int MOST = 40;
    private static final double[] LINE = new double[MOST * 3];
    private static final double[] HALF = new double[MOST];
    private static final double[] SHOWN = new double[MOST];
    private static final double[] SIDES = new double[MOST * 6];

    private DarkArt() {
    }

    static double[] unit(double x, double y, double z) {
        double l = Math.sqrt(x * x + y * y + z * z);
        return l < 1.0E-9 ? new double[] {0.0, 1.0, 0.0} : new double[] {x / l, y / l, z / l};
    }

    private static double clamp(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }

    private static double ramp(double t, double from, double to) {
        double k = clamp((t - from) / (to - from));
        return k * k * (3.0 - 2.0 * k);
    }

    private static int turn(double time, int seed, int frames) {
        return Math.floorMod((int) Math.floor(time * BEAT) + seed * 5, frames);
    }

    // ------------------------------------------------------------------------------------------------------ the quads

    /** A tile of the picture for the four corners of {@link #Q} (foot left, foot right, head right, head left), mirrored or not. */
    private static void tile(double x, double y, double w, double h, boolean mirrored) {
        double in = 0.5;
        float u0 = (float) ((mirrored ? x + w - in : x + in) / Ink.WIDE);
        float u1 = (float) ((mirrored ? x + in : x + w - in) / Ink.WIDE);
        float v0 = (float) ((y + in) / Ink.HIGH);
        float v1 = (float) ((y + h - in) / Ink.HIGH);
        UV[0] = u0;
        UV[1] = v1;
        UV[2] = u1;
        UV[3] = v1;
        UV[4] = u1;
        UV[5] = v0;
        UV[6] = u0;
        UV[7] = v0;
    }

    private static void corner(int i, double x, double y, double z) {
        Q[i * 3] = x;
        Q[i * 3 + 1] = y;
        Q[i * 3 + 2] = z;
    }

    /** {@link #RIGHT} and {@link #UP}: across and up as the eye sees a thing at ({@code x}, {@code y}, {@code z}), turned by {@code roll}. */
    private static void screen(double x, double y, double z, double roll) {
        double[] d = unit(x, y, z);
        double flat = Math.hypot(d[0], d[2]);
        double rx = flat < 1.0E-4 ? 1.0 : -d[2] / flat;
        double rz = flat < 1.0E-4 ? 0.0 : d[0] / flat;
        double ux = -d[1] * (flat < 1.0E-4 ? 0.0 : d[0] / flat);
        double uy = flat;
        double uz = -d[1] * (flat < 1.0E-4 ? 1.0 : d[2] / flat);
        double c = Math.cos(roll);
        double s = Math.sin(roll);
        RIGHT[0] = rx * c + ux * s;
        RIGHT[1] = uy * s;
        RIGHT[2] = rz * c + uz * s;
        UP[0] = ux * c - rx * s;
        UP[1] = uy * c;
        UP[2] = uz * c - rz * s;
    }

    /** The tile set in {@link #UV}, turned to the eye, {@code w} and {@code h} from its middle to its sides. */
    private static void sprite(Ink ink, double x, double y, double z, double w, double h, double roll, double alpha) {
        screen(x, y, z, roll);
        for (int i = 0; i < 4; i++) {
            double a = (i == 0 || i == 3 ? -1.0 : 1.0) * w;
            double b = (i < 2 ? -1.0 : 1.0) * h;
            corner(i, x + RIGHT[0] * a + UP[0] * b, y + RIGHT[1] * a + UP[1] * b, z + RIGHT[2] * a + UP[2] * b);
        }
        ink.quad(Q, UV, alpha);
    }

    /** The tile set in {@link #UV} standing on ({@code x}, {@code y}, {@code z}) along the unit {@code d}, {@code high}, {@code half} to either side. */
    private static void standing(Ink ink, double x, double y, double z, double dx, double dy, double dz, double high, double half, double alpha) {
        double mx = x + dx * high * 0.5;
        double my = y + dy * high * 0.5;
        double mz = z + dz * high * 0.5;
        double sx = dy * mz - dz * my;
        double sy = dz * mx - dx * mz;
        double sz = dx * my - dy * mx;
        double l = Math.sqrt(sx * sx + sy * sy + sz * sz);
        double far = Math.sqrt(mx * mx + my * my + mz * mz);
        if (l < 0.05 * far) { // along the look: as wide as it ever is, whichever way
            screen(mx, my, mz, 0.0);
            sx = RIGHT[0];
            sy = RIGHT[1];
            sz = RIGHT[2];
            l = 1.0;
        }
        double k = half / l;
        corner(0, x - sx * k, y - sy * k, z - sz * k);
        corner(1, x + sx * k, y + sy * k, z + sz * k);
        corner(2, x + dx * high + sx * k, y + dy * high + sy * k, z + dz * high + sz * k);
        corner(3, x + dx * high - sx * k, y + dy * high - sy * k, z + dz * high - sz * k);
        ink.quad(Q, UV, alpha);
    }

    /**
     * A row of the picture laid along {@link #LINE} ({@code n} points), {@link #HALF} to either side of it, {@link #SHOWN} of it there, turned
     * to the eye; {@code from}: where on the row it starts, {@code a} a block of it how much of the row.
     */
    private static void band(Ink ink, int row, int n, double from, double a) {
        for (int i = 0; i < n; i++) {
            int p = Math.max(0, i - 1) * 3;
            int q = Math.min(n - 1, i + 1) * 3;
            double tx = LINE[q] - LINE[p];
            double ty = LINE[q + 1] - LINE[p + 1];
            double tz = LINE[q + 2] - LINE[p + 2];
            double x = LINE[i * 3];
            double y = LINE[i * 3 + 1];
            double z = LINE[i * 3 + 2];
            double sx = ty * z - tz * y;
            double sy = tz * x - tx * z;
            double sz = tx * y - ty * x;
            double l = Math.sqrt(sx * sx + sy * sy + sz * sz);
            double whole = Math.sqrt((tx * tx + ty * ty + tz * tz) * (x * x + y * y + z * z));
            if (l < 0.04 * whole + 1.0E-9) {
                screen(x, y, z, 0.0);
                sx = RIGHT[0];
                sy = RIGHT[1];
                sz = RIGHT[2];
                l = 1.0;
            }
            double k = HALF[i] / l;
            SIDES[i * 6] = x - sx * k;
            SIDES[i * 6 + 1] = y - sy * k;
            SIDES[i * 6 + 2] = z - sz * k;
            SIDES[i * 6 + 3] = x + sx * k;
            SIDES[i * 6 + 4] = y + sy * k;
            SIDES[i * 6 + 5] = z + sz * k;
        }
        float v0 = (float) ((row + 0.5) / Ink.HIGH);
        float v1 = (float) ((row + 255.5) / Ink.HIGH);
        double u = from;
        for (int i = 0; i + 1 < n; i++) {
            double long_ = Math.sqrt(Math.pow(LINE[i * 3 + 3] - LINE[i * 3], 2) + Math.pow(LINE[i * 3 + 4] - LINE[i * 3 + 1], 2) + Math.pow(LINE[i * 3 + 5] - LINE[i * 3 + 2], 2));
            double next = u + long_ * a;
            System.arraycopy(SIDES, i * 6, Q, 0, 6);
            System.arraycopy(SIDES, i * 6 + 9, Q, 6, 3);
            System.arraycopy(SIDES, i * 6 + 6, Q, 9, 3);
            UV[0] = (float) u;
            UV[1] = v0;
            UV[2] = (float) u;
            UV[3] = v1;
            UV[4] = (float) next;
            UV[5] = v1;
            UV[6] = (float) next;
            UV[7] = v0;
            ink.quad(Q, UV, Math.min(SHOWN[i], SHOWN[i + 1]));
            u = next;
        }
    }

    // ------------------------------------------------------------------------------------------------------ fire

    /** A tongue of black fire out of ({@code x}, {@code y}, {@code z}) along a way, {@code high}, {@code wide} at its waist. */
    public static void lick(Ink ink, double x, double y, double z, double dx, double dy, double dz, double high, double wide, double time, int seed) {
        if (high < 0.03 || wide < 0.004) {
            return;
        }
        double[] d = unit(dx, dy, dz);
        tile(turn(time, seed, Ink.FLAMES) * 128, Ink.FLAME_Y, 128, 256, (seed & 1) == 0);
        double breath = 1.0 + 0.10 * Math.sin(time * 0.23 + seed * 1.3);
        standing(ink, x, y, z, d[0], d[1], d[2], high * 1.3 * breath, Math.max(wide * 2.3, high * 0.16), 1.0);
    }

    /** A piece torn off it, {@code size} across, going along a way. */
    static void scrap(Ink ink, double x, double y, double z, double size, int seed, double time) {
        tile(Math.floorMod(seed, Ink.SCRAPS) * 128, Ink.SCRAP_Y, 128, 128, (seed & 8) == 0);
        sprite(ink, x, y, z, size * 1.8, size * 1.8, seed * 1.7 + time * 0.06 * ((seed & 1) == 0 ? 1 : -1), 1.0);
    }

    /** A rag of it torn loose, both its ends ragged: out of ({@code x}, {@code y}, {@code z}) along a unit, {@code high}, {@code wide} at its waist. */
    static void shred(Ink ink, double x, double y, double z, double dx, double dy, double dz, double high, double wide, int seed) {
        if (high < 0.04 || wide < 0.006) {
            return;
        }
        tile((seed & 4) == 0 ? 0 : 512, Ink.SCRAP_Y, 128, 128, (seed & 1) == 0);
        standing(ink, x - dx * high * 0.2, y - dy * high * 0.2, z - dz * high * 0.2, dx, dy, dz, high * 1.4, wide * 2.6, 1.0);
    }

    /** A fire of it on ({@code x}, {@code y}, {@code z}), {@code r} across, {@code high}, of {@code count} tongues, leaning by ({@code wx}, {@code wz}). */
    public static void fire(Ink ink, double x, double y, double z, double r, double high, int count, double wx, double wz, double time, int seed) {
        for (int i = 0; i < count; i++) {
            int own = seed + i * 37;
            double off = Math.sqrt((i + 0.5) / count);
            double a = i * 2.39996 + 0.4 * FireMesh.rand(own, 1);
            double c = Math.cos(a) * off * r;
            double s = Math.sin(a) * off * r;
            double tall = high * (1.0 - 0.55 * off * off) * (0.72 + 0.4 * FireMesh.rand(own, 2));
            lick(ink, x + c, y, z + s, wx + c * 0.16 / Math.max(0.2, r), 1.0, wz + s * 0.16 / Math.max(0.2, r), tall, 0.16 * r + 0.07 * high, time, own);
        }
    }

    // ------------------------------------------------------------------------------------------------------ masses of it

    public static void mass(Ink ink, double x, double y, double z, double r, double tongues, double time, int seed) {
        mass(ink, x, y, z, r, tongues, true, time, seed);
    }

    /** A mass of it, {@code r} across from its middle, boiling; {@code tongues} of fire off the top of it; {@code torn}: a second one behind it. */
    public static void mass(Ink ink, double x, double y, double z, double r, double tongues, boolean torn, double time, int seed) {
        mass(ink, x, y, z, r, tongues, torn, 0.0, time, seed);
    }

    /** The same, {@code gone} 0 to 1 of the way to tearing away to nothing. */
    public static void mass(Ink ink, double x, double y, double z, double r, double tongues, boolean torn, double gone, double time, int seed) {
        if (r < 0.02 || gone >= 0.999) {
            return;
        }
        screen(x, y, z, 0.0);
        double rx = RIGHT[0];
        double ry = RIGHT[1];
        double rz = RIGHT[2];
        double ux = UP[0];
        double uy = UP[1];
        double uz = UP[2];
        int many = gone > 0.25 ? 0 : (int) Math.round(Math.min(7.0, tongues));
        for (int i = 0; i < many; i++) {
            int own = seed + 60 + i * 31;
            double side = many == 1 ? 0.0 : (i + 0.5) / many * 2.0 - 1.0;
            double c = side * 0.62 * r;
            double up = 0.34 * r * (1.0 - side * side);
            lick(ink, x + rx * c + ux * up, y + ry * c + uy * up, z + rz * c + uz * up, rx * side * 0.35, 1.0 + ry * side * 0.35, rz * side * 0.35,
                r * (0.95 + 0.5 * FireMesh.rand(own, 1)) * (1.0 - 0.3 * side * side), r * 0.2, time, own);
        }
        if (torn) {
            double a = seed * 0.9;
            puff(ink, x + rx * 0.3 * r * Math.cos(a), y + ry * 0.3 * r * Math.cos(a) + 0.12 * r, z + rz * 0.3 * r * Math.cos(a), r * 0.95, 0.25 * Math.sin(a), gone, time, seed + 3);
        }
        puff(ink, x, y, z, r, 0.2 * Math.sin(seed * 2.1), gone, time, seed);
    }

    private static void puff(Ink ink, double x, double y, double z, double r, double roll, double gone, double time, int seed) {
        int frame = gone <= 0.0 ? turn(time, seed, Ink.PUFFS) : Ink.PUFFS + Math.min(Ink.PUFFS - 1, (int) (gone * Ink.PUFFS));
        tile(frame % 8 * 256, frame / 8 * 256, 256, 256, (seed & 1) == 0);
        double size = r * 1.75 * (1.0 + 0.25 * gone);
        sprite(ink, x, y, z, size, size, roll, 1.0);
    }

    /**
     * A stream of it from one point to another, {@code thick} where it starts, {@code tip} where it ends (half of it), {@code wild} blocks out
     * of the straight, running along itself by {@code run}.
     */
    public static void stream(Ink ink, double x, double y, double z, double tx, double ty, double tz, double thick, double tip, double wild, double run, double time,
                              int seed) {
        double dx = tx - x;
        double dy = ty - y;
        double dz = tz - z;
        double far = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (far < 0.05 || Math.max(thick, tip) < 0.01) {
            return;
        }
        double[][] uv = square(dx / far, dy / far, dz / far);
        int n = Math.max(4, Math.min(18, (int) (far * 1.2) + 3));
        for (int i = 0; i < n; i++) {
            double k = i / (n - 1.0);
            double loose = wild * Math.sin(Math.PI * k);
            double a = loose * Math.sin(k * 5.0 + seed + time * 0.11);
            double b = loose * Math.sin(k * 4.1 + seed * 1.7 - time * 0.09);
            LINE[i * 3] = x + dx * k + uv[0][0] * a + uv[1][0] * b;
            LINE[i * 3 + 1] = y + dy * k + uv[0][1] * a + uv[1][1] * b;
            LINE[i * 3 + 2] = z + dz * k + uv[0][2] * a + uv[1][2] * b;
            HALF[i] = 2.0 * (thick + (tip - thick) * k) * Math.min(1.0, 0.12 + 5.0 * Math.min(k * 1.6, 1.0 - k));
            SHOWN[i] = 1.0;
        }
        double wide = Math.max(0.12, thick + tip);
        band(ink, Ink.STROKE_Y, n, FireMesh.rand(seed, 3) - run * time * 0.012 / wide, 1.0 / (16.0 * wide));
    }

    private static double[][] square(double dx, double dy, double dz) {
        double l = Math.hypot(dx, dz);
        double[] u = l < 1.0E-4 ? new double[] {1.0, 0.0, 0.0} : new double[] {dz / l, 0.0, -dx / l};
        return new double[][] {u, {dy * u[2] - dz * u[1], dz * u[0] - dx * u[2], dx * u[1] - dy * u[0]}};
    }

    /** A breath of it, {@code r} across from its middle, {@code k} 0 to 1 of the way to nothing: torn smoke from the first, swelling as it goes. */
    static void smoke(Ink ink, double x, double y, double z, double r, double k, int seed) {
        if (k >= 1.0 || r < 0.02) {
            return;
        }
        int frame = Ink.PUFFS + 1 + (int) (Math.max(0.0, k) * (Ink.PUFFS - 1.01));
        tile(frame % 8 * 256, 256, 256, 256, (seed & 1) == 0);
        double size = r * (1.5 + 1.1 * k);
        sprite(ink, x, y, z, size, size, seed * 1.9, 1.0);
    }

    // ------------------------------------------------------------------------------------------------------ the black hand

    /**
     * The eater's own hand, black to past the wrist, the black running out in points up the arm: from the elbow ({@code bx}, {@code by},
     * {@code bz}) to the fist ({@code fx}, {@code fy}, {@code fz}), ({@code sx}, {@code sy}, {@code sz}) a unit across the arm, {@code r} half as
     * thick as it; {@code up} 0 to 1: how far up the forearm it has come. A little ink smokes off it.
     */
    public static void glove(Ink ink, double bx, double by, double bz, double fx, double fy, double fz, double sx, double sy, double sz, double r, double up, double time,
                             int seed) {
        glove(ink, bx, by, bz, fx, fy, fz, sx, sy, sz, r, up, true, time, seed);
    }

    /** {@code smokes}: whether ink smokes off it; not where that would lie over a face held close to the eater's own eyes. */
    public static void glove(Ink ink, double bx, double by, double bz, double fx, double fy, double fz, double sx, double sy, double sz, double r, double up,
                             boolean smokes, double time, int seed) {
        double dx = fx - bx;
        double dy = fy - by;
        double dz = fz - bz;
        double far = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (far < 0.05) {
            return;
        }
        double[] d = {dx / far, dy / far, dz / far};
        double dot = sx * d[0] + sy * d[1] + sz * d[2];
        double[] u = unit(sx - d[0] * dot, sy - d[1] * dot, sz - d[2] * dot);
        double[] v = {d[1] * u[2] - d[2] * u[1], d[2] * u[0] - d[0] * u[2], d[0] * u[1] - d[1] * u[0]};
        // what smokes off it
        for (int i = 0; smokes && i < 4; i++) {
            double t = time / 20.0 + i * 0.25;
            double k = t - Math.floor(t);
            int own = seed + 90 + i * 23 + (int) Math.floor(t) * 7;
            double at = far * (0.6 + 0.5 * FireMesh.rand(own, 1));
            double c = (FireMesh.rand(own, 2) - 0.5) * 2.0 * r;
            smoke(ink, bx + d[0] * at + u[0] * c, by + d[1] * at + u[1] * c + 0.08 + 0.15 * k, bz + d[2] * at + u[2] * c, r * 0.5, k, own);
        }
        // the hand
        double wrist = far * (0.5 - 0.38 * clamp(up));
        double front = far + r * 0.42;
        for (int face = 0; face < 4; face++) {
            double[] a = face % 2 == 0 ? u : v;
            double[] b = face % 2 == 0 ? v : u;
            double out = face < 2 ? r : -r;
            for (int part = 0; part < 2; part++) {
                double from = part == 0 ? front : wrist;
                double to = part == 0 ? wrist : wrist - far * 0.5;
                for (int i = 0; i < 4; i++) {
                    double s = i == 0 || i == 3 ? -r : r;
                    double along = i < 2 ? to : from;
                    corner(i, bx + d[0] * along + a[0] * out + b[0] * s, by + d[1] * along + a[1] * out + b[1] * s, bz + d[2] * along + a[2] * out + b[2] * s);
                }
                if (part == 0) {
                    for (int i = 0; i < 4; i++) {
                        UV[i * 2] = (float) ((i < 2 ? 639.5 : 384.5) / Ink.WIDE);
                        UV[i * 2 + 1] = (float) ((2176 + (i == 0 || i == 3 ? 0.5 : 127.5)) / Ink.HIGH);
                    }
                } else {
                    // the black's end, in points
                    double start = (face * 0.11 + FireMesh.rand(seed, 7)) % 1.0;
                    for (int i = 0; i < 4; i++) {
                        UV[i * 2] = (float) (start + (i == 0 || i == 3 ? 0.0 : 0.11));
                        UV[i * 2 + 1] = (float) ((Ink.SHORE_Y + (i < 2 ? 250.0 : 40.0)) / Ink.HIGH);
                    }
                }
                ink.quad(Q, UV, 1.0);
            }
        }
        for (int i = 0; i < 4; i++) {
            double a = i == 0 || i == 3 ? -r : r;
            double b = i < 2 ? -r : r;
            corner(i, bx + d[0] * front + u[0] * a + v[0] * b, by + d[1] * front + u[1] * a + v[1] * b, bz + d[2] * front + u[2] * a + v[2] * b);
        }
        tile(256, 2176, 128, 128, false);
        ink.quad(Q, UV, 1.0);
    }

    // ------------------------------------------------------------------------------------------------------ the vortex

    /** How many spokes of it are drawn round. */
    private static final int SPOKES = 12;

    /**
     * The vortex before a palm at ({@code x}, {@code y}, {@code z}), facing along the unit ({@code nx}, {@code ny}, {@code nz}), {@code r}
     * across from its middle, {@code open} 0 to 1: bolts shot out to every side, which fatten and bend into eight blades. It is a funnel:
     * the same again, smaller and quicker, deeper in.
     */
    public static void wheel(Ink ink, double x, double y, double z, double nx, double ny, double nz, double r, double open, double turned, double time, int seed) {
        double size = r * (0.55 + 0.45 * Math.sqrt(clamp(open * 1.6)));
        int frame = Math.min(Ink.WHEELS - 1, (int) (open * (Ink.WHEELS - 0.01)));
        double[][] uv = square(nx, ny, nz);
        for (int deep = 1; deep >= 0; deep--) {
            if (deep > 0 && open < 0.4) {
                continue;
            }
            double big = size * (1.0 - 0.45 * deep) * 1.2;
            double back = -0.22 * r * deep;
            double spin = turned * (1.0 + 0.55 * deep) + deep * 0.4;
            for (int ring = 0; ring < 2; ring++) {
                double in = ring * 0.5;
                for (int i = 0; i < SPOKES; i++) {
                    for (int k = 0; k < 4; k++) {
                        double a = (i + (k == 1 || k == 2 ? 1 : 0)) * Math.PI * 2.0 / SPOKES;
                        double o = k < 2 ? in : in + 0.5;
                        double c = Math.cos(a) * o;
                        double s = Math.sin(a) * o;
                        double lift = back + 0.30 * r * o * o;
                        corner(k, x + (uv[0][0] * c + uv[1][0] * s) * big + nx * lift, y + (uv[0][1] * c + uv[1][1] * s) * big + ny * lift, z + (uv[0][2] * c + uv[1][2] * s) * big + nz * lift);
                        UV[k * 2] = (float) ((frame * 256 + 128.0 + 127.0 * Math.cos(a - spin) * o) / Ink.WIDE);
                        UV[k * 2 + 1] = (float) ((Ink.WHEEL_Y + 128.0 + 127.0 * Math.sin(a - spin) * o) / Ink.HIGH);
                    }
                    ink.quad(Q, UV, 1.0);
                }
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ on the ground

    /** How high the ground is at a point off a middle, over that middle. */
    public interface Lie {
        double at(double x, double z);
    }

    /**
     * A sea of it on the ground, {@code r} across from its middle: flat and black, long grey swells going round on it toward the middle, its
     * edge torn and running out in grain; {@code tongues} of black fire standing in it, {@code high}.
     */
    public static void sea(Ink ink, double x, double y, double z, double r, int tongues, double high, double time, int seed, Lie lie) {
        if (r < 0.08) {
            return;
        }
        double rim = Math.min(0.42 * r, 1.7);
        double flat = r - rim * 0.45;
        int sides = r > 7.0 ? 40 : r > 2.5 ? 28 : 20;
        double round = Math.max(1, Math.round(r / 5.0));
        double over = 0.03 + 0.0015 * Math.sqrt(x * x + y * y + z * z);
        for (int ring = 0; ring < 3; ring++) {
            double in = flat * ring / 3.0;
            double out = flat * (ring + 1) / 3.0;
            for (int i = 0; i < sides; i++) {
                lay(x, y, z, in, out, i, sides, over, lie);
                for (int k = 0; k < 4; k++) {
                    double o = k < 2 ? in : out;
                    double a = (i + (k == 1 || k == 2 ? 1.0 : 0.0)) / sides;
                    UV[k * 2] = (float) (a * round + 0.45 * (1.0 - o / flat) - time * 0.0035);
                    UV[k * 2 + 1] = (float) ((Ink.SWELL_Y + 1.0 + 254.0 * o / flat) / Ink.HIGH);
                }
                ink.quad(Q, UV, 1.0);
            }
        }
        double along = Math.max(1, Math.round(2.0 * Math.PI * r / (8.0 * rim)));
        for (int i = 0; i < sides; i++) {
            lay(x, y, z, flat, flat + rim, i, sides, over, lie);
            for (int k = 0; k < 4; k++) {
                double a = (i + (k == 1 || k == 2 ? 1.0 : 0.0)) / sides;
                UV[k * 2] = (float) (a * along - time * 0.002 + FireMesh.rand(seed, 5));
                UV[k * 2 + 1] = (float) ((Ink.SHORE_Y + (k < 2 ? 1.0 : 255.0)) / Ink.HIGH);
            }
            ink.quad(Q, UV, 1.0);
        }
        for (int i = 0; i < tongues; i++) {
            int own = seed + 900 + i * 29;
            double a = i * 2.39996 + 0.5 * FireMesh.rand(own, 1);
            double off = r * (0.55 + 0.45 * Math.sqrt(FireMesh.rand(own, 2)));
            double c = Math.cos(a) * off;
            double s = Math.sin(a) * off;
            double tall = high * (0.45 + 0.65 * FireMesh.rand(own, 3)) * (0.85 + 0.15 * Math.sin(time * 0.1 + own));
            lick(ink, x + c, y + (lie == null ? 0.0 : lie.at(c, s)) - 0.04, z + s, 0.0, 1.0, 0.0, tall, tall * 0.13 + 0.05, time, own);
        }
    }

    /** The {@code i}-th of {@code sides} pieces of a ring on the ground. */
    private static void lay(double x, double y, double z, double in, double out, int i, int sides, double over, Lie lie) {
        for (int k = 0; k < 4; k++) {
            double a = (i + (k == 1 || k == 2 ? 1 : 0)) * Math.PI * 2.0 / sides;
            double o = k < 2 ? in : out;
            double c = Math.cos(a) * o;
            double s = Math.sin(a) * o;
            corner(k, x + c, y + over + (lie == null ? 0.0 : lie.at(c, s)), z + s);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the twister

    public static void column(Ink ink, double x, double y, double z, double r, double high, double time, int seed) {
        twister(ink, x, y, z, 0.0, 1.0, 0.0, r, high, 1.7, time, seed);
    }

    /**
     * A twister of it {@code high} along a unit from ({@code x}, {@code y}, {@code z}), {@code r} from its middle to its side, {@code foot}
     * times that where it starts: torn sides, grey slashes going round its body and along it; it thins out into fire where it ends.
     */
    public static void twister(Ink ink, double x, double y, double z, double ux, double uy, double uz, double r, double high, double foot, double time, int seed) {
        if (r < 0.03 || high < 0.1) {
            return;
        }
        double[][] uv = square(ux, uy, uz);
        int n = Math.max(6, Math.min(22, (int) (high * 0.9) + 5));
        for (int i = 0; i < n; i++) {
            double k = i / (n - 1.0);
            double s = k * high;
            double a = r * 0.22 * Math.sin(s * 0.55 - time * 0.16 + seed);
            double b = r * 0.22 * Math.sin(s * 0.47 - time * 0.13 + seed * 2.0);
            double loose = Math.min(1.0, k * 5.0);
            LINE[i * 3] = x + ux * s + (uv[0][0] * a + uv[1][0] * b) * loose;
            LINE[i * 3 + 1] = y + uy * s + (uv[0][1] * a + uv[1][1] * b) * loose;
            LINE[i * 3 + 2] = z + uz * s + (uv[0][2] * a + uv[1][2] * b) * loose;
            double girth = 1.0 + (foot - 1.0) * Math.pow(Math.max(0.0, 1.0 - k / 0.32), 2.0);
            HALF[i] = r * 1.6 * girth * (1.0 + 0.07 * Math.sin(s * 1.3 - time * 0.3)) * Math.min(1.0, 0.08 + 1.3 * Math.sqrt((1.0 - k) * high / (4.0 * r)));
            SHOWN[i] = 1.0;
        }
        band(ink, Ink.TWIST_Y, n, FireMesh.rand(seed, 2) - time * 0.014 / Math.max(0.5, r), 1.0 / (16.0 * 1.6 * r));
        // where it ends: no cut, but fire of it
        for (int i = 0; i < 7; i++) {
            int own = seed + 500 + i * 17;
            double back = r * (1.1 + 2.6 * i / 7.0);
            int m = Math.max(0, Math.min(n - 1, (int) ((1.0 - back / high) * (n - 1)))) * 3;
            double a = i * 2.2 + time * 0.08;
            double c = Math.cos(a) * r * 0.6;
            double s = Math.sin(a) * r * 0.6;
            lick(ink, LINE[m] + uv[0][0] * c + uv[1][0] * s, LINE[m + 1] + uv[0][1] * c + uv[1][1] * s, LINE[m + 2] + uv[0][2] * c + uv[1][2] * s,
                ux + (uv[0][0] * c + uv[1][0] * s) * 0.2 / r, uy + (uv[0][1] * c + uv[1][1] * s) * 0.2 / r, uz + (uv[0][2] * c + uv[1][2] * s) * 0.2 / r,
                back * 0.8 + r * (0.5 + 0.9 * FireMesh.rand(own, 1)), r * 0.3, time, own);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the ball

    /** The ball, {@code r} from its middle to its side: perfectly round and black; {@code alive} 0 to 1: how much of it still boils behind it. */
    public static void ball(Ink ink, double x, double y, double z, double r, double alive, double time, int seed) {
        // drawn on its near side, as large as it is seen there: whatever it takes in is gone behind it, and the ground does not cut it
        double far = Math.sqrt(x * x + y * y + z * z);
        double k = Math.max(0.25, 1.0 - r / Math.max(r, far));
        x *= k;
        y *= k;
        z *= k;
        r *= k;
        if (alive > 0.05) {
            for (int i = 0; i < 3; i++) {
                double a = i * 2.0944 + time * 0.12;
                screen(x, y, z, 0.0);
                double c = Math.cos(a) * r * 0.3 * alive;
                double s = Math.sin(a) * r * 0.3 * alive;
                puff(ink, x + RIGHT[0] * c + UP[0] * s, y + RIGHT[1] * c + UP[1] * s, z + RIGHT[2] * c + UP[2] * s, r * (0.55 + 0.6 * alive), a, 0.0, time, seed + i * 3);
            }
        }
        tile(1024, 2048, 256, 256, false);
        sprite(ink, x, y, z, r * 1.39, r * 1.39, 0.0, 1.0);
    }

    // ------------------------------------------------------------------------------------------------------ the air round it

    /**
     * The air drawn into ({@code x}, {@code y}, {@code z}) from {@code from} blocks off: {@code count} scraps of ink on their way in, quicker
     * the nearer, drawn out long by it. ({@code nx}, {@code ny}, {@code nz}): the side it draws from (nothing: every side).
     */
    public static void inhale(Ink ink, double x, double y, double z, double nx, double ny, double nz, double from, int count, double size, double floor, double time, int seed) {
        for (int i = 0; i < count; i++) {
            int own = seed + i * 41;
            double lasts = 14.0 + 10.0 * FireMesh.rand(own, 1);
            double t = time / lasts + FireMesh.rand(own, 2);
            int turn = (int) Math.floor(t);
            double k = t - turn;
            double h = 1.0 - 2.0 * FireMesh.rand(own + turn * 7, 3);
            double a = Math.PI * 2.0 * FireMesh.rand(own + turn * 7, 4);
            double flat = Math.sqrt(1.0 - h * h);
            double[] d = unit(Math.cos(a) * flat + nx * 0.9, h + ny * 0.9, Math.sin(a) * flat + nz * 0.9);
            double off = from * (0.6 + 0.4 * FireMesh.rand(own, 5)) * (1.0 - k * k);
            double px = x + d[0] * off;
            double py = y + d[1] * off;
            double pz = z + d[2] * off;
            if (py < floor + 0.05 || off < 0.1) {
                continue;
            }
            double big = size * (0.7 + 0.8 * FireMesh.rand(own, 6)) * Math.min(1.0, k * 5.0);
            tile(Math.floorMod(own, 2) == 0 ? 0 : 512, Ink.SCRAP_Y, 128, 128, (own & 2) == 0); // (the two that are long)
            standing(ink, px, py, pz, -d[0], -d[1], -d[2], big * (3.0 + 5.0 * k), big * 1.5, 1.0);
        }
    }

    /** The light failing round it: a soft shade {@code r} across, no harder than {@code alpha}, brought before whatever stands in it. */
    public static void gloom(Ink ink, double x, double y, double z, double r, double alpha, double floor) {
        double far = Math.sqrt(x * x + y * y + z * z);
        if (r < 0.05 || alpha < 0.01 || far < 0.3) {
            return;
        }
        double near = Math.max(0.3, far - r);
        double k = near / far;
        tile(0, 2176, 128, 128, false);
        sprite(ink, x * k, y * k, z * k, r * k, r * k, 0.0, 0.5 * alpha * Math.min(1.0, far / r));
    }

    /** A limb of it along a line of {@code n} points ({@code wide}: half as thick as it is at each). */
    public static void limb(Ink ink, double[] line, double[] wide, int n, double teeth, double time, int seed) {
        double most = 0.1;
        for (int i = 0; i < n; i++) {
            LINE[i * 3] = line[i * 3];
            LINE[i * 3 + 1] = line[i * 3 + 1];
            LINE[i * 3 + 2] = line[i * 3 + 2];
            HALF[i] = wide[i] * 1.8;
            SHOWN[i] = 1.0;
            most = Math.max(most, wide[i]);
        }
        band(ink, Ink.STROKE_Y, n, FireMesh.rand(seed, 1) - time * 0.004, 1.0 / (16.0 * 1.8 * most));
    }
}

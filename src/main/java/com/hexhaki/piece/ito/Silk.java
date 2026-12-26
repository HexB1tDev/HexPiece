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
package com.hexhaki.piece.ito;

import static com.hexhaki.piece.matter.Matter.GOLDEN;
import static com.hexhaki.piece.matter.Matter.TURN;
import static com.hexhaki.piece.matter.Matter.clamp;
import static com.hexhaki.piece.matter.Matter.count;
import static com.hexhaki.piece.matter.Matter.ease;
import static com.hexhaki.piece.matter.Matter.hang;
import static com.hexhaki.piece.matter.Matter.rnd;
import static com.hexhaki.piece.matter.Matter.smooth;

import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.matter.Matter;
import com.hexhaki.piece.mera.FlameArt;

/**
 * What the String fruit's moves are made of, over the plain strings of {@link ItoArt}: cuts in the air with a keen edge, cord laid of
 * twisted plies, balls of wound thread, coils that close round a body, cut ends that spring back and curl, lances of thread, and ground
 * turned to woven string. Everything is relative to the eye, only what faces it is made, and what is far is made coarser.
 */
public final class Silk {
    private Silk() {
    }

    /** A string's colours (its core, its halo, its glow): plain, and coated with Armament. */
    static final int[] WHITE = {ItoArt.CORE, ItoArt.HALO, ItoArt.GLOW};
    static final int[] COAT = {ItoArt.COAT_CORE, ItoArt.COAT_HALO, ItoArt.COAT_GLOW};
    static final int[] HOT = {0xFFF3CE, 0xFFA63E, 0xFF5418};
    /** The five colours of Goshikito's five strings, thumb to little finger. */
    static final int[][] FIVE = {
        {0xFFB4D6, 0xFF4E9E, 0xFF2A86}, {0xFFEB9A, 0xFFBC1E, 0xFF9A08}, {0xAEFFC8, 0x34D878, 0x10B258}, {0xAEDEFF, 0x38A4FF, 0x1172EE},
        {0xD2B4FF, 0x9850FF, 0x7328F0},
    };
    /** The light a string throws, darkest to white: plain, coated, red-hot. */
    public static final Matter PALE = new Matter(0x8E5A78, 0xB87A9C, 0xE08FBA, 0xF5A6CC, 0xFFC2DE, 0xFFD8EA, 0xFFE9F4, 0xFFF5FA, 0xFFFFFF);
    public static final Matter NIGHT = new Matter(0x0E0616, 0x1C0C28, 0x301648, 0x4A2472, 0x6A3AA4, 0x8A52CC, 0xA874EA, 0xC9A4F8, 0xEFE2FF);
    public static final Matter EMBER = new Matter(0x3A0A06, 0x6E140A, 0xA82410, 0xE04418, 0xFF6E22, 0xFF9A38, 0xFFC45E, 0xFFE6A4, 0xFFFBEA);
    /** What thread itself is lit in: the shadow between two plies to the white of the one that faces the eye. */
    static final Matter THREAD = new Matter(0x6E5A7C, 0x8D769C, 0xAE96B8, 0xCAB4CE, 0xE0CEDF, 0xEFE2EC, 0xF8F0F5, 0xFDF9FB, 0xFFFFFF);
    static final Matter INK = new Matter(0x08040E, 0x100819, 0x190D27, 0x241338, 0x331C4E, 0x482A6C, 0x64409A, 0x8C62CE, 0xC4A2F6);

    static Matter light(boolean coat) {
        return coat ? NIGHT : PALE;
    }

    static Matter thread(boolean coat) {
        return coat ? INK : THREAD;
    }

    static int[] colours(boolean coat) {
        return coat ? COAT : WHITE;
    }

    /** Two unit vectors square to a way: the first level (to the right of it), the second up. */
    static final class Across {
        double rx;
        double ry;
        double rz;
        double ux;
        double uy;
        double uz;

        Across of(double fx, double fy, double fz) {
            double l = Math.hypot(fx, fz);
            if (l < 1.0E-5) {
                this.rx = 1.0;
                this.rz = 0.0;
            } else {
                this.rx = -fz / l;
                this.rz = fx / l;
            }
            this.ry = 0.0;
            // up = right x forward
            this.ux = this.ry * fz - this.rz * fy;
            this.uy = this.rz * fx - this.rx * fz;
            this.uz = this.rx * fy - this.ry * fx;
            return this;
        }

        /** Both turned {@code by} (radians) round the way. */
        Across roll(double by) {
            double c = Math.cos(by);
            double s = Math.sin(by);
            double ax = this.rx * c + this.ux * s;
            double ay = this.ry * c + this.uy * s;
            double az = this.rz * c + this.uz * s;
            this.ux = this.ux * c - this.rx * s;
            this.uy = this.uy * c - this.ry * s;
            this.uz = this.uz * c - this.rz * s;
            this.rx = ax;
            this.ry = ay;
            this.rz = az;
            return this;
        }
    }

    private static final Across AX = new Across();
    private static final Across BX = new Across();

    /** A string in {@code c}'s colours through the points given since ItoArt.begin. */
    private static void strand(FireMesh.Sink sink, double width, int[] c, double alpha, boolean thin) {
        ItoArt.tint = c == WHITE || c == COAT ? null : c;
        ItoArt.within = Math.max(ItoArt.NEAR, width * 40.0);
        if (thin) {
            ItoArt.thinStrand(sink, width, c == COAT, alpha);
        } else {
            ItoArt.strand(sink, width, c == COAT, alpha);
        }
        ItoArt.tint = null;
        ItoArt.within = ItoArt.NEAR;
    }

    // ------------------------------------------------------------------------------------------------------ cuts

    /**
     * A cut hanging in the air: a crescent round (x, y, z) in the plane of the unit vectors f and r, {@code radius} out, from the angle
     * {@code a0} (its tail, drawn out to nothing) to {@code a1} (its head) measured from f toward r. Keen and white on its outside, its
     * light swept back within; it has a back, so it never vanishes seen along its edge.
     */
    static void crescent(FireMesh.Sink sink, double x, double y, double z, double fx, double fy, double fz, double rx, double ry, double rz, double radius, double a0,
        double a1, double wide, int[] c, double alpha) {
        if (alpha < 0.02 || wide < 0.004 || Math.abs(a1 - a0) < 0.02) {
            return;
        }
        double nx = fy * rz - fz * ry;
        double ny = fz * rx - fx * rz;
        double nz = fx * ry - fy * rx;
        int n = 12;
        for (int j = 0; j <= n; j++) {
            double t = j / (double) n;
            double a = a0 + (a1 - a0) * t;
            double ca = Math.cos(a);
            double sa = Math.sin(a);
            double ox = fx * ca + rx * sa;
            double oy = fy * ca + ry * sa;
            double oz = fz * ca + rz * sa;
            // fullest a little behind its head, a hair at its tail
            double w = wide * 1.55 * Math.pow(t, 0.8) * Math.pow(1.0 - t, 0.3);
            double lift = 0.16 * w;
            double fade = alpha * clamp(0.1 + 1.1 * t);
            double[] to = j % 2 == 0 ? CUT_A : CUT_B;
            int[] k = j % 2 == 0 ? CUT_CA : CUT_CB;
            put(to, 0, x + ox * radius, y + oy * radius, z + oz * radius, 0, 0, 0, 0);
            put(to, 1, x + ox * (radius - 0.3 * w), y + oy * (radius - 0.3 * w), z + oz * (radius - 0.3 * w), nx, ny, nz, lift);
            put(to, 2, x + ox * (radius - 0.3 * w), y + oy * (radius - 0.3 * w), z + oz * (radius - 0.3 * w), nx, ny, nz, -lift);
            put(to, 3, x + ox * (radius - w), y + oy * (radius - w), z + oz * (radius - w), 0, 0, 0, 0);
            k[0] = FireMesh.argb(fade, c[0]);
            k[1] = FireMesh.argb(fade * 0.8, c[1]);
            k[2] = FireMesh.argb(0.0, c[2]);
            if (j > 0) {
                double[] p = j % 2 == 0 ? CUT_B : CUT_A;
                int[] q = j % 2 == 0 ? CUT_CB : CUT_CA;
                for (int side = 1; side <= 2; side++) {
                    int s = side * 3;
                    FireMesh.quad(sink, p[0], p[1], p[2], q[0], to[0], to[1], to[2], k[0], to[s], to[s + 1], to[s + 2], k[1], p[s], p[s + 1], p[s + 2], q[1]);
                    FireMesh.quad(sink, p[s], p[s + 1], p[s + 2], q[1], to[s], to[s + 1], to[s + 2], k[1], to[9], to[10], to[11], k[2], p[9], p[10], p[11], q[2]);
                }
            }
        }
    }

    private static final double[] CUT_A = new double[12];
    private static final double[] CUT_B = new double[12];
    private static final int[] CUT_CA = new int[3];
    private static final int[] CUT_CB = new int[3];

    private static void put(double[] to, int k, double x, double y, double z, double nx, double ny, double nz, double by) {
        to[k * 3] = x + nx * by;
        to[k * 3 + 1] = y + ny * by;
        to[k * 3 + 2] = z + nz * by;
    }

    /** A straight cut through (x, y, z) along the unit way d, {@code length} long and {@code wide} at its middle, turned to the eye. */
    static void gash(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double length, double wide, int[] c, double alpha) {
        double el = Math.sqrt(x * x + y * y + z * z);
        double sx = dy * z - dz * y;
        double sy = dz * x - dx * z;
        double sz = dx * y - dy * x;
        double sl = Math.sqrt(sx * sx + sy * sy + sz * sz);
        if (alpha < 0.02 || sl < 1.0E-6 || length < el * 0.002) {
            return;
        }
        double h = length * 0.5;
        for (int layer = 0; layer < 2; layer++) {
            double w = (layer == 0 ? wide * 1.7 : Math.max(wide * 0.5, el * 0.0011)) / sl;
            int heart = FireMesh.argb(alpha * (layer == 0 ? 0.6 : 1.0), c[layer == 0 ? 2 : 0]);
            int edge = FireMesh.argb(layer == 0 ? 0.0 : alpha * 0.9, c[layer == 0 ? 2 : 1]);
            double k = layer == 0 ? 1.0 : 0.994;
            for (int side = -1; side <= 1; side += 2) {
                double mx = (x + sx * w * side) * k;
                double my = (y + sy * w * side) * k;
                double mz = (z + sz * w * side) * k;
                FireMesh.quad(sink, (x - dx * h) * k, (y - dy * h) * k, (z - dz * h) * k, edge, mx, my, mz, edge, (x + dx * h) * k, (y + dy * h) * k, (z + dz * h) * k, edge, x * k, y * k,
                    z * k, heart);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ cut ends

    /**
     * Cut thread springing away from (x, y, z), most of it along (ux, uy, uz) ({@code aimed} 0 every way alike, on to 1): short lengths
     * that leap out, hang where they stop, curl up on themselves as cut wire does, and sink out of sight.
     */
    static void fray(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double aimed, double size, double age, double life, int most, int[] c,
        double width, int seed) {
        double u = age / life;
        if (u < 0.0 || u >= 1.0) {
            return;
        }
        int n = count(most, most / 3);
        double fade = 1.0 - smooth((u - 0.5) / 0.5);
        double el = Math.sqrt(x * x + y * y + z * z);
        boolean thin = size < el * 0.12 || n > 14;
        int steps = size > el * 0.14 ? 7 : 5;
        for (int i = 0; i < n; i++) {
            double b = Math.asin(2.0 * (i + 0.5) / n - 1.0);
            double a = i * GOLDEN + seed;
            double dx = Math.cos(a) * Math.cos(b) + ux * aimed * 1.6;
            double dy = Math.sin(b) + uy * aimed * 1.6 + 0.12;
            double dz = Math.sin(a) * Math.cos(b) + uz * aimed * 1.6;
            double dl = Math.max(1.0E-6, Math.sqrt(dx * dx + dy * dy + dz * dz));
            dx /= dl;
            dy /= dl;
            dz /= dl;
            double out = size * (0.45 + 0.55 * rnd(seed, i)) * hang(u);
            double long1 = size * (0.42 + 0.4 * rnd(seed, 40 + i)) * (1.0 - 0.3 * u);
            BX.of(dx, dy, dz).roll(TURN * rnd(seed, 80 + i));
            double curl = (rnd(seed, 120 + i) < 0.5 ? -1.0 : 1.0) * (0.5 + (2.2 + 2.6 * rnd(seed, 160 + i)) * smooth(u * 1.5));
            double px = x + dx * out;
            double py = y + dy * out - 0.42 * size * u * u;
            double pz = z + dz * out;
            double hx = -dx;
            double hy = -dy;
            double hz = -dz;
            ItoArt.begin();
            ItoArt.point(px, py, pz, 1.0);
            for (int j = 1; j <= steps; j++) {
                double turn = curl * j / steps;
                double cs = Math.cos(turn);
                double sn = Math.sin(turn);
                double step = long1 / steps;
                px += (hx * cs + BX.rx * sn) * step;
                py += (hy * cs + BX.ry * sn) * step;
                pz += (hz * cs + BX.rz * sn) * step;
                ItoArt.point(px, py, pz, 1.0 - 0.75 * j / steps);
            }
            strand(sink, width, c, fade, thin);
        }
    }

    // ------------------------------------------------------------------------------------------------------ cord

    private static final int STATIONS = 40;
    private static final double[] P = new double[(STATIONS + 1) * 3];
    private static final double[] U = new double[(STATIONS + 1) * 3];
    private static final double[] V = new double[(STATIONS + 1) * 3];
    private static final double[] R = new double[STATIONS + 1];
    private static final int SIDES = 6;
    private static final double[] SKIN = new double[(STATIONS + 1) * (SIDES + 1) * 3];
    private static final double[] FACE = new double[(STATIONS + 1) * (SIDES + 1)];
    private static final double[] TONE = new double[(STATIONS + 1) * (SIDES + 1)];

    private static void at(int j, double x, double y, double z, double r) {
        P[j * 3] = x;
        P[j * 3 + 1] = y;
        P[j * 3 + 2] = z;
        R[j] = r;
    }

    /** The frames along the line in P: two axes across it, carried along so that they never flip. */
    private static void frames(int n) {
        double ux = 0.0;
        double uy = 0.0;
        double uz = 0.0;
        for (int j = 0; j <= n; j++) {
            int a = Math.max(0, j - 1) * 3;
            int b = Math.min(n, j + 1) * 3;
            double tx = P[b] - P[a];
            double ty = P[b + 1] - P[a + 1];
            double tz = P[b + 2] - P[a + 2];
            double tl = Math.max(1.0E-9, Math.sqrt(tx * tx + ty * ty + tz * tz));
            tx /= tl;
            ty /= tl;
            tz /= tl;
            if (j == 0) {
                BX.of(tx, ty, tz);
                ux = BX.rx;
                uy = BX.ry;
                uz = BX.rz;
            }
            double d = ux * tx + uy * ty + uz * tz;
            ux -= d * tx;
            uy -= d * ty;
            uz -= d * tz;
            double l = Math.sqrt(ux * ux + uy * uy + uz * uz);
            if (l < 1.0E-4) {
                BX.of(tx, ty, tz);
                ux = BX.rx;
                uy = BX.ry;
                uz = BX.rz;
                l = 1.0;
            }
            ux /= l;
            uy /= l;
            uz /= l;
            U[j * 3] = ux;
            U[j * 3 + 1] = uy;
            U[j * 3 + 2] = uz;
            V[j * 3] = ty * uz - tz * uy;
            V[j * 3 + 1] = tz * ux - tx * uz;
            V[j * 3 + 2] = tx * uy - ty * ux;
        }
    }

    /**
     * A cord through the {@code n} + 1 stations given by {@link #at}, laid of {@code plies} plies wound {@code turns} times round each other,
     * turning with {@code spin}: each ply is round, bright where it faces the eye and dark in the groove beside its neighbour. {@code low}
     * and {@code high} are the tones of {@code of} it runs between.
     */
    private static void cord(FireMesh.Sink sink, int n, int plies, double turns, double spin, Matter of, double low, double high, double alpha) {
        if (alpha < 0.02) {
            return;
        }
        frames(n);
        double off = plies == 1 ? 0.0 : plies == 2 ? 0.46 : 0.5;
        double thick = plies == 1 ? 1.0 : plies == 2 ? 0.58 : 0.6;
        for (int p = 0; p < plies; p++) {
            for (int j = 0; j <= n; j++) {
                double th = spin + TURN * p / plies + TURN * turns * j / n;
                double ct = Math.cos(th) * off * R[j];
                double st = Math.sin(th) * off * R[j];
                int o = j * 3;
                double cx = P[o] + U[o] * ct + V[o] * st;
                double cy = P[o + 1] + U[o + 1] * ct + V[o + 1] * st;
                double cz = P[o + 2] + U[o + 2] * ct + V[o + 2] * st;
                double r = R[j] * thick;
                for (int i = 0; i <= SIDES; i++) {
                    double a = TURN * i / SIDES;
                    double ca = Math.cos(a);
                    double sa = Math.sin(a);
                    double nx = U[o] * ca + V[o] * sa;
                    double ny = U[o + 1] * ca + V[o + 1] * sa;
                    double nz = U[o + 2] * ca + V[o + 2] * sa;
                    int at = j * (SIDES + 1) + i;
                    double x = cx + nx * r;
                    double y = cy + ny * r;
                    double z = cz + nz * r;
                    SKIN[at * 3] = x;
                    SKIN[at * 3 + 1] = y;
                    SKIN[at * 3 + 2] = z;
                    double face = -(nx * x + ny * y + nz * z) / Math.max(1.0E-6, Math.sqrt(x * x + y * y + z * z));
                    FACE[at] = face;
                    double groove = plies == 1 ? 0.0 : 0.22 * Math.cos(a - th);
                    TONE[at] = low + (high - low) * clamp(0.18 + 0.62 * Math.max(0.0, face) + groove + 0.12 * ny);
                }
            }
            for (int j = 0; j < n; j++) {
                for (int i = 0; i < SIDES; i++) {
                    int a = j * (SIDES + 1) + i;
                    int b = a + SIDES + 1;
                    if (FACE[a] < 0.0 && FACE[a + 1] < 0.0 && FACE[b] < 0.0 && FACE[b + 1] < 0.0) {
                        continue;
                    }
                    FireMesh.quad(sink, SKIN[a * 3], SKIN[a * 3 + 1], SKIN[a * 3 + 2], of.light(TONE[a], alpha), SKIN[a * 3 + 3], SKIN[a * 3 + 4], SKIN[a * 3 + 5], of.light(TONE[a + 1], alpha),
                        SKIN[b * 3 + 3], SKIN[b * 3 + 4], SKIN[b * 3 + 5], of.light(TONE[b + 1], alpha), SKIN[b * 3], SKIN[b * 3 + 1], SKIN[b * 3 + 2], of.light(TONE[b], alpha));
                }
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ wound thread

    /** A ball of thread wound tight round (x, y, z): its heart, and loops at every tilt running round it, each on its own. */
    static void ball(FireMesh.Sink sink, double x, double y, double z, double radius, int loops, double spin, int[] c, double alpha, double width, int seed) {
        double el = Math.sqrt(x * x + y * y + z * z);
        if (radius < 0.01 || radius < el * 0.001) {
            return;
        }
        FireMesh.shell(sink, x, y, z, radius * 0.96, FireMesh.mix(c[1], c[2], 0.25), alpha, alpha * 0.9);
        FireMesh.shell(sink, x, y, z, radius * 2.4, c[2], 0.28 * alpha, 0.0);
        int steps = radius > el * 0.03 ? 14 : 9;
        for (int h = 0; h < loops; h++) {
            double way = h % 2 == 0 ? 1.0 : -1.0;
            double tilt = Math.acos(1.0 - 2.0 * (h + 0.5) / loops);
            double about = h * GOLDEN + seed;
            // the loop's own two axes
            double ax = Math.cos(about);
            double az = Math.sin(about);
            double bx = -az * Math.cos(tilt);
            double by = Math.sin(tilt);
            double bz = ax * Math.cos(tilt);
            double r = radius * (0.99 + 0.07 * rnd(seed, h));
            ItoArt.begin();
            for (int j = 0; j <= steps; j++) {
                double a = TURN * j / steps + spin * way;
                double ca = Math.cos(a) * r;
                double sa = Math.sin(a) * r;
                ItoArt.point(x + ax * ca + bx * sa, y + by * sa, z + az * ca + bz * sa, 1.0);
            }
            ItoArt.round = true;
            strand(sink, width, c, alpha, true);
            ItoArt.round = false;
        }
    }

    /**
     * String wound round a body whose feet are at (x, y, z): {@code coils} threads running round it from {@code from} to {@code to} (shares
     * of its {@code height}), half of them the other way about, {@code radius} off its middle, tight or (over 1) standing off it.
     */
    static void coil(FireMesh.Sink sink, double x, double y, double z, double height, double radius, double from, double to, int coils, double turns, double spin, int[] c,
        double alpha, double width) {
        if (alpha < 0.02 || to - from < 0.01) {
            return;
        }
        double el = Math.sqrt(x * x + y * y + z * z);
        int steps = radius > el * 0.03 ? 22 : 13;
        for (int k = 0; k < coils; k++) {
            double way = k % 2 == 0 ? 1.0 : -1.0;
            ItoArt.begin();
            for (int j = 0; j <= steps; j++) {
                double f = j / (double) steps;
                double a = way * (TURN * (turns * f + k / (double) coils) + spin);
                double r = radius * (1.0 + 0.05 * Math.sin(f * 17.0 + k * 2.0));
                ItoArt.point(x + Math.cos(a) * r, y + height * (from + (to - from) * f) + 0.03 * Math.sin(a * 2.0 + k), z + Math.sin(a) * r, 1.0);
            }
            strand(sink, width, c, alpha, true);
        }
    }

    // ------------------------------------------------------------------------------------------------------ LMB: String Slash

    /** How long a claw of cuts hangs in the air. */
    public static final double CLAW_LIFE = 9.0;

    /**
     * The attack button: the hand at (hx, hy, hz) rakes five strings across everything along the unit way f, right to left ({@code which}
     * 0) or back; each draws its own cut in the air, one over another as a claw's, a keen crescent that thins to a hair where it hangs.
     */
    public static void claw(FireMesh.Sink sink, double hx, double hy, double hz, double fx, double fy, double fz, double reach, int which, double age, boolean coat, int seed) {
        if (age < 0.0 || age > CLAW_LIFE) {
            return;
        }
        double dir = which == 0 ? 1.0 : -1.0;
        int[] c = colours(coat);
        Across a = AX.of(fx, fy, fz).roll(-0.42 * dir);
        for (int k = -2; k <= 2; k++) {
            double t = age - 0.22 * Math.abs(k + 0.5 * dir);
            if (t <= 0.0) {
                continue;
            }
            double head = 1.12 - 2.3 * ease(t / 3.4);
            double tail = 1.12 - 1.35 * ease((t - 1.0) / 6.0);
            double gone = smooth((t - 2.6) / (CLAW_LIFE - 3.4));
            double up = k * 0.27 * (1.0 + 0.12 * gone);
            double radius = reach * (0.86 - 0.022 * k * k) + 0.12 * gone;
            double cx = hx + a.ux * up - fx * 0.2;
            double cy = hy + a.uy * up - fy * 0.2;
            double cz = hz + a.uz * up - fz * 0.2;
            crescent(sink, cx, cy, cz, fx, fy, fz, a.rx, a.ry, a.rz, radius, tail * dir, head * dir, 0.5 * (1.0 - 0.94 * gone), c, 1.0 - smooth((gone - 0.55) / 0.45));
            // the string that cut it, from the finger to the cut's head, whipping on behind it and drawn in again
            double drawn = 1.0 - smooth((t - 3.0) / 2.4);
            if (drawn > 0.02) {
                ItoArt.begin();
                for (int j = 0; j <= 12; j++) {
                    double f = j / 12.0;
                    double ang = dir * (1.12 - 2.3 * ease((t - 1.1 * (1.0 - f) * f * 2.0) / 3.4));
                    double r = radius * f * drawn;
                    double ca = Math.cos(ang) * r;
                    double sa = Math.sin(ang) * r;
                    double lift = up * (0.25 + 0.75 * f);
                    double x = hx + fx * ca + a.rx * sa + a.ux * lift;
                    double y = hy + fy * ca + a.ry * sa + a.uy * lift;
                    double z = hz + fz * ca + a.rz * sa + a.uz * lift;
                    // (one's own begin a little ahead of the eye)
                    ItoArt.point(x, y, z, (0.35 + 0.65 * f) * smooth((Math.sqrt(x * x + y * y + z * z) - 0.9) / 1.4));
                }
                strand(sink, 0.045, c, drawn, true);
            }
            if (gone > 0.0) {
                // glints left where it cut
                Matter of = light(coat);
                for (int i = 0; i < count(3, 1); i++) {
                    double ang = dir * (0.9 - 1.8 * (i + rnd(seed, i * 5 + k)) / 3.0);
                    double r = radius + 0.1 * rnd(seed, 9 + i);
                    of.mote(sink, cx + (fx * Math.cos(ang) + a.rx * Math.sin(ang)) * r, cy + (fy * Math.cos(ang) + a.ry * Math.sin(ang)) * r - 0.2 * gone,
                        cz + (fz * Math.cos(ang) + a.rz * Math.sin(ang)) * r, 0.26 * (1.0 - gone), 6.5, 1.0 - gone);
                }
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ hits

    /** How long a hit shows. */
    public static final double STRIKE_LIFE = 12.0;

    /**
     * A string striking home at (x, y, z), having come along the unit way u: a wink of light, {@code cuts} keen cuts crossing it, one after
     * another, and the ends of the string springing back off it. {@code c} its colours.
     */
    static void strike(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double size, int cuts, double age, int[] c, Matter of, int seed) {
        if (age < 0.0 || age > STRIKE_LIFE) {
            return;
        }
        double el = Math.max(0.3, Math.sqrt(x * x + y * y + z * z));
        double near = Math.max(0.0, 1.0 - 0.6 / el); // (just before what was struck)
        x *= near;
        y *= near;
        z *= near;
        of.flare(sink, x, y, z, size * (0.55 + 0.3 * age), 6.0, 0.8 * (1.0 - smooth(age / 4.0)));
        Across a = AX.of(x / el, y / el, z / el);
        double lean = -0.7 + 0.5 * rnd(seed, 1);
        for (int k = 0; k < cuts; k++) {
            double t = age - 0.6 * k;
            if (t < 0.0) {
                continue;
            }
            double ang = lean + (k % 2 == 0 ? 0.0 : 1.35) + 0.16 * (rnd(seed, 2 + k) - 0.5);
            double off = cuts > 2 ? (k - (cuts - 1) * 0.5) * 0.2 * size : 0.0;
            double dx = a.rx * Math.cos(ang) + a.ux * Math.sin(ang);
            double dy = a.ry * Math.cos(ang) + a.uy * Math.sin(ang);
            double dz = a.rz * Math.cos(ang) + a.uz * Math.sin(ang);
            double thin = 1.0 - smooth((t - 1.0) / 6.0);
            gash(sink, x + a.ux * off, y + a.uy * off, z + a.uz * off, dx, dy, dz, size * 2.3 * ease((t + 0.6) / 2.2), size * 0.13 * thin, c, thin);
        }
        fray(sink, x, y, z, -ux, -uy, -uz, 0.35, size * 1.1, age, STRIKE_LIFE, 8, c, 0.055, seed);
        of.sparks(sink, x, y, z, 7, size * 1.2, 0.8, age, STRIKE_LIFE * 0.8, 0.11, seed + 3);
    }

    /** As above, in the string's own colours: what a lash, a bullet, the web or the cage does to what it meets. */
    public static void strike(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double size, int cuts, double age, boolean coat, int seed) {
        strike(sink, x, y, z, ux, uy, uz, size, cuts, age, colours(coat), light(coat), seed);
    }

    // ------------------------------------------------------------------------------------------------------ RMB: Tamaito

    /**
     * A string bullet at (x, y, z) flying along the unit way u, {@code age} ticks out: a hard little ball of thread, spinning, its two ends
     * unwinding behind it in a corkscrew; where it left the finger the air is still ringing.
     */
    public static void bullet(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double age, boolean coat, int seed) {
        int[] c = colours(coat);
        double el = Math.sqrt(x * x + y * y + z * z);
        ball(sink, x, y, z, 0.17, el < 12.0 ? 5 : 3, age * 1.9, c, 1.0, 0.055, seed);
        light(coat).flare(sink, x + ux * 0.16, y + uy * 0.16, z + uz * 0.16, 0.42, 5.4, 0.55);
        Across a = AX.of(ux, uy, uz);
        double back = Math.min(5.5, age * 2.2);
        if (back < 0.4) {
            return;
        }
        int steps = el < 8.0 ? 18 : el < 24.0 ? 13 : 8;
        for (int k = 0; k < 2; k++) {
            ItoArt.begin();
            for (int j = 0; j <= steps; j++) {
                double f = 1.0 - j / (double) steps;
                double d = 0.1 + back * f;
                double turn = d * 2.6 - age * 1.9 + Math.PI * k;
                double r = 0.05 + 0.2 * Math.sqrt(f) * (1.0 - 0.4 * f);
                double cr = Math.cos(turn) * r;
                double cu = Math.sin(turn) * r;
                ItoArt.point(x - ux * d + a.rx * cr + a.ux * cu, y - uy * d + a.ry * cr + a.uy * cu, z - uz * d + a.rz * cr + a.uz * cu, 1.0 - 0.9 * f);
            }
            strand(sink, 0.075, c, 1.0, el > 8.0);
        }
    }

    /** The air ringing where a string left the finger at (x, y, z) along u. */
    public static void leave(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double size, double age, boolean coat, int seed) {
        if (age < 0.0 || age > 6.0) {
            return;
        }
        double u = age / 6.0;
        light(coat).front(sink, x + ux * age * 0.16, y + uy * age * 0.16, z + uz * age * 0.16, ux, uy, uz, size * (0.12 + 0.55 * ease(u)), size * 0.3 * (1.0 - 0.6 * u), 0.8, 0.8 * (1.0 - smooth(u)),
            age, seed);
    }

    // ------------------------------------------------------------------------------------------------------ Z: Goshikito

    /** Goshikito's beats: the five strings stand in the air by the first, are down by the second, and have come apart by the last. */
    public static final double FIVE_UP = 3.0;
    public static final double FIVE_DOWN = 5.0;
    public static final double FIVE_LIFE = 20.0;
    /** How far apart (blocks) neighbouring strings are at their far ends. */
    public static final double FIVE_SPREAD = 1.45;

    /** How far over a string is swung: 0 standing up out of the hand, 1 down along the way. */
    private static double down(double age) {
        double t = clamp((age - FIVE_UP) / (FIVE_DOWN - FIVE_UP));
        return t * t;
    }

    /** The point {@code f} along string {@code k} at {@code age}, into {@link #SPOT}: from up over the hand to its line along the way. */
    private static void rake(double hx, double hy, double hz, double fx, double fy, double fz, Across a, double tilt, int k, double long1, double f, double age) {
        double down = down(age - 0.85 * f * f);
        double turn = (1.0 - down) * tilt;
        double cs = Math.cos(turn);
        double sn = Math.sin(turn);
        double off = (k - 2) * (FIVE_SPREAD * f * (0.45 + 0.55 * long1 / 22.0) + 0.06);
        double sway = age < FIVE_UP ? 0.3 * f * Math.sin(age * 1.1 + k * 1.3) : 0.0;
        double r = long1 * f;
        SPOT[0] = hx + (fx * cs + a.ux * sn) * r + a.rx * (off + sway);
        SPOT[1] = hy + (fy * cs + a.uy * sn) * r + a.ry * (off + sway);
        SPOT[2] = hz + (fz * cs + a.uz * sn) * r + a.rz * (off + sway);
    }

    private static final double[] SPOT = new double[3];

    /**
     * Goshikito: five strings of five colours stand up out of the hand at (hx, hy, hz), then are raked over and down through the air to lie
     * along the unit way f, a curtain of each one's colour left where it fell; each is {@code reach}[k] long (as far as nothing stood in its
     * way). Then they part, all along, and curl away in their colours.
     */
    public static void five(FireMesh.Sink sink, double hx, double hy, double hz, double fx, double fy, double fz, double[] reach, double age, boolean coat, int seed) {
        if (age < 0.0 || age > FIVE_LIFE) {
            return;
        }
        Across a = new Across().of(fx, fy, fz);
        double tilt = 1.9; // (from a little behind upright)
        double grow = ease(age / 3.0);
        double part = (age - FIVE_DOWN) / (FIVE_LIFE - FIVE_DOWN);
        for (int k = 0; k < 5; k++) {
            int[] c = coat ? new int[] {ItoArt.COAT_CORE, FireMesh.mix(FIVE[k][2], 0x2A1248, 0.35), FIVE[k][2]} : FIVE[k];
            // (standing, a string is only as long as it needs to be to reach over)
            double long1 = reach[k] * (age < FIVE_UP ? 0.55 * grow : 0.55 + 0.45 * down(age + 0.4));
            if (age > FIVE_UP - 0.4 && age < FIVE_DOWN + 3.5) {
                curtain(sink, hx, hy, hz, fx, fy, fz, a, tilt, k, long1, age, c);
            }
            if (part < 0.24) {
                double taut = clamp((age - FIVE_DOWN) / 1.0);
                double shake = part > 0.0 ? 0.16 * Math.exp(-part * 9.0) : 0.0;
                ItoArt.begin();
                for (int j = 0; j <= 14; j++) {
                    double f = j / 14.0;
                    rake(hx, hy, hz, fx, fy, fz, a, tilt, k, long1, f, age);
                    double wave = shake * Math.sin(f * Math.PI * 3.0) * Math.cos(age * 3.1 + k);
                    ItoArt.point(SPOT[0] + a.ux * wave, SPOT[1] + a.uy * wave, SPOT[2] + a.uz * wave, 0.8 + 0.2 * f);
                }
                strand(sink, 0.2 + 0.07 * (1.0 - taut) + 0.14 * Math.exp(-Math.abs(age - FIVE_DOWN)), c, 1.0 - smooth((part - 0.05) / 0.18), false);
            }
            if (part > 0.0) {
                // parted: long lengths of it peel away from the line, one end curling over, the nearest first
                int bits = count(6, 3);
                for (int i = 0; i < bits; i++) {
                    double t = clamp((age - FIVE_DOWN - 1.5 - 3.0 * i / bits) / 11.0);
                    if (t <= 0.0 || t >= 1.0) {
                        continue;
                    }
                    double turn = TURN * rnd(seed, k * 9 + i);
                    double cs = Math.cos(turn);
                    double sn = Math.sin(turn);
                    double drift = 1.3 * hang(t) * (0.3 + 0.7 * rnd(seed, 50 + k * 9 + i));
                    double end = rnd(seed, 100 + k * 9 + i) < 0.5 ? -1.0 : 1.0; // (one end curls right over, the other trails)
                    ItoArt.begin();
                    for (int j = 0; j <= 10; j++) {
                        double e = j / 5.0 - 1.0;
                        double over = Math.max(0.0, e * end);
                        double bend = smooth(t * 1.3) * 3.4 * over * over;
                        double f = (i + 0.5 + 0.46 * (e - end * bend * 0.32 * over)) / bits;
                        rake(hx, hy, hz, fx, fy, fz, a, tilt, k, reach[k], f, FIVE_DOWN + 2.0);
                        double off = drift + 0.55 * bend * (1.0 - 0.25 * bend) - 0.25 * smooth(t) * e * end;
                        ItoArt.point(SPOT[0] + (a.rx * cs + a.ux * sn) * off, SPOT[1] + (a.ry * cs + a.uy * sn) * off - 0.8 * t * t, SPOT[2] + (a.rz * cs + a.uz * sn) * off, 1.0);
                    }
                    strand(sink, 0.17, c, 1.0 - smooth((t - 0.45) / 0.55), true);
                }
                // where its end struck
                rake(hx, hy, hz, fx, fy, fz, a, tilt, k, reach[k], 1.0, FIVE_DOWN + 2.0);
                PALE.flare(sink, SPOT[0] * 0.985, SPOT[1] * 0.985, SPOT[2] * 0.985, 0.9, 6.0, 0.7 * (1.0 - smooth((age - FIVE_DOWN) / 4.0)));
            }
        }
        if (age < FIVE_UP + 1.0) {
            light(coat).flare(sink, hx, hy, hz, 0.5 * Math.min(1.0, 0.25 * Math.sqrt(hx * hx + hy * hy + hz * hz)), 6.0, 0.7 * smooth(age / 2.0) * (1.0 - smooth((age - FIVE_UP) / 1.0)));
        }
    }

    /** The curtain of colour a falling string leaves between where it is and where it was, thinning out after it has landed. */
    private static void curtain(FireMesh.Sink sink, double hx, double hy, double hz, double fx, double fy, double fz, Across a, double tilt, int k, double long1, double age,
        int[] c) {
        double gone = smooth((age - FIVE_DOWN) / 3.5);
        int along = 8;
        int back = 5;
        for (int i = 0; i <= back; i++) {
            double t = Math.min(age, FIVE_DOWN + 0.85) - i * 0.26 * (1.0 - 0.5 * gone);
            for (int j = 0; j <= along; j++) {
                double f = 0.3 + 0.7 * j / along;
                rake(hx, hy, hz, fx, fy, fz, a, tilt, k, long1, f, t);
                System.arraycopy(SPOT, 0, i % 2 == 0 ? VEIL_A : VEIL_B, j * 3, 3);
            }
            if (i == 0) {
                continue;
            }
            double[] p = i % 2 == 0 ? VEIL_B : VEIL_A;
            double[] q = i % 2 == 0 ? VEIL_A : VEIL_B;
            double pa = 0.5 * Math.pow(1.0 - (i - 1.0) / back, 1.6) * (1.0 - gone);
            double qa = 0.5 * Math.pow(1.0 - (double) i / back, 1.6) * (1.0 - gone);
            for (int j = 0; j < along; j++) {
                double f0 = j / (double) along;
                double f1 = (j + 1.0) / along;
                int rgb = i == 1 ? c[1] : c[2];
                FireMesh.quad(sink, p[j * 3], p[j * 3 + 1], p[j * 3 + 2], FireMesh.argb(pa * f0, rgb), p[j * 3 + 3], p[j * 3 + 4], p[j * 3 + 5], FireMesh.argb(pa * f1, rgb), q[j * 3 + 3],
                    q[j * 3 + 4], q[j * 3 + 5], FireMesh.argb(qa * f1, c[2]), q[j * 3], q[j * 3 + 1], q[j * 3 + 2], FireMesh.argb(qa * f0, c[2]));
            }
        }
    }

    private static final double[] VEIL_A = new double[27];
    private static final double[] VEIL_B = new double[27];

    /** What Goshikito does to a body it is raked across: five cuts side by side, each in its own colour. */
    public static void fiveCuts(FireMesh.Sink sink, double x, double y, double z, double fx, double fy, double fz, double size, double age, boolean coat, int seed) {
        if (age < 0.0 || age > STRIKE_LIFE) {
            return;
        }
        double el = Math.max(0.3, Math.sqrt(x * x + y * y + z * z));
        double near = Math.max(0.0, 1.0 - 0.7 / el);
        x *= near;
        y *= near;
        z *= near;
        Across a = AX.of(x / el, y / el, z / el);
        light(coat).flare(sink, x, y, z, size * (0.7 + 0.25 * age), 6.0, 0.75 * (1.0 - smooth(age / 4.0)));
        for (int k = 0; k < 5; k++) {
            double t = age - 0.35 * k;
            if (t < 0.0) {
                continue;
            }
            double off = (k - 2) * 0.24 * size;
            double thin = 1.0 - smooth((t - 1.5) / 7.0);
            double dx = a.ux * 0.94 + a.rx * 0.34;
            double dy = a.uy * 0.94 + a.ry * 0.34;
            double dz = a.uz * 0.94 + a.rz * 0.34;
            gash(sink, x + a.rx * off, y + a.ry * off, z + a.rz * off, dx, dy, dz, size * (2.5 - 0.22 * (k - 2) * (k - 2)) * ease((t + 0.8) / 2.2), size * 0.13 * thin, FIVE[k], thin);
            fray(sink, x + a.rx * off, y + a.ry * off, z + a.rz * off, -fx, -fy, -fz, 0.3, size, t, 11.0, 3, FIVE[k], 0.06, seed + k * 13);
        }
    }

    // ------------------------------------------------------------------------------------------------------ X: Overheat

    /** How far ahead of the fist the ball of hot string is wound. */
    public static final double HEAT_AHEAD = 0.62;

    /**
     * Overheat held: thread drawn in from round the fist at (hx, hy, hz) and wound into a ball ahead of it along the unit way f, glowing
     * hotter and burning harder with the {@code charge} (0 to 1). {@code scale} its size (small in one's own first person, right by the eye).
     */
    public static void wind(FireMesh.Sink sink, double hx, double hy, double hz, double fx, double fy, double fz, double charge, double age, boolean coat, int seed, double scale) {
        double x = hx + fx * HEAT_AHEAD * scale;
        double y = hy + fy * HEAT_AHEAD * scale;
        double z = hz + fz * HEAT_AHEAD * scale;
        int[] c = coat ? COAT : HOT;
        double grow = ease(age / 5.0);
        double r = (0.1 + 0.27 * charge) * grow * scale;
        double spin = age * 0.25 + 0.011 * age * age * charge;
        Across a = AX.of(fx, fy, fz);
        // the ends still being drawn in, spiralling down onto the ball
        for (int k = 0; k < 5; k++) {
            double reel = (age * 0.075 + k / 5.0) % 1.0;
            ItoArt.begin();
            for (int j = 0; j <= 12; j++) {
                double f = j / 12.0;
                double turn = TURN * k / 5.0 + f * 4.6 + spin;
                double out = r + (1.15 + 0.35 * Math.sin(k * 2.0 + age * 0.2)) * scale * grow * Math.pow(1.0 - f, 1.6);
                double behind = 0.6 * scale * (1.0 - f) * (1.0 - f);
                ItoArt.point(x + (a.rx * Math.cos(turn) + a.ux * Math.sin(turn)) * out - fx * behind, y + (a.ry * Math.cos(turn) + a.uy * Math.sin(turn)) * out - fy * behind,
                    z + (a.rz * Math.cos(turn) + a.uz * Math.sin(turn)) * out - fz * behind, f * (0.55 + 0.45 * Math.cos((f - reel) * TURN)));
            }
            strand(sink, 0.07 * scale, c, 1.0, scale < 0.8);
        }
        ball(sink, x, y, z, r, 6 + (int) Math.round(4.0 * charge), spin, c, 1.0, 0.06 * scale, seed);
        light(coat, true).flare(sink, x - fx * 0.02, y - fy * 0.02, z - fz * 0.02, r * (3.0 + 0.4 * Math.sin(age * 0.8)), 5.0, 0.35 + 0.35 * charge);
        if (!coat && charge > 0.1) {
            int n = scale < 0.8 ? 3 : 6;
            for (int k = 0; k < n; k++) {
                double turn = k * GOLDEN + spin * 0.6;
                double ox = a.rx * Math.cos(turn) + a.ux * Math.sin(turn);
                double oy = a.ry * Math.cos(turn) + a.uy * Math.sin(turn);
                double oz = a.rz * Math.cos(turn) + a.uz * Math.sin(turn);
                FlameArt.lick(sink, x + ox * r * 0.75, y + oy * r * 0.75, z + oz * r * 0.75, ox * 0.5 - fx * 0.5, oy * 0.5 + 0.8, oz * 0.5 - fz * 0.5, r * (1.5 + 1.1 * rnd(seed, k)),
                    r * 0.42, 0.95, 0.5 + 0.4 * charge, age * 1.6 + k, seed + k);
            }
        }
    }

    static Matter light(boolean coat, boolean hot) {
        return coat ? NIGHT : hot ? EMBER : PALE;
    }

    /** How long what is left of Overheat's whip burns after it has struck. */
    public static final double WHIP_LEFT = 14.0;

    /**
     * Overheat let go: a whip of red-hot cord thrown from the hand (hx, hy, hz) along the unit way f, its burning head {@code length} out
     * after {@code flight} ticks, a wave running up it and flames streaming off it. Struck, it parts all along and its ends burn away.
     * {@code own}: seen from right behind one's own fist, where the cord is drawn slimmer.
     */
    public static void whip(FireMesh.Sink sink, double hx, double hy, double hz, double fx, double fy, double fz, double length, double charge, double age, double flight,
        boolean coat, int seed, boolean own) {
        if (age < 0.0 || age > flight + WHIP_LEFT) {
            return;
        }
        Matter glow = light(coat, true);
        Across a = AX.of(fx, fy, fz);
        double thick = (0.13 + 0.12 * charge) * (own ? 0.55 : 1.0);
        double left = (age - flight) / WHIP_LEFT;
        double head = length * clamp(age / Math.max(1.0, flight));
        double slack = left <= 0.0 ? 1.0 : 1.0 + 1.5 * left;
        int n = own ? 24 : 36;
        for (int j = 0; j <= n; j++) {
            double f = j / (double) n;
            double d = head * f;
            // the wave that was sent up it from the wrist, dying toward the head that draws it straight
            double wave = 0.34 * slack * Math.sin(Math.PI * f) * Math.sin(d * 0.85 - age * 2.3 + seed);
            double side = 0.22 * slack * Math.sin(Math.PI * f) * Math.cos(d * 0.62 - age * 1.9 + seed);
            at(j, hx + fx * d + a.ux * wave + a.rx * side, hy + fy * d + a.uy * wave + a.ry * side - (left > 0.0 ? 1.4 * left * left * Math.sin(Math.PI * f) : 0.0),
                hz + fz * d + a.uz * wave + a.rz * side, thick * (0.5 + 0.7 * f) * (own ? Math.min(1.0, 0.25 + d / 6.0) : 1.0));
        }
        if (left < 0.36) {
            double cool = clamp(left / 0.36);
            cord(sink, n, 2, head * 0.42, age * 0.9, coat ? INK : EMBER, coat ? 0.6 : 2.4 - 2.2 * cool, coat ? 7.6 : 8.0 - 3.6 * cool, 1.0 - smooth((left - 0.12) / 0.24));
            // its glow
            ItoArt.begin();
            for (int j = 0; j <= n; j += own ? 2 : 1) {
                ItoArt.point(P[j * 3] * 1.004, P[j * 3 + 1] * 1.004, P[j * 3 + 2] * 1.004, 0.4 + 0.6 * j / n);
            }
            ItoArt.sides();
            ItoArt.layer(sink, thick * 3.2, coat ? ItoArt.COAT_GLOW : 0xFF5A1E, 0.34 * (1.0 - cool), 0.0);
        }
        if (left <= 0.0) {
            double tx = P[n * 3];
            double ty = P[n * 3 + 1];
            double tz = P[n * 3 + 2];
            glow.flare(sink, tx, ty, tz, 0.9 + 0.8 * charge, 6.4, 0.9);
            glow.front(sink, tx - fx * 0.3, ty - fy * 0.3, tz - fz * 0.3, fx, fy, fz, 0.5 + 0.35 * charge, 0.42 + 0.2 * charge, 1.3, 0.75, age, seed);
            if (!coat) {
                FlameArt.ball(sink, tx, ty, tz, 0.3 + 0.3 * charge, 1.0, 0.86, 0.0, 1.0, age, seed);
                int licks = own ? 5 : count(11, 5);
                for (int k = 0; k < licks; k++) {
                    int j = Math.min(n, (int) Math.round(n * (0.1 + 0.9 * (k + rnd(seed, k)) / licks)));
                    double turn = k * GOLDEN + age * 0.3;
                    double big = (0.55 + 0.75 * charge) * (0.6 + 0.6 * j / n);
                    FlameArt.lick(sink, P[j * 3], P[j * 3 + 1], P[j * 3 + 2], a.rx * Math.cos(turn) * 0.45 - fx * 0.9, 0.7 + a.uy * Math.sin(turn) * 0.3, a.rz * Math.cos(turn) * 0.45 - fz * 0.9,
                        big, big * 0.3, 0.95, 0.62 + 0.3 * j / n, 0.4, age * 1.5 + k, seed + 50 + k);
                }
            }
            return;
        }
        // parted: burning lengths of it leap off, curl and go dark
        int bits = count(7, 4);
        int[] c = coat ? COAT : left < 0.45 ? HOT : ItoArt.COOLING;
        for (int k = 0; k < bits; k++) {
            int j = Math.min(n, (int) Math.round(n * (k + 0.5) / bits));
            fray(sink, P[j * 3], P[j * 3 + 1], P[j * 3 + 2], 0.0, 1.0, 0.0, 0.1, 1.2 + 0.6 * charge, age - flight - 1.0, WHIP_LEFT - 1.0, 3, c, 0.09, seed + 70 + k * 11);
        }
    }

    /** How long Overheat's explosion shows. */
    public static final double BLAZE_LIFE = 26.0;

    /**
     * Overheat's explosion at (x, y, z), {@code size} across from its middle: a white-hot heart, a shell of fire that tears open, flames
     * thrown out every way, a wavefront, and the whip's red-hot strings scattering out of it, trailing off as they cool; smoke after it.
     */
    public static void blaze(FireMesh.Sink sink, double x, double y, double z, double size, double age, boolean coat, int seed) {
        if (age < 0.0 || age > BLAZE_LIFE) {
            return;
        }
        Matter glow = light(coat, true);
        double u = age / BLAZE_LIFE;
        // (made of fewer pieces the smaller it is seen)
        double fine = clamp(0.25 + 2.4 * size / Math.max(1.0, Math.sqrt(x * x + y * y + z * z)));
        glow.flare(sink, x, y, z, size * (0.9 + 0.5 * ease(age / 4.0)), 7.0, 1.0 - smooth(age / 6.0));
        glow.front(sink, x, y, z, 0.0, 1.0, 0.0, size * (0.3 + 1.35 * ease(age / 11.0)), size * 0.3 * (1.0 - 0.6 * u), 0.5, 0.9 * (1.0 - smooth(age / 12.0)), age, seed);
        glow.front(sink, x, y, z, 0.7, 0.25, 0.66, size * (0.2 + 1.0 * ease(age / 9.0)), size * 0.2, 0.2, 0.6 * (1.0 - smooth(age / 9.0)), age, seed + 5);
        int[] c = coat ? COAT : age < 9.0 ? HOT : ItoArt.COOLING;
        if (!coat) {
            double burnt = smooth((age - 2.0) / 13.0);
            for (int k = 0; k < 4; k++) {
                double a = k * GOLDEN + seed;
                double out = size * 0.34 * ease(age / 7.0);
                double up = size * (0.1 + 0.3 * u + 0.12 * (k % 2));
                FlameArt.ball(sink, x + Math.cos(a) * out, y + up, z + Math.sin(a) * out, size * (0.34 + 0.2 * ease(age / 6.0)) * (1.0 - 0.25 * burnt), 1.05, 0.95 - 0.95 * burnt, burnt * 0.95, 1.0,
                    age, seed + k);
            }
            if (age < 15.0) {
                int n = count((int) (16 * fine), 7);
                for (int k = 0; k < n; k++) {
                    double b = Math.asin(1.7 * (k + 0.5) / n - 0.7);
                    double a = k * GOLDEN + seed * 0.7;
                    double dx = Math.cos(a) * Math.cos(b);
                    double dy = Math.sin(b) + 0.2;
                    double dz = Math.sin(a) * Math.cos(b);
                    double t = age / 15.0;
                    double out = size * (0.25 + 0.65 * ease(t * 1.6));
                    double long1 = size * (0.65 + 0.4 * rnd(seed, k)) * (1.0 - smooth((t - 0.35) / 0.65)) * smooth(age / 2.0 + 0.3);
                    FlameArt.lick(sink, x + dx * out, y + dy * out, z + dz * out, dx, dy + 0.35 * t, dz, long1, long1 * 0.3, 1.0, 1.0 - 0.75 * t, 0.7 * t, age * 1.4 + k, seed + 20 + k);
                }
            }
            for (int k = 0; k < 3; k++) {
                double a = k * GOLDEN * 1.7 + seed;
                double t = clamp((age - 7.0) / (BLAZE_LIFE - 7.0));
                FlameArt.smoke(sink, x + Math.cos(a) * size * 0.35, y + size * (0.35 + 0.8 * t), z + Math.sin(a) * size * 0.35, size * (0.4 + 0.3 * t), 0.6 * (1.0 - t),
                    0.5 * smooth((age - 7.0) / 4.0) * (1.0 - smooth((t - 0.4) / 0.6)), age, seed + 90 + k);
            }
        }
        lashes(sink, x, y, z, size * 1.7, age, 20.0, count((int) (16 * fine), 8), c, 0.13, seed + 3);
        fray(sink, x, y, z, 0.0, 1.0, 0.0, 0.1, size * 1.5, age, BLAZE_LIFE - 3.0, (int) (14 * fine), c, 0.1, seed + 7);
        glow.sparks(sink, x, y, z, (int) (18 * fine), size * 1.9, 0.8, age, 18.0, size * 0.06, seed + 9);
    }

    /** Strings shot straight out of (x, y, z) every way to {@code reach}, taut, their roots following their points out. */
    static void lashes(FireMesh.Sink sink, double x, double y, double z, double reach, double age, double life, int n, int[] c, double width, int seed) {
        double u = age / life;
        if (u < 0.0 || u >= 1.0) {
            return;
        }
        for (int k = 0; k < n; k++) {
            double b = Math.asin(1.8 * (k + 0.5) / n - 0.8);
            double a = k * GOLDEN + seed;
            double dx = Math.cos(a) * Math.cos(b);
            double dy = Math.sin(b);
            double dz = Math.sin(a) * Math.cos(b);
            double far = reach * (0.55 + 0.45 * rnd(seed, k));
            double tip = far * ease(u * 2.6);
            double root = far * smooth((u - 0.08) / 0.6);
            if (tip - root < far * 0.02) {
                continue;
            }
            BX.of(dx, dy, dz);
            double bow = far * 0.1 * (rnd(seed, 60 + k) - 0.5) * smooth(u * 2.0);
            ItoArt.begin();
            for (int j = 0; j <= 7; j++) {
                double f = j / 7.0;
                double d = root + (tip - root) * f;
                double w = bow * Math.sin(Math.PI * f) * 2.0;
                ItoArt.point(x + dx * d + BX.rx * w, y + dy * d + BX.ry * w - 0.12 * reach * u * u * f, z + dz * d + BX.rz * w, 0.25 + 0.75 * f);
            }
            strand(sink, width, c, 1.0 - smooth((u - 0.55) / 0.45), k % 3 != 0);
        }
    }

    // ------------------------------------------------------------------------------------------------------ C: Parasite

    /**
     * Parasite: threads from the fingers at (hx, hy, hz) to the held body's head, hands and feet ({@code to}: five points), drawn tight,
     * light running down them with every pull; round each joint they are wound fast. {@code gone} 0 while held, on to 1 as they part.
     */
    public static void puppet(FireMesh.Sink sink, double hx, double hy, double hz, double[] to, double age, double gone, boolean coat, int seed) {
        double grow = ease(age / 5.0);
        int[] c = colours(coat);
        Matter of = light(coat);
        double alpha = 1.0 - smooth(gone);
        for (int k = 0; k < 5; k++) {
            double dx = to[k * 3] - hx;
            double dy = to[k * 3 + 1] - hy;
            double dz = to[k * 3 + 2] - hz;
            double l = Math.max(1.0E-4, Math.sqrt(dx * dx + dy * dy + dz * dz));
            double pull = Math.max(0.0, Math.sin(age * 0.55 + k * 1.9)); // one finger after another tugs
            double sag = Math.min(0.55, l * 0.05) * (1.0 - 0.85 * pull) + gone * 1.2;
            Across a = AX.of(dx / l, dy / l, dz / l);
            double run = (age * 0.16 + k * 0.37) % 1.0;
            ItoArt.begin();
            for (int j = 0; j <= 14; j++) {
                double t = j / 14.0 * grow * (1.0 - 0.8 * gone);
                double shiver = 0.025 * pull * Math.sin(j * 2.4 + age * 3.0) * Math.sin(Math.PI * t);
                double lit = Math.max(0.0, 1.0 - Math.abs(t - run) * 7.0);
                ItoArt.point(hx + dx * t + a.rx * shiver, hy + dy * t - sag * 4.0 * t * (1.0 - t), hz + dz * t + a.rz * shiver, 0.62 + 0.38 * lit);
            }
            strand(sink, 0.045 + 0.02 * pull, c, alpha, false);
            if (grow > 0.98) {
                double near = 0.985;
                of.mote(sink, (hx + dx * run) * near, (hy + dy * run - sag * 4.0 * run * (1.0 - run)) * near, (hz + dz * run) * near, 0.24, 6.5, 0.9 * alpha);
                double tight = 0.17 + 0.1 * Math.max(0.0, 1.0 - (age - 5.0) / 4.0);
                for (int w = 0; w < 2; w++) {
                    ItoArt.begin();
                    for (int j = 0; j <= 10; j++) {
                        double b = TURN * j / 10.0;
                        ItoArt.point(to[k * 3] + Math.cos(b) * tight, to[k * 3 + 1] + (w - 0.5) * 0.09 + 0.03 * Math.sin(b * 2.0 + w), to[k * 3 + 2] + Math.sin(b) * tight, 1.0);
                    }
                    ItoArt.round = true;
                    strand(sink, 0.045, c, alpha, true);
                    ItoArt.round = false;
                }
            }
        }
        of.flare(sink, hx, hy, hz, 0.22, 5.5, 0.4 * alpha);
    }

    // ------------------------------------------------------------------------------------------------------ V: Spider's Web

    /** The web's spokes and the turns of its spiral. */
    private static final int SPOKES = 14;
    private static final int TURNS = 7;

    /**
     * Spider's Web: its middle (x, y, z), standing square to the unit way n, {@code radius} across: spokes thrown out from the middle to
     * where they take hold, a thread spun round them from the outside in, hanging between them, beaded with light; it gives where it is
     * struck ({@code struck} ticks ago, or far in the past) and rings. {@code cup} bellies it forward (a web thrown), {@code alpha} of it.
     */
    public static void web(FireMesh.Sink sink, double x, double y, double z, double nx, double ny, double nz, double radius, double age, double life, double struck, double cup,
        boolean coat, double alpha, int seed) {
        double fade = alpha * (1.0 - smooth((age - life + 7.0) / 7.0));
        if (age < 0.0 || fade < 0.02) {
            return;
        }
        int[] c = colours(coat);
        Matter of = light(coat);
        Across a = AX.of(nx, ny, nz);
        double out = ease(age / 3.5);
        double spun = clamp((age - 1.5) / 6.0);
        double ring = struck >= 0.0 && struck < 16.0 ? 0.34 * Math.exp(-struck * 0.22) * Math.cos(struck * 1.5) : 0.0;
        double breath = 0.05 * Math.sin(age * 0.17);
        for (int k = 0; k < SPOKES; k++) {
            double b = spoke(k, seed);
            double far = radius * out * (1.0 + 0.1 * rnd(seed, 30 + k));
            ItoArt.begin();
            for (int j = 0; j <= 6; j++) {
                double f = j / 6.0;
                hung(x, y, z, nx, ny, nz, a, b, far * f, radius, ring, breath, cup);
                ItoArt.point(SPOT[0], SPOT[1], SPOT[2], 0.9);
            }
            strand(sink, 0.055, c, fade, false);
        }
        // the spiral, from the outside in, hanging in between two spokes
        int steps = SPOKES * TURNS;
        int laid = (int) (steps * spun);
        int j = 0;
        while (j < laid) {
            int end = Math.min(laid, j + SPOKES);
            ItoArt.begin();
            for (int i = j * 2; i <= end * 2; i++) {
                double f = i / 2.0;
                int k = (int) f;
                double part = f - k;
                double b = spoke(k % SPOKES, seed) + (part > 0.0 ? 0.5 * (spoke(k % SPOKES + 1, seed) - spoke(k % SPOKES, seed)) : 0.0);
                double r = radius * (0.97 - 0.86 * f / steps) * (part > 0.0 ? 0.9 : 1.0);
                hung(x, y, z, nx, ny, nz, a, b, r, radius, ring, breath, cup);
                ItoArt.point(SPOT[0], SPOT[1] - (part > 0.0 ? 0.03 : 0.0), SPOT[2], 1.0);
            }
            ItoArt.round = true;
            strand(sink, 0.04, c, fade * 0.9, true);
            ItoArt.round = false;
            j = end;
        }
        int beads = count(18, 6);
        for (int i = 0; i < beads; i++) {
            int k = (int) (rnd(seed, 60 + i) * SPOKES);
            double r = radius * (0.2 + 0.75 * rnd(seed, 90 + i));
            if (1.0 - r / radius > spun) {
                continue;
            }
            hung(x, y, z, nx, ny, nz, a, spoke(k, seed), r, radius, ring, breath, cup);
            double wink = Math.max(0.0, Math.sin(age * 0.23 + i * 1.7));
            of.mote(sink, SPOT[0] * 0.99, SPOT[1] * 0.99, SPOT[2] * 0.99, 0.12 + 0.16 * wink * wink, 6.5, fade * (0.45 + 0.55 * wink));
        }
        if (age < 8.0) {
            of.front(sink, x, y, z, nx, ny, nz, radius * (0.2 + 1.0 * ease(age / 8.0)), radius * 0.16, 0.3, 0.7 * alpha * (1.0 - smooth(age / 8.0)), age, seed);
        }
    }

    private static double spoke(int k, int seed) {
        return TURN * k / SPOKES + (k % SPOKES == 0 ? 0.0 : 0.13 * (rnd(seed, k % SPOKES) - 0.5)) + 0.1;
    }

    /** A point of the web, {@code r} out at the angle {@code b}, given to the blow that struck it and to the air, into {@link #SPOT}. */
    private static void hung(double x, double y, double z, double nx, double ny, double nz, Across a, double b, double r, double radius, double ring, double breath, double cup) {
        double q = 1.0 - Math.min(1.0, r / radius);
        double give = -ring * q - breath * q + cup * q * q;
        double cr = Math.cos(b) * r;
        double cu = Math.sin(b) * r;
        SPOT[0] = x + a.rx * cr + a.ux * cu + nx * give;
        SPOT[1] = y + a.ry * cr + a.uy * cu + ny * give;
        SPOT[2] = z + a.rz * cr + a.uz * cu + nz * give;
    }

    /** Somebody wrapped in the web, their feet at (x, y, z): it whips round them and draws tight, holds, and gives way at the end. */
    public static void bound(FireMesh.Sink sink, double x, double y, double z, double height, double girth, double age, double life, boolean coat, int seed) {
        if (age < 0.0 || age > life + 8.0) {
            return;
        }
        int[] c = colours(coat);
        double tight = girth * (1.0 + 0.9 * (1.0 - ease(age / 5.0))) + 0.035 * Math.max(0.0, Math.sin(age * 0.8)) * girth;
        double off = age - life;
        if (off < 0.0) {
            coil(sink, x, y, z, height, tight, 0.12, 0.12 + 0.72 * smooth(age / 5.0), 6, 2.6, seed + 0.9 * (1.0 - ease(age / 6.0)), c, 1.0, 0.06);
        } else {
            for (int k = 0; k < 3; k++) {
                fray(sink, x, y + height * (0.25 + 0.25 * k), z, 0.0, 0.3, 0.0, 0.0, 1.0, off, 8.0, 6, c, 0.06, seed + k * 9);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ B: Black Knight

    /** How long the knight takes to be woven; its body is there from {@link #WOVEN} on. */
    public static final double WEAVING = 18.0;
    public static final double WOVEN = 9.0;

    /**
     * The Black Knight being woven, its feet at (x, y, z): threads race up round nothing from the ground to the crown, close into the shape
     * of somebody, and fall open off the body that stands there.
     */
    public static void weaving(FireMesh.Sink sink, double x, double y, double z, double height, double age, boolean coat, int seed) {
        if (age < 0.0 || age > WEAVING) {
            return;
        }
        int[] c = colours(coat);
        double up = smooth(age / WOVEN);
        double open = smooth((age - WOVEN) / (WEAVING - WOVEN));
        double fade = 1.0 - smooth((open - 0.4) / 0.6);
        coil(sink, x, y, z, height, 0.5 * (1.0 + 1.1 * open), 0.0, up, 10, 3.4, seed + age * 0.42, c, fade, 0.085);
        coil(sink, x, y, z, height, 0.36 * (1.0 + 1.3 * open), 0.0, up, 6, 5.0, seed - age * 0.5, c, fade, 0.07);
        if (up < 1.0) {
            // the threads that feed it, drawn in from the ground round it
            for (int k = 0; k < 6; k++) {
                double a = TURN * k / 6.0 + age * 0.42;
                double r = 1.9 * (1.0 - 0.35 * up);
                ItoArt.begin();
                for (int j = 0; j <= 8; j++) {
                    double f = j / 8.0;
                    double b = a + f * 1.7;
                    double q = r + (0.46 - r) * f;
                    ItoArt.point(x + Math.cos(b) * q, y + height * up * f * f + 0.04, z + Math.sin(b) * q, f);
                }
                strand(sink, 0.07, c, 1.0, false);
            }
        }
        light(coat).flare(sink, x, y + height * Math.min(up, 0.6), z, 0.5 + 1.3 * Math.exp(-Math.abs(age - WOVEN) * 0.6), 5.6, 0.6 * (1.0 - open));
    }

    /** The threads that still show on the knight while it lives: a few, slim, slipping slowly round it. */
    public static void threads(FireMesh.Sink sink, double x, double y, double z, double height, double time, boolean coat, int seed) {
        coil(sink, x, y, z, height, 0.4, 0.06, 0.8, 4, 1.3, time * 0.045 + seed, colours(coat), 0.8, 0.032);
    }

    // ------------------------------------------------------------------------------------------------------ bursts

    /** How long a burst of strings shows. */
    public static final double BURST_LIFE = 24.0;

    /**
     * Everything of string at (x, y, z) letting go at once, {@code size} across from its middle: a white flash, two wavefronts crossing,
     * taut strings shot out every way that cut what they pass, and a storm of cut ends that hang, curl and sink.
     */
    public static void burst(FireMesh.Sink sink, double x, double y, double z, double size, double age, boolean coat, int seed) {
        if (age < 0.0 || age > BURST_LIFE) {
            return;
        }
        int[] c = colours(coat);
        Matter of = light(coat);
        of.flare(sink, x, y, z, size * (0.6 + 0.4 * ease(age / 4.0)), 7.0, 1.0 - smooth(age / 6.0));
        of.front(sink, x, y, z, 0.0, 1.0, 0.0, size * (0.2 + 1.0 * ease(age / 11.0)), size * 0.24, 0.5, 0.95 * (1.0 - smooth(age / 12.0)), age, seed);
        of.front(sink, x, y, z, Math.cos(seed), 0.3, Math.sin(seed), size * (0.15 + 0.8 * ease(age / 9.0)), size * 0.16, 0.2, 0.7 * (1.0 - smooth(age / 9.0)), age, seed + 4);
        lashes(sink, x, y, z, size * 1.25, age, 15.0, count(22, 10), c, 0.12, seed);
        fray(sink, x, y, z, 0.0, 1.0, 0.0, 0.05, size, age, BURST_LIFE, 20, c, 0.09, seed + 5);
        of.sparks(sink, x, y, z, 20, size * 1.2, 0.85, age, 20.0, 0.05 * size, seed + 11);
        for (int k = 0; k < 5; k++) {
            double t = age - 0.7 * k;
            if (t < 0.0 || t > 8.0) {
                continue;
            }
            double a = seed + k * GOLDEN;
            double lean = 0.9 * (rnd(seed, 20 + k) - 0.5);
            double l = Math.sqrt(1.0 + lean * lean);
            double thin = 1.0 - smooth(t / 8.0);
            gash(sink, x + Math.cos(a) * size * 0.22, y + size * 0.3 * lean, z + Math.sin(a) * size * 0.22, Math.cos(a * 2.1) / l, lean / l, Math.sin(a * 2.1) / l,
                size * 1.7 * ease((t + 0.6) / 2.4), size * 0.07 * thin, c, thin);
        }
    }

    // ------------------------------------------------------------------------------------------------------ N: Birdcage, held

    /**
     * The rope of string poured up out of the raised hand (hx, hy, hz) as far as the crown (cx, cy, cz), turning as it climbs; from the
     * crown its strings already fan out down the dome of the cage to be, {@code radius} across: as big as it stands if let go now.
     */
    public static void pour(FireMesh.Sink sink, double hx, double hy, double hz, double cx, double cy, double cz, double radius, double age, boolean coat, int seed) {
        double grow = ease(age / 5.0);
        double tall = (cy - hy) * grow;
        if (tall < 0.4) {
            return;
        }
        double dist = Math.sqrt(hx * hx + cy * cy * 0.25 + hz * hz);
        double thick = 0.12 + 0.0035 * tall + 0.0012 * dist;
        for (int j = 0; j <= STATIONS; j++) {
            double f = j / (double) STATIONS;
            double g = Math.pow(f, 1.5); // (finer near the hand)
            double sway = 0.14 * Math.sin(f * 7.0 - age * 0.5) * f * (1.0 - f) * 4.0;
            at(j, hx + (cx - hx) * grow * g + sway, hy + tall * g, hz + (cz - hz) * grow * g + sway * 0.6, thick * (0.35 + 0.65 * smooth(f * 5.0)) * (1.0 - 0.45 * f));
        }
        cord(sink, STATIONS, 3, 3.0 + tall * 0.34, age * 0.55, thread(coat), 1.2, 8.0, 1.0);
        // light racing up it
        Matter of = light(coat);
        for (int k = 0; k < 4; k++) {
            double f = (age * 0.09 + k / 4.0) % 1.0;
            int j = (int) (f * STATIONS);
            of.flare(sink, P[j * 3], P[j * 3 + 1], P[j * 3 + 2], thick * 5.0, 6.0, 0.7 * Math.sin(Math.PI * f));
        }
        of.flare(sink, hx, hy, hz, 0.45, 5.6, 0.5);
        double spread = smooth((age - 4.0) / 6.0);
        if (spread <= 0.0) {
            return;
        }
        of.flare(sink, cx, cy, cz, 1.0 + 0.05 * radius, 6.4, 0.75 * spread);
        int[] c = colours(coat);
        for (int k = 0; k < CROWN; k++) {
            double a = TURN * k / CROWN + 0.05 + age * 0.008;
            double far = spread * (0.62 + 0.1 * Math.sin(age * 0.23 + k * 2.1) + 0.14 * rnd(seed, k));
            ItoArt.begin();
            for (int j = 0; j <= 9; j++) {
                double e = far * j / 9.0;
                double out = radius * Math.sin(e);
                ItoArt.point(cx + Math.cos(a) * out, cy - radius * (1.0 - Math.cos(e)), cz + Math.sin(a) * out, 1.0 - 0.5 * j / 9.0);
            }
            strand(sink, 0.09 + radius * 0.0022, c, 1.0, false);
        }
    }

    /** How many strings fan out from the crown of the cage to be. */
    private static final int CROWN = 16;

    // ------------------------------------------------------------------------------------------------------ M: the ground of string

    /** The woven ground: how many corners round it and out from its middle its height is asked at. */
    public static final int GROUND_ROUND = 72;
    public static final int GROUND_OUT = 10;
    private static final double[] G = new double[(GROUND_ROUND + 1) * (GROUND_OUT + 1) * 3];
    private static final int[] GC = new int[(GROUND_ROUND + 1) * (GROUND_OUT + 1)];

    /** How far out ring {@code j} of the woven ground lies (a share of its radius). */
    public static double groundRing(int j) {
        return j == GROUND_OUT ? 1.0 : 0.965 * Math.pow(j / (GROUND_OUT - 1.0), 0.85);
    }

    /** The way (radians) of corner {@code i} on ring {@code j}: the threads run out from the middle in a slow curl. */
    public static double groundWay(int i, int j) {
        return TURN * i / GROUND_ROUND + 0.75 * groundRing(j);
    }

    /**
     * The ground round (x, y, z) turned to string, {@code radius} across: laid threads running out from the middle in a slow curl, whole
     * strands of them light and dark, over the ground's own steps ({@code heights}: corner by corner, ring by ring, over y; null: flat);
     * swells roll out through it, its edge frays into loose ends that stir.
     */
    public static void ground(FireMesh.Sink sink, double x, double y, double z, double radius, double[] heights, double age, double life, boolean coat, int seed) {
        if (age < 0.0 || age > life) {
            return;
        }
        double grown = ease(age / 14.0);
        double sunk = smooth((age - life + 20.0) / 20.0);
        double shown = radius * grown;
        Matter of = thread(coat);
        double el = Math.sqrt(x * x + y * y + z * z);
        int by = el > radius * 5.0 ? 2 : 1;
        double alpha = 1.0 - sunk;
        for (int j = 0; j <= GROUND_OUT; j++) {
            double r = shown * groundRing(j);
            for (int i = 0; i <= GROUND_ROUND; i++) {
                double a = groundWay(i, j);
                int at = j * (GROUND_ROUND + 1) + i;
                double swell = Math.sin(r * 0.95 - age * 0.32 + 1.6 * Math.sin(a * 2.0 + seed)) * 0.5 + 0.5;
                double edge = j == GROUND_OUT ? 0.0 : 1.0;
                double lift = 0.05 + (0.22 * swell * swell + 0.35 * Math.exp(-Math.pow(r - shown * 0.92, 2.0) * 0.5) * (1.0 - grown)) * edge - 0.3 * sunk;
                double h = heights == null ? 0.0 : heights[(i % GROUND_ROUND) * (GROUND_OUT + 1) + j];
                G[at * 3] = x + Math.cos(a) * r;
                G[at * 3 + 1] = y + h + lift;
                G[at * 3 + 2] = z + Math.sin(a) * r;
                // whole strands lie light and dark by turns, and the swells catch the light
                double strand = (i & 1) == 0 ? 1.4 : -1.5;
                double tone = 4.7 + strand * (0.55 + 0.45 * Math.min(1.0, r / 3.0)) + 1.6 * (swell - 0.4) + 0.7 * (rnd(seed, i % GROUND_ROUND) - 0.5);
                GC[at] = of.light(tone, alpha * (j == GROUND_OUT ? 0.0 : 1.0));
            }
        }
        for (int j = 0; j < GROUND_OUT; j += 1) {
            for (int i = 0; i < GROUND_ROUND; i += by) {
                int a = j * (GROUND_ROUND + 1) + i;
                int b = a + by;
                int c = a + GROUND_ROUND + 1;
                int d = b + GROUND_ROUND + 1;
                FireMesh.quad(sink, G[a * 3], G[a * 3 + 1], G[a * 3 + 2], GC[a], G[b * 3], G[b * 3 + 1], G[b * 3 + 2], GC[b], G[d * 3], G[d * 3 + 1], G[d * 3 + 2], GC[d], G[c * 3], G[c * 3 + 1],
                    G[c * 3 + 2], GC[c]);
            }
        }
        // single threads standing off it, following its curl, and running on past its edge as loose ends
        int[] col = colours(coat);
        int loose = count(GROUND_ROUND / 2, 12);
        for (int k = 0; k < loose; k++) {
            int i = (int) ((k + 0.5) * GROUND_ROUND / loose) % GROUND_ROUND;
            double end = 0.35 + 0.65 * rnd(seed, 200 + k);
            ItoArt.begin();
            for (int j = 2; j < GROUND_OUT; j++) {
                int at = j * (GROUND_ROUND + 1) + i;
                ItoArt.point(G[at * 3], G[at * 3 + 1] + 0.07, G[at * 3 + 2], 0.95);
            }
            int at = GROUND_OUT * (GROUND_ROUND + 1) + i;
            double a = groundWay(i, GROUND_OUT);
            double stir = Math.sin(age * 0.19 + k * 2.1);
            for (int q = 1; q <= 3; q++) {
                double r = shown + end * 1.6 * q / 3.0 * grown;
                double b = a + 0.05 * stir * q;
                ItoArt.point(x + Math.cos(b) * r, G[at * 3 + 1] + 0.1 + 0.16 * q * q * (0.4 + 0.3 * stir) * end, z + Math.sin(b) * r, 0.95 - 0.2 * q);
            }
            strand(sink, 0.1, col, alpha, true);
        }
        if (age < 16.0) {
            light(coat).front(sink, x, y + 0.5, z, 0.0, 1.0, 0.0, radius * (0.1 + 1.0 * ease(age / 15.0)), radius * 0.12, 0.5, 0.85 * (1.0 - smooth(age / 16.0)), age, seed);
        }
    }

    /**
     * A thicket of string shooting up out of the ground at (x, y, z): one tall lance of twisted plies and smaller ones leaning out round
     * it, {@code height} high at the most ({@link ItoAwaken#spike}); torn thread flies as it breaks through.
     */
    public static void spike(FireMesh.Sink sink, double x, double y, double z, double height, double age, boolean coat, int seed) {
        double up = ItoAwaken.spike(age);
        if (up < 0.01) {
            return;
        }
        double fade = 1.0 - smooth((age - ItoAwaken.SPIKE_LIFE + 3.0) / 3.0);
        double el = Math.sqrt(x * x + y * y + z * z);
        int around = el > 14.0 ? 3 : 4;
        for (int k = 0; k <= around; k++) {
            boolean main = k == 0;
            double late = main ? up : ItoAwaken.spike(Math.max(0.0, age - 0.3 * k));
            double a = seed + TURN * k / around + 0.5 * rnd(seed, k);
            double off = main ? 0.0 : 0.42 + 0.3 * rnd(seed, 10 + k);
            double lean = main ? 0.06 : 0.28 + 0.24 * rnd(seed, 20 + k);
            double tall = height * (main ? 1.0 : 0.38 + 0.28 * rnd(seed, 30 + k)) * late;
            if (tall < 0.05) {
                continue;
            }
            int n = main ? 8 : 5;
            for (int j = 0; j <= n; j++) {
                double f = j / (double) n;
                double out = off + lean * tall * f;
                at(j, x + Math.cos(a) * out, y - 0.25 + (tall + 0.25) * f, z + Math.sin(a) * out, (main ? 0.36 : 0.23) * Math.pow(1.0 - f, 0.8) + 0.004);
            }
            cord(sink, n, main && el < 14.0 ? 3 : 2, main ? 1.6 : 1.1, seed + k, thread(coat), coat ? 0.4 : 1.4, 8.0, fade);
        }
        light(coat).flare(sink, x, y + height * up, z, 0.8, 6.4, 0.8 * (1.0 - smooth((age - 2.0) / 4.0)));
        if (el < 18.0) {
            light(coat).front(sink, x, y + 0.2, z, 0.0, 1.0, 0.0, 0.4 + 1.7 * ease(age / 8.0), 0.45, -0.6, 0.8 * (1.0 - smooth(age / 8.0)), age, seed);
        }
        fray(sink, x, y + 0.4, z, 0.0, 1.0, 0.0, 0.5, 2.0, age, 14.0, el > 14.0 ? 4 : 7, colours(coat), 0.07, seed + 8);
    }
}

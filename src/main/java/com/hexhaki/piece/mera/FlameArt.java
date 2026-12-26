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
package com.hexhaki.piece.mera;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * What the Mera Mera no Mi's fire is made of: the tongue ({@link #lick}: four flames one inside another, red, orange, yellow and white-hot,
 * whipping as one and shedding bits of itself), the burning mass ({@link #ball}: a rolling surface that cools from white to red to soot and
 * tears open as it goes), the band of fire along a path ({@link #band}), solid shapes of fire ({@link #solid}: a fist's knuckles) and the
 * ember. Everything is drawn eye-relative into {@link FireMesh.Sink}; what is inside another shape is drawn a hair nearer the eye, on the
 * same lines of sight, so the sorted pass lays it on top. Pure.
 */
public final class FlameArt {
    private FlameArt() {
    }

    /** A tongue's four flames from the outside in: at its full heat, and spent. */
    static final int[] FIRE = {0xD02C08, 0xFF7414, 0xFFB62E, 0xFFF4BE};
    static final int[] SPENT = {0x6E1004, 0xB82406, 0xF0600E, 0xFFA428};
    /** The fireflies' before they are lit. */
    static final int[] LIME = {0x2C8412, 0x62CC20, 0xAEF04E, 0xF6FFDC};
    private static final double[] LONG = {1.0, 0.82, 0.6, 0.38};
    private static final double[] WIDE = {1.0, 0.74, 0.5, 0.28};
    private static final double TURN = Math.PI * 2.0;
    /** How much nearer the eye each flame lies than the one round it. */
    private static final double NEARER = 0.006;

    static double clamp(double v) {
        return v < 0.0 ? 0.0 : v > 1.0 ? 1.0 : v;
    }

    static double ease(double t) {
        double u = 1.0 - clamp(t);
        return 1.0 - u * u * u;
    }

    static double smooth(double t) {
        double u = clamp(t);
        return u * u * (3.0 - 2.0 * u);
    }

    static double rnd(int seed, int i) {
        return FireMesh.rand(seed, i);
    }

    /** {@code most} of something, fewer where the player's particle setting asks for less ({@code least} at least). */
    static int count(int most, int least) {
        return Math.max(least, (int) Math.round(most * Math.min(1.0, FireMesh.quality)));
    }

    private static final int[] HEATS = {0x7A6E68, 0x2E1C16, 0x7A1405, 0xCC3009, 0xFF7614, 0xFFB42C, 0xFFE27A, 0xFFFBE8};
    private static final double[] AT = {-0.45, -0.08, 0.1, 0.3, 0.5, 0.7, 0.86, 1.0};

    /** The colour of fire at {@code heat}: 1 white-hot, down through yellow, orange and red to soot at 0 and grey smoke under it. */
    public static int burn(double heat) {
        if (heat <= AT[0]) {
            return HEATS[0];
        }
        for (int i = 1; i < AT.length; i++) {
            if (heat < AT[i]) {
                return FireMesh.mix(HEATS[i - 1], HEATS[i], (heat - AT[i - 1]) / (AT[i] - AT[i - 1]));
            }
        }
        return HEATS[HEATS.length - 1];
    }

    // ------------------------------------------------------------------------------------------------------ the tongue

    private static final double[] W = new double[6];
    private static final double[] PA = new double[3];
    private static final double[] PB = new double[3];

    public static void lick(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double length, double width, double alpha, double heat,
                     double time, int seed) {
        lick(sink, x, y, z, dx, dy, dz, length, width, alpha, heat, 0.0, FIRE, time, seed);
    }

    public static void lick(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double length, double width, double alpha, double heat,
                     double loose, double time, int seed) {
        lick(sink, x, y, z, dx, dy, dz, length, width, alpha, heat, loose, FIRE, time, seed);
    }

    /**
     * A tongue of fire from ({@code x}, {@code y}, {@code z}) along ({@code dx}, {@code dy}, {@code dz}), {@code length} long and
     * {@code width} across at its widest: round at its root, whipping more and more toward its point, reaching up and falling back as it
     * burns. {@code heat} 1 at its full, 0 spent and red. {@code loose} 0 rooted in what burns, on to 1 torn off it: drawn out to a point
     * behind as well. As it dies down it thins with its length.
     */
    static void lick(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double length, double width, double alpha, double heat,
                     double loose, int[] colours, double time, int seed) {
        width = Math.min(width, length * 0.42);
        double dl = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (alpha < 0.02 || length < 0.02 || width < 0.004 || dl < 1.0E-6) {
            return;
        }
        double ux = dx / dl;
        double uy = dy / dl;
        double uz = dz / dl;
        FireMesh.basis(ux, uy, uz, W);
        double beat = time * (0.42 + 0.16 * rnd(seed, 1)) + rnd(seed, 2) * 40.0;
        double tall = length * (0.86 + 0.2 * FireMesh.noise(time * 0.13, seed * 0.7, 0.5, seed));
        double sway = Math.min(width * 0.62, length * 0.22);
        for (int k = 0; k < 4; k++) {
            int n = FireMesh.quality > 0.6 ? 6 - k : Math.max(2, 4 - k);
            double near = 1.0 - NEARER * k;
            double wide = width * 0.5 * WIDE[k];
            int rgb = colours == FIRE ? FireMesh.mix(SPENT[k], FIRE[k], heat) : colours[k];
            int root = FireMesh.argb(alpha, rgb);
            double ax = 0.0;
            double ay = 0.0;
            double az = 0.0;
            for (int i = -1; i <= n; i++) {
                double t = Math.max(0.0, (double) i / n);
                double s = (i < 0 ? -0.07 : t) * LONG[k] + 0.08 * k * loose * (1.0 - t);
                double whip = s <= 0.0 ? 0.0 : Math.pow(s, 1.25);
                double a = sway * whip * (Math.sin(5.6 * s - beat) + 0.4 * Math.sin(11.0 * s - beat * 1.7 + 1.3));
                double b = sway * whip * 0.8 * Math.cos(4.9 * s - beat * 0.87 + seed);
                double px = (x + ux * tall * s + W[0] * a + W[3] * b) * near;
                double py = (y + uy * tall * s + W[1] * a + W[4] * b) * near;
                double pz = (z + uz * tall * s + W[2] * a + W[5] * b) * near;
                double w = i < 0 || i == n ? 0.0 : wide * 1.62 * Math.pow(0.12 * (1.0 - loose) + 0.95 * t, 0.5 + 0.25 * loose) * Math.pow(1.0 - t, 0.78);
                // its width across the eye's own line
                double sx = uy * pz - uz * py;
                double sy = uz * px - ux * pz;
                double sz = ux * py - uy * px;
                double sl = Math.sqrt(sx * sx + sy * sy + sz * sz);
                double f = sl < 1.0E-6 ? 0.0 : w / sl;
                PB[0] = sx * f;
                PB[1] = sy * f;
                PB[2] = sz * f;
                if (i >= 0) {
                    FireMesh.quad(sink, ax - PA[0], ay - PA[1], az - PA[2], root, ax + PA[0], ay + PA[1], az + PA[2], root, px + PB[0], py + PB[1], pz + PB[2], root,
                        px - PB[0], py - PB[1], pz - PB[2], root);
                }
                ax = px;
                ay = py;
                az = pz;
                PA[0] = PB[0];
                PA[1] = PB[1];
                PA[2] = PB[2];
            }
        }
        // a bit of it torn off its point, carried on and burning out
        double gone = (time * 0.07 + rnd(seed, 5)) % 1.0;
        double off = tall * (0.92 + 0.55 * gone);
        double side = sway * Math.sin(5.6 - beat) * 0.9;
        ember(sink, x + ux * off + W[0] * side, y + uy * off + W[1] * side, z + uz * off + W[2] * side, ux, uy, uz, width * 0.34 * (1.0 - gone),
            width * 0.13 * (1.0 - gone), colours == FIRE ? FireMesh.mix(SPENT[1], FIRE[1], heat) : colours[1], alpha);
    }

    /** An ember: a sliver of fire {@code length} long and {@code width} to each side, pointing along ({@code dx}, {@code dy}, {@code dz}), turned to the eye. */
    public static void ember(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double length, double width, int rgb, double alpha) {
        double dl = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (alpha < 0.02 || width < 0.002 || dl < 1.0E-9) {
            return;
        }
        double ux = dx / dl;
        double uy = dy / dl;
        double uz = dz / dl;
        double sx = uy * z - uz * y;
        double sy = uz * x - ux * z;
        double sz = ux * y - uy * x;
        double sl = Math.sqrt(sx * sx + sy * sy + sz * sz);
        if (sl < 1.0E-6) {
            return;
        }
        double w = width / sl;
        int c = FireMesh.argb(alpha, rgb);
        int hot = FireMesh.argb(alpha, FireMesh.mix(rgb, 0xFFFBE8, 0.55));
        FireMesh.quad(sink, x - ux * length * 0.5, y - uy * length * 0.5, z - uz * length * 0.5, c, x + sx * w, y + sy * w, z + sz * w, c, x + ux * length * 0.5,
            y + uy * length * 0.5, z + uz * length * 0.5, hot, x - sx * w, y - sy * w, z - sz * w, c);
    }

    // ------------------------------------------------------------------------------------------------------ the burning mass

    private static final int AROUND = 48;
    private static final int DOWN = 24;
    private static final double[] V = new double[(AROUND + 1) * (DOWN + 1) * 3];
    private static final double[] N = new double[(AROUND + 1) * (DOWN + 1)];
    private static final int[] K = new int[(AROUND + 1) * (DOWN + 1)];

    /**
     * A mass of fire, {@code radius} across from its middle and {@code tall} times as high: its surface rolls upward, billows and burns in
     * patches round {@code heat} (its rim redder than its face), its outline ragged and thinning out; {@code torn} 0 whole, on to 1 where
     * the last of it has torn away. Under a heat of 0 it is smoke.
     */
    public static void ball(FireMesh.Sink sink, double x, double y, double z, double radius, double tall, double heat, double torn, double alpha, double time, int seed) {
        double dist = Math.sqrt(x * x + y * y + z * z);
        if (radius < 0.02 || alpha < 0.02 || torn >= 1.0 || dist < radius * Math.max(1.0, tall) * 1.12) {
            return; // (with the eye in it, it would fill the view with one colour)
        }
        double seen = radius / dist * FireMesh.quality;
        int around = seen > 0.25 ? 26 : seen > 0.08 ? 20 : seen > 0.03 ? 14 : 9;
        int down = seen > 0.25 ? 14 : seen > 0.08 ? 11 : seen > 0.03 ? 8 : 6;
        double ox = rnd(seed, 1) * 40.0;
        double oy = rnd(seed, 2) * 40.0 - time * 0.055;
        double oz = rnd(seed, 3) * 40.0;
        double turn = rnd(seed, 4) * TURN;
        for (int j = 0; j <= down; j++) {
            double lat = Math.PI * j / down;
            double c = Math.sin(lat);
            double dy = Math.cos(lat);
            for (int i = 0; i <= around; i++) {
                int at = j * (around + 1) + i;
                double lon = turn + TURN * (i == around ? 0 : i) / around;
                double dx = Math.cos(lon) * c;
                double dz = Math.sin(lon) * c;
                if (away(at, x, y, z, dx, dy, dz, radius, radius * tall)) {
                    continue;
                }
                double big = FireMesh.noise(dx * 1.5 + ox, dy * 1.5 + oy, dz * 1.5 + oz, seed);
                double fine = FireMesh.noise(dx * 3.4 + oz, dy * 3.4 + oy * 1.9, dz * 3.4 + ox, seed + 9);
                double r = radius * (0.86 + 0.2 * big + 0.1 * fine);
                double px = x + dx * r;
                double py = y + dy * r * tall;
                double pz = z + dz * r;
                V[at * 3] = px;
                V[at * 3 + 1] = py;
                V[at * 3 + 2] = pz;
                double el = Math.max(1.0E-6, Math.sqrt(px * px + py * py + pz * pz));
                double facing = -(dx * px + dy * py + dz * pz) / el;
                N[at] = facing;
                double rim = 1.0 - clamp(facing);
                double edge = clamp((facing + 0.3 * big + 0.34 * fine) * 2.6);
                double whole = torn <= 0.0 ? 1.0 : clamp((0.85 + 0.42 * big + 0.5 * fine - 1.75 * torn) * 2.4);
                K[at] = FireMesh.argb(alpha * whole * edge, burn(heat + 0.24 * big + 0.3 * fine - 0.3 * rim * rim + 0.08 * dy));
            }
        }
        sheet(sink, around, down);
    }

    /** A puff of smoke, soft at its edges and thin in places, {@code lit} red from under it by the fire (0 to 1). */
    public static void smoke(FireMesh.Sink sink, double x, double y, double z, double radius, double lit, double alpha, double time, int seed) {
        double dist = Math.sqrt(x * x + y * y + z * z);
        if (radius < 0.02 || alpha < 0.02 || dist < radius * 1.12) {
            return;
        }
        double seen = radius / dist * FireMesh.quality;
        int around = seen > 0.15 ? 18 : seen > 0.05 ? 13 : 9;
        int down = seen > 0.15 ? 10 : seen > 0.05 ? 8 : 6;
        double ox = rnd(seed, 1) * 40.0;
        double oy = rnd(seed, 2) * 40.0 - time * 0.03;
        double oz = rnd(seed, 3) * 40.0;
        for (int j = 0; j <= down; j++) {
            double lat = Math.PI * j / down;
            double c = Math.sin(lat);
            double dy = Math.cos(lat);
            for (int i = 0; i <= around; i++) {
                int at = j * (around + 1) + i;
                double lon = TURN * (i == around ? 0 : i) / around;
                double dx = Math.cos(lon) * c;
                double dz = Math.sin(lon) * c;
                if (away(at, x, y, z, dx, dy, dz, radius, radius)) {
                    continue;
                }
                double big = FireMesh.noise(dx * 1.7 + ox, dy * 1.7 + oy, dz * 1.7 + oz, seed);
                double r = radius * (0.88 + 0.26 * big);
                double px = x + dx * r;
                double py = y + dy * r;
                double pz = z + dz * r;
                V[at * 3] = px;
                V[at * 3 + 1] = py;
                V[at * 3 + 2] = pz;
                double el = Math.max(1.0E-6, Math.sqrt(px * px + py * py + pz * pz));
                double facing = -(dx * px + dy * py + dz * pz) / el;
                N[at] = facing;
                double thick = clamp(facing * 1.15 - 0.08) * clamp(0.75 + 0.7 * big);
                int grey = FireMesh.mix(0x2B2220, 0x6B605B, clamp(0.5 + 0.45 * dy + 0.3 * big));
                K[at] = FireMesh.argb(alpha * thick, FireMesh.mix(grey, 0xB8380C, lit * clamp(0.5 - 0.7 * dy + 0.4 * big)));
            }
        }
        sheet(sink, around, down);
    }

    /** Whether the corner {@code at} of the grid lies well round the far side, where nothing of it is seen: it is set down there, clear. */
    private static boolean away(int at, double x, double y, double z, double dx, double dy, double dz, double wide, double high) {
        double px = x + dx * wide;
        double py = y + dy * high;
        double pz = z + dz * wide;
        double facing = -(dx * px + dy * py + dz * pz) / Math.max(1.0E-6, Math.sqrt(px * px + py * py + pz * pz));
        if (facing > -0.3) {
            return false;
        }
        V[at * 3] = px;
        V[at * 3 + 1] = py;
        V[at * 3 + 2] = pz;
        N[at] = facing;
        K[at] = 0;
        return true;
    }

    /** The grid in {@link #V}, only what of it faces the eye. */
    private static void sheet(FireMesh.Sink sink, int around, int down) {
        for (int j = 0; j < down; j++) {
            for (int i = 0; i < around; i++) {
                int a = j * (around + 1) + i;
                int d = a + around + 1;
                if (N[a] < -0.1 && N[a + 1] < -0.1 && N[d] < -0.1 && N[d + 1] < -0.1 || ((K[a] | K[a + 1] | K[d] | K[d + 1]) >>> 24) == 0) {
                    continue;
                }
                FireMesh.quad(sink, V[a * 3], V[a * 3 + 1], V[a * 3 + 2], K[a], V[d * 3], V[d * 3 + 1], V[d * 3 + 2], K[d], V[d * 3 + 3], V[d * 3 + 4], V[d * 3 + 5],
                    K[d + 1], V[a * 3 + 3], V[a * 3 + 4], V[a * 3 + 5], K[a + 1]);
            }
        }
    }

    /**
     * A star of fire: its surface veins of white-hot flame between darker folds, streaming round it faster at its waist than at its poles
     * and folding into each other, great dark places drifting over it, its edge deep red.
     */
    static void star(FireMesh.Sink sink, double x, double y, double z, double radius, double time, int seed) {
        double dist = Math.sqrt(x * x + y * y + z * z);
        if (radius < 0.02 || dist < radius * 1.06) {
            return;
        }
        double seen = radius / dist * FireMesh.quality;
        int around = seen > 0.12 ? AROUND : seen > 0.05 ? 34 : 20;
        int down = seen > 0.12 ? DOWN : seen > 0.05 ? 17 : 10;
        for (int j = 0; j <= down; j++) {
            double lat = Math.PI * j / down;
            double c = Math.sin(lat);
            double dy = Math.cos(lat);
            double spin = time * 0.02 * (0.55 + 0.75 * c);
            for (int i = 0; i <= around; i++) {
                int at = j * (around + 1) + i;
                double lon = TURN * (i == around ? 0 : i) / around;
                double dx = Math.cos(lon) * c;
                double dz = Math.sin(lon) * c;
                double px = x + dx * radius;
                double py = y + dy * radius;
                double pz = z + dz * radius;
                double el = Math.max(1.0E-6, Math.sqrt(px * px + py * py + pz * pz));
                double facing = -(dx * px + dy * py + dz * pz) / el;
                N[at] = facing;
                if (facing < -0.15) {
                    V[at * 3] = px;
                    V[at * 3 + 1] = py;
                    V[at * 3 + 2] = pz;
                    K[at] = 0;
                    continue;
                }
                // the surface's own place, turned with its band, folded over itself
                double qx = Math.cos(lon - spin) * c;
                double qz = Math.sin(lon - spin) * c;
                double fold = FireMesh.noise(qx * 1.6, dy * 2.2 + 7.0, qz * 1.6 + time * 0.012, seed + 3);
                double other = FireMesh.noise(qx * 1.9 + 9.0, dy * 1.7, qz * 1.9 - time * 0.01, seed + 4);
                double vein = 1.0 - Math.abs(FireMesh.noise(qx * 2.7 + other * 1.3, dy * 4.2 + fold * 1.9, qz * 2.7 - time * 0.022, seed)) * 2.1;
                double grain = FireMesh.noise(qx * 6.5 + fold * 2.0, dy * 7.5 + time * 0.03, qz * 6.5 + other * 2.0, seed + 5);
                double r = radius * (0.97 + 0.035 * vein);
                V[at * 3] = x + dx * r;
                V[at * 3 + 1] = y + dy * r;
                V[at * 3 + 2] = z + dz * r;
                double rim = 1.0 - clamp(facing);
                K[at] = FireMesh.argb(1.0, burn(0.58 + 0.34 * vein + 0.16 * grain + 0.16 * fold - 0.3 * rim * rim));
            }
        }
        sheet(sink, around, down);
    }

    // ------------------------------------------------------------------------------------------------------ solid shapes of fire

    /** A frame: its middle, the ways along, up and to the right of it, and its size. */
    static final double[] F = new double[13];

    static void frame(double x, double y, double z, double ux, double uy, double uz, double size) {
        double flat = Math.sqrt(ux * ux + uz * uz);
        double rx = flat < 1.0E-4 ? 1.0 : -uz / flat;
        double rz = flat < 1.0E-4 ? 0.0 : ux / flat;
        F[0] = x;
        F[1] = y;
        F[2] = z;
        F[3] = ux;
        F[4] = uy;
        F[5] = uz;
        F[6] = -rz * uy;
        F[7] = rz * ux - rx * uz;
        F[8] = rx * uy;
        F[9] = rx;
        F[10] = 0.0;
        F[11] = rz;
        F[12] = size;
    }

    /** The point {@code a} along, {@code u} up and {@code r} to the right in the frame, into {@code out} at {@code k}. */
    static void at(double a, double u, double r, double[] out, int k) {
        double s = F[12];
        out[k * 3] = F[0] + (F[3] * a + F[6] * u + F[9] * r) * s;
        out[k * 3 + 1] = F[1] + (F[4] * a + F[7] * u + F[10] * r) * s;
        out[k * 3 + 2] = F[2] + (F[5] * a + F[8] * u + F[11] * r) * s;
    }

    private static final int ROUND = 12;
    private static final int RINGS = 7;
    private static final double SQUARE = 0.5;

    private static double square(double v) {
        return Math.signum(v) * Math.pow(Math.abs(v), SQUARE);
    }

    private static final double[] COS = new double[ROUND + 1];
    private static final double[] SIN = new double[ROUND + 1];
    private static final double[] LAT_COS = new double[RINGS + 1];
    private static final double[] LAT_SIN = new double[RINGS + 1];

    static {
        for (int i = 0; i <= ROUND; i++) {
            double a = TURN * (i % ROUND) / ROUND + Math.PI / ROUND;
            COS[i] = square(Math.cos(a));
            SIN[i] = square(Math.sin(a));
        }
        for (int j = 0; j <= RINGS; j++) {
            double a = Math.PI * j / RINGS;
            LAT_COS[j] = square(Math.cos(a));
            LAT_SIN[j] = j == 0 || j == RINGS ? 0.0 : square(Math.sin(a));
        }
    }

    private static final double[] ONE = new double[3];

    /**
     * A rounded block of fire in the frame, its middle at ({@code a}, {@code u}, {@code r}), its halves {@code ha}, {@code hu}, {@code hr}: its
     * face bright, its rounded edges deep red, so blocks side by side read as knuckles and fingers.
     */
    static void solid(FireMesh.Sink sink, double a, double u, double r, double ha, double hu, double hr, double heat, double time, int seed) {
        for (int j = 0; j <= RINGS; j++) {
            for (int i = 0; i <= ROUND; i++) {
                int at = j * (ROUND + 1) + i;
                double na = LAT_COS[j];
                double nu = LAT_SIN[j] * COS[i];
                double nr = LAT_SIN[j] * SIN[i];
                at(a + na * ha, u + nu * hu, r + nr * hr, ONE, 0);
                V[at * 3] = ONE[0];
                V[at * 3 + 1] = ONE[1];
                V[at * 3 + 2] = ONE[2];
                double l = Math.max(1.0E-6, Math.sqrt(na * na + nu * nu + nr * nr));
                double wx = (F[3] * na + F[6] * nu + F[9] * nr) / l;
                double wy = (F[4] * na + F[7] * nu + F[10] * nr) / l;
                double wz = (F[5] * na + F[8] * nu + F[11] * nr) / l;
                double el = Math.max(1.0E-6, Math.sqrt(ONE[0] * ONE[0] + ONE[1] * ONE[1] + ONE[2] * ONE[2]));
                double facing = -(wx * ONE[0] + wy * ONE[1] + wz * ONE[2]) / el;
                N[at] = facing;
                // how near a corner of the block this is: 1 in the middle of a face, less toward its edges
                double most = Math.max(Math.abs(na), Math.max(Math.abs(nu), Math.abs(nr))) / l;
                double flicker = FireMesh.noise(na * 1.4 + a * 3.0 - time * 0.16, nu * 1.4 + u * 3.0, nr * 1.4 + r * 3.0, seed);
                K[at] = FireMesh.argb(1.0, burn(heat - 0.62 * (1.0 - most) * 1.7 - 0.2 * (1.0 - clamp(facing)) + 0.1 * wy + 0.12 * flicker));
            }
        }
        sheet(sink, ROUND, RINGS);
    }

    // ------------------------------------------------------------------------------------------------------ fire along a path

    private static final int MOST = 24;
    /** The path {@link #band} follows: up to {@link #MOST} points, and how wide the fire is at each. */
    static final double[] PATH = new double[MOST * 3];
    static final double[] BREADTH = new double[MOST];

    /** Fire drawn along {@link #PATH}'s first {@code n} points, {@link #BREADTH} across at each: red, orange, yellow and white-hot, one inside another. */
    static void band(FireMesh.Sink sink, int n, double alpha, double heat) {
        for (int k = 0; k < 4; k++) {
            double near = 1.0 - NEARER * k;
            int c = FireMesh.argb(alpha, FireMesh.mix(SPENT[k], FIRE[k], heat));
            for (int i = 0; i < n; i++) {
                int p = Math.max(0, i - 1) * 3;
                int q = Math.min(n - 1, i + 1) * 3;
                double tx = PATH[q] - PATH[p];
                double ty = PATH[q + 1] - PATH[p + 1];
                double tz = PATH[q + 2] - PATH[p + 2];
                double x = PATH[i * 3] * near;
                double y = PATH[i * 3 + 1] * near;
                double z = PATH[i * 3 + 2] * near;
                double sx = ty * z - tz * y;
                double sy = tz * x - tx * z;
                double sz = tx * y - ty * x;
                double sl = Math.sqrt(sx * sx + sy * sy + sz * sz);
                double w = sl < 1.0E-6 ? 0.0 : BREADTH[i] * 0.5 * WIDE[k] / sl;
                PB[0] = sx * w;
                PB[1] = sy * w;
                PB[2] = sz * w;
                if (i > 0) {
                    int o = (i - 1) * 3;
                    FireMesh.quad(sink, PATH[o] * near - PA[0], PATH[o + 1] * near - PA[1], PATH[o + 2] * near - PA[2], c, PATH[o] * near + PA[0], PATH[o + 1] * near + PA[1],
                        PATH[o + 2] * near + PA[2], c, x + PB[0], y + PB[1], z + PB[2], c, x - PB[0], y - PB[1], z - PB[2], c);
                }
                PA[0] = PB[0];
                PA[1] = PB[1];
                PA[2] = PB[2];
            }
        }
    }
}

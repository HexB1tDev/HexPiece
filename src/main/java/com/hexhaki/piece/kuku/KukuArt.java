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
package com.hexhaki.piece.kuku;

import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.matter.Matter;
import com.hexhaki.piece.mera.FlameArt;
import com.hexhaki.piece.suna.SandMatter;

/**
 * What the Kuku Kuku no Mi's cooking looks like: the flare a cook tosses a pan in ({@link #flambe}: the mod's own chunky fire), the steam off
 * hot food ({@link #steam}, {@link #billow}), and the great silver dome a feast is served under ({@link #dome} on its {@link #tray}): it
 * drops out of the air, stands shut while the steam builds up inside, and is blown open ({@link #serve}). The silver is opaque and lit as
 * polished metal is, by what its surface mirrors: the bright sky above, the dark line of the horizon, the ground below. Every place is
 * relative to the eye, ages are in ticks, sizes in blocks. Pure.
 */
public final class KukuArt {
    private KukuArt() {
    }

    /** Hot white steam. */
    public static final Matter STEAM = new Matter(0xA7AEB9, 0xBCC3CC, 0xCED4DB, 0xDDE2E7, 0xE9EDF0, 0xF2F5F7, 0xF9FBFC, 0xFEFEFF, 0xFFFFFF);
    /** Polished silver, from what it mirrors: its darkest line, the ground, the low sky, the sky, a light's glint. */
    private static final int LINE = 0x4B5566;
    private static final int LOW = 0x98A3B2;
    private static final int SILVER = 0xC6CFD9;
    private static final int SKY = 0xE9EFF5;
    private static final int GLINT = 0xFFFFFF;
    /** The brass of its knob and rim. */
    private static final int BRASS = 0xD9A441;
    private static final int BRASS_LIT = 0xFFE9A6;
    private static final int BRASS_LOW = 0x7C4F16;
    /** The light off well cooked food. */
    public static final int GOLD = 0xFFD66B;

    /** How wide the dome is (its half width), and how tall over that. */
    public static final double DOME = 1.25;
    private static final double TALL = 0.86;
    /** How long it takes to come down, how long it stands shut, and how long all that follows its opening lasts. */
    public static final int FALL = 7;
    public static final int SHUT = 11;
    public static final int OPEN = 30;
    /** From how high it comes down. */
    private static final double DROP = 6.5;
    public static final int FLAMBE_LIFE = 16;
    public static final int POP_LIFE = 14;

    private static final double TURN = Math.PI * 2.0;
    private static final double[] B = new double[6];

    static double clamp(double v) {
        return Matter.clamp(v);
    }

    static double smooth(double v) {
        return Matter.smooth(v);
    }

    static double ease(double v) {
        return Matter.ease(v);
    }

    static double r(int seed, int k) {
        return FireMesh.rand(seed, k);
    }

    // ------------------------------------------------------------------------------------------------------------ fire and steam

    /**
     * The flare of a cook's pan at ({@code x}, ...), {@code size} across: it leaps up white-hot, stands a moment as a ball of flame and goes out
     * in torn puffs that climb off it.
     */
    public static void flambe(FireMesh.Sink sink, double x, double y, double z, double size, double age, int seed) {
        if (age < 0.0 || age >= FLAMBE_LIFE) {
            return;
        }
        double u = age / FLAMBE_LIFE;
        if (age < 4.0) {
            double f = 1.0 - age / 4.0;
            FireMesh.shell(sink, x, y, z, size * (0.5 + 0.9 * (1.0 - f)), 0xFFF3C0, 0.55 * f, 0.0);
        }
        double up = ease(age / 5.0);
        int puffs = Matter.count(5, 3);
        for (int k = puffs - 1; k >= 0; k--) {
            double at = (double) k / puffs;
            double rise = size * (0.1 + 1.9 * at * up + 0.9 * u * at);
            double sway = size * 0.16 * at * Math.sin(age * 0.5 + 2.1 * k + seed);
            double w = size * (0.52 - 0.32 * at) * (0.5 + 0.5 * up) * (1.0 - 0.6 * u);
            FlameArt.ball(sink, x + sway, y + rise, z + size * 0.12 * at * Math.cos(1.7 * k + seed), w, 1.0 - 0.9 * u - 0.3 * at, (u - 0.5 + 0.25 * at) / 0.62, 1.0, age * 1.4 + k, seed + k * 7);
        }
        // sparks of fat out of it
        int n = Matter.count(7, 3);
        for (int k = 0; k < n; k++) {
            double a = TURN * (k + 0.7 * r(seed, k)) / n;
            double v = size * (0.09 + 0.07 * r(seed, k + 20));
            double vy = size * (0.2 + 0.14 * r(seed, k + 40));
            double fall = 0.018 * size;
            double q = Math.max(0.0, 1.0 - age / 13.0);
            FireMesh.streak(sink, x + Math.cos(a) * v * age, y + 0.2 * size + vy * age - fall * age * age, z + Math.sin(a) * v * age, Math.cos(a) * v, vy - 2.0 * fall * age,
                Math.sin(a) * v, 0.22 * size, 0.035 * size, 0xFFC04A, q);
        }
    }

    /** One puff of steam {@code r} round, {@code torn} (0 whole, 1 gone). */
    private static void puff(FireMesh.Sink sink, double x, double y, double z, double r, double torn, double alpha, double time, int seed) {
        if (alpha > 0.01 && r > 0.02 && torn < 1.0) {
            SandMatter.cloud(STEAM, sink, x, y, z, r, 0.95, 5.0, torn, alpha, time, seed);
        }
    }

    /** Steam curling up off hot food at ({@code x}, ...), {@code size} across, let go of at {@code strength} (0 to 1). */
    public static void steam(FireMesh.Sink sink, double x, double y, double z, double size, double strength, double time, int seed) {
        int n = Matter.count(4, 2);
        for (int k = 0; k < n; k++) {
            double t = time / 26.0 + (double) k / n + r(seed, k);
            double u = t - Math.floor(t);
            int s = seed + 31 * k + (int) Math.floor(t) * 7;
            double sway = size * 0.22 * u * Math.sin(5.0 * u + 6.0 * r(s, 1));
            puff(sink, x + sway + size * 0.2 * (r(s, 2) - 0.5), y + size * 1.7 * u, z + size * 0.2 * (r(s, 3) - 0.5), size * (0.13 + 0.2 * u), smooth((u - 0.3) / 0.7),
                0.8 * strength * smooth(u / 0.15), time * 0.5, s);
        }
    }

    /** Steam let out all at once at ({@code x}, ...): it rolls out {@code radius} all round and climbs, tearing as it goes. */
    public static void billow(FireMesh.Sink sink, double x, double y, double z, double radius, double age, double life, int seed) {
        double u = age / life;
        if (u < 0.0 || u >= 1.0) {
            return;
        }
        double out = ease(age / 9.0);
        int n = Matter.count(11, 6);
        for (int k = 0; k < n; k++) {
            double a = TURN * (k + 0.7 * r(seed, k)) / n;
            double d = radius * (0.2 + 0.75 * out * (0.75 + 0.4 * r(seed, k + 20)));
            double w = radius * (0.14 + 0.13 * out) * (0.75 + 0.5 * r(seed, k + 40));
            double lift = radius * (0.05 + 0.4 * u * r(seed, k + 60));
            puff(sink, x + Math.cos(a) * d, y + w * 0.5 + lift, z + Math.sin(a) * d, w, smooth((u - 0.12 - 0.16 * r(seed, k + 80)) / 0.7), 0.95, age * 0.6, seed + k);
        }
        for (int k = 0; k < 4; k++) {
            double h = radius * (0.25 + 0.3 * k) * ease(age / 14.0);
            double w = radius * (0.3 - 0.035 * k) * (0.5 + 0.5 * out) * (1.0 + 0.3 * u);
            puff(sink, x + radius * 0.1 * Math.sin(2.2 * k + seed), y + h, z + radius * 0.1 * Math.cos(1.7 * k + seed), w, smooth((u - 0.2 + 0.04 * k) / 0.6), 0.95, age * 0.6, seed + 50 + k);
        }
    }

    // ------------------------------------------------------------------------------------------------------------ silver

    /** Metal with the unit normal ({@code nx}, ...) at ({@code x}, ...) as the eye sees it: what the eye's line is thrown back to. */
    private static int silver(double x, double y, double z, double nx, double ny, double nz, boolean brass) {
        double l = Math.max(1.0E-6, Math.sqrt(x * x + y * y + z * z));
        double d = (x * nx + y * ny + z * nz) / l;
        double ry = y / l - 2.0 * d * ny;
        double rx = x / l - 2.0 * d * nx;
        double rz = z / l - 2.0 * d * nz;
        int low = brass ? BRASS_LOW : LOW;
        int line = brass ? BRASS_LOW : LINE;
        int mid = brass ? BRASS : SILVER;
        int high = brass ? BRASS_LIT : SKY;
        int c;
        if (ry < -0.12) {
            c = FireMesh.mix(line, low, smooth((-0.12 - ry) / 0.5));
        } else if (ry < 0.1) {
            c = FireMesh.mix(line, mid, smooth((ry + 0.12) / 0.22));
        } else {
            c = FireMesh.mix(mid, high, smooth((ry - 0.1) / 0.55));
        }
        // the sun in it
        double sun = rx * 0.45 + ry * 0.78 + rz * -0.43;
        c = FireMesh.mix(c, GLINT, smooth((sun - 0.86) / 0.1));
        // a little of the light it stands in, whichever way it is turned
        return FireMesh.mix(c, brass ? 0xFFFFFF : SKY, 0.12 * Math.max(0.0, ny));
    }

    private static final int COLS = 30;
    private static final int ROWS = 11;
    private static final double[] P = new double[(ROWS + 1) * (COLS + 1) * 3];
    private static final double[] N = new double[(ROWS + 1) * (COLS + 1) * 3];
    private static final int[] C = new int[(ROWS + 1) * (COLS + 1)];

    /**
     * A surface turned about the axis {@code b} ({@link FireMesh#basis}: across, up) through ({@code ox}, ...): {@code line} its profile, (out,
     * up) and the normal's (out, up) by turns, from the bottom row to the top.
     */
    private static void turned(FireMesh.Sink sink, double ox, double oy, double oz, double[][] b, double[] line, int cols, boolean brass, boolean inside, double alpha) {
        int rows = line.length / 4 - 1;
        int w = cols + 1;
        for (int j = 0; j <= rows; j++) {
            for (int i = 0; i <= cols; i++) {
                double a = TURN * i / cols;
                double ca = Math.cos(a);
                double sa = Math.sin(a);
                int at = (j * w + i) * 3;
                for (int k = 0; k < 3; k++) {
                    double side = b[0][k] * ca + b[1][k] * sa;
                    P[at + k] = (k == 0 ? ox : k == 1 ? oy : oz) + side * line[j * 4] + b[2][k] * line[j * 4 + 1];
                    N[at + k] = side * line[j * 4 + 2] + b[2][k] * line[j * 4 + 3];
                }
                double facing = P[at] * N[at] + P[at + 1] * N[at + 1] + P[at + 2] * N[at + 2];
                boolean back = facing > 0.0;
                int rgb = back && inside ? FireMesh.mix(0x3A4252, 0x8792A2, clamp(0.5 - 0.5 * N[at + 1]))
                    : silver(P[at], P[at + 1], P[at + 2], N[at], N[at + 1], N[at + 2], brass);
                C[j * w + i] = FireMesh.argb(alpha, rgb);
            }
        }
        for (int j = 0; j < rows; j++) {
            for (int i = 0; i < cols; i++) {
                int a = j * w + i;
                int c = a + 1;
                int d = a + w;
                int e = d + 1;
                double facing = P[a * 3] * N[a * 3] + P[a * 3 + 1] * N[a * 3 + 1] + P[a * 3 + 2] * N[a * 3 + 2];
                double other = P[e * 3] * N[e * 3] + P[e * 3 + 1] * N[e * 3 + 1] + P[e * 3 + 2] * N[e * 3 + 2];
                if (!inside && facing > 0.0 && other > 0.0) {
                    continue; // the far side of a closed body
                }
                FireMesh.quad(sink, P[a * 3], P[a * 3 + 1], P[a * 3 + 2], C[a], P[c * 3], P[c * 3 + 1], P[c * 3 + 2], C[c], P[e * 3], P[e * 3 + 1], P[e * 3 + 2], C[e], P[d * 3],
                    P[d * 3 + 1], P[d * 3 + 2], C[d]);
            }
        }
    }

    /** The frame of something stood up along ({@code ux}, ...) (unit): across, along, up. */
    private static double[][] frame(double ux, double uy, double uz) {
        FireMesh.basis(ux, uy, uz, B);
        return new double[][] {{B[0], B[1], B[2]}, {B[3], B[4], B[5]}, {ux, uy, uz}};
    }

    /** {@code rows} + 1 rows of a dome {@code radius} wide and {@code tall} high standing at {@code from}, for {@link #turned}. */
    private static double[] bell(double radius, double tall, double from, int rows) {
        double[] line = new double[(rows + 1) * 4];
        for (int j = 0; j <= rows; j++) {
            double e = Math.PI * 0.5 * j / rows;
            double out = Math.cos(e);
            double up = Math.sin(e);
            // straight sides, a round shoulder, a crown a little flat
            double o = Math.pow(out, 0.78);
            line[j * 4] = radius * o;
            line[j * 4 + 1] = from + tall * up;
            double nx = out / radius;
            double ny = up / tall;
            double nl = Math.sqrt(nx * nx + ny * ny);
            line[j * 4 + 2] = nx / nl;
            line[j * 4 + 3] = ny / nl;
        }
        return line;
    }

    /** The dome, its rim's middle at ({@code x}, ...), standing along ({@code ux}, ...) (unit), {@code size} its half width. */
    public static void dome(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double size, double alpha) {
        if (alpha < 0.01 || size < 0.02) {
            return;
        }
        double[][] b = frame(ux, uy, uz);
        int cols = Math.max(16, (int) (COLS * Math.min(1.0, 0.5 + 0.5 * FireMesh.quality)));
        double tall = size * TALL;
        turned(sink, x, y, z, b, bell(size, tall, 0.06 * size, 9), cols, false, true, alpha);
        // the brass band round its foot: a rolled edge
        double w = 0.055 * size;
        double[] band = new double[5 * 4];
        for (int j = 0; j < 5; j++) {
            double e = -Math.PI * 0.5 + Math.PI * j / 4.0;
            band[j * 4] = size * 1.01 + w * Math.cos(e);
            band[j * 4 + 1] = 0.06 * size + w * Math.sin(e);
            band[j * 4 + 2] = Math.cos(e);
            band[j * 4 + 3] = Math.sin(e);
        }
        turned(sink, x, y, z, b, band, cols, true, false, alpha);
        // its knob on a short neck
        double top = 0.06 * size + tall;
        turned(sink, x, y, z, b, new double[] {0.1 * size, top - 0.03 * size, 0.8, 0.6, 0.045 * size, top + 0.05 * size, 1.0, 0.0}, 10, true, false, alpha);
        double k = 0.105 * size;
        double[] ball = new double[6 * 4];
        for (int j = 0; j < 6; j++) {
            double e = -Math.PI * 0.4 + Math.PI * 0.9 * j / 5.0;
            ball[j * 4] = k * Math.cos(e);
            ball[j * 4 + 1] = top + 0.05 * size + k * (1.0 + Math.sin(e));
            ball[j * 4 + 2] = Math.cos(e);
            ball[j * 4 + 3] = Math.sin(e);
        }
        turned(sink, x, y, z, b, ball, 12, true, false, alpha);
    }

    /** The tray's profile: a raised lip, a chased line inside it and another round its middle. */
    private static double[] tray(double size) {
        double[][] rows = {{1.12, 0.075, -0.5, 0.87}, {1.0, 0.03, -0.55, 0.83}, {0.97, 0.026, 0.0, 1.0}, {0.9, 0.026, 0.0, 1.0}, {0.885, 0.022, 0.75, 0.66}, {0.87, 0.026, -0.75, 0.66},
            {0.85, 0.026, 0.0, 1.0}, {0.42, 0.026, 0.0, 1.0}, {0.405, 0.022, 0.75, 0.66}, {0.39, 0.026, -0.75, 0.66}, {0.37, 0.026, 0.0, 1.0}, {0.0, 0.026, 0.0, 1.0}};
        double[] line = new double[rows.length * 4];
        for (int j = 0; j < rows.length; j++) {
            line[j * 4] = rows[j][0] * size;
            line[j * 4 + 1] = rows[j][1];
            line[j * 4 + 2] = rows[j][2];
            line[j * 4 + 3] = rows[j][3];
        }
        return line;
    }

    /** The tray it stands on: a flat silver dish with a rolled brass edge, {@code size} its half width. */
    public static void tray(FireMesh.Sink sink, double x, double y, double z, double size, double alpha) {
        if (alpha < 0.01 || size < 0.02) {
            return;
        }
        double[][] b = frame(0.0, 1.0, 0.0);
        int cols = Math.max(16, (int) (COLS * Math.min(1.0, 0.5 + 0.5 * FireMesh.quality)));
        turned(sink, x, y, z, b, tray(size), cols, false, true, alpha);
        double w = 0.035 * size;
        double[] band = new double[5 * 4];
        for (int j = 0; j < 5; j++) {
            double e = -Math.PI * 0.5 + Math.PI * j / 4.0;
            band[j * 4] = size * 1.12 + w * Math.cos(e);
            band[j * 4 + 1] = 0.07 + w * Math.sin(e);
            band[j * 4 + 2] = Math.cos(e);
            band[j * 4 + 3] = Math.sin(e);
        }
        turned(sink, x, y, z, b, band, cols, true, false, alpha);
    }

    // ------------------------------------------------------------------------------------------------------------ the feast

    /** How long the whole of a feast's serving lasts. */
    public static int serving() {
        return FALL + SHUT + OPEN;
    }

    /** How high over its tray the dome still is {@code age} ticks into its fall. */
    static double height(double age) {
        double u = clamp(age / FALL);
        return DROP * (1.0 - u * u);
    }

    /**
     * A feast served at ({@code x}, ...): the dome drops out of the air onto its tray, jumps on the steam under
     * it harder and harder, and is blown off in one great burst of it; it turns over once in the air and is gone in a glint, and the light of the
     * food stands over the tray while that sinks away. {@code cx}, {@code cz}: which way it is blown (unit).
     */
    public static void serve(FireMesh.Sink sink, double x, double y, double z, double cx, double cz, double age, int seed) {
        if (age < 0.0 || age >= serving()) {
            return;
        }
        double open = age - FALL - SHUT;
        double shown = smooth(age / 3.0) * (1.0 - smooth((open - 20.0) / 8.0));
        tray(sink, x, y, z, DOME * (0.55 + 0.45 * ease(age / FALL)) * (1.0 - 0.4 * smooth((open - 20.0) / 8.0)), shown);
        if (open < 0.0) {
            double land = age - FALL;
            double up = 0.05 + height(age);
            double lean = 0.0;
            if (land >= 0.0) {
                // it rattles on its tray, each jump higher than the last, steam squeezed out all round its foot
                double p = clamp(land / SHUT);
                double beat = Math.abs(Math.sin(land * 1.25));
                up += 0.13 * p * beat;
                lean = 0.09 * p * Math.sin(land * 0.85 + 0.6);
                foot(sink, x, y + 0.08, z, 0.35 + 0.65 * p, land, seed);
            }
            double nl = Math.sqrt(1.0 + lean * lean);
            dome(sink, x, y + up, z, lean * cz / nl, 1.0 / nl, -lean * cx / nl, DOME, smooth(age / 2.0));
            if (land >= 0.0 && land < 8.0) {
                double f = land / 8.0;
                FireMesh.ring(sink, x, y + 0.12, z, 0, 1, 0, DOME * (1.15 + 1.3 * ease(f)), 0.24 * (1.0 - f) + 0.03, 0.05, 0xFFFFFF, 0.55 * (1.0 - f));
            }
            return;
        }
        double u = open / OPEN;
        // the light of it
        if (open < 5.0) {
            double f = 1.0 - open / 5.0;
            FireMesh.shell(sink, x, y + 0.7, z, DOME * (0.8 + 1.5 * (1.0 - f)), 0xFFF6DC, 0.85 * f, 0.15 * f);
        }
        if (open < 8.0) {
            double f = open / 8.0;
            FireMesh.shell(sink, x, y + 0.6, z, DOME * (1.0 + 2.1 * ease(f)), 0xFFFFFF, 0.02, 0.45 * (1.0 - f));
            FireMesh.ring(sink, x, y + 0.15, z, 0, 1, 0, DOME * (1.1 + 2.4 * ease(f)), 0.4 * (1.0 - f) + 0.04, 0.1, GOLD, 0.7 * (1.0 - f));
        }
        billow(sink, x, y + 0.1, z, DOME * 2.1, open, 22.0, seed + 11);
        double glow = (1.0 - smooth((open - 12.0) / 14.0)) * smooth(open / 3.0);
        FireMesh.shell(sink, x, y + 0.35, z, DOME * 0.95, GOLD, 0.26 * glow, 0.0);
        steam(sink, x, y + 0.3, z, DOME * 0.8, glow, age, seed + 23);
        glints(sink, x, y + 0.35, z, DOME, open, 26.0, seed + 5);
        // the dome over and over through the air
        double t = open;
        if (t < 15.0) {
            double gone = smooth((t - 9.0) / 6.0);
            double turn = -0.16 * t;
            double way = 0.12 * t;
            double h = 0.1 + 0.62 * t - 0.022 * t * t;
            double s = Math.sin(turn);
            dome(sink, x + cx * way, y + h, z + cz * way, -cx * s, Math.cos(turn), -cz * s, DOME * (1.0 - gone), 1.0);
            if (gone > 0.0 && gone < 1.0) {
                star(sink, x + cx * way, y + h + 0.4, z + cz * way, 1.1 * Math.sin(Math.PI * gone), 0xFFFFFF, 1.0);
            }
        }
    }

    /** Steam squeezed out from under the dome all round, in short hard jets. */
    private static void foot(FireMesh.Sink sink, double x, double y, double z, double hard, double age, int seed) {
        int n = Matter.count(16, 9);
        for (int k = 0; k < n; k++) {
            double t = age / 8.0 + r(seed, k);
            double u = t - Math.floor(t);
            double a = TURN * (k + 0.5 * r(seed + (int) Math.floor(t), k)) / n;
            double w = DOME * (0.12 + 0.14 * u) * (0.55 + 0.6 * hard);
            double d = DOME * (1.0 + 0.42 * hard * ease(u)) + w * 0.4;
            puff(sink, x + Math.cos(a) * d, y + w * 0.35 + 0.25 * u * u * hard, z + Math.sin(a) * d, w, smooth((u - 0.15) / 0.8), 0.92 * smooth(age / 2.0), age * 0.8, seed + 9 * k);
        }
    }

    /** A four-pointed star of light facing the eye. */
    public static void star(FireMesh.Sink sink, double x, double y, double z, double size, int rgb, double alpha) {
        double l = Math.sqrt(x * x + y * y + z * z);
        if (l < 1.0E-6 || size < 0.01 || alpha < 0.01) {
            return;
        }
        FireMesh.basis(x / l, y / l, z / l, B);
        double ax = B[0];
        double ay = B[1];
        double az = B[2];
        double bx = B[3];
        double by = B[4];
        double bz = B[5];
        int tip = FireMesh.argb(0.0, rgb);
        int mid = FireMesh.argb(alpha, FireMesh.mix(rgb, 0xFFFFFF, 0.7));
        double t = size * 0.12;
        FireMesh.quad(sink, x + ax * size, y + ay * size, z + az * size, tip, x + bx * t, y + by * t, z + bz * t, mid, x - ax * size, y - ay * size, z - az * size, tip, x - bx * t,
            y - by * t, z - bz * t, mid);
        FireMesh.quad(sink, x + bx * size, y + by * size, z + bz * size, tip, x + ax * t, y + ay * t, z + az * t, mid, x - bx * size, y - by * size, z - bz * size, tip, x - ax * t,
            y - ay * t, z - az * t, mid);
    }

    /** Glints of gold twinkling over something {@code size} wide while it is fresh. */
    public static void glints(FireMesh.Sink sink, double x, double y, double z, double size, double age, double life, int seed) {
        double left = 1.0 - smooth((age / life - 0.6) / 0.4);
        int n = Matter.count(8, 4);
        for (int k = 0; k < n; k++) {
            double beat = Math.max(0.0, Math.sin(age * 0.42 + TURN * r(seed, k)));
            double a = TURN * r(seed, k + 20);
            double d = size * (0.25 + 0.75 * r(seed, k + 40));
            star(sink, x + Math.cos(a) * d, y + size * (0.1 + 0.9 * r(seed, k + 60)) + 0.012 * age, z + Math.sin(a) * d, 0.2 * size * beat * beat * beat, GOLD, left);
        }
    }

    // ------------------------------------------------------------------------------------------------------------ small things

    /** Something turned to food at ({@code x}, ...), {@code size} across: a blink of light, a ring of steam off it, glints. */
    public static void pop(FireMesh.Sink sink, double x, double y, double z, double size, double age, int seed) {
        if (age < 0.0 || age >= POP_LIFE) {
            return;
        }
        double u = age / POP_LIFE;
        if (age < 4.0) {
            double f = 1.0 - age / 4.0;
            FireMesh.shell(sink, x, y, z, size * (0.35 + 0.7 * (1.0 - f)), 0xFFF3D0, 0.8 * f, 0.1 * f);
        }
        int n = Matter.count(7, 4);
        for (int k = 0; k < n; k++) {
            double a = TURN * (k + 0.5 * r(seed, k)) / n;
            double d = size * (0.2 + 0.75 * ease(u * 1.4));
            puff(sink, x + Math.cos(a) * d, y + size * (0.35 * u + 0.25 * (r(seed, k + 9) - 0.5)), z + Math.sin(a) * d, size * (0.16 + 0.12 * u), smooth((u - 0.1) / 0.8), 0.95, age,
                seed + 5 * k);
        }
        glints(sink, x, y - 0.2 * size, z, size * 0.9, age, POP_LIFE, seed + 2);
    }

    /** Crumbs knocked off a dish by a bite at ({@code x}, ...), falling: {@code rgb} the dish's own colour. */
    public static void crumbs(FireMesh.Sink sink, double x, double y, double z, double dx, double dz, double age, int rgb, int seed) {
        if (age < 0.0 || age >= 12.0) {
            return;
        }
        double left = 1.0 - smooth((age - 7.0) / 5.0);
        int n = Matter.count(7, 4);
        for (int k = 0; k < n; k++) {
            double a = TURN * r(seed, k);
            double v = 0.02 + 0.035 * r(seed, k + 10);
            double vx = Math.cos(a) * v + dx * 0.03;
            double vz = Math.sin(a) * v + dz * 0.03;
            double vy = 0.03 + 0.06 * r(seed, k + 20);
            FireMesh.shard(sink, x + vx * age, y + vy * age - 0.016 * age * age, z + vz * age, 0.028 + 0.025 * r(seed, k + 30), age * 0.4 + k, seed + k,
                FireMesh.mix(rgb, k % 2 == 0 ? 0xFFE9B8 : 0x7A4A20, 0.25), left);
        }
    }

    /**
     * The empty hand's flare swept across in front, from ({@code x}, ...) along ({@code lx}, ...) (unit), {@code reach} blocks: {@code n} bursts of
     * a cook's fire flung out one after the other from the left round to the right, each a head of flame with torn puffs behind it that burn
     * out in the air. {@code age} ticks since the first of them.
     */
    public static void sweep(FireMesh.Sink sink, double x, double y, double z, double lx, double ly, double lz, double reach, int n, double age, int seed) {
        double rl = Math.sqrt(lx * lx + lz * lz);
        double rx = rl < 1.0E-6 ? -1.0 : -lz / rl;
        double rz = rl < 1.0E-6 ? 0.0 : lx / rl;
        for (int i = 0; i < n; i++) {
            double t = age - 0.7 * i;
            if (t < 0.0 || t >= FLAMBE_LIFE) {
                continue;
            }
            double u = t / FLAMBE_LIFE;
            double a = -1.05 + 2.1 * i / Math.max(1, n - 1);
            double c = Math.cos(a);
            double s = Math.sin(a);
            double dx = lx * c + rx * s;
            double dy = ly * c + 0.1 * (r(seed, i) - 0.3);
            double dz = lz * c + rz * s;
            double out = reach * (0.16 + 0.84 * ease(t / 11.0));
            int puffs = Matter.count(4, 2);
            for (int k = 0; k < puffs; k++) {
                double back = out * (1.0 - 0.21 * k);
                double w = (0.17 + 0.17 * ease(t / 8.0)) * (1.0 - 0.17 * k) * (1.0 - 0.45 * u) * (0.8 + 0.4 * r(seed, 40 + 5 * i + k));
                double lift = 0.5 * u * (1.0 + 0.3 * k) + 0.22 * (r(seed, 70 + 5 * i + k) - 0.5);
                FireMesh.puff(sink, x + dx * back, y + dy * back + lift, z + dz * back, w, dx, dy + 0.25, dz, 0.9, 0.8, 0.88 - 0.6 * u - 0.08 * k, 0.45, true,
                    1.0 - smooth((u - 0.42 + 0.1 * k) / 0.55), age * 1.4 + k, seed + 17 * i + k);
            }
            if (t < 3.0 && i % 2 == 0) {
                FireMesh.shell(sink, x + dx * out, y + dy * out, z + dz * out, 0.7, 0xFFF0B8, 0.35 * (1.0 - t / 3.0), 0.0);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------------ a meal in the hand

    /** How close to the mouth a meal is {@code age} ticks in (1 at each of its {@code bites}). */
    public static double bitten(double age, int[] bites) {
        double near = 0.0;
        for (int b : bites) {
            near = Math.max(near, 1.0 - smooth(Math.abs(age - b) / 2.6));
        }
        return near;
    }

    /** How far below the hand's place it still is as it is brought up (1 to 0). */
    public static double lifted(double age) {
        return 1.0 - smooth(age / 4.0);
    }

    /** How much of a dish is left (its size, 0 to 1): it grows out of the flare, loses a part at each bite, and the last one takes the rest. */
    public static double left(double age, int[] bites) {
        double there = ease((age - 1.0) / 3.0);
        for (int k = 0; k < bites.length; k++) {
            if (age >= bites[k]) {
                there = k == bites.length - 1 ? 0.0 : 1.0 - 0.24 * (k + 1);
            }
        }
        return there;
    }

    // ------------------------------------------------------------------------------------------------------------ a dish on its way

    /** How long a dish takes from the pan to whoever cooked it. */
    public static final int HOME = 17;

    /**
     * Where dish {@code k} of {@code n} is {@code age} ticks after it leapt out of the pan at ({@code from}), on its way home to ({@code to}):
     * up in a fan first, hanging a moment, then drawn in. Into {@code out}: its place, and its size (0 to 1) fourth.
     */
    public static void dish(double[] from, double[] to, double rightX, double rightZ, int k, int n, double age, double[] out) {
        double u = clamp(age / HOME);
        double fan = n <= 1 ? 0.0 : (k - (n - 1) * 0.5) * 0.55;
        double up = 1.25 - 0.14 * Math.abs(k - (n - 1) * 0.5) * 2.0;
        double leap = ease(age / 8.0);
        double home = smooth((age - 9.0) / (HOME - 9.0));
        double hx = from[0] + rightX * fan * leap;
        double hy = from[1] + up * leap;
        double hz = from[2] + rightZ * fan * leap;
        out[0] = hx + (to[0] - hx) * home;
        out[1] = hy + (to[1] - hy) * home;
        out[2] = hz + (to[2] - hz) * home;
        out[3] = ease(age / 4.0) * (1.0 - smooth((u - 0.86) / 0.14));
    }
}

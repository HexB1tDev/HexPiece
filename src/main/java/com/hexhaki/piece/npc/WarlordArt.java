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
package com.hexhaki.piece.npc;

import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.ironfist.IronArt;

/**
 * What the warlords' blows leave in the air, pure (dragon/FireMesh's shapes; client/npc/WarlordFx plays it, tools/preview/WarlordShots
 * renders it): all of it light, shocked air, dust and torn-up rock in the lord's own colour. Places are from the eye, ages in ticks.
 */
public final class WarlordArt {
    public static final double SLAM_LIFE = 20.0;
    public static final double GUST_LIFE = 16.0;
    public static final double WHIRL_AFTER = 7.0;
    public static final double PRESS_AFTER = 8.0;
    /** How long before it lands a meteor is seen. */
    public static final double FALLS = WarlordRules.FALL;
    private static final int WHITE = 0xFFFFFF;
    /** Rock glowing with its own fall. */
    private static final int[] HOT = {0x4B3A22, 0x7A5A2A, 0x9A6A28, 0x5F4726};
    private static final double[] SPOT = new double[4];

    private WarlordArt() {
    }

    static double out(double t) {
        double u = Math.max(0.0, Math.min(1.0, t));
        return 1.0 - (1.0 - u) * (1.0 - u) * (1.0 - u);
    }

    static double gone(double age, double life) {
        double u = Math.max(0.0, Math.min(1.0, age / life));
        return (1.0 - u) * (1.0 - u);
    }

    /** A colour between {@code rgb} and white. */
    static int pale(int rgb, double white) {
        return FireMesh.mix(rgb, WHITE, white) & 0xFFFFFF;
    }

    /**
     * A weapon come down at (x, y, z) on the ground: a flash, two rings of shock opening through the air, a wall of dust rolling off and
     * the ground's own rock thrown up, {@code radius} blocks round.
     */
    public static void slam(FireMesh.Sink sink, double x, double y, double z, double radius, int glow, double age, int seed) {
        if (age < 0.0 || age > SLAM_LIFE) {
            return;
        }
        double t = out(age / 8.0);
        double r = radius * (0.2 + 0.95 * t);
        if (age < 7.0) {
            double f = gone(age, 7.0);
            FireMesh.shell(sink, x, y, z, radius * (0.3 + 0.35 * out(age / 5.0)), WHITE, 0.85 * f, 0.3 * f);
            FireMesh.shell(sink, x, y, z, radius * (0.5 + 0.5 * out(age / 5.0)), glow, 0.18 * f, 0.75 * f);
        }
        // the shock: a curtain of light standing up off the ground as it runs out, a white lip along its foot
        double w = Math.max(0.0, 1.0 - Math.pow(age / 13.0, 1.6));
        curtain(sink, x, y, z, r, radius * (0.16 + 0.3 * Math.sin(Math.PI * Math.min(1.0, age / 11.0))), glow, 0.85 * w, seed);
        FireMesh.ring(sink, x, y + 0.25, z, 0, 1, 0, r, radius * 0.14, 0.2, pale(glow, 0.8), 0.95 * w);
        FireMesh.ring(sink, x, y + radius * 0.4, z, 0, 1, 0, r * 0.62, radius * 0.2, radius * 0.12, pale(glow, 0.4), 0.5 * gone(age, 9.0));
        // sparks of it flung up and out
        for (int k = 0; k < 34; k++) {
            double a = 2 * Math.PI * FireMesh.rand(seed, k);
            double up = 0.25 + 1.1 * FireMesh.rand(seed, k + 40);
            double go = radius * (0.35 + 1.0 * FireMesh.rand(seed, k + 80)) * out(age / 9.0);
            double n = Math.sqrt(1.0 + up * up);
            double fall = 0.012 * age * age;
            FireMesh.streak(sink, x + Math.cos(a) * go / n, y + 0.2 + Math.max(0.0, go * up / n - fall), z + Math.sin(a) * go / n, Math.cos(a), up - 0.05 * age, Math.sin(a),
                radius * (0.1 + 0.16 * FireMesh.rand(seed, k + 120)), radius * 0.014, k % 3 == 0 ? WHITE : glow, gone(age, 13.0));
        }
        dust(sink, x, y, z, r, radius, age, seed);
        int chunks = (int) Math.min(22, 9 + radius * 1.6);
        double fade = age < 14.0 ? 1.0 : 1.0 - (age - 14.0) / (SLAM_LIFE - 14.0);
        for (int k = 0; k < chunks; k++) {
            IronArt.thrown(k, seed, radius * 1.7, 0.42 + radius * 0.045, age, SPOT);
            IronArt.chunk(sink, x + SPOT[0], y + 0.2 + Math.max(0.0, SPOT[1]), z + SPOT[2], radius * (0.045 + 0.07 * FireMesh.rand(seed, k + 300)), SPOT[3],
                seed + k, fade);
        }
    }

    /** A curtain of light round (x, y, z), {@code high} tall, torn along its top, strong at its foot and clear above, leaning out as it stands. */
    private static void curtain(FireMesh.Sink sink, double x, double y, double z, double radius, double high, int glow, double alpha, int seed) {
        if (alpha < 0.02) {
            return;
        }
        int n = 30;
        int foot = FireMesh.argb(alpha, pale(glow, 0.45));
        int top = FireMesh.argb(0.0, glow);
        for (int i = 0; i < n; i++) {
            double a = 2 * Math.PI * i / n;
            double b = 2 * Math.PI * (i + 1) / n;
            double ha = high * (0.45 + 0.75 * FireMesh.rand(seed, 500 + i));
            double hb = high * (0.45 + 0.75 * FireMesh.rand(seed, 500 + (i + 1) % n));
            double ra = radius + ha * 0.35;
            double rb = radius + hb * 0.35;
            FireMesh.quad(sink, x + Math.cos(a) * radius, y, z + Math.sin(a) * radius, foot, x + Math.cos(b) * radius, y, z + Math.sin(b) * radius, foot,
                x + Math.cos(b) * rb, y + hb, z + Math.sin(b) * rb, top, x + Math.cos(a) * ra, y + ha, z + Math.sin(a) * ra, top);
        }
    }

    /** The dust the shock drives before it: small soft clouds, rising and thinning. */
    private static void dust(FireMesh.Sink sink, double x, double y, double z, double r, double radius, double age, int seed) {
        double alpha = 0.7 * Math.min(1.0, age / 2.5);
        double left = Math.sqrt(Math.max(0.0, 1.0 - age / SLAM_LIFE));
        if (alpha < 0.03 || x * x + y * y + z * z > 70.0 * 70.0) {
            return;
        }
        int n = (int) Math.max(9, Math.min(18, radius * 2.0));
        double fine = FireMesh.quality;
        FireMesh.quality = fine * 0.15; // many and small: a coarse ball each is enough
        for (int k = 0; k < n; k++) {
            double a = 2 * Math.PI * (k + FireMesh.rand(seed, k + 700)) / n;
            double d = r * (0.72 + 0.2 * FireMesh.rand(seed, k + 720));
            double size = radius * (0.07 + 0.06 * FireMesh.rand(seed, k + 740)) * (0.8 + age * 0.05) * left;
            FireMesh.cloud(sink, x + Math.cos(a) * d, y + size * 0.7 + age * 0.02 * radius * FireMesh.rand(seed, k + 760), z + Math.sin(a) * d, size, 0.35, 0xD8CDBE, 0xB5A794,
                0x8A7C6B, alpha, age * 0.15, seed + k);
        }
        FireMesh.quality = fine;
    }

    /**
     * He turns about himself at (x, y, z) (his waist): blades of light sweeping round with his weapon, {@code turn} (0..1) of the turn done,
     * {@code facing} the way he set out (radians); then a ring of shocked air as it opens out, {@code after} ticks past the turn.
     */
    public static void whirl(FireMesh.Sink sink, double x, double y, double z, double radius, int glow, double turn, double after, double facing,
                             int seed) {
        double t = Math.max(0.0, Math.min(1.0, turn));
        double left = after <= 0.0 ? 1.0 : gone(after, WHIRL_AFTER);
        double head = facing - t * Math.PI * 2.2;
        for (int k = 0; k < 4; k++) {
            double back = k * 0.22;
            double high = (k - 1.2) * radius * 0.075;
            double tilt = 0.1 * (k - 1.5);
            double n = Math.sqrt(1.0 + tilt * tilt);
            double sweep = Math.min(Math.PI * 1.5, 0.5 + t * Math.PI * 1.7);
            FireMesh.arc(sink, x, y + high, z, tilt / n, 1.0 / n, 0.0, radius * (0.98 - 0.11 * k) * (1.0 + 0.05 * after), radius * (0.34 - 0.05 * k), head + back,
                sweep, 0.0, k == 0 ? pale(glow, 0.8) : k == 1 ? pale(glow, 0.35) : glow, (0.95 - 0.13 * k) * left);
        }
        for (int k = 0; k < 22; k++) {
            double a = head + 0.2 + FireMesh.rand(seed, k) * 2.4;
            double r = radius * (0.72 + 0.36 * FireMesh.rand(seed, k + 30)) * (1.0 + 0.06 * after);
            double h = (FireMesh.rand(seed, k + 60) - 0.4) * radius * 0.4;
            FireMesh.streak(sink, x + Math.cos(a) * r, y + h, z - Math.sin(a) * r, Math.sin(a), 0.1, Math.cos(a), radius * 0.32, radius * 0.018, glow, 0.8 * left);
        }
        double o = t + after * 0.12;
        FireMesh.ring(sink, x, y, z, 0, 1, 0, radius * (0.4 + 0.75 * out(o)), radius * 0.28, radius * 0.05, pale(glow, 0.7), 0.4 * left * Math.min(1.0, t * 3.0));
    }

    /**
     * A wall of force let go at (x, y, z) along (ux, uy, uz) (unit), {@code far} blocks: crescents and rings of shocked air one behind the
     * other, opening as they go, the air drawn out in streaks between them.
     */
    public static void gust(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double far, int glow, double age, int seed) {
        if (age < 0.0 || age > GUST_LIFE) {
            return;
        }
        if (age < 5.0) {
            double f = gone(age, 5.0);
            FireMesh.shell(sink, x + ux * 0.8, y + uy * 0.8, z + uz * 0.8, 0.6 + 0.5 * age, WHITE, 0.6 * f, 0.4 * f);
        }
        for (int k = 0; k < 5; k++) {
            double a = age - k * 1.3;
            if (a < 0.0) {
                continue;
            }
            double go = out(a / 10.0);
            double d = 0.8 + (far - 0.8) * go;
            double open = 1.1 + 0.16 * d + 0.3 * k;
            double fade = Math.sqrt(gone(a, 13.0));
            FireMesh.ring(sink, x + ux * d, y + uy * d, z + uz * d, ux, uy, uz, open, open * 0.55, open * 0.5, k == 0 ? WHITE : pale(glow, 0.45), 0.95 * fade);
            FireMesh.ring(sink, x + ux * (d - 0.5), y + uy * (d - 0.5), z + uz * (d - 0.5), ux, uy, uz, open * 0.62, open * 0.34, open * 0.35, glow, 0.75 * fade);
        }
        FireMesh.basis(ux, uy, uz, BASIS);
        for (int k = 0; k < 40; k++) {
            double a = 2 * Math.PI * FireMesh.rand(seed, k);
            double go = out((age - 2.0 * FireMesh.rand(seed, k + 40)) / 9.0);
            if (go <= 0.0) {
                continue;
            }
            double d = far * go * (0.55 + 0.45 * FireMesh.rand(seed, k + 80));
            double r = (0.35 + 0.9 * FireMesh.rand(seed, k + 120)) * (1.0 + 0.13 * d);
            double ox = BASIS[0] * Math.cos(a) + BASIS[3] * Math.sin(a);
            double oy = BASIS[1] * Math.cos(a) + BASIS[4] * Math.sin(a);
            double oz = BASIS[2] * Math.cos(a) + BASIS[5] * Math.sin(a);
            FireMesh.streak(sink, x + ux * d + ox * r, y + uy * d + oy * r, z + uz * d + oz * r, ux + ox * 0.13, uy + oy * 0.13, uz + oz * 0.13,
                2.2 + far * 0.08, 0.06, k % 3 == 0 ? WHITE : glow, 0.85 * gone(age, GUST_LIFE));
        }
    }

    private static final double[] BASIS = new double[6];

    /**
     * The sky pressing down on the ground at (x, y, z): a dome of light {@code radius} round, rings coming down inside it one after another
     * and thin shafts falling, {@code age} of {@code ticks} in.
     */
    public static void press(FireMesh.Sink sink, double x, double y, double z, double radius, int glow, double age, double ticks, int seed) {
        double left = age <= ticks ? Math.min(1.0, age / 4.0) : gone(age - ticks, PRESS_AFTER);
        if (left < 0.02 || age < 0.0) {
            return;
        }
        double beat = 0.5 + 0.5 * Math.cos(age / WarlordRules.PRESSES * 2.0 * Math.PI);
        double r = radius * (0.35 + 0.65 * out(age / 5.0));
        double tall = Math.min(9.0, radius * 1.05);
        FireMesh.shell(sink, x, y, z, r, glow, 0.03 * left, (0.3 + 0.12 * beat) * left);
        FireMesh.ring(sink, x, y + 0.25, z, 0, 1, 0, r, radius * 0.09, 0.25, pale(glow, 0.5), (0.65 + 0.3 * beat) * left);
        for (int k = 0; k < 4; k++) {
            double t = (age / (WarlordRules.PRESSES * 2.0) + k / 4.0) % 1.0;
            double down = t * t;
            double h = tall * (1.0 - down);
            double wide = r * Math.sqrt(Math.max(0.05, 1.0 - h * h / (radius * radius * 1.21))) * 0.9;
            FireMesh.ring(sink, x, y + 0.2 + h, z, 0, -1, 0, wide, radius * 0.1, radius * 0.07, k % 2 == 0 ? pale(glow, 0.6) : glow, 0.6 * Math.sin(Math.PI * t) * left);
        }
        for (int k = 0; k < 24; k++) {
            double a = 2 * Math.PI * FireMesh.rand(seed, k);
            double q = Math.sqrt(FireMesh.rand(seed, k + 40)) * r * 0.92;
            double t = (age * (0.09 + 0.05 * FireMesh.rand(seed, k + 80)) + FireMesh.rand(seed, k + 120)) % 1.0;
            double top = Math.sqrt(Math.max(0.1, r * r - q * q));
            FireMesh.streak(sink, x + Math.cos(a) * q, y + top * (1.0 - t * t) + 0.3, z + Math.sin(a) * q, 0, -1, 0, 1.5 + 1.8 * t, 0.05, k % 4 == 0 ? WHITE : glow,
                0.85 * Math.sin(Math.PI * t) * left);
        }
    }

    /**
     * A star brought down on (x, y, z), {@code left} ticks before it lands, from (fx, fy, fz) over it: a core of glowing rock in its own
     * light with a long tail; under it the place it will strike shows, a ring of light closing in as it comes.
     */
    public static void meteor(FireMesh.Sink sink, double x, double y, double z, double fx, double fy, double fz, double radius, int glow, double left, int seed) {
        if (left < 0.0 || left > FALLS) {
            return;
        }
        double t = 1.0 - left / FALLS;
        double mark = Math.min(1.0, t * 5.0);
        FireMesh.ring(sink, x, y + 0.2, z, 0, 1, 0, radius, 0.55, 0.12, glow, 0.6 * mark);
        FireMesh.ring(sink, x, y + 0.25, z, 0, 1, 0, 0.3 + radius * 1.6 * (1.0 - t), 0.4, 0.12, pale(glow, 0.6), 0.75 * mark);
        double down = t * t;
        double px = x + fx * (1.0 - down);
        double py = y + 0.6 + fy * (1.0 - down);
        double pz = z + fz * (1.0 - down);
        double l = Math.sqrt(fx * fx + fy * fy + fz * fz);
        double ux = -fx / l;
        double uy = -fy / l;
        double uz = -fz / l;
        double size = radius * 0.3;
        double in = Math.min(1.0, t * 6.0);
        double tail = size * (5.0 + 11.0 * t);
        FireMesh.tube(sink, px, py, pz, px - ux * tail, py - uy * tail, pz - uz * tail, size * 1.05, size * 0.12, pale(glow, 0.75), glow, glow, 0.6, 0.55 * in, 0.18,
            left * 0.8, seed);
        FireMesh.tube(sink, px, py, pz, px - ux * tail * 0.55, py - uy * tail * 0.55, pz - uz * tail * 0.55, size * 0.6, size * 0.08, WHITE, pale(glow, 0.5), glow, 0.4,
            0.8 * in, 0.12, left * 1.1, seed + 1);
        for (int k = 0; k < 5; k++) {
            double a = 2 * Math.PI * FireMesh.rand(seed, k) + left * 0.12;
            double b = Math.PI * (FireMesh.rand(seed, k + 10) - 0.5);
            double r = size * 0.42;
            FireMesh.shard(sink, px + Math.cos(a) * Math.cos(b) * r, py + Math.sin(b) * r, pz + Math.sin(a) * Math.cos(b) * r, size * 0.62, left * 0.25 + k, seed + k,
                HOT[k % HOT.length], in);
        }
        FireMesh.shell(sink, px, py, pz, size * 1.25, pale(glow, 0.7), 0.35 * in, 0.75 * in);
        FireMesh.shell(sink, px, py, pz, size * 2.1, glow, 0.05 * in, 0.4 * in);
        for (int k = 0; k < 9; k++) {
            double back = tail * (0.15 + 0.85 * FireMesh.rand(seed, k + 20));
            double ox = (FireMesh.rand(seed, k + 40) - 0.5) * size * 2.6;
            double oz = (FireMesh.rand(seed, k + 60) - 0.5) * size * 2.6;
            FireMesh.streak(sink, px - ux * back + ox, py - uy * back, pz - uz * back + oz, ux, uy, uz, size * 2.2, size * 0.09, glow, 0.8 * in);
        }
    }

    /** One stretch of the light a blade leaves as it cuts: from its middle to its point, {@code a} to {@code b} (0..1) as strong. */
    public static void ribbon(FireMesh.Sink sink, double[] p, double[] q, double ox, double oy, double oz, int glow, double a, double b) {
        int edge = pale(glow, 0.55);
        FireMesh.quad(sink, p[1] - ox, p[2] - oy, p[3] - oz, FireMesh.argb(0.12 * a, glow), p[4] - ox, p[5] - oy, p[6] - oz, FireMesh.argb(0.75 * a, edge),
            q[4] - ox, q[5] - oy, q[6] - oz, FireMesh.argb(0.75 * b, edge), q[1] - ox, q[2] - oy, q[3] - oz, FireMesh.argb(0.12 * b, glow));
    }
}

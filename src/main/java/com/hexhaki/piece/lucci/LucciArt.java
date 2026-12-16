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
package com.hexhaki.piece.lucci;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * The Neko Neko no Mi's effects as 3D geometry (FireMesh's quads, as the Light, Gura and Magma fruits' are drawn), positions relative to
 * the camera, ages in ticks; pure, so the tests count what each draws. Its hits, its Soru dust and the Tekkai stomp's dust are ushi/
 * UshiArt's (the same Six Powers). Here: its blades (the Six Powers' Yoru blade made far bigger and wilder), Rokuogan's shockwave
 * through its cone, Black Mane Breaker's burst, the afterimage a slip leaves, and the black flame ribbon round the awakened form's head. Nothing is laid along the ground as a
 * trail.
 */
public final class LucciArt {
    private LucciArt() {
    }

    public static final int WHITE = 0xFFFFFF;
    public static final int SHOCK = 0xEAF4FF;
    /** The awakened form's black flame: its heart, its dark violet edge, its embers. */
    public static final int BLACK = 0x07060B;
    public static final int VIOLET = 0x2C1645;
    public static final int EMBER = 0x6A2F8F;
    /** The hybrid's and the awakened form's shockwave tint (a leopard's gold through the white). */
    public static final int GOLD = 0xFFE3A0;

    public static final double CONE_LIFE = 12.0;
    public static final double BURST_LIFE = 16.0;
    public static final double AFTER_LIFE = 10.0;

    static double clamp(double v) {
        return v < 0.0 ? 0.0 : v > 1.0 ? 1.0 : v;
    }

    static double ease(double u) {
        double t = clamp(u);
        return 1.0 - (1.0 - t) * (1.0 - t);
    }

    /**
     * The leopard's blade of air (Rankyaku, Cross Cut, Rake, Six Fangs): the Six Powers' Yoru blade (sixpowers/SixArt.yoru) made the
     * leopard's own, far bigger and wilder than Storm Leg's: its centre at ({@code x}, {@code y}, {@code z}) flying along ({@code dx},
     * {@code dy}, {@code dz}) (unit), its span along ({@code ax}, {@code ay}, {@code az}) (unit, square to the flight, tilted as thrown),
     * {@code width} across, {@code age} ticks in flight, {@code fade} 0 to 1 as it dies. Two echoes of it tear along behind, each a little
     * smaller and fainter; streaks of torn air race back off its span; {@code dark} (the awakened form's): tongues of black flame trail
     * from it; {@code haki}: steel-blue with Armament.
     */
    public static void fang(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double ax, double ay, double az,
                            double width, double age, double fade, boolean haki, boolean dark, int seed) {
        double live = 1.0 - clamp(fade);
        if (live < 0.02) {
            return;
        }
        // the blade's up: square to its span and its flight
        double ux = ay * dz - az * dy;
        double uy = az * dx - ax * dz;
        double uz = ax * dy - ay * dx;
        // the body: three Yoru blades stacked a little apart, so the blade has thickness from any side
        double layer = 0.06 + 0.012 * width;
        for (int k = -1; k <= 1; k++) {
            double f = k == 0 ? fade : 1.0 - live * 0.6;
            com.hexhaki.piece.sixpowers.SixArt.yoru(sink, x + ux * layer * k, y + uy * layer * k, z + uz * layer * k, dx, dy, dz, ax, ay, az,
                width * (k == 0 ? 1.0 : 0.93), age, f, haki, seed + k);
        }
        // two echoes torn along behind it
        for (int k = 1; k <= 2; k++) {
            double back = (1.1 + 0.14 * width) * k;
            com.hexhaki.piece.sixpowers.SixArt.yoru(sink, x - dx * back, y - dy * back, z - dz * back, dx, dy, dz, ax, ay, az,
                width * (1.0 - 0.1 * k), age, 1.0 - live * (k == 1 ? 0.5 : 0.25), haki, seed + k * 7);
        }
        double open = Math.min(1.0, 0.3 + age / 3.0);
        // streaks of torn air racing back off the span
        int n = (int) Math.max(6, (6 + width) * FireMesh.quality);
        for (int i = 0; i < n; i++) {
            double s = -1.0 + 2.0 * (i + 0.5) / n + (FireMesh.rand(seed, i + (int) age * 13) - 0.5) * 0.12;
            double across = s * width * 0.5 * open;
            double lead = (1.0 - s * s) * width * 0.16 * open;
            double px = x + ax * across + dx * lead;
            double py = y + ay * across + dy * lead;
            double pz = z + az * across + dz * lead;
            double len = 1.4 + 0.3 * width * (0.6 + 0.4 * FireMesh.rand(seed, i + 70));
            FireMesh.streak(sink, px - dx * len * 0.5, py - dy * len * 0.5, pz - dz * len * 0.5, -dx, -dy, -dz, len, 0.035, SHOCK,
                0.55 * live * (0.6 + 0.4 * FireMesh.rand(seed, i + 110)));
        }
        if (!dark) {
            return;
        }
        // the awakened form's: black flame torn off the span, licking back along the flight
        FireMesh.palette(BLACK_FLAME);
        int flames = (int) Math.max(4, (4 + width * 0.8) * FireMesh.quality);
        for (int i = 0; i < flames; i++) {
            // each tongue its own: placed off the even spacing, its size, its lift off the blade and its length its own
            double s = -0.9 + 1.8 * (i + 0.2 + 0.6 * FireMesh.rand(seed, i + 140)) / flames;
            double across = s * width * 0.5 * open;
            double lead = (1.0 - s * s) * width * 0.12 * open - 0.2 - 0.5 * FireMesh.rand(seed, i + 145);
            double lift = (FireMesh.rand(seed, i + 160) - 0.5) * 0.35;
            double size = (0.13 + 0.035 * width) * (0.55 + 0.9 * FireMesh.rand(seed, i + 150));
            double flicker = 0.75 + 0.25 * Math.sin(age * 1.7 + i * 2.3);
            FireMesh.puff(sink, x + ax * across + dx * lead + ux * lift, y + ay * across + dy * lead + uy * lift,
                z + az * across + dz * lead + uz * lift, size * flicker, -dx + ux * lift, -dy + uy * lift, -dz + uz * lift,
                1.4 + 1.6 * FireMesh.rand(seed, i + 180), 0.7, 0.3 + 0.35 * FireMesh.rand(seed, i + 170), 0.15, false, 0.9 * live, age * 2.0,
                seed * 31 + i);
        }
        FireMesh.palette(FireMesh.BAND);
    }

    /** The awakened form's black flame, darkest first (FireMesh's band order): black through a deep violet. */
    public static final int[] BLACK_FLAME = {0x020203, 0x06050A, 0x0B0812, 0x120C1D, 0x1A1029, 0x241436, 0x321A4A, 0x4A2468};

    /**
     * Rokuogan's shockwave from the fists at ({@code x}, {@code y}, {@code z}) along ({@code dx}, {@code dy}, {@code dz}) (unit): a flash
     * where both fists meet the air, then rings of pressure thrown out along the cone, each wider than the last ({@code reach} long,
     * {@code half} degrees each side), and streaks of air racing down it; {@code dark}: the awakened form's, its rings edged in black
     * flame.
     */
    public static void cone(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double reach, double half,
                            double age, boolean dark, int seed) {
        if (age < 0.0 || age > CONE_LIFE) {
            return;
        }
        double u = age / CONE_LIFE;
        double fade = 1.0 - u * u;
        double tan = Math.tan(Math.toRadians(half));
        if (age < 4.0) {
            double f = 1.0 - age / 4.0;
            FireMesh.shell(sink, x, y, z, 0.35 + 0.5 * age / 4.0, WHITE, 0.25 * f, 0.85 * f);
        }
        int rings = 4;
        for (int k = 0; k < rings; k++) {
            double start = k * 1.6;
            double t = (age - start) / (CONE_LIFE - start);
            if (t <= 0.0 || t >= 1.0) {
                continue;
            }
            double along = reach * (0.15 + 0.85 * ease(t * 1.3));
            double r = 0.5 + along * tan;
            double a = (1.0 - t) * (0.9 - 0.12 * k);
            double cx = x + dx * along;
            double cy = y + dy * along;
            double cz = z + dz * along;
            FireMesh.ring(sink, cx, cy, cz, dx, dy, dz, r, 0.18 + 0.05 * r, -0.25 - 0.1 * r, k == 0 ? WHITE : GOLD, a);
            if (dark) {
                FireMesh.ring(sink, cx - dx * 0.12, cy - dy * 0.12, cz - dz * 0.12, dx, dy, dz, r * 1.04, 0.08 + 0.02 * r, -0.2 - 0.1 * r, VIOLET,
                    a * 0.8);
            }
        }
        if (age < 7.0) {
            double[] b = new double[6];
            FireMesh.basis(dx, dy, dz, b);
            int n = (int) Math.max(5, 10 * FireMesh.quality);
            for (int i = 0; i < n; i++) {
                double ang = Math.PI * 2.0 * (i + FireMesh.rand(seed, i)) / n;
                double spread = tan * (0.4 + 0.6 * FireMesh.rand(seed, i + 40));
                double ox = (b[0] * Math.cos(ang) + b[3] * Math.sin(ang)) * spread;
                double oy = (b[1] * Math.cos(ang) + b[4] * Math.sin(ang)) * spread;
                double oz = (b[2] * Math.cos(ang) + b[5] * Math.sin(ang)) * spread;
                double vx = dx + ox;
                double vy = dy + oy;
                double vz = dz + oz;
                double out = 0.6 + reach * ease(age / 7.0);
                FireMesh.streak(sink, x + vx * out, y + vy * out, z + vz * out, vx, vy, vz, 1.1, 0.05, dark && i % 3 == 0 ? EMBER : SHOCK,
                    0.85 * (1.0 - age / 7.0) * fade);
            }
        }
    }

    /**
     * Black Mane Breaker's burst round the body at ({@code x}, {@code y}, {@code z}) (its feet): a ring of pressure torn outward to
     * {@code radius} at the chest, a second low over the ground, tongues of black flame thrown out between them, and a shell of shock
     * at its heart.
     */
    public static void burst(FireMesh.Sink sink, double x, double y, double z, double radius, double age, int seed) {
        if (age < 0.0 || age > BURST_LIFE) {
            return;
        }
        double u = age / BURST_LIFE;
        double fade = 1.0 - u * u;
        double r = radius * (0.12 + 0.88 * ease(u * 1.5));
        FireMesh.ring(sink, x, y + 1.6, z, 0, 1, 0, r, 0.45 + 0.08 * r, 0.25, WHITE, 0.85 * fade);
        FireMesh.ring(sink, x, y + 1.6, z, 0, 1, 0, r * 0.97, 0.16 + 0.03 * r, 0.2, VIOLET, 0.9 * fade);
        FireMesh.ring(sink, x, y + 0.12, z, 0, 1, 0, r * 0.9, 0.5 + 0.06 * r, 0.35, SHOCK, 0.6 * fade);
        if (age < 5.0) {
            double f = 1.0 - age / 5.0;
            FireMesh.shell(sink, x, y + 1.6, z, 0.8 + 1.6 * age / 5.0, SHOCK, 0.15 * f, 0.7 * f);
        }
        int n = (int) Math.max(8, 16 * FireMesh.quality);
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2.0 * (i + FireMesh.rand(seed, i)) / n;
            double cos = Math.cos(a);
            double sin = Math.sin(a);
            double h = 0.5 + 1.6 * FireMesh.rand(seed, i + 30);
            double out = r * (0.7 + 0.25 * FireMesh.rand(seed, i + 60));
            FireMesh.streak(sink, x + cos * out, y + h, z + sin * out, cos, 0.15, sin, 0.9 + 0.6 * FireMesh.rand(seed, i + 90), 0.07,
                i % 2 == 0 ? BLACK : VIOLET, 0.85 * fade);
        }
    }

    /**
     * What a slip leaves where the body stood ({@code x}, {@code y}, {@code z}: its feet; {@code height} the body's), besides the fading
     * ghost of the form itself (client/lucci/LucciFx): a few thin wisps of torn air drawn out toward where it went ({@code sx},
     * {@code sz}) at its shoulders, hips and knees, and a ring of shock at its feet.
     */
    public static void afterimage(FireMesh.Sink sink, double x, double y, double z, double height, double sx, double sz, double age, int seed) {
        if (age < 0.0 || age > AFTER_LIFE) {
            return;
        }
        double u = age / AFTER_LIFE;
        double fade = (1.0 - u) * (1.0 - u);
        double[] at = {0.28, 0.5, 0.72, 0.86};
        for (int i = 0; i < at.length; i++) {
            double h = height * at[i] + (FireMesh.rand(seed, i) - 0.5) * 0.15;
            double side = (FireMesh.rand(seed, i + 10) - 0.5) * 0.4;
            double len = (0.9 + 0.8 * FireMesh.rand(seed, i + 20)) * (0.6 + 0.6 * u);
            double drift = 0.3 + 0.9 * u;
            FireMesh.streak(sink, x + sx * drift - sz * side, y + h, z + sz * drift + sx * side, sx, 0.0, sz, len, 0.03, i % 2 == 0 ? SHOCK : VIOLET,
                0.7 * fade);
        }
        if (age < 5.0) {
            FireMesh.ring(sink, x, y + 0.06, z, 0, 1, 0, 0.5 + 0.7 * age / 5.0, 0.2, 0.1, SHOCK, 0.5 * (1.0 - age / 5.0));
        }
    }

    /**
     * The awakened form's black flame ribbon round its head: a ring well clear of the head and the mane ({@code radius} from the head's
     * middle at ({@code x}, {@code y}, {@code z}), square to ({@code ux}, {@code uy}, {@code uz}), the head's up), very slim, its edge
     * licked by short tongues of black flame that rise and die along it as {@code seconds} run; {@code alpha} its presence (it comes and
     * goes with the form).
     */
    public static void halo(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double radius, double seconds,
                            double alpha, int seed) {
        if (alpha < 0.004 || radius < 0.05) {
            return;
        }
        double[] b = new double[6];
        FireMesh.basis(ux, uy, uz, b);
        int steps = 40;
        double thin = 0.022;
        double spin = seconds * 0.9;
        double[] prev = null;
        for (int i = 0; i <= steps; i++) {
            double a = Math.PI * 2.0 * i / steps + spin;
            double cos = Math.cos(a);
            double sin = Math.sin(a);
            // the ribbon breathes along the head's up and in and out a little: never in toward the head
            double wave = 0.035 * Math.sin(a * 3.0 + seconds * 4.0) + 0.02 * FireMesh.noise(cos * 2.0, sin * 2.0, seconds * 1.5, seed);
            double rr = radius + Math.abs(0.03 * Math.sin(a * 5.0 - seconds * 3.0));
            double ox = b[0] * cos + b[3] * sin;
            double oy = b[1] * cos + b[4] * sin;
            double oz = b[2] * cos + b[5] * sin;
            double px = x + ox * rr + ux * wave;
            double py = y + oy * rr + uy * wave;
            double pz = z + oz * rr + uz * wave;
            double[] cur = {px - ux * thin, py - uy * thin, pz - uz * thin, px + ux * thin, py + uy * thin, pz + uz * thin, ox, oy, oz};
            if (prev != null) {
                int c = FireMesh.argb(0.95 * alpha, BLACK);
                int e = FireMesh.argb(0.7 * alpha, VIOLET);
                FireMesh.quad(sink, prev[0], prev[1], prev[2], e, cur[0], cur[1], cur[2], e, cur[3], cur[4], cur[5], c, prev[3], prev[4], prev[5], c);
                // the same band seen edge-on: a second one turned out from the head
                double t = thin * 1.2;
                FireMesh.quad(sink, prev[0] + prev[6] * -t + ux * thin, prev[1] + prev[7] * -t + uy * thin, prev[2] + prev[8] * -t + uz * thin, c,
                    cur[0] + cur[6] * -t + ux * thin, cur[1] + cur[7] * -t + uy * thin, cur[2] + cur[8] * -t + uz * thin, c,
                    cur[0] + cur[6] * t + ux * thin, cur[1] + cur[7] * t + uy * thin, cur[2] + cur[8] * t + uz * thin, e,
                    prev[0] + prev[6] * t + ux * thin, prev[1] + prev[7] * t + uy * thin, prev[2] + prev[8] * t + uz * thin, e);
            }
            prev = cur;
        }
        // short tongues licking up off the ribbon, each living its own moment
        int tongues = (int) Math.max(5, 9 * FireMesh.quality);
        for (int k = 0; k < tongues; k++) {
            double life = (seconds * (1.4 + 0.5 * FireMesh.rand(seed, k)) + FireMesh.rand(seed, k + 20)) % 1.0;
            double a = Math.PI * 2.0 * FireMesh.rand(seed, k + 40) + spin;
            double cos = Math.cos(a);
            double sin = Math.sin(a);
            double ox = b[0] * cos + b[3] * sin;
            double oy = b[1] * cos + b[4] * sin;
            double oz = b[2] * cos + b[5] * sin;
            double rise = 0.05 + 0.18 * life;
            double len = 0.12 * Math.sin(Math.PI * life);
            FireMesh.streak(sink, x + ox * (radius + 0.01) + ux * rise, y + oy * (radius + 0.01) + uy * rise, z + oz * (radius + 0.01) + uz * rise,
                ux + ox * 0.3, uy + oy * 0.3, uz + oz * 0.3, len, 0.025, k % 2 == 0 ? BLACK : VIOLET, alpha * 0.8 * Math.sin(Math.PI * life));
        }
    }
}

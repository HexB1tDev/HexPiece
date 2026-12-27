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

import static com.hexhaki.piece.matter.Matter.clamp;
import static com.hexhaki.piece.matter.Matter.count;
import static com.hexhaki.piece.matter.Matter.ease;
import static com.hexhaki.piece.matter.Matter.rnd;
import static com.hexhaki.piece.matter.Matter.smooth;

import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.matter.Matter;

/**
 * What the String fruit's Awakening is made of ({@link ItoAwaken} has its numbers): a breaker of woven string that rears up on both sides of
 * its user, closes over them and comes down where they look, and sixteen Haki-black lances of twisted thread. Relative to the eye, as
 * everything of {@link Silk}.
 */
public final class Loom {
    private Loom() {
    }

    private static final double TURN = Math.PI * 2.0;

    // ------------------------------------------------------------------------------------------------------ the breaker

    /** Stations along the breaker, and the rows of thread woven between two of its cords. */
    private static final int ALONG = 16;
    private static final int WOOF = 4;
    private static final double[] ROW = new double[(ALONG + 1) * ItoAwaken.CORDS * 3];
    private static final double[] FROM = new double[ItoAwaken.CORDS];
    private static final double[] TO = new double[ItoAwaken.CORDS];
    private static final double[] SPOT = new double[3];
    private static final double[] WEFT = new double[(WOOF + 1) * 6];
    private static final int[] TINT = new int[(WOOF + 1) * 2];

    /**
     * The breaker, its user's feet at (x, y, z), falling (lx, ly, lz) from there, {@code radius} what it strikes: the cords rear up out of
     * the ground to the left and right, lean in over the user, and are poured into the spot where they come down.
     */
    public static void breaker(FireMesh.Sink sink, double x, double y, double z, double lx, double ly, double lz, double radius, double age, boolean coat, int seed) {
        if (age < 0.0 || age > ItoAwaken.BREAKER_LIFE) {
            return;
        }
        double far = Math.max(1.0E-4, Math.hypot(lx, lz));
        double fx = lx / far;
        double fz = lz / far;
        double el = Math.sqrt(x * x + y * y + z * z);
        Matter of = Silk.thread(coat);
        for (int k = 0; k < ItoAwaken.CORDS; k++) {
            TO[k] = ItoAwaken.head(age - 0.7 * rnd(seed, k) * (1.0 - clamp((age - ItoAwaken.REARS) / 3.0)));
            FROM[k] = ItoAwaken.tail(age - 1.4 * rnd(seed, 30 + k));
            for (int j = 0; j <= ALONG; j++) {
                double s = FROM[k] + (TO[k] - FROM[k]) * j / ALONG;
                ItoAwaken.breaker(k, s, fx, fz, far, ly, radius, SPOT);
                // the thread shivers while it stands, never where it has come down
                double shake = 0.07 * Math.sin(age * 1.7 + k * 2.3 + j * 0.9) * Math.sin(Math.PI * clamp(s));
                int at = (k * (ALONG + 1) + j) * 3;
                ROW[at] = x + SPOT[0] - fz * shake;
                ROW[at + 1] = y + SPOT[1];
                ROW[at + 2] = z + SPOT[2] + fx * shake;
            }
        }
        sheet(sink, of, age, seed);
        int plies = el < 26.0 && age < ItoAwaken.CRASH ? 3 : 2; // (nobody counts them in the pour)
        for (int k = 0; k < ItoAwaken.CORDS; k++) {
            double shown = TO[k] - FROM[k];
            if (shown < 0.03) {
                continue;
            }
            double thick = 0.2 + 0.12 * rnd(seed, 60 + k);
            for (int j = 0; j <= ALONG; j++) {
                double f = j / (double) ALONG;
                int at = (k * (ALONG + 1) + j) * 3;
                double root = FROM[k] < 0.02 ? 1.0 : smooth(f / 0.3);
                Silk.at(j, ROW[at], ROW[at + 1], ROW[at + 2], thick * Math.pow(Math.min(1.0, (1.0 - f) / 0.34), 0.7) * (0.12 + 0.88 * root) * (FROM[k] < 0.02 ? 1.0 + 0.5 * Math.exp(-f * 14.0) : 1.0) + 0.012);
            }
            Silk.cord(sink, ALONG, plies, 3.4 * shown, seed + k - age * 0.12, of, coat ? 0.4 : 1.6, 8.0, 1.0);
        }
        // where they tear out of the ground: cut ends flung up, one side then the other
        if (age < 14.0) {
            for (int side = 0; side < 2; side++) {
                int k = side == 0 ? 1 : ItoAwaken.CORDS - 2;
                ItoAwaken.breaker(k, 0.0, fx, fz, far, ly, radius, SPOT);
                Silk.fray(sink, x + SPOT[0], y + 0.2, z + SPOT[2], 0.0, 1.0, 0.0, 0.7, 2.6, age, 14.0, el > 20.0 ? 5 : 9, Silk.colours(coat), 0.08, seed + 40 + side);
            }
        }
        double struck = age - ItoAwaken.CRASH;
        if (struck >= 0.0) {
            Silk.burst(sink, x + lx, y + ly + 0.5, z + lz, radius, struck, coat, seed + 5);
            splash(sink, x + lx, y + ly, z + lz, fx, fz, radius, struck, of, coat, seed);
        }
    }

    /** The cloth between the cords: threads side by side, light and dark, hanging a little between them; open over the user, closed ahead. */
    private static void sheet(FireMesh.Sink sink, Matter of, double age, int seed) {
        for (int k = 0; k + 1 < ItoAwaken.CORDS; k++) {
            boolean middle = k + 1 == ItoAwaken.CORDS / 2;
            for (int j = 0; j <= ALONG; j++) {
                double f = j / (double) ALONG;
                double s = FROM[k] + (TO[k] - FROM[k]) * f;
                double open = middle ? smooth((s - 0.6) / 0.16) : 1.0;
                double alpha = 0.94 * open * Math.min(1.0, (1.0 - f) / 0.3) * (FROM[k] < 0.02 ? 1.0 : smooth(f / 0.2)) * clamp((TO[k] - FROM[k]) * 12.0);
                int a = (k * (ALONG + 1) + j) * 3;
                int b = a + (ALONG + 1) * 3;
                double wide = Math.sqrt(sq(ROW[a] - ROW[b]) + sq(ROW[a + 1] - ROW[b + 1]) + sq(ROW[a + 2] - ROW[b + 2]));
                int row = j % 2 == 0 ? 0 : WOOF + 1;
                for (int w = 0; w <= WOOF; w++) {
                    double g = w / (double) WOOF;
                    double hang = 0.22 * wide * 4.0 * g * (1.0 - g);
                    int at = (row + w) * 3;
                    WEFT[at] = ROW[a] + (ROW[b] - ROW[a]) * g;
                    WEFT[at + 1] = ROW[a + 1] + (ROW[b + 1] - ROW[a + 1]) * g - hang;
                    WEFT[at + 2] = ROW[a + 2] + (ROW[b + 2] - ROW[a + 2]) * g;
                    // light runs up the threads with the pour
                    double run = Math.pow(0.5 + 0.5 * Math.sin(s * 15.0 - age * 1.1 + k * 0.8), 3.0);
                    TINT[row + w] = of.light(((w + k) % 2 == 0 ? 2.4 : 5.4) + 2.4 * run + 0.9 * (rnd(seed, 90 + k * 5 + w) - 0.5), alpha);
                }
                if (j > 0) {
                    int was = row == 0 ? WOOF + 1 : 0;
                    for (int w = 0; w < WOOF; w++) {
                        int p = (was + w) * 3;
                        int q = (row + w) * 3;
                        FireMesh.quad(sink, WEFT[p], WEFT[p + 1], WEFT[p + 2], TINT[was + w], WEFT[p + 3], WEFT[p + 4], WEFT[p + 5], TINT[was + w + 1], WEFT[q + 3], WEFT[q + 4], WEFT[q + 5],
                            TINT[row + w + 1], WEFT[q], WEFT[q + 1], WEFT[q + 2], TINT[row + w]);
                    }
                }
            }
        }
    }

    private static double sq(double v) {
        return v * v;
    }

    /** Where the breaker comes down: a crown of cords thrown up and out of the spot, curling over as they fall. */
    private static void splash(FireMesh.Sink sink, double x, double y, double z, double fx, double fz, double radius, double age, Matter of, boolean coat, int seed) {
        double u = age / ItoAwaken.SPLASH;
        if (u >= 1.0) {
            return;
        }
        int n = count(12, 7);
        double up = ease(u * 3.4);
        double gone = smooth((u - 0.3) / 0.62);
        for (int k = 0; k < n; k++) {
            double a = TURN * (k + 0.5 * rnd(seed, 110 + k)) / n;
            double dx = Math.cos(a);
            double dz = Math.sin(a);
            // further the way it was going
            double on = 1.0 + 0.35 * (dx * fx + dz * fz);
            double out = radius * on * (0.62 + 0.4 * rnd(seed, 130 + k));
            double tall = radius * (0.7 + 0.55 * rnd(seed, 150 + k));
            for (int j = 0; j <= 8; j++) {
                double s = gone + (up - gone) * j / 8.0;
                double w = 4.0 * s * (1.0 - s);
                Silk.at(j, x + dx * out * s, y + 0.1 + tall * w * (1.0 - 0.35 * u), z + dz * out * s, 0.24 * (0.06 + Math.min(1.0, (1.0 - j / 8.0) * 2.0)) * (1.0 - 0.6 * gone));
            }
            Silk.cord(sink, 8, 2, 1.6, seed + k, of, coat ? 0.4 : 1.6, 8.0, 1.0 - smooth((u - 0.75) / 0.25));
        }
        Silk.light(coat).flare(sink, x, y + radius * 0.25, z, radius * (0.9 + 0.5 * ease(age / 4.0)), 7.4, 1.0 - smooth(age / 6.0));
        // a second ring of light low over the ground, thrown wide
        Silk.light(coat).front(sink, x, y + 0.4, z, 0.0, 1.0, 0.0, radius * (0.3 + 1.25 * ease(age / 10.0)), radius * 0.3, -0.5, 0.9 * (1.0 - smooth(age / 11.0)), age, seed + 2);
    }

    // ------------------------------------------------------------------------------------------------------ the sixteen

    /**
     * A lance of Haki-black thread, its point at (x, y, z), lying along the unit way f, {@code length} long, wound up as far as
     * {@code grown} (0 to 1, from its tail to its point), turning with {@code spin}; {@code shine} of violet light on its point.
     */
    public static void lance(FireMesh.Sink sink, double x, double y, double z, double fx, double fy, double fz, double length, double grown, double spin, double alpha, double shine, int seed) {
        if (grown < 0.03 || alpha < 0.02) {
            return;
        }
        double el = Math.sqrt(x * x + y * y + z * z);
        int n = el > 11.0 ? 5 : 8;
        double loose = 1.0 - grown;
        for (int j = 0; j <= n; j++) {
            double f = j / (double) n;
            double back = length * (1.0 - f * grown);
            double r = 0.115 * Math.pow(Math.min(1.0, (1.0 - f) / 0.4), 0.85) * (0.2 + 0.8 * smooth(f / 0.4)) + 0.004;
            Silk.at(j, x - fx * back, y - fy * back, z - fz * back, r * (1.0 + 0.5 * loose));
        }
        Silk.cord(sink, n, el > 11.0 ? 2 : 3, 2.6, spin + seed, Silk.INK, 0.3, 7.4, alpha);
        double px = x - fx * length * loose;
        double py = y - fy * length * loose;
        double pz = z - fz * length * loose;
        if (el < 40.0) {
            // one bright thread wound round it from tail to point
            Silk.Across a = SIDE.of(fx, fy, fz);
            ItoArt.begin();
            int m = el > 11.0 ? 12 : 24;
            for (int j = 0; j <= m; j++) {
                double f = j / (double) m;
                double back = length * (1.0 - f * grown);
                double b = spin * 1.6 + seed + TURN * 2.2 * f;
                double r = 0.14 * Math.pow(Math.min(1.0, (1.0 - f) / 0.4), 0.85) * (0.3 + 0.7 * smooth(f / 0.4)) + 0.02 + 0.16 * loose * Math.sin(Math.PI * f);
                double c = Math.cos(b) * r;
                double s = Math.sin(b) * r;
                ItoArt.point(x - fx * back + a.rx * c + a.ux * s, y - fy * back + a.ry * c + a.uy * s, z - fz * back + a.rz * c + a.uz * s, 0.35 + 0.65 * f);
            }
            Silk.strand(sink, 0.05, VIOLET, alpha, true);
        }
        Silk.NIGHT.flare(sink, px, py, pz, 0.55 + 0.5 * shine, 5.6, alpha * (0.35 + 0.6 * shine));
    }

    private static final Silk.Across SIDE = new Silk.Across();
    /** The thread that shines on the black. */
    private static final int[] VIOLET = {0xE9D6FF, 0xB07AF6, 0x7A3FD8};

    /** The thread from the hand at (hx, hy, hz) to a lance's tail, sagging, while the lance is wound and held. */
    public static void leash(FireMesh.Sink sink, double hx, double hy, double hz, double x, double y, double z, double alpha, double age, int k) {
        if (alpha < 0.03) {
            return;
        }
        double run = (age * 0.11 + k * 0.29) % 1.0;
        ItoArt.begin();
        for (int j = 0; j <= 8; j++) {
            double t = j / 8.0;
            double sag = 0.16 * 4.0 * t * (1.0 - t) * (1.0 + 0.3 * Math.sin(age * 0.6 + k));
            ItoArt.point(hx + (x - hx) * t, hy + (y - hy) * t - sag, hz + (z - hz) * t, 0.4 + 0.6 * Math.max(0.0, 1.0 - Math.abs(t - run) * 5.0));
        }
        Silk.strand(sink, 0.03, VIOLET, alpha, true);
    }

    /**
     * A lance thrown from (x, y, z) to end with its point at (tx, ty, tz), {@code age} ticks out of {@code flight}: the air torn behind it;
     * once there it stands where it struck, quivering, until it lets go ({@code left} 1 while it stands, on to 0).
     */
    public static void thrown(FireMesh.Sink sink, double x, double y, double z, double tx, double ty, double tz, double length, double age, double flight, double left, int seed) {
        double dx = tx - x;
        double dy = ty - y;
        double dz = tz - z;
        double far = Math.max(1.0E-4, Math.sqrt(dx * dx + dy * dy + dz * dz));
        dx /= far;
        dy /= far;
        dz /= far;
        double u = clamp(age / Math.max(1.0, flight));
        double px = x + dx * far * u;
        double py = y + dy * far * u;
        double pz = z + dz * far * u;
        double since = age - flight;
        if (since > 0.0) {
            // the shaft rings where it stands
            Silk.Across a = SIDE.of(dx, dy, dz);
            double ring = 0.05 * Math.exp(-since * 0.35) * Math.sin(since * 2.9 + seed);
            dx += a.rx * ring + a.ux * ring * 0.6;
            dy += a.ry * ring + a.uy * ring * 0.6;
            dz += a.rz * ring + a.uz * ring * 0.6;
            double l = Math.sqrt(dx * dx + dy * dy + dz * dz);
            dx /= l;
            dy /= l;
            dz /= l;
        }
        lance(sink, px, py, pz, dx, dy, dz, length, 1.0, Math.min(age, flight) * 1.3, left, since < 0.0 ? 1.0 : Math.exp(-since * 0.4), seed);
        double fade = 1.0 - smooth(since / 4.0);
        double back = Math.min(far * u, 9.0);
        if (fade > 0.02 && back > 0.4) {
            Silk.NIGHT.streak(sink, px - dx * (length * 0.5 + back), py - dy * (length * 0.5 + back), pz - dz * (length * 0.5 + back), px - dx * length * 0.4, py - dy * length * 0.4,
                pz - dz * length * 0.4, 0.42, 6.6, 0.8 * fade);
        }
        if (age < 7.0) {
            Silk.leave(sink, x, y, z, dx, dy, dz, 0.9, age, true, seed);
        }
        if (since >= 0.0) {
            Silk.strike(sink, tx - dx * 0.8, ty - dy * 0.8, tz - dz * 0.8, dx, dy, dz, 0.75, 1, since, true, seed);
        }
    }

    /** How long the lances' last burst shows. */
    public static final double STAR_LIFE = Silk.BURST_LIFE;

    /**
     * Lances letting go together at (x, y, z), {@code radius} what they reach: all their thread driven out at once as a black star of spikes,
     * violet light behind it; then every spike comes apart from its foot to its point.
     */
    public static void star(FireMesh.Sink sink, double x, double y, double z, double radius, double age, int seed) {
        if (age < 0.0 || age > STAR_LIFE) {
            return;
        }
        double el = Math.sqrt(x * x + y * y + z * z);
        Silk.NIGHT.flare(sink, x, y, z, radius * (1.1 + 0.6 * ease(age / 5.0)), 6.8, 1.0 - smooth(age / 9.0));
        double out = ease(age / 2.6);
        double foot = smooth((age - 5.0) / 8.0);
        int n = count(26, 14);
        if (foot < 0.98) {
            for (int k = 0; k < n; k++) {
                double b = Math.asin(1.8 * (k + 0.5) / n - 0.8);
                double a = k * 2.399963 + seed;
                double dx = Math.cos(a) * Math.cos(b);
                double dy = Math.sin(b);
                double dz = Math.sin(a) * Math.cos(b);
                double far = radius * (0.75 + 0.6 * rnd(seed, k)) * (out + 0.05 * Math.min(6.0, age));
                double from = far * foot;
                double r = radius * (0.035 + 0.02 * rnd(seed, 40 + k));
                for (int j = 0; j <= 4; j++) {
                    double f = j / 4.0;
                    double d = from + (far - from) * f;
                    Silk.at(j, x + dx * d, y + dy * d, z + dz * d, r * Math.pow(1.0 - f, 0.8) * (1.0 - 0.6 * foot) + 0.004);
                }
                Silk.cord(sink, 4, el > 30.0 ? 1 : 2, 1.2, seed + k, Silk.INK, 0.3, 7.8, 1.0 - smooth((foot - 0.7) / 0.28));
                if (age < 7.0) {
                    Silk.NIGHT.mote(sink, x + dx * far, y + dy * far, z + dz * far, 0.5, 7.0, 0.9 * (1.0 - smooth(age / 7.0)));
                }
            }
        }
        Silk.burst(sink, x, y, z, radius, age, true, seed + 3);
    }
}

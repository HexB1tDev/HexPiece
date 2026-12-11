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
package com.hexhaki.piece.bakotsu;

import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.hie.HieArt;

/**
 * The Bakotsu's drawn effects, in the house style (3D meshes cut into flat colour bands, alpha blended, depth tested): the frozen
 * underworld's black, violet and ice. A summoning circle of black runes over the ground, the ghostly rush, ice erupting from the
 * ground, the dark gathering, the shockwaves, the frost breath, the frost it leaves where it runs and the domain of the frozen
 * underworld. Pure: every point relative to the eye (at the origin, as the game's level pass and tools/preview/FxPreview both have it),
 * every quad into a {@link FireMesh.Sink}.
 */
public final class BakoArt {
    private BakoArt() {
    }

    /** The underworld's colours: black, the violet of its lightning, a pale lilac, the white of its frost. */
    public static final int BLACK = 0x07040B;
    public static final int VIOLET = 0x8A3FD8;
    public static final int LILAC = 0xCDB3F5;
    public static final int FROST = 0xE6F4FF;

    static double clamp(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }

    static double smooth(double t) {
        double u = clamp(t);
        return u * u * (3.0 - 2.0 * u);
    }

    /** How much of an effect {@code life} ticks long shows {@code age} ticks in: in over {@code in}, out over {@code out}. */
    static double fade(double age, double life, double in, double out) {
        return clamp(age / Math.max(1.0E-3, in)) * clamp((life - age) / Math.max(1.0E-3, out));
    }

    /**
     * A wisp of the underworld's spirit-flame at ({@code x}, {@code y}, {@code z}), {@code r} round: a soft ball of black smoke with a
     * violet glow round it and a pale violet heart (smooth, never faceted: it is a ghost's fire, not a rock).
     */
    public static void wisp(FireMesh.Sink sink, double x, double y, double z, double r, double alpha) {
        if (alpha < 0.004 || r < 0.02) {
            return;
        }
        FireMesh.shell(sink, x, y, z, r * 1.35, VIOLET, 0.0, 0.42 * alpha);
        FireMesh.shell(sink, x, y, z, r, BLACK, 0.78 * alpha, 0.05 * alpha);
        FireMesh.shell(sink, x, y + r * 0.1, z, r * 0.38, LILAC, 0.35 * alpha, 0.0);
    }

    // ------------------------------------------------------------------------------------------------------------ on the ground

    /**
     * A band over the ground round ({@code x}, {@code y}, {@code z}) from radius {@code r0} to {@code r1}, angles {@code a0} to
     * {@code a1}: its inner edge {@code inner} alpha, its outer {@code outer}, lifted a little off the ground so it never flickers in it.
     */
    static void band(FireMesh.Sink sink, double x, double y, double z, double r0, double r1, double a0, double a1, int rgb, double inner,
                     double outer, int steps) {
        if (Math.max(inner, outer) < 0.004 || r1 <= r0) {
            return;
        }
        int ci = FireMesh.argb(inner, rgb);
        int co = FireMesh.argb(outer, rgb);
        double lift = y + 0.04;
        for (int i = 0; i < steps; i++) {
            double p = a0 + (a1 - a0) * i / steps;
            double q = a0 + (a1 - a0) * (i + 1) / steps;
            double cp = Math.cos(p);
            double sp = Math.sin(p);
            double cq = Math.cos(q);
            double sq = Math.sin(q);
            FireMesh.quad(sink, x + cp * r0, lift, z + sp * r0, ci, x + cp * r1, lift, z + sp * r1, co, x + cq * r1, lift, z + sq * r1, co,
                x + cq * r0, lift, z + sq * r0, ci);
        }
    }

    /** A straight stroke over the ground from ({@code ax}, {@code az}) to ({@code bx}, {@code bz}), {@code width} wide. */
    static void stroke(FireMesh.Sink sink, double ax, double y, double az, double bx, double bz, double width, int rgb, double alpha) {
        double dx = bx - ax;
        double dz = bz - az;
        double len = Math.sqrt(dx * dx + dz * dz);
        if (len < 1.0E-4 || alpha < 0.004) {
            return;
        }
        double nx = -dz / len * width * 0.5;
        double nz = dx / len * width * 0.5;
        int c = FireMesh.argb(alpha, rgb);
        double lift = y + 0.05;
        FireMesh.quad(sink, ax + nx, lift, az + nz, c, bx + nx, lift, bz + nz, c, bx - nx, lift, bz - nz, c, ax - nx, lift, az - nz, c);
    }

    /**
     * A black summoning circle {@code radius} round on the ground at ({@code x}, {@code y}, {@code z}), {@code age} ticks into its
     * {@code life}: it draws itself outward (its disc of shadow, then its rings, then the runes between them and the star they hold),
     * turns slowly as it burns violet at its rings, and fades.
     */
    public static void circle(FireMesh.Sink sink, double x, double y, double z, double radius, double age, double life, int seed) {
        double show = fade(age, life, 6.0, 8.0);
        if (show < 0.004 || radius < 0.1) {
            return;
        }
        double grow = smooth(age / 8.0);
        double r = radius * (0.35 + 0.65 * grow);
        double turn = age * 0.03 + FireMesh.rand(seed, 1) * 6.283;
        int steps = Math.max(24, Math.min(64, (int) (r * 10.0)));
        // its shadow: black, deepest at its heart
        band(sink, x, y, z, 0.0, r * 1.08, 0.0, Math.PI * 2.0, BLACK, 0.62 * show, 0.0, steps);
        // its rings: the outer double, the inner single, each a black line with a violet glow either side
        double pulse = 0.75 + 0.25 * Math.sin(age * 0.35 + seed);
        double[] rings = {r, r * 0.9, r * 0.52};
        for (double ring : rings) {
            double w = Math.max(0.05, radius * 0.025);
            band(sink, x, y + 0.002, z, ring - w * 3.5, ring - w * 0.5, 0.0, Math.PI * 2.0, VIOLET, 0.0, 0.8 * show * pulse, steps);
            band(sink, x, y + 0.004, z, ring - w * 0.5, ring + w * 0.5, 0.0, Math.PI * 2.0, BLACK, 0.95 * show, 0.95 * show, steps);
            band(sink, x, y + 0.002, z, ring + w * 0.5, ring + w * 3.5, 0.0, Math.PI * 2.0, VIOLET, 0.8 * show * pulse, 0.0, steps);
        }
        // the runes between the outer rings: short marks, each its own length and lean, drawn in as the circle grows
        int runes = Math.max(12, (int) (r * 5.0));
        double drawn = clamp((age - 3.0) / 8.0);
        for (int i = 0; i < runes * drawn; i++) {
            double a = turn + i * Math.PI * 2.0 / runes;
            double rr = r * 0.95;
            double len = r * 0.035 * (0.6 + FireMesh.rand(seed, 40 + i));
            double lean = (FireMesh.rand(seed, 140 + i) - 0.5) * 0.9;
            double ca = Math.cos(a);
            double sa = Math.sin(a);
            double tx = -sa;
            double tz = ca;
            double ax = x + ca * (rr - len) + tx * lean * len;
            double az = z + sa * (rr - len) + tz * lean * len;
            double bx = x + ca * (rr + len) - tx * lean * len;
            double bz = z + sa * (rr + len) - tz * lean * len;
            stroke(sink, ax, y + 0.006, az, bx, bz, Math.max(0.04, radius * 0.018), BLACK, 0.95 * show);
            stroke(sink, ax, y + 0.003, az, bx, bz, Math.max(0.12, radius * 0.05), VIOLET, 0.3 * show * pulse);
        }
        // the five-pointed star in the inner ring, each line drawn in after the one before
        double starDrawn = clamp((age - 5.0) / 10.0) * 5.0;
        double ri = r * 0.52;
        for (int i = 0; i < 5 && i < starDrawn; i++) {
            double a = -turn * 1.4 + i * Math.PI * 4.0 / 5.0;
            double b = -turn * 1.4 + (i + 1) * Math.PI * 4.0 / 5.0;
            double part = Math.min(1.0, starDrawn - i);
            double ax = x + Math.cos(a) * ri;
            double az = z + Math.sin(a) * ri;
            double bx = ax + (x + Math.cos(b) * ri - ax) * part;
            double bz = az + (z + Math.sin(b) * ri - az) * part;
            stroke(sink, ax, y + 0.006, az, bx, bz, Math.max(0.05, radius * 0.02), BLACK, 0.95 * show);
            stroke(sink, ax, y + 0.003, az, bx, bz, Math.max(0.14, radius * 0.06), VIOLET, 0.32 * show * pulse);
        }
        // the cold rising off it: a few violet wisps
        for (int k = 0; k < 6; k++) {
            double a = turn * 2.0 + k * 1.047 + FireMesh.rand(seed, 300 + k);
            double rise = (age * 0.06 + FireMesh.rand(seed, 310 + k) * 2.0) % 2.0;
            double px = x + Math.cos(a) * r * 0.9;
            double pz = z + Math.sin(a) * r * 0.9;
            wisp(sink, px, y + 0.2 + rise, pz, radius * 0.08 * (1.0 - rise * 0.35), 0.7 * show * (1.0 - rise / 2.0));
        }
    }

    // ------------------------------------------------------------------------------------------------------------ Phantom Rush

    /**
     * Phantom Rush from A to B, {@code age} ticks into the {@code ticks} it takes: its body gone to shadow, a trail of black and violet
     * spirit-flame left along its way (each puff where it passed, burning out behind it), a cold violet streak at its head.
     */
    public static void rush(FireMesh.Sink sink, double ax, double ay, double az, double bx, double by, double bz, double age, double ticks,
                            int seed) {
        double dx = bx - ax;
        double dy = by - ay;
        double dz = bz - az;
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 0.1 || age < 0.0) {
            return;
        }
        double ux = dx / len;
        double uy = dy / len;
        double uz = dz / len;
        double done = clamp(age / ticks);
        int puffs = Math.max(8, (int) (len * 2.0));
        for (int i = 0; i < puffs; i++) {
            double s = (i + 0.5) / puffs;
            if (s > done) {
                break;
            }
            double since = age - s * ticks; // ticks since it passed here
            double burn = 1.0 - clamp(since / 16.0);
            if (burn <= 0.0) {
                continue;
            }
            double px = ax + dx * s + (FireMesh.rand(seed, i) - 0.5) * 0.5;
            double py = ay + dy * s + 0.9 + since * 0.05 + (FireMesh.rand(seed, 50 + i) - 0.5) * 0.6;
            double pz = az + dz * s + (FireMesh.rand(seed, 100 + i) - 0.5) * 0.5;
            double radius = 0.8 * (0.6 + 0.4 * burn) * (0.8 + 0.4 * FireMesh.rand(seed, 150 + i));
            wisp(sink, px, py, pz, radius, 0.9 * burn);
        }
        if (done < 1.0) {
            double hx = ax + dx * done;
            double hy = ay + dy * done + 0.9;
            double hz = az + dz * done;
            FireMesh.streak(sink, hx, hy, hz, ux, uy, uz, Math.min(len * done, 5.0), 0.35, VIOLET, 0.8);
            FireMesh.shell(sink, hx, hy, hz, 0.9, BLACK, 0.5, 0.0);
        }
    }

    // ------------------------------------------------------------------------------------------------------------ ice from the ground

    static final double[] SPIKE = {1.0, 0.92, 0.78, 0.6, 0.38, 0.16, 0.0};

    /**
     * Ice erupting out of the ground at ({@code x}, {@code y}, {@code z}), leaning out along ({@code wx}, {@code wz}): a cluster of
     * smooth spikes thrust up to {@code height} over 4 ticks (the tallest at its middle), cold mist at their roots, held until
     * {@code life}, then shattered.
     */
    public static void erupt(FireMesh.Sink sink, double x, double y, double z, double wx, double wz, double height, double width, double age,
                             double life, int seed) {
        if (age < 0.0) {
            return;
        }
        if (age > life) {
            HieArt.shatter(sink, x, y + height * 0.4, z, width * 1.2, age - life, seed);
            return;
        }
        double up = smooth(age / 4.0);
        double over = 1.0 + 0.12 * Math.max(0.0, 1.0 - Math.abs(age - 4.0) / 2.0); // a thrust past its height, settling back
        double wl = Math.sqrt(wx * wx + wz * wz);
        double lx = wl < 1.0E-4 ? 0.0 : wx / wl;
        double lz = wl < 1.0E-4 ? 0.0 : wz / wl;
        int count = 5;
        for (int k = 0; k < count; k++) {
            double a = k == 0 ? 0.0 : FireMesh.rand(seed, 10 + k) * 6.283;
            double off = k == 0 ? 0.0 : width * (0.25 + 0.3 * FireMesh.rand(seed, 20 + k));
            double h = height * (k == 0 ? 1.0 : 0.4 + 0.35 * FireMesh.rand(seed, 30 + k)) * up * over;
            double ox = Math.cos(a) * off;
            double oz = Math.sin(a) * off;
            // each leans out from the middle and along its way
            double ex = ox * 0.35 + lx * 0.3;
            double ez = oz * 0.35 + lz * 0.3;
            double el = Math.sqrt(ex * ex + 1.0 + ez * ez);
            double r = width * (k == 0 ? 0.32 : 0.16 + 0.08 * FireMesh.rand(seed, 40 + k));
            HieArt.lathe(sink, x + ox, y - 0.2, z + oz, ex / el, 1.0 / el, ez / el, h + 0.2, r, SPIKE, 0.85, 7, 0.92, null);
        }
        double mist = fade(age, life, 2.0, 10.0);
        for (int k = 0; k < 4; k++) {
            double a = k * 1.57 + FireMesh.rand(seed, 60 + k);
            HieArt.mist(sink, x + Math.cos(a) * width * 0.5, y + 0.3, z + Math.sin(a) * width * 0.5, width * 0.35, 0.4 * mist, age, seed + k);
        }
    }

    // ------------------------------------------------------------------------------------------------------------ Underworld Pulse

    /**
     * The dark gathering on its user at ({@code x}, {@code y}, {@code z}) (its feet), {@code age} ticks into {@code life}: wisps of
     * black and violet drawn in from all round to its chest, a ball of shadow swelling there, a ring tightening over the ground.
     */
    public static void gather(FireMesh.Sink sink, double x, double y, double z, double age, double life, int seed) {
        if (age < 0.0 || age > life + 2.0) {
            return;
        }
        double u = clamp(age / life);
        double cy = y + 1.1;
        for (int k = 0; k < 14; k++) {
            double start = FireMesh.rand(seed, k) * 0.6;
            double s = clamp((u - start) / 0.4); // each wisp's own way in
            if (s <= 0.0 || s >= 1.0) {
                continue;
            }
            double a = FireMesh.rand(seed, 20 + k) * 6.283 + s * 1.6;
            double far = (4.5 + 2.0 * FireMesh.rand(seed, 40 + k)) * (1.0 - s);
            double px = x + Math.cos(a) * far;
            double py = cy + (FireMesh.rand(seed, 60 + k) - 0.3) * 3.0 * (1.0 - s);
            double pz = z + Math.sin(a) * far;
            double vx = x - px;
            double vy = cy - py;
            double vz = z - pz;
            wisp(sink, px, py, pz, 0.3 + 0.25 * (1.0 - s), 0.85 * Math.sin(Math.PI * s));
            FireMesh.streak(sink, px, py, pz, vx, vy, vz, 1.2, 0.08, VIOLET, 0.55 * Math.sin(Math.PI * s));
        }
        double ball = 0.25 + 0.75 * smooth(u);
        FireMesh.shell(sink, x, cy, z, 0.9 * ball, BLACK, 0.75, 0.2);
        FireMesh.shell(sink, x, cy, z, 1.25 * ball, VIOLET, 0.0, 0.45 * u);
        FireMesh.ring(sink, x, y + 0.08, z, 0.0, 1.0, 0.0, 5.0 * (1.0 - 0.8 * u), 0.5, 0.0, VIOLET, 0.6 * u);
    }

    // ------------------------------------------------------------------------------------------------------------ shockwaves

    /**
     * A shockwave over the ground from ({@code x}, {@code y}, {@code z}) out to {@code reach} over {@code spread} ticks, then fading by
     * {@code life}: a violet ring of shock with a black wake, frost mist rolling at its front; Hell's Stomp's ({@code stomp}) heavier,
     * with cracks of violet light racing out under it and a burst of shadow at its middle.
     */
    public static void wave(FireMesh.Sink sink, double x, double y, double z, double reach, double spread, double age, double life,
                            boolean stomp, int seed) {
        if (age < 0.0 || age > life) {
            return;
        }
        double u = clamp(age / spread);
        double front = reach * (1.0 - (1.0 - u) * (1.0 - u));
        double fadeOut = clamp((life - age) / Math.max(1.0, life - spread));
        double shock = (1.0 - 0.6 * u) * fadeOut;
        double width = stomp ? 2.2 : 1.5;
        FireMesh.ring(sink, x, y + 0.1, z, 0.0, 1.0, 0.0, front, width, 0.9 + 0.6 * (1.0 - u), VIOLET, 0.75 * shock);
        FireMesh.ring(sink, x, y + 0.05, z, 0.0, 1.0, 0.0, Math.max(0.1, front - width), width * 1.6, 0.2, BLACK, 0.55 * shock);
        int steps = Math.max(24, Math.min(64, (int) (front * 5.0)));
        band(sink, x, y, z, Math.max(0.0, front * 0.6), front, 0.0, Math.PI * 2.0, FROST, 0.0, 0.22 * fadeOut, steps);
        if (u < 1.0) {
            int puffs = Math.max(8, (int) (front * 1.2));
            for (int k = 0; k < puffs; k++) {
                double a = k * Math.PI * 2.0 / puffs + FireMesh.rand(seed, k) * 0.3;
                HieArt.mist(sink, x + Math.cos(a) * front, y + 0.45, z + Math.sin(a) * front, 0.55 + 0.4 * FireMesh.rand(seed, 70 + k),
                    0.45 * (1.0 - u), age, seed + k);
            }
        }
        if (stomp) {
            int cracks = 9;
            for (int k = 0; k < cracks; k++) {
                double a = k * Math.PI * 2.0 / cracks + FireMesh.rand(seed, 200 + k) * 0.5;
                double px = x;
                double pz = z;
                double run = 0.0;
                double end = Math.min(front, reach * (0.55 + 0.4 * FireMesh.rand(seed, 210 + k)));
                for (int j = 0; run < end && j < 12; j++) {
                    double step = 1.2 + 1.3 * FireMesh.rand(seed, 300 + k * 13 + j);
                    a += (FireMesh.rand(seed, 400 + k * 13 + j) - 0.5) * 0.7;
                    step = Math.min(step, end - run);
                    double qx = px + Math.cos(a) * step;
                    double qz = pz + Math.sin(a) * step;
                    double w = 0.22 * (1.0 - run / reach);
                    stroke(sink, px, y + 0.004, pz, qx, qz, w * 3.0, VIOLET, 0.45 * fadeOut);
                    stroke(sink, px, y + 0.008, pz, qx, qz, w, BLACK, 0.95 * fadeOut);
                    px = qx;
                    pz = qz;
                    run += step;
                }
            }
            double burst = 1.0 - clamp(age / 10.0);
            if (burst > 0.0) {
                        for (int k = 0; k < 8; k++) {
                    double a = k * 0.785 + FireMesh.rand(seed, 500 + k);
                    double out = 1.0 + age * 0.35;
                    wisp(sink, x + Math.cos(a) * out, y + 0.6 + age * 0.08, z + Math.sin(a) * out, 1.1 * (0.6 + 0.4 * burst), 0.9 * burst);
                }
                    }
        }
    }

    // ------------------------------------------------------------------------------------------------------------ Absolute Zero

    /**
     * Absolute Zero breathed from its jaws at ({@code x}, {@code y}, {@code z}) along ({@code ux}, {@code uy}, {@code uz}) (unit):
     * {@code length} long, widening to {@code wide}: a cone of frost rolling out (mist balls racing along it, swelling as they go), thin
     * cold streaks through it, a pale violet glow at the jaws. {@code on} its strength (0 to 1: in and out).
     */
    public static void breath(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double length, double wide,
                              double age, double on, int seed) {
        if (on < 0.004) {
            return;
        }
        FireMesh.basis(ux, uy, uz, B);
        int puffs = 18;
        for (int k = 0; k < puffs; k++) {
            double s = ((age * 0.09 + k / (double) puffs) % 1.0);
            double reach = s * length;
            double spread = wide * 0.5 * s;
            double a = FireMesh.rand(seed, k) * 6.283 + age * 0.05;
            double off = spread * Math.sqrt(FireMesh.rand(seed, 40 + k)) * 0.8;
            double px = x + ux * reach + (B[0] * Math.cos(a) + B[3] * Math.sin(a)) * off;
            double py = y + uy * reach + (B[1] * Math.cos(a) + B[4] * Math.sin(a)) * off;
            double pz = z + uz * reach + (B[2] * Math.cos(a) + B[5] * Math.sin(a)) * off;
            double alpha = on * (1.0 - s * 0.75) * clamp(s * 8.0);
            HieArt.mist(sink, px, py, pz, 0.35 + wide * 0.28 * s, 0.6 * alpha, age, seed + k);
        }
        for (int k = 0; k < 10; k++) {
            double s = ((age * 0.14 + FireMesh.rand(seed, 80 + k)) % 1.0);
            double a = FireMesh.rand(seed, 90 + k) * 6.283;
            double off = wide * 0.4 * s * FireMesh.rand(seed, 100 + k);
            double px = x + ux * s * length + (B[0] * Math.cos(a) + B[3] * Math.sin(a)) * off;
            double py = y + uy * s * length + (B[1] * Math.cos(a) + B[4] * Math.sin(a)) * off;
            double pz = z + uz * s * length + (B[2] * Math.cos(a) + B[5] * Math.sin(a)) * off;
            FireMesh.streak(sink, px, py, pz, ux, uy, uz, 1.6, 0.07, k % 3 == 0 ? VIOLET : 0xBFE9FF, 0.8 * on * (1.0 - s));
        }
        FireMesh.shell(sink, x, y, z, 0.6, LILAC, 0.55 * on, 0.0);
        FireMesh.shell(sink, x, y, z, 1.1, VIOLET, 0.0, 0.35 * on);
    }

    static final double[] B = new double[6];

    // ------------------------------------------------------------------------------------------------------------ its frost trail

    /** A patch of frost {@code size} across on the ground where it ran, {@code age} ticks into {@code life}: pale, rimed, fading. */
    public static void frost(FireMesh.Sink sink, double x, double y, double z, double size, double age, double life, int seed) {
        double show = fade(age, life, 3.0, life * 0.4);
        if (show < 0.004) {
            return;
        }
        double turn = FireMesh.rand(seed, 1) * 6.283;
        band(sink, x, y, z, 0.0, size * 0.55, turn, turn + Math.PI * 2.0, FROST, 0.6 * show, 0.45 * show, 12);
        band(sink, x, y, z, size * 0.55, size, turn, turn + Math.PI * 2.0, 0xCFEAFB, 0.45 * show, 0.0, 12);
        if (age < 12.0) {
            HieArt.mist(sink, x, y + 0.35, z, size * 0.4, 0.35 * show * (1.0 - age / 12.0), age, seed);
        }
    }

    // ------------------------------------------------------------------------------------------------------------ Frozen Underworld

    static final double[] PILLAR = {1.0, 0.95, 0.85, 0.7, 0.5, 0.25, 0.0};

    /**
     * Frozen Underworld's domain {@code radius} round at ({@code x}, {@code y}, {@code z}) (the ground at its middle), {@code age} ticks
     * into {@code life}: a wall of violet light rising at its edge and fading upward, a ring of black runes and ice pillars round it, the
     * ground inside rimed, dark snow falling within (only round the eye, where it can be seen), all rising in over a second and gone
     * over its last two.
     */
    public static void domain(FireMesh.Sink sink, double x, double y, double z, double radius, double age, double life, int seed) {
        double show = fade(age, life, 20.0, 40.0);
        if (show < 0.004) {
            return;
        }
        double grow = smooth(age / 20.0);
        double r = radius * (0.2 + 0.8 * grow);
        int steps = Math.max(32, Math.min(96, (int) (r * 3.0)));
        double turn = age * 0.004;
        // the ground rimed and darkened inside
        double edge = r * 0.94 - 0.12;
        for (int ring = 0; ring < 6; ring++) {
            double r0 = edge * ring / 6.0;
            double r1 = edge * (ring + 1) / 6.0;
            band(sink, x, y, z, r0, r1, 0.0, Math.PI * 2.0, 0x2A2040, (0.3 + 0.2 * ring / 6.0) * show, (0.3 + 0.2 * (ring + 1) / 6.0) * show, steps);
        }
        // the wall at its edge: violet at the ground, clear 7 blocks up
        double wall = 7.0 * grow;
        int lo = FireMesh.argb(0.5 * show, VIOLET);
        int hi = FireMesh.argb(0.0, VIOLET);
        int dark = FireMesh.argb(0.6 * show, BLACK);
        for (int i = 0; i < steps; i++) {
            double p = turn + i * Math.PI * 2.0 / steps;
            double q = turn + (i + 1) * Math.PI * 2.0 / steps;
            double px = x + Math.cos(p) * r;
            double pz = z + Math.sin(p) * r;
            double qx = x + Math.cos(q) * r;
            double qz = z + Math.sin(q) * r;
            FireMesh.quad(sink, px, y, pz, dark, qx, y, qz, dark, qx, y + 1.2 * grow, qz, lo, px, y + 1.2 * grow, pz, lo);
            FireMesh.quad(sink, px, y + 1.2 * grow, pz, lo, qx, y + 1.2 * grow, qz, lo, qx, y + wall, qz, hi, px, y + wall, pz, hi);
        }
        // its runes over the ground just inside the wall
        circleRunes(sink, x, y, z, r * 0.94, turn, show, seed);
        // ice pillars round it
        int pillars = Math.max(8, (int) (r * 0.7));
        for (int k = 0; k < pillars; k++) {
            double a = -turn * 2.0 + k * Math.PI * 2.0 / pillars + FireMesh.rand(seed, 600 + k) * 0.2;
            double h = (2.0 + 2.5 * FireMesh.rand(seed, 620 + k)) * smooth((age - 4.0 - k % 5) / 8.0);
            if (h > 0.05) {
                HieArt.lathe(sink, x + Math.cos(a) * r * 0.98, y - 0.2, z + Math.sin(a) * r * 0.98, -Math.cos(a) * 0.18, 1.0, -Math.sin(a) * 0.18,
                    h, 0.45 + 0.2 * FireMesh.rand(seed, 640 + k), PILLAR, 0.9, 6, 0.85 * show, null);
            }
        }
        // dark snow falling round the eye (when the eye is within it), each flake on its own loop down
        double ex = -x;
        double ez = -z;
        if (ex * ex + ez * ez < r * r) {
            for (int k = 0; k < 140; k++) {
                double fall = (age * (0.05 + 0.03 * FireMesh.rand(seed, 1000 + k * 5)) + FireMesh.rand(seed, 1001 + k * 5)) % 1.0;
                double fx = (FireMesh.rand(seed, 1002 + k * 5) - 0.5) * 12.0;
                double fz = (FireMesh.rand(seed, 1003 + k * 5) - 0.5) * 12.0;
                double fy = 6.0 - fall * 8.0;
                double drift = Math.sin(age * 0.05 + k) * 0.3;
                FireMesh.shell(sink, fx + drift, fy, fz, 0.045 + 0.03 * FireMesh.rand(seed, 1004 + k * 5), k % 4 == 0 ? LILAC : FROST, 0.9 * show,
                    0.5 * show);
            }
        }
    }

    /** The domain's ring of runes over the ground at {@code r}. */
    static void circleRunes(FireMesh.Sink sink, double x, double y, double z, double r, double turn, double show, int seed) {
        int steps = Math.max(32, Math.min(96, (int) (r * 3.0)));
        band(sink, x, y + 0.005, z, r - 0.12, r + 0.12, 0.0, Math.PI * 2.0, BLACK, 0.9 * show, 0.9 * show, steps);
        band(sink, x, y + 0.002, z, r + 0.12, r + 0.6, 0.0, Math.PI * 2.0, VIOLET, 0.4 * show, 0.0, steps);
        int runes = Math.max(16, (int) (r * 2.5));
        for (int i = 0; i < runes; i++) {
            double a = turn + i * Math.PI * 2.0 / runes;
            double len = 0.35 * (0.6 + FireMesh.rand(seed, 800 + i));
            double lean = (FireMesh.rand(seed, 900 + i) - 0.5);
            double ca = Math.cos(a);
            double sa = Math.sin(a);
            double rr = r - 0.7;
            stroke(sink, x + ca * (rr - len) - sa * lean * len, y + 0.006, z + sa * (rr - len) + ca * lean * len,
                x + ca * (rr + len) + sa * lean * len, z + sa * (rr + len) - ca * lean * len, 0.08, BLACK, 0.9 * show);
        }
    }
}

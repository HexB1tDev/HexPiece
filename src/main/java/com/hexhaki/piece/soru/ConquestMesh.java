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
package com.hexhaki.piece.soru;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * Conquest of the Sea's look, pure (the game's client/soru/ConquestFx and the preview draw the same quads; coordinates relative to the
 * eye). The owner's gif (input/soru/one-piece-hakai-kaido-big-mom.zip), head on: from the middle out, a red core swirled with dark red, a
 * magenta band, a bright green ring, a black ring, a magenta-purple haze; white wind streaks spiralling round it all.
 *
 * <p>5.3.7: one long vortex from the blade to its point, as thick all along as it is at its point (only its neck at the blade thinner),
 * the gif's bands twisted round it in spinning stripes as a drill's flutes, its point a spinning drill bit with the red heart glowing in
 * it, wrapped in the haze, white wind racing down it to the point. 5.3.4's short tapering tornado and its burst are gone.</p>
 */
public final class ConquestMesh {
    /** The gif's colours, from the middle out (RGB): the red core, its dark swirl, magenta, green, black, the haze. */
    public static final int RED = 0xE8201A;
    public static final int DARK_RED = 0x5A0410;
    public static final int MAGENTA = 0xE22CC8;
    public static final int GREEN = 0x3DFF6E;
    public static final int BLACK = 0x0A0412;
    public static final int HAZE = 0xB43CE0;
    public static final int WIND = 0xF4FBFF;
    /** Its point, in girths; its neck at the blade (a share of its girth), grown full over this many blocks at most. */
    static final double TIP = 1.6;
    static final double NECK = 0.3;
    static final double FLARE = 5.0;
    /** One turn of its stripes every this many girths (a drill's flutes). */
    static final double PITCH = 2.6;
    /** The most rings along it. */
    static final int MOST = 64;

    private ConquestMesh() {
    }

    static double clamp(double x) {
        return Math.max(0.0, Math.min(1.0, x));
    }

    static double smooth(double x) {
        x = clamp(x);
        return x * x * (3.0 - 2.0 * x);
    }

    /**
     * How wide it is (blocks) {@code d} blocks back from its point, {@code length} long, {@code radius} its girth, {@code age} ticks old:
     * a drill's point, its whole length as thick (swells running down it to the point), its neck where it leaves the blade.
     */
    public static double girth(double d, double length, double radius, double age) {
        if (d < 0.0 || d > length || length <= 0.0) {
            return 0.0;
        }
        double tip = Math.min(TIP * radius, length * 0.45);
        double r = radius;
        if (d < tip) {
            r *= Math.pow(d / tip, 0.7);
        }
        double flare = Math.min(FLARE, length * 0.35);
        double back = length - d;
        if (back < flare) {
            r *= NECK + (1.0 - NECK) * smooth(back / flare);
        }
        return r * (1.0 + 0.06 * Math.sin(d * 0.7 + age * 0.6));
    }

    /** How long it is drawn {@code age} ticks after it left: its point's run, its tail drawn up into its point as it unwinds. */
    public static double drawnLength(double age) {
        return ConquestRules.length(age) * (1.0 - smooth(ConquestRules.unwound(age)));
    }

    /** How thick it is drawn (a share of its girth): grown out of the blade over its first ticks, thinning as it unwinds. */
    public static double drawnGirth(double age) {
        return (0.4 + 0.6 * clamp(age / 5.0)) * (1.0 - 0.5 * ConquestRules.unwound(age));
    }

    /** How strongly it is drawn: up over its first ticks, out as it unwinds. */
    public static double drawnFade(double age) {
        double u = ConquestRules.unwound(age);
        return Math.min(1.0, clamp(age / 5.0) * 1.4) * (1.0 - u * u);
    }

    /** Where its rings are, from its point back to the blade (blocks back from the point): fine round the point and the neck. */
    static int rings(double length, double radius, double[] out) {
        int n = 0;
        double tip = Math.min(TIP * radius, length * 0.45);
        double flare = Math.min(FLARE, length * 0.35);
        double[] point = {0.0, 0.04, 0.12, 0.24, 0.4, 0.6, 0.8, 1.0};
        for (double p : point) {
            out[n++] = p * tip;
        }
        double end = length - flare;
        double room = end - tip;
        int body = room <= 0.0 ? 0 : (int) Math.ceil(room / Math.max(1.0, radius * 0.4));
        body = Math.min(body, MOST - point.length - 6);
        for (int i = 1; i <= body; i++) {
            out[n++] = tip + room * i / body;
        }
        for (int i = 1; i <= 5; i++) {
            double d = Math.max(end, tip) + (length - Math.max(end, tip)) * i / 5.0;
            if (d > out[n - 1] + 1.0E-6) {
                out[n++] = d;
            }
        }
        return n;
    }

    /**
     * The vortex: its point at ({@code hx}, {@code hy}, {@code hz}) (relative to the eye), boring along ({@code dx}, {@code dy},
     * {@code dz}) (unit), {@code length} blocks long behind its point, {@code radius} round, {@code age} ticks old, {@code fade} 0 to 1,
     * its own {@code seed}.
     */
    public static void vortex(FireMesh.Sink sink, double hx, double hy, double hz, double dx, double dy, double dz, double length,
                              double radius, double age, double fade, int seed) {
        if (fade <= 0.01 || radius < 0.05 || length < 0.05) {
            return;
        }
        double[] b = new double[6];
        FireMesh.basis(dx, dy, dz, b);
        double[] at = new double[MOST];
        int n = rings(length, radius, at);
        // its body, inside out: the red and magenta heart, the green and black flutes (each its own way), then the haze
        stripes(sink, hx, hy, hz, dx, dy, dz, b, at, n, length, radius, 0.6, RED, MAGENTA, 3, 1.0, 0.55, 0.95 * fade, age, seed);
        stripes(sink, hx, hy, hz, dx, dy, dz, b, at, n, length, radius, 0.92, GREEN, BLACK, 3, -0.85, -0.4, 0.9 * fade, age, seed + 1);
        haze(sink, hx, hy, hz, dx, dy, dz, b, at, n, length, radius, age, fade, seed);
        wind(sink, hx, hy, hz, dx, dy, dz, b, length, radius, age, fade, seed);
        // sparks and lights whirled down it to its point, and its own lightning round the head of it
        SoulMotes.along(sink, hx - dx * length, hy - dy * length, hz - dz * length, hx, hy, hz, radius * 1.45, 0.06, 0xFF8AC0, GREEN, 26 + length, age, fade * near(Math.sqrt(hx * hx + hy * hy + hz * hz)),
            seed + 451);
        SoulMotes.arcs(sink, hx - dx * radius, hy - dy * radius, hz - dz * radius, radius * 1.5, 5, age, fade * near(Math.sqrt(hx * hx + hy * hy + hz * hz)), seed + 452);
        // its red heart, glowing in its point
        double tip = Math.min(TIP * radius, length * 0.45);
        double back = tip * 0.85;
        FireMesh.shell(sink, hx - dx * back, hy - dy * back, hz - dz * back, radius * 0.5, RED, 0.7 * fade, 0.0);
        FireMesh.shell(sink, hx - dx * back, hy - dy * back, hz - dz * back, radius * 0.24, 0xFFD8C8, 0.85 * fade, 0.0);
    }

    /**
     * A twisted tube {@code reach} of its girth round its axis: {@code from} and {@code to} in stripes ({@code arms} of each), one turn
     * every {@link #PITCH} girths ({@code way} its hand and pace), spinning {@code spin} radians a tick; see-through at its outline,
     * solid face on, coming out of the blade.
     */
    static void stripes(FireMesh.Sink sink, double hx, double hy, double hz, double dx, double dy, double dz, double[] b, double[] at, int n,
                        double length, double radius, double reach, int from, int to, int arms, double way, double spin, double alpha,
                        double age, int seed) {
        int around = 32;
        double[] prev = new double[around * 3];
        int[] prevC = new int[around];
        double[] cur = new double[around * 3];
        int[] curC = new int[around];
        double pitch = PITCH * radius;
        for (int j = 0; j < n; j++) {
            double d = at[j];
            double cx = hx - dx * d;
            double cy = hy - dy * d;
            double cz = hz - dz * d;
            double r = reach * girth(d, length, radius, age);
            // out of the blade: see-through where it leaves it
            double neck = smooth((length - d) / Math.min(2.0, length * 0.3));
            for (int i = 0; i < around; i++) {
                // the grid itself spirals (each column a helix down it), so the stripes run along its edges, crisp, never zigzag
                double own = i * Math.PI * 2.0 / around;
                double t = own + d / pitch * way * Math.PI * 2.0 + spin * age;
                double ox = b[0] * Math.cos(t) + b[3] * Math.sin(t);
                double oy = b[1] * Math.cos(t) + b[4] * Math.sin(t);
                double oz = b[2] * Math.cos(t) + b[5] * Math.sin(t);
                double stripe = smooth((0.5 + 0.5 * Math.cos(own * arms) - 0.25) / 0.5);
                double wob = 1.0 + 0.07 * stripe + 0.05 * FireMesh.noise(Math.cos(t) * 1.2, Math.sin(t) * 1.2, d * 0.3 - age * 0.3, seed);
                double px = cx + ox * r * wob;
                double py = cy + oy * r * wob;
                double pz = cz + oz * r * wob;
                cur[i * 3] = px;
                cur[i * 3 + 1] = py;
                cur[i * 3 + 2] = pz;
                double el = Math.max(1.0E-6, Math.sqrt(px * px + py * py + pz * pz));
                double facing = Math.min(1.0, Math.abs((ox * px + oy * py + oz * pz) / el));
                // the second colour's stripes thinner in alpha: what is inside glows through them
                curC[i] = FireMesh.argb(alpha * neck * near(el) * (0.55 + 0.45 * facing) * (0.55 + 0.45 * stripe), FireMesh.mix(to, from, stripe));
            }
            if (j > 0) {
                band(sink, prev, prevC, cur, curC, around);
            }
            double[] swap = prev;
            prev = cur;
            cur = swap;
            int[] swapC = prevC;
            prevC = curC;
            curC = swapC;
        }
    }

    /** How much of it is drawn {@code el} blocks from the eye: nothing right at it, all of it a few blocks off (its thrower sees out
     *  through the tunnel round them, as anyone it swallows does). */
    static double near(double el) {
        return 0.12 + 0.88 * smooth((el - 1.5) / 4.0);
    }

    static void band(FireMesh.Sink sink, double[] prev, int[] prevC, double[] cur, int[] curC, int around) {
        for (int i = 0; i < around; i++) {
            int k = (i + 1) % around;
            FireMesh.quad(sink, prev[i * 3], prev[i * 3 + 1], prev[i * 3 + 2], prevC[i], prev[k * 3], prev[k * 3 + 1], prev[k * 3 + 2], prevC[k],
                cur[k * 3], cur[k * 3 + 1], cur[k * 3 + 2], curC[k], cur[i * 3], cur[i * 3 + 1], cur[i * 3 + 2], curC[i]);
        }
    }

    /** The magenta-purple haze round its length, its rim lit, slowly turning. */
    static void haze(FireMesh.Sink sink, double hx, double hy, double hz, double dx, double dy, double dz, double[] b, double[] at, int n,
                     double length, double radius, double age, double fade, int seed) {
        int around = 24;
        double[] prev = new double[around * 3];
        int[] prevC = new int[around];
        double[] cur = new double[around * 3];
        int[] curC = new int[around];
        for (int j = 0; j < n; j++) {
            double d = at[j];
            double r = 1.22 * girth(d, length, radius, age) + radius * 0.05 * smooth(d / radius);
            double cx = hx - dx * d;
            double cy = hy - dy * d;
            double cz = hz - dz * d;
            double neck = smooth((length - d) / Math.min(2.0, length * 0.3));
            for (int i = 0; i < around; i++) {
                double t = i * Math.PI * 2.0 / around + age * 0.12 + d * 0.15;
                double ox = b[0] * Math.cos(t) + b[3] * Math.sin(t);
                double oy = b[1] * Math.cos(t) + b[4] * Math.sin(t);
                double oz = b[2] * Math.cos(t) + b[5] * Math.sin(t);
                double wob = 1.0 + 0.08 * FireMesh.noise(Math.cos(t) * 1.4, Math.sin(t) * 1.4, d * 0.25 - age * 0.2, seed);
                double px = cx + ox * r * wob;
                double py = cy + oy * r * wob;
                double pz = cz + oz * r * wob;
                cur[i * 3] = px;
                cur[i * 3 + 1] = py;
                cur[i * 3 + 2] = pz;
                double el = Math.max(1.0E-6, Math.sqrt(px * px + py * py + pz * pz));
                double facing = Math.min(1.0, Math.abs((ox * px + oy * py + oz * pz) / el));
                double edge = 1.0 - facing;
                // see-through face on, lit at its outline (a glowing aura, never a solid tube)
                curC[i] = FireMesh.argb(fade * neck * near(el) * (0.08 + 0.42 * edge * edge), HAZE);
            }
            if (j > 0) {
                band(sink, prev, prevC, cur, curC, around);
            }
            double[] swap = prev;
            prev = cur;
            cur = swap;
            int[] swapC = prevC;
            prevC = curC;
            curC = swapC;
        }
    }

    /** White wind streaks racing down it from the blade to its point, spiralling round it. */
    static void wind(FireMesh.Sink sink, double hx, double hy, double hz, double dx, double dy, double dz, double[] b, double length,
                     double radius, double age, double fade, int seed) {
        int streaks = Math.min(14, 5 + (int) (length / 5.0));
        int steps = 14;
        double span = Math.min(length * 0.8, 6.0 + radius);
        double run = length + span;
        double[] px = new double[(steps + 1) * 6];
        for (int k = 0; k < streaks; k++) {
            double phase = k * Math.PI * 2.0 / streaks + FireMesh.rand(seed, 40 + k) * 2.0;
            double width = radius * (0.07 + 0.05 * FireMesh.rand(seed, 70 + k));
            // where its front is (blocks back from the point): racing down to the point, about a block a tick, round and round
            double u = FireMesh.rand(seed, 50 + k) + age * 1.0 / run;
            double front = length - (u - Math.floor(u)) * run;
            for (int i = 0; i <= steps; i++) {
                double v = i / (double) steps;
                double d = front + span * v;
                double dd = Math.max(0.0, Math.min(length, d));
                double t = phase + dd / (PITCH * radius * 1.2) * Math.PI * 2.0 + age * 0.35;
                double r = 1.04 * girth(dd, length, radius, age) + radius * 0.04;
                double ox = b[0] * Math.cos(t) + b[3] * Math.sin(t);
                double oy = b[1] * Math.cos(t) + b[4] * Math.sin(t);
                double oz = b[2] * Math.cos(t) + b[5] * Math.sin(t);
                double cx = hx - dx * dd + ox * r;
                double cy = hy - dy * dd + oy * r;
                double cz = hz - dz * dd + oz * r;
                double w = width * Math.sin(Math.PI * v);
                px[i * 6] = cx - dx * w;
                px[i * 6 + 1] = cy - dy * w;
                px[i * 6 + 2] = cz - dz * w;
                px[i * 6 + 3] = cx + dx * w;
                px[i * 6 + 4] = cy + dy * w;
                px[i * 6 + 5] = cz + dz * w;
            }
            for (int i = 0; i < steps; i++) {
                double d0 = front + span * i / (double) steps;
                double d1 = front + span * (i + 1) / (double) steps;
                if (d1 < 0.0 || d0 > length) {
                    continue; // off its ends
                }
                int j = i + 1;
                double e0 = Math.sqrt(px[i * 6] * px[i * 6] + px[i * 6 + 1] * px[i * 6 + 1] + px[i * 6 + 2] * px[i * 6 + 2]);
                double e1 = Math.sqrt(px[j * 6] * px[j * 6] + px[j * 6 + 1] * px[j * 6 + 1] + px[j * 6 + 2] * px[j * 6 + 2]);
                int c0 = FireMesh.argb(fade * near(e0) * 0.85 * Math.sin(Math.PI * i / (double) steps), WIND);
                int c1 = FireMesh.argb(fade * near(e1) * 0.85 * Math.sin(Math.PI * (j) / (double) steps), WIND);
                FireMesh.quad(sink, px[i * 6], px[i * 6 + 1], px[i * 6 + 2], c0, px[i * 6 + 3], px[i * 6 + 4], px[i * 6 + 5], c0,
                    px[j * 6 + 3], px[j * 6 + 4], px[j * 6 + 5], c1, px[j * 6], px[j * 6 + 1], px[j * 6 + 2], c1);
            }
        }
    }
}

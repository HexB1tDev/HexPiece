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
package com.hexhaki.piece.haki;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * The shapes of a held Conqueror's release, pure ({@link ReleaseRules} has its times, client/haki/ReleaseFx draws it): {@link #gather} the
 * stones of the ground broken loose and hanging round whoever holds it, the air drawn in toward them, {@link #burst} the moment it goes
 * off: the stones pulled in and flung out, a dark heart in a white flash, domes and tilted rings of pressure in the will's colour, a wall
 * of it racing out, sparks of the will sinking after. The lightning is the release's own (client/haki/HakiBolts), the dust GustArt's.
 */
public final class ReleaseArt {
    static final int STONES = 34;
    static final int PALE = 0xFFF6EE;
    private static final double TURN = Math.PI * 2.0;

    private ReleaseArt() {
    }

    private static double clamp(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }

    private static double smooth(double v) {
        double t = clamp(v);
        return t * t * (3.0 - 2.0 * t);
    }

    /** How many of the stones a detail of {@code quality} draws. */
    static int stones(double quality) {
        return (int) Math.round(STONES * Math.max(0.45, Math.min(1.0, quality)));
    }

    /** Stone {@code i} as it hangs, {@code fill} of the charge, {@code clock} ticks: {x, y, z off the feet, size}; size 0: still in the ground. */
    static double[] stone(int i, int seed, double fill, double clock, double[] out) {
        int s = seed * 31 + i * 7;
        double breaks = 0.62 * i / STONES;
        double loose = smooth((fill - breaks) / 0.22);
        double far = 1.35 + 2.7 * Math.sqrt(FireMesh.rand(s, 2));
        double round = i * 2.399963 + FireMesh.rand(s, 1) + clock * 0.006 * (0.5 + FireMesh.rand(s, 3));
        double tremble = (0.01 + 0.035 * fill) * Math.sin(clock * 2.3 + i * 1.7);
        double high = loose * (0.35 + 2.5 * FireMesh.rand(s, 4) * (0.45 + 0.55 * fill)) + 0.07 * loose * Math.sin(clock * 0.09 + i);
        out[0] = Math.cos(round) * far + tremble;
        out[1] = high - 0.1 * (1.0 - loose);
        out[2] = Math.sin(round) * far - tremble;
        out[3] = loose <= 0.0 ? 0.0 : (0.09 + 0.3 * FireMesh.rand(s, 5) * FireMesh.rand(s, 6)) * (0.4 + 0.6 * loose);
        return out;
    }

    private static final double[] AT = new double[4];
    /** A stone never fills more of the view than this (its size over how far it is), and is not drawn right before the eyes. */
    static final double WIDE = 0.11;
    static final double CLEAR = 1.3;

    private static void rock(FireMesh.Sink sink, double x, double y, double z, double size, double spin, int seed, int rgb) {
        double far = Math.sqrt(x * x + y * y + z * z);
        if (far > CLEAR) {
            FireMesh.shard(sink, x, y, z, Math.min(size, far * WIDE) * Math.min(1.0, (far - CLEAR) / 0.5), spin, seed, rgb, 1.0);
        }
    }

    /**
     * The charge: the ground's stones hanging round ({@code x}, {@code gy}, {@code z}) (the feet; the camera at the origin), {@code fill} of
     * it full, {@code clock} ticks along; {@code rgb} the will's colour, {@code ground} the colours of the blocks about ({@code stone}s only
     * where there is ground: {@code grounded}).
     */
    public static void gather(FireMesh.Sink sink, double x, double gy, double z, double chest, double fill, double clock, int rgb, int[] ground,
                              boolean grounded, int seed) {
        if (fill <= 0.0) {
            return;
        }
        if (grounded) {
            int n = stones(FireMesh.quality);
            for (int i = 0; i < n; i++) {
                double[] p = stone(i, seed, fill, clock, AT);
                if (p[3] > 0.0) {
                    rock(sink, x + p[0], gy + p[1], z + p[2], p[3], clock * (0.02 + 0.03 * FireMesh.rand(seed + i, 8)), seed + i * 13,
                        ground[i % ground.length]);
                }
            }
        }
        // the air drawn in to the chest, breath after breath, quicker as it fills
        double beat = clock / (30.0 - 16.0 * fill);
        for (int k = 0; k < 2; k++) {
            double t = beat + 0.5 * k - Math.floor(beat + 0.5 * k);
            double r = 2.9 * (1.0 - t * t) + 0.5;
            FireMesh.shell(sink, x, gy + chest, z, r, rgb, 0.0, (0.04 + 0.13 * fill) * Math.sin(Math.PI * t));
        }
    }

    /** How far a flung stone has come {@code u} ticks on: {along, up} (blocks), off ground {@code high} under where it hung. */
    static void flung(double along, double up, double high, double u, double[] out) {
        double drag = 0.055;
        out[0] = along / drag * (1.0 - Math.exp(-drag * u));
        double y = high + up * u - 0.045 * u * u;
        if (y < 0.0) {
            // down: one low hop, then still
            double lands = (up + Math.sqrt(up * up + 0.18 * Math.max(0.0, high))) / 0.09;
            double hop = u - lands;
            double again = 0.32 * Math.min(0.5, up * 0.5 + 0.12);
            double low = again * hop - 0.045 * hop * hop;
            double still = Math.min(u, lands + again / 0.045);
            out[0] = along / drag * (1.0 - Math.exp(-drag * still));
            y = Math.max(0.0, low);
        }
        out[1] = y;
    }

    private static final double[] FLIES = new double[2];

    /**
     * The release {@code age} ticks after G was let go: {@code radius} blocks out, {@code power} its charge (0 to 1), {@code rgb} the will's
     * colour and {@code core} its dark one; the stones as they hung at {@code fill} of the charge, {@code hung} ticks along, when it was
     * let go; the rest as {@link #gather}.
     */
    public static void burst(FireMesh.Sink sink, double x, double gy, double z, double chest, double age, double radius, double power,
                             double fill, double hung, int rgb, int core, int[] ground, boolean grounded, int seed) {
        double life = ReleaseRules.life(power);
        if (age < 0.0 || age > life) {
            return;
        }
        double pw = clamp(power);
        double cy = gy + chest;
        double u = age - ReleaseRules.DRAWN;
        if (grounded) {
            stones(sink, x, gy, z, chest, age, u, life, pw, fill, hung, ground, seed);
        }
        if (u < 0.0) {
            // drawn in: the air closing on the chest, a dark heart swelling in it
            double t = age / ReleaseRules.DRAWN;
            FireMesh.shell(sink, x, cy, z, 4.6 - 3.9 * smooth(t), rgb, 0.0, 0.35 + 0.4 * t);
            FireMesh.shell(sink, x, cy, z, 2.6 - 2.0 * smooth(t), PALE, 0.0, 0.5 * t);
            FireMesh.shell(sink, x, cy, z, 0.3 + 0.55 * t, core, 0.85 * t, 0.0);
            return;
        }
        // the flash, and the dark heart in it a moment longer
        double flash = clamp(1.0 - u / 5.0);
        if (flash > 0.0) {
            double r = 1.3 + (1.5 + 2.2 * pw) * Math.sqrt(u);
            FireMesh.shell(sink, x, cy, z, r, FireMesh.mix(rgb, PALE, 0.8), 0.8 * flash * flash, 0.0);
            FireMesh.shell(sink, x, cy, z, r * 1.7, rgb, 0.4 * flash * flash, 0.0);
            FireMesh.shell(sink, x, cy, z, 0.85 + 0.25 * u, core, 0.8 * flash, 0.0);
        }
        double out = ReleaseRules.front(age, radius);
        double fades = clamp(1.0 - u / (ReleaseRules.SWEEP + 5.0));
        // the domes: the will's colour, a dark one close behind it, a thin pale one ahead of both
        FireMesh.vast(sink, x, cy, z, out, rgb, 0.02 * fades, 0.62 * Math.pow(fades, 0.8));
        FireMesh.vast(sink, x, cy, z, out * 0.86, core, 0.0, 0.45 * fades);
        FireMesh.vast(sink, x, cy, z, out * 1.03, PALE, 0.0, 0.4 * clamp(1.0 - u / 7.0));
        // tilted rings of pressure through the air, each its own way over
        int rings = pw > 0.6 ? 3 : 2;
        for (int k = 0; k < rings; k++) {
            double way = FireMesh.rand(seed, 40 + k) * TURN;
            double over = Math.toRadians(9.0 + 13.0 * k);
            double t = clamp((u - k * 1.6) / (ReleaseRules.SWEEP + 3.0));
            if (t <= 0.0 || t >= 1.0) {
                continue;
            }
            double r = radius * (0.95 - 0.2 * k) * (1.0 - (1.0 - t) * (1.0 - t));
            double thin = (1.0 - t) * (0.55 - 0.08 * k);
            FireMesh.ring(sink, x, cy + 0.4 * k, z, Math.sin(over) * Math.cos(way), Math.cos(over), Math.sin(over) * Math.sin(way), r,
                0.8 + r * 0.13, 0.25 + r * 0.05, k == 1 ? FireMesh.mix(rgb, PALE, 0.55) : rgb, thin);
        }
        wall(sink, x, gy, z, out, u, pw, fades, rgb, seed);
        double quality = FireMesh.quality;
        FireMesh.quality = quality * 0.5; // specks: round enough with the fewest faces
        try {
            sparks(sink, x, cy, z, u, life, pw, rgb, (int) Math.round((10 + 18 * pw) * Math.max(0.4, Math.min(1.0, quality))), seed);
        } finally {
            FireMesh.quality = quality;
        }
    }

    /** The stones: pulled in a little as the will is drawn in, then flung out every way, tumbling, landing, crumbling away. */
    private static void stones(FireMesh.Sink sink, double x, double gy, double z, double chest, double age, double u, double life, double pw,
                               double fill, double hung, int[] ground, int seed) {
        double gone = clamp((life - age) / 12.0);
        int n = stones(FireMesh.quality);
        for (int i = 0; i < n; i++) {
            double[] p = stone(i, seed, fill, hung, AT);
            if (p[3] <= 0.0) {
                continue;
            }
            double far = Math.hypot(p[0], p[2]);
            double wx = p[0] / far;
            double wz = p[2] / far;
            double in = 0.3 * smooth(clamp(age / ReleaseRules.DRAWN));
            double r = far * (1.0 - in);
            double y = p[1] + (chest - p[1]) * in * 0.6;
            double spin = hung * (0.02 + 0.03 * FireMesh.rand(seed + i, 8));
            if (u > 0.0) {
                int s = seed * 17 + i;
                flung((0.55 + 1.1 * FireMesh.rand(s, 1)) * (0.5 + 0.8 * pw), 0.12 + 0.42 * FireMesh.rand(s, 2) * (0.5 + 0.5 * pw), y, u, FLIES);
                r += FLIES[0];
                y = FLIES[1];
                spin += FLIES[0] * 0.55;
            }
            rock(sink, x + wx * r, gy + y + p[3] * 0.25, z + wz * r, p[3] * (1.0 + 0.5 * pw) * gone, spin, seed + i * 13,
                ground[i % ground.length]);
        }
    }

    static final int WALL = 40;

    /** The front itself, seen from inside it too: a low wall of pressure racing out, uneven along its top, clear there and clear at its foot. */
    private static void wall(FireMesh.Sink sink, double x, double gy, double z, double out, double u, double pw, double fades, int rgb, int seed) {
        double alpha = (0.2 + 0.22 * pw) * fades;
        if (alpha < 0.01 || out < 1.5) {
            return;
        }
        double tall = (1.4 + 3.0 * pw) * (0.5 + 0.5 * fades) * Math.min(1.0, 0.35 + out / 18.0);
        int mid = FireMesh.argb(alpha, FireMesh.mix(rgb, PALE, 0.35));
        int clear = FireMesh.argb(0.0, rgb);
        double lean = 0.45 + out * 0.03;
        for (int i = 0; i < WALL; i++) {
            double a = i * TURN / WALL;
            double b = (i + 1) * TURN / WALL;
            double ha = tall * (0.65 + 0.35 * Math.sin(a * 5.0 + seed + u * 0.35) * Math.sin(a * 3.0 - u * 0.2));
            double hb = tall * (0.65 + 0.35 * Math.sin(b * 5.0 + seed + u * 0.35) * Math.sin(b * 3.0 - u * 0.2));
            double ax = Math.cos(a);
            double az = Math.sin(a);
            double bx = Math.cos(b);
            double bz = Math.sin(b);
            double waist = 0.38;
            FireMesh.quad(sink, x + ax * out, gy + 0.35, z + az * out, clear, x + ax * (out + lean * 0.4), gy + 0.35 + ha * waist, z + az * (out + lean * 0.4), mid,
                x + bx * (out + lean * 0.4), gy + 0.35 + hb * waist, z + bz * (out + lean * 0.4), mid, x + bx * out, gy + 0.35, z + bz * out, clear);
            FireMesh.quad(sink, x + ax * (out + lean * 0.4), gy + 0.35 + ha * waist, z + az * (out + lean * 0.4), mid, x + ax * (out + lean), gy + 0.35 + ha,
                z + az * (out + lean), clear, x + bx * (out + lean), gy + 0.35 + hb, z + bz * (out + lean), clear, x + bx * (out + lean * 0.4),
                gy + 0.35 + hb * waist, z + bz * (out + lean * 0.4), mid);
        }
    }

    /** What is left of the will in the air: small sparks thrown wide, hanging, sinking, going out one by one. */
    private static void sparks(FireMesh.Sink sink, double x, double cy, double z, double u, double life, double pw, int rgb, int n, int seed) {
        for (int i = 0; i < n; i++) {
            int s = seed * 13 + 900 + i;
            double ends = (0.45 + 0.55 * FireMesh.rand(s, 1)) * (life - ReleaseRules.DRAWN);
            double left = clamp((ends - u) / (ends * 0.6));
            if (left <= 0.0) {
                continue;
            }
            double a = i * 2.399963 + FireMesh.rand(s, 2);
            double tilt = -0.15 + 1.0 * FireMesh.rand(s, 3);
            double way = (2.5 + (6.0 + 9.0 * pw) * FireMesh.rand(s, 4)) * (1.0 - Math.exp(-u * 0.16));
            double sinks = 0.0016 * u * u;
            double px = x + Math.cos(a) * Math.cos(tilt) * way + 0.12 * Math.sin(u * 0.13 + i);
            double py = cy + Math.sin(tilt) * way - sinks;
            double pz = z + Math.sin(a) * Math.cos(tilt) * way + 0.12 * Math.cos(u * 0.11 + i);
            double flicker = 0.75 + 0.25 * Math.sin(u * 1.1 + i * 2.0);
            FireMesh.shell(sink, px, py, pz, 0.13 * flicker, rgb, 0.75 * left, 0.0);
            FireMesh.shell(sink, px, py, pz, 0.05, PALE, 0.9 * left, 0.2 * left);
        }
    }
}

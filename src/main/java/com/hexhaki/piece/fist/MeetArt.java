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
package com.hexhaki.piece.fist;

import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.gura.QuakeArt;
import com.hexhaki.piece.haki.GustArt;
import com.hexhaki.piece.lucci.FangArt;

/**
 * Two fists against each other, drawn in 3D (pure: client/fist/MeetFx draws it, tools/preview/KingShots renders it): a white heart where the
 * knuckles meet; round it a sphere of the two Hakis, each side's in its own colour, the winning one's half swallowing the other as the bar
 * moves; the air torn round it in rings that never close; sparks off the knuckles. The lightning, the ground and its stones are the other
 * clashes' own (client/haki/HakiBolts, clash/WillStones).
 */
public final class MeetArt {
    private static final double TURN = Math.PI * 2.0;
    private static final double[] B = new double[6];
    /** The sphere's rows from A's pole to B's, and its columns. */
    private static final int ROWS = 18;
    private static final int COLUMNS = 34;

    private MeetArt() {
    }

    private static double unit(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }

    /** The sphere's radius (blocks), {@code age} ticks after the fists met, {@code might} (clash/ClashMight). */
    public static double radius(double age, double might) {
        double open = 1.0 - Math.pow(1.0 - unit(age / 7.0), 3.0);
        double over = age < 14.0 ? 0.16 * Math.sin(Math.PI * unit(age / 14.0)) : 0.0;
        return (0.95 + 0.75 * Math.min(1.6, might)) * (open + over) * (1.0 + 0.045 * Math.sin(age * 1.3) + 0.03 * Math.sin(age * 2.9));
    }

    /**
     * The fists held against each other at ({@code x}, {@code y}, {@code z}) (the camera at the origin), ({@code ux}, {@code uy}, {@code uz})
     * (unit) from A to B; {@code v} the bar (1: A's won), {@code swell} 0 to 1 how far the end has come (the winner's colour takes it all).
     */
    public static void held(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double age, double v, double swell, double might,
                            int rgbA, int coreA, int rgbB, int coreB, int seed) {
        if (age < 0.0) {
            return;
        }
        double r = radius(age, might) * (1.0 + 0.5 * swell * swell);
        double beat = 0.85 + 0.15 * Math.sin(age * 2.1);
        // the heart
        double flash = age < 8.0 ? 1.0 - age / 8.0 : 0.0;
        FireMesh.shell(sink, x, y, z, (0.2 + 0.1 * might) * beat * (1.0 + 2.2 * flash), 0xFFFFFF, 0.95, 0.25);
        FireMesh.shell(sink, x, y, z, (0.38 + 0.16 * might) * (1.0 + 1.6 * flash), FireMesh.mix(FireMesh.mix(rgbA, rgbB, 0.5 - 0.5 * v), 0xFFFFFF, 0.45), 0.5 + 0.3 * flash, 0.1);
        sphere(sink, x, y, z, ux, uy, uz, r, age, seam(v, swell), 1.0, rgbA, coreA, rgbB, coreB, seed);
        FireMesh.basis(ux, uy, uz, B);
        // the air torn round it: rings opening off the seam again and again, each a little on its own side
        for (int k = 0; k < 4; k++) {
            double cycle = 11.0;
            double phase = age + k * cycle / 4.0;
            double t = phase % cycle / cycle;
            int s = seed * 37 + k * 11 + (int) Math.floor(phase / cycle) * 71;
            double side = (k & 1) == 0 ? -1.0 : 1.0;
            int[] lit = side < 0.0 ? GustArt.lit(rgbA, coreA) : GustArt.lit(rgbB, coreB);
            double out = r * (0.9 + (1.3 + 0.7 * might) * (1.0 - Math.pow(1.0 - t, 2.2)));
            for (int i = 0; i < 2; i++) {
                GustArt.torn(sink, x + ux * side * 0.3 * r, y + uy * side * 0.3 * r, z + uz * side * 0.3 * r, ux * side, uy * side, uz * side, out,
                    TURN * (i + FireMesh.rand(s, i)) / 2.0, TURN * (0.16 + 0.16 * FireMesh.rand(s, i + 3)), 0.3 * out, 0.2 * out, lit,
                    0.7 * Math.pow(1.0 - t, 1.3) * Math.min(1.0, t * 6.0), s + i);
            }
        }
        // sparks off the knuckles
        int sparks = FangArt.many(8 + 8 * might);
        for (int i = 0; i < sparks; i++) {
            double cycle = 8.0;
            double phase = age + i * cycle / sparks;
            double t = phase % cycle / cycle;
            int s = seed * 53 + i * 3 + (int) Math.floor(phase / cycle) * 89;
            double a = TURN * FireMesh.rand(s, 1);
            double lean = 0.7 * (FireMesh.rand(s, 2) - 0.5);
            double dx = B[0] * Math.cos(a) + B[3] * Math.sin(a) + ux * lean;
            double dy = B[1] * Math.cos(a) + B[4] * Math.sin(a) + uy * lean;
            double dz = B[2] * Math.cos(a) + B[5] * Math.sin(a) + uz * lean;
            double far = r * (0.4 + 1.9 * t) * (0.7 + 0.6 * FireMesh.rand(s, 4));
            FireMesh.streak(sink, x + dx * far, y + dy * far - 0.6 * t * t, z + dz * far, dx, dy - 0.8 * t, dz, 0.45 * (1.0 - 0.6 * t), 0.045, FireMesh.mix((i & 1) == 0 ? rgbA : rgbB, 0xFFFFFF, 0.55),
                1.0 - t);
        }
    }

    /** The share of the way from A's pole to B's that is A's, with the bar at {@code v} and the end {@code swell} of the way here. */
    public static double seam(double v, double swell) {
        return unit(0.5 + 0.42 * v + (v >= 0.0 ? 0.3 : -0.3) * swell);
    }

    /**
     * A sphere of two Hakis of radius {@code r}: A's half and B's, their seam (at {@code seam} of the way from A's pole) burning white.
     * {@code strength} 1: as dense as it is between two fists.
     */
    public static void sphere(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double r, double age, double seam, double strength,
                              int rgbA, int coreA, int rgbB, int coreB, int seed) {
        FireMesh.basis(ux, uy, uz, B);
        double[] pts = new double[(ROWS + 1) * (COLUMNS + 1) * 3];
        int[] col = new int[(ROWS + 1) * (COLUMNS + 1)];
        double view = Math.max(1.0E-6, Math.sqrt(x * x + y * y + z * z));
        for (int i = 0; i <= ROWS; i++) {
            double s = i / (double) ROWS;
            double e = Math.PI * s;
            for (int j = 0; j <= COLUMNS; j++) {
                double a = TURN * (j % COLUMNS) / COLUMNS;
                double wave = 1.0 + 0.05 * FireMesh.noise(Math.cos(a) * 1.7 + age * 0.09, s * 4.0, Math.sin(a) * 1.7 - age * 0.07, seed);
                double along = -Math.cos(e);
                double out = Math.sin(e);
                double nx = ux * along + (B[0] * Math.cos(a) + B[3] * Math.sin(a)) * out;
                double ny = uy * along + (B[1] * Math.cos(a) + B[4] * Math.sin(a)) * out;
                double nz = uz * along + (B[2] * Math.cos(a) + B[5] * Math.sin(a)) * out;
                int at = i * (COLUMNS + 1) + j;
                pts[at * 3] = x + nx * r * wave;
                pts[at * 3 + 1] = y + ny * r * wave;
                pts[at * 3 + 2] = z + nz * r * wave;
                // seen thin in the middle and thick at its edge
                double facing = Math.abs(nx * x + ny * y + nz * z) / view;
                double rim = Math.pow(1.0 - unit(facing), 1.7);
                double streak = 0.6 + 0.4 * FireMesh.noise(Math.cos(a) * 3.0, s * 7.0 - age * 0.35 * (s < seam ? 1.0 : -1.0), Math.sin(a) * 3.0, seed + 5);
                double line = Math.exp(-Math.pow((s - seam) * 11.0, 2.0)); // the seam burns white
                int rgb = s < seam ? FireMesh.mix(rgbA, coreA, 0.25 * (1.0 - streak)) : FireMesh.mix(rgbB, coreB, 0.25 * (1.0 - streak));
                rgb = FireMesh.mix(rgb, 0xFFFFFF, Math.min(0.85, 0.8 * line + 0.18 * rim));
                col[at] = FireMesh.argb(unit(((0.13 + 0.52 * rim) * streak + 0.4 * line) * strength) * unit(age / 2.0), rgb);
            }
        }
        double[] q = new double[12];
        int[] c = new int[4];
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLUMNS; j++) {
                int[] at = {i * (COLUMNS + 1) + j, i * (COLUMNS + 1) + j + 1, (i + 1) * (COLUMNS + 1) + j + 1, (i + 1) * (COLUMNS + 1) + j};
                for (int k = 0; k < 4; k++) {
                    System.arraycopy(pts, at[k] * 3, q, k * 3, 3);
                    c[k] = col[at[k]];
                }
                sink.quad(q, c);
            }
        }
    }

    /** How long what a kick off the ground leaves is seen (ticks). */
    public static final double KICKS = 24.0;

    /**
     * The ground kicked at the feet ({@code x}, {@code y}, {@code z}) by somebody facing ({@code ux}, {@code uz}): {@code hard} 1 the launch,
     * less a landing. A bank of dust, and at a launch the air burst open behind him.
     */
    public static void kick(FireMesh.Sink sink, double x, double y, double z, double ux, double uz, double age, double hard, double might, int rgb, int core, int seed) {
        if (age <= 0.0 || age >= KICKS) {
            return;
        }
        int puffs = FangArt.many(3 + 4 * hard);
        double size = 0.55 + 0.45 * hard;
        for (int k = 0; k < puffs; k++) {
            int s = seed * 29 + k;
            double lasts = (9.0 + 8.0 * FireMesh.rand(s, 1)) * size;
            double t = age / lasts;
            if (t >= 1.0) {
                continue;
            }
            // most of it thrown out behind him, some to the sides
            double aside = (FireMesh.rand(s, 2) - 0.5) * 2.4;
            double go = (0.25 + (1.1 + 0.9 * FireMesh.rand(s, 3)) * (1.0 - (1.0 - t) * (1.0 - t))) * size;
            double bx = -ux * Math.cos(aside) - uz * Math.sin(aside);
            double bz = -uz * Math.cos(aside) + ux * Math.sin(aside);
            double r = (0.17 + 0.18 * FireMesh.rand(s, 4)) * size * (0.5 + 1.1 * Math.sqrt(t)) * (1.0 - t * t * t);
            FireMesh.cloud(sink, x + bx * go, y + 0.08 + 0.45 * t * FireMesh.rand(s, 5) * size, z + bz * go, r, 0.42, 0xE8DCC2, 0xC9B896, 0x9A8768, 1.0, age, s);
        }
        if (hard < 0.8 || age > 11.0) {
            return;
        }
        double t = age / 11.0;
        double open = 1.0 - Math.pow(1.0 - t, 3.0);
        int[] lit = GustArt.lit(rgb, core);
        for (int ring = 0; ring < 2; ring++) {
            double radius = (0.45 + (1.5 - 0.5 * ring + 0.4 * might) * open) * (ring == 0 ? 1.0 : 0.8);
            double back = 0.35 + (0.9 + 0.7 * ring) * open;
            for (int i = 0; i < 2; i++) {
                GustArt.torn(sink, x - ux * back, y + 0.95, z - uz * back, -ux, 0.0, -uz, radius, TURN * (i / 2.0 + FireMesh.rand(seed + ring, i)), TURN * (0.36 + 0.1 * FireMesh.rand(seed, i + 5)),
                    0.42 * radius, 0.3 * radius, lit, 0.95 * Math.pow(1.0 - t, 1.2), seed + ring * 7 + i);
            }
        }
    }

    /**
     * The air pressed together before somebody charging, his feet at ({@code x}, {@code y}, {@code z}), along ({@code ux}, {@code uz}): torn arcs
     * opening round his shoulders, tighter and brighter the nearer the blow; {@code far} 0 to 1 the way there.
     */
    public static void wave(FireMesh.Sink sink, double x, double y, double z, double ux, double uz, double far, double time, double might, int rgb, int core, int seed) {
        double shown = Math.min(1.0, far * 5.0) * (0.55 + 0.45 * far);
        int[] lit = GustArt.lit(rgb, core);
        for (int k = 0; k < 3; k++) {
            double cycle = 5.0;
            double phase = time + k * cycle / 3.0;
            double t = phase % cycle / cycle;
            int s = seed * 41 + k * 13 + (int) Math.floor(phase / cycle) * 67;
            double ahead = 0.85 - 1.5 * t;
            double radius = (0.28 + (0.75 + 0.2 * might) * Math.pow(t, 0.7)) * (1.1 - 0.25 * far);
            for (int i = 0; i < 2; i++) {
                GustArt.torn(sink, x + ux * ahead, y + 1.15, z + uz * ahead, ux, 0.0, uz, radius, TURN * (i / 2.0 + FireMesh.rand(s, 1)), TURN * (0.2 + 0.14 * FireMesh.rand(s, i + 2)),
                    0.3 * radius, 0.55 * radius, lit, 0.8 * shown * Math.sin(Math.PI * Math.min(1.0, 0.12 + t)), s + i);
            }
        }
    }

    /** How wide the stones circle (blocks) round two who leap {@code apart} from each other: out beyond both, never in the way of the charge. */
    public static double round(double apart) {
        return Math.max(5.0, apart / 2.0 + 3.6);
    }

    /** How wide the ground breaks up under them (blocks). */
    public static double broken(double might) {
        return 1.9 + 1.0 * Math.min(1.6, might);
    }

    /**
     * The ground under the two of them at ({@code x}, {@code y}, {@code z}), broken by the meeting: its slabs heaved up round them, shuddering
     * for as long as they hold, dropping {@code burst} ticks after it ends (below 0: not yet). {@code heights}, {@code ground}: as
     * gura/QuakeArt.blow has them, for its blowSlab(seed, k, {@link #broken}).
     */
    public static void floor(FireMesh.Sink sink, double x, double y, double z, double might, double age, double burst, int seed, double[] heights, int[] ground) {
        double falls = burst < 0.0 ? 0.0 : unit((burst - 6.0) / 12.0);
        if (age < 0.0 || falls >= 1.0) {
            return;
        }
        double radius = broken(might);
        for (int k = 0; k < QuakeArt.BLOW_SLABS; k++) {
            double h = heights == null ? 0.0 : k < heights.length ? heights[k] : Double.NaN;
            double[] p = QuakeArt.blowSlab(seed, k, radius);
            double since = age - p[1] / 2.0 - FireMesh.rand(seed, 700 + k);
            if (Double.isNaN(h) || since <= 0.0) {
                continue;
            }
            double t = unit(since / 5.0);
            double up = (t * (1.0 + 0.7 * Math.sin(Math.PI * t))) * (1.0 - falls * falls);
            double tilt = (0.24 + 0.16 * Math.min(1.6, might)) * (0.7 + 0.6 * FireMesh.rand(seed, 740 + k)) * up + 0.02 * Math.sin(age * 2.3 + k * 2.1) * (1.0 - falls);
            int top = ground == null || ground.length == 0 ? 0x7A7064 : ground[(k * 2) % ground.length] & 0xFFFFFF;
            int side = ground == null || ground.length == 0 ? 0x5C554C : ground[(k * 2 + 1) % ground.length] & 0xFFFFFF;
            QuakeArt.slab(sink, x, y + h, z, p[0], p[1], p[2], p[3], tilt, 0.05 + 0.3 * (1.0 - unit(up)), 0.35 + 0.2 * FireMesh.rand(seed, 760 + k), top, side, seed + k * 17);
        }
    }
}

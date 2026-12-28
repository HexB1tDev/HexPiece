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
import com.hexhaki.piece.haki.GustArt;
import com.hexhaki.piece.lucci.FangArt;

/**
 * Kingbreaker drawn in 3D (pure: FireMesh's quads; client/fist/KingFx draws it, tools/preview/KingShots renders it):
 * <ul>
 *   <li>held: a light the fist sits in, bands of pressed air winding up the forearm onto it, and once full a ring thrown off it beat by beat;</li>
 *   <li>thrown: a flash off the knuckles, then the punch itself driven on through the air: blunt fronts of pressure one inside another, and,
 *   wherever they have been, a ring of struck air bursting open round their line and hanging there a moment; streaks along the cone.</li>
 * </ul>
 * The coat gives its colours: none is bare air; Armament's is black over a violet sheen; Ryou's the player's will. Nothing runs along the
 * ground (what breaks of it, the server breaks: server/Kingbreaker).
 */
public final class KingArt {
    /** Bare air's colours, and Armament's. */
    static final int AIR = 0xD6E6F2;
    static final int AIR_CORE = 0x7E98B0;
    static final int ARMED = 0x4A3D6E;
    static final int ARMED_CORE = 0x0C0716;
    /** The rings left standing where the force has been. */
    static final int RINGS = 5;
    private static final double TURN = Math.PI * 2.0;
    private static final double[] B = new double[6];

    private KingArt() {
    }

    /** The colour of a coat: a will's own ({@code will}) over Ryou. */
    public static int rgb(KingRules.Coat coat, int will) {
        return switch (coat) {
            case BARE -> AIR;
            case ARMAMENT -> ARMED;
            case RYOU -> will;
        };
    }

    public static int core(KingRules.Coat coat, int willCore) {
        return switch (coat) {
            case BARE -> AIR_CORE;
            case ARMAMENT -> ARMED_CORE;
            case RYOU -> willCore;
        };
    }

    private static double unit(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }

    private static double smooth(double v) {
        double t = unit(v);
        return t * t * (3.0 - 2.0 * t);
    }

    /** The middle of the hand lies this far behind the knuckles (blocks): the force is wound round it, never before it. */
    public static final double KNUCKLES = 0.09;
    /** Full, the force beats: a ring thrown off the fist every so many ticks. */
    static final double BEATS = 11.0;

    /**
     * The fist wound up at ({@code x}, {@code y}, {@code z}) (the middle of the hand, the camera at the origin), its forearm along ({@code ux},
     * {@code uy}, {@code uz}) (unit, elbow to knuckles), {@code charge} full (0 to 1), {@code time} ticks into the hold. All of it keeps to
     * the arm: a light with the fist in its heart, bands of pressed air winding up the forearm and closing on the wrist, and what they draw
     * in from close by.
     */
    public static void hold(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double charge, double time, KingRules.Coat coat,
                            int rgb, int core, int seed) {
        double near = Math.sqrt(x * x + y * y + z * z);
        double seen = smooth((near - 0.4) / 0.7); // never over the user's own eyes
        double k = Math.min(1.0, 0.3 + 0.3 * near); // (small in the user's own hand: this close it would fill the view)
        double full = unit(charge);
        int[] lit = GustArt.lit(rgb, core);
        int bright = FireMesh.mix(rgb, 0xFFFFFF, 0.72);
        double shiver = 1.0 + (0.05 + 0.07 * full) * Math.sin(time * 2.3) * Math.sin(time * 0.9 + 1.0);
        // the light the fist sits in: it hugs the hand, and swells as it fills
        double r = k * (0.21 + 0.11 * full) * shiver;
        FireMesh.shell(sink, x, y, z, r, bright, (0.35 + 0.35 * full) * seen, 0.0);
        FireMesh.shell(sink, x - ux * 0.05 * k, y - uy * 0.05 * k, z - uz * 0.05 * k, r * 1.75, rgb, (0.14 + 0.24 * full) * seen, 0.0);
        if (coat != KingRules.Coat.BARE) {
            FireMesh.shell(sink, x, y, z, k * 0.19 * shiver, core, 0.55 * seen, 0.0); // the coat's own dark on the hand
        }
        // bands of pressed air: each starts by the elbow, winds up the forearm and closes on the wrist
        int bands = 3 + (int) Math.round(full);
        double cycle = 13.0 - 5.0 * full;
        for (int i = 0; i < bands; i++) {
            double at = time + i * cycle / bands;
            double t = at % cycle / cycle;
            int s = seed * 31 + i * 7 + (int) Math.floor(at / cycle) * 101;
            double back = k * (0.42 * (1.0 - smooth(t)) + 0.02);
            double round = k * (0.2 + (0.13 + 0.16 * full) * (1.0 - t) * (1.0 - t));
            double turned = TURN * FireMesh.rand(s, 3) + (3.0 + 3.0 * full) * t;
            double shown = (0.6 + 0.5 * full) * Math.sin(Math.PI * Math.pow(t, 0.8)) * seen;
            for (int h = 0; h < 2; h++) {
                GustArt.torn(sink, x - ux * back, y - uy * back, z - uz * back, ux, uy, uz, round, turned + Math.PI * h, TURN * (0.3 + 0.12 * FireMesh.rand(s, 5 + h)), 0.055 * k,
                    0.07 * k, lit, shown, s + h);
            }
        }
        // what the pull tears loose of the air close by, drawn straight into the knuckles
        int n = FangArt.many(4 + 7 * full);
        for (int i = 0; i < n; i++) {
            double phase = time + i * 6.0 / n;
            double t = phase % 6.0 / 6.0;
            int s = seed * 17 + i * 5 + (int) Math.floor(phase / 6.0) * 97;
            double a = TURN * FireMesh.rand(s, 1);
            double up = 2.0 * FireMesh.rand(s, 2) - 1.0;
            double flat = Math.sqrt(1.0 - up * up);
            double dx = flat * Math.cos(a);
            double dz = flat * Math.sin(a);
            double from = k * ((0.45 + 0.4 * full) * (1.0 - t * t) + 0.14);
            FireMesh.streak(sink, x + dx * from, y + up * from, z + dz * from, -dx, -up, -dz, k * 0.2 * (0.4 + t), k * 0.018, (i & 1) == 0 ? lit[1] : lit[2],
                0.85 * Math.sin(Math.PI * t) * seen);
        }
        beats(sink, x, y, z, ux, uy, uz, time - KingRules.FULL, k, lit, bright, seen, seed);
    }

    /**
     * The force on the user's own fist in the first person, in the hand's own space (pika/LightArt.firstPersonFingertip: the arm as the game
     * hangs it there), wound up the forearm the game draws.
     */
    public static void inHand(FireMesh.Sink sink, double charge, double time, KingRules.Coat coat, int rgb, int core, int seed) {
        double[] fist = com.hexhaki.piece.pika.LightArt.firstPersonFingertip(-KNUCKLES);
        double[] back = com.hexhaki.piece.pika.LightArt.firstPersonFingertip(-KNUCKLES - 0.4);
        double dx = fist[0] - back[0];
        double dy = fist[1] - back[1];
        double dz = fist[2] - back[2];
        double l = Math.sqrt(dx * dx + dy * dy + dz * dz);
        hold(sink, fist[0], fist[1], fist[2], dx / l, dy / l, dz / l, charge, time, coat, rgb, core, seed);
    }

    /** Full: a flash as it fills, and then beat after beat a ring thrown off the fist. */
    private static void beats(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double since, double k, int[] lit, int bright, double seen, int seed) {
        if (since < 0.0) {
            return;
        }
        int beat = (int) Math.floor(since / BEATS);
        double t = (since - beat * BEATS) / BEATS;
        double strong = beat == 0 ? 1.0 : 0.55;
        double fade = Math.pow(1.0 - t, 1.6) * strong * seen;
        FireMesh.shell(sink, x, y, z, k * (0.3 + 0.5 * strong * Math.sqrt(t)), bright, 0.6 * fade * (1.0 - t), 0.0);
        double wide = k * (0.24 + (0.35 + 0.4 * strong) * (1.0 - Math.pow(1.0 - t, 2.4)));
        for (int i = 0; i < 3; i++) {
            int s = seed * 53 + beat * 11 + i * 5;
            GustArt.torn(sink, x, y, z, ux, uy, uz, wide, TURN * (i + 0.5 * FireMesh.rand(s, 1)) / 3.0, TURN * (0.2 + 0.08 * FireMesh.rand(s, 2)), 0.1 * k, 0.06 * k, lit, 0.95 * fade, s);
        }
    }

    /**
     * The punch thrown from ({@code x}, {@code y}, {@code z}) (the fist, the camera at the origin) along ({@code ux}, {@code uy}, {@code uz})
     * (unit): {@code range} blocks, {@code half} degrees either side, {@code age} ticks old, {@code strength} 0 to 1.
     */
    public static void punch(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double range, double half, double age,
                             double strength, int rgb, int core, int seed) {
        if (age < 0.0 || age > KingRules.LIFE) {
            return;
        }
        double near = Math.sqrt(x * x + y * y + z * z);
        double st = 0.7 + 0.3 * unit(strength);
        double tan = Math.tan(Math.toRadians(half));
        int[] lit = GustArt.lit(rgb, core);
        int bright = FireMesh.mix(rgb, 0xFFFFFF, 0.75);
        // off the knuckles: a flash, and the air round the fist slapped aside
        if (age < 6.0) {
            double f = 1.0 - age / 6.0;
            double r = Math.min(0.32 * near, (0.3 + 0.22 * Math.sqrt(age)) * (0.8 + 0.5 * strength));
            FireMesh.shell(sink, x, y, z, r, bright, 0.95 * f, 0.0);
            FireMesh.shell(sink, x, y, z, r * 2.0, rgb, 0.45 * f * f, 0.0);
        }
        double life = KingRules.BLOWN;
        // the force: three blunt fronts one inside another, the first the widest, all along the punch's line
        for (int k = 0; k < 3; k++) {
            double t = (age - 0.7 * k) / life;
            if (t <= 0.0 || t >= 1.0) {
                continue;
            }
            double d = range * (1.0 - 0.1 * k) * reach(t);
            double r = 0.32 + d * tan * (0.92 - 0.2 * k);
            double fade = Math.pow(1.0 - t, 0.55) * Math.min(1.0, t * 12.0) * st * smooth((near + d - 1.2) / 1.6);
            int body = k == 0 ? FireMesh.mix(rgb, 0xFFFFFF, 0.3) : k == 1 ? rgb : core;
            FangArt.front(sink, x + ux * d, y + uy * d, z + uz * d, ux, uy, uz, r, k == 2 ? rgb : 0xF4FAFF, body, (1.45 - 0.15 * k) * fade, seed + k * 5);
            if (k == 0) {
                FireMesh.shell(sink, x + ux * d, y + uy * d, z + uz * d, 0.3 * r * (1.0 - 0.5 * t), bright, 0.5 * fade, 0.0);
            }
        }
        // where it has been: the air bursting open round its line, ring after ring, each hanging as the next opens
        for (int k = 0; k < RINGS; k++) {
            double share = (k + 0.55) / RINGS;
            double at = arrives(share) * life;
            double t = (age - at) / (8.0 + 2.0 * strength);
            if (t <= 0.0 || t >= 1.0) {
                continue;
            }
            double d = range * share + 0.5 * t;
            double full = 0.4 + d * tan;
            double r = full * (0.35 + 0.9 * (1.0 - Math.pow(1.0 - t, 2.6)));
            double fade = Math.pow(1.0 - t, 1.1) * Math.min(1.0, t * 7.0) * st * smooth((near + d - 1.6) / 1.4);
            for (int i = 0; i < 3; i++) {
                int s = seed * 43 + k * 19 + i * 5;
                double start = TURN * (i + 0.45 * FireMesh.rand(s, 1)) / 3.0 + k * 0.9;
                GustArt.torn(sink, x + ux * d, y + uy * d, z + uz * d, ux, uy, uz, r * (1.0 + 0.1 * (FireMesh.rand(s, 3) - 0.5)), start,
                    TURN / 3.0 * (0.62 + 0.3 * FireMesh.rand(s, 2)), 0.25 + 0.4 * full, 0.35 + 0.35 * full * (1.0 - t), lit, 1.05 * fade, s);
            }
        }
        double ahead = near < 2.0 ? 2.6 : 1.9; // (a needle trails behind its place: none may show behind the fist)
        FangArt.needles(sink, x + ux * ahead, y + uy * ahead, z + uz * ahead, ux, uy, uz, Math.toRadians(half * 0.85), 10 + (int) (14 * strength), range, 1.6 + 0.8 * strength,
            0.05, GustArt.lit(rgb, core), (age - 1.0) / life, seed + 3);
        // its end: the last of the force let go in the air
        double end = (age - life * 0.72) / 9.0;
        if (end > 0.0 && end < 1.0) {
            double d = range * 0.94;
            double r = (0.6 + d * tan) * (0.7 + 0.55 * (1.0 - Math.pow(1.0 - end, 2.2)));
            int[] last = GustArt.lit(rgb, core);
            for (int i = 0; i < 4; i++) {
                int s = seed * 61 + i * 7;
                GustArt.torn(sink, x + ux * d, y + uy * d, z + uz * d, ux, uy, uz, r * (0.8 + 0.3 * FireMesh.rand(s, 1)), TURN * (i + 0.6 * FireMesh.rand(s, 2)) / 4.0, TURN * 0.18,
                    0.3 * r, 0.2 + 0.2 * r, last, 0.85 * Math.pow(1.0 - end, 1.2) * st, s);
            }
        }
    }

    /** How far the force has come (0 to 1) at {@code t} (0 to 1) of its flight, and the way back: when it reaches a share of its way. */
    static double reach(double t) {
        return 1.0 - Math.pow(1.0 - unit(t), 1.8);
    }

    static double arrives(double share) {
        return 1.0 - Math.pow(1.0 - unit(share), 1.0 / 1.8);
    }

    /** One of them struck, {@code tall} blocks high, {@code age} ticks after the force reached them. */
    public static void struck(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double tall, double age, int rgb, int core, int seed) {
        GustArt.struck(sink, x, y, z, ux, uy, uz, tall * 1.15, age, rgb, core, seed);
    }

    /** The basis square to a line, for whoever draws round one. */
    static double[] round(double ux, double uy, double uz) {
        FireMesh.basis(ux, uy, uz, B);
        return B;
    }
}

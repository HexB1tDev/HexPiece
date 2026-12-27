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
 *   <li>held: air pulled into the fist in closing rings and needles, a light in its heart that swells as it fills;</li>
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

    /**
     * The fist held back at ({@code x}, {@code y}, {@code z}) (the camera at the origin), {@code charge} full (0 to 1), {@code time} ticks
     * into the hold.
     */
    public static void hold(FireMesh.Sink sink, double x, double y, double z, double charge, double time, KingRules.Coat coat, int rgb, int core, int seed) {
        double near = Math.sqrt(x * x + y * y + z * z);
        double seen = smooth((near - 0.5) / 0.9); // never over the user's own eyes
        double full = unit(charge);
        int[] lit = GustArt.lit(rgb, core);
        double beat = 0.9 + 0.1 * Math.sin(time * 1.7);
        double r = Math.min(0.19 * near, 0.15 + 0.13 * full) * beat; // (small in the user's own hand: a glow this close would fill the view)
        FireMesh.shell(sink, x, y, z, r, FireMesh.mix(rgb, 0xFFFFFF, 0.7), 0.8 * (0.4 + 0.6 * full) * seen, 0.0);
        FireMesh.shell(sink, x, y, z, r * 1.8, rgb, 0.34 * (0.3 + 0.7 * full) * seen, 0.0);
        // rings of air closing on it, each turned its own way
        int rings = 2 + (int) Math.round(3 * full);
        for (int i = 0; i < rings; i++) {
            double cycle = 9.0 - 3.0 * full;
            double t = ((time + i * cycle / rings) % cycle) / cycle;
            int lap = (int) Math.floor((time + i * cycle / rings) / cycle);
            int s = seed * 31 + i * 7 + lap * 101;
            double a = TURN * FireMesh.rand(s, 1);
            double up = 2.0 * FireMesh.rand(s, 2) - 1.0;
            double flat = Math.sqrt(1.0 - up * up);
            double out = (0.35 + 0.85 * (0.5 + 0.5 * full)) * (1.0 - smooth(t)) + 0.12;
            GustArt.torn(sink, x, y, z, flat * Math.cos(a), up, flat * Math.sin(a), out, TURN * FireMesh.rand(s, 3) + 2.4 * t, TURN * 0.42, 0.24 * out + 0.05, 0.12 * out,
                lit, (0.35 + 0.55 * full) * Math.sin(Math.PI * t) * seen, s);
        }
        // and what the pull tears loose of the air, drawn straight in
        int n = FangArt.many(5 + 9 * full);
        for (int i = 0; i < n; i++) {
            double cycle = 7.0;
            double phase = time + i * cycle / n;
            double t = phase % cycle / cycle;
            int s = seed * 17 + i * 5 + (int) Math.floor(phase / cycle) * 97;
            double a = TURN * FireMesh.rand(s, 1);
            double up = 2.0 * FireMesh.rand(s, 2) - 1.0;
            double flat = Math.sqrt(1.0 - up * up);
            double dx = flat * Math.cos(a);
            double dz = flat * Math.sin(a);
            double from = (0.7 + 0.9 * full) * (1.0 - t * t) + 0.1;
            FireMesh.streak(sink, x + dx * from, y + up * from, z + dz * from, -dx, -up, -dz, 0.3 * (0.4 + t), 0.035, (i & 1) == 0 ? lit[1] : lit[2], 0.8 * Math.sin(Math.PI * t) * seen);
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

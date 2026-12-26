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
package com.hexhaki.piece.phoenix;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * The Tori Tori no Mi's effects, pure (client/phoenix/PhoenixFx and the preview draw the same quads; coordinates relative to the eye):
 * every one is 3D fire cut as Black Leg's Diable Jambe is (blackleg/LegFire: dragon/FireMesh's banded puffs, flat sharp bands of colour,
 * tongues licking up and thinning as their cycle runs, embers rising), in the phoenix's own blue and yellow ({@link #BANDS}: the
 * cooler fire deep blue to cyan, its rims and hearts gold to white). Hits read through light, rings of shock and sparks; nothing is
 * drawn along the floor but where Morning Sun burst.
 */
public final class PhoenixArt {
    private PhoenixArt() {
    }

    /**
     * The phoenix's fire, coolest first: spent navy, deep blue, blue, azure, cyan, pale cyan (every flame's rim), gold, white-gold (its
     * hottest hearts): blue flames with yellow hearts.
     */
    public static final int[] BANDS = {0x0B1E5C, 0x15309A, 0x1D58CF, 0x2A8AEE, 0x3FBDF6, 0x86E2FF, 0xFFD54A, 0xFFF6C8};
    /** The light round it and the sparks off it. */
    public static final int GLOW = 0x7FD8FF;
    public static final int GOLD = 0xFFD45A;
    public static final int SPARK = 0xBFF0FF;

    static double clamp(double v) {
        return v < 0.0 ? 0.0 : v > 1.0 ? 1.0 : v;
    }

    static double smooth(double v) {
        double u = clamp(v);
        return u * u * (3.0 - 2.0 * u);
    }

    static double frac(double v) {
        return v - Math.floor(v);
    }

    static double rnd(int seed, int k) {
        return PhoenixRules.rand(seed, k);
    }

    static final double[] B = new double[6];

    /** One flame of the phoenix's (FireMesh.puff in its colours). */
    static void flame(FireMesh.Sink sink, double x, double y, double z, double radius, double vx, double vy, double vz, double stretch,
                      double heat, double alpha, double time, int seed) {
        flame(sink, x, y, z, radius, vx, vy, vz, stretch, 0.8, heat, alpha, time, seed);
    }

    /** As above, its outline torn into {@code tongues} (0 round, 0.8 Diable Jambe's tongues). */
    static void flame(FireMesh.Sink sink, double x, double y, double z, double radius, double vx, double vy, double vz, double stretch,
                      double tongues, double heat, double alpha, double time, int seed) {
        FireMesh.palette(BANDS);
        try {
            FireMesh.puff(sink, x, y, z, radius, vx, vy, vz, stretch, tongues, heat, 0.35, true, alpha, time, seed);
        } finally {
            FireMesh.palette(FireMesh.BAND);
        }
    }

    /** A glow that never closes round the eye. */
    static void glow(FireMesh.Sink sink, double x, double y, double z, double radius, int rgb, double alpha) {
        double eye = Math.sqrt(x * x + y * y + z * z);
        FireMesh.shell(sink, x, y, z, Math.min(radius, eye * 0.9), rgb, alpha, 0.0);
    }

    // ------------------------------------------------------------------------------------------------------ Phoenix Bullets

    /**
     * A fire bullet at (x, y, z) flying along (vx, vy, vz), {@code age} ticks out: a small white-gold heart in a skin of blue flame drawn
     * out behind it, two tongues trailing, a spark ahead; it flickers as it goes.
     */
    public static void bullet(FireMesh.Sink sink, double x, double y, double z, double vx, double vy, double vz, double age, int seed) {
        double in = smooth(age / 2.0);
        double flick = 0.85 + 0.15 * Math.sin(age * 1.7 + seed);
        flame(sink, x, y, z, 0.25 * in * flick, vx, vy, vz, 2.2, 0.45, 0.66, 0.95, age, seed); // blue, its tail drawn out behind it
        flame(sink, x + vx * 0.2, y + vy * 0.2, z + vz * 0.2, 0.15 * in, vx, vy, vz, 1.0, 0.2, 0.95, 1.0, age, seed + 3); // its gold heart
        for (int k = 0; k < 2; k++) {
            double back = 0.7 + 0.55 * k + 0.12 * Math.sin(age * 2.1 + k + seed);
            double wob = 0.08 * Math.sin(age * 1.3 + k * 2.0 + seed);
            flame(sink, x - vx * back * 1.6 + wob, y - vy * back * 1.6 + 0.05 * k, z - vz * back * 1.6 - wob, (0.16 - 0.05 * k) * in, vx, vy,
                vz, 1.6, 0.5, 0.5 - 0.12 * k, 0.8 - 0.2 * k, age, seed + 11 + k);
        }
        glow(sink, x, y, z, 0.8, GLOW, 0.2 * in);
    }

    /** How long a burst of flame where a blow lands lasts (ticks). */
    public static final double BURST_LIFE = 10.0;

    /**
     * A burst where a blow of the phoenix's lands at (x, y, z), struck along (ax, ay, az) (unit), {@code age} ticks ago, {@code size}
     * its scale (1 a kick's): a white-gold flash, flames thrown out round it and on along the blow, rising as they cool, a ring of shock,
     * sparks flung through (Black Leg's burning blow, blue and yellow).
     */
    public static void burst(FireMesh.Sink sink, double x, double y, double z, double ax, double ay, double az, double size, double age,
                             int seed) {
        double u = age / BURST_LIFE;
        if (u < 0.0 || u >= 1.0) {
            return;
        }
        double s = Math.max(0.3, size);
        double fade = 1.0 - smooth((u - 0.35) / 0.65);
        FireMesh.basis(ax, ay, az, B);
        double b0 = B[0];
        double b1 = B[1];
        double b2 = B[2];
        double b3 = B[3];
        double b4 = B[4];
        double b5 = B[5];
        double core = (0.16 + 0.24 * smooth(u / 0.2)) * (1.0 - 0.5 * u) * s;
        flame(sink, x, y, z, core, ax, ay + 0.4, az, 1.1, 0.95 - 0.5 * u, fade * (1.0 - smooth((u - 0.2) / 0.4)), age, seed);
        int n = s > 1.2 ? 8 : 6;
        for (int k = 0; k < n; k++) {
            double turn = (k + rnd(seed, k)) * Math.PI * 2.0 / n;
            double ox = b0 * Math.cos(turn) + b3 * Math.sin(turn);
            double oy = b1 * Math.cos(turn) + b4 * Math.sin(turn);
            double oz = b2 * Math.cos(turn) + b5 * Math.sin(turn);
            double out = (0.18 + 1.0 * smooth(u / 0.45)) * (0.8 + 0.4 * rnd(seed, k + 20)) * s;
            double on = (0.1 + 1.2 * smooth(u / 0.6)) * (0.7 + 0.6 * rnd(seed, k + 40)) * s;
            double radius = (0.17 + 0.1 * rnd(seed, k + 60)) * (0.7 + 0.6 * smooth(u / 0.3)) * (1.0 - 0.6 * u) * s;
            flame(sink, x + ox * out + ax * on, y + oy * out + ay * on + 0.5 * u * u * s, z + oz * out + az * on, radius, ox + ax * 0.6,
                oy + ay * 0.6 + 0.25, oz + az * 0.6, 1.6, 0.78 - 0.42 * u, fade * (0.85 + 0.15 * rnd(seed, k + 80)), age, seed + k * 7);
        }
        FireMesh.ring(sink, x, y, z, ax, ay, az, (0.3 + 1.6 * smooth(u / 0.5)) * s, 0.22 * (1.0 - u) * s, 0.25 * s, GLOW,
            0.75 * (1.0 - smooth(u / 0.55)));
        for (int e = 0; e < 7; e++) {
            double turn = rnd(seed, e + 100) * Math.PI * 2.0;
            double spread = 0.35 + 0.5 * rnd(seed, e + 120);
            double vx = ax + (b0 * Math.cos(turn) + b3 * Math.sin(turn)) * spread;
            double vy = ay + (b1 * Math.cos(turn) + b4 * Math.sin(turn)) * spread + 0.2;
            double vz = az + (b2 * Math.cos(turn) + b5 * Math.sin(turn)) * spread;
            double run = (0.4 + 2.2 * smooth(u / 0.8)) * (0.6 + 0.6 * rnd(seed, e + 140)) * s;
            FireMesh.streak(sink, x + vx * run, y + vy * run - 0.4 * u * u, z + vz * run, vx, vy, vz, 0.3 * (1.0 - u) * s, 0.025 * s,
                e % 2 == 0 ? SPARK : GOLD, 0.95 * (1.0 - smooth((u - 0.3) / 0.7)));
        }
    }

    // ------------------------------------------------------------------------------------------------------ Blue Flames

    /** The vortex's rings of flame: how far apart (blocks) and how many flames each. */
    static final double RING = 1.2;
    static final int ROUND = 4;

    /**
     * Blue Flames' vortex, its mouth at (x, y, z) running along (wx, wy, wz) (unit), (ux, uy, uz) and (vx, vy, vz) square to it,
     * {@code length} blocks out now, {@code age} ticks after its launch: a hollow tornado lying on its side, its walls great torn flames
     * wound round it and rolling on along it, one strand of gold through the blue, a crest of them at its head; embers whirled off it. At its end it
     * widens and goes out.
     */
    public static void vortex(FireMesh.Sink sink, double x, double y, double z, double wx, double wy, double wz, double ux, double uy, double uz,
                              double vx, double vy, double vz, double length, double age, int seed) {
        if (!PhoenixRules.flamesLive(age) || length < 0.05) {
            return;
        }
        double fade = 1.0 - smooth((age - (PhoenixRules.FLAMES_LIFE - PhoenixRules.FLAMES_FADE)) / PhoenixRules.FLAMES_FADE);
        double wide = 1.0 + 0.5 * (1.0 - fade);
        double spin = age * 0.5;
        double run = (age * 0.3) % RING;
        for (int i = -1; i * RING + run <= length; i++) {
            double a = i * RING + run;
            if (a < 0.1) {
                continue;
            }
            double r = PhoenixRules.flamesRadius(a) * wide;
            // a ring keeps its flames as it runs on along the vortex: numbered by where it set out
            int ring = (int) Math.round((a - age * 0.3) / RING);
            double born = smooth(a / 0.9);
            for (int k = 0; k < ROUND; k++) {
                int s = seed + ring * 31 + k * 7;
                double turn = spin + k * TURN / ROUND - a * 0.62 + 0.3 * (rnd(s, 1) - 0.5);
                double c = Math.cos(turn);
                double sn = Math.sin(turn);
                double out = r * (0.86 + 0.16 * rnd(s, 2));
                double size = r * (0.33 + 0.13 * rnd(s, 3)) * (0.55 + 0.45 * born) * (0.85 + 0.15 * Math.sin(age * 0.9 + s)) * (0.35 + 0.65 * fade);
                // one strand of the four burns gold the whole way, the one after it cooling out of it, the others blue
                double heat = k == 0 ? 0.93 : k == 1 ? 0.7 : 0.54 - 0.1 * rnd(s, 4);
                light(sink, x + wx * a + (ux * c + vx * sn) * out, y + wy * a + (uy * c + vy * sn) * out, z + wz * a + (uz * c + vz * sn) * out, size,
                    ux * sn - vx * c + wx * 0.6, uy * sn - vy * c + wy * 0.6, uz * sn - vz * c + wz * 0.6, 1.5, heat,
                    smooth(fade / 0.4) * born * near(x + wx * a, y + wy * a, z + wz * a), age, s);
            }
        }
        // the crest at its head as it runs out
        double head = 1.0 - smooth((age - PhoenixRules.FLAMES_GROW - 3.0) / 5.0);
        if (head > 0.02) {
            double r = PhoenixRules.flamesRadius(length);
            for (int k = 0; k < 3; k++) {
                double turn = spin * 1.3 + k * TURN / 3.0;
                double c = Math.cos(turn) * r * 0.45;
                double s = Math.sin(turn) * r * 0.45;
                flame(sink, x + wx * length + ux * c + vx * s, y + wy * length + uy * c + vy * s, z + wz * length + uz * c + vz * s, r * 0.6 * head, wx, wy, wz,
                    1.1, 0.95 - 0.1 * k, head, age, seed + 900 + k);
            }
        }
        // embers whirled off it
        for (int e = 0; e < 10; e++) {
            double a = rnd(seed, 300 + e) * length;
            double cyc = frac(age / 9.0 + rnd(seed, 320 + e));
            double r = PhoenixRules.flamesRadius(a) * (1.0 + 0.7 * cyc);
            double turn = spin * 1.2 + rnd(seed, 340 + e) * TURN + cyc * 2.0;
            double c = Math.cos(turn);
            double s = Math.sin(turn);
            FireMesh.streak(sink, x + wx * a + (ux * c + vx * s) * r, y + wy * a + (uy * c + vy * s) * r + cyc * 0.4, z + wz * a + (uz * c + vz * s) * r,
                -(ux * -s + vx * c), -(uy * -s + vy * c) + 0.3, -(uz * -s + vz * c), 0.3, 0.035, e % 3 == 0 ? GOLD : SPARK, fade * 0.9 * (1.0 - cyc));
        }
        // the flash at the hand as it is flung out
        if (age < 5.0) {
            flame(sink, x, y, z, 0.5 * (1.0 - age / 5.0) + 0.1, wx, wy, wz, 0.6, 0.95, 1.0 - age / 5.0, age, seed + 7);
        }
    }

    static final double TURN = Math.PI * 2.0;

    /** How much of what burns right before the eye is drawn (0 to 1): nothing closes over the view. */
    static double near(double x, double y, double z) {
        return 0.12 + 0.88 * smooth((Math.sqrt(x * x + y * y + z * z) - 0.7) / 2.2);
    }

    /** A flame of a move made of many, drawn on the lighter mesh. */
    static void light(FireMesh.Sink sink, double x, double y, double z, double radius, double vx, double vy, double vz, double stretch, double heat,
                      double alpha, double time, int seed) {
        double q = FireMesh.quality;
        FireMesh.quality = q * 0.55;
        try {
            flame(sink, x, y, z, radius, vx, vy, vz, stretch, heat, alpha, time, seed);
        } finally {
            FireMesh.quality = q;
        }
    }

    /** How long a blast of {@code radius} lasts (ticks). */
    public static double blastLife(double radius) {
        return 18.0 + 1.6 * radius;
    }

    /**
     * Blue fire blowing up at (x, y, z), {@code radius} blocks, {@code age} ticks ago: a white flash, a ball of gold that swells, tears into
     * great blue flames thrown out all round and climbs as it cools, a ring of shock in the air, sparks on arcs.
     */
    public static void blast(FireMesh.Sink sink, double x, double y, double z, double radius, double age, int seed) {
        double life = blastLife(radius);
        if (age < 0.0 || age >= life) {
            return;
        }
        double u = age / life;
        double fade = 1.0 - smooth((u - 0.75) / 0.25);
        double left = 1.0 - 0.75 * smooth((u - 0.2) / 0.8);
        if (age < 5.0) {
            glow(sink, x, y, z, radius * (0.7 + 0.9 * smooth(age / 5.0)), 0xF2FBFF, 0.75 * (1.0 - age / 5.0));
        }
        glow(sink, x, y, z, radius * 1.7, GLOW, 0.3 * fade);
        double heart = radius * (0.3 + 0.32 * smooth(age / 4.0)) * left;
        light(sink, x, y + radius * 0.35 * u, z, heart, 0.0, 1.0, 0.0, 0.4, 1.0 - 0.6 * u, fade, age, seed);
        int n = radius > 3.5 ? 9 : 7;
        for (int k = 0; k < n; k++) {
            int s = seed * 7 + k * 13;
            // spread evenly over the ball, a little more up than down
            double h = 1.0 - 1.7 * (k + 0.5) / n;
            double c = Math.sqrt(Math.max(0.0, 1.0 - h * h));
            double turn = k * GOLDEN + rnd(seed, 3) * TURN;
            double dx = Math.cos(turn) * c;
            double dz = Math.sin(turn) * c;
            double out = radius * (0.18 + (0.5 + 0.2 * rnd(s, 1)) * hang(age / 9.0));
            double size = radius * (0.32 + 0.14 * rnd(s, 2)) * smooth((age + 1.5) / 4.0) * left;
            boolean gold = k % 3 == 0;
            light(sink, x + dx * out, y + h * out * 0.9 + radius * 0.5 * u, z + dz * out, size, dx, h * 0.7 + 0.5, dz, 1.0,
                (gold ? 0.95 : 0.78) - 0.5 * u, fade, age, s);
        }
        if (age < 9.0) {
            double t = age / 9.0;
            FireMesh.ring(sink, x, y, z, 0.0, 1.0, 0.0, radius * (0.5 + 1.1 * hang(t)), radius * 0.2 * (1.0 - t), radius * 0.12, GLOW, 0.7 * (1.0 - t));
        }
        sparks(sink, x, y, z, radius, age, radius > 3.5 ? 14 : 8, seed + 400);
    }

    /** How long a vortex {@code length} blocks long takes to burst along itself (ticks). */
    public static double chainLife(double length) {
        return (PhoenixRules.flamesBlasts(length) - 1) * PhoenixRules.FLAMES_NEXT + blastLife(PhoenixRules.FLAMES_BLAST * 1.25);
    }

    /** Blue Flames bursting along itself, {@code age} ticks after it was set off: a blast after a blast from its mouth to its end, the last the biggest. */
    public static void chain(FireMesh.Sink sink, double x, double y, double z, double wx, double wy, double wz, double length, double age, int seed) {
        int many = PhoenixRules.flamesBlasts(length);
        for (int k = 0; k < many; k++) {
            double a = PhoenixRules.flamesBlast(length, k);
            blast(sink, x + wx * a, y + wy * a, z + wz * a, PhoenixRules.FLAMES_BLAST * (k == many - 1 ? 1.25 : 0.9), age - k * PhoenixRules.FLAMES_NEXT,
                seed + k * 77);
        }
    }

    static final double GOLDEN = Math.PI * (3.0 - Math.sqrt(5.0));

    /** Quick at first, then hanging: 0 to 1. */
    static double hang(double t) {
        double u = 1.0 - clamp(t);
        return 1.0 - u * u * u;
    }

    /** Sparks of blue and gold flung out of a blast on arcs. */
    static void sparks(FireMesh.Sink sink, double x, double y, double z, double radius, double age, int many, int seed) {
        for (int i = 0; i < many; i++) {
            double life = 11.0 + 8.0 * rnd(seed, i);
            if (age > life) {
                continue;
            }
            double turn = rnd(seed, i + 40) * TURN;
            double up = 0.1 + 0.75 * rnd(seed, i + 80);
            double speed = radius * (0.1 + 0.1 * rnd(seed, i + 120));
            double dx = Math.cos(turn) * (1.0 - 0.6 * up) * speed;
            double dz = Math.sin(turn) * (1.0 - 0.6 * up) * speed;
            double dy = up * speed;
            FireMesh.streak(sink, x + dx * age, y + dy * age - 0.022 * age * age, z + dz * age, dx, dy - 0.044 * age, dz, 0.4 + 0.1 * radius,
                0.04 + 0.012 * radius, i % 3 == 0 ? GOLD : SPARK, 0.95 * (1.0 - age / life));
        }
    }

    // ------------------------------------------------------------------------------------------------------ the burning legs

    /**
     * The half form's leg turned into a talon of blue flame, from the knee (kx, ky, kz) to the foot (fx, fy, fz), the toes pointing along
     * (tx, ty, tz) (unit), burning at {@code power}, the foot moving at (mx, my, mz): Diable Jambe's leg (a skin of heat round the shin,
     * tongues licking up and streaming back as it swings, embers) in the phoenix's colours, and at the foot three great hooked claws of
     * flame and a spur behind, a raptor's foot made of fire.
     */
    public static void talonLeg(FireMesh.Sink sink, double kx, double ky, double kz, double fx, double fy, double fz, double tx, double ty,
                                double tz, double mx, double my, double mz, double power, double time, int seed) {
        if (power < 0.02) {
            return;
        }
        leg(sink, kx, ky, kz, fx, fy, fz, mx, my, mz, power, time, seed);
        claws(sink, fx, fy, fz, tx, ty, tz, kx - fx, ky - fy, kz - fz, 1.5, power, time, seed + 500);
    }

    /** Diable Jambe's burning leg in the phoenix's colours (blackleg/LegFire.leg's tongues, skin and embers). */
    public static void leg(FireMesh.Sink sink, double kx, double ky, double kz, double fx, double fy, double fz, double mx, double my, double mz,
                           double power, double time, int seed) {
        double speed = Math.sqrt(mx * mx + my * my + mz * mz);
        double drag = Math.min(1.0, speed / 0.8);
        FireMesh.tube(sink, kx, ky, kz, fx, fy, fz, 0.2, 0.25, 0x45A8FF, 0x9EE6FF, 0xF4FCFF, 0.5, 0.8 * power, 0.14, time, seed);
        for (int k = 0; k < 10; k++) {
            double along = 0.05 + (k + 0.5) / 10.0;
            double phase = frac(time / 7.0 + rnd(seed, k));
            double turn = rnd(seed, k + 40) * Math.PI * 2.0;
            double off = 0.14 + 0.05 * rnd(seed, k + 80);
            double px = kx + (fx - kx) * along + Math.cos(turn) * off;
            double py = ky + (fy - ky) * along;
            double pz = kz + (fz - kz) * along + Math.sin(turn) * off;
            double rise = phase * (0.45 + 0.3 * rnd(seed, k + 120)) * (1.0 - 0.6 * drag);
            double trail = phase * along * 1.6 * drag;
            if (speed > 1.0E-6) {
                px -= mx / speed * trail;
                py -= my / speed * trail;
                pz -= mz / speed * trail;
            }
            py += rise;
            double radius = (0.14 + 0.1 * rnd(seed, k + 160)) * (0.6 + 0.6 * along) * (1.0 - 0.5 * phase) * (0.6 + 0.4 * power);
            double alpha = power * smooth(phase / 0.15) * (1.0 - smooth((phase - 0.55) / 0.45));
            flame(sink, px, py, pz, radius, drag > 0.3 ? -mx : 0.0, drag > 0.3 ? -my : 1.0, drag > 0.3 ? -mz : 0.0, 0.9 + 0.6 * drag,
                0.8 - 0.42 * phase, alpha, time, seed + k * 13);
        }
        for (int e = 0; e < 4; e++) {
            double phase = frac(time / 11.2 + rnd(seed, e + 200));
            double along = 0.3 + 0.7 * rnd(seed, e + 220);
            double turn = rnd(seed, e + 240) * Math.PI * 2.0;
            FireMesh.streak(sink, kx + (fx - kx) * along + Math.cos(turn) * (0.12 + 0.25 * phase), ky + (fy - ky) * along + phase * 0.9,
                kz + (fz - kz) * along + Math.sin(turn) * (0.12 + 0.25 * phase), Math.cos(turn) * 0.2, 1.0, Math.sin(turn) * 0.2, 0.12, 0.018,
                e % 2 == 0 ? SPARK : GOLD, power * (1.0 - phase) * 0.9);
        }
    }

    /**
     * Three hooked claws and a spur of flame at the foot (fx, fy, fz), the toes along (tx, ty, tz), the leg's way up (ux, uy, uz), each
     * a chain of flames that bends down at its tip like a raptor's, {@code size} times a man's foot; {@code power} how lit.
     */
    public static void claws(FireMesh.Sink sink, double fx, double fy, double fz, double tx, double ty, double tz, double ux, double uy,
                             double uz, double size, double power, double time, int seed) {
        double tl = Math.sqrt(tx * tx + ty * ty + tz * tz);
        double ul = Math.sqrt(ux * ux + uy * uy + uz * uz);
        if (tl < 1.0E-6 || ul < 1.0E-6 || power < 0.02) {
            return;
        }
        tx /= tl;
        ty /= tl;
        tz /= tl;
        ux /= ul;
        uy /= ul;
        uz /= ul;
        // the foot's side: square to the toes and the leg
        double sx = ty * uz - tz * uy;
        double sy = tz * ux - tx * uz;
        double sz = tx * uy - ty * ux;
        double sl = Math.max(1.0E-6, Math.sqrt(sx * sx + sy * sy + sz * sz));
        sx /= sl;
        sy /= sl;
        sz /= sl;
        double[] spread = {-0.5, 0.0, 0.5, Math.PI};
        for (int c = 0; c < 4; c++) {
            boolean spur = c == 3;
            double a = spread[c];
            double dx = tx * Math.cos(a) + sx * Math.sin(a);
            double dy = ty * Math.cos(a) + sy * Math.sin(a);
            double dz = tz * Math.cos(a) + sz * Math.sin(a);
            double reach = (spur ? 0.32 : c == 1 ? 0.62 : 0.5) * size;
            int links = spur ? 3 : 5;
            double px = fx;
            double py = fy;
            double pz = fz;
            for (int i = 1; i <= links; i++) {
                double u = i / (double) links;
                // out along the toe, then hooked down (against the leg's way) at the tip
                double hook = u * u * 0.55 * reach;
                double qx = fx + dx * reach * u - ux * hook;
                double qy = fy + dy * reach * u - uy * hook;
                double qz = fz + dz * reach * u - uz * hook;
                double r = (0.13 - 0.08 * u) * size * (0.7 + 0.3 * power);
                double heat = 0.66 + 0.3 * u; // the tips white-hot, as claws are
                flame(sink, qx, qy, qz, r, qx - px, qy - py, qz - pz, 1.2, heat, power, time, seed + c * 17 + i);
                if (i == links) {
                    FireMesh.streak(sink, qx, qy, qz, qx - px, qy - py, qz - pz, 0.22 * size, 0.035 * size, 0xFFFDF0, power * 0.9);
                }
                px = qx;
                py = qy;
                pz = qz;
            }
        }
        glow(sink, fx, fy, fz, 0.7 * size, GLOW, 0.16 * power);
    }

    /**
     * Majestic Kick landing at (x, y, z) along (ax, ay, az), {@code age} ticks ago ({@code full}: the full phoenix's, bigger): a
     * blinding white-blue flash, a great burst of flame thrown out round the blow and on along it, two rings of shock racing out round
     * the line of the kick, sparks; the light it gives.
     */
    public static final double KICK_LIFE = 18.0;

    public static void kickBurst(FireMesh.Sink sink, double x, double y, double z, double ax, double ay, double az, boolean full, double age,
                                 int seed) {
        if (age < 0.0 || age >= KICK_LIFE) {
            return;
        }
        double s = full ? 2.2 : 1.6;
        double u = age / KICK_LIFE;
        glow(sink, x, y, z, 3.2 * s * (0.6 + 0.4 * smooth(age / 3.0)), GLOW, 0.65 * (1.0 - smooth(u / 0.7)));
        if (age < 4.0) {
            flame(sink, x, y, z, 0.9 * s * Math.sin(Math.PI * Math.min(1.0, age / 4.0 + 0.2)), ax, ay, az, 0.3, 1.0, 1.0, age, seed + 1);
        }
        burst(sink, x, y, z, ax, ay, az, s, age * BURST_LIFE / KICK_LIFE * 1.4, seed);
        // Diable Jambe's tongues of fire licking up all round the blow as the burst spreads
        for (int i = 0; i < 9; i++) {
            double phase = frac(age / 8.0 + rnd(seed, 900 + i));
            double turn = rnd(seed, 920 + i) * Math.PI * 2.0;
            double out = s * (0.35 + 0.55 * rnd(seed, 940 + i)) * smooth(age / 4.0);
            double life = 1.0 - smooth((age - (KICK_LIFE - 6.0)) / 6.0);
            FireMesh.basis(ax, ay, az, B);
            double ox = (B[0] * Math.cos(turn) + B[3] * Math.sin(turn)) * out;
            double oy = (B[1] * Math.cos(turn) + B[4] * Math.sin(turn)) * out;
            double oz = (B[2] * Math.cos(turn) + B[5] * Math.sin(turn)) * out;
            flame(sink, x + ox + ax * 0.3 * s, y + oy + phase * 0.8 * s, z + oz + az * 0.3 * s, s * 0.28 * (1.0 - 0.5 * phase), ax * 0.4, 1.0,
                az * 0.4, 1.3, 0.84 - 0.45 * phase, life * smooth(phase / 0.15) * (1.0 - smooth((phase - 0.55) / 0.45)), age, seed + 960 + i);
        }
        for (int i = 0; i < 2; i++) {
            double t = clamp((age - i * 2.0) / 9.0);
            if (t > 0.0 && t < 1.0) {
                FireMesh.ring(sink, x + ax * i * 0.8, y + ay * i * 0.8, z + az * i * 0.8, ax, ay, az, (0.8 + 3.4 * Math.sqrt(t)) * s * 0.7,
                    0.5 * (1.0 - t) * s, 0.4 * s, i == 0 ? 0xFFFFFF : GOLD, 0.85 * (1.0 - t));
            }
        }
        if (age < 8.0) {
            double t = age / 8.0;
            FireMesh.shell(sink, x, y, z, s * (0.5 + 1.8 * Math.sqrt(t)), 0xE8F8FF, 0.0, 0.7 * (1.0 - t));
        }
    }

    // ------------------------------------------------------------------------------------------------------ Flame Rush

    /** How long Flame Rush's fire lasts after it starts (ticks). */
    public static final double RUSH_LIFE = 12.0;

    /**
     * The full phoenix burning brighter as it rushes: a blaze round its body at (x, y, z) (its chest) flying along (wx, wy, wz), {@code
     * age} ticks into the rush, {@code size} the bird's scale; flames streaming back off it (in the air, on its own line) and its light.
     */
    public static void rush(FireMesh.Sink sink, double x, double y, double z, double wx, double wy, double wz, double size, double age, int seed) {
        if (age < 0.0 || age >= RUSH_LIFE) {
            return;
        }
        double on = smooth(age / 1.5) * (1.0 - smooth((age - PhoenixRules.RUSH_TICKS) / (RUSH_LIFE - PhoenixRules.RUSH_TICKS)));
        glow(sink, x, y, z, 1.9 * size, GLOW, 0.35 * on);
        FireMesh.basis(wx, wy, wz, B);
        double[] b = B.clone();
        // the crest it drives before it, and the flames torn back off it all round, the body seen between them
        light(sink, x + wx * 1.15 * size, y + wy * 1.15 * size, z + wz * 1.15 * size, 0.42 * size, -wx, -wy, -wz, 1.2, 0.95, on, age, seed);
        for (int k = 0; k < 12; k++) {
            int s = seed + k * 5;
            double flow = frac(age / 5.0 + rnd(s, 1));
            double turn = k * GOLDEN + age * 0.12;
            double off = size * (0.3 + 0.75 * Math.sqrt(flow)) * (0.85 + 0.3 * rnd(s, 2));
            double back = size * (-0.9 + 2.9 * flow);
            double ox = b[0] * Math.cos(turn) + b[3] * Math.sin(turn);
            double oy = b[1] * Math.cos(turn) + b[4] * Math.sin(turn);
            double oz = b[2] * Math.cos(turn) + b[5] * Math.sin(turn);
            double r = size * (0.34 - 0.16 * flow) * (0.8 + 0.4 * rnd(s, 3));
            light(sink, x - wx * back + ox * off, y - wy * back + oy * off, z - wz * back + oz * off, r, ox * 0.35 - wx, oy * 0.35 - wy, oz * 0.35 - wz, 1.7,
                (k % 4 == 0 ? 0.95 : 0.78) - 0.4 * flow, on * (1.0 - smooth((flow - 0.6) / 0.4)), age, s);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the tornado

    /** The tornado's strands of flame wound up round it, and the flames to each, one overlapping the next. */
    static final int STRANDS = 4;
    static final int FLOORS = 10;

    /**
     * The phoenix's tornado, its foot at (x, y, z), {@code up} ticks after it rose, {@code over} ticks after it ended (-1 not yet): a
     * funnel widening as it climbs, its walls great torn flames racing round it, gold at its foot and blue above, a crown of them thrown
     * out of its mouth, embers spiralling up; empty at its heart, where the phoenix hangs, and thinner on the side it is seen from.
     */
    public static void twister(FireMesh.Sink sink, double x, double y, double z, double up, double over, int seed) {
        double share = PhoenixRules.twisterShare(up, over);
        if (share <= 0.01) {
            return;
        }
        double tall = PhoenixRules.TWISTER_HEIGHT * share;
        double eye = Math.max(1.0E-6, Math.sqrt(x * x + z * z));
        for (int f = 0; f < FLOORS; f++) {
            double v = (f + 0.35) / FLOORS;
            double r = PhoenixRules.twisterRadius(v * PhoenixRules.TWISTER_HEIGHT) * (0.7 + 0.3 * share);
            double spin = up * 0.4 + v * 5.2;
            for (int k = 0; k < STRANDS; k++) {
                int s = seed + f * 41 + k * 11;
                double turn = spin + k * TURN / STRANDS + 0.16 * (rnd(s, 1) - 0.5);
                double c = Math.cos(turn);
                double sn = Math.sin(turn);
                double bob = 0.2 * Math.sin(up * 0.35 + s);
                double facing = -(c * x + sn * z) / eye; // 1 between the eye and its heart: smaller there, gaps to see it through
                double size = (0.56 + 0.54 * v) * (0.85 + 0.3 * rnd(s, 2)) * (0.4 + 0.6 * share) * (1.0 - 0.4 * smooth((facing - 0.1) / 0.6));
                // one strand gold, cooling to blue toward the mouth, the one across from it paler; the two between them blue
                double heat = k == 0 ? 0.97 - 0.2 * v : k == 2 ? 0.76 - 0.16 * v : 0.58 - 0.16 * v - 0.06 * rnd(s, 3);
                light(sink, x + c * r, y + v * tall + bob * share, z + sn * r, size, sn, 0.35, -c, 1.7, heat, smooth(share / 0.4), up, s);
            }
        }
        // the crown thrown out of its mouth
        for (int k = 0; k < 5; k++) {
            int s = seed + 700 + k * 3;
            double cyc = frac(up / 11.0 + rnd(s, 1));
            double turn = up * 0.26 + k * TURN / 5.0;
            double r = PhoenixRules.twisterRadius(PhoenixRules.TWISTER_HEIGHT) * (0.9 + 0.5 * cyc);
            light(sink, x + Math.cos(turn) * r, y + tall * (1.0 + 0.12 * cyc), z + Math.sin(turn) * r, (0.85 - 0.5 * cyc) * share, Math.cos(turn) + Math.sin(turn),
                0.7, Math.sin(turn) - Math.cos(turn), 1.8, 0.6 - 0.25 * cyc, share * smooth(cyc / 0.2) * (1.0 - smooth((cyc - 0.5) / 0.5)), up, s);
        }
        for (int e = 0; e < 16; e++) {
            double cyc = frac(up / 14.0 + rnd(seed, 400 + e));
            double h = cyc * tall * 1.1;
            double r = PhoenixRules.twisterRadius(h) * (0.9 + 0.5 * cyc);
            double turn = up * 0.55 + rnd(seed, 420 + e) * TURN + cyc * 5.0;
            FireMesh.streak(sink, x + Math.cos(turn) * r, y + h, z + Math.sin(turn) * r, -Math.sin(turn), 0.6, Math.cos(turn), 0.45, 0.05,
                e % 3 == 0 ? GOLD : SPARK, share * (1.0 - cyc));
        }
        glow(sink, x, y + tall * 0.5, z, PhoenixRules.TWISTER_RADIUS * 1.3, GLOW, 0.12 * share);
    }

    /** How long the tornado's burst lasts (ticks). */
    public static final double SCATTER_LIFE = 26.0;

    /**
     * The tornado bursting out of itself, its foot at (x, y, z), {@code grown} of its size, {@code age} ticks ago: its walls flung out all
     * round in great flames that turn on as they go, a ball of fire at its foot, a ring of shock through the air, sparks.
     */
    public static void scatter(FireMesh.Sink sink, double x, double y, double z, double grown, double age, int seed) {
        if (age < 0.0 || age >= SCATTER_LIFE || grown <= 0.05) {
            return;
        }
        double u = age / SCATTER_LIFE;
        double fade = 1.0 - smooth((u - 0.75) / 0.25);
        double left = 1.0 - 0.8 * smooth((u - 0.25) / 0.75);
        double reach = PhoenixRules.TWISTER_BLAST * grown;
        blast(sink, x, y + 1.4, z, reach * 0.5, age, seed);
        for (int k = 0; k < 16; k++) {
            int s = seed + 50 + k * 9;
            int floor = k % 2;
            double turn = k * TURN / 16.0 + 0.5 * hang(age / 14.0) + 0.3 * rnd(s, 1);
            double out = reach * (0.35 + (0.6 + 0.15 * rnd(s, 2)) * hang(age / 12.0));
            double high = (floor == 0 ? 0.9 : 3.4) * grown + 1.4 * u;
            double size = reach * (0.2 + 0.06 * rnd(s, 3)) * left;
            double c = Math.cos(turn);
            double sn = Math.sin(turn);
            light(sink, x + c * out, y + high, z + sn * out, size, c - 0.5 * sn, 0.35, sn + 0.5 * c, 1.3, (k % 4 == 0 ? 0.95 : 0.75) - 0.45 * u, fade, age, s);
        }
        if (age < 12.0) {
            double t = age / 12.0;
            FireMesh.ring(sink, x, y + 1.4, z, 0.0, 1.0, 0.0, reach * (0.4 + 1.1 * hang(t)), 0.9 * (1.0 - t), 0.5, 0xE8F8FF, 0.75 * (1.0 - t));
        }
        sparks(sink, x, y + 1.4, z, reach * 0.9, age, 16, seed + 300);
    }

    /** The wings' wind gathering fire round the phoenix while the tornado charges ({@code t} ticks of {@link PhoenixRules#TWISTER_CHARGE}). */
    public static void gathering(FireMesh.Sink sink, double x, double y, double z, double t, int seed) {
        double u = clamp(t / PhoenixRules.TWISTER_CHARGE);
        for (int k = 0; k < 12; k++) {
            double cyc = frac(t / 12.0 + rnd(seed, k));
            double r = (3.2 - 2.4 * cyc) * (0.6 + 0.4 * u);
            double turn = t * 0.35 + k * 0.52 + cyc * 2.2;
            double h = 0.3 + 1.6 * rnd(seed, k + 30) + 0.6 * cyc;
            double tx = -Math.sin(turn);
            double tz = Math.cos(turn);
            flame(sink, x + Math.cos(turn) * r, y + h, z + Math.sin(turn) * r, 0.12 + 0.12 * u, tx, 0.3, tz, 2.2, 0.6, 0.55 + 0.25 * cyc,
                u * smooth(cyc / 0.2) * (1.0 - cyc * 0.5), t, seed + k);
            FireMesh.streak(sink, x + Math.cos(turn - 0.3) * (r + 0.3), y + h, z + Math.sin(turn - 0.3) * (r + 0.3), tx, 0.1, tz, 0.8, 0.04,
                k % 3 == 0 ? GOLD : SPARK, u * (1.0 - cyc));
        }
        FireMesh.ring(sink, x, y + 1.0, z, 0.0, 1.0, 0.0, 2.6 - 1.0 * u, 0.3, 0.2, GLOW, 0.35 * u);
    }

    // ------------------------------------------------------------------------------------------------------ Morning Sun

    /**
     * Morning Sun gathering in the beak at (x, y, z), {@code radius} round, {@code age} ticks into its charge: Diable Jambe's own fire
     * made into a ball (a white-gold heart in a skin of blue flame, tongues licking up off it and thinning as their cycle runs, the
     * flames swirling round it), embers drawn in to it from all round, its light.
     */
    public static void sunBall(FireMesh.Sink sink, double x, double y, double z, double radius, double age, int seed) {
        double r = Math.max(0.15, radius);
        glow(sink, x, y, z, r * 3.4, GLOW, 0.24);
        glow(sink, x, y, z, r * 1.9, 0xFFE9A0, 0.14);
        flame(sink, x, y, z, r * (0.88 + 0.05 * Math.sin(age * 0.7)), 0.0, -1.0, 0.0, 0.25, 0.5, 0.93, 1.0, age, seed);
        flame(sink, x, y, z, r * 0.62, 0.0, 1.0, 0.0, 0.2, 0.3, 0.95, 1.0, age, seed + 1);
        int tongues = 14;
        for (int k = 0; k < tongues; k++) {
            double phase = frac(age / 7.0 + rnd(seed, k));
            double turn = rnd(seed, k + 40) * Math.PI * 2.0 + age * 0.12;
            double lat = (rnd(seed, k + 60) - 0.5) * 2.4;
            double cx = Math.cos(turn) * Math.cos(lat);
            double cy = Math.sin(lat);
            double cz = Math.sin(turn) * Math.cos(lat);
            double out = r * (0.85 + 0.6 * phase);
            double rise = phase * r * 0.6;
            double size = r * (0.46 + 0.2 * rnd(seed, k + 80)) * (1.0 - 0.55 * phase);
            double alpha = smooth(phase / 0.15) * (1.0 - smooth((phase - 0.55) / 0.45));
            light(sink, x + cx * out, y + cy * out + rise, z + cz * out, size, -cx, -cy - 0.8, -cz, 1.4, 0.72 - 0.34 * phase, alpha,
                age, seed + k * 13);
        }
        for (int e = 0; e < 10; e++) {
            double cyc = frac(age / 10.0 + rnd(seed, e + 200));
            double turn = rnd(seed, e + 220) * Math.PI * 2.0;
            double lat = (rnd(seed, e + 240) - 0.5) * 2.0;
            double d = r * (1.2 + 3.5 * (1.0 - cyc));
            double cx = Math.cos(turn) * Math.cos(lat);
            double cy = Math.sin(lat);
            double cz = Math.sin(turn) * Math.cos(lat);
            FireMesh.streak(sink, x + cx * d, y + cy * d, z + cz * d, -cx, -cy, -cz, 0.3 + 0.2 * r, 0.03, e % 2 == 0 ? GOLD : SPARK,
                0.9 * smooth(cyc / 0.3));
        }
    }

    /** Morning Sun in flight at (x, y, z) along (vx, vy, vz): its ball, and its fire streaming back off it. */
    public static void sunFlight(FireMesh.Sink sink, double x, double y, double z, double vx, double vy, double vz, double radius, double age,
                                 int seed) {
        sunBall(sink, x, y, z, radius, age + 20.0, seed);
        double l = Math.max(1.0E-6, Math.sqrt(vx * vx + vy * vy + vz * vz));
        for (int k = 0; k < 7; k++) {
            double flow = frac(age / 6.0 + rnd(seed, k + 60));
            double turn = k * GOLDEN;
            double back = radius * (0.5 + 3.2 * flow);
            double off = radius * 0.55 * (1.0 - 0.6 * flow);
            FireMesh.basis(vx / l, vy / l, vz / l, B);
            double c = Math.cos(turn) * off;
            double s = Math.sin(turn) * off;
            light(sink, x - vx / l * back + B[0] * c + B[3] * s, y - vy / l * back + B[1] * c + B[4] * s, z - vz / l * back + B[2] * c + B[5] * s,
                radius * (0.62 - 0.4 * flow), -vx, -vy, -vz, 1.9, 0.9 - 0.45 * flow, 1.0 - smooth((flow - 0.55) / 0.45), age, seed + 50 + k);
        }
    }

    /** How long Morning Sun's explosion lasts (ticks). */
    public static final double BOOM_LIFE = 70.0;

    /**
     * Morning Sun bursting at (x, y, z), {@code radius} its blast's, {@code age} ticks ago: a blinding white-blue flash, a ball of gold
     * swelling to the blast's edge and tearing into great blue flames, a column climbing out of it, rings and a shell of shock, sparks on
     * arcs, its light. Out of a blast of {@link #RISER} blocks and more a phoenix of flame rises, spreads its wings and goes out.
     */
    public static void boom(FireMesh.Sink sink, double x, double y, double z, double radius, double age, int seed) {
        if (age < 0.0 || age > BOOM_LIFE) {
            return;
        }
        double rr = Math.max(2.0, radius);
        // the flames burn down before they thin out: smaller and bluer, never a fading ghost of themselves
        double left = 1.0 - 0.8 * smooth((age - 12.0) / 34.0);
        double fade = 1.0 - smooth((age - 36.0) / 10.0);
        if (age < 8.0) {
            double t = age / 8.0;
            glow(sink, x, y, z, rr * (1.2 + 1.8 * hang(t)), 0xEAF8FF, 0.85 * (1.0 - t));
        }
        glow(sink, x, y + rr * 0.3, z, rr * 2.0, GLOW, 0.4 * clamp(1.0 - age / 45.0));
        if (fade > 0.01) {
            // its heart, gold, then the ball torn into flames all round it
            light(sink, x, y + rr * 0.25 * hang(age / 16.0), z, rr * (0.34 + 0.24 * smooth(age / 4.0)) * left, 0.0, 1.0, 0.0, 0.3,
                1.0 - 0.014 * age, fade, age, seed + 1);
            int n = 12;
            for (int i = 0; i < n; i++) {
                int s = seed * 13 + i;
                double h = 1.0 - 1.6 * (i + 0.5) / n;
                double c = Math.sqrt(Math.max(0.0, 1.0 - h * h));
                double turn = i * GOLDEN + rnd(seed, 2) * TURN + age * 0.008;
                double dx = Math.cos(turn) * c;
                double dz = Math.sin(turn) * c;
                double out = rr * (0.15 + (0.55 + 0.2 * rnd(s, 1)) * hang(age / 14.0));
                double size = rr * (0.27 + 0.1 * rnd(s, 2)) * smooth((age + 2.0) / 5.0) * left;
                double cool = age / (30.0 + 14.0 * rnd(s, 3));
                light(sink, x + dx * out, y + h * out * 0.85 + rr * 0.35 * smooth(age / 30.0), z + dz * out, size, dx, h * 0.6 + 0.6, dz, 0.9,
                    Math.max(0.3, (i % 3 == 0 ? 1.0 : 0.84) - 0.55 * cool), fade, age, s);
            }
            // the column climbing out of it
            double climb = rr * (0.4 + 0.95 * hang(age / 22.0));
            for (int k = 0; k < 3; k++) {
                light(sink, x + Math.sin(age * 0.2 + k * 2.0) * rr * 0.07, y + climb * (0.4 + 0.3 * k), z + Math.cos(age * 0.17 + k) * rr * 0.07,
                    rr * (0.3 - 0.04 * k) * smooth(age / 6.0) * left, 0.0, 1.0, 0.0, 1.3, 0.9 - 0.14 * k - 0.012 * age, fade, age * 1.2, seed + 60 + k);
            }
        }
        if (age < 12.0) {
            double t = age / 12.0;
            FireMesh.shell(sink, x, y, z, rr * (0.5 + 1.6 * Math.sqrt(t)), 0xEAF8FF, 0.0, 0.7 * (1.0 - t));
        }
        for (int k = 0; k < 2; k++) {
            double t = (age - 4.0 * k) / 15.0;
            if (t > 0.0 && t < 1.0) {
                FireMesh.ring(sink, x, y, z, 0.0, 1.0, 0.0, rr * (0.6 + (1.5 + 0.6 * k) * hang(t)), rr * 0.3 * (1.0 - t) + 0.2, rr * 0.16, k == 0 ? 0xDDF6FF : GOLD,
                    0.75 * (1.0 - t));
            }
        }
        sparks(sink, x, y, z, rr, age, 24, seed + 60);
        if (rr >= RISER) {
            riser(sink, x, y, z, rr, age, rnd(seed, 9) * TURN, seed + 5000);
        }
    }

    /** The least blast a phoenix rises out of (blocks). */
    public static final double RISER = 5.4;
    /** When it leaves the fire and when it is gone (ticks after the blast). */
    static final double RISE_AT = 7.0;
    static final double RISE_OVER = 66.0;
    /** Its feathers of flame: {along the wing or the tail (0 to 1), how far back, how big}. */
    static final double[][] WING = {{0.14, 0.02, 0.2}, {0.32, -0.04, 0.2}, {0.5, -0.02, 0.19}, {0.68, 0.06, 0.17}, {0.86, 0.18, 0.14}, {1.0, 0.32, 0.1},
        {0.3, 0.2, 0.16}, {0.52, 0.28, 0.15}, {0.72, 0.38, 0.12}};

    /**
     * The phoenix of flame that rises out of Morning Sun's blast at (x, y, z) ({@code radius} blocks), turned {@code yaw} (radians): great
     * flames in a bird's shape, its wings folded up as it leaves the fire, beaten down and spread, its neck stretched up and its tails trailing
     * under it; at the top of its climb it goes out.
     */
    static void riser(FireMesh.Sink sink, double x, double y, double z, double radius, double age, double yaw, int seed) {
        double t = (age - RISE_AT) / (RISE_OVER - RISE_AT);
        if (t <= 0.0 || t >= 1.0) {
            return;
        }
        double k = radius * 0.62 * (0.7 + 0.3 * smooth(t / 0.3));
        double alpha = smooth(t / 0.08) * (1.0 - smooth((t - 0.72) / 0.28));
        double by = y + radius * (0.3 + 1.55 * smooth(t / 0.85));
        double fx = -Math.sin(yaw);
        double fz = Math.cos(yaw);
        double rx = Math.cos(yaw);
        double rz = Math.sin(yaw);
        double cool = 0.16 * t;
        // body, neck and head, its beak ahead
        puffAt(sink, x, by, z, rx, rz, fx, fz, 0.0, 0.0, 0.0, 0.3 * k, 0.0, 1.0, 0.0, 0.7, 0.92 - cool, alpha, age, seed);
        puffAt(sink, x, by, z, rx, rz, fx, fz, 0.0, 0.34 * k, 0.08 * k, 0.2 * k, 0.0, 1.0, 0.1, 0.9, 0.86 - cool, alpha, age, seed + 1);
        puffAt(sink, x, by, z, rx, rz, fx, fz, 0.0, 0.6 * k, 0.16 * k, 0.15 * k, 0.0, 0.9, 0.5, 1.0, 0.95 - cool, alpha, age, seed + 2);
        puffAt(sink, x, by, z, rx, rz, fx, fz, 0.0, 0.66 * k, 0.36 * k, 0.075 * k, 0.0, -0.1, 1.0, 1.8, 0.97 - cool, alpha, age, seed + 3);
        puffAt(sink, x, by, z, rx, rz, fx, fz, 0.0, 0.82 * k, 0.0, 0.1 * k, 0.0, 0.8, -0.8, 1.8, 0.7 - cool, alpha, age, seed + 4);
        // the wings: up together out of the fire, then beaten down and out
        double lift = 1.25 - 1.0 * smooth((t - 0.08) / 0.3) + 0.55 * smooth((t - 0.45) / 0.3);
        for (int side = -1; side <= 1; side += 2) {
            for (int i = 0; i < WING.length; i++) {
                double a = lift * (0.75 + 0.35 * WING[i][0]); // the tip a little behind the beat
                double along = WING[i][0] * 1.65 * k;
                double wx = side * (0.14 * k + along * Math.cos(a));
                double wy = 0.16 * k + along * Math.sin(a) - WING[i][1] * 0.75 * k;
                double wz = -WING[i][1] * 0.35 * k;
                puffAt(sink, x, by, z, rx, rz, fx, fz, wx, wy, wz, WING[i][2] * k * 1.05, side * Math.cos(a) * 0.8, Math.sin(a) * 0.5 - 0.7, -0.4, 1.4,
                    (i < 3 ? 0.8 : 0.62) - 0.12 * WING[i][0] - cool, alpha, age, seed + 20 + i * 3 + side);
            }
        }
        // the three tails trailing under it
        for (int tail = -1; tail <= 1; tail++) {
            for (int i = 0; i < 4; i++) {
                double down = (0.34 + 0.27 * i) * k;
                double sway = 0.1 * k * Math.sin(age * 0.22 - i * 0.8 + tail) + tail * (0.1 + 0.11 * i) * k;
                puffAt(sink, x, by, z, rx, rz, fx, fz, sway, -down, -0.1 * k * i, (0.17 - 0.025 * i) * k, tail * 0.3, -1.0, -0.2, 1.5,
                    (i == 3 ? 0.88 : 0.66 - 0.07 * i) - cool, alpha, age, seed + 60 + tail * 7 + i);
            }
        }
    }

    /** A flame at ({@code right}, {@code up}, {@code ahead}) of (x, y, z), streaming the way given in the same frame. */
    static void puffAt(FireMesh.Sink sink, double x, double y, double z, double rx, double rz, double fx, double fz, double right, double up, double ahead,
                       double radius, double vr, double vu, double va, double stretch, double heat, double alpha, double time, int seed) {
        light(sink, x + rx * right + fx * ahead, y + up, z + rz * right + fz * ahead, radius, rx * vr + fx * va, vu, rz * vr + fz * va, stretch, heat, alpha, time,
            seed);
    }

    /** How many places the flames left on the floor stand at, {@code radius} blocks round. */
    public static int places(double radius) {
        return Math.max(7, Math.min(16, (int) (4 + radius * 2.4)));
    }

    /** Where the {@code k}th of them is: {across, along} off the middle (blocks). */
    public static double[] place(int seed, int k, double radius) {
        double out = radius * Math.sqrt((k + 0.4) / places(radius)) * (0.9 + 0.1 * rnd(seed, k + 30));
        double turn = k * GOLDEN + rnd(seed, 1) * TURN;
        return new double[] {Math.cos(turn) * out, Math.sin(turn) * out};
    }

    /**
     * The flames Morning Sun leaves where it burst, on the floor round (x, y, z), {@code radius} blocks, {@code age} ticks old, out at
     * {@link PhoenixRules#POOL_LIFE}: blue and gold fire standing on the ground there ({@code heights} off y at each of its places, none
     * where that is no number; null: level), licking up and dying back, embers rising.
     */
    public static void pool(FireMesh.Sink sink, double x, double y, double z, double radius, double age, int seed, double[] heights) {
        double life = PhoenixRules.POOL_LIFE;
        if (age < 0.0 || age > life || radius <= 0.0) {
            return;
        }
        double grow = smooth(age / 8.0) * (1.0 - smooth((age - (life - 25.0)) / 25.0));
        for (int i = 0; i < places(radius); i++) {
            double high = heights == null ? 0.0 : heights[i];
            if (Double.isNaN(high)) {
                continue;
            }
            double[] at = place(seed, i, radius);
            double big = (0.2 + 0.03 * radius) * (0.75 + 0.5 * rnd(seed, i + 300)) * (0.35 + 0.65 * grow);
            // a flame standing on the ground, its point up (a puff is drawn out behind the way it is told it moves), and a tip torn off it
            // that climbs away and burns out
            light(sink, x + at[0], y + high + big * 0.75, z + at[1], big * (1.0 + 0.12 * Math.sin(age * 0.6 + i)), 0.18 * Math.sin(age * 0.21 + i), -1.0,
                0.18 * Math.cos(age * 0.17 + i), 1.7, i % 4 == 0 ? 0.84 : 0.66, smooth(grow / 0.4), age, seed + i * 31);
            double cyc = frac(age / 13.0 + rnd(seed, i + 340));
            light(sink, x + at[0] + 0.2 * Math.sin(age * 0.2 + i * 2.0), y + high + big * (1.7 + 2.6 * cyc), z + at[1] + 0.2 * Math.cos(age * 0.23 + i), big * 0.55 * (1.0 - 0.6 * cyc),
                0.0, -1.0, 0.0, 1.3, 0.6 - 0.3 * cyc, grow * smooth(cyc / 0.2) * (1.0 - smooth((cyc - 0.6) / 0.4)), age, seed + i * 31 + 13);
        }
        glow(sink, x, y + 0.4, z, radius * 1.3, GLOW, 0.16 * grow);
    }

    // ------------------------------------------------------------------------------------------------------ the body's own flames

    /**
     * The body burning with blue and yellow flame as it is made whole (the regeneration), its feet at (x, y, z), {@code height} tall,
     * {@code age} ticks of {@code life}: the fire catching from the feet up, tongues licking up all over it (Diable Jambe's), embers
     * rising, dying back as it ends.
     */
    public static void regen(FireMesh.Sink sink, double x, double y, double z, double height, double age, double life, int seed) {
        if (age < 0.0 || age > life) {
            return;
        }
        double caught = smooth(age / 6.0);
        double out = 1.0 - smooth((age - (life - 12.0)) / 12.0);
        double power = caught * out;
        // Diable Jambe's fire over the whole body, catching from the feet up: rings of anchors climbing as it takes
        int rings = 3;
        int round = 3;
        double[] pts = new double[rings * round * 3];
        int n = 0;
        for (int k = 0; k < rings; k++) {
            double up = (k + 0.3) / rings;
            if (up > caught + 0.1) {
                continue;
            }
            for (int j = 0; j < round; j++) {
                double turn = Math.PI * 2.0 * (j + 0.5 * (k % 2)) / round + age * 0.03;
                pts[n * 3] = x + Math.cos(turn) * 0.28;
                pts[n * 3 + 1] = y + height * up;
                pts[n * 3 + 2] = z + Math.sin(turn) * 0.28;
                n++;
            }
        }
        com.hexhaki.piece.blackleg.LegFire.flames(sink, pts, n, 0.2, power, age, BANDS, 0.8, GOLD, seed);
    }

    /**
     * The human's shape as a change's fire burns on it (world points): head, chest, shoulders, elbows, hands, hips, knees and feet of a
     * body {@code height} tall standing at (x, y, z) turned to {@code yaw}.
     */
    public static double[] humanShape(double x, double y, double z, float yaw, double height) {
        double h = height / 1.8;
        double[][] body = {{0, 1.62}, {0, 1.25}, {0.36, 1.38}, {-0.36, 1.38}, {0.42, 1.05}, {-0.42, 1.05}, {0.42, 0.75}, {-0.42, 0.75},
            {0.13, 0.78}, {-0.13, 0.78}, {0.13, 0.42}, {-0.13, 0.42}, {0.13, 0.06}, {-0.13, 0.06}};
        return shape(x, y, z, yaw, body, h, 0.0);
    }

    /** The arms and the wings they become (world points): from each shoulder out along the wing to its tip, and the tails at the back. */
    public static double[] wingShape(double x, double y, double z, float yaw) {
        double[][] wings = {{0.38, 1.4}, {0.75, 1.48}, {1.1, 1.56}, {1.45, 1.62}, {1.8, 1.66}, {-0.38, 1.4}, {-0.75, 1.48}, {-1.1, 1.56},
            {-1.45, 1.62}, {-1.8, 1.66}, {0.0, 0.85}, {0.0, 0.55}};
        double[] out = shape(x, y, z, yaw, wings, 1.0, 0.0);
        // the tails trail behind the lower back
        double a = Math.toRadians(yaw);
        for (int k = 10; k < 12; k++) {
            out[k * 3] += Math.sin(a) * 0.35;
            out[k * 3 + 2] -= Math.cos(a) * 0.35;
        }
        return out;
    }

    static double[] shape(double x, double y, double z, float yaw, double[][] points, double h, double ahead) {
        double a = Math.toRadians(yaw);
        double rx = -Math.cos(a);
        double rz = -Math.sin(a);
        double fx = -Math.sin(a);
        double fz = Math.cos(a);
        double[] out = new double[points.length * 3];
        for (int i = 0; i < points.length; i++) {
            out[i * 3] = x + rx * points[i][0] + fx * ahead;
            out[i * 3 + 1] = y + points[i][1] * h;
            out[i * 3 + 2] = z + rz * points[i][0] + fz * ahead;
        }
        return out;
    }

    /** A crewmate mended by the phoenix's flames, its middle at (x, y, z), {@code height} tall, {@code age} ticks ago: soft rings of
     *  blue and gold flame rising round it and a glow. */
    public static final double MEND_LIFE = 16.0;

    public static void mend(FireMesh.Sink sink, double x, double y, double z, double height, double age, int seed) {
        if (age < 0.0 || age >= MEND_LIFE) {
            return;
        }
        double u = age / MEND_LIFE;
        double fade = 1.0 - smooth((u - 0.4) / 0.6);
        for (int i = 0; i < 2; i++) {
            double v = clamp(u * 1.3 - i * 0.25);
            FireMesh.ring(sink, x, y - height * 0.45 + height * v, z, 0.0, 1.0, 0.0, 0.55 + 0.1 * i, 0.16, 0.1, i == 0 ? GLOW : GOLD,
                0.7 * fade * (1.0 - v * 0.5));
        }
        for (int k = 0; k < 6; k++) {
            double turn = k * Math.PI / 3.0 + age * 0.2;
            double up = frac(u * 1.4 + k / 6.0);
            flame(sink, x + Math.cos(turn) * 0.5, y - height * 0.4 + height * up, z + Math.sin(turn) * 0.5, 0.12 * (1.0 - up * 0.5), 0.0, 1.0, 0.0,
                1.2, 0.8 - 0.3 * up, fade, age, seed + k);
        }
        glow(sink, x, y, z, height * 0.8, GLOW, 0.25 * fade);
    }
}

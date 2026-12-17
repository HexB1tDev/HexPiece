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
        flame(sink, x, y, z, 0.15 * in * flick, -vx, -vy, -vz, 1.6, 0.35, 0.8, 0.95, age, seed);
        flame(sink, x, y, z, 0.075 * in, -vx, -vy, -vz, 0.8, 0.2, 0.95, 1.0, age, seed + 3);
        for (int k = 0; k < 2; k++) {
            double back = 0.22 + 0.18 * k + 0.06 * Math.sin(age * 2.1 + k + seed);
            double wob = 0.05 * Math.sin(age * 1.3 + k * 2.0 + seed);
            flame(sink, x - vx * back * 1.6 + wob, y - vy * back * 1.6 + 0.04 * k, z - vz * back * 1.6 - wob, (0.1 - 0.03 * k) * in, -vx, -vy,
                -vz, 1.2, 0.5, 0.5 - 0.12 * k, 0.8 - 0.2 * k, age, seed + 11 + k);
        }
        glow(sink, x, y, z, 0.55, GLOW, 0.22 * in);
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

    /** Strands of flame wound round the vortex, the flames along each (blocks apart) and the ribbon's points. */
    static final int STRANDS = 3;
    static final double STEP = 0.9;
    static final double RIBBON_STEP = 0.3;
    static final double[] RIB = new double[2 * 3 * 64];

    /**
     * Blue Flames' vortex, its mouth at (x, y, z) running along (wx, wy, wz) (unit), (ux, uy, uz) and (vx, vy, vz) square to it,
     * {@code age} ticks after its launch: a hollow tornado lying on its side, three strands of blue and yellow flame wound round an empty
     * heart and spinning on along it (each a ribbon of fire with flames licking off it), thin rings of light circling it, embers whirled
     * off it; it runs out from the hand, and at its end unwinds and goes out.
     */
    public static void vortex(FireMesh.Sink sink, double x, double y, double z, double wx, double wy, double wz, double ux, double uy, double uz,
                              double vx, double vy, double vz, double age, int seed) {
        if (!PhoenixRules.flamesLive(age)) {
            return;
        }
        double length = PhoenixRules.flamesLength(age);
        double fade = 1.0 - smooth((age - (PhoenixRules.FLAMES_LIFE - PhoenixRules.FLAMES_FADE)) / PhoenixRules.FLAMES_FADE);
        double unwind = 1.0 + 0.6 * (1.0 - fade);
        double spin = age * 0.55;
        for (int strand = 0; strand < STRANDS; strand++) {
            // the strand's ribbon of fire: a band wound round the vortex, widest in its middle, thinning to its ends
            int pts = Math.min(63, (int) Math.ceil(length / RIBBON_STEP));
            for (int i = 0; i <= pts; i++) {
                double a = length * i / Math.max(1, pts);
                double r = PhoenixRules.flamesRadius(a) * unwind;
                double turn = spin + strand * Math.PI * 2.0 / STRANDS - a * 0.75;
                double c = Math.cos(turn);
                double sn = Math.sin(turn);
                double half = 0.22 * Math.sin(Math.PI * Math.min(1.0, a / Math.max(0.5, length))) + 0.05;
                double ox = (ux * c + vx * sn) * r;
                double oy = (uy * c + vy * sn) * r;
                double oz = (uz * c + vz * sn) * r;
                RIB[i * 6] = x + wx * (a - half) + ox;
                RIB[i * 6 + 1] = y + wy * (a - half) + oy;
                RIB[i * 6 + 2] = z + wz * (a - half) + oz;
                RIB[i * 6 + 3] = x + wx * (a + half) + ox * 1.04;
                RIB[i * 6 + 4] = y + wy * (a + half) + oy * 1.04;
                RIB[i * 6 + 5] = z + wz * (a + half) + oz * 1.04;
            }
            for (int i = 0; i < pts; i++) {
                double u = (i + 0.5) / pts;
                int ca = FireMesh.argb(0.75 * fade * (0.5 + 0.5 * u), strand == 0 ? GOLD : GLOW);
                int cb = FireMesh.argb(0.35 * fade, 0xFFFFFF);
                int k = i * 6;
                int j = (i + 1) * 6;
                FireMesh.quad(sink, RIB[k], RIB[k + 1], RIB[k + 2], ca, RIB[k + 3], RIB[k + 4], RIB[k + 5], cb, RIB[j + 3], RIB[j + 4], RIB[j + 5], cb,
                    RIB[j], RIB[j + 1], RIB[j + 2], ca);
            }
            // the flames licking off it, streaming round the way it turns
            int per = (int) Math.ceil(length / STEP);
            for (int i = 0; i <= per; i++) {
                double a = Math.min(length, i * STEP + (age * 0.35) % STEP);
                double r = PhoenixRules.flamesRadius(a) * unwind;
                double turn = spin + strand * Math.PI * 2.0 / STRANDS - a * 0.75 + 0.15;
                double c = Math.cos(turn);
                double sn = Math.sin(turn);
                double px = x + wx * a + (ux * c + vx * sn) * r;
                double py = y + wy * a + (uy * c + vy * sn) * r;
                double pz = z + wz * a + (uz * c + vz * sn) * r;
                double tx = -(ux * -sn + vx * c) + wx * 0.3;
                double ty = -(uy * -sn + vy * c) + wy * 0.3;
                double tz = -(uz * -sn + vz * c) + wz * 0.3;
                double head = 1.0 - smooth((a - (length - 1.2)) / 1.2) * (length < PhoenixRules.FLAMES_REACH - 0.1 ? 0.6 : 0.0);
                double cycle = frac(age / 7.0 + rnd(seed, strand * 40 + i));
                double size = (0.3 + 0.08 * Math.sin(a * 1.7 + age * 0.9 + strand)) * (0.8 + 0.35 * a / PhoenixRules.FLAMES_REACH) * head
                    * (1.0 - 0.35 * cycle);
                double heat = 0.86 - 0.42 * cycle - 0.1 * a / PhoenixRules.FLAMES_REACH;
                flame(sink, px, py, pz, size * fade, tx, ty, tz, 2.2, 0.55, heat, fade * (0.7 + 0.3 * smooth(cycle / 0.15)), age,
                    seed + strand * 97 + i);
            }
        }
        // ribbons of light round it, spinning on along it
        int rings = (int) (length / 2.2);
        for (int k = 0; k < rings; k++) {
            double a = (k + 0.5) * 2.2 + (age * 0.6) % 2.2;
            if (a > length) {
                continue;
            }
            double r = PhoenixRules.flamesRadius(a) * unwind * 1.08;
            FireMesh.arc(sink, x + wx * a, y + wy * a, z + wz * a, wx, wy, wz, r, 0.16 * fade, spin * 1.3 + k * 2.1, 3.4, 0.4,
                k % 2 == 0 ? GLOW : GOLD, 0.6 * fade);
        }
        // embers whirled off it
        for (int e = 0; e < 10; e++) {
            double a = rnd(seed, 300 + e) * length;
            double cyc = frac(age / 9.0 + rnd(seed, 320 + e));
            double r = PhoenixRules.flamesRadius(a) * (1.0 + 0.7 * cyc);
            double turn = spin * 1.2 + rnd(seed, 340 + e) * 6.28 + cyc * 2.0;
            double c = Math.cos(turn);
            double s = Math.sin(turn);
            FireMesh.streak(sink, x + wx * a + (ux * c + vx * s) * r, y + wy * a + (uy * c + vy * s) * r + cyc * 0.4, z + wz * a + (uz * c + vz * s) * r,
                -(ux * -s + vx * c), -(uy * -s + vy * c) + 0.3, -(uz * -s + vz * c), 0.35, 0.03, e % 3 == 0 ? GOLD : SPARK,
                fade * 0.9 * (1.0 - cyc));
        }
        // the flash at the hand as it is flung out
        if (age < 6.0) {
            flame(sink, x, y, z, 0.45 * (1.0 - age / 6.0) + 0.1, wx, wy, wz, 0.6, 0.95, 1.0 - age / 6.0, age, seed + 7);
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
        glow(sink, x, y, z, 2.6 * size, GLOW, 0.5 * on);
        for (int k = 0; k < 9; k++) {
            double back = (k / 9.0) * 2.6 * size;
            double turn = rnd(seed, k) * Math.PI * 2.0 + age * 0.8;
            double off = 0.35 * size * (0.5 + 0.5 * k / 9.0);
            FireMesh.basis(wx, wy, wz, B);
            double ox = (B[0] * Math.cos(turn) + B[3] * Math.sin(turn)) * off;
            double oy = (B[1] * Math.cos(turn) + B[4] * Math.sin(turn)) * off;
            double oz = (B[2] * Math.cos(turn) + B[5] * Math.sin(turn)) * off;
            double r = (0.55 - 0.035 * k) * size * (0.8 + 0.2 * Math.sin(age * 1.3 + k));
            flame(sink, x - wx * back + ox, y - wy * back + oy, z - wz * back + oz, r, -wx, -wy, -wz, 1.6, 0.92 - 0.05 * k, on, age, seed + k * 5);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the tornado

    /**
     * The phoenix's tornado, its foot at (x, y, z), {@code up} ticks after it rose, {@code over} ticks after it ended (-1 not yet): a
     * funnel of blue and yellow fire widening as it climbs, five bands of flame wound up its walls and racing round, rings of light
     * circling it at every height, embers spiralling up and out of its mouth; empty at its heart, where the phoenix hangs.
     */
    public static void twister(FireMesh.Sink sink, double x, double y, double z, double up, double over, int seed) {
        double share = PhoenixRules.twisterShare(up, over);
        if (share <= 0.01) {
            return;
        }
        double tall = PhoenixRules.TWISTER_HEIGHT * share;
        double spin = up * 0.42;
        int bands = 6;
        // the wind's bands: ribbons of light and fire wound up its walls
        for (int b = 0; b < bands; b++) {
            int pts = 26;
            for (int i = 0; i <= pts; i++) {
                double v = i / (double) pts;
                double h = v * tall;
                double r = PhoenixRules.twisterRadius(h / Math.max(0.3, share)) * (0.75 + 0.25 * share);
                double turn = spin + b * Math.PI * 2.0 / bands + v * 4.2;
                double c = Math.cos(turn);
                double sn = Math.sin(turn);
                double half = (0.35 + 0.6 * v) * Math.sin(Math.PI * Math.min(1.0, v * 1.1 + 0.05));
                RIB[i * 6] = x + c * r;
                RIB[i * 6 + 1] = y + h - half;
                RIB[i * 6 + 2] = z + sn * r;
                RIB[i * 6 + 3] = x + c * r * 1.03;
                RIB[i * 6 + 4] = y + h + half;
                RIB[i * 6 + 5] = z + sn * r * 1.03;
            }
            for (int i = 0; i < pts; i++) {
                double v = (i + 0.5) / pts;
                int ca = FireMesh.argb(0.85 * share * (0.45 + 0.55 * v), b % 3 == 0 ? GOLD : GLOW);
                int cb = FireMesh.argb(0.45 * share, b % 3 == 0 ? 0xFFF6C8 : 0xDDF6FF);
                int k = i * 6;
                int j = (i + 1) * 6;
                FireMesh.quad(sink, RIB[k], RIB[k + 1], RIB[k + 2], ca, RIB[k + 3], RIB[k + 4], RIB[k + 5], cb, RIB[j + 3], RIB[j + 4], RIB[j + 5], cb,
                    RIB[j], RIB[j + 1], RIB[j + 2], ca);
            }
            // the flames licking off each band, streaming round the way it turns and up
            int per = 7;
            for (int i = 0; i < per; i++) {
                double v = (i + frac(up * 0.04 + b * 0.13)) / per;
                double h = v * tall;
                double r = PhoenixRules.twisterRadius(h / Math.max(0.3, share)) * (0.75 + 0.25 * share);
                double turn = spin + b * Math.PI * 2.0 / bands + v * 4.2 + 0.12;
                double c = Math.cos(turn);
                double sn = Math.sin(turn);
                double cycle = frac(up / 8.0 + rnd(seed, b * 31 + i));
                double size = (0.28 + 0.24 * v) * (1.0 - 0.3 * cycle) * (0.6 + 0.4 * share);
                double heat = 0.86 - 0.22 * v - 0.2 * cycle;
                flame(sink, x + c * r, y + h, z + sn * r, size, sn, 0.5, -c, 2.0, 0.6, heat, share * (0.65 + 0.35 * smooth(cycle / 0.2)), up,
                    seed + b * 101 + i);
            }
        }
        for (int k = 0; k < 5; k++) {
            double h = (k + 0.5) / 5.0 * tall;
            double r = PhoenixRules.twisterRadius(h / Math.max(0.3, share)) * 1.08;
            FireMesh.arc(sink, x, y + h, z, 0.0, 1.0, 0.0, r, 0.2, spin * 1.6 + k * 1.7, 3.6, 0.5, k % 2 == 0 ? GLOW : GOLD, 0.5 * share);
        }
        for (int e = 0; e < 18; e++) {
            double cyc = frac(up / 14.0 + rnd(seed, 400 + e));
            double h = cyc * tall * 1.1;
            double r = PhoenixRules.twisterRadius(h) * (0.9 + 0.5 * cyc);
            double turn = spin * 1.3 + rnd(seed, 420 + e) * 6.28 + cyc * 5.0;
            FireMesh.streak(sink, x + Math.cos(turn) * r, y + h, z + Math.sin(turn) * r, -Math.sin(turn), 0.6, Math.cos(turn), 0.5, 0.04,
                e % 3 == 0 ? GOLD : SPARK, share * (1.0 - cyc));
        }
        glow(sink, x, y + tall * 0.5, z, PhoenixRules.TWISTER_RADIUS * 1.4, GLOW, 0.15 * share);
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
        glow(sink, x, y, z, r * 3.4, GLOW, 0.35);
        glow(sink, x, y, z, r * 1.8, 0xFFE9A0, 0.3);
        flame(sink, x, y, z, r * (0.88 + 0.05 * Math.sin(age * 0.7)), 0.0, 1.0, 0.0, 0.25, 0.5, 0.8, 0.98, age, seed);
        flame(sink, x, y, z, r * 0.62, 0.0, 1.0, 0.0, 0.2, 0.3, 0.95, 1.0, age, seed + 1);
        int tongues = 10;
        for (int k = 0; k < tongues; k++) {
            double phase = frac(age / 7.0 + rnd(seed, k));
            double turn = rnd(seed, k + 40) * Math.PI * 2.0 + age * 0.12;
            double lat = (rnd(seed, k + 60) - 0.5) * 2.4;
            double cx = Math.cos(turn) * Math.cos(lat);
            double cy = Math.sin(lat);
            double cz = Math.sin(turn) * Math.cos(lat);
            double out = r * (0.85 + 0.6 * phase);
            double rise = phase * r * 0.6;
            double size = r * (0.42 + 0.2 * rnd(seed, k + 80)) * (1.0 - 0.55 * phase);
            double alpha = smooth(phase / 0.15) * (1.0 - smooth((phase - 0.55) / 0.45));
            flame(sink, x + cx * out, y + cy * out + rise, z + cz * out, size, cx * 0.5, cy * 0.5 + 1.0, cz * 0.5, 1.1, 0.8 - 0.42 * phase, alpha,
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
        for (int k = 1; k <= 3; k++) {
            double back = k * radius * 0.9;
            flame(sink, x - vx / l * back, y - vy / l * back, z - vz / l * back, radius * (0.8 - 0.16 * k), -vx, -vy, -vz, 2.2, 0.85 - 0.1 * k,
                1.0 - 0.2 * k, age, seed + 50 + k);
        }
    }

    /** How long Morning Sun's explosion lasts (ticks). */
    public static final double BOOM_LIFE = 70.0;

    /**
     * Morning Sun bursting at (x, y, z), {@code radius} its blast's, {@code age} ticks ago: the dragon's great explosion in the phoenix's
     * colours and Diable Jambe's fire. A blinding white-blue flash, a fireball that climbs and rolls out into a crown, burning from white
     * through gold to deep blue and going out (no smoke: the phoenix's fire leaves embers), a shock shell, rings of shock and shock
     * crescents, sparks on arcs, its light.
     */
    public static void boom(FireMesh.Sink sink, double x, double y, double z, double radius, double age, int seed) {
        if (age < 0.0 || age > BOOM_LIFE) {
            return;
        }
        double rr = Math.max(2.0, radius);
        double fb = rr * 0.6;
        double k = Math.sqrt(rr);
        if (age < 7.0) {
            double t = age / 7.0;
            glow(sink, x, y, z, rr * (3.0 + 2.0 * t), 0xEAF8FF, 0.9 * (1.0 - t));
            flame(sink, x, y, z, fb * (0.55 + 0.45 * smooth(age / 2.5)), 0.0, 1.0, 0.0, 0.2, 1.05, 1.0 - 0.5 * t, age, seed + 1);
        }
        glow(sink, x, y + fb * 0.6, z, rr * 2.4, GLOW, 0.5 * clamp(1.0 - age / 50.0));
        double top = fb * (0.3 + 1.3 * smooth(age / 40.0));
        int n = 12;
        for (int i = 0; i < n; i++) {
            int s = seed * 13 + i;
            double around = (i + rnd(s, 1) * 0.6) / n * Math.PI * 2.0;
            double spread = smooth((age - 4.0) / 30.0);
            double ball = fb * (0.2 + 0.5 * rnd(s, 2)) * smooth(age / 4.0);
            double ringR = fb * (0.6 + 0.9 * spread);
            double roll = around + age * 0.01;
            double out = ball + (ringR - ball) * spread;
            double dy = (rnd(s, 3) - 0.4) * ball;
            double px = x + Math.cos(roll) * out;
            double py = y + top * spread + dy * (1.0 - 0.5 * spread);
            double pz = z + Math.sin(roll) * out;
            double size = fb * (0.42 + 0.2 * rnd(s, 5)) * (0.55 + 0.45 * smooth(age / 4.0)) * (1.0 - 0.55 * clamp((age - 25.0) / 40.0));
            double burn = 26.0 + 22.0 * rnd(s, 6);
            // white through gold to blue as it burns, then thinning away (the phoenix's fire never goes to smoke or to a dark blue)
            double heat = Math.max(0.4, 1.1 - 0.7 * age / burn);
            double fade = 1.0 - smooth((age - burn * 0.8) / (BOOM_LIFE - burn * 0.8));
            flame(sink, px, py, pz, size, Math.cos(roll), 0.6, Math.sin(roll), 0.5, heat, fade, age * 1.3, s);
        }
        // tongues of Diable Jambe's fire licking up off the burst
        for (int i = 0; i < 10; i++) {
            double phase = frac(age / 9.0 + rnd(seed, 600 + i));
            double turn = rnd(seed, 620 + i) * Math.PI * 2.0;
            double out = fb * (0.5 + 0.6 * rnd(seed, 640 + i)) * smooth(age / 6.0);
            double life = clamp((BOOM_LIFE * 0.7 - age) / 15.0);
            flame(sink, x + Math.cos(turn) * out, y + phase * fb * 1.6 + top * 0.3, z + Math.sin(turn) * out, fb * 0.35 * (1.0 - 0.6 * phase),
                0.0, 1.0, 0.0, 1.2, 0.85 - 0.45 * phase, life * smooth(phase / 0.15) * (1.0 - smooth((phase - 0.5) / 0.5)), age, seed + 700 + i);
        }
        if (age < 12.0) {
            double t = age / 12.0;
            FireMesh.shell(sink, x, y, z, rr * (0.6 + 2.8 * Math.sqrt(t)), 0xFFFFFF, 0.0, 0.85 * (1.0 - t));
            for (int i = 0; i < 4; i++) {
                double a = rnd(seed, 50 + i) * Math.PI * 2.0;
                double lift = 0.3 + 0.5 * rnd(seed, 60 + i);
                FireMesh.arc(sink, x, y, z, Math.cos(a) * (1.0 - lift), lift, Math.sin(a) * (1.0 - lift), rr * (0.9 + 2.4 * Math.sqrt(t)),
                    0.3 + 0.3 * rr * (1.0 - t), rnd(seed, 70 + i) * 6.28, 3.8, 0.0, i % 2 == 0 ? 0xFFFFFF : GOLD, 0.85 * (1.0 - t));
            }
        }
        if (age < 22.0) {
            double t = age / 22.0;
            FireMesh.ring(sink, x, y, z, 0.0, 1.0, 0.0, rr * (0.8 + 3.0 * Math.sqrt(t)), rr * 0.5 * (1.0 - t) + 0.4, rr * 0.2, GLOW,
                0.8 * (1.0 - t));
        }
        for (int i = 0; i < 24; i++) {
            double l = 12.0 + 8.0 * rnd(seed + 60, i);
            if (age > l) {
                continue;
            }
            double a = rnd(seed + 61, i) * Math.PI * 2.0;
            double up = 0.1 + 0.8 * rnd(seed + 62, i);
            double dx = Math.cos(a) * (1.0 - up * 0.6);
            double dz = Math.sin(a) * (1.0 - up * 0.6);
            double speed = (0.6 + 1.0 * rnd(seed + 63, i)) * k * 0.6;
            FireMesh.streak(sink, x + dx * speed * age, y + up * speed * age - 0.025 * age * age, z + dz * speed * age, dx * speed,
                up * speed - 0.05 * age, dz * speed, 1.4 + rr * 0.25, 0.1 + 0.04 * k, i % 2 == 0 ? GOLD : SPARK, 1.0 - age / l);
        }
    }

    /**
     * The flames Morning Sun leaves where it burst, on the floor at (x, y, z), {@code radius} round, {@code age} ticks old, out at
     * {@link PhoenixRules#POOL_LIFE}: a pool of blue and yellow fire, tongues licking up all over it and dying back, embers rising.
     */
    public static void pool(FireMesh.Sink sink, double x, double y, double z, double radius, double age, int seed) {
        double life = PhoenixRules.POOL_LIFE;
        if (age < 0.0 || age > life || radius <= 0.0) {
            return;
        }
        double grow = smooth(age / 8.0) * (1.0 - smooth((age - (life - 25.0)) / 25.0));
        int n = Math.max(8, Math.min(22, (int) (radius * radius * 1.4)));
        for (int i = 0; i < n; i++) {
            double a = (i + rnd(seed, i) * 0.8) / n * Math.PI * 2.0 * 2.0;
            double d = radius * Math.sqrt((i + 0.5) / n) * (0.9 + 0.1 * rnd(seed, i + 30));
            double fx = x + Math.cos(a) * d;
            double fz = z + Math.sin(a) * d;
            double phase = frac(age / (8.0 + 4.0 * rnd(seed, i + 60)) + rnd(seed, i + 90));
            double size = (0.3 + 0.22 * rnd(seed, i + 120)) * (1.0 - 0.45 * phase) * grow;
            double alpha = grow * smooth(phase / 0.12) * (1.0 - smooth((phase - 0.6) / 0.4));
            flame(sink, fx, y + size * 0.8 + phase * 1.1, fz, size, 0.0, -1.0, 0.0, 2.4, 0.8, 0.84 - 0.4 * phase, alpha, age * 1.5, seed + i * 7);
        }
        for (int e = 0; e < 8; e++) {
            double cyc = frac(age / 16.0 + rnd(seed, e + 300));
            double a = rnd(seed, e + 320) * Math.PI * 2.0;
            double d = radius * rnd(seed, e + 340);
            FireMesh.streak(sink, x + Math.cos(a) * d, y + 0.2 + cyc * 2.2, z + Math.sin(a) * d, 0.0, 1.0, 0.0, 0.25, 0.025,
                e % 2 == 0 ? GOLD : SPARK, grow * (1.0 - cyc));
        }
        glow(sink, x, y + 0.4, z, radius * 1.3, GLOW, 0.2 * grow);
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
        int n = 16;
        for (int k = 0; k < n; k++) {
            double up = (k + 0.5) / n;
            if (up > caught + 0.1) {
                continue;
            }
            double phase = frac(age / 7.0 + rnd(seed, k));
            double turn = rnd(seed, k + 40) * Math.PI * 2.0 + age * 0.05;
            double off = 0.3 + 0.06 * rnd(seed, k + 80);
            double px = x + Math.cos(turn) * off;
            double py = y + height * up + phase * 0.5;
            double pz = z + Math.sin(turn) * off;
            double size = (0.18 + 0.1 * rnd(seed, k + 160)) * (1.0 - 0.5 * phase) * (0.7 + 0.3 * power);
            double alpha = power * smooth(phase / 0.15) * (1.0 - smooth((phase - 0.55) / 0.45));
            flame(sink, px, py, pz, size, 0.0, 1.0, 0.0, 1.1, 0.82 - 0.42 * phase, alpha, age, seed + k * 13);
        }
        for (int e = 0; e < 6; e++) {
            double cyc = frac(age / 12.0 + rnd(seed, e + 200));
            double turn = rnd(seed, e + 220) * Math.PI * 2.0;
            FireMesh.streak(sink, x + Math.cos(turn) * (0.3 + 0.3 * cyc), y + height * (0.2 + 0.9 * cyc), z + Math.sin(turn) * (0.3 + 0.3 * cyc),
                0.0, 1.0, 0.0, 0.18, 0.02, e % 2 == 0 ? GOLD : SPARK, power * (1.0 - cyc));
        }
        glow(sink, x, y + height * 0.5, z, height * 0.9, GLOW, 0.22 * power);
    }

    /**
     * A change of form at the feet (x, y, z), {@code height} the body's, {@code t} ticks into it ({@code full}: the full phoenix's, the
     * whole body swallowed in fire; else the half form's, fire bursting out of the back where the wings come): a column of blue and yellow
     * fire licking up round the body and a burst of feathers of flame flung out, and its light.
     */
    public static void change(FireMesh.Sink sink, double x, double y, double z, double height, double t, boolean full, int seed) {
        double life = full ? PhoenixRules.FULL_IN_TICKS + 6.0 : PhoenixRules.SEMI_IN_TICKS + 6.0;
        if (t < 0.0 || t > life) {
            return;
        }
        double out = 1.0 - smooth((t - (life - 8.0)) / 8.0);
        if (full) {
            regen(sink, x, y, z, height * 1.1, t, life, seed);
            double swell = smooth(t / PhoenixRules.BIRD_FROM);
            flame(sink, x, y + height * 0.55, z, (0.6 + 0.5 * swell) * out, 0.0, 1.0, 0.0, 0.6, 0.9, 0.85 * out * (1.0 - smooth((t - 10.0) / 8.0)),
                t, seed + 3);
        }
        double back = full ? 0.0 : 0.25;
        int n = full ? 10 : 7;
        for (int k = 0; k < n; k++) {
            double a = (k + rnd(seed, k + 500) * 0.6) / n * Math.PI * 2.0;
            double u = clamp(t / 9.0);
            double d = (0.3 + 2.2 * smooth(u)) * (0.8 + 0.4 * rnd(seed, k + 520));
            double lift = height * (full ? 0.5 : 0.72) + 0.6 * u;
            flame(sink, x + Math.cos(a) * d, y + lift + 0.4 * Math.sin(a * 2.0) * u, z + Math.sin(a) * d + back, 0.28 * (1.0 - 0.6 * u),
                Math.cos(a), 0.3, Math.sin(a), 1.6, 0.9 - 0.5 * u, out * (1.0 - u * 0.8), t, seed + k * 11);
        }
        glow(sink, x, y + height * 0.6, z, height * 1.6, GLOW, 0.4 * out * (1.0 - smooth(t / life)));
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

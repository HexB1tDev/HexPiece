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
package com.hexhaki.piece.mera;

import com.hexhaki.piece.blackleg.LegFire;
import com.hexhaki.piece.dragon.FireMesh;

/**
 * The Mera Mera no Mi's fire, drawn in 3D as every flame in HexPiece is: Black Leg's Diable Jambe fire (blackleg/LegFire's tongues
 * over dragon/FireMesh's banded puffs, the same colours, flat sharp bands), shaped into the fruit's moves: the burning arm and the fist
 * of fire (Flaming Fist), the fireflies (lime green, then orange once lit), the lances of fire and the lances left in a body, the
 * pillar where the user vanished, the streak of fire and the swirl where they come back (Ace), the Sun and its explosion, the fire
 * left burning on the ground, and the hole of fire a blow opens in the Logia body. Pure: client/mera/MeraFx places it, every client;
 * tools/preview/MeraShots renders it off-game. Every position is eye-relative.
 */
public final class MeraArt {
    private MeraArt() {
    }

    /** The fireflies' green before they are lit: deep green through lime to white, cut into bands as the red fire is. */
    public static final int[] LIME = {0x0B2E05, 0x17510A, 0x2A7A10, 0x45A818, 0x72D326, 0xA9EE4A, 0xDBFB9C, 0xF7FFE6};
    /** The warm glow round the fire, its white-hot heart, the embers. */
    static final int GLOW = 0xFF7A1E;
    static final int HOT = 0xFFF2B8;
    static final int EMBER = 0xFFB43A;
    static final int LIME_GLOW = 0x8BE23A;
    static final int LIME_EMBER = 0xC8FF6A;

    static final double[] B = new double[6];
    static final double[] PTS = new double[48 * 3];

    static double clamp(double v) {
        return v < 0.0 ? 0.0 : v > 1.0 ? 1.0 : v;
    }

    static double ease(double t) {
        double u = clamp(t);
        return 1.0 - (1.0 - u) * (1.0 - u);
    }

    static double smooth(double t) {
        double u = clamp(t);
        return u * u * (3.0 - 2.0 * u);
    }

    static double rnd(int seed, int i) {
        return FireMesh.rand(seed, i);
    }

    /** A puff of Black Leg's fire (the game's fire bands) moving along (vx, vy, vz). */
    static void fire(FireMesh.Sink sink, double x, double y, double z, double r, double vx, double vy, double vz, double stretch, double heat,
                     double alpha, double time, int seed) {
        FireMesh.puff(sink, x, y, z, r, vx, vy, vz, stretch, 0.8, heat, 0.35, true, alpha, time, seed);
    }

    /** A solid lump of glowing fire (FireMesh.lump in the fire's own bands, no crust): what gives a shape of fire its outline. */
    static void core(FireMesh.Sink sink, double x, double y, double z, double r, double vx, double vy, double vz, double stretch, double heat,
                     double time, int seed) {
        FireMesh.lump(sink, x, y, z, r, vx, vy, vz, stretch, heat, 0.0, 1.0, time, seed);
    }

    // ------------------------------------------------------------------------------------------------------ Flaming Fist

    /**
     * The arm from the shoulder (sx, sy, sz) to the hand (hx, hy, hz) burning at {@code power} (0 to 1), as Black Leg's leg burns; once
     * the fist is ready ({@code ready} 0 to 1) it glows and the flames round it grow.
     */
    public static void arm(FireMesh.Sink sink, double sx, double sy, double sz, double hx, double hy, double hz, double power, double ready,
                           double time, int seed) {
        LegFire.leg(sink, sx, sy, sz, hx, hy, hz, 0.0, 0.0, 0.0, power, time, false, seed);
        if (ready <= 0.01) {
            return;
        }
        double pulse = 0.85 + 0.15 * Math.sin(time * 1.3);
        FireMesh.shell(sink, hx, hy, hz, (0.38 + 0.22 * ready) * pulse, GLOW, 0.28 * ready, 0.0);
        FireMesh.shell(sink, hx, hy, hz, 0.2 + 0.08 * ready, HOT, 0.18 * ready, 0.0);
        int n = 5;
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2.0 * i / n;
            PTS[i * 3] = hx + Math.cos(a) * 0.16;
            PTS[i * 3 + 1] = hy - 0.05 + 0.08 * Math.sin(a * 2.0);
            PTS[i * 3 + 2] = hz + Math.sin(a) * 0.16;
        }
        LegFire.flames(sink, PTS, n, 0.16 + 0.12 * ready, ready, time, FireMesh.BAND, 0.85, EMBER, seed + 50);
    }

    /**
     * The fist of fire at (x, y, z) flying along (ux, uy, uz) (unit), {@code size} across: a fist shaped of fire (its body, four knuckles
     * and a thumb in front), a white-hot glow inside, tongues of fire licking off it and a long tail of fire streaming behind, no farther
     * than the {@code gone} blocks it has flown (what is behind that is the one who threw it).
     */
    public static void fist(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double size, double gone, double time,
                            int seed) {
        FireMesh.basis(ux, uy, uz, B);
        double ax = B[0];
        double ay = B[1];
        double az = B[2];
        double bx = B[3];
        double by = B[4];
        double bz = B[5];
        FireMesh.shell(sink, x, y, z, size * 2.0, GLOW, 0.24, 0.0);
        // (the fire behind it grows as it leaves, so it never closes over whoever threw it)
        double grown = 0.35 + 0.65 * smooth(gone / (size * 2.0));
        // the tail first, from its far end in: each puff behind the fist smaller, cooler and swaying
        int tail = (int) Math.max(4, 6 * Math.min(1.0, FireMesh.quality + 0.3));
        for (int k = tail - 1; k >= 0; k--) {
            double d = size * (1.15 + 0.8 * k) * (k == 0 ? grown : 1.0);
            if (k > 0 && d > gone) {
                continue;
            }
            double sway = Math.sin(time * 0.6 + k * 1.3 + seed) * size * 0.14 * k / tail;
            double r = size * (0.62 - 0.05 * k) * grown;
            fire(sink, x - ux * d + ax * sway, y - uy * d + by * sway + size * 0.05 * k, z - uz * d + az * sway, r, ux, uy, uz, 1.3,
                0.78 - 0.06 * k, 0.95 - 0.1 * k, time * 1.6 + k, seed + 20 + k);
        }
        // the fist: a solid glowing fist of fire (its back, four knuckles across its front, the thumb folded under them) inside a
        // shroud of flame round its back, so the knuckles always show in front
        fire(sink, x - ux * size * 0.6 * grown, y - uy * size * 0.6 * grown, z - uz * size * 0.6 * grown, size * 0.58 * (0.4 + 0.6 * grown), ux, uy, uz, 0.9, 0.76, 0.85, time * 1.4,
            seed);
        core(sink, x + ux * size * 0.05, y + uy * size * 0.05, z + uz * size * 0.05, size * 0.6, ux, uy, uz, 0.3, 0.6, time, seed + 2);
        for (int k = 0; k < 4; k++) {
            double s = (k - 1.5) * 0.36 * size;
            double f = size * (0.66 - 0.05 * Math.abs(k - 1.5));
            core(sink, x + ux * f + ax * s + bx * size * 0.2, y + uy * f + ay * s + by * size * 0.2, z + uz * f + az * s + bz * size * 0.2,
                size * 0.29, ux, uy, uz, 0.25, 0.64, time, seed + 3 + k);
        }
        core(sink, x + ux * size * 0.5 - ax * size * 0.62 - bx * size * 0.24, y + uy * size * 0.5 - ay * size * 0.62 - by * size * 0.24,
            z + uz * size * 0.5 - az * size * 0.62 - bz * size * 0.24, size * 0.24, ax, ay, az, 0.6, 0.62, time, seed + 9);
        // tongues of fire licking up off its back
        int n = 5;
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2.0 * i / n;
            double c = Math.cos(a) * size * 0.5;
            double s = Math.sin(a) * size * 0.5;
            PTS[i * 3] = x - ux * size * 1.0 + ax * c + bx * s;
            PTS[i * 3 + 1] = y - uy * size * 1.0 + ay * c + by * s;
            PTS[i * 3 + 2] = z - uz * size * 1.0 + az * c + bz * s;
        }
        LegFire.flames(sink, PTS, n, size * 0.36 * grown, 1.0, time, FireMesh.BAND, 0.8, EMBER, seed + 60);
        // embers shed behind it
        for (int e = 0; e < 6; e++) {
            double phase = LegFire.CYCLE > 0 ? (time * 0.2 + rnd(seed, e + 300)) % 1.0 : 0.0;
            double a = rnd(seed, e + 320) * Math.PI * 2.0;
            double d = size * (1.2 + 5.0 * phase);
            if (d > gone) {
                continue;
            }
            FireMesh.streak(sink, x - ux * d + (ax * Math.cos(a) + bx * Math.sin(a)) * size * (0.6 + phase),
                y - uy * d + (ay * Math.cos(a) + by * Math.sin(a)) * size * (0.6 + phase) + phase * size,
                z - uz * d + (az * Math.cos(a) + bz * Math.sin(a)) * size * (0.6 + phase), -ux, -uy + 0.3, -uz, size * 0.5, size * 0.05,
                EMBER, 0.9 * (1.0 - phase));
        }
    }

    // ------------------------------------------------------------------------------------------------------ fire bursting

    /** How long a burst of fire {@code radius} across lasts. */
    public static double burstLife(double radius) {
        return 26.0 + radius * 2.5;
    }

    /**
     * Fire bursting at (x, y, z), {@code radius} blocks: a white-hot flash, a ball of fire swelling and rising into a tall column of
     * flame, a ring of shock racing out, tongues of fire round its foot and embers flung out on arcs.
     */
    public static void burst(FireMesh.Sink sink, double x, double y, double z, double radius, double age, int seed) {
        double life = burstLife(radius);
        if (age < 0.0 || age > life) {
            return;
        }
        double rr = Math.max(0.6, radius);
        double u = age / life;
        double fade = 1.0 - smooth((u - 0.45) / 0.55);
        if (age < 7.0) {
            double f = age / 7.0;
            FireMesh.shell(sink, x, y, z, rr * (0.5 + 1.0 * ease(f)), HOT, 0.4 * (1.0 - f), 0.0);
            FireMesh.shell(sink, x, y, z, rr * (0.8 + 1.4 * ease(f)), GLOW, 0.35 * (1.0 - f), 0.0);
        }
        if (age < 11.0) {
            double f = age / 11.0;
            FireMesh.ring(sink, x, y + 0.1, z, 0, 1, 0, rr * 1.9 * ease(f), 0.3 + rr * 0.14, rr * 0.22, 0xFFB043, 0.75 * (1.0 - f));
        }
        // the column of flame rising out of it, from the top down so the nearer puffs go over
        int column = rr > 2.0 ? 3 : 2;
        for (int k = column - 1; k >= 0; k--) {
            double up = rr * (0.35 + 0.5 * k) * ease(age / 9.0) + rr * 0.6 * u * k / column;
            double r = rr * (0.55 - 0.08 * k) * (1.0 - 0.45 * u);
            fire(sink, x + Math.sin(age * 0.2 + k) * rr * 0.06, y + up, z, r, 0, 1, 0, 1.0 + 0.3 * k, 0.82 - 0.1 * k - 0.4 * u,
                fade * (1.0 - 0.12 * k), age * 1.5 + k, seed + 40 + k);
        }
        // the ball of fire swelling out
        int balls = (int) Math.max(3, Math.min(6, 3 + rr * 0.6) * FireMesh.quality);
        for (int i = 0; i < balls; i++) {
            int s = seed * 13 + i;
            double a = Math.PI * 2.0 * (i + rnd(s, 1)) / balls;
            double tilt = (rnd(s, 2) - 0.3) * 1.2;
            double out = rr * (0.35 + 0.3 * rnd(s, 3)) * ease(age / 8.0);
            double dx = Math.cos(a) * Math.cos(tilt);
            double dy = Math.sin(tilt) * 0.6 + 0.3;
            double dz = Math.sin(a) * Math.cos(tilt);
            double r = rr * (0.36 + 0.14 * rnd(s, 4)) * (1.0 - 0.5 * u);
            fire(sink, x + dx * out, y + dy * out + rr * 0.4 * u, z + dz * out, r, dx, dy + 0.6, dz, 0.7, 0.8 - 0.45 * u, fade, age * 1.5,
                s);
        }
        // tongues of fire round its foot
        int n = (int) Math.min(8, 4 + rr);
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2.0 * (i + rnd(seed, i + 70)) / n;
            double out = rr * (0.4 + 0.35 * rnd(seed, i + 90)) * ease(age / 6.0);
            PTS[i * 3] = x + Math.cos(a) * out;
            PTS[i * 3 + 1] = y - rr * 0.2;
            PTS[i * 3 + 2] = z + Math.sin(a) * out;
        }
        LegFire.flames(sink, PTS, n, Math.min(1.6, 0.3 + rr * 0.16), fade, age, FireMesh.BAND, 0.8, EMBER, seed + 80);
        // embers flung out on arcs
        int sparks = (int) Math.min(12, 5 + rr * 1.5);
        for (int i = 0; i < sparks; i++) {
            int s = seed * 17 + i;
            double a = Math.PI * 2.0 * rnd(s, 1);
            double sp = rr * (0.08 + 0.1 * rnd(s, 2));
            double vy = 0.15 + 0.3 * rnd(s, 3);
            double t = Math.min(age, 22.0);
            double px = x + Math.cos(a) * sp * t;
            double py = y + vy * t * rr * 0.5 - 0.012 * t * t * rr;
            double pz = z + Math.sin(a) * sp * t;
            FireMesh.streak(sink, px, py, pz, Math.cos(a) * sp, vy * rr * 0.5 - 0.024 * t * rr, Math.sin(a) * sp, 0.25 + rr * 0.05, 0.04,
                EMBER, 0.95 * (1.0 - clamp(age / 24.0)));
        }
    }

    // ------------------------------------------------------------------------------------------------------ Fireflies

    /**
     * One firefly at (x, y, z) moving at (vx, vy, vz) blocks a tick: a small flame of lime-green fire with a soft glow round it; as it
     * lights ({@code lit} 0 to 1) a flash, and it burns on orange; a short tail of fire while it flies.
     */
    public static void firefly(FireMesh.Sink sink, double x, double y, double z, double vx, double vy, double vz, double lit, double time,
                               int seed) {
        boolean orange = lit >= 0.5;
        int[] palette = orange ? FireMesh.BAND : LIME;
        double speed = Math.sqrt(vx * vx + vy * vy + vz * vz);
        double bob = Math.sin(time * 0.25 + seed) * 0.06 * (speed < 0.05 ? 1.0 : 0.0);
        y += bob;
        double flash = lit > 0.0 && lit < 1.0 ? Math.sin(Math.PI * lit) : 0.0;
        FireMesh.shell(sink, x, y, z, 0.42 + 0.3 * flash, orange ? GLOW : LIME_GLOW, 0.22 + 0.25 * flash, 0.0);
        if (flash > 0.0) {
            FireMesh.shell(sink, x, y, z, 0.2 + 0.4 * flash, HOT, 0.6 * flash, 0.0);
        }
        FireMesh.palette(palette);
        try {
            double ux = speed > 0.05 ? vx / speed : 0.0;
            double uy = speed > 0.05 ? vy / speed : 1.0;
            double uz = speed > 0.05 ? vz / speed : 0.0;
            FireMesh.puff(sink, x, y, z, 0.17 + 0.03 * Math.sin(time * 0.9 + seed), ux, uy, uz, 0.7 + Math.min(1.2, speed), 0.8, 0.68, 0.35,
                true, 1.0, time * 1.5, seed);
            if (speed > 0.05) {
                for (int k = 1; k <= 3; k++) {
                    double d = 0.18 * k + speed * 0.6 * k;
                    FireMesh.puff(sink, x - ux * d, y - uy * d, z - uz * d, 0.15 - 0.03 * k, ux, uy, uz, 1.2, 0.8, 0.62 - 0.08 * k, 0.35, true,
                        0.9 - 0.2 * k, time * 1.5 + k, seed + k);
                }
            }
        } finally {
            FireMesh.palette(FireMesh.BAND);
        }
        PTS[0] = x;
        PTS[1] = y - 0.04;
        PTS[2] = z;
        LegFire.flames(sink, PTS, 1, 0.13, 1.0, time, palette, 0.7, orange ? EMBER : LIME_EMBER, seed + 7);
    }

    // ------------------------------------------------------------------------------------------------------ Flaming Lances

    /**
     * A lance of fire, its tip at (x, y, z) pointing along (ux, uy, uz) (unit), {@code length} of it showing: a white-hot shaft
     * thickening back from a sharp spearhead, tongues of fire licking off it, a tail of fire streaming behind while it {@code flies}.
     * {@code heat} 0 to 1 makes it swell and pulse (a lance in a body near its burst).
     */
    public static void lance(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double length, boolean flies,
                             double heat, double time, int seed) {
        double tx = x - ux * length;
        double ty = y - uy * length;
        double tz = z - uz * length;
        double pulse = heat > 0.0 ? 0.5 + 0.5 * Math.sin(time * (0.4 + 1.6 * heat)) : 0.0;
        double thick = 1.0 + 0.35 * heat * pulse;
        FireMesh.shell(sink, x - ux * length * 0.45, y - uy * length * 0.45, z - uz * length * 0.45, length * 0.3 * thick, GLOW,
            0.1 + 0.3 * heat * pulse, 0.0);
        // the shaft: white-hot down its middle inside an orange skin, thickening back from the head
        FireMesh.tube(sink, tx, ty, tz, x - ux * 0.3, y - uy * 0.3, z - uz * 0.3, 0.1 * thick, 0.07 * thick, 0xFFD84A, HOT, 0xFF6A14, 0.55,
            1.0, 0.1, time, seed);
        // the spearhead: a long point of fire
        FireMesh.tube(sink, x - ux * 0.55, y - uy * 0.55, z - uz * 0.55, x + ux * 0.25, y + uy * 0.25, z + uz * 0.25, 0.17 * thick, 0.0,
            0xFFC23A, HOT, 0xE8400E, 0.5, 1.0, 0.05, time, seed + 1);
        // tongues of fire along the shaft
        int n = Math.max(3, (int) (length * 2.2));
        n = Math.min(n, 10);
        for (int i = 0; i < n; i++) {
            double along = (i + 0.5) / n;
            PTS[i * 3] = tx + (x - tx) * along;
            PTS[i * 3 + 1] = ty + (y - ty) * along;
            PTS[i * 3 + 2] = tz + (z - tz) * along;
        }
        LegFire.flames(sink, PTS, n, 0.09 * thick, 1.0, time, FireMesh.BAND, 0.78, EMBER, seed + 30);
        if (flies) {
            for (int k = 0; k < 4; k++) {
                double d = 0.25 + 0.45 * k;
                fire(sink, tx - ux * d, ty - uy * d, tz - uz * d, 0.15 - 0.025 * k, ux, uy, uz, 1.8, 0.76 - 0.08 * k, 0.9 - 0.18 * k,
                    time * 1.6 + k, seed + 10 + k);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ Ace

    /** How long the pillar where the user vanished, and the swirl where they came back, last (ticks). */
    public static final double ACE_LIFE = 18.0;

    /** Where the user vanished, their feet at (x, y, z): a pillar of flame the height of a body, collapsing as it burns out. */
    public static void vanish(FireMesh.Sink sink, double x, double y, double z, double age, int seed) {
        double u = age / ACE_LIFE;
        if (u < 0.0 || u >= 1.0) {
            return;
        }
        double fade = 1.0 - smooth((u - 0.3) / 0.7);
        if (age < 5.0) {
            FireMesh.shell(sink, x, y + 1.0, z, 0.8 + 0.8 * ease(age / 5.0), HOT, 0.55 * (1.0 - age / 5.0), 0.0);
        }
        for (int k = 3; k >= 0; k--) {
            double up = 0.3 + 0.55 * k + 0.6 * u * k;
            double r = (0.6 - 0.09 * k) * (1.0 - 0.5 * u);
            fire(sink, x, y + up, z, r, 0, 1, 0, 1.3, 0.9 - 0.1 * k - 0.35 * u, fade, age * 1.6 + k, seed + k);
        }
        int n = 8;
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2.0 * i / n;
            double out = 0.45 + 0.5 * ease(u * 2.0);
            PTS[i * 3] = x + Math.cos(a) * out;
            PTS[i * 3 + 1] = y + 0.05;
            PTS[i * 3 + 2] = z + Math.sin(a) * out;
        }
        LegFire.flames(sink, PTS, n, 0.32, fade, age, FireMesh.BAND, 0.85, EMBER, seed + 20);
        if (age < 9.0) {
            FireMesh.ring(sink, x, y + 0.1, z, 0, 1, 0, 2.4 * ease(age / 9.0), 0.45, 0.25, 0xFFB043, 0.65 * (1.0 - age / 9.0));
        }
    }

    /** The streak of fire from where the user vanished (ax, ay, az) to where they came back (bx, by, bz), at chest height, in the air. */
    public static void streak(FireMesh.Sink sink, double ax, double ay, double az, double bx, double by, double bz, double age, int seed) {
        double life = 8.0;
        if (age < 0.0 || age > life) {
            return;
        }
        double u = age / life;
        double dx = bx - ax;
        double dy = by - ay;
        double dz = bz - az;
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 0.5) {
            return;
        }
        double ux = dx / len;
        double uy = dy / len;
        double uz = dz / len;
        // the streak drawn in toward where they came back, its tail burning out first
        double from = clamp(u * 1.3);
        FireMesh.tube(sink, ax + dx * from, ay + dy * from, az + dz * from, bx, by, bz, 0.06, 0.2 * (1.0 - u), 0xFF8A1E, 0xFFC23A, 0xE8400E,
            0.5, 0.85 * (1.0 - u), 0.1, age, seed);
        int puffs = (int) Math.min(10, 3 + len / 4.0);
        for (int i = 0; i < puffs; i++) {
            double t = from + (1.0 - from) * (i + 0.5) / puffs;
            fire(sink, ax + dx * t, ay + dy * t, az + dz * t, 0.22 + 0.25 * t, ux, uy, uz, 1.8, 0.78 - 0.3 * (1.0 - t), (1.0 - u) * t,
                age * 2.0 + i, seed + i);
        }
    }

    /** Where the user came back, their feet at (x, y, z): flames swirling up round the body and burning out at the feet. */
    public static void appear(FireMesh.Sink sink, double x, double y, double z, double age, double time, int seed) {
        double u = age / ACE_LIFE;
        if (u < 0.0 || u >= 1.0) {
            return;
        }
        double fade = 1.0 - smooth((u - 0.35) / 0.65);
        if (age < 4.0) {
            FireMesh.shell(sink, x, y + 1.0, z, 1.0 + 0.6 * ease(age / 4.0), HOT, 0.5 * (1.0 - age / 4.0), 0.0);
        }
        for (int k = 0; k < 3; k++) {
            double h = 0.25 + 0.6 * k + 0.5 * u;
            double r = 0.72 - 0.1 * k + 0.25 * u;
            double turn = time * 0.45 + k * 2.1 + seed;
            FireMesh.arc(sink, x, y + h, z, 0, 1, 0, r, 0.34, turn, 2.6, 0.45, 0xFF8A1E, 0.95 * fade);
            FireMesh.arc(sink, x, y + h + 0.05, z, 0, 1, 0, r * 0.97, 0.16, turn + 0.3, 2.0, 0.45, 0xFFD25A, 0.95 * fade);
        }
        int n = 9;
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2.0 * i / n + time * 0.1;
            PTS[i * 3] = x + Math.cos(a) * 0.55;
            PTS[i * 3 + 1] = y + 0.05;
            PTS[i * 3 + 2] = z + Math.sin(a) * 0.55;
        }
        LegFire.flames(sink, PTS, n, 0.28, fade, time, FireMesh.BAND, 0.85, EMBER, seed + 40);
    }

    // ------------------------------------------------------------------------------------------------------ The Sun

    /**
     * The Sun at (x, y, z), {@code radius} blocks: a white-hot heart inside a ball of fire whose whole surface burns with tongues of
     * flame, rings of fire swirling round it, a warm glow far out round it and embers rising off it.
     */
    public static void sun(FireMesh.Sink sink, double x, double y, double z, double radius, double time, int seed) {
        if (radius < 0.05) {
            return;
        }
        FireMesh.shell(sink, x, y, z, radius * 1.45, GLOW, 0.22, 0.0);
        FireMesh.shell(sink, x, y, z, radius * 0.92, 0xFFC44A, 0.5, 0.15);
        FireMesh.shell(sink, x, y, z, radius * 0.6, HOT, 0.4, 0.0);
        // the ball: puffs over its body, rolling
        int balls = (int) Math.max(5, Math.min(8, 4 + radius) * FireMesh.quality);
        double roll = time * 0.03;
        for (int i = 0; i < balls; i++) {
            int s = seed * 11 + i;
            double a = Math.PI * 2.0 * rnd(s, 1) + roll;
            double h = rnd(s, 2) * 2.0 - 1.0;
            double c = Math.sqrt(1.0 - h * h);
            double dx = Math.cos(a) * c;
            double dy = h;
            double dz = Math.sin(a) * c;
            double d = radius * 0.55;
            fire(sink, x + dx * d, y + dy * d, z + dz * d, radius * (0.48 + 0.12 * rnd(s, 3)), dx, dy + 0.4, dz, 0.5, 0.76 - 0.16 * rnd(s, 4),
                0.95, time * 1.2, s);
        }
        // tongues of flame over its whole surface, licking up
        int n = (int) Math.max(6, Math.min(14, 5 + radius * 1.6) * Math.max(0.5, FireMesh.quality));
        for (int i = 0; i < n; i++) {
            double h = 1.0 - 2.0 * (i + 0.5) / n;
            double c = Math.sqrt(Math.max(0.0, 1.0 - h * h));
            double a = i * 2.39996 + roll;
            PTS[i * 3] = x + Math.cos(a) * c * radius * 0.92;
            PTS[i * 3 + 1] = y + h * radius * 0.92;
            PTS[i * 3 + 2] = z + Math.sin(a) * c * radius * 0.92;
        }
        LegFire.flames(sink, PTS, n, Math.min(1.4, 0.25 + radius * 0.2), 1.0, time, FireMesh.BAND, 0.78, EMBER, seed + 50);
        // rings of fire swirling round it, each on its own tilt
        for (int k = 0; k < 3; k++) {
            double tilt = 0.5 + 0.55 * k;
            double turn = seed + k * 2.1;
            double ax = Math.sin(tilt) * Math.cos(turn);
            double ay = Math.cos(tilt);
            double az = Math.sin(tilt) * Math.sin(turn);
            FireMesh.arc(sink, x, y, z, ax, ay, az, radius * (1.12 + 0.08 * k), Math.max(0.12, radius * 0.13), time * (0.14 + 0.05 * k) + k,
                2.3, 0.0, 0xFFA23A, 0.8);
        }
        // embers rising off it
        for (int e = 0; e < 10; e++) {
            double phase = (time * 0.04 + rnd(seed, e + 400)) % 1.0;
            double a = rnd(seed, e + 420) * Math.PI * 2.0;
            double out = radius * (1.0 + 0.6 * phase);
            FireMesh.streak(sink, x + Math.cos(a) * out, y + radius * 0.3 + phase * radius * 1.2, z + Math.sin(a) * out, Math.cos(a) * 0.3, 1.0,
                Math.sin(a) * 0.3, Math.min(0.9, 0.2 + radius * 0.08), 0.05, EMBER, 0.9 * (1.0 - phase));
        }
    }

    /** How long the Sun's explosion lasts (its fire settling onto the ground). */
    public static double novaLife(double radius) {
        return 40.0 + radius * 2.0;
    }

    /**
     * The Sun bursting at (x, y, z), {@code radius} blocks: a blinding flash, a sphere of fire swelling out to the blast's edge, a ring of
     * shock running far out over the ground, a column of fire climbing into a mushroom cap, embers raining.
     */
    public static void nova(FireMesh.Sink sink, double x, double y, double z, double radius, double age, int seed) {
        double life = novaLife(radius);
        if (age < 0.0 || age > life) {
            return;
        }
        double u = age / life;
        double fade = 1.0 - smooth((u - 0.4) / 0.6);
        if (age < 10.0) {
            double f = age / 10.0;
            FireMesh.shell(sink, x, y, z, radius * (0.4 + 0.9 * ease(f)), HOT, 0.55 * (1.0 - f), 0.0);
            FireMesh.shell(sink, x, y, z, radius * (0.6 + 1.0 * ease(f)), GLOW, 0.45 * (1.0 - f), 0.1 * (1.0 - f));
        }
        for (int k = 0; k < 2; k++) {
            double start = k * 5.0;
            double f = (age - start) / 16.0;
            if (f > 0.0 && f < 1.0) {
                FireMesh.ring(sink, x, y + 0.2, z, 0, 1, 0, radius * (1.2 + 0.8 * k) * ease(f), 0.5 + radius * 0.12, radius * 0.18,
                    k == 0 ? 0xFFD06A : 0xFF8A2A, 0.8 * (1.0 - f));
            }
        }
        // the sphere of fire
        int balls = (int) Math.max(5, Math.min(8, 5 + radius * 0.25) * FireMesh.quality);
        for (int i = 0; i < balls; i++) {
            int s = seed * 13 + i;
            double a = Math.PI * 2.0 * (i + rnd(s, 1)) / balls;
            double h = rnd(s, 2) * 1.6 - 0.5;
            double c = Math.sqrt(Math.max(0.0, 1.0 - Math.min(1.0, h * h)));
            double out = radius * (0.5 + 0.4 * rnd(s, 3)) * ease(age / 12.0);
            double r = radius * (0.42 + 0.1 * rnd(s, 4)) * (1.0 - 0.45 * u);
            fire(sink, x + Math.cos(a) * c * out, y + h * out + radius * 0.35 * u, z + Math.sin(a) * c * out, r, Math.cos(a) * c, h + 0.6,
                Math.sin(a) * c, 0.6, 0.8 - 0.45 * u, fade, age * 1.2, s);
        }
        // the column and its cap
        double climb = radius * (0.6 + 1.2 * ease(age / 22.0));
        for (int k = 2; k >= 0; k--) {
            double up = climb * (0.3 + 0.33 * k);
            fire(sink, x, y + up, z, radius * (0.32 - 0.03 * k) * (1.0 - 0.3 * u), 0, 1, 0, 1.3, 0.8 - 0.08 * k - 0.4 * u, fade, age * 1.4 + k,
                seed + 60 + k);
        }
        for (int i = 0; i < 3; i++) {
            double a = Math.PI * 2.0 * i / 3.0 + seed;
            double out = radius * 0.45 * ease(age / 20.0);
            fire(sink, x + Math.cos(a) * out, y + climb * 1.05, z + Math.sin(a) * out, radius * 0.32 * (1.0 - 0.3 * u), Math.cos(a), 0.4,
                Math.sin(a), 0.7, 0.78 - 0.4 * u, fade * 0.95, age * 1.3, seed + 70 + i);
        }
        // embers raining out
        for (int i = 0; i < 14; i++) {
            int s = seed * 19 + i;
            double a = Math.PI * 2.0 * rnd(s, 1);
            double sp = radius * (0.03 + 0.05 * rnd(s, 2));
            double vy = radius * (0.04 + 0.06 * rnd(s, 3));
            double t = Math.min(age, 30.0);
            FireMesh.streak(sink, x + Math.cos(a) * sp * t, y + vy * t - 0.006 * radius * t * t, z + Math.sin(a) * sp * t, Math.cos(a) * sp,
                vy - 0.012 * radius * t, Math.sin(a) * sp, 0.3 + radius * 0.06, 0.06, EMBER, 0.95 * (1.0 - clamp(age / 32.0)));
        }
    }

    // ------------------------------------------------------------------------------------------------------ fire left burning

    /** How many places fire left burning {@code radius} blocks round stands at. */
    public static int fieldPlaces(double radius) {
        return (int) Math.max(5, Math.min(10, 4 + radius * radius * 0.1));
    }

    /** Where the {@code k}th of them is: the way round and how far out. */
    public static double[] fieldPlace(int seed, int k, double radius) {
        return new double[] {Math.PI * 2.0 * rnd(seed, k * 3 + 1), radius * Math.sqrt(rnd(seed, k * 3 + 2))};
    }

    /** Fire left burning on level ground. */
    public static void field(FireMesh.Sink sink, double x, double y, double z, double radius, double age, double life, double time, int seed) {
        field(sink, x, y, z, radius, age, life, time, seed, null);
    }

    /**
     * Fire left burning over the ground round (x, y, z), {@code radius} blocks, {@code age} ticks of {@code life}: tongues of Black Leg's
     * fire scattered over it, on the ground there ({@code heights} off y; none where that is no number), catching as it begins and dying
     * down before it ends. Only where the blast was: never a trail.
     */
    public static void field(FireMesh.Sink sink, double x, double y, double z, double radius, double age, double life, double time, int seed,
                             double[] heights) {
        if (age < 0.0 || age > life) {
            return;
        }
        double power = smooth(age / 8.0) * (1.0 - smooth((age - (life - 30.0)) / 30.0));
        if (power < 0.02) {
            return;
        }
        int most = (int) Math.max(5, fieldPlaces(radius) * Math.max(0.5, FireMesh.quality));
        int n = 0;
        for (int i = 0; i < Math.min(most, fieldPlaces(radius)); i++) {
            double high = heights == null ? 0.0 : heights[i];
            if (Double.isNaN(high)) {
                continue;
            }
            double[] at = fieldPlace(seed, i, radius);
            PTS[n * 3] = x + Math.cos(at[0]) * at[1];
            PTS[n * 3 + 1] = y + high + 0.02;
            PTS[n * 3 + 2] = z + Math.sin(at[0]) * at[1];
            n++;
        }
        LegFire.flames(sink, PTS, n, Math.min(1.4, 0.45 + radius * 0.08), power, time, FireMesh.BAND, 0.8, EMBER, seed + 5);
    }

    // ------------------------------------------------------------------------------------------------------ the Logia body

    /** How long a hole of fire in the body stays open (ticks). */
    public static final double HOLE_LIFE = 16.0;

    /**
     * A blow passing through the body of fire at (x, y, z), its face toward (nx, ny, nz) (unit, toward the attacker): a hole opening
     * {@code radius} across, its inside burning a deep ember red, its rim a ring of tongues of fire, and closing again as the fire comes
     * back together.
     */
    public static void hole(FireMesh.Sink sink, double x, double y, double z, double nx, double ny, double nz, double radius, double age,
                            double time, int seed) {
        double u = age / HOLE_LIFE;
        if (u < 0.0 || u >= 1.0) {
            return;
        }
        double open = ease(age / 3.0) * (1.0 - smooth((age - 7.0) / 9.0));
        double r = radius * open;
        if (r < 0.03) {
            return;
        }
        FireMesh.basis(nx, ny, nz, B);
        int n = 12;
        double cx = x + nx * 0.02;
        double cy = y + ny * 0.02;
        double cz = z + nz * 0.02;
        int heart = FireMesh.argb(0.97, 0x140403);
        int edge = FireMesh.argb(0.97, 0xF06A18);
        for (int i = 0; i < n; i++) {
            double a0 = Math.PI * 2.0 * i / n;
            double a1 = Math.PI * 2.0 * (i + 1) / n;
            double r0 = r * (0.85 + 0.2 * rnd(seed, i));
            double r1 = r * (0.85 + 0.2 * rnd(seed, (i + 1) % n));
            double px = cx + (B[0] * Math.cos(a0) + B[3] * Math.sin(a0)) * r0;
            double py = cy + (B[1] * Math.cos(a0) + B[4] * Math.sin(a0)) * r0;
            double pz = cz + (B[2] * Math.cos(a0) + B[5] * Math.sin(a0)) * r0;
            double qx = cx + (B[0] * Math.cos(a1) + B[3] * Math.sin(a1)) * r1;
            double qy = cy + (B[1] * Math.cos(a1) + B[4] * Math.sin(a1)) * r1;
            double qz = cz + (B[2] * Math.cos(a1) + B[5] * Math.sin(a1)) * r1;
            FireMesh.quad(sink, cx, cy, cz, heart, px, py, pz, edge, qx, qy, qz, edge, cx, cy, cz, heart);
            FireMesh.quad(sink, cx, cy, cz, heart, qx, qy, qz, edge, px, py, pz, edge, cx, cy, cz, heart);
            PTS[i * 3] = px;
            PTS[i * 3 + 1] = py;
            PTS[i * 3 + 2] = pz;
        }
        for (int i = 1; i < n / 2; i++) {
            System.arraycopy(PTS, i * 6, PTS, i * 3, 3); // every other point of the rim
        }
        LegFire.flames(sink, PTS, n / 2, 0.07 + radius * 0.22, 1.0 - smooth((u - 0.6) / 0.4), time, FireMesh.BAND, 0.8, EMBER, seed + 9);
        // fire bursting out of the hole toward the blow
        if (age < 8.0) {
            for (int k = 0; k < 5; k++) {
                double a = Math.PI * 2.0 * (k + rnd(seed, k + 30)) / 5.0;
                double ox = B[0] * Math.cos(a) + B[3] * Math.sin(a);
                double oy = B[1] * Math.cos(a) + B[4] * Math.sin(a);
                double oz = B[2] * Math.cos(a) + B[5] * Math.sin(a);
                double out = r * 1.25 + 0.3 * ease(age / 8.0);
                fire(sink, cx + ox * out + nx * 0.15 * age / 8.0, cy + oy * out + ny * 0.15 * age / 8.0 + 0.05 * age / 8.0,
                    cz + oz * out + nz * 0.15 * age / 8.0, 0.08 * (1.0 - age / 10.0), nx + ox * 0.5, ny + oy * 0.5 + 0.3, nz + oz * 0.5, 1.0,
                    0.85, 1.0 - age / 8.0, time * 1.5, seed + 40 + k);
            }
        }
    }
}

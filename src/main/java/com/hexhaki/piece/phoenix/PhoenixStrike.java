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
 * After 4.8.2 (the owner, of the phoenix's V and B: "I dont like full transformed V and B, they're lame very lame, in every way"; asked,
 * they chose these two): the phoenix's V, the Phoenix Brand (Marco's dive kick: it soars high, locks onto where its rider looks and
 * dives on it as a blazing blue and gold meteor, talons first, a huge trail behind; the impact's shock rings, its blast and a towering
 * pillar of blue fire), and its B, the Phoenix Cannon (a compact white-hot orb charged in the open beak, fired very fast with a recoil,
 * piercing everyone on its line, a beam of fire wound with gold left behind it, a great blast at its end). Their timings, and their fire
 * in the house's own (FireMesh's banded puffs, tubes, rings and streaks; the phoenix's cyan, white and gold). Pure: the client, the
 * previews and the tests share it; points eye-relative.
 */
public final class PhoenixStrike {
    private PhoenixStrike() {
    }

    // ------------------------------------------------------------------------------------------------------ the timings

    /** The Phoenix Brand: the climb (ticks) and how high (blocks), the flare at the top, the longest dive, how far it can dive. */
    public static final int DIVE_RISE = 10;
    public static final double DIVE_HEIGHT = 12.0;
    public static final int DIVE_HANG = 6;
    public static final int DIVE_MOST = 18;
    public static final double DIVE_RANGE = 48.0;
    /** The impact's blast (blocks), its pillar of fire (ticks; blocks tall and round), the climb back out of it, the trail's fading. */
    public static final double DIVE_RADIUS = 7.5;
    public static final int DIVE_PILLAR = 36;
    public static final double DIVE_PILLAR_TALL = 18.0;
    public static final double DIVE_PILLAR_ROUND = 2.6;
    public static final int DIVE_RECOVER = 10;
    public static final int DIVE_TRAIL = 16;

    /** The Phoenix Cannon: the shortest and the fullest charge (ticks), its speed (blocks a tick) and range, its trail's fading, the flash. */
    public static final int CANNON_LEAST = 6;
    public static final int CANNON_MOST = 30;
    public static final double CANNON_SPEED = 3.2;
    public static final double CANNON_RANGE = 64.0;
    public static final int CANNON_TRAIL = 18;
    public static final int CANNON_MUZZLE = 8;

    /** How charged the cannon is after {@code held} ticks (0.2 at the shortest, 1 full). */
    public static double charge(double held) {
        return 0.2 + 0.8 * clamp((held - CANNON_LEAST) / (double) (CANNON_MOST - CANNON_LEAST));
    }

    /** The cannon's blast for {@code charge} (blocks). */
    public static double cannonRadius(double charge) {
        return 6.0 + 5.0 * charge;
    }

    static double clamp(double t) {
        return Math.max(0.0, Math.min(1.0, t));
    }

    static double smooth(double t) {
        double u = clamp(t);
        return u * u * (3.0 - 2.0 * u);
    }

    static final int CYAN = 0x46DDF5;
    static final int WHITE = 0xF4FBFF;
    static final int GOLD = 0xFFD84E;
    static final int DEEP = 0x1F8AD8;
    static final double[] B = new double[6];

    // ------------------------------------------------------------------------------------------------------ the Phoenix Brand

    /**
     * The updraft as the phoenix climbs from (x, y, z) (its feet as it set off), {@code ticks} after: a ring of white shock racing out over
     * the ground and a whirl of flame left climbing under it.
     */
    public static void diveRise(FireMesh.Sink sink, double x, double y, double z, double ticks, int seed) {
        if (ticks < 0.0 || ticks > DIVE_RISE + 8) {
            return;
        }
        double f = clamp(ticks / 9.0);
        FireMesh.ring(sink, x, y + 0.08, z, 0, 1, 0, 1.2 + 6.0 * f, 0.9, 0.35, WHITE, 0.85 * (1.0 - f));
        FireMesh.ring(sink, x, y + 0.08, z, 0, 1, 0, 0.8 + 3.6 * f, 1.4, 0.2, CYAN, 0.55 * (1.0 - f));
        double quality = FireMesh.quality;
        FireMesh.quality = quality * 0.6;
        for (int k = 0; k < 5; k++) {
            double a = 2 * Math.PI * k / 5.0 + ticks * 0.25;
            double r = 1.2 + 1.6 * f;
            PhoenixBlast.puff(sink, x + Math.cos(a) * r, y + 0.6 + 3.0 * f + k * 0.4, z + Math.sin(a) * r, 0.9 * (1.0 - f) + 0.2, -Math.sin(a), 1.4,
                Math.cos(a), 1.2, 0.3, 0.85, 0.7, 0.9 * (1.0 - f), ticks * 1.5 + k, seed + k * 3, k % 3 == 0);
        }
        FireMesh.quality = quality;
    }

    /** At the top, the wings flared: a white flash and a burst of fire round the phoenix's chest at (x, y, z), {@code ticks} after. */
    public static void diveTop(FireMesh.Sink sink, double x, double y, double z, double ticks, int seed) {
        if (ticks < 0.0 || ticks > 12.0) {
            return;
        }
        double f = clamp(ticks / 8.0);
        FireMesh.shell(sink, x, y, z, 1.8 + 3.2 * f, WHITE, 0.55 * (1.0 - f), 0.0);
        FireMesh.ring(sink, x, y, z, 0, 1, 0, 2.0 + 5.0 * f, 0.6, 0.0, GOLD, 0.8 * (1.0 - f));
        for (int k = 0; k < 2; k++) {
            FireMesh.arc(sink, x, y, z, Math.sin(k * 1.7), 0.3, Math.cos(k * 1.7), 2.4 + 3.0 * f, 0.5, ticks * 0.4 + k * Math.PI, 3.6, 0.0, WHITE,
                0.8 * (1.0 - f));
        }
    }

    /**
     * Where it will strike, on the ground at (x, y, z) through its dive ({@code ticks} of {@code life}): two rings of fire closing in on
     * the point (cyan out, gold in), a cross of white light on the ground, flames licking round the inner ring: whoever stands there sees
     * it coming.
     */
    public static void diveMark(FireMesh.Sink sink, double x, double y, double z, double ticks, double life, int seed) {
        double f = clamp(ticks / Math.max(1.0, life));
        double in = clamp(ticks / 3.0);
        double outer = DIVE_RADIUS * (1.0 - 0.55 * f);
        double inner = DIVE_RADIUS * 0.45 * (1.0 - 0.6 * f);
        FireMesh.ring(sink, x, y + 0.06, z, 0, 1, 0, outer, 0.5, 0.05, CYAN, 0.8 * in);
        FireMesh.ring(sink, x, y + 0.08, z, 0, 1, 0, inner, 0.4, 0.12, GOLD, 0.9 * in);
        for (int k = 0; k < 4; k++) {
            double a = k * Math.PI * 0.5 + ticks * 0.08;
            FireMesh.ray(sink, x, y + 0.1, z, Math.cos(a), 0.0, Math.sin(a), inner * 1.3, 0.25, 0, 0.0, WHITE, 0.7 * in);
        }
        double quality = FireMesh.quality;
        FireMesh.quality = quality * 0.6;
        for (int k = 0; k < 5; k++) {
            double a = 2 * Math.PI * k / 5.0 - ticks * 0.2;
            PhoenixBlast.flames(sink, x + Math.cos(a) * inner, y, z + Math.sin(a) * inner, 0.8, in, ticks, seed + k * 5);
        }
        FireMesh.quality = quality;
    }

    /**
     * The meteor round the diving phoenix, its chest at (x, y, z), diving (wx, wy, wz) (unit), {@code ticks} into the dive: the comet's
     * sheath of fire round it (PhoenixMoveArt.fujiSheath, the phoenix's size), a white-hot bow shock ahead of it, white crescents spinning
     * round its way and sparks of cyan and gold torn off behind.
     */
    public static void diveMeteor(FireMesh.Sink sink, double x, double y, double z, double wx, double wy, double wz, double ticks, int seed) {
        PhoenixMoveArt.fujiSheath(sink, x, y, z, wx, wy, wz, ticks, 2.6, seed);
        // the bow shock well ahead of the bird (so its own shape reads inside the sheath)
        double hx = x + wx * 3.6;
        double hy = y + wy * 3.6;
        double hz = z + wz * 3.6;
        FireMesh.shell(sink, hx, hy, hz, 1.2, WHITE, 0.35, 0.0);
        FireMesh.shell(sink, hx, hy, hz, 2.2, CYAN, 0.0, 0.4);
        for (int k = 0; k < 3; k++) {
            double life = 5.0;
            double t = ((ticks + k * 1.7) % life) / life;
            FireMesh.arc(sink, hx - wx * t * 5.0, hy - wy * t * 5.0, hz - wz * t * 5.0, wx, wy, wz, 1.8 + 2.4 * t, 0.45, ticks * 0.6 + k * 2.1, 3.6,
                -1.2 * t, k == 1 ? GOLD : WHITE, 0.85 * (1.0 - t));
        }
        FireMesh.basis(wx, wy, wz, B);
        for (int k = 0; k < 8; k++) {
            double life = 4.0;
            double t = ((ticks + k * 0.5) % life) / life;
            double a = FireMesh.rand(seed + (int) ((ticks + k * 0.5) / life) * 13, k) * Math.PI * 2.0;
            double out = 1.6 + 1.4 * t;
            double back = 1.0 + 7.0 * t;
            FireMesh.streak(sink, x - wx * back + (B[0] * Math.cos(a) + B[3] * Math.sin(a)) * out,
                y - wy * back + (B[1] * Math.cos(a) + B[4] * Math.sin(a)) * out, z - wz * back + (B[2] * Math.cos(a) + B[5] * Math.sin(a)) * out,
                -wx, -wy, -wz, 2.2, 0.1, k % 2 == 0 ? GOLD : CYAN, 1.0 - t);
        }
    }

    /**
     * The dive seen from its own eye at (x, y, z) diving (wx, wy, wz) (unit), {@code ticks} into it (first person: no sheath round the
     * eye): streaks of cyan and gold fire racing back past the edges of the view, white crescents bursting ahead, a bow shock far enough
     * ahead to be seen through.
     */
    public static void diveRush(FireMesh.Sink sink, double x, double y, double z, double wx, double wy, double wz, double ticks, int seed) {
        FireMesh.basis(wx, wy, wz, B);
        for (int k = 0; k < 12; k++) {
            double life = 3.0;
            double t = ((ticks + k * 0.25) % life) / life;
            double a = FireMesh.rand(seed + (int) ((ticks + k * 0.25) / life) * 13, k) * Math.PI * 2.0;
            double out = 1.8 + 1.6 * FireMesh.rand(seed, k + 30);
            double ahead = 7.0 - 10.0 * t;
            FireMesh.streak(sink, x + wx * ahead + (B[0] * Math.cos(a) + B[3] * Math.sin(a)) * out,
                y + wy * ahead + (B[1] * Math.cos(a) + B[4] * Math.sin(a)) * out, z + wz * ahead + (B[2] * Math.cos(a) + B[5] * Math.sin(a)) * out,
                -wx, -wy, -wz, 3.0, 0.08, k % 3 == 0 ? GOLD : k % 3 == 1 ? WHITE : CYAN, 0.9 * Math.min(1.0, (1.0 - t) * 3.0));
        }
        for (int k = 0; k < 2; k++) {
            double life = 5.0;
            double t = ((ticks + k * 2.5) % life) / life;
            double ahead = 6.0 - 4.0 * t;
            FireMesh.arc(sink, x + wx * ahead, y + wy * ahead, z + wz * ahead, wx, wy, wz, 2.2 + 1.8 * t, 0.35, ticks * 0.6 + k * 2.1, 3.6, -0.8 * t,
                k == 0 ? WHITE : GOLD, 0.7 * (1.0 - t));
        }
        FireMesh.shell(sink, x + wx * 7.0, y + wy * 7.0, z + wz * 7.0, 1.6, CYAN, 0.0, 0.35);
    }

    /**
     * The trail of the dive from where it began (ax, ay, az) to its head (bx, by, bz), {@code fade} of it still burning, {@code ticks} its
     * clock: a tube of fire thin at the top and thick at the head (white at its heart, cyan, a gold skin), wobbling, flame puffs along it
     * burning down from the head.
     */
    public static void diveTrail(FireMesh.Sink sink, double ax, double ay, double az, double bx, double by, double bz, double fade, double ticks,
                                 int seed) {
        double dx = bx - ax;
        double dy = by - ay;
        double dz = bz - az;
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 0.5 || fade < 0.01) {
            return;
        }
        FireMesh.tube(sink, ax, ay, az, bx, by, bz, 0.25 * fade, 1.5 * fade, CYAN, WHITE, GOLD, 0.45, 0.75 * fade, 0.18, ticks, seed);
        double quality = FireMesh.quality;
        FireMesh.quality = quality * 0.6;
        int n = (int) Math.max(3, Math.min(8, len / 4.0));
        for (int k = 1; k <= n; k++) {
            double s = k / (double) (n + 1);
            double px = bx - dx * s;
            double py = by - dy * s;
            double pz = bz - dz * s;
            double r = (1.6 - 1.2 * s) * fade;
            PhoenixBlast.puff(sink, px, py, pz, r, dx / len, dy / len, dz / len, 1.4, 0.25, 1.0 - 0.6 * s, 0.7, 0.85 * fade, ticks * 1.4 + k, seed + k * 11,
                k % 3 == 1);
        }
        FireMesh.quality = quality;
    }

    /**
     * The impact at (x, y, z) (the ground), {@code ticks} after, {@code radius} the blast's: a white dome of light, three shock rings
     * racing out over the ground one after another, white shock crescents; the house's explosion is drawn with it (PhoenixMoveArt.blueBoom).
     */
    public static void diveRings(FireMesh.Sink sink, double x, double y, double z, double ticks, double radius) {
        if (ticks < 0.0 || ticks > 24.0) {
            return;
        }
        double f0 = clamp(ticks / 8.0);
        FireMesh.shell(sink, x, y, z, radius * (0.4 + 0.8 * f0), WHITE, 0.6 * (1.0 - f0), 0.25 * (1.0 - f0));
        for (int k = 0; k < 3; k++) {
            double f = clamp((ticks - k * 3.0) / 14.0);
            if (f <= 0.0 || f >= 1.0) {
                continue;
            }
            FireMesh.ring(sink, x, y + 0.1, z, 0, 1, 0, radius * (0.3 + 2.2 * f), 1.2 - 0.6 * f, 0.5, k == 1 ? GOLD : k == 0 ? WHITE : CYAN, 0.9 * (1.0 - f));
        }
        for (int k = 0; k < 2; k++) {
            double f = clamp((ticks - k * 2.0) / 10.0);
            FireMesh.arc(sink, x, y + 0.6 + k * 0.8, z, 0.05, 1.0, 0.05 * k, radius * (0.6 + 1.2 * f), 0.8, k * 2.4 + ticks * 0.2, 4.0, 0.6, WHITE,
                0.8 * (1.0 - f));
        }
    }

    /**
     * The pillar of blue fire standing up out of the impact at (x, y, z), {@code ticks} after: it shoots up to {@link #DIVE_PILLAR_TALL}
     * in a few ticks, burns, and thins and dies away by {@link #DIVE_PILLAR}: a column of white-hot fire with a cyan skin, gold ribbons
     * spiralling up round it, flame puffs racing up it, flames burning round its foot.
     */
    public static void divePillar(FireMesh.Sink sink, double x, double y, double z, double ticks, int seed) {
        if (ticks < 0.0 || ticks > DIVE_PILLAR) {
            return;
        }
        double up = smooth(ticks / 6.0);
        double out = clamp((DIVE_PILLAR - ticks) / 12.0);
        double k0 = Math.min(1.0, up) * out;
        double tall = DIVE_PILLAR_TALL * (0.3 + 0.7 * up) * (0.7 + 0.3 * out);
        double round = DIVE_PILLAR_ROUND * (0.5 + 0.5 * out);
        // a column of flame tapering to a tip (no pipe): a flickering cyan skin round a white-hot heart
        FireMesh.tube(sink, x, y, z, x, y + tall, z, round, round * 0.12, WHITE, CYAN, GOLD, 0.5, 0.5 * k0, 0.45, ticks, seed);
        FireMesh.tube(sink, x, y, z, x, y + tall * 0.75, z, round * 0.45, round * 0.08, WHITE, WHITE, CYAN, 0.2, 0.55 * k0, 0.35, ticks * 1.3,
            seed + 1);
        for (int k = 0; k < 6; k++) {
            double h = tall * (0.1 + 0.15 * k);
            FireMesh.arc(sink, x, y + h, z, 0.0, 1.0, 0.0, round * 1.35, 0.6, ticks * 0.45 + k * 1.3, 3.2, tall * 0.08, k % 2 == 0 ? GOLD : WHITE,
                0.75 * k0);
        }
        double quality = FireMesh.quality;
        FireMesh.quality = quality * 0.5;
        for (int k = 0; k < 10; k++) {
            double life = 10.0;
            double t = ((ticks + life * FireMesh.rand(seed, k)) % life) / life;
            double a = FireMesh.rand(seed, k + 20) * Math.PI * 2.0 + ticks * 0.3;
            double r = round * (0.5 + 0.5 * FireMesh.rand(seed, k + 40)) * (1.0 - 0.7 * t);
            PhoenixBlast.puff(sink, x + Math.cos(a) * r, y + tall * t, z + Math.sin(a) * r, round * (0.95 - 0.6 * t) * k0, 0.0, 1.0, 0.0, 1.8, 0.3,
                1.0 - 0.5 * t, 0.7, 0.9 * k0, ticks * 1.5 + k, seed + k * 7, k % 3 == 0);
        }
        // its tip: tongues of flame licking up off the top
        for (int k = 0; k < 3; k++) {
            double life = 7.0;
            double t = ((ticks + k * 2.3) % life) / life;
            PhoenixBlast.puff(sink, x + Math.sin(k * 2.1) * round * 0.3, y + tall * (0.9 + 0.25 * t), z + Math.cos(k * 2.1) * round * 0.3,
                round * 0.5 * (1.0 - t) * k0, 0.0, 1.0, 0.0, 2.4, 0.4, 0.9 - 0.4 * t, 0.75, 0.9 * k0 * (1.0 - t), ticks * 1.7 + k, seed + 80 + k, k == 1);
        }
        for (int k = 0; k < 6; k++) {
            double a = 2 * Math.PI * k / 6.0;
            PhoenixBlast.flames(sink, x + Math.cos(a) * round * 1.6, y, z + Math.sin(a) * round * 1.6, 1.2, k0, ticks, seed + 60 + k * 5);
        }
        FireMesh.quality = quality;
    }

    // ------------------------------------------------------------------------------------------------------ the Phoenix Cannon

    /**
     * The orb charging in the open beak at (x, y, z), the beak's way (wx, wy, wz) (unit), {@code ticks} into the charge, {@code charge} 0
     * to 1: a white-hot core in a cyan glow with a gold rim, flickering, growing; streaks of cyan and gold fire drawn into it from all
     * round; two rings of gold spinning round it; white sparks crackling off it.
     */
    public static void cannonCharge(FireMesh.Sink sink, double x, double y, double z, double wx, double wy, double wz, double ticks, double charge,
                                    int seed) {
        double r = (0.18 + 0.5 * charge) * (0.92 + 0.08 * Math.sin(ticks * 1.7));
        FireMesh.shell(sink, x, y, z, r * 2.8, CYAN, 0.32, 0.0);
        FireMesh.shell(sink, x, y, z, r * 1.5, 0x8FF0FA, 0.0, 0.7);
        FireMesh.shell(sink, x, y, z, r, 0xFFFFFF, 1.0, 0.5);
        FireMesh.basis(wx, wy, wz, B);
        for (int k = 0; k < 2; k++) {
            double a = ticks * (0.35 + 0.2 * k) + k * 1.4;
            double tx = wx + (B[0] * Math.cos(a) + B[3] * Math.sin(a)) * 0.6;
            double ty = wy + (B[1] * Math.cos(a) + B[4] * Math.sin(a)) * 0.6;
            double tz = wz + (B[2] * Math.cos(a) + B[5] * Math.sin(a)) * 0.6;
            double tl = Math.sqrt(tx * tx + ty * ty + tz * tz);
            FireMesh.ring(sink, x, y, z, tx / tl, ty / tl, tz / tl, r * (2.0 + 0.4 * k), 0.12, 0.0, GOLD, 0.75);
        }
        for (int k = 0; k < 10; k++) {
            double life = 6.0;
            double t = ((ticks + k * 0.6) % life) / life;
            PhoenixBlast.direction(seed + (int) ((ticks + k * 0.6) / life) * 17, k, 0.0, PhoenixBlast.DIR);
            double d = r + 3.2 * (1.0 - t);
            double dx = PhoenixBlast.DIR[0];
            double dy = PhoenixBlast.DIR[1];
            double dz = PhoenixBlast.DIR[2];
            FireMesh.streak(sink, x + dx * d, y + dy * d, z + dz * d, -dx, -dy, -dz, 0.9, 0.06, k % 2 == 0 ? GOLD : CYAN, 0.9 * t);
        }
        if ((int) (ticks * 0.5) % 2 == 0) {
            for (int k = 0; k < 3; k++) {
                PhoenixBlast.direction(seed + 90 + (int) (ticks * 0.5), k, 0.0, PhoenixBlast.DIR);
                FireMesh.ray(sink, x, y, z, PhoenixBlast.DIR[0], PhoenixBlast.DIR[1], PhoenixBlast.DIR[2], r * 3.5, 0.08, 2, ticks * 0.3, WHITE, 0.9);
            }
        }
    }

    /**
     * The shot leaving the beak at (x, y, z) going (wx, wy, wz) (unit), {@code ticks} after: shock rings bursting out round its way (one
     * at the beak, one ahead), a cone of white fire thrown forward, sparks sprayed ahead.
     */
    public static void cannonMuzzle(FireMesh.Sink sink, double x, double y, double z, double wx, double wy, double wz, double ticks, int seed) {
        if (ticks < 0.0 || ticks > CANNON_MUZZLE) {
            return;
        }
        double f = clamp(ticks / CANNON_MUZZLE);
        FireMesh.ring(sink, x + wx * 0.5, y + wy * 0.5, z + wz * 0.5, wx, wy, wz, 0.6 + 3.8 * f, 0.45, -0.4, WHITE, 0.95 * (1.0 - f));
        FireMesh.ring(sink, x + wx * 2.5, y + wy * 2.5, z + wz * 2.5, wx, wy, wz, 0.4 + 2.4 * f, 0.3, -0.3, GOLD, 0.8 * (1.0 - f));
        FireMesh.shell(sink, x, y, z, 1.2 + 1.5 * f, WHITE, 0.6 * (1.0 - f), 0.0);
        // a cone of fire thrown forward out of the beak, burning down
        double cone = 2.5 + 2.0 * f;
        FireMesh.tube(sink, x, y, z, x + wx * cone, y + wy * cone, z + wz * cone, 0.3 + 0.9 * f, 0.05, WHITE, CYAN, GOLD, 0.5, 0.8 * (1.0 - f), 0.3,
            ticks, seed);
        FireMesh.basis(wx, wy, wz, B);
        for (int k = 0; k < 6; k++) {
            double a = k * Math.PI / 3.0 + 0.4;
            double sx = wx * 1.5 + (B[0] * Math.cos(a) + B[3] * Math.sin(a)) * 0.6;
            double sy = wy * 1.5 + (B[1] * Math.cos(a) + B[4] * Math.sin(a)) * 0.6;
            double sz = wz * 1.5 + (B[2] * Math.cos(a) + B[5] * Math.sin(a)) * 0.6;
            double d = 1.0 + 5.0 * f;
            FireMesh.streak(sink, x + sx * d, y + sy * d, z + sz * d, sx, sy, sz, 1.4, 0.07, k % 2 == 0 ? GOLD : WHITE, 1.0 - f);
        }
    }

    /**
     * The shot in flight at (x, y, z) going (wx, wy, wz) (unit), {@code charge} 0 to 1: a white-hot core in its cyan glow, its fire drawn
     * out long behind it, a white shock crescent ahead and two gold ribbons spinning round its way behind it.
     */
    public static void cannonShot(FireMesh.Sink sink, double x, double y, double z, double wx, double wy, double wz, double ticks, double charge,
                                  int seed) {
        double r = 0.3 + 0.45 * charge;
        FireMesh.shell(sink, x, y, z, r * 2.6, CYAN, 0.4, 0.0);
        FireMesh.shell(sink, x, y, z, r * 1.5, 0x8FF0FA, 0.0, 0.6);
        FireMesh.shell(sink, x, y, z, r, 0xFFFFFF, 1.0, 0.6);
        // a comet's tail tapering behind it (white-hot into cyan, a gold skin), wobbling
        double tail = 5.0 + 3.0 * charge;
        FireMesh.tube(sink, x, y, z, x - wx * tail, y - wy * tail, z - wz * tail, r * 0.95, 0.04, WHITE, CYAN, GOLD, 0.45, 0.85, 0.2, ticks, seed);
        FireMesh.arc(sink, x + wx * r, y + wy * r, z + wz * r, wx, wy, wz, r * 1.8, 0.25, ticks * 0.9, 3.4, -r * 1.2, WHITE, 0.9);
        for (int k = 0; k < 2; k++) {
            double life = 4.0;
            double t = ((ticks + k * 2.0) % life) / life;
            FireMesh.ring(sink, x - wx * (1.0 + 5.0 * t), y - wy * (1.0 + 5.0 * t), z - wz * (1.0 + 5.0 * t), wx, wy, wz, r * (1.4 + 1.8 * t), 0.18,
                0.0, k == 0 ? GOLD : WHITE, 0.85 * (1.0 - t));
        }
    }

    /**
     * The beam of fire the shot leaves from (ax, ay, az) to (bx, by, bz) (its head, or where it burst), {@code fade} of it left, its
     * {@code charge}, {@code ticks} its clock: a thin white-hot tube with a cyan skin and a gold ribbon wound round it the whole way.
     */
    public static void cannonTrail(FireMesh.Sink sink, double ax, double ay, double az, double bx, double by, double bz, double fade, double charge,
                                   double ticks, int seed) {
        double dx = bx - ax;
        double dy = by - ay;
        double dz = bz - az;
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 0.5 || fade < 0.01) {
            return;
        }
        double w = (0.12 + 0.12 * charge) * (0.4 + 0.6 * fade);
        FireMesh.tube(sink, ax, ay, az, bx, by, bz, w * 0.6, w, WHITE, WHITE, CYAN, 0.6, 0.85 * fade, 0.1, ticks, seed);
        FireMesh.basis(dx / len, dy / len, dz / len, B);
        int n = (int) Math.max(4, Math.min(36, len / 1.6));
        double around = 0.45 + 0.25 * charge;
        double px = 0;
        double py = 0;
        double pz = 0;
        for (int k = 0; k <= n; k++) {
            double s = k / (double) n;
            double a = s * len * 1.1 - ticks * 0.5;
            double ox = (B[0] * Math.cos(a) + B[3] * Math.sin(a)) * around;
            double oy = (B[1] * Math.cos(a) + B[4] * Math.sin(a)) * around;
            double oz = (B[2] * Math.cos(a) + B[5] * Math.sin(a)) * around;
            double qx = ax + dx * s + ox;
            double qy = ay + dy * s + oy;
            double qz = az + dz * s + oz;
            if (k > 0) {
                FireMesh.streak(sink, (px + qx) * 0.5, (py + qy) * 0.5, (pz + qz) * 0.5, qx - px, qy - py, qz - pz,
                    Math.sqrt((qx - px) * (qx - px) + (qy - py) * (qy - py) + (qz - pz) * (qz - pz)) * 1.1, 0.08, GOLD, 0.85 * fade);
            }
            px = qx;
            py = qy;
            pz = qz;
        }
    }
}

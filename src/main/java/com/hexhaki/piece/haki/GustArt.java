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
 * 5.5.3 (the owner: "G tap- from now on theres no lightning nothing it's a strong gust of wind (3d wind) that blows in a cone infront of
 * the player"): the Conqueror's gust drawn in 3D (pure: FireMesh's quads, made as the fruits' effects are; client/haki/GustFx draws it,
 * tools/preview renders it). From the releaser's face along the look, {@link GustRules#LIFE} ticks long:
 * <ul>
 *   <li>three shock fronts, wide shallow dishes of air rolling out to the gust's reach, filling the cone, fading as they go;</li>
 *   <li>wind ribbons, soft at both edges and both ends, each on its own line in the cone, curling and twisting as they fly;</li>
 *   <li>fast white streaks among them;</li>
 *   <li>dust rolled up off the ground under the cone as the wind passes over it (with no ground under it, none), and a little debris
 *       tossed out of it.</li>
 * </ul>
 * No lightning in any of it.
 */
public final class GustArt {
    /** The air's colours: its bright heart and its pale blue-grey edge (seen against the sky). */
    static final int AIR = 0xEEF5FB;
    static final int AIR_EDGE = 0xB4C9DA;
    /** The dust's bands, dark to light (sand and dry earth: FireMesh.palette). */
    static final int[] DUST = {0x6F604C, 0x837359, 0x978767, 0xAB9B7B, 0xBFAF90, 0xD0C2A6, 0xDDD2BB, 0xE9E0CF};
    /** The debris' colour (earth, bits of grass). */
    static final int DEBRIS = 0x5D4E3C;
    static final int RIBBONS = 18;
    static final int STREAKS = 10;
    /** Wind slashes on each shock front (crescents round the cone's axis). */
    static final int SLASHES = 6;
    static final int DUSTS = 14;
    static final int BITS = 8;
    static final int SEGMENTS = 10;
    private static final double[] B = new double[6];
    private static final double[] D = new double[6];
    /** A ribbon's own basis and its three lines' points, reused (the game draws on one thread): no garbage a frame. */
    private static final double[] E = new double[6];
    private static final double[] LX = new double[SEGMENTS + 1];
    private static final double[] LY = new double[SEGMENTS + 1];
    private static final double[] LZ = new double[SEGMENTS + 1];
    private static final double[] MX = new double[SEGMENTS + 1];
    private static final double[] MY = new double[SEGMENTS + 1];
    private static final double[] MZ = new double[SEGMENTS + 1];
    private static final double[] RX = new double[SEGMENTS + 1];
    private static final double[] RY = new double[SEGMENTS + 1];
    private static final double[] RZ = new double[SEGMENTS + 1];
    private static final int[] MID = new int[SEGMENTS + 1];

    private GustArt() {
    }

    static double clamp(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }

    /** How far the wind's front has come (0 to 1) at {@code p} (0 to 1) of its life: fast out, slowing. */
    public static double front(double p) {
        return 1.0 - Math.pow(1.0 - clamp(p), 2.6);
    }

    /**
     * The gust from ({@code x}, {@code y}, {@code z}) (the camera at the origin) along ({@code ux}, {@code uy}, {@code uz}) (unit):
     * {@code range} blocks, {@code half} degrees either side, the ground {@code ground} blocks under its start (0 or more: none near),
     * {@code age} ticks old, {@code strength} 0 to 1 (the releaser's mastery: a stronger will's wind is denser), {@code seed} its own.
     */
    public static void gust(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double range, double half,
                            double ground, double age, double strength, int seed) {
        double p = age / GustRules.LIFE;
        if (p < 0.0 || p > 1.0) {
            return;
        }
        double st = 0.7 + 0.3 * clamp(strength);
        double tan = Math.tan(Math.toRadians(half));
        FireMesh.basis(ux, uy, uz, B);
        // the shock fronts: each a faint dish of air bowed back toward the releaser and the wind's slashes round it (crescents, not
        // whole rings: a whole one reads as a bubble), each front a little after the one before
        for (int k = 0; k < 3; k++) {
            double pk = clamp((p - 0.07 * k) / (1.0 - 0.07 * k));
            if (pk <= 0.0) {
                continue;
            }
            double d = range * front(pk) * (1.0 - 0.06 * k);
            double r = Math.max(0.4, d * tan * 0.95);
            double fade = Math.pow(1.0 - pk, 1.25) * st;
            double cx = x + ux * d;
            double cy = y + uy * d;
            double cz = z + uz * d;
            FireMesh.ring(sink, cx, cy, cz, ux, uy, uz, r, 0.4 + 0.15 * r, -0.3 * r, AIR, 0.1 * fade);
            for (int i = 0; i < SLASHES; i++) {
                int sd = seed * 41 + k * 7 + i;
                double start = (i + 0.35 * FireMesh.rand(sd, 1)) * Math.PI * 2.0 / SLASHES;
                double out = r * (0.75 + 0.3 * FireMesh.rand(sd, 2));
                FireMesh.arc(sink, cx, cy, cz, ux, uy, uz, out, 0.25 + 0.09 * out, start, 0.55 + 0.45 * FireMesh.rand(sd, 3), -0.28 * out,
                    i % 2 == 0 ? AIR : AIR_EDGE, 0.75 * fade);
            }
        }
        // the ribbons
        for (int i = 0; i < RIBBONS; i++) {
            ribbon(sink, x, y, z, ux, uy, uz, range, half, p, age, st, seed * 31 + i);
        }
        // the streaks
        for (int i = 0; i < STREAKS; i++) {
            int s = seed * 17 + 1000 + i;
            direction(ux, uy, uz, half * 0.95, FireMesh.rand(s, 1), FireMesh.rand(s, 2), D);
            double reach = range * front(p) * (0.55 + 0.5 * FireMesh.rand(s, 3));
            double along = reach * (0.6 + 0.4 * FireMesh.rand(s, 4));
            double speed = 1.5 + FireMesh.rand(s, 5);
            FireMesh.streak(sink, x + D[0] * along, y + D[1] * along, z + D[2] * along, D[0] * speed, D[1] * speed, D[2] * speed,
                2.5 + 1.8 * FireMesh.rand(s, 6), 0.03, AIR_EDGE, 0.4 * (1.0 - p) * st);
        }
        if (ground <= 0.0 && ground > -GustRules.GROUND_DEPTH) {
            dust(sink, x, y + ground, z, ux, uz, range, half, p, age, st, seed);
        }
        FireMesh.palette(FireMesh.BAND);
    }

    /** A direction within {@code half} degrees of ({@code ux}, {@code uy}, {@code uz}): round it by {@code a}, out by {@code b} (0 to 1). */
    static void direction(double ux, double uy, double uz, double half, double a, double b, double[] out) {
        double phi = a * Math.PI * 2.0;
        double theta = Math.sqrt(b) * Math.toRadians(half);
        double s = Math.sin(theta);
        double c = Math.cos(theta);
        out[0] = ux * c + (B[0] * Math.cos(phi) + B[3] * Math.sin(phi)) * s;
        out[1] = uy * c + (B[1] * Math.cos(phi) + B[4] * Math.sin(phi)) * s;
        out[2] = uz * c + (B[2] * Math.cos(phi) + B[5] * Math.sin(phi)) * s;
    }

    /** One wind ribbon: its line in the cone, its head flying out with the front, its tail behind, curling and twisting. */
    static void ribbon(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double range, double half, double p,
                       double age, double st, int s) {
        direction(ux, uy, uz, half * 0.92, FireMesh.rand(s, 1), FireMesh.rand(s, 2), D);
        double dx = D[0];
        double dy = D[1];
        double dz = D[2];
        double[] e = E;
        FireMesh.basis(dx, dy, dz, e);
        double head = Math.min(range * 1.05, range * front(p) * (0.8 + 0.3 * FireMesh.rand(s, 3)));
        double length = (2.5 + 3.0 * FireMesh.rand(s, 4)) * (0.5 + 0.5 * clamp(p * 4.0));
        double tail = Math.max(0.0, head - length);
        if (head - tail < 0.2) {
            return;
        }
        double phase = FireMesh.rand(s, 5) * Math.PI * 2.0;
        double curl = 0.5 + 0.6 * FireMesh.rand(s, 6);
        double fade = Math.pow(1.0 - p, 0.8) * st;
        double[] lx = LX;
        double[] ly = LY;
        double[] lz = LZ;
        double[] mx = MX;
        double[] my = MY;
        double[] mz = MZ;
        double[] rx = RX;
        double[] ry = RY;
        double[] rz = RZ;
        int[] mid = MID;
        for (int k = 0; k <= SEGMENTS; k++) {
            double t = k / (double) SEGMENTS;
            double along = tail + (head - tail) * t;
            double out = along / Math.max(1.0, range);
            // the curl: round the ribbon's own line, wider the further out
            double ca = along * 0.55 + phase + age * 0.35;
            double off = curl * out * 1.8;
            double cx = x + dx * along + (e[0] * Math.cos(ca) + e[3] * Math.sin(ca)) * off;
            double cy = y + dy * along + (e[1] * Math.cos(ca) + e[4] * Math.sin(ca)) * off;
            double cz = z + dz * along + (e[2] * Math.cos(ca) + e[5] * Math.sin(ca)) * off;
            // the width, turning round the line as it goes (a twisted ribbon: never seen edge-on for long)
            double tw = along * 0.9 + phase * 2.0;
            double w = (0.14 + 0.36 * Math.sin(Math.PI * t)) * (0.7 + 0.9 * out);
            double wx = (e[0] * Math.cos(tw) + e[3] * Math.sin(tw)) * w;
            double wy = (e[1] * Math.cos(tw) + e[4] * Math.sin(tw)) * w;
            double wz = (e[2] * Math.cos(tw) + e[5] * Math.sin(tw)) * w;
            lx[k] = cx - wx;
            ly[k] = cy - wy;
            lz[k] = cz - wz;
            mx[k] = cx;
            my[k] = cy;
            mz[k] = cz;
            rx[k] = cx + wx;
            ry[k] = cy + wy;
            rz[k] = cz + wz;
            mid[k] = FireMesh.argb(0.8 * Math.sin(Math.PI * t) * fade, k * 2 > SEGMENTS ? AIR : AIR_EDGE);
        }
        int clear = FireMesh.argb(0.0, AIR_EDGE);
        for (int k = 0; k < SEGMENTS; k++) {
            int j = k + 1;
            FireMesh.quad(sink, lx[k], ly[k], lz[k], clear, mx[k], my[k], mz[k], mid[k], mx[j], my[j], mz[j], mid[j], lx[j], ly[j], lz[j], clear);
            FireMesh.quad(sink, mx[k], my[k], mz[k], mid[k], rx[k], ry[k], rz[k], clear, rx[j], ry[j], rz[j], clear, mx[j], my[j], mz[j], mid[j]);
        }
    }

    /**
     * The dust under the cone ({@code gy} the ground's height): each puff rises where the front has passed over the ground, rolls on
     * outward, grows and fades; a little debris tossed out of it.
     */
    static void dust(FireMesh.Sink sink, double x, double gy, double z, double ux, double uz, double range, double half, double p, double age,
                     double st, int seed) {
        double flat = Math.sqrt(ux * ux + uz * uz);
        double fx = flat > 1.0E-6 ? ux / flat : 0.0;
        double fz = flat > 1.0E-6 ? uz / flat : 1.0;
        double frontAt = range * front(p);
        FireMesh.palette(DUST);
        for (int i = 0; i < DUSTS; i++) {
            int s = seed * 13 + 2000 + i;
            double a = Math.toRadians((FireMesh.rand(s, 1) * 2.0 - 1.0) * half * 0.9);
            double dirX = fx * Math.cos(a) - fz * Math.sin(a);
            double dirZ = fz * Math.cos(a) + fx * Math.sin(a);
            double at = 0.8 + (range * 0.9) * FireMesh.rand(s, 2);
            double since = (frontAt - at) / Math.max(1.0, range); // how long ago the front passed it, in reaches
            if (since <= 0.0) {
                continue;
            }
            double grow = clamp(since * 2.2 + 0.15);
            double radius = (0.35 + 1.0 * grow) * (0.85 + 0.3 * FireMesh.rand(s, 3));
            double roll = 1.6 * grow;
            double px = x + dirX * (at + roll);
            double pz = z + dirZ * (at + roll);
            double alpha = 0.42 * Math.pow(1.0 - grow, 1.2) * st * (1.0 - p * 0.6);
            FireMesh.puff(sink, px, gy + radius * 0.4, pz, radius, dirX, 0.05, dirZ, 0.75, 0.12, 0.8, 0.3, false, alpha, age, s);
        }
        for (int i = 0; i < BITS; i++) {
            int s = seed * 7 + 3000 + i;
            double a = Math.toRadians((FireMesh.rand(s, 1) * 2.0 - 1.0) * half * 0.8);
            double dirX = fx * Math.cos(a) - fz * Math.sin(a);
            double dirZ = fz * Math.cos(a) + fx * Math.sin(a);
            double at = 1.5 + range * 0.6 * FireMesh.rand(s, 2);
            double since = (frontAt - at) / Math.max(1.0, range);
            if (since <= 0.0) {
                continue;
            }
            double flight = since * GustRules.LIFE;
            double out = at + flight * 0.35;
            double up = flight * (0.28 - 0.018 * flight);
            if (up < -0.2) {
                continue;
            }
            FireMesh.shard(sink, x + dirX * out, gy + 0.1 + Math.max(0.0, up), z + dirZ * out, 0.1 + 0.08 * FireMesh.rand(s, 3), flight * 0.5,
                s, DEBRIS, 0.9 * (1.0 - p));
        }
    }

    /** 5.5.3: how long a held release's dust is drawn (ticks). */
    public static final int DUST_LIFE = 44;

    /**
     * 5.5.3 (the owner, of G held: "more dust"): a held release's dust from the ground under the releaser ({@code x}, {@code gy},
     * {@code z}: the camera at the origin), {@code radius} the release's (its dust rolls out to a little over half of it, at most
     * {@link #DUST_REACH}), {@code power} its charge (a fuller one throws more), {@code age} ticks old: two rings of dust rolling out low
     * over the ground, the second a little after the first, and a few puffs thrown up at the releaser's feet; sand and dry earth, fading
     * as it spreads. No lightning in it (the release's own is drawn by the original and client/haki/HakiBolts).
     */
    public static void releaseDust(FireMesh.Sink sink, double x, double gy, double z, double radius, double power, double age, int seed) {
        double p = age / DUST_LIFE;
        if (p < 0.0 || p > 1.0) {
            return;
        }
        double pw = clamp(power);
        double reach = Math.min(DUST_REACH, Math.max(4.0, radius * 0.55));
        // soft dust needs no fine facets: its puffs one detail step coarser than fire's (the owner: "less lag")
        double quality = FireMesh.quality;
        FireMesh.quality = quality * DUST_DETAIL;
        try {
            dustRings(sink, x, gy, z, reach, pw, p, age, seed);
        } finally {
            FireMesh.quality = quality;
            FireMesh.palette(FireMesh.BAND);
        }
    }

    /** A release's dust is drawn at this share of the effects' detail. */
    static final double DUST_DETAIL = 0.18;

    static void dustRings(FireMesh.Sink sink, double x, double gy, double z, double reach, double pw, double p, double age, int seed) {
        FireMesh.palette(DUST);
        int rings = pw > 0.5 ? 2 : 1; // a weak release one ring, a strong one two
        for (int ring = 0; ring < rings; ring++) {
            double pr = clamp((p - 0.12 * ring) / (1.0 - 0.12 * ring));
            if (pr <= 0.0) {
                continue;
            }
            double out = 1.2 + (reach * (1.0 - 0.25 * ring) - 1.2) * front(pr);
            int n = (int) Math.round((9 + 7 * pw) * (1.0 - 0.3 * ring)); // few large puffs overlapping: a cloud, cheap
            for (int i = 0; i < n; i++) {
                int s = seed * 29 + ring * 997 + i;
                double a = (i + 0.6 * FireMesh.rand(s, 1)) * Math.PI * 2.0 / n;
                double d = out * (0.88 + 0.24 * FireMesh.rand(s, 2));
                double r = (0.8 + 1.9 * pr) * (0.8 + 0.4 * FireMesh.rand(s, 3)) * (0.75 + 0.5 * pw) * Math.max(1.0, out / 12.0);
                double alpha = 0.5 * Math.pow(1.0 - pr, 1.1) * (0.6 + 0.4 * pw);
                double cos = Math.cos(a);
                double sin = Math.sin(a);
                FireMesh.puff(sink, x + cos * d, gy + r * 0.4, z + sin * d, r, cos, 0.04, sin, 0.7, 0.12, 0.8, 0.3, false, alpha, age, s);
            }
        }
        // thrown up at the releaser's feet
        for (int i = 0; i < 3; i++) {
            int s = seed * 31 + 5000 + i;
            double a = FireMesh.rand(s, 1) * Math.PI * 2.0;
            double rise = (0.4 + 2.6 * front(p)) * (0.6 + 0.6 * FireMesh.rand(s, 2));
            double r = (0.5 + 1.1 * p) * (0.7 + 0.5 * pw);
            FireMesh.puff(sink, x + Math.cos(a) * 1.1, gy + rise, z + Math.sin(a) * 1.1, r, 0.0, 1.0, 0.0, 0.3, 0.15, 0.85, 0.3, false,
                0.38 * Math.pow(1.0 - p, 1.3), age, s);
        }
    }

    /** 5.5.3: the furthest a release's dust rolls (blocks). */
    public static final double DUST_REACH = 26.0;
}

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
import com.hexhaki.piece.dragon.UoFire;

/**
 * 5.3.6, Maser Cannon's look, pure (client/soru/MaserFx and
 * the preview draw the same quads; coordinates relative to the eye). While it charges, Prometheus's flames stream up Napoleon's blade
 * round it from the hilt to his point, where the three homies' power gathers into a white-violet heart, rings of it closing in; then the
 * beam: a white-hot core, a violet sheath round it, Zeus's deep-purple haze round that, two ribbons of the Dragon's fire wound round it
 * all and flowing out along it, shock rings racing out along it, its light; where it strikes, fire billowing and the purple flaring.
 * Zeus's lightning round the blade and round the beam is the Soul-Soul fruit's own (the Conqueror's bolts in deep purple,
 * client/soru/MaserFx throws them), never drawn here.
 */
public final class MaserMesh {
    public static final int CORE = 0xFFFFFF;
    public static final int HEART = 0xF6EAFF;
    public static final int VIOLET = 0xC98BFF;
    /** The fire's turns round the beam: blocks a turn, and how fast they flow out along it (blocks a tick). */
    static final double PITCH = 3.4;
    static final double FLOW = 0.55;
    /** Steps along the beam's length for its tubes (blocks out of the point). */
    static final double[] CUT = {0.0, 0.8, 2.0, 4.0, 7.0, 11.0, 16.0, 23.0, 32.0, 44.0, 58.0, 72.0};

    private MaserMesh() {
    }

    public static double clamp(double x) {
        return Math.max(0.0, Math.min(1.0, x));
    }

    /** How wide the beam is {@code d} blocks out of the point, of its full width: a narrow neck at the point, full two blocks out. */
    public static double neck(double d) {
        double u = clamp(d / 2.0);
        return 0.45 + 0.55 * u * (2.0 - u);
    }

    // ------------------------------------------------------------------------------------------------------ the charge

    /**
     * The charge round Napoleon's blade, from his hilt ({@code hx}, {@code hy}, {@code hz}) to his point ({@code tx}, {@code ty},
     * {@code tz}), {@code charge} 0 to 1, {@code age} ticks into the move, {@code fade} 0 to 1 (gone as the beam takes over): Prometheus's
     * flames streaming up round the blade to the point, the heart gathering at the point and the rings closing in on it, sparks of heat
     * drawn in to it.
     */
    public static void charge(FireMesh.Sink sink, double hx, double hy, double hz, double tx, double ty, double tz, double charge, double age,
                              double fade, int seed) {
        double c = clamp(charge) * clamp(fade);
        if (c <= 0.01) {
            return;
        }
        double dx = tx - hx;
        double dy = ty - hy;
        double dz = tz - hz;
        double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (length < 1.0E-3) {
            return;
        }
        double ux = dx / length;
        double uy = dy / length;
        double uz = dz / length;
        double[] bb = new double[6];
        FireMesh.basis(ux, uy, uz, bb);
        double q = Math.max(0.35, FireMesh.quality);
        // Prometheus's flames: two chains of fire wound round the blade, streaming from the hilt to the point
        int chain = Math.max(8, (int) Math.round(18 * q));
        for (int k = 0; k < 2; k++) {
            for (int j = 0; j < chain; j++) {
                double u = ((j + age * 0.45) / chain) % 1.0;
                double d = length * (0.08 + 0.92 * u);
                double a = age * 0.5 + k * Math.PI + u * 7.0;
                double rad = (0.22 + 0.12 * u) * (0.6 + 0.4 * c);
                double ox = bb[0] * Math.cos(a) + bb[3] * Math.sin(a);
                double oy = bb[1] * Math.cos(a) + bb[4] * Math.sin(a);
                double oz = bb[2] * Math.cos(a) + bb[5] * Math.sin(a);
                double size = (0.18 + 0.24 * c) * Math.sin(Math.PI * Math.min(1.0, u * 1.1 + 0.06));
                FireMesh.puff(sink, hx + ux * d + ox * rad, hy + uy * d + oy * rad + 0.05, hz + uz * d + oz * rad, size, ux * 0.4, 0.25, uz * 0.4,
                    1.4, 0.45, 0.98 - 0.3 * u, 0.68, u > 0.55, Math.min(1.0, c * 1.4), age * 1.8 + j, seed * 13 + k * 31 + j);
            }
        }
        // every soul's strength drawn in to the point from all round, and lights running up the steel to it
        SoulMotes.drawn(sink, tx, ty, tz, 3.4, age, c, SoulMotes.VOLT, SoulMotes.GOLD, 30, seed + 401);
        SoulMotes.along(sink, hx, hy, hz, tx, ty, tz, 0.34, 0.07, SoulMotes.SOUL, SoulMotes.DEEP, 20, age, c, seed + 402);
        SoulMotes.arcs(sink, tx, ty, tz, 0.5 + 0.7 * c, 4, age, c, seed + 403);
        // the heart at the point, gathering, and its light
        double heart = 0.12 + 0.5 * c;
        UoFire.glow(sink, tx, ty, tz, 0.8 + 2.6 * c, 0x9B3BFF, 0.35 * c);
        UoFire.glow(sink, tx, ty, tz, 0.5 + 1.2 * c, 0xFFB050, 0.3 * c);
        double beat = 1.0 + 0.12 * Math.sin(age * 2.3) * c;
        FireMesh.shell(sink, tx, ty, tz, heart * 1.5 * beat, VIOLET, 0.45 * c, 0.0);
        FireMesh.shell(sink, tx, ty, tz, heart * beat, HEART, 0.9 * c, 0.0);
        FireMesh.shell(sink, tx, ty, tz, heart * 0.55 * beat, CORE, c, 0.0);
        // rings of it closing in on the point, one after another
        for (int k = 0; k < 3; k++) {
            double t = ((age * 0.09 + k / 3.0) % 1.0);
            double r = (2.4 - 2.1 * t) * (0.5 + 0.5 * c);
            FireMesh.ring(sink, tx, ty, tz, ux, uy, uz, r, 0.22 + 0.2 * (1.0 - t), -0.25, k == 1 ? 0xFFC070 : VIOLET, 0.55 * c * t);
        }
        // heat drawn in to it
        int sparks = Math.max(4, (int) Math.round(10 * q));
        for (int k = 0; k < sparks; k++) {
            double t = ((age * 0.12 + FireMesh.rand(seed, 300 + k)) % 1.0);
            double a = FireMesh.rand(seed, 330 + k) * Math.PI * 2.0;
            double b = FireMesh.rand(seed, 360 + k) * 2.0 - 1.0;
            double sx = bb[0] * Math.cos(a) + bb[3] * Math.sin(a) + ux * b * 0.6;
            double sy = bb[1] * Math.cos(a) + bb[4] * Math.sin(a) + uy * b * 0.6;
            double sz = bb[2] * Math.cos(a) + bb[5] * Math.sin(a) + uz * b * 0.6;
            double out = 0.4 + 2.2 * (1.0 - t);
            FireMesh.streak(sink, tx + sx * out, ty + sy * out, tz + sz * out, -sx, -sy, -sz, 0.5 + 0.4 * c, 0.035, k % 2 == 0 ? 0xFFC060 : VIOLET,
                0.9 * c * Math.sin(Math.PI * t));
        }
    }

    // ------------------------------------------------------------------------------------------------------ the beam

    /**
     * The beam out of Napoleon's point ({@code x}, {@code y}, {@code z}) along ({@code ux}, {@code uy}, {@code uz}) (unit), its front
     * {@code front} blocks out, striking at {@code reach} (when the front gets there), {@code strength} 0 to 1 (grown out, thinned
     * away), {@code age} ticks since it left.
     */
    public static void beam(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double front, double reach,
                            double strength, double age, int seed) {
        double st = clamp(strength);
        if (st <= 0.01 || front <= 0.05) {
            return;
        }
        double core = MaserRules.CORE * st;
        double width = MaserRules.WIDTH * st;
        double q = Math.max(0.35, FireMesh.quality);
        double[] bb = new double[6];
        FireMesh.basis(ux, uy, uz, bb);
        // the light: violet down its length, warm round the fire, white at the point
        for (int k = 0; k < 5; k++) {
            double d = front * (k + 0.5) / 5.0;
            UoFire.glow(sink, x + ux * d, y + uy * d, z + uz * d, width * 2.6 * neck(d), k % 2 == 0 ? 0x9B3BFF : 0xFF9A40, 0.22 * st);
        }
        UoFire.glow(sink, x, y, z, 1.2 + 1.6 * st, 0xF0DCFF, 0.55 * st);
        // its tubes: the haze, the sheath, the core
        for (int i = 1; i < CUT.length && CUT[i - 1] < front; i++) {
            double d0 = CUT[i - 1];
            double d1 = Math.min(CUT[i], front);
            double n0 = neck(d0);
            double n1 = neck(d1);
            double ax = x + ux * d0;
            double ay = y + uy * d0;
            double az = z + uz * d0;
            double bx = x + ux * d1;
            double by = y + uy * d1;
            double bz = z + uz * d1;
            FireMesh.tube(sink, ax, ay, az, bx, by, bz, width * 0.95 * n0, width * 0.95 * n1, SoruArt.STORM, SoruArt.STORM, 0x2A0650, 0.5, 0.1 * st,
                0.08, age * 1.1, seed + 40 + i);
            FireMesh.tube(sink, ax, ay, az, bx, by, bz, width * 0.58 * n0, width * 0.58 * n1, VIOLET, SoruArt.STORM_CORE, SoruArt.STORM, 0.45,
                0.22 * st, 0.12, age * 1.4, seed + 20 + i);
            FireMesh.tube(sink, ax, ay, az, bx, by, bz, core * n0, core * n1, CORE, HEART, VIOLET, 0.3, 1.0, 0.06, age, seed + i);
        }
        // the Dragon's fire wound round it all: two ribbons turning round it as they flow out along it, and fire puffs riding them
        double turn = Math.PI * 2.0 / PITCH;
        double flow = age * FLOW;
        int steps = Math.max(12, (int) Math.min(90, front / 0.6 * q));
        for (int k = 0; k < 2; k++) {
            double px0 = 0;
            double py0 = 0;
            double pz0 = 0;
            double qx0 = 0;
            double qy0 = 0;
            double qz0 = 0;
            for (int i = 0; i <= steps; i++) {
                double d = front * i / steps;
                double a = (d - flow * PITCH) * turn + k * Math.PI;
                double rad = width * (0.62 + 0.06 * Math.sin(d * 0.7 + age * 0.4)) * neck(d);
                double ox = bb[0] * Math.cos(a) + bb[3] * Math.sin(a);
                double oy = bb[1] * Math.cos(a) + bb[4] * Math.sin(a);
                double oz = bb[2] * Math.cos(a) + bb[5] * Math.sin(a);
                double band = 0.55 * neck(d) * st;
                double px = x + ux * d + ox * rad;
                double py = y + uy * d + oy * rad;
                double pz = z + uz * d + oz * rad;
                double qx = px + ux * band + ox * band * 0.4;
                double qy = py + uy * band + oy * band * 0.4;
                double qz = pz + uz * band + oz * band * 0.4;
                if (i > 0) {
                    double u = d / Math.max(1.0, front);
                    double fade = Math.min(1.0, (front - d) / 2.0 + 0.2) * st;
                    int hot = u < 0.4 ? 0xFFB830 : u < 0.75 ? 0xFF7A1A : 0xE8401E; // the Dragon's fire: gold out of the point, red far out
                    int mid = FireMesh.argb(0.95 * fade, hot);
                    int edge = FireMesh.argb(0.5 * fade, 0xFFE070);
                    FireMesh.quad(sink, px0, py0, pz0, mid, px, py, pz, mid, qx, qy, qz, edge, qx0, qy0, qz0, edge);
                }
                px0 = px;
                py0 = py;
                pz0 = pz;
                qx0 = qx;
                qy0 = qy;
                qz0 = qz;
            }
            int chain = Math.max(5, (int) Math.min(26, front / 2.4 * q));
            for (int j = 0; j < chain; j++) {
                double d = ((j + age * FLOW * 1.6) % chain) * front / chain;
                double a = (d - flow * PITCH) * turn + k * Math.PI;
                double rad = width * 0.66 * neck(d);
                double ox = bb[0] * Math.cos(a) + bb[3] * Math.sin(a);
                double oy = bb[1] * Math.cos(a) + bb[4] * Math.sin(a);
                double oz = bb[2] * Math.cos(a) + bb[5] * Math.sin(a);
                double u = d / Math.max(1.0, front);
                // along the ribbon: round the beam and out along it
                double tx = -bb[0] * Math.sin(a) + bb[3] * Math.cos(a);
                double ty = -bb[1] * Math.sin(a) + bb[4] * Math.cos(a);
                double tz = -bb[2] * Math.sin(a) + bb[5] * Math.cos(a);
                double size = width * (0.15 + 0.08 * FireMesh.rand(seed + k, j)) * neck(d) * Math.min(1.0, (front - d) / 1.5 + 0.3);
                FireMesh.puff(sink, x + ux * d + ox * rad, y + uy * d + oy * rad, z + uz * d + oz * rad, size, ux + tx * 0.6, uy + ty * 0.6,
                    uz + tz * 0.6, 1.2, 0.4, 0.97 - 0.4 * u, 0.68, u > 0.45, st, age * 2.0 + j, seed * 17 + k * 101 + j);
            }
        }
        // sparks and lights torn out along it, and where it leaves the point
        SoulMotes.along(sink, x, y, z, x + ux * front, y + uy * front, z + uz * front, width * 1.25, 0.05, SoulMotes.VOLT, SoulMotes.GOLD, 30 + front, age, st, seed + 411);
        SoulMotes.burst(sink, x, y, z, 1.5 * st, age % 7.0, 7.0, 0xFFFFFF, SoulMotes.VOLT, 16, seed + 412 + (int) (age / 7.0));
        // shock rings racing out along it
        for (int k = 0; k < 4; k++) {
            double d = (age * MaserRules.RUN * 0.35 + k * front / 4.0) % Math.max(1.0, front);
            double fade = Math.sin(Math.PI * d / Math.max(1.0, front));
            double rr = width * neck(d);
            FireMesh.ring(sink, x + ux * d, y + uy * d, z + uz * d, ux, uy, uz, rr * (1.15 + 0.2 * FireMesh.rand(seed, 60 + k)), 0.3 * rr,
                -0.5 * rr, k % 2 == 0 ? 0xFFFFFF : VIOLET, 0.5 * fade * st);
        }
        // where it strikes: the purple flaring, fire billowing out of it over and over
        if (front >= reach - 0.5) {
            double ex = x + ux * reach;
            double ey = y + uy * reach;
            double ez = z + uz * reach;
            UoFire.glow(sink, ex, ey, ez, width * 4.0, 0x9B3BFF, 0.45 * st);
            UoFire.glow(sink, ex, ey, ez, width * 2.4, 0xFFD470, 0.45 * st);
            FireMesh.shell(sink, ex, ey, ez, width * 0.9 * (1.0 + 0.1 * Math.sin(age * 3.1)), HEART, 0.8 * st, 0.0);
            SoulMotes.burst(sink, ex, ey, ez, width * 2.6 * st, age % 9.0, 9.0, SoulMotes.GOLD, SoulMotes.VOLT, 34, seed + 421 + (int) (age / 9.0));
            SoulMotes.arcs(sink, ex, ey, ez, width * 1.5, 6, age, st, seed + 422);
            int n = Math.max(4, (int) Math.round(8 * q));
            for (int k = 0; k < n; k++) {
                double cycle = 8.0;
                double t = ((age + k * cycle / n) % cycle) / cycle;
                int s = seed * 97 + k + (int) ((age + k * cycle / n) / cycle) * n;
                double a = FireMesh.rand(s, 0) * Math.PI * 2.0;
                double b = FireMesh.rand(s, 1);
                // thrown back out of the strike and round it
                double ox = (bb[0] * Math.cos(a) + bb[3] * Math.sin(a)) * (0.5 + b) - ux * 0.8;
                double oy = (bb[1] * Math.cos(a) + bb[4] * Math.sin(a)) * (0.5 + b) - uy * 0.8 + 0.4;
                double oz = (bb[2] * Math.cos(a) + bb[5] * Math.sin(a)) * (0.5 + b) - uz * 0.8;
                double out = width * (0.6 + 2.0 * t);
                FireMesh.puff(sink, ex + ox * out, ey + oy * out + t * width, ez + oz * out, width * (1.0 + 0.6 * t) * (1.0 - t * t) * st, ox, oy, oz,
                    0.5, 0.25, 1.0 - 0.7 * t, 0.65, t > 0.4, 1.0, age * 1.5 + k, s);
            }
        }
    }

    /**
     * Where a lightning coil wound round the beam is {@code i} steps along (client/soru/MaserFx throws Zeus's bolts between these):
     * {@code d0} blocks out, turning {@code turn} radians a step and running {@code run} blocks a step, at {@code radius} round it, from
     * angle {@code a0}; into {@code out} (relative to the point, along ({@code ux}, {@code uy}, {@code uz}) unit).
     */
    public static void coil(double ux, double uy, double uz, double d0, double a0, double turn, double run, double radius, int i, double[] out) {
        double[] bb = new double[6];
        FireMesh.basis(ux, uy, uz, bb);
        double a = a0 + turn * i;
        double d = d0 + run * i;
        out[0] = ux * d + (bb[0] * Math.cos(a) + bb[3] * Math.sin(a)) * radius;
        out[1] = uy * d + (bb[1] * Math.cos(a) + bb[4] * Math.sin(a)) * radius;
        out[2] = uz * d + (bb[2] * Math.cos(a) + bb[5] * Math.sin(a)) * radius;
    }
}

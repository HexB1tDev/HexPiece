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
package com.hexhaki.piece.gun;

import static com.hexhaki.piece.matter.Matter.TURN;
import static com.hexhaki.piece.matter.Matter.clamp;
import static com.hexhaki.piece.matter.Matter.hang;
import static com.hexhaki.piece.matter.Matter.rnd;
import static com.hexhaki.piece.matter.Matter.smooth;

import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.matter.Clouds;
import com.hexhaki.piece.matter.Matter;

/**
 * The named guns' shots as meshes (dragon/FireMesh's sink; relative to the eye): what a ball leaves behind it in the air, each piece where
 * the ball was and as old as that is long ago, and what bursts where it strikes. The game draws them from client/gun/GunBullets,
 * tools/preview/GunShotShots off-game. Flames are FireMesh.puff's, clouds matter/Clouds'; nothing runs along the ground.
 */
public final class ShotArt {
    /** Where a ball is {@code ticks} into its flight, from the eye. */
    public interface Path {
        void at(double ticks, double[] out);
    }

    static final Matter SEA = new Matter(0x04303A, 0x075663, 0x0B8794, 0x18B6BC, 0x3FDCD2, 0x86F2E4, 0xC0FBF2, 0xE8FFFB, 0xFFFFFF);
    static final Matter SKY = new Matter(0x6E8FB4, 0x86A8CC, 0xA2C1DF, 0xBDD6EC, 0xD4E6F5, 0xE6F2FB, 0xF3F9FE, 0xFBFDFF, 0xFFFFFF);
    static final Matter WAVE = new Matter(0x0A2350, 0x123F86, 0x1E62BE, 0x3A8AE4, 0x6FB2F6, 0xA6D3FF, 0xD2E9FF, 0xEFF8FF, 0xFFFFFF);
    static final Matter NIGHT = new Matter(0x1C0B3A, 0x37176C, 0x5A2AA6, 0x8146DA, 0xA873F6, 0xC9A2FF, 0xE2CCFF, 0xF4EAFF, 0xFFFFFF);
    static final Matter BLOOM = new Matter(0x5A1230, 0x8E2450, 0xC24476, 0xE66C9C, 0xF792BC, 0xFFB4D2, 0xFFD2E4, 0xFFEAF3, 0xFFFFFF);
    static final Matter EMBER = new Matter(0x6E1006, 0xA3170A, 0xD8301A, 0xF5651A, 0xFFA215, 0xFFD52B, 0xFFF29A, 0xFFFDF2, 0xFFFFFF);
    static final int[] PETAL = {0xFFC2DA, 0xFF9CC4, 0xF77FB0, 0xFFE0EC};
    /** The most pieces behind one ball, and how near the eye none is drawn (blocks: the sight stays clear). */
    static final int MOST = 46;
    static final double CLEAR = 1.6;
    /** What is looked down along is as wide as it is from beside it only from so far off (blocks). */
    static final double THIN = 11.0;
    /** How far off a shot's pieces are still drawn (blocks). */
    static final double SEEN = 96.0;
    private static final double[] P = new double[3];
    private static final double[] Q = new double[3];
    private static final double[] AXES = new double[6];

    private ShotArt() {
    }

    static Matter of(Shot shot) {
        return switch (shot) {
            case DROPS -> SEA;
            case CLOUD, LEAD -> SKY;
            case FIRE -> EMBER;
            case STARS -> NIGHT;
            case TIDE -> WAVE;
            case PETALS -> BLOOM;
        };
    }

    /**
     * What hangs behind a ball that has flown {@code t} ticks at {@code speed} blocks a tick and stopped {@code stop} ticks into its flight (never:
     * a number past any t), {@code size} times as big as it is seen from beside it.
     */
    public static void trail(FireMesh.Sink sink, Shot shot, Path path, double speed, double t, double stop, double size, double time, int seed) {
        if (shot == Shot.LEAD || speed < 1.0E-6) {
            return;
        }
        double run = Math.min(t, stop) * speed;
        double reach = Math.min(speed * shot.hangs, MOST * shot.step);
        int first = Math.max(0, (int) Math.ceil((run - reach) / shot.step));
        int last = (int) Math.floor(run / shot.step);
        boolean was = false;
        for (int k = first; k <= last; k++) {
            double when = k * shot.step / speed;
            double u = Math.max((t - when) / shot.hangs, (run - k * shot.step) / reach * 0.85);
            path.at(when, P);
            double far = Math.sqrt(P[0] * P[0] + P[1] * P[1] + P[2] * P[2]);
            // looked down along, as whoever fired it does: thin, and soon gone, so that the sight stays clear
            double down = far < 1.0E-6 ? 0.0 : smooth((Math.abs(P[0] * wayX + P[1] * wayY + P[2] * wayZ) / far - 0.90) / 0.08);
            u *= 1.0 + 1.6 * down;
            if (u < 1.0 && far > CLEAR && far < SEEN) {
                piece(sink, shot, P[0], P[1], P[2], u, t - when, size * (1.0 + (Math.min(1.0, far / THIN) - 1.0) * down), time, seed * 131 + k);
                if (shot == Shot.STARS && was) {
                    NIGHT.streak(sink, Q[0], Q[1], Q[2], P[0], P[1], P[2], 0.10 * size, 4.4, 0.9 * (1.0 - u)); // the course between two stars
                }
                was = true;
            } else {
                was = false;
            }
            System.arraycopy(P, 0, Q, 0, 3);
        }
        if (t < stop) {
            path.at(t, P);
            path.at(Math.max(0.0, t - 1.5 / speed), Q);
            if (Math.sqrt(P[0] * P[0] + P[1] * P[1] + P[2] * P[2]) > CLEAR) {
                of(shot).streak(sink, Q[0], Q[1], Q[2], P[0], P[1], P[2], 0.13 * size, 6.4, 0.9);
            }
        }
    }

    /** One piece of what hangs there, {@code u} of its time gone (0 to 1), {@code age} ticks old. */
    private static void piece(FireMesh.Sink sink, Shot shot, double x, double y, double z, double u, double age, double size, double time, int seed) {
        double way = rnd(seed, 1) * TURN;
        double out = (0.08 + 0.22 * rnd(seed, 2)) * size;
        double left = 1.0 - smooth((u - 0.55) / 0.45);
        switch (shot) {
            case FIRE -> {
                double r = (0.15 + 0.13 * rnd(seed, 3)) * size * (1.0 - 0.4 * u) * smooth(0.35 + age);
                FireMesh.puff(sink, x + Math.cos(way) * out * u, y + 0.03 * age, z + Math.sin(way) * out * u, r, 0.0, 1.0, 0.0, 0.5, 0.55, 0.95 - 0.8 * u, 0.5, true, 0.95 * left,
                    time, seed);
            }
            case CLOUD -> Clouds.cloud(SKY, sink, x + Math.cos(way) * out * 0.6, y + (rnd(seed, 4) - 0.5) * 0.12 * size + 0.006 * age, z + Math.sin(way) * out * 0.6,
                (0.21 + 0.22 * Matter.ease(u) + 0.09 * rnd(seed, 3)) * size, 0.86, 5.8, 0.75 * u * u, 0.94 * left, time, seed);
            case DROPS -> {
                for (int i = 0; i < 2; i++) {
                    double a = way + i * 2.6;
                    double s = out * (0.6 + 1.7 * hang(u));
                    drop(sink, SEA, x + Math.cos(a) * s, y + 0.05 * age - 0.012 * age * age, z + Math.sin(a) * s, Math.cos(a) * 0.05, 0.05 - 0.024 * age, Math.sin(a) * 0.05,
                        (0.075 + 0.06 * rnd(seed, 5 + i)) * size * left, 0.95);
                }
            }
            case TIDE -> {
                path(seed);
                WAVE.front(sink, x, y, z, AXES[0], AXES[1], AXES[2], (0.14 + 0.40 * hang(u)) * size, 0.30 * size, 1.3, 1.0 - u * u, time, seed);
                for (int i = 0; i < 3; i++) {
                    double a = way + i * 2.1;
                    drop(sink, WAVE, x + Math.cos(a) * out * 2.0, y - 0.012 * age * age + 0.05 * i, z + Math.sin(a) * out * 2.0, 0.0, -0.02 * age, 0.0, (0.07 + 0.05 * rnd(seed, 5 + i)) * size * left, 0.92);
                }
            }
            case STARS -> {
                double r = (0.30 + 0.16 * rnd(seed, 3)) * size * smooth(0.3 + age) * (0.85 + 0.15 * Math.sin(time * 0.7 + seed));
                NIGHT.flare(sink, x, y, z, 0.8 * r, 4.0, 0.75 * left);
                NIGHT.mote(sink, x, y, z, r, 5.6, left);
                NIGHT.mote(sink, x + Math.cos(way) * out, y + 0.2 * size * (rnd(seed, 5) - 0.5), z + Math.sin(way) * out, 0.35 * r, 6.4, left);
            }
            case PETALS -> {
                double s = out * (0.8 + 2.4 * hang(u));
                double a = way + age * 0.09;
                petal(sink, x + Math.cos(a) * s, y + 0.05 - 0.018 * age + 0.03 * Math.sin(age * 0.4 + seed), z + Math.sin(a) * s, (0.13 + 0.05 * rnd(seed, 3)) * size * left,
                    a + age * 0.16, age * 0.23 + seed, PETAL[seed & 3]);
            }
            default -> {
            }
        }
    }

    /** The way the ball went, for the pieces that stand across it. */
    private static double wayX;
    private static double wayY;
    private static double wayZ = 1.0;

    /** Sets the way the ball flies (unit), for the next {@link #trail}. */
    public static void along(double x, double y, double z) {
        wayX = x;
        wayY = y;
        wayZ = z;
    }

    private static void path(int seed) {
        AXES[0] = wayX;
        AXES[1] = wayY;
        AXES[2] = wayZ;
    }

    /** A drop of water: round before, drawn out behind the way it goes, lit along its back. */
    static void drop(FireMesh.Sink sink, Matter of, double x, double y, double z, double vx, double vy, double vz, double r, double alpha) {
        double el = Math.sqrt(x * x + y * y + z * z);
        if (r < 0.006 || el < 0.4 || r < el * 0.0008) {
            return;
        }
        double vl = Math.sqrt(vx * vx + vy * vy + vz * vz);
        double ux = vl < 1.0E-6 ? 0.0 : vx / vl;
        double uy = vl < 1.0E-6 ? 1.0 : vy / vl;
        double uz = vl < 1.0E-6 ? 0.0 : vz / vl;
        double[] b = new double[6];
        FireMesh.basis(ux, uy, uz, b);
        int n = 6;
        double[] at = {1.0, 0.45, -0.45, -2.1};
        double[] wide = {0.0, 0.9, 0.85, 0.0};
        double[] tone = {7.6, 5.6, 3.6, 4.8};
        for (int j = 0; j < 3; j++) {
            for (int i = 0; i < n; i++) {
                double a0 = i * TURN / n;
                double a1 = (i + 1) * TURN / n;
                double[] p = new double[12];
                int[] c = new int[4];
                for (int k = 0; k < 4; k++) {
                    int row = k == 0 || k == 1 ? j : j + 1;
                    double a = k == 0 || k == 3 ? a0 : a1;
                    double cx = b[0] * Math.cos(a) + b[3] * Math.sin(a);
                    double cy = b[1] * Math.cos(a) + b[4] * Math.sin(a);
                    double cz = b[2] * Math.cos(a) + b[5] * Math.sin(a);
                    p[k * 3] = x + (ux * at[row] + cx * wide[row]) * r;
                    p[k * 3 + 1] = y + (uy * at[row] + cy * wide[row]) * r;
                    p[k * 3 + 2] = z + (uz * at[row] + cz * wide[row]) * r;
                    c[k] = of.light(tone[row] + 1.6 * cy, alpha);
                }
                FireMesh.quad(sink, p[0], p[1], p[2], c[0], p[3], p[4], p[5], c[1], p[6], p[7], p[8], c[2], p[9], p[10], p[11], c[3]);
            }
        }
    }

    /** One petal of cherry blossom: two halves folded along its middle, both faces. */
    static void petal(FireMesh.Sink sink, double x, double y, double z, double size, double yaw, double tip, int rgb) {
        double el = Math.sqrt(x * x + y * y + z * z);
        if (size < 0.006 || el < 0.4 || size < el * 0.0012) {
            return;
        }
        double ax = Math.cos(yaw) * size;
        double az = Math.sin(yaw) * size;
        double bx = -Math.sin(yaw) * Math.cos(tip) * size * 0.72;
        double by = Math.sin(tip) * size * 0.72;
        double bz = Math.cos(yaw) * Math.cos(tip) * size * 0.72;
        double lift = size * 0.35 * Math.cos(tip);
        int light = FireMesh.argb(0.97, rgb);
        int deep = FireMesh.argb(0.97, FireMesh.mix(rgb, 0xC2406E, 0.42) & 0xFFFFFF);
        FireMesh.quad(sink, x - ax, y, z - az, deep, x + bx, y + by + lift, z + bz, light, x + ax, y, z + az, light, x, y, z, deep);
        FireMesh.quad(sink, x - ax, y, z - az, deep, x, y, z, deep, x + ax, y, z + az, light, x - bx, y - by + lift, z - bz, light);
        FireMesh.quad(sink, x, y, z, deep, x + ax, y, z + az, light, x + bx, y + by + lift, z + bz, light, x - ax, y, z - az, deep);
        FireMesh.quad(sink, x - bx, y - by + lift, z - bz, light, x + ax, y, z + az, light, x, y, z, deep, x - ax, y, z - az, deep);
    }

    /** One of the shark's teeth at (x, y, z), its point the way (px, py, pz) says, its root as wide as {@code wide} the way (sx, sy, sz) says. */
    private static void tooth(FireMesh.Sink sink, double x, double y, double z, double px, double py, double pz, double sx, double sy, double sz, double wide, double alpha) {
        int root = FireMesh.argb(alpha, 0xD8F2EE);
        int point = FireMesh.argb(alpha, 0xFFFFFF);
        int shade = FireMesh.argb(alpha, 0x8CCFCB);
        double nx = (py * sz - pz * sy) * 0.4;
        double ny = (pz * sx - px * sz) * 0.4;
        double nz = (px * sy - py * sx) * 0.4;
        double[][] ring = {{sx * wide, sy * wide, sz * wide}, {nx, ny, nz}, {-sx * wide, -sy * wide, -sz * wide}, {-nx, -ny, -nz}};
        for (int i = 0; i < 4; i++) {
            double[] a = ring[i];
            double[] b = ring[(i + 1) % 4];
            int c = (i & 1) == 0 ? root : shade;
            FireMesh.quad(sink, x + a[0], y + a[1], z + a[2], c, x + b[0], y + b[1], z + b[2], c, x + px, y + py, z + pz, point, x + px, y + py, z + pz, point);
            FireMesh.quad(sink, x + px, y + py, z + pz, point, x + px, y + py, z + pz, point, x + b[0], y + b[1], z + b[2], c, x + a[0], y + a[1], z + a[2], c);
        }
    }

    /**
     * What bursts at (x, y, z), {@code t} ticks after the ball that flew the way (dx, dy, dz) (unit) struck there, {@code size} times as big as on a
     * body: thrown back the way it came and out round it; {@code body} whether it was one.
     */
    public static void burst(FireMesh.Sink sink, Shot shot, double x, double y, double z, double dx, double dy, double dz, boolean body, double size, double t, double time, int seed) {
        double far = Math.sqrt(x * x + y * y + z * z);
        if (shot == Shot.LEAD || t < 0.0 || t >= shot.bursts || far > SEEN || far < 0.7) {
            return;
        }
        double u = t / shot.bursts;
        double left = 1.0 - smooth((u - 0.5) / 0.5);
        double open = hang(u);
        Matter of = of(shot);
        double[] b = new double[6];
        FireMesh.basis(dx, dy, dz, b);
        if (t < 3.0) {
            of.flare(sink, x, y, z, (0.9 - 0.2 * t) * size, 7.4, 0.95 * (1.0 - t / 3.0));
        }
        of.front(sink, x, y, z, -dx, -dy, -dz, (0.15 + 1.05 * open) * size, 0.34 * size * (1.0 - 0.6 * u), 0.7, 0.9 * (1.0 - smooth(u / 0.6)), time, seed);
        int n = Matter.count(shot == Shot.PETALS ? 22 : shot == Shot.CLOUD ? 11 : shot == Shot.FIRE ? 13 : 14, 6);
        for (int i = 0; i < n; i++) {
            double a = (i + 0.7 * rnd(seed, i)) * TURN / n;
            double spread = 0.35 + 0.65 * rnd(seed, i + 40);
            double back = 0.25 + 0.6 * rnd(seed, i + 80);
            double ox = (b[0] * Math.cos(a) + b[3] * Math.sin(a)) * spread - dx * back;
            double oy = (b[1] * Math.cos(a) + b[4] * Math.sin(a)) * spread - dy * back;
            double oz = (b[2] * Math.cos(a) + b[5] * Math.sin(a)) * spread - dz * back;
            double s = open * size * (0.75 + 0.5 * rnd(seed, i + 120));
            double px = x + ox * s;
            double py = y + oy * s;
            double pz = z + oz * s;
            int own = seed * 57 + i;
            switch (shot) {
                case FIRE -> FireMesh.puff(sink, px, py + 0.02 * t, pz, (0.20 + 0.16 * rnd(own, 1)) * size * (1.0 - 0.5 * u), ox, oy + 0.4, oz, 0.6, 0.6, 0.98 - 0.85 * u, 0.5, true,
                    0.95 * left, time, own);
                case CLOUD -> Clouds.cloud(SKY, sink, px, py + 0.02 * t, pz, (0.20 + 0.20 * open + 0.08 * rnd(own, 1)) * size, 0.85, 5.8, 0.8 * u * u, 0.92 * left, time, own);
                case DROPS, TIDE -> drop(sink, of, px, py + 0.10 * t - 0.016 * t * t, pz, ox * 0.2, oy * 0.2 + 0.10 - 0.032 * t, oz * 0.2, (0.09 + 0.08 * rnd(own, 1)) * size * left, 0.95);
                case STARS -> NIGHT.mote(sink, px, py, pz, (0.22 + 0.20 * rnd(own, 1)) * size, 5.4, left);
                default -> {
                    double w = a + t * 0.14;
                    double r = (0.25 + 1.0 * open * spread) * size;
                    petal(sink, x + (b[0] * Math.cos(w) + b[3] * Math.sin(w)) * r - dx * back * open * size, y + (b[1] * Math.cos(w) + b[4] * Math.sin(w)) * r - 0.006 * t * t,
                        z + (b[2] * Math.cos(w) + b[5] * Math.sin(w)) * r - dz * back * open * size, (0.14 + 0.06 * rnd(own, 1)) * size * left, w + t * 0.2, t * 0.25 + i, PETAL[i & 3]);
                }
            }
        }
        if (shot == Shot.TIDE) {
            // a second wave after the first, and its foam
            of.front(sink, x, y, z, -dx, -dy, -dz, (0.1 + 0.75 * hang(clamp((t - 2.5) / shot.bursts))) * size, 0.30 * size, 1.1, t < 2.5 ? 0.0 : 0.9 * (1.0 - smooth(u / 0.8)), time, seed + 3);
        } else if (shot == Shot.STARS) {
            NIGHT.flare(sink, x, y, z, 1.0 * size * (1.0 - 0.6 * u), 4.6, 0.9 * left);
            NIGHT.mote(sink, x, y, z, 1.25 * size * (1.0 - 0.5 * u), 6.4, left);
        } else if (shot == Shot.PETALS && t < 12.0) {
            // five great petals open like a blossom where it struck
            double o = Matter.ease(t / 5.0) * size;
            double gone = 1.0 - smooth((t - 7.0) / 5.0);
            for (int i = 0; i < 5; i++) {
                double a = i * TURN / 5.0 + 0.3;
                double cx = b[0] * Math.cos(a) + b[3] * Math.sin(a);
                double cy = b[1] * Math.cos(a) + b[4] * Math.sin(a);
                double cz = b[2] * Math.cos(a) + b[5] * Math.sin(a);
                double sx = b[3] * Math.cos(a) - b[0] * Math.sin(a);
                double sy = b[4] * Math.cos(a) - b[1] * Math.sin(a);
                double sz = b[5] * Math.cos(a) - b[2] * Math.sin(a);
                double lx = -dx * 0.12;
                double ly = -dy * 0.12;
                double lz = -dz * 0.12;
                int heart = BLOOM.light(3.4, 0.95 * gone);
                int rim = BLOOM.light(6.2, 0.95 * gone);
                for (int face = 0; face < 2; face++) {
                    double w = (face == 0 ? 0.20 : -0.20) * o;
                    FireMesh.quad(sink, x + lx, y + ly, z + lz, heart, x + cx * 0.46 * o + sx * w + lx, y + cy * 0.46 * o + sy * w + ly, z + cz * 0.46 * o + sz * w + lz, rim,
                        x + cx * 0.86 * o + lx * 2.0, y + cy * 0.86 * o + ly * 2.0, z + cz * 0.86 * o + lz * 2.0, rim, x + cx * 0.46 * o - sx * w + lx, y + cy * 0.46 * o - sy * w + ly,
                        z + cz * 0.46 * o - sz * w + lz, rim);
                }
            }
        } else if (shot == Shot.DROPS && body && t < 11.0) {
            jaws(sink, x, y, z, dx, dz, size, t);
        }
    }

    /** The shark's jaws: two rows of teeth that shut on what was struck, from above and beneath, and let go. */
    private static void jaws(FireMesh.Sink sink, double x, double y, double z, double dx, double dz, double size, double t) {
        double flat = Math.max(1.0E-4, Math.hypot(dx, dz));
        double fx = dx / flat;
        double fz = dz / flat;
        double shut = t < 3.0 ? smooth(t / 3.0) : 1.0;
        double alpha = 0.95 * (1.0 - smooth((t - 6.0) / 5.0));
        double gap = (0.85 * (1.0 - shut) + 0.10) * size;
        for (int row = -1; row <= 1; row += 2) {
            for (int i = 0; i < 9; i++) {
                double a = (i - 4) * 0.36;
                double c = Math.cos(a);
                double s = Math.sin(a);
                double ox = (-fx * c - fz * s) * 0.80 * size;
                double oz = (-fz * c + fx * s) * 0.80 * size;
                double long1 = (0.52 - 0.05 * Math.abs(i - 4)) * size;
                tooth(sink, x + ox, y + row * (gap + long1 * 0.9), z + oz, 0.0, -row * long1, 0.0, (fz * c - fx * s), 0.0, (-fx * c - fz * s), 0.13 * size, alpha);
            }
        }
    }
}

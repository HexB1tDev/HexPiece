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
package com.hexhaki.piece.lucci;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * What Heaven's Demise and the cutscenes' limbs share, as 3D geometry (FireMesh's quads), positions relative to the camera, ages in
 * ticks; pure, so the tests count what each draws: a jagged bolt, the shock where the one caught meets the ground, the star of a blow
 * and the trail of light behind a limb. The awakened leopard's other moves are lucci/FangArt's, the scene itself lucci/DemiseArt's.
 */
public final class AwakenedArt {
    private AwakenedArt() {
    }

    public static final int WHITE = 0xFFFFFF;
    public static final int RED = 0xFF2236;
    public static final int GOLD = 0xFFD43B;

    public static final double WALL_LIFE = 14.0;
    public static final double FLASH_LIFE = 8.0;

    static final double[] B = new double[6];

    static double clamp(double v) {
        return v < 0.0 ? 0.0 : v > 1.0 ? 1.0 : v;
    }

    static double ease(double u) {
        double t = clamp(u);
        return 1.0 - (1.0 - t) * (1.0 - t);
    }

    static double r(int seed, int i) {
        return FireMesh.rand(seed, i);
    }

    static int many(double n) {
        return (int) Math.max(1, Math.round(n * FireMesh.quality));
    }

    static final double[] BOLT_XYZ = new double[12];
    static final int[] BOLT_ARGB = new int[4];

    /**
     * A jagged bolt of lightning from A to B in {@code segments} pieces, each corner thrown off the line by up to {@code jitter} of a
     * piece's length: each piece two glowing blades crossed square to each other (so it has body from any side), {@code core} along
     * its middle fading to {@code edge} and clear at its sides, {@code radius} wide.
     */
    public static void crackle(FireMesh.Sink sink, double ax, double ay, double az, double bx, double by, double bz, int segments, double jitter,
                               double radius, int core, int edge, double alpha, int seed) {
        double dx = bx - ax;
        double dy = by - ay;
        double dz = bz - az;
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 1.0E-4 || alpha < 0.004) {
            return;
        }
        double[] b = new double[6];
        FireMesh.basis(dx / len, dy / len, dz / len, b);
        double px = ax;
        double py = ay;
        double pz = az;
        double piece = len / segments;
        int c = FireMesh.argb(alpha, core);
        int rim = FireMesh.argb(alpha * 0.4, edge);
        for (int i = 1; i <= segments; i++) {
            double t = i / (double) segments;
            double off = i == segments ? 0.0 : jitter * piece;
            double s1 = (r(seed, i * 2) - 0.5) * 2.0 * off;
            double s2 = (r(seed, i * 2 + 1) - 0.5) * 2.0 * off;
            double qx = ax + dx * t + b[0] * s1 + b[3] * s2;
            double qy = ay + dy * t + b[1] * s1 + b[4] * s2;
            double qz = az + dz * t + b[2] * s1 + b[5] * s2;
            double w0 = radius * (1.0 - 0.45 * (t - 1.0 / segments));
            double w1 = radius * (1.0 - 0.45 * t);
            for (int plane = 0; plane < 2; plane++) {
                double ox = b[plane * 3];
                double oy = b[plane * 3 + 1];
                double oz = b[plane * 3 + 2];
                for (int side = -1; side <= 1; side += 2) {
                    // the bright core line, then out to the coloured edge and clear
                    BOLT_XYZ[0] = px;
                    BOLT_XYZ[1] = py;
                    BOLT_XYZ[2] = pz;
                    BOLT_XYZ[3] = px + ox * w0 * side;
                    BOLT_XYZ[4] = py + oy * w0 * side;
                    BOLT_XYZ[5] = pz + oz * w0 * side;
                    BOLT_XYZ[6] = qx + ox * w1 * side;
                    BOLT_XYZ[7] = qy + oy * w1 * side;
                    BOLT_XYZ[8] = qz + oz * w1 * side;
                    BOLT_XYZ[9] = qx;
                    BOLT_XYZ[10] = qy;
                    BOLT_XYZ[11] = qz;
                    BOLT_ARGB[0] = c;
                    BOLT_ARGB[1] = rim;
                    BOLT_ARGB[2] = rim;
                    BOLT_ARGB[3] = c;
                    sink.quad(BOLT_XYZ, BOLT_ARGB);
                }
            }
            px = qx;
            py = qy;
            pz = qz;
        }
    }

    /** Where the one caught in Heaven's Demise meets the ground: a white sphere of shock, rings and debris. */
    public static void wall(FireMesh.Sink sink, double x, double y, double z, double age, int seed) {
        if (age < 0.0 || age > WALL_LIFE) {
            return;
        }
        double u = age / WALL_LIFE;
        double fade = 1.0 - u;
        double radius = 0.6 + 2.0 * ease(u * 1.4);
        FireMesh.shell(sink, x, y, z, radius, 0xEAF4FF, 0.12 * fade, 0.75 * fade);
        FireMesh.shell(sink, x, y, z, radius * 0.7, WHITE, 0.08 * fade, 0.5 * fade);
        FireMesh.ring(sink, x, y, z, 0, 1, 0, radius * 1.1, 0.25, 0.2, WHITE, 0.6 * fade);
        int n = many(8);
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2.0 * r(seed, i + 400);
            double e = r(seed, i + 410) * 1.2 - 0.2;
            double out = 0.5 + 2.4 * ease(u * 1.2) * (0.6 + 0.6 * r(seed, i + 420));
            FireMesh.shard(sink, x + Math.cos(a) * Math.cos(e) * out, y + Math.sin(e) * out - 1.5 * u * u, z + Math.sin(a) * Math.cos(e) * out,
                0.12 + 0.12 * r(seed, i + 430), age * 0.4, seed + i, 0x9A9590, fade);
        }
    }

    /**
     * A blow of Heaven's Demise landing at ({@code x}, ...) (the body struck): a red star of flame with a yellow heart; the blows from
     * every side ({@code size} over 1.5) a red cross and a dark smudge of the body that threw it.
     */
    public static void flash(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double size, double age, int seed) {
        if (age < 0.0 || age > FLASH_LIFE) {
            return;
        }
        LeopardInk.star(sink, x, y, z, 0.8 * size, 12, LeopardInk.RED, LeopardInk.CRIMSON, LeopardInk.YELLOW, age, FLASH_LIFE, seed);
        if (size > 1.5) {
            LeopardInk.cross(sink, x + (r(seed, 1) - 0.5) * 0.6, y + 0.4, z + (r(seed, 2) - 0.5) * 0.6, 0.5, age, seed);
            LeopardInk.smudge(sink, x - dx * 1.2, y, z - dz * 1.2, -dz, 0.0, dx, 1.6, age, FLASH_LIFE, seed + 3);
        }
        LeopardInk.splatter(sink, x, y, z, 6, 0.1, 1.2, age, FLASH_LIFE, seed + 5);
    }

    /**
     * A trail of light behind a limb ({@code pts}: the newest point first, {@code count} of them, camera-relative xyz): a ribbon
     * {@code width} wide at its head thinning to nothing at its tail, white along its middle and {@code edge} at its sides, turned to the
     * eye, with a second one square to it so it has body from any side.
     */
    public static void trail(FireMesh.Sink sink, double[] pts, int count, double width, int edge, double alpha) {
        if (count < 2 || alpha < 0.004) {
            return;
        }
        double[] xyz = new double[12];
        int[] argb = new int[4];
        for (int i = 0; i + 1 < count; i++) {
            int a = i * 3;
            int b = a + 3;
            double dx = pts[b] - pts[a];
            double dy = pts[b + 1] - pts[a + 1];
            double dz = pts[b + 2] - pts[a + 2];
            double dl = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (dl < 1.0E-4) {
                continue;
            }
            // to the eye: square to the segment and to the line of sight
            double vx = pts[a];
            double vy = pts[a + 1];
            double vz = pts[a + 2];
            double sx = dy * vz - dz * vy;
            double sy = dz * vx - dx * vz;
            double sz = dx * vy - dy * vx;
            double sl = Math.sqrt(sx * sx + sy * sy + sz * sz);
            if (sl < 1.0E-6) {
                continue;
            }
            sx /= sl;
            sy /= sl;
            sz /= sl;
            double ux = (dy * sz - dz * sy) / dl;
            double uy = (dz * sx - dx * sz) / dl;
            double uz = (dx * sy - dy * sx) / dl;
            double t0 = i / (double) (count - 1);
            double t1 = (i + 1) / (double) (count - 1);
            double w0 = width * (1.0 - t0);
            double w1 = width * (1.0 - t1);
            int c0 = FireMesh.argb(alpha * (1.0 - t0), FireMesh.mix(WHITE, edge, t0));
            int c1 = FireMesh.argb(alpha * (1.0 - t1), FireMesh.mix(WHITE, edge, t1));
            for (int pass = 0; pass < 2; pass++) {
                double px = pass == 0 ? sx : ux * 0.6;
                double py = pass == 0 ? sy : uy * 0.6;
                double pz = pass == 0 ? sz : uz * 0.6;
                for (int side = -1; side <= 1; side += 2) {
                    xyz[0] = pts[a];
                    xyz[1] = pts[a + 1];
                    xyz[2] = pts[a + 2];
                    xyz[3] = pts[a] + px * w0 * side;
                    xyz[4] = pts[a + 1] + py * w0 * side;
                    xyz[5] = pts[a + 2] + pz * w0 * side;
                    xyz[6] = pts[b] + px * w1 * side;
                    xyz[7] = pts[b + 1] + py * w1 * side;
                    xyz[8] = pts[b + 2] + pz * w1 * side;
                    xyz[9] = pts[b];
                    xyz[10] = pts[b + 1];
                    xyz[11] = pts[b + 2];
                    argb[0] = c0;
                    argb[1] = FireMesh.argb(0.0, edge);
                    argb[2] = FireMesh.argb(0.0, edge);
                    argb[3] = c1;
                    sink.quad(xyz, argb);
                }
            }
        }
    }
}

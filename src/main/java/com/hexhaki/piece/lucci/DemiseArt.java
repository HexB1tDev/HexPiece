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

import com.hexhaki.piece.dragon.DragonModel;
import com.hexhaki.piece.dragon.DragonPose;
import com.hexhaki.piece.dragon.FireMesh;

/**
 * Heaven's Demise's effects, drawn on HexB1tDev's scene (lucci/DemiseScene) in the colours of its palette (Demise.png: cream, gold,
 * orange, lilac, rose, cyan, red-orange): the uppercut's yellow cloud, the Sky Walk's steps on the air and its white strike streaks
 * crossing the foe, the beam fired down (a thick spinning column of white and rainbow light in a
 * lilac sheath, a white vortex wound round it, red cracks running down it), its shocks on the ground, the whiteout as it strikes and the
 * last blast (a white dome, a violet column, flame splashed round it, red cracks in the ground, a confetti of sparks). Positions are
 * camera-relative (the eye at the origin), as FireMesh draws.
 */
public final class DemiseArt {
    public static final int CREAM = 0xFFFCEC;
    public static final int GOLD = 0xFFCF43;
    public static final int ORANGE = 0xFF673B;
    public static final int LILAC = 0xAD83FF;
    public static final int ROSE = 0xE84254;
    public static final int CYAN = 0x69EAFF;
    public static final int EMBER = 0xF14F3D;
    public static final int WHITE = 0xFFFFFF;
    public static final int SUN = 0xFFF6B8;
    public static final int YELLOW = 0xFFE24A;
    public static final int PINK = 0xF6A8E8;
    public static final int VIOLET = 0x7B52F0;
    public static final int INDIGO = 0x2A1478;
    public static final int RED = 0xFF2A3D;
    public static final int DEEP_RED = 0xA8081E;
    /** The beam's stripes, round the column in turn (the rainbow in it). */
    static final int[] RAINBOW = {0xFFD21F, 0xFF5FA8, 0x46DCFF, 0xFF8A2A, 0x9A6BFF, 0xFFE24A, 0x52F0B4, 0xFF4F6E, 0x6FA8FF, 0xFFB13B,
        0xC77BEF, 0x7FE6FF};
    /** The vortex's bands: white, a few touched with the rainbow. */
    static final int[] SWIRL = {WHITE, WHITE, 0xFFF2B0, WHITE, 0xE8D8FF, WHITE, 0xC8F6FF, WHITE, 0xFFD6EE};

    /** The blast's white smoke: a soft lilac shade, white body and light. */
    static final int[] CLOUD = {0xC9C2EE, 0xF4F1FF, WHITE, WHITE};

    public static final double LAUNCH_LIFE = 16.0;
    public static final double HIT_LIFE = 9.0;
    public static final double STEP_LIFE = 10.0;
    public static final double IMPACT_LIFE = 40.0;
    public static final double FINALE_LIFE = 72.0;
    /** The beam's radius at the scene's scale 1 (blocks), where it is full: the column as thick as HexB1tDev marked it. */
    public static final double BEAM = 3.3;
    /** The beam's spin over the scene's own turn (radians a tick). */
    public static final double BEAM_SPIN = 0.45;
    /** How far in front of the fists the beam starts (blocks), and how much of its radius it has there. */
    public static final double BEAM_GAP = 1.3;
    static final double BEAM_NECK = 0.3;
    /** How much of its length the beam takes to swell from its neck to its full width. */
    static final double BEAM_SWELL = 0.3;

    /** The beam's radius {@code s} of the way down it (0 its start, 1 the ground), of its full radius: narrow at its start, swelling out. */
    public static double profile(double s) {
        return BEAM_NECK + (1.0 - BEAM_NECK) * ease(s / BEAM_SWELL);
    }

    private static final double[] B = new double[6];
    private static final double[] XYZ = new double[12];
    private static final int[] ARGB = new int[4];

    private DemiseArt() {
    }

    static double r(int seed, int i) {
        return FireMesh.rand(seed, i);
    }

    static double clamp(double v) {
        return v < 0.0 ? 0.0 : v > 1.0 ? 1.0 : v;
    }

    static double ease(double u) {
        double t = clamp(u);
        return 1.0 - (1.0 - t) * (1.0 - t);
    }

    static int many(double n) {
        return Math.max(1, (int) Math.round(n * FireMesh.quality));
    }

    // ------------------------------------------------------------------------------------------------------ lines of light

    /**
     * A line of light from A to B bowed {@code bow} of its length along ({@code ux}, {@code uy}, {@code uz}) at its middle: {@code width}
     * across, pointed at both ends, {@code core} along its middle fading to {@code edge} and to nothing at its sides; turned to the eye.
     */
    public static void line(FireMesh.Sink sink, double ax, double ay, double az, double bx, double by, double bz, double ux, double uy, double uz,
                            double bow, double width, int core, int edge, double alpha) {
        double dx = bx - ax;
        double dy = by - ay;
        double dz = bz - az;
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 1.0E-3 || alpha < 0.004 || width < 1.0E-3) {
            return;
        }
        int n = Math.max(4, Math.min(16, (int) (len * 2.0)));
        double px = ax;
        double py = ay;
        double pz = az;
        double pw = 0.0;
        for (int i = 1; i <= n; i++) {
            double t = i / (double) n;
            double lift = bow * len * 4.0 * t * (1.0 - t);
            double qx = ax + dx * t + ux * lift;
            double qy = ay + dy * t + uy * lift;
            double qz = az + dz * t + uz * lift;
            double qw = width * 0.5 * Math.sin(Math.PI * t);
            strip(sink, px, py, pz, pw, qx, qy, qz, qw, core, edge, alpha);
            px = qx;
            py = qy;
            pz = qz;
            pw = qw;
        }
    }

    /** One piece of a line of light from P ({@code pw} half wide) to Q ({@code qw}): its middle bright, its sides clear. */
    static void strip(FireMesh.Sink sink, double px, double py, double pz, double pw, double qx, double qy, double qz, double qw, int core, int edge,
                      double alpha) {
        double dx = qx - px;
        double dy = qy - py;
        double dz = qz - pz;
        double mx = (px + qx) * 0.5;
        double my = (py + qy) * 0.5;
        double mz = (pz + qz) * 0.5;
        double sx = dy * mz - dz * my;
        double sy = dz * mx - dx * mz;
        double sz = dx * my - dy * mx;
        double sl = Math.sqrt(sx * sx + sy * sy + sz * sz);
        if (sl < 1.0E-9) {
            return;
        }
        sx /= sl;
        sy /= sl;
        sz /= sl;
        int c = FireMesh.argb(alpha, core);
        int e = FireMesh.argb(alpha * 0.55, edge);
        int clear = FireMesh.argb(0.0, edge);
        for (int side = -1; side <= 1; side += 2) {
            // the middle to half way out in the core's colour, then out to the edge, clear
            quad(sink, px, py, pz, c, px + sx * pw * 0.45 * side, py + sy * pw * 0.45 * side, pz + sz * pw * 0.45 * side, e,
                qx + sx * qw * 0.45 * side, qy + sy * qw * 0.45 * side, qz + sz * qw * 0.45 * side, e, qx, qy, qz, c);
            quad(sink, px + sx * pw * 0.45 * side, py + sy * pw * 0.45 * side, pz + sz * pw * 0.45 * side, e, px + sx * pw * side,
                py + sy * pw * side, pz + sz * pw * side, clear, qx + sx * qw * side, qy + sy * qw * side, qz + sz * qw * side, clear,
                qx + sx * qw * 0.45 * side, qy + sy * qw * 0.45 * side, qz + sz * qw * 0.45 * side, e);
        }
    }

    static void quad(FireMesh.Sink sink, double ax, double ay, double az, int ca, double bx, double by, double bz, int cb, double cx, double cy,
                     double cz, int cc, double dx, double dy, double dz, int cd) {
        XYZ[0] = ax;
        XYZ[1] = ay;
        XYZ[2] = az;
        XYZ[3] = bx;
        XYZ[4] = by;
        XYZ[5] = bz;
        XYZ[6] = cx;
        XYZ[7] = cy;
        XYZ[8] = cz;
        XYZ[9] = dx;
        XYZ[10] = dy;
        XYZ[11] = dz;
        ARGB[0] = ca;
        ARGB[1] = cb;
        ARGB[2] = cc;
        ARGB[3] = cd;
        sink.quad(XYZ, ARGB);
    }

    /**
     * A flare of light at ({@code x}, ...): a long thin line across the view ({@code length} each way) and a shorter one standing, white
     * at the heart and {@code rgb} along them (the reference's red flare lines crossing the beam).
     */
    public static void flare(FireMesh.Sink sink, double x, double y, double z, double length, int rgb, double alpha) {
        double l = Math.sqrt(x * x + y * y + z * z);
        if (l < 0.5 || alpha < 0.004) {
            return;
        }
        // across the view, level: square to the sight line and to the up
        double sx = -z / l;
        double sz = x / l;
        double s = Math.sqrt(sx * sx + sz * sz);
        if (s < 1.0E-6) {
            sx = 1.0;
            sz = 0.0;
            s = 1.0;
        }
        sx /= s;
        sz /= s;
        line(sink, x - sx * length, y, z - sz * length, x + sx * length, y, z + sz * length, 0, 1, 0, 0.0, length * 0.05, WHITE, rgb, alpha);
        line(sink, x, y - length * 0.45, z, x, y + length * 0.45, z, 1, 0, 0, 0.0, length * 0.04, WHITE, rgb, alpha * 0.9);
        FireMesh.shell(sink, x, y, z, length * 0.12, WHITE, 0.7 * alpha, 0.0);
    }

    // ------------------------------------------------------------------------------------------------------ the climb

    /** The uppercut throwing the foe up at ({@code x}, ...): a yellow cloud bursting round it, red crosses and a white flash. */
    public static void launch(FireMesh.Sink sink, double x, double y, double z, double age, int seed) {
        if (age < 0.0 || age > LAUNCH_LIFE) {
            return;
        }
        double u = age / LAUNCH_LIFE;
        double grow = ease(age / 5.0);
        double shrink = u < 0.5 ? 1.0 : 1.0 - (u - 0.5) / 0.5;
        int n = many(11);
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2.0 * (i + r(seed, i)) / n;
            double e = (r(seed, i + 10) - 0.5) * 2.2;
            double out = (0.35 + 0.95 * grow) * (0.6 + 0.4 * r(seed, i + 20));
            double px = x + Math.cos(a) * Math.cos(e) * out;
            double py = y + Math.sin(e) * out + 0.6 * u;
            double pz = z + Math.sin(a) * Math.cos(e) * out;
            double size = (0.55 + 0.35 * r(seed, i + 30)) * (0.5 + 0.5 * grow) * shrink;
            LeopardInk.lobe(sink, px, py, pz, size, 0.97, seed * 29 + i, LeopardInk.AMBER, GOLD, YELLOW, SUN);
        }
        if (age < 10.0) {
            int c = many(3);
            for (int i = 0; i < c; i++) {
                double a = Math.PI * 2.0 * r(seed, i + 40);
                double out = 0.6 + 0.6 * r(seed, i + 50);
                LeopardInk.cross(sink, x + Math.cos(a) * out, y + (r(seed, i + 60) - 0.4) * 1.2, z + Math.sin(a) * out, 0.35 + 0.2 * r(seed, i + 70),
                    1.0 - age / 10.0, seed + i);
            }
        }
        if (age < 3.0) {
            FireMesh.shell(sink, x, y, z, 0.5 + 0.35 * age, WHITE, 0.9 * (1.0 - age / 3.0), 0.0);
        }
        for (int i = 0; i < many(6); i++) {
            double a = Math.PI * 2.0 * r(seed, i + 80);
            FireMesh.streak(sink, x + Math.cos(a) * 0.5, y - 0.5 + 3.5 * ease(age / 9.0), z + Math.sin(a) * 0.5, 0, 1, 0, 1.6, 0.06,
                i % 2 == 0 ? WHITE : GOLD, 0.9 * (1.0 - u));
        }
    }

    /** A step on the air at ({@code x}, ...) as the Sky Walk turns: a dark violet ring of pressure with orange crescents swung round it. */
    public static void step(FireMesh.Sink sink, double x, double y, double z, double age, int seed) {
        if (age < 0.0 || age > STEP_LIFE) {
            return;
        }
        double u = age / STEP_LIFE;
        double fade = 1.0 - u;
        double rad = 0.5 + 1.3 * ease(u * 1.4);
        double ax = Math.cos(Math.PI * 2.0 * r(seed, 1)) * 0.5;
        double az = Math.sin(Math.PI * 2.0 * r(seed, 1)) * 0.5;
        FireMesh.ring(sink, x, y, z, ax, 1, az, rad, 0.42, -0.1, INDIGO, 0.5 * fade);
        FireMesh.ring(sink, x, y, z, ax, 1, az, rad * 0.92, 0.1, -0.06, LILAC, 0.55 * fade);
        double start = Math.PI * 2.0 * r(seed, 2);
        FireMesh.arc(sink, x, y, z, ax, 1, az, rad * 1.1, 0.32, start, 2.3, 0.3, ORANGE, 0.95 * fade);
        FireMesh.arc(sink, x, y, z, ax, 1, az, rad * 1.18, 0.14, start + 0.4, 1.9, 0.35, GOLD, 0.9 * fade);
        FireMesh.arc(sink, x, y, z, -ax, 1, -az, rad * 0.8, 0.22, start + Math.PI, 1.8, 0.25, EMBER, 0.8 * fade);
    }

    /**
     * A blow of the Sky Walk on the foe at ({@code x}, ...), struck along ({@code fx}, ...) (unit): a white star flaring across it, a small
     * red cross, white swooshes swung round it and gold sparks.
     */
    public static void hit(FireMesh.Sink sink, double x, double y, double z, double fx, double fy, double fz, double age, int seed) {
        if (age < 0.0 || age > HIT_LIFE) {
            return;
        }
        double u = age / HIT_LIFE;
        double fade = 1.0 - u * u;
        if (age < 5.0) {
            flare(sink, x, y, z, 2.2 * (1.0 - age / 8.0), WHITE, 1.0 - age / 5.0);
            LeopardInk.cross(sink, x, y, z, 0.42, 1.0 - age / 5.0, seed);
        }
        FireMesh.basis(fx, fy, fz, B);
        for (int k = 0; k < 2; k++) {
            double t = Math.PI * 2.0 * r(seed, k + 1);
            double ax = B[0] * Math.cos(t) + B[3] * Math.sin(t) + fx * 0.3;
            double ay = B[1] * Math.cos(t) + B[4] * Math.sin(t) + fy * 0.3;
            double az = B[2] * Math.cos(t) + B[5] * Math.sin(t) + fz * 0.3;
            double start = Math.PI * 2.0 * r(seed, k + 3);
            FireMesh.arc(sink, x, y, z, ax, ay, az, 1.0 + 0.6 * ease(u * 1.5) + 0.25 * k, 0.2, start, 2.6 + 0.8 * ease(age / 3.0), 0.25,
                k == 0 ? WHITE : GOLD, 0.95 * fade);
        }
        int n = many(8);
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2.0 * r(seed, i + 10);
            double e = (r(seed, i + 20) - 0.5) * 2.0;
            double out = (0.4 + 1.6 * ease(u * 1.8)) * (0.6 + 0.4 * r(seed, i + 30));
            double vx = Math.cos(a) * Math.cos(e);
            double vy = Math.sin(e);
            double vz = Math.sin(a) * Math.cos(e);
            FireMesh.streak(sink, x + vx * out, y + vy * out, z + vz * out, vx, vy, vz, 0.35, 0.05, i % 3 == 0 ? WHITE : GOLD, fade);
        }
    }

    /**
     * One of the scene's strike streaks from A to B, {@code width} across ({@code ux}, ... its bow's side): a line of white light with a gold
     * body and an orange glow, swung a little as a swoosh, a thin white needle along it and a few sparks shed from it.
     */
    public static void streak(FireMesh.Sink sink, double ax, double ay, double az, double bx, double by, double bz, double ux, double uy, double uz,
                              double width, double alpha, int seed) {
        if (alpha < 0.004 || width < 0.01) {
            return;
        }
        line(sink, ax, ay, az, bx, by, bz, ux, uy, uz, 0.1, width * 5.0, GOLD, ORANGE, 0.5 * alpha);
        line(sink, ax, ay, az, bx, by, bz, ux, uy, uz, 0.1, width * 2.4, WHITE, GOLD, alpha);
        line(sink, ax, ay, az, bx, by, bz, ux, uy, uz, 0.1, width * 0.8, WHITE, WHITE, alpha);
        double dx = bx - ax;
        double dy = by - ay;
        double dz = bz - az;
        int n = many(4);
        for (int i = 0; i < n; i++) {
            double t = 0.2 + 0.6 * r(seed, i);
            double lift = 0.1 * 4.0 * t * (1.0 - t) * Math.sqrt(dx * dx + dy * dy + dz * dz);
            FireMesh.streak(sink, ax + dx * t + ux * lift, ay + dy * t + uy * lift, az + dz * t + uz * lift, dx, dy, dz, 0.4, 0.05,
                i % 2 == 0 ? WHITE : GOLD, 0.8 * alpha);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the beam

    /**
     * The beam fired from the top of the sky ({@code tx}, ...) down to the ground ({@code gx}, ...), {@code radius} round: a white-hot
     * core; stripes of white and rainbow light standing round it, turning with {@code spin} (radians); a lilac sheath; a white vortex wound
     * round the outside and pouring down it (the spinning tornado of a sword's sweep, stood on end); red cracks running down it; light
     * falling down it; a flare where it meets the ground and sparks of colour dancing out from its foot ({@code time} in ticks).
     */
    public static void beam(FireMesh.Sink sink, double tx, double ty, double tz, double gx, double gy, double gz, double radius, double spin,
                            double alpha, double time, int seed) {
        double dx = gx - tx;
        double dy = gy - ty;
        double dz = gz - tz;
        double h = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (h < 0.1 || radius < 0.02 || alpha < 0.004) {
            return;
        }
        double ax = dx / h;
        double ay = dy / h;
        double az = dz / h;
        double[] b = new double[6];
        FireMesh.basis(ax, ay, az, b);
        // a thin lilac glow round it and the white-hot core, in pieces along its swell
        double[] cuts = {0.0, 0.05, 0.11, 0.18, 0.3, 1.0};
        for (int k = 0; k + 1 < cuts.length; k++) {
            double s0 = cuts[k];
            double s1 = cuts[k + 1];
            double p0 = profile(s0);
            double p1 = profile(s1);
            FireMesh.tube(sink, tx + dx * s0, ty + dy * s0, tz + dz * s0, tx + dx * s1, ty + dy * s1, tz + dz * s1, radius * 1.1 * p0,
                radius * 1.1 * p1, LILAC, PINK, LILAC, 0.3, 0.14 * alpha, 0.04, time, seed + k * 3);
            FireMesh.tube(sink, tx + dx * s0, ty + dy * s0, tz + dz * s0, tx + dx * s1, ty + dy * s1, tz + dz * s1, radius * 0.58 * p0,
                radius * 0.58 * p1, WHITE, WHITE, CREAM, 0.2, alpha, 0.03, time, seed + 1 + k * 3);
        }
        // the stripes: curtains of white and rainbow light standing round the core, turning
        int stripes = many(RAINBOW.length);
        int seg = Math.max(6, Math.min(14, (int) (h / 2.0)));
        for (int i = 0; i < stripes; i++) {
            double a0 = Math.PI * 2.0 * (i + 0.3 * r(seed, i)) / stripes + spin;
            double rad = radius * (i % 2 == 0 ? 0.64 : 0.8);
            double w = radius * (0.05 + 0.06 * r(seed, i + 20));
            double twist = 0.04 * (i % 3 - 1);
            double flicker = 0.85 + 0.15 * Math.sin(time * 0.9 + i * 1.7);
            int c = FireMesh.argb(alpha * flicker, RAINBOW[i % RAINBOW.length]);
            for (int k = 0; k < seg; k++) {
                double s0 = (k / (double) seg) * (k / (double) seg);
                double s1 = ((k + 1) / (double) seg) * ((k + 1) / (double) seg);
                double f0 = profile(s0);
                double f1 = profile(s1);
                double p0 = a0 + twist * s0 * h;
                double p1 = a0 + twist * s1 * h;
                double ox0 = b[0] * Math.cos(p0) + b[3] * Math.sin(p0);
                double oy0 = b[1] * Math.cos(p0) + b[4] * Math.sin(p0);
                double oz0 = b[2] * Math.cos(p0) + b[5] * Math.sin(p0);
                double wx0 = -b[0] * Math.sin(p0) + b[3] * Math.cos(p0);
                double wy0 = -b[1] * Math.sin(p0) + b[4] * Math.cos(p0);
                double wz0 = -b[2] * Math.sin(p0) + b[5] * Math.cos(p0);
                double ox1 = b[0] * Math.cos(p1) + b[3] * Math.sin(p1);
                double oy1 = b[1] * Math.cos(p1) + b[4] * Math.sin(p1);
                double oz1 = b[2] * Math.cos(p1) + b[5] * Math.sin(p1);
                double wx1 = -b[0] * Math.sin(p1) + b[3] * Math.cos(p1);
                double wy1 = -b[1] * Math.sin(p1) + b[4] * Math.cos(p1);
                double wz1 = -b[2] * Math.sin(p1) + b[5] * Math.cos(p1);
                double cx0 = tx + dx * s0 + ox0 * rad * f0;
                double cy0 = ty + dy * s0 + oy0 * rad * f0;
                double cz0 = tz + dz * s0 + oz0 * rad * f0;
                double cx1 = tx + dx * s1 + ox1 * rad * f1;
                double cy1 = ty + dy * s1 + oy1 * rad * f1;
                double cz1 = tz + dz * s1 + oz1 * rad * f1;
                double w0 = w * f0;
                double w1 = w * f1;
                quad(sink, cx0 - wx0 * w0, cy0 - wy0 * w0, cz0 - wz0 * w0, c, cx0 + wx0 * w0, cy0 + wy0 * w0, cz0 + wz0 * w0, c,
                    cx1 + wx1 * w1, cy1 + wy1 * w1, cz1 + wz1 * w1, c, cx1 - wx1 * w1, cy1 - wy1 * w1, cz1 - wz1 * w1, c);
            }
        }
        // the dark violet lines between the stripes, thin
        for (int i = 0; i < 3; i++) {
            double a = spin * 1.3 + Math.PI * 2.0 * i / 3.0 + 0.5;
            double ox = (b[0] * Math.cos(a) + b[3] * Math.sin(a)) * radius * 0.62;
            double oy = (b[1] * Math.cos(a) + b[4] * Math.sin(a)) * radius * 0.62;
            double oz = (b[2] * Math.cos(a) + b[5] * Math.sin(a)) * radius * 0.62;
            double from = BEAM_SWELL;
            line(sink, tx + dx * from + ox, ty + dy * from + oy, tz + dz * from + oz, gx + ox, gy + oy, gz + oz, 0, 0, 0, 0.0, radius * 0.06, INDIGO,
                VIOLET, 0.8 * alpha);
        }
        // the tornado: bands of white wind wound round it, turning fast and pouring down it, a few touched with the rainbow
        int bands = many(Math.max(4.0, h / 1.1));
        for (int i = 0; i < bands; i++) {
            double along = ((i + r(seed, i + 40)) / bands + time * 0.06) % 1.0;
            double turn = time * 1.2 + Math.PI * 2.0 * r(seed, i + 50);
            double out = radius * (0.95 + 0.4 * r(seed, i + 60)) * profile(along);
            vortex(sink, tx, ty, tz, dx, dy, dz, b, along, out, radius * (0.3 + 0.2 * r(seed, i + 65)) * profile(along), turn, 3.4 + 1.2 * r(seed,
                i + 66),
                SWIRL[i % SWIRL.length], 0.95 * alpha * Math.min(1.0, 3.0 * Math.sin(Math.PI * along)));
        }
        // thin bright lines of wind round the outside, faster
        int winds = many(Math.max(2.0, h / 4.0));
        for (int i = 0; i < winds; i++) {
            double along = ((i + r(seed, i + 300)) / winds + time * 0.09) % 1.0;
            vortex(sink, tx, ty, tz, dx, dy, dz, b, along, radius * (1.3 + 0.25 * r(seed, i + 310)) * profile(along), radius * 0.05, time * 1.6
                + 6.0 * r(seed, i + 320), 2.6, WHITE, 0.9 * alpha * Math.sin(Math.PI * along));
        }
        // the red cracks running down it, new every few ticks
        int beat = (int) (time / 3.0);
        for (int i = 0; i < 2; i++) {
            double a = Math.PI * 2.0 * r(seed, i + 70 + beat * 13);
            double ox = (b[0] * Math.cos(a) + b[3] * Math.sin(a)) * radius * 1.02;
            double oy = (b[1] * Math.cos(a) + b[4] * Math.sin(a)) * radius * 1.02;
            double oz = (b[2] * Math.cos(a) + b[5] * Math.sin(a)) * radius * 1.02;
            double from = BEAM_SWELL + 0.3 * r(seed, i + 80 + beat * 13);
            double to = Math.min(1.0, from + 0.25 + 0.35 * r(seed, i + 90 + beat * 13));
            AwakenedArt.crackle(sink, tx + dx * from + ox, ty + dy * from + oy, tz + dz * from + oz, tx + dx * to + ox, ty + dy * to + oy,
                tz + dz * to + oz, 9, 0.35, 0.08, RED, DEEP_RED, 0.9 * alpha, seed * 31 + i + beat * 71);
        }
        // light falling down it
        int fall = many(12);
        for (int i = 0; i < fall; i++) {
            double a = Math.PI * 2.0 * r(seed, i + 100);
            double s = (r(seed, i + 120) + time * 0.18) % 1.0;
            double rad = radius * (0.4 + 0.6 * r(seed, i + 110)) * profile(s);
            double ox = (b[0] * Math.cos(a) + b[3] * Math.sin(a)) * rad;
            double oy = (b[1] * Math.cos(a) + b[4] * Math.sin(a)) * rad;
            double oz = (b[2] * Math.cos(a) + b[5] * Math.sin(a)) * rad;
            FireMesh.streak(sink, tx + dx * s + ox, ty + dy * s + oy, tz + dz * s + oz, ax, ay, az, 3.0 + 2.0 * r(seed, i + 130), 0.08,
                RAINBOW[i % RAINBOW.length], 0.9 * alpha);
        }
        // its foot: a white flare, a ring of light and sparks of colour dancing out
        FireMesh.shell(sink, gx, gy + 0.3, gz, radius * 0.7, WHITE, 0.6 * alpha, 0.05 * alpha);
        FireMesh.ring(sink, gx, gy + 0.08, gz, 0, 1, 0, radius * 1.6, radius * 0.5, 0.15, WHITE, 0.85 * alpha);
        FireMesh.ring(sink, gx, gy + 0.06, gz, 0, 1, 0, radius * 2.2, radius * 0.3, 0.1, LILAC, 0.5 * alpha);
        int sparks = many(16);
        int[] colours = {LILAC, YELLOW, CYAN, WHITE, PINK, VIOLET};
        for (int i = 0; i < sparks; i++) {
            double p = (r(seed, i + 140) + time * (0.035 + 0.02 * r(seed, i + 150))) % 1.0;
            double a = Math.PI * 2.0 * r(seed, i + 160) + Math.floor(r(seed, i + 140) + time * 0.04) * 2.3;
            double out = radius * (1.0 + 1.4 * p);
            double up = 0.15 + 1.4 * Math.sin(Math.PI * p) * (0.4 + 0.6 * r(seed, i + 170));
            LeopardInk.blob(sink, gx + Math.cos(a) * out, gy + up, gz + Math.sin(a) * out, 0.12 + 0.12 * r(seed, i + 180), 4,
                colours[i % colours.length], 0.95 * alpha * (1.0 - p), seed + i);
        }
    }

    /**
     * One band of the beam's vortex {@code along} (0 the top, 1 the ground) of the way down ({@code dx}, ...) from ({@code tx}, ...),
     * wound {@code sweep} radians round the axis ({@code b}: its basis) from {@code turn}, {@code radius} out and {@code width} tall,
     * climbing a little as it goes round, its ends thinning to nothing.
     */
    static void vortex(FireMesh.Sink sink, double tx, double ty, double tz, double dx, double dy, double dz, double[] b, double along, double radius,
                       double width, double turn, double sweep, int rgb, double alpha) {
        if (alpha < 0.004) {
            return;
        }
        double h = Math.sqrt(dx * dx + dy * dy + dz * dz);
        double ux = dx / h;
        double uy = dy / h;
        double uz = dz / h;
        int n = 14;
        double pitch = radius * 0.9;
        double[] prev = null;
        for (int k = 0; k <= n; k++) {
            double t = k / (double) n;
            double a = turn + sweep * t;
            double s = along * h - pitch * t;
            double ox = b[0] * Math.cos(a) + b[3] * Math.sin(a);
            double oy = b[1] * Math.cos(a) + b[4] * Math.sin(a);
            double oz = b[2] * Math.cos(a) + b[5] * Math.sin(a);
            double w = width * Math.sin(Math.PI * t) * 0.5;
            double cx = tx + ux * s + ox * radius;
            double cy = ty + uy * s + oy * radius;
            double cz = tz + uz * s + oz * radius;
            double[] now = {cx - ux * w, cy - uy * w, cz - uz * w, cx + ux * w, cy + uy * w, cz + uz * w};
            if (prev != null) {
                double fade = Math.sin(Math.PI * (t - 0.5 / n));
                int c = FireMesh.argb(alpha * fade, rgb);
                int e = FireMesh.argb(alpha * fade * 0.2, rgb);
                quad(sink, prev[0], prev[1], prev[2], e, prev[3], prev[4], prev[5], c, now[3], now[4], now[5], c, now[0], now[1], now[2], e);
            }
            prev = now;
        }
    }

    /**
     * One of the beam's shocks on the ground at ({@code x}, ...): a ring of white light {@code radius} round and {@code height} tall
     * running out over the ground, a lilac one inside it, a pale glow on the ground and sparks of colour thrown up off it.
     */
    public static void shock(FireMesh.Sink sink, double x, double y, double z, double radius, double height, double alpha, int seed) {
        if (alpha < 0.004 || radius < 0.05) {
            return;
        }
        FireMesh.ring(sink, x, y + 0.05, z, 0, 1, 0, radius, 0.3 + 0.12 * radius, 0.25 + height, WHITE, 0.9 * alpha);
        FireMesh.ring(sink, x, y + 0.04, z, 0, 1, 0, radius * 0.86, 0.18 + 0.08 * radius, 0.1 + height * 0.5, LILAC, 0.7 * alpha);
        FireMesh.ring(sink, x, y + 0.02, z, 0, 1, 0, radius * 0.5, radius, 0.0, CREAM, 0.18 * alpha);
        int n = many(10);
        int[] colours = {LILAC, YELLOW, CYAN, WHITE, PINK};
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2.0 * (i + r(seed, i)) / n;
            double up = (0.2 + 0.7 * r(seed, i + 10)) * (0.4 + height * 3.0);
            LeopardInk.blob(sink, x + Math.cos(a) * radius, y + up, z + Math.sin(a) * radius, 0.1 + 0.1 * r(seed, i + 20), 4,
                colours[i % colours.length], alpha, seed + i);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the ground struck

    /**
     * The beam driving the foe into the ground at ({@code x}, ...): a whiteout washing over everything near ({@code eye}: how far the eye
     * is, so the flash reaches it), a ring of white light thrown out over the ground, white smoke rolling out round its foot and sparks of
     * colour.
     */
    public static void impact(FireMesh.Sink sink, double x, double y, double z, double age, int seed) {
        if (age < 0.0 || age > IMPACT_LIFE) {
            return;
        }
        double u = age / IMPACT_LIFE;
        double eye = Math.sqrt(x * x + y * y + z * z);
        whiteout(sink, eye, age, 5.0, 0.92);
        if (age < 3.0) {
            FireMesh.shell(sink, x, y + 1.0, z, 1.5 + 1.2 * age, SUN, 0.8 * (1.0 - age / 3.0), 0.0);
        }
        if (age < 18.0) {
            double f = 1.0 - age / 18.0;
            FireMesh.ring(sink, x, y + 0.1, z, 0, 1, 0, 1.0 + 9.0 * ease(age / 12.0), 1.0, 0.5, WHITE, 0.85 * f);
            FireMesh.ring(sink, x, y + 0.08, z, 0, 1, 0, 0.8 + 6.5 * ease(age / 10.0), 0.5, 0.3, LILAC, 0.7 * f);
        }
        int n = many(12);
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2.0 * (i + r(seed, i)) / n;
            double out = (BEAM + 0.4 + 3.0 * ease(age / 14.0)) * (0.85 + 0.25 * r(seed, i + 10)); // round the beam's thick foot
            double size = (0.7 + 0.5 * r(seed, i + 20)) * (0.5 + 0.5 * ease(age / 6.0)) * (1.0 - u);
            LeopardInk.lobe(sink, x + Math.cos(a) * out, y + 0.5 + 0.6 * r(seed, i + 30), z + Math.sin(a) * out, size, 0.95, seed * 17 + i,
                LeopardInk.SMOKE[0], LeopardInk.SMOKE[1], LeopardInk.SMOKE[2], LeopardInk.SMOKE[3]);
        }
        confetti(sink, x, y, z, age, IMPACT_LIFE, 5.0, many(24), seed + 5);
    }

    /**
     * A flash of white over the whole view for {@code life} ticks, strongest at {@code strength}: a small sphere of light round the eye
     * itself (everything is seen through it), weaker the further the eye is from the blast ({@code eye} blocks).
     */
    static void whiteout(FireMesh.Sink sink, double eye, double age, double life, double strength) {
        if (age < 0.0 || age >= life || eye > 64.0) {
            return;
        }
        double f = (1.0 - age / life) * (1.0 - Math.max(0.0, eye - 24.0) / 40.0);
        FireMesh.shell(sink, 0.0, 0.0, 0.0, 0.6, WHITE, strength * f, strength * f);
    }

    /** Sparks of colour thrown out of ({@code x}, ...) {@code reach} far, falling and drifting as they go. */
    static void confetti(FireMesh.Sink sink, double x, double y, double z, double age, double life, double reach, int n, int seed) {
        int[] colours = {LILAC, YELLOW, CYAN, WHITE, PINK, VIOLET, GOLD};
        double u = age / life;
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2.0 * r(seed, i + 200);
            double e = 0.25 + r(seed, i + 210) * 1.1;
            double out = reach * (0.5 + 0.7 * r(seed, i + 220)) * ease(age / 16.0);
            double up = 0.6 + Math.sin(e) * out * 0.8 - 0.002 * age * age * (0.5 + r(seed, i + 230));
            if (up < 0.08) {
                continue;
            }
            LeopardInk.blob(sink, x + Math.cos(a) * Math.cos(e) * out, y + up, z + Math.sin(a) * Math.cos(e) * out, 0.09 + 0.08 * r(seed, i + 240),
                4, colours[i % colours.length], 0.95 * Math.max(0.0, 1.0 - u * 1.1), seed + i);
        }
    }

    /**
     * The beam's last flare striking the ground at ({@code x}, ...): a whiteout, a dome of white smoke rolling out and up round a violet
     * column of light, flame splashed out over the ground in red, orange and gold, red cracks run out through the ground, a confetti of
     * sparks and pale arcs of wind swept round it.
     */
    public static void finale(FireMesh.Sink sink, double x, double y, double z, double age, int seed) {
        if (age < 0.0 || age > FINALE_LIFE) {
            return;
        }
        double u = age / FINALE_LIFE;
        double eye = Math.sqrt(x * x + y * y + z * z);
        double late = age < 26.0 ? 1.0 : 1.0 - (age - 26.0) / (FINALE_LIFE - 26.0);
        whiteout(sink, eye, age, 4.0, 0.85);
        // the violet column of light inside the dome, burning away: flat violet round a white core, a pale rim
        if (age < 34.0) {
            double f = 1.0 - age / 34.0;
            double top = 10.0 * (0.4 + 0.6 * ease(age / 6.0));
            FireMesh.tube(sink, x, y, z, x, y + top, z, 1.5 * (0.6 + 0.4 * f), 0.9 * (0.6 + 0.4 * f), VIOLET, 0x9A6BFF, LILAC, 0.25, 0.85 * f, 0.06,
                age, seed);
            line(sink, x, y, z, x, y + top, z, 0, 0, 0, 0.0, 1.4 * f, WHITE, LILAC, 0.95 * f);
        }
        // the dome: one great mass of white smoke rolling out and up over the foot of the beam, the lobes low and wide at its rim,
        // bigger and higher toward its crown
        double roll = ease(age / 22.0);
        int lobes = many(26);
        for (int i = 0; i < lobes; i++) {
            double a = Math.PI * 2.0 * r(seed, i) + 0.12 * roll;
            double rise = r(seed, i + 10); // 0 the rim, 1 the crown
            double e = Math.asin(Math.min(1.0, rise)) * (0.85 + 0.15 * r(seed, i + 20));
            double dome = (1.4 + 5.0 * roll) * (0.85 + 0.2 * r(seed, i + 30));
            double out = Math.cos(e) * dome;
            double up = 0.4 + Math.sin(e) * dome * 0.9;
            double size = (1.0 + 1.1 * r(seed, i + 40) + 0.6 * rise) * (0.45 + 0.55 * roll) * (0.35 + 0.65 * late);
            LeopardInk.lobe(sink, x + Math.cos(a) * out, y + up, z + Math.sin(a) * out, size, 0.97 * late, seed * 19 + i, CLOUD[0], CLOUD[1],
                CLOUD[2], CLOUD[3]);
        }
        // flame splashed out over the ground (a burst at the foot, never a trail)
        if (age < 34.0) {
            double f = 1.0 - age / 34.0;
            int n = many(14);
            for (int i = 0; i < n; i++) {
                double a = Math.PI * 2.0 * r(seed, i + 80);
                double out = (1.5 + 5.0 * ease(age / 8.0)) * (0.6 + 0.5 * r(seed, i + 90));
                double size = (0.8 + 0.8 * r(seed, i + 100)) * (0.5 + 0.5 * f);
                if (i % 4 == 3) {
                    LeopardInk.lobe(sink, x + Math.cos(a) * out, y + 0.3, z + Math.sin(a) * out, size, 0.97, seed * 37 + i);
                } else {
                    LeopardInk.lobe(sink, x + Math.cos(a) * out, y + 0.3, z + Math.sin(a) * out, size, 0.97, seed * 37 + i, DEEP_RED, RED,
                        i % 2 == 0 ? LeopardInk.AMBER : GOLD, YELLOW);
                }
            }
        }
        // red cracks run out through the ground
        if (age >= 4.0 && age < 64.0) {
            double f = age < 54.0 ? 1.0 : 1.0 - (age - 54.0) / 10.0;
            int n = many(7);
            for (int i = 0; i < n; i++) {
                double a = Math.PI * 2.0 * (i + r(seed, i + 110)) / n;
                double reach = (3.0 + 3.5 * r(seed, i + 120)) * ease((age - 4.0) / 10.0);
                AwakenedArt.crackle(sink, x + Math.cos(a) * 1.0, y + 0.04, z + Math.sin(a) * 1.0, x + Math.cos(a) * (1.0 + reach), y + 0.04,
                    z + Math.sin(a) * (1.0 + reach), 8, 0.4, 0.1, RED, DEEP_RED, 0.9 * f, seed * 41 + i);
            }
        }
        // pale arcs of wind swept round it
        if (age >= 3.0 && age < 30.0) {
            double f = 1.0 - (age - 3.0) / 27.0;
            for (int i = 0; i < 4; i++) {
                double rad = 5.0 + 3.5 * ease((age - 3.0) / 20.0) + i * 0.9;
                FireMesh.arc(sink, x, y + 0.4 + i * 0.35, z, 0, 1, 0, rad, 0.22, Math.PI * 2.0 * r(seed, i + 130) + age * 0.08, 1.6, 0.0,
                    i % 2 == 0 ? CYAN : 0xD8F7FF, 0.8 * f);
            }
        }
        confetti(sink, x, y, z, age, FINALE_LIFE, 7.0, many(40), seed + 9);
    }

    // ------------------------------------------------------------------------------------------------------ the scene

    /**
     * HexB1tDev's scene {@code t} ticks in ({@code stage}: posed by lucci/DemiseScene; {@code place}: the form's place, 3 x 4 row-major,
     * camera-relative): each strike streak, the beam and its shocks where the clip puts them and as big as it makes
     * them, and a red flare across the foe while the beam holds it. The beam starts {@link #BEAM_GAP} in front of the user's fists
     * ({@code fists}: between its hands, camera-relative; null: where the scene's own beam starts) and runs on to the ground.
     */
    public static void scene(FireMesh.Sink sink, DragonModel m, DragonPose stage, float[] place, double t, int seed, double[] fists) {
        for (int i = 0; i < DemiseScene.STREAKS; i++) {
            int b = m.bone("hd_streak_" + i);
            double sx = b < 0 ? 0.0 : stage.s[b * 3];
            if (sx < 0.02) {
                continue;
            }
            double[] a = at(stage, place, b, 0.0, 0.0, -77.5 / 16.0);
            double[] e = at(stage, place, b, 0.0, 0.0, 77.5 / 16.0);
            double[] up = way(stage, place, b, 0.0, 1.0, 0.0);
            double width = length(way(stage, place, b, 1.0, 0.0, 0.0)) * 5.0 / 16.0;
            streak(sink, a[0], a[1], a[2], e[0], e[1], e[2], up[0], up[1], up[2], width, Math.min(1.0, sx * 1.4), seed * 7 + i);
        }
        int beam = m.bone("hd_beam");
        double bx = beam < 0 ? 0.0 : stage.s[beam * 3];
        if (bx > 0.01 && stage.s[beam * 3 + 1] > 0.01) {
            double[] foot = at(stage, place, beam, 0.0, -812.0 / 16.0, 0.0); // the beam shoots down as the scene stretches it
            double[] top = at(stage, place, beam, 0.0, 0.0, 0.0);
            if (fists != null) {
                // the scene's beam reaches down from the fists: it starts a little in front of them and runs as far
                double[] ground = at(stage, place, beam, 0.0, -812.0 / 16.0 / Math.max(0.05, stage.s[beam * 3 + 1]), 0.0);
                double[] d = unit(new double[] {ground[0] - fists[0], ground[1] - fists[1], ground[2] - fists[2]});
                double reach = length(new double[] {foot[0] - top[0], foot[1] - top[1], foot[2] - top[2]});
                top = new double[] {fists[0] + d[0] * BEAM_GAP, fists[1] + d[1] * BEAM_GAP, fists[2] + d[2] * BEAM_GAP};
                reach = Math.min(reach, length(new double[] {ground[0] - top[0], ground[1] - top[1], ground[2] - top[2]}));
                foot = new double[] {top[0] + d[0] * reach, top[1] + d[1] * reach, top[2] + d[2] * reach};
            }
            double[] across = way(stage, place, beam, 1.0, 0.0, 0.0);
            // the scene's own turn and a fast constant spin over it: the beam's energy never still
            double spin = Math.atan2(across[2], across[0]) + t * BEAM_SPIN;
            double alpha = Math.min(1.0, bx * 2.0);
            beam(sink, top[0], top[1], top[2], foot[0], foot[1], foot[2], BEAM * bx, spin, alpha, t, seed);
            int foe = m.bone("hd_target");
            if (foe >= 0) {
                double[] f = at(stage, place, foe, 0.0, 0.0, 0.0);
                flare(sink, f[0], f[1], f[2], 3.6 * (0.7 + 0.3 * Math.sin(t * 1.9)), RED, 0.9 * alpha);
            }
        }
        for (int i = 0; i < DemiseScene.SHOCKS; i++) {
            int b = m.bone("hd_shock_" + i);
            double sx = b < 0 ? 0.0 : stage.s[b * 3];
            double sy = b < 0 ? 0.0 : stage.s[b * 3 + 1];
            if (sx < 0.02) {
                continue;
            }
            double[] c = at(stage, place, b, 0.0, 0.0, 0.0);
            double radius = length(way(stage, place, b, 1.0, 0.0, 0.0)) * 39.0 / 16.0;
            double height = length(way(stage, place, b, 0.0, 1.0, 0.0)) * 2.4 / 16.0;
            shock(sink, c[0], c[1], c[2], radius, height, Math.min(1.0, sy * 1.6), seed * 11 + i);
        }
    }

    /** A point of bone {@code b} (its own frame, model blocks) where the place puts it. */
    static double[] at(DragonPose stage, float[] p, int b, double x, double y, double z) {
        float[] g = stage.global;
        int o = b * 12;
        double mx = g[o] * x + g[o + 1] * y + g[o + 2] * z + g[o + 3];
        double my = g[o + 4] * x + g[o + 5] * y + g[o + 6] * z + g[o + 7];
        double mz = g[o + 8] * x + g[o + 9] * y + g[o + 10] * z + g[o + 11];
        return new double[] {p[0] * mx + p[1] * my + p[2] * mz + p[3], p[4] * mx + p[5] * my + p[6] * mz + p[7],
            p[8] * mx + p[9] * my + p[10] * mz + p[11]};
    }

    /** A direction of bone {@code b} (its own frame, scaled as it is) turned and scaled by the place. */
    static double[] way(DragonPose stage, float[] p, int b, double x, double y, double z) {
        float[] g = stage.global;
        int o = b * 12;
        double mx = g[o] * x + g[o + 1] * y + g[o + 2] * z;
        double my = g[o + 4] * x + g[o + 5] * y + g[o + 6] * z;
        double mz = g[o + 8] * x + g[o + 9] * y + g[o + 10] * z;
        return new double[] {p[0] * mx + p[1] * my + p[2] * mz, p[4] * mx + p[5] * my + p[6] * mz, p[8] * mx + p[9] * my + p[10] * mz};
    }

    static double length(double[] v) {
        return Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]);
    }

    static double[] unit(double[] v) {
        double l = Math.max(1.0E-9, length(v));
        return new double[] {v[0] / l, v[1] / l, v[2] / l};
    }
}

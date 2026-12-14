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
package com.hexhaki.piece.bakotsu;

import com.hexhaki.piece.dragon.DragonModel;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.hie.HieArt;

/**
 * The Bakotsu's drawn effects, in the house style (3D meshes cut into flat colour bands, alpha blended, depth tested): the frozen
 * underworld's soul fire (violet flame cut into bands as the Uo fire is, black at its outline), ice in faceted crystals (the Ice
 * fruit's glass), white frost, glowing fissures in the ground and the bones of the dead. Built from a few materials ({@link #soul},
 * {@link #crystal}, {@link #cluster}, {@link #fissure}, {@link #wall}, {@link #rocks}, {@link #hand}, {@link #figure}) into each
 * move's effect. Pure: every point relative to the eye (at the origin, as the game's level pass and tools/preview/FxPreview both have
 * it), every quad into a {@link FireMesh.Sink}.
 */
public final class BakoArt {
    private BakoArt() {
    }

    /** The underworld's colours: black, the violet of its fire and lightning, a pale lilac, the white of its frost. */
    public static final int BLACK = 0x07040B;
    public static final int VIOLET = 0x8A3FD8;
    public static final int LILAC = 0xCDB3F5;
    public static final int FROST = 0xE6F4FF;
    /** Pale ice, the white-hot heart of the freezing beam, bone and its shadow, the rocks the ground throws. */
    public static final int ICE = 0x9BDDF8;
    public static final int WHITE = 0xFBFDFF;
    public static final int BONE = 0xEEE7D4;
    public static final int BONE_DARK = 0xA89D84;
    public static final int[] ROCKS = {0x5A5048, 0x6E6258, 0x463E37, 0x7A6A55, 0x524638};
    /** Soul fire's cel bands, coolest first: black-violet at its outline to a white-lilac heart. */
    public static final int[] SOUL = {0x12071C, 0x26103F, 0x40196A, 0x6226A0, 0x8A3FD8, 0xAE76F0, 0xD6BCFF, 0xF6F0FF};
    /** An ice crystal's outline from its foot to its point: a six-sided prism cut to a point. */
    static final double[] CRYSTAL = {0.82, 1.0, 1.0, 1.0, 0.99, 0.93, 0.62, 0.3, 0.0};

    static double clamp(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }

    static double smooth(double t) {
        double u = clamp(t);
        return u * u * (3.0 - 2.0 * u);
    }

    /** Out fast and settling: 0 to 1 with a little overshoot (ice snapping into shape). */
    static double snap(double t) {
        double u = clamp(t);
        double v = 1.0 - u;
        return 1.0 - v * v * v + 0.18 * Math.sin(Math.PI * u) * v;
    }

    static double ease(double t) {
        double u = clamp(t);
        return 1.0 - (1.0 - u) * (1.0 - u);
    }

    /** How much of an effect {@code life} ticks long shows {@code age} ticks in: in over {@code in}, out over {@code out}. */
    static double fade(double age, double life, double in, double out) {
        return clamp(age / Math.max(1.0E-3, in)) * clamp((life - age) / Math.max(1.0E-3, out));
    }

    static double r(int seed, int i) {
        return FireMesh.rand(seed, i);
    }

    // ------------------------------------------------------------------------------------------------------------ the materials

    /**
     * A tongue of soul fire at ({@code x}, {@code y}, {@code z}), {@code radius} round, licking along ({@code vx}, {@code vy},
     * {@code vz}): the Uo fire's banded flame in the underworld's colours, its heart at {@code heat} (1 a white-lilac core, 0.3 a
     * dying black-violet wisp), outlined black.
     */
    public static void soul(FireMesh.Sink sink, double x, double y, double z, double radius, double vx, double vy, double vz, double stretch,
                            double heat, double alpha, double time, int seed) {
        FireMesh.palette(SOUL);
        try {
            FireMesh.puff(sink, x, y, z, radius, vx, vy, vz, stretch, 0.38, heat, 0.5, true, alpha, time, seed);
        } finally {
            FireMesh.palette(FireMesh.BAND);
        }
    }

    /**
     * A flame of soul fire standing on ({@code x}, {@code y}, {@code z}), {@code height} tall and {@code width} round at its foot: a
     * column of tongues narrowing and swaying as it rises, its heart white-lilac low down, dying to black-violet at its tip.
     */
    public static void flame(FireMesh.Sink sink, double x, double y, double z, double height, double width, double heat, double alpha,
                             double time, int seed) {
        if (alpha < 0.004 || height < 0.05) {
            return;
        }
        int n = height > 2.5 * width ? 5 : 4;
        for (int i = 0; i < n; i++) {
            double t = i / (double) (n - 1);
            double sway = Math.sin(time * 0.31 + t * 3.1 + seed) * width * 0.3 * t;
            double sway2 = Math.cos(time * 0.27 + t * 2.7 + seed * 1.3) * width * 0.3 * t;
            double rr = width * (1.0 - 0.72 * t);
            soul(sink, x + sway, y + rr * 0.55 + height * t * 0.8, z + sway2, rr, sway * 0.5, 1.0, sway2 * 0.5, 1.1 + 0.5 * t,
                heat * (1.0 - 0.45 * t), alpha * (1.0 - 0.25 * t), time, seed + i * 7);
        }
    }

    /** One ice crystal from its foot ({@code x}, {@code y}, {@code z}) along ({@code ux}, {@code uy}, {@code uz}) (unit), in glass. */
    public static void crystal(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double length, double radius,
                               double alpha) {
        if (length < 0.03 || radius < 0.01) {
            return;
        }
        double dist = Math.sqrt(x * x + y * y + z * z);
        HieArt.lathe(sink, x, y, z, ux, uy, uz, length, radius, CRYSTAL, 1.0, dist > 40.0 ? 4 : dist > 18.0 ? 5 : 6, alpha, null);
    }

    /**
     * A cluster of ice crystals thrust out of the ground at ({@code x}, {@code y}, {@code z}), {@code size} tall, leaning along
     * ({@code ox}, {@code oz}) (flat; 0, 0 straight up): one great crystal and five to seven smaller ones fanned round it, each
     * snapping out of the ground a little after the one before as {@code grow} runs 0 to 1, rooted in rounded ice.
     */
    public static void cluster(FireMesh.Sink sink, double x, double y, double z, double ox, double oz, double size, double grow, double alpha,
                               int seed) {
        if (grow <= 0.0 || alpha < 0.004 || size < 0.05) {
            return;
        }
        double lean = 0.16 + 0.12 * r(seed, 1);
        double ol = Math.sqrt(ox * ox + oz * oz);
        double lx = ol > 1.0E-6 ? ox / ol : 0.0;
        double lz = ol > 1.0E-6 ? oz / ol : 0.0;
        double side = (r(seed, 2) - 0.5) * 0.3;
        double mx = lx * lean + side;
        double mz = lz * lean - side * 0.5;
        double ml = Math.sqrt(mx * mx + 1.0 + mz * mz);
        double g0 = snap(grow * 1.25);
        crystal(sink, x, y - size * 0.06, z, mx / ml, 1.0 / ml, mz / ml, size * g0, size * 0.2, alpha);
        int n = 5 + (int) (r(seed, 3) * 3.0);
        double start = r(seed, 4) * 6.283;
        for (int k = 0; k < n; k++) {
            double a = start + k * 6.283 / n + (r(seed, 10 + k) - 0.5) * 0.7;
            double ca = Math.cos(a);
            double sa = Math.sin(a);
            double tilt = 0.42 + 0.45 * r(seed, 20 + k);
            double ux = ca * Math.sin(tilt) + lx * 0.2;
            double uy = Math.cos(tilt);
            double uz = sa * Math.sin(tilt) + lz * 0.2;
            double ul = Math.sqrt(ux * ux + uy * uy + uz * uz);
            double g = snap((grow - 0.06 * (k + 1)) * 1.4);
            if (g <= 0.0) {
                continue;
            }
            double len = size * (0.36 + 0.34 * r(seed, 30 + k)) * g;
            double off = size * 0.1;
            crystal(sink, x + ca * off, y - size * 0.04, z + sa * off, ux / ul, uy / ul, uz / ul, len, size * (0.1 + 0.05 * r(seed, 40 + k)),
                alpha);
        }
        double root = size * 0.2 * smooth(grow * 2.0);
        HieArt.lump(sink, x, y, z, root, 0, 1, 0, 0.55, r(seed, 5) * 6.0, alpha * 0.9, seed + 3);
    }

    static final double[] PATH = new double[2 * 40];

    /**
     * A fissure torn in the ground from ({@code x}, {@code y}, {@code z}) along ({@code ux}, {@code uz}) (flat, unit), {@code length}
     * long and {@code width} wide at its start (narrowing to its end), jagged, drawn out to {@code drawn} of its length: its lips black,
     * the underworld's light welling up its middle ({@code glow} 0 to 1: violet to near white), a violet halo round it.
     */
    public static void fissure(FireMesh.Sink sink, double x, double y, double z, double ux, double uz, double length, double width, double drawn,
                               double glow, double alpha, int seed) {
        if (drawn <= 0.0 || alpha < 0.004 || length < 0.1) {
            return;
        }
        int n = Math.max(3, Math.min(39, (int) (length / 0.9)));
        double px = -uz;
        double pz = ux;
        for (int i = 0; i <= n; i++) {
            double s = length * i / n;
            double j = i == 0 ? 0.0 : (r(seed, 60 + i) - 0.5) * width * 2.6;
            PATH[i * 2] = x + ux * s + px * j;
            PATH[i * 2 + 1] = z + uz * s + pz * j;
        }
        int core = FireMesh.argb(0.95 * glow * alpha, FireMesh.mix(VIOLET, 0xF4ECFF, glow * 0.85));
        int dark = FireMesh.argb(0.9 * alpha, BLACK);
        int halo = FireMesh.argb(0.32 * glow * alpha, VIOLET);
        int clear = FireMesh.argb(0.0, VIOLET);
        double reach = drawn * n;
        for (int i = 0; i < n && i < reach; i++) {
            double part = Math.min(1.0, reach - i);
            double ax = PATH[i * 2];
            double az = PATH[i * 2 + 1];
            double bx = ax + (PATH[i * 2 + 2] - ax) * part;
            double bz = az + (PATH[i * 2 + 3] - az) * part;
            double dx = bx - ax;
            double dz = bz - az;
            double dl = Math.max(1.0E-6, Math.sqrt(dx * dx + dz * dz));
            double nx = -dz / dl;
            double nz = dx / dl;
            double wa = width * (1.0 - 0.75 * i / n);
            double wb = width * (1.0 - 0.75 * (i + part) / n);
            // the halo: a soft band either side, clear at its edge
            for (int side = -1; side <= 1; side += 2) {
                FireMesh.quad(sink, ax, y + 0.03, az, halo, ax + nx * wa * 2.6 * side, y + 0.03, az + nz * wa * 2.6 * side, clear,
                    bx + nx * wb * 2.6 * side, y + 0.03, bz + nz * wb * 2.6 * side, clear, bx, y + 0.03, bz, halo);
            }
            FireMesh.quad(sink, ax + nx * wa * 0.5, y + 0.05, az + nz * wa * 0.5, dark, bx + nx * wb * 0.5, y + 0.05, bz + nz * wb * 0.5, dark,
                bx - nx * wb * 0.5, y + 0.05, bz - nz * wb * 0.5, dark, ax - nx * wa * 0.5, y + 0.05, az - nz * wa * 0.5, dark);
            if (glow > 0.01) {
                FireMesh.quad(sink, ax + nx * wa * 0.2, y + 0.07, az + nz * wa * 0.2, core, bx + nx * wb * 0.2, y + 0.07, bz + nz * wb * 0.2, core,
                    bx - nx * wb * 0.2, y + 0.07, bz - nz * wb * 0.2, core, ax - nx * wa * 0.2, y + 0.07, az - nz * wa * 0.2, core);
            }
        }
    }

    /**
     * A wall of shock round ({@code x}, {@code y}, {@code z}): a ring {@code radius} out standing {@code height} tall, {@code rgb} at
     * {@code alpha} at its foot and clear at its top, flaring a little outward as it rises.
     */
    public static void wall(FireMesh.Sink sink, double x, double y, double z, double radius, double height, int rgb, double alpha) {
        if (alpha < 0.004 || radius < 0.05 || height < 0.02) {
            return;
        }
        int steps = Math.max(20, Math.min(96, (int) (radius * 5.0)));
        int foot = FireMesh.argb(alpha, rgb);
        int top = FireMesh.argb(0.0, rgb);
        double flare = radius + height * 0.18;
        for (int i = 0; i < steps; i++) {
            double a0 = i * 6.283185307 / steps;
            double a1 = (i + 1) * 6.283185307 / steps;
            double c0 = Math.cos(a0);
            double s0 = Math.sin(a0);
            double c1 = Math.cos(a1);
            double s1 = Math.sin(a1);
            FireMesh.quad(sink, x + c0 * radius, y, z + s0 * radius, foot, x + c1 * radius, y, z + s1 * radius, foot, x + c1 * flare, y + height,
                z + s1 * flare, top, x + c0 * flare, y + height, z + s0 * flare, top);
        }
    }

    /** A flat band on the ground round ({@code x}, {@code y}, {@code z}) from {@code r0} to {@code r1}: {@code inner} alpha to {@code outer}. */
    public static void disc(FireMesh.Sink sink, double x, double y, double z, double r0, double r1, int rgb, double inner, double outer) {
        if (Math.max(inner, outer) < 0.004 || r1 <= r0) {
            return;
        }
        int steps = Math.max(20, Math.min(96, (int) (r1 * 5.0)));
        int ci = FireMesh.argb(inner, rgb);
        int co = FireMesh.argb(outer, rgb);
        double lift = y + 0.04;
        for (int i = 0; i < steps; i++) {
            double p = i * 6.283185307 / steps;
            double q = (i + 1) * 6.283185307 / steps;
            double cp = Math.cos(p);
            double sp = Math.sin(p);
            double cq = Math.cos(q);
            double sq = Math.sin(q);
            FireMesh.quad(sink, x + cp * r0, lift, z + sp * r0, ci, x + cp * r1, lift, z + sp * r1, co, x + cq * r1, lift, z + sq * r1, co,
                x + cq * r0, lift, z + sq * r0, ci);
        }
    }

    /** A straight stroke over the ground from ({@code ax}, {@code az}) to ({@code bx}, {@code bz}), {@code width} wide. */
    static void stroke(FireMesh.Sink sink, double ax, double y, double az, double bx, double bz, double width, int rgb, double alpha) {
        double dx = bx - ax;
        double dz = bz - az;
        double len = Math.sqrt(dx * dx + dz * dz);
        if (len < 1.0E-4 || alpha < 0.004) {
            return;
        }
        double nx = -dz / len * width * 0.5;
        double nz = dx / len * width * 0.5;
        int c = FireMesh.argb(alpha, rgb);
        FireMesh.quad(sink, ax + nx, y, az + nz, c, bx + nx, y, bz + nz, c, bx - nx, y, bz - nz, c, ax - nx, y, az - nz, c);
    }

    /**
     * Rubble and ice torn out of the ground at ({@code x}, {@code y}, {@code z}) and thrown up and out ({@code speed} blocks a tick),
     * {@code count} pieces up to {@code size} across, falling under gravity back to that ground and lying there as they fade.
     */
    public static void rocks(FireMesh.Sink sink, double x, double y, double z, double size, double speed, double age, double life, int count,
                             int seed) {
        if (age < 0.0 || age > life) {
            return;
        }
        double show = clamp((life - age) / 10.0);
        for (int i = 0; i < count; i++) {
            double a = r(seed, 200 + i) * 6.283;
            double up = 0.45 + 0.5 * r(seed, 230 + i);
            double v = speed * (0.45 + 0.75 * r(seed, 260 + i));
            double vx = Math.cos(a) * v * (1.0 - up * 0.6);
            double vz = Math.sin(a) * v * (1.0 - up * 0.6);
            double vy = v * up * 1.6;
            double t = age;
            double hy = vy * t - 0.04 * t * t;
            double landed = vy / 0.04;
            if (hy < 0.0) {
                t = landed;
                hy = 0.0;
            }
            double px = x + vx * t;
            double pz = z + vz * t;
            double s = size * (0.35 + 0.65 * r(seed, 290 + i));
            boolean ice = i % 3 == 0;
            if (ice) {
                HieArt.lump(sink, px, y + hy + s * 0.3, pz, s * 0.45, 0, 1, 0, 1.3, age * 0.2 + i, show, seed + 300 + i);
            } else {
                FireMesh.shard(sink, px, y + hy + s * 0.3, pz, s, (hy > 0.0 ? age : landed) * 0.25 + i, seed + 300 + i, ROCKS[i % ROCKS.length], show);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------------ bones

    static final double[] BB = new double[6];

    /** A bone from A to B, {@code ra} round at A and {@code rb} at B: ivory, darker along its outline. */
    static void bone(FireMesh.Sink sink, double ax, double ay, double az, double bx, double by, double bz, double ra, double rb, double alpha) {
        FireMesh.tube(sink, ax, ay, az, bx, by, bz, ra, rb, BONE, BONE, BONE_DARK, 0.45, alpha, 0.0, 0.0, 0);
    }

    /** A knuckle: a short thick bone round ({@code x}, {@code y}, {@code z}) along ({@code ux}, {@code uy}, {@code uz}). */
    static void knuckle(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double radius, double alpha) {
        bone(sink, x - ux * radius * 0.8, y - uy * radius * 0.8, z - uz * radius * 0.8, x + ux * radius * 0.8, y + uy * radius * 0.8,
            z + uz * radius * 0.8, radius, radius, alpha);
    }

    /**
     * A skeletal hand of the dead clawing up out of the ground at ({@code x}, {@code y}, {@code z}), its palm facing {@code yaw}
     * (radians), {@code size} from wrist to fingertip: {@code rise} 0 to 1 as it comes up out of the earth to its forearm, {@code grip}
     * 0 open (the claws spread wide) to 1 clenched shut on whoever stood there; knuckled, its last bones drawn to claws, soul fire
     * licking up its bones and the earth broken round it.
     */
    public static void hand(FireMesh.Sink sink, double x, double y, double z, double yaw, double size, double rise, double grip, double alpha,
                            double time, int seed) {
        if (alpha < 0.004 || rise <= 0.0) {
            return;
        }
        double fx = Math.sin(yaw);
        double fz = Math.cos(yaw);
        double sx = fz;
        double sz = -fx;
        double base = y - size * 1.6 * (1.0 - ease(rise));
        double wy = base + size * 0.85;
        // the forearm's two bones out of the ground, the wrist's knot of bones on them
        bone(sink, x - sx * size * 0.09, y - 1.0, z - sz * size * 0.09, x - sx * size * 0.06, wy, z - sz * size * 0.06, size * 0.075, size * 0.06,
            alpha);
        bone(sink, x + sx * size * 0.09, y - 1.0, z + sz * size * 0.09, x + sx * size * 0.06, wy, z + sz * size * 0.06, size * 0.07, size * 0.055,
            alpha);
        knuckle(sink, x, wy + size * 0.03, z, sx, 0, sz, size * 0.085, alpha);
        // four fingers: their long palm bones fanned out of the wrist to the knuckles, then three bones each, the last a claw; open they
        // spread wide and hook a little, closing they curl in toward the palm and together
        double[] lengths = {0.5, 0.58, 0.55, 0.44};
        for (int f = 0; f < 4; f++) {
            double across = (f - 1.5) / 1.5;
            double spread = across * (0.55 - 0.45 * grip);
            double kx = x + sx * across * size * 0.17 + fx * size * 0.04;
            double kz = z + sz * across * size * 0.17 + fz * size * 0.04;
            double ky = wy + size * (0.36 - 0.04 * Math.abs(across));
            bone(sink, x + sx * across * size * 0.05, wy + size * 0.04, z + sz * across * size * 0.05, kx, ky, kz, size * 0.035, size * 0.03,
                alpha);
            knuckle(sink, kx, ky, kz, sx, 0, sz, size * 0.042, alpha);
            double px = kx;
            double py = ky;
            double pz = kz;
            double bend = 0.0;
            double[] part = {0.45, 0.32, 0.27};
            for (int j = 0; j < 3; j++) {
                bend += (0.22 + grip * (0.75 + 0.12 * r(seed, f * 3 + j))) * (j == 0 ? 0.7 : 1.0);
                double len = size * lengths[f] * part[j];
                double dx = sx * Math.sin(spread) * Math.cos(bend) + fx * Math.sin(bend);
                double dy = Math.cos(spread) * Math.cos(bend);
                double dz = sz * Math.sin(spread) * Math.cos(bend) + fz * Math.sin(bend);
                double dl = Math.sqrt(dx * dx + dy * dy + dz * dz);
                double qx = px + dx / dl * len;
                double qy = py + dy / dl * len;
                double qz = pz + dz / dl * len;
                boolean claw = j == 2;
                bone(sink, px, py, pz, qx, qy, qz, size * (0.032 - 0.006 * j), claw ? size * 0.002 : size * (0.026 - 0.006 * j), alpha);
                if (!claw) {
                    knuckle(sink, qx, qy, qz, sx, 0, sz, size * (0.034 - 0.007 * j), alpha);
                }
                px = qx;
                py = qy;
                pz = qz;
            }
        }
        // the thumb, low on its side, closing across the palm
        double tx = x - sx * size * 0.2 + fx * size * 0.05;
        double tz = z - sz * size * 0.2 + fz * size * 0.05;
        double ty = wy + size * 0.16;
        bone(sink, x - sx * size * 0.06, wy + size * 0.02, z - sz * size * 0.06, tx, ty, tz, size * 0.038, size * 0.032, alpha);
        knuckle(sink, tx, ty, tz, fx, 0, fz, size * 0.04, alpha);
        double tb = 0.5 + grip * 0.8;
        double t2x = tx - sx * size * 0.1 * (1.0 - grip) + fx * Math.sin(tb) * size * 0.14 + sx * grip * size * 0.08;
        double t2y = ty + Math.cos(tb) * size * 0.2;
        double t2z = tz - sz * size * 0.1 * (1.0 - grip) + fz * Math.sin(tb) * size * 0.14 + sz * grip * size * 0.08;
        bone(sink, tx, ty, tz, t2x, t2y, t2z, size * 0.03, size * 0.002, alpha);
        // soul fire licking up round it and the earth broken where it came up
        for (int k = 0; k < 3; k++) {
            double a = k * 2.094 + r(seed, 90 + k);
            double rr = size * 0.32;
            flame(sink, x + Math.cos(a) * rr, y, z + Math.sin(a) * rr, size * (0.5 + 0.3 * r(seed, 94 + k)) * ease(rise), size * 0.12, 0.85,
                alpha, time, seed + 120 + k * 11);
        }
        disc(sink, x, y, z, 0.0, size * 0.45, BLACK, 0.7 * alpha, 0.0);
        for (int k = 0; k < 5; k++) {
            double a = k * 1.2566 + r(seed, 130 + k) * 0.8;
            fissure(sink, x, y, z, Math.cos(a), Math.sin(a), size * (0.7 + 0.5 * r(seed, 140 + k)), size * 0.06, ease(rise * 1.5), 0.8, alpha,
                seed + 150 + k);
        }
    }

    // ------------------------------------------------------------------------------------------------------------ the ghost figure

    static final double[] BOX = new double[24];
    static final int[][] FACES = {{0, 1, 3, 2}, {4, 6, 7, 5}, {0, 4, 5, 1}, {2, 3, 7, 6}, {0, 2, 6, 4}, {1, 5, 7, 3}};

    /** A box round ({@code cx}, {@code cy}, {@code cz}) along three axes (each with its half length folded in), shaded by facing up. */
    static void box(FireMesh.Sink sink, double cx, double cy, double cz, double[] a, double[] b, double[] c, int rgb, double alpha) {
        for (int k = 0; k < 8; k++) {
            double sa = (k & 1) == 0 ? -1.0 : 1.0;
            double sb = (k & 2) == 0 ? -1.0 : 1.0;
            double sc = (k & 4) == 0 ? -1.0 : 1.0;
            BOX[k * 3] = cx + a[0] * sa + b[0] * sb + c[0] * sc;
            BOX[k * 3 + 1] = cy + a[1] * sa + b[1] * sb + c[1] * sc;
            BOX[k * 3 + 2] = cz + a[2] * sa + b[2] * sb + c[2] * sc;
        }
        // faces 0 and 1 keep the c axis's sign (their normal -c, +c), 2 and 3 the b's, 4 and 5 the a's
        double[][] axes = {c, c, b, b, a, a};
        for (int f = 0; f < 6; f++) {
            int[] s = FACES[f];
            double[] n = axes[f];
            double nl = Math.max(1.0E-6, Math.sqrt(n[0] * n[0] + n[1] * n[1] + n[2] * n[2]));
            double ny = (f % 2 == 0 ? -n[1] : n[1]) / nl;
            double lit = 0.62 + 0.38 * Math.max(-0.4, ny);
            int col = FireMesh.argb(alpha, FireMesh.mix(0, rgb, lit));
            FireMesh.quad(sink, BOX[s[0] * 3], BOX[s[0] * 3 + 1], BOX[s[0] * 3 + 2], col, BOX[s[1] * 3], BOX[s[1] * 3 + 1], BOX[s[1] * 3 + 2], col,
                BOX[s[2] * 3], BOX[s[2] * 3 + 1], BOX[s[2] * 3 + 2], col, BOX[s[3] * 3], BOX[s[3] * 3 + 1], BOX[s[3] * 3 + 2], col);
        }
    }

    /**
     * A ghost of a player standing at ({@code x}, {@code y}, {@code z}) facing {@code yaw} (radians): head, body, arms swept back and
     * legs mid-stride in translucent violet, as Phantom Rush leaves behind it.
     */
    public static void figure(FireMesh.Sink sink, double x, double y, double z, double yaw, int rgb, double alpha) {
        if (alpha < 0.004) {
            return;
        }
        double fx = Math.sin(yaw);
        double fz = Math.cos(yaw);
        double sx = fz;
        double sz = -fx;
        double lean = 0.32;
        double ux = fx * Math.sin(lean);
        double uy = Math.cos(lean);
        double uz = fz * Math.sin(lean);
        // the body leaning into the rush
        double[] side = {sx * 0.25, 0.0, sz * 0.25};
        double[] up = {ux * 0.375, uy * 0.375, uz * 0.375};
        double[] front = {fx * Math.cos(lean) * 0.125, -Math.sin(lean) * 0.125, fz * Math.cos(lean) * 0.125};
        double hx = x + ux * 0.75;
        double hy = y + 0.75;
        double hz = z + uz * 0.75;
        box(sink, hx + ux * 0.375, hy + uy * 0.375, hz + uz * 0.375, side, up, front, rgb, alpha);
        box(sink, hx + ux * 1.0, hy + uy * 1.0, hz + uz * 1.0, side, new double[] {ux * 0.25, uy * 0.25, uz * 0.25},
            new double[] {fx * Math.cos(lean) * 0.25, -Math.sin(lean) * 0.25, fz * Math.cos(lean) * 0.25}, rgb, alpha);
        // the arms swept back
        for (int k = -1; k <= 1; k += 2) {
            double ax = hx + ux * 0.7 + sx * 0.375 * k;
            double ay = hy + uy * 0.7;
            double az = hz + uz * 0.7 + sz * 0.375 * k;
            double bx = -fx * 0.85 - ux * 0.25;
            double by = -0.35;
            double bz = -fz * 0.85 - uz * 0.25;
            double bl = Math.sqrt(bx * bx + by * by + bz * bz);
            double[] along = {bx / bl * 0.375, by / bl * 0.375, bz / bl * 0.375};
            box(sink, ax + along[0], ay + along[1], az + along[2], new double[] {sx * 0.125, 0.0, sz * 0.125}, along,
                new double[] {ux * 0.125, uy * 0.125, uz * 0.125}, rgb, alpha);
        }
        // the legs mid-stride
        for (int k = -1; k <= 1; k += 2) {
            double swing = 0.55 * k;
            double lx = fx * Math.sin(swing);
            double ly = -Math.cos(swing);
            double lz = fz * Math.sin(swing);
            double[] along = {lx * 0.375, ly * 0.375, lz * 0.375};
            box(sink, hx + sx * 0.125 * k + along[0], hy + along[1], hz + sz * 0.125 * k + along[2], new double[] {sx * 0.125, 0.0, sz * 0.125},
                along, new double[] {fx * 0.125 * Math.cos(swing), 0.125 * Math.sin(swing), fz * 0.125 * Math.cos(swing)}, rgb, alpha);
        }
    }

    // ------------------------------------------------------------------------------------------------------------ the summoning circle

    /**
     * The underworld's summoning circle {@code radius} round on the ground at ({@code x}, {@code y}, {@code z}), {@code age} ticks into
     * its {@code life}: a disc of shadow, then its rings drawn out in glowing violet lines (black at their middle), runes turning
     * between the outer two and a five-pointed star in the inner, soul fire rising off its rim; it turns slowly and fades.
     */
    public static void circle(FireMesh.Sink sink, double x, double y, double z, double radius, double age, double life, int seed) {
        double show = fade(age, life, 6.0, 10.0);
        if (show < 0.004 || radius < 0.1) {
            return;
        }
        double grow = smooth(age / 8.0);
        double rr = radius * (0.3 + 0.7 * grow);
        double turn = age * 0.025 + r(seed, 1) * 6.283;
        double pulse = 0.8 + 0.2 * Math.sin(age * 0.3 + seed);
        disc(sink, x, y, z, 0.0, rr * 1.06, BLACK, 0.66 * show, 0.0);
        double w = Math.max(0.07, radius * 0.015);
        double[] rings = {rr, rr * 0.92, rr * 0.56, rr * 0.5};
        for (double ring : rings) {
            disc(sink, x, y + 0.003, z, ring - w * 4.0, ring, VIOLET, 0.0, 0.75 * show * pulse);
            disc(sink, x, y + 0.003, z, ring, ring + w * 4.0, VIOLET, 0.75 * show * pulse, 0.0);
            disc(sink, x, y + 0.006, z, ring - w * 0.7, ring + w * 0.7, 0xE9DDFF, 0.95 * show, 0.95 * show);
        }
        // the runes between the outer rings: each a small mark of three strokes, drawn in as the circle grows
        int runes = Math.max(14, (int) (rr * 3.2));
        double drawn = clamp((age - 3.0) / 8.0);
        double rm = rr * 0.96;
        double h = (rr - rr * 0.92) * 0.36;
        for (int i = 0; i < runes * drawn; i++) {
            double a = turn + i * 6.283185307 / runes;
            double ca = Math.cos(a);
            double sa = Math.sin(a);
            double tx = -sa;
            double tz = ca;
            int kind = (int) (r(seed, 40 + i) * 4.0);
            double cx = x + ca * rm;
            double cz = z + sa * rm;
            double[][] marks = switch (kind) {
                case 0 -> new double[][] {{-1, -1, 1, 1}, {-1, 1, 1, -1}, {0, -1, 0, 1}};
                case 1 -> new double[][] {{-1, -1, -1, 1}, {-1, 0, 1, 1}, {-1, 0, 1, -1}};
                case 2 -> new double[][] {{0, -1, 0, 1}, {-1, 0.4, 1, 0.4}, {-1, -0.6, 0, 0.1}};
                default -> new double[][] {{-1, -1, 1, -1}, {1, -1, -0.2, 1}, {-1, 1, 1, 1}};
            };
            for (double[] m : marks) {
                double ax = cx + (ca * m[0] + tx * m[1]) * h;
                double az = cz + (sa * m[0] + tz * m[1]) * h;
                double bx = cx + (ca * m[2] + tx * m[3]) * h;
                double bz = cz + (sa * m[2] + tz * m[3]) * h;
                stroke(sink, ax, y + 0.008, az, bx, bz, w * 0.9, 0xE9DDFF, 0.95 * show);
                stroke(sink, ax, y + 0.005, az, bx, bz, w * 3.0, VIOLET, 0.3 * show * pulse);
            }
        }
        // the five-pointed star in the inner ring, each line drawn in after the one before
        double starDrawn = clamp((age - 5.0) / 10.0) * 5.0;
        double ri = rr * 0.5;
        for (int i = 0; i < 5 && i < starDrawn; i++) {
            double a = -turn * 1.4 + i * Math.PI * 4.0 / 5.0;
            double b = -turn * 1.4 + (i + 1) * Math.PI * 4.0 / 5.0;
            double part = Math.min(1.0, starDrawn - i);
            double ax = x + Math.cos(a) * ri;
            double az = z + Math.sin(a) * ri;
            double bx = ax + (x + Math.cos(b) * ri - ax) * part;
            double bz = az + (z + Math.sin(b) * ri - az) * part;
            stroke(sink, ax, y + 0.008, az, bx, bz, w * 1.4, 0xE9DDFF, 0.95 * show);
            stroke(sink, ax, y + 0.005, az, bx, bz, w * 5.0, VIOLET, 0.32 * show * pulse);
        }
        // soul fire rising off its rim
        if (radius < 8.0) {
            int flames = Math.max(5, (int) (rr * 1.4));
            for (int k = 0; k < flames; k++) {
                double a = turn * 2.0 + k * 6.283 / flames + r(seed, 300 + k) * 0.4;
                double flick = 0.75 + 0.25 * Math.sin(age * 0.4 + k * 2.3);
                flame(sink, x + Math.cos(a) * rr, y, z + Math.sin(a) * rr, radius * 0.22 * flick * grow, radius * 0.05, 0.8, show, age,
                    seed + 320 + k * 7);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------------ Absolute Zero

    /**
     * Absolute Zero's freezing beam from the jaws A to where it strikes B, {@code width} round, {@code age} ticks in, at {@code on}
     * (0 to 1) of its strength: a white-hot core in a sheath of pale ice and a haze of frost, two spirals of ice shards racing along
     * it, mist shed off it, shock rings round the jaws and a star of ice bursting where it strikes.
     */
    public static void beam(FireMesh.Sink sink, double ax, double ay, double az, double bx, double by, double bz, double width, double age,
                            double on, int seed) {
        double dx = bx - ax;
        double dy = by - ay;
        double dz = bz - az;
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 0.2 || on < 0.004) {
            return;
        }
        double ux = dx / len;
        double uy = dy / len;
        double uz = dz / len;
        double w = width * (0.6 + 0.4 * on);
        FireMesh.tube(sink, ax, ay, az, bx, by, bz, w * 0.3, w * 0.42, WHITE, WHITE, 0xD8F4FF, 0.3, 0.96 * on, 0.1, age, seed);
        FireMesh.tube(sink, ax, ay, az, bx, by, bz, w * 0.62, w * 0.9, 0x8FD6F6, 0x5CBDEB, WHITE, 0.5, 0.55 * on, 0.28, age, seed + 1);
        FireMesh.tube(sink, ax, ay, az, bx, by, bz, w * 1.05, w * 1.45, FROST, FROST, WHITE, 0.4, 0.16 * on, 0.45, age * 1.3, seed + 2);
        FireMesh.basis(ux, uy, uz, BB);
        // two spirals of ice shards racing along it
        int n = Math.max(8, Math.min(60, (int) (len * 1.4)));
        for (int k = 0; k < 2; k++) {
            for (int i = 0; i < n; i++) {
                double s = ((i + age * 0.55) % n) / n;
                double along = s * len;
                double a = along * 1.1 - age * 0.5 + k * Math.PI;
                double rad = w * (1.0 + 0.25 * s);
                double ox = BB[0] * Math.cos(a) + BB[3] * Math.sin(a);
                double oy = BB[1] * Math.cos(a) + BB[4] * Math.sin(a);
                double oz = BB[2] * Math.cos(a) + BB[5] * Math.sin(a);
                double px = ax + ux * along + ox * rad;
                double py = ay + uy * along + oy * rad;
                double pz = az + uz * along + oz * rad;
                FireMesh.streak(sink, px, py, pz, ux + ox * 0.3, uy + oy * 0.3, uz + oz * 0.3, 1.4, 0.1 * w, 0x67C2EE, 0.95 * on * clamp(s * 6.0));
            }
        }
        // mist shed off it, drifting out
        int puffs = Math.max(3, (int) (len / 3.0));
        for (int i = 0; i < puffs; i++) {
            double s = (i + 0.5) / puffs;
            double drift = (age * 0.04 + r(seed, 500 + i)) % 1.0;
            double a = r(seed, 520 + i) * 6.283;
            double ox = BB[0] * Math.cos(a) + BB[3] * Math.sin(a);
            double oy = BB[1] * Math.cos(a) + BB[4] * Math.sin(a);
            double oz = BB[2] * Math.cos(a) + BB[5] * Math.sin(a);
            double out = w * (1.0 + 2.2 * drift);
            HieArt.mist(sink, ax + dx * s + ox * out, ay + dy * s + oy * out + drift * 0.8, az + dz * s + oz * out, w * (0.7 + 1.1 * drift),
                0.38 * on * (1.0 - drift), age, seed + 540 + i);
        }
        // shock rings round the jaws, thrown forward along it
        for (int k = 0; k < 3; k++) {
            double ph = (age * 0.12 + k / 3.0) % 1.0;
            double out = ph * Math.min(6.0, len * 0.4);
            FireMesh.arc(sink, ax + ux * out, ay + uy * out, az + uz * out, ux, uy, uz, w * (1.0 + 1.6 * ph), w * 0.35, k * 2.1 + age * 0.2, 4.4,
                -w * 0.6, WHITE, 0.45 * on * (1.0 - ph) * (1.0 - ph));
        }
        FireMesh.shell(sink, ax, ay, az, w * 1.6, WHITE, 0.5 * on, 0.0);
        FireMesh.shell(sink, ax, ay, az, w * 2.6, ICE, 0.18 * on, 0.0);
        // where it strikes: a white flash and a star of ice bursting back out of it
        FireMesh.shell(sink, bx, by, bz, w * 2.2, WHITE, 0.55 * on, 0.0);
        FireMesh.shell(sink, bx, by, bz, w * 3.6, ICE, 0.2 * on, 0.0);
        for (int k = 0; k < 7; k++) {
            double a = k * 0.8976 + age * 0.15;
            double tilt = 0.5 + 0.4 * r(seed, 600 + k);
            double ox = BB[0] * Math.cos(a) + BB[3] * Math.sin(a);
            double oy = BB[1] * Math.cos(a) + BB[4] * Math.sin(a);
            double oz = BB[2] * Math.cos(a) + BB[5] * Math.sin(a);
            double vx = -ux * Math.cos(tilt) + ox * Math.sin(tilt);
            double vy = -uy * Math.cos(tilt) + oy * Math.sin(tilt);
            double vz = -uz * Math.cos(tilt) + oz * Math.sin(tilt);
            double pulse = 0.75 + 0.25 * Math.sin(age * 0.9 + k * 1.7);
            crystal(sink, bx, by, bz, vx, vy, vz, w * (1.6 + 1.2 * r(seed, 610 + k)) * pulse * on, w * 0.26, 0.9 * on);
        }
    }

    /**
     * Absolute Zero's end at ({@code x}, {@code y}, {@code z}): everything it froze bursts. A white flash and a blast of soul fire, a
     * wall of frost racing out {@code size} blocks, great crystals thrown out of the ground in a ring and broken, ice and rubble flung
     * up, mist billowing after.
     */
    public static void blast(FireMesh.Sink sink, double x, double y, double z, double size, double age, double life, int seed) {
        if (age < 0.0 || age > life) {
            return;
        }
        double u = age / life;
        if (age < 6.0) {
            double f = 1.0 - age / 6.0;
            FireMesh.shell(sink, x, y + size * 0.2, z, size * (0.35 + 0.45 * age / 6.0), WHITE, 0.75 * f, 0.0);
            FireMesh.shell(sink, x, y + size * 0.2, z, size * (0.7 + 0.6 * age / 6.0), ICE, 0.3 * f, 0.0);
        }
        // soul fire erupting in a ring of columns, rolling out and dying black
        if (age < 26.0) {
            double g = age / 26.0;
            for (int k = 0; k < 10; k++) {
                double a = k * 0.628 + r(seed, 700 + k) * 0.4;
                double out = size * (0.12 + 0.6 * ease(g * 1.4)) * (0.75 + 0.35 * r(seed, 710 + k));
                double tall = size * (0.3 + 0.25 * r(seed, 720 + k)) * snap(age / 4.0) * (1.0 - 0.5 * g);
                flame(sink, x + Math.cos(a) * out, y, z + Math.sin(a) * out, tall, size * 0.075 * (1.0 - 0.4 * g), 0.95 - 0.55 * g, 1.0 - g * g,
                    age, seed + 730 + k * 7);
            }
        }
        wall(sink, x, y, z, size * ease(u * 2.5), size * 0.45 * (1.0 - u), WHITE, 0.55 * (1.0 - clamp(u * 2.2)));
        disc(sink, x, y, z, Math.max(0.0, size * ease(u * 2.5) - 1.2), size * ease(u * 2.5), FROST, 0.0, 0.6 * (1.0 - clamp(u * 2.2)));
        // the ring of crystals thrust out of the ground as the frost passes, then broken
        int n = 9;
        for (int k = 0; k < n; k++) {
            double a = k * 6.283 / n + r(seed, 740 + k) * 0.4;
            double rr = size * (0.45 + 0.3 * r(seed, 750 + k));
            double at = rr / size * 0.4 * life * 0.4;
            double t = age - at;
            double cx = x + Math.cos(a) * rr;
            double cz = z + Math.sin(a) * rr;
            double hold = life * 0.55;
            if (t > 0.0 && t < hold) {
                cluster(sink, cx, y, cz, Math.cos(a), Math.sin(a), size * (0.28 + 0.14 * r(seed, 760 + k)), t / 4.0, 1.0, seed + 770 + k);
            } else if (t >= hold) {
                HieArt.shatter(sink, cx, y + size * 0.15, cz, size * 0.25, t - hold, seed + 780 + k);
            }
        }
        rocks(sink, x, y, z, size * 0.12, 0.25 + size * 0.025, age, life, 14, seed + 790);
        for (int k = 0; k < 6; k++) {
            double a = k * 1.047 + r(seed, 800 + k);
            double out = size * (0.3 + 0.7 * ease(u * 1.6));
            HieArt.mist(sink, x + Math.cos(a) * out, y + 0.4 + 0.8 * u, z + Math.sin(a) * out, size * (0.18 + 0.2 * u), 0.45 * (1.0 - u), age,
                seed + 810 + k);
        }
    }

    // ------------------------------------------------------------------------------------------------------------ Hell's Stomp

    /**
     * Hell's Stomp where both hooves came down at ({@code x}, {@code y}, {@code z}): a crater under them ringed with ice thrust up
     * where they struck (held, then broken), a wall of shock racing out to {@code reach} over {@code spread} ticks with a dome of shock
     * over it, rubble flung up out of the crater, a white flash and frost rolling after. Nothing runs along the ground beyond the
     * crater: what the shock reaches freezes where it is (HieFreeze), not the floor.
     */
    public static void stomp(FireMesh.Sink sink, double x, double y, double z, double reach, double spread, double age, double life, int seed) {
        if (age < 0.0 || age > life + HieArt.SHATTER_LIFE) {
            return;
        }
        double u = clamp(age / spread);
        double show = clamp((life - age) / 14.0);
        if (age < 6.0) {
            double f = 1.0 - age / 6.0;
            FireMesh.shell(sink, x, y + 1.0, z, 3.0 + age * 1.2, WHITE, 0.7 * f, 0.0);
            FireMesh.shell(sink, x, y + 1.0, z, 6.0 + age * 2.0, VIOLET, 0.25 * f, 0.0);
        }
        double crater = reach * 0.2;
        disc(sink, x, y, z, 0.0, crater, BLACK, 0.7 * show, 0.0);
        disc(sink, x, y, z, crater * 0.7, crater * 1.15, VIOLET, 0.0, 0.5 * show);
        double front = reach * ease(u);
        double wv = 1.0 - clamp((age - spread) / 8.0);
        wall(sink, x, y, z, front, 4.5 * (1.0 - 0.6 * u), WHITE, 0.6 * wv);
        wall(sink, x, y, z, front * 0.94, 2.2, VIOLET, 0.35 * wv);
        disc(sink, x, y, z, Math.max(0.0, front - 2.0), front, FROST, 0.0, 0.65 * wv);
        FireMesh.shell(sink, x, y, z, front * 0.98, WHITE, 0.03 * wv, 0.4 * wv * (1.0 - u * 0.5));
        // the crater's rim of ice, thrust up where the hooves struck
        int spikes = 8;
        for (int k = 0; k < spikes; k++) {
            double a = k * 6.283 / spikes + r(seed, 1100 + k) * 0.4;
            double rr = crater * (0.85 + 0.3 * r(seed, 1110 + k));
            double cx = x + Math.cos(a) * rr;
            double cz = z + Math.sin(a) * rr;
            double tall = 3.4 * (0.75 + 0.5 * r(seed, 1120 + k));
            double hold = life - 6.0;
            if (age < hold) {
                cluster(sink, cx, y, cz, Math.cos(a), Math.sin(a), tall, age / 3.0, 1.0, seed + 1250 + k);
            } else {
                HieArt.shatter(sink, cx, y + tall * 0.35, cz, tall * 0.45, age - hold, seed + 1300 + k);
            }
        }
        rocks(sink, x, y, z, 0.9, 0.55, age, life, 22, seed + 1400);
        for (int k = 0; k < 10; k++) {
            double a = k * 0.628 + r(seed, 1450 + k) * 0.4;
            double out = front * (0.85 + 0.1 * r(seed, 1460 + k));
            HieArt.mist(sink, x + Math.cos(a) * out, y + 0.6, z + Math.sin(a) * out, 1.6 + 1.4 * u, 0.42 * wv, age, seed + 1470 + k);
        }
    }

    // ------------------------------------------------------------------------------------------------------------ Frozen Underworld

    /**
     * Frozen Underworld's domain {@code radius} round at ({@code x}, {@code y}, {@code z}), {@code age} ticks into its {@code life}: the
     * summoning circle the size of it, a ring of soul fire burning along its edge, great pillars of ice standing round it, a faint
     * dome of the underworld's violet over it, black mist rolling on its edge and frost drifting down inside.
     */
    public static void domain(FireMesh.Sink sink, double x, double y, double z, double radius, double age, double life, int seed) {
        double show = fade(age, life, 10.0, 20.0);
        if (show < 0.004) {
            return;
        }
        circle(sink, x, y, z, radius, Math.min(age, 60.0 + age * 0.05) , life + 60.0, seed);
        // the ring of soul fire along its edge
        int flames = Math.max(16, (int) (radius * 0.9));
        for (int k = 0; k < flames; k++) {
            double a = k * 6.283 / flames + r(seed, 1500 + k) * 0.2;
            double flick = 0.75 + 0.25 * Math.sin(age * 0.35 + k * 2.1);
            double tall = (4.0 + 3.0 * r(seed, 1540 + k)) * flick * smooth(age / 10.0);
            flame(sink, x + Math.cos(a) * radius, y, z + Math.sin(a) * radius, tall, 1.25, 0.85, show, age, seed + 1560 + k * 7);
        }
        // the pillars of ice round it, risen over its first second
        int pillars = 10;
        for (int k = 0; k < pillars; k++) {
            double a = k * 6.283 / pillars + r(seed, 1600 + k) * 0.25;
            double rr = radius * (1.02 + 0.04 * r(seed, 1610 + k));
            double tall = 7.0 + 5.0 * r(seed, 1620 + k);
            double grow = (age - k * 1.5) / 14.0;
            if (grow <= 0.0) {
                continue;
            }
            double px = x + Math.cos(a) * rr;
            double pz = z + Math.sin(a) * rr;
            double leanOut = 0.12;
            double ux = Math.cos(a) * leanOut;
            double uz = Math.sin(a) * leanOut;
            double ul = Math.sqrt(ux * ux + 1.0 + uz * uz);
            crystal(sink, px, y - 0.4, pz, ux / ul, 1.0 / ul, uz / ul, tall * snap(grow), tall * 0.17, show);
            cluster(sink, px, y, pz, Math.cos(a), Math.sin(a), tall * 0.38, grow * 1.2, show, seed + 1630 + k);
        }
        // a faint dome of violet over it
        FireMesh.shell(sink, x, y, z, radius * (0.9 + 0.1 * smooth(age / 12.0)), VIOLET, 0.0, 0.16 * show);
        // black mist rolling on its edge
        for (int k = 0; k < 14; k++) {
            double a = k * 0.4488 + age * 0.004 + r(seed, 1700 + k) * 0.3;
            double rr = radius * (0.93 + 0.05 * Math.sin(age * 0.05 + k));
            FireMesh.shell(sink, x + Math.cos(a) * rr, y + 0.8, z + Math.sin(a) * rr, 2.4 + r(seed, 1720 + k) * 1.2, BLACK, 0.4 * show, 0.0);
        }
        // frost drifting down inside
        for (int k = 0; k < 46; k++) {
            double a = r(seed, 1800 + k) * 6.283;
            double rr = radius * Math.sqrt(r(seed, 1850 + k)) * 0.92;
            double fall = (age * 0.03 + r(seed, 1900 + k)) % 1.0;
            double px = x + Math.cos(a) * rr + Math.sin(age * 0.04 + k) * 0.6;
            double py = y + 9.0 * (1.0 - fall);
            double pz = z + Math.sin(a) * rr;
            FireMesh.streak(sink, px, py, pz, 0.05, -1.0, 0.03, 0.5, 0.05, FROST, 0.85 * show * clamp((1.0 - fall) * 4.0));
        }
    }

    /**
     * One of the dead's hands Frozen Underworld sends up under a foe at ({@code x}, {@code y}, {@code z}), {@code age} ticks in: up out
     * of the ground in 5, its fingers closing in 4 more, holding, sinking back at the end of its {@code life}.
     */
    public static void grasp(FireMesh.Sink sink, double x, double y, double z, double yaw, double size, double age, double life, int seed) {
        if (age < 0.0 || age > life) {
            return;
        }
        double rise = age < life - 8.0 ? ease(age / 5.0) : clamp((life - age) / 8.0);
        double grip = smooth((age - 4.0) / 4.0);
        hand(sink, x, y, z, yaw, size, rise, grip, 1.0, age, seed);
    }

    // ------------------------------------------------------------------------------------------------------------ the bite and the slam

    /**
     * The bite's frost where the jaws shut at ({@code x}, {@code y}, {@code z}) facing ({@code fx}, {@code fz}): a white snap of shock,
     * a spray of ice shards thrown forward and falling, a puff of mist.
     */
    public static void bite(FireMesh.Sink sink, double x, double y, double z, double fx, double fz, double size, double age, int seed) {
        double life = 16.0;
        if (age < 0.0 || age > life) {
            return;
        }
        double u = age / life;
        if (age < 5.0) {
            FireMesh.arc(sink, x, y, z, fx, 0.0, fz, size * (0.5 + 0.12 * age), size * 0.22, age * 0.3, 5.0, 0.0, WHITE, 0.8 * (1.0 - age / 5.0));
            FireMesh.shell(sink, x, y, z, size * (0.35 + 0.08 * age), WHITE, 0.55 * (1.0 - age / 5.0), 0.0);
        }
        for (int k = 0; k < 10; k++) {
            double a = (r(seed, 1950 + k) - 0.5) * 1.6;
            double ca = Math.cos(a);
            double sa = Math.sin(a);
            double vx = fx * ca - fz * sa;
            double vz = fx * sa + fz * ca;
            double v = size * (0.25 + 0.25 * r(seed, 1960 + k));
            double vy = (r(seed, 1970 + k) - 0.2) * v;
            double px = x + vx * v * age * 0.8;
            double py = y + vy * age - 0.02 * age * age;
            double pz = z + vz * v * age * 0.8;
            HieArt.lump(sink, px, py, pz, size * 0.2 * (1.0 - u * 0.5), vx, vy, vz, 2.2, age * 0.3 + k, 1.0 - u, seed + 1980 + k);
        }
        HieArt.mist(sink, x + fx * size * 0.4, y, z + fz * size * 0.4, size * (0.6 + 0.8 * u), 0.45 * (1.0 - u), age, seed + 1995);
        // two rings of shock racing out round the jaws, wider than the skull, so the bite reads from the rider's place behind it
        double fl = Math.max(1.0E-6, Math.sqrt(fx * fx + fz * fz));
        FireMesh.ring(sink, x, y, z, fx / fl, 0.0, fz / fl, size * (0.5 + 1.7 * ease(age / 6.0)), size * 0.25, size * 0.12, FROST,
            0.85 * (1.0 - smooth(u * 1.3)));
        if (age >= 1.5) {
            double v = (age - 1.5) / life;
            FireMesh.ring(sink, x + fx / fl * 0.4, y, z + fz / fl * 0.4, fx / fl, 0.0, fz / fl, size * (0.4 + 1.2 * ease(v * 2.4)), size * 0.18,
                size * 0.1, VIOLET, 0.6 * (1.0 - smooth(v * 1.4)));
        }
    }

    /**
     * The hoof slam's strike at ({@code x}, {@code y}, {@code z}) facing ({@code fx}, {@code fz}): a cluster of ice thrust up ahead of
     * the hooves and broken, a crater under them, a ring of shock and frost, rubble.
     */
    public static void slam(FireMesh.Sink sink, double x, double y, double z, double fx, double fz, double size, double age, int seed) {
        double life = 26.0;
        if (age < 0.0 || age > life + HieArt.SHATTER_LIFE) {
            return;
        }
        double u = clamp(age / life);
        if (age < 4.0) {
            FireMesh.shell(sink, x, y + 0.5, z, size * (0.6 + 0.3 * age), WHITE, 0.6 * (1.0 - age / 4.0), 0.0);
        }
        double cx = x + fx * size * 0.5;
        double cz = z + fz * size * 0.5;
        // the ice thrust up ahead of the hooves, and out on both sides of the body, where the rider's view behind it can see it
        double sx = -fz;
        double sz = fx;
        if (age < life) {
            cluster(sink, cx, y, cz, fx, fz, size * 1.1, age / 3.5, 1.0, seed);
            for (int side = -1; side <= 1; side += 2) {
                double ox = sx * side;
                double oz = sz * side;
                cluster(sink, x + ox * size * 1.45 + fx * size * 0.2, y, z + oz * size * 1.45 + fz * size * 0.2, ox * 0.6 + fx * 0.3,
                    oz * 0.6 + fz * 0.3, size * 0.85, (age - 1.0) / 3.5, 1.0, seed + 7 * (side + 2));
            }
        } else {
            HieArt.shatter(sink, cx, y + size * 0.4, cz, size * 0.9, age - life, seed + 1);
            for (int side = -1; side <= 1; side += 2) {
                HieArt.shatter(sink, x + sx * side * size * 1.45, y + size * 0.3, z + sz * side * size * 1.45, size * 0.7, age - life,
                    seed + 5 + side);
            }
        }
        double front = size * 3.2 * ease(u * 3.0);
        wall(sink, x, y, z, front, size * 1.0 * (1.0 - u), WHITE, 0.6 * (1.0 - clamp(u * 3.0)));
        disc(sink, x, y, z, Math.max(0.0, front - 1.0), front, FROST, 0.0, 0.65 * (1.0 - clamp(u * 3.0)));
        disc(sink, x, y, z, 0.0, size * 0.7, BLACK, 0.6 * (1.0 - u * u), 0.0);
        rocks(sink, x, y, z, 0.5, 0.3, age, life, 10, seed + 2030);
    }

    // ------------------------------------------------------------------------------------------------------------ the human's moves

    /**
     * Phantom Rush from A to B, {@code age} ticks into the {@code ticks} it takes: three ghosts of the rusher left standing along its
     * way, a ring of shock where it tore off, white streaks of speed round the rusher. Nothing is left burning along the floor.
     */
    public static void rush(FireMesh.Sink sink, double ax, double ay, double az, double bx, double by, double bz, double age, double ticks,
                            int seed) {
        double dx = bx - ax;
        double dy = by - ay;
        double dz = bz - az;
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 0.1 || age < 0.0) {
            return;
        }
        double done = clamp(age / ticks);
        double yaw = Math.atan2(dx, dz);
        for (int g = 1; g <= 3; g++) {
            double s = g / 4.0;
            if (s > done) {
                break;
            }
            double since = age - s * ticks;
            double show = 1.0 - clamp(since / 14.0);
            figure(sink, ax + dx * s, ay + dy * s, az + dz * s, yaw, g == 3 ? LILAC : VIOLET, 0.42 * show);
        }
        if (age < 8.0) {
            double f = age / 8.0;
            FireMesh.ring(sink, ax, ay + 1.0, az, dx / len, dy / len, dz / len, 0.8 + 2.6 * f, 0.5, 0.4, WHITE, 0.6 * (1.0 - f));
            FireMesh.shell(sink, ax, ay + 1.0, az, 0.6 + 1.2 * f, VIOLET, 0.0, 0.35 * (1.0 - f));
        }
        for (int i = 0; i < 10; i++) {
            double s = done - 0.05 - r(seed, 300 + i) * 0.35;
            if (s < 0.0) {
                continue;
            }
            double px = ax + dx * s + (r(seed, 310 + i) - 0.5) * 1.6;
            double py = ay + dy * s + 0.3 + r(seed, 320 + i) * 1.6;
            double pz = az + dz * s + (r(seed, 330 + i) - 0.5) * 1.6;
            FireMesh.streak(sink, px, py, pz, dx / len, dy / len, dz / len, 2.4, 0.04, WHITE, 0.7 * (1.0 - clamp((age - ticks) / 6.0)));
        }
    }

    // ------------------------------------------------------------------------------------------------------------ the freezing slash

    /**
     * A freezing air slash flying through the air: its leading edge at ({@code x}, {@code y}, {@code z}), flying along ({@code dx},
     * {@code dy}, {@code dz}) (unit, the full look: up or down with it), {@code radius} round, rolled {@code roll} radians about its
     * flight, {@code age} ticks into {@code life}. A crescent lying across its flight, its belly leading and its tips swept back, opening
     * as it leaves the hand: a solid blade of ice with a white-hot keen edge (a chain of tubes) and a swollen body over and under it
     * that thins to a pale lilac trailing edge, a layer of frost ribbons over each face, ice crystals growing out of its back edge, soul
     * fire trailing off it and frost streaming off both tips and its trailing edge. It lives in the air on its own line: nothing of it
     * touches or runs along the ground.
     */
    public static void slash(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double radius, double roll,
                             double age, double life, int seed) {
        if (age < 0.0 || age > life) {
            return;
        }
        double show = fade(age, life, 1.0, 4.0);
        double fl = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (show < 0.01 || fl < 1.0E-6) {
            return;
        }
        dx /= fl;
        dy /= fl;
        dz /= fl;
        // the span: level and square to the flight (any level way when thrown straight up or down), then the blade's up square to both
        double sx = -dz;
        double sz = dx;
        double sl = Math.sqrt(sx * sx + sz * sz);
        if (sl < 1.0E-3) {
            sx = 1.0;
            sz = 0.0;
            sl = 1.0;
        }
        sx /= sl;
        sz /= sl;
        double sy = 0.0;
        double ux = sy * dz - sz * dy;
        double uy = sz * dx - sx * dz;
        double uz = sx * dy - sy * dx;
        // rolled about the flight
        double cr = Math.cos(roll);
        double sr = Math.sin(roll);
        double ax = sx * cr + ux * sr;
        double ay = sy * cr + uy * sr;
        double az = sz * cr + uz * sr;
        double nx = ux * cr - sx * sr;
        double ny = uy * cr - sy * sr;
        double nz = uz * cr - sz * sr;
        double rr = radius * (0.55 + 0.45 * ease(age / 3.0));
        double half = 1.2;
        // the arc's middle behind the edge, so the crescent bows forward
        double cx = x - dx * rr;
        double cy = y - dy * rr;
        double cz = z - dz * rr;
        int steps = 24;
        double[] prev = null;
        double[] edge = new double[(steps + 1) * 3];
        double[] back = new double[(steps + 1) * 3];
        for (int i = 0; i <= steps; i++) {
            double t = -1.0 + 2.0 * i / steps;
            double a = half * t;
            double rx = ax * Math.sin(a) + dx * Math.cos(a);
            double ry = ay * Math.sin(a) + dy * Math.cos(a);
            double rz = az * Math.sin(a) + dz * Math.cos(a);
            double body = 1.0 - t * t;
            double depth = rr * (0.1 + 0.42 * Math.pow(body, 0.7));
            double thick = rr * 0.06 * body + 0.02;
            double wake = depth + 0.6 + rr * 0.25 * body;
            double ex = cx + rx * rr;
            double ey = cy + ry * rr;
            double ez = cz + rz * rr;
            double mr = rr - depth * 0.38;
            double tr = rr - depth;
            double[] cur = {
                ex, ey, ez,
                cx + rx * mr + nx * thick, cy + ry * mr + ny * thick, cz + rz * mr + nz * thick,
                cx + rx * mr - nx * thick, cy + ry * mr - ny * thick, cz + rz * mr - nz * thick,
                cx + rx * tr, cy + ry * tr, cz + rz * tr,
                cx + rx * (rr - wake) - dx * 0.5, cy + ry * (rr - wake) - dy * 0.5, cz + rz * (rr - wake) - dz * 0.5,
                show * (1.0 - Math.abs(t) * 0.35)};
            System.arraycopy(cur, 0, edge, i * 3, 3);
            System.arraycopy(cur, 9, back, i * 3, 3);
            if (prev != null) {
                double ea = prev[15];
                double eb = cur[15];
                int edgeA = FireMesh.argb(0.97 * ea, WHITE);
                int edgeB = FireMesh.argb(0.97 * eb, WHITE);
                int bodyA = FireMesh.argb(0.92 * ea, FireMesh.mix(ICE, WHITE, 0.45));
                int bodyB = FireMesh.argb(0.92 * eb, FireMesh.mix(ICE, WHITE, 0.45));
                int tailA = FireMesh.argb(0.55 * ea, FireMesh.mix(ICE, LILAC, 0.6));
                int tailB = FireMesh.argb(0.55 * eb, FireMesh.mix(ICE, LILAC, 0.6));
                int mistA = FireMesh.argb(0.3 * ea, LILAC);
                int mistB = FireMesh.argb(0.3 * eb, LILAC);
                int clearA = FireMesh.argb(0.0, LILAC);
                int clearB = FireMesh.argb(0.0, LILAC);
                for (int side = 3; side <= 6; side += 3) {
                    // over and under: from the keen white edge out to the swell of ice, then back to the violet trailing edge
                    FireMesh.quad(sink, prev[0], prev[1], prev[2], edgeA, cur[0], cur[1], cur[2], edgeB, cur[side], cur[side + 1],
                        cur[side + 2], bodyB, prev[side], prev[side + 1], prev[side + 2], bodyA);
                    FireMesh.quad(sink, prev[side], prev[side + 1], prev[side + 2], bodyA, cur[side], cur[side + 1], cur[side + 2], bodyB,
                        cur[9], cur[10], cur[11], tailB, prev[9], prev[10], prev[11], tailA);
                }
                // the frost streaming off the trailing edge
                FireMesh.quad(sink, prev[9], prev[10], prev[11], mistA, cur[9], cur[10], cur[11], mistB, cur[12], cur[13], cur[14], clearB,
                    prev[12], prev[13], prev[14], clearA);
            }
            prev = cur;
        }
        // the keen edge: a chain of white-hot tubes along it, thickest in the middle
        for (int i = 0; i < steps; i++) {
            double t = -1.0 + 2.0 * (i + 0.5) / steps;
            double w = rr * 0.035 * (1.0 - t * t) + 0.025;
            FireMesh.tube(sink, edge[i * 3], edge[i * 3 + 1], edge[i * 3 + 2], edge[i * 3 + 3], edge[i * 3 + 4], edge[i * 3 + 5], w, w,
                WHITE, WHITE, ICE, 0.45, show, 0.0, age, seed + i);
        }
        // a layer of frost ribbons over each face, pale lilac, set just off the blade
        double[] b = new double[6];
        FireMesh.basis(nx, ny, nz, b);
        double forward = Math.atan2(dx * b[3] + dy * b[4] + dz * b[5], dx * b[0] + dy * b[1] + dz * b[2]);
        for (int k = -1; k <= 1; k += 2) {
            double off = k * (rr * 0.085 + 0.04);
            FireMesh.arc(sink, cx + nx * off, cy + ny * off, cz + nz * off, nx, ny, nz, rr * 0.86, rr * 0.22, forward - half * 0.92,
                half * 1.84, 0.0, FROST, 0.4 * show);
        }
        // ice crystals growing out of its back edge, pointing back and out of the cut
        int n = 7;
        for (int k = 0; k < n; k++) {
            int i = (int) Math.round((k + 0.5) / n * steps);
            double t = -1.0 + 2.0 * i / steps;
            double body = 1.0 - t * t;
            double grow = snap(age / 4.0 - k * 0.03);
            double len = (0.3 + 0.4 * r(seed, 20 + k)) * (0.4 + 0.6 * body) * rr * 0.2 * grow;
            double px = back[i * 3];
            double py = back[i * 3 + 1];
            double pz = back[i * 3 + 2];
            double ox = px - cx;
            double oy = py - cy;
            double oz = pz - cz;
            double ol = Math.max(1.0E-6, Math.sqrt(ox * ox + oy * oy + oz * oz));
            double side = (r(seed, 40 + k) - 0.5) * 1.1;
            double tx = -dx * 0.8 - ox / ol * 0.25 + nx * side;
            double ty = -dy * 0.8 - oy / ol * 0.25 + ny * side;
            double tz = -dz * 0.8 - oz / ol * 0.25 + nz * side;
            double tl = Math.max(1.0E-6, Math.sqrt(tx * tx + ty * ty + tz * tz));
            crystal(sink, px, py, pz, tx / tl, ty / tl, tz / tl, len, len * 0.2 + 0.03, 0.9 * show);
        }
        // thin wisps of soul fire trailing off its back edge
        for (int k = 0; k < 4; k++) {
            int i = (int) Math.round((k + 0.5) / 4.0 * steps);
            double t = -1.0 + 2.0 * i / steps;
            double body = 1.0 - t * t;
            double trail = 0.5 + 0.3 * r(seed, 64 + k);
            soul(sink, back[i * 3] - dx * trail, back[i * 3 + 1] - dy * trail, back[i * 3 + 2] - dz * trail, 0.08 + rr * 0.035 * body, -dx,
                -dy, -dz, 2.6, 0.75, 0.6 * show * body, age, seed + 60 + k);
        }
        // frost streaming off both tips
        for (int k = 0; k <= steps; k += steps) {
            FireMesh.ray(sink, edge[k * 3], edge[k * 3 + 1], edge[k * 3 + 2], -dx, -dy, -dz, 1.2 + rr * 0.4, 0.06 + rr * 0.015, 0, 0.0,
                WHITE, 0.6 * show);
        }
    }

    /**
     * The cut landing on a body a dash passed through: its middle at ({@code x}, {@code y}, {@code z}), the dash gone along ({@code wx},
     * {@code wy}, {@code wz}) (unit), the body {@code size} tall, {@code age} ticks into {@code life}. A white-hot slash drawn across it
     * from shoulder to hip in two ticks (a keen core in crossed blades of ice-blue light), a flash where it lands, two rings of shock
     * racing round the dash's line, and the ice it was frozen in breaking into shards flung on along the dash.
     */
    public static void cut(FireMesh.Sink sink, double x, double y, double z, double wx, double wy, double wz, double size, double age,
                           double life, int seed) {
        if (age < 0.0 || age > life) {
            return;
        }
        double wl = Math.sqrt(wx * wx + wy * wy + wz * wz);
        if (wl < 1.0E-6) {
            wx = 0.0;
            wy = 0.0;
            wz = 1.0;
        } else {
            wx /= wl;
            wy /= wl;
            wz /= wl;
        }
        double u = age / life;
        double show = 1.0 - smooth((age - 3.0) / Math.max(1.0, life - 3.0));
        // the slash's way: square to the dash, from the shoulder down across to the hip
        double sx = -wz;
        double sz = wx;
        double sl = Math.max(1.0E-6, Math.sqrt(sx * sx + sz * sz));
        sx /= sl;
        sz /= sl;
        double kx = sx * 0.72;
        double ky = 0.69;
        double kz = sz * 0.72;
        double kl = Math.sqrt(kx * kx + ky * ky + kz * kz);
        kx /= kl;
        ky /= kl;
        kz /= kl;
        double halfLen = Math.max(0.9, size * 0.85);
        double drawn = ease(age / 2.0);
        double ax = x + kx * halfLen;
        double ay = y + ky * halfLen;
        double az = z + kz * halfLen;
        double len = 2.0 * halfLen * drawn;
        double bx = ax - kx * len;
        double by = ay - ky * len;
        double bz = az - kz * len;
        // the stroke bows out a little toward the eye's side of the dash (p, square to the slash and the dash): a curved cut, not a stick
        double px = ky * wz - kz * wy;
        double py = kz * wx - kx * wz;
        double pz = kx * wy - ky * wx;
        double bow = 0.22 * halfLen;
        int steps = 12;
        double[] pts = new double[(steps + 1) * 3];
        for (int i = 0; i <= steps; i++) {
            double t = i / (double) steps;
            double b = bow * Math.sin(Math.PI * t);
            pts[i * 3] = ax + (bx - ax) * t + px * b;
            pts[i * 3 + 1] = ay + (by - ay) * t + py * b;
            pts[i * 3 + 2] = az + (bz - az) * t + pz * b;
        }
        // the white-hot core, thickest in the middle, and its crossed blades of ice-blue light (one in the dash's plane, one square to it)
        for (int i = 0; i < steps; i++) {
            double t = (i + 0.5) / steps;
            double w = (0.03 + 0.05 * size * 0.5) * (0.35 + 0.65 * Math.sin(Math.PI * t));
            FireMesh.tube(sink, pts[i * 3], pts[i * 3 + 1], pts[i * 3 + 2], pts[i * 3 + 3], pts[i * 3 + 4], pts[i * 3 + 5], w, w, WHITE, WHITE,
                ICE, 0.35, show, 0.0, age, seed + i);
        }
        for (int side = 0; side < 2; side++) {
            double ox = side == 0 ? wx : px;
            double oy = side == 0 ? wy : py;
            double oz = side == 0 ? wz : pz;
            for (int i = 0; i < steps; i++) {
                double t0 = i / (double) steps;
                double t1 = (i + 1) / (double) steps;
                double grow = 1.0 + 0.8 * u;
                double w0 = (0.22 + 0.16 * size) * Math.sin(Math.PI * t0) * grow;
                double w1 = (0.22 + 0.16 * size) * Math.sin(Math.PI * t1) * grow;
                double p0x = pts[i * 3];
                double p0y = pts[i * 3 + 1];
                double p0z = pts[i * 3 + 2];
                double p1x = pts[i * 3 + 3];
                double p1y = pts[i * 3 + 4];
                double p1z = pts[i * 3 + 5];
                int core = FireMesh.argb(0.9 * show, FireMesh.mix(ICE, WHITE, 0.5));
                int clear = FireMesh.argb(0.0, ICE);
                FireMesh.quad(sink, p0x, p0y, p0z, core, p1x, p1y, p1z, core, p1x + ox * w1, p1y + oy * w1, p1z + oz * w1, clear,
                    p0x + ox * w0, p0y + oy * w0, p0z + oz * w0, clear);
                FireMesh.quad(sink, p0x, p0y, p0z, core, p0x - ox * w0, p0y - oy * w0, p0z - oz * w0, clear, p1x - ox * w1, p1y - oy * w1,
                    p1z - oz * w1, clear, p1x, p1y, p1z, core);
            }
        }
        // the flash where it lands
        if (age < 3.0) {
            double f = 1.0 - age / 3.0;
            FireMesh.shell(sink, x, y, z, 0.35 + 0.22 * size * (0.5 + age * 0.3), WHITE, 0.8 * f, 0.0);
        }
        // two rings of shock racing round the dash's line, the second violet and a tick behind
        FireMesh.ring(sink, x, y, z, wx, wy, wz, 0.4 + (1.2 + size) * ease(u * 1.6), 0.35, 0.3, FROST, 0.7 * (1.0 - smooth(u * 1.4)));
        if (age >= 1.0) {
            double v = (age - 1.0) / life;
            FireMesh.ring(sink, x + wx * 0.3, y + wy * 0.3, z + wz * 0.3, wx, wy, wz, 0.3 + (0.8 + size * 0.8) * ease(v * 1.6), 0.28, 0.25,
                VIOLET, 0.55 * (1.0 - smooth(v * 1.4)));
        }
        // the ice it was frozen in, broken into shards flung on along the dash and falling
        for (int k = 0; k < 10; k++) {
            double spread = 0.55;
            double vx = wx * (0.25 + 0.2 * r(seed, k)) + (r(seed, 10 + k) - 0.5) * spread * 0.5;
            double vy = 0.12 + 0.18 * r(seed, 20 + k);
            double vz = wz * (0.25 + 0.2 * r(seed, k)) + (r(seed, 30 + k) - 0.5) * spread * 0.5;
            double qx = x + (r(seed, 40 + k) - 0.5) * 0.6 + vx * age;
            double qy = y + (r(seed, 50 + k) - 0.5) * size * 0.6 + vy * age - 0.02 * age * age;
            double qz = z + (r(seed, 60 + k) - 0.5) * 0.6 + vz * age;
            double ql = Math.max(1.0E-6, Math.sqrt(vx * vx + vy * vy + vz * vz));
            double shard = 0.18 + 0.22 * r(seed, 70 + k);
            crystal(sink, qx, qy, qz, vx / ql, vy / ql, vz / ql, shard, shard * 0.3, 0.9 * show);
        }
    }

    /**
     * Frozen Impact's blast of frost from the fist at ({@code x}, {@code y}, {@code z}) along ({@code lx}, {@code ly}, {@code lz})
     * (unit, the look), {@code reach} long, {@code age} ticks into {@code life}: a ring of shock and a white flash at the fist, rings of
     * frost racing out along the look and opening with the cone, a cone of ice shards flying out to its reach and dropping, soul fire
     * torn off the fist, and streaks of frozen air racing through the cone. All of it in the air along the look: nothing runs along
     * the ground.
     */
    public static void chill(FireMesh.Sink sink, double x, double y, double z, double lx, double ly, double lz, double reach, double age,
                             double life, int seed) {
        if (age < 0.0 || age > life) {
            return;
        }
        double ll = Math.sqrt(lx * lx + ly * ly + lz * lz);
        if (ll < 1.0E-6) {
            return;
        }
        lx /= ll;
        ly /= ll;
        lz /= ll;
        double cone = Math.tan(Math.toRadians(30.0));
        double show = 1.0 - smooth((age - life * 0.55) / (life * 0.45));
        // the burst at the fist
        if (age < 4.0) {
            double f = 1.0 - age / 4.0;
            FireMesh.shell(sink, x, y, z, 0.3 + 0.2 * age, WHITE, 0.85 * f, 0.0);
            FireMesh.ring(sink, x, y, z, lx, ly, lz, 0.3 + 1.1 * ease(age / 4.0), 0.3, 0.2, WHITE, 0.85 * f);
        }
        // rings of frost racing out along the look, opening with the cone
        for (int k = 0; k < 5; k++) {
            double a = age - k * 1.5;
            if (a < 0.0) {
                continue;
            }
            double p = ease(a / 7.0);
            double d = 0.6 + reach * p;
            double rr = 0.35 + d * cone * 0.9;
            double alpha = 0.9 * (1.0 - smooth(a / Math.max(1.0, life - k * 1.5))) * (1.0 - 0.1 * k);
            FireMesh.ring(sink, x + lx * d, y + ly * d, z + lz * d, lx, ly, lz, rr, 0.45 + 0.15 * rr, 0.4, k % 2 == 0 ? FROST : ICE, alpha);
        }
        // a cone of ice shards flying out to the reach, then dropping
        double[] b = new double[6];
        FireMesh.basis(lx, ly, lz, b);
        for (int k = 0; k < 20; k++) {
            double turn = r(seed, k) * Math.PI * 2.0;
            double off = cone * Math.sqrt(r(seed, 20 + k));
            double vx = lx + (b[0] * Math.cos(turn) + b[3] * Math.sin(turn)) * off;
            double vy = ly + (b[1] * Math.cos(turn) + b[4] * Math.sin(turn)) * off;
            double vz = lz + (b[2] * Math.cos(turn) + b[5] * Math.sin(turn)) * off;
            double vl = Math.sqrt(vx * vx + vy * vy + vz * vz);
            vx /= vl;
            vy /= vl;
            vz /= vl;
            double far = reach * (0.55 + 0.5 * r(seed, 40 + k));
            double flown = far * ease(age / (5.0 + 2.0 * r(seed, 60 + k)));
            double fall = Math.max(0.0, age - 6.0);
            double qx = x + vx * flown;
            double qy = y + vy * flown - 0.015 * fall * fall;
            double qz = z + vz * flown;
            double len = 0.5 + 0.5 * r(seed, 80 + k);
            crystal(sink, qx, qy, qz, vx, vy, vz, len, len * 0.22 + 0.04, 0.95 * show);
        }
        // soul fire torn off the fist
        if (age < 10.0) {
            double f = 1.0 - age / 10.0;
            for (int k = 0; k < 4; k++) {
                double d = 0.4 + age * 0.35 + k * 0.5;
                soul(sink, x + lx * d, y + ly * d + 0.05 * k, z + lz * d, 0.12 + 0.04 * k, lx, ly, lz, 2.2, 0.85, 0.6 * f, age, seed + 100 + k);
            }
        }
        // streaks of frozen air racing out through the cone
        for (int k = 0; k < 16; k++) {
            double turn = r(seed, 120 + k) * Math.PI * 2.0;
            double off = cone * Math.sqrt(r(seed, 140 + k)) * 0.9;
            double vx = lx + (b[0] * Math.cos(turn) + b[3] * Math.sin(turn)) * off;
            double vy = ly + (b[1] * Math.cos(turn) + b[4] * Math.sin(turn)) * off;
            double vz = lz + (b[2] * Math.cos(turn) + b[5] * Math.sin(turn)) * off;
            double vl = Math.sqrt(vx * vx + vy * vy + vz * vz);
            double start = r(seed, 160 + k) * 3.0;
            double a = age - start;
            if (a < 0.0 || a > 9.0) {
                continue;
            }
            double d = 0.8 + reach * 1.1 * ease(a / 7.0);
            FireMesh.streak(sink, x + vx / vl * d, y + vy / vl * d, z + vz / vl * d, vx / vl, vy / vl, vz / vl, 1.6 + 1.2 * r(seed, 180 + k),
                0.05 + 0.03 * r(seed, 200 + k), k % 3 == 0 ? LILAC : FROST, 0.8 * (1.0 - smooth(a / 9.0)));
        }
    }

    /**
     * Underworld Pulse gathering at ({@code x}, {@code y}, {@code z}) (the feet), {@code age} ticks into the {@code life} it takes: the
     * summoning circle under it, soul fire spiralling in to its chest, frost drawn in with it, a ball of the underworld's cold swelling.
     */
    public static void gather(FireMesh.Sink sink, double x, double y, double z, double age, double life, int seed) {
        double u = clamp(age / life);
        circle(sink, x, y, z, 3.5, age, life + 6.0, seed);
        double cy = y + 1.2;
        for (int k = 0; k < 12; k++) {
            double ph = (u * 2.0 + r(seed, 2300 + k)) % 1.0;
            double a = k * 0.5236 + ph * 4.0;
            double rr = 5.0 * (1.0 - ph);
            double py = cy + (1.0 - ph) * 2.0 * (r(seed, 2310 + k) - 0.35);
            double tx = -Math.cos(a) - Math.sin(a) * 0.8;
            double tz = -Math.sin(a) + Math.cos(a) * 0.8;
            FireMesh.streak(sink, x + Math.cos(a) * rr, py, z + Math.sin(a) * rr, tx, 0.0, tz, 1.6, 0.09, VIOLET, 0.9 * clamp(ph * 4.0));
            FireMesh.shell(sink, x + Math.cos(a) * rr, py, z + Math.sin(a) * rr, 0.35, LILAC, 0.0, 0.4 * clamp(ph * 4.0));
        }
        for (int k = 0; k < 14; k++) {
            double ph = (u * 3.0 + r(seed, 2340 + k)) % 1.0;
            double a = r(seed, 2350 + k) * 6.283;
            double e = (r(seed, 2360 + k) - 0.3) * 1.2;
            double rr = 6.0 * (1.0 - ph);
            FireMesh.streak(sink, x + Math.cos(a) * rr, cy + e * rr * 0.4, z + Math.sin(a) * rr, -Math.cos(a), -e * 0.4, -Math.sin(a), 0.8, 0.05,
                FROST, 0.8 * clamp(ph * 3.0));
        }
        soul(sink, x, cy, z, 0.15 + 0.3 * u, 0, 1, 0, 0.2, 0.8 + 0.15 * u, 0.95, age, seed + 2380);
        FireMesh.shell(sink, x, cy, z, 0.6 + 1.2 * u, LILAC, 0.25 * u, 0.0);
    }

    /**
     * Underworld Pulse let go at ({@code x}, {@code y}, {@code z}): a dome of white shock swelling out to {@code reach} over
     * {@code spread} ticks, a wall of frost with it, a ring of soul fire thrown out on its front and the flash.
     */
    public static void pulse(FireMesh.Sink sink, double x, double y, double z, double reach, double spread, double age, double life, int seed) {
        if (age < 0.0 || age > life + HieArt.SHATTER_LIFE) {
            return;
        }
        double u = clamp(age / spread);
        double front = reach * ease(u);
        double wv = 1.0 - clamp((age - spread) / 8.0);
        if (age < 5.0) {
            FireMesh.shell(sink, x, y + 1.0, z, 1.5 + age, WHITE, 0.7 * (1.0 - age / 5.0), 0.0);
        }
        FireMesh.shell(sink, x, y + 0.5, z, front, WHITE, 0.04 * wv, 0.45 * wv);
        wall(sink, x, y, z, front, 3.0 * (1.0 - 0.5 * u), WHITE, 0.55 * wv);
        disc(sink, x, y, z, Math.max(0.0, front - 1.6), front, FROST, 0.0, 0.6 * wv);
        for (int k = 0; k < 14; k++) {
            double a = k * 0.4488 + r(seed, 2400 + k) * 0.3;
            double out = front * (0.92 + 0.06 * r(seed, 2410 + k));
            flame(sink, x + Math.cos(a) * out, y, z + Math.sin(a) * out, 2.2 * wv * (0.7 + 0.5 * r(seed, 2415 + k)), 0.5, 0.85 - 0.3 * u, wv, age,
                seed + 2420 + k * 7);
        }
    }

    // ------------------------------------------------------------------------------------------------------------ Death's Gallop's ghosts

    /** A ghost keeps one quad in this many of the creature's mesh, each grown to cover its neighbours' place. */
    public static final int GHOST_STRIDE = 3;
    static final double GHOST_GROW = 1.65;
    /** How long a ghost lasts (ticks): there at once, gone over this. */
    public static final double GHOST_LIFE = 12.0;
    static final float[] GHOST_SUN = {0.35F, 0.8F, -0.45F};

    /**
     * A ghost of the creature as it is posed: one quad in {@link #GHOST_STRIDE} of its skinned mesh ({@code pos}, {@code nrm} as
     * DragonPose.skin gives them, a part each), placed by {@code place} (the 3 by 4 matrix the creature is drawn with) and grown about
     * its middle; returns {xyz (12 a quad), shade (one a quad)}. The quads kept are picked by a hash, not in rows, so the ghost reads
     * as one smoky body rather than a stripe pattern.
     */
    public static float[][] ghostOf(DragonModel model, float[][] pos, float[][] nrm, float[] place) {
        int n = 0;
        for (int i = 0; i < model.parts.length; i++) {
            int quads = model.parts[i].quads.length / 4;
            for (int q = 0; q < quads; q++) {
                if (kept(i, q)) {
                    n++;
                }
            }
        }
        float[] xyz = new float[n * 12];
        float[] shade = new float[n];
        int o = 0;
        for (int i = 0; i < model.parts.length; i++) {
            int[] idx = model.parts[i].quads;
            float[] p = pos[i];
            float[] nn = nrm[i];
            for (int q = 0; q < idx.length / 4; q++) {
                if (!kept(i, q)) {
                    continue;
                }
                float cx = 0.0F;
                float cy = 0.0F;
                float cz = 0.0F;
                for (int c = 0; c < 4; c++) {
                    int v = idx[q * 4 + c] * 3;
                    cx += p[v] * 0.25F;
                    cy += p[v + 1] * 0.25F;
                    cz += p[v + 2] * 0.25F;
                }
                for (int c = 0; c < 4; c++) {
                    int v = idx[q * 4 + c] * 3;
                    float x = (float) (cx + (p[v] - cx) * GHOST_GROW);
                    float y = (float) (cy + (p[v + 1] - cy) * GHOST_GROW);
                    float z = (float) (cz + (p[v + 2] - cz) * GHOST_GROW);
                    xyz[o * 12 + c * 3] = place[0] * x + place[1] * y + place[2] * z + place[3];
                    xyz[o * 12 + c * 3 + 1] = place[4] * x + place[5] * y + place[6] * z + place[7];
                    xyz[o * 12 + c * 3 + 2] = place[8] * x + place[9] * y + place[10] * z + place[11];
                }
                int v0 = idx[q * 4] * 3;
                float d = nn[v0] * GHOST_SUN[0] + nn[v0 + 1] * GHOST_SUN[1] + nn[v0 + 2] * GHOST_SUN[2];
                shade[o] = Math.max(0.0F, Math.min(1.0F, d));
                o++;
            }
        }
        return new float[][] {xyz, shade};
    }

    static boolean kept(int part, int quad) {
        int h = quad * 0x9E3779B1 + part * 0x85EBCA6B;
        h ^= h >>> 15;
        h *= 0x2C1B3C6D;
        h ^= h >>> 13;
        return Math.floorMod(h, GHOST_STRIDE) == 0;
    }

    /**
     * One ghost Death's Gallop leaves behind ({@code ghost} as {@link #ghostOf} made it, offset by ({@code ox}, {@code oy}, {@code oz})
     * from where it was taken to the eye now), {@code age} ticks old: the creature's shape in the underworld's violet, shaded by the
     * same sun, its lit side lilac and its shadow near black, fading out over {@link #GHOST_LIFE}.
     */
    public static void ghost(FireMesh.Sink sink, float[][] ghost, double ox, double oy, double oz, double age) {
        if (age < 0.0 || age > GHOST_LIFE) {
            return;
        }
        double u = age / GHOST_LIFE;
        double alpha = 0.62 * (1.0 - u) * (1.0 - 0.6 * u) * Math.min(1.0, age / 1.5 + 0.4);
        if (alpha <= 0.01) {
            return;
        }
        float[] xyz = ghost[0];
        float[] shade = ghost[1];
        double[] corners = new double[12];
        int[] argb = new int[4];
        // drifts up a little and spreads as it fades
        double rise = u * 0.6;
        for (int q = 0; q < shade.length; q++) {
            double s = shade[q];
            // lit side lilac going white, shadow the underworld's violet: and whiter the fresher it is
            int rgb = s > 0.6 ? FireMesh.mix(0xA766EE, 0xE9DCFF, (s - 0.6) * 2.5) : FireMesh.mix(0x4A1E86, 0xA766EE, s / 0.6);
            rgb = FireMesh.mix(rgb, VIOLET, u * 0.6);
            int c = FireMesh.argb(alpha * (0.8 + 0.2 * s), rgb);
            for (int k = 0; k < 4; k++) {
                corners[k * 3] = xyz[q * 12 + k * 3] + ox;
                corners[k * 3 + 1] = xyz[q * 12 + k * 3 + 1] + oy + rise;
                corners[k * 3 + 2] = xyz[q * 12 + k * 3 + 2] + oz;
                argb[k] = c;
            }
            sink.quad(corners, argb);
        }
    }
}

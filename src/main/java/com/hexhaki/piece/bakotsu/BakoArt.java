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
     * The ice Absolute Zero leaves where it strikes the ground at ({@code x}, {@code y}, {@code z}): a cluster {@code size} tall snapping
     * up in a few ticks, held, then shattering at the end of its {@code life}.
     */
    public static void bloom(FireMesh.Sink sink, double x, double y, double z, double size, double age, double life, int seed) {
        if (age < 0.0 || age > life + HieArt.SHATTER_LIFE) {
            return;
        }
        if (age <= life) {
            cluster(sink, x, y, z, r(seed, 7) - 0.5, r(seed, 8) - 0.5, size, age / 5.0, 1.0, seed);
            if (age < 10.0) {
                HieArt.mist(sink, x, y + size * 0.3, z, size * (0.5 + 0.06 * age), 0.4 * (1.0 - age / 10.0), age, seed + 9);
            }
        } else {
            HieArt.shatter(sink, x, y + size * 0.4, z, size * 0.9, age - life, seed + 11);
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

    // ------------------------------------------------------------------------------------------------------------ Death's Gallop

    /**
     * A hoofprint Death's Gallop burns into the ground at ({@code x}, {@code y}, {@code z}) ({@code size} across, the hoof facing
     * {@code yaw}): frost cracking out from it and soul fire burning in it, until {@code blow} ticks in it detonates: a white flash, a
     * ball of soul fire, ice crystals bursting out of it and broken, mist.
     */
    public static void print(FireMesh.Sink sink, double x, double y, double z, double yaw, double size, double age, double blow, int seed) {
        if (age < 0.0 || age > blow + 24.0) {
            return;
        }
        if (age < blow) {
            double show = clamp(age / 3.0);
            disc(sink, x, y, z, 0.0, size, FROST, 0.75 * show, 0.0);
            disc(sink, x, y + 0.01, z, size * 0.3, size * 0.62, BLACK, 0.0, 0.7 * show);
            for (int k = 0; k < 6; k++) {
                double a = yaw + k * 1.047 + r(seed, 900 + k) * 0.5;
                fissure(sink, x, y, z, Math.cos(a), Math.sin(a), size * (0.9 + 0.8 * r(seed, 910 + k)), size * 0.07, show, 0.65, show, seed + 920 + k);
            }
            for (int k = 0; k < 3; k++) {
                double flick = (age * 0.11 + r(seed, 930 + k)) % 1.0;
                double a = k * 2.094 + r(seed, 940 + k);
                soul(sink, x + Math.cos(a) * size * 0.25, y + size * (0.25 + 0.9 * flick), z + Math.sin(a) * size * 0.25, size * 0.3 * (1.0 - 0.6 * flick),
                    0, 1, 0, 0.9, 0.82 - 0.45 * flick, show * (1.0 - flick), age, seed + 950 + k);
            }
            return;
        }
        double t = age - blow;
        double g = t / 24.0;
        if (t < 5.0) {
            FireMesh.shell(sink, x, y + size * 0.6, z, size * (1.0 + 0.5 * t), WHITE, 0.7 * (1.0 - t / 5.0), 0.0);
        }
        for (int k = 0; k < 4; k++) {
            double a = k * 1.571 + r(seed, 960 + k);
            double out = size * (0.2 + 0.8 * ease(g * 2.0));
            flame(sink, x + Math.cos(a) * out, y, z + Math.sin(a) * out, size * (2.2 + 0.8 * r(seed, 965 + k)) * snap(t / 3.0) * (1.0 - 0.5 * g),
                size * 0.32 * (1.0 - 0.4 * g), 0.95 - 0.6 * g, 1.0 - g * g, age, seed + 970 + k * 7);
        }
        if (t < 12.0) {
            for (int k = 0; k < 5; k++) {
                double a = k * 1.2566 + r(seed, 980 + k);
                double tilt = 0.5 + 0.3 * r(seed, 985 + k);
                crystal(sink, x, y, z, Math.cos(a) * Math.sin(tilt), Math.cos(tilt), Math.sin(a) * Math.sin(tilt), size * 2.2 * snap(t / 3.0),
                    size * 0.28, 1.0);
            }
        } else {
            HieArt.shatter(sink, x, y + size * 0.6, z, size * 1.1, t - 12.0, seed + 990);
        }
        HieArt.mist(sink, x, y + size * 0.4 + g, z, size * (0.8 + 1.2 * g), 0.4 * (1.0 - g), age, seed + 995);
    }

    // ------------------------------------------------------------------------------------------------------------ Hell's Stomp

    /**
     * Hell's Stomp where both hooves came down at ({@code x}, {@code y}, {@code z}): the ground broken open in glowing fissures out to
     * {@code reach}, a wall of shock racing out over {@code spread} ticks, three rings of great ice crystals thrust up as it passes
     * (held, then broken), rubble flung up out of the crater, a white flash and frost rolling after.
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
        disc(sink, x, y, z, 0.0, reach * 0.22, BLACK, 0.7 * show, 0.0);
        int cracks = 14;
        for (int k = 0; k < cracks; k++) {
            double a = k * 6.283 / cracks + r(seed, 1000 + k) * 0.35;
            double len = reach * (0.55 + 0.4 * r(seed, 1010 + k));
            fissure(sink, x, y, z, Math.cos(a), Math.sin(a), len, 0.32 + 0.25 * r(seed, 1020 + k), ease(u * 1.15), 0.95 * show, show,
                seed + 1030 + k);
        }
        double front = reach * ease(u);
        double wv = 1.0 - clamp((age - spread) / 8.0);
        wall(sink, x, y, z, front, 4.5 * (1.0 - 0.6 * u), WHITE, 0.6 * wv);
        wall(sink, x, y, z, front * 0.94, 2.2, VIOLET, 0.35 * wv);
        disc(sink, x, y, z, Math.max(0.0, front - 2.0), front, FROST, 0.0, 0.65 * wv);
        // the three rings of crystals, thrust up as the shock passes them
        double[] rings = {0.32, 0.62, 0.92};
        int[] counts = {7, 11, 15};
        for (int ring = 0; ring < 3; ring++) {
            for (int k = 0; k < counts[ring]; k++) {
                double a = k * 6.283 / counts[ring] + r(seed, 1100 + ring * 20 + k) * 0.3 + ring * 0.4;
                double rr = reach * rings[ring] * (0.92 + 0.16 * r(seed, 1150 + ring * 20 + k));
                double at = spread * ease(rings[ring]) * 0.9;
                double t = age - at;
                if (t <= 0.0) {
                    continue;
                }
                double cx = x + Math.cos(a) * rr;
                double cz = z + Math.sin(a) * rr;
                double tall = (5.5 - ring * 1.2) * (0.7 + 0.5 * r(seed, 1200 + ring * 20 + k));
                double hold = life - at - 4.0;
                if (t < hold) {
                    cluster(sink, cx, y, cz, Math.cos(a), Math.sin(a), tall, t / 4.0, 1.0, seed + 1250 + ring * 20 + k);
                } else {
                    HieArt.shatter(sink, cx, y + tall * 0.35, cz, tall * 0.45, t - hold, seed + 1300 + ring * 20 + k);
                }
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
    }

    /**
     * The hoof slam's strike at ({@code x}, {@code y}, {@code z}) facing ({@code fx}, {@code fz}): a cluster of ice thrust up ahead of
     * the hooves and broken, a ring of shock and frost, short fissures, rubble.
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
        if (age < life) {
            cluster(sink, cx, y, cz, fx, fz, size * 1.1, age / 3.5, 1.0, seed);
        } else {
            HieArt.shatter(sink, cx, y + size * 0.4, cz, size * 0.9, age - life, seed + 1);
        }
        double front = size * 2.0 * ease(u * 3.0);
        wall(sink, x, y, z, front, size * 0.8 * (1.0 - u), WHITE, 0.5 * (1.0 - clamp(u * 3.0)));
        disc(sink, x, y, z, Math.max(0.0, front - 0.8), front, FROST, 0.0, 0.55 * (1.0 - clamp(u * 3.0)));
        for (int k = 0; k < 6; k++) {
            double a = k * 1.047 + r(seed, 2000 + k) * 0.5;
            fissure(sink, x, y, z, Math.cos(a), Math.sin(a), size * (1.2 + 0.8 * r(seed, 2010 + k)), 0.18, ease(u * 4.0), 0.8, 1.0 - u * u,
                seed + 2020 + k);
        }
        rocks(sink, x, y, z, 0.5, 0.3, age, life, 10, seed + 2030);
    }

    // ------------------------------------------------------------------------------------------------------------ the human's moves

    /**
     * Frozen Impact's fan of ice from ({@code x}, {@code y}, {@code z}) along ({@code fx}, {@code fz}): five lines of crystals thrust up
     * one after another across 70 degrees out to {@code reach}, growing as they go, held, then broken; frost at their feet.
     */
    public static void fan(FireMesh.Sink sink, double x, double y, double z, double fx, double fz, double reach, double age, double life, int seed) {
        if (age < 0.0 || age > life + HieArt.SHATTER_LIFE) {
            return;
        }
        for (int line = 0; line < 5; line++) {
            double a = (line - 2) * 0.3 + (r(seed, 2100 + line) - 0.5) * 0.12;
            double ca = Math.cos(a);
            double sa = Math.sin(a);
            double lx = fx * ca - fz * sa;
            double lz = fx * sa + fz * ca;
            for (int k = 0; k < 3; k++) {
                double s = 0.32 + 0.32 * k;
                double at = k * 1.5 + Math.abs(line - 2) * 0.5;
                double t = age - at;
                if (t <= 0.0) {
                    continue;
                }
                double px = x + lx * reach * s;
                double pz = z + lz * reach * s;
                double size = (1.1 + 0.75 * k) * (0.85 + 0.3 * r(seed, 2110 + line * 3 + k));
                if (t < life - at) {
                    cluster(sink, px, y, pz, lx, lz, size, t / 3.0, 1.0, seed + 2130 + line * 3 + k);
                    if (t < 8.0) {
                        HieArt.mist(sink, px, y + 0.3, pz, size * 0.6, 0.4 * (1.0 - t / 8.0), age, seed + 2160 + line * 3 + k);
                    }
                } else {
                    HieArt.shatter(sink, px, y + size * 0.35, pz, size * 0.5, t - (life - at), seed + 2190 + line * 3 + k);
                }
            }
        }
    }

    /**
     * Phantom Rush from A to B, {@code age} ticks into the {@code ticks} it takes: three ghosts of the rusher left standing along its
     * way, a trail of soul fire burning out behind it, white streaks of speed.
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
        int puffs = Math.max(8, (int) (len * 0.9));
        for (int i = 0; i < puffs; i++) {
            double s = (i + 0.5) / puffs;
            if (s > done) {
                break;
            }
            double since = age - s * ticks;
            double burn = 1.0 - clamp(since / 18.0);
            if (burn <= 0.0) {
                continue;
            }
            double px = ax + dx * s + (r(seed, i) - 0.5) * 0.7;
            double py = ay + dy * s;
            double pz = az + dz * s + (r(seed, 100 + i) - 0.5) * 0.7;
            FireMesh.shell(sink, px, py + 1.0 + since * 0.05, pz, 0.9 + since * 0.05, VIOLET, 0.0, 0.3 * burn);
            FireMesh.shell(sink, px, py + 1.0 + since * 0.05, pz, 0.6 + since * 0.04, BLACK, 0.35 * burn, 0.0);
            if (i % 2 == 0) {
                flame(sink, px, py, pz, 1.5 * burn, 0.28, 0.8, burn, age, seed + 150 + i * 7);
            }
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

    /**
     * One of Glacial Rupture's eruptions at ({@code x}, {@code y}, {@code z}), leaning along ({@code wx}, {@code wz}): a cluster
     * {@code tall} high snapping up out of the ground with rubble and mist, held, then broken at the end of its {@code life}.
     */
    public static void erupt(FireMesh.Sink sink, double x, double y, double z, double wx, double wz, double tall, double age, double life, int seed) {
        if (age < 0.0 || age > life + HieArt.SHATTER_LIFE) {
            return;
        }
        if (age < life) {
            cluster(sink, x, y, z, wx, wz, tall, age / 3.0, 1.0, seed);
            if (age < 10.0) {
                HieArt.mist(sink, x, y + 0.4, z, tall * 0.45 * (1.0 + age * 0.08), 0.45 * (1.0 - age / 10.0), age, seed + 5);
            }
        } else {
            HieArt.shatter(sink, x, y + tall * 0.35, z, tall * 0.45, age - life, seed + 6);
        }
        for (int k = 0; k < 3; k++) {
            double a = k * 2.094 + r(seed, 2200 + k);
            fissure(sink, x, y, z, Math.cos(a), Math.sin(a), tall * 0.8, 0.14, ease(age / 4.0), 0.7, clamp((life - age) / 10.0), seed + 2210 + k);
        }
        rocks(sink, x, y, z, 0.35, 0.22, age, Math.min(life, 30.0), 6, seed + 2220);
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
     * {@code spread} ticks, a wall of frost along the ground with it, a ring of crystals thrust up halfway out, fissures, a ring of
     * soul fire thrown out and the flash.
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
        for (int k = 0; k < 10; k++) {
            double a = k * 0.628 + r(seed, 2440 + k) * 0.4;
            fissure(sink, x, y, z, Math.cos(a), Math.sin(a), reach * (0.5 + 0.35 * r(seed, 2450 + k)), 0.22, ease(u * 1.2),
                0.85 * clamp((life - age) / 12.0), clamp((life - age) / 12.0), seed + 2460 + k);
        }
        int n = 9;
        for (int k = 0; k < n; k++) {
            double a = k * 6.283 / n + r(seed, 2480 + k) * 0.35;
            double rr = reach * (0.5 + 0.12 * r(seed, 2490 + k));
            double t = age - spread * 0.45;
            if (t <= 0.0) {
                continue;
            }
            double cx = x + Math.cos(a) * rr;
            double cz = z + Math.sin(a) * rr;
            double tall = 2.4 + 1.6 * r(seed, 2500 + k);
            double hold = life - spread * 0.45 - 2.0;
            if (t < hold) {
                cluster(sink, cx, y, cz, Math.cos(a), Math.sin(a), tall, t / 3.5, 1.0, seed + 2510 + k);
            } else {
                HieArt.shatter(sink, cx, y + tall * 0.35, cz, tall * 0.45, t - hold, seed + 2520 + k);
            }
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

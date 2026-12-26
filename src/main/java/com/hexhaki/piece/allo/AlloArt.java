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
package com.hexhaki.piece.allo;

import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.gura.QuakeArt;
import com.hexhaki.piece.matter.Matter;
import com.hexhaki.piece.suna.SandMatter;

/**
 * The Ryu Ryu no Mi's moves drawn as 3D geometry (FireMesh quads, the same as every fruit's), eye-relative, by client/allo/AlloFx and
 * the previews. A predator's strikes in a warm amber light: a pair of great spectral jaws, gums of light set with bone fangs, snapping
 * shut ahead of the snout; the claws raked through the air; the tail's sweep a broad crescent of torn air, ragged where it began; the
 * roars as fronts of pressure, bowls of struck air rolling out of the jaws, or domes of it round the beast; the charge pushing a wall
 * of air ahead of the snout. Where the ground is struck it is the ground itself that breaks, in its own colours and at its own heights
 * (gura/QuakeArt's slabs), with dust of its colour and a flash of the strike's light. Nothing runs along the ground, nothing is loosed
 * from it to hang in the air, and no line is inked round anything.
 */
public final class AlloArt {
    private AlloArt() {
    }

    public static final double CLAW_LIFE = 11.0;
    public static final double BITE_LIFE = 8.0;
    public static final double SWEEP_LIFE = 13.0;
    /** One pulse of the beast's roar, and one wave of the hybrid's: either is gone this long after it stops sounding. */
    public static final double PULSE_LIFE = 14.0;
    public static final double WAVE_LIFE = 14.0;
    /** The hybrid's roar sends a wave this often (ticks) for as long as it sounds. */
    public static final int WAVE_EVERY = 3;
    public static final double SCAR_LIFE = 140.0;
    public static final double SLAM_LIFE = QuakeArt.BLOW_LIFE;
    /** Dust kicked up on its own; a footfall of the charge. */
    public static final double KICK_LIFE = 22.0;
    public static final double STOMP_LIFE = 15.0;
    public static final double IMPACT_LIFE = 9.0;
    public static final double HOWL_LIFE = 24.0;
    /** The strikes' light: a hot white heart, a warm amber glow and a deeper amber at its edge. */
    static final int CLAW_CORE = 0xFFFBF0;
    static final int CLAW_GLOW = 0xFFAE45;
    static final int CLAW_DEEP = 0xE8701E;
    /** The air struck: white with a cool edge. */
    static final int AIR = 0xF4F8FF;
    static final int AIR_EDGE = 0xC4DAEE;
    /** The jaws' gums of light, and the bone of the fangs: lit, in shade, and hot at the point. */
    static final int GUM = 0xF08A2E;
    static final int BONE = 0xFFF1D6;
    static final int BONE_SHADE = 0xC79B66;
    /** A crater's broken earth: its deepest pit and the lip thrown up round it. */
    static final int PIT = 0x3A2E24;
    static final int LIP = 0x8C7660;

    static double clamp(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }

    /** Fast out, slow to settle. */
    static double ease(double t) {
        double u = 1.0 - clamp(t);
        return 1.0 - u * u * u;
    }

    // ------------------------------------------------------------------------------------------------------ the primitives

    static final int STEPS = 20;
    static final double[] SEC = new double[(STEPS + 1) * 12];
    static final int[] SECC = new int[(STEPS + 1) * 4];

    /**
     * A blade along an ellipse's arc in the plane of ({@code ax}, {@code ay}, {@code az}) and ({@code bx}, {@code by}, {@code bz}) (unit,
     * square to each other), round ({@code cx}, {@code cy}, {@code cz}), {@code ra} out along a and {@code rb} along b, from angle
     * {@code from} to {@code to} (radians from a toward b). Its cross-section is a diamond, {@code across} wide square to the plane and
     * {@code out} wide in it, both pointed at the blade's ends and fullest {@code peak} of the way along (toward its head at {@code to}):
     * so it is a solid sickle from every side, never a line seen edge-on. Its ridges are {@code core}, its edges {@code glow}, its alpha
     * rising from {@code tail} at its start to {@code alpha} at its head.
     */
    static void blade(FireMesh.Sink sink, double cx, double cy, double cz, double ax, double ay, double az, double bx, double by, double bz,
                      double ra, double rb, double from, double to, double across, double out, double peak, int core, int glow, double tail,
                      double alpha) {
        if (alpha < 0.004 || Math.abs(to - from) < 1.0E-3) {
            return;
        }
        double nx = ay * bz - az * by;
        double ny = az * bx - ax * bz;
        double nz = ax * by - ay * bx;
        double nl = Math.max(1.0E-6, Math.sqrt(nx * nx + ny * ny + nz * nz));
        nx /= nl;
        ny /= nl;
        nz /= nl;
        for (int i = 0; i <= STEPS; i++) {
            double t = i / (double) STEPS;
            double ang = from + (to - from) * t;
            double c = Math.cos(ang);
            double s = Math.sin(ang);
            double px = cx + (ax * c * ra + bx * s * rb);
            double py = cy + (ay * c * ra + by * s * rb);
            double pz = cz + (az * c * ra + bz * s * rb);
            // the ellipse's own outward normal in the plane
            double ox = ax * c * rb + bx * s * ra;
            double oy = ay * c * rb + by * s * ra;
            double oz = az * c * rb + bz * s * ra;
            double ol = Math.max(1.0E-6, Math.sqrt(ox * ox + oy * oy + oz * oz));
            ox /= ol;
            oy /= ol;
            oz /= ol;
            double prof = t < peak ? Math.sin(Math.PI * 0.5 * t / peak) : Math.cos(Math.PI * 0.5 * (t - peak) / (1.0 - peak));
            double wn = across * 0.5 * prof;
            double wo = out * 0.5 * prof;
            int k = i * 12;
            SEC[k] = px - ox * wo;
            SEC[k + 1] = py - oy * wo;
            SEC[k + 2] = pz - oz * wo;
            SEC[k + 3] = px + nx * wn;
            SEC[k + 4] = py + ny * wn;
            SEC[k + 5] = pz + nz * wn;
            SEC[k + 6] = px + ox * wo;
            SEC[k + 7] = py + oy * wo;
            SEC[k + 8] = pz + oz * wo;
            SEC[k + 9] = px - nx * wn;
            SEC[k + 10] = py - ny * wn;
            SEC[k + 11] = pz - nz * wn;
            double a = alpha * (tail + (1.0 - tail) * t);
            // the corners in the plane carry the glow, the ones through it the core: whichever way it is seen, a bright spine
            boolean flat = out < across;
            SECC[i * 4] = FireMesh.argb(a * (flat ? 0.95 : 0.5), flat ? core : glow);
            SECC[i * 4 + 1] = FireMesh.argb(a * (flat ? 0.5 : 0.95), flat ? glow : core);
            SECC[i * 4 + 2] = SECC[i * 4];
            SECC[i * 4 + 3] = SECC[i * 4 + 1];
        }
        for (int i = 0; i < STEPS; i++) {
            int p = i * 12;
            int q = (i + 1) * 12;
            for (int f = 0; f < 4; f++) {
                int g = (f + 1) % 4;
                FireMesh.quad(sink, SEC[p + f * 3], SEC[p + f * 3 + 1], SEC[p + f * 3 + 2], SECC[i * 4 + f], SEC[p + g * 3], SEC[p + g * 3 + 1],
                    SEC[p + g * 3 + 2], SECC[i * 4 + g], SEC[q + g * 3], SEC[q + g * 3 + 1], SEC[q + g * 3 + 2], SECC[(i + 1) * 4 + g],
                    SEC[q + f * 3], SEC[q + f * 3 + 1], SEC[q + f * 3 + 2], SECC[(i + 1) * 4 + f]);
            }
        }
    }

    /**
     * A soft glow along the same kind of arc as {@link #blade}: two crossed strips, {@code across} wide square to the plane and
     * {@code out} wide in it, bright along their middle and clear at their edges.
     */
    static void haze(FireMesh.Sink sink, double cx, double cy, double cz, double ax, double ay, double az, double bx, double by, double bz,
                     double ra, double rb, double from, double to, double across, double out, int rgb, double tail, double alpha) {
        if (alpha < 0.004 || Math.abs(to - from) < 1.0E-3) {
            return;
        }
        double nx = ay * bz - az * by;
        double ny = az * bx - ax * bz;
        double nz = ax * by - ay * bx;
        double nl = Math.max(1.0E-6, Math.sqrt(nx * nx + ny * ny + nz * nz));
        nx /= nl;
        ny /= nl;
        nz /= nl;
        int steps = 14;
        double px0 = 0;
        double py0 = 0;
        double pz0 = 0;
        double ox0 = 0;
        double oy0 = 0;
        double oz0 = 0;
        double w0 = 0;
        int c0 = 0;
        for (int i = 0; i <= steps; i++) {
            double t = i / (double) steps;
            double ang = from + (to - from) * t;
            double c = Math.cos(ang);
            double s = Math.sin(ang);
            double px = cx + (ax * c * ra + bx * s * rb);
            double py = cy + (ay * c * ra + by * s * rb);
            double pz = cz + (az * c * ra + bz * s * rb);
            double ox = ax * c * rb + bx * s * ra;
            double oy = ay * c * rb + by * s * ra;
            double oz = az * c * rb + bz * s * ra;
            double ol = Math.max(1.0E-6, Math.sqrt(ox * ox + oy * oy + oz * oz));
            ox /= ol;
            oy /= ol;
            oz /= ol;
            double w = Math.sin(Math.PI * Math.min(1.0, t * 0.9 + 0.05));
            int col = FireMesh.argb(alpha * (tail + (1.0 - tail) * t), rgb);
            if (i > 0) {
                int clear = FireMesh.argb(0.0, rgb);
                for (int side = -1; side <= 1; side += 2) {
                    double e0 = across * 0.5 * w0 * side;
                    double e1 = across * 0.5 * w * side;
                    FireMesh.quad(sink, px0, py0, pz0, c0, px, py, pz, col, px + nx * e1, py + ny * e1, pz + nz * e1, clear, px0 + nx * e0,
                        py0 + ny * e0, pz0 + nz * e0, clear);
                    double f0 = out * 0.5 * w0 * side;
                    double f1 = out * 0.5 * w * side;
                    FireMesh.quad(sink, px0, py0, pz0, c0, px, py, pz, col, px + ox * f1, py + oy * f1, pz + oz * f1, clear, px0 + ox0 * f0,
                        py0 + oy0 * f0, pz0 + oz0 * f0, clear);
                }
            }
            px0 = px;
            py0 = py;
            pz0 = pz;
            ox0 = ox;
            oy0 = oy;
            oz0 = oz;
            w0 = w;
            c0 = col;
        }
    }

    /** Sparks thrown from ({@code x}, {@code y}, {@code z}) along ({@code vx}, {@code vy}, {@code vz}) spread by {@code spread}, falling. */
    static void sparks(FireMesh.Sink sink, double x, double y, double z, double vx, double vy, double vz, double speed, double spread, int count,
                       double length, int rgb, double age, double life, int seed) {
        if (age < 0.0 || age > life) {
            return;
        }
        double fade = clamp(1.0 - age / life);
        for (int i = 0; i < count; i++) {
            double sp = speed * (0.55 + 0.7 * FireMesh.rand(seed, i));
            double ux = vx + (FireMesh.rand(seed, i + 40) - 0.5) * 2.0 * spread;
            double uy = vy + (FireMesh.rand(seed, i + 80) - 0.4) * 2.0 * spread;
            double uz = vz + (FireMesh.rand(seed, i + 120) - 0.5) * 2.0 * spread;
            double ul = Math.max(1.0E-6, Math.sqrt(ux * ux + uy * uy + uz * uz));
            ux = ux / ul * sp;
            uy = uy / ul * sp;
            uz = uz / ul * sp;
            double drag = (1.0 - Math.exp(-age * 0.25)) / 0.25;
            double px = x + ux * drag;
            double py = y + uy * drag - 0.012 * age * age;
            double pz = z + uz * drag;
            double slow = Math.exp(-age * 0.25);
            FireMesh.streak(sink, px, py, pz, ux * slow, uy * slow - 0.024 * age, uz * slow, length * (0.6 + 0.6 * FireMesh.rand(seed, i + 160)),
                length * 0.07, rgb, fade);
        }
    }

    /** The dust of the last few grounds struck, by their colour. */
    private static final int[] EARTHS = new int[6];
    private static final Matter[] DUSTS = new Matter[6];
    private static int earths;

    /** Dry dust of the ground {@code rgb}: nine tones of it, from its shade to nearly white. */
    static Matter earth(int rgb) {
        for (int k = 0; k < DUSTS.length; k++) {
            if (DUSTS[k] != null && EARTHS[k] == rgb) {
                return DUSTS[k];
            }
        }
        int dry = FireMesh.mix(rgb, 0xCDB898, 0.6);
        int dark = FireMesh.mix(dry, 0x4A3C2E, 0.62);
        int pale = FireMesh.mix(dry, 0xFFF6E4, 0.72);
        int[] tones = new int[9];
        for (int k = 0; k < 9; k++) {
            tones[k] = k < 5 ? FireMesh.mix(dark, dry, k / 5.0) : FireMesh.mix(dry, pale, (k - 5) / 3.0);
        }
        earths = (earths + 1) % DUSTS.length;
        EARTHS[earths] = rgb;
        DUSTS[earths] = new Matter(tones);
        return DUSTS[earths];
    }

    /** One cloud of dust, {@code u} (0 to 1) of its time gone: it swells, tears apart from inside and is gone. */
    private static void cloud(FireMesh.Sink sink, Matter of, double x, double y, double z, double big, double u, double time, int seed) {
        double was = FireMesh.quality;
        FireMesh.quality = was * 0.55; // many of them at once, each in motion: a coarser cut is enough
        SandMatter.cloud(of, sink, x, y, z, big, 0.82, 4.5 + 0.9 * u, Matter.smooth((u - 0.25) / 0.75), 0.95 * Math.min(1.0, 2.6 * (1.0 - u)), time, seed);
        FireMesh.quality = was;
    }

    static final int BANK = 40;
    private static final double[][] ROWS = {{0.0, -0.05, 0.55, 2.0}, {0.34, 0.3, 1.0, 4.6}, {0.22, 0.68, 0.62, 6.4}, {-0.12, 1.0, 0.0, 7.4}};

    /**
     * A bank of dust of the ground {@code rgb} standing round ({@code x}, {@code y}, {@code z}) {@code out} blocks away, {@code tall} high: rolled in
     * lobes, dark at its foot, pale and thin along its torn top; from the angle {@code from} on over {@code sweep} radians.
     */
    static void bank(FireMesh.Sink sink, double x, double y, double z, double out, double tall, int rgb, double alpha, double time, int seed,
                     double from, double sweep) {
        if (alpha < 0.01 || out < 0.2 || sweep < 0.05) {
            return;
        }
        Matter of = earth(rgb);
        boolean whole = sweep >= Math.PI * 2.0 - 0.01;
        int n = (int) Math.max(8, Math.round((FireMesh.quality < 0.6 ? BANK * 0.6 : BANK) * Math.min(1.0, sweep / (Math.PI * 2.0))));
        double[] was = new double[12];
        int[] wasC = new int[4];
        double[] is = new double[12];
        int[] isC = new int[4];
        for (int i = 0; i <= n; i++) {
            double a = from + sweep * (whole && i == n ? 0 : i) / n;
            double lobe = Math.abs(Math.sin(a * 4.0 + seed * 1.9 + time * 0.05)) * 0.6 + Math.abs(Math.sin(a * 7.0 - seed * 1.1 - time * 0.08)) * 0.4;
            double high = tall * (0.45 + 0.75 * lobe);
            double there = alpha * (whole ? 1.0 : Math.min(1.0, 6.0 * i / n * (1.0 - (double) i / n) + (i == n ? 0.0 : 0.1)));
            for (int r = 0; r < 4; r++) {
                double[] row = ROWS[r];
                double d = out + tall * (row[0] + 0.35 * (lobe - 0.4));
                is[r * 3] = x + Math.cos(a) * d;
                is[r * 3 + 1] = y + high * row[1];
                is[r * 3 + 2] = z + Math.sin(a) * d;
                isC[r] = of.light(row[3] - 1.6 * (1.0 - lobe), there * row[2]);
            }
            if (i > 0) {
                for (int r = 0; r < 3; r++) {
                    int p = r * 3;
                    FireMesh.quad(sink, was[p], was[p + 1], was[p + 2], wasC[r], was[p + 3], was[p + 4], was[p + 5], wasC[r + 1], is[p + 3], is[p + 4], is[p + 5],
                        isC[r + 1], is[p], is[p + 1], is[p + 2], isC[r]);
                }
            }
            double[] sw = was;
            was = is;
            is = sw;
            int[] sc = wasC;
            wasC = isC;
            isC = sc;
        }
    }

    /** Banks of the ground's dust rolling out one behind another to {@code reach}, {@code tall} high at first, settling over {@code life} ticks. */
    static void rolled(FireMesh.Sink sink, double x, double y, double z, double reach, double tall, int rgb, double alpha, double age, double life,
                       int seed) {
        for (int k = 0; k < 3; k++) {
            double u = clamp((age - 1.2 * k) / (life - 2.0 * k));
            if (u <= 0.0 || u >= 1.0) {
                continue;
            }
            double out = reach * (1.0 - 0.27 * k) * (1.0 - Math.pow(1.0 - u, 2.6));
            bank(sink, x, y, z, 0.3 + out, tall * (1.0 + 0.22 * k) * Math.min(1.0, 0.3 + 4.0 * u) * (1.0 - 0.35 * u), rgb, alpha * Math.pow(1.0 - u, 0.8),
                age + 7.0 * k, seed + 3 * k, k * 1.3, Math.PI * 2.0);
        }
    }

    /**
     * Dust of the ground {@code rgb} kicked up all round ({@code x}, {@code y}, {@code z}): clouds of it billowing up and out to
     * {@code radius}, each {@code size} big, torn apart as they settle.
     */
    static void clouds(FireMesh.Sink sink, double x, double y, double z, double radius, double size, int count, int rgb, double age, double life,
                       int seed) {
        if (age < 0.2 || age > life) {
            return;
        }
        int n = Matter.count(count, 3);
        Matter of = earth(rgb);
        for (int i = 0; i < n; i++) {
            int s = seed * 17 + i;
            double u = clamp(age / (life * (0.7 + 0.3 * FireMesh.rand(s, 5))));
            double a = Math.PI * 2.0 * (i + 0.7 * FireMesh.rand(s, 1)) / n;
            double r = radius * (0.6 + 0.4 * FireMesh.rand(s, 2)) * (0.3 + 0.8 * ease(u * 1.5));
            double big = size * (0.7 + 0.55 * FireMesh.rand(s, 3)) * (0.35 + 0.85 * ease(u * 1.7));
            cloud(sink, of, x + Math.cos(a) * r, y + big * (0.35 + 0.55 * u), z + Math.sin(a) * r, big, u, age, s);
        }
    }

    /** Rays of light out of ({@code x}, {@code y}, {@code z}), mostly upward, shooting out and fading. */
    static void rays(FireMesh.Sink sink, double x, double y, double z, double length, double width, double lean, int count, int rgb, double age,
                     double life, int seed) {
        if (age < 0.0 || age > life) {
            return;
        }
        double u = age / life;
        for (int i = 0; i < count; i++) {
            double a = Math.PI * 2.0 * (i + FireMesh.rand(seed, i + 200)) / count;
            double el = Math.toRadians(90.0 - lean * (0.4 + 0.6 * FireMesh.rand(seed, i + 210)));
            FireMesh.ray(sink, x, y, z, Math.cos(a) * Math.cos(el), Math.sin(el), Math.sin(a) * Math.cos(el),
                length * (0.6 + 0.5 * FireMesh.rand(seed, i + 220)) * ease(u * 3.0), width, 0, 0.0, rgb, 0.9 * (1.0 - u));
        }
    }

    /** One step of a front of struck air: how many round, how many out from its middle. */
    static final int FRONT_ROUND = 26;
    static final int FRONT_OUT = 5;
    private static final double[] FP = new double[(FRONT_OUT + 1) * (FRONT_ROUND + 1) * 3];
    private static final int[] FC = new int[(FRONT_OUT + 1) * (FRONT_ROUND + 1)];

    /**
     * A front of struck air: a bowl of it, part of a ball {@code r} round ({@code x}, {@code y}, {@code z}), {@code half} radians either side
     * of ({@code dx}, {@code dy}, {@code dz}) (unit): near clear in its middle, ridged, and brightest at its torn rim, which curls back
     * {@code lip} of its size. {@code rgb} its light, {@code hot} its rim's.
     */
    static void front(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double r, double half, double lip, int rgb,
                      int hot, double alpha, int seed) {
        if (alpha < 0.01 || r < 0.05) {
            return;
        }
        double flat = Math.sqrt(dx * dx + dz * dz);
        double sx = flat < 1.0E-4 ? 1.0 : -dz / flat;
        double sz = flat < 1.0E-4 ? 0.0 : dx / flat;
        double ux = dy * sz;
        double uy = dz * sx - dx * sz;
        double uz = -dy * sx;
        int round = FireMesh.quality < 0.6 ? FRONT_ROUND / 2 : FRONT_ROUND;
        for (int i = 0; i <= FRONT_OUT; i++) {
            double v = i / (double) FRONT_OUT;
            for (int k = 0; k <= round; k++) {
                double a = Math.PI * 2.0 * (k % round) / round;
                double torn = 1.0 + 0.06 * Math.sin(a * 2.0 + seed * 1.7) + 0.045 * Math.sin(a * 3.0 - seed * 2.3);
                double off = half * v * (1.0 + (torn - 1.0) * v);
                double rr = r * (1.0 - lip * v * v * v * v);
                double c = Math.cos(off) * rr;
                double s = Math.sin(off) * rr;
                double px = sx * Math.cos(a) + ux * Math.sin(a);
                double py = uy * Math.sin(a);
                double pz = sz * Math.cos(a) + uz * Math.sin(a);
                int at = (i * (FRONT_ROUND + 1) + k) * 3;
                FP[at] = x + dx * c + px * s;
                FP[at + 1] = y + dy * c + py * s;
                FP[at + 2] = z + dz * c + pz * s;
                double ridge = i == FRONT_OUT ? 0.0 : i == FRONT_OUT - 1 ? 0.95 : i == 2 ? 0.34 : 0.12 + 0.06 * i;
                FC[at / 3] = FireMesh.argb(alpha * ridge * (0.8 + 0.4 * (torn - 0.9)), i >= FRONT_OUT - 1 ? hot : rgb);
            }
        }
        for (int i = 0; i < FRONT_OUT; i++) {
            for (int k = 0; k < round; k++) {
                grid(sink, i * (FRONT_ROUND + 1) + k, (i + 1) * (FRONT_ROUND + 1) + k);
            }
        }
    }

    private static void grid(FireMesh.Sink sink, int a, int b) {
        FireMesh.quad(sink, FP[a * 3], FP[a * 3 + 1], FP[a * 3 + 2], FC[a], FP[a * 3 + 3], FP[a * 3 + 4], FP[a * 3 + 5], FC[a + 1], FP[b * 3 + 3],
            FP[b * 3 + 4], FP[b * 3 + 5], FC[b + 1], FP[b * 3], FP[b * 3 + 1], FP[b * 3 + 2], FC[b]);
    }

    /**
     * A dome of struck air standing on the ground round ({@code x}, {@code y}, {@code z}), {@code r} out and {@code tall} of that high: thick at
     * its foot, a ridge part of the way up, clear at its crown, its foot torn.
     */
    static void dome(FireMesh.Sink sink, double x, double y, double z, double r, double tall, int rgb, int hot, double alpha, int seed) {
        if (alpha < 0.01 || r < 0.05) {
            return;
        }
        int round = FireMesh.quality < 0.6 ? FRONT_ROUND / 2 : FRONT_ROUND;
        for (int i = 0; i <= FRONT_OUT; i++) {
            double v = i / (double) FRONT_OUT;
            double el = v * v * 0.5 * Math.PI * 0.8 + 0.1 * v;
            for (int k = 0; k <= round; k++) {
                double a = Math.PI * 2.0 * (k % round) / round;
                double torn = 1.0 + 0.03 * Math.sin(a * 3.0 + seed * 1.3) + 0.02 * Math.sin(a * 4.0 - seed);
                double out = r * Math.cos(el) * torn;
                int at = (i * (FRONT_ROUND + 1) + k) * 3;
                FP[at] = x + Math.cos(a) * out;
                FP[at + 1] = y - 0.2 + r * tall * Math.sin(el) * (0.85 + 1.5 * (torn - 1.0));
                FP[at + 2] = z + Math.sin(a) * out;
                double ridge = i == 0 ? 0.55 : i == 1 ? 0.95 : i == 2 ? 0.4 : i == 3 ? 0.28 : i == 4 ? 0.12 : 0.0;
                FC[at / 3] = FireMesh.argb(alpha * ridge, i <= 1 ? hot : rgb);
            }
        }
        for (int i = 0; i < FRONT_OUT; i++) {
            for (int k = 0; k < round; k++) {
                grid(sink, i * (FRONT_ROUND + 1) + k, (i + 1) * (FRONT_ROUND + 1) + k);
            }
        }
    }

    static final int BANDS = 9;
    static final int CUTS = 16;

    /**
     * Air torn along an arc in the plane of a and b (unit, square to each other) round ({@code cx}, {@code cy}, {@code cz}), {@code radius}
     * out, from angle {@code from} to {@code to} (its head): one broad crescent {@code width} wide square to the plane, bowed
     * {@code bulge} outward, full just behind its head and drawn to nothing behind; cut in bands, each torn off at its own length, so its
     * start is ragged; a white heart, {@code glow} out to its edges.
     */
    static void crescent(FireMesh.Sink sink, double cx, double cy, double cz, double ax, double ay, double az, double bx, double by, double bz,
                         double radius, double from, double to, double width, double bulge, int heart, int glow, double alpha, int seed) {
        if (alpha < 0.01 || Math.abs(to - from) < 1.0E-3) {
            return;
        }
        double nx = ay * bz - az * by;
        double ny = az * bx - ax * bz;
        double nz = ax * by - ay * bx;
        int cuts = FireMesh.quality < 0.6 ? CUTS * 2 / 3 : CUTS;
        for (int k = 0; k < BANDS; k++) {
            double v0 = -1.0 + 2.0 * k / BANDS;
            double v1 = -1.0 + 2.0 * (k + 1) / BANDS;
            double mid = Math.abs(v0 + v1) * 0.5;
            // the outer bands are the shorter; no two begin together
            double long0 = (1.0 - 0.5 * mid * mid) * (0.62 + 0.38 * FireMesh.rand(seed, 500 + k));
            double f = to - (to - from) * long0;
            int inner = FireMesh.mix(heart, glow, Math.min(1.0, mid * 1.35));
            double px0 = 0;
            double py0 = 0;
            double pz0 = 0;
            double qx0 = 0;
            double qy0 = 0;
            double qz0 = 0;
            int c0 = 0;
            for (int i = 0; i <= cuts; i++) {
                double t = i / (double) cuts;
                double ang = f + (to - f) * t;
                double whole = (ang - from) / (to - from);
                double fat = Math.pow(Math.max(0.0, whole), 0.6) * (whole > 0.86 ? Math.sqrt(Math.max(0.0, (1.0 - whole) / 0.14)) : 1.0);
                double c = Math.cos(ang);
                double s = Math.sin(ang);
                double r0 = radius + bulge * (1.0 - v0 * v0) * fat;
                double r1 = radius + bulge * (1.0 - v1 * v1) * fat;
                double w0 = v0 * width * 0.5 * fat;
                double w1 = v1 * width * 0.5 * fat;
                double px = cx + (ax * c + bx * s) * r0 + nx * w0;
                double py = cy + (ay * c + by * s) * r0 + ny * w0;
                double pz = cz + (az * c + bz * s) * r0 + nz * w0;
                double qx = cx + (ax * c + bx * s) * r1 + nx * w1;
                double qy = cy + (ay * c + by * s) * r1 + ny * w1;
                double qz = cz + (az * c + bz * s) * r1 + nz * w1;
                int col = FireMesh.argb(alpha * Math.pow(t, 0.7) * (0.95 - 0.35 * mid), FireMesh.mix(glow, inner, t));
                if (i > 0) {
                    FireMesh.quad(sink, px0, py0, pz0, c0, px, py, pz, col, qx, qy, qz, col, qx0, qy0, qz0, c0);
                }
                px0 = px;
                py0 = py;
                pz0 = pz;
                qx0 = qx;
                qy0 = qy;
                qz0 = qz;
                c0 = col;
            }
        }
    }

    /** A height off the ground's list ({@code heights} null: level; not a number: none there). */
    private static double height(double[] heights, int k) {
        return heights == null ? 0.0 : k < heights.length ? heights[k] : Double.NaN;
    }

    private static int colour(int[] ground, int k) {
        return ground == null || k >= ground.length || ground[k] == 0 ? 0x7A6A55 : ground[k];
    }

    /** A burst of shock at ({@code x}, {@code y}, {@code z}) facing ({@code ux}, {@code uy}, {@code uz}): a flash, a shell and rings. */
    static void burst(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double size, double age, double life) {
        if (age < 0.0 || age > life) {
            return;
        }
        double u = age / life;
        double grow = ease(u * 1.6);
        if (age < 2.5) {
            // the flash: a white-hot ball, gone at once
            double f = 1.0 - age / 2.5;
            FireMesh.shell(sink, x, y, z, size * (0.12 + 0.2 * (1.0 - f)), CLAW_CORE, 0.9 * f, 0.4 * f);
            FireMesh.shell(sink, x, y, z, size * (0.25 + 0.3 * (1.0 - f)), CLAW_GLOW, 0.3 * f, 0.0);
        }
        FireMesh.shell(sink, x, y, z, size * (0.25 + 0.6 * grow), AIR, 0.02 * (1.0 - u), 0.3 * (1.0 - u));
        FireMesh.ring(sink, x, y, z, ux, uy, uz, size * (0.35 + 1.15 * grow), size * 0.22, size * 0.12, AIR, 0.85 * (1.0 - u));
        FireMesh.ring(sink, x, y, z, ux, uy, uz, size * (0.2 + 0.75 * ease(u * 2.2)), size * 0.1, -size * 0.06, CLAW_CORE, 0.8 * (1.0 - u));
    }

    // ------------------------------------------------------------------------------------------------------ the claws

    /**
     * A claw's stroke through ({@code x}, {@code y}, {@code z}) as the body strikes along ({@code dx}, {@code dy}, {@code dz}) (unit):
     * three blades raked side by side across the front, drawn toward the body's right turned {@code tilt} degrees up from level (140:
     * rising toward the left; 90: the arms crossed, two strokes in an X coming down), {@code reach} long; drawn in over 2.5 ticks, closing
     * up behind their heads and gone by {@link #CLAW_LIFE}; a burst of torn air and sparks off their end. {@code charge} (0 to 1) makes
     * it bolder.
     */
    public static void claw(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double tilt, double reach,
                            double charge, double age, int seed) {
        if (age < 0.0 || age > CLAW_LIFE) {
            return;
        }
        if (Math.abs(tilt - 90.0) < 1.0) {
            // the crossed arms coming down: two strokes from above, out of the upper corners to the lower ones
            stroke(sink, x, y, z, dx, dy, dz, -45.0, reach, charge, age, seed);
            stroke(sink, x, y, z, dx, dy, dz, -135.0, reach, charge, age - 0.6, seed + 11);
            return;
        }
        stroke(sink, x, y, z, dx, dy, dz, tilt, reach, charge, age, seed);
    }

    static void stroke(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double tilt, double reach,
                       double charge, double age, int seed) {
        if (age < 0.0) {
            return;
        }
        // the side (level, to the right of the way) and up square to the way
        double sx = -dz;
        double sz = dx;
        double sl = Math.max(1.0E-6, Math.sqrt(sx * sx + sz * sz));
        sx /= sl;
        sz /= sl;
        double ux = dy * sz;
        double uy = dz * sx - dx * sz;
        double uz = -dy * sx;
        double ul = Math.max(1.0E-6, Math.sqrt(ux * ux + uy * uy + uz * uz));
        ux /= ul;
        uy /= ul;
        uz /= ul;
        if (uy < 0.0) {
            ux = -ux;
            uy = -uy;
            uz = -uz;
        }
        double t = Math.toRadians(tilt);
        // the stroke's own line across the front, and the axis the three blades stand apart along
        double lx = sx * Math.cos(t) + ux * Math.sin(t);
        double ly = uy * Math.sin(t);
        double lz = sz * Math.cos(t) + uz * Math.sin(t);
        double nx = -sx * Math.sin(t) + ux * Math.cos(t);
        double ny = uy * Math.cos(t);
        double nz = -sz * Math.sin(t) + uz * Math.cos(t);
        double scale = reach / 3.2;
        double radius = reach * 0.72;
        double half = Math.asin(Math.min(0.95, reach * 0.5 / radius));
        double head = ease(age / 2.5);
        double fade = 1.0 - clamp((age - 4.0) / (CLAW_LIFE - 4.0));
        double bold = 0.85 + 0.4 * charge;
        // the arc bulges toward the way: its centre behind the point
        double cx = x - dx * radius * 0.92;
        double cy = y - dy * radius * 0.92;
        double cz = z - dz * radius * 0.92;
        double to = -half + 2.0 * half * head;
        // the tail follows the head in, then closes up behind it
        double from = Math.max(-half, to - 2.0 * half * 0.9) + 2.0 * half * 0.85 * clamp((age - 3.0) / (CLAW_LIFE - 3.0));
        from = Math.min(from, to - 0.02);
        haze(sink, cx, cy, cz, dx, dy, dz, lx, ly, lz, radius, radius, from, to, 1.15 * scale * bold, 0.35 * scale, CLAW_GLOW, 0.05,
            0.3 * fade);
        for (int k = -1; k <= 1; k++) {
            double off = k * 0.3 * scale;
            double ox = cx + nx * off;
            double oy = cy + ny * off;
            double oz = cz + nz * off;
            double r = radius + Math.abs(k) * 0.05 * scale;
            double length = k == 0 ? 1.0 : 0.92;
            double f0 = to - (to - from) * length;
            blade(sink, ox, oy, oz, dx, dy, dz, lx, ly, lz, r, r, f0, to, 0.24 * scale * bold, 0.1 * scale * bold, 0.72, CLAW_CORE, CLAW_DEEP,
                0.1, 0.97 * fade);
        }
        // the air torn open behind the rake
        crescent(sink, cx, cy, cz, dx, dy, dz, lx, ly, lz, radius - 0.12 * scale, from, to, 1.7 * scale * bold, 0.12 * scale, 0xFFF3DC, CLAW_GLOW,
            0.42 * fade, seed);
        // the burst of torn air and the sparks off the stroke's end, as it is drawn through
        double ex = cx + (dx * Math.cos(half) + lx * Math.sin(half)) * radius;
        double ey = cy + (dy * Math.cos(half) + ly * Math.sin(half)) * radius;
        double ez = cz + (dz * Math.cos(half) + lz * Math.sin(half)) * radius;
        double tx = -dx * Math.sin(half) + lx * Math.cos(half);
        double ty = -dy * Math.sin(half) + ly * Math.cos(half);
        double tz = -dz * Math.sin(half) + lz * Math.cos(half);
        burst(sink, ex, ey, ez, tx, ty, tz, 0.55 * scale * bold, age - 2.2, 7.0);
        sparks(sink, ex, ey, ez, tx + dx * 0.4, ty + dy * 0.4 + 0.15, tz + dz * 0.4, 0.42 * scale, 0.45, 14, 0.55 * scale, CLAW_GLOW,
            age - 1.8, 9.0, seed);
    }

    // ------------------------------------------------------------------------------------------------------ the jaws

    /** How far a jaw opens (radians) and when the two have shut (ticks). */
    static final double GAPE = 0.95;
    static final double SHUT = 2.6;
    static final int FANGS = 11;

    /**
     * A pair of great spectral jaws at ({@code x}, {@code y}, {@code z}) as the head goes along ({@code dx}, {@code dz}), {@code size} long:
     * an upper and a lower gum of amber light set with bone fangs, thrown wide open round the snout and snapped shut within
     * {@link #SHUT} ticks, the fangs of one between the other's; there they hold a moment, the air struck out of them in a ring, sparks of
     * their light thrown on, and burn out.
     */
    public static void bite(FireMesh.Sink sink, double x, double y, double z, double dx, double dz, double size, double age, int seed) {
        if (age < 0.0 || age > BITE_LIFE) {
            return;
        }
        double l = Math.max(1.0E-6, Math.sqrt(dx * dx + dz * dz));
        double fx = dx / l;
        double fz = dz / l;
        double rx = -fz;
        double rz = fx;
        double u = clamp(age / SHUT);
        // slow to start, slammed home
        double open = GAPE * (1.0 - u * u * u) + 0.035;
        double shown = clamp(age / 0.7);
        double gone = clamp((age - SHUT - 0.4) / (BITE_LIFE - SHUT - 0.4));
        double alpha = shown * (1.0 - gone) * (1.0 - gone);
        // the hinge a little behind the mouth, so the jaws close on what the mouth does
        double hx = x - fx * size * 0.35;
        double hz = z - fz * size * 0.35;
        double wide = size * 0.42;
        for (int jaw = -1; jaw <= 1; jaw += 2) {
            double ang = jaw * open;
            double ax = fx * Math.cos(ang);
            double ay = Math.sin(ang);
            double az = fz * Math.cos(ang);
            double px = -fx * Math.sin(ang) * jaw;
            double py = Math.cos(ang) * jaw;
            double pz = -fz * Math.sin(ang) * jaw;
            double lift = size * 0.07;
            gum(sink, hx + px * lift, y + py * lift, hz + pz * lift, ax, ay, az, rx, rz, px, py, pz, size, wide * (jaw > 0 ? 1.0 : 0.9), size * 0.13,
                alpha * 0.92);
            for (int i = 0; i < FANGS; i++) {
                // the lower jaw's fangs stand in the upper's gaps
                double t = -0.46 * Math.PI + 0.92 * Math.PI * (i + (jaw > 0 ? 0.0 : 0.5)) / FANGS;
                double c = Math.cos(t);
                double s = Math.sin(t);
                double w = wide * (jaw > 0 ? 1.0 : 0.9);
                double bx = hx + ax * c * size + rx * s * w;
                double by = y + ay * c * size;
                double bz = hz + az * c * size + rz * s * w;
                double tall = size * (0.17 + 0.09 * FireMesh.rand(seed + jaw * 5, i)) * (0.75 + 0.45 * Math.abs(c)) * (jaw > 0 ? 1.1 : 0.9);
                // straight at the other jaw, raked back toward the throat
                fang(sink, bx, by, bz, -px - ax * 0.12, -py - ay * 0.12, -pz - az * 0.12, -ax, -ay, -az, rx, rz, tall, tall * 0.24, alpha);
            }
        }
        double struck = age - SHUT + 0.3;
        double mx = x + fx * size * 0.45;
        double mz = z + fz * size * 0.45;
        if (struck >= 0.0) {
            double v = clamp(struck / 6.0);
            // the air bitten out from between them: a ring lying the way they shut, a front thrown on ahead, a flash between the fangs
            FireMesh.ring(sink, mx, y, mz, 0.0, 1.0, 0.0, size * (0.45 + 0.75 * ease(v)), size * 0.2, size * 0.1, 0xFFF3DC, 0.85 * (1.0 - v));
            front(sink, x, y, z, fx, 0.0, fz, size * (0.8 + 0.8 * ease(v)), 0.75, 0.2, CLAW_GLOW, 0xFFF3DC, 0.6 * (1.0 - v), seed);
            if (struck < 2.4) {
                double f = 1.0 - struck / 2.4;
                FireMesh.shell(sink, mx, y, mz, size * (0.2 + 0.2 * (1.0 - f)), CLAW_CORE, 0.85 * f, 0.4 * f);
            }
        }
        sparks(sink, mx, y, mz, fx, 0.15, fz, 0.2 + 0.16 * size, 0.7, 16, 0.3 + 0.24 * size, CLAW_GLOW, struck, 8.0, seed);
    }

    private static final double[] GUMS = new double[15 * 12];

    /**
     * One gum: a thick horseshoe of light round the front of the ellipse ({@code size} ahead along a, {@code wide} to either side), {@code thick}
     * through, square in section; p points away from the other jaw. Its bared side burns, its back falls into shade.
     */
    private static void gum(FireMesh.Sink sink, double x, double y, double z, double ax, double ay, double az, double rx, double rz, double px,
                            double py, double pz, double size, double wide, double thick, double alpha) {
        int steps = 14;
        for (int i = 0; i <= steps; i++) {
            double t = -0.5 * Math.PI + Math.PI * i / steps;
            double c = Math.cos(t);
            double s = Math.sin(t);
            double fat = thick * (0.7 + 0.5 * c);
            for (int k = 0; k < 4; k++) {
                double out = 1.0 + ((k & 1) == 0 ? -1.0 : 1.0) * fat / size;
                double up = ((k & 2) == 0 ? -0.45 : 1.0) * fat;
                double e = (k & 2) == 0 ? 1.0 : 0.94;
                int at = i * 12 + k * 3;
                GUMS[at] = x + (ax * c * size + rx * s * wide) * out * e + px * up;
                GUMS[at + 1] = y + ay * c * size * out * e + py * up;
                GUMS[at + 2] = z + (az * c * size + rz * s * wide) * out * e + pz * up;
            }
        }
        int hot = FireMesh.argb(alpha, 0xFFC36A);
        int lit = FireMesh.argb(alpha, GUM);
        int deep = FireMesh.argb(alpha, 0xB4501A);
        for (int i = 0; i < steps; i++) {
            int p = i * 12;
            int q = p + 12;
            side(sink, p, q, 0, 1, hot, hot);
            side(sink, p, q, 1, 3, hot, lit);
            side(sink, p, q, 3, 2, lit, deep);
            side(sink, p, q, 2, 0, deep, hot);
        }
    }

    private static void side(FireMesh.Sink sink, int p, int q, int a, int b, int ca, int cb) {
        a *= 3;
        b *= 3;
        FireMesh.quad(sink, GUMS[p + a], GUMS[p + a + 1], GUMS[p + a + 2], ca, GUMS[q + a], GUMS[q + a + 1], GUMS[q + a + 2], ca, GUMS[q + b],
            GUMS[q + b + 1], GUMS[q + b + 2], cb, GUMS[p + b], GUMS[p + b + 1], GUMS[p + b + 2], cb);
    }

    /**
     * A fang from ({@code x}, {@code y}, {@code z}) along v, {@code tall} high and {@code wide} at its root, bent back along b: solid bone, lit
     * on one face, in shade on the other, hot at its point.
     */
    private static void fang(FireMesh.Sink sink, double x, double y, double z, double vx, double vy, double vz, double bx, double by, double bz,
                             double rx, double rz, double tall, double wide, double alpha) {
        int root = FireMesh.argb(alpha, FireMesh.mix(GUM, BONE, 0.45));
        int lit = FireMesh.argb(alpha, BONE);
        int shade = FireMesh.argb(alpha, BONE_SHADE);
        int tip = FireMesh.argb(alpha, 0xFFFFFF);
        double mx = x + vx * tall * 0.55 + bx * tall * 0.05;
        double my = y + vy * tall * 0.55 + by * tall * 0.05;
        double mz = z + vz * tall * 0.55 + bz * tall * 0.05;
        double tx = x + vx * tall + bx * tall * 0.2;
        double ty = y + vy * tall + by * tall * 0.2;
        double tz = z + vz * tall + bz * tall * 0.2;
        for (int k = 0; k < 4; k++) {
            // its four corners: ahead, right, behind, left
            double c0 = k == 0 ? -1.0 : k == 2 ? 1.0 : 0.0;
            double s0 = k == 1 ? 1.0 : k == 3 ? -1.0 : 0.0;
            double c1 = k == 3 ? -1.0 : k == 1 ? 1.0 : 0.0;
            double s1 = k == 0 ? 1.0 : k == 2 ? -1.0 : 0.0;
            int body = k == 0 || k == 3 ? lit : shade;
            double w = wide;
            double m = wide * 0.62;
            FireMesh.quad(sink, x + (bx * c0) * w + rx * s0 * w, y + by * c0 * w, z + (bz * c0) * w + rz * s0 * w, root, x + bx * c1 * w + rx * s1 * w,
                y + by * c1 * w, z + bz * c1 * w + rz * s1 * w, root, mx + bx * c1 * m + rx * s1 * m, my + by * c1 * m, mz + bz * c1 * m + rz * s1 * m, body,
                mx + bx * c0 * m + rx * s0 * m, my + by * c0 * m, mz + bz * c0 * m + rz * s0 * m, body);
            FireMesh.quad(sink, mx + bx * c0 * m + rx * s0 * m, my + by * c0 * m, mz + bz * c0 * m + rz * s0 * m, body, mx + bx * c1 * m + rx * s1 * m,
                my + by * c1 * m, mz + bz * c1 * m + rz * s1 * m, body, tx, ty, tz, tip, tx, ty, tz, tip);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the tail

    /** How long the tail takes once round (ticks). */
    static final double ROUND = 3.6;

    /**
     * The tail's sweep round the body at ({@code x}, {@code y}, {@code z}) (the feet) facing ({@code dx}, {@code dz}): a broad crescent of torn
     * air, as tall as the tail is thick and more, run round the body at the tail's reach ({@code radius}) and height ({@code height}
     * over the feet) with the tail itself, from the right across the front and the left to behind ({@code left}: the other way round); ragged behind, a second one inside it warm with the
     * strike's light; dust of the ground ({@code rgb}; 0: nothing under it) thrown out as its head goes by. {@code upward}: the return,
     * the same swung up through the front and over the head, a front of struck air thrown up off its top.
     */
    public static void sweep(FireMesh.Sink sink, double x, double y, double z, double dx, double dz, double radius, double height, boolean upward,
                             boolean left, int rgb, double age, int seed) {
        if (age < 0.0 || age > SWEEP_LIFE) {
            return;
        }
        double l = Math.max(1.0E-6, Math.sqrt(dx * dx + dz * dz));
        double fx = dx / l;
        double fz = dz / l;
        double rx = -fz;
        double rz = fx;
        if (upward) {
            upward(sink, x, y, z, fx, fz, rx, rz, radius, age, seed);
            return;
        }
        if (left) {
            rx = -rx;
            rz = -rz;
        }
        double run = clamp(age / ROUND);
        double fade = Math.pow(1.0 - clamp((age - ROUND) / (SWEEP_LIFE - ROUND)), 1.6);
        double lead = Math.PI * (0.5 - 1.5 * run);
        // it follows its head round, then closes up behind it
        double trail = Math.min(Math.PI * (0.45 + 1.5 * run), Math.PI * 1.25) * (1.0 - 0.55 * clamp((age - ROUND) / (SWEEP_LIFE - ROUND)));
        double wide = 0.9 + 0.2 * radius;
        double out = radius * (0.9 + 0.12 * clamp(age / SWEEP_LIFE));
        crescent(sink, x, y + height + 0.1 * wide, z, fx, 0.0, fz, rx, 0.0, rz, out, lead + trail, lead, wide * 1.25, 0.22 * wide, 0xFFFFFF, AIR_EDGE,
            0.85 * fade, seed);
        crescent(sink, x, y + height, z, fx, 0.0, fz, rx, 0.0, rz, out * 0.86, lead + trail * 0.8, lead + 0.06, wide * 0.7, 0.2 * wide, 0xFFF3DC, CLAW_GLOW,
            0.7 * fade, seed + 3);
        if (rgb == 0) {
            return;
        }
        // the ground's dust swept up under it and rolled outward
        double so = (0.25 + 0.75 * clamp(age / (ROUND + 1.0))) * Math.PI * 2.0;
        double way = Math.atan2(fz, fx) + Math.PI;
        for (int k = 0; k < 2; k++) {
            double u = clamp((age - 0.8 * k) / SWEEP_LIFE);
            bank(sink, x, y, z, radius * (0.82 - 0.16 * k + 0.42 * ease(u)), (0.35 + 0.13 * radius) * (0.5 + 0.9 * ease(u * 2.0)) * (1.0 - 0.25 * k), rgb,
                0.85 * Math.pow(1.0 - u, 0.9), age + 6.0 * k, seed + k, left ? way : way - so, so);
        }
    }

    /** The return: a broad crescent swung up through the front, from low before the feet to over the head, its air thrown on up. */
    static void upward(FireMesh.Sink sink, double x, double y, double z, double fx, double fz, double rx, double rz, double reach, double age,
                       int seed) {
        double u = ease(age / 4.0);
        double gone = clamp((age - 4.0) / (SWEEP_LIFE - 4.0));
        double fade = 1.0 - gone;
        double r = reach * 0.78;
        double cy = y + 0.9;
        double to = -0.6 + 2.2 * u;
        double from = -0.6 + 1.5 * gone;
        crescent(sink, x, cy, z, fx, 0.0, fz, 0.0, 1.0, 0.0, r * (1.0 + 0.1 * gone), Math.min(from, to - 0.02), to, 2.3, 0.4, 0xFFFFFF, AIR_EDGE, 0.88 * fade,
            seed);
        crescent(sink, x, cy, z, fx, 0.0, fz, 0.0, 1.0, 0.0, r * 0.84, Math.min(from + 0.2, to - 0.02), to - 0.05, 1.3, 0.35, 0xFFF3DC, CLAW_GLOW, 0.72 * fade,
            seed + 3);
        double up = age - 2.5;
        if (up > 0.0) {
            double v = clamp(up / 8.0);
            double hx = x + fx * r * 0.45;
            double hz = z + fz * r * 0.45;
            front(sink, hx, cy, hz, fx * 0.24, 0.97, fz * 0.24, r * (0.8 + 1.3 * ease(v)), 0.6, 0.18, AIR, 0xFFFFFF, 0.6 * (1.0 - v), seed);
            sparks(sink, hx, cy + r * 0.8, hz, fx * 0.2, 1.0, fz * 0.2, 0.55, 0.5, 14, 0.6, CLAW_GLOW, up, 9.0, seed);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the roar

    /**
     * The hybrid's roar out of the jaws at ({@code x}, {@code y}, {@code z}) along ({@code dx}, {@code dy}, {@code dz}) (unit): a front of
     * struck air every {@link #WAVE_EVERY} ticks for as long as it sounds ({@code sustain} ticks), each a bowl of pressure rolling out to
     * {@code reach} as wide as the cone ({@code half} degrees each side); {@code charge} makes it fiercer.
     */
    public static void roar(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double reach, double half,
                            double charge, int sustain, double age, int seed) {
        double wide = Math.toRadians(half);
        double fierce = 0.75 + 0.25 * charge;
        int waves = sustain / WAVE_EVERY + 1;
        for (int k = 0; k < waves; k++) {
            double a = age - k * WAVE_EVERY;
            if (a < 0.0 || a > WAVE_LIFE) {
                continue;
            }
            double u = a / WAVE_LIFE;
            double s = 0.4 + reach * Math.pow(u, 0.75);
            boolean great = k % 2 == 0;
            front(sink, x, y, z, dx, dy, dz, s, wide * (great ? 1.0 : 0.72), 0.12, great ? AIR : CLAW_GLOW, great ? 0xFFFFFF : 0xFFE3B4,
                (great ? 1.0 : 0.75) * Math.pow(1.0 - u, 0.7) * fierce * clamp(a / 1.2), seed + k * 7);
        }
    }

    /**
     * A roar let out as a body has changed, or over the prey: three great fronts of struck air one after another out of the jaws at
     * ({@code x}, {@code y}, {@code z}) along ({@code dx}, {@code dy}, {@code dz}) to about {@code size}, a ball of pressure swelling round the head.
     */
    public static void howl(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double size, double age, int seed) {
        if (age < 0.0 || age > HOWL_LIFE) {
            return;
        }
        for (int k = 0; k < 4; k++) {
            double a = age - k * 3.0;
            if (a < 0.0 || a > 14.0) {
                continue;
            }
            double u = a / 14.0;
            front(sink, x, y, z, dx, dy, dz, 0.4 + size * 1.7 * ease(u), 0.95, 0.15, k % 2 == 0 ? AIR : CLAW_GLOW, k % 2 == 0 ? 0xFFFFFF : 0xFFE3B4,
                (k % 2 == 0 ? 0.85 : 0.6) * (1.0 - u), seed + k * 7);
        }
        double u = age / HOWL_LIFE;
        FireMesh.shell(sink, x, y, z, 0.6 + size * 0.75 * ease(u * 1.5), AIR, 0.0, 0.22 * (1.0 - u));
    }

    /** How fast the beast's roar goes out over the ground (blocks a tick), and how often another dome of it does (ticks). */
    public static final double QUAKE_SPEED = 1.7;
    static final int QUAKE_EVERY = 5;

    /** How long the beast's roar shows (ticks), {@code sustain} of them sounding. */
    public static double quakeLife(double radius, int sustain) {
        return Math.max(QuakeArt.tiltLife(radius, QUAKE_SPEED), sustain + PULSE_LIFE);
    }

    /**
     * The beast's roar going out all round from ({@code x}, {@code y}, {@code z}) (the feet): the ground thrown up slab after slab as the first
     * of it passes under (gura/QuakeArt.tilted: its slabs lie at {@code heights}, in the colours {@code ground}, laid out by
     * QuakeArt.waveSlab), and a dome of struck air rolling out to {@code radius} every {@link #QUAKE_EVERY} ticks for as long as it sounds
     * ({@code sustain}). {@code charge} makes it bolder. {@code heights} empty: nothing under the feet, the domes alone.
     */
    public static void quake(FireMesh.Sink sink, double x, double y, double z, double radius, double charge, int sustain, double age, int seed,
                             double[] heights, int[] ground) {
        double bold = 0.75 + 0.25 * charge;
        if (heights == null || heights.length > 0) {
            QuakeArt.tilted(sink, x, y, z, radius, 0.35 + 0.45 * charge, QUAKE_SPEED, age, seed, heights, ground);
        }
        int pulses = Math.max(1, sustain / QUAKE_EVERY + 1);
        for (int k = 0; k < pulses; k++) {
            double a = age - k * QUAKE_EVERY;
            if (a < 0.0 || a > PULSE_LIFE) {
                continue;
            }
            double u = a / PULSE_LIFE;
            boolean great = k % 2 == 0;
            dome(sink, x, y, z, 1.5 + (radius - 1.5) * ease(u), 0.5, great ? AIR : CLAW_GLOW, great ? 0xFFFFFF : 0xFFE3B4,
                (great ? 0.75 : 0.5) * (1.0 - u) * bold, seed + k * 7);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the ground

    /**
     * A blow driven into the ground at ({@code x}, {@code y}, {@code z}), {@code radius} round: the ground itself broken up and thrown open round
     * it (gura/QuakeArt.blow, laid out by QuakeArt.blowSlab at {@code heights}, in the colours {@code ground}), a flash and rays of the
     * strike's light out of it, a dome of struck air over it. {@code strength} 0 to 1.
     */
    public static void slam(FireMesh.Sink sink, double x, double y, double z, double radius, double strength, double age, int seed, double[] heights,
                            int[] ground) {
        if (age < 0.0 || age > SLAM_LIFE) {
            return;
        }
        QuakeArt.blow(sink, x, y, z, radius, strength, age, seed, heights, ground);
        struck(sink, x, y, z, radius, age, seed);
        rolled(sink, x, y, z, radius * 1.45, 0.4 + 0.24 * radius, colour(ground, 0), 0.9, age, 26.0, seed);
        clouds(sink, x, y, z, radius * 0.5, 0.3 + 0.17 * radius, 6, colour(ground, 0), age, 24.0, seed);
    }

    /** The strike's light out of the ground, and the air over it: a flash, a dome, short rays, sparks. */
    private static void struck(FireMesh.Sink sink, double x, double y, double z, double radius, double age, int seed) {
        if (age < 3.0) {
            double f = 1.0 - age / 3.0;
            FireMesh.shell(sink, x, y + 0.2, z, radius * (0.22 + 0.25 * (1.0 - f)), CLAW_CORE, 0.95 * f, 0.4 * f);
            FireMesh.shell(sink, x, y + 0.2, z, radius * (0.4 + 0.35 * (1.0 - f)), CLAW_GLOW, 0.35 * f, 0.1 * f);
        }
        if (age < 9.0) {
            double u = age / 9.0;
            dome(sink, x, y, z, radius * (0.35 + 1.15 * ease(u)), 0.75, CLAW_GLOW, 0xFFF3DC, 0.7 * (1.0 - u), seed);
        }
        rays(sink, x, y, z, 1.0 + radius * 0.75, 0.1 + 0.04 * radius, 50.0, 7, CLAW_GLOW, age, 7.0, seed);
        sparks(sink, x, y + 0.2, z, 0.0, 1.0, 0.0, 0.25 + 0.06 * radius, 0.9, 16, 0.35 + 0.1 * radius, CLAW_GLOW, age, 11.0, seed);
    }

    /**
     * Dust kicked up at ({@code x}, {@code y}, {@code z}) by a leap, a skid or a body thrown down: a ring of shock pressed out low and clouds of
     * the ground's own dust ({@code rgb}) billowing out to {@code radius}.
     */
    public static void kick(FireMesh.Sink sink, double x, double y, double z, double radius, int rgb, double age, int seed) {
        if (age < 0.0 || age > KICK_LIFE) {
            return;
        }
        double u = clamp(age / 8.0);
        if (u < 1.0) {
            FireMesh.ring(sink, x, y + 0.12, z, 0.0, 1.0, 0.0, radius * (0.3 + ease(u)), 0.25 + 0.14 * radius, 0.15 + 0.1 * radius, AIR, 0.6 * (1.0 - u));
        }
        rolled(sink, x, y, z, radius * 1.4, 0.3 + 0.24 * radius, rgb, 0.9, age, KICK_LIFE, seed);
    }

    /**
     * A foot of the charging beast coming down at ({@code x}, {@code y}, {@code z}): the ground jumping up round it and lying down again before the
     * next has landed (gura/QuakeArt.land, run twice as fast), a puff of its dust.
     */
    public static void stomp(FireMesh.Sink sink, double x, double y, double z, double radius, double age, int seed, double[] heights, int[] ground) {
        if (age < 0.0 || age > STOMP_LIFE) {
            return;
        }
        QuakeArt.land(sink, x, y, z, radius, age * 2.0, seed, heights, ground);
        rolled(sink, x, y, z, radius * 1.2, 0.3 + 0.22 * radius, colour(ground, 0), 0.8, age, STOMP_LIFE, seed);
    }

    /**
     * The wall of air a charge pushes ahead of the snout at ({@code x}, {@code y}, {@code z}) going along ({@code dx}, {@code dz}): a blunt bow of
     * struck air ahead of it, {@code size} round where it opens behind, shivering as it goes, a second one warm with the strike's light
     * inside it. {@code power} 0 to 1.
     */
    public static void bow(FireMesh.Sink sink, double x, double y, double z, double dx, double dz, double size, double power, double time, int seed) {
        if (power < 0.02) {
            return;
        }
        double l = Math.max(1.0E-6, Math.sqrt(dx * dx + dz * dz));
        double fx = dx / l;
        double fz = dz / l;
        for (int k = 0; k < 4; k++) {
            // each is born small ahead of the snout, opens over the head and the shoulders and slips off behind; another takes its place
            double run = time * 0.13 + k / 4.0;
            double u = run % 1.0;
            int beat = (int) Math.floor(run) * 4 + k;
            double a = Math.min(1.0, u * 5.0) * Math.pow(1.0 - u, 1.5) * power;
            double r = size * (0.22 + 0.95 * Math.pow(u, 0.7));
            double ahead = size * (0.42 - 1.0 * u) - r;
            front(sink, x + fx * ahead, y - size * 0.12 * u, z + fz * ahead, fx, 0.0, fz, r, 1.0 + 0.55 * u, 0.06, k % 2 == 1 ? CLAW_GLOW : AIR,
                k % 2 == 1 ? 0xFFE3B4 : 0xFFFFFF, 0.8 * a, seed + beat * 5);
        }
    }

    /**
     * A blow landing on a body at ({@code x}, {@code y}, {@code z}) along ({@code dx}, {@code dy}, {@code dz}): a flash, a front of struck air thrown on
     * along it, a ring and sparks; {@code size} its weight (blocks).
     */
    public static void impact(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double size, double age, int seed) {
        if (age < 0.0 || age > IMPACT_LIFE) {
            return;
        }
        double u = age / IMPACT_LIFE;
        burst(sink, x, y, z, dx, dy, dz, size, age, IMPACT_LIFE);
        front(sink, x, y, z, dx, dy, dz, size * (0.5 + 1.1 * ease(u)), 0.85, 0.2, CLAW_GLOW, 0xFFF3DC, 0.6 * (1.0 - u), seed);
        sparks(sink, x, y, z, dx, dy + 0.15, dz, 0.3 * size + 0.1, 0.7, 12, 0.45 * size, CLAW_GLOW, age, IMPACT_LIFE, seed);
    }

    /** How many places the ground's height is wanted at for the X, and for a crater's bowl. */
    static final int SCAR_STEPS = 12;
    public static final int SCAR_POINTS = 2 * (SCAR_STEPS + 1);
    static final int PIT_ROUND = 20;
    static final int PIT_RINGS = 4;
    public static final int PIT_POINTS = 1 + PIT_ROUND * PIT_RINGS;

    /** Where the X's {@code k}th place lies, {angle, how far out, 0, 0} for arms {@code arm} long, the body facing {@code facing} (radians, x to z). */
    public static double[] scarPoint(double facing, int k, double arm) {
        int s = k / (SCAR_STEPS + 1);
        double t = -1.0 + 2.0 * (k % (SCAR_STEPS + 1)) / SCAR_STEPS;
        double a = facing + (s == 0 ? 0.25 : -0.25) * Math.PI;
        return new double[] {t < 0.0 ? a + Math.PI : a, Math.abs(t) * arm, 0.0, 0.0};
    }

    /** Where a crater's {@code k}th place lies, {angle, how far out, 0, 0}: its middle, then ring after ring of it. */
    public static double[] pitPoint(int seed, int k, double radius) {
        if (k == 0) {
            return new double[] {0.0, 0.0, 0.0, 0.0};
        }
        int ring = (k - 1) / PIT_ROUND + 1;
        int i = (k - 1) % PIT_ROUND;
        double torn = ring == PIT_RINGS ? 0.9 + 0.2 * FireMesh.rand(seed, 40 + i) : 1.0;
        return new double[] {Math.PI * 2.0 * i / PIT_ROUND, radius * ring / PIT_RINGS * torn, 0.0, 0.0};
    }

    /**
     * X Calibur's mark at ({@code x}, {@code y}, {@code z}) (on the ground) where the crossed blow landed: two fissures crossed in an X, {@code arm}
     * blocks from the middle each way along {@code facing}, lying over the ground as it lies ({@code heights} at {@link #scarPoint}); blazing
     * with the claws' light as they tear open, sheets of it standing up out of them, cooling to dark, gone by {@link #SCAR_LIFE}. The
     * ground round the crossing breaks up as it is struck ({@code under}, {@code ground}: QuakeArt.blowSlab's).
     */
    public static void scar(FireMesh.Sink sink, double x, double y, double z, double facing, double arm, double charge, double age, int seed,
                            double[] heights, double[] under, int[] ground) {
        if (age < 0.0 || age > SCAR_LIFE) {
            return;
        }
        double open = ease(age / 3.0);
        double fade = clamp((SCAR_LIFE - age) / 30.0);
        double hot = clamp(1.0 - age / 34.0);
        for (int s = 0; s < 2; s++) {
            double[] tip = scarPoint(facing, s * (SCAR_STEPS + 1) + SCAR_STEPS, 1.0);
            double ax = Math.cos(tip[0]);
            double az = Math.sin(tip[0]);
            double px = -az;
            double pz = ax;
            for (int i = 0; i < SCAR_STEPS; i++) {
                double h0 = height(heights, s * (SCAR_STEPS + 1) + i);
                double h1 = height(heights, s * (SCAR_STEPS + 1) + i + 1);
                if (Double.isNaN(h0) || Double.isNaN(h1) || Math.abs(h1 - h0) > 1.2) {
                    continue;
                }
                double t0 = -1.0 + 2.0 * i / SCAR_STEPS;
                double t1 = -1.0 + 2.0 * (i + 1) / SCAR_STEPS;
                double w0 = (0.42 + 0.16 * charge) * (1.0 - t0 * t0) * (0.8 + 0.4 * FireMesh.rand(seed + s, i)) * open;
                double w1 = (0.42 + 0.16 * charge) * (1.0 - t1 * t1) * (0.8 + 0.4 * FireMesh.rand(seed + s, i + 1)) * open;
                double j0 = (FireMesh.rand(seed + s, i + 40) - 0.5) * 0.3;
                double j1 = (FireMesh.rand(seed + s, i + 41) - 0.5) * 0.3;
                double x0 = x + ax * t0 * arm * open + px * j0;
                double z0 = z + az * t0 * arm * open + pz * j0;
                double x1 = x + ax * t1 * arm * open + px * j1;
                double z1 = z + az * t1 * arm * open + pz * j1;
                double y0 = y + h0 + 0.035;
                double y1 = y + h1 + 0.035;
                int glow = FireMesh.argb(fade * (0.5 + 0.5 * hot), FireMesh.mix(LIP, CLAW_GLOW, hot));
                int deep = FireMesh.argb(fade, FireMesh.mix(PIT, CLAW_CORE, hot * 0.95));
                int clear = FireMesh.argb(0.0, FireMesh.mix(LIP, CLAW_DEEP, hot));
                for (int side = -1; side <= 1; side += 2) {
                    FireMesh.quad(sink, x0 + px * w0 * 2.2 * side, y0, z0 + pz * w0 * 2.2 * side, clear, x1 + px * w1 * 2.2 * side, y1, z1 + pz * w1 * 2.2 * side,
                        clear, x1, y1 + 0.005, z1, glow, x0, y0 + 0.005, z0, glow);
                }
                FireMesh.quad(sink, x0 - px * w0 * 0.6, y0 + 0.012, z0 - pz * w0 * 0.6, deep, x1 - px * w1 * 0.6, y1 + 0.012, z1 - pz * w1 * 0.6, deep,
                    x1 + px * w1 * 0.6, y1 + 0.012, z1 + pz * w1 * 0.6, deep, x0 + px * w0 * 0.6, y0 + 0.012, z0 + pz * w0 * 0.6, deep);
                // the claws' light standing up out of it as it tears open: one sheet, torn along its top
                if (age < 13.0) {
                    double u = age / 13.0;
                    double tall = (1.7 + 1.5 * charge) * ease(u * 4.0) * (1.0 - 0.5 * u);
                    double s0 = tall * (1.0 - t0 * t0) * (0.6 + 0.6 * FireMesh.rand(seed + s, i + 90));
                    double s1 = tall * (1.0 - t1 * t1) * (0.6 + 0.6 * FireMesh.rand(seed + s, i + 91));
                    int foot = FireMesh.argb(0.9 * (1.0 - u), CLAW_CORE);
                    int body = FireMesh.argb(0.75 * (1.0 - u), CLAW_GLOW);
                    int none = FireMesh.argb(0.0, CLAW_DEEP);
                    FireMesh.quad(sink, x0, y0, z0, foot, x1, y1, z1, foot, x1, y1 + s1 * 0.4, z1, body, x0, y0 + s0 * 0.4, z0, body);
                    FireMesh.quad(sink, x0, y0 + s0 * 0.4, z0, body, x1, y1 + s1 * 0.4, z1, body, x1, y1 + s1, z1, none, x0, y0 + s0, z0, none);
                }
            }
        }
        if (age <= SLAM_LIFE) {
            QuakeArt.blow(sink, x, y, z, arm * 0.95, 0.45 + 0.35 * charge, age, seed, under, ground);
            struck(sink, x, y, z, arm * 0.8, age, seed);
        }
        rolled(sink, x, y, z, arm * 1.5, 1.0 + 0.4 * charge, colour(ground, 0), 0.9, age, 26.0, seed);
    }

    /**
     * Extinction Event's crater at ({@code x}, {@code y}, {@code z}) (on the ground), {@code radius} across: the ground pressed in, dark and broken, over
     * the ground as it lies ({@code heights}, {@code floor}: its height and colours at {@link #pitPoint}), its rim great slabs of it thrown
     * open outward and left standing ({@code under}, {@code ground}: QuakeArt.blowSlab's). As it is struck: the blow's light, dome after dome of
     * struck air, and its dust rolling out and billowing up. It stays {@code life} ticks, sinking away over the last 40.
     */
    public static void crater(FireMesh.Sink sink, double x, double y, double z, double radius, double age, double life, int seed, double[] heights,
                              int[] floor, double[] under, int[] ground) {
        if (age < 0.0 || age > life) {
            return;
        }
        double open = ease(age / 2.0);
        double fade = clamp((life - age) / 40.0);
        for (int ring = 0; ring < PIT_RINGS; ring++) {
            for (int i = 0; i < PIT_ROUND; i++) {
                int a = ring == 0 ? 0 : 1 + (ring - 1) * PIT_ROUND + i;
                int b = ring == 0 ? 0 : 1 + (ring - 1) * PIT_ROUND + (i + 1) % PIT_ROUND;
                int c = 1 + ring * PIT_ROUND + (i + 1) % PIT_ROUND;
                int d = 1 + ring * PIT_ROUND + i;
                double ha = height(heights, a);
                double hb = height(heights, b);
                double hc = height(heights, c);
                double hd = height(heights, d);
                double most = Math.max(Math.max(ha, hb), Math.max(hc, hd));
                double least = Math.min(Math.min(ha, hb), Math.min(hc, hd));
                if (Double.isNaN(most) || Double.isNaN(least) || most - least > 1.2) {
                    continue;
                }
                pitQuad(sink, x, y, z, radius * open, seed, new int[] {a, b, c, d}, new double[] {ha, hb, hc, hd}, floor, fade, age);
            }
        }
        // the rim: slabs of the ground thrown open outward, left standing until it all sinks away
        for (int k = 0; k < QuakeArt.BLOW_SLABS; k++) {
            double h = height(under, k);
            if (Double.isNaN(h)) {
                continue;
            }
            double[] p = QuakeArt.blowSlab(seed, k, radius);
            double up = clamp((age - p[1] / 3.0) / 3.0);
            if (up <= 0.0) {
                continue;
            }
            double over = up < 1.0 ? up * (1.6 - 0.6 * up) : 1.0;
            QuakeArt.slab(sink, x, y + h, z, p[0], p[1], p[2], p[3], (0.42 + 0.3 * FireMesh.rand(seed, 740 + k)) * over * fade, 0.05 + 0.5 * (1.0 - fade), 0.6,
                colour(ground, k * 2), colour(ground, k * 2 + 1), seed + k * 17);
        }
        struck(sink, x, y, z, radius, age, seed);
        if (age < 22.0) {
            for (int k = 0; k < 3; k++) {
                double a = age - 1.0 - k * 3.5;
                if (a > 0.0 && a < 14.0) {
                    double u = a / 14.0;
                    dome(sink, x, y, z, radius * (0.5 + 1.9 * ease(u)), 0.55, k == 1 ? CLAW_GLOW : AIR, k == 1 ? 0xFFE3B4 : 0xFFFFFF, (0.85 - 0.2 * k) * (1.0 - u),
                        seed + k * 7);
                }
            }
        }
        rolled(sink, x, y, z, radius * 2.1, 1.0 + 0.34 * radius, colour(ground, 0), 0.95, age, 42.0, seed);
        clouds(sink, x, y, z, radius * 0.75, 0.6 + 0.2 * radius, 9, colour(ground, 0), age, 44.0, seed);
        clouds(sink, x, y + 0.45 * radius * ease(age / 14.0), z, radius * 0.4, 0.6 + 0.19 * radius, 5, colour(ground, 0), age - 1.0, 40.0, seed + 9);
    }

    private static final double[] PX = new double[4];
    private static final double[] PY = new double[4];
    private static final double[] PZ = new double[4];
    private static final int[] PC = new int[4];

    /** One piece of a crater's floor: dark in the middle and still warm there at first, the ground's own colour, thinning out at its rim. */
    private static void pitQuad(FireMesh.Sink sink, double x, double y, double z, double radius, int seed, int[] at, double[] h, int[] floor, double fade,
                                double age) {
        double warm = clamp(1.0 - age / 30.0);
        for (int k = 0; k < 4; k++) {
            double[] p = pitPoint(seed, at[k], radius);
            int ring = at[k] == 0 ? 0 : (at[k] - 1) / PIT_ROUND + 1;
            double u = ring / (double) PIT_RINGS;
            PX[k] = x + Math.cos(p[0]) * p[1];
            PY[k] = y + h[k] + 0.03;
            PZ[k] = z + Math.sin(p[0]) * p[1];
            double tone = 0.25 * FireMesh.rand(seed, 300 + at[k]);
            int rgb = FireMesh.mix(PIT, colour(floor, at[k] * 2 + 1), clamp(0.15 + 0.55 * u + tone));
            rgb = FireMesh.mix(rgb, CLAW_DEEP, warm * clamp(0.75 - 1.1 * u));
            PC[k] = FireMesh.argb(fade * (ring == PIT_RINGS ? 0.0 : 0.95 - 0.25 * u), rgb);
        }
        FireMesh.quad(sink, PX[0], PY[0], PZ[0], PC[0], PX[1], PY[1], PZ[1], PC[1], PX[2], PY[2], PZ[2], PC[2], PX[3], PY[3], PZ[3], PC[3]);
    }
}

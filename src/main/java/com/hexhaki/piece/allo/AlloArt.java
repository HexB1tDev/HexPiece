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

/**
 * The Ryu Ryu no Mi's moves drawn as 3D geometry (FireMesh quads, the same as every fruit's), eye-relative, by client/allo/AlloFx and
 * the previews. A predator's strikes in a warm amber light: claw blades raked through the air with a burst of torn air and sparks off
 * their ends, spectral jaws whose fangs snap shut on a burst of shock, an upright wall of wind thrown round by the tail, the roar
 * rolling out of the jaws in turbulent rings and breath, and where the ground is struck, rock thrown on arcs, solid clouds of dust,
 * rings of shock and rays of light out of it. A blow reads through light, rings of shock, sparks and debris where it lands; nothing
 * runs along the ground and no line is inked round anything.
 */
public final class AlloArt {
    private AlloArt() {
    }

    public static final double CLAW_LIFE = 11.0;
    public static final double BITE_LIFE = 10.0;
    public static final double SWEEP_LIFE = 14.0;
    /** One pulse of the beast's roar, and one wave of the hybrid's: either is gone this long after it stops sounding. */
    public static final double PULSE_LIFE = 14.0;
    public static final double WAVE_LIFE = 14.0;
    /** The hybrid's roar sends a wave this often (ticks) for as long as it sounds. */
    public static final int WAVE_EVERY = 3;
    public static final double SCAR_LIFE = 140.0;
    public static final double SLAM_LIFE = 40.0;
    public static final double IMPACT_LIFE = 9.0;
    public static final double HOWL_LIFE = 24.0;
    /** The strikes' light: a hot white heart, a warm amber glow and a deeper amber at its edge. */
    static final int CLAW_CORE = 0xFFFBF0;
    static final int CLAW_GLOW = 0xFFAE45;
    static final int CLAW_DEEP = 0xE8701E;
    /** The air struck: white with a cool edge. */
    static final int AIR = 0xF4F8FF;
    /** The spectral fangs: bone-white warmed by the strikes' light. */
    static final int FANG = 0xFFE2B0;
    static final int AIR_EDGE = 0xC4DAEE;
    static final int DUST = 0xCDB898;
    static final int ROCK = 0x5B4D40;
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

    /** Rocks thrown out on arcs from ({@code x}, {@code y}, {@code z}) (on the ground), landing and lying there until they fade. */
    static void rocks(FireMesh.Sink sink, double x, double y, double z, double reach, double up, double size, int count, int rgb, double age,
                      double life, int seed) {
        if (age < 0.0 || age > life) {
            return;
        }
        int n = (int) Math.max(3, count * FireMesh.quality);
        double fade = clamp((life - age) / 8.0);
        for (int i = 0; i < n; i++) {
            int s = seed * 13 + i;
            double a = Math.PI * 2.0 * (i + FireMesh.rand(s, 1)) / n;
            double out = reach * (0.35 + 0.65 * FireMesh.rand(s, 2)) / 18.0;
            double vy = up * (0.6 + 0.6 * FireMesh.rand(s, 3));
            double g = 0.05;
            double land = 2.0 * vy / g;
            double t = Math.min(age, land);
            double h = vy * t - 0.5 * g * t * t;
            double r = size * (0.5 + 0.8 * FireMesh.rand(s, 4));
            FireMesh.shard(sink, x + Math.cos(a) * out * t, y + Math.max(0.0, h) + r * 0.35, z + Math.sin(a) * out * t, r,
                (age < land ? age : land) * 0.35, s, FireMesh.mix(rgb, ROCK, 0.25 + 0.5 * FireMesh.rand(s, 5)), fade);
        }
    }

    /** A ring of solid dust clouds round ({@code x}, {@code z}) on the ground, billowing up and out and settling away. */
    static void dust(FireMesh.Sink sink, double x, double y, double z, double radius, double size, int count, double age, double life, int seed) {
        if (age < 0.3 || age > life) {
            return;
        }
        int n = (int) Math.max(3, count * FireMesh.quality);
        double u = age / life;
        FireMesh.palette(FireMesh.SMOKE);
        for (int i = 0; i < n; i++) {
            int s = seed * 17 + i;
            double a = Math.PI * 2.0 * (i + FireMesh.rand(s, 1)) / n;
            double r = radius * (0.55 + 0.45 * FireMesh.rand(s, 2)) * (0.45 + 0.75 * ease(age / 10.0));
            double big = size * (0.7 + 0.6 * FireMesh.rand(s, 3)) * (0.45 + 0.75 * ease(age / 12.0));
            double rise = big * 0.55 + u * size * 1.4;
            FireMesh.puff(sink, x + Math.cos(a) * r, y + rise, z + Math.sin(a) * r, big, Math.cos(a), 0.45, Math.sin(a), 0.2, 0.12,
                0.84 + 0.12 * FireMesh.rand(s, 4), 0.1, false, 0.7 * (1.0 - u * u), age, s);
        }
        FireMesh.palette(FireMesh.BAND);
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

    /** Jagged cracks run out of ({@code x}, {@code z}) on the ground, dark with a pale lip. */
    static void cracks(FireMesh.Sink sink, double x, double y, double z, double from, double length, double width, int count, double open,
                       double alpha, int seed) {
        if (alpha < 0.004) {
            return;
        }
        for (int i = 0; i < count; i++) {
            double a = (i + FireMesh.rand(seed, i)) / count * Math.PI * 2.0;
            double len = length * (0.6 + 0.4 * FireMesh.rand(seed, i + 10)) * open;
            double px = x + Math.cos(a) * from;
            double pz = z + Math.sin(a) * from;
            double w = width * (0.8 + 0.4 * FireMesh.rand(seed, i + 20));
            for (int k = 0; k < 4; k++) {
                double turn = a + (FireMesh.rand(seed, i * 4 + k + 70) - 0.5) * 0.8;
                double cs = Math.cos(turn);
                double sn = Math.sin(turn);
                double qx = px + cs * len / 4.0;
                double qz = pz + sn * len / 4.0;
                double w0 = w * (4 - k) / 4.0;
                double w1 = w * (3 - k) / 4.0;
                int lip = FireMesh.argb(alpha * 0.6, LIP);
                int clear = FireMesh.argb(0.0, LIP);
                int deep = FireMesh.argb(alpha, PIT);
                FireMesh.quad(sink, px - sn * w0 * 2.2, y + 0.02, pz + cs * w0 * 2.2, clear, qx - sn * w1 * 2.2, y + 0.02, qz + cs * w1 * 2.2,
                    clear, qx, y + 0.025, qz, lip, px, y + 0.025, pz, lip);
                FireMesh.quad(sink, px, y + 0.025, pz, lip, qx, y + 0.025, qz, lip, qx + sn * w1 * 2.2, y + 0.02, qz - cs * w1 * 2.2, clear,
                    px + sn * w0 * 2.2, y + 0.02, pz - cs * w0 * 2.2, clear);
                FireMesh.quad(sink, px - sn * w0, y + 0.03, pz + cs * w0, deep, qx - sn * w1, y + 0.03, qz + cs * w1, deep, qx + sn * w1, y + 0.03,
                    qz - cs * w1, deep, px + sn * w0, y + 0.03, pz - cs * w0, deep);
                px = qx;
                pz = qz;
            }
        }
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
        // the air torn open either side of the rake: thin white edges
        for (int side = -1; side <= 1; side += 2) {
            double off = side * 0.62 * scale;
            double r = radius + 0.08 * scale;
            blade(sink, cx + nx * off, cy + ny * off, cz + nz * off, dx, dy, dz, lx, ly, lz, r, r, from + (to - from) * 0.35, to,
                0.05 * scale, 0.03 * scale, 0.8, AIR, AIR_EDGE, 0.0, 0.7 * fade);
        }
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

    /**
     * The jaws snapping shut at ({@code x}, {@code y}, {@code z}) as the head goes along ({@code dx}, {@code dz}): a spectral upper and
     * lower jaw of light, each a U of bone-white with its fangs bared, swinging shut on each other within 2 ticks, then a burst of shock
     * and sparks where they meet; {@code size} the mouth's height (blocks).
     */
    public static void bite(FireMesh.Sink sink, double x, double y, double z, double dx, double dz, double size, double age, int seed) {
        if (age < 0.0 || age > BITE_LIFE) {
            return;
        }
        double l = Math.max(1.0E-6, Math.sqrt(dx * dx + dz * dz));
        double fx = dx / l;
        double fz = dz / l;
        // the side (right of the way)
        double rx = -fz;
        double rz = fx;
        double length = size * 1.35;
        // the jaws close just ahead of the snout, where the head itself does not hide them; the hinge behind
        double hx = x + fx * size * 0.2;
        double hy = y;
        double hz = z + fz * size * 0.2;
        double shut = ease(age / 2.0);
        double fade = age < 3.0 ? 1.0 : clamp((6.5 - age) / 3.5);
        double open = (1.0 - shut) * 0.8 + 0.05;
        for (int jaw = -1; jaw <= 1; jaw += 2) {
            // the jaw's own plane: forward turned up (the upper) or down (the lower) about the side
            double ang = jaw * open;
            double ax = fx * Math.cos(ang);
            double ay = Math.sin(ang);
            double az = fz * Math.cos(ang);
            // its up, square to the forward and the side, pointing away from the other jaw
            double px = -fx * Math.sin(ang) * jaw;
            double py = Math.cos(ang) * jaw;
            double pz = -fz * Math.sin(ang) * jaw;
            if (fade > 0.004) {
                haze(sink, hx, hy, hz, ax, ay, az, rx, 0.0, rz, length, size * 0.5, -Math.PI * 0.5, Math.PI * 0.5, size * 0.3, size * 0.3,
                    CLAW_GLOW, 0.4, 0.35 * fade);
                blade(sink, hx, hy, hz, ax, ay, az, rx, 0.0, rz, length, size * 0.5, -Math.PI * 0.5, Math.PI * 0.5, size * 0.15, size * 0.09,
                    0.5, 0xFFF6E6, CLAW_GLOW, 0.5, 0.92 * fade);
                // the fangs, hanging from the jaw's rim toward the other jaw, the longest at the corners of the snout
                for (int i = 0; i < 9; i++) {
                    double t = -0.42 * Math.PI + 0.84 * Math.PI * i / 8.0;
                    double c = Math.cos(t);
                    double s = Math.sin(t);
                    double bx = hx + ax * c * length + rx * s * size * 0.5;
                    double by = hy + ay * c * length;
                    double bz = hz + az * c * length + rz * s * size * 0.5;
                    double fang = size * (0.16 + 0.12 * Math.abs(Math.sin(t * 1.6)) + 0.04 * FireMesh.rand(seed + jaw, i));
                    // toward the other jaw, a little in toward the mouth's middle
                    double vx = -px - (bx - hx) * 0.15 / size;
                    double vy = -py;
                    double vz = -pz - (bz - hz) * 0.15 / size;
                    double vl = Math.max(1.0E-6, Math.sqrt(vx * vx + vy * vy + vz * vz));
                    vx /= vl;
                    vy /= vl;
                    vz /= vl;
                    FireMesh.streak(sink, bx + vx * fang * 0.35, by + vy * fang * 0.35, bz + vz * fang * 0.35, vx, vy, vz, fang, fang * 0.15,
                        FANG, 0.95 * fade);
                }
            }
        }
        // where they meet: the burst of shock, the sparks thrown on along the bite
        double mx = hx + fx * length * 0.8;
        double mz = hz + fz * length * 0.8;
        burst(sink, mx, hy, mz, fx, 0.0, fz, size * 0.7, age - 1.7, 8.0);
        sparks(sink, mx, hy, mz, fx, 0.1, fz, 0.35 * size, 0.6, 12, 0.5 * size, CLAW_GLOW, age - 1.7, 8.0, seed);
    }

    // ------------------------------------------------------------------------------------------------------ the tail

    /**
     * The tail's sweep round the body at ({@code x}, {@code y}, {@code z}) (the feet) facing ({@code dx}, {@code dz}): an upright wall
     * of wind standing from about the tail's height to over the head, at the tail's reach ({@code radius}), running once round the body in
     * 6 ticks (from behind, past the right, across the front, past the left) and trailing behind its leading edge, white streaks riding in
     * it and gusts torn off its front; {@code height} the tail's height over the feet; {@code turns} 2: twice round. {@code upward}: the
     * return, a wide crescent of wind swung up through the front and over the head instead, bursting at its top.
     */
    public static void sweep(FireMesh.Sink sink, double x, double y, double z, double dx, double dz, double radius, double height, int turns,
                             boolean upward, double age, int seed) {
        if (age < 0.0 || age > SWEEP_LIFE) {
            return;
        }
        double l = Math.max(1.0E-6, Math.sqrt(dx * dx + dz * dz));
        double fx = dx / l;
        double fz = dz / l;
        // the right of a body facing (fx, fz): (-fz, fx)
        double rx = -fz;
        double rz = fx;
        if (upward) {
            upward(sink, x, y, z, fx, fz, rx, rz, radius, age, seed);
            return;
        }
        double fade = age < 6.0 * turns ? 1.0 : clamp((SWEEP_LIFE - age) / (SWEEP_LIFE - 6.0 * turns));
        double run = clamp(age / (6.0 * turns)) * turns;
        double lead = Math.PI - run * Math.PI * 2.0;
        double trail = Math.PI * 1.2;
        double bottom = y + Math.max(0.5, height * 0.4);
        double top = y + height + 1.3 + radius * 0.1;
        double wall = top - bottom;
        // the wall: strips standing up round the arc from the leading edge back, clear at its foot and head, strongest at its front
        int steps = 28;
        int clear = FireMesh.argb(0.0, AIR);
        double ax0 = 0;
        double az0 = 0;
        int c0 = 0;
        for (int i = 0; i <= steps; i++) {
            double t = i / (double) steps;
            double a = lead + trail * t;
            double ox = fx * Math.cos(a) + rx * Math.sin(a);
            double oz = fz * Math.cos(a) + rz * Math.sin(a);
            double lead2 = Math.min(1.0, t * 12.0);
            int c = FireMesh.argb(0.5 * fade * lead2 * Math.pow(1.0 - t, 1.2), AIR);
            if (i > 0) {
                double r = radius;
                double rt = radius * 1.06;
                double mid = bottom + wall * 0.42;
                FireMesh.quad(sink, x + ax0 * r, bottom, z + az0 * r, clear, x + ox * r, bottom, z + oz * r, clear, x + ox * r, mid, z + oz * r, c,
                    x + ax0 * r, mid, z + az0 * r, c0);
                FireMesh.quad(sink, x + ax0 * r, mid, z + az0 * r, c0, x + ox * r, mid, z + oz * r, c, x + ox * rt, top, z + oz * rt, clear,
                    x + ax0 * rt, top, z + az0 * rt, clear);
            }
            ax0 = ox;
            az0 = oz;
            c0 = c;
        }
        // the streaks riding in it, each its own length behind the edge
        for (int k = 0; k < 5; k++) {
            double h = bottom + wall * (0.18 + 0.16 * k);
            double r = radius * (0.98 + 0.035 * k);
            double len = trail * (0.35 + 0.35 * FireMesh.rand(seed, k));
            blade(sink, x, h, z, fx, 0.0, fz, rx, 0.0, rz, r, r, lead + len, lead + 0.02, 0.05 + 0.012 * radius, 0.08 + 0.02 * radius, 0.85,
                AIR, AIR_EDGE, 0.0, 0.85 * fade);
        }
        // the tail's own crescent at its height, the heaviest line in it
        blade(sink, x, y + height, z, fx, 0.0, fz, rx, 0.0, rz, radius * 0.97, radius * 0.97, lead + trail * 0.6, lead, 0.16 + 0.03 * radius,
            0.32 + 0.05 * radius, 0.88, AIR, AIR_EDGE, 0.0, 0.95 * fade);
        // gusts torn off the leading edge, flying on round it
        if (age < 6.0 * turns + 2.0) {
            for (int i = 0; i < 8; i++) {
                double a = lead - 0.05 - 0.15 * FireMesh.rand(seed, i + 30);
                double ox = fx * Math.cos(a) + rx * Math.sin(a);
                double oz = fz * Math.cos(a) + rz * Math.sin(a);
                // the way round: along -d(angle)
                double vx = -(-fx * Math.sin(a) + rx * Math.cos(a));
                double vz = -(-fz * Math.sin(a) + rz * Math.cos(a));
                double h = bottom + wall * FireMesh.rand(seed, i + 40);
                double r = radius * (1.0 + 0.12 * FireMesh.rand(seed, i + 50));
                FireMesh.streak(sink, x + ox * r, h, z + oz * r, vx + ox * 0.3, 0.05, vz + oz * 0.3, 0.6 + radius * 0.1, 0.03 + radius * 0.004,
                    AIR_EDGE, 0.8 * fade);
            }
        }
    }

    /** The return: a wide crescent of wind swung up through the front, from low before the feet to over the head, bursting there. */
    static void upward(FireMesh.Sink sink, double x, double y, double z, double fx, double fz, double rx, double rz, double reach, double age,
                       int seed) {
        double u = ease(age / 4.0);
        double fade = age < 5.0 ? 1.0 : clamp((SWEEP_LIFE - age) / (SWEEP_LIFE - 5.0));
        double r = reach * 0.8;
        double cy = y + 0.9;
        // angles from the front toward up
        double to = -0.5 + 2.0 * u;
        double from = Math.max(-0.5, to - 1.5) + 1.2 * clamp((age - 4.0) / 8.0);
        from = Math.min(from, to - 0.02);
        double width = 2.6;
        // a sheet as wide as the body across the swing, clear at its sides, strongest at its head
        int steps = 18;
        int clear = FireMesh.argb(0.0, AIR);
        double px0 = 0;
        double py0 = 0;
        double pz0 = 0;
        int c0 = 0;
        for (int i = 0; i <= steps; i++) {
            double t = i / (double) steps;
            double a = from + (to - from) * t;
            double px = x + fx * Math.cos(a) * r;
            double py = cy + Math.sin(a) * r;
            double pz = z + fz * Math.cos(a) * r;
            int c = FireMesh.argb(0.4 * fade * t * t, AIR);
            if (i > 0) {
                for (int side = -1; side <= 1; side += 2) {
                    double w = width * 0.5 * side;
                    FireMesh.quad(sink, px0, py0, pz0, c0, px, py, pz, c, px + rx * w, py, pz + rz * w, clear, px0 + rx * w, py0, pz0 + rz * w,
                        clear);
                }
            }
            px0 = px;
            py0 = py;
            pz0 = pz;
            c0 = c;
        }
        for (int k = -1; k <= 1; k++) {
            double off = k * 0.75;
            double rr = r * (1.0 - 0.04 * Math.abs(k));
            blade(sink, x + rx * off, cy, z + rz * off, fx, 0.0, fz, 0.0, 1.0, 0.0, rr, rr, from + (to - from) * (k == 0 ? 0.0 : 0.3), to,
                0.12, 0.2, 0.85, AIR, AIR_EDGE, 0.0, (k == 0 ? 0.95 : 0.7) * fade);
        }
        // the gust bursting out over the head at the swing's top
        double hx = x + fx * Math.cos(to) * r;
        double hy = cy + Math.sin(to) * r;
        double hz = z + fz * Math.cos(to) * r;
        burst(sink, hx, hy, hz, -fx * Math.sin(to), Math.cos(to), -fz * Math.sin(to), 0.9, age - 3.5, 8.0);
        sparks(sink, hx, hy, hz, 0.0, 1.0, 0.0, 0.4, 0.7, 10, 0.7, AIR_EDGE, age - 3.0, 9.0, seed);
    }

    // ------------------------------------------------------------------------------------------------------ the roar

    /**
     * The hybrid's roar out of the jaws at ({@code x}, {@code y}, {@code z}) along ({@code dx}, {@code dy}, {@code dz}) (unit): a wave
     * every {@link #WAVE_EVERY} ticks for as long as it sounds ({@code sustain} ticks), each a turbulent ring of shock rolling out to
     * {@code reach} and widening with the cone ({@code half} degrees each side), thick white breath rolling out with it and streaks of
     * shock racing on inside; {@code charge} makes it fiercer.
     */
    public static void roar(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double reach, double half,
                            double charge, int sustain, double age, int seed) {
        double spread = Math.tan(Math.toRadians(half));
        double fierce = 0.7 + 0.3 * charge;
        int waves = sustain / WAVE_EVERY + 1;
        for (int k = 0; k < waves; k++) {
            double a = age - k * WAVE_EVERY;
            if (a < 0.0 || a > WAVE_LIFE) {
                continue;
            }
            double u = a / WAVE_LIFE;
            double s = reach * Math.pow(u, 0.7);
            // the turbulence: each wave's centre and axis wander a little
            double wob = 0.12 + 0.1 * charge;
            double tx = dx + (FireMesh.rand(seed + k, 1) - 0.5) * wob;
            double ty = dy + (FireMesh.rand(seed + k, 2) - 0.5) * wob;
            double tz = dz + (FireMesh.rand(seed + k, 3) - 0.5) * wob;
            double tl = Math.max(1.0E-6, Math.sqrt(tx * tx + ty * ty + tz * tz));
            tx /= tl;
            ty /= tl;
            tz /= tl;
            double px = x + dx * s;
            double py = y + dy * s;
            double pz = z + dz * s;
            double r = 0.35 + spread * s * (0.92 + 0.16 * FireMesh.rand(seed + k, 4));
            double f = (1.0 - u) * fierce;
            FireMesh.ring(sink, px, py, pz, tx, ty, tz, r, 0.4 + 0.15 * r, 0.25 * r, AIR, 0.42 * f);
            FireMesh.ring(sink, px, py, pz, tx, ty, tz, r * 0.97, 0.1 + 0.04 * r, 0.2 * r, 0xFFFFFF, 0.9 * f);
            if (k % 2 == 0) {
                FireMesh.ring(sink, px - dx * 0.4, py - dy * 0.4, pz - dz * 0.4, tx, ty, tz, r * 0.8, 0.07 + 0.03 * r, 0.1 * r, AIR_EDGE, 0.7 * f);
            }
            // the bubble of shock it carries, its rim showing
            if (k % 3 == 0) {
                FireMesh.shell(sink, px - dx * r * 0.5, py - dy * r * 0.5, pz - dz * r * 0.5, r * 0.8, AIR, 0.0, 0.1 * f);
            }
        }
        // the jaws' own pulse of shock while it sounds
        if (age < sustain + 2.0) {
            double beat = (age % WAVE_EVERY) / WAVE_EVERY;
            FireMesh.ring(sink, x + dx * 0.4, y + dy * 0.4, z + dz * 0.4, dx, dy, dz, 0.3 + 0.5 * beat, 0.12, 0.15, 0xFFFFFF,
                0.8 * (1.0 - beat) * fierce);
        }
        // the breath, thick and rolling, while it sounds and a little after
        FireMesh.palette(FireMesh.AIR);
        int puffs = Math.min(12, sustain + 1);
        for (int j = 0; j < puffs; j++) {
            double born = j * Math.max(1.0, sustain / (double) puffs);
            double a = age - born;
            if (a < 0.0 || a > WAVE_LIFE) {
                continue;
            }
            double u = a / WAVE_LIFE;
            double s = reach * 0.75 * Math.pow(u, 0.6);
            double ang = FireMesh.rand(seed, j + 300) * Math.PI * 2.0;
            double off = spread * s * 0.6 * FireMesh.rand(seed, j + 310);
            // a side square to the way
            double qx = -dz;
            double qz = dx;
            double ql = Math.sqrt(qx * qx + qz * qz);
            if (ql < 1.0E-4) {
                qx = 1.0;
                qz = 0.0;
                ql = 1.0;
            }
            qx /= ql;
            qz /= ql;
            double wx = dy * qz;
            double wy = dz * qx - dx * qz;
            double wz = -dy * qx;
            double ox = (qx * Math.cos(ang) + wx * Math.sin(ang)) * off;
            double oy = wy * Math.sin(ang) * off;
            double oz = (qz * Math.cos(ang) + wz * Math.sin(ang)) * off;
            double big = (0.25 + spread * s * 0.22) * (0.8 + 0.4 * FireMesh.rand(seed, j + 320));
            FireMesh.puff(sink, x + dx * s + ox, y + dy * s + oy, z + dz * s + oz, big, dx, dy, dz, 0.5, 0.25, 0.72 + 0.2 * FireMesh.rand(seed, j),
                0.1, false, 0.26 * (1.0 - u) * (1.0 - u) * fierce, a, seed + j);
        }
        FireMesh.palette(FireMesh.BAND);
        // streaks of shock racing out inside the cone
        if (age < sustain + WAVE_LIFE * 0.6) {
            for (int i = 0; i < 16; i++) {
                double phase = (age * 0.09 + FireMesh.rand(seed, i + 400)) % 1.0;
                double s = reach * phase;
                double ang = FireMesh.rand(seed, i + 410) * Math.PI * 2.0;
                double off = spread * s * Math.sqrt(FireMesh.rand(seed, i + 420));
                double qx = -dz;
                double qz = dx;
                double ql = Math.max(1.0E-4, Math.sqrt(qx * qx + qz * qz));
                qx /= ql;
                qz /= ql;
                double ox = qx * Math.cos(ang) * off;
                double oy = Math.sin(ang) * off;
                double oz = qz * Math.cos(ang) * off;
                FireMesh.streak(sink, x + dx * s + ox, y + dy * s + oy, z + dz * s + oz, dx + ox * 0.05, dy + oy * 0.05, dz + oz * 0.05,
                    1.0 + reach * 0.08, 0.05, AIR_EDGE, 0.75 * (1.0 - phase) * fierce * clamp((sustain + WAVE_LIFE * 0.6 - age) / 6.0));
            }
        }
    }

    /**
     * Extinction Event's last roar out of the jaws at ({@code x}, {@code y}, {@code z}) along ({@code dx}, {@code dy}, {@code dz}): three
     * great rings of shock thrown out one after another to about {@code size}, a bubble of shock swelling round the head and white
     * breath bursting out with them.
     */
    public static void howl(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double size, double age, int seed) {
        if (age < 0.0 || age > HOWL_LIFE) {
            return;
        }
        for (int k = 0; k < 3; k++) {
            double a = age - k * 4.0;
            if (a < 0.0 || a > 16.0) {
                continue;
            }
            double u = a / 16.0;
            double s = size * 0.9 * ease(u);
            double r = 0.8 + size * 0.55 * ease(u * 1.2);
            double f = 1.0 - u;
            FireMesh.ring(sink, x + dx * s, y + dy * s, z + dz * s, dx, dy, dz, r, 0.7 + 0.12 * r, 0.3 * r, AIR, 0.6 * f);
            FireMesh.ring(sink, x + dx * s, y + dy * s, z + dz * s, dx, dy, dz, r * 0.97, 0.16 + 0.03 * r, 0.25 * r, 0xFFFFFF, 0.95 * f);
        }
        double u = age / HOWL_LIFE;
        FireMesh.shell(sink, x, y, z, 1.0 + size * 0.45 * ease(u * 1.5), AIR, 0.0, 0.16 * (1.0 - u));
        FireMesh.palette(FireMesh.AIR);
        for (int j = 0; j < 8; j++) {
            double a = age - j * 1.1;
            if (a < 0.0 || a > 16.0) {
                continue;
            }
            double v = a / 16.0;
            double ang = FireMesh.rand(seed, j) * Math.PI * 2.0;
            double off = size * 0.25 * v * FireMesh.rand(seed, j + 20);
            double s = size * 0.7 * Math.pow(v, 0.6);
            FireMesh.puff(sink, x + dx * s + Math.cos(ang) * off, y + dy * s + Math.sin(ang) * off, z + dz * s - Math.cos(ang) * off * 0.5,
                0.4 + size * 0.08 * v, dx, dy, dz, 0.5, 0.25, 0.75 + 0.2 * FireMesh.rand(seed, j + 40), 0.1, false, 0.3 * (1.0 - v) * (1.0 - v), a,
                seed + j);
        }
        FireMesh.palette(FireMesh.BAND);
        sparks(sink, x, y, z, dx, dy, dz, size * 0.1, 0.8, 18, size * 0.12, AIR_EDGE, age, 14.0, seed);
    }

    /**
     * The beast's roar going out all round from ({@code x}, {@code y}, {@code z}) (the feet): a pulse every 5 ticks while it sounds
     * ({@code sustain} ticks), each a wall of shock rolling out over the ground to {@code radius} with a higher ring behind it and dust
     * billowing up at its foot; the first one breaks the ground under the feet, throws rocks out and shoots rays of light up out of it.
     * {@code charge} makes them bolder.
     */
    public static void quake(FireMesh.Sink sink, double x, double y, double z, double radius, double charge, int sustain, double age,
                             int seed) {
        int pulses = Math.max(1, sustain / 5 + 1);
        double bold = 0.7 + 0.3 * charge;
        for (int k = 0; k < pulses; k++) {
            double a = age - k * 5.0;
            if (a < 0.0 || a > PULSE_LIFE) {
                continue;
            }
            double u = a / PULSE_LIFE;
            double r = 1.5 + (radius - 1.5) * ease(u);
            double f = (1.0 - u) * bold;
            FireMesh.ring(sink, x, y + 0.3, z, 0.0, 1.0, 0.0, r, 1.4 + r * 0.07, 1.6 + 0.08 * r, AIR, 0.55 * f);
            FireMesh.ring(sink, x, y + 0.5, z, 0.0, 1.0, 0.0, r * 0.98, 0.25 + r * 0.02, 0.9, 0xFFFFFF, 0.85 * f);
            FireMesh.ring(sink, x, y + 3.2 + 1.2 * u, z, 0.0, 1.0, 0.0, r * 0.8, 0.5 + r * 0.03, 0.6, AIR_EDGE, 0.5 * f);
            // dust billowing up at the wall's foot as it passes
            if (k % 3 == 0) {
                int n = (int) Math.max(4, 8 * FireMesh.quality);
                FireMesh.palette(FireMesh.SMOKE);
                for (int i = 0; i < n; i++) {
                    int s = seed * 7 + k * 31 + i;
                    double ang = Math.PI * 2.0 * (i + FireMesh.rand(s, 1)) / n;
                    double big = (0.5 + 0.05 * radius) * (0.7 + 0.6 * FireMesh.rand(s, 2)) * (0.5 + 0.8 * ease(u * 2.0));
                    FireMesh.puff(sink, x + Math.cos(ang) * r * 0.97, y + big * 0.6 + u * 1.2, z + Math.sin(ang) * r * 0.97, big, Math.cos(ang),
                        0.3, Math.sin(ang), 0.25, 0.12, 0.84 + 0.1 * FireMesh.rand(s, 3), 0.1, false, 0.6 * f, a, s);
                }
                FireMesh.palette(FireMesh.BAND);
            }
        }
        // the ground broken under the feet, once
        double open = ease(age / 3.0);
        double gone = clamp((sustain + PULSE_LIFE - age) / 10.0);
        cracks(sink, x, y, z, 1.2, radius * 0.45, 0.12 + 0.01 * radius, 9, open, 0.8 * gone, seed);
        FireMesh.ring(sink, x, y + 0.05, z, 0.0, 1.0, 0.0, 1.5 + radius * 0.12 * open, 0.3, 0.02, AIR, 0.6 * clamp(1.0 - age / 16.0));
        double settle = sustain + PULSE_LIFE;
        rocks(sink, x, y, z, radius * 0.8, 0.5 + 0.15 * charge, 0.25 + 0.02 * radius, 14, ROCK, age, Math.min(30.0, settle), seed);
        rays(sink, x, y, z, 3.0 + radius * 0.25, 0.14 + 0.01 * radius, 40.0, 9, 0xFFFFFF, age, 9.0, seed);
        dust(sink, x, y, z, 2.0 + radius * 0.15, 0.9 + radius * 0.04, 6, age, settle, seed);
    }

    // ------------------------------------------------------------------------------------------------------ the ground

    /**
     * A blow driven into the ground at ({@code x}, {@code y}, {@code z}), {@code radius} round, its earth {@code rgb}: a ring of shock
     * pressed out over the ground, short cracks, rocks thrown out, solid dust billowing up and a few rays of light; gone by
     * {@link #SLAM_LIFE}.
     */
    public static void slam(FireMesh.Sink sink, double x, double y, double z, double radius, int rgb, double age, int seed) {
        if (age < 0.0 || age > SLAM_LIFE) {
            return;
        }
        double fade = clamp((SLAM_LIFE - age) / 12.0);
        if (age < 9.0) {
            double u = age / 9.0;
            FireMesh.ring(sink, x, y + 0.08, z, 0.0, 1.0, 0.0, radius * (0.3 + 1.1 * ease(u)), 0.35 + 0.15 * radius, 0.5 + 0.2 * radius, AIR,
                0.7 * (1.0 - u));
            FireMesh.ring(sink, x, y + 0.06, z, 0.0, 1.0, 0.0, radius * (0.2 + 0.7 * ease(u * 1.4)), 0.12 + 0.04 * radius, 0.05, 0xFFFFFF,
                0.85 * (1.0 - u));
        }
        cracks(sink, x, y, z, radius * 0.15, radius * 0.75, 0.07 + 0.03 * radius, 7, ease(age / 2.0), 0.75 * fade, seed);
        rocks(sink, x, y, z, radius, 0.38 + 0.05 * radius, 0.14 + 0.06 * radius, 9, rgb, age, SLAM_LIFE, seed);
        dust(sink, x, y, z, radius * 1.05, 0.28 + 0.13 * radius, 9, age, SLAM_LIFE, seed);
        rays(sink, x, y, z, 1.5 + radius * 0.8, 0.07 + 0.03 * radius, 35.0, 5, 0xFFFFFF, age, 7.0, seed);
    }

    /**
     * A blow landing on a body at ({@code x}, {@code y}, {@code z}) along ({@code dx}, {@code dy}, {@code dz}): a flash, rings and a shell
     * of shock and sparks thrown on along the blow; {@code size} its weight (blocks).
     */
    public static void impact(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double size, double age, int seed) {
        if (age < 0.0 || age > IMPACT_LIFE) {
            return;
        }
        burst(sink, x, y, z, dx, dy, dz, size, age, IMPACT_LIFE);
        // a second ring standing square to the first, so the burst is round from every side
        double sx = -dz;
        double sz = dx;
        double sl = Math.max(1.0E-4, Math.sqrt(sx * sx + sz * sz));
        double u = age / IMPACT_LIFE;
        FireMesh.ring(sink, x, y, z, sx / sl, 0.0, sz / sl, size * (0.3 + 0.8 * ease(u * 1.5)), size * 0.12, 0.0, AIR_EDGE, 0.6 * (1.0 - u));
        sparks(sink, x, y, z, dx, dy + 0.15, dz, 0.3 * size + 0.1, 0.7, 10, 0.45 * size, CLAW_GLOW, age, IMPACT_LIFE, seed);
    }

    /**
     * X Calibur's mark at ({@code x}, {@code y}, {@code z}) (on the ground) where the crossed blow landed, the body facing
     * ({@code dx}, {@code dz}): two fissures crossed in an X, {@code arm} blocks from the middle each way, blazing with the claws' light
     * as they open (sheets of it shooting up out of them) and cooling dark, broken slabs along their lips, rocks erupting out of the
     * crossing, dust billowing up round it and rings of shock; the fissures gone by {@link #SCAR_LIFE}.
     */
    public static void scar(FireMesh.Sink sink, double x, double y, double z, double dx, double dz, double arm, double charge, double age,
                            int seed) {
        if (age < 0.0 || age > SCAR_LIFE) {
            return;
        }
        double l = Math.max(1.0E-6, Math.sqrt(dx * dx + dz * dz));
        double fx = dx / l;
        double fz = dz / l;
        double open = ease(age / 3.0);
        double fade = clamp((SCAR_LIFE - age) / 30.0);
        double hot = clamp(1.0 - age / 30.0);
        double yy = y + 0.03;
        for (int s = 0; s < 2; s++) {
            double ang = s == 0 ? Math.PI / 4.0 : -Math.PI / 4.0;
            double ax = fx * Math.cos(ang) - fz * Math.sin(ang);
            double az = fz * Math.cos(ang) + fx * Math.sin(ang);
            double px = -az;
            double pz = ax;
            int steps = 16;
            for (int i = 0; i < steps; i++) {
                double t0 = -1.0 + 2.0 * i / steps;
                double t1 = -1.0 + 2.0 * (i + 1) / steps;
                double w0 = (0.38 + 0.14 * charge) * (1.0 - Math.abs(t0) * 0.75) * (0.8 + 0.4 * FireMesh.rand(seed + s, i)) * open;
                double w1 = (0.38 + 0.14 * charge) * (1.0 - Math.abs(t1) * 0.75) * (0.8 + 0.4 * FireMesh.rand(seed + s, i + 1)) * open;
                double j0 = (FireMesh.rand(seed + s, i + 40) - 0.5) * 0.18;
                double j1 = (FireMesh.rand(seed + s, i + 41) - 0.5) * 0.18;
                double x0 = x + ax * t0 * arm * open + px * j0;
                double z0 = z + az * t0 * arm * open + pz * j0;
                double x1 = x + ax * t1 * arm * open + px * j1;
                double z1 = z + az * t1 * arm * open + pz * j1;
                int glow = FireMesh.argb(fade * (0.45 + 0.55 * hot), FireMesh.mix(LIP, CLAW_GLOW, hot));
                int deep = FireMesh.argb(fade, FireMesh.mix(PIT, CLAW_CORE, hot * 0.9));
                int clear = FireMesh.argb(0.0, LIP);
                // the lips lit by what burns in it, the fissure itself white-hot at first, then dark
                FireMesh.quad(sink, x0 - px * w0 * 2.0, yy, z0 - pz * w0 * 2.0, clear, x1 - px * w1 * 2.0, yy, z1 - pz * w1 * 2.0, clear, x1,
                    yy + 0.005, z1, glow, x0, yy + 0.005, z0, glow);
                FireMesh.quad(sink, x0, yy + 0.005, z0, glow, x1, yy + 0.005, z1, glow, x1 + px * w1 * 2.0, yy, z1 + pz * w1 * 2.0, clear,
                    x0 + px * w0 * 2.0, yy, z0 + pz * w0 * 2.0, clear);
                FireMesh.quad(sink, x0 - px * w0 * 0.5, yy + 0.01, z0 - pz * w0 * 0.5, deep, x1 - px * w1 * 0.5, yy + 0.01, z1 - pz * w1 * 0.5,
                    deep, x1 + px * w1 * 0.5, yy + 0.01, z1 + pz * w1 * 0.5, deep, x0 + px * w0 * 0.5, yy + 0.01, z0 + pz * w0 * 0.5, deep);
                // slabs of broken ground tipped up along its lips
                if (i % 2 == 0) {
                    for (int side = -1; side <= 1; side += 2) {
                        double size = (0.22 + 0.16 * FireMesh.rand(seed + s, i + 70 + side)) * (1.0 - Math.abs(t0) * 0.5) * (0.8 + 0.4 * charge);
                        FireMesh.shard(sink, x0 + px * side * w0 * 1.5, yy + size * 0.3 * open, z0 + pz * side * w0 * 1.5, size * open,
                            FireMesh.rand(seed + s, i + 80 + side) * 6.0, seed + s * 31 + i + side, ROCK, fade);
                    }
                }
                // the claws' light shooting up out of the opening fissure
                if (age < 12.0 && i % 2 == 1) {
                    double u = age / 12.0;
                    double mx = (x0 + x1) * 0.5;
                    double mz = (z0 + z1) * 0.5;
                    double tall = (2.2 + 2.8 * charge) * (1.0 - Math.abs(t0) * 0.55) * ease(u * 4.0) * (0.75 + 0.5 * FireMesh.rand(seed + s, i + 90));
                    FireMesh.ray(sink, mx, yy, mz, 0.0, 1.0, 0.0, tall, 0.34, 0, 0.0, CLAW_GLOW, 0.85 * (1.0 - u));
                    FireMesh.ray(sink, mx, yy, mz, 0.0, 1.0, 0.0, tall * 0.7, 0.12, 0, 0.0, CLAW_CORE, 0.95 * (1.0 - u));
                }
            }
        }
        if (age < 14.0) {
            double u = age / 14.0;
            FireMesh.ring(sink, x, y + 0.1, z, 0.0, 1.0, 0.0, arm * (0.4 + 1.2 * ease(u)), 0.5 + 0.1 * arm, 0.9, AIR, 0.7 * (1.0 - u));
            FireMesh.ring(sink, x, y + 0.06, z, 0.0, 1.0, 0.0, arm * (0.3 + 0.8 * ease(u * 1.3)), 0.18, 0.05, CLAW_CORE, 0.85 * (1.0 - u));
        }
        burst(sink, x, y + 0.4, z, 0.0, 1.0, 0.0, 1.6 + 0.4 * charge, age, 8.0);
        rocks(sink, x, y, z, arm * 1.4, 0.55 + 0.2 * charge, 0.3, 16, ROCK, age, 34.0, seed);
        dust(sink, x, y, z, arm * 1.35, 0.6 + 0.2 * charge, 10, age, 46.0, seed);
        sparks(sink, x, y + 0.2, z, 0.0, 1.0, 0.0, 0.45, 0.9, 16, 0.7, CLAW_GLOW, age, 10.0, seed);
    }

    /**
     * Extinction Event's crater at ({@code x}, {@code y}, {@code z}) (on the ground), {@code radius} across: a bowl of dark broken ground,
     * cracks running out of it to half as far again, a rim of thrown-up rock round it; as it is struck, rocks erupting high, a great
     * cloud of dust, walls and rings of shock and rays of light; it stays {@code life} ticks and fades over the last 40.
     */
    public static void crater(FireMesh.Sink sink, double x, double y, double z, double radius, double age, double life, int seed) {
        if (age < 0.0 || age > life) {
            return;
        }
        double open = ease(age / 2.0);
        double fade = clamp((life - age) / 40.0);
        double r = radius * open;
        int around = 28;
        // the bowl: rings of churned earth, deepest in the middle, and a lighter lip of thrown-up ground round it
        for (int ring = 0; ring < 5; ring++) {
            double r0 = r * ring / 5.0;
            double r1 = r * (ring + 1) / 5.0;
            double w0 = ring / 5.0;
            double w1 = (ring + 1) / 5.0;
            int c0 = FireMesh.argb(fade * (ring == 4 ? 0.6 : 0.78 - 0.08 * ring), ring == 4 ? LIP : FireMesh.mix(PIT, ROCK, w0));
            int c1 = FireMesh.argb(fade * (ring == 4 ? 0.0 : ring == 3 ? 0.6 : 0.78 - 0.08 * (ring + 1)),
                ring >= 3 ? LIP : FireMesh.mix(PIT, ROCK, w1));
            for (int i = 0; i < around; i++) {
                double a0 = i * Math.PI * 2.0 / around;
                double a1 = (i + 1) * Math.PI * 2.0 / around;
                FireMesh.quad(sink, x + Math.cos(a0) * r0, y + 0.02, z + Math.sin(a0) * r0, c0, x + Math.cos(a0) * r1, y + 0.02,
                    z + Math.sin(a0) * r1, c1, x + Math.cos(a1) * r1, y + 0.02, z + Math.sin(a1) * r1, c1, x + Math.cos(a1) * r0, y + 0.02,
                    z + Math.sin(a1) * r0, c0);
            }
        }
        cracks(sink, x, y, z, r * 0.8, r * 0.75, 0.16 + 0.01 * radius, 10, open, 0.85 * fade, seed);
        // the rim of rock, big broken slabs
        for (int i = 0; i < 30; i++) {
            double a = (i + FireMesh.rand(seed, i + 30)) / 30.0 * Math.PI * 2.0;
            double rr = r * (0.9 + 0.2 * FireMesh.rand(seed, i + 40));
            double size = (0.3 + 0.45 * FireMesh.rand(seed, i + 50)) * Math.min(1.6, radius / 5.0);
            FireMesh.shard(sink, x + Math.cos(a) * rr, y + size * 0.35, z + Math.sin(a) * rr, size, FireMesh.rand(seed, i + 60) * 6.0,
                seed + i, FireMesh.mix(ROCK, LIP, 0.4 * FireMesh.rand(seed, i + 65)), fade);
        }
        // the blow itself
        if (age < 16.0) {
            double u = age / 16.0;
            FireMesh.ring(sink, x, y + 0.3, z, 0.0, 1.0, 0.0, radius * (0.5 + 1.8 * ease(u)), 1.0 + 0.12 * radius, 1.2 + 0.15 * radius, AIR,
                0.65 * (1.0 - u));
            FireMesh.ring(sink, x, y + 0.1, z, 0.0, 1.0, 0.0, radius * (0.4 + 1.3 * ease(u * 1.3)), 0.3, 0.1, 0xFFFFFF, 0.9 * (1.0 - u));
            FireMesh.ring(sink, x, y + 2.5 + 2.0 * u, z, 0.0, 1.0, 0.0, radius * (0.3 + 1.1 * ease(u)), 0.5 + 0.05 * radius, 0.5, AIR_EDGE,
                0.5 * (1.0 - u));
            FireMesh.shell(sink, x, y, z, radius * (0.4 + 0.9 * ease(u)), AIR, 0.03 * (1.0 - u), 0.4 * (1.0 - u));
        }
        burst(sink, x, y + 0.6, z, 0.0, 1.0, 0.0, 2.5 + radius * 0.15, age, 9.0);
        rays(sink, x, y, z, 5.0 + radius * 0.6, 0.2 + 0.02 * radius, 50.0, 12, 0xFFFFFF, age, 11.0, seed);
        rocks(sink, x, y, z, radius * 2.2, 0.8, 0.35 + 0.03 * radius, 22, ROCK, age, 50.0, seed + 5);
        dust(sink, x, y, z, radius * 1.05, 1.4 + radius * 0.1, 10, age, 70.0, seed);
        sparks(sink, x, y + 0.3, z, 0.0, 1.0, 0.0, 0.6, 0.9, 20, 1.0, CLAW_GLOW, age, 12.0, seed);
    }
}

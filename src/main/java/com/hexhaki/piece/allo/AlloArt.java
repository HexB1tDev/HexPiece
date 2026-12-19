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
 * the previews: the claws' strokes in the air, the jaws snapping shut, the tail's sweep round the body, the beast's roar going out all
 * round, X Calibur's X torn into the ground where its last blow lands and Extinction Event's crater. A blow reads through light, rings
 * of shock, sparks and debris where it lands; nothing runs along the ground.
 */
public final class AlloArt {
    private AlloArt() {
    }

    public static final double CLAW_LIFE = 9.0;
    public static final double BITE_LIFE = 8.0;
    public static final double SWEEP_LIFE = 12.0;
    public static final double PULSE_LIFE = 12.0;
    public static final double SCAR_LIFE = 140.0;
    /** The claws' strokes: a hot white heart in a warm amber glow. */
    static final int CLAW_CORE = 0xFFF8EA;
    static final int CLAW_GLOW = 0xFFB14A;
    /** The air struck: white with a cool edge, and the dust of the ground. */
    static final int AIR = 0xF4F8FF;
    static final int DUST = 0xCDB898;
    static final int ROCK = 0x5B4D40;
    /** A crater's broken earth: its deepest pit and the lip thrown up round it. */
    static final int PIT = 0x3A2E24;
    static final int LIP = 0x8C7660;

    static double clamp(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }

    static final double[] A = new double[3 * 33];
    static final double[] B = new double[3 * 33];

    /**
     * A curved band in the plane of ({@code ax}, {@code ay}, {@code az}) and ({@code bx}, {@code by}, {@code bz}) (unit, square to each
     * other): round ({@code cx}, {@code cy}, {@code cz}), {@code radius} out, from angle {@code from} to {@code to} (radians from
     * {@code a} toward {@code b}), {@code width} wide at its middle and pointed at its ends, its alpha rising from {@code tail} at its
     * start to {@code alpha} at its end. Two strips crossed along the same arc, one lying in the plane and one standing square to it,
     * so that the band reads from every side and never thins to a line seen edge-on.
     */
    static void band(FireMesh.Sink sink, double cx, double cy, double cz, double ax, double ay, double az, double bx, double by, double bz,
                     double radius, double from, double to, double width, int rgb, double tail, double alpha) {
        if (alpha < 0.004 || Math.abs(to - from) < 1.0E-3) {
            return;
        }
        // the arc's plane's normal: the second strip of the cross stands along it
        double nx = ay * bz - az * by;
        double ny = az * bx - ax * bz;
        double nz = ax * by - ay * bx;
        double nl = Math.max(1.0E-6, Math.sqrt(nx * nx + ny * ny + nz * nz));
        nx /= nl;
        ny /= nl;
        nz /= nl;
        int steps = 24;
        for (int strip = 0; strip < 2; strip++) {
            for (int i = 0; i <= steps; i++) {
                double t = i / (double) steps;
                double a = from + (to - from) * t;
                double c = Math.cos(a);
                double s = Math.sin(a);
                double ox = ax * c + bx * s;
                double oy = ay * c + by * s;
                double oz = az * c + bz * s;
                double w = width * Math.sin(Math.PI * Math.min(1.0, t * 0.85 + 0.075));
                if (strip == 0) {
                    A[i * 3] = cx + ox * (radius - w * 0.5);
                    A[i * 3 + 1] = cy + oy * (radius - w * 0.5);
                    A[i * 3 + 2] = cz + oz * (radius - w * 0.5);
                    B[i * 3] = cx + ox * (radius + w * 0.5);
                    B[i * 3 + 1] = cy + oy * (radius + w * 0.5);
                    B[i * 3 + 2] = cz + oz * (radius + w * 0.5);
                } else {
                    A[i * 3] = cx + ox * radius - nx * w * 0.5;
                    A[i * 3 + 1] = cy + oy * radius - ny * w * 0.5;
                    A[i * 3 + 2] = cz + oz * radius - nz * w * 0.5;
                    B[i * 3] = cx + ox * radius + nx * w * 0.5;
                    B[i * 3 + 1] = cy + oy * radius + ny * w * 0.5;
                    B[i * 3 + 2] = cz + oz * radius + nz * w * 0.5;
                }
            }
            for (int i = 0; i < steps; i++) {
                int j = i + 1;
                int ci = FireMesh.argb(alpha * (tail + (1.0 - tail) * i / (double) steps), rgb);
                int cj = FireMesh.argb(alpha * (tail + (1.0 - tail) * j / (double) steps), rgb);
                FireMesh.quad(sink, A[i * 3], A[i * 3 + 1], A[i * 3 + 2], ci, B[i * 3], B[i * 3 + 1], B[i * 3 + 2], ci, B[j * 3],
                    B[j * 3 + 1], B[j * 3 + 2], cj, A[j * 3], A[j * 3 + 1], A[j * 3 + 2], cj);
            }
        }
    }

    /**
     * A claw's stroke through ({@code x}, {@code y}, {@code z}) as the body strikes along ({@code dx}, {@code dy}, {@code dz}) (unit):
     * three curved streaks side by side raked across the front, drawn toward the body's right turned {@code tilt} degrees up from
     * level (140: rising toward the left; 90: the arms crossed, two strokes in an X coming down), {@code reach} long, drawn in over 3
     * ticks and fading by {@link #CLAW_LIFE}; sparks thrown off its end. {@code charge} (0 to 1) makes it bolder.
     */
    public static void claw(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double tilt, double reach,
                            double charge, double age, int seed) {
        if (age < 0.0 || age > CLAW_LIFE) {
            return;
        }
        if (Math.abs(tilt - 90.0) < 1.0) {
            // the crossed arms coming down: two strokes from above, out of the upper corners to the lower ones
            stroke(sink, x, y, z, dx, dy, dz, -45.0, reach, charge, age, seed);
            stroke(sink, x, y, z, dx, dy, dz, -135.0, reach, charge, age, seed + 11);
            return;
        }
        stroke(sink, x, y, z, dx, dy, dz, tilt, reach, charge, age, seed);
    }

    static void stroke(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double tilt, double reach,
                       double charge, double age, int seed) {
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
        // the stroke's own line across the front, and the axis the three streaks stand apart along
        double lx = sx * Math.cos(t) + ux * Math.sin(t);
        double ly = uy * Math.sin(t);
        double lz = sz * Math.cos(t) + uz * Math.sin(t);
        double nx = -sx * Math.sin(t) + ux * Math.cos(t);
        double ny = uy * Math.cos(t);
        double nz = -sz * Math.sin(t) + uz * Math.cos(t);
        double radius = reach * 0.75;
        double half = Math.asin(Math.min(0.95, reach * 0.5 / radius));
        double front = clamp(age / 3.0);
        double fade = age < 3.0 ? 1.0 : clamp((CLAW_LIFE - age) / (CLAW_LIFE - 3.0));
        double bold = 0.75 + 0.25 * charge;
        // the arc bulges toward the way: its centre behind the point
        double cx = x - dx * radius * 0.92;
        double cy = y - dy * radius * 0.92;
        double cz = z - dz * radius * 0.92;
        double from = -half;
        double to = -half + 2.0 * half * front;
        double start = Math.max(from, to - 2.0 * half * 0.8);
        for (int k = -1; k <= 1; k++) {
            double off = k * 0.24 * (0.8 + 0.4 * reach / 3.0);
            double ox = cx + nx * off;
            double oy = cy + ny * off;
            double oz = cz + nz * off;
            double r = radius + k * 0.06;
            band(sink, ox, oy, oz, dx, dy, dz, lx, ly, lz, r, start, to, 0.34 * bold, CLAW_GLOW, 0.1, 0.45 * fade);
            band(sink, ox, oy, oz, dx, dy, dz, lx, ly, lz, r, start, to, 0.12 * bold, CLAW_CORE, 0.15, 0.95 * fade);
        }
        if (age > 1.5) {
            // sparks off the stroke's end, flying on along it
            double ex = cx + (dx * Math.cos(half) + lx * Math.sin(half)) * radius;
            double ey = cy + (dy * Math.cos(half) + ly * Math.sin(half)) * radius;
            double ez = cz + (dz * Math.cos(half) + lz * Math.sin(half)) * radius;
            double a = age - 1.5;
            for (int i = 0; i < 6; i++) {
                double sp = 0.25 + 0.2 * FireMesh.rand(seed, i);
                double vx = lx * sp + dx * 0.15 + (FireMesh.rand(seed, i + 9) - 0.5) * 0.2;
                double vy = ly * sp + dy * 0.15 + (FireMesh.rand(seed, i + 19) - 0.3) * 0.2;
                double vz = lz * sp + dz * 0.15 + (FireMesh.rand(seed, i + 29) - 0.5) * 0.2;
                FireMesh.streak(sink, ex + vx * a, ey + vy * a - 0.02 * a * a, ez + vz * a, vx, vy - 0.04 * a, vz, 0.35, 0.025, CLAW_GLOW,
                    0.9 * clamp(1.0 - a / 6.0));
            }
        }
    }

    /**
     * The jaws snapping shut at ({@code x}, {@code y}, {@code z}) as the head goes along ({@code dx}, {@code dz}): an upper and a lower
     * crescent of white closing on each other within 2 ticks, a ring of shock where they meet and sparks thrown forward; {@code size}
     * the mouth's height (blocks).
     */
    public static void bite(FireMesh.Sink sink, double x, double y, double z, double dx, double dz, double size, double age, int seed) {
        if (age < 0.0 || age > BITE_LIFE) {
            return;
        }
        double l = Math.max(1.0E-6, Math.sqrt(dx * dx + dz * dz));
        double fx = dx / l;
        double fz = dz / l;
        // the jaws close just ahead of the snout, where the head itself does not hide them
        x += fx * size * 0.7;
        z += fz * size * 0.7;
        double shut = clamp(age / 2.0);
        double fade = clamp((BITE_LIFE - age) / (BITE_LIFE - 2.0));
        double r = size * 0.9;
        // the jaws: two crescents in the head's own upright plane, each swinging to the point it meets the other at
        double open = (1.0 - shut) * 0.9 + 0.12;
        for (int jaw = -1; jaw <= 1; jaw += 2) {
            double a0 = jaw * open;
            double cx = x - fx * r;
            double cz = z - fz * r;
            band(sink, cx, y, cz, fx, 0.0, fz, 0.0, 1.0, 0.0, r, a0 + jaw * 0.6, a0, size * 0.22, AIR, 0.0, 0.85 * fade);
        }
        if (age >= 1.5) {
            double a = age - 1.5;
            double grow = clamp(a / 4.0);
            FireMesh.ring(sink, x, y, z, fx, 0.0, fz, size * (0.3 + 0.9 * grow), size * 0.25, size * 0.12, AIR, 0.8 * (1.0 - grow));
            for (int i = 0; i < 7; i++) {
                double ang = FireMesh.rand(seed, i) * Math.PI * 2.0;
                double sp = size * (0.12 + 0.1 * FireMesh.rand(seed, i + 7));
                double vx = fx * sp + Math.cos(ang) * -fz * sp * 0.8;
                double vy = Math.sin(ang) * sp * 0.8;
                double vz = fz * sp + Math.cos(ang) * fx * sp * 0.8;
                FireMesh.streak(sink, x + vx * a, y + vy * a, z + vz * a, vx, vy, vz, size * 0.3, size * 0.02, AIR, 0.9 * fade);
            }
        }
    }

    /**
     * The tail's sweep round the body at ({@code x}, {@code y}, {@code z}) (the feet) facing ({@code dx}, {@code dz}): a crescent of
     * wind {@code height} over the ground at the tail's reach ({@code radius}) running once round the body in 6 ticks (from behind,
     * past the right, across the front, past the left), white lines of shock riding with it; {@code turns} 2: twice round.
     * {@code upward}: the return, a crescent swung up through the front instead.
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
        double fade = age < 6.0 ? 1.0 : clamp((SWEEP_LIFE - age) / (SWEEP_LIFE - 6.0));
        if (upward) {
            double u = clamp(age / 4.0);
            double r = radius * 0.8;
            double cx = x;
            double cy = y + 0.4;
            double cz = z;
            // from low in front up over the head: angles from the front toward up, a broad crescent of dust with white lines in it
            double from = -0.3 + 1.2 * Math.max(0.0, u - 0.6);
            double to = -0.3 + 1.6 * u;
            band(sink, cx, cy, cz, fx, 0.0, fz, 0.0, 1.0, 0.0, r * 0.96, from, to, 1.1, DUST, 0.05, 0.5 * fade);
            band(sink, cx, cy, cz, fx, 0.0, fz, 0.0, 1.0, 0.0, r, from, to, 0.3, AIR, 0.1, 0.9 * fade);
            band(sink, cx, cy, cz, fx, 0.0, fz, 0.0, 1.0, 0.0, r * 0.86, from + 0.1, to - 0.05, 0.16, AIR, 0.1, 0.7 * fade);
            if (age > 2.0) {
                // grit flung up off the crescent's head
                double a = age - 2.0;
                double hx = cx + fx * Math.cos(to) * r;
                double hy = cy + Math.sin(to) * r;
                double hz = cz + fz * Math.cos(to) * r;
                for (int i = 0; i < 6; i++) {
                    double sp = 0.2 + 0.15 * FireMesh.rand(seed, i);
                    double vx = fx * (FireMesh.rand(seed, i + 6) - 0.3) * 0.3 + -fz * (FireMesh.rand(seed, i + 12) - 0.5) * 0.3;
                    double vy = sp;
                    double vz = fz * (FireMesh.rand(seed, i + 6) - 0.3) * 0.3 + fx * (FireMesh.rand(seed, i + 12) - 0.5) * 0.3;
                    FireMesh.streak(sink, hx + vx * a, hy + vy * a - 0.03 * a * a, hz + vz * a, vx, vy - 0.06 * a, vz, 0.4, 0.03, AIR,
                        0.8 * clamp(1.0 - a / 7.0));
                }
            }
            return;
        }
        double run = clamp(age / 6.0) * turns;
        // the front of the sweep: from behind (pi) down through the right (pi / 2), the front (0) and the left (-pi / 2)
        double head = Math.PI - run * Math.PI * 2.0;
        double tailLen = Math.PI * 1.1;
        double h = y + height;
        // in the plane of the ground: angle 0 the front, + toward the right
        band(sink, x, h, z, fx, 0.0, fz, rx, 0.0, rz, radius, head + tailLen, head, radius * 0.16 + 0.2, DUST, 0.0, 0.5 * fade);
        band(sink, x, h + 0.15, z, fx, 0.0, fz, rx, 0.0, rz, radius * 0.97, head + tailLen * 0.7, head, radius * 0.05 + 0.08, AIR, 0.0,
            0.9 * fade);
        band(sink, x, h - 0.2, z, fx, 0.0, fz, rx, 0.0, rz, radius * 1.04, head + tailLen * 0.5, head, radius * 0.04 + 0.06, AIR, 0.0,
            0.7 * fade);
        // dust thrown off the front
        if (age < 7.0) {
            for (int i = 0; i < 5; i++) {
                double a = head + 0.25 * i;
                double px = x + (fx * Math.cos(a) + rx * Math.sin(a)) * radius;
                double pz = z + (fz * Math.cos(a) + rz * Math.sin(a)) * radius;
                // the sweep's own way round: along -d(angle)
                double vx = -(-fx * Math.sin(a) + rx * Math.cos(a));
                double vz = -(-fz * Math.sin(a) + rz * Math.cos(a));
                FireMesh.streak(sink, px, h + 0.1 * i, pz, vx, 0.05, vz, 0.5 + radius * 0.06, 0.03 + radius * 0.004, DUST, 0.7 * fade);
            }
        }
    }

    /**
     * The beast's roar going out all round from ({@code x}, {@code y}, {@code z}): a pulse every 5 ticks while it sounds
     * ({@code sustain} ticks), each a ring of shock over the ground running out to {@code radius} with a second higher one behind it
     * and white streaks racing outward with them; {@code charge} makes them bolder.
     */
    public static void quake(FireMesh.Sink sink, double x, double y, double z, double radius, double charge, int sustain, double age,
                             int seed) {
        int pulses = Math.max(1, sustain / 5 + 1);
        for (int k = 0; k < pulses; k++) {
            double a = age - k * 5.0;
            if (a < 0.0 || a > PULSE_LIFE) {
                continue;
            }
            double u = a / PULSE_LIFE;
            double r = 2.0 + (radius - 2.0) * Math.sqrt(u);
            double fade = (1.0 - u) * (0.65 + 0.35 * charge);
            FireMesh.ring(sink, x, y + 0.4, z, 0.0, 1.0, 0.0, r, 1.2 + r * 0.06, 0.5, AIR, 0.75 * fade);
            FireMesh.ring(sink, x, y + 3.0 + 1.5 * u, z, 0.0, 1.0, 0.0, r * 0.82, 0.8 + r * 0.04, 0.8, AIR, 0.45 * fade);
            FireMesh.ring(sink, x, y + 0.2, z, 0.0, 1.0, 0.0, r * 0.94, 1.6 + r * 0.08, 0.3, DUST, 0.45 * fade);
            for (int i = 0; i < 14; i++) {
                double ang = (i + FireMesh.rand(seed + k, i)) / 14.0 * Math.PI * 2.0;
                double cs = Math.cos(ang);
                double sn = Math.sin(ang);
                double rr = r * (0.9 + 0.1 * FireMesh.rand(seed + k, i + 20));
                double hy = y + 0.6 + 4.0 * FireMesh.rand(seed + k, i + 40);
                FireMesh.streak(sink, x + cs * rr, hy, z + sn * rr, cs, 0.0, sn, 1.2 + radius * 0.05, 0.05, AIR, 0.8 * fade);
            }
        }
    }

    /**
     * X Calibur's mark at ({@code x}, {@code y}, {@code z}) (on the ground) where the crossed blow landed, the body facing
     * ({@code dx}, {@code dz}): two fissures crossed in an X, {@code arm} blocks from the middle each way, glowing hot at first and
     * cooling dark, rubble along their lips and chips of rock thrown up as they open; gone by {@link #SCAR_LIFE}.
     */
    public static void scar(FireMesh.Sink sink, double x, double y, double z, double dx, double dz, double arm, double charge, double age,
                            int seed) {
        if (age < 0.0 || age > SCAR_LIFE) {
            return;
        }
        double l = Math.max(1.0E-6, Math.sqrt(dx * dx + dz * dz));
        double fx = dx / l;
        double fz = dz / l;
        double open = clamp(age / 3.0);
        double fade = clamp((SCAR_LIFE - age) / 30.0);
        double hot = clamp(1.0 - age / 24.0);
        double yy = y + 0.03;
        for (int s = 0; s < 2; s++) {
            double ang = s == 0 ? Math.PI / 4.0 : -Math.PI / 4.0;
            double ax = fx * Math.cos(ang) - fz * Math.sin(ang);
            double az = fz * Math.cos(ang) + fx * Math.sin(ang);
            double px = -az;
            double pz = ax;
            int steps = 14;
            for (int i = 0; i < steps; i++) {
                double t0 = -1.0 + 2.0 * i / steps;
                double t1 = -1.0 + 2.0 * (i + 1) / steps;
                double w0 = (0.32 + 0.12 * charge) * (1.0 - Math.abs(t0) * 0.75) * (0.8 + 0.4 * FireMesh.rand(seed + s, i)) * open;
                double w1 = (0.32 + 0.12 * charge) * (1.0 - Math.abs(t1) * 0.75) * (0.8 + 0.4 * FireMesh.rand(seed + s, i + 1)) * open;
                double j0 = (FireMesh.rand(seed + s, i + 40) - 0.5) * 0.18;
                double j1 = (FireMesh.rand(seed + s, i + 41) - 0.5) * 0.18;
                double x0 = x + ax * t0 * arm * open + px * j0;
                double z0 = z + az * t0 * arm * open + pz * j0;
                double x1 = x + ax * t1 * arm * open + px * j1;
                double z1 = z + az * t1 * arm * open + pz * j1;
                int glow = FireMesh.argb(fade * (0.5 + 0.5 * hot), FireMesh.mix(ROCK, CLAW_GLOW, hot));
                int deep = FireMesh.argb(fade, FireMesh.mix(PIT, CLAW_CORE, hot * 0.8));
                // the lips glowing, the fissure itself dark (hot white at first)
                FireMesh.quad(sink, x0 - px * w0 * 1.7, yy, z0 - pz * w0 * 1.7, FireMesh.argb(0.0, ROCK), x1 - px * w1 * 1.7, yy, z1 - pz * w1 * 1.7,
                    FireMesh.argb(0.0, ROCK), x1, yy + 0.005, z1, glow, x0, yy + 0.005, z0, glow);
                FireMesh.quad(sink, x0, yy + 0.005, z0, glow, x1, yy + 0.005, z1, glow, x1 + px * w1 * 1.7, yy, z1 + pz * w1 * 1.7,
                    FireMesh.argb(0.0, ROCK), x0 + px * w0 * 1.7, yy, z0 + pz * w0 * 1.7, FireMesh.argb(0.0, ROCK));
                FireMesh.quad(sink, x0 - px * w0 * 0.5, yy + 0.01, z0 - pz * w0 * 0.5, deep, x1 - px * w1 * 0.5, yy + 0.01, z1 - pz * w1 * 0.5,
                    deep, x1 + px * w1 * 0.5, yy + 0.01, z1 + pz * w1 * 0.5, deep, x0 + px * w0 * 0.5, yy + 0.01, z0 + pz * w0 * 0.5, deep);
                // rubble on its lips
                if (i % 2 == 0) {
                    double side = FireMesh.rand(seed + s, i + 60) < 0.5 ? -1.0 : 1.0;
                    FireMesh.shard(sink, x0 + px * side * w0 * 1.3, yy + 0.08, z0 + pz * side * w0 * 1.3, 0.14 + 0.1 * FireMesh.rand(seed + s, i + 70),
                        FireMesh.rand(seed + s, i + 80) * 6.0, seed + s * 31 + i, ROCK, fade);
                }
            }
        }
        // chips of rock thrown up as it opens
        if (age < 16.0) {
            for (int i = 0; i < 12; i++) {
                double ang = FireMesh.rand(seed, i + 100) * Math.PI * 2.0;
                double sp = 0.12 + 0.12 * FireMesh.rand(seed, i + 110);
                double vy = 0.3 + 0.25 * FireMesh.rand(seed, i + 120);
                double h = vy * age - 0.04 * age * age;
                if (h < -0.1) {
                    continue;
                }
                FireMesh.shard(sink, x + Math.cos(ang) * sp * age, y + Math.max(0.0, h), z + Math.sin(ang) * sp * age, 0.12, age * 0.5,
                    seed + i, ROCK, clamp((16.0 - age) / 4.0));
            }
        }
    }

    /**
     * Extinction Event's crater at ({@code x}, {@code y}, {@code z}) (on the ground), {@code radius} across: a bowl of dark broken ground,
     * cracks running out of it to half as far again, a rim of thrown-up rock round it; it stays {@code life} ticks and fades over the
     * last 40.
     */
    public static void crater(FireMesh.Sink sink, double x, double y, double z, double radius, double age, double life, int seed) {
        if (age < 0.0 || age > life) {
            return;
        }
        double open = clamp(age / 2.0);
        double fade = clamp((life - age) / 40.0);
        double r = radius * open;
        int around = 28;
        // the bowl: rings of churned earth, deepest in the middle, and a lighter lip of thrown-up ground round it
        for (int ring = 0; ring < 5; ring++) {
            double r0 = r * ring / 5.0;
            double r1 = r * (ring + 1) / 5.0;
            double w0 = ring / 5.0;
            double w1 = (ring + 1) / 5.0;
            int c0 = FireMesh.argb(fade * (ring == 4 ? 0.55 : 0.7 - 0.08 * ring), ring == 4 ? LIP : FireMesh.mix(PIT, ROCK, w0));
            int c1 = FireMesh.argb(fade * (ring == 4 ? 0.0 : ring == 3 ? 0.55 : 0.7 - 0.08 * (ring + 1)),
                ring >= 3 ? LIP : FireMesh.mix(PIT, ROCK, w1));
            for (int i = 0; i < around; i++) {
                double a0 = i * Math.PI * 2.0 / around;
                double a1 = (i + 1) * Math.PI * 2.0 / around;
                FireMesh.quad(sink, x + Math.cos(a0) * r0, y + 0.02, z + Math.sin(a0) * r0, c0, x + Math.cos(a0) * r1, y + 0.02,
                    z + Math.sin(a0) * r1, c1, x + Math.cos(a1) * r1, y + 0.02, z + Math.sin(a1) * r1, c1, x + Math.cos(a1) * r0, y + 0.02,
                    z + Math.sin(a1) * r0, c0);
            }
        }
        // fissures out of it: jagged, each in three kinked pieces narrowing to nothing, the colour of the broken earth
        for (int i = 0; i < 9; i++) {
            double a = (i + FireMesh.rand(seed, i)) / 9.0 * Math.PI * 2.0;
            double len = r * (0.35 + 0.35 * FireMesh.rand(seed, i + 10));
            double px = x + Math.cos(a) * r * 0.75;
            double pz = z + Math.sin(a) * r * 0.75;
            double w = 0.16 + 0.08 * FireMesh.rand(seed, i + 20);
            for (int k = 0; k < 3; k++) {
                double turn = a + (FireMesh.rand(seed, i * 3 + k + 70) - 0.5) * 0.9;
                double cs = Math.cos(turn);
                double sn = Math.sin(turn);
                double qx = px + cs * len / 3.0;
                double qz = pz + sn * len / 3.0;
                double w1 = w * (2 - k) / 3.0;
                double w0 = w * (3 - k) / 3.0;
                int c0 = FireMesh.argb(fade * 0.8 * (1.0 - k * 0.2), PIT);
                int c1 = FireMesh.argb(fade * 0.8 * (1.0 - (k + 1) * 0.2), PIT);
                FireMesh.quad(sink, px - sn * w0, y + 0.025, pz + cs * w0, c0, qx - sn * w1, y + 0.025, qz + cs * w1, c1, qx + sn * w1, y + 0.025,
                    qz - cs * w1, c1, px + sn * w0, y + 0.025, pz - cs * w0, c0);
                px = qx;
                pz = qz;
            }
        }
        // the rim of rock
        for (int i = 0; i < 26; i++) {
            double a = (i + FireMesh.rand(seed, i + 30)) / 26.0 * Math.PI * 2.0;
            double rr = r * (0.92 + 0.2 * FireMesh.rand(seed, i + 40));
            double size = 0.25 + 0.35 * FireMesh.rand(seed, i + 50) * Math.min(1.5, radius / 5.0);
            FireMesh.shard(sink, x + Math.cos(a) * rr, y + size * 0.35, z + Math.sin(a) * rr, size, FireMesh.rand(seed, i + 60) * 6.0,
                seed + i, ROCK, fade);
        }
    }
}

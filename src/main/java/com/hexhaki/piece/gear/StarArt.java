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
package com.hexhaki.piece.gear;

import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.gomu.GomuArt;
import com.hexhaki.piece.gomu.GomuClock;
import com.hexhaki.piece.radiance.Prism;

/**
 * Star Gun's light and air (client/gomu/GomuFx draws them round the arm; pure, beside the eye, blocks and ticks). With Haki on the coated
 * fist shines: white light, blue at its edges, gathers into it, runs along the arm as it flies, opens as a five-pointed star behind the
 * body it bends and bursts through it as a greater one. With Haki off the same shapes are the air's: rings, smoke and cartoon stars.
 * Soft glows go through radiance/Prism's sheet, everything else is flat-shaded faces into the sink.
 */
public final class StarArt {
    static final int WHITE = 0xFFFFFF;
    static final int ICE = 0xE4F5FF;
    static final int SKY = 0x9FD6FF;
    static final int LILAC = 0xD9CFFF;
    static final int CREAM = 0xFFF6D6;
    static final double TAU = Math.PI * 2.0;
    /** How long the burst lasts, and how long a star the fist left on its way. */
    public static final double BURST_LIFE = 34.0;
    static final double PASSED_LIFE = 11.0;
    static final double EVERY = 8.0;

    private static final double[] B = new double[6];
    private static final double[] C = new double[6];

    private StarArt() {
    }

    // ------------------------------------------------------------------------------------------------------ the pieces

    static double rand(int seed, int i) {
        return FireMesh.rand(seed, i);
    }

    static double sat(double v) {
        return GomuClock.clamp(v, 0.0, 1.0);
    }

    static double ease(double v) {
        return GomuClock.smooth(v);
    }

    static int many(int full, int least) {
        return least + (int) Math.round((full - least) * sat(FireMesh.quality));
    }

    static void gas(double x, double y, double z, int rgb, double radius, double alpha) {
        Prism.gas(new Prism.V(x, y, z), rgb, radius, alpha);
    }

    /** A line of light turned to the eye, bright along its middle and gone at its edges. */
    static void line(FireMesh.Sink sink, double ax, double ay, double az, double bx, double by, double bz, double wa, double wb, int rgb, double fa,
                     double fb) {
        if (Math.max(fa, fb) < 0.008 || Math.max(wa, wb) < 0.0005) {
            return;
        }
        double dx = bx - ax;
        double dy = by - ay;
        double dz = bz - az;
        double vx = dy * az - dz * ay;
        double vy = dz * ax - dx * az;
        double vz = dx * ay - dy * ax;
        double l = Math.sqrt(vx * vx + vy * vy + vz * vz);
        if (l < 1.0E-9) {
            return;
        }
        vx /= l;
        vy /= l;
        vz /= l;
        int a = FireMesh.argb(fa, rgb);
        int b = FireMesh.argb(fb, rgb);
        int none = FireMesh.argb(0.0, rgb);
        FireMesh.quad(sink, ax, ay, az, a, bx, by, bz, b, bx + vx * wb, by + vy * wb, bz + vz * wb, none, ax + vx * wa, ay + vy * wa, az + vz * wa, none);
        FireMesh.quad(sink, bx, by, bz, b, ax, ay, az, a, ax - vx * wa, ay - vy * wa, az - vz * wa, none, bx - vx * wb, by - vy * wb, bz - vz * wb, none);
    }

    /** The same with its coloured glow round a white heart. */
    static void shine(FireMesh.Sink sink, double ax, double ay, double az, double bx, double by, double bz, double wa, double wb, int rgb, double fa,
                      double fb) {
        line(sink, ax, ay, az, bx, by, bz, wa * 2.6, wb * 2.6, rgb, fa * 0.6, fb * 0.6);
        // the heart a hair nearer the eye than its glow: two lights in one plane would fight for every pixel
        double k = 0.995;
        line(sink, ax * k, ay * k, az * k, bx * k, by * k, bz * k, wa, wb, WHITE, fa, fb);
    }

    /** A twinkle facing the eye: four long rays, four short. */
    static void glint(FireMesh.Sink sink, double x, double y, double z, double size, double turn, int rgb, double alpha) {
        double d = Math.sqrt(x * x + y * y + z * z);
        if (size < 0.01 || alpha < 0.01 || d < 0.2) {
            return;
        }
        double s = Math.min(size, Math.max(0.07, d * 0.6));
        FireMesh.basis(x / d, y / d, z / d, C);
        for (int i = 0; i < 8; i++) {
            double a = turn + i * Math.PI / 4.0;
            double go = s * (i % 2 == 1 ? 0.34 : i % 4 == 0 ? 1.0 : 0.72);
            double ox = C[0] * Math.cos(a) + C[3] * Math.sin(a);
            double oy = C[1] * Math.cos(a) + C[4] * Math.sin(a);
            double oz = C[2] * Math.cos(a) + C[5] * Math.sin(a);
            shine(sink, x, y, z, x + ox * go, y + oy * go, z + oz * go, s * (i % 2 == 1 ? 0.05 : 0.085), 0.0, rgb, alpha, 0.0);
        }
    }

    /** A splinter of light, pointed at both ends, flying along ({@code vx}, {@code vy}, {@code vz}) (unit). */
    static void splinter(FireMesh.Sink sink, double x, double y, double z, double vx, double vy, double vz, double length, double width, int rgb,
                         double alpha) {
        double hx = x + vx * length * 0.35;
        double hy = y + vy * length * 0.35;
        double hz = z + vz * length * 0.35;
        shine(sink, x - vx * length * 0.65, y - vy * length * 0.65, z - vz * length * 0.65, x, y, z, 0.0, width, rgb, 0.0, alpha);
        shine(sink, x, y, z, hx, hy, hz, width, 0.0, rgb, alpha, alpha * 0.8);
    }

    /**
     * A five-pointed star of light round the way ({@code b}: two directions square to it), {@code r} from its middle to its points: a band
     * of light along its outline, glowing outward, and a breath of light inside it toward the points.
     */
    static void star(FireMesh.Sink sink, double x, double y, double z, double[] b, double r, double spin, double width, int rgb, double alpha,
                     double inside) {
        if (alpha < 0.01 || r < 0.03) {
            return;
        }
        double[] q = new double[30];
        for (int k = 0; k < 10; k++) {
            double a = spin + k * Math.PI / 5.0;
            double d = k % 2 == 0 ? 1.0 : 0.44;
            q[k * 3] = b[0] * Math.cos(a) * d + b[3] * Math.sin(a) * d;
            q[k * 3 + 1] = b[1] * Math.cos(a) * d + b[4] * Math.sin(a) * d;
            q[k * 3 + 2] = b[2] * Math.cos(a) * d + b[5] * Math.sin(a) * d;
        }
        double w = width / r;
        int heart = FireMesh.argb(alpha, WHITE);
        int glow = FireMesh.argb(alpha * 0.75, rgb);
        int none = FireMesh.argb(0.0, rgb);
        int breath = FireMesh.argb(alpha * inside, rgb);
        for (int k = 0; k < 10; k++) {
            int i = k * 3;
            int j = (k + 1) % 10 * 3;
            band(sink, x, y, z, q, i, j, r, 1.0 - w * 0.5, 1.0 + w * 0.5, heart, heart);
            band(sink, x, y, z, q, i, j, r, 1.0 + w * 0.5, 1.0 + w * 2.6, glow, none);
            band(sink, x, y, z, q, i, j, r, 1.0 - w * 0.5, Math.max(0.0, 1.0 - w * 2.0), glow, breath);
            band(sink, x, y, z, q, i, j, r, Math.max(0.0, 1.0 - w * 2.0), 0.0, breath, none);
        }
    }

    private static void band(FireMesh.Sink sink, double x, double y, double z, double[] q, int i, int j, double r, double from, double to, int near,
                             int far) {
        if (from == to) {
            return;
        }
        double f = from * r;
        double t = to * r;
        FireMesh.quad(sink, x + q[i] * f, y + q[i + 1] * f, z + q[i + 2] * f, near, x + q[j] * f, y + q[j + 1] * f, z + q[j + 2] * f, near,
            x + q[j] * t, y + q[j + 1] * t, z + q[j + 2] * t, far, x + q[i] * t, y + q[i + 1] * t, z + q[i + 2] * t, far);
    }

    /** An arc of light round ({@code x}, {@code y}, {@code z}) in the plane of {@code b}. */
    static void sweep(FireMesh.Sink sink, double x, double y, double z, double[] b, double r, double from, double length, double width, int rgb,
                      double alpha) {
        int steps = many(14, 7);
        for (int k = 0; k < steps; k++) {
            double u = k / (double) steps;
            double v = (k + 1.0) / steps;
            double a = from + length * u;
            double c = from + length * v;
            shine(sink, x + (b[0] * Math.cos(a) + b[3] * Math.sin(a)) * r, y + (b[1] * Math.cos(a) + b[4] * Math.sin(a)) * r,
                z + (b[2] * Math.cos(a) + b[5] * Math.sin(a)) * r, x + (b[0] * Math.cos(c) + b[3] * Math.sin(c)) * r,
                y + (b[1] * Math.cos(c) + b[4] * Math.sin(c)) * r, z + (b[2] * Math.cos(c) + b[5] * Math.sin(c)) * r,
                width * Math.sin(Math.PI * u), width * Math.sin(Math.PI * v), rgb, alpha * Math.sin(Math.PI * u), alpha * Math.sin(Math.PI * v));
        }
    }

    // ------------------------------------------------------------------------------------------------------ wound up

    /**
     * Light (or, {@code shining} off, the air) gathering into the fist at ({@code x}, {@code y}, {@code z}) of radius {@code r}, wound up for
     * {@code t}; {@code scale} smaller beside the eye.
     */
    public static void gather(FireMesh.Sink sink, double x, double y, double z, double wx, double wy, double wz, double t, double r, double scale,
                              boolean shining, int seed) {
        double u = StarClock.wound(t);
        FireMesh.basis(wx, wy, wz, B);
        double[] b = B.clone();
        if (shining) {
            gas(x, y, z, SKY, r * (2.6 + 1.6 * u) * scale, 0.5 * ease(u * 1.5));
            gas(x, y, z, WHITE, r * (1.9 + 0.5 * u) * scale, 0.4 * u);
        }
        int motes = many(30, 12);
        for (int k = 0; k < motes; k++) {
            double life = 7.0 + 5.0 * rand(seed, k);
            double at = t / life + rand(seed, k + 50);
            double q = at - Math.floor(at);
            int own = seed + k * 131 + (int) Math.floor(at) * 7919;
            if (t < q * life) {
                continue; // it would have set out before the wind-up began
            }
            double a = rand(own, 1) * TAU + q * 1.9;
            double h = rand(own, 2) * 2.0 - 1.0;
            double flat = Math.sqrt(1.0 - h * h);
            double far = (r * 0.9 + (2.0 + 1.9 * rand(own, 3)) * Math.pow(1.0 - q, 1.5) * scale);
            double ox = (b[0] * Math.cos(a) + b[3] * Math.sin(a)) * flat + wx * h;
            double oy = (b[1] * Math.cos(a) + b[4] * Math.sin(a)) * flat + wy * h;
            double oz = (b[2] * Math.cos(a) + b[5] * Math.sin(a)) * flat + wz * h;
            double alpha = Math.sin(Math.PI * Math.min(1.0, q * 1.1)) * (shining ? 0.95 : 0.55);
            splinter(sink, x + ox * far, y + oy * far, z + oz * far, -ox, -oy, -oz, (0.35 + 0.8 * q) * scale, 0.028 * scale * (shining ? 1.0 : 0.8),
                shining ? k % 3 == 0 ? LILAC : SKY : ICE, alpha);
        }
        // the air drawn in with every breath the fist takes
        for (int k = 0; k < 3; k++) {
            double age = (t - k * StarClock.WIND / 3.0) / 7.0;
            if (age > 0.0 && age < 1.0) {
                GomuArt.ring(sink, x, y, z, wx, wy, wz, (r + 2.0 * (1.0 - age) * (1.0 - age)) * scale + r * 0.4, 0.34 * scale * (1.0 - age * 0.5), 0.0,
                    shining ? ICE : WHITE, 0.75 * Math.sin(Math.PI * age));
            }
        }
        if (!shining) {
            return;
        }
        for (int k = 0; k < 3; k++) {
            // three arcs of light turning about it, each in a plane of its own
            double tilt = k * 1.05 + t * 0.05;
            FireMesh.basis(wx * Math.cos(tilt) + b[0] * Math.sin(tilt), wy * Math.cos(tilt) + b[1] * Math.sin(tilt),
                wz * Math.cos(tilt) + b[2] * Math.sin(tilt), B);
            sweep(sink, x, y, z, B, r * (1.35 + 0.16 * k) * (0.85 + 0.15 * scale), t * (0.34 + 0.05 * k) * (k == 1 ? -1.0 : 1.0) + k * 2.1, 2.3,
                0.045 * scale * (0.6 + r), k == 1 ? LILAC : SKY, 0.9 * ease(u * 1.8 - 0.3 * k));
        }
        double last = ease((t - StarClock.WIND + 6.0) / 6.0);
        double fx = x + wx * r * 1.05;
        double fy = y + wy * r * 1.05;
        double fz = z + wz * r * 1.05;
        glint(sink, fx, fy, fz, scale * (0.5 * u + 1.7 * last), 0.2 + t * 0.03, SKY, 0.55 * u + 0.45 * last);
    }

    // ------------------------------------------------------------------------------------------------------ thrown

    /** The fist on its way: {@code t} since it was thrown from the shoulder ({@code sx}, {@code sy}, {@code sz}), {@code reach} blocks. */
    public static void flight(FireMesh.Sink sink, double sx, double sy, double sz, double wx, double wy, double wz, double t, double reach,
                              boolean shining, int seed) {
        double out = StarClock.out(reach);
        FireMesh.basis(wx, wy, wz, B);
        double[] b = B.clone();
        // a star left standing in the air at every stretch it passed
        for (double at = 4.0; at < reach - 1.5; at += EVERY) {
            double age = t - passed(at, reach);
            if (age < 0.0 || age > PASSED_LIFE) {
                continue;
            }
            double u = age / PASSED_LIFE;
            double open = 1.0 - Math.pow(1.0 - u, 3.0);
            double x = sx + wx * at;
            double y = sy + wy * at;
            double z = sz + wz * at;
            double r = StarClock.FULL * (1.3 + 2.4 * open);
            if (shining) {
                star(sink, x, y, z, b, r * 1.35, at * 0.7 + u * 0.8, 0.09 * (1.0 - u * 0.6), SKY, 0.95 * (1.0 - u), 0.12);
            } else {
                GomuArt.ring(sink, x, y, z, wx, wy, wz, r, 0.5 * (1.0 - 0.6 * u), -0.3, WHITE, 0.6 * (1.0 - u));
            }
        }
        if (t <= 0.0 || t >= out + 5.0) {
            return;
        }
        double at = StarClock.fist(t, reach);
        double fade = 1.0 - ease((t - out) / 5.0);
        if (at <= 0.0) {
            return; // it is still coming from behind its user
        }
        double r = StarClock.thrown(t, reach);
        double x = sx + wx * at;
        double y = sy + wy * at;
        double z = sz + wz * at;
        double k = Math.min(1.0, t / out * 3.0) * fade;
        if (t < out) {
            // the air pressed in front of the knuckles
            GomuArt.ring(sink, x + wx * r, y + wy * r, z + wz * r, -wx, -wy, -wz, r * 0.85, r * 1.1, r * 1.6, WHITE, 0.6 * k);
        }
        int streaks = many(12, 6);
        double tail = Math.min(at * 0.7, 7.0);
        for (int i = 0; i < streaks; i++) {
            double a = i * TAU / streaks + 0.4;
            double d = r * (1.15 + 0.5 * rand(seed, i));
            double px = x + (b[0] * Math.cos(a) + b[3] * Math.sin(a)) * d;
            double py = y + (b[1] * Math.cos(a) + b[4] * Math.sin(a)) * d;
            double pz = z + (b[2] * Math.cos(a) + b[5] * Math.sin(a)) * d;
            double l = tail * (0.5 + 0.5 * rand(seed, i + 30));
            if (shining) {
                shine(sink, px, py, pz, px - wx * l, py - wy * l, pz - wz * l, 0.055, 0.0, i % 3 == 0 ? LILAC : SKY, 0.95 * k, 0.0);
            } else {
                line(sink, px, py, pz, px - wx * l, py - wy * l, pz - wz * l, 0.06, 0.0, ICE, 0.75 * k, 0.0);
            }
        }
        if (!shining) {
            return;
        }
        gas(x, y, z, SKY, r * 4.2, 0.55 * fade);
        gas(x, y, z, WHITE, r * 2.5, 0.65 * fade);
        // two ribbons of light wound about the arm, running after the fist
        int steps = many(40, 18);
        double span = Math.min(at - 0.6, 15.0);
        for (int s = 0; s < 2 && span > 0.5; s++) {
            double px = 0.0;
            double py = 0.0;
            double pz = 0.0;
            double pw = 0.0;
            double pf = 0.0;
            for (int i = 0; i <= steps; i++) {
                double u = i / (double) steps;
                double d = at - span * u;
                double a = d * 0.95 - t * 0.9 + s * Math.PI;
                double round = r * (1.12 - 0.35 * u) + 0.1 * Math.sin(d * 1.3 + s);
                double qx = sx + wx * d + (b[0] * Math.cos(a) + b[3] * Math.sin(a)) * round;
                double qy = sy + wy * d + (b[1] * Math.cos(a) + b[4] * Math.sin(a)) * round;
                double qz = sz + wz * d + (b[2] * Math.cos(a) + b[5] * Math.sin(a)) * round;
                double w = 0.1 * (1.0 - 0.7 * u);
                double f = fade * Math.pow(1.0 - u, 1.2);
                if (i > 0) {
                    shine(sink, px, py, pz, qx, qy, qz, pw, w, s == 0 ? SKY : LILAC, pf, f);
                }
                px = qx;
                py = qy;
                pz = qz;
                pw = w;
                pf = f;
            }
        }
        glint(sink, x + wx * r, y + wy * r, z + wz * r, 1.9, 0.3 + t * 0.12, SKY, fade);
    }

    /** When the fist passed {@code at} blocks from the shoulder. */
    static double passed(double at, double reach) {
        double lo = 0.0;
        double hi = StarClock.out(reach);
        for (int k = 0; k < 14; k++) {
            double m = (lo + hi) * 0.5;
            if (StarClock.fist(m, reach) < at) {
                lo = m;
            } else {
                hi = m;
            }
        }
        return hi;
    }

    // ------------------------------------------------------------------------------------------------------ pressed into a body

    /** The fist pressing into a body at ({@code x}, {@code y}, {@code z}) for {@code t}: what gathers behind and round it. */
    public static void press(FireMesh.Sink sink, double x, double y, double z, double wx, double wy, double wz, double t, boolean shining, int seed) {
        if (t < 0.0 || t > StarClock.BEND + 4.0) {
            return;
        }
        double u = sat(t / StarClock.BEND);
        double shake = StarClock.trembling(t);
        FireMesh.basis(wx, wy, wz, B);
        double[] b = B.clone();
        double jolt = shake * 0.07;
        double jx = jolt * Math.sin(t * 5.1);
        double jy = jolt * Math.sin(t * 6.3 + 1.0);
        // the smack
        if (t < 8.0) {
            double q = t / 8.0;
            double open = 1.0 - (1.0 - q) * (1.0 - q);
            GomuArt.ring(sink, x, y, z, -wx, -wy, -wz, 0.7 + 3.4 * open, 0.9 * (1.0 - 0.7 * q), 0.5, WHITE, 0.95 * (1.0 - q));
            if (shining) {
                glint(sink, x - wx * 0.7, y - wy * 0.7, z - wz * 0.7, 4.0 * open, 0.4, SKY, 1.0 - q);
            }
        }
        // the press itself: pulses racing out of it, quicker and quicker
        for (int k = 0; k < 5; k++) {
            double beat = beats(u) + k / 5.0;
            double q = beat - Math.floor(beat);
            double open = 1.0 - (1.0 - q) * (1.0 - q);
            GomuArt.ring(sink, x + wx * 0.3, y + wy * 0.3, z + wz * 0.3, wx, wy, wz, 0.8 + (1.6 + 2.2 * u) * open, 0.3 * (1.0 - 0.5 * q), 0.12,
                shining ? ICE : WHITE, (0.15 + 0.5 * u) * Math.sin(Math.PI * Math.min(1.0, q * 1.4 + 0.1)) * (1.0 - q));
        }
        int sparks = many(10 + (int) (26 * u), 5);
        for (int k = 0; k < sparks; k++) {
            double life = 5.0 + 4.0 * rand(seed, k + 10);
            double at = t / life + rand(seed, k + 40);
            double q = at - Math.floor(at);
            int own = seed + k * 977 + (int) Math.floor(at) * 7919;
            double a = rand(own, 1) * TAU;
            double lean = rand(own, 2) * 0.9 - 0.55;
            double ox = b[0] * Math.cos(a) + b[3] * Math.sin(a) + wx * lean;
            double oy = b[1] * Math.cos(a) + b[4] * Math.sin(a) + wy * lean;
            double oz = b[2] * Math.cos(a) + b[5] * Math.sin(a) + wz * lean;
            double l = Math.sqrt(ox * ox + oy * oy + oz * oz);
            double far = 0.6 + (1.3 + 2.4 * u) * rand(own, 3) * (1.0 - (1.0 - q) * (1.0 - q));
            splinter(sink, x + ox / l * far, y + oy / l * far, z + oz / l * far, ox / l, oy / l, oz / l, 0.7 * (1.0 - q) + 0.12, 0.03,
                shining ? k % 4 == 0 ? CREAM : SKY : ICE, (1.0 - q) * (shining ? 1.0 : 0.6));
        }
        if (!shining) {
            return;
        }
        // the star opening behind the body, and its rays
        double grown = ease(t / 9.0) * 0.45 + 0.55 * u;
        double r = 0.9 + 3.3 * grown + 0.12 * shake * Math.sin(t * 4.4);
        double back = 1.7;
        double px = x + wx * back + b[0] * jx + b[3] * jy;
        double py = y + wy * back + b[1] * jx + b[4] * jy;
        double pz = z + wz * back + b[2] * jx + b[5] * jy;
        double lit = 0.35 + 0.65 * u;
        gas(px, py, pz, SKY, r * 1.5, 0.45 * lit);
        gas(px, py, pz, WHITE, r * 0.85, 0.5 * lit);
        star(sink, px, py, pz, b, r, Math.PI * 0.5 + t * 0.018, 0.1 + 0.07 * u, SKY, lit, 0.26);
        star(sink, px + wx * 0.05, py + wy * 0.05, pz + wz * 0.05, b, r * 0.55, Math.PI * 0.3 - t * 0.03, 0.06, LILAC, lit * 0.8, 0.1);
        for (int k = 0; k < 10; k++) {
            double a = Math.PI * 0.5 + t * 0.018 + k * Math.PI / 5.0;
            double beam = r * (k % 2 == 0 ? 1.0 : 0.46);
            double go = beam + (0.5 + 1.9 * u) * (k % 2 == 0 ? 1.0 : 0.6) * (0.75 + 0.25 * Math.sin(t * 1.7 + k * 2.0));
            double ox = b[0] * Math.cos(a) + b[3] * Math.sin(a);
            double oy = b[1] * Math.cos(a) + b[4] * Math.sin(a);
            double oz = b[2] * Math.cos(a) + b[5] * Math.sin(a);
            shine(sink, px + ox * beam, py + oy * beam, pz + oz * beam, px + ox * go, py + oy * go, pz + oz * go, 0.06 + 0.05 * u, 0.0, SKY, lit, 0.0);
        }
    }

    /** How many pulses the press has sent out by {@code u} of it. */
    static double beats(double u) {
        return 1.4 * u + 3.4 * u * u;
    }

    // ------------------------------------------------------------------------------------------------------ gone through

    /** The fist going through ({@code body}: a body flung off it; else it landed on nothing, or a wall) {@code age} ago. */
    public static void burst(FireMesh.Sink sink, double x, double y, double z, double wx, double wy, double wz, double age, boolean body,
                             boolean shining, int seed) {
        if (age < 0.0 || age > BURST_LIFE) {
            return;
        }
        double big = body ? 1.0 : 0.62;
        FireMesh.basis(wx, wy, wz, B);
        double[] b = B.clone();
        if (age < 5.0) {
            double u = age / 5.0;
            FireMesh.shell(sink, x, y, z, big * (1.2 + 3.0 * u), WHITE, 0.7 * (1.0 - u), shining ? 0.25 * (1.0 - u) : 0.0);
        }
        // the shock down the blow's line, ring after ring
        for (int k = 0; k < 5; k++) {
            double u = (age - k * 1.3) / 12.0;
            if (u <= 0.0 || u >= 1.0) {
                continue;
            }
            double open = 1.0 - Math.pow(1.0 - u, 3.0);
            double at = big * (0.4 + k * 2.7);
            GomuArt.ring(sink, x + wx * at, y + wy * at, z + wz * at, -wx, -wy, -wz, big * (1.0 + (5.4 - k * 0.65) * open), big * (1.1 - 0.75 * u), big * 0.6,
                shining && k % 2 == 1 ? ICE : WHITE, 0.95 * (1.0 - u));
        }
        // toon smoke rolling out round it
        double smoke = (age - 2.0) / (BURST_LIFE - 6.0);
        if (smoke > 0.0 && smoke < 1.0) {
            int puffs = many(18, 10);
            for (int k = 0; k < puffs; k++) {
                double a = (k + 0.7 * rand(seed, k + 60)) * TAU / puffs;
                double go = big * (1.1 + 4.0 * (1.0 - Math.pow(1.0 - smoke, 3.0))) * (0.6 + 0.6 * rand(seed, k + 80));
                double back = big * (0.4 - 1.8 * rand(seed, k + 100) * smoke);
                GomuArt.puff(sink, x + (b[0] * Math.cos(a) + b[3] * Math.sin(a)) * go + wx * back, y + (b[1] * Math.cos(a) + b[4] * Math.sin(a)) * go
                    + wy * back + smoke * 0.6, z + (b[2] * Math.cos(a) + b[5] * Math.sin(a)) * go + wz * back,
                    big * 0.72 * (0.6 + 0.6 * rand(seed, k + 120)) * Math.sin(Math.PI * Math.min(1.0, 0.18 + 0.82 * smoke)), age, seed + k * 13);
            }
        }
        // cartoon stars knocked out of it
        for (int k = 0; k < 9; k++) {
            double life = 16.0 + 10.0 * rand(seed, k + 140);
            if (age > life) {
                continue;
            }
            double a = (k + rand(seed, k + 160)) * TAU / 9.0;
            double go = big * (0.6 + (0.34 + 0.2 * rand(seed, k + 180)) * age * (1.0 - 0.016 * age));
            double fore = big * (rand(seed, k + 200) * 0.3 * age);
            double r = big * (0.2 + 0.13 * rand(seed, k + 220)) * Math.min(1.0, age / 1.5) * (1.0 - ease((age - life + 5.0) / 5.0));
            GomuArt.star(sink, x + (b[0] * Math.cos(a) + b[3] * Math.sin(a)) * go + wx * fore,
                y + (b[1] * Math.cos(a) + b[4] * Math.sin(a)) * go + wy * fore + (0.12 * age - 0.013 * age * age) * big,
                z + (b[2] * Math.cos(a) + b[5] * Math.sin(a)) * go + wz * fore, r, age * 0.3 + k, age * 0.17 + k * 1.7, shining ? SKY : 0xFFC52E,
                shining ? WHITE : 0xFFE66B);
        }
        if (!shining) {
            return;
        }
        // the light: the star thrown wide open, a second one after it, the lance through its middle
        double fade = 1.0 - ease((age - 5.0) / 17.0);
        gas(x, y, z, SKY, big * (4.0 + 5.0 * sat(age / 6.0)), 0.75 * fade);
        gas(x, y, z, WHITE, big * (2.6 + 2.4 * sat(age / 5.0)), 0.9 * (1.0 - ease(age / 13.0)));
        for (int k = 0; k < 2; k++) {
            double u = (age - k * 2.0) / 21.0;
            if (u <= 0.0 || u >= 1.0) {
                continue;
            }
            double open = 1.0 - Math.pow(1.0 - u, 4.0);
            star(sink, x + wx * k, y + wy * k, z + wz * k, b, big * (4.2 + (7.4 - 2.6 * k) * open), Math.PI * 0.5 + (k == 0 ? 1.0 : -1.0) * 0.5 * open
                + k * Math.PI / 5.0, big * (0.42 - 0.34 * u), k == 0 ? SKY : LILAC, (1.0 - u) * (1.0 - u * 0.4), 0.2 * (1.0 - u));
        }
        double lance = 1.0 - ease(age / 11.0);
        if (lance > 0.0) {
            double far = big * 26.0 * (1.0 - Math.pow(1.0 - sat(age / 4.0), 2.0));
            shine(sink, x, y, z, x + wx * far, y + wy * far, z + wz * far, big * 0.95 * lance, big * 0.12 * lance, SKY, lance, 0.0);
        }
        int shards = many(64, 24);
        for (int k = 0; k < shards; k++) {
            double life = 12.0 + 18.0 * rand(seed, k + 300);
            double u = age / life;
            if (u >= 1.0) {
                continue;
            }
            double a = rand(seed, k + 400) * TAU;
            double lean = rand(seed, k + 500) * 2.2 - 0.6;
            double ox = b[0] * Math.cos(a) + b[3] * Math.sin(a) + wx * lean;
            double oy = b[1] * Math.cos(a) + b[4] * Math.sin(a) + wy * lean;
            double oz = b[2] * Math.cos(a) + b[5] * Math.sin(a) + wz * lean;
            double l = Math.sqrt(ox * ox + oy * oy + oz * oz);
            double go = big * (3.0 + 9.0 * rand(seed, k + 600)) * (1.0 - Math.pow(1.0 - u, 2.4));
            splinter(sink, x + ox / l * go, y + oy / l * go - 0.9 * u * u * big, z + oz / l * go, ox / l, oy / l, oz / l, big * (1.7 * (1.0 - u) + 0.15),
                big * 0.05 * (1.0 - 0.5 * u), k % 3 == 0 ? CREAM : k % 3 == 1 ? SKY : LILAC, 1.0 - u * u);
        }
        glint(sink, x, y, z, big * 9.0 * sat(age / 2.0) * (1.0 - ease((age - 2.0) / 12.0)), 0.2 + age * 0.012, SKY, 1.0 - ease(age / 14.0));
    }

    // ------------------------------------------------------------------------------------------------------ flung

    /** The light a flung body leaves: {@code points} where it was, newest first (x y z each, beside the eye), {@code count} of them. */
    public static void trail(FireMesh.Sink sink, double[] points, int count, double width, double alpha, boolean shining, int seed) {
        for (int k = 0; k + 1 < count; k++) {
            double u = k / (double) (count - 1);
            double v = (k + 1.0) / (count - 1);
            int i = k * 3;
            double fu = alpha * (1.0 - u) * Math.min(1.0, k * 0.5 + 0.25);
            double fv = alpha * (1.0 - v);
            if (shining) {
                line(sink, points[i], points[i + 1], points[i + 2], points[i + 3], points[i + 4], points[i + 5], width * 2.4 * (1.0 - 0.6 * u),
                    width * 2.4 * (1.0 - 0.6 * v), SKY, fu * 0.55, fv * 0.55);
                line(sink, points[i], points[i + 1], points[i + 2], points[i + 3], points[i + 4], points[i + 5], width * (1.0 - 0.7 * u),
                    width * (1.0 - 0.7 * v), WHITE, fu, fv);
            } else {
                line(sink, points[i], points[i + 1], points[i + 2], points[i + 3], points[i + 4], points[i + 5], width * 1.4 * (1.0 - 0.6 * u),
                    width * 1.4 * (1.0 - 0.6 * v), WHITE, fu * 0.5, fv * 0.5);
            }
            if (k % 2 == 1) {
                double s = 0.5 + 0.7 * rand(seed, k);
                double ox = (rand(seed, k + 20) - 0.5) * width * 3.0;
                double oy = (rand(seed, k + 40) - 0.5) * width * 3.0 - 0.02 * k;
                double oz = (rand(seed, k + 60) - 0.5) * width * 3.0;
                if (shining) {
                    glint(sink, points[i] + ox, points[i + 1] + oy, points[i + 2] + oz, s * (1.0 - u), k * 1.3, SKY, fu);
                } else {
                    GomuArt.puff(sink, points[i] + ox * 0.5, points[i + 1] + oy * 0.5, points[i + 2] + oz * 0.5, width * 0.6 * (1.0 - u) * s, k, seed + k);
                }
            }
        }
    }
}

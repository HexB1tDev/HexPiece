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

/**
 * The light round the storm's lightning in Gear 5's hands (pure, drawn round the eye at the origin): the bolt itself (gear/BoltShape, the
 * game's own), the clear blue sheet its legs leave as they sweep round, the thin ring of the hands' way broken into dashes, the clouds
 * lighting up behind, the blue aura of the flight and the blast at its end. Everything hangs in the air.
 */
public final class BoltArt {
    static final int WHITE = 0xFFFFFF;
    static final int PALE = 0xBFE9FF;
    static final int SKY = 0x5CC2FF;
    static final int BLUE = 0x2473FF;
    static final int DEEP = 0x123FD0;
    /** How far back in time the sheet reaches (ticks), in how many pieces. */
    static final double SHEET = 3.4;
    static final int PIECES = 10;

    private static final double[] V = new double[3];
    private static final double[] W = new double[3];
    private static final double[] TOP = new double[2];
    private static final double[] BODY = new double[8];
    private static final double[] BASIS = new double[6];

    private BoltArt() {
    }

    static double sat(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }

    // ------------------------------------------------------------------------------------------------------ the bolt

    /**
     * The bolt waiting {@code age} ticks after it fell (its foot at {@code x y z}): the game's own, stiff at first, then quivering like
     * rubber plucked; {@code left} ticks until it is gone; {@code aimed} (0 to 1) as its user looks at it, near enough to take hold of it.
     */
    public static void waiting(FireMesh.Sink sink, BoltShape bolt, double x, double y, double z, double age, double left, double aimed) {
        double alpha = sat(age / 2.0) * sat(left / 14.0);
        double plucked = 0.55 * Math.exp(-Math.max(0.0, age - 4.0) / 26.0) + 0.10 + 0.16 * aimed;
        bolt.bent(0, -1, 0, 0.0).sway(age < 3.0 ? 0.0 : plucked, age * 0.55);
        // struck: brighter than the game's for a moment, as its flicker is
        double flash = 1.0 + 1.6 * Math.exp(-age / 3.0);
        bolt.draw(sink, x, y, z, alpha * Math.min(3.0, flash + 0.5 * aimed));
        if (aimed > 0.02) {
            // two arcs of light closing round it at the hands' height
            bolt.place(0, 1.7, TOP);
            for (int k = 0; k < 2; k++) {
                FireMesh.arc(sink, x + TOP[0], y + 1.7, z + TOP[1], 0, 1, 0, 1.25 - 0.15 * aimed, 0.10, age * 0.22 + k * Math.PI, 2.3, 0.05, PALE, alpha * aimed);
            }
        }
    }

    /** The bolt held, bent and swung, {@code t} after the click, the eye at ({@code ex}, {@code ey}, {@code ez}), {@code alpha} of it left. */
    public static void held(FireMesh.Sink sink, BoltClock.Run r, BoltShape bolt, double t, double ex, double ey, double ez, double alpha) {
        r.vertex(t, V);
        double straight = t < BoltClock.GRAB ? 0.0 : StarArt.ease((t - BoltClock.GRAB) / 7.0);
        double sway;
        if (t < BoltClock.GRAB) {
            sway = 0.10;
        } else if (t < BoltClock.SPIN) {
            sway = 0.9 * Math.exp(-(t - BoltClock.GRAB) / 5.0) + 0.05 + (t >= BoltClock.SNAP ? 0.8 * Math.exp(-(t - BoltClock.SNAP) / 3.0) : 0.0);
        } else {
            double s = t - BoltClock.SPIN;
            // drawn in to the first quick turns it is all one blur of quivering light
            sway = 0.10 + 0.95 * Math.exp(-(s - 13.0) * (s - 13.0) / 40.0);
        }
        if (r.released()) {
            double a = t - r.release;
            sway += 1.6 * Math.exp(-a / 5.0);
            straight *= 1.0;
            alpha *= sat(1.0 - (a - 6.0) / 12.0);
        }
        double flash = 1.0 + 1.5 * Math.exp(-Math.abs(t - BoltClock.GRAB) / 2.5);
        bolt.bent(V[0] - r.x, V[1] - r.y, V[2] - r.z, straight).sway(sway, t * 1.9);
        bolt.draw(sink, r.x - ex, r.y - ey, r.z - ez, alpha * flash * (1.0 + 0.6 * straight));
        if (straight > 0.0 && alpha > 0.02) {
            // stretched thin it is hot: a blue glow all along both legs
            double vx = V[0] - ex;
            double vy = V[1] - ey;
            double vz = V[2] - ez;
            double glow = 0.55 * straight * alpha;
            double fx = r.x - ex;
            double fy = r.y - ey;
            double fz = r.z - ez;
            double top = 2.0 * (V[1] - r.y);
            glow(sink, vx, vy, vz, fx, fy, fz, 1.05, 1.05, glow, glow * 0.8);
            glow(sink, vx, vy, vz, fx, fy + top, fz, 1.05, 1.25, glow, glow * 0.8);
            glow(sink, fx, fy + top, fz, fx, fy + BoltShape.TALL, fz, 1.25, 1.6, glow * 0.8, glow * 0.3);
        }
    }

    /** The blue light along a leg, a little behind it as the eye sees it, in short lengths (so nothing of it is drawn over the bolt). */
    private static void glow(FireMesh.Sink sink, double ax, double ay, double az, double bx, double by, double bz, double wa, double wb, double fa,
                             double fb) {
        int cut = 8;
        for (int k = 0; k < cut; k++) {
            double u = k / (double) cut;
            double v = (k + 1.0) / cut;
            double x0 = ax + (bx - ax) * u;
            double y0 = ay + (by - ay) * u;
            double z0 = az + (bz - az) * u;
            double x1 = ax + (bx - ax) * v;
            double y1 = ay + (by - ay) * v;
            double z1 = az + (bz - az) * v;
            double k0 = 1.0 + 1.3 / Math.max(1.0, Math.sqrt(x0 * x0 + y0 * y0 + z0 * z0));
            double k1 = 1.0 + 1.3 / Math.max(1.0, Math.sqrt(x1 * x1 + y1 * y1 + z1 * z1));
            StarArt.line(sink, x0 * k0, y0 * k0, z0 * k0, x1 * k1, y1 * k1, z1 * k1, wa + (wb - wa) * u, wa + (wb - wa) * v, BLUE, fa + (fb - fa) * u,
                fa + (fb - fa) * v);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the spin

    /**
     * What the swing leaves in the air, {@code t} after the click: the clear blue sheet between the legs now and the legs a moment ago,
     * and the hands' way round, a thin bright ring that breaks into dashes behind them, longer the faster they go.
     */
    public static void swept(FireMesh.Sink sink, BoltClock.Run r, double t, double ex, double ey, double ez, double alpha, int seed) {
        double now = r.released() ? Math.min(t, r.release) : t;
        double fade = alpha * (r.released() ? sat(1.0 - (t - r.release) / 7.0) : 1.0);
        if (now < BoltClock.PULLED || fade < 0.02) {
            return;
        }
        double power = BoltClock.power(now);
        double tx = r.x - ex;
        double tz = r.z - ez;
        double fx = r.x - ex;
        double fy = r.y - ey;
        double fz = r.z - ez;
        double let = r.release;
        r.release = -1.0;
        try {
            double back = now < BoltClock.SPIN ? 2.2 : SHEET;
            if (now > BoltClock.SPIN) {
                back = Math.min(back, 1.15 / BoltClock.speed(now - BoltClock.SPIN)); // never wider than the eye takes for one leg's wake
            }
            r.vertex(now, V);
            double ty = r.y + 2.0 * (V[1] - r.y) - ey;
            for (int k = 0; k < PIECES; k++) {
                double then = Math.max(BoltClock.PULLED, now - back * (k + 1.0) / PIECES);
                r.vertex(then, W);
                double u0 = k / (double) PIECES;
                double u1 = (k + 1.0) / PIECES;
                double a0 = 0.34 * fade * (1.0 - u0) * (1.0 - u0);
                double a1 = 0.34 * fade * (1.0 - u1) * (1.0 - u1);
                sheet(sink, V, W, ex, ey, ez, fx, fy, fz, a0, a1, 1.0);
                sheet(sink, V, W, ex, ey, ez, tx, ty, tz, a0, a1, 1.0);
                System.arraycopy(W, 0, V, 0, 3);
            }
            if (now > BoltClock.SPIN) {
                double s = now - BoltClock.SPIN;
                double long0 = Math.min(5.9, 0.9 + 6.5 * power + s * 0.05); // how much of the ring is still seen (radians)
                double a = BoltClock.turned(s);
                double radius = BoltClock.radius(s);
                r.axis(now, W);
                double cx = W[0] - ex;
                double cy = W[1] - ey;
                double cz = W[2] - ez;
                double at = 0.0;
                int dash = 0;
                while (at < long0) {
                    // whole near the hands, shorter and further apart behind them; each dash keeps its own place on the ring
                    double length = (0.95 - 0.55 * at / long0) * (0.5 + 0.8 * StarArt.rand(seed, dash * 3));
                    double gap = 0.035 + 0.16 * (at / long0) * StarArt.rand(seed, dash * 3 + 1);
                    double end = Math.min(long0, at + length);
                    ringPart(sink, r, cx, cy, cz, a - at, a - end, radius, fade * (1.0 - 0.75 * at / long0), 0.15 + 0.07 * power);
                    at = end + gap;
                    dash++;
                }
            }
        } finally {
            r.release = let;
        }
    }

    private static void sheet(FireMesh.Sink sink, double[] a, double[] b, double ex, double ey, double ez, double tx, double ty, double tz, double a0,
                              double a1, double far) {
        double ax = a[0] - ex;
        double ay = a[1] - ey;
        double az = a[2] - ez;
        double bx = b[0] - ex;
        double by = b[1] - ey;
        double bz = b[2] - ez;
        int cut = 6;
        for (int k = 0; k < cut; k++) {
            // brightest by the hand, deeper blue toward its end
            double u = k / (double) cut;
            double v = (k + 1.0) / cut;
            int cu = FireMesh.mix(SKY, DEEP, Math.min(1.0, u * 1.3));
            int cv = FireMesh.mix(SKY, DEEP, Math.min(1.0, v * 1.3));
            double fu = 1.0 - (1.0 - 0.8 * far) * u;
            double fv = 1.0 - (1.0 - 0.8 * far) * v;
            FireMesh.quad(sink, ax + (tx - ax) * u, ay + (ty - ay) * u, az + (tz - az) * u, FireMesh.argb(a0 * fu, cu), bx + (tx - bx) * u,
                by + (ty - by) * u, bz + (tz - bz) * u, FireMesh.argb(a1 * fu, cu), bx + (tx - bx) * v, by + (ty - by) * v, bz + (tz - bz) * v,
                FireMesh.argb(a1 * fv, cv), ax + (tx - ax) * v, ay + (ty - ay) * v, az + (tz - az) * v, FireMesh.argb(a0 * fv, cv));
        }
    }

    private static void ringPart(FireMesh.Sink sink, BoltClock.Run r, double cx, double cy, double cz, double from, double to, double radius,
                                 double alpha, double width) {
        int steps = Math.max(2, (int) Math.ceil(Math.abs(from - to) / 0.13));
        double px = 0.0;
        double pz = 0.0;
        double pw = 0.0;
        for (int k = 0; k <= steps; k++) {
            double u = k / (double) steps;
            double a = from + (to - from) * u;
            double x = cx + (r.sideX * Math.cos(a) - r.sideZ * Math.sin(a)) * radius;
            double z = cz + (r.sideZ * Math.cos(a) + r.sideX * Math.sin(a)) * radius;
            double w = width * Math.min(1.0, 5.0 * Math.min(u, 1.0 - u) + 0.05);
            if (k > 0) {
                StarArt.shine(sink, px, cy, pz, x, cy, z, pw, w, SKY, alpha, alpha);
            }
            px = x;
            pz = z;
            pw = w;
        }
    }

    /** The clouds lighting up behind the first quick turns, and now and then as the ring grows (soft light, client/radiance's glows). */
    public static void clouds(BoltClock.Run r, double t, double ex, double ey, double ez, int seed) {
        double s = t - BoltClock.SPIN;
        if (s < 0.0 || r.released() && t > r.release + 6.0) {
            return;
        }
        double burst = Math.exp(-(s - 13.0) * (s - 13.0) / 26.0);
        for (int k = 0; k < 7; k++) {
            double a = StarArt.rand(seed, 40 + k) * Math.PI * 2.0;
            double d = (0.3 + StarArt.rand(seed, 50 + k)) * 9.0;
            double beat = Math.floor(s / 9.0) + k * 3.0;
            double on = StarArt.rand(seed + (int) beat, 60 + k) > 0.72 ? Math.sin(Math.PI * (s / 9.0 - Math.floor(s / 9.0))) * 0.5 : 0.0;
            double light = Math.max(burst, on * BoltClock.power(t));
            if (light < 0.03) {
                continue;
            }
            double x = r.x + Math.cos(a) * d - ex;
            double y = r.y + BoltClock.HIGH + 2.0 + 5.0 * StarArt.rand(seed, 70 + k) - ey;
            double z = r.z + Math.sin(a) * d - ez;
            StarArt.gas(x, y, z, k % 3 == 0 ? PALE : SKY, 5.0 + 4.0 * StarArt.rand(seed, 80 + k), 0.34 * light);
        }
        if (burst > 0.05) {
            StarArt.gas(r.x - ex, r.y + BoltClock.HIGH + 0.5 - ey, r.z - ez, WHITE, 6.5, 0.5 * burst);
        }
        // the cloud it whips up round itself, white with the light inside, torn off as the ring opens
        double a = s - 8.0;
        if (a > 0.0 && a < 26.0) {
            int puffs = StarArt.many(34, 16);
            for (int k = 0; k < puffs; k++) {
                double turn = k * Math.PI * 2.0 * 0.618 + BoltClock.turned(s) * 0.25;
                double u = a / (11.0 + 13.0 * StarArt.rand(seed, k + 120));
                if (u >= 1.0) {
                    continue;
                }
                double d = (1.0 + 12.0 * Math.sqrt((k + 0.5) / puffs)) * (0.55 + 0.6 * StarArt.ease(u));
                double big = (1.8 + 1.9 * StarArt.rand(seed, k + 130)) * (0.6 + 0.6 * u);
                double light = Math.min(1.0, a / 2.5) * (1.0 - StarArt.ease(u));
                StarArt.gas(r.x + Math.cos(turn) * d - ex, r.y + BoltClock.HIGH + 0.6 + 1.6 * (StarArt.rand(seed, k + 140) - 0.5) - ey,
                    r.z + Math.sin(turn) * d - ez, k % 3 == 0 ? WHITE : FireMesh.mix(SKY, PALE, StarArt.rand(seed, k + 150)), big, 0.85 * light);
            }
        }
    }

    /** The bolt grabbed ({@code age} ticks ago, at {@code x y z}): light bursting out between the fingers. */
    public static void grabbed(FireMesh.Sink sink, double x, double y, double z, double age, int seed) {
        if (age < 0.0 || age > 12.0) {
            return;
        }
        double u = age / 12.0;
        StarArt.gas(x, y, z, SKY, 2.6 + 2.0 * u, 0.6 * (1.0 - u));
        FireMesh.shell(sink, x, y, z, 0.4 + 3.4 * StarArt.ease(u * 1.4), SKY, 0.0, 0.7 * (1.0 - u) * (1.0 - u));
        StarArt.glint(sink, x, y, z, 2.6 * (1.0 - u) + 0.3, 0.4, SKY, (1.0 - u));
        int many = StarArt.many(16, 8);
        for (int k = 0; k < many; k++) {
            double a = StarArt.rand(seed, k * 3) * Math.PI * 2.0;
            double b = Math.asin(StarArt.rand(seed, k * 3 + 1) * 2.0 - 1.0);
            double d = 0.5 + (2.0 + 2.6 * StarArt.rand(seed, k * 3 + 2)) * (1.0 - (1.0 - u) * (1.0 - u));
            double dx = Math.cos(a) * Math.cos(b);
            double dy = Math.sin(b);
            double dz = Math.sin(a) * Math.cos(b);
            StarArt.splinter(sink, x + dx * d, y + dy * d, z + dz * d, dx, dy, dz, 1.0 * (1.0 - u) + 0.1, 0.05, SKY, 1.0 - u);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the flight

    /**
     * The blue aura round the body flying ({@code t} after the click): a long teardrop of light ahead of its hands and far behind its feet,
     * arcs of shock torn off it, and the game's own lightning trailing after it.
     */
    public static void flight(FireMesh.Sink sink, BoltClock.Run r, double t, double ex, double ey, double ez, int seed) {
        if (!r.released() || t < r.release || t > r.hit() + 1.0) {
            return;
        }
        double a = t - r.release;
        double on = StarArt.ease(a / 3.0);
        r.body(t, BODY);
        double x = BODY[0] + BODY[3] * 1.4 - ex;
        double y = BODY[1] + BODY[4] * 1.4 - ey;
        double z = BODY[2] + BODY[5] * 1.4 - ez;
        double wx = BODY[3];
        double wy = BODY[4];
        double wz = BODY[5];
        double fast = StarArt.ease((a - BoltClock.COIL) / 3.0);
        double behind = 1.5 + 8.5 * fast;
        FireMesh.basis(wx, wy, wz, BASIS);
        StarArt.gas(x, y, z, SKY, 3.4, 0.5 * on);
        StarArt.gas(x - wx * 4.0 * fast, y - wy * 4.0 * fast, z - wz * 4.0 * fast, BLUE, 3.2, 0.4 * on);
        // the teardrop: two skins, the inner one pale
        for (int skin = 0; skin < 2; skin++) {
            double r0 = (skin == 0 ? 1.55 : 1.05) * on * (1.0 + 0.06 * Math.sin(t * 4.1 + skin));
            int rgb = skin == 0 ? BLUE : SKY;
            int steps = 13;
            int sides = StarArt.many(18, 10);
            for (int i = 0; i < steps; i++) {
                double u0 = i / (double) steps;
                double u1 = (i + 1.0) / steps;
                double l0 = 2.3 - (2.3 + behind * (skin == 0 ? 1.0 : 0.6)) * u0;
                double l1 = 2.3 - (2.3 + behind * (skin == 0 ? 1.0 : 0.6)) * u1;
                double w0 = r0 * profile(u0);
                double w1 = r0 * profile(u1);
                double s0 = 0.30 * on * (1.0 - u0) + 0.02;
                double s1 = 0.30 * on * (1.0 - u1);
                for (int k = 0; k < sides; k++) {
                    double b0 = k * Math.PI * 2.0 / sides;
                    double b1 = (k + 1.0) * Math.PI * 2.0 / sides;
                    // its tongues flicker backward along it
                    double f0 = 1.0 + 0.22 * u0 * Math.sin(b0 * 3.0 + t * 2.7 - u0 * 9.0);
                    double f1 = 1.0 + 0.22 * u0 * Math.sin(b1 * 3.0 + t * 2.7 - u0 * 9.0);
                    double g0 = 1.0 + 0.22 * u1 * Math.sin(b0 * 3.0 + t * 2.7 - u1 * 9.0);
                    double g1 = 1.0 + 0.22 * u1 * Math.sin(b1 * 3.0 + t * 2.7 - u1 * 9.0);
                    int c0 = FireMesh.argb(s0, rgb);
                    int c1 = FireMesh.argb(s1, rgb);
                    FireMesh.quad(sink, at(0, x, wx, l0, b0, w0 * f0), at(1, y, wy, l0, b0, w0 * f0), at(2, z, wz, l0, b0, w0 * f0), c0,
                        at(0, x, wx, l0, b1, w0 * f1), at(1, y, wy, l0, b1, w0 * f1), at(2, z, wz, l0, b1, w0 * f1), c0,
                        at(0, x, wx, l1, b1, w1 * g1), at(1, y, wy, l1, b1, w1 * g1), at(2, z, wz, l1, b1, w1 * g1), c1,
                        at(0, x, wx, l1, b0, w1 * g0), at(1, y, wy, l1, b0, w1 * g0), at(2, z, wz, l1, b0, w1 * g0), c1);
                }
            }
        }
        if (fast > 0.05) {
            // rings of shock left where it broke the air
            for (int k = 0; k < 4; k++) {
                double back = (a * BoltClock.SPEED + k * 6.0) % 24.0;
                double u = back / 24.0;
                FireMesh.ring(sink, x - wx * back, y - wy * back, z - wz * back, -wx, -wy, -wz, 1.4 + 3.4 * u, 0.5, 0.35, PALE, 0.5 * fast * (1.0 - u));
            }
            // the bolt's own lightning dragged after the hands
            for (int k = 0; k < 3; k++) {
                BoltShape tail = new BoltShape(seed * 131L + k + (long) Math.floor(t / 2.0) * 17L);
                double b = k * 2.1 + t * 0.7;
                tail.draw(sink, at(0, x, wx, 1.0, b, 0.9), at(1, y, wy, 1.0, b, 0.9), at(2, z, wz, 1.0, b, 0.9), 0.055, -wx, -wy, -wz, 3.4 * fast);
            }
            int many = StarArt.many(18, 8);
            for (int k = 0; k < many; k++) {
                double back = (StarArt.rand(seed, k) * 20.0 + a * 11.0) % 20.0;
                double b = StarArt.rand(seed, k + 90) * Math.PI * 2.0;
                double d = 0.9 + 2.2 * StarArt.rand(seed, k + 180);
                StarArt.shine(sink, at(0, x, wx, 3.0 - back, b, d), at(1, y, wy, 3.0 - back, b, d), at(2, z, wz, 3.0 - back, b, d),
                    at(0, x, wx, -1.6 - back, b, d), at(1, y, wy, -1.6 - back, b, d), at(2, z, wz, -1.6 - back, b, d), 0.045, 0.0, SKY,
                    0.7 * fast * (1.0 - back / 20.0), 0.0);
            }
        }
    }

    private static double at(int axis, double from, double way, double along, double turn, double out) {
        return from + way * along + (BASIS[axis] * Math.cos(turn) + BASIS[axis + 3] * Math.sin(turn)) * out;
    }

    /** The teardrop's width along it: round ahead, drawn out behind. */
    static double profile(double u) {
        return u < 0.16 ? Math.sqrt(sat(u / 0.16) * (2.0 - sat(u / 0.16))) : Math.pow(1.0 - (u - 0.16) / 0.84, 0.75);
    }

    // ------------------------------------------------------------------------------------------------------ the blast

    /**
     * The massive blast where it lands, {@code age} ticks ago, at ({@code x}, {@code y}, {@code z}), {@code size} blocks across its half:
     * white, then blue domes of shock one in another, rings torn off it, the game's lightning flung out of it on every side and falling on
     * it from the sky, and the smoke lit blue from inside.
     */
    public static void blast(FireMesh.Sink sink, double x, double y, double z, double age, double size, int seed) {
        if (age < 0.0 || age >= BoltClock.BLAST_LIFE) {
            return;
        }
        double open = 1.0 - Math.pow(1.0 - sat(age / 9.0), 3.0);
        double white = sat(1.0 - age / 7.0);
        StarArt.gas(x, y, z, WHITE, size * (0.5 + 0.5 * open), 0.9 * white);
        StarArt.gas(x, y, z, SKY, size * (0.6 + 0.9 * open), 0.55 * sat(1.0 - age / 20.0));
        StarArt.gas(x, y + size * 0.1, z, BLUE, size * 1.5, 0.30 * sat(1.0 - age / 34.0));
        // the heart: blue light packed with white, no edge to it
        for (int k = 0; k < 6; k++) {
            double turn = k * Math.PI / 3.0;
            double d = size * 0.42 * open;
            StarArt.gas(x + Math.cos(turn) * d, y + size * 0.1 * (k % 2), z + Math.sin(turn) * d, k % 2 == 0 ? WHITE : PALE, size * 0.55, 0.7 * sat(1.0 - age / 13.0));
        }
        for (int k = 0; k < 3; k++) {
            double a = age - k * 3.0;
            if (a <= 0.0 || a > 17.0) {
                continue;
            }
            double u = a / 17.0;
            double go = 1.0 - (1.0 - u) * (1.0 - u);
            FireMesh.vast(sink, x, y, z, size * (0.25 + (1.25 - 0.18 * k) * go), k == 1 ? BLUE : SKY, 0.03 * (1.0 - u), 0.8 * (1.0 - u) * (1.0 - u));
        }
        for (int k = 0; k < 4; k++) {
            double a = age - 1.0 - k * 2.0;
            if (a <= 0.0 || a > 16.0) {
                continue;
            }
            double u = a / 16.0;
            double go = 1.0 - Math.pow(1.0 - u, 2.4);
            double tilt = k == 0 ? 0.0 : 0.5 + 0.5 * StarArt.rand(seed, k);
            double turn = StarArt.rand(seed, k + 7) * Math.PI * 2.0;
            FireMesh.ring(sink, x, y, z, Math.sin(tilt) * Math.cos(turn), Math.cos(tilt), Math.sin(tilt) * Math.sin(turn), size * (0.4 + (1.75 - 0.15 * k) * go),
                size * 0.22 * (1.0 - 0.6 * u), size * 0.05, k % 2 == 0 ? WHITE : PALE, 0.85 * (1.0 - u));
        }
        // the game's lightning: flung out on every side, and struck down on it from the sky
        int out = StarArt.many(14, 9);
        for (int k = 0; k < out; k++) {
            double born = 1.0 + 13.0 * StarArt.rand(seed, k + 20) * (k < 6 ? 0.1 : 1.0);
            double a = age - born;
            if (a < 0.0 || a > 6.5) {
                continue;
            }
            double turn = (k + StarArt.rand(seed, k + 40)) * Math.PI * 2.0 * 0.618;
            double up = -0.25 + 1.15 * StarArt.rand(seed, k + 60);
            double flat = Math.sqrt(Math.max(0.0, 1.0 - up * up));
            BoltShape bolt = new BoltShape(seed * 977L + k * 13L + (a < 3.0 ? 0L : 5L));
            double light = a < 3.0 ? 1.0 - a / 4.5 : 1.0 - (a - 3.0) / 3.5;
            bolt.draw(sink, x, y, z, size * (1.5 + 0.7 * StarArt.rand(seed, k + 80)) / BoltShape.TALL, Math.cos(turn) * flat, up, Math.sin(turn) * flat, 3.0 * light);
        }
        for (int k = 0; k < 4; k++) {
            double a = age - k * 4.0;
            if (a < 0.0 || a > 7.0) {
                continue;
            }
            double turn = StarArt.rand(seed, k + 100) * Math.PI * 2.0;
            double d = k == 0 ? 0.0 : size * (0.5 + 0.8 * StarArt.rand(seed, k + 110));
            BoltShape bolt = new BoltShape(seed * 31L + k * 7L + (a < 3.0 ? 0L : 3L));
            bolt.draw(sink, x + Math.cos(turn) * d, y - size * 0.15, z + Math.sin(turn) * d, 3.0 * (a < 3.0 ? 1.0 - a / 5.0 : 1.0 - (a - 3.0) / 4.0));
        }
        // splinters of light, and the smoke lit from inside
        int many = StarArt.many(46, 20);
        for (int k = 0; k < many; k++) {
            double u = age / (14.0 + 14.0 * StarArt.rand(seed, k + 200));
            if (u >= 1.0) {
                continue;
            }
            double turn = StarArt.rand(seed, k + 300) * Math.PI * 2.0;
            double up = StarArt.rand(seed, k + 400) * 1.5 - 0.5;
            double flat = Math.sqrt(Math.max(0.0, 1.0 - Math.min(1.0, up * up)));
            double d = size * (0.3 + 1.9 * (1.0 - (1.0 - u) * (1.0 - u)) * (0.5 + 0.5 * StarArt.rand(seed, k + 500)));
            double dx = Math.cos(turn) * flat;
            double dz = Math.sin(turn) * flat;
            double dy = Math.min(1.0, up);
            StarArt.splinter(sink, x + dx * d, y + dy * d - 3.0 * u * u, z + dz * d, dx, dy - 0.5 * u, dz, size * 0.22 * (1.0 - u) + 0.1, size * 0.012, SKY, 1.0 - u);
        }
        int puffs = StarArt.many(44, 20);
        for (int k = 0; k < puffs; k++) {
            double life = 15.0 + 12.0 * StarArt.rand(seed, k + 600);
            double a = age - 2.0;
            double turn = k * Math.PI * 2.0 * 0.618;
            double up = StarArt.rand(seed, k + 700);
            double go = 1.0 - Math.pow(1.0 - Math.min(1.0, Math.max(0.0, a) / 13.0), 3.0);
            double d = size * (0.25 + 0.95 * go * Math.sqrt((k + 0.5) / puffs)) * (1.0 - 0.4 * up);
            double px = x + Math.cos(turn) * d;
            double py = y - size * 0.10 + size * (0.62 * up + 0.012 * Math.max(0.0, a)) * go;
            double pz = z + Math.sin(turn) * d;
            if (a > 0.0 && a < life) {
                double u = a / life;
                double big = size * (0.12 + 0.13 * StarArt.rand(seed, k + 800)) * Math.min(1.0, a / 3.0) * (1.0 - StarArt.ease((u - 0.4) / 0.6));
                double lit = sat(1.0 - age / 18.0);
                FireMesh.cloud(sink, px, py, pz, big, 0.3, FireMesh.mix(0xC6D6E8, 0xF2FCFF, lit), FireMesh.mix(0x8398B4, 0x7CCBFF, lit),
                    FireMesh.mix(0x4A5C7A, 0x2468E8, lit), 1.0, age * 0.4 + k, seed + k);
            }
            if (k % 3 == 0 && a > 5.0) {
                // what is left of it: the light in the air, thinning
                StarArt.gas(px, py + size * 0.05, pz, k % 2 == 0 ? SKY : PALE, size * 0.42, 0.26 * StarArt.ease((a - 5.0) / 6.0) * sat((BoltClock.BLAST_LIFE - age) / 14.0));
            }
        }
    }

    /** Where the blow would land, seen by its user alone while they aim: a thin circle of light turned to the eye, closing as it winds up. */
    public static void mark(FireMesh.Sink sink, double x, double y, double z, double t, double power) {
        double d = Math.sqrt(x * x + y * y + z * z);
        if (d < 2.0) {
            return;
        }
        double r = d * (0.075 - 0.02 * power);
        double w = d * 0.0045;
        // drawn half way to the eye and half as large, so no slope cuts it
        x *= 0.5;
        y *= 0.5;
        z *= 0.5;
        r *= 0.5;
        w *= 0.5;
        FireMesh.basis(x / d * 2.0, y / d * 2.0, z / d * 2.0, BASIS);
        for (int k = 0; k < 3; k++) {
            StarArt.sweep(sink, x, y, z, BASIS, r, t * (0.10 + 0.25 * power) + k * Math.PI * 2.0 / 3.0, 1.5, w, SKY, 0.95);
        }
        StarArt.glint(sink, x, y, z, r * 0.35, 0.0, SKY, 0.9);
    }
}

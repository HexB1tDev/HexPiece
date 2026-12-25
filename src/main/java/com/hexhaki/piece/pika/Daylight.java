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
package com.hexhaki.piece.pika;

import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.dragon.FireMesh.Sink;
import com.hexhaki.piece.radiance.Prism;
import com.hexhaki.piece.radiance.Prism.V;

/**
 * Light on the move: the flight as light, the beams, the slugs and the explosions of the Light fruit. Everything comes in eye-centred
 * blocks and ticks; nothing is remembered between frames.
 * <p>
 * Light goes straight and at once, so a beam is a dead straight white core that snaps open and thins to a hair; what moves on it runs from
 * its root to its end. What a flight sheds belongs to the place it was shed at: every spark, strand and ring of a trail is found by how
 * far along its way it lies ({@code travelled}: blocks flown up to now), never by how far behind the body it is, so the body leaves them
 * behind at its own speed and they drift, spread and go out where they are.
 */
public final class Daylight {
    static final int WHITE = 0xFFFFFB;
    static final int ICE = 0xD4FFFC;
    static final int LEMON = 0xFFF588;
    static final int GOLD = 0xFFCA24;
    static final int AMBER = 0xFF8A12;
    private static final V X = new V(1, 0, 0);
    private static final V Y = new V(0, 1, 0);
    private static final double TAU = Math.PI * 2.0;

    private Daylight() {
    }

    private static double sat(double v) {
        return v < 0.0 ? 0.0 : Math.min(v, 1.0);
    }

    private static double ease(double v) {
        double u = sat(v);
        return u * u * (3.0 - 2.0 * u);
    }

    private static double out(double v) {
        double u = 1.0 - sat(v);
        return 1.0 - u * u * u;
    }

    private static double r(int seed, long i) {
        return FireMesh.rand(seed, (int) i);
    }

    private static int count(double full) {
        return (int) Math.ceil(full * (0.35 + 0.65 * sat(FireMesh.quality)));
    }

    private static V turn(V u, V v, double a) {
        return u.mul(Math.cos(a)).add(v, Math.sin(a));
    }

    private static void quad(Sink f, V a, int ca, V b, int cb, V c, int cc, V d, int cd) {
        FireMesh.quad(f, a.x(), a.y(), a.z(), ca, b.x(), b.y(), b.z(), cb, c.x(), c.y(), c.z(), cc, d.x(), d.y(), d.z(), cd);
    }

    private static int argb(int rgb, double alpha) {
        return FireMesh.argb(sat(alpha), rgb);
    }

    /** A soft-edged streak turned to the eye, {@code a} to {@code b}: bright along its middle, clear at both sides. */
    private static void streak(Sink f, V a, V b, double wa, double wb, int rgb, double alphaA, double alphaB) {
        if (Math.max(alphaA, alphaB) < 0.01 || Math.max(wa, wb) < 0.0005) {
            return;
        }
        V side = b.sub(a).cross(a.add(b, 1.0));
        double l = side.len();
        if (l < 1.0E-7) {
            return;
        }
        side = side.mul(1.0 / l);
        int ca = argb(rgb, alphaA);
        int cb = argb(rgb, alphaB);
        int clear = argb(rgb, 0.0);
        quad(f, a, ca, b, cb, b.add(side, wb), clear, a.add(side, wa), clear);
        quad(f, b, cb, a, ca, a.add(side, -wa), clear, b.add(side, -wb), clear);
    }

    /** The same with a hard edge: whole across its width. */
    private static void bar(Sink f, V a, V b, double wa, double wb, int rgb, double alphaA, double alphaB) {
        V side = b.sub(a).cross(a.add(b, 1.0));
        double l = side.len();
        if (l < 1.0E-7 || Math.max(alphaA, alphaB) < 0.01) {
            return;
        }
        side = side.mul(1.0 / l);
        quad(f, a.add(side, -wa), argb(rgb, alphaA), b.add(side, -wb), argb(rgb, alphaB), b.add(side, wb), argb(rgb, alphaB), a.add(side, wa),
            argb(rgb, alphaA));
    }

    /** {@code p} a hair nearer to the eye: on the same pixels, but in front of what lies in the same place. */
    private static V nearer(V p, double by) {
        return p.mul(1.0 - by);
    }

    /**
     * A ring of shock round {@code axis}: clear on its inside, brightest at its hard outer edge ({@code radius}), that edge {@code rise}
     * further along the axis; round however near it is.
     */
    private static void ring(Sink f, V p, V axis, double radius, double width, double rise, int rgb, double alpha) {
        if (alpha < 0.01 || radius < 0.01) {
            return;
        }
        V d = axis.unit();
        V x = d.side();
        V y = d.cross(x);
        double inner = Math.max(0.0, radius - width);
        double rim = radius + width * 0.12;
        int n = Math.max(18, Math.min(56, (int) (radius / Math.max(0.5, p.len()) * 130.0)));
        int clear = argb(rgb, 0.0);
        int soft = argb(rgb, alpha * 0.55);
        int hard = argb(FireMesh.mix(rgb, WHITE, 0.55), alpha);
        V a0 = null;
        V a1 = null;
        V a2 = null;
        V a3 = null;
        for (int i = 0; i <= n; i++) {
            V o = turn(x, y, i * TAU / n);
            V b0 = p.add(o, inner);
            V b1 = p.add(o, inner + (radius - inner) * 0.7).add(d, rise * 0.7);
            V b2 = p.add(o, radius).add(d, rise);
            V b3 = p.add(o, rim).add(d, rise * 1.1);
            if (i > 0) {
                quad(f, a0, clear, b0, clear, b1, soft, a1, soft);
                quad(f, a1, soft, b1, soft, b2, hard, a2, hard);
                quad(f, a2, hard, b2, hard, b3, clear, a3, clear);
            }
            a0 = b0;
            a1 = b1;
            a2 = b2;
            a3 = b3;
        }
    }

    /** A ball of light seen as its outline: {@code centre} bright in its middle, {@code rim} at its edge. From inside it, the ball itself. */
    private static void ball(Sink f, V p, double radius, int rgb, double centre, double rim) {
        double far = p.len();
        if (radius < 0.02 || Math.max(centre, rim) < 0.01) {
            return;
        }
        if (far < radius * 1.15) {
            FireMesh.shell(f, p.x(), p.y(), p.z(), radius, rgb, centre, rim);
            return;
        }
        V d = p.mul(1.0 / far);
        V x = d.side();
        V y = d.cross(x);
        // the outline of a ball lies nearer than its middle, and is a little wider than the ball for it
        V at = d.mul(far - radius * radius / far);
        double wide = radius * Math.sqrt(1.0 - radius * radius / (far * far));
        int n = Math.max(24, Math.min(64, (int) (radius / far * 170.0)));
        int mid = argb(rgb, centre);
        int near = argb(rgb, centre + (rim - centre) * 0.30);
        int hard = argb(FireMesh.mix(rgb, WHITE, 0.45), rim);
        int clear = argb(rgb, 0.0);
        V[] last = null;
        for (int i = 0; i <= n; i++) {
            V o = turn(x, y, i * TAU / n);
            V[] now = {at.add(o, wide * 0.72), at.add(o, wide * 0.90), at.add(o, wide), at.add(o, wide * 1.03)};
            if (last != null) {
                quad(f, at, mid, last[0], mid, now[0], mid, at, mid);
                quad(f, last[0], mid, last[1], near, now[1], near, now[0], mid);
                quad(f, last[1], near, last[2], hard, now[2], hard, now[1], near);
                quad(f, last[2], hard, last[3], clear, now[3], clear, now[2], hard);
            }
            last = now;
        }
    }

    /** A star of light: a white heart, four long points and four short ones, a warm glow behind them. */
    public static void star(V p, double size, double turn, double alpha) {
        if (alpha < 0.01 || size < 0.005) {
            return;
        }
        Prism.gas(p, AMBER, size * 1.5, alpha * 0.40);
        Prism.gas(p, GOLD, size * 0.95, alpha * 0.85);
        Prism.dot(2, p, LEMON, alpha, size * 1.65, size * 1.65, turn);
        Prism.dot(2, p, WHITE, alpha * 0.8, size * 0.85, size * 0.85, turn + Math.PI / 4.0);
        Prism.gas(p, WHITE, size * 0.62, alpha);
    }

    // ------------------------------------------------------------------------------------------------------ the beams

    /**
     * Light let go along a line: {@code a} to {@code b}, {@code width} blocks across at its widest, {@code age} of {@code life} ticks old.
     * It is there from its first tick, snaps open, holds and thins out to a hair. {@code great}: the beam (rings and strands on it, and
     * sparks thrown off it); else the laser off a fingertip.
     */
    public static void lance(Sink f, V a, V b, double width, double age, double life, int seed, boolean great) {
        if (age < 0.0 || age >= life) {
            return;
        }
        V way = b.sub(a);
        double length = way.len();
        if (length < 0.01) {
            return;
        }
        V d = way.mul(1.0 / length);
        double t = age / life;
        double open = 0.22 + 1.08 * out((age + 0.25) / 1.6) - 0.30 * ease((age - 1.2) / 2.2);
        double thin = 1.0 - ease((t - 0.42) / 0.58);
        double w = width * open * thin;
        double light = 1.0 - ease((t - 0.72) / 0.28);
        double reach = length * sat((age + 0.45) / 0.9);
        int n = Math.max(8, (int) Math.min(count(120), 10 + length * 2.2));
        V last = a;
        double before = 0.0;
        for (int i = 0; i <= n; i++) {
            // closer together near the root, where the eye is
            double k = Math.pow(i / (double) n, 1.7);
            double s = reach * k;
            double swell = Math.max(0.0, Math.sin(TAU * (s / (great ? 7.0 : 11.0) - age * 0.83)));
            double body = w * (0.32 + 0.68 * ease(s / (0.8 + width * 1.6))) * (1.0 + (great ? 0.30 : 0.12) * swell * swell * swell);
            V at = a.add(d, s);
            if (i > 0) {
                streak(f, last, at, before * 3.1, body * 3.1, AMBER, 0.36 * light, 0.36 * light);
                streak(f, nearer(last, 0.004), nearer(at, 0.004), before * 1.7, body * 1.7, GOLD, light, light);
                bar(f, nearer(last, 0.008), nearer(at, 0.008), before * 0.60, body * 0.60, LEMON, 0.9 * light, 0.9 * light);
                bar(f, nearer(last, 0.012), nearer(at, 0.012), before * 0.40, body * 0.40, WHITE, light, light);
            }
            last = at;
            before = body;
        }
        V x = d.side();
        V y = d.cross(x);
        if (great) {
            strands(f, a, d, x, y, reach, w, age, light);
            // rings of light thrown down the beam, opening as they go
            for (int i = 0; i < 5; i++) {
                double k = i * 0.2 + age * 0.095;
                k -= Math.floor(k);
                ring(f, a.add(d, reach * k), d, w * (1.0 + 1.9 * k) + 0.05, w * (0.55 - 0.3 * k), w * 0.5, i % 2 == 0 ? LEMON : GOLD,
                    0.85 * light * Math.sin(Math.PI * Math.min(1.0, k * 1.2)));
            }
        }
        shed(f, a, d, x, y, reach, width, age, life, seed, great);
        double flare = (great ? 1.25 : 2.1) * width * (0.55 + 0.45 * thin);
        star(nearer(a, 0.015), flare, 0.2 + age * 0.05, light);
        ring(f, a.add(d, 0.12 + age * 0.10), d, width * (0.5 + 0.55 * out(age / 5.0)) * (great ? 1.0 : 1.7), width * 0.5 * thin, 0.0, LEMON,
            1.0 - sat(age / 6.0));
        star(nearer(a.add(d, reach), 0.015), flare * 1.25, 0.6 - age * 0.04, light);
    }

    /** Two thin strands wound tight round a beam, running down it. */
    private static void strands(Sink f, V a, V d, V x, V y, double reach, double w, double age, double light) {
        int n = (int) Math.min(count(110), reach * 3.0);
        for (int j = 0; j < 2; j++) {
            V last = null;
            for (int i = 0; i <= n; i++) {
                double s = reach * i / n;
                double turn = s * 1.15 - age * 2.3 + j * Math.PI;
                double fade = light * ease(s / 2.0) * (1.0 - ease((s - reach + 3.0) / 3.0));
                V at = a.add(d, s).add(turn(x, y, turn), w * (0.86 + 0.22 * Math.sin(s * 0.7 + j)));
                if (last != null) {
                    streak(f, last, at, w * 0.13, w * 0.13, j == 0 ? ICE : LEMON, fade, fade);
                }
                last = at;
            }
        }
    }

    /** Sparks a beam throws off along the whole of it: they fly on down it, spread, and outlast its core. */
    private static void shed(Sink f, V a, V d, V x, V y, double reach, double width, double age, double life, int seed, boolean great) {
        int n = count(great ? 60 + Math.min(150, reach * 4.0) : 26);
        for (int i = 0; i < n; i++) {
            double born = r(seed, i) * life * 0.35;
            double k = (age - born) / (life - born);
            if (k <= 0.0 || k >= 1.0) {
                continue;
            }
            double s = r(seed, i + 500) * reach + (age - born) * (0.5 + 1.4 * r(seed, i + 900));
            if (s > reach) {
                continue;
            }
            V off = turn(x, y, r(seed, i + 1300) * TAU);
            double far = width * (0.35 + (0.7 + 2.2 * r(seed, i + 1700)) * out(k));
            V at = a.add(d, s).add(off, far).add(Y, -0.35 * k * k);
            double size = (0.03 + 0.07 * r(seed, i + 2100)) * Math.sqrt(width) * (1.0 - 0.6 * k);
            double glow = 1.0 - ease(k);
            int rgb = i % 5 == 0 ? ICE : i % 2 == 0 ? LEMON : GOLD;
            if (i % 6 == 0) {
                Prism.dot(2, at, rgb, glow, size * 4.2, size * 4.2, r(seed, i) * 3.0);
            }
            Prism.gas(at, rgb, size * 3.2, glow * 0.8);
            Prism.dot(3, at, WHITE, glow, size * 0.55, size * 0.55, 0.0);
            if (i % 3 == 0) {
                streak(f, at, at.add(d, -0.5 - width * 0.8 * (1.0 - k)), size * 0.8, 0.0, rgb, glow, 0.0);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ the explosions

    /** How long an explosion of {@code radius} blocks is seen (ticks). */
    public static double life(double radius) {
        return radius < 2.5 ? 14.0 : Math.min(34.0, 20.0 + radius * 1.6);
    }

    /**
     * Light blowing up, as far as its blow reaches ({@code radius} blocks): a white flash and its star, a ball of light with a hard bright
     * edge run out to the whole of the radius, spears of light shot out through it, a ring of shock, a great one's pillar into the sky;
     * then the spears are spent and what is left drifts, twinkles and rains down.
     */
    public static void burst(Sink f, V p, double radius, double age, int seed) {
        double life = life(radius);
        if (age < 0.0 || age >= life || radius <= 0.0) {
            return;
        }
        double big = sat(radius / 5.0);
        double grow = 1.0 - Math.exp(-(age + 0.35) * 0.52);
        // the flash and its star
        double flash = 1.0 - ease(age / 5.0);
        if (flash > 0.0) {
            Prism.gas(p, GOLD, radius * (1.4 + 0.5 * grow), flash * 0.8);
            Prism.gas(p, WHITE, radius * (0.9 + 0.6 * grow), flash);
            Prism.dot(2, p, LEMON, flash, radius * 2.3, radius * 2.3, 0.0);
            Prism.dot(2, p, WHITE, flash, radius * 1.5, radius * 1.5, Math.PI / 4.0);
        }
        // the ball: its edge out to the radius, one behind it a moment later
        double edge = 1.0 - ease((age - 1.5) / 9.0);
        double ball = radius * grow;
        ball(f, p, ball, LEMON, 0.10 * edge, 0.95 * edge);
        ball(f, p, ball * 0.93, GOLD, 0.04 * edge, 0.45 * edge);
        double second = 1.0 - ease((age - 3.5) / 8.0);
        if (age > 1.5 && radius > 2.5) {
            ball(f, p, radius * 0.72 * (1.0 - Math.exp(-(age - 1.5) * 0.4)), WHITE, 0.10 * second, 0.75 * second);
        }
        spears(f, p, radius, age, seed, big);
        corona(p, radius, grow, age / life, seed, big);
        // the shock: one ring level, one leaning, both past the ball and gone
        double shock = 1.0 - ease(age / 11.0);
        double far = radius * (0.35 + 0.95 * out(age / 9.0));
        ring(f, p, Y, far, radius * 0.34 * (0.3 + 0.7 * shock), radius * 0.05, LEMON, shock);
        V lean = new V(r(seed, 7) - 0.5, 1.2, r(seed, 8) - 0.5).unit();
        ring(f, p, lean.cross(X).unit(), far * 0.86, radius * 0.16 * shock, 0.0, GOLD, shock * 0.8);
        if (radius >= 5.5) {
            pillar(f, p, radius, age, seed);
        }
        remains(f, p, radius, age, life, seed, big);
    }

    /** Spears of light out of the heart of an explosion: each leaves it, flies on through the edge of the ball, and is spent. */
    private static void spears(Sink f, V p, double radius, double age, int seed, double big) {
        if (age > 15.0) {
            return;
        }
        int n = count(14 + 34 * big);
        for (int i = 0; i < n; i++) {
            // spread evenly over the ball, more of them upward than down
            double h = 1.0 - 1.62 * (i + 0.5) / n;
            double a = i * 2.39996 + r(seed, 3) * TAU;
            double s = Math.sqrt(Math.max(0.0, 1.0 - h * h));
            V d = new V(s * Math.cos(a), h, s * Math.sin(a));
            double most = radius * (0.95 + 0.75 * r(seed, i + 40));
            double late = r(seed, i + 90) * 1.6;
            double tip = most * out((age - late) / 5.0);
            double tail = tip * ease((age - late - 1.2) / 8.0);
            double glow = 1.0 - ease((age - late - 3.5) / 9.0);
            if (tip - tail < 0.02 || glow <= 0.0) {
                continue;
            }
            double w = radius * (0.020 + 0.032 * r(seed, i + 140)) * (0.35 + 0.65 * glow);
            V root = p.add(d, tail);
            V belly = p.add(d, tail + (tip - tail) * 0.30);
            V end = p.add(d, tip);
            int rgb = i % 6 == 0 ? ICE : i % 2 == 0 ? LEMON : GOLD;
            streak(f, root, belly, w * 0.9, w * 2.6, AMBER, 0.0, glow * 0.7);
            streak(f, belly, end, w * 2.6, 0.0, AMBER, glow * 0.7, 0.0);
            streak(f, nearer(root, 0.004), nearer(belly, 0.004), w * 0.5, w * 1.5, rgb, glow * 0.6, glow);
            streak(f, nearer(belly, 0.004), nearer(end, 0.004), w * 1.5, w * 0.15, rgb, glow, glow * 0.5);
            bar(f, nearer(root, 0.008), nearer(end, 0.008), w * 0.42, 0.0, WHITE, glow * 0.8, glow);
        }
    }

    /** What burns inside the ball: soft light in knots, white within and gold without, climbing as it goes out. */
    private static void corona(V p, double radius, double grow, double k, int seed, double big) {
        int knots = count(10 + 34 * big);
        double glow = 1.0 - ease((k - 0.10) / 0.62);
        if (glow <= 0.0) {
            return;
        }
        for (int pass = 0; pass < 3; pass++) {
            for (int i = 0; i < knots; i++) {
                int s = seed + i * 31;
                double h = r(s, 1) * 1.7 - 0.7;
                double a = r(s, 2) * TAU + k * 1.2;
                double side = Math.sqrt(Math.max(0.0, 1.0 - h * h));
                double far = radius * grow * (pass == 0 ? 0.78 : pass == 1 ? 0.55 : 0.30) * (0.65 + 0.35 * r(s, 3));
                V at = p.add(new V(side * Math.cos(a), h, side * Math.sin(a)), far).add(Y, radius * 0.55 * k * k);
                double size = radius * grow * (pass == 0 ? 0.52 : 0.46) * (0.7 + 0.5 * r(s, 4)) * (1.0 - 0.45 * k);
                int rgb = pass == 0 ? i % 3 == 0 ? AMBER : GOLD : pass == 1 ? i % 2 == 0 ? GOLD : LEMON : WHITE;
                Prism.gas(at, rgb, size, glow * (pass == 0 ? 0.50 : pass == 1 ? 0.60 * glow : 0.75 * glow * glow));
            }
        }
    }

    /** A great explosion's pillar: light straight up out of it, wide at once and thinned to nothing. */
    private static void pillar(Sink f, V p, double radius, double age, int seed) {
        double k = age / 15.0;
        if (k >= 1.0) {
            return;
        }
        double w = radius * 0.30 * out((age + 0.4) / 2.0) * (1.0 - ease((k - 0.2) / 0.8));
        double tall = radius * 3.2 * out((age + 0.5) / 4.0);
        V last = p;
        double before = w * 1.5;
        int n = 7;
        for (int i = 1; i <= n; i++) {
            double u = i / (double) n;
            V at = p.add(Y, tall * u);
            double here = w * (1.5 - 1.1 * u);
            double a0 = 1.0 - ease((u - 1.0 / n - 0.25) / 0.75);
            double a1 = 1.0 - ease((u - 0.25) / 0.75);
            streak(f, last, at, before * 2.1, here * 2.1, AMBER, 0.45 * a0, 0.45 * a1);
            streak(f, nearer(last, 0.004), nearer(at, 0.004), before * 1.2, here * 1.2, GOLD, a0, a1);
            streak(f, nearer(last, 0.008), nearer(at, 0.008), before * 0.62, here * 0.62, WHITE, a0, a1);
            last = at;
            before = here;
        }
        for (int i = 0; i < 3; i++) {
            double u = i / 3.0 + age * 0.06;
            u -= Math.floor(u);
            ring(f, p.add(Y, tall * u * 0.8), Y, w * (1.6 + 1.4 * u), w * 0.5, w * 0.3, LEMON, 0.8 * Math.sin(Math.PI * u) * (1.0 - k));
        }
    }

    /** After the blow: splinters of light flung out and falling, and motes left hanging that twinkle and go out one by one. */
    private static void remains(Sink f, V p, double radius, double age, double life, int seed, double big) {
        int shards = count(10 + 46 * big);
        for (int i = 0; i < shards; i++) {
            int s = seed + 7000 + i * 13;
            double late = 0.6 + r(s, 1) * 2.0;
            double u = (age - late) / (life * (0.62 + 0.38 * r(s, 2)));
            if (u <= 0.0 || u >= 1.0) {
                continue;
            }
            double h = r(s, 3) * 1.5 - 0.35;
            double a = r(s, 4) * TAU;
            V d = new V(Math.cos(a), h, Math.sin(a)).unit();
            double far = radius * (0.55 + 0.95 * r(s, 5)) * (1.0 - Math.exp(-u * 4.2));
            V at = p.add(d, far).add(Y, radius * (0.30 * u - 1.05 * u * u));
            double size = radius * (0.022 + 0.034 * r(s, 6)) * (1.0 - ease((u - 0.5) / 0.5));
            double flash = 0.55 + 0.45 * Math.sin(age * 1.7 + i * 2.1);
            V along = d.add(Y, 0.4 - 2.0 * u).unit();
            streak(f, at.add(along, -size * 5.0), at.add(along, size * 1.5), 0.0, size, i % 4 == 0 ? ICE : GOLD, 0.0, 1.0 - u * 0.5);
            streak(f, nearer(at.add(along, size * 1.5), 0.003), nearer(at.add(along, size * 3.4), 0.003), size, 0.0, WHITE, flash, 0.2);
        }
        int motes = count(26 + 260 * big);
        for (int i = 0; i < motes; i++) {
            int s = seed + 9000 + i * 17;
            double late = r(s, 1) * 4.0;
            double u = (age - late) / ((life - late) * (0.62 + 0.38 * r(s, 2)));
            if (u <= 0.0 || u >= 1.0) {
                continue;
            }
            double h = r(s, 3) * 2.0 - 0.8;
            double a = r(s, 4) * TAU + u * 0.6 * (r(s, 5) - 0.5);
            double side = Math.sqrt(Math.max(0.05, 1.0 - h * h * 0.7));
            double far = radius * (0.35 + 1.05 * Math.sqrt(r(s, 6))) * (1.0 - Math.exp(-u * 5.0));
            V at = p.add(new V(side * Math.cos(a), h, side * Math.sin(a)), far).add(Y, radius * (0.16 * u - 0.28 * u * u));
            double twinkle = 0.45 + 0.55 * Math.sin(age * (0.8 + r(s, 7)) + i);
            double glow = (1.0 - ease((u - 0.45) / 0.55)) * Math.max(0.25, twinkle);
            double size = Math.min(0.24, radius * (0.016 + 0.026 * r(s, 8))) * (1.0 - 0.35 * u);
            int rgb = i % 7 == 0 ? ICE : i % 3 == 0 ? GOLD : LEMON;
            Prism.gas(at, rgb, size * 3.4, glow * 0.75);
            Prism.dot(3, at, WHITE, glow, size * 0.5, size * 0.5, 0.0);
            if (i % 6 == 0) {
                Prism.dot(2, at, rgb, glow, size * 5.5, size * 5.5, r(s, 9));
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ the slugs

    /** A slug of light in flight: a hard white dart, its tail drawn out straight behind it along the way it came, curls of light round it. */
    public static void slug(Sink f, V p, V velocity, double size, double age, int seed) {
        if (age < 0.0) {
            return;
        }
        double speed = velocity.len();
        if (speed < 1.0E-6) {
            return;
        }
        V d = velocity.mul(1.0 / speed);
        double flown = speed * age;
        double tail = Math.min(flown + 0.3, 11.0 * size);
        V nose = p.add(d, size * 0.75);
        V back = p.add(d, -tail);
        V waist = p.add(d, -tail * 0.18);
        streak(f, nose, waist, size * 0.30, size * 0.95, AMBER, 0.7, 0.7);
        streak(f, waist, back, size * 0.95, 0.0, AMBER, 0.7, 0.0);
        streak(f, nearer(nose, 0.004), nearer(waist, 0.004), size * 0.20, size * 0.58, GOLD, 1.0, 1.0);
        streak(f, nearer(waist, 0.004), nearer(back, 0.004), size * 0.58, 0.0, GOLD, 1.0, 0.0);
        bar(f, nearer(nose, 0.008), nearer(waist, 0.008), size * 0.06, size * 0.27, WHITE, 1.0, 1.0);
        bar(f, nearer(waist, 0.008), nearer(p.add(d, -tail * 0.7), 0.008), size * 0.27, 0.0, WHITE, 1.0, 0.2);
        V x = d.side();
        V y = d.cross(x);
        for (int j = 0; j < 2; j++) {
            V last = null;
            for (int i = 0; i <= 12; i++) {
                double k = i / 12.0;
                double s = flown - tail * 0.8 * k; // wound round the way itself: the dart flies through them
                V at = p.add(d, -tail * 0.8 * k).add(turn(x, y, s * 1.6 + j * Math.PI + seed), size * (0.35 + 0.75 * k));
                if (last != null) {
                    streak(f, last, at, size * 0.09, size * 0.07, j == 0 ? ICE : LEMON, (1.0 - k) * ease(i / 2.0), (1.0 - k) * 0.9);
                }
                last = at;
            }
        }
        left(f, p, d, x, y, flown, tail, size * 0.9, seed, 0.5);
        star(nearer(p.add(d, size * 0.1), 0.012), size * 1.25, 0.3 + age * 0.21, 1.0);
    }

    /** Sparks left along the last {@code tail} blocks of a straight way {@code flown} blocks long: each where it was shed. */
    private static void left(Sink f, V p, V d, V x, V y, double flown, double tail, double width, int seed, double apart) {
        long first = (long) Math.ceil((flown - tail) / apart);
        for (long n = Math.max(0, first); n * apart <= flown; n++) {
            double k = (flown - n * apart) / tail;
            V at = p.add(d, n * apart - flown).add(turn(x, y, r(seed, n) * TAU), width * (0.25 + 1.4 * r(seed, n + 300) * out(k)));
            double glow = 1.0 - ease(k);
            double size = width * (0.06 + 0.09 * r(seed, n + 600));
            Prism.gas(at, n % 3 == 0 ? ICE : LEMON, size * 3.2, glow * 0.8);
            Prism.dot(3, at, WHITE, glow, size * 0.55, size * 0.55, 0.0);
        }
    }

    // ------------------------------------------------------------------------------------------------------ going as light

    /**
     * The way a body went as light, or was thrown by it: {@code points} (x, y, z each, the newest first), of which the first lies
     * {@code travelled} blocks from where it set out. Its core thins out behind the body; strands lie along it, wound round the places it
     * passed; rings stand open where it broke through; sparks hang where they were shed, spreading as they go out.
     */
    public static void flight(Sink f, double[] points, int count, double travelled, double width, double alpha, int seed) {
        if (count < 2 || alpha <= 0.01) {
            return;
        }
        double[] way = new double[count * 3];
        double[] at = new double[count];
        int n = 0;
        for (int i = 0; i < count; i++) {
            double step = n == 0 ? 0.0 : point(points, i).sub(point(way, n - 1)).len();
            if (step > 32.0) {
                break; // a jump, not a flight
            }
            if (n > 0 && step < 0.02) {
                continue; // (at a tick's first frame the newest two are one)
            }
            System.arraycopy(points, i * 3, way, n * 3, 3);
            at[n] = n == 0 ? 0.0 : at[n - 1] + step;
            n++;
        }
        points = way;
        double length = n == 0 ? 0.0 : at[n - 1];
        if (n < 2 || length < 0.05) {
            return;
        }
        // the core, and the strands wound round the way
        int parts = Math.max(8, count(Math.min(90, length * 2.0)));
        V[] last = new V[4];
        double before = 0.0;
        double lastAlpha = 0.0;
        V x = null;
        for (int i = 0; i <= parts; i++) {
            double s = length * i / parts;
            double k = i / (double) parts;
            V here = along(points, at, n, s);
            V d = along(points, at, n, Math.max(0.0, s - 0.4)).sub(along(points, at, n, Math.min(length, s + 0.4))).unit();
            double lean = x == null ? 1.0 : x.x() * d.x() + x.y() * d.y() + x.z() * d.z();
            x = Math.abs(lean) > 0.95 ? d.side() : x.add(d, -lean).unit(); // (carried along, so the strands never twist at a bend)
            V y = d.cross(x);
            double place = travelled - s; // where on its way this is: what is wound here stays here
            double glow = alpha * Math.pow(1.0 - k, 1.25);
            double w = width * Math.pow(1.0 - k, 0.8) * (0.62 + 0.16 * Math.sin(place * 0.9));
            if (i > 0) {
                streak(f, last[0], here, before * 1.9, w * 1.9, AMBER, lastAlpha * 0.42, glow * 0.42);
                streak(f, nearer(last[0], 0.004), nearer(here, 0.004), before, w, GOLD, lastAlpha, glow);
                streak(f, nearer(last[0], 0.008), nearer(here, 0.008), before * 0.5, w * 0.5, WHITE, lastAlpha, glow);
            }
            for (int j = 1; j < 4; j++) {
                double wide = width * (0.55 + 0.95 * out(k * 2.2)) * (0.75 + 0.35 * Math.sin(place * 0.53 + j * 2.0));
                V strand = here.add(turn(x, y, place * (0.42 + 0.07 * j) + j * 2.1), wide);
                if (i > 0) {
                    streak(f, last[j], strand, width * 0.085, width * 0.085, j == 1 ? ICE : j == 2 ? LEMON : GOLD, lastAlpha * 0.95 * ease((i - 1) / 3.0),
                        glow * 0.95 * ease(i / 3.0));
                }
                last[j] = strand;
            }
            last[0] = here;
            before = w;
            lastAlpha = glow;
        }
        // rings where it broke through, every few blocks: they open and are gone
        double apart = 6.5;
        for (long i = (long) Math.ceil((travelled - Math.min(length, 34.0)) / apart); i * apart <= travelled - 1.2; i++) {
            if (i < 0) {
                continue;
            }
            double s = travelled - i * apart;
            double k = s / 34.0;
            V d = along(points, at, n, Math.max(0.0, s - 0.5)).sub(along(points, at, n, Math.min(length, s + 0.5))).unit();
            ring(f, along(points, at, n, s), d, width * (0.7 + 3.1 * out(k * 1.3)), width * 0.50 * (1.0 - k), -width * 0.4, i % 2 == 0 ? LEMON : GOLD,
                alpha * 0.9 * (1.0 - ease(k * 1.15)));
        }
        // sparks shed at every half block, spreading and sinking where they are
        double step = 0.42 / (0.4 + 0.6 * sat(FireMesh.quality));
        for (long i = (long) Math.ceil((travelled - length) / step); i * step <= travelled; i++) {
            if (i < 0) {
                continue;
            }
            double s = travelled - i * step;
            double k = s / length;
            double lives = 0.45 + 0.55 * r(seed, i);
            if (k >= lives) {
                continue;
            }
            double u = k / lives;
            V here = along(points, at, n, s);
            double a = r(seed, i + 4000) * TAU;
            double h = r(seed, i + 8000) * 2.0 - 1.0;
            double side = Math.sqrt(1.0 - h * h);
            V spread = new V(side * Math.cos(a), h, side * Math.sin(a));
            V spark = here.add(spread, width * (0.25 + (0.6 + 2.6 * r(seed, i + 12000)) * out(u * 1.4))).add(Y, -0.9 * u * u);
            double twinkle = 0.62 + 0.38 * Math.sin(s * 1.3 + i * 1.9);
            double glow = alpha * (1.0 - ease(u)) * twinkle;
            double size = width * (0.05 + 0.10 * r(seed, i + 16000));
            int rgb = i % 6 == 0 ? ICE : i % 2 == 0 ? LEMON : GOLD;
            Prism.gas(spark, rgb, size * 3.4, glow * 0.85);
            Prism.dot(3, spark, WHITE, glow, size * 0.55, size * 0.55, 0.0);
            if (i % 5 == 0) {
                Prism.dot(2, spark, rgb, glow, size * 5.0, size * 5.0, r(seed, i) * 3.0);
            }
        }
    }

    private static V point(double[] points, int i) {
        return new V(points[i * 3], points[i * 3 + 1], points[i * 3 + 2]);
    }

    /** The place {@code s} blocks back along the way ({@code at}: how far back each point lies), curved smoothly through its points. */
    private static V along(double[] points, double[] at, int n, double s) {
        int i = 0;
        while (i < n - 2 && at[i + 1] < s) {
            i++;
        }
        double span = at[i + 1] - at[i];
        double u = span < 1.0E-9 ? 0.0 : sat((s - at[i]) / span);
        V a = point(points, i);
        V b = point(points, i + 1);
        V before = i == 0 ? a.add(a.sub(b), 1.0) : point(points, i - 1);
        V after = i + 2 >= n ? b.add(b.sub(a), 1.0) : point(points, i + 2);
        // the slopes per block, so that points far apart and close together (the newest is on its way) still join without a kink
        double w0 = i == 0 ? span : Math.max(1.0E-6, at[i] - at[i - 1]);
        double w1 = i + 2 >= n ? span : Math.max(1.0E-6, at[i + 2] - at[i + 1]);
        V ma = b.sub(before).mul(span / (span + w0));
        V mb = after.sub(a).mul(span / (span + w1));
        double u2 = u * u;
        double u3 = u2 * u;
        return a.mul(2.0 * u3 - 3.0 * u2 + 1.0).add(ma, u3 - 2.0 * u2 + u).add(b, 3.0 * u2 - 2.0 * u3).add(mb, u3 - u2);
    }

    /** How far a flight as light turns toward the view in a tick at most (radians): under the turn the server takes for a reflection. */
    public static final double TURN = Math.toRadians(6.0);
    /** How near the view must be to the way after a reflection for the way to follow it again (the cosine). */
    static final double CAUGHT = Math.cos(Math.toRadians(20.0));

    /**
     * The way ({@code dx}, {@code dy}, {@code dz}; unit) turned toward the view ({@code lx}, {@code ly}, {@code lz}; unit) by a tick's worth;
     * or null when it goes straight on: just reflected (not {@code steered}) and the view not turned to the new way yet.
     */
    public static double[] steer(double dx, double dy, double dz, double lx, double ly, double lz, boolean steered) {
        double dot = Math.max(-1.0, Math.min(1.0, dx * lx + dy * ly + dz * lz));
        if (!steered && dot < CAUGHT) {
            return null;
        }
        double angle = Math.acos(dot);
        double sin = Math.sin(angle);
        if (angle < 1.0E-4 || sin < 1.0E-4) {
            return new double[] {dx, dy, dz};
        }
        double turn = Math.min(TURN, angle);
        double a = Math.sin(angle - turn) / sin;
        double b = Math.sin(turn) / sin;
        return new double[] {dx * a + lx * b, dy * a + ly * b, dz * a + lz * b};
    }

    /** The body gone as light: a white dart with a star on it, breaking the air open in cones behind its nose. */
    public static void comet(Sink f, V p, V way, double age) {
        V d = way.unit();
        V nose = p.add(d, 0.95);
        V waist = p.add(d, -0.35);
        V back = p.add(d, -3.4);
        streak(f, nose, waist, 0.10, 0.85, AMBER, 0.6, 0.6);
        streak(f, waist, back, 0.85, 0.35, AMBER, 0.6, 0.0);
        streak(f, nearer(nose, 0.004), nearer(waist, 0.004), 0.06, 0.52, GOLD, 1.0, 1.0);
        streak(f, nearer(waist, 0.004), nearer(back, 0.004), 0.52, 0.2, GOLD, 1.0, 0.0);
        bar(f, nearer(nose, 0.008), nearer(waist, 0.008), 0.0, 0.24, WHITE, 1.0, 1.0);
        bar(f, nearer(waist, 0.008), nearer(back, 0.008), 0.24, 0.0, WHITE, 1.0, 0.0);
        for (int i = 0; i < 3; i++) {
            double u = i / 3.0 + age * 0.21;
            u -= Math.floor(u);
            ring(f, p.add(d, 0.75 - 2.3 * u), d, 0.18 + 1.05 * Math.sqrt(u), 0.30 * (1.0 - 0.5 * u), -0.35, i == 1 ? ICE : LEMON, 0.95 * Math.sin(Math.PI * u));
        }
        star(nearer(p, 0.012), 1.15 + 0.12 * Math.sin(age * 1.9), 0.35 + 0.1 * Math.sin(age * 0.6), 1.0);
    }

    /**
     * What one sees going as light oneself: the light of the way standing still while the eye goes through it. Its streaks and rings lie
     * at their own places along the way ({@code travelled}: blocks flown), so they come and pass at the very speed of the flight. The
     * middle of the view stays clear.
     */
    public static void rush(Sink f, V way, double travelled, int seed) {
        V d = way.unit();
        V x = d.side();
        V y = d.cross(x);
        double ahead = 20.0;
        double apart = 0.40 / (0.4 + 0.6 * sat(FireMesh.quality));
        for (long i = (long) Math.ceil((travelled - 3.0) / apart); i * apart < travelled + ahead; i++) {
            double s = i * apart - travelled;
            double far = 1.25 + 2.6 * r(seed, i);
            double long1 = 1.6 + 2.6 * r(seed, i + 700);
            V at = turn(x, y, r(seed, i + 1400) * TAU).mul(far).add(d, s);
            double glow = 0.62 * (1.0 - ease((s - 7.0) / (ahead - 7.0))) * ease((s + 3.0) / 2.0);
            int rgb = i % 4 == 0 ? ICE : i % 3 == 0 ? GOLD : LEMON;
            streak(f, at, at.add(d, long1), 0.028, 0.012, rgb, glow, 0.0);
            if (i % 3 == 0) {
                streak(f, nearer(at, 0.01), nearer(at.add(d, long1 * 0.6), 0.01), 0.010, 0.004, WHITE, glow, 0.0);
            }
        }
        double rings = 9.0;
        for (long i = (long) Math.ceil((travelled - 1.0) / rings); i * rings < travelled + ahead; i++) {
            double s = i * rings - travelled;
            double glow = 0.42 * (1.0 - ease((s - 4.0) / (ahead - 4.0))) * ease((s + 1.0) / 1.5);
            ring(f, d.mul(s), d, 2.5 + 0.5 * r(seed, i), 0.16, 0.25, i % 2 == 0 ? LEMON : GOLD, glow);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the kick

    /** What a kick at the speed of light drives on ahead of itself: cones of shock down the way, one behind the other, and its cross of light. */
    public static void drive(Sink f, V p, V way, double size, double age) {
        if (age < 0.0 || age >= 11.0) {
            return;
        }
        V d = way.unit();
        for (int i = 0; i < 4; i++) {
            double u = (age - i * 0.9) / 8.0;
            if (u <= 0.0 || u >= 1.0) {
                continue;
            }
            double glow = 1.0 - ease(u);
            ring(f, p.add(d, size * (0.10 + (0.35 + 0.42 * i) * out(u))), d, size * (0.16 + (0.72 - 0.11 * i) * out(u)), size * 0.22 * glow, -size * 0.20,
                i % 2 == 0 ? LEMON : GOLD, glow);
        }
        double flash = 1.0 - ease(age / 5.0);
        if (flash > 0.0) {
            Prism.gas(p, WHITE, size * 0.9, flash);
            Prism.dot(2, p, LEMON, flash, size * 2.0, size * 2.0, 0.0);
            Prism.dot(2, p, WHITE, flash, size * 1.2, size * 1.2, Math.PI / 4.0);
        }
    }
}

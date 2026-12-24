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
package com.hexhaki.piece.stars;

import com.hexhaki.piece.dragon.FireMesh;
import java.util.List;

/**
 * The sky two people look up into (pure; client/cosy/StarFx and the previews draw it): where its figures are, which star a hand is on, and
 * all there is to see in it. Everything is a direction from the eyes: x to the right, y up, z ahead (over one's own feet, lying on the
 * back), or two angles: degrees to the right of ahead, and up.
 */
public final class StarSky {
    /** Half a figure's size, and how near a star the hand must come (degrees). */
    static final double SIZE = 16.0;
    public static final double GRAB = 2.9;
    /** Where the three figures of a night are, one's own, and the nine stars to draw one's own from. */
    static final double[][] PLACES = {{-44.0, 45.0}, {44.0, 46.0}, {0.0, 71.0}};
    static final double[] OWN = {0.0, 36.0};
    static final double[] DRAWS = {0.0, 44.0};
    static final double WIDER = 1.1;
    /** Where the eyes rest to begin with. */
    public static final double UP = 50.0;

    static final int WHITE = 0xF4F6FF;
    static final int GOLD = 0xFFE3A0;
    static final int ROSE = 0xFFB9D2;
    static final int BLUE = 0xA9C8FF;

    /** What there is to draw. */
    public static final class State {
        public StarGame game;
        public double partial;
        /** 0..1: the sky comes up with the scene. */
        public double shown = 1.0;
        /** Where one looks (degrees), and whether the hand is drawing. */
        public double yaw;
        public double up = UP;
        public boolean drawing;
        /** One's own figure: the one there is, and the stroke being drawn (so many stars of it). */
        public OwnStars own = OwnStars.NONE;
        public int layout;
        public byte[] stroke = new byte[OwnStars.MOST];
        public int joined;
        public double time;
    }

    private StarSky() {
    }

    // ------------------------------------------------------------------------------------------------------ where things are

    /** The direction of ({@code yaw}, {@code up}). */
    public static double[] way(double yaw, double up) {
        double a = Math.toRadians(yaw);
        double b = Math.toRadians(up);
        return new double[] {Math.sin(a) * Math.cos(b), Math.sin(b), Math.cos(a) * Math.cos(b)};
    }

    /** The degrees between two directions. */
    public static double apart(double[] a, double[] b) {
        return Math.toDegrees(Math.acos(Math.max(-1.0, Math.min(1.0, a[0] * b[0] + a[1] * b[1] + a[2] * b[2]))));
    }

    /** The place ({@code x}, {@code y}) of a figure whose middle is at {@code middle} (yaw, up), half as large as {@code size} degrees. */
    static double[] place(double[] middle, double size, double x, double y) {
        double[] c = way(middle[0], middle[1]);
        double a = Math.toRadians(middle[0]);
        double b = Math.toRadians(middle[1]);
        double right = Math.tan(Math.toRadians(size * x));
        double high = Math.tan(Math.toRadians(size * y));
        double[] out = {c[0] + right * Math.cos(a) - high * Math.sin(a) * Math.sin(b), c[1] + high * Math.cos(b),
            c[2] - right * Math.sin(a) - high * Math.cos(a) * Math.sin(b)};
        return unit(out);
    }

    private static double[] unit(double[] v) {
        double n = Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]);
        return new double[] {v[0] / n, v[1] / n, v[2] / n};
    }

    /** Where the stars of the night's figure number {@code index} are. */
    public static double[][] figure(StarFigure figure, int index) {
        double[][] out = new double[figure.stars.length][];
        for (int i = 0; i < out.length; i++) {
            out[i] = place(PLACES[Math.floorMod(index, PLACES.length)], SIZE, figure.stars[i][0], figure.stars[i][1]);
        }
        return out;
    }

    /** Where the nine stars of {@code seed} are: to draw from ({@code draws}), or as a figure of one's own found again. */
    public static double[][] own(int seed, boolean draws) {
        double[][] at = OwnStars.stars(seed);
        double[][] out = new double[at.length][];
        for (int i = 0; i < out.length; i++) {
            out[i] = place(draws ? DRAWS : OWN, draws ? SIZE * WIDER : SIZE, at[i][0], at[i][1]);
        }
        return out;
    }

    /** Which of {@code stars} the look passes over on its way from ({@code yaw}, {@code up}) to ({@code yaw1}, {@code up1}); -1 for none. */
    public static int under(double[][] stars, double yaw, double up, double yaw1, double up1) {
        double[] a = way(yaw, up);
        double[] b = way(yaw1, up1);
        int steps = Math.max(1, (int) Math.ceil(apart(a, b) / (GRAB * 0.5)));
        for (int s = 1; s <= steps; s++) {
            double k = s / (double) steps;
            double[] at = unit(new double[] {a[0] + (b[0] - a[0]) * k, a[1] + (b[1] - a[1]) * k, a[2] + (b[2] - a[2]) * k});
            int best = -1;
            double least = GRAB;
            for (int i = 0; i < stars.length; i++) {
                double off = apart(at, stars[i]);
                if (off < least) {
                    least = off;
                    best = i;
                }
            }
            if (best >= 0) {
                return best;
            }
        }
        return -1;
    }

    // ------------------------------------------------------------------------------------------------------ what there is to see

    /**
     * The whole sky about the eyes: its light and what falls {@code deep} blocks off, behind everything of the world; the figures {@code far}
     * blocks off, so near that no sail and no branch is ever in the way of the hand.
     */
    public static void draw(FireMesh.Sink to, State s, double deep, double far) {
        double k = smooth(s.shown);
        if (k <= 0.01) {
            return;
        }
        StarGame g = s.game;
        milk(to, k, deep, g.seed());
        field(to, k, deep, g.seed(), s.time, 230);
        StarGame.Phase phase = g.phase();
        double since = g.since() + s.partial;
        // the figures there have been stay up there, faint
        int shown = switch (phase) {
            case ARRIVE -> 0;
            case SHOW, TRACE -> g.index();
            case TOLD -> g.index();
            default -> g.index() + 1;
        };
        for (int i = Math.max(0, g.index() - PLACES.length + 1); i < shown; i++) {
            StarFigure f = g.figure(i);
            figure(to, figure(f, i), f.path, f.path.length, false, 0.30 * k, GOLD, 0.8, far, s.time);
        }
        StarFigure f = g.figure();
        switch (phase) {
            case SHOW -> {
                // drawn by the partner's word, line after line; then it fades, and is the player's to draw
                double in = f.path.length * smooth((since - 12.0) / 62.0);
                double out = 1.0 - smooth((since - 92.0) / 26.0);
                double[][] at = figure(f, g.index());
                stars(to, at, smooth(since / 16.0) * k, WHITE, 1.15, far, s.time);
                stroke(to, at, f.path, in, false, 0.85 * out * k, BLUE, far);
            }
            case TRACE -> {
                double[][] at = figure(f, g.index());
                stars(to, at, k, WHITE, 1.15, far, s.time);
                stroke(to, at, f.path, f.path.length, false, 0.32 * k * smooth((since - StarGame.STUCK) / 40.0), BLUE, far * 1.004);
                stroke(to, at, f.path, g.reached(), g.back(), k, GOLD, far);
                for (int i = 0; i < g.reached(); i++) {
                    star(to, at[f.path[g.back() ? f.path.length - 1 - i : i]], 1.5, k, GOLD, far, 0.0);
                }
                int next = g.next();
                if (next >= 0) {
                    ring(to, at[next], 1.7 + 0.35 * Math.sin(s.time * 0.16), 0.55 * k * smooth((since - 30.0) / 30.0), GOLD, far);
                }
                if (s.drawing && g.reached() > 0 && g.reached() < f.path.length) {
                    line(to, at[f.path[g.back() ? f.path.length - g.reached() : g.reached() - 1]], way(s.yaw, s.up), 0.5 * k, GOLD, far, 0.0);
                }
            }
            case TOLD -> {
                double glow = 1.0 + 1.1 * Math.exp(-since / 16.0) + 0.12 * Math.sin(s.time * 0.12);
                figure(to, figure(f, g.index()), f.path, f.path.length, true, k * Math.min(1.0, 0.72 * glow), GOLD, 1.35, far, s.time);
                spark(to, figure(f, g.index()), f.path, since, k, far);
            }
            case DRAW -> {
                double[][] at = own(s.layout, true);
                stars(to, at, smooth(since / 20.0) * k, WHITE, 1.4, far, s.time);
                int[] path = path(s.stroke, s.joined);
                stroke(to, at, path, path.length, false, k, ROSE, far);
                for (int star : path) {
                    star(to, at[star], 1.7, k, ROSE, far, 0.0);
                }
                if (s.drawing && s.joined > 0) {
                    line(to, at[s.stroke[s.joined - 1]], way(s.yaw, s.up), 0.5 * k, ROSE, far, 0.0);
                }
            }
            default -> {
            }
        }
        if (s.own.there() && phase != StarGame.Phase.DRAW) {
            boolean now = phase == StarGame.Phase.NAMED || phase == StarGame.Phase.REMEMBER;
            // (just named it goes from where it was drawn to its own place in the sky)
            double up = phase == StarGame.Phase.NAMED ? smooth((since - 70.0) / 60.0) : 1.0;
            double[][] a = own(s.own.seed(), true);
            double[][] b = own(s.own.seed(), false);
            for (int i = 0; i < a.length; i++) {
                a[i] = unit(new double[] {a[i][0] + (b[i][0] - a[i][0]) * up, a[i][1] + (b[i][1] - a[i][1]) * up, a[i][2] + (b[i][2] - a[i][2]) * up});
            }
            int[] path = path(s.own.path(), s.own.path().length);
            double lit = now ? 1.0 : 0.38;
            if (now || phase == StarGame.Phase.SHOWER || phase == StarGame.Phase.FREE || s.own.there() && g.own()) {
                figure(to, a, path, path.length, now, lit * k, ROSE, now ? 1.35 : 0.85, far, s.time);
                if (now) {
                    spark(to, a, path, since, k, far);
                }
            }
        }
        for (StarGame.Fall fall : g.falls(s.partial)) {
            falls(to, fall, k, deep * 0.97);
        }
    }

    /** A couple's own figure in the sky of any clear night, {@code lit} (0..1), its middle at {@code yaw}, {@code up}. */
    public static void own(FireMesh.Sink to, OwnStars own, double yaw, double up, double lit, double far, double time) {
        double[][] at = OwnStars.stars(own.seed());
        for (int i = 0; i < at.length; i++) {
            at[i] = place(new double[] {yaw, up}, SIZE * 0.8, at[i][0], at[i][1]);
        }
        int[] path = path(own.path(), own.path().length);
        figure(to, at, path, path.length, false, lit, ROSE, 0.9, far, time);
    }

    private static int[] path(byte[] stroke, int n) {
        int[] out = new int[n];
        for (int i = 0; i < n; i++) {
            out[i] = stroke[i];
        }
        return out;
    }

    private static void figure(FireMesh.Sink to, double[][] at, int[] path, int n, boolean bright, double k, int ink, double size, double far, double time) {
        stroke(to, at, path, n, false, k * (bright ? 1.0 : 0.8), ink, far);
        boolean[] done = new boolean[at.length];
        for (int star : path) {
            if (!done[star]) {
                done[star] = true;
                star(to, at[star], size, k, bright ? 0xFFF6DC : ink, far, 0.1 * Math.sin(time * 0.1 + star * 2.0));
            }
        }
    }

    /** The first {@code n} stars' lines of {@code path} (a part of a line, for a part of a star), from its end if {@code back}. */
    private static void stroke(FireMesh.Sink to, double[][] at, int[] path, double n, boolean back, double k, int ink, double far) {
        for (int i = 1; i < path.length && i < n; i++) {
            double[] a = at[path[back ? path.length - i : i - 1]];
            double[] b = at[path[back ? path.length - 1 - i : i]];
            double part = Math.min(1.0, n - i);
            if (part < 1.0) {
                b = unit(new double[] {a[0] + (b[0] - a[0]) * part, a[1] + (b[1] - a[1]) * part, a[2] + (b[2] - a[2]) * part});
            }
            line(to, a, b, k, ink, far, 0.75);
        }
    }

    private static void stars(FireMesh.Sink to, double[][] at, double k, int ink, double size, double far, double time) {
        for (int i = 0; i < at.length; i++) {
            star(to, at[i], size, k, ink, far, 0.22 * Math.sin(time * 0.13 + i * 1.7));
        }
    }

    /** A bead of light that runs along a finished figure. */
    private static void spark(FireMesh.Sink to, double[][] at, int[] path, double since, double k, double far) {
        double run = since / 11.0;
        int i = (int) Math.floor(run);
        if (i < 0 || i >= path.length - 1) {
            return;
        }
        double[] a = at[path[i]];
        double[] b = at[path[i + 1]];
        double q = run - i;
        star(to, unit(new double[] {a[0] + (b[0] - a[0]) * q, a[1] + (b[1] - a[1]) * q, a[2] + (b[2] - a[2]) * q}), 1.9, k, 0xFFFFFF, far, 0.0);
    }

    /** Far, faint, and as many as there are on a clear night at sea: small and still where the figures are, never as bright as one of theirs. */
    private static void field(FireMesh.Sink to, double k, double far, int seed, double time, int count) {
        for (int i = 0; i < count; i++) {
            double up = Math.toDegrees(Math.asin(0.10 + 0.89 * FireMesh.rand(seed, i * 4 + 1000)));
            double[] at = way(-118.0 + 236.0 * FireMesh.rand(seed, i * 4 + 1001), up);
            double size = 0.16 + 0.26 * Math.pow(FireMesh.rand(seed, i * 4 + 1002), 3.0);
            double lit = (0.35 + 0.4 * FireMesh.rand(seed, i * 4 + 1003)) * (0.82 + 0.18 * Math.sin(time * (0.05 + 0.05 * (i % 5)) + i));
            double[][] f = frame(at);
            int c = FireMesh.argb(lit * k, i % 7 == 0 ? BLUE : i % 11 == 0 ? GOLD : WHITE);
            dot(to, at, f, size, c, far);
        }
    }

    /** The long pale band across it: straight over the sky from one side to the other, brighter and broader here than there. */
    private static void milk(FireMesh.Sink to, double k, double far, int seed) {
        double tilt = Math.toRadians(FireMesh.rand(seed, 90) < 0.5 ? 32.0 : -32.0);
        double[] top = way(tilt > 0.0 ? -20.0 : 20.0, 58.0);
        double[][] f = frame(top);
        double[] along = {f[0][0] * Math.cos(tilt) + f[1][0] * Math.sin(tilt), f[0][1] * Math.cos(tilt) + f[1][1] * Math.sin(tilt), f[0][2] * Math.cos(tilt) + f[1][2] * Math.sin(tilt)};
        double[] over = across(top, along);
        int n = 34;
        double[][] mid = new double[n + 1][];
        double[] wide = new double[n + 1];
        for (int i = 0; i <= n; i++) {
            double a = Math.toRadians(-105.0 + 210.0 * i / n);
            double sway = 0.05 * Math.sin(a * 3.1 + seed % 5) + 0.03 * Math.sin(a * 7.3);
            mid[i] = unit(new double[] {top[0] * Math.cos(a) + along[0] * Math.sin(a) + over[0] * sway, top[1] * Math.cos(a) + along[1] * Math.sin(a) + over[1] * sway,
                top[2] * Math.cos(a) + along[2] * Math.sin(a) + over[2] * sway});
            wide[i] = Math.toRadians(13.0 + 4.0 * Math.sin(a * 4.3 + 1.0) + 2.5 * Math.sin(a * 9.7));
        }
        for (int i = 0; i < n; i++) {
            for (int band = 0; band < 3; band++) {
                double r = band == 0 ? 1.0 : band == 1 ? 0.62 : 0.30;
                int ink = band == 0 ? 0x5F6FC8 : band == 1 ? 0x9A8FE0 : 0xE0D2FF;
                double lit = (band == 0 ? 0.13 : band == 1 ? 0.10 : 0.09) * k;
                int core0 = FireMesh.argb(lit * (0.75 + 0.25 * Math.sin(i * 1.3 + band)), ink);
                int core1 = FireMesh.argb(lit * (0.75 + 0.25 * Math.sin((i + 1) * 1.3 + band)), ink);
                for (int side = -1; side <= 1; side += 2) {
                    double[] c = new double[3];
                    double[] d = new double[3];
                    for (int x = 0; x < 3; x++) {
                        c[x] = mid[i + 1][x] + over[x] * wide[i + 1] * r * side;
                        d[x] = mid[i][x] + over[x] * wide[i] * r * side;
                    }
                    quad(to, mid[i], core0, mid[i + 1], core1, c, core1 & 0xFFFFFF, d, core0 & 0xFFFFFF, far * (1.08 - 0.02 * band));
                }
            }
        }
    }

    /** One that falls: a bright head, and the light it leaves behind it. */
    private static void falls(FireMesh.Sink to, StarGame.Fall fall, double k, double far) {
        double a = Math.toRadians(fall.way());
        double go = 30.0 * fall.age();
        double lit = k * smooth(fall.age() / 0.12) * (1.0 - smooth((fall.age() - 0.62) / 0.38));
        double[] middle = {fall.yaw(), fall.up()};
        double[] head = place(middle, 1.0, Math.sin(a) * go, -Math.cos(a) * go);
        double back = Math.max(0.0, go - 19.0);
        double[] tail = place(middle, 1.0, Math.sin(a) * back, -Math.cos(a) * back);
        double[] side = across(tail, head);
        for (int band = 0; band < 2; band++) {
            double w = Math.toRadians(band == 0 ? 1.5 : 0.5);
            int bright = FireMesh.argb((band == 0 ? 0.35 : 0.95) * lit, band == 0 ? BLUE : 0xFFFFFF);
            for (int s = -1; s <= 1; s += 2) {
                quad(to, head, bright, new double[] {head[0] + side[0] * w * s, head[1] + side[1] * w * s, head[2] + side[2] * w * s}, bright & 0xFFFFFF, tail,
                    bright & 0xFFFFFF, tail, bright & 0xFFFFFF, far);
            }
        }
        star(to, head, 2.1, lit, 0xFFFFFF, far, 0.0);
    }

    /** A star that counts: a round heart and four long rays, {@code twinkle} more or less of it. */
    private static void star(FireMesh.Sink to, double[] at, double size, double k, int ink, double far, double twinkle) {
        double[][] f = frame(at);
        double r = 1.25 * size * (1.0 + twinkle);
        dot(to, at, f, r * 0.95, FireMesh.argb(0.20 * k, ink), far * 0.986);
        for (int ray = 0; ray < 4; ray++) {
            double a = ray * Math.PI / 2.0;
            double cos = Math.cos(a);
            double sin = Math.sin(a);
            double w = r * 0.16;
            int c = FireMesh.argb(0.95 * k, ink);
            quad(to, off(at, f, cos * r * 1.25, sin * r * 1.25), c & 0xFFFFFF, off(at, f, -sin * w, cos * w), c, at, c, off(at, f, sin * w, -cos * w), c, far * 0.982);
        }
        dot(to, at, f, r * 0.34, FireMesh.argb(k, 0xFFFFFF), far * 0.978);
    }

    /** Six-cornered, soft at the edge when it is large. */
    private static void dot(FireMesh.Sink to, double[] at, double[][] f, double size, int argb, double far) {
        int edge = size > 0.6 ? argb & 0xFFFFFF : argb;
        double[][] rim = new double[7][];
        for (int i = 0; i <= 6; i++) {
            rim[i] = off(at, f, size * Math.cos(i * Math.PI / 3.0), size * Math.sin(i * Math.PI / 3.0));
        }
        for (int i = 0; i < 6; i += 2) {
            quad(to, at, argb, rim[i], edge, rim[i + 1], edge, rim[i + 2], edge, far);
        }
    }

    private static void ring(FireMesh.Sink to, double[] at, double size, double k, int ink, double far) {
        double[][] f = frame(at);
        int c = FireMesh.argb(k, ink);
        int n = 18;
        for (int i = 0; i < n; i++) {
            double a = i * 2.0 * Math.PI / n;
            double b = (i + 1) * 2.0 * Math.PI / n;
            quad(to, off(at, f, size * Math.cos(a), size * Math.sin(a)), c, off(at, f, size * Math.cos(b), size * Math.sin(b)), c,
                off(at, f, (size + 0.24) * Math.cos(b), (size + 0.24) * Math.sin(b)), c, off(at, f, (size + 0.24) * Math.cos(a), (size + 0.24) * Math.sin(a)), c, far);
        }
    }

    /** A line of light from {@code a} to {@code b}, {@code short} degrees short of both: a bright thread in a soft glow. */
    private static void line(FireMesh.Sink to, double[] a, double[] b, double k, int ink, double far, double gap) {
        double wide = apart(a, b);
        if (wide <= gap * 2.0 + 0.1 || k <= 0.01) {
            return;
        }
        double g = gap / wide;
        double[] p = unit(new double[] {a[0] + (b[0] - a[0]) * g, a[1] + (b[1] - a[1]) * g, a[2] + (b[2] - a[2]) * g});
        double[] q = unit(new double[] {b[0] + (a[0] - b[0]) * g, b[1] + (a[1] - b[1]) * g, b[2] + (a[2] - b[2]) * g});
        double[] side = across(p, q);
        for (int band = 0; band < 2; band++) {
            double w = Math.toRadians(band == 0 ? 0.62 : 0.16);
            int core = FireMesh.argb((band == 0 ? 0.22 : 0.9) * Math.min(1.0, k), band == 0 ? ink : FireMesh.mix(ink, 0xFFFFFF, 0.35));
            int edge = band == 0 ? core & 0xFFFFFF : core;
            for (int s = -1; s <= 1; s += 2) {
                quad(to, p, core, q, core, new double[] {q[0] + side[0] * w * s, q[1] + side[1] * w * s, q[2] + side[2] * w * s}, edge,
                    new double[] {p[0] + side[0] * w * s, p[1] + side[1] * w * s, p[2] + side[2] * w * s}, edge, far * (band == 0 ? 0.994 : 0.990));
            }
        }
    }

    /** The way across a line from {@code a} to {@code b}, as the eyes see it. */
    private static double[] across(double[] a, double[] b) {
        double[] v = {a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]};
        double n = Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]);
        return n < 1.0E-9 ? frame(a)[0] : new double[] {v[0] / n, v[1] / n, v[2] / n};
    }

    /** Right and up of a direction, as the eyes see it. */
    private static double[][] frame(double[] at) {
        double n = Math.hypot(at[0], at[2]);
        double[] right = n < 1.0E-6 ? new double[] {1.0, 0.0, 0.0} : new double[] {at[2] / n, 0.0, -at[0] / n};
        return new double[][] {right, {at[1] * right[2] - 0.0, at[2] * right[0] - at[0] * right[2], -at[1] * right[0]}};
    }

    /** {@code at}, {@code x} degrees to the right and {@code y} up. */
    private static double[] off(double[] at, double[][] f, double x, double y) {
        double a = Math.toRadians(x);
        double b = Math.toRadians(y);
        return new double[] {at[0] + f[0][0] * a + f[1][0] * b, at[1] + f[0][1] * a + f[1][1] * b, at[2] + f[0][2] * a + f[1][2] * b};
    }

    private static void quad(FireMesh.Sink to, double[] a, int ca, double[] b, int cb, double[] c, int cc, double[] d, int cd, double far) {
        FireMesh.quad(to, a[0] * far, a[1] * far, a[2] * far, ca, b[0] * far, b[1] * far, b[2] * far, cb, c[0] * far, c[1] * far, c[2] * far, cc, d[0] * far, d[1] * far,
            d[2] * far, cd);
    }

    static double smooth(double x) {
        double k = Math.max(0.0, Math.min(1.0, x));
        return k * k * (3.0 - 2.0 * k);
    }

    /** Whether any two stars of {@code at} are so near each other that a hand could not tell them apart (tests). */
    public static double nearest(double[][] at) {
        double least = 180.0;
        for (int i = 0; i < at.length; i++) {
            for (int j = i + 1; j < at.length; j++) {
                least = Math.min(least, apart(at[i], at[j]));
            }
        }
        return least;
    }

    static List<double[]> places() {
        return List.of(PLACES[0], PLACES[1], PLACES[2], OWN);
    }
}

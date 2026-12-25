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
package com.hexhaki.piece.legend;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * What each head effect looks like (legend/Crest), drawn from the top of the head it is worn on, upright whichever way that head is
 * bowed, in blocks at a body's own size: the head reaches {@link #HALF} each way and half a block down from there. Most of them are about
 * the head or on it (it burns, it sits in the bowl, it is what the light bends round); few hang over it. The time alone tells it, as legend/AuraArt; how the wearer moves (legend/Sway) leans all that
 * stands above the head and gives each effect something of its own to do: fire burns higher at a run, a storm strikes when its wearer
 * lands, a compass is shaken off its course. Drawn with legend/Brush; client/legend/AuraFx puts it in the world.
 */
public final class CrestArt {
    /** Half a head's width, hair and all, and the height of its middle. */
    static final double HALF = 0.28;
    static final double MID = -0.25;
    /** Nothing: a wearer who stands still. */
    private static final Sway STILL = new Sway();

    private CrestArt() {
    }

    /**
     * Whether its shapes are drawn far to near; the fires' are not: their heart is drawn over the flames about it, whichever stand before
     * it, as the brightest of a fire is seen through the rest.
     */
    public static boolean sorted(Crest crest) {
        return crest != Crest.BURNING && crest != Crest.SCORCHING && crest != Crest.BLACK_FLAMES;
    }

    /**
     * {@code crest} over a head whose top is at ({@code x}, {@code y}, {@code z}) (the eye at the origin) and faces {@code yaw} (radians:
     * x = -sin, z = cos), bowed {@code pitch} (radians, down), {@code size} of a body's own, at {@code t} seconds, {@code detail} of its shapes (1 near, less far off).
     */
    public static void draw(FireMesh.Sink sink, Crest crest, double x, double y, double z, double size, double yaw, double pitch, double t, int seed, double detail,
                            double alpha, Sway way) {
        if (alpha < 0.02) {
            return;
        }
        Sway s = way == null ? STILL : way;
        Brush b = new Brush(sink, x, y, z, size, t + s.ahead, seed, detail, alpha);
        b.bend(s, switch (crest) { // what is grown on the head or hangs about it stiffly gives less than what burns
            case BUBBLES, COLD_SNAP, TRUE_NORTH -> 0.25;
            case HORIZON, DAYBREAK, MAELSTROM -> 0.45;
            case BURNING, SCORCHING, BLACK_FLAMES -> 0.66; // a tall sheet: its tip would be drawn out to a thread
            default -> 1.0;
        });
        switch (crest) {
            case BURNING -> burning(b, s, yaw);
            case SCORCHING -> scorching(b, s, yaw);
            case NEBULA -> nebula(b, s);
            case HORIZON -> horizon(b, s);
            case LIVE_WIRE -> liveWire(b, s, yaw);
            case GHOSTFIRE -> ghostfire(b, s, yaw);
            case COMET -> comet(b, s);
            case EMBERS -> embers(b, s);
            case BLACK_FLAMES -> blackFlames(b, s, yaw, pitch);
            case STORM -> storm(b, s, yaw);
            case DAYBREAK -> daybreak(b, s, yaw);
            case HEARTS -> hearts(b, s);
            case BUBBLES -> bubbles(b, s);
            case SKULL -> skull(b, s);
            case COLD_SNAP -> coldSnap(b, s, yaw);
            case FESTIVAL -> festival(b, s);
            case GLASSWINGS -> glasswings(b, s, yaw);
            case MAELSTROM -> maelstrom(b, s);
            case SHANTY -> shanty(b, s);
            case TRUE_NORTH -> trueNorth(b, s, yaw);
        }
    }

    /** How far out a head that faces {@code yaw} reaches toward the angle {@code p} (x = cos, z = sin): it is a cube. */
    static double hug(double p, double yaw) {
        double c = Math.abs(Math.cos(p - yaw));
        double n = Math.abs(Math.sin(p - yaw));
        return HALF / Math.max(c, n);
    }

    /** How far the angle {@code p} is before the face: 1 straight before it, -1 behind the head. */
    static double before(double p, double yaw) {
        return -Math.cos(p) * Math.sin(yaw) + Math.sin(p) * Math.cos(yaw);
    }

    /** How high a level thing about the head stands at ({@code x}, {@code z}): it tips up before a wearer who runs. */
    private static double tip(Sway s, double x, double z) {
        return -(x * s.x + z * s.z) * 0.45;
    }

    // ---------------------------------------------------------------------------------------------------------------- fire

    /** A head on fire: one body of flame about it and over it, open before the face; sparks, and smoke off its tips. */
    private static void burning(Brush b, Sway s, double yaw) {
        double high = 1.0 + 0.25 * s.pace + 0.35 * s.jolt;
        b.glow(0.0, MID + 0.15, 0.0, 0.95 + 0.04 * Math.sin(b.t * 9.0), 0xFF7A1E, 0.3);
        smoke(b, 520, 6, 1.9, 0.55, 0.5 * high, 0x2A1C18, 0.26);
        b.blaze(new Brush.Blaze(-0.6, 1.5 * high, 0.58, 1.0, 0.72, 0.0, FIRE), -0.3, 0.0, 1.0);
        b.blaze(new Brush.Blaze(-0.54, 1.05 * high, 0.5, 1.15, 0.8, 0.0, FIRE), FRONT, open(b, yaw), 0.92);
        b.sparks(600, 26, 1.2, 0.2, 0.45, MID, 1.35 * high, 0.013, 1.0, 0xFFF6C0, 0xFFB84A, 0xFF5A12);
    }

    /** How far before the head's middle a fire's near sheet stands: clear of the head's corners. */
    private static final double FRONT = 0.5;
    private static final int[] FIRE = {0x9A1404, 0xE2380A, 0xFF7410, 0xFFB02A, 0xFFE264, 0xFFFAD0};
    private static final int[] ACID = {0x06501E, 0x1FA82E, 0x62E02E, 0xB6FF4A, 0xF0FFA8, 0xFFFFFF};
    private static final int[] DARK = {0x7A0418, 0xE81E38, 0xFF6A5A, 0x6A0A1C, 0x160007, 0x050002, 0x020001};
    private static final int[] SOUL = {0x1A2A9A, 0x2F62E0, 0x4FA8FF, 0x9FE0FF, 0xE8FBFF, 0xFFFFFF};

    /** How much of a fire before the head is taken away so that the face is seen: all of it from before, none from behind. */
    private static double open(Brush b, double yaw) {
        double l = Math.max(1.0E-6, Math.hypot(b.x, b.z));
        return smooth(((b.x * Math.sin(yaw) - b.z * Math.cos(yaw)) / l + 0.15) / 0.5);
    }

    /** Smoke that leaves the fire's tips at {@code h} and climbs {@code rise}, wider and thinner as it goes. */
    private static void smoke(Brush b, int first, int n, double seconds, double h, double rise, int rgb, double a) {
        for (int k = 0; k < b.count(n); k++) {
            double u = b.life(first + k, seconds);
            double p = 2 * Math.PI * b.own(1) + u;
            double r = 0.05 + 0.1 * u;
            b.puff(Math.cos(p) * r, h + rise * u, Math.sin(p) * r, 0.07 + 0.13 * u, rgb, a * Brush.fade(u, 0.25, 0.6));
        }
    }

    /** Acid-white fire that winds up round the head in strands and draws out into a long green tip. */
    private static void scorching(Brush b, Sway s, double yaw) {
        double high = 1.0 + 0.25 * s.pace + 0.35 * s.jolt;
        b.glow(0.0, MID + 0.2, 0.0, 1.0, 0x6FE83A, 0.24);
        b.blaze(new Brush.Blaze(-0.56, 1.72 * high, 0.56, 1.25, 0.6, 1.0, ACID), -0.3, 0.0, 1.0);
        b.blaze(new Brush.Blaze(-0.5, 1.3 * high, 0.47, 1.4, 0.65, 1.0, ACID), FRONT, open(b, yaw), 0.92);
        b.sparks(400, 28, 1.05, 0.22, 0.46, -0.4, 1.6, 0.013, 1.0, 0xFFFFFF, 0xD8FF7A, 0x4FE04A);
    }

    /** Black fire on the head: red light first, then a thin bright hem, the dark before both; two red eyes burn through it. */
    private static void blackFlames(Brush b, Sway s, double yaw, double pitch) {
        double high = 1.0 + 0.4 * s.pace + 0.5 * s.jolt;
        b.glow(0.0, MID + 0.12, 0.0, 0.95, 0xB01030, 0.36);
        smoke(b, 600, 7, 1.7, 0.5, 0.6, 0x12000A, 0.45);
        b.blaze(new Brush.Blaze(-0.6, 1.55 * high, 0.58, 0.95, 0.75, 0.0, DARK), -0.3, 0.0, 1.0);
        b.blaze(new Brush.Blaze(-0.54, 1.05 * high, 0.5, 1.1, 0.8, 0.0, DARK), FRONT, open(b, yaw), 0.95);
        for (int side = -1; side <= 1; side += 2) { // the eyes, on the face whichever way it looks
            double fx = -Math.sin(yaw);
            double fz = Math.cos(yaw);
            double sp = Math.sin(pitch);
            double cp = Math.cos(pitch);
            double up = -0.27;
            double out = 0.262;
            double x = Math.cos(yaw) * side * 0.118 + fx * (sp * up + cp * out);
            double y = cp * up - sp * out;
            double z = Math.sin(yaw) * side * 0.118 + fz * (sp * up + cp * out);
            b.glow(x, y, z, 0.1, 0xFF1A2A, 0.6);
            b.glow(x, y, z, 0.034, 0xFFD8C8, 1.0);
            for (int j = 0; j < 3; j++) {
                double beat = 0.8 + 0.2 * Math.sin(b.t * (9.0 + j) + side + j);
                b.lick(x, y, z, Math.cos(yaw) * side * (0.07 + 0.03 * j), (0.1 + 0.045 * j) * beat, Math.sin(yaw) * side * (0.07 + 0.03 * j), 0.022, 0xFF9A8A, 0xE01030, 0.95, b.t * 9.0 + j * 2.0 + side);
            }
        }
        b.sparks(700, 20, 1.2, 0.2, 0.42, MID, 1.2, 0.013, 1.0, 0xFFC0B0, 0xFF3A4A, 0x7A0018);
    }

    /** Seven coals on their round, each with its flame and the sparks it leaves. */
    private static void embers(Brush b, Sway s) {
        double turn = b.t * 1.5;
        b.glow(0.0, -0.1, 0.0, 0.75, 0xFF5A1E, 0.2);
        for (int k = 0; k < 7; k++) {
            double p = turn + 2 * Math.PI * k / 7;
            double r = 0.52 + 0.025 * Math.sin(b.t * 1.3 + k);
            double x = Math.cos(p) * r;
            double z = Math.sin(p) * r;
            double h = -0.13 + 0.08 * Math.sin(b.t * 1.9 + k * 1.8) + tip(s, x, z);
            double tx = Math.sin(p);
            double tz = -Math.cos(p);
            b.glow(x, h, z, 0.13, 0xFF7A1E, 0.55);
            double wob = Math.sin(b.t * 2.2 + k) * 0.5;
            double l = Math.sqrt(1.0 + wob * wob);
            b.stone(x, h, z, wob * Math.cos(k) / l, 1.0 / l, wob * Math.sin(k) / l, 0.052, 0.062, 0.055, 0xFF9A3A, 0x4A1208, 1.0);
            b.lick(x, h - 0.01, z, tx * 0.2, 0.17 * (1.0 + 0.3 * Math.sin(b.t * 9.0 + k)), tz * 0.2, 0.06, 0xFFE68A, 0xFF5A12, 0.95, b.t * 9.0 + k * 1.3);
            b.lick(x, h - 0.02, z, tx * 0.13, 0.13, tz * 0.13, 0.03, 0xFFFFF0, 0xFFD25A, 1.0, b.t * 10.0 + k);
            int trail = b.count(6);
            for (int i = 1; i <= trail; i++) {
                double u = (i - (b.t * 6.0) % 1.0) / trail;
                double q = p - u * 0.8;
                b.puff(Math.cos(q) * r, h + 0.07 * u + 0.02 * Math.sin(i * 2.1 + b.t * 5.0), Math.sin(q) * r, 0.036 * (1.0 - 0.6 * u), Brush.ramp(u, 0xFFE68A, 0xFF7A1E, 0xA01E06), 0.9 * (1.0 - u));
            }
        }
        b.sparks(200, 18, 1.2, 0.4, 0.55, -0.15, 0.6 + 0.4 * s.pace, 0.012, 1.0, 0xFFF0B0, 0xFF9A3A, 0xD03A0A);
    }

    /** Three little ghosts that chase each other round the head, a low blue fire about its neck and on its crown. */
    private static void ghostfire(Brush b, Sway s, double yaw) {
        b.glow(0.0, MID + 0.05, 0.0, 0.8, 0x3F8AFF, 0.24);
        b.weave = 24;
        b.blaze(new Brush.Blaze(-0.58, 1.0, 0.5, 0.55, 0.45, 0.0, SOUL), -0.3, 0.0, 0.8);
        b.blaze(new Brush.Blaze(-0.5, 0.7, 0.42, 0.6, 0.5, 0.0, SOUL), FRONT, open(b, yaw), 0.6);
        for (int k = 0; k < 3; k++) {
            double p = b.t * (1.15 + 0.12 * k) + k * 2.1;
            int n = b.fine > 0.5 ? 12 : 6;
            double[] way = new double[n * 3];
            double[] how = new double[n];
            for (int i = 0; i < n; i++) {
                double u = (double) i / (n - 1);
                double q = p - 1.15 * u;
                double tr = 0.57 + 0.05 * Math.sin((b.t - u * 0.9) * 0.7 + k * 2.0) + 0.04 * u * Math.sin(b.t * 5.0 - u * 7.0 + k);
                way[i * 3] = Math.cos(q) * tr;
                way[i * 3 + 1] = haunt(b.t - u * 0.9, k) - 0.06 * u + 0.03 * Math.sin(b.t * 6.0 - u * 9.0 + k) * u;
                way[i * 3 + 2] = Math.sin(q) * tr;
                how[i] = Math.pow(1.0 - u, 0.8);
            }
            int body = k == 0 ? 0xBFEBFF : k == 1 ? 0xD0D8FF : 0xBFFFF0;
            int tail = k == 0 ? 0x3F8AF0 : k == 1 ? 0x5F5AE8 : 0x2FB8C8;
            b.ribbon(way, how, 0.16, tail, tail, 0.5);
            b.ribbon(way, how, 0.092, body, tail, 0.9);
            double x = way[0];
            double y = way[1];
            double z = way[2];
            b.glow(x, y, z, 0.2, tail, 0.5);
            b.face(x, y, z, 0.03);
            b.disc(0.0, 0.0, 0.085, 1.06, 0xFFFFFF, body, 0.97, 0.92);
            for (int e = -1; e <= 1; e += 2) { // its small hands, held up
                double wave = 0.02 * Math.sin(b.t * 6.0 + k + e);
                b.disc(e * 0.095, -0.02 + wave, 0.02, 1.0, 0xFFFFFF, body, 0.95, 0.85);
            }
            double look = 0.016 * Math.sin(b.t * 0.9 + k * 3.0);
            double blink = (b.t + k * 1.3) % 3.7 < 0.13 ? 0.15 : 1.0;
            for (int e = -1; e <= 1; e += 2) {
                b.disc(e * 0.031 + look, 0.014, 0.0155, 1.5 * blink, 0x0A1440, 0x101C50, 1.0, 1.0);
                b.disc(e * 0.031 + look - 0.004, 0.022, 0.005, blink, 0xFFFFFF, 0xFFFFFF, 1.0, 1.0);
                b.disc(e * 0.058 + look, -0.016, 0.013, 0.6, 0xFF9AC0, 0xFF9AC0, 0.6, 0.2);
            }
            b.disc(look, -0.024, 0.011 + 0.007 * Math.max(0.0, Math.sin(b.t * 1.7 + k)) + 0.012 * s.jolt, 1.2, 0x0A1440, 0x101C50, 1.0, 1.0);
        }
        b.dust(300, 16, 0.35, 0.7, -0.5, 0.35, 0.02, 0.9, 0xE8FBFF, 0x7FD0FF, 0x9FA8FF);
    }

    /** How high the {@code k}th of them flies. */
    private static double haunt(double t, int k) {
        return -0.12 + 0.17 * Math.sin(t * 1.2 + k * 2.4) + 0.06 * (k - 1);
    }

    // ---------------------------------------------------------------------------------------------------------------- the sky

    /** Two arms of star clouds that turn about the head, its light at their heart. */
    private static void nebula(Brush b, Sway s) {
        double turn = b.t * 0.32;
        double h = -0.1;
        double tip = 0.36;
        b.glow(0.0, h, 0.0, 0.95, 0x7A3FE0, 0.22);
        int[] clouds = {0xFFB0E4, 0xE070F0, 0x9A5AF4, 0x5A6AF4, 0x2F9AF0, 0x2FD0D0};
        int n = b.count(64);
        for (int k = 0; k < n; k++) {
            double u = (k + 0.5) / n;
            double p = turn + (k % 2) * Math.PI + u * 4.4 + 0.3 * (b.rand(k) - 0.5);
            double r = 0.36 + 0.44 * u;
            double x = Math.cos(p) * r;
            double z = Math.sin(p) * r;
            double y = h + z * tip + tip(s, x, z) + 0.2 * (b.rand(k + 50) - 0.5);
            double beat = 0.85 + 0.15 * Math.sin(b.t * 1.3 + k * 1.7);
            b.puff(x, y, z, (0.165 + 0.08 * Math.sin(Math.PI * u)) * beat, Brush.ramp(u + 0.14 * (b.rand(k + 90) - 0.5), clouds), 0.66 - 0.24 * u);
            if (k % 3 == 1) {
                b.puff(x * 0.96, y + 0.03, z * 0.96, 0.07, 0xFFFFFF, 0.28); // where it is lit from within
            } else if (k % 5 == 2) {
                b.puff(x * 1.05, y - 0.02, z * 1.05, 0.08, 0x12062A, 0.5); // dust before the light
            }
        }
        for (int k = 0; k < b.count(46); k++) {
            double u = Math.sqrt(b.rand(k + 200));
            double p = turn * (1.5 - 0.7 * u) + 2 * Math.PI * b.rand(k + 240);
            double r = 0.38 + 0.48 * u;
            double x = Math.cos(p) * r;
            double z = Math.sin(p) * r;
            double beat = 0.5 + 0.5 * Math.sin(b.t * (2.0 + 2.5 * b.rand(k + 280)) + k * 2.4);
            int rgb = k % 5 == 0 ? 0xFFE2A8 : k % 5 == 1 ? 0xFFB8D8 : 0xDCE8FF;
            double y = h + z * tip + tip(s, x, z) + 0.24 * (b.rand(k + 320) - 0.5);
            if (k % 5 == 0) {
                b.star(x, y, z, 0.06 + 0.06 * beat, 0.0, rgb, 0.6 + 0.4 * beat);
            } else {
                b.puff(x, y, z, 0.013 + 0.011 * beat, 0xFFFFFF, 0.4 + 0.6 * beat);
            }
        }
        double u = b.life(700, 5.0); // a star is born
        double p = 2 * Math.PI * b.own(1) + turn;
        double r = 0.45 + 0.2 * b.own(2);
        double light = Math.max(0.0, Math.sin(Math.PI * Math.min(1.0, u * 3.0)));
        b.star(Math.cos(p) * r, h + Math.sin(p) * r * tip, Math.sin(p) * r, 0.3 * light, 0.0, 0xFFE0F4, light);
        for (int k = 0; k < b.count(12); k++) { // stardust that rises off it over the crown
            double v = b.life(720 + k, 3.0);
            double q = 2 * Math.PI * b.own(1) + 1.6 * v;
            double e = 0.42 * (1.0 - 0.6 * v);
            double y = -0.1 + 0.65 * v;
            if (k % 3 == 0) {
                b.star(Math.cos(q) * e, y, Math.sin(q) * e, 0.05, 0.0, 0xFFD8F4, 0.95 * Brush.fade(v, 0.2, 0.5));
            } else {
                b.puff(Math.cos(q) * e, y, Math.sin(q) * e, 0.016, k % 2 == 0 ? 0xE8C8FF : 0xA8F0FF, 0.95 * Brush.fade(v, 0.2, 0.5));
            }
        }
    }

    /** The head is what the light bends round: a disc of fire about it, brighter on the side that comes, its far side seen over the crown. */
    private static void horizon(Brush b, Sway s) {
        double h = -0.17;
        double turn = b.t * 1.4;
        double tip = 0.34;
        b.glow(0.0, h, 0.0, 1.0, 0xFF8A2E, 0.2);
        int rings = b.fine > 0.5 ? 5 : 3;
        int n = Math.max(16, (int) Math.round(40 * b.fine));
        double ex = -b.z / Math.max(1.0E-6, Math.hypot(b.x, b.z)); // across the eye: the side that comes toward it
        double ez = b.x / Math.max(1.0E-6, Math.hypot(b.x, b.z));
        // the light that went over and under: a ring that faces the eye from behind the head
        b.face(0.0, h - 0.04, 0.0, -0.3);
        b.disc(0.0, 0.0, 0.46, 1.0, 0x050002, 0x0A0204, 0.75, 0.9);
        b.ring(0.0, 0.0, 0.43, 0.475, 0xFFFFFF, 0.0, 1.0);
        b.ring(0.0, 0.0, 0.475, 0.53, 0xFFE0A0, 1.0, 0.8);
        b.ring(0.0, 0.0, 0.53, 0.68, 0xFF9A3A, 0.75, 0.0);
        for (int k = 0; k < 3; k++) {
            b.crescent(0.0, 0.0, 0.5 + 0.045 * k, turn * (1.0 - 0.2 * k) + k * 2.1, 1.7, 0.03, 0xFFFFFF, 0xFFE0A0, 0.0, 0.7);
        }
        for (int j = 0; j < rings; j++) {
            double r0 = 0.41 + 0.43 * j / rings;
            double r1 = 0.41 + 0.43 * (j + 1) / rings;
            for (int i = 0; i < n; i++) {
                double p = 2 * Math.PI * i / n;
                double q = 2 * Math.PI * (i + 1) / n;
                double pc = Math.cos(p);
                double ps = Math.sin(p);
                double qc = Math.cos(q);
                double qs = Math.sin(q);
                b.quad(pc * r0, h + ps * r0 * tip + tip(s, pc * r0, ps * r0), ps * r0, disc(b, p, j, rings, turn, ex, ez), pc * r1, h + ps * r1 * tip + tip(s, pc * r1, ps * r1), ps * r1,
                    disc(b, p, j + 1, rings, turn, ex, ez), qc * r1, h + qs * r1 * tip + tip(s, qc * r1, qs * r1), qs * r1, disc(b, q, j + 1, rings, turn, ex, ez), qc * r0,
                    h + qs * r0 * tip + tip(s, qc * r0, qs * r0), qs * r0, disc(b, q, j, rings, turn, ex, ez));
            }
        }
        for (int k = 0; k < b.count(34); k++) { // what falls in
            double u = b.life(100 + k, 1.9);
            double p = 2 * Math.PI * b.own(1) + 4.0 * u * u + turn;
            double r = 1.0 - 0.58 * Math.pow(u, 1.4);
            double q = p + 0.12;
            double x = Math.cos(p) * r;
            double z = Math.sin(p) * r;
            double dx = Math.cos(q) * (r - 0.02) - x;
            double dz = Math.sin(q) * (r - 0.02) - z;
            b.dash(x, h + z * tip + tip(s, x, z) + 0.02, z, dx, dz * tip, dz, 0.08 + 0.12 * u, 0.0085, Brush.ramp(u, 0xBFD8FF, 0xFFF0C8, 0xFFC87A), Brush.fade(u, 0.2, 0.08));
        }
        for (int k = 0; k < b.count(14); k++) { // stars near it, drawn out into arcs
            double beat = 0.5 + 0.5 * Math.sin(b.t * (1.5 + b.rand(k + 30)) + k * 2.0);
            double p = 2 * Math.PI * b.rand(k + 40) + b.t * 0.12;
            double r = 0.75 + 0.2 * b.rand(k + 50);
            b.star(Math.cos(p) * r, h + 0.9 * (b.rand(k + 60) - 0.45), Math.sin(p) * r, 0.03 + 0.04 * beat, 0.0, 0xDCE8FF, 0.4 + 0.6 * beat);
        }
    }

    private static int disc(Brush b, double p, int j, int rings, double turn, double ex, double ez) {
        double out = (double) j / rings;
        double near = 0.55 + 0.45 * (-Math.sin(p) * ex + Math.cos(p) * ez);
        double grain = 0.75 + 0.25 * Math.sin(p * 3.0 - turn * (3.0 - out) + j * 1.9) * Math.sin(p * 7.0 - turn * 5.0 + j);
        int rgb = Brush.ramp(out * 0.8 + 0.25 * (1.0 - near), 0xFFFDF0, 0xFFD88A, 0xFF8A2A, 0xB03A08);
        return b.argb((out >= 1.0 ? 0.0 : 1.0 - 0.35 * out) * (0.35 + 0.65 * grain) * (0.62 + 0.38 * near), rgb);
    }

    /** A comet on its round, two small ones after it, and the dust they leave. */
    private static void comet(Brush b, Sway s) {
        b.glow(0.0, -0.12, 0.0, 0.8, 0x5F8AF0, 0.14);
        // size, how far out, how high, where on its round, how fast, how much and which way it is tipped
        double[][] all = {{1.0, 0.56, -0.14, 0.0, 1.9, 0.22, 0.4}, {0.6, 0.5, -0.02, 2.5, 2.5, -0.34, 1.6}, {0.55, 0.64, -0.24, 4.3, 1.6, 0.3, 2.9}};
        for (int c = 0; c < all.length; c++) {
            double big = all[c][0];
            double speed = all[c][4];
            int n = b.fine > 0.5 ? c == 0 ? 20 : 12 : 8;
            double[] way = new double[n * 3];
            double[] how = new double[n];
            for (int i = 0; i < n; i++) {
                double u = (double) i / (n - 1);
                double p = b.t * speed + all[c][3] - u * (c == 0 ? 3.1 : 2.3);
                double r = all[c][1];
                way[i * 3] = Math.cos(p) * r;
                way[i * 3 + 1] = all[c][2] + all[c][5] * Math.sin(p - all[c][6]) * r + 0.03 * u * Math.sin(b.t * 7.0 - u * 9.0);
                way[i * 3 + 2] = Math.sin(p) * r;
                how[i] = Math.pow(1.0 - u, 1.2);
            }
            int gas = c == 0 ? 0x4F8AFF : c == 1 ? 0xC87AFF : 0x4FE0D0;
            b.ribbon(way, how, 0.2 * big, gas, FireMesh.mix(gas, 0x301A80, 0.5), 0.5);
            b.ribbon(way, how, 0.1 * big, FireMesh.mix(gas, 0xFFFFFF, 0.6), gas, 0.8);
            b.ribbon(way, how, 0.042 * big, 0xFFFFFF, 0xFFFFFF, 0.95);
            b.glow(way[0], way[1], way[2], 0.2 * big, gas, 0.75);
            b.glow(way[0], way[1], way[2], 0.075 * big, 0xFFFFFF, 1.0);
            b.face(way[0], way[1], way[2], 0.02);
            for (int k = 0; k < 6; k++) { // fine rays, long and short by turns
                double p = b.t * 0.7 + k * Math.PI / 3;
                double l = (k % 2 == 0 ? 0.21 : 0.12) * (0.85 + 0.15 * Math.sin(b.t * 9.0 + k)) * big;
                b.bar(0.0, 0.0, Math.cos(p) * l, Math.sin(p) * l, 0.011 * big, 0.0, b.argb(0.95, 0xFFFFFF), b.argb(0.95, 0xDCEAFF));
            }
            int dust = b.count(c == 0 ? 24 : 11);
            for (int k = 0; k < dust; k++) { // left where it was, sinking and going out
                double v = b.life(c * 40 + k, 1.5);
                double born = b.t - v * 1.5;
                double p = born * speed + all[c][3];
                double r = all[c][1] + 0.05 * (b.own(1) - 0.5);
                double y = all[c][2] + all[c][5] * Math.sin(p - all[c][6]) * r - 0.2 * v * v + 0.05 * (b.own(2) - 0.5);
                if (k % 3 == 0) {
                    b.star(Math.cos(p) * r, y, Math.sin(p) * r, 0.055 * (1.0 - v), k, 0xFFF0C8, 1.0 - v);
                } else {
                    b.puff(Math.cos(p) * r, y, Math.sin(p) * r, 0.018 * (1.0 - 0.5 * v), k % 3 == 1 ? 0xFFFFFF : gas, 1.0 - v);
                }
            }
        }
    }

    /** The sun comes up behind the head: its beams about it, its rim of fire, the first clouds round the neck, gulls far off. */
    private static void daybreak(Brush b, Sway s, double yaw) {
        double h = -0.2;
        double big = 0.42;
        b.face(0.0, h, 0.0, -0.4);
        b.light(0.0, 0.0, 1.1, 0xFFC24A, 0.42);
        for (int set = 0; set < 3; set++) {
            int n = set == 0 ? 14 : set == 1 ? 11 : 18;
            for (int k = 0; k < n; k++) {
                double p = 2 * Math.PI * k / n + b.t * (set == 0 ? 0.14 : set == 1 ? -0.1 : 0.06);
                double l = big + (set == 0 ? 0.52 : set == 1 ? 0.36 : 0.2) * (0.82 + 0.18 * Math.sin(b.t * 1.8 + k * 2.3 + set)) * (1.0 + 0.3 * s.jolt);
                double w = set == 0 ? 0.075 : set == 1 ? 0.13 : 0.03;
                double c = Math.cos(p);
                double q = Math.sin(p);
                double r = big * 0.92;
                int root = b.argb(set == 0 ? 0.75 : 0.45, 0xFFE9A0);
                int tip = b.argb(0.0, 0xFFB03A);
                int mid = b.argb(set == 0 ? 0.95 : 0.6, 0xFFFBE0);
                b.flat(c * r, q * r, mid, c * r - q * w * 0.5, q * r + c * w * 0.5, root, c * l - q * w, q * l + c * w, tip, c * l * 1.08, q * l * 1.08, tip);
                b.flat(c * r, q * r, mid, c * l * 1.08, q * l * 1.08, tip, c * l + q * w, q * l - c * w, tip, c * r + q * w * 0.5, q * r - c * w * 0.5, root);
            }
        }
        for (int k = 0; k < b.count(30); k++) { // its rim of flame
            double p = 2 * Math.PI * k / b.count(30);
            double l = 0.09 + 0.045 * Math.sin(b.t * 4.0 + k * 2.6);
            b.tongue(Math.cos(p) * big * 0.95, Math.sin(p) * big * 0.95, Math.cos(p + 0.5) * l, Math.sin(p + 0.5) * l, 0.042, 0xFFE27A, 0xFF9A2A, 0.95, b.t * 5.0 + k);
        }
        b.face(0.0, h, 0.0, -0.38);
        b.disc(0.0, 0.0, big, 1.0, 0xFFFFF0, 0xFFC63E, 1.0, 1.0);
        b.ring(0.0, 0.0, big * 0.9, big * 1.02, 0xFFF3B8, 0.0, 0.95);
        for (int k = 0; k < 5; k++) { // its own slow weather
            double p = b.t * (0.35 + 0.06 * k) + k * 2.1;
            b.crescent(0.0, 0.0, 0.2 + 0.045 * k, p, 1.5, 0.03, 0xFFB83A, 0xFFE08A, 0.0, 0.55);
        }
        for (int k = 0; k < 9; k++) { // clouds that drift about the neck and the shoulders
            double p = 2 * Math.PI * k / 9 + b.t * 0.18 + 0.4 * b.rand(k);
            double r = 0.58 + 0.08 * b.rand(k + 20);
            double x = Math.cos(p) * r;
            double z = Math.sin(p) * r;
            double y = -0.5 - 0.09 * smooth(before(p, yaw)) + 0.03 * Math.sin(b.t * 0.7 + k * 1.9);
            double size = 0.75 + 0.4 * b.rand(k + 40);
            for (int j = -1; j <= 1; j++) {
                double at = j * 0.075 * size;
                double rr = (0.1 - 0.025 * Math.abs(j)) * size;
                b.puff(x - Math.sin(p) * at, y - 0.02, z + Math.cos(p) * at, rr * 1.2, 0xFFA07A, 0.5);
                b.puff(x - Math.sin(p) * at, y + 0.012 + 0.03 * (1 - Math.abs(j)) * size, z + Math.cos(p) * at, rr, 0xFFF8EE, 0.92);
            }
        }
        b.face(0.0, h, 0.0, -0.34);
        for (int k = 0; k < 4; k++) { // gulls before the sun
            double u = (b.t * 0.045 + k * 0.27) % 1.0;
            double x = -0.75 + 1.5 * u;
            double y = 0.36 + 0.06 * Math.sin(b.t * 0.9 + k * 2.0) + 0.09 * (k % 3);
            double flap = 0.03 * Math.sin(b.t * 7.0 + k * 1.9);
            int c = b.argb(0.95 * Brush.fade(u, 0.15, 0.15), 0x5A3020);
            for (int e = -1; e <= 1; e += 2) {
                b.bar(x, y, x + e * 0.04, y + 0.018 + flap * 0.5, 0.008, 0.007, c, c);
                b.bar(x + e * 0.04, y + 0.018 + flap * 0.5, x + e * 0.082, y + flap, 0.007, 0.001, c, c);
            }
        }
        b.dust(100, 20, 0.35, 0.75, -0.5, 0.45, 0.018, 0.95, 0xFFFFFF, 0xFFE9A0, 0xFFC85A);
    }

    // ---------------------------------------------------------------------------------------------------------------- weather

    /** Current that runs round the head, crawls over it and leaps off, a new way every blink. */
    private static void liveWire(Brush b, Sway s, double yaw) {
        b.glow(0.0, MID + 0.05, 0.0, 0.85, 0x2FA8FF, 0.2);
        int beat = (int) Math.floor(b.t * 11.0);
        double age = b.t * 11.0 - beat;
        double wild = 1.0 + 0.8 * s.pace + 1.2 * s.jolt;
        int n = 9;
        double[][] knots = new double[n][3];
        for (int k = 0; k < n; k++) {
            double p = 2 * Math.PI * k / n + b.t * 1.1;
            knots[k][0] = Math.cos(p) * 0.48;
            knots[k][2] = Math.sin(p) * 0.48;
            knots[k][1] = -0.13 + 0.12 * Math.sin(b.t * 2.3 + k * 1.4) + tip(s, knots[k][0], knots[k][2]);
        }
        for (int k = 0; k < n; k++) { // round it
            double[] p = knots[k];
            double[] q = knots[(k + 1) % n];
            bolt(b, p[0], p[1], p[2], q[0], q[1], q[2], 0.07 * wild, 0.036, beat * 17 + k, 0.95 - 0.3 * age);
            b.glow(p[0], p[1], p[2], 0.07 + 0.03 * b.rand(beat + k * 9), 0x8FEFFF, 0.8);
            b.glow(p[0], p[1], p[2], 0.024, 0xFFFFFF, 1.0);
        }
        int crawl = Math.max(2, (int) Math.round(6 * Math.sqrt(b.fine)));
        for (int k = 0; k < crawl; k++) { // over the head itself, from one side to another
            int key = (beat + k * 5) / 3 * 23 + k * 11;
            double p = 2 * Math.PI * b.rand(key);
            double q = p + 0.8 + 1.4 * b.rand(key + 1);
            double r = hug(p, yaw) + 0.025;
            double e = hug(q, yaw) + 0.025;
            double y0 = -0.42 + 0.44 * b.rand(key + 2);
            double y1 = -0.42 + 0.46 * b.rand(key + 3);
            double m = (p + q) / 2;
            double g = hug(m, yaw) + 0.05;
            double ym = (y0 + y1) / 2 + 0.05;
            bolt(b, Math.cos(p) * r, y0, Math.sin(p) * r, Math.cos(m) * g, ym, Math.sin(m) * g, 0.045 * wild, 0.024, key * 13 + beat, 0.95 - 0.35 * age);
            bolt(b, Math.cos(m) * g, ym, Math.sin(m) * g, Math.cos(q) * e, y1, Math.sin(q) * e, 0.045 * wild, 0.022, key * 19 + beat, 0.9 - 0.35 * age);
        }
        int leaps = Math.max(2, (int) Math.round((5 + 2 * s.pace + 3 * s.jolt) * Math.sqrt(b.fine)));
        for (int k = 0; k < leaps; k++) { // off the crown and off the ring
            int key = (beat + k * 3) / 2 * 31 + k * 7;
            double[] p = knots[(int) (b.rand(key) * n) % n];
            boolean crown = k % 2 == 0;
            double turn = 2 * Math.PI * b.rand(key + 2);
            double r = 0.2 + 0.35 * b.rand(key + 1);
            double ax = crown ? Math.cos(turn + 0.6) * 0.18 : p[0];
            double ay = crown ? 0.0 : p[1];
            double az = crown ? Math.sin(turn + 0.6) * 0.18 : p[2];
            double bx = crown ? Math.cos(turn) * r : p[0] * 1.5;
            double by = crown ? 0.25 + 0.25 * b.rand(key + 3) : p[1] + 0.5 * (b.rand(key + 3) - 0.4);
            double bz = crown ? Math.sin(turn) * r : p[2] * 1.5;
            bolt(b, ax, ay, az, bx, by, bz, 0.085 * wild, 0.036, key * 13 + beat, 0.95 - 0.4 * age);
            bolt(b, (ax + bx) / 2, (ay + by) / 2, (az + bz) / 2, bx + 0.16 * (b.rand(key + 4) - 0.5) * 2, by + 0.1, bz + 0.16 * (b.rand(key + 5) - 0.5) * 2, 0.05 * wild, 0.02, key * 29 + beat, 0.7 - 0.4 * age);
        }
        for (int k = 0; k < b.count(22); k++) {
            double u = b.life(500 + k, 0.55);
            double p = 2 * Math.PI * b.own(1);
            double go = 0.46 + 0.25 * u;
            double up = -0.15 + 0.35 * b.own(2) * u - 0.5 * u * u;
            b.dash(Math.cos(p) * go, up, Math.sin(p) * go, Math.cos(p), b.own(2) * 1.2 - 1.8 * u, Math.sin(p), 0.06, 0.008, k % 2 == 0 ? 0xFFFFFF : 0x9FF0FF, 1.0 - u);
        }
    }

    /** One arc from a point to another: a wide soft light and a thin white heart along the same broken way. */
    private static void bolt(Brush b, double ax, double ay, double az, double bx, double by, double bz, double wild, double wide, int key, double a) {
        int n = b.fine > 0.5 ? 7 : 4;
        double[] way = new double[n * 3];
        double[] how = new double[n];
        for (int i = 0; i < n; i++) {
            double u = (double) i / (n - 1);
            double off = wild * Math.sin(Math.PI * u) * 1.6;
            way[i * 3] = ax + (bx - ax) * u + (b.rand(key + i * 3) - 0.5) * off;
            way[i * 3 + 1] = ay + (by - ay) * u + (b.rand(key + i * 3 + 1) - 0.5) * off;
            way[i * 3 + 2] = az + (bz - az) * u + (b.rand(key + i * 3 + 2) - 0.5) * off;
            how[i] = 1.0 - 0.45 * u;
        }
        b.ribbon(way, how, wide, 0x3FB8FF, 0x5A7AFF, 0.5 * a);
        b.ribbon(way, how, wide * 0.3, 0xFFFFFF, 0xDFFAFF, a);
    }

    /** A thundercloud pulled down over the brow like a hat: rain about the face, lightning round it, at once when its wearer lands. */
    private static void storm(Brush b, Sway s, double yaw) {
        double h = 0.09;
        double every = 2.9;
        double since = b.t % every;
        int which = (int) (b.t / every);
        double flash = Math.max(since < 0.42 ? (since < 0.09 ? 1.0 : since < 0.15 ? 0.25 : 1.0 - (since - 0.15) / 0.27) : 0.0, Math.min(1.0, s.jolt * 1.5));
        b.glow(0.0, h, 0.0, 0.85, flash > 0.05 ? 0xBFD8FF : 0x5A6A8A, 0.16 + 0.5 * flash);
        for (int k = 0; k < b.count(40); k++) { // the rain, all about the head
            double u = b.life(100 + k, 0.55);
            double p = 2 * Math.PI * b.own(1);
            double r = 0.32 + 0.2 * Math.sqrt(b.own(2));
            double y = h - 0.08 - 0.62 * u;
            b.dash(Math.cos(p) * r, y, Math.sin(p) * r, s.x * 0.8, -1.0, s.z * 0.8, 0.1, 0.0062, 0xA8D0FF, 0.85 * Brush.fade(u, 0.15, 0.2));
        }
        for (int k = 0; k < b.count(8); k++) { // drops that burst on the shoulders
            double u = b.life(200 + k, 0.45);
            double p = yaw + (k % 2 == 0 ? 0.0 : Math.PI) + 0.7 * (b.own(1) - 0.5);
            double r = 0.36 + 0.14 * b.own(2);
            for (int j = 0; j < 3; j++) {
                double q = 2 * Math.PI * b.own(3 + j);
                b.dash(Math.cos(p) * r + Math.cos(q) * 0.06 * u, -0.45 + 0.3 * u * (1.0 - u), Math.sin(p) * r + Math.sin(q) * 0.06 * u, Math.cos(q), 1.0 - 2.0 * u, Math.sin(q), 0.028, 0.006, 0xE8F6FF, 1.0 - u);
            }
        }
        for (int i = 0; i < 24; i++) { // its brim, its body, its towers: each a dark belly and a lit shoulder
            int row = i < 11 ? 0 : i < 19 ? 1 : 2;
            int at = row == 0 ? i : row == 1 ? i - 11 : i - 19;
            int of = row == 0 ? 11 : row == 1 ? 8 : 5;
            double p = 2 * Math.PI * (at + 0.35 * b.rand(i)) / of + b.t * 0.09 * (row == 1 ? -1.0 : 1.0);
            double r = (row == 0 ? 0.41 : row == 1 ? 0.25 : 0.1) + 0.03 * (b.rand(i + 30) - 0.5);
            double size = (row == 0 ? 0.165 : row == 1 ? 0.185 : 0.17) * (0.85 + 0.3 * b.rand(i + 60)) * (1.0 + 0.05 * Math.sin(b.t * 1.1 + i * 1.9));
            double y = h + (row == 0 ? -0.03 : row == 1 ? 0.09 : 0.21) + 0.03 * (b.rand(i + 90) - 0.5);
            double x = Math.cos(p) * r;
            double z = Math.sin(p) * r;
            int dark = FireMesh.mix(0x2C3448, 0xB8CCF4, flash * 0.75);
            int pale = FireMesh.mix(row == 0 ? 0x5A6680 : row == 1 ? 0x76829C : 0x9AA6C0, 0xFFFFFF, flash * 0.85);
            b.puff(x, y - 0.035, z, size * 1.2, dark, 0.9);
            b.puff(x * 0.97, y + 0.03, z * 0.97, size * 0.88, pale, 0.85);
        }
        if (flash > 0.08) {
            int key = which * 71 + (int) (since * 24.0);
            for (int k = 0; k < 3; k++) {
                double p = 2 * Math.PI * b.rand(which * 5 + k * 3);
                double r = 0.42 + 0.1 * b.rand(which * 5 + k * 3 + 1);
                double low = -0.38 - 0.12 * b.rand(which * 5 + k * 3 + 2);
                bolt(b, Math.cos(p) * 0.38, h - 0.06, Math.sin(p) * 0.38, Math.cos(p + 0.25) * r, low, Math.sin(p + 0.25) * r, 0.13, 0.05, key + k * 40, flash);
                bolt(b, Math.cos(p + 0.12) * 0.42, (h + low) / 2, Math.sin(p + 0.12) * 0.42, Math.cos(p + 0.6) * 0.55, low + 0.08, Math.sin(p + 0.6) * 0.55, 0.08, 0.024, key + k * 40 + 20, flash * 0.8);
                b.glow(Math.cos(p + 0.25) * r, low, Math.sin(p + 0.25) * r, 0.12 * flash, 0xE8F4FF, flash);
            }
        }
    }

    /** A crown of ice grown round the brow, frost on it, breath that sinks from it and snow falling about the face. */
    private static void coldSnap(Brush b, Sway s, double yaw) {
        b.glow(0.0, -0.08, 0.0, 0.8, 0x7FD0FF, 0.24);
        for (int k = 0; k < b.count(18); k++) { // cold breath, sinking
            double u = b.life(k, 2.4);
            double p = 2 * Math.PI * b.own(1);
            double r = 0.38 + 0.18 * u;
            b.puff(Math.cos(p) * r, -0.06 - 0.45 * u, Math.sin(p) * r, 0.1 + 0.06 * u, 0xDFF6FF, 0.3 * Brush.fade(u, 0.25, 0.5));
        }
        for (int row = 0; row < 2; row++) {
            int n = row == 0 ? 16 : 12;
            for (int k = 0; k < n; k++) { // on the head: the inner row stands, the outer leans away
                double p = yaw + 2 * Math.PI * (k + 0.5 * row) / n;
                boolean tall = k % 4 == 0;
                double r = hug(p, yaw) * (row == 0 ? 1.0 : 1.06) + 0.02;
                double lean = (row == 0 ? 0.24 : 0.6) + 0.04 * Math.sin(b.t * 0.9 + k);
                double l = Math.sqrt(1.0 + lean * lean);
                double c = Math.cos(p);
                double z = Math.sin(p);
                double size = (row == 0 ? tall ? 0.34 : 0.15 + 0.07 * b.rand(k) : 0.1 + 0.05 * b.rand(k + 40)) * (1.0 + 0.08 * s.jolt);
                double y = -0.08 + 0.02 * (b.rand(k + 70) - 0.5) - 0.05 * row;
                b.stone(c * r, y, z * r, c * lean / l, 1.0 / l, z * lean / l, tall && row == 0 ? 0.05 : 0.034, size, 0.06, 0xF4FDFF, row == 0 ? 0x58B0E6 : 0x3F92D8, 0.94);
                if (tall && row == 0) {
                    double glint = Math.max(0.0, Math.sin(b.t * 1.7 + k * 1.3));
                    b.star(c * (r + 0.08), y + 0.31, z * (r + 0.08), 0.15 * glint, 0.4, 0xDFF6FF, glint);
                }
            }
        }
        for (int k = 0; k < 9; k++) { // crystals of snow that turn over as they fall
            double u = b.life(100 + k, 3.8);
            double p = 2 * Math.PI * b.own(1) + 1.1 * u;
            double r = 0.4 + 0.25 * b.own(2);
            b.face(Math.cos(p) * r, 0.45 - 1.0 * u, Math.sin(p) * r);
            flake(b, 0.05 + 0.03 * b.own(3), b.t * 0.9 + k, Brush.fade(u, 0.15, 0.2));
        }
        for (int k = 0; k < b.count(34); k++) {
            double u = b.life(200 + k, 2.4);
            double p = 2 * Math.PI * b.own(1) + 0.7 * Math.sin(b.t * 0.8 + k);
            double r = 0.34 + 0.36 * Math.sqrt(b.own(2));
            b.puff(Math.cos(p) * r, 0.45 - 1.0 * u, Math.sin(p) * r, 0.012 + 0.008 * b.own(3), 0xFFFFFF, Brush.fade(u, 0.15, 0.2));
        }
        b.dust(300, 14, 0.32, 0.5, -0.1, 0.35, 0.014, 1.0, 0xFFFFFF, 0xBFF0FF);
    }

    private static void flake(Brush b, double r, double turn, double a) {
        int c = b.argb(a, 0xFFFFFF);
        int e = b.argb(a, 0xAFE4FF);
        for (int k = 0; k < 6; k++) {
            double p = turn + k * Math.PI / 3;
            double x = Math.cos(p);
            double y = Math.sin(p);
            b.bar(0.0, 0.0, x * r, y * r, r * 0.07, r * 0.04, c, e);
            for (int side = -1; side <= 1; side += 2) {
                double q = p + side * 0.9;
                b.bar(x * r * 0.55, y * r * 0.55, x * r * 0.55 + Math.cos(q) * r * 0.32, y * r * 0.55 + Math.sin(q) * r * 0.32, r * 0.055, r * 0.02, c, e);
            }
        }
    }

    // ---------------------------------------------------------------------------------------------------------------- life

    /** Hearts that go round a head turned by love, rise from it and burst; two over the crown that cannot let go of each other. */
    private static void hearts(Brush b, Sway s) {
        double beat = Math.pow(Math.max(0.0, Math.sin(b.t * 5.2)), 6.0) + 0.6 * Math.pow(Math.max(0.0, Math.sin(b.t * 5.2 + 0.9)), 6.0);
        b.glow(0.0, -0.1, 0.0, 0.8 + 0.08 * beat, 0xFF4A8A, 0.2 + 0.08 * beat);
        double wave = b.t % 1.2 / 1.2;
        b.lay(0.0, -0.18, 0.0, 0.0, 0.0);
        b.ring(0.0, 0.0, 0.4 + 0.3 * wave, 0.44 + 0.31 * wave, 0xFF9AC0, 0.0, 0.6 * (1.0 - wave));
        int[] rgb = {0xFF2F62, 0xFF6FA8, 0xFF4A7E, 0xFFA0C4, 0xFF2F62, 0xFF7FB2, 0xFF4A7E};
        for (int k = 0; k < 7; k++) { // round the head, large before and after small
            double p = b.t * 1.25 + 2 * Math.PI * k / 7;
            double r = 0.53 + 0.02 * Math.sin(b.t * 2.0 + k);
            double x = Math.cos(p) * r;
            double z = Math.sin(p) * r;
            double y = -0.16 + 0.07 * Math.sin(b.t * 2.1 + k * 1.8) + tip(s, x, z);
            double size = (k % 2 == 0 ? 0.095 : 0.065) * (1.0 + 0.16 * beat);
            b.glow(x, y, z, size * 1.9, rgb[k], 0.4);
            b.face(x, y, z);
            heart(b, 0.0, 0.0, size, 0.25 * Math.sin(b.t * 1.9 + k * 2.2), rgb[k], 1.0);
            for (int i = 1; i <= b.count(4); i++) { // a trail of its own light
                double q = p - 0.16 - 0.13 * i;
                b.puff(Math.cos(q) * r, y + 0.015 * Math.sin(i * 2.0 + b.t * 4.0), Math.sin(q) * r, 0.022 - 0.003 * i, 0xFFD0E0, 0.9 - 0.18 * i);
            }
        }
        for (int k = 0; k < 2; k++) {
            double p = b.t * 1.7 + k * Math.PI;
            double x = Math.cos(p) * 0.11;
            double z = Math.sin(p) * 0.11;
            double y = 0.22 + 0.025 * Math.sin(b.t * 2.0 + k);
            b.glow(x, y, z, 0.2, 0xFF3A7A, 0.4);
            b.face(x, y, z);
            heart(b, 0.0, 0.0, 0.1 + 0.018 * beat, (k == 0 ? 0.2 : -0.2) + 0.1 * Math.sin(b.t * 1.7), k == 0 ? 0xFF2F62 : 0xFF6FA8, 1.0);
        }
        for (int k = 0; k < b.count(11); k++) {
            double u = b.life(100 + k, 2.4);
            double p = 2 * Math.PI * b.own(1);
            double r = 0.38 + 0.2 * b.own(2);
            double x = Math.cos(p) * r + 0.05 * Math.sin(b.t * 2.4 + k * 1.7);
            double y = -0.42 + 1.0 * u;
            double z = Math.sin(p) * r;
            double big = 0.03 + 0.035 * b.own(3);
            int c = Brush.ramp(b.own(4), 0xFF2F62, 0xFF6FA8, 0xFFB0CC);
            if (u < 0.86) {
                b.face(x, y, z);
                heart(b, 0.0, 0.0, big * Math.min(1.0, u * 6.0), 0.35 * Math.sin(b.t * 1.9 + k * 2.2), c, 1.0);
            } else {
                double v = (u - 0.86) / 0.14;
                for (int j = 0; j < 5; j++) {
                    double q = 2 * Math.PI * j / 5 + k;
                    b.face(x, y, z);
                    b.haze(Math.cos(q) * 0.09 * v, Math.sin(q) * 0.09 * v, 0.02 * (1.0 - 0.6 * v), c, 1.0 - v);
                }
                b.star(x, y, z, 0.1 * (1.0 - v), 0.4, 0xFFE0EC, 1.0 - v);
            }
        }
        b.dust(300, 16, 0.35, 0.6, -0.45, 0.35, 0.015, 0.95, 0xFFFFFF, 0xFFC0D8);
    }

    private static final double[] HEART = heartOutline();

    private static double[] heartOutline() {
        int n = 20;
        double[] out = new double[n * 2];
        for (int i = 0; i < n; i++) {
            double p = 2 * Math.PI * i / n;
            out[i * 2] = Math.pow(Math.sin(p), 3.0);
            out[i * 2 + 1] = (13 * Math.cos(p) - 5 * Math.cos(2 * p) - 2 * Math.cos(3 * p) - Math.cos(4 * p)) / 16.0 + 0.12;
        }
        return out;
    }

    /** A heart in the plane chosen, lit from above, a gleam on its shoulder. */
    private static void heart(Brush b, double u, double v, double r, double turn, int rgb, double a) {
        double c = Math.cos(turn);
        double s = Math.sin(turn);
        int n = HEART.length / 2;
        int step = b.fine > 0.5 ? 1 : 2;
        int mid = b.argb(a, FireMesh.mix(rgb, 0xFFFFFF, 0.28));
        for (int i = 0; i < n; i += 2 * step) {
            int[] at = {i, (i + step) % n, (i + 2 * step) % n};
            double[] x = new double[3];
            double[] y = new double[3];
            int[] rim = new int[3];
            for (int k = 0; k < 3; k++) {
                double hx = HEART[at[k] * 2] * r;
                double hy = HEART[at[k] * 2 + 1] * r;
                x[k] = u + hx * c - hy * s;
                y[k] = v + hx * s + hy * c;
                rim[k] = b.argb(a, FireMesh.mix(rgb, HEART[at[k] * 2 + 1] > 0 ? 0xFF90B0 : 0x80002A, HEART[at[k] * 2 + 1] > 0 ? 0.25 : 0.4));
            }
            b.flat(u, v, mid, x[0], y[0], rim[0], x[1], y[1], rim[1], x[2], y[2], rim[2]);
        }
        if (r > 0.045) {
            double gx = -0.42 * r;
            double gy = 0.42 * r;
            b.disc(u + gx * c - gy * s, v + gx * s + gy * c, r * 0.17, 0.75, 0xFFFFFF, 0xFFFFFF, 0.9 * a, 0.15 * a);
        }
    }

    private static final int[] FILM = {0x8FF0FF, 0xB8A8FF, 0xFFA8E0, 0xFFE0A0, 0xA8FFC8, 0x8FF0FF};

    /** The head in a great bubble, water to the chin and weed in it, two fish on their round; small ones climb out and burst. */
    private static void bubbles(Brush b, Sway s) {
        double y = -0.19;
        double big = 0.56 * (1.0 + 0.012 * Math.sin(b.t * 2.0) + 0.03 * s.jolt);
        b.glow(0.0, y, 0.0, 0.85, 0x4FC0F0, 0.14);
        double level = -0.47 + 0.012 * Math.sin(b.t * 1.1);
        double wide = Math.sqrt(Math.max(0.01, big * big - (level - y) * (level - y)));
        int n = Math.max(12, (int) Math.round(28 * b.fine));
        for (int i = 0; i < n; i++) { // the water: its top, slopping as they go, and its side
            double p = 2 * Math.PI * i / n;
            double q = 2 * Math.PI * (i + 1) / n;
            double px = Math.cos(p) * wide;
            double pz = Math.sin(p) * wide;
            double qx = Math.cos(q) * wide;
            double qz = Math.sin(q) * wide;
            double hp = level - tip(s, px, pz) * 0.8 + 0.012 * Math.sin(p * 3.0 + b.t * 3.0);
            double hq = level - tip(s, qx, qz) * 0.8 + 0.012 * Math.sin(q * 3.0 + b.t * 3.0);
            int edge = b.argb(0.75, 0xE8FCFF);
            int mid = b.argb(0.32, 0x8FE0FF);
            b.quad(px, hp, pz, edge, qx, hq, qz, edge, qx * 0.55, (hq + level) / 2, qz * 0.55, mid, px * 0.55, (hp + level) / 2, pz * 0.55, mid);
            double low = y - big * 0.9;
            int deep = b.argb(0.4, 0x2F8AE0);
            b.quad(px, hp, pz, b.argb(0.5, 0x8FE0FF), qx, hq, qz, b.argb(0.5, 0x8FE0FF), qx * 0.5, low, qz * 0.5, deep, px * 0.5, low, pz * 0.5, deep);
        }
        for (int k = 0; k < 7; k++) {
            double p = 2 * Math.PI * k / 7 + 0.3;
            double r = 0.4 + 0.05 * b.rand(k);
            b.lick(Math.cos(p) * r, -0.56, Math.sin(p) * r, 0.03 * Math.sin(b.t * 1.4 + k), 0.2 + 0.1 * b.rand(k + 9), 0.03 * Math.cos(b.t * 1.2 + k), 0.022, 0x1F7A4A, 0x9FE87A, 0.95, b.t * 1.6 + k * 2.0);
        }
        for (int k = 0; k < 2; k++) {
            double swim = b.t * (k == 0 ? 1.1 : -0.85) + k * 2.0;
            double r = 0.43;
            double way = k == 0 ? 1.0 : -1.0;
            fish(b, Math.cos(swim) * r, -0.2 + 0.1 * Math.sin(b.t * 0.9 + k * 2.5), Math.sin(swim) * r, -Math.sin(swim) * way, Math.cos(swim) * way, k == 0 ? 0.085 : 0.062, k);
        }
        bubble(b, 0.0, y, 0.0, big, b.t, 0);
        for (int k = 0; k < b.count(12); k++) {
            double u = b.life(100 + k, 2.7);
            double p = 2 * Math.PI * b.own(1);
            boolean in = k % 3 != 0; // within the bowl, or off its crown
            double r = in ? 0.36 + 0.1 * b.own(2) : 0.2 * b.own(2);
            double size = in ? 0.014 + 0.018 * b.own(3) : 0.03 + 0.045 * b.own(3);
            double x = Math.cos(p) * r + 0.02 * Math.sin(b.t * 2.0 + k * 1.9);
            double h = in ? -0.5 + 0.55 * u : 0.34 + 0.45 * u;
            double z = Math.sin(p) * r + 0.02 * Math.cos(b.t * 1.7 + k * 1.3);
            if (u < 0.9) {
                bubble(b, x, h, z, size * Math.min(1.0, u * 7.0), b.t + k * 1.7, k + 1);
            } else {
                double v = (u - 0.9) / 0.1;
                b.face(x, h, z);
                b.ring(0.0, 0.0, size * (1.0 + v), size * (1.1 + v * 1.3), 0xE8FCFF, 0.0, 0.9 * (1.0 - v));
                for (int j = 0; j < 6; j++) {
                    double q = 2 * Math.PI * j / 6 + k;
                    b.haze(Math.cos(q) * size * (1.0 + 1.6 * v), Math.sin(q) * size * (1.0 + 1.6 * v) - 0.03 * v, 0.011, 0xDFF8FF, 1.0 - v);
                }
            }
        }
        b.dust(400, 14, 0.34, 0.6, -0.5, 0.4, 0.011, 0.9, 0xFFFFFF, 0xBFF4FF);
    }

    /** A bubble: clear, its film changing colour round the rim, a window of light above and one below. */
    private static void bubble(Brush b, double x, double y, double z, double r, double t, int k) {
        if (r < 0.004) {
            return;
        }
        boolean large = r > 0.3;
        b.face(x, y, z, large ? 0.45 : r);
        b.haze(0.0, 0.0, r, 0xBFEFFF, large ? 0.06 : 0.1);
        int n = large ? Math.max(16, (int) Math.round(48 * b.fine)) : b.fine > 0.5 ? 14 : 8;
        double wob = (large ? 0.012 : 0.04) * Math.sin(t * 3.0 + k);
        for (int i = 0; i < n; i++) {
            double p = 2 * Math.PI * i / n;
            double q = 2 * Math.PI * (i + 1) / n;
            double r0 = r * (1.0 + wob * Math.cos(2 * p));
            double r1 = r * (1.0 + wob * Math.cos(2 * q));
            int c0 = Brush.ramp((p / (2 * Math.PI) + t * 0.13 + k * 0.17) % 1.0, FILM);
            int c1 = Brush.ramp((q / (2 * Math.PI) + t * 0.13 + k * 0.17) % 1.0, FILM);
            double a = 0.75 + 0.25 * Math.sin(p * 2.0 + t);
            double w = large ? 0.86 : 0.66;
            b.flat(Math.cos(p) * r0 * w, Math.sin(p) * r0 * w, b.argb(0.0, c0), Math.cos(p) * r0, Math.sin(p) * r0, b.argb(a, c0), Math.cos(q) * r1, Math.sin(q) * r1, b.argb(a, c1), Math.cos(q) * r1 * w,
                Math.sin(q) * r1 * w, b.argb(0.0, c1));
        }
        b.crescent(0.0, 0.0, r * (large ? 0.9 : 0.82), 1.9, 0.9, r * (large ? 0.08 : 0.16), 0xFFFFFF, 0xFFFFFF, 0.1, 0.95);
        b.disc(-r * 0.62, r * 0.42, r * (large ? 0.045 : 0.09), 1.0, 0xFFFFFF, 0xFFFFFF, 0.95, 0.4);
        b.crescent(0.0, 0.0, r * (large ? 0.92 : 0.84), 5.2, 0.8, r * (large ? 0.05 : 0.08), 0xFFFFFF, 0xDFF8FF, 0.0, 0.6);
    }

    /** A small bright fish that swims along ({@code dx}, {@code dz}) (unit), {@code l} half its length: two flat sides, fins and a tail that beats. */
    private static void fish(Brush b, double x, double y, double z, double dx, double dz, double l, int kind) {
        double beat = Math.sin(b.t * 11.0) * 0.35;
        int top = b.argb(1.0, kind == 0 ? 0xFF6A1E : 0x2F6AE8);
        int side = b.argb(1.0, kind == 0 ? 0xFFA63A : 0x5AB0FF);
        int belly = b.argb(1.0, kind == 0 ? 0xFFF0D0 : 0xFFF07A);
        int white = b.argb(1.0, 0xFFFFFF);
        double[] at = {-1.0, -0.55, 0.0, 0.55, 1.0};
        double[] tall = {0.12, 0.38, 0.55, 0.42, 0.1};
        for (int i = 0; i < 4; i++) {
            double b0 = at[i] < 0 ? beat * at[i] * at[i] * 0.5 : 0.0;
            double b1 = at[i + 1] < 0 ? beat * at[i + 1] * at[i + 1] * 0.5 : 0.0;
            double x0 = x + (dx * at[i] - dz * b0) * l;
            double z0 = z + (dz * at[i] + dx * b0) * l;
            double x1 = x + (dx * at[i + 1] - dz * b1) * l;
            double z1 = z + (dz * at[i + 1] + dx * b1) * l;
            int mid = i == 1 || i == 3 ? white : side;
            b.quad(x0, y, z0, mid, x0, y + tall[i] * l, z0, top, x1, y + tall[i + 1] * l, z1, top, x1, y, z1, mid);
            b.quad(x0, y, z0, mid, x0, y - tall[i] * l, z0, belly, x1, y - tall[i + 1] * l, z1, belly, x1, y, z1, mid);
        }
        double tx = x + (-dx - dz * -beat * 0.5) * l;
        double tz = z + (-dz + dx * -beat * 0.5) * l;
        double ex = tx + (-dx * 0.7 + dz * beat * 1.4) * l;
        double ez = tz + (-dz * 0.7 - dx * beat * 1.4) * l;
        b.quad(tx, y, tz, side, ex, y + 0.6 * l, ez, top, tx - dx * 0.25 * l, y, tz - dz * 0.25 * l, side, ex, y - 0.6 * l, ez, top);
        b.quad(x - dx * 0.3 * l, y + 0.45 * l, z - dz * 0.3 * l, top, x - dx * 0.35 * l, y + 0.95 * l, z - dz * 0.35 * l, side, x + dx * 0.2 * l, y + 0.7 * l, z + dz * 0.2 * l, side, x + dx * 0.4 * l, y + 0.48 * l,
            z + dz * 0.4 * l, top);
        b.face(x + dx * 0.62 * l, y + 0.1 * l, z + dz * 0.62 * l, 0.012);
        b.disc(0.0, 0.0, l * 0.15, 1.0, 0x000000, 0x101010, 1.0, 1.0);
        b.disc(-l * 0.04, l * 0.05, l * 0.055, 1.0, 0xFFFFFF, 0xFFFFFF, 1.0, 1.0);
    }

    /** Butterflies of light round the head, dust off their wings; one of them comes down to sit. */
    private static void glasswings(Brush b, Sway s, double yaw) {
        b.glow(0.0, -0.1, 0.0, 0.8, 0x3FD8C8, 0.13);
        int[][] wings = {{0x8FFFF0, 0x1F8AE0}, {0xFFC8F4, 0xB03AE0}, {0xFFF0A8, 0xF07A2A}, {0xC0FFB0, 0x1FA87A}, {0xC8DCFF, 0x4A5AF0}, {0xFFD0D8, 0xE03A7A}};
        double calm = 1.0 - Math.min(1.0, s.pace * 1.4 + s.jolt);
        for (int k = 0; k < 6; k++) {
            double p = b.t * (0.55 + 0.13 * (k % 3)) * (k % 2 == 0 ? 1.0 : -1.0) + k * 1.05;
            double r = 0.53 + 0.07 * Math.sin(b.t * 0.8 + k * 1.7);
            double x = Math.cos(p) * r + 0.03 * Math.sin(b.t * 3.1 + k);
            double y = flight(b.t, k) + 0.03 * Math.sin(b.t * 5.0 + k);
            double z = Math.sin(p) * r;
            double way = p + (k % 2 == 0 ? Math.PI / 2 : -Math.PI / 2);
            double open = 0.2 + 1.1 * Math.abs(Math.sin(b.t * 8.5 + k * 1.3));
            double big = 0.125 + 0.02 * (k % 3);
            if (k == 0) { // it sits on the crown, its wings slow, and is off again as its host runs
                double cycle = b.t * 0.13 % 1.0;
                double sit = smooth(Math.min(cycle, 0.75 - cycle) / 0.1) * calm;
                x *= 1.0 - sit;
                z *= 1.0 - sit;
                y += (0.035 - y) * sit;
                way += (Math.PI / 2 + yaw - way) * sit;
                open += (0.75 + 0.45 * Math.sin(b.t * 1.9) - open) * sit;
                big = 0.16;
            }
            b.glow(x, y + 0.02, z, 0.17, wings[k][1], 0.35);
            butterfly(b, x, y, z, Math.cos(way), Math.sin(way), open, big, wings[k][0], wings[k][1]);
        }
        for (int k = 0; k < b.count(40); k++) { // the dust off their wings
            double u = b.life(100 + k, 1.6);
            int of = 1 + k % 5;
            double at = b.t - u * 1.6;
            double p = at * (0.55 + 0.13 * (of % 3)) * (of % 2 == 0 ? 1.0 : -1.0) + of * 1.05;
            double r = 0.53 + 0.07 * Math.sin(at * 0.8 + of * 1.7);
            double y = flight(at, of) - 0.16 * u * u + 0.04 * (b.own(1) - 0.5);
            double beat = 0.6 + 0.4 * Math.sin(b.t * 9.0 + k * 2.0);
            b.puff(Math.cos(p) * r + 0.05 * (b.own(2) - 0.5), y, Math.sin(p) * r + 0.05 * (b.own(3) - 0.5), 0.016 * (1.0 - 0.5 * u), FireMesh.mix(wings[of][0], 0xFFFFFF, 0.4), (1.0 - u) * beat);
        }
    }

    /** How high the {@code k}th butterfly flies. */
    private static double flight(double t, int k) {
        return -0.08 + 0.05 * (k % 3) + 0.2 * Math.sin(t * 0.65 + k * 2.2);
    }

    private static double smooth(double u) {
        double k = Math.max(0.0, Math.min(1.0, u));
        return k * k * (3.0 - 2.0 * k);
    }

    /** One that flies along ({@code dx}, {@code dz}) (unit), its wings raised {@code open} (radians) from level: four wings, veins, spots, a body. */
    private static void butterfly(Brush b, double x, double y, double z, double dx, double dz, double open, double r, int light, int deep) {
        int root = b.argb(0.95, FireMesh.mix(light, 0xFFFFFF, 0.5));
        int mid = b.argb(0.85, light);
        int rim = b.argb(0.95, deep);
        int dark = b.argb(0.95, FireMesh.mix(deep, 0x08061A, 0.6));
        double[][] fore = {{0.1, 0.0}, {0.75, 0.35}, {0.85, 0.95}, {0.35, 1.0}, {0.0, 0.55}};
        double[][] hind = {{-0.05, 0.0}, {0.0, 0.6}, {-0.35, 0.85}, {-0.75, 0.6}, {-0.55, 0.15}};
        for (int side = -1; side <= 1; side += 2) {
            double c = Math.cos(open);
            double n = Math.sin(open);
            for (double[][] w : new double[][][] {fore, hind}) {
                double[][] at = new double[5][];
                for (int i = 0; i < 5; i++) {
                    double along = w[i][0] * r;
                    double out = w[i][1] * r;
                    at[i] = new double[] {x + dx * along - dz * side * out * c, y + out * n, z + dz * along + dx * side * out * c};
                }
                b.quad(at[0][0], at[0][1], at[0][2], root, at[1][0], at[1][1], at[1][2], mid, at[2][0], at[2][1], at[2][2], rim, at[3][0], at[3][1], at[3][2], rim);
                b.quad(at[0][0], at[0][1], at[0][2], root, at[3][0], at[3][1], at[3][2], rim, at[4][0], at[4][1], at[4][2], mid, at[0][0], at[0][1], at[0][2], root);
                if (b.fine > 0.5) { // a dark hem along the wing's edge and a bright spot in it
                    for (int i = 1; i < 3; i++) {
                        double[] p = at[i];
                        double[] q = at[i + 1];
                        double k = 0.84;
                        b.quad(p[0], p[1], p[2], dark, q[0], q[1], q[2], dark, at[0][0] + (q[0] - at[0][0]) * k, at[0][1] + (q[1] - at[0][1]) * k, at[0][2] + (q[2] - at[0][2]) * k, rim,
                            at[0][0] + (p[0] - at[0][0]) * k, at[0][1] + (p[1] - at[0][1]) * k, at[0][2] + (p[2] - at[0][2]) * k, rim);
                    }
                    double[] q = at[2];
                    double k = 0.68;
                    b.puff(at[0][0] + (q[0] - at[0][0]) * k, at[0][1] + (q[1] - at[0][1]) * k, at[0][2] + (q[2] - at[0][2]) * k, r * 0.13, 0xFFFFFF, 1.0);
                }
            }
        }
        b.streak(x, y, z, dx, 0.0, dz, r * 1.1, r * 0.07, 0x2A1A3A, 1.0);
        for (int side = -1; side <= 1; side += 2) {
            b.dash(x + dx * r * 0.6 - dz * side * r * 0.1, y + r * 0.18, z + dz * r * 0.6 + dx * side * r * 0.1, dx - dz * side * 0.4, 0.8, dz + dx * side * 0.4, r * 0.45, r * 0.02, 0x3A2A4A, 0.95);
        }
    }

    // ---------------------------------------------------------------------------------------------------------------- the sea

    /** A ghost's skull over its bones that chatters away, green fire in its eyes. */
    private static void skull(Brush b, Sway s) {
        double y = 0.27 + 0.03 * Math.sin(b.t * 1.5);
        double tilt = 0.1 * Math.sin(b.t * 0.9);
        b.glow(0.0, MID, 0.0, 0.8, 0x2FD078, 0.16);
        b.blaze(new Brush.Blaze(-0.58, 1.35, 0.52, 0.65, 0.6, 0.0, 0x064A38, 0x128A5A, 0x2FD078, 0x9FFFC8, 0xF0FFF6), -0.42, 0.0, 0.75);
        b.glow(0.0, y, 0.0, 0.5, 0x3FF08A, 0.3);
        double talk = Math.max(0.0, Math.sin(b.t * 9.0)) * (Math.sin(b.t * 0.8) > -0.1 ? 1.0 : 0.0);
        double jaw = 0.012 + 0.035 * Math.max(talk, Math.max(s.pace * Math.abs(Math.sin(b.t * 15.0)), s.jolt * 1.5));
        b.face(0.0, y, 0.0);
        for (int k = -1; k <= 1; k += 2) { // the bones behind it
            double c = Math.cos(k * 0.62 + tilt * 0.5);
            double n = Math.sin(k * 0.62 + tilt * 0.5);
            int lit = b.argb(0.95, 0xEAFFF2);
            int low = b.argb(0.95, 0x7FC8A0);
            b.bar(-c * 0.24, -n * 0.24 - 0.02, c * 0.24, n * 0.24 - 0.02, 0.018, 0.018, lit, low);
            for (int e = -1; e <= 1; e += 2) {
                for (int g = -1; g <= 1; g += 2) {
                    b.disc(e * c * 0.25 - n * g * 0.021, e * n * 0.25 + c * g * 0.021 - 0.02, 0.026, 1.0, 0xF6FFFA, 0x9FDCB8, 0.97, 0.97);
                }
            }
        }
        double c = Math.cos(tilt);
        double n = Math.sin(tilt);
        b.face(0.0, y - jaw * 0.6, 0.0, 0.01);
        double[] chin = {0, -.1, -.07, -.075, -.075, -.115, -.045, -.15, 0, -.158, .045, -.15, .075, -.115, .07, -.075, .035, -.07, 0, -.068, -.035, -.07};
        shape(b, chin, c, n, 0xDFF8E8, 0x8FCCA8);
        for (int k = -2; k <= 2; k++) {
            tooth(b, k * 0.022, -0.078, 0.009, 0.018, c, n);
        }
        b.face(0.0, y, 0.0, 0.02);
        double[] head = {0, .04, -.062, -.07, -.075, -.03, -.118, .0, -.13, .065, -.112, .13, -.065, .17, 0, .182, .065, .17, .112, .13, .13, .065, .118, .0, .075, -.03, .062, -.07, .03, -.078, -.03, -.078};
        shape(b, head, c, n, 0xFFFFFF, 0xA8DCC0);
        for (int k = -2; k <= 2; k++) {
            tooth(b, k * 0.023, -0.066, 0.0095, -0.022, c, n);
        }
        b.face(0.0, y, 0.0, 0.03);
        double blink = b.t % 4.1 < 0.14 ? 0.2 : 1.0;
        for (int e = -1; e <= 1; e += 2) {
            double u = e * 0.054;
            double v = 0.035;
            b.disc(u * c - v * n, u * n + v * c, 0.04, 1.0, 0x02140C, 0x0A2A1C, 1.0, 1.0);
            double lu = u + 0.01 * Math.sin(b.t * 0.7);
            b.light(lu * c - v * n, lu * n + v * c, 0.042 * blink, 0x3FFF8A, 0.95);
            b.disc(lu * c - v * n, lu * n + v * c, 0.013, blink, 0xFFFFFF, 0xBFFFD8, 1.0, 1.0);
            b.tongue((u + e * 0.012) * c - (v + 0.012) * n, (u + e * 0.012) * n + (v + 0.012) * c, e * 0.05, 0.085 + 0.02 * Math.sin(b.t * 8.0 + e), 0.017, 0xBFFFD8, 0x1FC868, 0.9, b.t * 8.0 + e);
        }
        int hole = b.argb(1.0, 0x062016);
        for (int e = -1; e <= 1; e += 2) {
            double[][] p = {{e * 0.002, 0.012}, {e * 0.018, -0.022}, {e * 0.006, -0.026}, {e * 0.002, -0.012}};
            double[] q = new double[8];
            for (int i = 0; i < 4; i++) {
                q[i * 2] = p[i][0] * c - p[i][1] * n;
                q[i * 2 + 1] = p[i][0] * n + p[i][1] * c;
            }
            b.flat(q[0], q[1], hole, q[2], q[3], hole, q[4], q[5], hole, q[6], q[7], hole);
        }
        double[][] crack = {{0.03, 0.178}, {0.044, 0.14}, {0.03, 0.12}, {0.05, 0.095}};
        for (int i = 0; i < 3; i++) {
            b.bar(crack[i][0] * c - crack[i][1] * n, crack[i][0] * n + crack[i][1] * c, crack[i + 1][0] * c - crack[i + 1][1] * n, crack[i + 1][0] * n + crack[i + 1][1] * c, 0.004 - 0.001 * i, 0.003 - 0.001 * i,
                hole, hole);
        }
        b.dust(300, 12, 0.12, 0.42, 0.05, 0.75, 0.018, 0.9, 0xE8FFF2, 0x6FFFA8, 0x2FD0A0);
        smoke(b, 330, 5, 2.3, 0.5, 0.4, 0x2FB87A, 0.22);
    }

    private static void shape(Brush b, double[] uv, double c, double n, int mid, int rim) {
        double[] at = new double[uv.length];
        for (int i = 0; i < uv.length; i += 2) {
            at[i] = uv[i] * c - uv[i + 1] * n;
            at[i + 1] = uv[i] * n + uv[i + 1] * c;
        }
        b.fan(at, b.argb(0.98, mid), b.argb(0.98, rim));
    }

    private static void tooth(Brush b, double u, double v, double w, double tall, double c, double n) {
        int lit = b.argb(1.0, 0xFFFFFF);
        int low = b.argb(1.0, 0xC8E8D4);
        b.bar(u * c - v * n, u * n + v * c, u * c - (v + tall) * n, u * n + (v + tall) * c, w, w * 0.85, lit, low);
    }

    /** A whirlpool about the neck, its rim at the eyes, foam on its turns, a small ship that keeps going round the head. */
    private static void maelstrom(Brush b, Sway s) {
        double turn = b.t * 2.4;
        b.glow(0.0, -0.3, 0.0, 0.95, 0x1F7AE0, 0.2);
        int rows = b.fine > 0.5 ? 7 : 4;
        int n = Math.max(12, (int) Math.round(26 * b.fine));
        for (int j = 0; j < rows; j++) { // the water's wall
            double u0 = (double) j / rows;
            double u1 = (double) (j + 1) / rows;
            for (int i = 0; i < n; i++) {
                double p = 2 * Math.PI * i / n;
                double q = 2 * Math.PI * (i + 1) / n;
                b.quad(Math.cos(p) * wide(u0), deep(u0, p, b.t), Math.sin(p) * wide(u0), water(b, u0, p, turn), Math.cos(p) * wide(u1), deep(u1, p, b.t), Math.sin(p) * wide(u1), water(b, u1, p, turn),
                    Math.cos(q) * wide(u1), deep(u1, q, b.t), Math.sin(q) * wide(u1), water(b, u1, q, turn), Math.cos(q) * wide(u0), deep(u0, q, b.t), Math.sin(q) * wide(u0), water(b, u0, q, turn));
            }
        }
        for (int arm = 0; arm < 4; arm++) { // foam along its turns
            int m = b.fine > 0.5 ? 16 : 8;
            double[] way = new double[m * 3];
            double[] how = new double[m];
            for (int i = 0; i < m; i++) {
                double u = 1.0 - 0.94 * i / (m - 1);
                double p = turn + arm * Math.PI / 2 + (1.0 - u) * 5.0;
                way[i * 3] = Math.cos(p) * wide(u) * 0.99;
                way[i * 3 + 1] = deep(u, p, b.t) + 0.008;
                way[i * 3 + 2] = Math.sin(p) * wide(u) * 0.99;
                how[i] = 0.35 + 0.65 * u;
            }
            b.ribbon(way, how, 0.022, 0xFFFFFF, 0xBFE8FF, 0.95);
        }
        double p = turn * 0.5; // the ship
        double u = 0.9;
        double x = Math.cos(p) * wide(u) * 0.93;
        double z = Math.sin(p) * wide(u) * 0.93;
        double y = deep(u, p, b.t) + 0.035;
        ship(b, x, y, z, -Math.sin(p), Math.cos(p), Math.cos(p), Math.sin(p), 0.3 + 0.12 * Math.sin(b.t * 3.0) + 0.3 * s.jolt, 0.105);
        for (int k = 0; k < b.count(30); k++) { // spray off the rim
            double v = b.life(100 + k, 0.9);
            double q = 2 * Math.PI * b.own(1) + turn * 0.3;
            double r = wide(1.0) + 0.14 * v;
            double h = deep(1.0, q, b.t) + 0.3 * v * (0.6 + b.own(2)) - 0.5 * v * v;
            b.puff(Math.cos(q) * r, h, Math.sin(q) * r, 0.018 * (1.0 - 0.5 * v), k % 3 == 0 ? 0xFFFFFF : 0xBFE8FF, 1.0 - v);
        }
        for (int k = 0; k < b.count(14); k++) { // drips from its foot
            double v = b.life(200 + k, 0.8);
            double q = 2 * Math.PI * b.own(1);
            b.dash(Math.cos(q) * (0.36 + 0.06 * v), -0.64 - 0.16 * v * v, Math.sin(q) * (0.36 + 0.06 * v), Math.cos(q) * 0.3, -v, Math.sin(q) * 0.3, 0.04, 0.009, 0xBFE8FF, 1.0 - v);
        }
    }

    private static double wide(double u) {
        return 0.37 + 0.36 * Math.pow(u, 1.5);
    }

    private static double deep(double u, double p, double t) {
        return -0.64 + 0.3 * Math.pow(u, 0.8) + 0.016 * u * Math.sin(p * 3.0 + t * 4.0) + 0.01 * u * Math.sin(p * 5.0 - t * 6.0);
    }

    private static int water(Brush b, double u, double p, double turn) {
        double line = 0.5 + 0.5 * Math.sin(p * 4.0 - turn * 4.0 + (1.0 - u) * 20.0);
        int rgb = FireMesh.mix(Brush.ramp(u, 0x0A2A78, 0x1558C0, 0x2F9AF0), 0xBFF0FF, 0.45 * line * line);
        return b.argb(0.72 + 0.2 * u, rgb);
    }

    /** A ship no longer than a finger, along ({@code dx}, {@code dz}), leaning {@code lean} toward ({@code ox}, {@code oz}): hull, mast, a full sail, a flag. */
    private static void ship(Brush b, double x, double y, double z, double dx, double dz, double ox, double oz, double lean, double l) {
        double c = Math.cos(lean);
        double n = Math.sin(lean);
        // along (d), across (o c, up -n) and up (o n, c)
        double[][] deck = {{1.25, 0, .42}, {.55, .36, .3}, {-.8, .34, .42}, {-.95, 0, .46}, {-.8, -.34, .42}, {.55, -.36, .3}};
        double[][] keel = {{.7, 0, -.1}, {.35, .1, -.12}, {-.6, .1, -.12}, {-.75, 0, -.08}, {-.6, -.1, -.12}, {.35, -.1, -.12}};
        double[][] d = new double[6][];
        double[][] k = new double[6][];
        for (int i = 0; i < 6; i++) {
            d[i] = hold(x, y, z, dx, dz, ox, oz, c, n, deck[i], l);
            k[i] = hold(x, y, z, dx, dz, ox, oz, c, n, keel[i], l);
        }
        for (int i = 0; i < 6; i++) {
            int j = (i + 1) % 6;
            int hi = b.argb(1.0, i % 2 == 0 ? 0xA8683A : 0x8F5630);
            int lo = b.argb(1.0, 0x4A2A1A);
            b.quad(k[i][0], k[i][1], k[i][2], lo, d[i][0], d[i][1], d[i][2], hi, d[j][0], d[j][1], d[j][2], hi, k[j][0], k[j][1], k[j][2], lo);
        }
        int plank = b.argb(1.0, 0xD8A468);
        b.quad(d[0][0], d[0][1], d[0][2], plank, d[1][0], d[1][1], d[1][2], plank, d[2][0], d[2][1], d[2][2], plank, d[3][0], d[3][1], d[3][2], plank);
        b.quad(d[0][0], d[0][1], d[0][2], plank, d[3][0], d[3][1], d[3][2], plank, d[4][0], d[4][1], d[4][2], plank, d[5][0], d[5][1], d[5][2], plank);
        double[] foot = hold(x, y, z, dx, dz, ox, oz, c, n, new double[] {0.05, 0, 0.3}, l);
        double[] top = hold(x, y, z, dx, dz, ox, oz, c, n, new double[] {0.05, 0, 2.0}, l);
        b.streak((foot[0] + top[0]) / 2, (foot[1] + top[1]) / 2, (foot[2] + top[2]) / 2, top[0] - foot[0], top[1] - foot[1], top[2] - foot[2], l * 2.2, l * 0.07, 0x7A4A2A, 1.0);
        double full = 0.34 + 0.06 * Math.sin(b.t * 2.6);
        double[][] sail = {{0.1, -.75, 1.75}, {0.1, .75, 1.75}, {0.1 + full, -.85, 1.15}, {0.1 + full, .85, 1.15}, {0.12, -.8, .55}, {0.12, .8, .55}};
        double[][] t = new double[6][];
        for (int i = 0; i < 6; i++) {
            t[i] = hold(x, y, z, dx, dz, ox, oz, c, n, sail[i], l);
        }
        int bright = b.argb(1.0, 0xFFFFFF);
        int shade = b.argb(1.0, 0xD8DCE8);
        b.quad(t[0][0], t[0][1], t[0][2], bright, t[1][0], t[1][1], t[1][2], bright, t[3][0], t[3][1], t[3][2], shade, t[2][0], t[2][1], t[2][2], shade);
        b.quad(t[2][0], t[2][1], t[2][2], shade, t[3][0], t[3][1], t[3][2], shade, t[5][0], t[5][1], t[5][2], bright, t[4][0], t[4][1], t[4][2], bright);
        double wave = 0.12 * Math.sin(b.t * 9.0);
        double[] f0 = hold(x, y, z, dx, dz, ox, oz, c, n, new double[] {0.05, 0, 2.3}, l);
        double[] f1 = hold(x, y, z, dx, dz, ox, oz, c, n, new double[] {-0.65, wave, 2.22}, l);
        double[] f2 = hold(x, y, z, dx, dz, ox, oz, c, n, new double[] {-0.65, wave, 1.98}, l);
        int black = b.argb(1.0, 0x14141E);
        b.quad(f0[0], f0[1], f0[2], black, f1[0], f1[1], f1[2], black, f2[0], f2[1], f2[2], black, top[0], top[1], top[2], black);
    }

    private static double[] hold(double x, double y, double z, double dx, double dz, double ox, double oz, double c, double n, double[] at, double l) {
        double across = at[1] * c + at[2] * n;
        double up = at[2] * c - at[1] * n;
        return new double[] {x + (dx * at[0] + ox * across) * l, y + up * l, z + (dz * at[0] + oz * across) * l};
    }

    /** Rockets that go up all round the head and burst about it, each in its own colours, sparks falling. */
    private static void festival(Brush b, Sway s) {
        int[][] colours = {{0xFFF0B0, 0xFFB02A, 0xE03A0A}, {0xD8F4FF, 0x4FB0FF, 0x2440E0}, {0xFFE0F4, 0xFF5AB0, 0x9A1A8A}, {0xE8FFD8, 0x6FF06A, 0x0A8A4A}, {0xFFFFFF, 0xC88AFF, 0x5A2AD0}, {0xFFFFFF, 0xFF6A5A, 0xC01030}};
        int shots = b.fine > 0.5 ? 6 : 3;
        for (int k = 0; k < shots; k++) {
            double u = b.life(k * 9, 1.9 + 0.17 * k);
            int[] rgb = colours[(int) (b.own(9) * colours.length) % colours.length];
            double p = 2 * Math.PI * (k + 0.8 * b.own(1)) / shots;
            double r = 0.52 + 0.1 * b.own(2);
            double from = -0.5;
            double top = k % 3 == 0 ? 0.42 + 0.14 * b.own(3) : -0.1 + 0.28 * b.own(3);
            if (k % 3 == 0) {
                r *= 0.5; // some go up over the crown
            }
            double x = Math.cos(p) * r;
            double z = Math.sin(p) * r;
            double go = 0.26;
            if (u < go) { // up it goes, from beside the neck
                double v = 1.0 - Math.pow(1.0 - u / go, 2.0);
                double sway = 0.012 * Math.sin(b.t * 24.0 + k);
                double sx = Math.cos(p) * 0.5;
                double sz = Math.sin(p) * 0.5;
                b.glow(sx + (x - sx) * v + sway, from + (top - from) * v, sz + (z - sz) * v, 0.05, 0xFFE9A0, 0.95);
                for (int i = 1; i <= b.count(9); i++) {
                    double w = Math.max(0.0, v - i * 0.045);
                    b.puff(sx + (x - sx) * w + 0.01 * Math.sin(i * 2.7 + b.t * 9.0), from + (top - from) * w, sz + (z - sz) * w, 0.022 - 0.0014 * i, Brush.ramp(i / 9.0, 0xFFF6D0, 0xFFA03A, 0x9A2A0A), 1.0 - i / 10.0);
                }
                continue;
            }
            double v = (u - go) / (1.0 - go);
            double out = 1.0 - Math.pow(1.0 - v, 3.0);
            double a = Brush.fade(v, 0.01, 0.55);
            b.glow(x, top, z, 0.1 + 0.08 * (1.0 - v), rgb[0], Math.max(0.0, 0.9 - v * 6.0));
            b.glow(x, top, z, 0.34, rgb[1], 0.26 * a);
            int rays = b.count(52);
            double size = 0.22 + 0.07 * b.own(4);
            for (int i = 0; i < rays; i++) {
                double h = 1.0 - 2.0 * (i + 0.5) / rays;
                double q = i * 2.399963;
                double flat = Math.sqrt(1.0 - h * h);
                double dx = Math.cos(q) * flat;
                double dz = Math.sin(q) * flat;
                double far = size * out * (i % 3 == 0 ? 0.6 : 1.0);
                double drop = 0.24 * v * v;
                double twinkle = v > 0.45 ? 0.45 + 0.55 * Math.sin(b.t * 26.0 + i * 2.3) : 1.0;
                int c = Brush.ramp(v * 1.2, i % 3 == 0 ? 0xFFFFFF : rgb[0], rgb[1], rgb[2]);
                b.dash(x + dx * far, top + h * far - drop, z + dz * far, dx, h - 0.6 * v, dz, 0.1 * (1.0 - 0.5 * v), 0.0095, c, a * Math.max(0.15, twinkle));
            }
            b.lay(x, top - 0.12 * v * v, z, 0.5, p);
            int stars = b.count(14);
            for (int i = 0; i < stars && b.own(5) > 0.5; i++) { // a ring about some of them
                double q = 2 * Math.PI * i / stars;
                b.haze(Math.cos(q) * size * 1.3 * out, Math.sin(q) * size * 1.3 * out, 0.02, rgb[0], a);
            }
        }
        b.sparks(300, 14, 0.7, 0.4, 0.5, -0.5, 0.4 + 0.3 * s.jolt, 0.012, 1.0, 0xFFFFFF, 0xFFD25A, 0xFF7A1E);
        b.dust(340, 16, 0.35, 0.65, -0.5, 0.5, 0.012, 0.85, 0xFFE9A0, 0xFF9A3A, 0xBFD8FF);
    }

    private static final int[] TUNE = {0xFFE08A, 0xFF9A5A, 0xFF6A9A, 0xB87AFF, 0x5AB0FF, 0x5AF0C0, 0xFFE08A};

    /** A stave of light that winds about the head, its notes bobbing along it in time. */
    private static void shanty(Brush b, Sway s) {
        b.glow(0.0, -0.1, 0.0, 0.8, 0xFFC24A, 0.13);
        int n = b.fine > 0.5 ? 40 : 20;
        for (int line = 0; line < 5; line++) {
            double[] way = new double[(n + 1) * 3];
            double[] how = new double[n + 1];
            for (int i = 0; i <= n; i++) {
                double p = 2 * Math.PI * i / n;
                way[i * 3] = Math.cos(p) * ROUND;
                way[i * 3 + 1] = stave(p, b.t) + (line - 2) * 0.042 + tip(s, way[i * 3], Math.sin(p) * ROUND);
                way[i * 3 + 2] = Math.sin(p) * ROUND;
                how[i] = 0.7 + 0.3 * Math.sin(p * 2.0 - b.t * 2.0 + line * 0.4);
            }
            b.ribbon(way, how, 0.006, 0xFFF3D0, 0xFFF3D0, 0.8);
        }
        double run = b.t * (0.45 + 0.25 * s.pace);
        int notes = 9;
        for (int k = 0; k < notes; k++) {
            double p = run + 2 * Math.PI * k / notes;
            int step = (k * 3 + 1) % 5;
            double beat = Math.pow(Math.max(0.0, Math.sin(b.t * 5.0 - k * Math.PI / 2)), 3.0);
            double y = stave(p, b.t) + (step - 2) * 0.042 + 0.04 * beat + tip(s, Math.cos(p) * ROUND, Math.sin(p) * ROUND);
            int rgb = Brush.ramp((double) k / notes, TUNE);
            double x = Math.cos(p) * ROUND;
            double z = Math.sin(p) * ROUND;
            b.glow(x, y, z, 0.075 + 0.04 * beat, rgb, 0.5 + 0.3 * beat);
            b.face(x, y, z, 0.02);
            note(b, 0.0, 0.0, 0.037 + 0.006 * beat, k % 3, rgb, 1.0);
        }
        for (int k = 0; k < b.count(8); k++) { // some leave the stave and go up on their own
            double u = b.life(100 + k, 2.6);
            double p = 2 * Math.PI * b.own(1) + 0.8 * u;
            double r = 0.3 + 0.25 * b.own(2);
            b.face(Math.cos(p) * r + 0.03 * Math.sin(b.t * 3.0 + k), 0.0 + 0.65 * u, Math.sin(p) * r);
            note(b, 0.0, 0.0, 0.026 * Math.min(1.0, u * 5.0), k % 3, Brush.ramp(b.own(3), TUNE), Brush.fade(u, 0.1, 0.35));
        }
        b.dust(300, 16, 0.35, 0.65, -0.45, 0.4, 0.013, 0.9, 0xFFFFFF, 0xFFE9A0);
    }

    private static final double ROUND = 0.55;

    private static double stave(double p, double t) {
        return -0.17 + 0.055 * Math.sin(p * 2.0 + t * 0.8) + 0.02 * Math.sin(p * 3.0 - t * 1.3);
    }

    /** A note {@code r} half across its head: one with a flag, a pair under a beam, or a plain one. */
    private static void note(Brush b, double u, double v, double r, int kind, int rgb, double a) {
        int lit = b.argb(a, FireMesh.mix(rgb, 0xFFFFFF, 0.55));
        int own = b.argb(a, rgb);
        int heads = kind == 1 ? 2 : 1;
        for (int k = 0; k < heads; k++) {
            double x = u + (heads == 2 ? k == 0 ? -1.3 : 1.3 : 0.0) * r;
            double y = v + (heads == 2 && k == 1 ? 0.35 * r : 0.0);
            double[] at = new double[14];
            at[0] = x;
            at[1] = y;
            for (int i = 0; i < 6; i++) { // an oval head, leaning
                double p = 2 * Math.PI * i / 6;
                double ex = Math.cos(p) * r;
                double ey = Math.sin(p) * r * 0.68;
                at[2 + i * 2] = x + ex * 0.94 - ey * 0.34;
                at[3 + i * 2] = y + ex * 0.34 + ey * 0.94;
            }
            b.fan(at, lit, own);
            b.bar(x + r * 0.86, y + r * 0.3, x + r * 0.86, y + r * 3.9, r * 0.13, r * 0.13, lit, own);
        }
        if (kind == 1) {
            b.bar(u - 0.44 * r, v + 3.75 * r, u + 2.16 * r, v + 4.1 * r, r * 0.3, r * 0.3, lit, own);
        } else if (kind == 0) {
            b.bar(u + 0.86 * r, v + 3.8 * r, u + 1.9 * r, v + 2.6 * r, r * 0.32, r * 0.16, lit, own);
            b.bar(u + 1.9 * r, v + 2.6 * r, u + 1.75 * r, v + 1.7 * r, r * 0.16, r * 0.02, lit, own);
        }
    }

    /** The head as the pin of a compass: its ring about the brow, every point marked, the needle on the world's own north unless it is shaken. */
    private static void trueNorth(Brush b, Sway s, double yaw) {
        double h = 0.0 + 0.015 * Math.sin(b.t * 1.2);
        double raise = 0.2;
        double at = b.across();
        b.glow(0.0, h, 0.0, 0.9, 0xFFB03A, 0.2);
        int[] brass = {0xFFF6D0, 0xE8AE45, 0x9A6218};
        b.lay(0.0, h, 0.0, raise, at);
        b.ring(0.0, 0.0, 0.42, 0.62, 0x16305A, 0.45, 0.8);
        b.ring(0.0, 0.0, 0.405, 0.42, brass[1], 1.0, 1.0);
        b.ring(0.0, 0.0, 0.62, 0.645, brass[0], 1.0, 1.0);
        b.ring(0.0, 0.0, 0.645, 0.672, brass[1], 1.0, 1.0);
        b.ring(0.0, 0.0, 0.672, 0.684, brass[2], 1.0, 1.0);
        b.ring(0.0, 0.0, 0.535, 0.541, 0xBFD8FF, 0.8, 0.8);
        b.lay(0.0, h + 0.004, 0.0, raise, at);
        for (int k = 0; k < 64; k++) {
            if (b.fine < 0.5 && k % 4 != 0) {
                continue;
            }
            double p = 2 * Math.PI * k / 64;
            double in = k % 8 == 0 ? 0.55 : k % 4 == 0 ? 0.575 : 0.6;
            int c = b.argb(1.0, k % 8 == 0 ? 0xFFE9A0 : 0xBFD8FF);
            b.bar(Math.cos(p) * in, Math.sin(p) * in, Math.cos(p) * 0.62, Math.sin(p) * 0.62, k % 8 == 0 ? 0.008 : 0.004, k % 8 == 0 ? 0.008 : 0.004, c, c);
        }
        for (int k = 0; k < 16; k++) { // the rose, its points about the head
            double p = Math.PI / 8 * k + Math.PI / 2;
            double l = k % 4 == 0 ? 0.6 : k % 2 == 0 ? 0.54 : 0.49;
            double w = k % 4 == 0 ? 0.055 : k % 2 == 0 ? 0.045 : 0.03;
            double c = Math.cos(p);
            double q = Math.sin(p);
            b.flat(c * 0.42, q * 0.42, b.argb(1.0, 0xFFF6D0), c * 0.42 - q * w, q * 0.42 + c * w, b.argb(1.0, 0xFFE08A), c * l, q * l, b.argb(1.0, 0xFFF6D0), c * 0.42, q * 0.42, b.argb(1.0, 0xFFF6D0));
            b.flat(c * 0.42, q * 0.42, b.argb(1.0, 0x9A6218), c * 0.42 + q * w, q * 0.42 - c * w, b.argb(1.0, 0xC8842A), c * l, q * l, b.argb(1.0, 0xE0A03A), c * 0.42, q * 0.42, b.argb(1.0, 0x9A6218));
        }
        // north is -z: up the plane's second axis turned back
        double off = 0.05 * Math.sin(b.t * 1.9) + 0.02 * Math.sin(b.t * 5.1) + s.twist * 0.7 + s.jolt * 1.4 * Math.sin(b.t * 17.0);
        double north = -Math.PI / 2 + off;
        double nx = Math.cos(north);
        double nz = Math.sin(north);
        b.lay(0.0, h + 0.02, 0.0, raise, at);
        for (int e = -1; e <= 1; e += 2) { // its two arms, either side of the head
            int[] c = e > 0 ? new int[] {0xFF7A6A, 0xFF2A30, 0xA01020} : new int[] {0xFFFFFF, 0xDCE4F8, 0x9AA8C8};
            double ax = nx * e;
            double az = nz * e;
            b.flat(ax * 0.4 - az * 0.05, az * 0.4 + ax * 0.05, b.argb(1.0, c[0]), ax * 0.74, az * 0.74, b.argb(1.0, c[1]), ax * 0.44, az * 0.44, b.argb(1.0, c[1]), ax * 0.4 - az * 0.05, az * 0.4 + ax * 0.05, b.argb(1.0, c[0]));
            b.flat(ax * 0.4 + az * 0.05, az * 0.4 - ax * 0.05, b.argb(1.0, c[2]), ax * 0.74, az * 0.74, b.argb(1.0, c[1]), ax * 0.44, az * 0.44, b.argb(1.0, c[1]), ax * 0.4 + az * 0.05, az * 0.4 - ax * 0.05, b.argb(1.0, c[2]));
        }
        b.haze(nx * 0.72, nz * 0.72, 0.11, 0xFF5A4A, 0.85);
        b.twinkle(nx * 0.74, nz * 0.74, 0.14 + 0.03 * Math.sin(b.t * 3.0), 0.0, 0xFFB0A0, 1.0);
        b.crescent(0.0, 0.0, 0.672, b.t * 1.3, 1.1, 0.06, 0xFFFFFF, 0xFFF3C8, 0.0, 0.85);
        b.crescent(0.0, 0.0, 0.672, b.t * 1.3 + Math.PI, 1.1, 0.06, 0xFFFFFF, 0xFFF3C8, 0.0, 0.85);
        for (int k = 1; k < 4; k++) { // the other three winds, small lights beyond the rim
            double p = -Math.PI / 2 + k * Math.PI / 2;
            b.twinkle(Math.cos(p) * 0.74, Math.sin(p) * 0.74, 0.08 + 0.02 * Math.sin(b.t * 2.0 + k), 0.0, 0xBFD8FF, 0.95);
        }
        for (int k = 0; k < 3; k++) { // courses drawn in the air above it, now and then a small ship's light along one
            double p = b.t * 0.25 + k * 2.1;
            int m = b.fine > 0.5 ? 12 : 6;
            double[] way = new double[m * 3];
            double[] how = new double[m];
            for (int i = 0; i < m; i++) {
                double u = (double) i / (m - 1);
                double q = p + 1.9 * u;
                double r = 0.6 - 0.15 * Math.sin(Math.PI * u);
                way[i * 3] = Math.cos(q) * r;
                way[i * 3 + 1] = 0.02 + 0.22 * Math.sin(Math.PI * u) + 0.05 * k;
                way[i * 3 + 2] = Math.sin(q) * r;
                how[i] = i % 2 == 0 ? 0.9 : 0.15;
            }
            b.ribbon(way, how, 0.008, 0xFFE9A0, 0xBFD8FF, 0.8);
            int go = (int) (b.t * 0.4 * m + k * 4) % m;
            b.star(way[go * 3], way[go * 3 + 1], way[go * 3 + 2], 0.07, 0.0, 0xFFF3C8, 0.95);
        }
        b.dust(300, 16, 0.4, 0.7, -0.4, 0.4, 0.014, 0.95, 0xFFFFFF, 0xFFE9A0, 0xBFD8FF);
    }
}

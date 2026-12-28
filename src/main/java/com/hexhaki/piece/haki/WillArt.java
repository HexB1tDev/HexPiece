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
package com.hexhaki.piece.haki;

import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.fist.MeetArt;
import com.hexhaki.piece.gura.QuakeArt;
import com.hexhaki.piece.lucci.FangArt;
import java.util.ArrayList;
import java.util.List;

/**
 * Two Conqueror's wills against each other, drawn in the world besides their lightning (the poses and the bar are others'): the storm that forms
 * between the two, a ball of both Hakis turning against each other, white-hot inside, and a solid black ring biting round it just where they
 * meet, so that the ring travels with the bar; the air each will drives into it from the open hand, the winning one's harder; the wind that comes
 * back at their bodies; a torn ring off the seam with every beat (haki/ConquerorClashRules.pulse); the ground broken under it; and over all of it
 * the sky torn open, a deck of storm cloud turning round a hole that widens with every beat, blown apart as the clash ends.
 * Meshes of dragon/FireMesh, pure: client/haki/ConquerorClashFx and the previews draw the same.
 */
public final class WillArt {
    private static final double TURN = Math.PI * 2.0;
    /** The open hand of the clip conqueror_clash: how far before the feet, to the right of them and how high over them (blocks). */
    public static final double HAND = 0.95;
    public static final double SIDE = 0.3;
    public static final double HIGH = 1.34;
    /** How far before the hand all of it begins for whoever sees it with their own eyes (blocks). */
    static final double CLEAR = 2.2;
    /** When the shock of the collision reaches the two, and when their wills first drive into the storm (ticks into the clash). */
    static final double SHOCK = 1.0;
    static final double DRIVES = 5.0;

    /**
     * What there is of a clash to draw, the camera at the origin. The heart ({@code x}, {@code y}, {@code z}); the way from A to B
     * ({@code ux}, {@code uy}, {@code uz}, unit) and the level one ({@code lx}, {@code lz}); each one's feet as they are seen
     * ({@code a}, {@code b}); {@code half} the way from the heart to either; {@code radius} the bubble's; {@code age} ticks in; {@code v} the bar;
     * {@code won} 1 A, -1 B, 0 nobody yet or an even end; {@code over} ticks since it was decided (below 0: not yet), {@code burst} since the
     * bubble burst (the same); {@code might} clash/ClashMight; both colours and their dark cores;
     * {@code eyes} 1 or -1 when A or B sees it in the first person (the air about one's own body is then left out), else 0.
     */
    public record Scene(double x, double y, double z, double ux, double uy, double uz, double lx, double lz, double[] a, double[] b, double half, double radius,
                        double age, double v, int won, double over, double burst, double might, int rgbA, int coreA, int rgbB, int coreB, int seed, int eyes) {
        double swell() {
            return this.over < 0.0 ? 0.0 : ClashFinale.swell(this.over);
        }
    }

    private WillArt() {
    }

    private static double unit(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }

    /** The storm's radius (blocks): it bursts out of the impact, settles and grows for as long as they hold, never over either of them; the end swells it to the bubble. */
    public static double radius(Scene s) {
        double most = Math.max(1.4, Math.min(s.half - 2.4, 2.7 + 1.2 * Math.min(1.6, s.might)));
        double least = Math.min(1.7, most);
        double grown = least + (most - least) * (1.0 - Math.exp(-Math.max(0.0, s.age - 6.0) / 55.0));
        double burst = 0.9 * Math.max(0.0, 1.0 - s.age / 9.0) * Math.min(1.0, s.age / 2.0);
        double held = grown * (0.92 + burst + 0.15 * ConquerorClashRules.pulse(s.age) + 0.02 * Math.sin(s.age * 1.7));
        return held + (s.radius - held) * Math.pow(s.swell(), 1.4);
    }

    /** All of it. {@code floor}: the ground under the heart ({x, y, z}) or null, how its slabs lie and its colours (fist/MeetArt.floor). */
    public static void draw(FireMesh.Sink sink, Scene s, double[] floor, double[] heights, int[] ground) {
        if (s.age < 0.0) {
            return;
        }
        sky(sink, s);
        if (floor != null && s.might > 0.2) {
            MeetArt.floor(sink, floor[0], floor[1], floor[2], broken(s.might), s.age, s.burst, s.seed, heights, ground);
        }
        steps(sink, s);
        if (s.burst >= 0.0) {
            blast(sink, s);
            return;
        }
        double r = radius(s);
        double swell = s.swell();
        double seam = s.over >= 0.0 && s.won == 0 ? 0.5 : MeetArt.seam(0.72 * s.v, unit(s.over / 12.0));
        double forms = unit((s.age + 1.0) / 4.0);
        double beat = ConquerorClashRules.pulse(s.age);
        heart(sink, s, r, seam, forms, beat);
        for (int side = 0; side < 2; side++) {
            boolean a = side == 0;
            double way = a ? 1.0 : -1.0;
            double own = way * s.v;
            double left = s.over < 0.0 ? 1.0 : s.won == (a ? 1 : -1) || s.won == 0 ? 1.0 : 1.0 - unit(s.over / 10.0);
            driven(sink, s, a, way, own, r * (1.0 - swell) + 2.0 * swell, left);
            if (s.eyes != (a ? 1 : -1)) {
                wind(sink, s, a, way, own, left);
            }
        }
        rings(sink, s, r, seam);
    }

    /** How mighty the ground's breaking counts (fist/MeetArt.broken): wider than under two fists. */
    public static double broken(double might) {
        return 1.6 * Math.min(1.6, might);
    }

    /**
     * Whether a slab of broken ground may stand {@code x}, {@code z} blocks from the ground under the heart: never at the feet of either of the
     * two, nor behind them, where it would hide them from their own camera. ({@code lx}, {@code lz}) the level way from one to the other.
     */
    public static boolean open(double x, double z, double lx, double lz, double half) {
        double along = Math.abs(x * lx + z * lz);
        double beside = Math.abs(x * lz - z * lx);
        return along < half - 1.8 || beside > 3.4;
    }

    /** The ball itself: white-hot inside, both Hakis turning against each other on its skin, the black ring round it where they meet. */
    private static void heart(FireMesh.Sink sink, Scene s, double r, double seam, double forms, double beat) {
        double swell = s.swell();
        FireMesh.shell(sink, s.x, s.y, s.z, r * (0.62 + 0.1 * beat), 0xFFFFFF, forms * (0.75 + 0.2 * beat) * (1.0 - 0.6 * swell), 0.0);
        MeetArt.sphere(sink, s.x, s.y, s.z, s.ux, s.uy, s.uz, r, s.age, seam, forms * (1.25 + 0.35 * beat + 0.3 * swell), s.rgbA, s.coreA, s.rgbB, s.coreB, s.seed);
        // the two Hakis turning on its skin, each the other way round
        for (int k = 0; k < 8; k++) {
            double at = (k + 0.5) / 8.0;
            boolean a = at < seam;
            double e = Math.PI * at;
            double along = -Math.cos(e) * r;
            double wide = Math.sin(e) * r * 1.05;
            double way = a ? 1.0 : -1.0;
            int seed = s.seed * 31 + k;
            int[] lit = GustArt.lit(a ? s.rgbA : s.rgbB, a ? s.coreA : s.coreB);
            double turn = s.age * way * (0.34 + 0.16 * FireMesh.rand(seed, 1)) + TURN * FireMesh.rand(seed, 2);
            GustArt.torn(sink, s.x + s.ux * along, s.y + s.uy * along, s.z + s.uz * along, s.ux * way, s.uy * way, s.uz * way, wide, turn, TURN * (0.3 + 0.2 * FireMesh.rand(seed, 3)),
                0.3 * r, 0.22 * r, lit, forms * (0.7 + 0.25 * beat), seed);
        }
        // the ring where the two wills meet
        double e = Math.PI * seam;
        double off = -Math.cos(e) * r;
        double ring = Math.max(0.35 * r, Math.sin(e) * r) * (1.08 + 0.05 * beat);
        double thick = (0.13 + 0.05 * beat) * Math.min(r, 3.6) * forms * (1.0 - 0.5 * swell);
        band(sink, s, s.x + s.ux * off, s.y + s.uy * off, s.z + s.uz * off, ring, thick);
        for (int k = 0; k < 6; k++) {
            boolean a = (k & 1) == 0;
            double way = a ? -1.0 : 1.0;
            int seed = s.seed * 47 + k;
            int[] lit = GustArt.lit(a ? s.rgbA : s.rgbB, a ? s.coreA : s.coreB);
            double out = ring + thick + (0.55 + 0.35 * beat) * r * (0.6 + 0.5 * FireMesh.rand(seed, 1));
            GustArt.torn(sink, s.x + s.ux * (off + way * thick), s.y + s.uy * (off + way * thick), s.z + s.uz * (off + way * thick), s.ux * way, s.uy * way, s.uz * way, out,
                s.age * way * 0.22 + TURN * (k / 6.0), TURN * 0.36, out - ring, 0.25 * r, lit, forms * (0.6 + 0.35 * beat), seed);
        }
    }

    private static final int ROUND = 56;
    private static final int TUBE = 6;

    /** The black ring, solid and uneven, its edge lit in the colour of the side it shows. */
    private static void band(FireMesh.Sink sink, Scene s, double x, double y, double z, double ring, double thick) {
        if (thick < 0.01) {
            return;
        }
        double[] b = new double[6];
        FireMesh.basis(s.ux, s.uy, s.uz, b);
        double[] pts = new double[(ROUND + 1) * (TUBE + 1) * 3];
        int[] col = new int[(ROUND + 1) * (TUBE + 1)];
        for (int i = 0; i <= ROUND; i++) {
            double a = TURN * (i % ROUND) / ROUND;
            double c = Math.cos(a);
            double q = Math.sin(a);
            double ox = b[0] * c + b[3] * q;
            double oy = b[1] * c + b[4] * q;
            double oz = b[2] * c + b[5] * q;
            double uneven = 1.0 + 0.45 * FireMesh.noise(c * 2.6 + s.age * 0.13, q * 2.6, s.age * 0.05, s.seed + 3);
            double pull = ring * (1.0 + 0.035 * FireMesh.noise(c * 1.6, q * 1.6 + s.age * 0.17, 2.0, s.seed + 4));
            for (int j = 0; j <= TUBE; j++) {
                double t = TURN * (j % TUBE) / TUBE;
                double out = pull + Math.cos(t) * thick * uneven;
                double side = Math.sin(t) * thick * uneven * 0.8;
                int at = i * (TUBE + 1) + j;
                pts[at * 3] = x + ox * out + s.ux * side;
                pts[at * 3 + 1] = y + oy * out + s.uy * side;
                pts[at * 3 + 2] = z + oz * out + s.uz * side;
                double edge = Math.max(0.0, Math.abs(Math.sin(t)) - 0.6) * 0.55;
                col[at] = 0xFF000000 | FireMesh.mix(0x07030A, side < 0.0 ? s.rgbA : s.rgbB, edge);
            }
        }
        grid(sink, pts, col, ROUND, TUBE);
    }

    /** Draws a mesh of {@code rows} by {@code columns} quads, its points row by row. */
    private static void grid(FireMesh.Sink sink, double[] pts, int[] col, int rows, int columns) {
        double[] q = new double[12];
        int[] c = new int[4];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < columns; j++) {
                int[] at = {i * (columns + 1) + j, i * (columns + 1) + j + 1, (i + 1) * (columns + 1) + j + 1, (i + 1) * (columns + 1) + j};
                for (int k = 0; k < 4; k++) {
                    System.arraycopy(pts, at[k] * 3, q, k * 3, 3);
                    c[k] = col[at[k]];
                }
                sink.quad(q, c);
            }
        }
    }

    /** How high over the heart the storm cloud hangs (blocks), how long it takes to gather and to be blown apart (ticks). */
    static final double OVER = 13.0;
    static final double GATHERS = 26.0;
    public static final double PARTS = 22.0;

    /** How far the storm cloud reaches round (blocks). */
    static double deck(double might) {
        return 20.0 + 9.0 * Math.min(1.6, might);
    }

    private static final int SPOKES = 48;
    private static final int DECK = 9;

    /** The sky torn open over them: storm cloud turning round a hole that widens with every beat, lit from under in each one's colour on their own side. */
    private static void sky(FireMesh.Sink sink, Scene s) {
        double gathers = unit(s.age / GATHERS);
        double blown = s.burst < 0.0 ? 0.0 : unit(s.burst / PARTS);
        double strength = unit((s.might - 0.15) / 0.5) * gathers * (1.0 - blown) * (1.0 - blown);
        if (strength < 0.01) {
            return;
        }
        double beat = ConquerorClashRules.pulse(s.age);
        double wide = deck(s.might) * (0.55 + 0.45 * gathers);
        double flung = 1.0 - (1.0 - blown) * (1.0 - blown);
        double hole = (2.5 + 5.0 * unit(s.age / 160.0) + 1.6 * beat + 5.0 * s.swell()) * (1.0 - flung) + wide * 0.95 * flung;
        double[] pts = new double[(DECK + 1) * (SPOKES + 1) * 3];
        int[] col = new int[(DECK + 1) * (SPOKES + 1)];
        for (int i = 0; i <= DECK; i++) {
            double u = i / (double) DECK;
            for (int j = 0; j <= SPOKES; j++) {
                double a = TURN * (j % SPOKES) / SPOKES;
                // its arms trail behind as it turns
                double turn = a + s.age * 0.016 + 2.1 * u;
                double cx = Math.cos(turn);
                double cz = Math.sin(turn);
                double lump = FireMesh.noise(cx * (1.2 + 2.8 * u) + 9.0, u * 3.2 - s.age * 0.012, cz * (1.2 + 2.8 * u), s.seed + 11);
                double fine = FireMesh.noise(cx * (3.0 + 6.0 * u), u * 7.0 - s.age * 0.02, cz * (3.0 + 6.0 * u) + 5.0, s.seed + 12);
                double torn = 1.0 + (0.34 * lump + 0.16 * fine) * (1.0 - 0.6 * u);
                double r = (hole + (wide - hole) * Math.pow(u, 1.25)) * torn;
                double px = Math.cos(a) * r;
                double pz = Math.sin(a) * r;
                int at = i * (SPOKES + 1) + j;
                pts[at * 3] = s.x + px;
                pts[at * 3 + 1] = s.y + OVER + 3.2 * Math.pow(1.0 - u, 2.0) + 2.0 * lump + 0.8 * fine - 1.5 * u;
                pts[at * 3 + 2] = s.z + pz;
                double thick = unit(0.62 + 0.75 * lump + 0.3 * fine);
                double own = (px * s.lx + pz * s.lz) / Math.max(1.0, r); // -1 over A, 1 over B
                int will = FireMesh.mix(s.rgbA, s.rgbB, unit(0.5 + 0.9 * own - 0.4 * s.v));
                int rgb = FireMesh.mix(0x15121F, 0x4A4860, unit(0.5 + 0.8 * fine + 0.3 * lump));
                rgb = FireMesh.mix(rgb, will, unit(Math.pow(1.0 - u, 2.2) * (0.45 + 0.5 * beat) + 0.1));
                rgb = FireMesh.mix(rgb, 0xFFFFFF, i == 0 ? 0.55 : i == 1 ? 0.18 : 0.0);
                col[at] = FireMesh.argb(unit(strength * (0.35 + 0.65 * thick) * (i == 0 ? 0.35 : 1.0) * Math.pow(1.0 - u, 0.55)), rgb);
            }
        }
        grid(sink, pts, col, DECK, SPOKES);
    }

    /** How long the ground the burst broke open stands and lies down again (ticks). */
    static final double STANDS = 20.0;
    static final double LIES = 12.0;
    public static final double CRATER = STANDS + LIES + 6.0;

    /**
     * The ground broken open by the burst, {@code since} ticks ago: rings of slabs (gura/QuakeArt.blowSlab, {@code radius} blocks round) thrown up as the
     * blast runs out under them, and the dust it rolls before it: torn rings of air low over the ground, billows between them.
     */
    public static void crater(FireMesh.Sink sink, double x, double y, double z, double radius, double strength, double since, int seed, double[] heights, int[] ground) {
        if (since < 0.0 || since > CRATER || radius <= 0.0) {
            return;
        }
        for (int k = 0; k < QuakeArt.BLOW_SLABS; k++) {
            double h = heights == null ? 0.0 : k < heights.length ? heights[k] : Double.NaN;
            double[] p = QuakeArt.blowSlab(seed, k, radius);
            double age = since - p[1] / 2.4 - 0.8 * FireMesh.rand(seed, 700 + k);
            double stands = STANDS + 4.0 * FireMesh.rand(seed, 720 + k);
            if (Double.isNaN(h) || age <= 0.0 || age >= stands + LIES) {
                continue;
            }
            double t = unit(age / 4.0);
            double lies = unit((age - stands) / LIES);
            double up = t * (1.0 + 0.6 * Math.sin(Math.PI * t)) * (1.0 - lies * lies * (3.0 - 2.0 * lies));
            double tilt = (0.3 + 0.3 * unit(strength)) * (0.7 + 0.6 * FireMesh.rand(seed, 740 + k)) * up;
            int top = ground == null || ground.length == 0 ? 0x7A7064 : ground[(k * 2) % ground.length] & 0xFFFFFF;
            int side = ground == null || ground.length == 0 ? 0x5C554C : ground[(k * 2 + 1) % ground.length] & 0xFFFFFF;
            QuakeArt.slab(sink, x, y + h, z, p[0], p[1], p[2], p[3], tilt, 0.05 + 0.3 * (1.0 - unit(up)), 0.4 + 0.2 * FireMesh.rand(seed, 760 + k), top, side, seed + k * 17);
        }
        double t = since / 24.0;
        if (t >= 1.0) {
            return;
        }
        double out = radius * 1.35 * (1.0 - Math.pow(1.0 - t, 2.6));
        double fade = Math.pow(1.0 - t, 1.5);
        roll(sink, x, y, z, out + 0.8, 0.5 + 0.13 * radius, fade, since, seed);
        int[] lit = GustArt.lit(0xD9CDB2, 0x8C8068);
        for (int i = 0; i < 3; i++) {
            double r = out * 0.72 + 0.6;
            GustArt.torn(sink, x, y + 0.5, z, 0.0, 1.0, 0.0, r, TURN * (i / 3.0 + FireMesh.rand(seed, i)), TURN * (0.28 + 0.06 * FireMesh.rand(seed, i + 5)), 0.34 * r, 0.5, lit, 0.7 * fade, seed + i);
        }
    }

    private static final double[] LIES_OUT = {-2.6, -1.5, -0.6, 0.15, 0.7, 1.05};
    private static final double[] STANDS_UP = {0.05, 0.45, 0.95, 1.0, 0.55, 0.02};
    private static final double[] THICK = {0.0, 0.42, 0.8, 0.85, 0.6, 0.0};

    /** The wave of dust rolling out over the ground, {@code r} blocks from its middle and {@code tall} high, uneven and torn. */
    private static void roll(FireMesh.Sink sink, double x, double y, double z, double r, double tall, double alpha, double since, int seed) {
        int rows = LIES_OUT.length - 1;
        double[] pts = new double[(rows + 1) * (SPOKES + 1) * 3];
        int[] col = new int[(rows + 1) * (SPOKES + 1)];
        double rises = Math.min(1.0, since / 3.0);
        for (int i = 0; i <= rows; i++) {
            for (int j = 0; j <= SPOKES; j++) {
                double a = TURN * (j % SPOKES) / SPOKES;
                double c = Math.cos(a);
                double q = Math.sin(a);
                double lump = FireMesh.noise(c * 3.4, i * 0.5 - since * 0.09, q * 3.4, seed + 21);
                double fine = FireMesh.noise(c * 8.5, i * 1.1 - since * 0.14, q * 8.5, seed + 22);
                double out = Math.max(0.2, r * (1.0 + 0.1 * lump) + LIES_OUT[i] * tall * 0.9);
                int at = i * (SPOKES + 1) + j;
                pts[at * 3] = x + c * out;
                pts[at * 3 + 1] = y + 0.04 + STANDS_UP[i] * tall * rises * Math.max(0.35, 1.0 + 0.45 * lump + 0.35 * fine);
                pts[at * 3 + 2] = z + q * out;
                // (thin where it rolls over the eye)
                double near = unit((Math.sqrt(pts[at * 3] * pts[at * 3] + pts[at * 3 + 1] * pts[at * 3 + 1] + pts[at * 3 + 2] * pts[at * 3 + 2]) - 3.0) / 6.0);
                col[at] = FireMesh.argb(unit(near * THICK[i] * alpha * Math.max(0.15, 0.8 + 0.7 * lump + 0.4 * fine)), FireMesh.mix(0x9C8F76, 0xF1E9D6, unit(0.25 + 0.6 * STANDS_UP[i] + 0.5 * fine)));
            }
        }
        grid(sink, pts, col, rows, SPOKES);
    }

    /** It bursts: the ball flung open in the winner's colour (in both after an even end), torn rings racing out of it on every side, a pillar of air up into the hole in the sky. */
    private static void blast(FireMesh.Sink sink, Scene s) {
        double t = s.burst / 22.0;
        if (t >= 1.0) {
            return;
        }
        double open = 1.0 - Math.pow(1.0 - t, 3.0);
        double fade = Math.pow(1.0 - t, 1.4);
        boolean even = s.won == 0;
        int rgb = s.won < 0 ? s.rgbB : s.rgbA;
        int core = s.won < 0 ? s.coreB : s.coreA;
        if (s.burst < 7.0) {
            FireMesh.shell(sink, s.x, s.y, s.z, s.radius * (0.35 + 0.35 * open), 0xFFFFFF, 0.85 * (1.0 - s.burst / 7.0), 0.0);
        }
        MeetArt.sphere(sink, s.x, s.y, s.z, s.ux, s.uy, s.uz, s.radius * (0.75 + 0.6 * open), 9.0 + s.burst, even ? 0.5 : s.won > 0 ? 1.4 : -0.4, 1.1 * fade, s.rgbA, s.coreA, s.rgbB, s.coreB, s.seed);
        for (int k = 0; k < 7; k++) {
            int seed = s.seed * 61 + k;
            double lean = TURN * FireMesh.rand(seed, 1);
            double up = 0.35 + 0.65 * FireMesh.rand(seed, 2);
            double level = Math.sqrt(Math.max(0.0, 1.0 - up * up));
            boolean other = even && (k & 1) == 1;
            int[] lit = GustArt.lit(other ? s.rgbB : rgb, other ? s.coreB : core);
            double out = s.radius * (0.3 + (1.0 + 0.5 * FireMesh.rand(seed, 3)) * open);
            for (int i = 0; i < 2; i++) {
                GustArt.torn(sink, s.x, s.y, s.z, Math.cos(lean) * level, up, Math.sin(lean) * level, out, TURN * (i * 0.5 + FireMesh.rand(seed, 4 + i)), TURN * (0.28 + 0.12 * FireMesh.rand(seed, 6 + i)),
                    0.36 * out, 0.16 * out, lit, Math.min(1.0, 1.5 * fade) * Math.min(1.0, s.burst + 0.4), seed + i);
            }
        }
        double tall = (OVER + 8.0) * Math.min(1.0, s.burst / 5.0);
        for (int k = 0; k < 7; k++) {
            double at = (k + 0.4 + 0.6 * t) / 7.0;
            int seed = s.seed * 67 + k;
            boolean other = even && (k & 1) == 1;
            int[] lit = GustArt.lit(other ? s.rgbB : rgb, other ? s.coreB : core);
            double wide = (1.6 + 4.5 * at) * (0.7 + 1.3 * open);
            for (int i = 0; i < 2; i++) {
                GustArt.torn(sink, s.x, s.y + tall * at, s.z, 0.0, 1.0, 0.0, wide, TURN * (i * 0.5 + FireMesh.rand(seed, i)) + s.burst * 0.25, TURN * 0.4, 0.6 * wide, 2.0 + 0.6 * wide, lit, Math.min(1.0, 1.4 * fade), seed + i);
            }
        }
    }

    /** The air a will drives into the storm, from its open hand to the sphere: torn arcs rushing down the line, wider as they go. */
    private static void driven(FireMesh.Sink sink, Scene s, boolean a, double way, double own, double r, double left) {
        double begins = unit((s.age - DRIVES) / 4.0) * left;
        double from = s.half - HAND;
        double length = from - r * 0.9;
        if (begins <= 0.0 || length < 0.6) {
            return;
        }
        double[] feet = a ? s.a : s.b;
        double hx = feet[0] + s.lx * way * HAND - s.lz * way * SIDE;
        double hy = feet[1] + HIGH;
        double hz = feet[2] + s.lz * way * HAND + s.lx * way * SIDE;
        double dx = s.x - hx;
        double dy = s.y - hy;
        double dz = s.z - hz;
        double d = Math.max(1.0E-6, Math.sqrt(dx * dx + dy * dy + dz * dz));
        dx /= d;
        dy /= d;
        dz /= d;
        length = Math.max(0.6, d - r * 0.9);
        double begin = s.eyes == (a ? 1 : -1) ? Math.min(CLEAR, 0.7 * length) : 0.0; // (never before one's own eyes)
        int[] lit = GustArt.lit(a ? s.rgbA : s.rgbB, a ? s.coreA : s.coreB);
        double push = 1.0 + 0.45 * own + 0.35 * ConquerorClashRules.pulse(s.age);
        int n = Math.min(6, 4 + (int) (length / 5.0));
        double cycle = Math.max(7.0, 11.0 - 3.0 * own);
        for (int k = 0; k < n; k++) {
            double phase = s.age + (a ? 0.0 : 3.7) + k * cycle / n;
            double t = phase % cycle / cycle;
            int seed = s.seed * 43 + (a ? 0 : 500) + k * 13 + (int) Math.floor(phase / cycle) * 67;
            double at = begin + (length - begin) * t;
            double wide = (0.3 + (0.95 + 0.4 * s.might) * Math.pow(t, 0.75)) * (0.8 + 0.3 * push);
            double shine = begins * Math.min(1.0, 0.9 * push) * Math.sin(Math.PI * Math.min(1.0, 0.18 + 0.82 * t));
            GustArt.torn(sink, hx + dx * at, hy + dy * at, hz + dz * at, dx, dy, dz, wide, TURN * FireMesh.rand(seed, 1) + s.age * 0.12 * way, TURN * (0.6 + 0.25 * FireMesh.rand(seed, 2)),
                0.5 * wide, 1.0 + 1.0 * wide, lit, shine, seed);
        }
        // slivers of it, thin and fast
        int slivers = FangArt.many(5 + 5 * s.might);
        for (int k = 0; k < slivers; k++) {
            double phase = s.age * (1.15 + 0.3 * own) + k * 6.0 / slivers;
            double t = phase % 6.0 / 6.0;
            int seed = s.seed * 59 + (a ? 0 : 700) + k * 5 + (int) Math.floor(phase / 6.0) * 83;
            double turn = TURN * FireMesh.rand(seed, 1) + t * 2.0;
            double off = (0.2 + 0.7 * FireMesh.rand(seed, 2)) * (0.4 + 0.6 * t);
            // square to the way there: level, and the one across both
            double px = -dz;
            double pz = dx;
            double pl = Math.max(1.0E-6, Math.hypot(px, pz));
            px /= pl;
            pz /= pl;
            double qx = dy * pz;
            double qy = dz * px - dx * pz;
            double qz = -dy * px;
            double c = Math.cos(turn) * off;
            double q = Math.sin(turn) * off;
            double at = begin + (length - begin) * t;
            FireMesh.streak(sink, hx + dx * at + px * c + qx * q, hy + dy * at + qy * q, hz + dz * at + pz * c + qz * q, dx, dy, dz,
                1.0 + 1.0 * FireMesh.rand(seed, 3), 0.085, FireMesh.mix(a ? s.rgbA : s.rgbB, 0xFFFFFF, 0.5), begins * Math.sin(Math.PI * t) * Math.min(1.0, 0.8 * push));
        }
    }

    /** What the storm blows back at a body: torn arcs of air that open on it and rush past, the harder the more it is losing. */
    private static void wind(FireMesh.Sink sink, Scene s, boolean a, double way, double own, double left) {
        double[] feet = a ? s.a : s.b;
        double hard = unit(0.45 - 0.45 * own + 0.4 * ConquerorClashRules.pulse(s.age)) * (0.4 + 0.6 * unit(s.age / 3.0));
        MeetArt.wave(sink, feet[0], feet[1], feet[2], s.lx * way, s.lz * way, 0.25 + 0.6 * hard, s.age + (a ? 0.0 : 1.9), s.might, a ? s.rgbB : s.rgbA, a ? s.coreB : s.coreA, s.seed + (a ? 0 : 91));
    }

    /** With every beat the seam tears a ring out of itself, square to the line between the two, out to the bubble's skin. */
    private static void rings(FireMesh.Sink sink, Scene s, double r, double seam) {
        double since = ConquerorClashRules.beat(s.age);
        double life = 13.0;
        if (since >= life) {
            return;
        }
        double t = since / life;
        double open = 1.0 - Math.pow(1.0 - t, 2.4);
        double off = (seam - 0.5) * 1.6 * r;
        int beat = (int) Math.round(s.age - since);
        for (int ring = 0; ring < 2; ring++) {
            boolean a = ring == 0;
            double way = a ? -1.0 : 1.0;
            int[] lit = GustArt.lit(a ? s.rgbA : s.rgbB, a ? s.coreA : s.coreB);
            double out = r * 0.9 + (s.radius * (0.72 + 0.1 * ring) - r * 0.9) * open;
            for (int i = 0; i < 3; i++) {
                GustArt.torn(sink, s.x + s.ux * (off + way * 0.3), s.y + s.uy * (off + way * 0.3), s.z + s.uz * (off + way * 0.3), s.ux * way, s.uy * way, s.uz * way, out,
                    TURN * (i / 3.0 + FireMesh.rand(s.seed + beat, ring * 5 + i)), TURN * (0.2 + 0.1 * FireMesh.rand(s.seed + beat, ring * 5 + i + 20)), 0.22 * out, 0.12 * out, lit,
                    (0.55 + 0.25 * Math.min(1.0, s.might)) * Math.pow(1.0 - t, 1.3) * Math.min(1.0, since * 0.8), s.seed + beat * 3 + ring * 11 + i);
            }
        }
    }

    /** Dust: under both as the shock takes them, then under whoever is losing with every beat, and under the winner as it bursts. */
    private static void steps(FireMesh.Sink sink, Scene s) {
        for (int side = 0; side < 2; side++) {
            boolean a = side == 0;
            double way = a ? 1.0 : -1.0;
            double[] feet = a ? s.a : s.b;
            int rgb = a ? s.rgbA : s.rgbB;
            int core = a ? s.coreA : s.coreB;
            if (s.eyes == (a ? 1 : -1)) {
                continue;
            }
            if (s.age < SHOCK + MeetArt.KICKS) {
                MeetArt.kick(sink, feet[0], feet[1], feet[2], s.lx * way, s.lz * way, s.age - SHOCK, 0.6, s.might, rgb, core, s.seed + side + 50);
            }
            if (s.age > ConquerorClashRules.INTRO + ConquerorClashRules.BEAT && s.over < 0.0 && way * s.v < -0.2) {
                double since = ConquerorClashRules.beat(s.age);
                MeetArt.kick(sink, feet[0], feet[1], feet[2], s.lx * way, s.lz * way, since, 0.45, s.might, rgb, core, s.seed + side + (int) Math.round(s.age - since));
            }
            if (s.won == (a ? 1 : -1) && s.over > ClashFinale.EXPLODE) {
                MeetArt.kick(sink, feet[0], feet[1], feet[2], s.lx * way, s.lz * way, s.over - ClashFinale.EXPLODE, 0.8, s.might, rgb, core, s.seed + side + 60);
            }
        }
    }

    /**
     * The lightning a will drives into the storm from its open hand on a beat, from A's ({@code a}) or B's, relative to the heart: thicker the more
     * the bar is that side's ({@code own}, -1 to 1). {@code rise} the hand's height over the heart;
     * {@code eyes}: seen with that one's own eyes, it begins further off.
     */
    public static List<Bolt> hands(boolean a, double lx, double lz, double rise, double half, double own, double might, int rim, long number, boolean eyes) {
        double way = a ? 1.0 : -1.0;
        double[] hand = {-lx * way * (half - HAND) - lz * way * SIDE, rise, -lz * way * (half - HAND) + lx * way * SIDE};
        if (eyes) {
            double less = Math.max(0.35, 1.0 - CLEAR / Math.max(1.0, half - HAND));
            hand[0] *= less;
            hand[1] *= less;
            hand[2] *= less;
        }
        List<Bolt> out = new ArrayList<>();
        int n = own > 0.25 ? 3 : 2;
        for (int k = 0; k < n; k++) {
            int seed = (int) (number * 7 + k * 3 + (a ? 0 : 50));
            double[] to = {hand[0] * 0.12 + 1.1 * (FireMesh.rand(seed, 1) - 0.5), 1.4 * (FireMesh.rand(seed, 2) - 0.5), hand[2] * 0.12 + 1.1 * (FireMesh.rand(seed, 3) - 0.5)};
            float wide = (float) ((0.2 + 0.09 * Math.min(1.6, might)) * (1.0 + 0.45 * own) * (k == 0 ? 1.0 : 0.6) * (eyes ? 0.55 : 1.0));
            out.addAll(ConquerorStorm.strike(hand, to, wide, 0.5F, rim, k * 1.3F, 9, 0.5F, number * 13 + k + (a ? 0 : 500)));
        }
        return out;
    }
}

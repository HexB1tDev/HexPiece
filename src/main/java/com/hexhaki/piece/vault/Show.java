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
package com.hexhaki.piece.vault;

import com.hexhaki.piece.ruin.Door;
import com.hexhaki.piece.ruin.Mesh;
import com.hexhaki.piece.ruin.Pieces;
import com.hexhaki.piece.ruin.VaultPlan;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * What moves in the vaults, moment by moment (pure): which sculptures of small blocks a thing is made of, where each of them is, and the
 * light that goes with it. The game (client/vault/VaultPieceRenderer) and the pictures of it draw exactly what is said here.
 */
public final class Show {
    /** What a thing is (VaultPiece). */
    public enum Kind {
        /** One of the four kings; state: the way he looks (0 north, 1 east, 2 south, 3 west). */
        KING(1.1, 3.6),
        /** A mirror on its stand; state: 0 like a slash, 1 like a backslash, seen from above. */
        MIRROR(1.1, 1.4),
        /** A bell, its place where it hangs from; state: how often it has been struck. */
        BELL(1.3, 1.5),
        /** The round stone in the door; which: the relics it asks for ({@link #asks}); state: a bit to each of them in it, {@link #OPENS} once it opens. */
        SEAL(5.0, 5.0),
        /** A relic over its stone; state: 0 there, 1 taken. */
        RELIC(1.0, 2.1),
        /** A ray of light through the points that go with it; which: 0 the mirrors' thin one, 1 a crystal's, 2 daylight. */
        RAY(1.0, 1.0),
        /** What the vault keeps. */
        CROWN(1.4, 1.3),
        /** A plate that has let go. */
        PLATE(3.0, 1.0);

        public final float wide;
        public final float high;

        Kind(double wide, double high) {
            this.wide = (float) wide;
            this.high = (float) high;
        }
    }

    public static final int OPENS = 8;
    /** The ticks the rings of the door turn before it sinks, and those it sinks in. */
    public static final int TURNS = 56;
    public static final int SINKS = 70;
    /** How far it goes down. */
    static final double DOWN = 7.6;
    /** The ticks a king takes to turn a quarter, a mirror to swing over. */
    public static final int KING_TURN = 22;
    public static final int MIRROR_TURN = 9;

    /** What is known of a thing at a moment: its state, the one before, the ticks since it changed (a great many if it never has), and its age. */
    public record Now(int state, int was, double since, double age) {
        public static Now still(int state, double age) {
            return new Now(state, state, 1.0E6, age);
        }
    }

    /** Takes what is to be drawn. Places are blocks from the thing's own place, along the world's axes. */
    public interface Out extends Glow.Faces {
        /** A sculpture: its key ({@link #mesh}), three rows of four from its small blocks to the place; {@code bright}: it is its own lamp. */
        void mesh(String key, double[] m, boolean bright);
    }

    private static final Map<String, Mesh> MESHES = new ConcurrentHashMap<>();

    private Show() {
    }

    // ------------------------------------------------------------------------------------------------------------- the sculptures
    /** The sculpture {@code key} names: a word, its number, the vault's look. Made once; a while's work, so asked for ahead of time and off the game's own thread. */
    public static Mesh mesh(String key) {
        return MESHES.computeIfAbsent(key, Show::made);
    }

    /** The sculpture, if it has been made already. */
    public static Mesh known(String key) {
        return MESHES.get(key);
    }

    private static Mesh made(String key) {
        String[] w = key.split(" ");
        int i = Integer.parseInt(w[1]);
        int look = Integer.parseInt(w[2]);
        return switch (w[0]) {
            case "king" -> Mesh.of(Pieces.king(i, look));
            case "mirror" -> Mesh.of(Pieces.mirror(look));
            case "bell" -> Mesh.of(Pieces.bell(i, look));
            case "clapper" -> Mesh.of(Pieces.clapper(i));
            case "ring" -> Door.ring(i, look);
            case "sign" -> Door.sign(i, look);
            case "relic" -> Mesh.of(Pieces.relic(i));
            case "plinth" -> Mesh.of(Pieces.plinth(3));
            case "crown" -> Mesh.of(Pieces.crown(look));
            case "chip" -> com.hexhaki.piece.ruin.Vaults.chip(look, i);
            case "plate" -> com.hexhaki.piece.ruin.Vaults.plate(look, i);
            case "board", "boardlamp", "boardpaper" -> com.hexhaki.piece.town.BoardArt.made(w[0], i);
            default -> Mesh.of(com.hexhaki.piece.ruin.ColossusParts.part(w[0], i, look));
        };
    }

    /** The three relics a door asks for, as one number. */
    public static int asks(long seed) {
        Relic[] r = Relic.asked(seed);
        return r[0].ordinal() + 6 * r[1].ordinal() + 36 * r[2].ordinal();
    }

    // ------------------------------------------------------------------------------------------------------------- where they are
    static double[] of(double k) {
        return new double[] {k, 0, 0, 0, 0, k, 0, 0, 0, 0, k, 0};
    }

    /** {@code a} after {@code b}. */
    public static double[] then(double[] b, double[] a) {
        double[] m = new double[12];
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 4; c++) {
                m[r * 4 + c] = a[r * 4] * b[c] + a[r * 4 + 1] * b[4 + c] + a[r * 4 + 2] * b[8 + c] + (c == 3 ? a[r * 4 + 3] : 0.0);
            }
        }
        return m;
    }

    public static double[] at(double x, double y, double z) {
        return new double[] {1, 0, 0, x, 0, 1, 0, y, 0, 0, 1, z};
    }

    /** Turned about the axis up (degrees): what looked south looks east. */
    public static double[] yaw(double d) {
        double c = Math.cos(Math.toRadians(d));
        double s = Math.sin(Math.toRadians(d));
        return new double[] {c, 0, s, 0, 0, 1, 0, 0, -s, 0, c, 0};
    }

    /** Turned about the axis to the east (degrees): what looked south looks down. */
    public static double[] pitch(double d) {
        double c = Math.cos(Math.toRadians(d));
        double s = Math.sin(Math.toRadians(d));
        return new double[] {1, 0, 0, 0, 0, c, -s, 0, 0, s, c, 0};
    }

    /** Turned about the axis to the south (degrees): what pointed east points up. */
    public static double[] roll(double d) {
        double c = Math.cos(Math.toRadians(d));
        double s = Math.sin(Math.toRadians(d));
        return new double[] {c, -s, 0, 0, s, c, 0, 0, 0, 0, 1, 0};
    }

    private static double[] all(double[]... in) {
        double[] m = in[0];
        for (int i = 1; i < in.length; i++) {
            m = then(m, in[i]);
        }
        return m;
    }

    /** 0 to 1, slow at both ends. */
    static double ease(double t) {
        double q = Math.max(0.0, Math.min(1.0, t));
        return q * q * (3.0 - 2.0 * q);
    }

    /** The angle that turns what looks south the way {@code way} (0 north, 1 east, 2 south, 3 west). */
    static double way(int way) {
        return (2 - way) * 90.0;
    }

    /** How a mirror is turned: 0 like a slash, seen from above with the north on top, 1 like a backslash. */
    static double slant(int bit) {
        return bit == 0 ? 45.0 : -45.0;
    }

    public static final int[] LIGHT = {0xFFE9B0, 0xFFC48A, 0xA8F4F0};
    static final int DAY = 0xFFF3D2;

    /**
     * Where the light that falls on a thing of {@code kind} is looked for, from its place, along the world's axes: in the open air its face looks
     * into. The brightest of them is its light. (An entity's own is read at its eyes, 0.85 of its height up: for the round door that is in the
     * arch over it, for a bell in the ceiling, and it is always night in stone.)
     */
    public static double[][] lamps(Kind kind, int quarters) {
        double[][] own = switch (kind) {
            case SEAL -> new double[][] {{0, 0, 0.7}, {-2.2, 0, 0.7}, {2.2, 0, 0.7}, {0, -2.2, 0.7}, {0, 2.2, 0.7}, {0, 0, 1.7}};
            case BELL -> new double[][] {{0, -0.8, 0}, {0, -1.8, 0}};
            case MIRROR -> new double[][] {{0, 0.3, 0}, {0, 1.0, 0}};
            case KING -> new double[][] {{0, 0.6, 0}, {0, 1.6, 0}, {0, 2.6, 0}};
            case RELIC -> new double[][] {{0, 0.6, 0}, {0, 1.6, 0}};
            case PLATE -> new double[][] {{0, 0.6, 0}, {0, 1.6, 0}};
            default -> new double[][] {{0, 0.6, 0}};
        };
        double[] turned = yaw(-90.0 * quarters);
        for (int i = 0; i < own.length; i++) {
            own[i] = put(turned, own[i][0], own[i][1], own[i][2]);
        }
        return own;
    }

    /** Everything of a thing of {@code kind}, {@code which} of its kind, in a vault of {@code look}, whose own north is turned {@code quarters} in the world; {@code points}: a ray's. */
    public static void draw(Kind kind, int which, int look, int quarters, Now now, List<double[]> points, Out out) {
        double turned = -90.0 * quarters;
        switch (kind) {
            case KING -> {
                double t = now.since / KING_TURN;
                double back = t < 1.0 ? 90.0 * (1.0 - ease(t)) : 0.0;
                double shake = t < 1.0 ? 0.6 * Math.sin(now.since * 2.9) * (1.0 - t) : 0.0;
                out.mesh("king " + which + " " + look, all(of(Pieces.KING), roll(shake), yaw(way(now.state) + back)), false);
            }
            case MIRROR -> {
                double t = ease(now.since / MIRROR_TURN);
                double a = slant(now.was) + (slant(now.state) - slant(now.was)) * t;
                out.mesh("mirror 0 " + look, all(at(-0.5, -11.0, -0.5), of(Pieces.MIRROR), yaw(a + turned)), false);
            }
            case BELL -> {
                double fade = now.since > 400 ? 0.0 : Math.exp(-now.since / 34.0) * Math.min(1.0, now.since / 2.0);
                double s = 21.0 * fade * Math.sin(now.since * 0.36);
                double c = 34.0 * fade * Math.sin(now.since * 0.36 - 0.9);
                double[] hung = then(at(-0.5, 0, -0.5), of(Pieces.BELL));
                out.mesh("bell " + which + " " + look, all(hung, pitch(s), yaw(turned)), false);
                out.mesh("clapper " + which + " " + look, all(hung, pitch(c), yaw(turned)), false);
                if (fade > 0.05) {
                    double r = 0.9 + 0.09 * now.since;
                    for (int i = 0; i < 10; i++) {
                        double a = Math.PI * 2.0 * i / 10 + which;
                        Glow.mote(out, Math.sin(a) * r, -1.2 + 0.02 * now.since, Math.cos(a) * r, 0.05 + 0.04 * fade, LIGHT[look], fade);
                    }
                }
            }
            case SEAL -> seal(which, look, turned, now, out);
            case RELIC -> {
                out.mesh("plinth 0 0", all(of(Pieces.KING), yaw(turned)), false);
                if (now.state == 0) {
                    double up = 1.72 + 0.07 * Math.sin(now.age * 0.07);
                    out.mesh("relic " + which + " 0", all(of(Pieces.RELIC), yaw(now.age * 1.6), at(0, up, 0)), true);
                    int colour = Relic.values()[which].colour & 0xFFFFFF;
                    Glow.ray(out, new double[] {0, 1.12, 0}, new double[] {0, 2.9, 0}, 0.26, colour, 0.22);
                    for (int i = 0; i < 7; i++) {
                        double q = (now.age * 0.011 + i / 7.0) % 1.0;
                        double a = i * 2.4 + now.age * 0.02;
                        Glow.mote(out, Math.sin(a) * (0.62 - 0.3 * q), 1.15 + 1.5 * q, Math.cos(a) * (0.62 - 0.3 * q), 0.045, colour, Math.sin(Math.PI * q));
                    }
                }
            }
            case CROWN -> {
                double up = 0.75 + 0.08 * Math.sin(now.age * 0.06);
                out.mesh("crown 0 " + look, all(of(Pieces.PRIZE), roll(5.0 * Math.sin(now.age * 0.03)), yaw(now.age * 1.3), at(0, up, 0)), true);
                Glow.ray(out, new double[] {0, 0.05, 0}, new double[] {0, 3.4, 0}, 0.7, LIGHT[look], 0.2);
                for (int i = 0; i < 12; i++) {
                    double q = (now.age * 0.008 + i / 12.0) % 1.0;
                    double a = i * 2.4 - now.age * 0.015;
                    Glow.mote(out, Math.sin(a) * 0.95, 0.1 + 2.0 * q, Math.cos(a) * 0.95, 0.05, DAY, Math.sin(Math.PI * q));
                }
            }
            case PLATE -> {
                double t = Math.max(0.0, now.age - 5.0);
                double y = -0.04 * t * t;
                double shake = now.age < 5.0 ? 0.03 * Math.sin(now.age * 4.0) : 0.0;
                if (y > -VaultPlan.LEVEL.length * 3.0) {
                    out.mesh("plate " + which + " " + look, all(at(-1.5, -1, -1.5), pitch(t * 1.1 * ((which & 1) == 0 ? 1 : -1)), roll(t * 0.7), yaw(turned), at(shake, y, 0)), false);
                }
            }
            default -> ray(which, look, turned, now, points, out);
        }
    }

    /** The round door: its hollows, the relics in them, its rings that turn against each other when the last is in, and its way down. */
    private static void seal(int asks, int look, double turned, Now now, Out out) {
        boolean opens = (now.state & OPENS) != 0;
        int bits = now.state & OPENS - 1;
        int had = opens && (now.was & OPENS) == 0 ? Integer.bitCount(now.was & OPENS - 1) : Integer.bitCount(opens ? bits : now.was & OPENS - 1);
        double third = 120.0 * (had + (Integer.bitCount(bits) - had) * ease((now.since - 6.0) / 20.0));
        double run = opens ? now.since : 0.0;
        double q = opens ? ease((run - 24.0) / (TURNS - 24.0)) : 0.0;
        double sunk = opens ? (run - TURNS) / SINKS : 0.0;
        double y = sunk <= 0.0 ? 0.0 : -DOWN * Math.min(1.0, sunk * sunk * (2.0 - sunk));
        double shake = opens && sunk < 1.0 && run > 24.0 ? 0.025 * Math.sin(run * 3.1) : 0.0;
        if (sunk >= 1.0) {
            return;
        }
        double[] turns = {360.0 * q, third - 720.0 * q, 360.0 * q};
        double[] place = all(yaw(turned), at(0, y, 0));
        for (int i = 0; i < 3; i++) {
            out.mesh("ring " + i + " " + look, all(roll(-turns[i]), at(shake, 0, 0), place), false);
        }
        for (int k = 0; k < Door.SIGNS + 3; k++) {
            boolean own = k >= Door.SIGNS;
            int sign = own ? Door.SIGNS + look : k;
            double[] size = Door.size(sign);
            double a = own ? 60.0 + 120.0 * (k - Door.SIGNS) + turns[1] : 30.0 * k + turns[2];
            out.mesh("sign " + sign + " " + look, all(at(-size[0] / 2, (own ? Door.OWN : Door.SIGNED) - size[1] / 2, Door.RAISED), roll(-a), at(shake, 0, 0), place), false);
        }
        for (int k = 0; k < 3; k++) {
            if ((bits >> k & 1) == 0) {
                continue;
            }
            double[] h = Door.hollow(k);
            boolean fresh = (now.was >> k & 1) == 0;
            double in = fresh ? ease(now.since / 6.0) : 1.0;
            double[] m = all(of(0.066), roll(turns[1]), at(h[0], h[1], Door.LIES + 0.7 * (1.0 - in)), roll(-turns[1]), at(shake, 0, 0), place);
            out.mesh("relic " + asks / (k == 0 ? 1 : k == 1 ? 6 : 36) % 6 + " 0", m, true);
        }
        if (opens && run < TURNS + 24.0) {
            // light in the seams while the rings turn
            double s = Math.min(1.0, run / 24.0) * Math.min(1.0, (TURNS + 24.0 - run) / 24.0);
            for (int i = 0; i < 40; i++) {
                double a = Math.PI * 2.0 * i / 40 + run * 0.03 * ((i & 1) == 0 ? 1 : -1);
                double r = (i & 1) == 0 ? Door.INNER : Door.OUTER;
                double[] at = put(all(place), Math.sin(a) * r, Math.cos(a) * r, Door.FRONT);
                Glow.mote(out, at[0], at[1], at[2], 0.07 + 0.05 * Math.sin(run * 0.4 + i), LIGHT[look], s);
            }
        }
    }

    /** Where (x, y, z) goes. */
    public static double[] put(double[] m, double x, double y, double z) {
        return new double[] {m[0] * x + m[1] * y + m[2] * z + m[3], m[4] * x + m[5] * y + m[6] * z + m[7], m[8] * x + m[9] * y + m[10] * z + m[11]};
    }

    /** How fast light runs here (blocks a tick). */
    static final double RUN = 1.4;

    private static void ray(int which, int look, double turned, Now now, List<double[]> points, Out out) {
        double left = which == 0 ? 1.0E6 : now.age * RUN;
        double half = which == 0 ? 0.075 : which == 1 ? 0.3 : 2.1;
        int colour = which == 2 ? DAY : LIGHT[look];
        double strength = which == 0 ? 0.95 : which == 1 ? 0.7 : 0.34;
        double[] m = yaw(turned);
        for (int i = 1; i < points.size() && left > 0.0; i++) {
            double[] a = put(m, points.get(i - 1)[0], points.get(i - 1)[1], points.get(i - 1)[2]);
            double[] b = put(m, points.get(i)[0], points.get(i)[1], points.get(i)[2]);
            double l = Math.sqrt((b[0] - a[0]) * (b[0] - a[0]) + (b[1] - a[1]) * (b[1] - a[1]) + (b[2] - a[2]) * (b[2] - a[2]));
            if (l < 1.0E-6) {
                continue;
            }
            double q = Math.min(1.0, left / l);
            double[] to = {a[0] + (b[0] - a[0]) * q, a[1] + (b[1] - a[1]) * q, a[2] + (b[2] - a[2]) * q};
            Glow.ray(out, a, to, half, colour, strength);
            int motes = (int) Math.min(60, l * (which == 2 ? 1.6 : 0.8));
            for (int k = 0; k < motes; k++) {
                double t = (k * 0.618 + now.age * (which == 2 ? 0.0006 : 0.004)) % 1.0;
                if (t > q) {
                    continue;
                }
                double w = k * 2.399 + now.age * 0.008;
                double r = half * (0.3 + 0.7 * (k * 0.37 % 1.0)) * (which == 2 ? 1.0 : 1.6);
                double dx = Math.sin(w) * r;
                double dy = Math.cos(w) * r;
                boolean up = Math.abs(b[1] - a[1]) > l * 0.7;
                double[] side = up ? new double[] {dx, 0, dy} : new double[] {dy * (b[2] - a[2]) / l, dx, -dy * (b[0] - a[0]) / l};
                Glow.mote(out, a[0] + (b[0] - a[0]) * t + side[0], a[1] + (b[1] - a[1]) * t + side[1], a[2] + (b[2] - a[2]) * t + side[2], which == 2 ? 0.035 : 0.028, colour, 0.4 + 0.5 * Math.sin(k + now.age * 0.05));
            }
            if (which == 0 && i < points.size() - 1) {
                Glow.mote(out, b[0], b[1], b[2], 0.16, 0xFFFFFF, 0.7);
            }
            left -= l;
        }
        if (which == 1 && left > 0.0 && !points.isEmpty()) {
            double[] b = put(m, points.get(points.size() - 1)[0], points.get(points.size() - 1)[1], points.get(points.size() - 1)[2]);
            Glow.mote(out, b[0], b[1] + 0.1, b[2], 0.6 + 0.1 * Math.sin(now.age * 0.2), colour, 0.6);
        }
    }
}

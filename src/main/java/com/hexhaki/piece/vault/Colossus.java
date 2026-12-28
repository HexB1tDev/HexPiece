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

import java.util.EnumMap;
import java.util.Map;

/**
 * How a vault's guardian moves (pure): a colossus of small blocks, its hips carried on two legs that find the floor by themselves, its hands
 * led where a blow needs them, its elbows and knees only ever bending as a man's do. A pose is a row of numbers; a move is a few poses and
 * the ticks they are reached at. The game and the pictures of it draw the same.
 */
public final class Colossus {
    /** A small block of it (blocks). */
    public static final double UNIT = 0.36;
    /** Where the light that falls on it is looked for, about its feet (blocks): all round it, over the hall's floor and at its waist. */
    public static final double[][] LAMPS = {{5.5, 1.2, 0}, {-5.5, 1.2, 0}, {0, 1.2, 5.5}, {0, 1.2, -5.5}, {3.9, 1.2, 3.9}, {-3.9, 1.2, 3.9}, {3.9, 1.2, -3.9}, {-3.9, 1.2, -3.9},
        {4.0, 4.0, 0}, {-4.0, 4.0, 0}, {0, 4.0, 4.0}, {0, 4.0, -4.0}};
    /** From the ankle to the knee, the ankle over the floor, the knee to the hip, the shoulder to the elbow, the elbow to the hand; how high the hips stand (small blocks). */
    static final double SHIN = 4.5;
    static final double ANKLE = 1.0;
    static final double THIGH = 5.4;
    static final double ARM = 5.4;
    static final double FORE = 5.6;
    static final double HIP = 10.0;
    static final double SHOULDER_X = 6.6;
    static final double SHOULDER_Y = 9.2;
    static final double NECK = 11.0;
    static final double APART = 2.9;
    /** Where its shaft ends under the hand and where its head's middle is over it. */
    public static final double BUTT = -8.0;
    public static final double HEAD = 11.5;

    /** What it does; the ticks that takes, the tick it strikes (-1: it does not), how far that reaches (blocks). */
    public enum Move {
        /** On one knee in the dark, its weapon upright beside it. */
        ASLEEP(0, -1, 0),
        /** The light falls on it: it lifts its head, stands, and roars. */
        WAKES(84, 62, 0),
        /** On its feet: it breathes, or walks. */
        STANDS(0, -1, 0),
        /** Its weapon drawn round it low from right to left. */
        SWEEP(46, 22, 8.2),
        /** Its weapon from over its head into the floor before it. */
        SLAM(52, 27, 9.5),
        /** Its left foot down on whoever stands too close. */
        STOMP(38, 19, 6.5),
        /** The light of its eyes, drawn across the hall. */
        GAZE(80, 26, 22),
        /** A stone out of the floor, thrown. */
        HURL(58, 30, 24),
        /** Broken to one knee, its heart bare. */
        BROKEN(110, -1, 0),
        /** Its light goes out and it falls apart. */
        FALLS(96, -1, 0);

        public final int ticks;
        public final int strikes;
        public final double reach;

        Move(int ticks, int strikes, double reach) {
            this.ticks = ticks;
            this.strikes = strikes;
            this.reach = reach;
        }
    }

    /** The ticks its gaze burns for, once it has begun, and how far to each side it goes (degrees). */
    public static final int GAZES = 40;
    public static final double GAZE_WIDE = 48.0;
    /** The ticks a thrown stone flies. */
    public static final int FLIES = 17;

    // ------------------------------------------------------------------------------------------------------------- a pose
    /** The numbers of a pose. Its left is +x, before it +z. */
    static final int HX = 0;
    static final int HY = 1;
    static final int HZ = 2;
    static final int HIP_PITCH = 3;
    static final int HIP_YAW = 4;
    static final int PITCH = 5;
    static final int YAW = 6;
    static final int ROLL = 7;
    static final int LOOK_DOWN = 8;
    static final int LOOK_LEFT = 9;
    static final int RX = 10;
    static final int RY = 11;
    static final int RZ = 12;
    static final int LX = 13;
    static final int LY = 14;
    static final int LZ = 15;
    static final int WX = 16;
    static final int WY = 17;
    static final int WZ = 18;
    static final int EDGE = 19;
    static final int GRIP = 20;
    static final int GRIP_AT = 21;
    static final int FRX = 22;
    static final int FRY = 23;
    static final int FRZ = 24;
    static final int FLX = 25;
    static final int FLY = 26;
    static final int FLZ = 27;
    /** How its light burns (0 out to 1, more in anger), how far its heart lies bare. */
    static final int GLOW = 28;
    static final int BARE = 29;
    /** How far its right knee and its left are let down behind it, toes under (0 to 1): kneeling. */
    static final int KNEEL_R = 30;
    static final int KNEEL_L = 31;
    /** How far its weapon stands on its butt on the floor, its hand let along the shaft (0 to 1). */
    static final int PLANT = 32;
    static final int N = 33;

    private static final class Key {
        final double at;
        final double[] p;
        /** How this pose is come to: 1 even at both ends, 2 ever faster (a blow), 0 ever slower. */
        final int how;

        Key(double at, double[] p, int how) {
            this.at = at;
            this.p = p;
            this.how = how;
        }
    }

    /** The poses of a move, each begun from the one before it. */
    private static final class Track {
        final java.util.List<Key> keys = new java.util.ArrayList<>();
        private double[] p;

        Track(double[] from) {
            this.p = from.clone();
            this.keys.add(new Key(0, this.p, 1));
        }

        Track to(double at, int how) {
            this.p = this.p.clone();
            this.keys.add(new Key(at, this.p, how));
            return this;
        }

        private Track set(int from, double... v) {
            System.arraycopy(v, 0, this.p, from, v.length);
            return this;
        }

        Track hips(double x, double y, double z, double pitch, double yaw) {
            return this.set(HX, x, y, z, pitch, yaw);
        }

        Track body(double pitch, double yaw, double roll) {
            return this.set(PITCH, pitch, yaw, roll);
        }

        Track head(double down, double left) {
            return this.set(LOOK_DOWN, down, left);
        }

        Track right(double x, double y, double z) {
            return this.set(RX, x, y, z);
        }

        Track left(double x, double y, double z) {
            return this.set(LX, x, y, z).set(GRIP, 0.0);
        }

        /** Its weapon's way from the hand to its head, and how its edge is turned about that. */
        Track arm(double x, double y, double z, double edge) {
            return this.set(WX, x, y, z, edge);
        }

        /** The left hand on the shaft, so far from the right. */
        Track both(double at) {
            return this.set(GRIP, 1.0, at);
        }

        Track feet(double rx, double ry, double rz, double lx, double ly, double lz) {
            return this.set(FRX, rx, ry, rz, lx, ly, lz);
        }

        Track light(double glow, double bare) {
            return this.set(GLOW, glow, bare);
        }

        Track knees(double right, double left) {
            return this.set(KNEEL_R, right, left);
        }

        Track plant(double p) {
            return this.set(PLANT, p);
        }

        /** The pose at {@code t} ticks. */
        double[] at(double t) {
            Key a = this.keys.get(0);
            for (Key b : this.keys) {
                if (t < b.at) {
                    double q = (t - a.at) / (b.at - a.at);
                    q = b.how == 2 ? Math.pow(q, 2.6) : b.how == 0 ? 1.0 - Math.pow(1.0 - q, 2.4) : q * q * (3.0 - 2.0 * q);
                    return mix(a.p, b.p, q);
                }
                a = b;
            }
            return a.p.clone();
        }
    }

    static double[] mix(double[] a, double[] b, double q) {
        double[] m = new double[N];
        for (int i = 0; i < N; i++) {
            m[i] = a[i] + (b[i] - a[i]) * q;
        }
        return m;
    }

    private static final double[] STAND = stand();

    private static double[] stand() {
        double[] p = new double[N];
        Track t = new Track(p);
        t.p = p;
        t.hips(0, 0, 0, 2, -6).body(3, 4, 0).head(4, 0).right(-8.6, 0.4, 3.2).left(8.0, -0.6, 2.4).arm(-0.05, 1.0, 0.10, 0).feet(-0.6, 0, -1.4, 0.8, 0, 1.4).light(1.0, 0.0).plant(1.0);
        return p;
    }

    private static final Map<Move, Track> TRACKS = new EnumMap<>(Move.class);

    static {
        double[] kneel = STAND.clone();
        Track k = new Track(kneel);
        k.p = kneel;
        k.hips(0, -4.6, -0.6, 4, 0).body(16, 0, 0).head(30, 0).right(-8.0, 5.4, 5.4).left(4.8, 0.2, 7.4).arm(0.0, 1.0, -0.26, 0).feet(-0.2, 0, -5.6, 0.8, 0, 3.4).light(0.0, 0.0).knees(1.0, 0.0);
        TRACKS.put(Move.ASLEEP, new Track(kneel));
        TRACKS.put(Move.STANDS, new Track(STAND));
        // it lifts its head as its eyes take fire, gets up off its knee over its forward foot, draws itself up, and roars
        TRACKS.put(Move.WAKES, new Track(kneel).to(12, 1).light(0.35, 0).to(26, 1).head(-6, 0).body(10, 0, 0).light(1.0, 0)
            .to(34, 1).hips(0, -5.0, 1.4, 10, 0).body(20, 0, 0).head(-10, 0).left(5.2, -0.6, 6.4).to(48, 1).hips(0, -0.6, 1.0, 4, 0).body(6, 0, 0).head(2, 0).feet(-0.8, 0, -1.0, 1.0, 0, 2.6).knees(0, 0).left(8.4, -0.6, 2.0).right(-8.6, 1.6, 3.6).arm(0, 1, -0.04, 0)
            .to(56, 1).hips(0, -1.2, -0.4, 0, 0).body(14, 0, 0).head(16, 0).left(6.2, 2.0, 5.2).right(-7.4, 3.4, 5.2).plant(0)
            .to(62, 0).hips(0, 0.1, 0.4, -4, 0).body(-14, 0, 0).head(-22, 0).left(11.4, 5.6, 1.6).right(-11.0, 6.8, 1.4).arm(-0.34, 1, 0.12, 0).light(1.8, 0)
            .to(76, 1).body(-11, 0, 0).head(-18, 0).left(11.0, 5.0, 2.0).to(84, 1));
        end(Move.WAKES);
        // Its head is broader than its arms could ever close over, so both great blows are one-armed: the free arm is held out before it, and flung back
        // against the blow. Turned far to its right, the weapon behind it; the hips lead, the body follows, the head of it comes round last and low.
        TRACKS.put(Move.SWEEP, new Track(STAND).to(8, 1).hips(-0.6, -0.8, -0.4, 4, -22).body(8, -22, 4).head(4, 30).right(-9.6, 3.0, 1.0).arm(-0.75, 0.25, -0.75, 60).plant(0).left(5.6, 4.0, 7.4).feet(-1.6, 0, -2.6, 1.6, 0, 1.6)
            .to(17, 1).hips(-1.2, -1.8, -0.8, 6, -38).body(14, -38, 6).head(2, 46).right(-10.2, 2.0, -1.6).arm(-0.72, -0.12, -0.9, 90).left(4.6, 4.4, 8.0)
            .to(22, 2).hips(0.4, -2.2, 0.6, 8, 4).body(22, 2, 0).head(-4, 0).right(-5.0, 2.0, 8.6).arm(-0.22, -0.5, 1.0, 90).left(8.8, 2.4, 4.6).feet(-1.6, 0, -2.6, 1.8, 0, 2.4)
            .to(27, 0).hips(1.2, -1.8, 0.6, 6, 34).body(14, 46, -4).head(-2, -16).right(-2.0, 2.4, 8.6).arm(1.0, -0.2, 0.35, 90).left(11.0, 2.6, -2.4)
            .to(34, 1).hips(1.0, -1.4, 0.2, 4, 30).body(12, 40, -2)
            .to(40, 1).hips(0.3, -0.7, 0.0, 3, 8).body(7, 14, 0).head(4, -10).right(-6.6, 1.4, 7.6).arm(0.2, 0.5, 1.0, 40).left(9.0, 0.4, 1.0).to(46, 1));
        end(Move.SWEEP);
        // its right arm up beside its head, the weapon hanging behind it, the left pointing at whoever it means; a breath held; then everything down in front of it
        TRACKS.put(Move.SLAM, new Track(STAND).to(8, 1).hips(0, -1.4, -0.4, 8, 0).body(14, 0, 0).head(-4, 0).right(-9.2, 5.4, 6.0).arm(-0.1, 1.0, 0.2, 0).plant(0).left(7.4, 3.4, 6.6).feet(-1.4, 0, -2.2, 1.4, 0, 1.6)
            .to(17, 1).hips(0, 0.2, 0.2, -4, -8).body(-12, -16, 0).head(10, 14).right(-11.4, 16.6, 1.6).arm(-0.12, 0.66, -1.0, 0).left(7.6, 7.6, 8.2)
            .to(22, 1).hips(0, 0.4, 0.2, -6, -12).body(-18, -24, 0).head(14, 20).right(-11.2, 17.2, -0.4).arm(-0.05, 0.3, -1.0, 0).left(7.2, 8.4, 8.2).light(1.3, 0)
            .to(27, 2).hips(0, -3.4, 1.8, 16, 4).body(38, 8, 0).head(-22, -6).right(-4.4, 3.0, 9.0).arm(0.1, -0.1, 1.0, 0).left(11.0, 2.2, -2.2).feet(-1.6, 0, -3.0, 1.6, 0, 3.0)
            .to(30, 0).hips(0, -3.1, 1.6, 15, 4).body(36, 8, 0).to(38, 1)
            .to(45, 1).hips(0, -1.4, 0.8, 8, 0).body(18, 4, 0).head(-6, -2).right(-7.4, 1.6, 7.0).arm(-0.05, 0.7, 0.8, 0).left(9.4, 0.4, 1.2).to(52, 1).light(1, 0));
        end(Move.SLAM);
        // the left knee to its chest, its weight over the right leg, and down
        TRACKS.put(Move.STOMP, new Track(STAND).to(7, 1).plant(0).hips(-1.6, -0.8, 0, 2, 4).body(6, -4, 4).left(9.2, 2.0, 1.6).right(-9.2, 1.6, 2.6).feet(-1.0, 0, 0, 0.6, 0.6, 1.0)
            .to(14, 1).hips(-2.4, 0.2, -0.6, -6, 6).body(-6, -6, 8).head(18, 0).left(11.0, 5.4, 1.0).right(-9.8, 2.4, 2.2).feet(-1.0, 0, 0, 0.4, 7.0, 4.6)
            .to(19, 2).hips(0.6, -2.0, 1.2, 8, -4).body(16, 4, -6).head(6, 0).left(9.6, 0.2, -0.6).right(-9.4, 1.0, 2.4).feet(-1.0, 0, -0.8, 1.4, 0, 3.6)
            .to(23, 0).hips(0.5, -1.7, 1.1, 7, -4).body(14, 4, -5).to(38, 1));
        end(Move.STOMP);
        // head down over its heart, arms drawn in; then the head comes up and the light with it
        TRACKS.put(Move.GAZE, new Track(STAND).to(12, 1).plant(0).hips(0, -1.6, -0.6, 6, 0).body(18, 0, 0).head(26, 0).left(5.4, 3.6, 5.6).right(-8.0, 1.8, 4.2).feet(-2.0, 0, -2.0, 2.0, 0, 1.8).light(0.5, 0)
            .to(21, 1).hips(0, -1.8, -0.8, 6, 0).body(20, 0, 0).head(28, 0).light(1.4, 0)
            .to(26, 2).hips(0, -1.0, 0.6, 2, 0).body(4, 0, 0).head(6, -GAZE_WIDE * 0.55).body(4, -GAZE_WIDE * 0.45, 0).left(10.4, 1.4, -1.0).right(-9.8, 1.8, 2.0).light(2.0, 0)
            .to(26 + GAZES, 3).head(6, GAZE_WIDE * 0.55).body(4, GAZE_WIDE * 0.45, 0).to(80, 1).light(1, 0));
        end(Move.GAZE);
        // the left hand into the floor beside its foot, up with a stone in it, and over
        TRACKS.put(Move.HURL, new Track(STAND).to(10, 1).plant(0).hips(0.6, -4.0, 0.6, 18, 8).body(34, 14, -6).head(-18, -6).left(8.4, -5.0, 6.8).right(-9.4, 2.6, 1.2).feet(-1.4, 0, -2.8, 2.6, 0, 2.6)
            .to(15, 1).hips(0.6, -4.2, 0.6, 18, 8).body(35, 14, -6).left(8.2, -5.4, 6.6)
            .to(25, 1).hips(-0.6, -0.4, -1.2, -6, 26).body(-14, 34, 6).head(10, -44).left(10.8, 13.0, -2.6).right(-9.4, 3.0, 3.6).feet(-1.4, 0, -2.8, 2.6, 0, 1.0)
            .to(30, 2).hips(0.8, -1.6, 1.8, 10, -14).body(20, -24, -6).head(-10, 14).left(6.0, 9.4, 10.2).right(-9.6, 1.0, -0.6).feet(-1.4, 0, -3.0, 2.4, 0, 3.4)
            .to(36, 0).body(28, -30, -6).left(4.0, 3.0, 8.8).to(58, 1));
        end(Move.HURL);
        // struck once too often: back a step, down on its right knee, its hand at its heart
        TRACKS.put(Move.BROKEN, new Track(STAND).to(6, 0).hips(0, -0.8, -2.0, -8, 6).body(-16, 10, -6).head(-14, 14).left(9.6, 5.0, 1.0).right(-10.4, 3.4, 1.6).plant(0).light(0.4, 0.3)
            .to(18, 2).hips(0, -4.6, -0.6, 8, 0).body(22, 6, -4).head(26, 0).right(-8.0, 4.8, 6.0).arm(0.0, 1.0, -0.30, 0).left(3.6, 1.6, 7.8).feet(-0.2, 0, -5.6, 0.8, 0, 3.4).knees(1, 0).plant(1).light(0.5, 1.0)
            .to(30, 0).body(18, 4, -3).head(20, 0).to(60, 1).body(22, 2, -3).head(24, 0).to(88, 1).body(18, 2, -2).light(0.7, 1.0)
            .to(97, 1).hips(0, -2.6, 1.0, 8, 0).body(12, 0, 0).head(0, 0).light(1.2, 0.0).feet(-0.8, 0, -3.0, 1.0, 0, 2.6).knees(0.0, 0).left(8.4, -0.4, 2.4).to(110, 1));
        end(Move.BROKEN);
        // it straightens once more, its arms sink, its knees give, and what held it together lets go (the parts' own fall: fall())
        TRACKS.put(Move.FALLS, new Track(STAND).to(10, 0).hips(0, -0.4, -1.0, -8, 0).body(-16, 0, 0).head(-26, 0).left(11.0, 4.6, 0.8).right(-11.0, 4.8, 0.8).plant(0).light(2.0, 1.0)
            .to(24, 1).body(-8, 0, 0).head(-10, 0).left(9.2, 0.0, 2.0).right(-9.4, 1.0, 2.2).light(0.9, 1.0)
            .to(40, 2).hips(0, -4.8, 0.2, 6, 0).body(16, 0, 0).head(34, 0).left(8.4, -1.4, 3.2).right(-8.6, 0.6, 3.6).feet(-0.6, 0, -5.4, 0.6, 0, -5.4).knees(1, 1).light(0.2, 1.0)
            .to(52, 1).light(0.0, 0.0));
    }

    /** The last pose of {@code m}: it stands again. */
    private static void end(Move m) {
        java.util.List<Key> keys = TRACKS.get(m).keys;
        double[] last = keys.get(keys.size() - 1).p;
        System.arraycopy(STAND, 0, last, 0, N);
    }

    /** The pose of {@code m} at its tick {@code t}, breathing with {@code age}, walking: {@code pace} 0 to 1 of a full stride, {@code step} where in its two steps it is (0 to 1). */
    static double[] pose(Move m, double t, double age, double pace, double step) {
        double[] p = TRACKS.get(m).at(t);
        if (m == Move.STANDS && pace > 0.001) {
            p = mix(p, walk(step), pace);
        }
        double calm = m == Move.ASLEEP ? 0.25 : m == Move.FALLS ? 0.0 : 1.0;
        double b = Math.sin(age * 0.075) * calm;
        p[HY] += 0.14 * b;
        p[PITCH] -= 0.9 * b;
        p[LOOK_DOWN] += 0.7 * b;
        p[LY] += 0.16 * b;
        return p;
    }

    /** How far it comes with one full round of its two steps (blocks). */
    public static final double ROUND = 4.0 * 4.4 * UNIT;

    private static double[] walk(double step) {
        double[] p = STAND.clone();
        double a = step * Math.PI * 2.0;
        double[] r = foot(step);
        double[] l = foot(step + 0.5);
        p[FRX] = -0.4;
        p[FRY] = r[0];
        p[FRZ] = r[1];
        p[FLX] = 0.4;
        p[FLY] = l[0];
        p[FLZ] = l[1];
        p[HY] = -0.75 + 0.42 * Math.cos(2.0 * a);
        p[HX] = 0.9 * Math.sin(a);
        p[HIP_YAW] = -7.0 * Math.cos(a);
        p[HIP_PITCH] = 4.0;
        p[YAW] = 11.0 * Math.cos(a);
        p[PITCH] = 8.0;
        p[ROLL] = -2.5 * Math.sin(a);
        p[LOOK_LEFT] = -4.0 * Math.cos(a);
        p[LX] = 8.0;
        p[LZ] = 2.2 + 3.4 * Math.cos(a);
        p[LY] = -0.2 + 0.7 * Math.abs(Math.cos(a));
        p[RX] = -8.8;
        p[RY] = 1.8 - 0.4 * Math.cos(a);
        p[RZ] = 3.0 - 1.4 * Math.cos(a);
        p[WZ] = 0.22;
        p[PLANT] = 0.0;
        return p;
    }

    /** A foot in the walk: on the floor and carried back with it for half the round, lifted and swung forward for the other. {up, along}. */
    private static double[] foot(double step) {
        double q = step - Math.floor(step);
        if (q < 0.5) {
            return new double[] {0.0, 4.4 - 8.8 * q * 2.0};
        }
        double s = (q - 0.5) * 2.0;
        return new double[] {2.6 * Math.sin(Math.PI * s), -4.4 + 8.8 * s * s * (3.0 - 2.0 * s)};
    }

    // ------------------------------------------------------------------------------------------------------------- where its parts are
    /** The parts, each the word its sculpture goes by and its side (0 right, 1 left). */
    public enum Part {
        HIPS("hips", 0), TORSO("torso", 0), HEAD("skull", 0), ARM_R("arm", 0), FORE_R("fore", 0), ARM_L("arm", 1), FORE_L("fore", 1), THIGH_R("thigh", 0), SHIN_R("shin", 0), FOOT_R("foot", 0), THIGH_L("thigh", 1), SHIN_L("shin", 1), FOOT_L("foot", 1), WEAPON("weapon", 0);

        public final String word;
        public final int side;

        Part(String word, int side) {
            this.word = word;
            this.side = side;
        }

        public String key(int look) {
            return this.word + " " + this.side + " " + look;
        }
    }

    /** What is known of it at a moment, for its picture. */
    public record Now(Move move, double ticks, double age, double pace, double step) {
    }

    /** Every part's place: three rows of four from its small blocks to blocks about its own feet, its face to the south. By {@link Part}'s order; after them {glow, bare}. */
    public static double[][] places(Now now) {
        double[] p = pose(now.move, now.ticks, now.age, now.pace, now.step);
        double[][] out = new double[Part.values().length + 1][];
        double[] hips = Show.then(Show.then(Show.pitch(p[HIP_PITCH]), Show.yaw(p[HIP_YAW])), Show.at(p[HX], HIP + p[HY], p[HZ]));
        double[] waist = Show.put(hips, 0, 0.9, 0);
        double[] torso = Show.then(Show.then(Show.then(Show.roll(p[ROLL]), Show.pitch(p[PITCH])), Show.yaw(p[YAW])), Show.at(waist[0], waist[1], waist[2]));
        out[Part.HIPS.ordinal()] = hips;
        out[Part.TORSO.ordinal()] = torso;
        double[] neck = Show.put(torso, 0, NECK, 0.6);
        out[Part.HEAD.ordinal()] = Show.then(Show.then(Show.pitch(p[LOOK_DOWN] + p[PITCH] * 0.35), Show.yaw(p[LOOK_LEFT] + p[YAW])), Show.at(neck[0], neck[1], neck[2]));
        // the right hand, and what it holds
        double[] right = Show.put(torso, p[RX], p[RY], p[RZ]);
        double[] way = unit(turn(torso, p[WX], p[WY], p[WZ]));
        double[] rs = Show.put(torso, -SHOULDER_X, SHOULDER_Y, 0);
        double[] hand = limb(out, Part.ARM_R, Part.FORE_R, rs, right, elbow(torso, -1, p[RY]), ARM, FORE, -1);
        // upright, its butt never goes through the floor: it is let through the hand instead
        double slide = 0.0;
        if (way[1] > 0.5) {
            slide = -hand[1] / way[1] - BUTT;
            slide = slide > 0.0 ? slide : slide * p[PLANT];
        }
        double[] front = turn(torso, 0, 0, 1);
        double[] held = frame(way, front, new double[] {hand[0] + way[0] * slide, hand[1] + way[1] * slide, hand[2] + way[2] * slide});
        out[Part.WEAPON.ordinal()] = Show.then(Show.yaw(p[EDGE]), held);
        // the left, its own way or on the shaft
        double[] left = Show.put(torso, p[LX], p[LY], p[LZ]);
        double g = p[GRIP];
        for (int i = 0; i < 3; i++) {
            left[i] += (hand[i] + way[i] * p[GRIP_AT] - left[i]) * g;
        }
        limb(out, Part.ARM_L, Part.FORE_L, Show.put(torso, SHOULDER_X, SHOULDER_Y, 0), left, elbow(torso, 1, p[LY] + (p[RY] - p[LY]) * g), ARM, FORE, -1);
        // the legs: from the hips to where the feet stand
        double[] ahead = turn(hips, 0, 0, 1);
        for (int k = 0; k < 2; k++) {
            double side = k == 0 ? -1 : 1;
            double[] hip = Show.put(hips, side * APART, 0, 0);
            double down = p[k == 0 ? KNEEL_R : KNEEL_L];
            double up = p[k == 0 ? FRY : FLY];
            // a foot off the floor hangs its toes; one behind a knee that is down stands on them
            double tip = Math.min(24.0, 7.0 * up) + 62.0 * down;
            double[] ankle = {side * APART + p[k == 0 ? FRX : FLX], up + ANKLE + 1.9 * down, p[k == 0 ? FRZ : FLZ]};
            double[] knee = {ahead[0] + side * 0.16, ahead[1] * 0.4 - 1.4 * down, ahead[2]};
            double[] at = limb(out, k == 0 ? Part.THIGH_R : Part.THIGH_L, k == 0 ? Part.SHIN_R : Part.SHIN_L, hip, ankle, knee, THIGH, SHIN, 1);
            out[(k == 0 ? Part.FOOT_R : Part.FOOT_L).ordinal()] = Show.then(Show.then(Show.pitch(tip), Show.yaw(p[HIP_YAW] * 0.4 + side * 7.0)), Show.at(at[0], at[1], at[2]));
        }
        for (int i = 0; i < Part.values().length; i++) {
            if (now.move == Move.FALLS) {
                out[i] = Show.then(out[i], fall(i, now.ticks, out[i]));
            }
            if (i == Part.WEAPON.ordinal()) {
                out[i] = Show.then(Show.at(-0.5, 0, -0.5), out[i]); // its shaft is one small block thick, about the middle of one
            }
            for (int k = 0; k < 12; k++) {
                out[i][k] *= UNIT;
            }
        }
        out[Part.values().length] = new double[] {p[GLOW], p[BARE]};
        return out;
    }

    /** Fallen apart: each part drops when its turn comes, turns over a little, and lies where it fell, going down into its own dust. */
    private static double[] fall(int part, double t, double[] at) {
        double from = 48.0 + (part * 7 % 12) * 1.3 - Math.min(8.0, at[7] * 0.4);
        double q = t - from;
        if (q <= 0.0) {
            return Show.at(0, 0, 0);
        }
        double drop = Math.min(at[7] - 1.2, 0.11 * q * q);
        double sunk = Math.max(0.0, t - 78.0) * 0.16;
        double side = (part * 5 % 7 - 3) * 0.10 * Math.min(q, 14.0);
        double over = Math.min(q, 14.0) * ((part & 1) == 0 ? 3.4 : -2.8);
        double[] home = Show.at(-at[3], -at[7], -at[11]);
        return Show.then(Show.then(Show.then(home, Show.pitch(over)), Show.roll(over * 0.7)), Show.at(at[3] + side, at[7] - Math.max(0.0, drop) - sunk, at[11] + 0.08 * Math.min(q, 14.0) * (part % 3 - 1)));
    }

    /** Where an elbow goes: down and back while its hand is low, out and forward as the hand goes over the shoulder. */
    private static double[] elbow(double[] torso, int side, double hand) {
        double up = Math.max(0.0, Math.min(1.0, (hand - 6.0) / 9.0));
        return turn(torso, side * (0.75 + 0.35 * up), -0.45, -0.9 + 1.5 * up);
    }

    private static double[] turn(double[] m, double x, double y, double z) {
        return new double[] {m[0] * x + m[1] * y + m[2] * z, m[4] * x + m[5] * y + m[6] * z, m[8] * x + m[9] * y + m[10] * z};
    }

    private static double[] unit(double[] v) {
        double l = Math.max(1.0E-9, Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]));
        return new double[] {v[0] / l, v[1] / l, v[2] / l};
    }

    private static double[] cross(double[] a, double[] b) {
        return new double[] {a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]};
    }

    /** The place of something whose top is to {@code up} and whose front to {@code front} as nearly as that allows, its origin at {@code at}. */
    private static double[] frame(double[] up, double[] front, double[] at) {
        double[] x = cross(up, front);
        if (Math.sqrt(x[0] * x[0] + x[1] * x[1] + x[2] * x[2]) < 0.05) {
            x = cross(up, new double[] {front[1], front[2] + 0.3, front[0]});
        }
        x = unit(x);
        double[] z = cross(x, up);
        return new double[] {x[0], up[0], z[0], at[0], x[1], up[1], z[1], at[1], x[2], up[2], z[2], at[2]};
    }

    /** Two parts from {@code from} to {@code to}, bent at a joint that goes toward {@code pole}; {@code bend}: 1 a knee, its joint to the front of it, -1 an elbow, to the back. Gives where the end is. */
    private static double[] limb(double[][] out, Part first, Part second, double[] from, double[] to, double[] pole, double a, double b, int bend) {
        double[] d = {to[0] - from[0], to[1] - from[1], to[2] - from[2]};
        double l = Math.sqrt(d[0] * d[0] + d[1] * d[1] + d[2] * d[2]);
        double reach = Math.max(Math.abs(a - b) + 1.6, Math.min(a + b - 0.12, l));
        double[] w = unit(d);
        double along = (a * a - b * b + reach * reach) / (2.0 * reach);
        double off = Math.sqrt(Math.max(0.0, a * a - along * along));
        double dot = pole[0] * w[0] + pole[1] * w[1] + pole[2] * w[2];
        double[] side = unit(new double[] {pole[0] - w[0] * dot, pole[1] - w[1] * dot, pole[2] - w[2] * dot});
        double[] joint = {from[0] + w[0] * along + side[0] * off, from[1] + w[1] * along + side[1] * off, from[2] + w[2] * along + side[2] * off};
        double[] end = {from[0] + w[0] * reach, from[1] + w[1] * reach, from[2] + w[2] * reach};
        double[] f = {side[0] * bend, side[1] * bend, side[2] * bend};
        out[first.ordinal()] = frame(unit(new double[] {from[0] - joint[0], from[1] - joint[1], from[2] - joint[2]}), f, from);
        out[second.ordinal()] = frame(unit(new double[] {joint[0] - end[0], joint[1] - end[1], joint[2] - end[2]}), f, joint);
        return end;
    }

    // ------------------------------------------------------------------------------------------------------------- the light and the stones that go with it
    /** What it all burns in: the sun king's champion, the dragon's, the sea's. */
    public static final int[] FIRE = {0xFFC040, 0xFF6A32, 0x6FF0EA};

    /** Where its weapon's head comes down, how far before it (blocks). */
    public static final double BEFORE = 6.6;

    /**
     * What goes with it as it is {@code now}, about its own feet, its face to the south: the swing of its weapon, rings of shock, stones that
     * jump, the light of its eyes, the stone it throws. {@code far}: how far off whoever it aims at is, {@code drop}: how much lower; {@code ray}: how far its gaze gets, sampled across it (GAZES + 1 lengths, or none).
     */
    public static void light(Now now, int look, double far, double drop, double[] ray, Show.Out out) {
        double t = now.ticks;
        int fire = FIRE[look];
        switch (now.move) {
            case SWEEP -> {
                if (t > 17.0 && t < 32.0) {
                    java.util.List<double[]> path = new java.util.ArrayList<>();
                    double to = Math.min(t, 27.0);
                    for (int i = 0; i <= 12; i++) {
                        double at = Math.max(17.0, to - 5.5 + 5.5 * i / 12.0);
                        double[] w = places(new Now(now.move, at, now.age, 0, 0))[Part.WEAPON.ordinal()];
                        double[] in = Show.put(w, 0.5, 6.0, 0.5);
                        double[] end = Show.put(w, 0.5, look == 1 ? 18.5 : 16.0, 0.5);
                        path.add(new double[] {in[0], in[1], in[2], end[0], end[1], end[2]});
                    }
                    Glow.swing(out, path, fire, Math.min(1.0, (t - 17.0) / 3.0) * Math.max(0.0, Math.min(1.0, (32.0 - t) / 5.0)));
                }
            }
            case SLAM -> {
                struck(out, look, t - Move.SLAM.strikes, 0, BEFORE, Move.SLAM.reach, 26);
            }
            case STOMP -> struck(out, look, t - Move.STOMP.strikes, 1.2, 1.4, Move.STOMP.reach, 16);
            case WAKES -> {
                double q = t - Move.WAKES.strikes;
                if (q >= 0.0 && q < 22.0) {
                    for (int i = 0; i < 3; i++) {
                        double r = (q - i * 4.0) * 0.85;
                        if (r > 0.0) {
                            Glow.ring(out, 0, 7.2, 0, r, 0.9, fire, Math.max(0.0, 1.0 - r / 11.0));
                        }
                    }
                }
            }
            case GAZE -> {
                double q = t - Move.GAZE.strikes;
                double[] head = places(now)[Part.HEAD.ordinal()];
                double[] eyes = Show.put(head, 0, 4.0, look == 1 ? 7.5 : 4.0);
                if (q < 0.0 && t > 6.0) {
                    // the light is drawn together before it goes out
                    double g = (t - 6.0) / (Move.GAZE.strikes - 6.0);
                    for (int i = 0; i < 18; i++) {
                        double a = i * 2.399;
                        double b = (i * 0.61 + t * 0.07) % 1.0;
                        double r = 2.6 * (1.0 - b);
                        Glow.mote(out, eyes[0] + Math.sin(a) * r, eyes[1] + Math.cos(a * 1.7) * r * 0.7, eyes[2] + Math.cos(a) * r, 0.05 + 0.1 * b, fire, g * b);
                    }
                    Glow.mote(out, eyes[0], eyes[1], eyes[2], 0.5 * g, fire, 0.6 * g);
                } else if (q >= 0.0 && q < GAZES) {
                    double side = Math.toRadians(gaze(q));
                    double l = Math.min(far, ray == null || ray.length == 0 ? far : ray[Math.max(0, Math.min(ray.length - 1, (int) Math.round(q)))]);
                    double[] to = {Math.sin(side) * l, eyes[1] - (eyes[1] - 0.15) * Math.max(0.0, Math.min(1.0, (l - EYES) / Math.max(1.0, far - EYES))), Math.cos(side) * l};
                    double open = Math.min(1.0, q / 2.0) * Math.min(1.0, (GAZES - q) / 3.0);
                    Glow.ray(out, eyes, to, 0.62 * open + 0.05 * Math.sin(t * 2.1), fire, 1.0);
                    Glow.mote(out, eyes[0], eyes[1], eyes[2], 0.75 * open, fire, 0.8);
                    for (int i = 0; i < 14; i++) {
                        double a = i * 2.399 + (int) t;
                        double b = (i * 0.37 + t * 0.11) % 1.0;
                        Glow.mote(out, to[0] + Math.sin(a) * 1.9 * b, to[1] + 1.7 * b * (1.4 - b), to[2] + Math.cos(a) * 1.9 * b, 0.16 * (1.0 - b) + 0.03, fire, open * (1.0 - b));
                    }
                }
            }
            case HURL -> hurled(now, look, far, drop, out);
            case BROKEN -> {
                if (t > 10.0 && t < 97.0) {
                    double[] heart = Show.put(places(now)[Part.TORSO.ordinal()], 0, 6.4, 3.6);
                    double beat = 0.5 + 0.5 * Math.pow(Math.max(0.0, Math.sin(t * 0.42)), 3.0);
                    Glow.mote(out, heart[0], heart[1], heart[2], 0.55 + 0.35 * beat, fire, 0.75);
                    for (int i = 0; i < 10; i++) {
                        double b = (i * 0.1 + t * 0.03) % 1.0;
                        double a = i * 2.399;
                        Glow.mote(out, heart[0] + Math.sin(a) * 1.5 * b, heart[1] + 1.8 * b, heart[2] + 0.4 + Math.cos(a) * 1.0 * b, 0.09 * (1.0 - b) + 0.02, fire, 1.0 - b);
                    }
                }
            }
            case FALLS -> {
                if (t > 24.0 && t < 60.0) {
                    double[] heart = Show.put(places(now)[Part.TORSO.ordinal()], 0, 6.4, 3.0);
                    double q = (t - 24.0) / 36.0;
                    for (int i = 0; i < 26; i++) {
                        double b = (i / 26.0 + q * 1.6) % 1.0;
                        double a = i * 2.399 + q * 3.0;
                        Glow.mote(out, heart[0] + Math.sin(a) * 2.2 * b, heart[1] + 5.0 * b * q, heart[2] + Math.cos(a) * 2.2 * b, 0.11 * (1.0 - b) + 0.03, fire, (1.0 - b) * (1.0 - q));
                    }
                }
            }
            default -> {
            }
        }
    }

    /** How far before its middle its eyes are, how high (blocks). */
    public static final double EYES = 1.6;
    public static final double EYES_HIGH = 8.9;

    /** The way its gaze looks {@code q} ticks after it began, degrees to its left. */
    public static double gaze(double q) {
        return -GAZE_WIDE + 2.0 * GAZE_WIDE * Math.max(0.0, Math.min(1.0, q / GAZES));
    }

    /** A blow into the floor at (x, z), {@code q} ticks ago: light, two rings that run out as far as it reaches, stones that jump and fall. */
    private static void struck(Show.Out out, int look, double q, double x, double z, double reach, int stones) {
        if (q < 0.0 || q > 26.0) {
            return;
        }
        for (int i = 0; i < 2; i++) {
            double r = 0.5 + (reach - 0.5) * (1.0 - Math.pow(1.0 - Math.min(1.0, Math.max(0.0, q - i * 3.0) / 11.0), 2.0));
            if (q >= i * 3.0) {
                Glow.ring(out, x, 0.06, z, r, 1.5 - 0.6 * i, FIRE[look], Math.max(0.0, 1.0 - (q - i * 3.0) / 13.0));
            }
        }
        if (q < 6.0) {
            Glow.mote(out, x, 0.6, z, 0.6 + 0.4 * q, FIRE[look], 0.8 * (1.0 - q / 6.0));
        }
        for (int i = 0; i < stones; i++) {
            double a = i * 2.399;
            double r = (0.18 + 0.82 * ((i * 0.618) % 1.0)) * reach * 0.62;
            double up = 0.34 + 0.24 * ((i * 0.37) % 1.0);
            double y = up * q - 0.034 * q * q;
            if (y < -0.4) {
                continue;
            }
            double out1 = r + 0.05 * q;
            double size = 0.26 + 0.3 * ((i * 0.73) % 1.0);
            double[] m = Show.then(Show.then(Show.then(Show.at(-0.5, -0.5, -0.5), Show.of(size)), Show.then(Show.pitch(q * (14 + i % 5 * 4)), Show.yaw(i * 67 + q * 9))), Show.at(x + Math.sin(a) * out1, y, z + Math.cos(a) * out1));
            out.mesh("chip " + i % 4 + " " + look, m, false);
        }
    }

    /** Where the stone is thrown from (blocks about its feet), at the tick it leaves the hand. */
    private static double[] hurlFrom() {
        double[] m = places(new Now(Move.HURL, Move.HURL.strikes - 1.0, 0, 0, 0))[Part.FORE_L.ordinal()];
        return Show.put(m, 0, -8.2, 0.6);
    }

    private static void hurled(Now now, int look, double far, double drop, Show.Out out) {
        double t = now.ticks;
        double go = Move.HURL.strikes - 1.0;
        if (t > 13.0 && t < go) {
            double[] m = places(now)[Part.FORE_L.ordinal()];
            out.mesh("boulder 0 " + look, Show.then(Show.at(0, -8.2, 0.6), m), false);
        } else if (t >= go && t < go + FLIES) {
            double q = (t - go) / FLIES;
            double[] from = hurlFrom();
            double y = from[1] + (0.6 - drop - from[1]) * q + 2.6 * 4.0 * q * (1.0 - q);
            out.mesh("boulder 0 " + look, Show.then(Show.then(Show.of(UNIT), Show.pitch(t * 23.0)), Show.at(from[0] * (1.0 - q), y, from[2] + (far - from[2]) * q)), false);
        } else if (t >= go + FLIES) {
            struck(out, look, t - go - FLIES, 0, far, 4.2, 22);
        }
        if (t > 10.0 && t < 24.0) {
            // the floor it was torn from
            for (int i = 0; i < 12; i++) {
                double a = i * 2.399;
                double q = t - 13.0;
                double y = 0.28 * q - 0.034 * q * q;
                if (q > 0.0 && y > -0.3) {
                    double[] m = Show.then(Show.then(Show.at(-0.5, -0.5, -0.5), Show.of(0.2 + 0.03 * (i % 5))), Show.then(Show.pitch(q * 21 + i * 40), Show.at(2.4 + Math.sin(a) * (0.6 + 0.05 * q), y, 2.6 + Math.cos(a) * (0.6 + 0.05 * q))));
                    out.mesh("chip " + i % 4 + " " + look, m, false);
                }
            }
        }
    }
}

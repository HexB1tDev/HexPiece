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
package com.hexhaki.piece.aim;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * A shooting lesson, pure (server/AimServer holds it, client/gun/AimFx plays the sight, both by these rules). First the stance: something about
 * how they stand is wrong, and the player shows them what by touching it. Then five shots at a straw target. The sight goes where the player
 * looks, with a will of its own on top: it sways as they breathe, least at the end of a breath let out, and the player leads it back and tells
 * them when to hold their breath and when to fire. Places on the target are blocks right of and above its middle.
 */
public final class Lesson {
    /** What can be wrong with how they stand, from the ground up, and up to what part of their height it is touched. */
    public enum Fault {
        /** Feet together. */
        FEET(0.28),
        /** Leaning back from it. */
        HIPS(0.52),
        /** The gun hanging, the elbow anywhere. */
        ARMS(0.76),
        /** The face turned away, the eyes shut. */
        HEAD(1.01);

        final double below;

        Fault(double below) {
            this.below = below;
        }

        public int bit() {
            return 1 << this.ordinal();
        }

        public String word() {
            return this.name().toLowerCase(java.util.Locale.ROOT);
        }

        /** Which part is touched at {@code height} of their body (0 the ground, 1 the top of the head). */
        public static Fault at(double height) {
            for (Fault fault : values()) {
                if (height < fault.below) {
                    return fault;
                }
            }
            return HEAD;
        }

        public static Fault byOrdinal(int ordinal) {
            return ordinal >= 0 && ordinal < values().length ? values()[ordinal] : null;
        }
    }

    /** How far a lesson is: how they stand, a shot led and fired, loaded again, over and shown. */
    public enum Phase {
        STANCE, AIM, LOADS, DONE;

        public static Phase byOrdinal(int ordinal) {
            return ordinal >= 0 && ordinal < values().length ? values()[ordinal] : DONE;
        }
    }

    /** The shots of a lesson, and the rings of a target: ten of them, each so wide (blocks). */
    public static final int SHOTS = 5;
    public static final int RINGS = 10;
    public static final double RING = 0.065;
    public static final double FACE = RING * RINGS;
    /** The sight goes no further from the middle than this. */
    public static final double FARTHEST = 2.5;
    /** One breath in and out (ticks), how long one is held with ease, and how soon after that the arms shake for good. */
    static final int BREATH = 76;
    public static final int EASE = 46;
    static final int SHAKES = 26;
    /** How soon the sight follows. */
    static final double FOLLOWS = 0.13;

    private Lesson() {
    }

    /** What is wrong with how one of {@code skill} stands today (bits): most of it at first, hardly anything later on. */
    public static int faults(long seed, int skill) {
        Random random = new Random(seed * 31 + 7);
        int wrong = skill < Marksman.FIRES ? 3 : skill < 30 ? 2 + random.nextInt(2) : skill < 80 ? 1 + random.nextInt(2) : random.nextInt(2);
        List<Fault> left = new ArrayList<>(List.of(Fault.values()));
        int bits = 0;
        for (int i = 0; i < wrong; i++) {
            bits |= left.remove(random.nextInt(left.size())).bit();
        }
        return bits;
    }

    /** What a hit so far from the middle counts: 10 in the middle ring, 1 in the outermost, 0 past it. */
    public static int score(double x, double y) {
        double off = Math.hypot(x, y);
        return off >= FACE ? 0 : RINGS - (int) (off / RING);
    }

    /** How well a lesson went (0 to 1): the shots, and the stance found with so many wrong guesses. */
    public static double well(int points, int guesses) {
        return 0.8 * Math.max(0, Math.min(SHOTS * RINGS, points)) / (SHOTS * RINGS) + 0.2 * Math.max(0.0, 1.0 - 0.25 * guesses);
    }

    /**
     * How their body starts at the {@code shot}-th shot {right, up}: a novice shuts their eyes and jerks the gun, less with every shot, and one
     * who knows how to shoot hardly at all.
     */
    public static double[] flinch(long seed, int shot, int skill) {
        Random random = new Random(seed * 131 + shot * 7919L);
        double by = 0.34 * Math.pow(1.0 - Math.max(0, Math.min(Marksman.BEST, skill)) / (double) Marksman.BEST, 1.3) * (1.0 - 0.14 * Math.min(4, shot));
        double way = random.nextDouble() * Math.PI * 2.0;
        double far = by * (0.35 + 0.65 * random.nextDouble());
        return new double[] {Math.cos(way) * far, Math.sin(way) * far * 0.8 + by * 0.25};
    }

    /** The sight, tick by tick. */
    public static final class Sight {
        private final double[] waves = new double[8];
        private final double sway;
        private double x;
        private double y;
        private double wasX;
        private double wasY;
        private double breath;
        private int held;
        private int tired;
        private int age;

        public Sight(long seed, int shot, int skill) {
            Random random = new Random(seed * 17 + shot * 104729L);
            for (int i = 0; i < this.waves.length; i++) {
                this.waves[i] = random.nextDouble() * Math.PI * 2.0;
            }
            this.sway = 0.17 + 0.62 * Math.pow(1.0 - Math.max(0, Math.min(Marksman.BEST, skill)) / (double) Marksman.BEST, 1.2);
            this.x = this.wasX = 0.9 * Math.cos(this.waves[0]);
            this.y = this.wasY = -1.1; // (it comes up from below)
            this.breath = random.nextDouble() * BREATH;
        }

        /** The player looks at (toX, toY); {@code hold}: they have told them to hold their breath. */
        public void tick(double toX, double toY, boolean hold) {
            this.age++;
            this.wasX = this.x;
            this.wasY = this.y;
            boolean holds = hold && this.tired <= 0;
            if (holds) {
                if (++this.held > EASE + SHAKES) {
                    this.tired = BREATH / 2; // they have to breathe now, whatever they are told
                    this.held = 0;
                }
            } else {
                this.breath = (this.breath + (this.held > 0 || this.tired > 0 ? 1.7 : 1.0)) % BREATH;
                this.held = Math.max(0, this.held - 3);
                this.tired = Math.max(0, this.tired - 1);
            }
            double far = this.sway * this.steady();
            double t = this.age;
            double wx = far * (0.62 * Math.sin(t * 0.061 + this.waves[1]) + 0.38 * Math.sin(t * 0.143 + this.waves[2]));
            double wy = far * (0.55 * Math.sin(t * 0.053 + this.waves[3]) + 0.25 * Math.sin(t * 0.127 + this.waves[4])) + 0.35 * this.sway * (this.lungs() - 0.25);
            double shake = this.held > EASE ? 0.05 * (this.held - EASE) / SHAKES : 0.0;
            wx += shake * Math.sin(t * 1.9);
            wy += shake * Math.cos(t * 2.3);
            this.x += (clamp(toX) + wx - this.x) * FOLLOWS;
            this.y += (clamp(toY) + wy - this.y) * FOLLOWS;
        }

        private static double clamp(double v) {
            return Double.isFinite(v) ? Math.max(-FARTHEST, Math.min(FARTHEST, v)) : 0.0;
        }

        /** How full of air they are (0 at the end of a breath let out, 1). */
        public double lungs() {
            return 0.5 - 0.5 * Math.cos(this.breath / BREATH * Math.PI * 2.0);
        }

        /** How much the sight sways now (1: as they breathe in). */
        public double steady() {
            double by = 0.32 + 0.68 * this.lungs();
            return this.held > 0 && this.tired <= 0 ? by * (this.held <= EASE ? 0.42 : 0.42 + 1.1 * (this.held - EASE) / SHAKES) : by * (this.tired > 0 ? 1.35 : 1.0);
        }

        /** How much of a breath held with ease is left (1 all of it, 0 none, below 0: they shake). */
        public double left() {
            return this.tired > 0 ? 0.0 : 1.0 - this.held / (double) EASE;
        }

        public boolean spent() {
            return this.tired > 0;
        }

        public double x() {
            return this.x;
        }

        public double y() {
            return this.y;
        }

        public double x(double partial) {
            return this.wasX + (this.x - this.wasX) * partial;
        }

        public double y(double partial) {
            return this.wasY + (this.y - this.wasY) * partial;
        }

        public int age() {
            return this.age;
        }
    }
}

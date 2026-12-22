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
package com.hexhaki.piece.bajrang;

import com.hexhaki.piece.ironfist.IronMove;

/**
 * The Bajrang Gun (Gear 5, the Giant's key held with Haki on): its timeline and sizes, the same on the server (server/BajrangGun) and on
 * every client (client/bajrang/BajrangFx). Pure.
 * <p>The user coils ({@link #CROUCH}), leaps {@link #HEIGHT} blocks into the sky ({@link #TOP}) with the right arm thrown up, and the
 * fist balloons overhead ({@link #SWELL}). At {@link #KEYS_FROM} the keys come up: Galaxy Impact's run ({@link #KEYS} arrows, each within
 * its window: ironfist/GalaxyKeys). Every key hit swells the fist further and spreads the Armament coat over it from the knuckles back.
 * The run's end throws it: a perfect run draws the fist back while the last of the Haki pours in ({@link #GATHER}), a broken one throws
 * at once ({@link #SNAP}). The stretched arm then arches up and over the front, stretching further, while the fist at its end rotates
 * slowly and smoothly from pointing up to pointing straight down ({@link #TURN}, {@link #arc}), the knuckles' face level; the fist sinks
 * with the user riding the arch, slowly and perfectly level ({@link #dive}: about a block a tick, gathering speed only near the end), and
 * the blast goes off where it lands, out in front. The user rests on the fist while the blast plays
 * ({@link #HANG}), then the fist shrinks back to a hand and the user floats down ({@link #DOWN}). The server throws the fist by itself at
 * {@link #KEYS_MOST} if no run has ended.
 */
public final class BajrangClock {
    /** S2CUoFx's kind for the Bajrang Gun, and its phases: begun, a key hit, the run's end (the throw), cut short. */
    public static final int FX = 980;
    public static final int BEGUN = 1;
    public static final int HIT = 4;
    public static final int THROWN = 3;
    public static final int CUT = 0;

    public static final int CROUCH = 8;
    public static final int TOP = 30;
    public static final double HEIGHT = 80.0;
    /** How the leap eases out: its first tick's climb is this times the height over the leap's ticks (kept under 9 blocks a tick). */
    public static final double EASE = 2.2;
    /** Ticks the fist takes to balloon once the top is reached. */
    public static final int SWELL = 18;
    public static final int KEYS_FROM = TOP + SWELL + 2;
    public static final int KEYS = IronMove.IMPACT_KEYS;
    public static final int KEYS_MOST = KEYS_FROM + KEYS * IronMove.IMPACT_KEY_WINDOW + 20;
    public static final int GATHER = 16;
    public static final int SNAP = 3;
    /** Ticks the arm takes to arch from overhead (or drawn back) up and over the front, the fist turned slowly to straight down. */
    public static final int TURN = 40;
    /** The arched arm's way at the shoulder (radians from straight up toward the facing), and how much longer it stretches as it arches. */
    public static final double ARCH_START = 0.25;
    public static final double STRETCH = 1.7;
    /** How far the wrist is behind the fist's middle (of its radius: bajrang/BajrangHand.WRIST). */
    public static final double WRIST_BACK = -BajrangHand.WRIST;
    /** The descent's average speed (blocks a tick), and its least and most ticks (a long drop sinks a little faster). */
    public static final double DESCENT = 1.0;
    public static final int DIVE_LEAST = 4;
    public static final int DIVE_MOST = 44;
    /** How much of the descent's speed it starts with (of its average): it gathers the rest on the way down, to land at 2 - this. */
    public static final double SETTLE = 0.55;
    public static final int HANG = 44;
    public static final int HANG_BROKEN = 22;
    public static final int DOWN = 24;

    /** The fist's radius (blocks): a hand's, once ballooned, charged by every key, and a perfect run's once gathered. */
    public static final double HAND = 0.22;
    public static final double FIRST = 4.0;
    public static final double CHARGED = 9.0;
    public static final double FULL = 13.0;
    /** The right shoulder over the feet and out to the side (the player model's right arm pivot). */
    public static final double SHOULDER = 1.375;
    public static final double SHOULDER_SIDE = 0.3125;
    /** The arm's way while the fist is held overhead (radians from straight up toward the facing; less is further back). */
    public static final double HOLD = -0.22;
    /** A perfect run's fist drawn back while the Haki pours in. */
    public static final double BACK = -0.62;
    /** The cooldown after a throw (ticks): the original's ten minutes. */
    public static final int COOLDOWN = 12000;

    private BajrangClock() {
    }

    public static double smooth(double t) {
        double u = t < 0.0 ? 0.0 : t > 1.0 ? 1.0 : t;
        return u * u * (3.0 - 2.0 * u);
    }

    /** A rubber overshoot from 0 to 1: past the mark, back under it, settled. */
    public static double rubber(double u) {
        if (u <= 0.0) {
            return 0.0;
        }
        if (u >= 1.0) {
            return 1.0;
        }
        return 1.0 - Math.exp(-5.5 * u) * Math.cos(9.0 * u) * (1.0 - u);
    }

    /** The feet's height over where the move began, {@code t} ticks in, before the throw: still through the crouch, then the leap. */
    public static double rise(double t) {
        if (t <= CROUCH) {
            return 0.0;
        }
        double u = Math.min(1.0, (t - CROUCH) / (TOP - CROUCH));
        return HEIGHT * (1.0 - Math.pow(1.0 - u, EASE));
    }

    /** The throw's power after a run that hit {@code hits} keys: 1 for all of them, far weaker otherwise (0.35 up to 0.67 at nine). */
    public static double power(int hits) {
        return hits >= KEYS ? 1.0 : 0.35 + 0.35 * Math.max(0, hits) / KEYS;
    }

    public static boolean perfect(double power) {
        return power >= 1.0;
    }

    public static int windup(double power) {
        return perfect(power) ? GATHER : SNAP;
    }

    public static int hang(double power) {
        return perfect(power) ? HANG : HANG_BROKEN;
    }

    /**
     * The fist's radius while the keys run, {@code t} ticks in with {@code hits} keys hit (a fraction while a hit eases in): a hand's
     * until the top, ballooned to {@link #FIRST} over {@link #SWELL} ticks with a rubber overshoot, a step bigger with every key.
     */
    public static double charging(double t, double hits) {
        if (t <= TOP) {
            return HAND;
        }
        double s = rubber((t - TOP) / SWELL);
        return HAND + (FIRST - HAND) * s + (CHARGED - FIRST) * Math.max(0.0, Math.min(1.0, hits / KEYS));
    }

    /** The thrown fist's radius, {@code since} ticks after the run's end: a perfect run's swells to {@link #FULL} as it is gathered. */
    public static double thrown(int hits, double power, double since) {
        double r = FIRST + (CHARGED - FIRST) * Math.max(0.0, Math.min(1.0, hits / (double) KEYS));
        if (!perfect(power)) {
            return r;
        }
        return r + (FULL - r) * rubber(since / GATHER);
    }

    /** The fist's radius where it lands. */
    public static double size(int hits, double power) {
        return thrown(hits, power, 1.0E9);
    }

    /**
     * How far the fist's middle is from the shoulder: the stretched arm (a hand's length unstretched, stretching as the fist swells to
     * nearly twice its own radius, so the fist hangs far out from the body) and the hand behind the knuckles (its wrist ends 1.12 radii
     * behind the middle: bajrang/BajrangHand.WRIST).
     */
    public static double reach(double r) {
        return 0.55 + 2.9 * r;
    }

    /** The arm's length from the shoulder to the wrist, held straight, for a fist of radius {@code r}. */
    public static double arm(double r) {
        return reach(r) - WRIST_BACK * r;
    }

    /**
     * A point along an arm leaving the shoulder at angle {@code start} (radians from straight up toward the facing), its way turning
     * evenly by {@code turn} over its {@code length} (an arc; straight at no turn): {@code s} of the way along, into {@code out}: how far
     * forward and how far up from the shoulder, and the arm's way there.
     */
    public static void arc(double start, double turn, double length, double s, double[] out) {
        double l = length * s;
        double k = turn * s;
        if (Math.abs(k) < 1.0E-6) {
            out[0] = l * Math.sin(start);
            out[1] = l * Math.cos(start);
        } else {
            double radius = l / k;
            out[0] = radius * (Math.cos(start) - Math.cos(start + k));
            out[1] = radius * (Math.sin(start + k) - Math.sin(start));
        }
        out[2] = start + k;
    }

    /** How far in front of the shoulder (out) and how high over it (up) the wrist is once the arm has arched, for a fist of radius r. */
    public static double archOut(double r) {
        double[] p = new double[3];
        arc(ARCH_START, Math.PI - ARCH_START, arm(r) * STRETCH, 1.0, p);
        return p[0];
    }

    public static double archUp(double r) {
        double[] p = new double[3];
        arc(ARCH_START, Math.PI - ARCH_START, arm(r) * STRETCH, 1.0, p);
        return p[1];
    }

    /** How deep the fist sinks into the ground where it lands (of its radius above the ground: its middle at 0.85 r). */
    public static final double SINK = 0.85;

    /**
     * How far the shoulder sinks from the top ({@code shoulderTop}) until a fist of radius {@code r}, hanging straight down from the
     * arched arm's wrist, meets the ground at {@code ground}.
     */
    public static double drop(double shoulderTop, double ground, double r) {
        return Math.max(2.0, shoulderTop + archUp(r) - WRIST_BACK * r - (ground + SINK * r));
    }

    /** The descent's ticks for {@code drop} blocks: about a block a tick, never fewer than {@link #DIVE_LEAST} nor more than {@link #DIVE_MOST}. */
    public static int dive(double drop) {
        return Math.max(DIVE_LEAST, Math.min(DIVE_MOST, (int) Math.ceil(drop / DESCENT)));
    }

    /** How much of the drop is behind the body {@code u} of the way through the descent: slow at first, a little faster as it lands. */
    public static double sunk(double u) {
        double v = u < 0.0 ? 0.0 : u > 1.0 ? 1.0 : u;
        return SETTLE * v + (1.0 - SETTLE) * v * v;
    }

    /** The arm's turn {@code u} of the way through {@link #TURN}: eased in and out, so it comes to rest pointing straight down. */
    public static double turned(double u) {
        return smooth(u);
    }

    /** Ticks from the run's end to the blast. */
    public static int strikes(double power, double drop) {
        return windup(power) + TURN + dive(drop);
    }

    /** Ticks from the run's end to the move's end. */
    public static int after(double power, double drop) {
        return strikes(power, drop) + hang(power) + DOWN;
    }

    /** The blast's radius for a fist of radius {@code r}: three times the fist when perfect, twice otherwise. */
    public static double blast(double r, double power) {
        return r * (perfect(power) ? 3.0 : 2.0);
    }

    /** The blast's damage on a body {@code fall} of the way in from its edge (1 at its middle), before the Nika fruit's own scaling. */
    public static double damage(double power, double fall) {
        return (40.0 + 60.0 * power) * (0.35 + 0.65 * Math.max(0.0, Math.min(1.0, fall)));
    }

    /** The crater's radius and depth (blocks) for a fist of radius {@code r}. */
    public static double crater(double r, double power) {
        return r * (perfect(power) ? 1.15 : 0.8);
    }

    public static double depth(double r, double power) {
        return Math.min(9.0, r * (perfect(power) ? 0.55 : 0.4));
    }

    /** How long the blast's dome takes to reach its edge (ticks). */
    public static int spread(double power) {
        return perfect(power) ? 26 : 14;
    }
}

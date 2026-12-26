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

/**
 * A held Conqueror's release, pure: when each part of it comes (client/haki/ReleaseFx draws it, haki/ReleaseArt its shapes,
 * server/Hurls throws what it takes). While G is held stones break loose of the ground and hang trembling round the releaser. Let go, the
 * will is drawn in for {@link #DRAWN} ticks and goes off: its front races out to the release's radius in {@link #SWEEP} ticks, and
 * everybody in it is thrown and felled as the front reaches them, the near ones first, not all in one instant.
 *
 * <p>Every time here is the scene's own. In the game the scene runs {@link #PACE} times as slow once it goes off, so that the domes are
 * seen going out: {@link #scene} tells where it is so many game ticks after G was let go, {@link #ticks} the other way.
 *
 * <p>Whoever it takes is thrown hard and falls as a body falls ({@link #speed}, {@link #lift}): against a wall they stop
 * (nothing is broken and nobody goes through anything; only the loser of a clash does, ConquerorClash.throwThrough).
 */
public final class ReleaseRules {
    /** The will drawn in before it goes off (ticks): the crunch of the release's clip. */
    public static final int DRAWN = 2;
    /** The front takes so long to its radius (ticks after it goes off). */
    public static final double SWEEP = 12.0;
    /** Drawn for so long (ticks): a weak one, a full one. */
    public static final int LIFE = 46;
    public static final int LIFE_FULL = 74;
    /** The game's ticks to one of the scene's, from the moment it goes off. */
    public static final double PACE = 1.35;
    /** The stones begin to stir once G is held past a tap. */
    public static final int STIRS = ConquerorStun.TAP_TICKS + 1;

    /** Thrown so fast (blocks a tick): the weakest release or the far edge of one, a full one's middle; and so high. */
    static final double SPEED_LEAST = 1.0;
    static final double SPEED_MOST = 2.8;
    static final double LIFT_LEAST = 0.3;
    static final double LIFT_MOST = 0.42;
    /** What the air and the ground take of it a tick, as the game's own bodies have it. */
    public static final double AIR = 0.91;
    public static final double GROUND = 0.6;
    static final double GRAVITY = 0.08;
    static final double FALL = 0.98;
    /** It is over once it goes no faster than this (blocks a tick), or after so many ticks. */
    public static final double STOPS = 0.06;
    public static final int MOST = 60;

    private ReleaseRules() {
    }

    private static double clamp(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }

    /** Where the scene is {@code age} game ticks after G was let go. */
    public static double scene(double age) {
        return age <= DRAWN ? age : DRAWN + (age - DRAWN) / PACE;
    }

    /** The game ticks after G was let go that the scene is at {@code at}. */
    public static int ticks(double at) {
        return at <= DRAWN ? (int) Math.ceil(at - 1.0E-9) : DRAWN + (int) Math.ceil((at - DRAWN) * PACE - 1.0E-9);
    }

    public static int life(double power) {
        return LIFE + (int) Math.round((LIFE_FULL - LIFE) * clamp(power));
    }

    /** How far out the front is {@code age} ticks after G was let go: at once far out, slowing toward {@code radius}. */
    public static double front(double age, double radius) {
        double t = clamp((age - DRAWN) / SWEEP);
        return radius * (1.0 - (1.0 - t) * (1.0 - t));
    }

    /** Ticks after G was let go that the front reaches {@code distance}. */
    public static int arrives(double distance, double radius) {
        double d = clamp(distance / Math.max(1.0, radius));
        return DRAWN + (int) Math.ceil(SWEEP * (1.0 - Math.sqrt(1.0 - d)) - 1.0E-9);
    }

    /** How hard somebody {@code distance} from it is thrown (0 to 1): the fuller the charge and the nearer, the harder. */
    public static double force(double power, double distance, double radius) {
        return (0.15 + 0.85 * clamp(power)) * (1.0 - 0.45 * clamp(distance / Math.max(1.0, radius)));
    }

    /** The throw's speed along the ground (blocks a tick). */
    public static double speed(double force) {
        return SPEED_LEAST + (SPEED_MOST - SPEED_LEAST) * clamp(force);
    }

    /** The throw's speed upward: off the feet, never higher than a jump. */
    public static double lift(double force) {
        return LIFT_LEAST + (LIFT_MOST - LIFT_LEAST) * clamp(force);
    }

    /** The speed upward a tick on. */
    public static double falls(double up) {
        return (up - GRAVITY) * FALL;
    }

    /** How far a throw of that force carries over open ground (blocks), and how high: {far, high}. */
    public static double[] carries(double force) {
        double x = 0.0;
        double y = 0.0;
        double high = 0.0;
        double along = speed(force);
        double up = lift(force);
        for (int t = 0; t < MOST && along > STOPS; t++) {
            x += along;
            y = Math.max(0.0, y + up);
            high = Math.max(high, y);
            along *= y > 0.0 ? AIR : GROUND;
            up = y > 0.0 ? falls(up) : 0.0;
        }
        return new double[] {x, high};
    }

    /** How much of the stones' stir there is: {@code held} ticks into the charge, {@code fills} the ticks it takes to fill (0 to 1). */
    public static double fill(double held, double fills) {
        return clamp((held - STIRS) / Math.max(20.0, fills - STIRS));
    }

    /** The view's shake (degrees at most) as the charge fills: nothing, then a tremor. */
    public static double tremor(double fill) {
        return 0.42 * fill * fill;
    }

    /** The view's shake {@code age} ticks after G was let go, {@code distance} from it: as the front passes over, then dying away. */
    public static double shake(double age, double distance, double radius, double power) {
        double since = age - arrives(Math.min(distance, radius), radius);
        if (since < 0.0 || distance > radius * 1.6) {
            return 0.0;
        }
        double near = 1.0 - 0.7 * clamp(distance / Math.max(1.0, radius * 1.6));
        return (0.9 + 2.3 * clamp(power)) * near * Math.min(1.0, since + 0.4) * Math.exp(-since / 7.0);
    }

    /** The releaser's own view: narrowed as the charge fills, thrown open as it goes off (a share of the field of view, + wider). */
    public static double narrows(double fill) {
        return -0.11 * fill * (2.0 - fill);
    }

    /** The same {@code age} ticks after G was let go of a charge that had filled to {@code fill}: a last squeeze, then wide open, then as before. */
    public static double opens(double age, double fill, double power) {
        double since = age - DRAWN;
        if (since < 0.0) {
            return narrows(fill) * (1.0 + 0.35 * clamp(age / DRAWN));
        }
        return (0.08 + 0.14 * clamp(power)) * Math.min(1.0, since + 0.3) * Math.exp(-since / 6.0);
    }

    /** How far the sky and the world darken round a charge that has filled to {@code fill} (0 to 1): the will gathers, the light goes. */
    public static double gloom(double fill) {
        return 0.35 * clamp(fill);
    }

    /** The same {@code age} ticks after a release of {@code power} was let go: darkest as it goes off, then day again. */
    public static double dusk(double age, double power) {
        return Math.max(0.0, 0.5 * (0.4 + 0.6 * clamp(power)) - Math.max(0.0, age) / 90.0);
    }

    /** How much of that is seen from {@code distance} blocks off something reaching {@code radius}: all of it within, none at twice as far. */
    public static double dims(double distance, double radius) {
        return clamp(2.0 - distance / Math.max(1.0, radius));
    }
}

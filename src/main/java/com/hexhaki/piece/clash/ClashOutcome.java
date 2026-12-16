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
package com.hexhaki.piece.clash;

/**
 * 6.2.6 (THE WILL OF BATTLE, stage 5): what a meeting of two attacks does, by the ratio of their {@link ClashStrength}s (the stronger's
 * over the weaker's, so always 1 or more). Three outcomes, told apart in play and on screen:
 * <ul>
 *   <li><b>Equal</b> (up to {@link #DOMINANT_FROM}): both attacks cancelled, neither takes the other's damage, both recoil a little and
 *       recover in {@link #EQUAL_RECOVERY} ticks (an ordinary M1 clash is over almost at once);</li>
 *   <li><b>Dominant</b> (up to {@link #OVERWHELMING_FROM}): both attacks resolved by the clash; the stronger recoils less and recovers
 *       sooner (a modest positional advantage), the weaker recoils further and may take {@link #residual} 10 to 25% of the winning
 *       attack's damage;</li>
 *   <li><b>Overwhelming</b> (beyond): the stronger stays in control, the weaker attack is overwhelmed, its user launched
 *       ({@link #LAUNCH_SPEED} for {@link #LAUNCH_TICKS} ticks) and down for {@link #DOWN} ticks, taking 30 to 45% of the winning damage,
 *       bounded and never lethal ({@code ClashHooks.residual}); then up and free to act, briefly protected from its winner's follow-ups
 *       ({@link #PROTECT}).</li>
 * </ul>
 * Projectiles: comparable ones dissipate together; a much stronger one goes on only if its kind may ({@code Attack.penetrates}), with
 * what is left of it ({@link #remaining}), and the pair never meets again. Beams that may struggle hold against each other a moment
 * ({@link #struggle}) when they are close. Pure; tested in ClashTests.
 */
public final class ClashOutcome {
    /** The three outcomes (their codes go to the clients). */
    public enum Kind {
        EQUAL, DOMINANT, OVERWHELMING
    }

    public static final double DOMINANT_FROM = 1.15;
    public static final double OVERWHELMING_FROM = 1.75;
    /** Ticks both recover after an equal clash (no new attack meanwhile). */
    public static final int EQUAL_RECOVERY = 6;
    /** A dominant clash's recoveries: the stronger's, the weaker's. */
    public static final int DOMINANT_STRONG = 4;
    public static final int DOMINANT_WEAK = 10;
    /** An overwhelming clash's: the stronger's; the weaker is down this long (ragdolled, then up). */
    public static final int OVERWHELMING_STRONG = 3;
    public static final int DOWN = 24;
    /** How fast (blocks a tick, level) and how long the overwhelmed is launched. */
    public static final double LAUNCH_SPEED = 1.2;
    public static final int LAUNCH_TICKS = 7;
    /** Ticks past its fall an overwhelmed fighter is protected from its winner's follow-ups (ClashHooks.protect). */
    public static final int PROTECT = 12;
    /** Residual damage: a dominant clash's share of the winning attack's damage (at its least and most ratio), an overwhelming one's. */
    public static final double DOMINANT_RESIDUAL_LEAST = 0.10;
    public static final double DOMINANT_RESIDUAL_MOST = 0.25;
    public static final double OVERWHELMING_RESIDUAL_LEAST = 0.30;
    public static final double OVERWHELMING_RESIDUAL_MOST = 0.45;
    /** The ratio at which an overwhelming clash's residual reaches its most. */
    public static final double RESIDUAL_RATIO_MOST = 3.0;
    /** A penetrating projectile goes on only with at least this much of itself left, at most this much. */
    public static final double CONTINUE_LEAST = 0.3;
    public static final double CONTINUE_MOST = 0.8;
    /** Two struggling beams hold this long when even, this long when nearly dominant (ticks). */
    public static final int STRUGGLE_MOST = 30;
    public static final int STRUGGLE_LEAST = 10;

    private ClashOutcome() {
    }

    /** The stronger's strength over the weaker's: 1 or more (finite for any two positive strengths). */
    public static double ratio(double a, double b) {
        double hi = Math.max(1.0E-6, Math.max(a, b));
        double lo = Math.max(1.0E-6, Math.min(a, b));
        return hi / lo;
    }

    public static Kind classify(double ratio) {
        if (ratio < DOMINANT_FROM) {
            return Kind.EQUAL;
        }
        return ratio < OVERWHELMING_FROM ? Kind.DOMINANT : Kind.OVERWHELMING;
    }

    public static Kind of(double a, double b) {
        return classify(ratio(a, b));
    }

    /** 1 when {@code a} wins the clash, -1 when {@code b} does, 0 when it is equal. */
    public static int winner(double a, double b) {
        if (of(a, b) == Kind.EQUAL) {
            return 0;
        }
        return a > b ? 1 : -1;
    }

    /** Ticks a side recovers (no new attack) after a clash of {@code kind}: {@code stronger} its winner (either side of an equal one). */
    public static int recovery(Kind kind, boolean stronger) {
        return switch (kind) {
            case EQUAL -> EQUAL_RECOVERY;
            case DOMINANT -> stronger ? DOMINANT_STRONG : DOMINANT_WEAK;
            case OVERWHELMING -> stronger ? OVERWHELMING_STRONG : DOWN;
        };
    }

    /** How hard a side is pushed back from the meeting point (blocks a tick, along the line between them). */
    public static double push(Kind kind, boolean stronger) {
        return switch (kind) {
            case EQUAL -> 0.35;
            case DOMINANT -> stronger ? 0.15 : 0.6;
            case OVERWHELMING -> stronger ? 0.05 : 0.0; // the weaker is launched instead
        };
    }

    /** How far up a side is lifted with it (blocks a tick). */
    public static double lift(Kind kind, boolean stronger) {
        return switch (kind) {
            case EQUAL -> 0.12;
            case DOMINANT -> stronger ? 0.05 : 0.2;
            case OVERWHELMING -> stronger ? 0.0 : 0.25;
        };
    }

    /** Whether a side is launched and knocked down: only the overwhelmed. */
    public static boolean launched(Kind kind, boolean stronger) {
        return kind == Kind.OVERWHELMING && !stronger;
    }

    /** The share of the winning attack's damage the loser of a clash of {@code ratio} takes (0 for an equal one). */
    public static double residual(double ratio) {
        Kind kind = classify(ratio);
        if (kind == Kind.EQUAL) {
            return 0.0;
        }
        if (kind == Kind.DOMINANT) {
            double t = (ratio - DOMINANT_FROM) / (OVERWHELMING_FROM - DOMINANT_FROM);
            return DOMINANT_RESIDUAL_LEAST + (DOMINANT_RESIDUAL_MOST - DOMINANT_RESIDUAL_LEAST) * clamp(t);
        }
        double t = (ratio - OVERWHELMING_FROM) / (RESIDUAL_RATIO_MOST - OVERWHELMING_FROM);
        return OVERWHELMING_RESIDUAL_LEAST + (OVERWHELMING_RESIDUAL_MOST - OVERWHELMING_RESIDUAL_LEAST) * clamp(t);
    }

    /** The damage the winning attack still deals its loser through a clash of {@code ratio} (before the PvP layer). */
    public static double residualDamage(Attack winner, double ratio) {
        return winner.hit() * residual(ratio) * winner.residual();
    }

    /**
     * What is left of a projectile or beam that won a clash of {@code ratio} (0: it dissipates too): comparable ones both go; a much
     * stronger one goes on only if its kind may, with {@code 1 - 1 / ratio} of itself (at most {@link #CONTINUE_MOST}), never if that is
     * under {@link #CONTINUE_LEAST}.
     */
    public static double remaining(double ratio, boolean penetrates) {
        if (!penetrates || classify(ratio) == Kind.EQUAL) {
            return 0.0;
        }
        double left = Math.min(CONTINUE_MOST, 1.0 - 1.0 / ratio);
        return left < CONTINUE_LEAST ? 0.0 : left;
    }

    /**
     * Ticks two beams that both may struggle hold against each other at {@code ratio}: {@link #STRUGGLE_MOST} when even, down to
     * {@link #STRUGGLE_LEAST} at the edge of overwhelming; none past it (the stronger simply drives through) or for any other pair.
     */
    public static int struggle(double ratio, boolean both) {
        if (!both || ratio >= OVERWHELMING_FROM) {
            return 0;
        }
        double t = (Math.max(1.0, ratio) - 1.0) / (OVERWHELMING_FROM - 1.0);
        return (int) Math.round(STRUGGLE_MOST - (STRUGGLE_MOST - STRUGGLE_LEAST) * t);
    }

    /**
     * Where a struggle holds, as a share of the way between where the two met ({@code 0.5}: where they met) and the weaker's side
     * ({@code 1}), {@code progress} (0 to 1) through it: the stronger's beam presses in by up to half of {@code 1 - 1 / ratio}.
     */
    public static double press(double ratio, double progress) {
        return 0.5 * (1.0 - 1.0 / Math.max(1.0, ratio)) * clamp(progress);
    }

    /**
     * How big a clash looks ({@code ClashRules.power}'s scale, from both attacks' damage), an overwhelming one a third bigger, a dominant
     * one a sixth: what its ring, sparks, frame and sound scale with.
     */
    public static float power(double hitA, double hitB, Kind kind) {
        float base = ClashRules.power(hitA, hitB);
        double k = kind == Kind.OVERWHELMING ? 1.33 : kind == Kind.DOMINANT ? 1.16 : 1.0;
        return (float) Math.min(ClashRules.MOST, base * k);
    }

    static double clamp(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }
}

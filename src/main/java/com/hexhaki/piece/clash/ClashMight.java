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
 * How mighty a clash is: how great <em>both</em> who meet in it are, and what that does to it. Two beginners' fists meet with a crack; two
 * Legends' break the air and heave up the ground. Never who wins ({@link ClashStrength}, {@link ClashOutcome}): only how big the explosion
 * is, how far both are sent back, how hard the ground shakes and how much of it flies.
 * <ul>
 *   <li>a fighter's {@link #greatness}: 0 a beginner, 1 a master with Strength full and the Conqueror's infusion on, more with Legend ranks
 *       (up to {@link #MOST});</li>
 *   <li>a clash's might ({@link #of}): the geometric mean of the two (a Legend that swats a beginner makes no spectacle of it), times how
 *       heavy the two attacks are ({@link #weight}: an M1 has the least of it, an ultimate all);</li>
 *   <li>two Conqueror's wills ({@link #wills}): the same of what each weighs in the contest.</li>
 * </ul>
 * Pure; tested in ClashTests.
 */
public final class ClashMight {
    /** The mightiest a fighter counts as, Legend ranks and all. */
    public static final double MOST = 1.6;
    /** What each doubling of the Haki's points past their cap adds (progress/ProgressRules.legendary: 1 at Legend I, 2 at III, 3 at VII). */
    public static final double LEGEND = 0.15;
    /** From this might on the ground under a clash is heaved up; from {@link #SHAKES} on it shakes. */
    public static final double HEAVES = 0.45;
    public static final double SHAKES = 0.12;
    /** The share of a clash's might its lightest blows have. */
    static final double LIGHTEST = 0.6;
    /** A master's own strength (mastery, Strength and the Conqueror's infusion all full), a beginner's being 1. */
    static final double MASTER = (1.0 + ClashStrength.MASTERY_MOST) * (1.0 + ClashStrength.ATTRIBUTE_MOST) * (1.0 + Attack.Haki.CONQUEROR.bonus);

    private ClashMight() {
    }

    /** How great whoever throws {@code attack} is; {@code legendary}: what their Haki's Legend ranks have brought it (0: none). */
    public static double greatness(Attack attack, double legendary) {
        double own = (1.0 + ClashStrength.mastery(attack.mastery())) * (1.0 + ClashStrength.attribute(attack.attribute())) * (1.0 + attack.haki().bonus);
        // Legend ranks show only through the Haki that has them
        double legend = attack.haki().armed() ? LEGEND * Math.max(0.0, legendary) : 0.0;
        return Math.min(MOST, Math.max(0.0, (own - 1.0) / (MASTER - 1.0)) + legend);
    }

    /** The share of the two fighters' might that attacks of these weights carry: {@link #LIGHTEST} for two M1s, 1 for two ultimates. */
    public static double weight(Attack.Weight a, Attack.Weight b) {
        double heft = ((a.heft + b.heft) / 2.0 - Attack.Weight.LIGHT.heft) / (Attack.Weight.ULTIMATE.heft - Attack.Weight.LIGHT.heft);
        return LIGHTEST + (1.0 - LIGHTEST) * heft;
    }

    /** The might of {@code a} meeting {@code b}, each with what its user's Legend ranks bring. */
    public static float of(Attack a, double legendaryA, Attack b, double legendaryB) {
        return (float) (Math.sqrt(greatness(a, legendaryA) * greatness(b, legendaryB)) * weight(a.weight(), b.weight()));
    }

    /** The might of two Conqueror's wills meeting ({@code willA}, {@code willB}: progress/ProgressRules.will, 1000 a master's). */
    public static double wills(int willA, int willB) {
        double a = Math.min(MOST, Math.max(0, willA) / 1000.0);
        double b = Math.min(MOST, Math.max(0, willB) / 1000.0);
        return Math.sqrt(a * b);
    }

    private static double m(double might) {
        return Math.max(0.0, Math.min(MOST, might));
    }

    /** How many times as big a clash of {@code might} looks: twice and a quarter between two masters. */
    public static double size(double might) {
        return 1.0 + 1.25 * m(might);
    }

    /** How many times as far it sends both back: a little, a third more between two masters. */
    public static double further(double might) {
        return 1.0 + 0.33 * m(might);
    }

    /** How many times as many stones, sparks and clouds it throws. */
    public static double debris(double might) {
        return 1.0 + 1.5 * m(might);
    }

    /** Whether the ground shakes under it, whatever its blows deal. */
    public static boolean shakes(double might) {
        return might >= SHAKES;
    }

    /** The shake of the ground: how far (blocks), how hard and how long (ticks) for a clash of {@code power} and {@code might}. */
    public static double shakeReach(float power, double might) {
        return (4.0 + 2.5 * power) * (1.0 + 1.5 * m(might));
    }

    public static float shakeStrength(float power, double might) {
        return (float) Math.min(1.5, (0.3 + 0.2 * power) * (0.6 + 0.9 * m(might)) + (m(might) >= HEAVES ? 0.15 : 0.0));
    }

    public static int shakeTicks(double might) {
        return 8 + (int) Math.round(12.0 * m(might));
    }

    /** How far from the point the ground is heaved up (blocks), 0 under {@link #HEAVES}: 3 between two masters' heavy blows, under 5 at most. */
    public static double heaved(double might) {
        return m(might) < HEAVES ? 0.0 : 1.4 + 2.0 * m(might);
    }

    /** The Conqueror's: how many times as wide its bubble is, and as far its loser is hurled or both of a draw. */
    public static double bubble(double might) {
        return 1.0 + 0.6 * m(might);
    }

    public static double hurled(double might) {
        return 1.0 + 0.2 * m(might);
    }

    /** ... and how far round the bubble's foot the ground is heaved up when it bursts (of its radius; 0: too weak for it). */
    public static double burst(double might) {
        return m(might) < 0.3 ? 0.0 : 0.32 + 0.16 * m(might);
    }
}

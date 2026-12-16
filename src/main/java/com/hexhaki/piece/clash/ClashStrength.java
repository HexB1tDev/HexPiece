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
 * 6.2.6 (THE WILL OF BATTLE, stage 5): how strong an {@link Attack} is in a clash. Never its raw damage alone: a product of bounded,
 * diminishing factors, each of which can only add so much, so no statistic multiplies without restraint:
 * <ul>
 *   <li>its role ({@link Attack.Weight#heft}, 1 for an M1 to 1.7 for an ultimate) and a small, bounded share of its damage
 *       ({@link #damage}: damage counts, but far less than in a hit);</li>
 *   <li>the user's mastery of what strikes ({@link #mastery}: up to {@link #MASTERY_MOST} more, most of it from the first half);</li>
 *   <li>the user's offensive attribute points ({@link #attribute}: up to {@link #ATTRIBUTE_MOST} more, flattening long before 5,000);</li>
 *   <li>the offensive Haki truly in it, once ({@link Attack.Haki#bonus}: Armament 15%, Ryou 25%, a legitimate Conqueror's infusion
 *       35%; the attack's damage is taken before Haki, so Haki is never counted through damage and clash both);</li>
 *   <li>its charge ({@link #CHARGE_MOST} more at a full one);</li>
 *   <li>the timing of the interception ({@link #TIMING_MOST} more for an attack met right on its strike).</li>
 * </ul>
 * A veteran's ordinary punch contests a beginner's heavy charged move (an equal clash without Haki, a dominant one with Armament); an
 * equally progressed fighter's well-timed full charge overwhelms a plain M1. The same two attacks always weigh the same: no chance.
 */
public final class ClashStrength {
    /** An ordinary blow's damage (the damage factor's middle). */
    public static final double ORDINARY = 5.0;
    /** The damage factor's least and most, and how gently it grows (its exponent). */
    public static final double DAMAGE_LEAST = 0.6;
    public static final double DAMAGE_MOST = 2.0;
    public static final double DAMAGE_CURVE = 0.35;
    public static final double MASTERY_MOST = 0.9;
    /** How fast mastery's share comes (most of it by half mastery). */
    public static final double MASTERY_CURVE = 2.5;
    public static final double ATTRIBUTE_MOST = 0.25;
    /** Attribute points over which its share comes (about two thirds of it by this many). */
    public static final double ATTRIBUTE_SPAN = 1500.0;
    public static final double ATTRIBUTE_CAP = 5000.0;
    public static final double CHARGE_MOST = 0.35;
    public static final double TIMING_MOST = 0.1;

    private ClashStrength() {
    }

    /** How much an attack of {@code hit} damage counts next to an ordinary one: (hit / 5) ^ 0.35, within 0.6 and 2. */
    public static double damage(double hit) {
        double ratio = Math.max(DAMAGE_LEAST, Math.min(DAMAGE_MOST, Math.max(0.0, hit) / ORDINARY));
        return Math.pow(ratio, DAMAGE_CURVE);
    }

    /** Mastery's share (0 to {@link #MASTERY_MOST}), diminishing: steep early, flat late. */
    public static double mastery(double mastery) {
        double m = Math.max(0.0, Math.min(1.0, mastery));
        return MASTERY_MOST * (1.0 - Math.exp(-MASTERY_CURVE * m)) / (1.0 - Math.exp(-MASTERY_CURVE));
    }

    /** The attribute's share (0 to {@link #ATTRIBUTE_MOST}), diminishing over its 5,000 points. */
    public static double attribute(int points) {
        double p = Math.max(0.0, Math.min(ATTRIBUTE_CAP, points));
        return ATTRIBUTE_MOST * (1.0 - Math.exp(-p / ATTRIBUTE_SPAN)) / (1.0 - Math.exp(-ATTRIBUTE_CAP / ATTRIBUTE_SPAN));
    }

    /**
     * The interception's quality (0 to 1) for an attack landing at {@code lands}, met at {@code now}: 1 met right on its strike, less
     * the further from it (a blow still being thrown, or a tick late). A flight's is always 1 (it is met where it is).
     */
    public static double timing(Attack attack, long now) {
        if (attack.category() != Attack.Category.MELEE) {
            return 1.0;
        }
        double off = Math.abs(attack.lands() - now);
        return Math.max(0.0, 1.0 - off / (ClashRules.WINDUP + ClashRules.LATE + 1.0));
    }

    /** The attack's clash strength met at {@code now}. */
    public static double of(Attack attack, long now) {
        return of(attack, timing(attack, now));
    }

    /** The attack's clash strength at an interception of quality {@code timing} (0 to 1). */
    public static double of(Attack attack, double timing) {
        double t = Math.max(0.0, Math.min(1.0, timing));
        return attack.weight().heft * damage(attack.hit()) * (1.0 + mastery(attack.mastery())) * (1.0 + attribute(attack.attribute()))
            * (1.0 + attack.haki().bonus) * (1.0 + CHARGE_MOST * attack.charge()) * (1.0 + TIMING_MOST * t);
    }

    /** The most any attack can be: every factor at its bound (what keeps every ratio finite). */
    public static double most() {
        return Attack.Weight.ULTIMATE.heft * Math.pow(DAMAGE_MOST, DAMAGE_CURVE) * (1.0 + MASTERY_MOST) * (1.0 + ATTRIBUTE_MOST)
            * (1.0 + Attack.Haki.CONQUEROR.bonus) * (1.0 + CHARGE_MOST) * (1.0 + TIMING_MOST);
    }

    /** The least: an M1 of no damage at nothing. */
    public static double least() {
        return Attack.Weight.LIGHT.heft * Math.pow(DAMAGE_LEAST, DAMAGE_CURVE);
    }
}

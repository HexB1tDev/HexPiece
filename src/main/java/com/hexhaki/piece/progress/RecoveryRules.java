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

package com.hexhaki.piece.progress;

/**
 * How a player's health comes back, in numbers (pure, tested; server/Recovery uses them). Minecraft mends one point at a time and pays for each
 * with food, which a bar of hundreds never feels. So besides that: nothing in a fight, a little of the whole bar each second once it is over
 * for {@link #CALM} ticks, and after a minute without one ({@link #REST}) a sixteenth of it a second, up to {@link #MOST} on the bar.
 */
public final class RecoveryRules {
    /** It mends once a second. */
    public static final int EVERY = 20;
    /** Nothing mends this long after any wound (a fall, fire, poison), nor this long after the last blow of a fight, given or taken (ticks). */
    public static final int WOUND = 100;
    public static final int CALM = 200;
    /** A minute without a fight. */
    public static final int REST = 1200;
    /** The share of the whole bar each second: soon after a fight, and at rest. */
    public static final double SLOW = 1.0 / 160.0;
    public static final double FAST = 1.0 / 16.0;
    /** The most of it at once, as the bar shows it. */
    public static final double MOST = 50.0;
    /** Nobody mends hungry: the least food for it. */
    public static final int FED = 7;

    private RecoveryRules() {
    }

    /**
     * What a second brings back of {@code most} health at {@code health}, {@code fight} ticks after the last blow of a fight and {@code wound} after the last
     * wound; {@code shown} times as much stands on the bar (Vitality's toughness: ProgressRules.toughness).
     */
    public static double mends(double health, double most, double shown, long fight, long wound) {
        if (health <= 0.0 || health >= most || fight < CALM || wound < WOUND) {
            return 0.0;
        }
        double share = most * (fight >= REST ? FAST : SLOW);
        return Math.min(most - health, Math.min(share, MOST / Math.max(1.0, shown)));
    }

    /** The health one comes back to the world with: what they left with ({@code kept}; 0: not known), never less than the save gives, never past the bar. */
    public static double returns(double kept, double saved, double most) {
        return saved <= 0.0 ? saved : Math.min(most, Math.max(kept, saved));
    }
}

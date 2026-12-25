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
package com.hexhaki.piece.mind;

/**
 * What a person remembers of somebody they saw do harm (pure): how much of it is left. It fades by half each day; while it is strong they
 * will not have them near, and later they are only wary.
 */
public final class Dread {
    /** A day (ticks): the fright of somebody is half gone after it. */
    static final double HALF = 24000.0;
    /** Of what they saw: a killing, a blow, being struck themselves. */
    public static final double KILLED = 3.0;
    public static final double STRUCK = 1.0;
    public static final double ME = 2.5;
    static final double MOST = 8.0;
    /** From this they keep away and will not talk; from this they are wary. */
    public static final double SHUNS = 1.5;
    public static final double WARY = 0.6;

    private Dread() {
    }

    /** What is left of {@code of} after {@code ticks}. */
    public static double left(double of, long ticks) {
        return ticks <= 0 ? of : of * Math.pow(0.5, ticks / HALF);
    }

    /** What was left with {@code more} on top. */
    public static double more(double left, double more) {
        return Math.min(MOST, left + more);
    }
}

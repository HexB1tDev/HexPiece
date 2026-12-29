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
package com.hexhaki.piece.wanted;

import com.hexhaki.piece.PieceRules;
import com.hexhaki.piece.hexes.HexRules;

/**
 * What a player's bounty is worth to the player who brings them down (pure): a purse of Hexes that grows with the root of the bounty, so that
 * a great name pays more than a small one without ever being a fortune, and a tenth of the bounty on top of the winner's own. The one who
 * fell keeps every berry of theirs. The same head pays the same player once in {@link com.hexhaki.piece.treasure.Shares#REST}, and every
 * other head within that time half as much as the one before it: friends taking turns earn next to nothing.
 */
public final class BountyClaim {
    /** A bounty below this pays nothing: nobody has heard of them. */
    public static final long LEAST = 100_000L;
    /** The Hexes for the first head: this for every root of a berry, so much at most. */
    static final double A_ROOT = 0.3;
    static final long MOST = 20_000L;
    /** What the winner's own bounty rises by: this part of the other's, so much at most. */
    static final double PART = 0.1;
    static final long RISE = 100_000_000L;

    private BountyClaim() {
    }

    private static double again(int before) {
        return Math.pow(0.5, Math.max(0, Math.min(30, before)));
    }

    /** The Hexes for a head of {@code bounty}, {@code before} others brought in not long ago. */
    public static long hexes(long bounty, int before) {
        return bounty < LEAST ? 0L : Math.round(Math.min(MOST, A_ROOT * Math.sqrt(bounty)) * again(before));
    }

    /** What it adds to the winner's own bounty. */
    public static long rise(long bounty, int before) {
        return bounty < LEAST ? 0L : Math.round(Math.min(RISE, PART * bounty) * again(before));
    }

    /** "948 Hexes, and 1,000,000 on your own bounty". */
    public static String said(long hexes, long rise) {
        return HexRules.say(hexes) + (rise > 0L ? ", and " + PieceRules.berries(rise) + " on your own bounty" : "");
    }
}

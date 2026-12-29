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

/** The numbers and the words of the vaults that belong to no one part of them (pure). */
public final class VaultRules {
    public static final String[] TRIAL = {"THE FIRST TRIAL", "THE SECOND TRIAL", "THE THIRD TRIAL"};
    public static final String[] EYE = {"THE FIRST EYE OPENS", "THE SECOND EYE OPENS", "THE THIRD EYE OPENS"};
    /** The ticks between two plates as their way is shown. */
    public static final int STEP = 9;
    /** How many places a relic lies at the door's writing names, for each relic. */
    public static final int HOMES = 2;
    /** Each one's share of what a vault kept in the nearest sea (Hexes), and what beating its guardian is worth in legends' experience. */
    public static final long HEXES = 30_000L;
    public static final double WORTH = 1.5;

    /** The minutes left at which its time is called out. */
    public static final int[] CALLS = {10, 5, 1};

    private VaultRules() {
    }

    /** How many the door still asks for. */
    public static String left(int n) {
        return n == 1 ? "one hollow is left" : n == 2 ? "two hollows are left" : n + " hollows are left";
    }
}

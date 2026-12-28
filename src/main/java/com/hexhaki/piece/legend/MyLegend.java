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
package com.hexhaki.piece.legend;

/** This client's own legend as the server last told it (network/S2CLegend): how deep its Dread goes, what it has beaten, its
 * auras and head effects, and the jewels it wears. Plain data. */
public final class MyLegend {
    /** The depth chosen, and the deepest open. */
    public static int depth;
    public static int open;
    /** The seven beaten once (a bit each, legend/Dread.all), and those beaten at each depth from the first on. */
    public static int first;
    public static int[] beaten = new int[Dread.DEEPEST];
    /** The auras open and those bought (a bit each), and the one worn ("" none). */
    public static int auras;
    public static int bought;
    public static String worn = "";
    /** The head effects open (a bit each), and the one worn ("" none). */
    public static int crests;
    public static String head = "";
    /** The jewels worn (jewel/Wear.pack), as the profile tells them. */
    public static int jewels;
    /** The jewels to wear in the player's own pack, each kind once, the finest first (client/LogbookScreen looks as the page is open). */
    public static java.util.List<com.hexhaki.piece.jewel.Jewel> pack = java.util.List.of();

    /** The named treasure worn (null: none), and those in the player's own pack. */
    public static com.hexhaki.piece.jewel.Trove trove;
    public static java.util.List<com.hexhaki.piece.jewel.Trove> hoard = java.util.List.of();

    private MyLegend() {
    }

    public static void set(int depth, int open, int first, int[] beaten, int auras, int bought, String worn, int crests, String head) {
        MyLegend.depth = depth;
        MyLegend.open = open;
        MyLegend.first = first;
        MyLegend.beaten = java.util.Arrays.copyOf(beaten, Dread.DEEPEST);
        MyLegend.auras = auras;
        MyLegend.bought = bought;
        MyLegend.worn = worn == null ? "" : worn;
        MyLegend.crests = crests;
        MyLegend.head = head == null ? "" : head;
    }

    public static boolean has(Aura a) {
        return (auras & a.bit()) != 0;
    }

    public static boolean has(Crest c) {
        return (crests & c.bit()) != 0;
    }
}

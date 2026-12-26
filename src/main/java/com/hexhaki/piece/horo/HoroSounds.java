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
package com.hexhaki.piece.horo;

/**
 * The Horo Horo no Mi's own sound events ({@code hexhaki:piece.horo.*}, the merged sounds.json; the clips and their mixes:
 * tools/fruit_sounds.py). Ghosts are breath and air: hushed, hollow, never a tune or a wail. Pure: names only (PieceSounds registers them).
 */
public final class HoroSounds {
    private HoroSounds() {
    }

    /** A ghost let go off the palm. */
    public static final String GHOST = "piece.horo.ghost";
    /** Someone passed through by a Negative Hollow: the chill of it, their heart sinking. */
    public static final String DESPAIR = "piece.horo.despair";
    /** Four Mini Hollows let out, whispering. */
    public static final String MINI = "piece.horo.mini";
    /** A Mini Hollow bursting. */
    public static final String POP = "piece.horo.pop";
    /** The Toku Hollow blown up between the hands and nudged off. */
    public static final String TOKU = "piece.horo.toku";
    /** The Toku Hollow filling up, about to go off. */
    public static final String SWELL = "piece.horo.swell";
    /** The Toku Hollow going off. */
    public static final String BOOM = "piece.horo.boom";
    /** The spirit leaving the body, and going back into it. */
    public static final String SPIRIT = "piece.horo.spirit";
    public static final String HOME = "piece.horo.home";
    /** Ghost Network's ghosts going out. */
    public static final String NETWORK = "piece.horo.network";

    /** Every event and its clips (assets/hexhaki/sounds/piece/horo/{clip}.ogg). */
    public static final String[][] EVENTS = {
        {GHOST, "ghost1", "ghost2"}, {DESPAIR, "despair1"}, {MINI, "mini1"}, {POP, "pop1", "pop2"}, {TOKU, "toku1"}, {SWELL, "swell1"}, {BOOM, "boom1"},
        {SPIRIT, "spirit1"}, {HOME, "home1"}, {NETWORK, "network1"},
    };
}

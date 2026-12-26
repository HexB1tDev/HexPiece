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
package com.hexhaki.piece.kuku;

/**
 * The Kuku Kuku no Mi's own sound events ({@code hexhaki:piece.kuku.*}): their clips in sounds/piece/kuku (tools/fruit_sounds.py). Pure:
 * names only (PieceSounds registers them).
 */
public final class KukuSounds {
    private KukuSounds() {
    }

    /** The pan tossed in a flare of its fat. */
    public static final String TOSS = "piece.kuku.toss";
    /** The flare swept across in front of an empty hand. */
    public static final String FLARE = "piece.kuku.flare";
    /** Something is a dish now. */
    public static final String POP = "piece.kuku.pop";
    /** A bite out of a crisp dish, and the last one swallowed. */
    public static final String BITE = "piece.kuku.bite";
    public static final String GULP = "piece.kuku.gulp";
    /** The great dome rushing down, landing on its tray and rattling on the steam under it. */
    public static final String DROP = "piece.kuku.drop";
    public static final String DOME = "piece.kuku.dome";
    /** The dome blown open by its steam. */
    public static final String FEAST = "piece.kuku.feast";

    /** Every event and its clips (assets/hexhaki/sounds/piece/kuku/{clip}.ogg). */
    public static final String[][] EVENTS = {
        {TOSS, "toss1", "toss2"}, {FLARE, "flare1", "flare2"}, {POP, "pop1", "pop2", "pop3"}, {BITE, "bite1", "bite2", "bite3"}, {GULP, "gulp"}, {DROP, "drop"},
        {DOME, "dome"}, {FEAST, "feast"},
    };
}

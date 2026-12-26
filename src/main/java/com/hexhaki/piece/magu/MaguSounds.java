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
package com.hexhaki.piece.magu;

/**
 * The Magu Magu no Mi's sound events ({@code hexhaki:piece.magu.*}, the merged sounds.json): its magma's own recordings in
 * assets/hexhaki/sounds/piece/owner, and what tools/fruit_sounds.py mixes over them into sounds/piece/magu, one clip a blow. Pure: names
 * only (PieceSounds registers them; the bubbling is a loop the client plays while magma is gathered or the ground boils).
 */
public final class MaguSounds {
    private MaguSounds() {
    }

    /** Magma bubbling: a loop (the fist swelling, the ground boiling). */
    public static final String BUBBLE = "piece.magu.bubble";
    /** A magma fist or a stream of magma thrown: a fire whoosh. */
    public static final String WHOOSH = "piece.magu.whoosh";
    /** The giant fist thrown. */
    public static final String FLING = "piece.magu.fling";
    /** The body melted into a stream of magma, running. */
    public static final String FLOW = "piece.magu.flow";
    /** Magma bursting where it lands. */
    public static final String BURST = "piece.magu.burst";
    /** The ground giving way, magma bursting up through it. */
    public static final String ERUPT = "piece.magu.erupt";
    /** The giant fist exploding, the hound's flood, magma raining down after. */
    public static final String BLAST = "piece.magu.blast";
    /** An explosion other moves share (the Mera Mera no Mi's, the warlords', the red dragon's). */
    public static final String BOOM = "piece.magu.boom";
    /** Magma meeting flesh or the ground: a hiss. */
    public static final String SIZZLE = "piece.magu.sizzle";
    /** The hound let loose: a beast's roar through fire. */
    public static final String ROAR = "piece.magu.roar";

    /** Every event, and the clips of its own that it plays (assets/hexhaki/sounds/piece/magu/{clip}.ogg). */
    public static final String[][] EVENTS = {
        {BUBBLE}, {WHOOSH}, {FLING, "fling"}, {FLOW}, {BURST}, {ERUPT, "erupt1", "erupt2"}, {BLAST, "blast1", "blast2"}, {BOOM}, {SIZZLE},
        {ROAR, "hound1", "hound2"},
    };
}

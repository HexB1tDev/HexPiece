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
package com.hexhaki.piece.mera;

/**
 * The Mera Mera no Mi's sound events ({@code hexhaki:piece.mera.*}): one clip a blow, mixed by tools/fruit_sounds.py into sounds/piece/mera;
 * what others share (a fireball let fly, fire put out, flesh burned) plays Minecraft's own (tools/vanilla_sounds.py, MERA). Pure: names
 * only (PieceSounds registers them).
 */
public final class MeraSounds {
    private MeraSounds() {
    }

    /** Fire catching: the arm set alight, the Sun begun. */
    public static final String IGNITE = "piece.mera.ignite";
    /** Fire roaring round a charging arm (a loop while it is held). */
    public static final String ROAR = "piece.mera.roar";
    /** The Sun burning overhead (a loop while it is held). */
    public static final String SUN = "piece.mera.sun";
    /** The fist of fire let go; the Sun thrown. */
    public static final String FIST = "piece.mera.fist";
    /** A lance of fire hurled. */
    public static final String LANCE = "piece.mera.lance";
    /** A fireball let fly (the red dragon's). */
    public static final String SHOOT = "piece.mera.shoot";
    /** The fireflies scattered, and all of them catching alight. */
    public static final String SCATTER = "piece.mera.scatter";
    public static final String LIT = "piece.mera.lit";
    /** The body gone up in flame and come back (Ace). */
    public static final String VANISH = "piece.mera.vanish";
    /** A lance driven into a body. */
    public static final String IMPALE = "piece.mera.impale";
    /** Fire bursting: the fist, a body's lances, where the user vanished. */
    public static final String BLAST = "piece.mera.blast";
    /** The Sun's explosion. */
    public static final String NOVA = "piece.mera.nova";
    /** Fire put out by water (a lance's). */
    public static final String HISS = "piece.mera.hiss";
    /** A hand burned on the body of fire. */
    public static final String SCORCH = "piece.mera.scorch";

    /** Every event, and the clips of its own that it plays (assets/hexhaki/sounds/piece/mera/{clip}.ogg). */
    public static final String[][] EVENTS = {
        {IGNITE, "catch"}, {ROAR, "burn"}, {SUN, "sun"}, {FIST, "fist1", "fist2"}, {LANCE, "lance1", "lance2"}, {SHOOT}, {SCATTER, "scatter"}, {LIT, "lit"},
        {VANISH, "ace"}, {IMPALE, "stab"}, {BLAST, "blast1", "blast2"}, {NOVA, "nova1", "nova2"}, {HISS}, {SCORCH},
    };
}

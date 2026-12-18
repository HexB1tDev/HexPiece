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
 * The Mera Mera no Mi's sound events ({@code hexhaki:piece.mera.*}). As every fruit's, each plays Minecraft's own sounds, pitched and
 * set in sounds.json by tools/vanilla_sounds.py (MERA); its explosions play the explosion every fruit shares (magu/MaguSounds.BOOM).
 * Pure: names only (PieceSounds registers them).
 */
public final class MeraSounds {
    private MeraSounds() {
    }

    /** Fire catching: the arm set alight, a firefly lit. */
    public static final String IGNITE = "piece.mera.ignite";
    /** Fire roaring round a charging arm or the Sun (a loop while it is held). */
    public static final String ROAR = "piece.mera.roar";
    /** A fist of fire, a lance, a fireball let fly. */
    public static final String SHOOT = "piece.mera.shoot";
    /** The fireflies scattered. */
    public static final String SCATTER = "piece.mera.scatter";
    /** The body gone up in flame and come back (Ace). */
    public static final String VANISH = "piece.mera.vanish";
    /** A lance driven into a body. */
    public static final String IMPALE = "piece.mera.impale";
    /** Fire put out by water (a lance's). */
    public static final String HISS = "piece.mera.hiss";
    /** A hand burned on the body of fire. */
    public static final String SCORCH = "piece.mera.scorch";

    /** Every event. */
    public static final String[] ALL = {IGNITE, ROAR, SHOOT, SCATTER, VANISH, IMPALE, HISS, SCORCH};
}

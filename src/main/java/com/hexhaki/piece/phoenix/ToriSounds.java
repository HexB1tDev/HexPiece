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
package com.hexhaki.piece.phoenix;

/**
 * The Tori Tori no Mi, Model: Phoenix's own sound events ({@code hexhaki:piece.tori.*}): their clips in sounds/piece/tori
 * (tools/fruit_sounds.py). The change of form keeps its own two recordings (OwnerSounds). Pure: names only (PieceSounds registers them).
 */
public final class ToriSounds {
    private ToriSounds() {
    }

    /** Fire caught: a wing or a leg lit, a move begun. */
    public static final String CATCH = "piece.tori.catch";
    /** A fire bullet let go. */
    public static final String SHOT = "piece.tori.shot";
    /** Blue Flames' vortex let go. */
    public static final String VORTEX = "piece.tori.vortex";
    /** A blast of the vortex set off. */
    public static final String BURST = "piece.tori.burst";
    /** The flames where a blow lands. */
    public static final String HIT = "piece.tori.hit";
    /** One beat of the wings. */
    public static final String WING = "piece.tori.wing";
    /** The phoenix flung forward, or down at its target. */
    public static final String RUSH = "piece.tori.rush";
    /** The tornado turning (a loop). */
    public static final String TORNADO = "piece.tori.tornado";
    /** The talon's blow. */
    public static final String TALON = "piece.tori.talon";
    /** Morning Sun burning in the beak (a loop, rising with its charge). */
    public static final String BALL = "piece.tori.ball";
    /** Morning Sun let go. */
    public static final String SUN = "piece.tori.sun";
    /** Morning Sun, or the tornado, bursting. */
    public static final String BOOM = "piece.tori.boom";
    /** The phoenix's cry. */
    public static final String CRY = "piece.tori.cry";
    /** The flames that mend. */
    public static final String MEND = "piece.tori.mend";

    /** Every event and its clips (assets/hexhaki/sounds/piece/tori/{clip}.ogg). */
    public static final String[][] EVENTS = {
        {CATCH, "catch"}, {SHOT, "shot1", "shot2"}, {VORTEX, "vortex"}, {BURST, "burst1", "burst2"}, {HIT, "hit1", "hit2"},
        {WING, "wing1", "wing2"}, {RUSH, "rush1", "rush2"}, {TORNADO, "tornado"}, {TALON, "talon"}, {BALL, "ball"}, {SUN, "sun"},
        {BOOM, "boom1", "boom2"}, {CRY, "cry"}, {MEND, "mend"},
    };
}

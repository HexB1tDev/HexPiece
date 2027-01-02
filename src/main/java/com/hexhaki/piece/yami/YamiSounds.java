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
package com.hexhaki.piece.yami;

/**
 * The Yami Yami no Mi's sound events ({@code hexhaki:piece.yami.*}): Minecraft's own sounds of the deep dark, of portals and of the void,
 * each at a pitch and a loudness of its own (tools/vanilla_sounds.py, YAMI). Pure: names only (PieceSounds registers them).
 */
public final class YamiSounds {
    private YamiSounds() {
    }

    /** The dark called into a hand; it breathing and beating there (a loop). */
    public static final String CALL = "piece.yami.call";
    public static final String BREATH = "piece.yami.breath";
    /** An arm of it shot out; closed on somebody; somebody crushed in it. */
    public static final String REACH = "piece.yami.reach";
    public static final String CATCH = "piece.yami.catch";
    public static final String CRUSH = "piece.yami.crush";
    /** The kick that sends them off. */
    public static final String KICK = "piece.yami.kick";
    /** The vortex opened; drawing (a loop); shut. */
    public static final String VORTEX = "piece.yami.vortex";
    public static final String DRAW = "piece.yami.draw";
    public static final String SHUT = "piece.yami.shut";
    /** Something swallowed. */
    public static final String EAT = "piece.yami.eat";
    /** The ground opened; spreading (a loop). */
    public static final String PIT = "piece.yami.pit";
    public static final String SPREAD = "piece.yami.spread";
    /** The Hoard let go; a mass of it landing. */
    public static final String TORRENT = "piece.yami.torrent";
    public static final String MASS = "piece.yami.mass";
    /** Sunk into it, and up again. */
    public static final String SINK = "piece.yami.sink";
    public static final String RISE = "piece.yami.rise";
    /** The maw open, and a blow gone down it. */
    public static final String MAW = "piece.yami.maw";
    public static final String GULP = "piece.yami.gulp";
    /** A dark blow landing. */
    public static final String BURST = "piece.yami.burst";
    /** The ball pressed; thrown; hanging (a loop); gone silent; blown. */
    public static final String PRESS = "piece.yami.press";
    public static final String THROW = "piece.yami.throw";
    public static final String HANG = "piece.yami.hang";
    public static final String SILENCE = "piece.yami.silence";
    public static final String NOVA = "piece.yami.nova";
    /** The dark awake; the sun gone out; the Black World (a loop); the fist closed. */
    public static final String AWAKEN = "piece.yami.awaken";
    public static final String ECLIPSE = "piece.yami.eclipse";
    public static final String WORLD = "piece.yami.world";
    public static final String FIST = "piece.yami.fist";

    /** Every event, and the clips of its own that it plays (none: every one is Minecraft's). */
    public static final String[][] EVENTS = {
        {CALL}, {BREATH}, {REACH}, {CATCH}, {CRUSH}, {KICK}, {VORTEX}, {DRAW}, {SHUT}, {EAT}, {PIT}, {SPREAD}, {TORRENT}, {MASS}, {SINK}, {RISE}, {MAW}, {GULP},
        {BURST}, {PRESS}, {THROW}, {HANG}, {SILENCE}, {NOVA}, {AWAKEN}, {ECLIPSE}, {WORLD}, {FIST},
    };
}

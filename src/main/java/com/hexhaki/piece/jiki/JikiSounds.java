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
package com.hexhaki.piece.jiki;

/**
 * The Jiki Jiki no Mi's own sound events ({@code hexhaki:piece.jiki.*}): their clips in sounds/piece/jiki (tools/fruit_sounds.py), Damned
 * Punk's four recordings in sounds/piece/owner (tools/owner_sounds.py). Iron on iron, never ringing long enough to make a note. Pure: names only
 * (PieceSounds registers them).
 */
public final class JikiSounds {
    private JikiSounds() {
    }

    /** A saw let go. */
    public static final String SAW = "piece.jiki.saw";
    /** A saw biting into a wall. */
    public static final String BITE = "piece.jiki.bite";
    /** A saw through somebody. */
    public static final String CUT = "piece.jiki.cut";
    /** Iron called home. */
    public static final String CALL = "piece.jiki.call";
    /** The ball of scrap thrown. */
    public static final String THROW = "piece.jiki.throw";
    /** It lands and opens into the dynamo. */
    public static final String FIELD = "piece.jiki.field";
    /** The dynamo's strike; a cue in the cannon's charge. */
    public static final String PULSE = "piece.jiki.pulse";
    /** The dynamo drawn in. */
    public static final String CRUSH = "piece.jiki.crush";
    /** And going off. */
    public static final String BLAST = "piece.jiki.blast";
    /** The fist off its arm. */
    public static final String FIST = "piece.jiki.fist";
    /** The fist into somebody. */
    public static final String SLAM = "piece.jiki.slam";
    /** Scrap back on the arm; the arm whole again. */
    public static final String JOIN = "piece.jiki.join";
    /** A shot turned back. */
    public static final String RETURN = "piece.jiki.return";
    /** The boots lit. */
    public static final String BOOTS = "piece.jiki.boots";
    /** The boots burning on (a loop). */
    public static final String JETS = "piece.jiki.jets";
    /** The rock giving way under the beam. */
    public static final String QUAKE = "piece.jiki.quake";
    /** Damned Punk: the charge (a loop), the beam let go, running on (a loop), the explosion. */
    public static final String CHARGE = "piece.jiki.charge";
    public static final String BEAM = "piece.jiki.beam";
    public static final String BEAM_HOLD = "piece.jiki.beam_hold";
    public static final String BURST = "piece.jiki.burst";

    /** Every event and its clips (assets/hexhaki/sounds/piece/jiki/{clip}.ogg). */
    public static final String[][] EVENTS = {
        {SAW, "saw1", "saw2"}, {BITE, "bite"}, {CUT, "cut1", "cut2"}, {CALL, "call"}, {THROW, "throw"}, {FIELD, "field"}, {PULSE, "pulse1", "pulse2"},
        {CRUSH, "crush"}, {BLAST, "blast"}, {FIST, "fist"}, {SLAM, "slam"}, {JOIN, "join1", "join2"}, {RETURN, "return"}, {BOOTS, "boots"}, {JETS, "jets"}, {QUAKE, "quake"},
    };
    /** Damned Punk's recordings, played as they are. */
    public static final String[] PUNK = {CHARGE, BEAM, BEAM_HOLD, BURST};
}

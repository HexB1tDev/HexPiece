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
package com.hexhaki.piece.ito;

/**
 * The Ito Ito no Mi's own sound events ({@code hexhaki:piece.ito.*}): their clips in sounds/piece/ito (tools/fruit_sounds.py). Taut steel
 * and torn air, nothing that rings: a plucked string would make a tune of a fight. Pure: names only (PieceSounds registers them).
 */
public final class ItoSounds {
    private ItoSounds() {
    }

    /** Strings lashing out of the fingers. */
    public static final String SWISH = "piece.ito.swish";
    /** A string bullet shot. */
    public static final String SHOT = "piece.ito.shot";
    /** Strings cutting into somebody. */
    public static final String SLICE = "piece.ito.slice";
    /** Goshikito: the five strings raked down, landing a quarter of a second in. */
    public static final String RAKE = "piece.ito.rake";
    /** Overheat let go: a burning whip. */
    public static final String BURN = "piece.ito.burn";
    /** Overheat exploding where it lands. */
    public static final String BLAST = "piece.ito.blast";
    /** Parasite's threads drawn tight; wounds stitched. */
    public static final String PULL = "piece.ito.pull";
    /** Somebody, or a web, flung away. */
    public static final String FLING = "piece.ito.fling";
    /** The body flung crashing into somebody or a wall. */
    public static final String CRASH = "piece.ito.crash";
    /** Spider's Web drawn out. */
    public static final String WEB = "piece.ito.web";
    /** Something caught in the web. */
    public static final String CAUGHT = "piece.ito.caught";
    /** The Black Knight woven. */
    public static final String WEAVE = "piece.ito.weave";
    /** The Birdcage coming down, and beginning to close. */
    public static final String CAGE = "piece.ito.cage";
    /** A hundred strings snapping apart at once: a knight bursting, the cage shut. */
    public static final String BURST = "piece.ito.burst";
    /** The ground turning to string. */
    public static final String GROUND = "piece.ito.ground";
    /** A spike of string up through somebody. */
    public static final String SPIKE = "piece.ito.spike";
    /** Sky Road: a string caught, a step on one. */
    public static final String STEP = "piece.ito.step";

    /** Every event and its clips (assets/hexhaki/sounds/piece/ito/{clip}.ogg). */
    public static final String[][] EVENTS = {
        {SWISH, "swish1", "swish2", "swish3"}, {SHOT, "shot1", "shot2"}, {SLICE, "slice1", "slice2", "slice3"}, {RAKE, "rake"}, {BURN, "burn"}, {BLAST, "blast"},
        {PULL, "pull"}, {FLING, "fling"}, {CRASH, "crash"}, {WEB, "web"}, {CAUGHT, "caught1", "caught2"}, {WEAVE, "weave"}, {CAGE, "cage"}, {BURST, "burst"},
        {GROUND, "ground"}, {SPIKE, "spike1", "spike2"}, {STEP, "step1", "step2"},
    };
}

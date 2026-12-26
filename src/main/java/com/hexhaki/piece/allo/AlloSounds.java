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
package com.hexhaki.piece.allo;

/**
 * The sounds of the Ryu Ryu no Mi, Model: Allosaurus, its own: the jaws, the tail, the claws, the two voices and the weight of the body
 * (tools/fruit_sounds.py mixes them from input/sounds/ryu). Registered with the rest (PieceSounds).
 */
public final class AlloSounds {
    private AlloSounds() {
    }

    /** The hybrid's jaws snapping shut. */
    public static final String BITE = "piece.ryu.bite";
    /** The beast's jaws closing. */
    public static final String CRUNCH = "piece.ryu.crunch";
    /** The tail swung through the air. */
    public static final String TAIL = "piece.ryu.tail";
    /** A heavy blow of the body landing. */
    public static final String HIT = "piece.ryu.hit";
    /** The claws raking. */
    public static final String CLAW = "piece.ryu.claw";
    /** The hybrid drawing breath. */
    public static final String GROWL = "piece.ryu.growl";
    /** The beast drawing breath. */
    public static final String GROWL_BEAST = "piece.ryu.growl_beast";
    /** The hybrid's roar. */
    public static final String ROAR = "piece.ryu.roar";
    /** The beast's roar. */
    public static final String BELLOW = "piece.ryu.bellow";
    /** The beast's weight coming down on a foot. */
    public static final String STEP = "piece.ryu.step";
    /** A body driven into the ground. */
    public static final String SLAM = "piece.ryu.slam";
    /** Extinction Event's end. */
    public static final String FALL = "piece.ryu.fall";
    /** The body growing into the hybrid or the beast. */
    public static final String MORPH = "piece.ryu.morph";
    /** The body growing back. */
    public static final String BACK = "piece.ryu.back";

    /** Every event and its clips (assets/hexhaki/sounds/piece/ryu/{clip}.ogg). */
    public static final String[][] EVENTS = {
        {BITE, "bite1", "bite2"}, {CRUNCH, "crunch1", "crunch2"}, {TAIL, "tail1", "tail2"}, {HIT, "hit1", "hit2"}, {CLAW, "claw1", "claw2"},
        {GROWL, "growl1"}, {GROWL_BEAST, "growl2"}, {ROAR, "roar1", "roar2"}, {BELLOW, "bellow1", "bellow2"}, {STEP, "step1", "step2"},
        {SLAM, "slam"}, {FALL, "fall"}, {MORPH, "morph"}, {BACK, "back"},
    };
}

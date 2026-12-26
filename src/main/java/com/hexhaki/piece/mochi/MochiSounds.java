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
package com.hexhaki.piece.mochi;

/**
 * The Mochi Mochi no Mi's own sound events ({@code hexhaki:piece.mochi.*}, sounds.json): one for each thing the dough does, HexPiece's own
 * clips (tools/fruit_sounds.py). Pure: names only (PieceSounds registers them).
 */
public final class MochiSounds {
    private MochiSounds() {
    }

    /** A mochi arm shooting out: the punches, the donuts' fists, the lasso thrown. */
    public static final String STRETCH = "piece.mochi.stretch";
    /** A mochi fist landing. */
    public static final String PUNCH = "piece.mochi.punch";
    /** Dough forming, welling up, sticking to someone. */
    public static final String SQUISH = "piece.mochi.squish";
    /** Oblivion's stamp, the dough driven into the ground. */
    public static final String STOMP = "piece.mochi.stomp";
    /** A ton of dough landing: the swing's blow, the storm's last strike. */
    public static final String SLAM = "piece.mochi.slam";
    /** A forearm swelling with pressure. */
    public static final String INFLATE = "piece.mochi.inflate";
    /** A burning fist let go. */
    public static final String FIRE = "piece.mochi.fire";
    /** Grilled dough blowing up. */
    public static final String BOOM = "piece.mochi.boom";
    /** Buzz Cut's ball driven into the ground. */
    public static final String CRASH = "piece.mochi.crash";
    /** Scorching Buzz Cut's slam and its blast. */
    public static final String SCORCH = "piece.mochi.scorch";
    /** The great ball, or the lasso's loop, going by: once a turn. */
    public static final String WHIRL = "piece.mochi.whirl";
    /** The claw bursting out of the ground. */
    public static final String ERUPT = "piece.mochi.erupt";
    /** Oblivion's bun closing over someone, wringing them. */
    public static final String FOLD = "piece.mochi.fold";
    /** The Awakening. */
    public static final String AWAKEN = "piece.mochi.awaken";
    /** The wheel rolling (a loop, held by the client while it rolls). */
    public static final String ROLL = "piece.mochi.roll";

    /** Every event and its clips (assets/hexhaki/sounds/piece/mochi/{clip}.ogg). */
    public static final String[][] EVENTS = {
        {STRETCH, "stretch1", "stretch2"}, {PUNCH, "slap1", "slap2", "slap3"}, {SQUISH, "squish1", "squish2"}, {STOMP, "stomp"},
        {SLAM, "slam"}, {INFLATE, "swell"}, {FIRE, "fire"}, {BOOM, "boom1", "boom2"}, {CRASH, "crash"}, {SCORCH, "scorch"},
        {WHIRL, "whirl1", "whirl2"}, {ERUPT, "erupt"}, {FOLD, "fold"}, {AWAKEN, "awaken"}, {ROLL, "roll"},
    };
}

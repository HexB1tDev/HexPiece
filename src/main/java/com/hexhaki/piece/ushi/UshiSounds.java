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
package com.hexhaki.piece.ushi;

/**
 * The sounds of the Ushi Ushi no Mi, Model: Giraffe, its own: the finger, the fists and the hooves, the blades of air, the square nose fired and
 * the neck drawn in for the cannon, the neck swung, the heel on the ground (tools/fruit_sounds.py mixes them from input/sounds/ushi). Registered
 * with the rest (PieceSounds).
 */
public final class UshiSounds {
    private UshiSounds() {
    }

    /** A finger pistol. */
    public static final String FINGER = "piece.ushi.finger";
    /** An arm or a leg swung. */
    public static final String SWING = "piece.ushi.swing";
    /** A fist landing. */
    public static final String HIT = "piece.ushi.hit";
    /** A heavy blow landing: the cross, the nose, the neck. */
    public static final String HEAVY = "piece.ushi.heavy";
    /** A blade of air leaving the leg. */
    public static final String BLADE = "piece.ushi.blade";
    /** A blade of air through a body. */
    public static final String CUT = "piece.ushi.cut";
    /** The Sky Slicer opened in flight. */
    public static final String OPEN = "piece.ushi.open";
    /** Soru. */
    public static final String SORU = "piece.ushi.soru";
    /** The nose fired. */
    public static final String NOSE = "piece.ushi.nose";
    /** The neck drawn into the body. */
    public static final String DRAW = "piece.ushi.draw";
    /** The Giraffe Cannon. */
    public static final String CANNON = "piece.ushi.cannon";
    /** The neck swung through the air. */
    public static final String NECK = "piece.ushi.neck";
    /** The heel brought down. */
    public static final String HEEL = "piece.ushi.heel";
    /** The change into the hybrid, and back. */
    public static final String GROW = "piece.ushi.grow";
    public static final String SHRINK = "piece.ushi.shrink";

    /** Every event and its clips (assets/hexhaki/sounds/piece/ushi/{clip}.ogg). */
    public static final String[][] EVENTS = {
        {FINGER, "finger1", "finger2"}, {SWING, "swing1", "swing2"}, {HIT, "hit1", "hit2"}, {HEAVY, "heavy1", "heavy2"}, {BLADE, "blade1", "blade2"},
        {CUT, "cut1", "cut2"}, {OPEN, "open"}, {SORU, "soru1", "soru2"}, {NOSE, "nose1", "nose2"}, {DRAW, "draw"}, {CANNON, "cannon"},
        {NECK, "neck1", "neck2"}, {HEEL, "heel1", "heel2"}, {GROW, "grow"}, {SHRINK, "shrink"},
    };
}

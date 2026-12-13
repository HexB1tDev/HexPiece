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
package com.hexhaki.piece.ironfist;

/**
 * 3.5.8: Iron Fist's sound events ({@code hexhaki:piece.iron.*}, the merged sounds.json). 6.0.5: every clip is HexPiece's own sound
 * effect, created for the mod by HexB1tDev (sounds/piece/fight, tools/fight_sounds.py): punches light and heavy with their bass boosted,
 * the Armament fist's iron-hard clang, a swing, the cannonball caught and hurled, explosions, the ground smashed, a body slammed down,
 * the rumble after, a charge of Haki, a leap. Pure: names only (PieceSounds registers them).
 */
public final class IronSounds {
    private IronSounds() {
    }

    /** A punch thrown through the air. */
    public static final String SWING = "piece.iron.swing";
    /** A fist landing hard. */
    public static final String PUNCH = "piece.iron.punch";
    /** A fist landing with everything behind it: the string's last, Meteor Fist's, Galaxy Impact's. */
    public static final String HEAVY = "piece.iron.heavy";
    /** A fist coated with Armament Haki landing. */
    public static final String HAKI = "piece.iron.haki";
    /** The iron cannonball taken in the hand. */
    public static final String IRON = "piece.iron.iron";
    /** The cannonball hurled. */
    public static final String THROW = "piece.iron.throw";
    /** An explosion (the cannonball's, the barrage's last punch, Galaxy Impact's). */
    public static final String BOOM = "piece.iron.boom";
    /** Haki gathered into a fist. */
    public static final String CHARGE = "piece.iron.charge";
    /** A devastating blow: the ground and the air broken. */
    public static final String SMASH = "piece.iron.smash";
    /** A burst of speed, a leap. */
    public static final String DASH = "piece.iron.dash";
    /** A body thrown into the ground. */
    public static final String SLAM = "piece.iron.slam";
    /** The ground rumbling. */
    public static final String RUMBLE = "piece.iron.rumble";

    /** Every event and its clips (assets/hexhaki/sounds/piece/{clip}.ogg: a folder and a name). */
    public static final String[][] EVENTS = {
        {SWING, "fight/whoosh1", "fight/whoosh2", "fight/whoosh3", "fight/whoosh4"},
        {PUNCH, "fight/punch1", "fight/punch2", "fight/punch3", "fight/punch4"},
        {HEAVY, "fight/punch_heavy1", "fight/punch_heavy2", "fight/punch_heavy3"},
        {HAKI, "fight/haki_hit1", "fight/haki_hit2", "fight/haki_hit3"},
        {IRON, "fight/catch1"}, {THROW, "fight/throw1", "fight/throw2"}, {BOOM, "fight/boom1", "fight/boom2"}, {CHARGE, "fight/charge1"},
        {SMASH, "fight/smash1", "fight/smash2"}, {DASH, "fight/dash1"}, {SLAM, "fight/slam1", "fight/slam2"}, {RUMBLE, "fight/rumble1"},
    };
}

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
package com.hexhaki.piece.lucci;

/**
 * The sounds of the Neko Neko no Mi, Model: Leopard, its own: the finger and the fist, the claws, the leg and the blades of air it throws, the
 * leopard's voice and its black fire (tools/fruit_sounds.py mixes them from input/sounds/lucci). Registered with the rest (PieceSounds).
 */
public final class LucciSounds {
    private LucciSounds() {
    }

    /** A finger pistol thrust. */
    public static final String FINGER = "piece.lucci.finger";
    /** One of the quick jabs of a barrage. */
    public static final String JAB = "piece.lucci.jab";
    /** A heavy blow of the body landing. */
    public static final String HIT = "piece.lucci.hit";
    /** The claws torn through. */
    public static final String CLAW = "piece.lucci.claw";
    /** An arm or a leg swung. */
    public static final String SWING = "piece.lucci.swing";
    /** A blade of air leaving the leg. */
    public static final String BLADE = "piece.lucci.blade";
    /** A blade of air through a body. */
    public static final String CUT = "piece.lucci.cut";
    /** Cross Cut's two blades meeting. */
    public static final String MEET = "piece.lucci.meet";
    /** The body gone faster than the eye. */
    public static final String VANISH = "piece.lucci.vanish";
    /** The ground broken under a foot or a body. */
    public static final String STOMP = "piece.lucci.stomp";
    /** The Six King Gun. */
    public static final String KING = "piece.lucci.king";
    /** A blow stopped on Iron Guard. */
    public static final String GUARD = "piece.lucci.guard";
    /** The awakened form's black fire bursting. */
    public static final String BURST = "piece.lucci.burst";
    /** Infinity Drive's slam, and the blows Heaven's Demise lands on the ground. */
    public static final String DOOM = "piece.lucci.doom";
    /** The leopard's growl: the change into the hybrid. */
    public static final String GROWL = "piece.lucci.growl";
    /** The awakening's roar. */
    public static final String ROAR = "piece.lucci.roar";
    /** The change back. */
    public static final String BACK = "piece.lucci.back";

    /** Every event and its clips (assets/hexhaki/sounds/piece/lucci/{clip}.ogg). */
    public static final String[][] EVENTS = {
        {FINGER, "finger1", "finger2"}, {JAB, "jab1", "jab2", "jab3"}, {HIT, "hit1", "hit2"}, {CLAW, "claw1", "claw2"}, {SWING, "swing1", "swing2"},
        {BLADE, "blade1", "blade2"}, {CUT, "cut1", "cut2"}, {MEET, "meet"}, {VANISH, "vanish1", "vanish2"}, {STOMP, "stomp1", "stomp2"}, {KING, "king"},
        {GUARD, "guard1", "guard2"}, {BURST, "burst"}, {DOOM, "doom"}, {GROWL, "growl1", "growl2"}, {ROAR, "roar"}, {BACK, "back"},
    };
}

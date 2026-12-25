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
package com.hexhaki.piece.pika;

/**
 * The Pika Pika no Mi's sounds: one event for each thing its light does ({@code hexhaki:piece.pika.*}), and the clips each plays
 * (assets/hexhaki/sounds/piece/pika, mixed from HexPiece's own takes by tools/fruit_sounds.py; a plain blow and a parry play the sounds
 * shared by every fist and blade). Names only: PieceSounds registers them; the loops are played by the client while their move lasts.
 */
public final class PikaSounds {
    private PikaSounds() {
    }

    /** The laser out of the fingertip; the light gathering there and held (a loop); the beam let go. */
    public static final String LASER = "piece.pika.laser";
    public static final String GATHER = "piece.pika.gather";
    public static final String CHARGE_HOLD = "piece.pika.charge_hold";
    public static final String LANCE = "piece.pika.lance";
    /** Light blowing up: the laser's, the beam's, the kick's beam; each of Yasakani's bullets bursting. */
    public static final String BURST = "piece.pika.burst";
    public static final String POP = "piece.pika.pop";
    /** Yasakani no Magatama's bullets of light, loosed. */
    public static final String ZAP = "piece.pika.zap";
    /** Going as light (Yata no Kagami, the speed-of-light kick), and the zip of a dash. */
    public static final String TRAVEL = "piece.pika.travel";
    public static final String ZIP = "piece.pika.zip";
    /** The kicks: the swish, the blow landing, the hardest blows, the speed-of-light kick landing. */
    public static final String WHOOSH = "piece.pika.whoosh";
    public static final String HIT = "piece.pika.hit";
    public static final String HIT_HEAVY = "piece.pika.hit_heavy";
    public static final String KICK_BLAST = "piece.pika.kick_blast";
    /** Ama no Murakumo drawn, its hum (a loop), its cuts, put away, a blow met with it. */
    public static final String SWORD_ON = "piece.pika.sword_on";
    public static final String HUM = "piece.pika.hum";
    public static final String SWING = "piece.pika.swing";
    public static final String SWORD_OFF = "piece.pika.sword_off";
    public static final String PARRY = "piece.pika.parry";
    /** The clones of light, a blow passing through the body of light, the mirror forming. */
    public static final String SPARKLE = "piece.pika.sparkle";
    /** The body gone as light (Z held: a loop, faded out the moment it reforms), and the light reflected off a block or the water. */
    public static final String LIGHT_TRAVEL = "piece.pika.light_travel";
    public static final String REFLECT = "piece.pika.reflect";

    /** The light of Gear 5's Star Gun (server/StarGun): gathering in the fist, let go, bursting. */
    public static final String CHARGE = "piece.pika.charge";
    public static final String BEAM = "piece.pika.beam";
    public static final String EXPLODE = "piece.pika.explode";

    /** Every event and its clips (assets/hexhaki/sounds/piece/pika/{clip}.ogg; those without a clip here play one shared with other moves). */
    public static final String[][] EVENTS = {
        {LASER, "laser1", "laser2"}, {GATHER, "charge"}, {CHARGE_HOLD, "charge_hold"}, {LANCE, "beam1", "beam2"},
        {BURST, "explode1", "explode2"}, {POP, "pop1", "pop2"}, {ZAP, "zap1", "zap2", "zap3"}, {TRAVEL, "travel"}, {ZIP, "zip1", "zip2"},
        {WHOOSH, "swing1", "zip2"}, {HIT}, {HIT_HEAVY, "hit_heavy1", "hit_heavy2"}, {KICK_BLAST, "kick_blast1", "kick_blast2"},
        {SWORD_ON, "sword_on"}, {HUM, "hum"}, {SWING, "swing1", "swing2"}, {SWORD_OFF, "sword_off"}, {PARRY},
        {SPARKLE, "sparkle1", "sparkle2"}, {LIGHT_TRAVEL, "light_travel"}, {REFLECT, "reflect1", "reflect2"},
        {CHARGE}, {BEAM}, {EXPLODE},
    };
}

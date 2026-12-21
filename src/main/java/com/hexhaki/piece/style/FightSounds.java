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
package com.hexhaki.piece.style;

/**
 * 6.0.5: the fighting styles' own sound events ({@code hexhaki:piece.fight.*}): HexPiece's own sound effects, created for the mod by
 * HexB1tDev (sounds/piece/fight, tools/fight_sounds.py writes their events). The blows are mixed heavy: most of their weight in the
 * bass, a clear crack in the mids, a short room reverb after them. Pure: names, clips and the choice of a blow's sound
 * ({@link #blow}); PieceSounds registers them.
 *
 * <p>Black Leg kicks, its burning leg roaring on every kick, swing and step while Diable Jambe holds; Six Powers' sounds are deep and
 * bass-heavy (6.8.3): finger pistols punch the air as they are fired, Storm Leg's blades of wind roar away, Moon Walk thumps off the
 * air and Shave rushes it; a blow coated with Armament Haki lands with an iron-hard clang.
 */
public final class FightSounds {
    private FightSounds() {
    }

    /** A punch, a finger pistol or a jab landing. */
    public static final String PUNCH = "piece.fight.punch";
    /** A heavy punch or a finisher landing: a deep thud with a crack. */
    public static final String PUNCH_HEAVY = "piece.fight.punch_heavy";
    /** A kick landing. */
    public static final String KICK = "piece.fight.kick";
    /** A heavy kick landing. */
    public static final String KICK_HEAVY = "piece.fight.kick_heavy";
    /** A blow coated with Armament Haki landing: an iron-hard clang inside the thud. */
    public static final String HAKI_HIT = "piece.fight.haki_hit";
    /** A blow swung through the air and missing. */
    public static final String WHOOSH = "piece.fight.whoosh";
    /** A heavy blow swung through the air and missing. */
    public static final String WHOOSH_HEAVY = "piece.fight.whoosh_heavy";
    /** Diable Jambe: the leg bursting into flame. */
    public static final String FLAME_IGNITE = "piece.fight.flame_ignite";
    /** Diable Jambe: a burning kick landing. */
    public static final String FLAME_KICK = "piece.fight.flame_kick";
    /** Diable Jambe: a burning leg swung through the air. */
    public static final String FLAME_WHOOSH = "piece.fight.flame_whoosh";
    /** Diable Jambe: the fire on the leg put out. */
    public static final String FLAME_OUT = "piece.fight.flame_out";
    /** Diable Jambe: the leg crackling as it burns. */
    public static final String FLAME_CRACKLE = "piece.fight.flame_crackle";
    /** Six Powers: a finger pistol fired, a bullet of air off the finger. */
    public static final String AIR_SHOT = "piece.fight.air_shot";
    /** Six Powers: Storm Leg's blade of cut air flying (and the Swordsman's flying Haki slash). */
    public static final String AIR_BLADE = "piece.fight.air_blade";
    /** Six Powers' Moon Walk and Black Leg's Sky Walk: the air kicked under the foot. */
    public static final String AIR_STEP = "piece.fight.air_step";
    /** Six Powers: Shave, the ground kicked ten times in a blink. */
    public static final String SHAVE = "piece.fight.shave";

    /** Every event and its clips (assets/hexhaki/sounds/piece/{clip}.ogg: a folder and a name). */
    public static final String[][] EVENTS = {
        {PUNCH, "fight/punch1", "fight/punch2", "fight/punch3", "fight/punch4"},
        {PUNCH_HEAVY, "fight/punch_heavy1", "fight/punch_heavy2", "fight/punch_heavy3"},
        {KICK, "fight/kick1", "fight/kick2", "fight/kick3"},
        {KICK_HEAVY, "fight/kick_heavy1", "fight/kick_heavy2", "fight/kick_heavy3"},
        {HAKI_HIT, "fight/haki_hit1", "fight/haki_hit2", "fight/haki_hit3"},
        {WHOOSH, "fight/whoosh1", "fight/whoosh2", "fight/whoosh3", "fight/whoosh4"},
        {WHOOSH_HEAVY, "fight/whoosh_heavy1", "fight/whoosh_heavy2", "fight/whoosh_heavy3"},
        {FLAME_IGNITE, "fight/flame_ignite1", "fight/flame_ignite2"},
        {FLAME_KICK, "fight/flame_kick1", "fight/flame_kick2", "fight/flame_kick3"},
        {FLAME_WHOOSH, "fight/flame_whoosh1", "fight/flame_whoosh2", "fight/flame_whoosh3"},
        {FLAME_OUT, "fight/flame_out1", "fight/flame_out2"},
        {FLAME_CRACKLE, "fight/flame_crackle1", "fight/flame_crackle2"},
        {AIR_SHOT, "fight/air_shot1", "fight/air_shot2"},
        {AIR_BLADE, "fight/air_blade1", "fight/air_blade2"},
        {AIR_STEP, "fight/air_step1", "fight/air_step2"},
        {SHAVE, "fight/shave1", "fight/shave2"},
    };

    /** What strikes in a style's blow. */
    public enum Limb {
        /** A fist (Six Powers' Six King Gun). */
        FIST,
        /** A leg (every Black Leg blow, Six Powers' Storm Leg). */
        LEG,
        /** A finger (Six Powers' finger pistols, Plectrum, Shave's pistol, Spotted Finger Pistol). */
        FINGER
    }

    /** What strikes in {@code move}'s blows. */
    public static Limb limb(StyleMove move) {
        if (move.style() == FightingStyle.BLACK_LEG || move == StyleMove.SP_STORM || move == StyleMove.SP_BLADE) {
            return Limb.LEG;
        }
        return move == StyleMove.SP_KING ? Limb.FIST : Limb.FINGER;
    }

    /** Whether {@code style}'s blows sound with these (Black Leg's and Six Powers'; Iron Fist's play through IronSounds, same clips). */
    public static boolean plays(FightingStyle style) {
        return style == FightingStyle.BLACK_LEG || style == FightingStyle.SIX_POWERS;
    }

    /**
     * The sound of one blow: landed or missed, struck with {@code limb}, heavy (a heavy blow or a finisher), coated with Armament Haki,
     * thrown with a burning leg (Diable Jambe). A burning leg roars over everything; Haki's clang is the next; a finger pistol cracks the
     * air whether it lands or not, and its landing is a punch's.
     */
    public static String blow(boolean landed, Limb limb, boolean heavy, boolean haki, boolean burning) {
        if (burning && limb == Limb.LEG) {
            return landed ? FLAME_KICK : FLAME_WHOOSH;
        }
        if (!landed) {
            return limb == Limb.FINGER ? AIR_SHOT : heavy ? WHOOSH_HEAVY : WHOOSH;
        }
        if (haki) {
            return HAKI_HIT;
        }
        if (limb == Limb.LEG) {
            return heavy ? KICK_HEAVY : KICK;
        }
        return heavy ? PUNCH_HEAVY : PUNCH;
    }
}

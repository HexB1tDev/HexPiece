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
package com.hexhaki.piece.dragon;

/**
 * The Uo Uo no Mi's own sound events ({@code hexhaki:piece.uo.*}, the merged sounds.json; PieceSounds registers them): HexPiece's own
 * clips, mixed by tools/fruit_sounds.py from the takes in input/sounds/uo and HexB1tDev's explosion recordings. Pure: names only.
 * {@link #CHARGE_BUILD}, {@link #BEAM} and {@link #BLAST} are kept as they are for the other powers that play them; the dragon's own
 * are {@link #GATHER}, {@link #TORRENT} and {@link #BOMB}.
 */
public final class UoSounds {
    private UoSounds() {
    }

    /** The dragon's roar: fully formed, the bite, the blast let go. */
    public static final String ROAR = "piece.uo.roar";
    /** The body bursting out of the player (a vortex boom) and the rush of it. */
    public static final String FORM = "piece.uo.form";
    public static final String WHOOSH = "piece.uo.whoosh";
    /** The body going back into the player, and its landing. */
    public static final String UNFORM = "piece.uo.unform";
    /** The flying dragon's wind, gust after gust while it goes fast. */
    public static final String GUST = "piece.uo.gust";
    /** Air Pressure: the shot of air, and where it strikes. */
    public static final String AIR = "piece.uo.air";
    public static final String AIR_HIT = "piece.uo.air_hit";
    /** Wind Force's tornado. */
    public static final String TORNADO = "piece.uo.tornado";
    /** The Fire Breath: its ignition, and its roar held while it burns. */
    public static final String FLAME_START = "piece.uo.flame_start";
    public static final String FLAME_LOOP = "piece.uo.flame_loop";
    /**
     * Blast Breath: the charge's whole build-up, and its height held round and round (a loop) for as long as the key is, both played on
     * the client while the blast gathers (client/dragon/UoFx), so its sound never ends before it does; and the beam of fire.
     */
    public static final String GATHER = "piece.uo.gather";
    public static final String CHARGE_HOLD = "piece.uo.charge_hold";
    public static final String TORRENT = "piece.uo.torrent";
    /** The charge and the beam that other powers of fire play too. */
    public static final String CHARGE_BUILD = "piece.uo.charge_build";
    public static final String BEAM = "piece.uo.beam";
    /** Dragon Embers: the fireballs thrown up, and each one landing. */
    public static final String FIREBALL = "piece.uo.fireball";
    public static final String EMBER_HIT = "piece.uo.ember_hit";
    /** Fire blowing up (the beam striking, the blasts), and the last and biggest blast; the blast other powers play too. */
    public static final String EXPLODE = "piece.uo.explode";
    public static final String BOMB = "piece.uo.bomb";
    public static final String BLAST = "piece.uo.blast";
    /** The Gigantic Bite: the lunge, the jaws, and whoever they hold ground between them. */
    public static final String LUNGE = "piece.uo.lunge";
    public static final String BITE = "piece.uo.bite";
    public static final String GRIND = "piece.uo.grind";

    /** Every event and its clips (assets/hexhaki/sounds/piece/uo/{clip}.ogg). */
    public static final String[][] EVENTS = {
        {ROAR, "roar1", "roar2"}, {FORM, "form"}, {WHOOSH, "whoosh1", "whoosh2"}, {UNFORM, "unform"}, {GUST, "gust"}, {AIR, "air1", "air2"},
        {AIR_HIT, "air_hit1", "air_hit2"}, {TORNADO, "tornado"}, {FLAME_START, "flame_start"}, {FLAME_LOOP, "flame_loop"}, {GATHER, "gather"},
        {CHARGE_HOLD, "charge_hold"}, {TORRENT, "torrent1", "torrent2"}, {FIREBALL, "fireball1", "fireball2"}, {EMBER_HIT, "ember1", "ember2"},
        {EXPLODE, "explode1", "explode2"}, {BOMB, "bomb"}, {LUNGE, "lunge"}, {BITE, "bite1", "bite2"}, {GRIND, "grind1", "grind2"},
    };
    /** The events other powers share, which play no clip of the dragon's own: Minecraft's, and HexB1tDev's explosion. */
    public static final String[] SHARED = {CHARGE_BUILD, BEAM, BLAST};
}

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
package com.hexhaki.piece.hie;

/**
 * The Hie Hie no Mi's own sound events. {@code piece.hie.*}: CC0 recordings of ice from Freesound.org (assets/hexhaki/sounds/piece/hie, cut
 * by tools/hie_sounds.py, credited in its SOURCES.txt); {@code piece.ice.*}: HexPiece's own (sounds/piece/ice, mixed from its takes by
 * tools/fruit_sounds.py). All of it real ice, dry and hard: cracks, crunches and breaks, nothing that chimes. Pure: names only
 * (PieceSounds registers them; the frost and the skates are loops the clients play while they last).
 */
public final class HieSounds {
    private HieSounds() {
    }

    /** A body frozen solid (an ice spell's freeze). */
    public static final String FREEZE = "piece.hie.freeze";
    /** Ice taking shape: spreading over the ground, a road, spears, the pheasant (ice growing, frost cracking). */
    public static final String FORM = "piece.hie.form";
    /** A frozen body's ice cracking before it breaks. */
    public static final String CRACK = "piece.hie.crack";
    /** Ice shattering. */
    public static final String SHATTER = "piece.hie.shatter";
    /** A spear, a fist or a beak of ice landing (a chill hit). */
    public static final String HIT = "piece.hie.hit";
    /** Ice Age's wave (an ice avalanche). */
    public static final String AGE = "piece.hie.age";
    /** Frost gathering: a loop while ice is held (the spears, the ball, the saber). */
    public static final String FROST = "piece.hie.frost";

    /** Spires bursting out of what was struck. */
    public static final String ERUPT = "piece.ice.erupt";
    /** A body frozen in an instant, close by. */
    public static final String SNAP = "piece.ice.snap";
    /** Frozen solid ice smashed apart. */
    public static final String SMASH = "piece.ice.smash";
    /** Ice Age running out over the ground. */
    public static final String WAVE = "piece.ice.wave";
    /** The pheasant's wings. */
    public static final String BIRD = "piece.ice.bird";
    /** A partisan or the orb thrown. */
    public static final String THROW = "piece.ice.throw";
    /** The skates on the Ice Road: a loop while they go. */
    public static final String SKATE = "piece.ice.skate";

    /** The recordings and their clips (assets/hexhaki/sounds/piece/hie/{clip}.ogg). */
    public static final String[][] EVENTS = {
        {FREEZE, "freeze1", "freeze2"}, {FORM, "form1", "form2"}, {CRACK, "crack1", "crack2"}, {SHATTER, "shatter1", "shatter2"},
        {HIT, "hit1"}, {AGE, "age1"}, {FROST, "frost"},
    };

    /** HexPiece's own and their clips (assets/hexhaki/sounds/piece/ice/{clip}.ogg). */
    public static final String[][] OWN = {
        {ERUPT, "erupt1", "erupt2"}, {SNAP, "snap1", "snap2"}, {SMASH, "smash1", "smash2"}, {WAVE, "wave"}, {BIRD, "bird"},
        {THROW, "throw1", "throw2", "throw3"}, {SKATE, "skate"},
    };
}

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
package com.hexhaki.piece.supa;

/**
 * The Supa Supa no Mi's own sound events ({@code hexhaki:piece.supa.*}, the merged sounds.json), mixed by tools/fruit_sounds.py from its own
 * takes ({@code input/sounds/supa}) and a few of the other fruits': steel heard as air split, metal scraped and blades driven in, broadband,
 * never a bell's ring. Pure: names only (PieceSounds registers them; the skates, the drills and the whirl are loops the client plays while
 * they last, client/supa/SupaFx).
 */
public final class SupaSounds {
    private SupaSounds() {
    }

    /** The finger blades raked through the air. */
    public static final String CLAW = "piece.supa.claw";
    /** A slash thrown off an arm. */
    public static final String SLASH = "piece.supa.slash";
    /** A great one: held, crossed into an X, thrown off the skates; the drills let go. */
    public static final String GREAT = "piece.supa.great";
    /** Blades sliding out of the body. */
    public static final String DRAW = "piece.supa.draw";
    /** A blade cutting into someone. */
    public static final String CUT = "piece.supa.cut";
    /** A blow glancing off the steel body (Spider, Slashing Immunity). */
    public static final String GLANCE = "piece.supa.glance";
    /** A flying slash ending against a wall. */
    public static final String CLANG = "piece.supa.clang";
    /** Atomic Spar's mark bursting on a body. */
    public static final String MARK = "piece.supa.mark";
    /** The X stopped in the air, sawing. */
    public static final String SAW = "piece.supa.saw";
    /** Spiral Hollow's drills turning: a loop while they drive. */
    public static final String DRILL = "piece.supa.drill";
    /** Their last thrust. */
    public static final String THRUST = "piece.supa.thrust";
    /** Skating on the foot blades: a loop while Atomic Spurt lasts. */
    public static final String SKATE = "piece.supa.skate";
    /** The body turning to steel. */
    public static final String STEEL = "piece.supa.steel";
    /** Blades thrown out on every side. */
    public static final String BLAST = "piece.supa.blast";
    /** Sparkling Daisy's one cut in passing, and its flower opening. */
    public static final String PASS = "piece.supa.pass";
    public static final String BLOOM = "piece.supa.bloom";
    /** Spar Break's whirl: a loop while it turns. */
    public static final String SPIN = "piece.supa.spin";

    /** Every event and its clips (assets/hexhaki/sounds/piece/supa/{clip}.ogg). */
    public static final String[][] EVENTS = {
        {CLAW, "claw1", "claw2", "claw3"}, {SLASH, "slash1", "slash2"}, {GREAT, "great1"}, {DRAW, "draw1"}, {CUT, "cut1", "cut2", "cut3"},
        {GLANCE, "glance1", "glance2"}, {CLANG, "clang1"}, {MARK, "mark1"}, {SAW, "saw1"}, {DRILL, "drill1"}, {THRUST, "thrust1"}, {SKATE, "skate1"},
        {STEEL, "steel1"}, {BLAST, "blast1"}, {PASS, "pass1"}, {BLOOM, "bloom1"}, {SPIN, "spin1"},
    };
}

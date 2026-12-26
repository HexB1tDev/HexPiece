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
package com.hexhaki.piece.beri;

/**
 * The Beri Beri no Mi's own sound events ({@code hexhaki:piece.beri.*}): their clips in sounds/piece/beri (tools/fruit_sounds.py). Pure:
 * names only (PieceSounds registers them).
 */
public final class BerrySounds {
    private BerrySounds() {
    }

    /** The body coming apart into balls. */
    public static final String SPLIT = "piece.beri.split";
    /** The balls rushing back together, knocking into their places. */
    public static final String JOIN = "piece.beri.join";
    /** The clap of air as they slam together. */
    public static final String CLAP = "piece.beri.clap";
    /** The body bursting and bouncing over the ground. */
    public static final String SCATTER = "piece.beri.scatter";
    /** One of the arms' balls shot out. */
    public static final String SHOOT = "piece.beri.shoot";
    /** A ball landing on somebody. */
    public static final String HIT = "piece.beri.hit";
    /** A ball bouncing off a wall, or popping out of the body. */
    public static final String BOUNCE = "piece.beri.bounce";

    /** Every event and its clips (assets/hexhaki/sounds/piece/beri/{clip}.ogg). */
    public static final String[][] EVENTS = {
        {SPLIT, "split1", "split2"}, {JOIN, "join"}, {CLAP, "clap"}, {SCATTER, "scatter"}, {SHOOT, "shoot1", "shoot2"}, {HIT, "hit1", "hit2", "hit3"}, {BOUNCE, "bounce1", "bounce2"},
    };
}

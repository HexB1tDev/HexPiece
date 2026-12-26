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
package com.hexhaki.piece.suna;

/**
 * The Suna Suna no Mi's sound events ({@code hexhaki:piece.suna.*}): one clip a blow, mixed by tools/fruit_sounds.py into
 * sounds/piece/suna; the vortex, the pit and the flight sound for as long as they last (client/suna/SandSound). Pure: names only
 * (PieceSounds registers them).
 */
public final class SunaSounds {
    private SunaSounds() {
    }

    /** Every event, and the clips of its own that it plays (assets/hexhaki/sounds/piece/suna/{clip}.ogg). */
    public static final String[][] EVENTS = {
        {"piece.suna.gather", "gather"}, {"piece.suna.spada", "spada1", "spada2"}, {"piece.suna.barjan", "barjan1", "barjan2"}, {"piece.suna.sables", "sables"},
        {"piece.suna.storm", "storm"}, {"piece.suna.pesado", "pesado1", "pesado2"}, {"piece.suna.girasole", "girasole"}, {"piece.suna.pit", "pit"},
        {"piece.suna.secco", "secco"}, {"piece.suna.wave", "wave"}, {"piece.suna.collapse", "collapse"}, {"piece.suna.scatter", "scatter"},
        {"piece.suna.flight", "flight"}, {"piece.suna.stream", "stream"},
    };
    /** The loops: a vortex turning, a pit churning, sand streaming under one who flies. */
    public static final String STORM = "piece.suna.storm";
    public static final String PIT = "piece.suna.pit";
    public static final String STREAM = "piece.suna.stream";
}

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
package com.hexhaki.piece.duo;

/**
 * What the two of them do at a ship's decoration (pure; {@link Duo} has which of them where). A tap plays one through; held, it stays at its
 * height for as long as the key is down, up to {@link #most}.
 */
public enum DuoMove {
    NONE("", 0, 0, 0),
    // over a cup of tea
    CLINK("Clink", 40, 0, 0),
    SIP("Sip", 36, 120, 1),
    TREAT("Share", 48, 120, 2),
    // a slice of bread each
    FEED("Feed them", 54, 0, 3),
    FED("Get fed", 54, 0, 4),
    CRUMB("Wipe crumb", 50, 120, 5),
    // a flower out of the vase
    TUCK("Tuck it in", 56, 0, 6),
    SMELL("Smell it", 46, 140, 7),
    GIVE("Give it", 64, 0, 8),
    // a clean towel
    RUFFLE("Dry hair", 50, 200, 9),
    WRAP("Wrap up", 50, 200, 10),
    DRIED("Your turn", 50, 200, 11),
    // before the mirror
    SWAY("Sway", 60, 240, 12),
    COMB("Fix hair", 60, 240, 13),
    EARS("Bunny ears", 54, 160, 14),
    // out to sea through the spyglass
    POINT("Point", 56, 160, 15),
    STEADY("Steady", 50, 200, 16),
    PEEK("Look back", 60, 160, 17),
    // sitting on a rug
    REST("Lean in", 60, 0x7FFF, 18),
    STROKE("Lap pillow", 70, 0x7FFF, 19),
    HOLD("Hold hands", 50, 0x7FFF, 20),
    // anywhere
    CLOSE("Hold close", 44, 240, 21),
    KISS("Kiss", 34, 200, 22),
    WHISPER("Whisper", 56, 0, 23);

    /** What its key says. */
    public final String text;
    /** How long a tap of it lasts, from the first tick to where it begins to end; how long it can be held (0: no longer than a tap). */
    public final int least;
    public final int most;
    /** Its picture on the key (tools/cosy_art.py). */
    public final int icon;

    DuoMove(String text, int least, int most, int icon) {
        this.text = text;
        this.least = least;
        this.most = most;
        this.icon = icon;
    }

    /** Into it from what they did before, and out of it again (ticks). */
    public static final double IN = 12.0;
    public static final double OUT = 14.0;

    public static DuoMove byOrdinal(int ordinal) {
        DuoMove[] all = values();
        return ordinal >= 0 && ordinal < all.length ? all[ordinal] : NONE;
    }

    /** Whether it is played with the eyes on one another so near that it counts as a kiss or an embrace. */
    public boolean near() {
        return this == CLOSE || this == KISS || this == WHISPER || this == WRAP || this == REST || this == STROKE;
    }
}

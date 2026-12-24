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
package com.hexhaki.piece.dance;

import com.hexhaki.piece.npc.SeaTalk;

/** What a couple does in a dance (sent by ordinal: new ones at the end). */
public enum DanceMove {
    /** The waltz's own steps. */
    NONE("", 0, false),
    /** Leaning to one side and the other together. */
    SWAY("Sway", 3, false),
    /** The partner spins on their own and is caught again. */
    TWIRL("Twirl", 3, false),
    /** Laid back over the player's arm, for as long as it is held. */
    DIP("Dip", 6, true),
    /** Forehead to forehead, for as long as it is held. */
    CLOSE("Closer", 6, true),
    /** Lifted off their feet and carried round, for as long as it is held. */
    LIFT("Lift", 6, true),
    /** Somebody's toes. */
    STUMBLE("", 2, false),
    /** The last of the song: a dip, and a kiss. */
    FINALE("", 9, false);

    /** How long a move takes to come and to go (ticks). */
    public static final double IN = 10.0;
    public static final double OUT = 10.0;

    public final String title;
    public final int beats;
    /** Held to its end, and let go there. */
    public final boolean held;

    DanceMove(String title, int beats, boolean held) {
        this.title = title;
        this.beats = beats;
        this.held = held;
    }

    /** When it begins to end by itself, at {@code beat} ticks to the beat. */
    public int until(int beat) {
        return (int) (this.beats * beat - OUT);
    }

    /** The move of the ability key {@code key} (the first five), or null. */
    public static DanceMove key(int key) {
        return key >= 0 && key < 5 ? values()[key + 1] : null;
    }

    /** The ability key it is on, or -1. */
    public int key() {
        return this.ordinal() >= 1 && this.ordinal() <= 5 ? this.ordinal() - 1 : -1;
    }

    public static DanceMove byOrdinal(int ordinal) {
        DanceMove[] all = values();
        return ordinal >= 0 && ordinal < all.length ? all[ordinal] : NONE;
    }

    /** What somebody of {@code temper} loves best in a dance. */
    public static DanceMove favourite(SeaTalk.Temper temper) {
        return switch (temper) {
            case ROWDY, CHATTY -> LIFT;
            case CUNNING, STERN -> DIP;
            case EASY, SHREWD -> TWIRL;
            case LOYAL, KIND, TIMID -> CLOSE;
            case DUTIFUL, GRUFF -> SWAY;
            case CHEERFUL, SHY, CHEEKY -> NONE; // (a child's: nobody dances this with one)
        };
    }
}

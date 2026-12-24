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
package com.hexhaki.piece.stare;

import com.hexhaki.piece.npc.SeaTalk;

/**
 * What makes somebody blink (sent by ordinal: new ones at the end). The first three are the partner's, each on the ability key that answers
 * it; the other three are the player's, each on its own.
 */
public enum StareTrick {
    NONE("", ""),
    /** They blow at the player's eyes. */
    BREEZE("Squint", "They blow!"),
    /** A face nobody keeps a straight face at. */
    FUNNY("Bite your lip", "A silly face!"),
    /** Something sweet, whispered, with that smile. */
    SWEET("Breathe", "Sweet talk!"),
    SILLY("Silly face", ""),
    WINK("Wink", ""),
    LEAN("Lean in", "");

    /** What its key says: what the player does. */
    public final String title;
    /** What is happening, over the partner's own. */
    public final String told;

    StareTrick(String title, String told) {
        this.title = title;
        this.told = told;
    }

    /** One of the partner's. */
    public boolean theirs() {
        return this == BREEZE || this == FUNNY || this == SWEET;
    }

    /** The ability key it is on (the partner's: that answers it), or -1. */
    public int key() {
        return this.ordinal() - 1;
    }

    /** What is on the ability key {@code key}, or {@link #NONE}. */
    public static StareTrick key(int key) {
        return key >= 0 && key < values().length - 1 ? values()[key + 1] : NONE;
    }

    public static StareTrick byOrdinal(int ordinal) {
        StareTrick[] all = values();
        return ordinal >= 0 && ordinal < all.length ? all[ordinal] : NONE;
    }

    /** What somebody of {@code temper} can never keep a straight face at. */
    public static StareTrick soft(SeaTalk.Temper temper) {
        return switch (temper) {
            case ROWDY, CHATTY, GRUFF, DUTIFUL -> SILLY;
            case KIND, TIMID, LOYAL -> WINK;
            default -> LEAN;
        };
    }

    /** What hardly moves them. */
    public static StareTrick strong(SeaTalk.Temper temper) {
        return switch (temper) {
            case CUNNING, STERN, SHREWD -> SILLY;
            case ROWDY, GRUFF, EASY -> WINK;
            default -> soft(temper) == LEAN ? SILLY : LEAN;
        };
    }

    /** What they try themselves more often than anything else. */
    public static StareTrick own(SeaTalk.Temper temper) {
        return switch (temper) {
            case ROWDY, CHATTY, EASY -> FUNNY;
            case KIND, LOYAL, TIMID, STERN -> SWEET;
            default -> BREEZE;
        };
    }

    /** How steady their eyes are (1: as anybody's; more: they last longer). */
    public static double steady(SeaTalk.Temper temper) {
        return switch (temper) {
            case STERN, GRUFF -> 1.08;
            case CUNNING, SHREWD, DUTIFUL -> 1.04;
            case TIMID, CHATTY -> 0.94;
            default -> 1.0;
        };
    }
}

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
package com.hexhaki.piece.chat;

import com.hexhaki.piece.Faction;
import com.hexhaki.piece.PieceRules;

/**
 * What stands before a player's name wherever the server writes it, in this order, each part only while it holds: a heart (pink while
 * courting, red once married), the crew's name, the side's symbol and the rank it gives. "HEART [Straw Hats] SKULL Super-Nova Name", and in
 * the chat a colon and what they say (data/minecraft/chat_type/chat.json). Pure.
 */
public final class ChatName {
    /** Courting and married, as server/FamilyServer keeps them. */
    public static final int COURTING = 1;
    public static final int MARRIED = 2;

    static final int BRACKET = 0x8A8F9C;
    static final int CREW = 0xF3CE74;
    static final int PIRATE = 0xFF6B62;
    static final int MARINE = 0x7DB4FF;
    static final int NAME = 0xFFFFFF;

    private ChatName() {
    }

    /** What goes before the name, a space at its end ("" for a drifter with nobody and no crew). */
    public static String before(int love, String crew, Faction side, long renown) {
        StringBuilder out = new StringBuilder();
        if (love == COURTING || love == MARRIED) {
            out.append(love == MARRIED ? Glyph.HEART_RED : Glyph.HEART_PINK).append(' ');
        }
        if (crew != null && !crew.isEmpty()) {
            out.append(Markup.colour(BRACKET)).append('[').append(Markup.colour(CREW)).append(crew).append(Markup.colour(BRACKET)).append("] ");
        }
        out.append(rank(side, renown));
        return out.toString();
    }

    /** The side's symbol and the rank or title its renown gives, a space at its end ("" for a drifter). */
    public static String rank(Faction side, long renown) {
        if (side != Faction.PIRATE && side != Faction.MARINE) {
            return "";
        }
        return side(side) + PieceRules.title(side, renown) + " ";
    }

    /** The side's symbol, a space and its colour, for whatever is written after it. */
    public static String side(Faction side) {
        return side == Faction.PIRATE ? Glyph.SKULL + " " + Markup.colour(PIRATE) : side == Faction.MARINE
            ? Glyph.ANCHOR + " " + Markup.colour(MARINE) : "";
    }
}

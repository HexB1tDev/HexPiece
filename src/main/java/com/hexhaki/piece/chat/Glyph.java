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

/**
 * HexPiece's own symbols, drawn by tools/glyphs.py as a font of small coloured pictures (assets/hexhaki/font/glyphs.json): a symbol is one
 * character, written in any text as {@link #toString} and given its font where that text becomes a component ({@link Markup},
 * {@link Chat}). The order is the texture's.
 */
public enum Glyph {
    HEART_PINK, HEART_RED, HEART_BROKEN, SKULL, ANCHOR, FLAG, EVENT, BOSS, SCROLL, STAR, ARROW_UP, SWORDS, WHEEL, POSTER, HAKI, FRUIT,
    CANDLE, CHEST, HEX, BANK, CROWN, ISLAND, MAP, BELL, GIFT, HOUSE, NOTE, LOCK, CHECK, STRENGTH, SHIELD, GAUNTLET, EYE, TOOLS, PLUS,
    BOLT, CLOCK, FLAME, WIND, RINGS, SPARKLE;

    /** The first symbol's character: a private one, which no language writes. */
    static final char FIRST = '\uE7A0';
    /** The font's name, and a symbol's width with the gap after it (pixels). */
    public static final String FONT = "glyphs";
    public static final int WIDTH = 10;

    public final char character = (char) (FIRST + this.ordinal());

    /** Whether {@code c} is one of the symbols. */
    public static boolean is(char c) {
        return c >= FIRST && c < FIRST + values().length;
    }

    /** Whether any of {@code text} is a symbol. */
    public static boolean in(String text) {
        for (int i = 0; i < text.length(); i++) {
            if (is(text.charAt(i))) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String toString() {
        return String.valueOf(this.character);
    }
}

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
package com.hexhaki.piece.server;

import com.hexhaki.piece.chat.Chat;
import com.hexhaki.piece.chat.ChatName;
import com.hexhaki.piece.chat.Glyph;
import com.hexhaki.piece.chat.Markup;
import net.minecraft.server.level.ServerPlayer;

/**
 * HexPiece's lines in the chat, all in one look: a symbol of the mod's own ({@link Glyph}), a short title in its colour where there is one,
 * then a few plain words, an aside in grey ("§7"). Said only to whom it concerns, one line to a thing that happened; passing news is never
 * said at all. Somebody's own words are their name and a colon, as a player's are ({@link #speech}).
 */
public final class Say {
    /** A line's kind: its symbol and its title's colour. */
    public enum Look {
        EVENT(Glyph.EVENT, 0xFFB347), BOSS(Glyph.BOSS, 0xFF6B5E), QUEST(Glyph.SCROLL, 0xF2D9A0), LEVEL(Glyph.STAR, 0xFFD65C),
        SEA(Glyph.WHEEL, 0x7FD3EE), BLADE(Glyph.SWORDS, 0xC9E4F7), LOVE(Glyph.HEART_PINK, 0xFF9CCB), FAMILY(Glyph.HEART_RED, 0xFF8585),
        LOSS(Glyph.CANDLE, 0xB4B8C4), CREW(Glyph.FLAG, 0xF3CE74), BOUNTY(Glyph.POSTER, 0xF3CE74), HONOR(Glyph.ANCHOR, 0x8FBEFF),
        HAKI(Glyph.HAKI, 0xCF9BFF), FRUIT(Glyph.FRUIT, 0xCF9BFF), TREASURE(Glyph.CHEST, 0xF3CE74), ISLAND(Glyph.ISLAND, 0x9FE0A8), REALM(Glyph.CROWN, 0xFFD65C), NOTE(Glyph.NOTE, 0xCFE6F7);

        public final Glyph symbol;
        public final int colour;

        Look(Glyph symbol, int colour) {
            this.symbol = symbol;
            this.colour = colour;
        }
    }

    public static final Look EVENT = Look.EVENT;
    public static final Look BOSS = Look.BOSS;
    public static final Look QUEST = Look.QUEST;
    public static final Look LEVEL = Look.LEVEL;
    public static final Look SEA = Look.SEA;
    public static final Look BLADE = Look.BLADE;

    /** The plain words' colour, an aside's, and the dot's between a title and them. */
    static final int WORDS = 0xEDF0F5;
    static final int ASIDE = 0x9AA0AE;
    static final int DOT = 0x6E7482;

    private Say() {
    }

    /** One line as it is written (chat/Markup): {@code look}'s symbol, {@code title} ("" for none), then {@code text}. */
    public static String line(Look look, String title, String text) {
        String words = Markup.colour(WORDS) + text.replace("\u00a77", Markup.colour(ASIDE)).replace("\u00a7f", Markup.colour(WORDS));
        if (title == null || title.isEmpty()) {
            return look.symbol + " " + words;
        }
        return look.symbol + " " + Markup.colour(look.colour) + title + (text.isEmpty() ? "" : Markup.colour(DOT) + " \u00b7 " + words);
    }

    /** {@code who}'s own words, their name in {@code colour}: as a player's line reads. */
    public static String speech(String who, int colour, String words) {
        return Markup.colour(colour) + who + Markup.colour(ASIDE) + ": " + Markup.colour(0xFFFFFF) + words;
    }

    /** A pirate's or a marine's own words: their side's symbol and colour before their name, as a player's. */
    public static String speech(com.hexhaki.piece.Faction side, String who, String words) {
        return ChatName.side(side) + who + Markup.colour(ASIDE) + ": " + Markup.colour(0xFFFFFF) + words;
    }

    /** {@link #line} said to {@code p} in the chat. */
    public static void to(ServerPlayer p, Look look, String title, String text) {
        raw(p, line(look, title, text));
    }

    /** The least time between two passing hints to one player (milliseconds), and when each was last told one. */
    static final long HINT_REST = 4000L;
    private static final java.util.Map<java.util.UUID, Long> HINTED = WorldMemory.of(new java.util.concurrent.ConcurrentHashMap<>());

    /** A passing hint (a key that found nothing to act on): {@link #to}, but never one on the heels of another. */
    public static void hint(ServerPlayer p, Look look, String text) {
        long now = System.currentTimeMillis();
        Long last = HINTED.get(p.m_20148_());
        if (last != null && now - last < HINT_REST) {
            return;
        }
        HINTED.put(p.m_20148_(), now);
        to(p, look, "", text);
    }

    /** A line already written (chat/Markup), said to {@code p}. */
    public static void raw(ServerPlayer p, String line) {
        p.m_5661_(Chat.of(line), false);
    }
}

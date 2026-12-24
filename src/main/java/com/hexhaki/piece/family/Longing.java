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
package com.hexhaki.piece.family;

import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.SeaTalk;

/**
 * How much a partner misses the player (pure; server/LongingServer keeps it, server/Hearts and server/RomanceActs act on it). It grows while
 * the two of them are together and nothing comes of it, faster in some tempers than in others, and every bit of love eases it. The more there
 * is, the sooner they come over by themselves, and the likelier they ask for something: arms held open for a hug, a kiss, three words, a
 * talk, a date, the bed, or something they crave.
 */
public final class Longing {
    /** All there is of it, and where it is felt more: fond, missing the player, longing for them. */
    public static final int MOST = 10_000;
    static final int[] LEVELS = {2_500, 5_500, 8_500};
    /** What a look at the two of them together (every two seconds) adds, for a temper of 1: content to longing in about half an hour. */
    public static final int GROWS = 10;
    /** Farther from the player than this (blocks) for so long (ticks: ten minutes), they come running when the player is back. */
    public static final double FAR = 48.0;
    public static final int AWAY = 12_000;
    /** How long they stand and wait for an answer (ticks). */
    public static final int WAITS = 360;
    /** The trust a day that answering brings, one for each. */
    public static final int A_DAY = 5;

    /** What they ask for (sent nowhere; kept by name). What it eases, how they stand and wait for it, what the player is told a right click does. */
    public enum Ask {
        HUG(2_600, Gesture.OPEN, "to hold them"),
        KISS(3_400, Gesture.KISS, "or hold sneak to kiss them"),
        WORDS(1_600, Gesture.PLEAD, "to say you love them"),
        TALK(1_800, Gesture.PLEAD, "to talk"),
        DATE(1_200, Gesture.PLEAD, "to go out together"),
        BED(1_200, Gesture.PLEAD, "to go to bed together"),
        /** Said, and not waited for: whatever they crave is given like any gift (npc/Like). */
        CRAVE(0, Gesture.NONE, ""),
        DANCE(1_200, Gesture.PLEAD, "to dance with them"),
        STARS(1_200, Gesture.PLEAD, "to watch the stars with them"),
        STARE(1_200, Gesture.PLEAD, "to stare them down"),
        CLOSE(1_200, Gesture.OPEN, "to take their hands");

        /** How much longing it eases once it is given. */
        public final int eases;
        public final Gesture waits;
        public final String hint;

        Ask(int eases, Gesture waits, String hint) {
            this.eases = eases;
            this.waits = waits;
            this.hint = hint;
        }

        /** Its word in talk/wants.txt. */
        public String word() {
            return "want_" + this.name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    /** What else eases it: a conversation, a gift, a whole date, an evening in bed. */
    public static final int TALKED = 1_400;
    public static final int GIVEN = 2_000;
    public static final int DATED = 7_000;
    public static final int EVENING = 9_000;
    /** ... and being hand in hand until they are warm through (npc/NearGame). */
    public static final int CLOSE = 4_500;

    private Longing() {
    }

    /** 0 content, 1 fond, 2 missing the player, 3 longing for them. */
    public static int level(int need) {
        int level = 0;
        while (level < LEVELS.length && need >= LEVELS[level]) {
            level++;
        }
        return level;
    }

    public static int clamp(int need) {
        return Math.max(0, Math.min(MOST, need));
    }

    /** How much faster than others a temper comes to miss the player (one gruff or stern hides it for longer). */
    public static double clingy(SeaTalk.Temper temper) {
        return switch (temper) {
            case CHATTY -> 1.35;
            case ROWDY, LOYAL -> 1.2;
            case KIND, EASY -> 1.1;
            case STERN, GRUFF -> 0.75;
            case CUNNING, SHREWD -> 0.85;
            default -> 1.0;
        };
    }

    /** Until they do something of their own accord again (ticks), for {@code roll} (0..1): minutes for one content, two or so for one longing. */
    public static int gap(int need, double roll) {
        int[] least = {4_800, 3_600, 2_400, 1_500};
        int[] more = {6_000, 3_600, 2_400, 1_500};
        int level = level(need);
        return least[level] + (int) (more[level] * Math.max(0.0, Math.min(1.0, roll)));
    }

    /** Whether they ask for something this time, rather than only say something sweet. */
    public static boolean asks(int need, double roll) {
        int level = level(need);
        return level > 0 && roll < 0.45 + 0.15 * level;
    }

    /**
     * What they ask for, for {@code roll} (0..1): one still to be had ({@code date}: none yet today; {@code bed}: married, and late;
     * {@code gift}: none yet today, or something craved still to come; {@code dance}: there is room for one; {@code stars}: a clear night and a place to lie
     * down; {@code stare}: level ground to sit on), never {@code last} again.
     */
    public static Ask pick(int need, boolean date, boolean bed, boolean gift, boolean dance, boolean stars, boolean stare, Ask last, double roll) {
        int level = level(need);
        int[] weights = {5, 5, 3, 3, date && level >= 2 ? 3 : 0, bed ? 5 : 0, gift ? 2 : 0, dance ? 3 : 0, stars ? 4 : 0, stare ? 2 : 0, 5};
        if (last != null) {
            weights[last.ordinal()] = 0;
        }
        int total = 0;
        for (int w : weights) {
            total += w;
        }
        double at = Math.max(0.0, Math.min(0.999999, roll)) * total;
        for (Ask ask : Ask.values()) {
            at -= weights[ask.ordinal()];
            if (at < 0.0) {
                return ask;
            }
        }
        return Ask.HUG;
    }
}

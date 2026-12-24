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
package com.hexhaki.piece.npc;

/**
 * Swimwear and a while in the sun (pure, tested; server/SunServer sends people to it, client/npc/SwimLayer draws it). Everyone has a few
 * suits of their own, so what they wear changes from day to day but stays to their taste; the cut, its colour and the towel's go over the
 * wire as one number. Some days one feels like the sun and some days not, each at an hour of their own. Aboard a player's ship swimwear is
 * what one goes about in on a clear day, whatever one does ({@link #wears}).
 */
public final class Swim {
    /** The sheets tools/swim_skins.py paints: a woman's cuts first, then a man's. */
    public static final int WOMEN = 8;
    public static final int MEN = 4;
    /** The colours a suit or a towel comes in. */
    public static final int[] COLOURS = {0xE94855, 0x2684C4, 0xFABE3C, 0x28A082, 0xF078A0, 0x303040, 0xF5F5F0, 0x965ABE, 0xF08232, 0x5AC8DC, 0xB4DC50,
        0x8C1E32, 0x1E3C78, 0xFFA08C};
    /** How many suits one owns. */
    static final int WARDROBE = 3;
    /** The hours one lies in the sun (ticks of the day), and how long a while of it lasts at least and at most. */
    public static final long FROM = 1500L;
    public static final long UNTIL = 10500L;
    public static final int LEAST = 1600;
    public static final int MOST = 3600;
    /** How many days in a hundred one feels like it. */
    static final int DAYS = 70;
    /** ... and, aboard, like going about in swimwear; from when to when that is, and how much sooner or later one or another changes (ticks). */
    static final int DECK_DAYS = 88;
    static final long DECK_FROM = 1000L;
    static final long DECK_UNTIL = 11800L;
    static final int DECK_OWN = 1400;
    /** How far one walks to a beach, how near it is to the water, and how much open water makes it the sea's (blocks). */
    public static final int REACH = 40;
    public static final int SHORE = 7;
    public static final int OPEN = 24;

    private Swim() {
    }

    /** What one wears on {@code day}. */
    public static int outfit(boolean woman, int seed, long day) {
        int suit = Math.floorMod(mix(seed, day, 11), WARDROBE);
        // (the halter, cut 0, is worn three times as often as any other)
        int cut = Math.floorMod(mix(seed, suit, 23), WOMEN + 2);
        int sheet = woman ? cut >= WOMEN ? 0 : cut : WOMEN + Math.floorMod(mix(seed, suit, 23), MEN);
        int colour = Math.floorMod(mix(seed, suit, 37), COLOURS.length);
        int towel = Math.floorMod(mix(seed, 0L, 41), COLOURS.length);
        // (a towel of its suit's own colour would hide it)
        towel = towel == colour ? (towel + 1) % COLOURS.length : towel;
        return 1 + sheet + 16 * (colour + 16 * towel);
    }

    /** The sheet of {@code outfit} (textures/piece/npc/swim_<n>.png), its colour, and its towel's. */
    public static int sheet(int outfit) {
        return Math.floorMod(outfit - 1, 16) % (WOMEN + MEN);
    }

    public static int colour(int outfit) {
        return COLOURS[(outfit - 1 >> 4 & 15) % COLOURS.length];
    }

    public static int towel(int outfit) {
        return COLOURS[(outfit - 1 >> 8 & 15) % COLOURS.length];
    }

    /** Whether the sky is one to lie under. */
    public static boolean sunny(long time, boolean rain) {
        long t = Math.floorMod(time, 24000L);
        return !rain && t >= FROM && t < UNTIL;
    }

    /** Whether one feels like the sun at {@code time} of {@code day}: some days, and then from an hour of their own on. */
    public static boolean wants(int seed, long day, long time) {
        if (Math.floorMod(mix(seed, day, 53), 100) >= DAYS) {
            return false;
        }
        long hour = FROM + Math.floorMod(mix(seed, day, 67), (int) (UNTIL - FROM - MOST));
        long t = Math.floorMod(time, 24000L);
        return t >= hour && t < hour + 1200L;
    }

    /** Whether one who lives aboard goes about in swimwear at {@code time} of {@code day}: most clear days, from their own time in the morning till their own in the evening. */
    public static boolean wears(int seed, long day, long time, boolean rain) {
        if (rain || Math.floorMod(mix(seed, day, 71), 100) >= DECK_DAYS) {
            return false;
        }
        long t = Math.floorMod(time, 24000L);
        return t >= DECK_FROM + Math.floorMod(mix(seed, day, 73), DECK_OWN) && t < DECK_UNTIL - Math.floorMod(mix(seed, day, 79), DECK_OWN);
    }

    /** How long they stay ({@code roll}: 0 to 1). */
    public static int stay(double roll) {
        return LEAST + (int) Math.round(Math.max(0.0, Math.min(1.0, roll)) * (MOST - LEAST));
    }

    private static int mix(int seed, long by, int salt) {
        long x = (seed * 0x9E3779B97F4A7C15L) ^ (by * 0xBF58476D1CE4E5B9L) ^ (salt * 0x94D049BB133111EBL);
        x = (x ^ x >>> 30) * 0xBF58476D1CE4E5B9L;
        x = (x ^ x >>> 27) * 0x94D049BB133111EBL;
        return (int) ((x ^ x >>> 31) & 0x7FFFFFFF);
    }
}

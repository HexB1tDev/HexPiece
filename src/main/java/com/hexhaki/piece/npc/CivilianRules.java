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
 * The townsfolk's numbers (pure, tested): their looks (tools/npc_skins.py paints civilian_<look>.png in this order, each dressed for its
 * trade, and civilian_<look>_own.png, the same person in clothes of their own), how often they turn up and how many at most, how they run.
 */
public final class CivilianRules {
    /** Each look: {trade (SeaTalk.Trade ordinal), female (1) or not (0)}. */
    public static final int[][] LOOKS = looks(new int[][] {{0, 0}, {0, 1}, {1, 0}, {1, 1}, {2, 0}, {2, 1}, {3, 0}, {4, 1}, {5, 0}, {5, 1}, {6, 0}, {7, 1},
        // 5.4.7: the cooks, a man and a woman (looks past the first twelve: a townsperson's look is kept, so none already met changes)
        {8, 0}, {8, 1},
        // a town's nobles and its mayor, a man and a woman each: only ever settled in a town (server/Towns), never passing through
        {9, 0}, {9, 1}, {10, 0}, {10, 1},
        // the traveling merchants, a man and a woman: the only ones met away from a village
        {11, 0}, {11, 1},
        // those with no trade: six men, six women, in clothes of their own
        {12, 0}, {12, 0}, {12, 0}, {12, 0}, {12, 0}, {12, 0}, {12, 1}, {12, 1}, {12, 1}, {12, 1}, {12, 1}, {12, 1},
        // the Devil Fruit Dealers, two men: one to a town
        {13, 0}, {13, 0}});
    /** The townswomen of tools/girls.py, none with a trade, each in clothes of her own: the first look of theirs, and how many they are. */
    public static final int GIRLS = 34;
    public static final int GIRL_COUNT = 51;
    /** The townsmen of tools/men.py with no trade, and after them the townswomen made of two of tools/girls.py's: the first look of each, how many. */
    public static final int MEN = 85;
    public static final int MEN_COUNT = 40;
    public static final int REMADE = 125;
    public static final int REMADE_COUNT = 40;
    /** More people of the trades a village has several of: the men's trades, two of each, then the women's. */
    public static final int TRADES = 165;
    /** The first of the jewelers, two men and two women after them. */
    public static final int JEWELERS = 197;
    /** The first look with no trade, and how many there are. */
    public static final int PLAIN = 20;
    public static final int PLAINS = 12;
    /** How many of the looks are ordinary townsfolk's (one whose look was lost is dressed as one of them). */
    public static final int ORDINARY = 14;
    public static final double HEALTH = 20.0;
    public static final double SPEED = 0.28;
    /**
     * Townsfolk live in villages and are met nowhere else, a traveling merchant excepted (server/CivilianSpawner): by day one may come by
     * a player on an island, one try for each player every EVERY ticks with CHANCE (about one a day), alone, and none while another is
     * within APART. They walk on through, PAST beyond the player and up to WIDE to a side, for at most WALK ticks.
     */
    public static final int EVERY = 600;
    public static final float CHANCE = 0.05F;
    public static final double APART = 160.0;
    public static final double PAST = 40.0;
    public static final double WIDE = 20.0;
    public static final long WALK = 2400L;
    /** They come this near to this far out, on a spot no player sees (server/Arrivals). */
    public static final double NEAR = 40.0;
    public static final double FAR = 80.0;
    /** One with no place where they are goes once no player is this near or sees them (blocks: {@link #stray}). */
    public static final double GOES = 24.0;
    /** Whoever stands this near a home of a village is in it (blocks). */
    public static final double VILLAGE = 72.0;
    /** How near a fight makes them run, and for how long they run (ticks); how fast. */
    public static final double FIGHT_NEAR = 12.0;
    public static final double RUN_SPEED = 1.35;
    /**
     * 5.4.9 (a robbery, npc/Robbery): a townsperson that puts up its fists punches this hard this often (ticks) for at most BRAWL_TICKS,
     * and gives up and runs once hurt below BRAWL_HURT of its health; one running for a Marine looks for it at most FETCH_TICKS, and the
     * Marine it brings goes after the robber for MARINE_GRUDGE.
     */
    public static final float PUNCH = 2.0F;
    public static final int PUNCH_EVERY = 16;
    public static final double PUNCH_REACH = 2.4;
    public static final int BRAWL_TICKS = 200;
    public static final float BRAWL_HURT = 0.4F;
    public static final int FETCH_TICKS = 400;
    public static final double FETCH_REACH = 3.5;
    public static final int MARINE_GRUDGE = 2400;

    private CivilianRules() {
    }

    /** {@code first}, and after them those with no trade of {@link #GIRLS}, {@link #MEN} and {@link #REMADE}, then those of {@link #TRADES} and the jewelers. */
    private static int[][] looks(int[][] first) {
        int[] his = {0, 0, 1, 1, 2, 2, 3, 3, 5, 5, 6, 6, 8, 8, 4, 4, 7, 7};
        int[] hers = {0, 0, 1, 1, 2, 2, 4, 4, 5, 5, 7, 7, 8, 8};
        int[][] out = java.util.Arrays.copyOf(first, first.length + 51 + 40 + 40 + his.length + hers.length + 4);
        int at = first.length;
        java.util.Arrays.fill(out, at, at += 51, new int[] {12, 1});
        java.util.Arrays.fill(out, at, at += 40, new int[] {12, 0});
        java.util.Arrays.fill(out, at, at += 40, new int[] {12, 1});
        for (int trade : his) {
            out[at++] = new int[] {trade, 0};
        }
        for (int trade : hers) {
            out[at++] = new int[] {trade, 1};
        }
        // the jewelers, two men and two women: one to a town
        for (int female = 0; female < 4; female++) {
            out[at++] = new int[] {14, female / 2};
        }
        return out;
    }

    /** Every look of a trade, the men's and the women's apart: {@code [trade * 2 + female]}. */
    private static final int[][] KIN = kin();

    private static int[][] kin() {
        int[][] out = new int[SeaTalk.Trade.values().length * 2][];
        for (int k = 0; k < out.length; k++) {
            int of = k;
            out[k] = java.util.stream.IntStream.range(0, LOOKS.length).filter(i -> LOOKS[i][0] * 2 + LOOKS[i][1] == of).toArray();
        }
        return out;
    }

    /**
     * The look somebody new to a village goes by, of the trade and the sex of {@code look}: the one that is theirs ({@code seed}) out of all
     * there are, or the next one that nobody there wears ({@code worn}); so no two in a village are alike while there are looks left.
     */
    public static int fresh(int look, int seed, java.util.function.IntPredicate worn) {
        int[] of = LOOKS[Math.floorMod(look, LOOKS.length)];
        int[] kin = KIN[of[0] * 2 + of[1]];
        int first = Math.floorMod(seed * 0x9E3779B1 >>> 5, kin.length);
        for (int i = 0; i < kin.length; i++) {
            int at = kin[(first + i) % kin.length];
            if (!worn.test(at)) {
                return at;
            }
        }
        return kin[first];
    }

    /** The look a woman with no trade goes by, by who she is ({@code seed}): one of the plain six or of {@link #GIRLS}, always the same one. */
    public static int girl(int seed) {
        int n = Math.floorMod(seed * 0x9E3779B1 >>> 7, PLAINS / 2 + GIRL_COUNT);
        return n < PLAINS / 2 ? PLAIN + PLAINS / 2 + n : GIRLS + n - PLAINS / 2;
    }

    /** {@code look}, or for a woman's with no trade the one of all of theirs that is hers ({@link #girl}). */
    public static int own(int look, int seed) {
        int at = Math.floorMod(look, LOOKS.length);
        return female(at) && trade(at) == SeaTalk.Trade.TOWNSFOLK ? girl(seed) : at;
    }

    /**
     * Whether one of the townsfolk has no place where they are, and goes once out of sight: not one who stays (a village's own, a partner,
     * a friend of a player's), nor a ship's while she is there ({@code aboard}), nor an event's, nor in a village; a traveling merchant
     * only once the day is over.
     */
    public static boolean stray(boolean stays, boolean aboard, boolean event, boolean village, boolean traveler, boolean day) {
        return !stays && !aboard && !event && !village && !(traveler && day);
    }

    /** A look with no trade, a man's or a woman's: what a town counts one who has given theirs up as. */
    public static int plainLook(boolean female) {
        return PLAIN + (female ? PLAINS / 2 : 0);
    }

    /**
     * Whether a villager first met, dressed for {@code trade}, has none after all and goes in clothes of their own: so many in a hundred
     * of a trade a town has more than enough of, never one it needs ({@code seed}: theirs, so the answer is always the same).
     */
    public static boolean plain(SeaTalk.Trade trade, int seed) {
        int share = switch (trade) {
            case COOK -> 65;
            case SAILOR -> 50;
            case FARMER, FISHER, DOCKHAND -> 40;
            case MERCHANT -> 30;
            default -> 0;
        };
        return ((seed * 0x9E3779B9) >>> 8) % 100 < share;
    }

    public static boolean female(int look) {
        return LOOKS[Math.floorMod(look, LOOKS.length)][1] == 1;
    }

    /** 5.1.2: a look of {@code trade}'s (the first; 0 if none is dressed for it). */
    public static int lookOf(SeaTalk.Trade trade) {
        for (int i = 0; i < LOOKS.length; i++) {
            if (trade(i) == trade) {
                return i;
            }
        }
        return 0;
    }

    /** One of the looks of {@code trade}, a man's or a woman's by {@code roll} (of those with none, as many men's as women's: {@link #fresh}). */
    public static int lookOf(SeaTalk.Trade trade, int roll) {
        if (trade == SeaTalk.Trade.TOWNSFOLK) {
            return plainLook((roll & 1) == 1);
        }
        int[] his = KIN[trade.ordinal() * 2];
        int[] hers = KIN[trade.ordinal() * 2 + 1];
        if (his.length + hers.length == 0) {
            return 0;
        }
        int k = Math.floorMod(roll, his.length + hers.length);
        return k < his.length ? his[k] : hers[k - his.length];
    }

    public static SeaTalk.Trade trade(int look) {
        return SeaTalk.Trade.values()[LOOKS[Math.floorMod(look, LOOKS.length)][0]];
    }
}

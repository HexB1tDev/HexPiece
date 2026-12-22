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
 * 4.1.9 (the owner: "new civilian mob (like humans in hexghoul)"): the townsfolk's numbers (pure, tested): their looks (tools/npc_skins.py
 * paints civilian_<look>.png in this order, each dressed for its trade), how often they turn up and how many at most, how they run.
 */
public final class CivilianRules {
    /** Each look: {trade (SeaTalk.Trade ordinal), female (1) or not (0)}. */
    public static final int[][] LOOKS = {{0, 0}, {0, 1}, {1, 0}, {1, 1}, {2, 0}, {2, 1}, {3, 0}, {4, 1}, {5, 0}, {5, 1}, {6, 0}, {7, 1},
        // 5.4.7: the cooks, a man and a woman (looks past the first twelve: a townsperson's look is kept, so none already met changes)
        {8, 0}, {8, 1},
        // a town's nobles and its mayor, a man and a woman each: only ever settled in a town (server/Towns), never passing through
        {9, 0}, {9, 1}, {10, 0}, {10, 1}};
    /** How many of the looks are ordinary townsfolk's: anyone's who turns up by chance. */
    public static final int ORDINARY = 14;
    public static final double HEALTH = 20.0;
    public static final double SPEED = 0.28;
    /**
     * Travellers come by on an island by day (server/CivilianSpawner): one try for each player every EVERY ticks with CHANCE, one or two
     * together, none where CROWD townsfolk are about already within CROWD_RANGE: a town has its own people. They walk on through, PAST
     * beyond the player and up to WIDE to a side, for at most WALK ticks.
     */
    public static final int EVERY = 600;
    public static final float CHANCE = 0.3F;
    public static final int CROWD = 4;
    public static final double CROWD_RANGE = 64.0;
    public static final double PAST = 40.0;
    public static final double WIDE = 20.0;
    public static final long WALK = 2400L;
    /** 6.0.7: they come this near to this far out, on a spot no player sees (server/Arrivals). */
    public static final double NEAR = 40.0;
    public static final double FAR = 80.0;
    /** How near a fight makes them run, and for how long they run (ticks); how fast. */
    public static final double FIGHT_NEAR = 12.0;
    public static final int RUN_TICKS = 120;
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

    /** One of the looks of {@code trade}, a man's or a woman's by {@code roll}. */
    public static int lookOf(SeaTalk.Trade trade, int roll) {
        int n = 0;
        for (int i = 0; i < LOOKS.length; i++) {
            n += trade(i) == trade ? 1 : 0;
        }
        int k = n == 0 ? 0 : Math.floorMod(roll, n);
        for (int i = 0; i < LOOKS.length; i++) {
            if (trade(i) == trade && k-- == 0) {
                return i;
            }
        }
        return 0;
    }

    public static SeaTalk.Trade trade(int look) {
        return SeaTalk.Trade.values()[LOOKS[Math.floorMod(look, LOOKS.length)][0]];
    }
}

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
package com.hexhaki.piece;

/**
 * Where a player stands in the world, as the sea's people see it (pure): their flag, their renown (a pirate's bounty, a marine's honor),
 * the rank they stand at (career/CareerRules) and the band their lines are written for ({@link #band}: six a side, from the pirate nobody
 * to the King of the Pirates, from the recruit to the Fleet Admiral; a drifter's own).
 */
public record Standing(Faction side, long renown, int rank) {
    public static final Standing NONE = new Standing(Faction.UNSET, 0L);
    /** The bands: a pirate's (by bounty), a marine's (by honor), a drifter's. */
    public static final String[] PIRATE_BANDS = {"p0", "p1", "p2", "p3", "p4", "p5"};
    public static final String[] MARINE_BANDS = {"m0", "m1", "m2", "m3", "m4", "m5"};
    public static final String NEUTRAL = "n";
    /**
     * The renown each band starts at: Grunt to Rookie, Dangerous, Super-Nova, Warlord, Yonko, King Of The Pirates, and a marine's
     * Recruit to Petty Officer, Lieutenant, Captain, Vice Admiral, Admiral, Fleet Admiral.
     */
    static final long[] FROM = {0L, 20_000_000L, 100_000_000L, 750_000_000L, 2_500_000_000L, 5_000_000_000L};
    /** The first rank of the second band; every rank after it has a band of its own. */
    private static final int SECOND = 3;

    /** With the rank the renown alone gives. */
    public Standing(Faction side, long renown) {
        this(side, renown, PieceRules.rank(side, renown));
    }

    /** 5.1.2: the least renown of band {@code level} (the same for a pirate's bounty and a marine's honor). */
    public static long least(int level) {
        return FROM[Math.max(0, Math.min(FROM.length - 1, level))];
    }

    /** Its band's index (0 to 5; 0 for a drifter). */
    public int level() {
        return this.side.choice() ? Math.max(0, this.rank - SECOND + 1) : 0;
    }

    /** The band its lines are written for: "p0" to "p5", "m0" to "m5", "n". */
    public String band() {
        return this.side == Faction.PIRATE ? PIRATE_BANDS[level()] : this.side == Faction.MARINE ? MARINE_BANDS[level()] : NEUTRAL;
    }

    /** Its exact title ("Supernova", "Vice Admiral"; "Drifter"). */
    public String title() {
        return this.side.choice() ? PieceRules.rankName(this.side, this.rank) : PieceRules.title(this.side, 0L);
    }

    /** An Admiral or the Fleet Admiral: every pirate is terrified of them . */
    public boolean admiral() {
        return this.side == Faction.MARINE && this.level() >= 4;
    }

    /** Its bounty as the posters print it ("300,000,000"), or its honor. */
    public String figure() {
        return PieceRules.berries(this.renown);
    }

    /** Known far and wide: a pirate from Warlord up, a marine from Vice Admiral up. */
    public boolean famous() {
        return this.side.choice() && level() >= 3;
    }
}

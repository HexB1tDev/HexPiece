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
 * 4.2.7 (the owner: "We need like reactions to every different like rank for every single thing. It's like a grand pirate, just being
 * like, okay, yeah, fine. To just, just being a normal person, if you're neutral ... I also need pirates to like be like terrified of
 * you, and I mean terrified if you reach admiral"): where a player stands in the world, as the sea's people see it (pure): their flag and
 * renown (a pirate's bounty, a marine's honor), their exact title (PieceRules.title), and the band their lines are written for
 * ({@link #band}: six a side, from the pirate nobody to the King of the Pirates, from the recruit to the Fleet Admiral; a drifter's own).
 */
public record Standing(Faction side, long renown) {
    public static final Standing NONE = new Standing(Faction.UNSET, 0L);
    /** The bands: a pirate's (by bounty), a marine's (by honor), a drifter's. */
    public static final String[] PIRATE_BANDS = {"p0", "p1", "p2", "p3", "p4", "p5"};
    public static final String[] MARINE_BANDS = {"m0", "m1", "m2", "m3", "m4", "m5"};
    public static final String NEUTRAL = "n";
    /**
     * Where each band starts: a pirate's bounty (4.5.1's titles: Grunt to Rookie, Dangerous, Super-Nova, Warlord, Emperor Of The Sea,
     * King Of The Pirates).
     */
    static final long[] PIRATE_FROM = {0L, 20_000_000L, 100_000_000L, 750_000_000L, 2_500_000_000L, 5_000_000_000L};
    /** A marine's honor (Recruit to Petty Officer, Lieutenant, Captain, Vice Admiral, Admiral, Fleet Admiral). */
    static final long[] MARINE_FROM = {0L, 20_000_000L, 100_000_000L, 750_000_000L, 2_500_000_000L, 5_000_000_000L};

    /** 5.1.2: the least renown of band {@code level} (the same for a pirate's bounty and a marine's honor). */
    public static long least(int level) {
        return PIRATE_FROM[Math.max(0, Math.min(PIRATE_FROM.length - 1, level))];
    }

    /** Its band's index (0 to 5; 0 for a drifter). */
    public int level() {
        long[] from = this.side == Faction.PIRATE ? PIRATE_FROM : this.side == Faction.MARINE ? MARINE_FROM : null;
        if (from == null) {
            return 0;
        }
        int level = 0;
        for (int i = 0; i < from.length; i++) {
            if (this.renown >= from[i]) {
                level = i;
            }
        }
        return level;
    }

    /** The band its lines are written for: "p0" to "p5", "m0" to "m5", "n". */
    public String band() {
        return this.side == Faction.PIRATE ? PIRATE_BANDS[level()] : this.side == Faction.MARINE ? MARINE_BANDS[level()] : NEUTRAL;
    }

    /** Its exact title ("Supernova", "Vice Admiral"; "Drifter"). */
    public String title() {
        return PieceRules.title(this.side, this.renown);
    }

    /** An Admiral or the Fleet Admiral: every pirate is terrified of them (the owner: "terrified if you reach admiral"). */
    public boolean admiral() {
        return this.side == Faction.MARINE && this.renown >= MARINE_FROM[4];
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

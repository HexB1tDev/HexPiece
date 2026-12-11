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
package com.hexhaki.piece.wanted;

/**
 * 4.5.2 (the owner: "Bounty Can be viewed in the P menu, however it only gets updated every 5 minecraft day cycles, when it does a
 * wanted poster is dropped from a seagull that flies over the player then disappears. (not for marines)"): when a pirate's bounty is
 * published (pure, tested in WorldTests). A pirate's renown grows as they earn it, but the world (the P menu, the title before their
 * name, the sea's people) knows the bounty of their last poster; every {@link #DAYS} Minecraft days, if it has changed, a new poster is
 * published and a seagull brings it ({@link GullFlight}).
 */
public final class BountyPosting {
    private BountyPosting() {
    }

    /** Minecraft days between two posters. */
    public static final int DAYS = 5;
    /** A Minecraft day's ticks. */
    public static final long DAY = 24000L;

    /** The world's day number at {@code dayTime} (the level's day time: it runs on through sleeping and /time). */
    public static long day(long dayTime) {
        return Math.floorDiv(dayTime, DAY);
    }

    /** Whether a poster is due: {@link #DAYS} days or more since the last one, and the bounty changed since. */
    public static boolean due(long today, long postedDay, long renown, long posted) {
        return today - postedDay >= DAYS && renown != posted;
    }

    /** 4.6.2: whether a bounty going from {@code posted} to {@code renown} lifts a pirate to a higher rank (a poster brought then). */
    public static boolean rankUp(long posted, long renown) {
        return com.hexhaki.piece.PieceRules.rank(com.hexhaki.piece.Faction.PIRATE, renown)
            > com.hexhaki.piece.PieceRules.rank(com.hexhaki.piece.Faction.PIRATE, posted);
    }

    /** Days until the next poster may come (0: at the next check). */
    public static long daysLeft(long today, long postedDay) {
        return Math.max(0L, DAYS - (today - postedDay));
    }

    /** The poster's tooltip: its words as the posters print them. */
    public static String[] tooltip(String name, String title, long bounty) {
        return new String[] {"WANTED - DEAD OR ALIVE", name, title, com.hexhaki.piece.PieceRules.berries(bounty) + " berries"};
    }
}

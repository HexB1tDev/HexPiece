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
 * When a pirate's bounty is
 * published (pure, tested in WorldTests). A pirate's renown grows as they earn it, but the world (the P menu, the title before their
 * name, the sea's people) knows the bounty of their last poster; every {@link #DAYS} Minecraft days, if it has changed, a new poster is
 * published and a seagull brings it ({@link GullFlight}). The very first one comes as soon as there is anything to print. What waits for the
 * next one is told beside the bounty ({@link MyPoster}), and each poster says what it is for ({@link BountyTally}).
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

    /** Whether a poster is due: {@link #DAYS} days or more since the last one, and the bounty changed since; the first bounty of all at once. */
    public static boolean due(long today, long postedDay, long renown, long posted) {
        return renown != posted && (posted <= 0L || today - postedDay >= DAYS);
    }

    /** Whether a bounty going from {@code posted} to {@code renown} lifts a pirate of {@code deeds} to a higher rank (a poster brought then). */
    public static boolean rankUp(long posted, long renown, com.hexhaki.piece.career.CareerRules.Deeds deeds) {
        return com.hexhaki.piece.career.CareerRules.rank(com.hexhaki.piece.Faction.PIRATE, renown, deeds)
            > com.hexhaki.piece.career.CareerRules.rank(com.hexhaki.piece.Faction.PIRATE, posted, deeds);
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

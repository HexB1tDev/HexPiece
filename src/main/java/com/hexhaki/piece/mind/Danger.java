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
package com.hexhaki.piece.mind;

import com.hexhaki.piece.Faction;
import com.hexhaki.piece.FruitRanks;
import com.hexhaki.piece.Standing;

/**
 * How dangerous somebody is, as the sea's people judge them (pure), on one scale for players and fighters alike: a recruit counts about 3.
 * A player is judged by their name (the bounty or the honor everyone has read about), by the fruit a wanted name is known for, by what
 * they were just seen doing, and by how hurt they are: a monster on its last legs gives a coward heart.
 */
public final class Danger {
    /** By the band of a player's name (Standing.level: 0 to 5). */
    static final double[] NAME = {3.0, 6.0, 13.0, 32.0, 62.0, 100.0};
    /** By rank of the fruit (FruitRanks.Rank), once its eater has a name, or has been seen to use it. */
    static final double[] FRUIT = {1.5, 3.0, 7.0, 15.0, 26.0};
    /** Every one they were seen to kill of late, and the most that counts. */
    static final double KILL = 3.0;
    static final double KILLS = 36.0;
    /** In a great form of a power (a giant, a dragon, Gear 5). */
    static final double FORM = 18.0;
    /** By a fighter's rank in the players' tables (SeaFighter.seaRank: 0 a recruit, 2 an officer, 4 a captain and over). */
    static final double[] RANK = {3.0, 4.5, 7.0, 10.0, 15.0, 24.0};
    /** One of the five warlords; one of the sea's legends. */
    public static final double WARLORD = 70.0;
    public static final double LEGEND = 160.0;
    /** From this a man alone is a fool to stand in the way. */
    public static final double GREAT = 30.0;

    private Danger() {
    }

    /**
     * A player's: {@code stands} who they are, {@code fruit} the rank of their fruit (null: none), {@code shown} whether they were seen to
     * use it, {@code form} whether they are in a great form of it, {@code killed} how many they were seen to kill of late (it fades),
     * {@code health} what is left of theirs (0 to 1).
     */
    public static double player(Standing stands, FruitRanks.Rank fruit, boolean shown, boolean form, double killed, double health) {
        double by = NAME[Math.max(0, Math.min(NAME.length - 1, stands.level()))];
        if (stands.side() == Faction.UNSET) {
            by = NAME[0];
        }
        if (fruit != null && (shown || stands.level() >= 1)) {
            by += FRUIT[fruit.ordinal()];
        }
        if (form) {
            by += FORM;
        }
        by += Math.min(KILLS, Math.max(0.0, killed) * KILL);
        return by * (0.45 + 0.55 * clamp(health));
    }

    /** A fighter's: its rank, how many times as hard as the first island's it hits ({@code might}), whether it has a gun, its health (0 to 1). */
    public static double fighter(int seaRank, double might, boolean gun, double health) {
        double by = RANK[Math.max(0, Math.min(RANK.length - 1, seaRank))];
        return by * Math.sqrt(Math.max(1.0, might)) * (gun ? 1.25 : 1.0) * (0.4 + 0.6 * clamp(health));
    }

    static double clamp(double x) {
        return Math.max(0.0, Math.min(1.0, x));
    }
}

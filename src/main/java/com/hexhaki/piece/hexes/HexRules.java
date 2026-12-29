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
package com.hexhaki.piece.hexes;

import com.hexhaki.piece.PieceRules;
import java.util.function.IntUnaryOperator;

/**
 * Hexes, the sea's money (pure): what one is worth, how it is written, and what the people and ships of the sea carry. A player's Hexes
 * are a number, never a stack in the pack: the purse they carry, which falls with them, and what lies in the bank, which does not
 * ({@link Account}). On the ground or in a chest they are a pouch ({@link HexItem}) carried as any item is until its owner puts it into the purse with a right click.
 *
 * <p>Prices are held together by one measure: {@link #GEM} Hexes to an emerald. Everything the sea pays out is small against what its
 * traders ask, and grows with the danger of getting it.
 */
public final class HexRules {
    /** The pouch's item. */
    public static final String ITEM = "hexhaki:hexes";
    /** What an emerald is worth. */
    public static final int GEM = 25;
    /** The most Hexes one account holds. */
    public static final long MOST = 999_999_999_999L;
    /** The bank is shut to someone struck or striking less than this long ago (ticks): a purse is not saved in the middle of a fight. */
    public static final long FIGHT = 160L;
    /** Whoever leaves the game less than this long after another player struck them (ticks) leaves their purse where they stood. */
    public static final long FLED = 200L;

    /** What a fighter of the sea carries, least and most, by rank: a grunt, an officer, a captain; and what a townsperson does. */
    static final int[][] FIGHTER = {{8, 20}, {45, 90}, {160, 280}};
    static final int[] TOWNSFOLK = {5, 15};
    /** What a townsperson saved gives, how near their pursuer must fall, and how seldom one player is thanked so (ticks). */
    static final int[] THANKED = {20, 45};
    public static final double THANKS_NEAR = 14.0;
    public static final long THANKS_EVERY = 600L;
    public static final String[] THANKS = {"You saved me! Here, please, take this.", "I thought I was done for. Thank you!",
        "Bless you. It isn't much, but it's yours.", "My family will hear about this. Take it, I insist!"};
    /** What a sunk ship's chests hold in all, least and most, by her tier: a starter, a medium hull, a flagship. */
    static final int[][] CARGO = {{150, 300}, {450, 800}, {1300, 2200}};
    /** What lies beside the fruit in a buried chest, by its map's rank (common to mythical). */
    public static final int[][] BURIED = {{300, 500}, {700, 1100}, {1800, 2600}, {4000, 6000}, {9000, 14000}};
    /** What a legend's chest holds. */
    public static final int LEGEND = 40_000;

    private HexRules() {
    }

    /** "1 Hex", "1,250 Hexes". */
    public static String say(long amount) {
        return PieceRules.berries(amount) + (amount == 1 ? " Hex" : " Hexes");
    }

    /** Short, for a button or a narrow line: "950", "12.5K", "3.2M". */
    public static String brief(long amount) {
        if (amount < 10_000) {
            return PieceRules.berries(amount);
        }
        double v = amount;
        String[] unit = {"", "K", "M", "B"};
        int k = 0;
        while (v >= 1000.0 && k < unit.length - 1) {
            v /= 1000.0;
            k++;
        }
        double down = Math.floor(v * 10.0) / 10.0;
        return (down == Math.floor(down) ? String.valueOf((long) down) : String.format(java.util.Locale.ROOT, "%.1f", down)) + unit[k];
    }

    static int between(int[] range, IntUnaryOperator rand) {
        return range[0] + rand.applyAsInt(range[1] - range[0] + 1);
    }

    /** What a fighter of {@code rank} (0 grunt, 1 officer, 2 captain) drops. */
    public static int fighter(int rank, IntUnaryOperator rand) {
        return between(FIGHTER[Math.max(0, Math.min(FIGHTER.length - 1, rank))], rand);
    }

    public static int townsfolk(IntUnaryOperator rand) {
        return between(TOWNSFOLK, rand);
    }

    public static int thanks(IntUnaryOperator rand) {
        return between(THANKED, rand);
    }

    /**
     * The Hexes in each of a sunk ship's chests ({@code tier} 1 to 3; {@code ranks} the chests' ranks, 0 common to 4 mythical): her
     * strongbox shared out unevenly, more to the finer chests, none empty.
     */
    public static int[] cargo(int tier, int[] ranks, IntUnaryOperator rand) {
        int total = between(CARGO[Math.max(1, Math.min(3, tier)) - 1], rand);
        int n = ranks.length;
        int[] out = new int[n];
        int[] weight = new int[n];
        int sum = 0;
        for (int i = 0; i < n; i++) {
            weight[i] = 2 + rand.applyAsInt(5) + 3 * Math.max(0, ranks[i]);
            sum += weight[i];
        }
        int left = total;
        for (int i = 0; i < n; i++) {
            out[i] = i == n - 1 ? left : Math.max(1, total * weight[i] / sum);
            left -= out[i];
        }
        return out;
    }

    /** The Hexes beside the fruit in a buried chest whose map was of {@code rank} (0 common to 4 mythical). */
    public static int buried(int rank, IntUnaryOperator rand) {
        return between(BURIED[Math.max(0, Math.min(BURIED.length - 1, rank))], rand);
    }

    /** How a pouch of {@code amount} looks: 1 a few coins, 2 a handful, 3 a full pouch. */
    public static int look(long amount) {
        return amount < 50 ? 1 : amount < 500 ? 2 : 3;
    }
}

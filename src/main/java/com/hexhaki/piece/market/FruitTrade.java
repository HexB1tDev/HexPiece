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
package com.hexhaki.piece.market;

import com.hexhaki.piece.treasure.FruitLedger;

/**
 * What a Devil Fruit brings (pure), by its rank: a common one a good evening's pay, a mythical one, the only one of its kind in the world,
 * an island and more. Every buyer has an estimate of their own for every fruit, always the same: the Devil Fruit Dealers of the towns pay
 * from a fifth under its worth to a fifth over it, as many as they are brought, so asking on another island can pay; a noble buys one a
 * day and is seldom outbid. The fruit goes back to the sea: free again in the world's ledger, for a map to lead to. A map bought from the
 * merchant fleet always costs more than the richest fruit it can lead to brings, chest and all, so buying maps to sell their fruit never
 * pays; finding them does.
 */
public final class FruitTrade {
    /** Common, uncommon, rare, legendary, mythical. */
    static final int[] WORTH = {5_000, 12_000, 35_000, 120_000, 500_000};
    /** The least and the most of that a dealer pays, and a noble. */
    static final double[] DEALER = {0.8, 1.2};
    static final double[] NOBLE = {1.0, 1.3};

    public static int ranks() {
        return WORTH.length;
    }

    private FruitTrade() {
    }

    /** What the buyer of {@code seed}, a dealer or a noble, gives for the fruit {@code key}; 0 if it is none. */
    public static int price(String key, int seed, boolean dealer) {
        int rank = FruitLedger.rank(key);
        if (rank < 0) {
            return 0;
        }
        double[] share = dealer ? DEALER : NOBLE;
        int h = (seed * 31 + key.hashCode()) * 0x9E3779B1;
        h = (h ^ h >>> 15) * 0x85EBCA6B;
        double u = ((h ^ h >>> 13) >>> 8) / (double) (1 << 24);
        return round(WORTH[rank] * (share[0] + (share[1] - share[0]) * u));
    }

    /** As a buyer says it: to the 10 Hexes, a dear one to the 100. */
    private static int round(double hexes) {
        int to = hexes >= 10_000 ? 100 : 10;
        return (int) Math.round(hexes / to) * to;
    }

    /** The least and the most a dealer gives for any fruit of {@code rank}. */
    public static int[] range(int rank) {
        return new int[] {round(WORTH[rank] * DEALER[0]), round(WORTH[rank] * DEALER[1])};
    }

    /** The most a fruit of {@code rank} ever brings. */
    public static int most(int rank) {
        return round(WORTH[rank] * Math.max(DEALER[1], NOBLE[1]));
    }
}

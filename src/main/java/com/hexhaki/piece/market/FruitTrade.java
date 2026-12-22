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
 * What a noble pays for a Devil Fruit (pure): by its rank, a little more or less by the noble's own taste. A noble buys one a day. The
 * fruit goes back to the sea: free again in the world's ledger, for a map to lead to. A map bought from the merchant fleet always costs
 * more than the richest fruit it can lead to brings, chest and all, so buying maps to sell their fruit never pays; finding them does.
 */
public final class FruitTrade {
    /** Common, uncommon, rare, legendary, mythical. */
    static final int[] WORTH = {1_500, 3_000, 6_000, 12_000, 25_000};
    /** How far a noble's taste moves the price, either way. */
    static final double TASTE = 0.1;

    public static int ranks() {
        return WORTH.length;
    }

    private FruitTrade() {
    }

    /** What the noble of {@code seed} pays for the fruit {@code key}; 0 if it is none. */
    public static int price(String key, int seed) {
        int rank = FruitLedger.rank(key);
        if (rank < 0) {
            return 0;
        }
        double u = ((seed * 31 + key.hashCode()) * 0x9E3779B1 >>> 8) / (double) (1 << 24);
        return (int) (Math.round(WORTH[rank] * (1.0 + TASTE * (2.0 * u - 1.0)) / 10.0) * 10L);
    }

    /** The most a fruit of {@code rank} ever brings. */
    public static int most(int rank) {
        return (int) Math.ceil(WORTH[rank] * (1.0 + TASTE)) + 10;
    }
}

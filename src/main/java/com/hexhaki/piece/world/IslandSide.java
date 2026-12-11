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
package com.hexhaki.piece.world;

/**
 * 5.6.7 (the owner: "marine blockades should only be when entering an island dominated by the marines"): who holds an island, from
 * the world's seed and the island's own number (wanted/WantedRules.island): the Marines hold about a third ({@link #MARINE}), pirates
 * haunt a quarter ({@link #PIRATE}), the rest are free. The same in every session and on every machine. Pure.
 */
public final class IslandSide {
    public static final int FREE = 0;
    public static final int MARINE = 1;
    public static final int PIRATE = 2;
    /** The shares held by the Marines and haunted by pirates. */
    static final double MARINES = 0.32;
    static final double PIRATES = 0.25;

    private IslandSide() {
    }

    /** Who holds island {@code island} in the world of {@code seed}. */
    public static int of(long island, long seed) {
        long h = island * 0x9E3779B97F4A7C15L ^ (seed + 0x632BE59BD9B4E019L);
        h ^= h >>> 33;
        h *= 0xFF51AFD7ED558CCDL;
        h ^= h >>> 33;
        h *= 0xC4CEB9FE1A85EC53L;
        h ^= h >>> 33;
        double u = (h >>> 11) * 0x1.0p-53;
        return u < MARINES ? MARINE : u < MARINES + PIRATES ? PIRATE : FREE;
    }
}

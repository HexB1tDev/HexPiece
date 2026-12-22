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

import com.hexhaki.piece.wanted.WantedRules;

/**
 * An island as one number, the same wherever on it one stands: its cell's in the island field, not the cell of the spot itself (a large
 * island's coast can reach over its cell's edge). At sea, or on land the island field knows nothing of, the spot's own cell. Pure.
 */
public final class Islands {
    private Islands() {
    }

    public static long id(double x, double z, long seed) {
        double[] is = VillageGround.island(x, z, seed);
        return is == null ? WantedRules.island(x, z) : of((long) is[6], (long) is[7]);
    }

    /** The number of the island of cell (i, j) (as wanted/WantedRules numbers cells). */
    public static long of(long i, long j) {
        return (i << 32) ^ (j & 0xFFFFFFFFL);
    }
}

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
package com.hexhaki.piece.ruin;

import java.util.ArrayList;
import java.util.List;

/**
 * Where the woods come back on ground that has been worked (pure): as thick as they stood there before, no two trees in one place, none on
 * the way to a front. What a tree is, the land itself says (server/Regrowth takes its own trees' shapes).
 */
public final class Grove {
    /** The nearest and the farthest two trees are planted from each other, about (blocks). */
    static final double CLOSE = 4.0;
    static final double FAR = 26.0;

    /** One place for a tree: where, which of the trees there are (0 to 1), how it is turned (quarters). */
    public record Spot(int x, int z, double which, int turn) {
    }

    private Grove() {
    }

    /** The places for trees, {@code thick} of them to a square block, from (x0, z0) to (x1, z1); none for bare land. */
    public static List<Spot> spots(long seed, int x0, int z0, int x1, int z1, double thick) {
        List<Spot> out = new ArrayList<>();
        if (thick < 1.0 / (FAR * FAR)) {
            return out;
        }
        double step = Math.max(CLOSE, Math.sqrt(1.0 / thick));
        for (int i = (int) Math.floor(x0 / step); i <= (int) Math.floor(x1 / step); i++) {
            for (int k = (int) Math.floor(z0 / step); k <= (int) Math.floor(z1 / step); k++) {
                int x = (int) Math.floor((i + 0.12 + 0.76 * Grain.at(seed, i, 1, k)) * step);
                int z = (int) Math.floor((k + 0.12 + 0.76 * Grain.at(seed, i, 2, k)) * step);
                if (x >= x0 && x <= x1 && z >= z0 && z <= z1) {
                    out.add(new Spot(x, z, Grain.at(seed, i, 3, k), (int) (Grain.at(seed, i, 4, k) * 4.0)));
                }
            }
        }
        return out;
    }
}

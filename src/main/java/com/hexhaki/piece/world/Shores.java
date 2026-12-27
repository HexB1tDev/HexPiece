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

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * The shores of the islands about a spot of the sea, from the world's seed alone (world/IslandField), so no chunk need be made to know of
 * them. Pure.
 */
public final class Shores {
    /** The island's number (world/Islands), its shore nearest the spot, how far off that is (0 on the island itself), and its middle's way. */
    public record Shore(long island, double x, double z, double away, double inX, double inZ) {
        /** A spot of the island {@code deep} blocks in from that shore, towards its middle. */
        public double[] inland(double deep) {
            return new double[] {this.x + this.inX * deep, this.z + this.inZ * deep};
        }
    }

    private Shores() {
    }

    /** Every island with its shore within {@code far} blocks of (x, z), the nearest first. */
    public static List<Shore> about(double x, double z, long seed, double far) {
        int ci = (int) Math.floor(x / IslandField.CELL);
        int cj = (int) Math.floor(z / IslandField.CELL);
        List<Shore> out = new ArrayList<>();
        for (int di = -1; di <= 1; di++) {
            for (int dj = -1; dj <= 1; dj++) {
                double[] is = IslandField.kept(ci + di, cj + dj, seed);
                if (is == null) {
                    continue;
                }
                double dx = x - is[0];
                double dz = z - is[1];
                double off = Math.max(1.0e-6, Math.sqrt(dx * dx + dz * dz));
                double coast = IslandField.coast(is, Math.atan2(dz, dx));
                double away = Math.max(0.0, off - coast);
                if (away <= far) {
                    double at = Math.min(off, coast);
                    out.add(new Shore(Islands.of(ci + di, cj + dj), is[0] + dx / off * at, is[1] + dz / off * at, away, -dx / off, -dz / off));
                }
            }
        }
        out.sort(Comparator.comparingDouble(Shore::away));
        return out;
    }
}

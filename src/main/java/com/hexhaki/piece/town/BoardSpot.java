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
package com.hexhaki.piece.town;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Where a town's quest board stands (pure): three blocks wide and as high, on level ground under the open sky, a few steps from the middle of
 * the town and looking toward it, nobody's door behind or beside it. It is set down among what is there and never moves a block.
 */
public final class BoardSpot {
    /** The ground of a town, as it is now. */
    public interface Land {
        /** The first level over the highest thing at (x, z), leaves left out. */
        int top(int x, int z);

        /** Whether nothing is in the way at (x, y, z). */
        boolean open(int x, int y, int z);

        /** Whether one stands on (x, y, z). */
        boolean firm(int x, int y, int z);

        /** Whether (x, y, z) is part of a door. */
        boolean door(int x, int y, int z);
    }

    /** The middle of the board's foot and the way it looks: 0 south, 1 west, 2 north, 3 east. */
    public record Spot(int x, int y, int z, int facing) {
        /** The block {@code side} to its right and {@code ahead} before it. */
        int[] at(int side, int ahead) {
            return new int[] {this.x + X[this.facing] * ahead + Z[this.facing] * side, this.z + Z[this.facing] * ahead - X[this.facing] * side};
        }
    }

    public static final int[] X = {0, -1, 0, 1};
    public static final int[] Z = {1, 0, -1, 0};
    /** How far from the middle it is looked for, and where first. */
    static final int LEAST = 4;
    static final int MOST = 26;
    static final int BEST = 9;

    private BoardSpot() {
    }

    /** The way that looks from (x, z) to (toX, toZ), along the longer of the two. */
    public static int toward(int x, int z, int toX, int toZ) {
        int dx = toX - x;
        int dz = toZ - z;
        return Math.abs(dx) > Math.abs(dz) ? dx > 0 ? 3 : 1 : dz > 0 ? 0 : 2;
    }

    /** Whether the board has its place at {@code s}. */
    public static boolean stands(Land land, Spot s) {
        for (int side = -1; side <= 1; side++) {
            for (int ahead = 0; ahead <= 2; ahead++) {
                int[] at = s.at(side, ahead);
                if (!land.firm(at[0], s.y - 1, at[1]) || ahead == 0 && land.top(at[0], at[1]) > s.y) {
                    return false;
                }
                for (int up = 0; up < (ahead == 0 ? 3 : 2); up++) {
                    if (!land.open(at[0], s.y + up, at[1])) {
                        return false;
                    }
                }
            }
            for (int ahead = -1; ahead <= 1; ahead++) { // its roof
                int[] at = s.at(side, ahead);
                if (!land.open(at[0], s.y + 3, at[1])) {
                    return false;
                }
            }
        }
        for (int side = -3; side <= 3; side++) {
            for (int ahead = -2; ahead <= 2; ahead++) {
                int[] at = s.at(side, ahead);
                if (land.door(at[0], s.y, at[1]) || land.door(at[0], s.y + 1, at[1])) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * A place about (x, z), the nearest first to {@link #BEST} blocks from it; null if there is none. {@code level}: what level the streets
     * lie on there (x, z to y; the least number there is: none).
     */
    public static Spot about(Land land, int x, int z, java.util.function.IntBinaryOperator level) {
        List<int[]> all = new ArrayList<>();
        for (int dx = -MOST; dx <= MOST; dx++) {
            for (int dz = -MOST; dz <= MOST; dz++) {
                double away = Math.hypot(dx, dz);
                if (away >= LEAST && away <= MOST) {
                    all.add(new int[] {x + dx, z + dz, (int) Math.round(Math.abs(away - BEST) * 100.0)});
                }
            }
        }
        all.sort(Comparator.comparingInt(at -> at[2]));
        for (int[] at : all) {
            int y = level.applyAsInt(at[0], at[1]);
            if (y == Integer.MIN_VALUE) {
                continue;
            }
            Spot s = new Spot(at[0], y, at[1], toward(at[0], at[1], x, z));
            if (stands(land, s)) {
                return s;
            }
        }
        return null;
    }

    /** A place on the square of a town of {@code plan}'s, off the ways that cross it and clear of the great houses; else one about it. */
    public static Spot on(Land land, TownPlan plan) {
        for (int[] at : plan.boards()) {
            Spot s = new Spot(at[0], plan.level(at[0], at[1]) + 1, at[1], at[2]);
            if (stands(land, s)) {
                return s;
            }
        }
        return about(land, plan.midX, plan.midZ, (x, z) -> plan.what(x, z) == TownPlan.WILD ? Integer.MIN_VALUE : plan.level(x, z) + 1);
    }
}

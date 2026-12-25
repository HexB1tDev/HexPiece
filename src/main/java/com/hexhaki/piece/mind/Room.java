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

import java.util.ArrayDeque;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Where in a house somebody hides (pure): whoever comes in walks the floor in their mind, as far as it goes without another door, and takes
 * the best spot that is left: against a wall or in a corner, out of the line of the door, and well away from everybody hiding there already.
 * A house with no such spot left is full, and the next one looks for another.
 */
public final class Room {
    /** Whether somebody can stand at a block (feet and head free, firm ground under it). */
    @FunctionalInterface
    public interface Floor {
        boolean stands(int x, int y, int z);
    }

    /** The most of a floor that is looked over (blocks), and how far from where they came in. */
    static final int MOST = 90;
    static final int FAR = 7;
    /** Nobody hides nearer than this to another, nor to the door (blocks). */
    public static final double APART = 1.9;
    static final double DOOR = 1.9;

    private Room() {
    }

    private static long key(int x, int y, int z) {
        return (long) (x & 0x3FFFFFF) << 38 | (long) (z & 0x3FFFFFF) << 12 | y & 0xFFF;
    }

    /**
     * The block to hide at, for one who comes to {@code from} in the house whose door is {@code door} (null: none), {@code taken} the places
     * (x, y, z) of those hiding already; {@code seed}: of equals, not everybody likes the same. Null: there is no room left.
     */
    public static int[] pick(int[] from, int[] door, Floor floor, Collection<double[]> taken, int seed) {
        Set<Long> inside = new HashSet<>();
        Map<Long, int[]> cells = new HashMap<>();
        ArrayDeque<int[]> next = new ArrayDeque<>();
        next.add(from);
        inside.add(key(from[0], from[1], from[2]));
        while (!next.isEmpty() && cells.size() < MOST) {
            int[] at = next.poll();
            cells.put(key(at[0], at[1], at[2]), at);
            for (int i = 0; i < 4; i++) {
                int x = at[0] + (i == 0 ? 1 : i == 1 ? -1 : 0);
                int z = at[2] + (i == 2 ? 1 : i == 3 ? -1 : 0);
                if (Math.abs(x - from[0]) > FAR || Math.abs(z - from[2]) > FAR || door != null && x == door[0] && z == door[2]) {
                    continue;
                }
                for (int up : new int[] {0, 1, -1}) {
                    int y = at[1] + up;
                    if (inside.contains(key(x, y, z))) {
                        break;
                    }
                    if (floor.stands(x, y, z)) {
                        inside.add(key(x, y, z));
                        next.add(new int[] {x, y, z});
                        break;
                    }
                }
            }
        }
        int[] best = null;
        double most = Double.NEGATIVE_INFINITY;
        for (int[] at : cells.values()) {
            double off = 9.0;
            for (double[] other : taken) {
                if (Math.abs(other[1] - at[1]) < 2.5) {
                    off = Math.min(off, Math.hypot(other[0] - at[0] - 0.5, other[2] - at[2] - 0.5));
                }
            }
            double way = door == null ? 4.0 : Math.hypot(door[0] - at[0], door[2] - at[2]);
            if (off < APART || way < DOOR) {
                continue;
            }
            int walls = 0;
            for (int i = 0; i < 4; i++) {
                int x = at[0] + (i == 0 ? 1 : i == 1 ? -1 : 0);
                int z = at[2] + (i == 2 ? 1 : i == 3 ? -1 : 0);
                walls += cells.containsKey(key(x, at[1], z)) || cells.containsKey(key(x, at[1] + 1, z)) || cells.containsKey(key(x, at[1] - 1, z)) ? 0 : 1;
            }
            double score = Math.min(walls, 2) * 1.6 + Math.min(way, 6.0) * 0.5 + Math.min(off, 5.0) * 0.9 + (door != null && !seen(cells, door, at) ? 2.2 : 0.0)
                + Math.floorMod((at[0] * 31 + at[2]) * 17 + seed, 97) * 0.008;
            if (score > most) {
                most = score;
                best = at;
            }
        }
        return best;
    }

    /** Whether {@code at} is seen by whoever looks in at the door: not too far to its side, and nothing but open floor between the two. */
    static boolean seen(Map<Long, int[]> cells, int[] door, int[] at) {
        for (int i = 0; i < 4; i++) {
            int nx = i == 0 ? 1 : i == 1 ? -1 : 0;
            int nz = i == 2 ? 1 : i == 3 ? -1 : 0;
            if (cells.containsKey(key(door[0] + nx, door[1], door[2] + nz))) { // the way in
                int deep = (at[0] - door[0]) * nx + (at[2] - door[2]) * nz;
                int aside = Math.abs((at[0] - door[0]) * nz) + Math.abs((at[2] - door[2]) * nx);
                if (aside > deep * 0.9 + 0.4) {
                    return false;
                }
                break;
            }
        }
        int steps = Math.max(Math.abs(at[0] - door[0]), Math.abs(at[2] - door[2])) * 2;
        for (int i = 1; i < steps; i++) {
            int x = (int) Math.round(door[0] + (at[0] - door[0]) * (double) i / steps);
            int z = (int) Math.round(door[2] + (at[2] - door[2]) * (double) i / steps);
            if (!(x == door[0] && z == door[2]) && !cells.containsKey(key(x, at[1], z)) && !cells.containsKey(key(x, at[1] - 1, z))
                && !cells.containsKey(key(x, at[1] + 1, z))) {
                return false;
            }
        }
        return true;
    }
}

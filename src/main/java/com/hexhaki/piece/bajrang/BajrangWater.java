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
package com.hexhaki.piece.bajrang;

import java.util.HashMap;
import java.util.Map;

/**
 * Where the Bajrang Gun meets water, and what it may never touch there: a sea, a lake, a river, their beds and what stands in them. A
 * hole beside or under any of them would be a shaft of air with walls of water, tens of thousands of blocks changed twice over, so there
 * is none: the fist lands on the water's surface ({@link #lands}), and as soon as one column under it or within {@link #BESIDE} blocks of
 * it holds such water, the ground stays whole ({@link #near}). A well, a puddle or a field's channel (fewer than {@link #BODY} blocks
 * joined at their surface) is no such water. Lava lies as water does. Pure: the world is looked at through {@link Land}.
 */
public final class BajrangWater {
    /** What a block is to a falling fist: passed through (air, leaves, plants), ice, water or lava, or something that stands in its way. */
    public static final int OPEN = 0;
    public static final int ICE = 1;
    public static final int FLUID = 2;
    public static final int SOLID = 3;
    /** This many blocks of water joined at their surface are a sea's, a lake's or a river's. */
    static final int BODY = 32;
    /** Water under fewer solid blocks than this in a row counts (a pier, a bridge, a deck over it); under more it is the ground's own. */
    static final int COVER = 4;
    /** How far round the fist water still counts (blocks), so that no wall of the hole ever holds it back. */
    public static final int BESIDE = 3;
    /** How far a column is followed down for it. */
    static final int DEEPEST = 400;
    /** Nothing found in a column. */
    public static final int NONE = Integer.MIN_VALUE;
    /** How far a fist sinks into water (of its radius), and into ground that stays whole. */
    static final double SINKS = 0.3;
    static final double DENTS = 0.08;

    /** The world as this looks at it. */
    public interface Land {
        /** What stands at a block: {@link #OPEN}, {@link #ICE}, {@link #FLUID} or {@link #SOLID}. */
        int at(int x, int y, int z);

        /** The height to follow the column down from. */
        int surface(int x, int z);

        /** The lowest height there is. */
        int lowest();
    }

    private final Land land;
    /** Whether the water at a height of a column is a body's (kept, so that joined water is walked over once). */
    private final Map<Long, Boolean> known = new HashMap<>();

    public BajrangWater(Land land) {
        this.land = land;
    }

    /** The highest block of water or lava in the column, under no more than a thin cover, or {@link #NONE}. */
    public int water(int x, int z) {
        int solid = 0;
        int y = this.land.surface(x, z);
        for (int k = 0; k < DEEPEST && y >= this.land.lowest(); k++, y--) {
            switch (this.land.at(x, y, z)) {
                case FLUID -> {
                    return y;
                }
                case SOLID -> {
                    if (++solid >= COVER) {
                        return NONE;
                    }
                }
                default -> solid = 0;
            }
        }
        return NONE;
    }

    /** Whether the column holds a sea's, a lake's or a river's water ({@link #water}). */
    public boolean sea(int x, int z) {
        int y = this.water(x, z);
        return y != NONE && this.body(x, y, z);
    }

    /** Whether the water at a block is one with {@link #BODY} blocks of it or more, joined side by side at its height. */
    public boolean body(int x, int y, int z) {
        if (this.land.at(x, y, z) != FLUID) {
            return false;
        }
        Boolean was = this.known.get(key(x, y, z));
        if (was != null) {
            return was;
        }
        int[][] found = new int[BODY][];
        found[0] = new int[] {x, z};
        java.util.Set<Long> seen = new java.util.HashSet<>();
        seen.add(key(x, y, z));
        int n = 1;
        boolean body = false;
        for (int k = 0; k < n && !body; k++) {
            for (int side = 0; side < 4 && !body; side++) {
                int nx = found[k][0] + (side == 0 ? 1 : side == 1 ? -1 : 0);
                int nz = found[k][1] + (side == 2 ? 1 : side == 3 ? -1 : 0);
                if (!seen.add(key(nx, y, nz)) || this.land.at(nx, y, nz) != FLUID) {
                    continue;
                }
                body = Boolean.TRUE.equals(this.known.get(key(nx, y, nz)));
                found[n++] = new int[] {nx, nz};
                body |= n >= BODY;
            }
        }
        for (int k = 0; k < n; k++) {
            this.known.put(key(found[k][0], y, found[k][1]), body);
        }
        return body;
    }

    /** Whether a block may not be taken away: a sea's, a lake's or a river's water, or right beside or above it. */
    public boolean held(int x, int y, int z) {
        return this.body(x, y, z) || this.body(x + 1, y, z) || this.body(x - 1, y, z) || this.body(x, y, z + 1) || this.body(x, y, z - 1)
            || this.body(x, y - 1, z);
    }

    /** The top of the first block in the column's way: ice, water or what stands over it; NaN over nothing. */
    double top(int x, int z) {
        int y = this.land.surface(x, z);
        for (int k = 0; k < DEEPEST && y >= this.land.lowest(); k++, y--) {
            if (this.land.at(x, y, z) != OPEN) {
                return y + 1.0;
            }
        }
        return Double.NaN;
    }

    /** The top of the bed under the column's water (or of its ground), NaN over nothing. */
    public double bed(int x, int z) {
        int y = this.land.surface(x, z);
        int water = this.water(x, z);
        if (water != NONE) {
            y = water;
        }
        for (int k = 0; k < DEEPEST && y >= this.land.lowest(); k++, y--) {
            if (this.land.at(x, y, z) == SOLID) {
                return y + 1.0;
            }
        }
        return Double.NaN;
    }

    /** Whether any column under the landed fist of {@code path}'s, or within {@link #BESIDE} blocks of it, holds a sea's, a lake's or a river's water. */
    public boolean near(BajrangPath path) {
        double r = path.size();
        int reach = (int) Math.ceil(r * 1.25) + BESIDE + 1;
        int cx = (int) Math.floor(path.landX());
        int cz = (int) Math.floor(path.landZ());
        // by wide steps first: over open water one of the very first columns ends it
        for (int step : new int[] {8, 1}) {
            for (int x = cx - reach; x <= cx + reach; x += step) {
                for (int z = cz - reach; z <= cz + reach; z += step) {
                    if (BajrangImprint.under(path.across(x + 0.5, z + 0.5), path.aside(x + 0.5, z + 0.5), BESIDE / r) && this.sea(x, z)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /** Whether a block at the column's top may be broken by the shock: neither it nor what is beside it is under water or at its edge. */
    public boolean dry(int x, int z) {
        return this.water(x, z) == NONE && this.water(x + 1, z) == NONE && this.water(x - 1, z) == NONE && this.water(x, z + 1) == NONE
            && this.water(x, z - 1) == NONE;
    }

    /**
     * How a thrown fist comes to rest: the height it lands on, how deep it drives on from there, and whether that is on water. {@code
     * whole}: the ground stays whole, no hole is made.
     */
    public record Landing(double ground, double deep, boolean sea, boolean whole) {
    }

    /**
     * How {@code path}'s fist, not thrown yet, will land with {@code hits} keys hit, where {@code dry} is the ground found without water
     * (NaN: none) and {@code most} the depth it may drive in.
     */
    public Landing lands(BajrangPath path, int hits, double dry, double most) {
        double r = BajrangClock.size(hits, BajrangClock.power(hits));
        double[] tops = new double[121];
        double[] beds = new double[121];
        int n = 0;
        int wet = 0;
        for (int i = -5; i <= 5; i++) {
            for (int j = -5; j <= 5; j++) {
                double b = i * 0.13 - 0.05;
                double c = j * 0.19;
                if (BajrangImprint.low(b, c) <= BajrangImprint.NONE) {
                    continue;
                }
                int x = (int) Math.floor(path.landX() + (path.fx * b + path.fz * c) * r);
                int z = (int) Math.floor(path.landZ() + (path.fz * b - path.fx * c) * r);
                double top = this.top(x, z);
                if (Double.isNaN(top)) {
                    continue;
                }
                n++;
                if (this.sea(x, z)) {
                    double bed = this.bed(x, z);
                    tops[wet] = top;
                    beds[wet++] = Double.isNaN(bed) ? top - DEEPEST : bed;
                }
            }
        }
        if (wet * 2 > n) {
            java.util.Arrays.sort(tops, 0, wet);
            java.util.Arrays.sort(beds, 0, wet);
            double surface = tops[wet / 2];
            return new Landing(surface, Math.max(0.0, Math.min(Math.min(SINKS * r, most), surface - beds[wet / 2])), true, true);
        }
        if (Double.isNaN(dry)) {
            return new Landing(path.y, 0.0, false, false);
        }
        BajrangPath landed = new BajrangPath(path.x, path.y, path.z, path.fx, path.fz);
        landed.hits = hits;
        landed.power = BajrangClock.power(hits);
        return this.near(landed) ? new Landing(dry, Math.min(DENTS * r, most), false, true) : new Landing(dry, most, false, false);
    }

    private static long key(int x, int y, int z) {
        return (long) (x & 0x3FFFFFF) << 38 | (long) (z & 0x3FFFFFF) << 12 | y & 0xFFF;
    }
}

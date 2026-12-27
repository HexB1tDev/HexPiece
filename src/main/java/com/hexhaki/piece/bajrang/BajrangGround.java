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

import java.util.Arrays;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * The ground the Bajrang Gun's fist lands on, found the same way on the server and on the user's own screen: the solid ground under the
 * whole of the fist, not one column of it. Every sampled column is followed down past leaves, plants and water to the first block that
 * stands in the way, and the middle height of them all is the ground, so a lone tree, a pillar or a hole never leaves the fist
 * hanging in the air. Under a roof (a cave, the Nether) the ground is the one the user stands on. Over a sea, a lake or a river the
 * fist lands on the water ({@link #landing}).
 */
public final class BajrangGround {
    /** How far over the user's head a roof still counts as open sky (a tree, a house). */
    static final int ROOF = 12;
    /** How far down a column is followed. */
    static final int DEEPEST = 400;

    private BajrangGround() {
    }

    /** How {@code path}'s fist, not thrown yet, will land with {@code hits} keys hit: on the ground, or on the water (BajrangWater). */
    public static BajrangWater.Landing landing(Level level, BajrangPath path, int hits) {
        double r = BajrangClock.size(hits, BajrangClock.power(hits));
        double ground = under(level, path, r);
        // as deep as the ground goes: never through the bottom of the world (over nothing at all: the height it was thrown from)
        double deep = Double.isNaN(ground) ? 0.0 : Math.min(BajrangClock.deep(r), Math.max(0.0, ground - level.m_141937_() - 1.0));
        return water(level, path).lands(path, hits, ground, deep);
    }

    /** The water of {@code level} as {@code path}'s fist meets it. */
    public static BajrangWater water(Level level, BajrangPath path) {
        int roof = roof(level, path);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        return new BajrangWater(new BajrangWater.Land() {
            @Override
            public int at(int x, int y, int z) {
                pos.m_122178_(x, y, z);
                return level.m_46805_(pos) ? kind(level, pos) : BajrangWater.OPEN;
            }

            @Override
            public int surface(int x, int z) {
                pos.m_122178_(x, (int) path.y, z);
                return level.m_46805_(pos) ? Math.min(roof, level.m_6924_(Heightmap.Types.WORLD_SURFACE, x, z)) : this.lowest() - 1;
            }

            @Override
            public int lowest() {
                return level.m_141937_();
            }
        });
    }

    /** What the block at {@code pos} is to a falling fist (BajrangWater). */
    static int kind(Level level, BlockPos pos) {
        BlockState state = level.m_8055_(pos);
        if (state.m_60795_()) {
            return BajrangWater.OPEN;
        }
        if (!state.m_60819_().m_76178_()) {
            return BajrangWater.FLUID;
        }
        Block block = state.m_60734_();
        if (block == Blocks.f_50126_ || block == Blocks.f_50354_ || block == Blocks.f_50568_ || block == Blocks.f_50449_) {
            return BajrangWater.ICE;
        }
        return block instanceof LeavesBlock || state.m_60812_(level, pos).m_83281_() ? BajrangWater.OPEN : BajrangWater.SOLID;
    }

    /** The ground under a fist of {@code path}'s, its radius {@code r} as it lands, or NaN over nothing at all. */
    public static double under(Level level, BajrangPath path, double r) {
        int roof = roof(level, path);
        double[] found = new double[121];
        int n = 0;
        for (int i = -5; i <= 5; i++) {
            for (int j = -5; j <= 5; j++) {
                double b = i * 0.13 - 0.05;
                double c = j * 0.19;
                if (BajrangImprint.low(b, c) <= BajrangImprint.NONE) {
                    continue;
                }
                double x = path.landX() + (path.fx * b + path.fz * c) * r;
                double z = path.landZ() + (path.fz * b - path.fx * c) * r;
                double top = top(level, (int) Math.floor(x), (int) Math.floor(z), roof, true);
                if (!Double.isNaN(top)) {
                    found[n++] = top;
                }
            }
        }
        if (n == 0) {
            return Double.NaN;
        }
        Arrays.sort(found, 0, n);
        return found[n / 2];
    }

    /** The ground (or the water's surface) where the user comes down behind the hole, or {@code otherwise} over nothing. */
    public static double beside(Level level, BajrangPath path, double r, double otherwise) {
        double back = BajrangClock.clear(r);
        double top = top(level, (int) Math.floor(path.x - path.fx * back), (int) Math.floor(path.z - path.fz * back), roof(level, path), false);
        return Double.isNaN(top) ? otherwise : top;
    }

    /** Where columns are followed down from under a roof, or a height above every one under the open sky. */
    static int roof(Level level, BajrangPath path) {
        int over = level.m_6924_(Heightmap.Types.WORLD_SURFACE, (int) Math.floor(path.x), (int) Math.floor(path.z));
        return over > path.y + ROOF ? (int) Math.floor(path.y) + ROOF : Integer.MAX_VALUE;
    }

    /**
     * The top of the first block standing in the way down the column ({@code x}, {@code z}) from {@code roof} (or its surface), {@code
     * through} leaves and water or not; NaN over nothing.
     */
    static double top(Level level, int x, int z, int roof, boolean through) {
        int y = Math.min(roof, level.m_6924_(Heightmap.Types.WORLD_SURFACE, x, z));
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int k = 0; k < DEEPEST && y >= level.m_141937_(); k++, y--) {
            pos.m_122178_(x, y, z);
            BlockState state = level.m_8055_(pos);
            if (state.m_60795_()) {
                continue;
            }
            if (!through && !state.m_60819_().m_76178_()) {
                return y + 1.0;
            }
            if (through && state.m_60734_() instanceof LeavesBlock || state.m_60812_(level, pos).m_83281_()) {
                continue;
            }
            return y + 1.0;
        }
        return Double.NaN;
    }
}

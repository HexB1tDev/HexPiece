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
package com.hexhaki.piece.suna;

import com.hexhaki.piece.Loaded;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/**
 * The floor the Suna Suna no Mi's ground moves run on: the top of the solid ground (its collision boxes) or of the water under a point.
 * The server (where a cut, a sweep or a vortex strikes) and the client (where its sand is drawn) both read it from their own copy of
 * the world, so the cut climbs the same steps, runs down the same slopes and crosses the same water on every screen.
 */
public final class SandFloor {
    private SandFloor() {
    }

    /** The world's block cells as the floor sees them: the top of whatever fills cell (x, y, z), NaN when nothing does. */
    @FunctionalInterface
    public interface Cells {
        double top(int x, int y, int z);
    }

    /** {@code level}'s cells: collision boxes and fluids, and ships' hulls up to their decks (a wall to a cut running along the water). */
    public static Cells cells(Level level) {
        return (x, y, z) -> {
            double top = top(level, x, y, z);
            return com.hexhaki.piece.fleet.Hulls.within(level, x + 0.5, y + 0.5, z + 0.5) ? Math.max(y + 1.0, Double.isNaN(top) ? y : top) : top;
        };
    }

    /** The top of whatever fills block cell (x, y, z): its highest collision box or its fluid's surface; NaN when nothing fills it. */
    static double top(Level level, int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z);
        if (!Loaded.at(level, pos)) {
            return Double.NaN;
        }
        double best = Double.NaN;
        var state = level.m_8055_(pos);
        if (!state.m_60795_()) {
            var shape = state.m_60812_(level, pos);
            if (!shape.m_83281_()) {
                for (AABB box : shape.m_83299_()) {
                    best = Double.isNaN(best) ? box.f_82292_ : Math.max(best, box.f_82292_);
                }
            }
        }
        var fluid = level.m_6425_(pos);
        if (!fluid.m_76178_()) {
            double surface = fluid.m_76182_();
            best = Double.isNaN(best) ? surface : Math.max(best, surface);
        }
        return Double.isNaN(best) ? Double.NaN : y + Math.min(1.5, best);
    }

    /**
     * The floor at (x, z) for a point at height y: when y is inside the ground, the top of that ground (climbing at most {@code up}
     * cells); else the first ground found under it (at most {@code down} cells down). NaN when there is none within reach, or the
     * point is buried deeper than {@code up}. It depends only on the block cell of the point.
     */
    public static double at(Level level, double x, double y, double z, int up, int down) {
        return at(cells(level), x, y, z, up, down);
    }

    /** {@link #at(Level, double, double, double, int, int)} over any cells. */
    public static double at(Cells level, double x, double y, double z, int up, int down) {
        int bx = (int) Math.floor(x);
        int by = (int) Math.floor(y);
        int bz = (int) Math.floor(z);
        double here = level.top(bx, by, bz);
        if (!Double.isNaN(here)) {
            for (int k = 1; k <= up; k++) {
                double above = level.top(bx, by + k, bz);
                if (Double.isNaN(above)) {
                    return here;
                }
                here = above;
            }
            return Double.NaN;
        }
        for (int k = 1; k <= down; k++) {
            double below = level.top(bx, by - k, bz);
            if (!Double.isNaN(below)) {
                return below;
            }
        }
        return Double.NaN;
    }

    /**
     * The floor's height along a straight line on the ground: sampled every {@link #STEP} blocks from its start, each sample found
     * near the one before (up a step of at most {@code up} cells, down a drop of at most {@code down}). Where the floor cannot be
     * followed (a wall too high, a drop too deep) the line {@link #end ends}; past that point the last height is kept.
     */
    public static final class Path {
        public static final double STEP = 0.5;
        static final int MOST = 160;
        private final Cells level;
        private final double x;
        private final double z;
        private final double dx;
        private final double dz;
        private final int up;
        private final int down;
        private double[] heights = new double[24];
        private int count;
        private double end = Double.MAX_VALUE;

        /** A line from (x, y, z), y on the floor, toward (dx, dz) (any length; only its direction counts). */
        public Path(Cells level, double x, double y, double z, double dx, double dz, int up, int down) {
            this.level = level;
            this.x = x;
            this.z = z;
            double length = Math.hypot(dx, dz);
            this.dx = length < 1.0E-6 ? 0 : dx / length;
            this.dz = length < 1.0E-6 ? 1 : dz / length;
            this.up = up;
            this.down = down;
            this.heights[0] = y;
            this.count = 1;
        }

        /** The floor's height {@code along} blocks down the line (eased between samples). */
        public double height(double along) {
            double f = Math.max(0, along) / STEP;
            reach((int) Math.ceil(f) + 1);
            int i = Math.min(this.count - 1, (int) f);
            int j = Math.min(this.count - 1, i + 1);
            return this.heights[i] + (this.heights[j] - this.heights[i]) * (f - i);
        }

        /** How far the floor can be followed, sampling at least {@code along} blocks of it (MAX_VALUE when it never ends there). */
        public double end(double along) {
            reach((int) Math.ceil(Math.max(0, along) / STEP) + 1);
            return this.end;
        }

        /** How far {@code wx, wz} lies down the line (its projection on it). */
        public double along(double wx, double wz) {
            return (wx - this.x) * this.dx + (wz - this.z) * this.dz;
        }

        private void reach(int samples) {
            samples = Math.min(MOST, samples);
            while (this.count < samples) {
                double d = this.count * STEP;
                double before = this.heights[this.count - 1];
                double y = this.end < Double.MAX_VALUE ? Double.NaN
                    : at(this.level, this.x + this.dx * d, before + 0.25, this.z + this.dz * d, this.up, this.down);
                if (Double.isNaN(y)) {
                    if (this.end == Double.MAX_VALUE) {
                        this.end = (this.count - 1) * STEP;
                    }
                    y = before;
                }
                if (this.count == this.heights.length) {
                    this.heights = java.util.Arrays.copyOf(this.heights, this.heights.length * 2);
                }
                this.heights[this.count++] = y;
            }
        }
    }
}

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
package com.hexhaki.piece.client.yami;

import com.hexhaki.piece.yami.DarkArt;
import java.util.Arrays;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * How the ground lay round a place as the darkness came over it, for a sea of it to lie on: read once, before the server tears any of it
 * out, so that the sea stays where the ground was while what was under it goes. A pool that walks along with somebody reads it again as they
 * go ({@link #about}).
 */
final class DarkGround implements DarkArt.Lie {
    /** How far over and under the middle the ground is looked for, the nearest first. */
    private static final int[] STEPS = {0, 1, -1, 2, -2, 3, -3};
    private double x;
    private double y;
    private double z;
    private final int west;
    private final int north;
    private final int across;
    /** The height of the ground in every column; not a number where there is none near. */
    private final float[] high;

    DarkGround(ClientLevel level, Vec3 at, double reach) {
        int r = (int) Math.ceil(reach) + 1;
        this.about(at.f_82479_, at.f_82480_, at.f_82481_);
        this.west = (int) Math.floor(this.x) - r;
        this.north = (int) Math.floor(this.z) - r;
        this.across = 2 * r + 1;
        this.high = new float[this.across * this.across];
        int level0 = (int) Math.floor(at.f_82480_ - 0.01);
        for (int i = 0; i < this.across; i++) {
            for (int k = 0; k < this.across; k++) {
                int ox = i - r;
                int oz = k - r;
                this.high[i * this.across + k] = ox * ox + oz * oz <= (r + 1) * (r + 1) ? top(level, this.west + i, level0, this.north + k) : Float.NaN;
            }
        }
        if (Float.isNaN(this.high[r * this.across + r])) {
            Arrays.fill(this.high, (float) at.f_82480_); // over nothing at all: it hangs where it was put
        }
    }

    /** The same ground from another middle. */
    DarkGround about(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
        return this;
    }

    /** Whether ({@code x}, {@code z}) is in the block this was read round. */
    boolean round(double x, double z) {
        int r = this.across / 2;
        return (int) Math.floor(x) == this.west + r && (int) Math.floor(z) == this.north + r;
    }

    /** The top of the ground nearest {@code level}'s height {@code y} in a column: something to stand on with nothing over it. */
    private static float top(ClientLevel level, int x, int y, int z) {
        for (int step : STEPS) {
            double here = stands(level, x, y + step, z);
            if (here > 0.0 && stands(level, x, y + step + 1, z) <= 0.0) {
                return (float) (y + step + here);
            }
        }
        return Float.NaN;
    }

    /** How high what is in a block stands (0: nothing in it); water and lava as if full. */
    private static double stands(ClientLevel level, int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y, z);
        BlockState state = level.m_8055_(pos);
        if (state.m_60795_()) {
            return 0.0;
        }
        if (!level.m_6425_(pos).m_76178_()) {
            return 0.9;
        }
        double high = 0.0;
        for (AABB box : state.m_60812_(level, pos).m_83299_()) {
            high = Math.max(high, box.f_82292_);
        }
        return Math.min(1.0, high);
    }

    @Override
    public double at(double ox, double oz) {
        int i = (int) Math.floor(this.x + ox) - this.west;
        int k = (int) Math.floor(this.z + oz) - this.north;
        return i < 0 || k < 0 || i >= this.across || k >= this.across ? Double.NaN : this.high[i * this.across + k] - this.y;
    }

    @Override
    public double east() {
        return this.x - Math.floor(this.x);
    }

    @Override
    public double south() {
        return this.z - Math.floor(this.z);
    }
}

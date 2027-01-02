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
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * How the ground lay round a place as the darkness came over it, for a sea of it to lie on: read once, before the server tears any of it
 * out, so that the sea stays where the ground was while what was under it goes.
 */
final class DarkGround implements DarkArt.Lie {
    /** How far over and under the middle the ground is looked for, the nearest first. */
    private static final int[] STEPS = {0, 1, -1, 2, -2, 3, -3};
    /** How much of its neighbours a point lies on: the sea passes over a step's edge, never through it. */
    private static final double EDGE = 0.3;
    private final double x;
    private final double z;
    private final int west;
    private final int north;
    private final int across;
    private final float[] high;

    DarkGround(ClientLevel level, Vec3 at, double reach) {
        int r = (int) Math.ceil(reach) + 1;
        this.x = at.f_82479_;
        this.z = at.f_82481_;
        this.west = (int) Math.floor(this.x) - r;
        this.north = (int) Math.floor(this.z) - r;
        this.across = 2 * r + 1;
        this.high = new float[this.across * this.across];
        int y = (int) Math.floor(at.f_82480_ - 0.01);
        for (int i = 0; i < this.across; i++) {
            for (int k = 0; k < this.across; k++) {
                int ox = i - r;
                int oz = k - r;
                if (ox * ox + oz * oz <= (r + 1) * (r + 1)) {
                    this.high[i * this.across + k] = (float) (top(level, this.west + i, y, this.north + k, at.f_82480_) - at.f_82480_);
                }
            }
        }
    }

    /** The top of the ground nearest {@code level}'s height {@code y} in a column: something to stand on with nothing over it. */
    private static double top(ClientLevel level, int x, int y, int z, double flat) {
        double over = stands(level, x, y + STEPS[0] + 1, z);
        for (int step : STEPS) {
            double here = stands(level, x, y + step, z);
            over = step == 0 ? over : stands(level, x, y + step + 1, z);
            if (here > 0.0 && over <= 0.0) {
                return y + step + here;
            }
        }
        return flat;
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

    private double cell(double ox, double oz) {
        int i = (int) Math.floor(this.x + ox) - this.west;
        int k = (int) Math.floor(this.z + oz) - this.north;
        return i < 0 || k < 0 || i >= this.across || k >= this.across ? 0.0 : this.high[i * this.across + k];
    }

    @Override
    public double at(double ox, double oz) {
        return Math.max(Math.max(this.cell(ox - EDGE, oz - EDGE), this.cell(ox + EDGE, oz - EDGE)),
            Math.max(this.cell(ox - EDGE, oz + EDGE), this.cell(ox + EDGE, oz + EDGE)));
    }
}

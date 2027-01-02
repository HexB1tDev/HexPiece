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

import com.hexhaki.piece.client.fx.GroundTone;
import com.hexhaki.piece.yami.Glass;
import com.hexhaki.piece.yami.TremorRock;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * What a stolen quake throws up out of one place ({@link TremorRock}), set on the world once, as the blow lands: every splinter on the ground
 * under it, in that ground's colour and light; out of water a crown of it in a splinter's place, and nothing out of thin air.
 */
final class TremorGround {
    /** How far over and under the blow's own height the ground may be. */
    private static final double OVER = 3.0;
    private static final double UNDER = 6.0;
    private static final byte NOTHING = 0;
    private static final byte ROCK = 1;
    private static final byte WATER = 2;
    private final double[][] laid;
    private final byte[] what;
    private final double[] height;
    private final int[] colour;
    private final int seed;

    TremorGround(ClientLevel level, Vec3 at, double[][] laid, int seed) {
        this.laid = laid;
        this.seed = seed;
        this.what = new byte[laid.length];
        this.height = new double[laid.length];
        this.colour = new int[laid.length];
        for (int i = 0; i < laid.length; i++) {
            Vec3 on = at.m_82520_(laid[i][TremorRock.X], 0.0, laid[i][TremorRock.Z]);
            BlockHitResult hit = level.m_45547_(new ClipContext(on.m_82520_(0.0, OVER, 0.0), on.m_82520_(0.0, -UNDER, 0.0), ClipContext.Block.COLLIDER,
                ClipContext.Fluid.ANY, null));
            if (hit.m_6662_() != HitResult.Type.BLOCK) {
                continue;
            }
            BlockPos pos = hit.m_82425_();
            int tone = GroundTone.of(level, pos, pos);
            double light = (tone >>> 24) / 255.0;
            boolean water = !level.m_6425_(pos).m_76178_();
            this.what[i] = tone == 0 ? NOTHING : water ? WATER : ROCK;
            this.height[i] = hit.m_82450_().f_82480_ - at.f_82480_;
            this.colour[i] = water ? tone : TremorRock.stone(tone & 0xFFFFFF, light);
        }
    }

    /** Whether it is water that is at ({@code at}), and how light it is there; -1: it is not. */
    static double water(ClientLevel level, Vec3 at) {
        BlockPos pos = BlockPos.m_274561_(at.f_82479_, at.f_82480_ - 0.4, at.f_82481_);
        return level.m_6425_(pos).m_76178_() ? -1.0 : Math.max(0.1, (GroundTone.of(level, pos, pos) >>> 24) / 255.0);
    }

    /** All of it {@code age} ticks after the blow, its place at ({@code x}, {@code y}, {@code z}) round the eye. */
    void draw(Glass glass, double x, double y, double z, double age) {
        for (int i = 0; i < this.laid.length; i++) {
            double[] one = this.laid[i];
            int own = this.seed + i * 13;
            if (this.what[i] == ROCK) {
                TremorRock.splinter(glass, one, x + one[TremorRock.X], y + this.height[i], z + one[TremorRock.Z], this.colour[i], age, own);
            } else if (this.what[i] == WATER && one[TremorRock.TALL] > 1.6) {
                TremorRock.crown(glass, one, x + one[TremorRock.X], y + this.height[i], z + one[TremorRock.Z], (this.colour[i] >>> 24) / 255.0, age, own);
            }
        }
    }
}

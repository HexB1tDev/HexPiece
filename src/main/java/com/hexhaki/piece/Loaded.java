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
package com.hexhaki.piece;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/**
 * Whether land is there, asked without waiting for it. The game's own answers ({@code isLoaded}, {@code hasChunkAt}, and the heightmaps
 * behind them) say yes from the moment a chunk is wanted, long before it is made: whoever then looks at one of its blocks holds the whole
 * server up until it is. A tick asks here instead, and comes back to land that is still being made.
 */
public final class Loaded {
    private Loaded() {
    }

    /** Whether the chunk (cx, cz) is there in full. Off the server's own thread, where no chunk may be looked at, the game's own answer. */
    public static boolean chunk(Level level, int cx, int cz) {
        if (level instanceof ServerLevel server && server.m_7654_().m_18695_()) {
            return server.m_7726_().m_7131_(cx, cz) != null;
        }
        return level.m_7232_(cx, cz);
    }

    /** Whether the block at {@code pos} may be looked at: within the world's height, its chunk there in full. */
    public static boolean at(Level level, BlockPos pos) {
        return pos.m_123342_() >= level.m_141937_() && pos.m_123342_() < level.m_151558_() && chunk(level, pos.m_123341_() >> 4, pos.m_123343_() >> 4);
    }

    /** The land's height at (x, z); the world's floor where its chunk is not there, as the game has it for a chunk nobody wants. */
    public static int height(Level level, Heightmap.Types type, int x, int z) {
        return chunk(level, x >> 4, z >> 4) ? level.m_6924_(type, x, z) : level.m_141937_();
    }

    /** How far the way from {@code a} to {@code b} goes over land that is there: {@code b}, or where it leaves it ({@code a}: it is in none). */
    public static Vec3 reach(Level level, Vec3 a, Vec3 b) {
        if (level.f_46443_) {
            return b;
        }
        double share = share(a.f_82479_, a.f_82481_, b.f_82479_, b.f_82481_, (cx, cz) -> chunk(level, cx, cz));
        return share >= 1.0 ? b : a.m_82549_(b.m_82546_(a).m_82490_(share));
    }

    /** Which chunks are there. */
    interface There {
        boolean test(int cx, int cz);
    }

    /**
     * The share (0 to 1) of the way from (ax, az) to (bx, bz) before it enters a chunk that is not {@code there}: none of it for a shot that
     * flies on where everyone has left.
     */
    static double share(double ax, double az, double bx, double bz, There there) {
        int cx = (int) Math.floor(ax) >> 4;
        int cz = (int) Math.floor(az) >> 4;
        if (!there.test(cx, cz)) {
            return 0.0;
        }
        double dx = bx - ax;
        double dz = bz - az;
        for (int n = Math.abs(((int) Math.floor(bx) >> 4) - cx) + Math.abs(((int) Math.floor(bz) >> 4) - cz); n > 0; n--) {
            double tx = dx == 0.0 ? Double.MAX_VALUE : ((cx + (dx > 0.0 ? 1 : 0)) * 16.0 - ax) / dx;
            double tz = dz == 0.0 ? Double.MAX_VALUE : ((cz + (dz > 0.0 ? 1 : 0)) * 16.0 - az) / dz;
            if (tx <= tz) {
                cx += dx > 0.0 ? 1 : -1;
            } else {
                cz += dz > 0.0 ? 1 : -1;
            }
            if (!there.test(cx, cz)) {
                return Math.max(0.0, Math.min(1.0, Math.min(tx, tz) - 1.0E-3));
            }
        }
        return 1.0;
    }
}

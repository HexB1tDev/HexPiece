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

import com.hexhaki.piece.yami.Underfoot;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** The client's world as the darkness lies on it ({@link Underfoot} has what it makes of it). */
final class DarkGround {
    private DarkGround() {
    }

    static Underfoot round(ClientLevel level, Vec3 at, double reach) {
        return new Underfoot(of(level), at.f_82479_, at.f_82480_, at.f_82481_, reach);
    }

    /** How high what is in a block stands (0: nothing in it that carries anything); water and lava nearly fill theirs. */
    static Underfoot.World of(ClientLevel level) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        return (x, y, z) -> {
            BlockState state = level.m_8055_(pos.m_122178_(x, y, z));
            if (state.m_60795_()) {
                return 0.0;
            }
            if (!state.m_60819_().m_76178_()) {
                return 0.9;
            }
            double high = 0.0;
            for (AABB box : state.m_60812_(level, pos).m_83299_()) {
                high = Math.max(high, box.f_82292_);
            }
            return Math.min(1.0, high);
        };
    }
}

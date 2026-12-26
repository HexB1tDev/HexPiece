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
package com.hexhaki.piece.server;

import com.hexhaki.piece.allo.AlloRules;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/**
 * A player carried over the ground by a move of its own (a rush, a skid, a walk with somebody in hand). The server is told no fall speed by a
 * player's client, so a push that keeps "the fall it has" holds the body up in the air for as long as it is pushed: past a ledge it would go on
 * level. The fall is reckoned here instead, from one push to the next, as any body's is.
 */
final class Carry {
    /** {the tick of the last push, the fall it had}. */
    private static final Map<UUID, double[]> FALLS = WorldMemory.of(new HashMap<>());

    private Carry() {
    }

    /** {@code player} pushed along the flat ({@code vx}, {@code vz}) (blocks a tick) this tick, falling as it would. */
    static void along(ServerPlayer player, double vx, double vz) {
        double now = player.m_9236_().m_46467_();
        double[] s = FALLS.computeIfAbsent(player.m_20148_(), k -> new double[] {-100.0, 0.0});
        double was = now - s[0] > 2.0 ? Math.min(player.m_20184_().f_82480_, 0.0) : s[1];
        s[0] = now;
        s[1] = AlloRules.falling(was, player.m_20096_());
        StyleCombat.push(player, new Vec3(vx, Math.min(Math.min(player.m_20184_().f_82480_, 0.0), s[1]), vz));
        player.f_19789_ = 0.0F;
    }
}

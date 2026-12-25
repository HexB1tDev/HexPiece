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

import net.minecraft.server.level.ServerPlayer;

/**
 * The pose the Armament Haki comes on with (tools/armament_anims.py). HakiServerController.toggleArmament's {@code animate(player,
 * "armament_activate", 4)} comes here (patch/PiecePatch.armamentClip): the pose is for empty hands and a body at rest. With anything in
 * either hand, or a move, a wind-up, a stance, a flight or a scene for two under way, none is played, so nothing the player is doing is
 * ever cut short by it; the black still climbs the arms (client/haki/HakiSkin), and a blade's own coat still shows. The player's own first
 * person never plays it (client/PieceHooks.HARDENS): there the hand simply turns black.
 */
public final class HakiCoat {
    static final String POSE = "armament_activate";

    private HakiCoat() {
    }

    public static void clip(ServerPlayer player, String name, int fade) {
        if (!holding(player) && !busy(player)) {
            com.hexhaki.gameplay.HakiServerController.animate(player, name, fade);
        }
    }

    /** Whether {@code player} has anything in either hand. */
    static boolean holding(ServerPlayer player) {
        return !player.m_21205_().m_41619_() || !player.m_21206_().m_41619_();
    }

    /** Whether something else has {@code player}'s body: a clip of any other kind, the Conqueror's Haki gathering, a clash, a fall, a scene. */
    static boolean busy(ServerPlayer player) {
        return ClipHold.going(player, POSE) || com.hexhaki.data.HakiData.flag(player, "conquerorCharging") || player.m_6117_()
            || Lesser.now(player) < Lesser.state(player).busyUntil || CarryServer.taken(player) || CarryServer.carrying(player) || RomanceActs.held(player)
            || DanceServer.dancing(player) || StareServer.staring(player) || DuoServer.busy(player);
    }
}

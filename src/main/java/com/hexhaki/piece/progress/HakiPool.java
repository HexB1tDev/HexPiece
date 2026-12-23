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
package com.hexhaki.piece.progress;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/**
 * How deep a player's Energy is, on either side: the original's HakiData.maxEnergy is {@link #max} by PiecePatch's trampoline (it read
 * its three masteries; Stamina's points say it now).
 */
public final class HakiPool {
    private HakiPool() {
    }

    public static float max(Player player) {
        int points = player instanceof ServerPlayer server ? com.hexhaki.piece.server.ProgressServer.points(server, Attribute.STAMINA)
            : Mine.points(Attribute.STAMINA);
        return (float) ProgressRules.energy(points);
    }
}

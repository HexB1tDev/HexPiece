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

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/** The word that goes round the sea when somebody holds one of its few finds (treasure/FoundItem) for the first time. */
public final class FindsTold {
    private FindsTold() {
    }

    public static void found(ServerPlayer p, String kind, String label) {
        String who = p.m_7755_().getString();
        for (ServerPlayer each : ((ServerLevel) p.m_9236_()).m_7654_().m_6846_().m_11314_()) {
            Say.to(each, Say.Look.TREASURE, kind, who + " found " + label);
        }
    }
}

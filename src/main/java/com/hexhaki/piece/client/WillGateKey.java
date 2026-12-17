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
package com.hexhaki.piece.client;

import com.hexhaki.piece.network.C2SGate;
import com.hexhaki.piece.network.PieceNetwork;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The gate key (client/PieceKeys.WILL_GATES): pressed in the world with no screen open, it asks the server for the Gates of Control's
 * menu (C2SGate.MENU). The server answers only a player whose will is Control (server/WillGates.menu), so the key does nothing for
 * anyone else.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class WillGateKey {
    private static boolean wasDown;

    private WillGateKey() {
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        boolean asked = false;
        while (PieceKeys.WILL_GATES.m_90859_()) {
            asked = true;
        }
        // its press read from its held state too: a key shared with another (the original's Dominion on K) gets every hold, not every press
        boolean down = PieceKeys.WILL_GATES.m_90857_();
        asked |= down && !wasDown;
        wasDown = down;
        if (asked && minecraft.f_91074_ != null && minecraft.f_91080_ == null) {
            PieceNetwork.toServer(new C2SGate(C2SGate.MENU, 0, ""));
        }
    }
}

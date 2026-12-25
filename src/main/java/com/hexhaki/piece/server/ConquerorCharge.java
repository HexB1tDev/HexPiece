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

import com.hexhaki.data.HakiData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The Conqueror's charge, watched every server tick: how long G has been held full (the release's stun: {@link ConquerorRelease}) and
 * the charge's sound, held by the clients near ({@link ConquerorAura}).
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class ConquerorCharge {
    private ConquerorCharge() {
    }

    @SubscribeEvent
    public static void playerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        try {
            boolean charging = HakiData.flag(player, "conquerorCharging");
            ConquerorRelease.charging(player, charging, charging ? HakiData.integer(player, "conquerorCharge") : 0);
            ConquerorAura.charging(player, charging);
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "ConquerorCharge.playerTick");
            // a charge's sound never stops the game
        }
    }

    @SubscribeEvent
    public static void loggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        ConquerorRelease.loggedOut(event.getEntity().m_20148_());
        ConquerorAura.forget(event.getEntity().m_20148_());
    }
}

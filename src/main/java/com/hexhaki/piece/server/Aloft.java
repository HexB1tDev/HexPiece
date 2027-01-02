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

import com.hexhaki.piece.PieceConfig;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Off the ground, and still on the server. A dedicated server left as it comes ({@code allow-flight=false}) throws off everybody who has been
 * in the air for four seconds without falling. Here that is a leap into the sky, a fist wound up over a battlefield, a walk on strings, a
 * phoenix, and as well whoever is held by the neck, lifted to a black sun or swept round by a storm. So from the first player on it lets them
 * be, unless the configuration keeps the rule ({@link PieceConfig#ALOFT}).
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class Aloft {
    private Aloft() {
    }

    /** Before the one who joins has taken a step: the server's own properties have been read by then. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void joins(PlayerEvent.PlayerLoggedInEvent event) {
        MinecraftServer server = event.getEntity() instanceof ServerPlayer player && player.m_9236_() instanceof ServerLevel level ? level.m_7654_() : null;
        if (server != null && !server.m_129915_() && PieceConfig.get(PieceConfig.ALOFT, true)) {
            server.m_129999_(true);
        }
    }
}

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

import com.hexhaki.piece.Guard;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Everyone still on a server that stops, logged out one by one before it does. Minecraft's own stop saves the players and closes their
 * connections, and whether each is then told of as logged out hangs on which thread is quicker: mostly none is. What is kept for a player's
 * return (their place aboard a ship) and what is put right as they leave (a form, a hold, a flight) hangs on that word, so it is given
 * here, while the world still runs; Minecraft then finds nobody left to save. Not in a world of one's own: there the player leaves first.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class LastOut {
    private LastOut() {
    }

    /** After every other end of a stopping server (what is held is let go of first, as it always was). */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void stopping(ServerStoppingEvent event) {
        MinecraftServer server = event.getServer();
        if (!server.m_6982_()) {
            return;
        }
        PlayerList list = server.m_6846_();
        for (ServerPlayer player : List.copyOf(list.m_11314_())) {
            try {
                player.f_8906_.m_9942_(Component.m_237115_("multiplayer.disconnect.server_shutdown"));
                if (list.m_11314_().contains(player)) {
                    list.m_11286_(player); // (their connection not closed yet: logged out all the same)
                }
            } catch (Throwable failure) {
                Guard.failed(failure, "LastOut.stopping");
            }
        }
    }
}

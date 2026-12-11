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

import com.hexhaki.piece.network.S2CProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 4.5.1: the title before a player's name on this client (over their head, in the player list's chat lines): as server/NameTitles
 * writes it, from what this client was told of them (PieceClient: their side and renown). Refreshed when their profile comes.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class NameTitlesClient {
    private NameTitlesClient() {
    }

    @SubscribeEvent
    public static void format(PlayerEvent.NameFormat event) {
        if (event.getEntity() instanceof ServerPlayer) {
            return; // the integrated server's own players: server/NameTitles
        }
        S2CProfile seen = PieceClient.seen(event.getEntity().m_19879_());
        if (seen != null && seen.faction() != 0) {
            event.setDisplayname(com.hexhaki.piece.server.NameTitles.titled(event.getDisplayname(),
                com.hexhaki.piece.Faction.byOrdinal(seen.faction()), seen.renown()));
        }
    }

    /**
     * 4.5.7 (the owner, of their own name and title floating over their head in third person: "it shouldn't be visible to the player ...
     * It's just like adding something to the username"): one's own name tag is never drawn on one's own screen. Minecraft never draws it
     * itself; another mod on the owner's side did (its blue diamond is not HexPiece's), with the title in it. Run last, so it holds
     * whatever such a mod allowed. Everyone else still sees the title over this player's head.
     */
    @SubscribeEvent(priority = net.minecraftforge.eventbus.api.EventPriority.LOWEST)
    public static void ownTag(net.minecraftforge.client.event.RenderNameTagEvent event) {
        Minecraft minecraft = Minecraft.m_91087_();
        if (minecraft.f_91074_ != null && event.getEntity() == minecraft.f_91074_) {
            event.setResult(net.minecraftforge.eventbus.api.Event.Result.DENY);
        }
    }

    /** A profile came: the player's name asked for again (Minecraft keeps it until then). */
    static void refresh(int entity) {
        Minecraft minecraft = Minecraft.m_91087_();
        if (minecraft.f_91073_ != null && minecraft.f_91073_.m_6815_(entity) instanceof net.minecraft.world.entity.player.Player player) {
            player.refreshDisplayName();
        }
    }
}

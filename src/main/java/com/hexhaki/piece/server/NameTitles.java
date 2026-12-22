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

import com.hexhaki.piece.PieceProfile;
import com.hexhaki.piece.chat.Chat;
import com.hexhaki.piece.chat.ChatName;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * A player's name wherever the server writes it (the chat, a death, an arrival): their heart, their crew and their rank before it
 * (chat/ChatName). Minecraft keeps a name once it is made, so each player's is looked at again once a second and made anew when any of the
 * three has changed, whatever changed it. The clients write the rank over the heads the same way (client/NameTitlesClient).
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class NameTitles {
    /** How often a name is looked at again (ticks). */
    static final int EVERY = 20;
    private static final Map<UUID, String> WRITTEN = WorldMemory.of(new HashMap<>());

    private NameTitles() {
    }

    /** What stands before {@code player}'s name now. */
    public static String before(ServerPlayer player) {
        PieceProfile profile = ProfileServer.of(player);
        String crew = CrewServer.crewName(player.m_284548_(), player.m_20148_());
        return ChatName.before(FamilyServer.family(player).m_128451_("Stage"), crew, profile.chosen() ? profile.faction()
            : com.hexhaki.piece.Faction.UNSET, profile.renown());
    }

    /** {@code name} with {@code before} (chat/Markup) ahead of it. */
    public static Component titled(String before, Component name) {
        return before.isEmpty() || name == null ? name : Chat.of(before).m_7220_(name);
    }

    @SubscribeEvent
    public static void format(PlayerEvent.NameFormat event) {
        if (event.getEntity() instanceof ServerPlayer player && player.m_9236_() instanceof net.minecraft.server.level.ServerLevel) {
            String before = before(player);
            WRITTEN.put(player.m_20148_(), before);
            event.setDisplayname(titled(before, event.getDisplayname()));
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.player instanceof ServerPlayer player && player.f_19797_ % EVERY == 0
            && !before(player).equals(WRITTEN.get(player.m_20148_()))) {
            player.refreshDisplayName();
        }
    }

    @SubscribeEvent
    public static void left(PlayerEvent.PlayerLoggedOutEvent event) {
        WRITTEN.remove(event.getEntity().m_20148_());
    }
}

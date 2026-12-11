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

import com.hexhaki.piece.Faction;
import com.hexhaki.piece.PieceProfile;
import com.hexhaki.piece.PieceRules;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 4.5.1 (the owner: "Titles before the name: Pirates: (Color Red) (Custom pirate tag before the name)"): a player's name, wherever the
 * server writes it (chat, deaths), carries their side's title before it: a pirate's skull tag and title in red, a marine's rank in blue
 * (PieceRules.namePrefix). The clients write it over the heads the same way (client/NameTitlesClient). Refreshed whenever the profile
 * changes (ProfileServer.sync).
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class NameTitles {
    private NameTitles() {
    }

    /** The prefix's colour: a pirate's red, a marine's blue. */
    public static ChatFormatting colour(Faction faction) {
        return faction == Faction.PIRATE ? ChatFormatting.RED : ChatFormatting.BLUE;
    }

    /** {@code name} with the title of {@code faction} at {@code renown} before it (unchanged for a drifter). */
    public static Component titled(Component name, Faction faction, long renown) {
        String prefix = PieceRules.namePrefix(faction, renown);
        if (prefix.isEmpty() || name == null) {
            return name;
        }
        return Component.m_237113_(prefix).m_130940_(colour(faction)).m_7220_(name);
    }

    @SubscribeEvent
    public static void format(PlayerEvent.NameFormat event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            PieceProfile profile = ProfileServer.of(player);
            if (profile.chosen()) {
                event.setDisplayname(titled(event.getDisplayname(), profile.faction(), profile.renown()));
            }
        }
    }
}

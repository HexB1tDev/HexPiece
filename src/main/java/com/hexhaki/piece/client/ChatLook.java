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

import com.hexhaki.piece.chat.Chat;
import com.hexhaki.piece.chat.Glyph;
import com.hexhaki.piece.chat.Markup;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The game's own lines in HexPiece's look (server/Say): somebody comes aboard or goes ashore, dies, or earns an advancement. Only these are
 * changed, by what the game itself calls them, so they read right in every language and every other mod's lines are left alone.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class ChatLook {
    private static final int SOFT = 0xB4B8C4;

    private ChatLook() {
    }

    @SubscribeEvent
    public static void line(ClientChatReceivedEvent.System event) {
        if (!event.isOverlay() && event.getMessage() != null && event.getMessage().m_214077_() instanceof TranslatableContents said) {
            Component dressed = dressed(event.getMessage(), said.m_237508_(), said.m_237523_());
            if (dressed != null) {
                event.setMessage(dressed);
            }
        }
    }

    /** {@code message} in the mod's look, or null to leave it as it is. */
    static Component dressed(Component message, String key, Object[] with) {
        boolean came = key.startsWith("multiplayer.player.joined");
        if (came || key.equals("multiplayer.player.left")) {
            if (with.length == 0 || !(with[0] instanceof Component who)) {
                return null;
            }
            return Chat.of(Glyph.WHEEL + " ").m_7220_(who).m_7220_(Chat.of(Markup.colour(SOFT) + (came ? " came aboard" : " went ashore")));
        }
        Glyph symbol = key.startsWith("death.") ? Glyph.CANDLE : key.startsWith("chat.type.advancement.") ? Glyph.STAR : null;
        return symbol == null ? null : Chat.of(symbol + " ").m_7220_(message);
    }
}

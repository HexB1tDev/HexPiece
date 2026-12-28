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
package com.hexhaki.piece.client.npc;

import com.hexhaki.piece.npc.Civilian;
import com.hexhaki.piece.npc.SeaTalk;
import com.hexhaki.piece.npc.Wed;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;

/** The line over an NPC's name, drawn as the name itself is, one line higher: whom they are married to, in pink, or the title they go by, in gold. */
final class WedTag {
    /** A name tag's line (blocks), as the game sets one line over another. */
    static final float LINE = 9.0F * 1.15F * 0.025F;

    private WedTag() {
    }

    /** The line over {@code who}'s name; null if there is none. */
    private static String line(Entity who) {
        if (who instanceof Wed one && !one.wedTo().isEmpty()) {
            return "\u00a7dMarried to " + one.wedTo();
        }
        SeaTalk.Trade trade = who instanceof Civilian c ? c.trade() : null;
        return trade == SeaTalk.Trade.DEALER ? "\u00a76\u00a7l" + SeaTalk.Trade.DEALER.title : trade == SeaTalk.Trade.JEWELER ? "\u00a7b\u00a7l" + trade.title : null;
    }

    /** {@code tag} draws one line of a name tag over {@code who}: here the one above their name, if they have one. */
    static void over(Entity who, PoseStack pose, Consumer<Component> tag) {
        String line = line(who);
        if (line == null) {
            return;
        }
        pose.m_85836_();
        pose.m_252880_(0.0F, LINE, 0.0F);
        try {
            tag.accept(Component.m_237113_(line));
        } finally {
            pose.m_85849_();
        }
    }

    /** How much higher than usual what is drawn over their name goes (a speech bubble). */
    static float room(Entity who) {
        return line(who) == null ? 0.0F : LINE;
    }
}

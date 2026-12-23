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
 * The rank before a player's name on this client, over their head: as server/NameTitles writes it (chat/ChatName), from what this client
 * was told of them (PieceClient: their side and renown). Refreshed when their profile comes. The title they wear stands a line over it, in
 * its metal (legend/Titles).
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
            event.setDisplayname(com.hexhaki.piece.server.NameTitles.titled(com.hexhaki.piece.chat.ChatName.rank(
                com.hexhaki.piece.Faction.byOrdinal(seen.faction()), seen.renown()), event.getDisplayname()));
        }
    }

    /**
     * One's own name tag is never drawn on one's own screen. Minecraft never draws it itself; another mod may, with the rank in it. Run
     * last, so it holds whatever such a mod allowed. Everyone else still sees the rank over this player's head.
     */
    @SubscribeEvent(priority = net.minecraftforge.eventbus.api.EventPriority.LOWEST)
    public static void ownTag(net.minecraftforge.client.event.RenderNameTagEvent event) {
        Minecraft minecraft = Minecraft.m_91087_();
        if (minecraft.f_91074_ != null && event.getEntity() == minecraft.f_91074_) {
            event.setResult(net.minecraftforge.eventbus.api.Event.Result.DENY);
        }
    }

    /** A name tag's line (blocks), as the game sets one line over another. */
    static final float LINE = 9.0F * 1.15F * 0.025F;
    /** How far a name tag is drawn, and one of someone who sneaks (blocks). */
    static final double FAR = 64.0;
    static final double FAR_SNEAKING = 32.0;

    /** The title {@code event}'s player wears, a line over their name, wherever that is drawn. */
    @SubscribeEvent(priority = net.minecraftforge.eventbus.api.EventPriority.LOWEST)
    public static void title(net.minecraftforge.client.event.RenderNameTagEvent event) {
        if (!(event.getEntity() instanceof net.minecraft.world.entity.player.Player who) || event.getResult() == net.minecraftforge.eventbus.api.Event.Result.DENY) {
            return;
        }
        S2CProfile seen = PieceClient.seen(who.m_19879_());
        Minecraft minecraft = Minecraft.m_91087_();
        if (seen == null || seen.title().isEmpty() || minecraft.f_91074_ == null || who == minecraft.f_91074_ || who == minecraft.m_91288_()
            || !Minecraft.m_91404_() || who.m_20177_(minecraft.f_91074_) || who.m_20160_()) {
            return;
        }
        double far = who.m_6047_() ? FAR_SNEAKING : FAR;
        if (minecraft.f_91063_.m_109153_().m_90583_().m_82557_(who.m_20182_()) > far * far) {
            return;
        }
        com.mojang.blaze3d.vertex.PoseStack pose = event.getPoseStack();
        pose.m_85836_();
        try {
            pose.m_252880_(0.0F, who.m_278726_() + LINE, 0.0F);
            pose.m_252781_(minecraft.m_91290_().m_253208_());
            pose.m_85841_(-0.025F, -0.025F, 0.025F);
            net.minecraft.client.gui.Font font = minecraft.f_91062_;
            float x = -font.m_92895_(seen.title()) / 2.0F;
            font.m_271703_(seen.title(), x, 0.0F, com.hexhaki.piece.legend.Titles.colour(seen.title()), false, pose.m_85850_().m_252922_(), event.getMultiBufferSource(),
                net.minecraft.client.gui.Font.DisplayMode.NORMAL, 0x40000000, event.getPackedLight());
        } finally {
            pose.m_85849_();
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

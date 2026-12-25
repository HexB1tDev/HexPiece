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
package com.hexhaki.piece.client.render;

import com.hexhaki.piece.client.ClientMemory;
import com.hexhaki.piece.client.PieceClient;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 2.1.1: a female player (picked on the start menu) is drawn with the female body: her legs wider and deeper, a wide-armed skin's arms
 * slim; her bust is a layer ({@link FigureLayer}). Shaped just before she is drawn and put back just after, each scale divided back.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class FemalePlayers {
    private static final Map<AbstractClientPlayer, Boolean> SHAPED = ClientMemory.of(new IdentityHashMap<>());

    private FemalePlayers() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void pre(RenderPlayerEvent.Pre event) {
        if (!(event.getEntity() instanceof AbstractClientPlayer player) || !PieceClient.gender(player.m_19879_()).female()
            || SHAPED.containsKey(player) || !(event.getRenderer().m_7200_() instanceof PlayerModel<?> model)) {
            return;
        }
        boolean wide = !"slim".equals(player.m_108564_());
        FemaleFigure.shape(model, wide);
        SHAPED.put(player, wide);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void post(RenderPlayerEvent.Post event) {
        Boolean wide = event.getEntity() instanceof AbstractClientPlayer player ? SHAPED.remove(player) : null;
        if (wide != null && event.getRenderer().m_7200_() instanceof PlayerModel<?> model) {
            FemaleFigure.unshape(model, wide);
        }
    }
}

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

import com.hexhaki.piece.client.cosy.CosyFx;
import com.hexhaki.piece.client.family.FamilyClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.InBedChatScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * What the HUD leaves off the screen in its quietest moments. The game draws its chat and the hotbar's items nearer than any overlay, so
 * they would show through whatever closes over the view: a family's moment (ui/FamilyScene) has the screen to itself, and the chat's lines
 * are gone from it in bed, awake or falling asleep. In bed awake they are back as soon as the chat is opened.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class Curtain {
    private Curtain() {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void overlay(RenderGuiOverlayEvent.Pre event) {
        if (FamilyClient.shows()) {
            if (!event.getOverlay().id().m_135815_().equals(FamilyClient.OVERLAY)) {
                event.setCanceled(true);
            }
        } else if (event.getOverlay() == VanillaGuiOverlay.CHAT_PANEL.type() && silent()) {
            event.setCanceled(true);
        }
    }

    /** Whether the chat's lines are off the screen now. */
    private static boolean silent() {
        Minecraft mc = Minecraft.m_91087_();
        LocalPlayer player = mc.f_91074_;
        if (player == null) {
            return false;
        }
        boolean opened = mc.f_91080_ != null && !(mc.f_91080_ instanceof InBedChatScreen);
        return !opened && (player.m_5803_() && !RestClient.rests(player) || CosyFx.holds());
    }
}

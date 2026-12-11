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

import com.hexhaki.piece.client.ui.GuiCanvas;
import com.hexhaki.piece.network.S2CWanted;
import com.hexhaki.piece.ui.WantedView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** 4.2.9: the wanted stars on this client's HUD (ui/WantedView), as the server says (S2CWanted). */
public final class WantedHud {
    static int stars;
    static int away;
    static double cooled;
    static long poppedAt = Long.MIN_VALUE;

    private WantedHud() {
    }

    public static void accept(S2CWanted message) {
        if (message.stars() > stars) {
            poppedAt = System.currentTimeMillis();
        }
        stars = message.stars();
        away = message.away();
        cooled = message.cooled() / 100.0;
    }

    static void draw(GuiGraphics graphics, int width, int height) {
        Minecraft minecraft = Minecraft.m_91087_();
        if (minecraft.f_91074_ == null || stars <= 0 && away <= 0) {
            return;
        }
        long now = System.currentTimeMillis();
        double pop = poppedAt == Long.MIN_VALUE ? -1.0 : (now - poppedAt) / 1000.0;
        WantedView.draw(new GuiCanvas(graphics, minecraft.f_91062_, null), width, height, stars, away, cooled, pop, now / 1000.0);
    }

    @Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Overlay {
        private Overlay() {
        }

        @SubscribeEvent
        public static void registerWantedOverlay(RegisterGuiOverlaysEvent event) {
            event.registerAboveAll("hexpiece_wanted", (gui, graphics, partialTick, width, height) -> draw(graphics, width, height));
        }
    }
}

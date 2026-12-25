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

/** The heat on this client's HUD (ui/WantedView), as the server says (S2CWanted). */
public final class WantedHud {
    static S2CWanted now = new S2CWanted(0, 0, 0, 0);
    /** What the gauge shows, easing after what it is told, and when it last rose. */
    static double shown;
    static long drawnAt;
    static long roseAt = Long.MIN_VALUE;

    private WantedHud() {
    }

    public static void accept(S2CWanted message) {
        if (message.heat() > now.heat()) {
            roseAt = System.currentTimeMillis();
        }
        now = message;
    }

    static void draw(GuiGraphics graphics, int width, int height) {
        Minecraft minecraft = Minecraft.m_91087_();
        long time = System.currentTimeMillis();
        double passed = Math.min(0.1, (time - drawnAt) / 1000.0);
        drawnAt = time;
        shown += (now.heat() - shown) * Math.min(1.0, passed * 6.0);
        if (minecraft.f_91074_ == null || now.heat() <= 0 && now.away() <= 0) {
            return;
        }
        WantedView.draw(new GuiCanvas(graphics, minecraft.f_91062_, null), width, shown, now.heat(), now.away(), now.cooled() / 100.0, now.ship(),
            roseAt == Long.MIN_VALUE ? -1.0 : (time - roseAt) / 1000.0, time / 1000.0);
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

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
package com.hexhaki.piece.client.cooking;

import com.hexhaki.piece.client.ui.GuiCanvas;
import com.hexhaki.piece.cooking.SeaPlan;
import com.hexhaki.piece.ui.PinnedHudView;
import com.hexhaki.piece.ui.SeaLivingView;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Sea Living's pinned shopping list on the HUD (ui/PinnedHudView): the plan for the page pinned in the book, made again from what the
 * player holds every half second, so it follows every pickup, craft and container. Not drawn over a menu, nor while the list is hidden
 * in the book; nothing at all with no pin.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class PinnedList {
    private static SeaPlan.Plan plan;
    private static String planned;
    private static long counted;

    private PinnedList() {
    }

    @SubscribeEvent
    public static void register(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("hexpiece_sea_living_pin", (gui, graphics, partialTick, width, height) -> {
            Minecraft mc = Minecraft.m_91087_();
            SeaLivingView.State pin = CookbookScreen.pinned();
            if (mc.f_91074_ == null || mc.f_91080_ != null || pin == null) {
                return; // not over a menu, nor with nothing pinned or the list hidden
            }
            String key = pin.pin + "*" + pin.pinCount;
            long now = System.currentTimeMillis();
            if (plan == null || !key.equals(planned) || now - counted > 500) {
                counted = now;
                planned = key;
                try {
                    plan = SeaPlan.page(pin.pin, pin.pinCount, CookbookScreen.held(mc.f_91074_));
                } catch (RuntimeException failure) {
                    com.hexhaki.piece.Guard.failed(failure, "PinnedList.register");
                    plan = null; // the list never stops the game
                }
            }
            PinnedHudView.draw(new GuiCanvas(graphics, mc.f_91062_, null), width, height, pin.pin, pin.pinCount, plan, pin.missingOnly);
        });
    }
}

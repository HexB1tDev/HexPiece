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
package com.hexhaki.piece.client.soru;

import com.hexhaki.fruit.Fruit;
import com.hexhaki.fruit.client.FruitClient;
import com.hexhaki.piece.client.CombatMode;
import com.hexhaki.piece.client.ui.GuiCanvas;
import com.hexhaki.piece.ui.SoulBarView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 5.2.8 (the owner: "Create a custom soul storage bar on the opposite side of the existing Devil Fruit energy bar ... seven individual
 * visual segments ... Deep-purple, spectral"): one's own souls (server/SoruMoves, told in the fruit's view) drawn over the hearts, as the
 * fruit energy bar is over the food (ui/SoulBarView): above the armour when there is armour, a row up per extra row of hearts. A soul
 * taken flashes its segment; a soul spent fades out of it.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class SoulBar {
    private static int souls = -1;
    private static double shown;
    private static long gainedAt = -1000;
    private static long clock;

    private SoulBar() {
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        clock++;
        CompoundTag self = FruitClient.local();
        int now = self == null ? 0 : self.m_128451_("soruSouls");
        if (souls >= 0 && now > souls) {
            gainedAt = clock;
        }
        souls = now;
        shown += (souls - shown) * 0.3;
        if (Math.abs(souls - shown) < 0.01) {
            shown = souls;
        }
    }

    static void draw(GuiGraphics graphics, int width, int height, float partial) {
        Minecraft minecraft = Minecraft.m_91087_();
        LocalPlayer player = minecraft.f_91074_;
        if (player == null || player.m_7500_() || player.m_5833_() || CombatMode.powersOff()
            || FruitClient.fruit(player.m_19879_()) != Fruit.SORU) {
            return;
        }
        // 5.5.7: one health bar (client/HealthBar) where the hearts' rows were, whatever the health; the armour over it
        int top = height - 49 - (player.m_21230_() > 0 ? 10 : 0);
        double time = clock + partial;
        double gained = Math.max(0.0, 1.0 - (time - gainedAt) / 14.0);
        SoulBarView.draw(new GuiCanvas(graphics, minecraft.f_91062_, null), width / 2 - 91 + SoulBarView.EMBLEM / 2, top, shown,
            Math.max(0, souls), gained, time);
    }

    @Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Overlay {
        private Overlay() {
        }

        /** Its own handler name (Forge names the generated handler from the class, the method and the event: never two alike). */
        @SubscribeEvent
        public static void registerSoruSoulsOverlay(RegisterGuiOverlaysEvent event) {
            event.registerAboveAll("hexpiece_soru_souls", (gui, graphics, partialTick, width, height) -> draw(graphics, width, height, partialTick));
        }
    }
}

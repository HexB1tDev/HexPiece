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

import com.hexhaki.client.HakiClientState;
import com.hexhaki.piece.client.ui.GuiCanvas;
import com.hexhaki.piece.network.S2CEnergy;
import com.hexhaki.piece.ui.EnergyBarView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The player's own Energy (server/EnergyServer, told by S2CEnergy), the pool every Haki burns, drawn as a yellow bar with a thunderbolt
 * over the food bar (ui/EnergyBarView) in survival and adventure, where the food bar is; up a row while air bubbles show. The bar eases
 * to the Energy; what was just spent stays white a moment, then drains; a refusal flashes it.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class EnergyBar {
    /** The Energy as a share of its most, the bar's own (eased to it), and what it was a moment ago. */
    private static double energy = 1.0;
    private static double shown = 1.0;
    private static double chip = 1.0;
    private static int now = 200;
    private static int most = 200;
    private static long chipAt;
    private static long deniedAt = -1000;
    private static long clock;

    private EnergyBar() {
    }

    public static void accept(S2CEnergy message) {
        double value = message.energy() / (double) Math.max(1, message.most());
        now = message.energy();
        most = Math.max(1, message.most());
        if (value < energy - 0.012) { // (a move or a dodge paid for, not a Haki's slow burn)
            chip = Math.max(chip, shown);
            chipAt = clock;
        }
        energy = value;
        if (message.denied()) {
            deniedAt = clock;
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        clock++;
        shown += (energy - shown) * 0.35;
        if (clock - chipAt > 10) {
            chip += (shown - chip) * 0.18;
        }
        if (chip < shown) {
            chip = shown;
        }
    }

    /** The Energy now and its most. */
    public static int energy() {
        return now;
    }

    public static int most() {
        return most;
    }

    /** Whether the bar shows: in survival and adventure, where the food bar is. */
    static boolean shows(LocalPlayer player) {
        return !player.m_7500_() && !player.m_5833_();
    }

    static void draw(GuiGraphics graphics, int width, int height, float partial) {
        Minecraft minecraft = Minecraft.m_91087_();
        LocalPlayer player = minecraft.f_91074_;
        if (player == null || !shows(player) || CombatMode.powersOff() && !com.hexhaki.piece.client.cosy.CarryFx.ready()) {
            return; // no HUD while every power is off (R held: server/Powers), back the moment they are on
        }
        int shift = player.m_20069_() ? 10 : 0;
        GuiCanvas canvas = new GuiCanvas(graphics, minecraft.f_91062_, null);
        double time = clock + partial;
        double denied = Math.max(0.0, 1.0 - (time - deniedAt) / 12.0);
        EnergyBarView.draw(canvas, width / 2 + 91 - EnergyBarView.EMBLEM / 2, height - 49 - shift, shown, chip, time, denied,
            HakiClientState.armamentOn || HakiClientState.acocOn || com.hexhaki.piece.client.haki.ObservationClient.on());
    }

    @Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Overlay {
        private Overlay() {
        }

        /** Its own handler name (Forge names the generated handler from the class, the method and the event: never two alike). */
        @SubscribeEvent
        public static void registerEnergyOverlay(RegisterGuiOverlaysEvent event) {
            event.registerAboveAll("hexpiece_energy", (gui, graphics, partialTick, width, height) -> draw(graphics, width, height, partialTick));
        }
    }
}

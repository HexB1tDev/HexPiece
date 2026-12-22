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
package com.hexhaki.piece.client.island;

import com.hexhaki.piece.client.AbilityHud;
import com.hexhaki.piece.client.PieceKeys;
import com.hexhaki.piece.client.ui.GuiCanvas;
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.island.Chart;
import com.hexhaki.piece.island.Isle;
import com.hexhaki.piece.network.S2CVoyage;
import com.hexhaki.piece.ui.UiCanvas;
import com.hexhaki.piece.ui.VoyageView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * A voyage to an island of one's own as this client sees it (server/Voyage): the key at the helm that opens the list of them
 * (HelmScreen), and the crossing (ui/VoyageView), drawn over everything until this client's player stands on the ship at her new place.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class VoyageClient {
    /** The longest the chart stays after word that she is in (seconds): however slowly the sea there comes up, the world is shown. */
    static final double LONGEST = 11.0;
    /** With no word of how it ended after this long (seconds; the server gives one up well before), the chart goes by itself. */
    static final double SILENT = 150.0;

    private static VoyageView.Crossing crossing;
    private static long begun;
    private static long ended;
    private static long shown;
    private static boolean in;

    private VoyageClient() {
    }

    /** The ship {@code player} steers, or null. */
    static FleetShip helm(LocalPlayer player) {
        return player != null && player.m_20202_() instanceof FleetShip ship && ship.stationOf(player) == 0 ? ship : null;
    }

    public static void told(S2CVoyage m) {
        long now = System.currentTimeMillis();
        if (m.kind() == S2CVoyage.BEGUN) {
            Isle to = Chart.of(m.island());
            if (to != null) {
                crossing = new VoyageView.Crossing(m.x(), m.z(), to, Chart.isles());
                begun = now;
                ended = 0L;
                shown = 0L;
                in = false;
                Minecraft mc = Minecraft.m_91087_();
                if (mc.f_91080_ != null) {
                    mc.m_91152_(null);
                }
            }
        } else if (crossing != null && ended == 0L) {
            ended = now;
            in = m.kind() == S2CVoyage.IN;
        }
    }

    @SubscribeEvent
    public static void courseTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.m_91087_();
        if (mc.f_91073_ == null) {
            crossing = null;
        }
        FleetShip ship = helm(mc.f_91074_);
        while (PieceKeys.COURSE.m_90859_()) {
            if (ship != null && !ship.natural && mc.f_91080_ == null && crossing == null) {
                mc.m_91152_(new HelmScreen(ship));
            }
        }
        if (crossing != null && ended == 0L && System.currentTimeMillis() - begun > SILENT * 1000.0) {
            ended = System.currentTimeMillis();
            in = false;
        }
        if (crossing != null && ended != 0L && shown == 0L) {
            double since = (System.currentTimeMillis() - ended) / 1000.0;
            // the dark is not lifted before one stands on her deck again
            if (since >= VoyageView.closed(in) && (!in || since > LONGEST || mc.f_91074_ != null && Decks.aboard(mc.f_91074_) != null)) {
                shown = System.currentTimeMillis();
            }
        }
    }

    static void draw(GuiGraphics graphics, int width, int height) {
        Minecraft mc = Minecraft.m_91087_();
        long now = System.currentTimeMillis();
        if (crossing != null) {
            if (!VoyageView.crossing(new GuiCanvas(graphics, mc.f_91062_, null), width, height, crossing, (now - begun) / 1000.0,
                ended == 0L ? -1.0 : (now - ended) / 1000.0, in, shown == 0L ? -1.0 : (now - shown) / 1000.0)) {
                crossing = null;
            }
        }
    }

    /** At the helm, for one with an island: the key that opens the list, under her hull strip (client/fleet/HullBar). */
    public static void hint(UiCanvas canvas, LocalPlayer player, int cx, int y) {
        FleetShip ship = helm(player);
        if (ship != null && !ship.natural && crossing == null && Chart.isles().stream().anyMatch(Isle::mine)) {
            VoyageView.hint(canvas, AbilityHud.name(PieceKeys.COURSE), cx, y);
        }
    }

    @Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Overlay {
        private Overlay() {
        }

        @SubscribeEvent
        public static void voyageOverlay(RegisterGuiOverlaysEvent event) {
            event.registerAboveAll("hexpiece_voyage", (gui, graphics, partialTick, width, height) -> draw(graphics, width, height));
        }
    }
}

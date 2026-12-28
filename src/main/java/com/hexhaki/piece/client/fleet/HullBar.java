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
package com.hexhaki.piece.client.fleet;

import com.hexhaki.piece.client.ui.GuiCanvas;
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.fleet.HullAlerts;
import com.hexhaki.piece.ui.HullBarView;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.CustomizeGuiOverlayEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 5.1.0: the hull strip of the ship one is aboard (walking on her, at her helm or a gun), at the top of the screen under any boss bars,
 * and her warnings as she gets worse (fleet/HullAlerts: each once on its way down, the worst first; a new boarder told a critical one
 * once). A short grace after leaving her deck (a jump) before it goes; it goes at once with her, or when one leaves her.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class HullBar {
    /** Ticks it stays after one leaves her deck (a jump on it), and how long a warning shows. */
    static final int GRACE = 20;
    static final int ALERT = 70;

    private static int shipId = -1;
    private static int lastAboard = -1000;
    private static long clock;
    /** Each ship's level as last seen (by her entity id). */
    private static final Map<Integer, Integer> LEVELS = new HashMap<>();
    private static String alert;
    private static String line;
    private static long alertAt = -1000;
    /** The bottom of the boss bars drawn this frame (the strip goes under them). */
    private static int bossBottom;

    private HullBar() {
    }

    @SubscribeEvent
    public static void boss(CustomizeGuiOverlayEvent.BossEventProgress event) {
        bossBottom = Math.max(bossBottom, event.getY() + event.getIncrement());
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        clock++;
        Minecraft mc = Minecraft.m_91087_();
        LocalPlayer self = mc.f_91074_;
        if (self == null || mc.f_91073_ == null) {
            shipId = -1;
            LEVELS.clear();
            return;
        }
        FleetShip on = Decks.aboard(self);
        if (on == null && self.m_20202_() instanceof FleetShip riding) {
            on = riding; // at her helm or a gun
        }
        if (on != null) {
            if (on.m_19879_() != shipId) {
                // a new boarder: her critical warning once
                int level = level(on, HullAlerts.FINE);
                LEVELS.put(on.m_19879_(), level);
                if (HullAlerts.critical(level)) {
                    warn(level);
                }
            }
            shipId = on.m_19879_();
            lastAboard = (int) clock;
        } else if (clock - lastAboard > GRACE) {
            shipId = -1;
        }
        FleetShip ship = ship();
        if (ship == null) {
            shipId = -1;
            return;
        }
        int before = LEVELS.getOrDefault(ship.m_19879_(), HullAlerts.FINE);
        int now = level(ship, before);
        LEVELS.put(ship.m_19879_(), now);
        if (HullAlerts.alert(before, now) != null) {
            warn(now);
        }
        LEVELS.keySet().removeIf(id -> !(mc.f_91073_.m_6815_(id) instanceof FleetShip));
    }

    static int level(FleetShip ship, int before) {
        return HullAlerts.level(ship.maxHealth <= 0 ? 1.0 : ship.health / ship.maxHealth, ship.sinkTicks > 0, before);
    }

    static void warn(int level) {
        alert = HullAlerts.text(level);
        line = HullAlerts.subtitle(level);
        alertAt = clock;
    }

    static FleetShip ship() {
        Minecraft mc = Minecraft.m_91087_();
        return shipId < 0 || mc.f_91073_ == null ? null : mc.f_91073_.m_6815_(shipId) instanceof FleetShip s && s.m_6084_() ? s : null;
    }

    static void hud(GuiGraphics graphics, int width, int height, float partial) {
        int top = Math.max(3, bossBottom + 2);
        bossBottom = 0; // (the boss bars are drawn again before this each frame)
        FleetShip ship = ship();
        Minecraft mc = Minecraft.m_91087_();
        if (ship == null) {
            return;
        }
        double age = clock + partial - alertAt;
        double alpha = alert == null || age > ALERT ? 0.0 : age < 5 ? age / 5.0 : age > ALERT - 15 ? (ALERT - age) / 15.0 : 1.0;
        LocalPlayer player = mc.f_91074_;
        GuiCanvas canvas = new GuiCanvas(graphics, mc.f_91062_, player == null ? null : player.m_108560_());
        HullBarView.draw(canvas, width, height, top, ship.barName(), ship.health, ship.maxHealth, alpha > 0 ? alert : null, line, alpha);
        HullBarView.wind(canvas, width, top, com.hexhaki.piece.fleet.TradeWind.shown(ship.speedShown, ship.motion.full()));
        com.hexhaki.piece.client.island.VoyageClient.hint(canvas, player, width / 2, top + 20);
    }

    @Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Overlay {
        private Overlay() {
        }

        @SubscribeEvent
        public static void register(RegisterGuiOverlaysEvent event) {
            event.registerAboveAll("hexpiece_ship_hull", (gui, graphics, partialTick, width, height) -> hud(graphics, width, height, partialTick));
        }
    }
}

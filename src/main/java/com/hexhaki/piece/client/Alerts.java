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
import com.hexhaki.piece.progress.Mine;
import com.hexhaki.piece.progress.ProgressRules;
import com.hexhaki.piece.ui.AlertView;
import com.hexhaki.piece.ui.XpView;
import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The alerts on the screen (ui/AlertView), one after the other as the server sends them (network/S2CAlert), and the XP just earned over
 * the health bar (ui/XpView). Nothing plays under an open menu: an alert waits until it is closed, and levels gained close together are
 * told as one. Over the food bar, for a moment, the Hexes that came or went (ui/HexView).
 */
public final class Alerts {
    private static final Deque<AlertView.Alert> WAITING = new ArrayDeque<>();
    private static AlertView.Alert showing;
    /** Seconds the one showing has been seen, and when it was last drawn (ms). */
    private static double seen;
    private static long drawnAt;

    // the XP: the level and XP last known, what was just earned, where its bar began, and when
    private static int logins = -1;
    private static int level;
    private static long xp;
    private static long gained;
    private static double from;
    private static long gainedAt;

    // the Hexes: how many were last known in all, on which login, what just came or went, and when
    private static long purse = -1L;
    private static int login = -1;
    private static long change;
    private static long changedAt;

    private Alerts() {
    }

    /** Whether one is on the screen now. */
    static boolean up() {
        return showing != null;
    }

    /** One more alert (the server's); a level told while one waits or shows takes its place. */
    public static void accept(AlertView.Alert alert) {
        if (alert.kind() == AlertView.Kind.LEVEL) {
            WAITING.removeIf(a -> a.kind() == AlertView.Kind.LEVEL);
            if (showing != null && showing.kind() == AlertView.Kind.LEVEL) {
                showing = alert;
                seen = Math.min(seen, 0.3);
                return;
            }
        }
        if (WAITING.size() < 6) {
            WAITING.add(alert);
        }
    }

    static void draw(GuiGraphics graphics, int width, int height) {
        Minecraft mc = Minecraft.m_91087_();
        LocalPlayer player = mc.f_91074_;
        long now = System.currentTimeMillis();
        if (player == null) {
            WAITING.clear();
            showing = null;
            return;
        }
        GuiCanvas canvas = new GuiCanvas(graphics, mc.f_91062_, null);
        earned(now);
        counted(now);
        if (!player.m_7500_() && !player.m_5833_()) {
            int y = height - 51 - (player.m_21230_() > 0 ? 10 : 0)
                - (com.hexhaki.fruit.client.FruitClient.fruit(player.m_19879_()) == com.hexhaki.fruit.Fruit.SORU ? 14 : 0);
            XpView.draw(canvas, width / 2 - 91, y, gained, from, share(), (now - gainedAt) / 1000.0);
            boolean deep = player.m_20146_() < player.m_6062_(); // under the bubbles' row while there are any
            com.hexhaki.piece.ui.HexView.draw(canvas, width / 2 + 91, height - 42 - (deep ? 10 : 0), change, com.hexhaki.piece.hexes.MyHexes.purse,
                (now - changedAt) / 1000.0);
        }
        if (mc.f_91080_ != null) {
            drawnAt = 0L;
            return;
        }
        if (showing == null || seen > showing.kind().length) {
            showing = WAITING.poll();
            seen = 0.0;
            drawnAt = now;
        }
        if (showing != null) {
            seen += drawnAt == 0L ? 0.0 : Math.min(0.1, (now - drawnAt) / 1000.0);
            drawnAt = now;
            AlertView.draw(canvas, width, height, showing, seen);
        }
    }

    private static double share() {
        return Math.min(1.0, Mine.xp / (double) Math.max(1L, ProgressRules.toNext(Mine.level)));
    }

    /** The XP the last copy of the levels brought (none at a login, or as a command takes some away). */
    private static void earned(long now) {
        int l = Mine.level;
        long x = Mine.xp;
        if (logins == Mine.logins && (l > level || l == level && x > xp)) {
            long more = x - xp;
            for (int k = level; k < l && k < level + 200; k++) {
                more += ProgressRules.toNext(k);
            }
            boolean on = now - gainedAt < XpView.LENGTH * 1000.0;
            gained = on ? gained + more : more;
            from = l > level ? 0.0 : on ? from : xp / (double) Math.max(1L, ProgressRules.toNext(l));
            gainedAt = now;
        }
        logins = Mine.logins;
        level = l;
        xp = x;
    }

    /** What came into the purse or went out of it since it was last looked at (moved to or from the bank: neither). */
    private static void counted(long now) {
        long p = com.hexhaki.piece.hexes.MyHexes.purse;
        long all = p + com.hexhaki.piece.hexes.MyHexes.bank;
        if (purse >= 0L && all != purse && login == com.hexhaki.piece.hexes.MyHexes.logins) {
            change = (now - changedAt < com.hexhaki.piece.ui.HexView.LENGTH * 1000.0 ? change : 0L) + all - purse;
            changedAt = now;
        }
        login = com.hexhaki.piece.hexes.MyHexes.logins;
        purse = all;
    }

    @Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Overlay {
        private Overlay() {
        }

        @SubscribeEvent
        public static void registerAlerts(RegisterGuiOverlaysEvent event) {
            event.registerAboveAll("hexpiece_alerts", (gui, graphics, partialTick, width, height) -> draw(graphics, width, height));
        }
    }
}

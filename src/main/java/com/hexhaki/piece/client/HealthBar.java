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
import com.hexhaki.piece.ui.HealthBarView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The owner's Progression list, phase 1 (Vitality: "Use a single numerical health bar instead of multiple heart rows"): the game's hearts
 * not drawn; ui/HealthBarView's one bar in their first row's place, with the player's level, however much health their Vitality gives.
 * As the hearts' overlay comes up, it is cancelled, the left column's height is noted (where the hearts would have gone) and raised by
 * one row, so the rows above (armour, then the soul bar) sit on the bar as on one row of hearts; the bar itself is drawn by an overlay
 * of HexPiece's own at that place. In creative and spectator, nothing is drawn, as the hearts are not (nor with the GUI hidden: no
 * overlay comes up at all).
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class HealthBar {
    /** The health last drawn, and when a blow last showed (ms). */
    private static float last = -1.0F;
    private static long hitAt;
    /** How long a blow's flash lasts (ms). */
    static final long FLASH = 350L;
    /** This frame's place for the bar (the left column's height where the hearts would have gone), or -1 for none. */
    private static int lift = -1;

    private HealthBar() {
    }

    @SubscribeEvent
    public static void hearts(RenderGuiOverlayEvent.Pre event) {
        try {
            if (event.getOverlay() != VanillaGuiOverlay.PLAYER_HEALTH.type()) {
                return;
            }
            event.setCanceled(true);
            Minecraft mc = Minecraft.m_91087_();
            LocalPlayer player = mc.f_91074_;
            if (player == null || player.m_7500_() || player.m_5833_()) {
                return;
            }
            ForgeGui gui = mc.f_91065_ instanceof ForgeGui forge ? forge : null;
            lift = gui == null ? 39 : gui.leftHeight;
            if (gui != null) {
                gui.leftHeight += 10; // one row, as one row of hearts raises it
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "HealthBar.hearts");
            lift = -1; // the game's hearts are gone either way; never a crash for a bar
        }
    }

    /** The bar, where the hearts' overlay was this frame. */
    static void draw(GuiGraphics graphics, int width, int height) {
        int at = lift;
        lift = -1;
        Minecraft mc = Minecraft.m_91087_();
        LocalPlayer player = mc.f_91074_;
        if (at < 0 || player == null) {
            return;
        }
        float health = player.m_21223_();
        long now = System.currentTimeMillis();
        if (last >= 0.0F && health < last - 0.01F) {
            hitAt = now;
        }
        last = health;
        int state = player.m_21023_(MobEffects.f_19615_) ? HealthBarView.WITHER : player.m_21023_(MobEffects.f_19614_) ? HealthBarView.POISON
            : HealthBarView.NORMAL;
        double hit = Math.max(0.0, 1.0 - (now - hitAt) / (double) FLASH);
        HealthBarView.draw(new GuiCanvas(graphics, mc.f_91062_, null), width / 2 - 91, height - at, health, player.m_21233_(),
            player.m_6103_(), Mine.level, state, hit, now / 1000.0);
    }

    @Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Overlay {
        private Overlay() {
        }

        @SubscribeEvent
        public static void register(RegisterGuiOverlaysEvent event) {
            event.registerAboveAll("hexpiece_health", (gui, graphics, partialTick, width, height) -> draw(graphics, width, height));
        }
    }
}

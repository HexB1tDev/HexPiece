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
package com.hexhaki.piece.client.gun;

import com.hexhaki.piece.gun.Gun;
import com.hexhaki.piece.gun.GunItem;
import com.hexhaki.piece.gun.GunRules;
import com.hexhaki.piece.ui.ScopeView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Looking through a gun's glass (gun/Gun.scoped): the lens over the view (ui/ScopeView, under the HUD), the rifle itself out of sight
 * (GunHand asks {@link #through}), and the mouse as much slower as the view is closer. The game turns the look by the mouse once a frame,
 * after the ticks and before the frame is drawn: what it turned since the last tick or frame is all the mouse's, and the part of it that
 * is too much is taken back.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class ScopeFx {
    private static float yaw;
    private static float pitch;
    private static boolean known;

    private ScopeFx() {
    }

    /** How far up a gun with a glass is (0 to 1); 0 with none, or not aimed. */
    static float aim(float partial) {
        LocalPlayer player = Minecraft.m_91087_().f_91074_;
        if (player == null || !GunAim.aiming()) {
            return 0.0F;
        }
        Gun gun = GunItem.of(player.m_21205_());
        return gun != null && gun.scoped() ? GunAim.amount(partial) : 0.0F;
    }

    /** Whether the eye is at the glass, and the rifle not seen. */
    static boolean through(float partial) {
        return aim(partial) >= ScopeView.HIDES;
    }

    @SubscribeEvent
    public static void scopeTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            keep();
        }
    }

    @SubscribeEvent
    public static void scopeFrame(TickEvent.RenderTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            keep();
            return;
        }
        LocalPlayer player = Minecraft.m_91087_().f_91074_;
        float aim = known ? aim(event.renderTickTime) : 0.0F;
        if (player == null || aim <= 0.0F) {
            return;
        }
        float back = (float) (1.0 - ScopeView.steady(GunRules.of(GunItem.of(player.m_21205_())).zoom(), aim));
        float dy = (player.m_146908_() - yaw) * back;
        float dp = (player.m_146909_() - pitch) * back;
        if (Math.abs(dy) > 90.0F * back || dy == 0.0F && dp == 0.0F) {
            return; // (put somewhere else, not turned by hand)
        }
        player.m_146922_(player.m_146908_() - dy);
        player.m_146926_(player.m_146909_() - dp);
        player.f_19859_ -= dy;
        player.f_19860_ -= dp;
    }

    private static void keep() {
        LocalPlayer player = Minecraft.m_91087_().f_91074_;
        known = player != null;
        if (known) {
            yaw = player.m_146908_();
            pitch = player.m_146909_();
        }
    }

    static void draw(GuiGraphics graphics, int width, int height, float partial) {
        LocalPlayer player = Minecraft.m_91087_().f_91074_;
        double near = ScopeView.near(aim(partial));
        if (player != null && near > 0.0) {
            ScopeView.paint(new com.hexhaki.piece.client.ui.GuiCanvas(graphics, Minecraft.m_91087_().f_91062_, null), width, height, GunSight.middle(width), GunSight.middle(height), near,
                player.m_146908_());
        }
    }

    @Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Overlay {
        private Overlay() {
        }

        @SubscribeEvent
        public static void registerScope(RegisterGuiOverlaysEvent event) {
            event.registerBelowAll("hexpiece_scope", (gui, graphics, partialTick, width, height) -> draw(graphics, width, height, partialTick));
        }
    }
}

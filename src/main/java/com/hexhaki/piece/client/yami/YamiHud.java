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
package com.hexhaki.piece.client.yami;

import com.hexhaki.piece.client.AbilityHud;
import com.hexhaki.piece.client.fx.Dusk;
import com.hexhaki.piece.client.fx.Shaders;
import com.hexhaki.piece.client.ui.GuiCanvas;
import com.hexhaki.piece.ui.HoardView;
import com.hexhaki.piece.yami.Hoard;
import com.hexhaki.piece.yami.YamiClock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * What the darkness does to the whole view: the Hoard's bar on its eater's own screen ({@link HoardView}), and the sun going out in a Black
 * World ({@link YamiClock#dark}) for everyone in it or near it.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class YamiHud {
    /** How far outside a Black World its night is still seen, less and less. */
    private static final double FADES = 44.0;
    /** How much all of it is dimmed, the sky with it; a shader pack's own brighter sky a little more. */
    private static final double WORLD = 0.5;
    private static final double SHADED = 0.72;
    /**
     * What is left of the sky and of the horizon, before the dimming: an eclipse's dead slate by day and by night alike. Never black: the black
     * sun and everything else made of the darkness is seen against it.
     */
    private static final int SKY = 0x5A6490;
    private static final int FOG = 0x8088A8;

    private YamiHud() {
    }

    /** How dark it is for somebody looking from {@code eye} (0: not at all). */
    private static double dark(Vec3 eye, double partial) {
        double dark = TremorFilm.dark(eye, partial);
        for (YamiFx.Spot s : YamiFx.spots()) {
            if (s.kind == YamiClock.WORLD) {
                double t = YamiFx.clock() - s.born + partial;
                double off = Math.sqrt(s.at.m_82557_(eye));
                double near = Math.max(0.0, Math.min(1.0, 1.0 - (off - s.size) / FADES));
                dark = Math.max(dark, YamiClock.dark(t, s.ended < 0 ? 1.0E6 : s.ended - s.born) * near);
            }
        }
        return dark;
    }

    private static float toward(float now, int shift, double dark) {
        return (float) (now + ((FOG >> shift & 255) / 255.0 - now) * dark);
    }

    @SubscribeEvent
    public static void fog(ViewportEvent.ComputeFogColor event) {
        double dark = dark(event.getCamera().m_90583_(), event.getPartialTick());
        if (dark > 0.0) {
            event.setRed(toward(event.getRed(), 16, dark));
            event.setGreen(toward(event.getGreen(), 8, dark));
            event.setBlue(toward(event.getBlue(), 0, dark));
        }
    }

    /** The sky before the ground is there, and the world before the darkness itself is drawn over it. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void stage(RenderLevelStageEvent event) {
        boolean sky = event.getStage() == RenderLevelStageEvent.Stage.AFTER_SKY;
        if (!sky && event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
            return;
        }
        double dark = dark(event.getCamera().m_90583_(), event.getPartialTick());
        if (dark <= 0.0) {
            return;
        }
        org.joml.Matrix4f matrix = event.getPoseStack().m_85850_().m_252922_();
        if (sky) {
            Dusk.sky(matrix, SKY, dark);
        } else {
            Dusk.world(matrix, 0, dark * (Shaders.inUse() ? SHADED : WORLD));
        }
    }

    /** The Hoard's bar, right of the hotbar. */
    private static void draw(GuiGraphics graphics, int width, int height, float partial) {
        Minecraft minecraft = Minecraft.m_91087_();
        LocalPlayer self = minecraft.f_91074_;
        YamiFx.Eater e = self == null || self.m_5833_() ? null : YamiFx.EATERS.get(self.m_19879_());
        if (e == null) {
            return;
        }
        double left = e.awakeUntil < 0 ? 0.0 : Math.max(0.0, e.awakeUntil - YamiFx.clock() - partial);
        int x = Math.min(width / 2 + 91 + 30, width - HoardView.WIDTH - 4);
        HoardView.draw(new GuiCanvas(graphics, minecraft.f_91062_, null), x, height - HoardView.HEIGHT - 4, e.seen / Hoard.FULL, left / YamiClock.AWAKE_FOR, (int) Math.ceil(left / 20.0),
            AbilityHud.name(com.hexhaki.piece.client.PieceKeys.FRUIT_M), YamiFx.clock() + partial);
    }

    @Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Overlay {
        private Overlay() {
        }

        @SubscribeEvent
        public static void registerHoardOverlay(RegisterGuiOverlaysEvent event) {
            event.registerBelowAll("hexpiece_hoard", (gui, graphics, partialTick, width, height) -> draw(graphics, width, height, partialTick));
        }
    }
}

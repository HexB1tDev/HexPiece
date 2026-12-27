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

import com.hexhaki.piece.gun.GunAnims;
import com.hexhaki.piece.gun.GunRules;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 3.8.8: the gun's sight. The game draws its crosshair only in first person, and a gun in the hand puts the view in third person over
 * the shoulder (client/sword/SwordCamera), so with a gun the screen's middle gets a sight of its own: four short ticks round a dot, the
 * ball going exactly there (client/gun/GunInput aims along the camera's centre line). Empty (fired, reloading) the sight dims and a bar
 * under it fills as the ball goes home.
 *
 * <p>4.2.1 (the owner: "the crosshair needs to be fixed its a little broken"): it was lopsided by a pixel each way (a 2 x 2 dot beside
 * one-pixel ticks, the right and lower ticks a pixel further out than the left and upper ones, centred on width / 2 rather than on
 * the game's own middle pixel). Now everything is symmetric about one middle pixel ({@link #middle}: the one the game's crosshair is
 * centred on): a 1 x 1 dot, four ticks the same length the same gap out, each outlined, the outlines never overlapping (no darker
 * spots where two would cross). Drawn too while a gun is aimed in first person (client/gun/GunAim), the game's own crosshair hidden
 * then (it would sit on it).
 */
public final class GunSight {
    private GunSight() {
    }

    /** The ticks' length and their gap from the dot (GUI px); the gap just after a shot. */
    static final int LENGTH = 4;
    static final int GAP = 2;
    static final int GAP_SHOT = 4;

    static void draw(GuiGraphics graphics, int width, int height, float partial) {
        Minecraft minecraft = Minecraft.m_91087_();
        LocalPlayer player = minecraft.f_91074_;
        if (player == null) {
            return;
        }
        if (GunClient.gun(player.m_19879_()) == null) {
            // 4.8.9: an M2 aimed with a sword or a mace (client/sword/SwordCamera: behind and over the head) gets the same sight in
            // the middle of the view (the game draws no crosshair in third person): the move's line runs straight to it
            if (minecraft.f_91066_.m_92176_() != CameraType.FIRST_PERSON && com.hexhaki.piece.client.sword.SwordCamera.sight(partial) > 0.5F
                && !com.hexhaki.piece.client.sword.SwordCamera.soul()) { // (the homies' view has the reticle: client/FormAim)
                int cx = middle(width);
                int cy = middle(height);
                for (int[] r : sight(cx, cy, GAP, LENGTH, 1)) {
                    graphics.m_280509_(r[0], r[1], r[2], r[3], 0xC0101014);
                }
                for (int[] r : sight(cx, cy, GAP, LENGTH, 0)) {
                    graphics.m_280509_(r[0], r[1], r[2], r[3], 0xF0F4E8D0);
                }
            }
            return;
        }
        if (minecraft.f_91066_.m_92176_() == CameraType.FIRST_PERSON && !GunAim.aiming()) {
            return;
        }
        int anim = GunClient.anim(player.m_19879_());
        float ticks = GunClient.ticks(player, partial);
        GunRules.Spec spec = GunRules.of(GunClient.gun(player.m_19879_()));
        boolean empty = anim == GunAnims.RELOAD || GunAnims.firing(anim) && ticks >= spec.aim();
        int cx = middle(width);
        int cy = middle(height);
        int ink = empty ? 0x70F4E8D0 : 0xF0F4E8D0;
        int edge = empty ? 0x50101014 : 0xC0101014;
        int gap = GunAnims.firing(anim) && ticks >= spec.aim() && ticks < spec.aim() + 3 ? GAP_SHOT : GAP;
        // every outline first, then the ink over them
        for (int[] r : sight(cx, cy, gap, LENGTH, 1)) {
            graphics.m_280509_(r[0], r[1], r[2], r[3], edge);
        }
        for (int[] r : sight(cx, cy, gap, LENGTH, 0)) {
            graphics.m_280509_(r[0], r[1], r[2], r[3], ink);
        }
        if (anim == GunAnims.RELOAD) {
            // the reload's bar under it, as wide either side of the middle pixel
            float fill = Math.max(0.0F, Math.min(1.0F, ticks / spec.reload()));
            graphics.m_280509_(cx - 9, cy + 9, cx + 10, cy + 11, 0x90101014);
            graphics.m_280509_(cx - 9, cy + 9, cx - 9 + Math.round(19 * fill), cy + 11, 0xE0E0B860);
        }
    }

    /** The middle pixel of {@code size} GUI px: the one the game's own crosshair is centred on ((size - 15) / 2 + 7). */
    public static int middle(int size) {
        return (size - 15) / 2 + 7;
    }

    /**
     * The sight's rectangles {x0, y0, x1, y1} (x1, y1 exclusive) round the middle pixel (cx, cy): the dot, then the left, right, upper
     * and lower ticks, {@code gap} px out and {@code length} long, each grown by {@code grow} px all round (1: its outline).
     */
    public static int[][] sight(int cx, int cy, int gap, int length, int grow) {
        return new int[][] {
            {cx - grow, cy - grow, cx + 1 + grow, cy + 1 + grow},
            {cx - gap - length - grow, cy - grow, cx - gap + grow, cy + 1 + grow},
            {cx + 1 + gap - grow, cy - grow, cx + 1 + gap + length + grow, cy + 1 + grow},
            {cx - grow, cy - gap - length - grow, cx + 1 + grow, cy - gap + grow},
            {cx - grow, cy + 1 + gap - grow, cx + 1 + grow, cy + 1 + gap + length + grow}};
    }

    /** 4.2.1: the game's crosshair hidden while a gun is aimed (the sight is drawn there instead). */
    @Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
    public static final class Hide {
        private Hide() {
        }

        @SubscribeEvent
        public static void hideCrosshair(RenderGuiOverlayEvent.Pre event) {
            try {
                if (event.getOverlay() == VanillaGuiOverlay.CROSSHAIR.type() && GunAim.aiming()) {
                    event.setCanceled(true);
                }
            } catch (RuntimeException failure) {
                com.hexhaki.piece.Guard.failed(failure, "GunSight.hideCrosshair");
                // the game's crosshair then
            }
        }
    }

    @Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Overlay {
        private Overlay() {
        }

        @SubscribeEvent
        public static void registerGunSight(RegisterGuiOverlaysEvent event) {
            event.registerBelowAll("hexpiece_gun_sight", (gui, graphics, partialTick, width, height) -> draw(graphics, width, height, partialTick));
        }
    }
}

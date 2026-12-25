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
package com.hexhaki.piece.client.npc;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The world behind a conversation (client/npc/SeaTalkScreen): through the player's own eyes the view turns softly to the one talking, who
 * stands left of the middle, clear of the answers, and draws a little nearer; the bars, the hotbar, the chat and the hand are out of the
 * way. When the talk is over the view goes back to where the player was looking, the same way it came.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class TalkFx {
    /** How far right of them the view is turned, and how far under their eyes (degrees); how much nearer it comes (a share); how long it takes (seconds). */
    static final float ASIDE = 17.0F;
    static final float UNDER = 9.0F;
    static final double CLOSER = 0.14;
    static final double TURN = 0.45;

    private static int npc = -1;
    private static double in;
    private static long last;

    private TalkFx() {
    }

    static boolean open() {
        return Minecraft.m_91087_().f_91080_ instanceof SeaTalkScreen;
    }

    /** How far the view has turned by now (0 to 1, eased), a frame on. */
    private static double turned(boolean on) {
        long now = System.nanoTime();
        double dt = Math.min(0.1, (now - last) / 1.0E9);
        last = now;
        in = Math.max(0.0, Math.min(1.0, in + (on ? dt : -dt) / TURN));
        return in * in * (3.0 - 2.0 * in);
    }

    @SubscribeEvent
    public static void angles(ViewportEvent.ComputeCameraAngles event) {
        Minecraft minecraft = Minecraft.m_91087_();
        boolean on = minecraft.f_91080_ instanceof SeaTalkScreen;
        if (on) {
            npc = ((SeaTalkScreen) minecraft.f_91080_).npc;
        } else if (npc < 0) {
            return;
        }
        double by = turned(on);
        if (!on && in <= 0.0) {
            npc = -1;
            return;
        }
        if (minecraft.f_91074_ == null || minecraft.f_91073_ == null || !minecraft.f_91066_.m_92176_().m_90612_()
            || !(minecraft.f_91073_.m_6815_(npc) instanceof LivingEntity them)) {
            return;
        }
        float partial = (float) event.getPartialTick();
        Vec3 to = them.m_20299_(partial).m_82546_(minecraft.f_91074_.m_20299_(partial));
        double flat = Math.sqrt(to.f_82479_ * to.f_82479_ + to.f_82481_ * to.f_82481_);
        if (flat < 0.05) {
            return;
        }
        double yaw = Math.toDegrees(Math.atan2(-to.f_82479_, to.f_82481_)) + ASIDE;
        double pitch = Math.max(-60.0, Math.min(60.0, -Math.toDegrees(Math.atan2(to.f_82480_, flat)) + UNDER));
        double turn = yaw - event.getYaw();
        turn -= 360.0 * Math.round(turn / 360.0); // the shorter way round
        event.setYaw((float) (event.getYaw() + turn * by));
        event.setPitch((float) (event.getPitch() + (pitch - event.getPitch()) * by));
    }

    @SubscribeEvent
    public static void fov(ViewportEvent.ComputeFov event) {
        if (npc >= 0 && event.usedConfiguredFov()) {
            event.setFOV(event.getFOV() * (1.0 - CLOSER * in * in * (3.0 - 2.0 * in)));
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void hand(RenderHandEvent event) {
        if (open()) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void bars(RenderGuiOverlayEvent.Pre event) {
        if (open()) {
            event.setCanceled(true);
        }
    }
}

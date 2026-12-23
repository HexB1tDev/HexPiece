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

import com.hexhaki.piece.family.Rest;
import com.hexhaki.piece.mixin.PlayerAccessor;
import com.hexhaki.piece.network.C2SFleet;
import com.hexhaki.piece.network.PieceNetwork;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.InBedChatScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * This client's player at rest in a bed by day (family/Rest): no sleeper's screen over the view and no dimming of it, the look their own in
 * every camera, their body lying straight whichever way they look; sneaking or jumping gets them up (server/RestServer). Their abilities
 * wait meanwhile (client/BodyLock).
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class RestClient {
    /** Whether a key that gets them up was down a tick ago: only a fresh press does (one may have lain down sneaking). */
    private static boolean wasDown = true;
    private static LocalPlayer laid;
    private static float pitch;
    private static float pitchBefore;

    private RestClient() {
    }

    /** Whether this client's player rests in a bed now. */
    public static boolean holds() {
        return rests(Minecraft.m_91087_().f_91074_);
    }

    public static boolean rests(Player player) {
        return player instanceof LocalPlayer && player.m_5803_() && (com.hexhaki.piece.client.cosy.CosyFx.awake() || Rest.byDay(player.m_9236_().m_46468_(), player.m_9236_().m_46471_(),
            player.m_9236_().m_46470_()));
    }

    @SubscribeEvent
    public static void opening(ScreenEvent.Opening event) {
        if (event.getNewScreen() instanceof InBedChatScreen && holds()) {
            event.setCanceled(true);
        }
    }

    /** Before the ship's own hold of a sleeper (client/fleet/FleetClient), which lays the body along her bed. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void tick(TickEvent.PlayerTickEvent event) {
        Minecraft mc = Minecraft.m_91087_();
        if (event.phase != TickEvent.Phase.END || event.player != mc.f_91074_) {
            return;
        }
        LocalPlayer p = mc.f_91074_;
        boolean down = mc.f_91080_ == null && (mc.f_91066_.f_92090_.m_90857_() || mc.f_91066_.f_92089_.m_90857_());
        if (!rests(p)) {
            wasDown = true;
            return;
        }
        ((PlayerAccessor) (Object) p).hexpiece$setSleepCounter(0);
        // Minecraft turns a body after its look: it lies as it lay
        p.f_20883_ = p.f_20884_;
        p.f_20885_ = p.f_20883_;
        p.f_20886_ = p.f_20883_;
        if (down && !wasDown) {
            PieceNetwork.toServer(new C2SFleet(C2SFleet.RISE, -1, 0));
        }
        wasDown = down;
    }

    /** The view out of the bed: where they look, not where a sleeper's is laid. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void view(ViewportEvent.ComputeCameraAngles event) {
        Minecraft mc = Minecraft.m_91087_();
        LocalPlayer p = mc.f_91074_;
        if (p == null || mc.m_91288_() != p || mc.f_91066_.m_92176_() != CameraType.FIRST_PERSON || !rests(p)) {
            return;
        }
        float partial = (float) event.getPartialTick();
        event.setYaw(p.f_19859_ + (p.m_146908_() - p.f_19859_) * partial);
        event.setPitch(p.f_19860_ + (p.m_146909_() - p.f_19860_) * partial);
    }

    /** Seen from outside, the head rests on the pillow however far up or down they look. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void lay(RenderPlayerEvent.Pre event) {
        unlay();
        if (event.isCanceled() || !(event.getEntity() instanceof LocalPlayer p) || !rests(p)) {
            return;
        }
        laid = p;
        pitch = p.m_146909_();
        pitchBefore = p.f_19860_;
        p.m_146926_(0.0F);
        p.f_19860_ = 0.0F;
    }

    @SubscribeEvent
    public static void drawn(RenderPlayerEvent.Post event) {
        unlay();
    }

    @SubscribeEvent
    public static void frame(TickEvent.RenderTickEvent event) {
        unlay();
    }

    private static void unlay() {
        if (laid != null) {
            laid.m_146926_(pitch);
            laid.f_19860_ = pitchBefore;
            laid = null;
        }
    }
}

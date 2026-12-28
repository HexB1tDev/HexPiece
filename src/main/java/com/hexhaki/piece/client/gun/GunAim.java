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

import com.hexhaki.piece.gun.GunAimView;
import com.hexhaki.piece.gun.GunItem;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 4.2.1 (the owner: "Holding right click with a gun now focuses in first person and zooms a bit"): the gun's aim. While the use key
 * (right click) is held with a gun in the main hand, the view goes to first person (client/sword/SwordCamera asks {@link #tick} each
 * tick), the world's field of view closes by {@link #ZOOM} and the gun comes up into the aim ({@link #amount}: {@link GunHand} draws it,
 * gun/GunAimView). Let go, the gun comes down ({@link #OUT}) and the view goes back to where it was. In the first person the gun is in
 * view all the while, in a relaxed hold; a shot out of it brings the gun up by itself ({@link #up}) and lets it sink again.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class GunAim {
    /** How fast the gun comes up and goes down (of the way a tick: up in 4 ticks, down in 3). */
    static final float IN = 0.25F;
    static final float OUT = 1.0F / 3.0F;
    /** How much of the world's field of view the aim takes away ("zooms a bit"). */
    static final double ZOOM = 0.22;
    /** A shot from the relaxed hold: how long the gun stays up after it, and how slowly it sinks again (ticks; of the way a tick). */
    static final int STAY = 14;
    static final float SINK = 0.12F;
    private static float amount;
    private static float last;
    /** How far the gun is up for its shots alone, and for how many ticks yet. */
    private static float ready;
    private static float lastReady;
    private static int stay;
    /** Whether the first person is the aim's (it switched to it, and switches back when the gun is down). */
    private static boolean held;
    private static CameraType before;
    /** Was the use key down at the last tick's end (GunInput: a press repeated while held)? */
    private static boolean useWas;
    /** The fields of view of the last frame: the world's (zoomed) and the hand's (GunHand maps its points onto the world's). */
    private static double worldFov = 70.0;
    private static double handFov = 70.0;

    private GunAim() {
    }

    /** Does {@code player} want the aim: no screen open, a gun in the main hand that the server has as theirs, right click held. */
    public static boolean wanted(Minecraft minecraft, LocalPlayer player) {
        return player != null && !AimFx.holds() && !com.hexhaki.piece.client.cosy.CarryFx.holds() && minecraft.f_91080_ == null && !player.m_5833_() && GunItem.of(player.m_21205_()) != null
            && GunClient.gun(player.m_19879_()) != null && minecraft.f_91066_.f_92095_.m_90857_();
    }

    /**
     * Each client tick (from SwordCamera.tick, before its own): the aim eased up while wanted (the view put in first person, what it
     * was remembered), down when not; back to the remembered view once the gun is down. True while the first person is the aim's.
     */
    public static boolean tick(Minecraft minecraft, LocalPlayer player) {
        last = amount;
        lastReady = ready;
        useWas = minecraft.f_91066_.f_92095_.m_90857_();
        if (player == null) {
            amount = 0.0F;
            last = 0.0F;
            ready = 0.0F;
            lastReady = 0.0F;
            stay = 0;
            held = false;
            return false;
        }
        boolean gun = GunItem.of(player.m_21205_()) != null && GunClient.gun(player.m_19879_()) != null;
        if (!gun) {
            ready = 0.0F;
            lastReady = 0.0F;
            stay = 0;
        } else if (com.hexhaki.piece.gun.GunAnims.firing(GunClient.anim(player.m_19879_()))) {
            // up by the time it fires
            ready = Math.min(1.0F, ready + 1.0F / Math.max(1, com.hexhaki.piece.gun.GunRules.of(GunClient.gun(player.m_19879_())).aim()));
            stay = STAY;
        } else if (stay > 0) {
            stay--;
        } else {
            ready = Math.max(0.0F, ready - SINK);
        }
        if (wanted(minecraft, player)) {
            if (!held) {
                before = minecraft.f_91066_.m_92176_();
                held = true;
            }
            if (minecraft.f_91066_.m_92176_() != CameraType.FIRST_PERSON) {
                minecraft.f_91066_.m_92157_(CameraType.FIRST_PERSON);
            }
            amount = Math.min(1.0F, amount + IN);
            return true;
        }
        // the gun gone from the hand: nothing to lower
        amount = gun ? Math.max(0.0F, amount - OUT) : 0.0F;
        if (!gun) {
            last = 0.0F;
        }
        if (held && amount <= 0.0F) {
            held = false;
            // back to the view it came from (with no gun left in the hand the first person stays: SwordCamera would put it back)
            if (gun && before != null && before != CameraType.FIRST_PERSON && minecraft.f_91066_.m_92176_() == CameraType.FIRST_PERSON) {
                minecraft.f_91066_.m_92157_(before);
            }
            before = null;
            return false;
        }
        return held;
    }

    /** How far the gun is up this frame (0 to 1, eased), 0 when the first person is not the aim's. */
    public static float amount(float partial) {
        if (!held) {
            return 0.0F;
        }
        float a = Math.max(0.0F, Math.min(1.0F, last + (amount - last) * partial));
        return a * a * (3.0F - 2.0F * a);
    }

    /** How far the gun is up as it is seen in the first person (0 the relaxed hold, 1 on the look): the aim's, or a shot's. */
    static float up(float partial) {
        float r = Math.max(0.0F, Math.min(1.0F, lastReady + (ready - lastReady) * partial));
        return Math.max(amount(partial), r * r * (3.0F - 2.0F * r));
    }

    /** Is a gun seen in one's own hand now (the first person, aimed or not)? */
    static boolean inView(Minecraft minecraft) {
        LocalPlayer player = minecraft.f_91074_;
        return player != null && minecraft.f_91066_.m_92176_() == CameraType.FIRST_PERSON && GunItem.of(player.m_21205_()) != null
            && GunClient.gun(player.m_19879_()) != null;
    }

    /** Is the view the aim's now (first person, put there by the aim)? */
    public static boolean aiming() {
        return held && Minecraft.m_91087_().f_91066_.m_92176_() == CameraType.FIRST_PERSON;
    }

    /** Was the use key down at the last tick's end? */
    static boolean useWasDown() {
        return useWas;
    }

    /** How much smaller the world's view is than the hand's (GunAimView.fovScale of the last frame's two). */
    static double fovScale() {
        return GunAimView.fovScale(worldFov, handFov);
    }

    /** The world's field of view closed by the aim (last, after every other change: Ito's sky road, a clash, ...). */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void aimFov(ViewportEvent.ComputeFov event) {
        double fov = event.getFOV();
        if (!event.usedConfiguredFov()) {
            if (fov > 1.0 && fov < 179.0) {
                handFov = fov;
            }
            return;
        }
        float a = amount((float) event.getPartialTick());
        if (a > 0.0F && aiming()) {
            // 4.9.4: each gun's own zoom (the Longarm's closer: a rifle's aim down the barrel)
            LocalPlayer player = Minecraft.m_91087_().f_91074_;
            double zoom = player == null ? ZOOM : com.hexhaki.piece.gun.GunRules.of(GunItem.of(player.m_21205_())).zoom();
            fov *= 1.0 - zoom * a;
            event.setFOV(fov);
        }
        if (fov > 1.0 && fov < 179.0) {
            worldFov = fov;
        }
    }

    @SubscribeEvent
    public static void aimLoggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        amount = 0.0F;
        last = 0.0F;
        held = false;
        before = null;
    }
}

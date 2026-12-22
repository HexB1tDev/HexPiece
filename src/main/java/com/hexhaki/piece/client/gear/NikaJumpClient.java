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
package com.hexhaki.piece.client.gear;

import com.hexhaki.client.devilfruit.GearClientState;
import com.hexhaki.client.devilfruit.RemoteGearStates;
import com.hexhaki.devilfruit.data.BajrangPhase;
import com.hexhaki.devilfruit.data.GearAbility;
import com.hexhaki.piece.gear.RubberJump;
import com.hexhaki.piece.network.C2SNikaJump;
import com.hexhaki.piece.network.PieceNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Gear 5's jump on one's own client, where the body is moved.
 * <ul>
 *   <li>Sky Bounce is gone: the original's Shift + Space (GearMovement.movementInput) asks {@link #usable} whether Sky Bounce may go, and
 *       it never may; Shift + Space is an ordinary jump.</li>
 *   <li>Every jump in Gear 5 goes {@link RubberJump#LIFT} faster up (about 4.9 blocks; not while transforming, in the Bajrang Gun,
 *       flying, riding or in water) and the server is told (C2SNikaJump: the clip, no fall damage).</li>
 *   <li>The ground ripples only where a fall of more than {@link RubberJump#FALL_MIN} blocks ends, at once on this screen
 *       (client/gear/RubberWorldDraw), as server/NikaJump has everyone else see it; never under the giant.</li>
 * </ul>
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class NikaJumpClient {
    /** In the air in Gear 5, the highest the feet have been (NaN on the ground). */
    private static double peak = Double.NaN;

    private NikaJumpClient() {
    }

    /** patch/PiecePatch, in GearMovement.movementInput: whether {@code ability} may go: Sky Bounce never (removed, 3.3.2). */
    public static boolean usable(GearAbility ability) {
        return ability != GearAbility.SKY_BOUNCE && GearClientState.usable(ability);
    }

    @SubscribeEvent
    public static void jumped(LivingEvent.LivingJumpEvent event) {
        LocalPlayer player = Minecraft.m_91087_().f_91074_;
        if (player == null || event.getEntity() != player || !may(player)) {
            return;
        }
        Vec3 v = player.m_20184_();
        player.m_20334_(v.f_82479_, RubberJump.lifted(v.f_82480_), v.f_82481_);
        PieceNetwork.toServer(new C2SNikaJump());
    }

    /**
     * Gear 5, and nothing holding the body: not transforming, not in the Bajrang Gun, not flying, riding or under water (5.6.6: com.hexhaki.piece.FruitSea). 3.4.9 (the owner:
     * the giant's "jumping animations and all should remain the same as the one we got"): the giant jumps as the normal body does.
     */
    static boolean may(LocalPlayer player) {
        if (!GearClientState.gearFive || GearClientState.transforming() || player.m_150110_().f_35935_ || player.m_20159_()
            || com.hexhaki.piece.FruitSea.under(player) || com.hexhaki.piece.client.bajrang.BajrangFx.riding() || BoltFx.riding()) {
            return false;
        }
        RemoteGearStates.State state = RemoteGearStates.get(player.m_19879_());
        return state == null || state.bajrang == null || state.bajrang == BajrangPhase.NONE;
    }

    /** 3.4.9: how many times the normal body this one is drawn (Giant's 4, growing and shrinking): its ripples are that big. */
    static double size(LocalPlayer player) {
        RemoteGearStates.State state = RemoteGearStates.get(player.m_19879_());
        return state == null ? 1.0 : Math.max(1.0, Math.min(6.0, state.scale(1.0F)));
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        LocalPlayer player = Minecraft.m_91087_().f_91074_;
        if (player == null) {
            peak = Double.NaN;
            return;
        }
        boolean ground = player.m_20096_();
        double y = player.m_20186_();
        if (!ground) {
            if (!GearClientState.gearFive || player.m_150110_().f_35935_ || player.m_20159_() || player.m_20069_()) {
                peak = Double.NaN;
            } else {
                peak = Double.isNaN(peak) ? y : Math.max(peak, y);
            }
        }
        if (ground && !Double.isNaN(peak)) {
            if (RubberJump.ripples(peak, y) && GearClientState.gearFive && !NikaKeys.giant()) {
                RubberWorldDraw.hop(player.m_20185_(), y, player.m_20189_(), true, size(player));
            }
            peak = Double.NaN;
        }
    }
}

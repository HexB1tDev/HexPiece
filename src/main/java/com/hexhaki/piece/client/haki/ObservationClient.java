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
package com.hexhaki.piece.client.haki;

import com.hexhaki.client.HakiClientState;
import com.hexhaki.client.HakiKeys;
import com.hexhaki.piece.network.C2SObservation;
import com.hexhaki.piece.network.PieceNetwork;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Visual Haki's key: each press turns it on or off (C2SObservation; server/ObservationServer decides, and says with S2CPerceive whether it
 * is on). The original's own action on that key (its old switch) still fires on the press and does nothing.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class ObservationClient {
    private static boolean down;
    private static boolean on;

    private ObservationClient() {
    }

    /** Whether the player's own Visual Haki is on, as the server last said (the ability panel, the Energy bar, the flames). */
    public static boolean on() {
        return on;
    }

    /** S2CPerceive's word on it. */
    static void told(boolean now) {
        on = now;
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        boolean pressed = minecraft.f_91074_ != null && minecraft.f_91080_ == null && HakiClientState.enabled && HakiKeys.OBSERVATION.m_90857_();
        if (pressed && !down) {
            PieceNetwork.toServer(new C2SObservation(!on));
        }
        down = pressed;
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        down = false;
        on = false;
        ObservationFlames.clear();
    }
}

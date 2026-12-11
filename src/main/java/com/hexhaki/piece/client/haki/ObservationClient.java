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
 * The owner's Observation rework ("J ... becomes a held key"): Observation is on while J is held, with no screen open and Haki on; the
 * server is told when it is pressed and let go (C2SObservation, server/ObservationServer). The original's own J action (a switch) still
 * fires on the press and does nothing now.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class ObservationClient {
    private static boolean held;

    private ObservationClient() {
    }

    /** Whether J is held now (the ability panel's "Observation: on"). */
    public static boolean held() {
        return held;
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        boolean down = minecraft.f_91074_ != null && minecraft.f_91080_ == null && HakiClientState.enabled && HakiKeys.OBSERVATION.m_90857_();
        if (down != held) {
            held = down;
            if (minecraft.f_91074_ != null) {
                PieceNetwork.toServer(new C2SObservation(down));
            }
            if (!down) {
                ObservationFlames.clear();
            }
        }
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        held = false;
        ObservationFlames.clear();
    }
}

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

import com.hexhaki.client.devilfruit.GearClientState;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 5.8.5 (the owner: "All transformations in the game now have a new rule, ALL FRUITS transformed force the player into third person,
 * and the camera adapts to it"): while one's own form is out (the dragon, client/dragon/DragonClient; Gear 5, GearClientState; the
 * phoenix, client/phoenix/PhoenixFx; the Itsumade, client/itsumade/ItsuFx) the view is third person, from behind: first person is
 * turned back to it every tick (F5 cannot take it there), and comes back when the form is gone if that is where it was. The camera
 * each form already takes in third person is its own (client/dragon/DragonCamera: pulled back to see the whole of it), and its aim
 * shown where the look really falls (client/FormAim). Not while knocked down: the owner's ragdoll is first person (client/BodyLock),
 * and the form's view comes back as they get up.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class FormView {
    /** The view to give back when the form is gone (first person, if a form took it from there), or null. */
    private static CameraType before;

    private FormView() {
    }

    /** Whether one's own form is out now. */
    public static boolean transformed() {
        return com.hexhaki.piece.client.dragon.DragonClient.selfOut() || com.hexhaki.piece.client.phoenix.PhoenixFx.selfOut()
            || com.hexhaki.piece.client.itsumade.ItsuFx.selfOut() || com.hexhaki.piece.client.bakotsu.BakoFx.selfOut()
            || com.hexhaki.piece.client.sandworm.WormFx.selfOut() || GearClientState.hasFruit && GearClientState.gearFive;
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        if (minecraft.f_91074_ == null) {
            before = null;
            return;
        }
        try {
            CameraType type = minecraft.f_91066_.m_92176_();
            if (transformed()) {
                if (BodyLock.stunned()) {
                    return;
                }
                if (type == CameraType.FIRST_PERSON) {
                    if (before == null) {
                        before = type;
                    }
                    minecraft.f_91066_.m_92157_(CameraType.THIRD_PERSON_BACK);
                }
            } else if (before != null) {
                if (type == CameraType.THIRD_PERSON_BACK) {
                    minecraft.f_91066_.m_92157_(before);
                }
                before = null;
            }
        } catch (RuntimeException failure) {
            before = null; // the camera stays as it is
        }
    }
}

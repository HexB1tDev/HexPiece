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
 * While one's own Zoan form is out (the dragon, client/dragon/DragonClient; the phoenix's half and full forms, client/phoenix/PhoenixFx;
 * the leopard's forms, client/lucci/LucciFx; the giraffe hybrid, client/ushi/UshiFx) the view is third person, from behind: first person
 * is turned back to it every tick (F5 cannot take it there), and comes back when the form is gone if that is where it was. Every form's
 * camera sits over its right shoulder, turned to look at where the form's look really falls (client/dragon/DragonCamera.shoulder and
 * aimView), its aim shown there (client/FormAim). The Hito Hito no Mi's Gear 5 is a human's body and keeps the first person. Not while
 * knocked down: the ragdoll is first person (client/BodyLock), and the form's view comes back as they get up.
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
            || com.hexhaki.piece.client.lucci.LucciFx.selfPhase() != com.hexhaki.piece.lucci.LucciForm.HUMAN
            || com.hexhaki.piece.client.allo.AlloFx.selfPhase() != com.hexhaki.piece.allo.AlloForm.HUMAN
            || com.hexhaki.piece.client.ushi.UshiFx.selfHybrid();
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

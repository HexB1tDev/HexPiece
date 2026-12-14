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
package com.hexhaki.piece.client.phoenix;

import com.hexhaki.piece.phoenix.PhoenixFlight;
import com.hexhaki.piece.phoenix.PhoenixForm;
import com.hexhaki.piece.server.PhoenixMoves;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 6.1.5: one's own phoenix flies as phoenix/PhoenixFlight says, as the bird and as the winged human (at PhoenixFlight.HALF of its
 * speeds). In the air with forward held it flaps along its heading (swinging quickly toward the look; the bird banks into the turn);
 * let go and it glides on its momentum, the sneak key braking; slow enough it hangs in the air and the game's own flight takes over
 * (jump and sneak rise and sink). When a move drives the body (the server pushes it: Hawk Rush, the Brand's dive, Fujiazami, the
 * cannon's recoil) its hands are off for a moment. On the ground nothing is changed.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class PhoenixWingsClient {
    static float forward;
    static boolean sneaking;
    static final double[] HEADING = {0.0, 0.0, 1.0};
    /** The speed in the bird's scale (blocks a tick); 0: hanging, the game's flight. */
    static double speed;
    static Vec3 given;
    static int handsOff;
    static final double PUSHED = 0.6;
    static final int HANDS_OFF = 12;

    private PhoenixWingsClient() {
    }

    @SubscribeEvent
    public static void input(MovementInputUpdateEvent event) {
        if (event.getEntity() == Minecraft.m_91087_().f_91074_) {
            forward = event.getInput().f_108567_;
            sneaking = event.getInput().f_108573_;
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        LocalPlayer self = Minecraft.m_91087_().f_91074_;
        double scale = self == null ? 0.0 : scale(self);
        if (scale <= 0.0) {
            speed = 0.0;
            given = null;
            return;
        }
        Vec3 was = self.m_20184_();
        // what the game's flight leaves of the motion it was given (the air keeps 0.91 of it across a tick, 0.6 of it upright)
        if (given != null && was.m_82554_(new Vec3(given.f_82479_ * 0.91, given.f_82480_ * 0.6, given.f_82481_ * 0.91)) > PUSHED) {
            handsOff = HANDS_OFF; // a move drives the body: its motion is the move's
        }
        given = null;
        if (handsOff > 0) {
            handsOff--;
            speed = 0.0;
            return;
        }
        Vec3 look = self.m_20154_();
        boolean flapping = forward > 0.1F;
        if (speed <= 0.0) {
            if (!flapping) {
                return; // hanging: the game's flight
            }
            HEADING[0] = look.f_82479_;
            HEADING[1] = look.f_82480_;
            HEADING[2] = look.f_82481_;
            speed = was.m_82553_() / scale;
        }
        PhoenixFlight.heading(HEADING, look.f_82479_, look.f_82480_, look.f_82481_);
        speed = PhoenixFlight.speed(speed, flapping, self.m_20142_(), sneaking && !flapping, -HEADING[1]);
        if (speed <= 0.0) {
            return; // slowed into a hover
        }
        double v = speed * scale;
        double lift = flapping && Math.abs(was.f_82480_) > Math.abs(HEADING[1] * v) + 0.05 ? was.f_82480_ * 0.5 : 0.0;
        self.m_20334_(HEADING[0] * v, HEADING[1] * v + lift, HEADING[2] * v);
        self.f_19789_ = 0.0F;
        given = self.m_20184_();
    }

    /** 1: one's own phoenix is out and flying; PhoenixFlight.HALF: one's own human flies on phoenix wings; 0: neither. */
    static double scale(LocalPlayer self) {
        if (!self.m_150110_().f_35935_ || self.m_20096_() || self.m_5833_()) {
            return 0.0;
        }
        PhoenixFx.Entry entry = PhoenixFx.ENTRIES.get(self.m_19879_());
        if (entry != null && entry.phase == PhoenixForm.PHOENIX) {
            return 1.0;
        }
        PhoenixMoveFx.Wings w = PhoenixMoveFx.WINGS.get(self.m_19879_());
        if (w != null && w.pose == PhoenixMoves.WINGS_FLIGHT && PhoenixFx.clock - w.start < w.ticks) {
            return PhoenixFlight.HALF;
        }
        return 0.0;
    }
}

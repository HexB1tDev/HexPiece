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
package com.hexhaki.piece.client.itsumade;

import com.hexhaki.piece.itsumade.ItsuFlight;
import com.hexhaki.piece.itsumade.ItsuForm;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 6.1.4: one's own Itsumade flies as itsumade/ItsuFlight says. While the form is out and in the air with forward held, its motion each
 * tick is its heading (swinging round toward the look) at its speed (cruising, surging with the sprint, gaining in a dive, spending
 * in a climb); let go of forward and it coasts to a hover, the game's own flight taking over again (jump and sneak still rise and
 * sink). On the ground, or while a move holds it, nothing is changed. The server takes the motion as it takes any flight.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class ItsuFlightClient {
    /** The forward input as the game last read it (0 none, 1 full). */
    static float forward;
    /** The heading (unit) and speed (blocks a tick) carried from tick to tick; speed 0: not flying it. */
    static final double[] HEADING = {0.0, 0.0, 1.0};
    static double speed;
    /** The motion it was last given, and until when it keeps its hands off (a move driving the body: the server pushed it). */
    static Vec3 given;
    static int handsOff;
    /** How far the motion may stray from what it was given (blocks a tick) before a push from the server is read in it. */
    static final double PUSHED = 0.6;
    static final int HANDS_OFF = 12;

    private ItsuFlightClient() {
    }

    @SubscribeEvent
    public static void input(MovementInputUpdateEvent event) {
        if (event.getEntity() == Minecraft.m_91087_().f_91074_) {
            forward = event.getInput().f_108567_;
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        LocalPlayer self = Minecraft.m_91087_().f_91074_;
        if (self == null || !flying(self)) {
            speed = 0.0;
            given = null;
            return;
        }
        Vec3 was = self.m_20184_();
        // what the game's flight leaves of the motion it was given (the air keeps 0.91 of it across a tick, 0.6 of it upright)
        if (given != null && was.m_82554_(new Vec3(given.f_82479_ * 0.91, given.f_82480_ * 0.6, given.f_82481_ * 0.91)) > PUSHED) {
            handsOff = HANDS_OFF; // a move threw or carries the body (Death's Plunge, a blow): its motion is the move's
        }
        given = null;
        if (handsOff > 0) {
            handsOff--;
            speed = 0.0;
            return;
        }
        Vec3 look = self.m_20154_();
        boolean driven = forward > 0.1F;
        if (speed <= 0.0) {
            // taking it up: the heading starts along the look, the speed from what it is doing now
            HEADING[0] = look.f_82479_;
            HEADING[1] = look.f_82480_;
            HEADING[2] = look.f_82481_;
            speed = self.m_20184_().m_82553_();
        }
        ItsuFlight.heading(HEADING, look.f_82479_, look.f_82480_, look.f_82481_);
        speed = ItsuFlight.speed(speed, driven, self.m_20142_(), -HEADING[1]);
        if (!driven) {
            if (speed < 0.05) {
                speed = 0.0;
            }
            return; // coasting: the game's own flight carries it, slowing to a hover
        }
        // the game's own rise and sink (jump, sneak) kept over the heading's climb
        double lift = Math.abs(was.f_82480_) > Math.abs(HEADING[1] * speed) + 0.05 ? was.f_82480_ * 0.5 : 0.0;
        self.m_20334_(HEADING[0] * speed, HEADING[1] * speed + lift, HEADING[2] * speed);
        self.f_19789_ = 0.0F;
        given = self.m_20184_();
    }

    /**
     * Whether one's own player is the Itsumade, out and flying (not changing, not on the ground), its jaws not gathering nor pouring a
     * beam (Calamity Sweep holds it where it hangs).
     */
    static boolean flying(LocalPlayer self) {
        ItsuFx.Entry entry = ItsuFx.ENTRIES.get(self.m_19879_());
        if (entry == null || entry.phase != ItsuForm.ITSU || !self.m_150110_().f_35935_ || self.m_20096_() || self.m_5833_()) {
            return false;
        }
        boolean pouring = entry.beamFrom >= 0 && ItsuFx.clock - entry.beamFrom < entry.beamLife;
        return entry.chargeFrom < 0 && !pouring;
    }
}

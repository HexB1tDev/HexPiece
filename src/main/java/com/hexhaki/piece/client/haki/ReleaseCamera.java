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

import com.hexhaki.piece.client.BodyLock;
import com.hexhaki.piece.client.dragon.DragonCamera;
import com.hexhaki.piece.client.fx.ClashCamera;
import com.hexhaki.piece.haki.ConquerorStorm;
import com.hexhaki.piece.haki.ReleaseRules;
import com.hexhaki.piece.haki.ReleaseView;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * One's own full Conqueror's release filmed (haki/ReleaseView has the picture): in the third person from ahead of them, back and up as it
 * goes off, for as long as the release holds them where they stand (server/ConquerorRelease.hold), then their own view and
 * camera again. The way it is filmed from is chosen once, by what stands about. Not filmed where everything is walled off, for somebody
 * knocked down, or with the camera setting of the clashes at 0 (client/fx/ClashCamera).
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class ReleaseCamera {
    /** The shake that is left of the front's blow, seen from so far out. */
    static final double STEADY = 0.35;
    private static Film film;
    private static CameraType saved;

    /** Where it went off (the feet), which way it is filmed from, how far it reaches, until when. */
    private record Film(Vec3 feet, double yaw, double turn, double radius, int ticks, long born) {
    }

    private ReleaseCamera() {
    }

    /** One's own release goes off at {@code feet}. */
    static void begin(Entity self, Vec3 feet, double radius, double power, long now) {
        film = null;
        if (power < ReleaseView.POWER || ClashCamera.intensity() <= 0.0 || BodyLock.stunned()) {
            return;
        }
        double yaw = self.m_146908_();
        Vec3 chest = feet.m_82520_(0.0, ReleaseView.CHEST, 0.0);
        double[] clear = new double[ReleaseView.turns()];
        for (int i = 0; i < clear.length; i++) {
            double[] s = ReleaseView.shot(ReleaseView.OPENS, radius, yaw, ReleaseView.turn(i));
            clear[i] = clear(self, chest, feet.m_82520_(s[0], s[1], s[2]));
        }
        int which = ReleaseView.choose(clear);
        if (which >= 0) {
            film = new Film(feet, yaw, ReleaseView.turn(which), radius, Math.max(ReleaseHold.left(), ConquerorStorm.holdTicks((float) power)), now);
        }
    }

    private static double clear(Entity self, Vec3 from, Vec3 to) {
        return DragonCamera.clip(self, from, to).m_82554_(from) / Math.max(1.0E-3, to.m_82554_(from));
    }

    /** Whether one's own view is the film's now. */
    public static boolean filming() {
        return film != null;
    }

    /** Where the camera is, where it looks (yaw, pitch) and the field of view: {x, y, z, yaw, pitch, fov}. */
    private static double[] view(Entity self, float partial) {
        Film f = film;
        double age = ReleaseFx.clock() + partial - f.born();
        double[] s = ReleaseView.shot(ReleaseRules.scene(age), f.radius(), f.yaw(), f.turn());
        // whoever let it out in the air falls: the picture goes with them once the blast is out
        double with = Math.max(0.0, Math.min(1.0, (age - 6.0) / 14.0));
        Vec3 feet = f.feet().m_82549_(self.m_20318_(partial).m_82546_(f.feet()).m_82490_(with));
        Vec3 chest = feet.m_82520_(0.0, ReleaseView.CHEST, 0.0);
        Vec3 wanted = feet.m_82520_(s[0], s[1], s[2]);
        Vec3 at = DragonCamera.clip(self, chest, wanted);
        double clear = at.m_82554_(chest) / Math.max(1.0E-3, wanted.m_82554_(chest));
        // nearer than wanted it looks at the body itself, or what it looks at would slide out of the picture
        double dx = feet.f_82479_ + s[3] * clear - at.f_82479_;
        double dy = feet.f_82480_ + ReleaseView.CHEST + (s[4] - ReleaseView.CHEST) * clear - at.f_82480_;
        double dz = feet.f_82481_ + s[5] * clear - at.f_82481_;
        return new double[] {at.f_82479_, at.f_82480_, at.f_82481_, Math.toDegrees(Math.atan2(-dx, dz)),
            Math.toDegrees(Math.atan2(-dy, Math.sqrt(dx * dx + dz * dz))), ReleaseView.fov(s[6], clear)};
    }

    /** client/dragon/DragonCamera: where one's own camera is while it is filmed, else null. */
    public static Vec3 position(Entity entity, float partial) {
        Minecraft minecraft = Minecraft.m_91087_();
        if (film == null || entity != minecraft.f_91074_ || minecraft.f_91066_.m_92176_() == CameraType.FIRST_PERSON) {
            return null;
        }
        double[] v = view(entity, partial);
        return new Vec3(v[0], v[1], v[2]);
    }

    /** The film's own look, over every other, with what is left of the shake. */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void angles(ViewportEvent.ComputeCameraAngles event) {
        Minecraft minecraft = Minecraft.m_91087_();
        if (film == null || minecraft.f_91074_ == null || minecraft.f_91066_.m_92176_() == CameraType.FIRST_PERSON) {
            return;
        }
        double[] v = view(minecraft.f_91074_, (float) event.getPartialTick());
        event.setYaw((float) v[3]);
        event.setPitch((float) v[4]);
        event.setRoll(0.0F);
        ReleaseFx.sway(event, STEADY);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void fov(ViewportEvent.ComputeFov event) {
        Minecraft minecraft = Minecraft.m_91087_();
        if (film == null || minecraft.f_91074_ == null || !event.usedConfiguredFov() || minecraft.f_91066_.m_92176_() == CameraType.FIRST_PERSON) {
            return;
        }
        event.setFOV(view(minecraft.f_91074_, (float) event.getPartialTick())[5]);
    }

    /** The third person while it is filmed; the camera chosen before back at the end. */
    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || film == null && saved == null) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        Entity self = minecraft.f_91074_;
        if (film != null && (self == null || !self.m_6084_() || BodyLock.stunned() || ReleaseFx.clock() - film.born() >= film.ticks())) {
            film = null;
        }
        cinema(minecraft);
    }

    static void cinema(Minecraft minecraft) {
        if (film != null) {
            if (saved == null) {
                saved = minecraft.f_91066_.m_92176_();
            }
            if (minecraft.f_91066_.m_92176_() != CameraType.THIRD_PERSON_BACK) {
                minecraft.f_91066_.m_92157_(CameraType.THIRD_PERSON_BACK);
            }
        } else if (saved != null) {
            minecraft.f_91066_.m_92157_(saved);
            saved = null;
        }
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        film = null;
        cinema(Minecraft.m_91087_());
    }
}

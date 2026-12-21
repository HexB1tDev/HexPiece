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

import com.hexhaki.client.devilfruit.RemoteGearStates;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * The third-person camera of a Gear 5 giant (Gigante, drawn 4 times the body: the original's GearBodyDeformer). It is the shoulder
 * camera every large form in HexPiece has (client/dragon/DragonCamera.shoulder): {@link #BACK} times the giant's size behind its own
 * eye (the eye the giant's blows are aimed from, FinalServerPatch.attackEye: four times as high), over its right shoulder, so the
 * giant's head never covers the crosshair; DragonCamera.aimView then turns the view onto where the giant aims ({@link #aim}: the first
 * block along the look from that eye), so the crosshair sits on what its blows strike. It grows and shrinks with the body
 * (RemoteGearStates' scale, interpolated) and stops short of any block between the eye and it. First person keeps the original's own
 * lift of the eye (GearBodyDeformer.eyeLift). Asked by DragonCamera.position (the original's CameraMixin's fixed place).
 */
public final class GiantCamera {
    /** Behind the giant's eye, in its sizes (the game's own third person is 4 blocks behind a body of size 1). */
    static final double BACK = 2.75;
    /** A body drawn at least this many times its size has the giant's camera. */
    static final float LEAST = 1.02F;
    /** The farthest the giant's aim is looked for, and the nearest it is taken to be, in its sizes (so the view never swings wildly). */
    static final double AIM_REACH = 96.0;
    static final double AIM_NEAREST = 1.5;

    private GiantCamera() {
    }

    /** The giant's size now (1: not a giant). */
    static float scale(Entity entity, float partial) {
        if (!(entity instanceof AbstractClientPlayer player)) {
            return 1.0F;
        }
        RemoteGearStates.State state = RemoteGearStates.get(player.m_19879_());
        return state == null ? 1.0F : Math.max(0.2F, Math.min(6.0F, state.scale(partial)));
    }

    /** Whether {@code entity} is a giant seen through this camera now (third person). */
    public static boolean active(Entity entity, float partial) {
        return Minecraft.m_91087_().f_91066_.m_92176_() != CameraType.FIRST_PERSON && scale(entity, partial) >= LEAST;
    }

    /** The giant's own eye: the body is drawn scaled up round its feet. */
    static Vec3 high(Entity entity, float partial, float scale) {
        Vec3 feet = entity.m_20318_(partial);
        Vec3 eye = entity.m_20299_(partial);
        return new Vec3(eye.f_82479_, feet.f_82480_ + (eye.f_82480_ - feet.f_82480_) * scale, eye.f_82481_);
    }

    /** The giant's camera place, or null (not a giant, first person: the game's own camera and the original's eye lift). */
    public static Vec3 position(Entity entity, float partial) {
        if (!active(entity, partial)) {
            return null;
        }
        float scale = scale(entity, partial);
        CameraType type = Minecraft.m_91087_().f_91066_.m_92176_();
        boolean front = type == CameraType.THIRD_PERSON_FRONT;
        Vec3 look = entity.m_20252_(partial);
        if (front) {
            look = look.m_82490_(-1.0);
        }
        Vec3 eye = entity.m_20299_(partial);
        Vec3 high = com.hexhaki.piece.client.dragon.DragonCamera.clip(entity, eye, high(entity, partial, scale));
        return com.hexhaki.piece.client.dragon.DragonCamera.shoulder(entity, high, look, BACK * scale, front);
    }

    /**
     * Where the giant aims: the first block along its look from its own eye, or {@link #AIM_REACH} blocks out; never nearer than
     * {@link #AIM_NEAREST} of its sizes.
     */
    public static Vec3 aim(Entity entity, float partial) {
        float scale = scale(entity, partial);
        Vec3 high = high(entity, partial, scale);
        Vec3 look = entity.m_20252_(partial);
        Vec3 far = high.m_82549_(look.m_82490_(AIM_REACH));
        HitResult hit = entity.m_9236_().m_45547_(new ClipContext(high, far, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, entity));
        double d = hit.m_6662_() == HitResult.Type.MISS ? AIM_REACH : hit.m_82450_().m_82554_(high);
        return high.m_82549_(look.m_82490_(Math.max(AIM_NEAREST * scale, d)));
    }
}

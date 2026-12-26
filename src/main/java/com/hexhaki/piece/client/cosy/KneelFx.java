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

package com.hexhaki.piece.client.cosy;

import com.hexhaki.piece.client.ClientMemory;
import com.hexhaki.piece.client.gun.GunRenderer;
import com.hexhaki.piece.client.npc.CosyLook;
import com.hexhaki.piece.client.sword.KatanaRenderer;
import com.hexhaki.piece.cosy.CosyScene;
import com.hexhaki.piece.cosy.CosyStand;
import com.hexhaki.piece.cosy.KneelScene;
import com.hexhaki.piece.npc.Acts;
import com.hexhaki.piece.npc.Build;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.SeaFighter;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;

/**
 * One of the sea's people down on the ground (cosy/KneelScene), drawn whole and with knees that bend where the game's own model has none:
 * their renderer asks for them here first. The first ticks of it stay with that renderer, which brings the body to its feet from whatever
 * it was doing; when it ends they get up here, and what they do next comes over them slowly ({@link #free}).
 */
public final class KneelFx {
    /** The ordinary body's before they go down (ticks). */
    public static final float LEAD = 5.0F;
    /** What comes after it has them over so many ticks. */
    private static final float AFTER = 6.0F;
    private static final float PX = 1.0F / 16.0F;
    private static final SceneInk INK = new SceneInk();
    private static final double[] C = new double[CosyScene.CHANNELS];
    private static final double[] LEGS = new double[CosyStand.LEGS];
    private static final double[] AXES = new double[9];

    /** One who is, or was a moment ago. */
    private static final class Down {
        Gesture what;
        int start;
        /** How far into it they were drawn last, and when (ticks). */
        double at;
        double seen;
        /** When it ended; -1: it has not. */
        double up = -1.0;
    }

    private static final Map<Integer, Down> ALL = ClientMemory.of(new HashMap<>());

    private KneelFx() {
    }

    /** {@code npc} drawn down on the ground; false when they are not, and their own renderer draws them. */
    public static boolean draws(LivingEntity npc, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        if (!(npc instanceof Acts body) || !(buffers instanceof MultiBufferSource.BufferSource source)) {
            return false;
        }
        Gesture gesture = body.gesture();
        Down down = ALL.get(npc.m_19879_());
        boolean on = KneelScene.is(gesture);
        if (!on && down == null) {
            return false;
        }
        double now = npc.m_9236_().m_46467_() + (double) partial;
        if (npc.m_5803_() || npc.m_20159_() || npc.m_20145_() || !npc.m_6084_() || CosyLook.skin(npc) == null
            || down != null && Math.abs(now - down.seen) > 20.0 && !on) {
            ALL.remove(npc.m_19879_());
            return false;
        }
        double weight = 1.0;
        if (on) {
            float shown = gesture.shown(Math.max(0.0F, (float) ((npc.m_9236_().m_46467_() - body.gestureStart()) & 0x3FFFFFFF) + partial));
            if (shown < LEAD && (down == null || down.up >= 0.0 || down.what == gesture)) {
                return false;
            }
            if (down == null || down.what != gesture || down.start != body.gestureStart()) {
                if (ALL.size() > 64) {
                    ALL.clear(); // (of people long out of sight)
                }
                down = new Down();
                ALL.put(npc.m_19879_(), down);
            }
            if (shown < 0.0F) {
                on = false;
            } else {
                down.what = gesture;
                down.start = body.gestureStart();
                down.at = shown - LEAD;
                down.up = -1.0;
            }
        }
        if (!on) {
            if (down.up < 0.0) {
                down.up = now;
            }
            double t = now - down.up;
            if (t >= KneelScene.OUT) {
                if (t > KneelScene.OUT + AFTER) {
                    ALL.remove(npc.m_19879_());
                }
                down.seen = now;
                return false;
            }
            weight = 1.0 - CosyScene.smooth(t / KneelScene.OUT);
        }
        down.seen = now;
        double yaw = npc.f_20884_ + Math.IEEEremainder(npc.f_20883_ - npc.f_20884_, 360.0) * partial;
        double way = Math.toRadians(yaw);
        AXES[0] = -Math.cos(way);
        AXES[2] = -Math.sin(way);
        AXES[3] = -Math.sin(way);
        AXES[5] = Math.cos(way);
        AXES[7] = 1.0;
        int seed = npc.m_20148_().hashCode();
        Build build = CosyLook.build(npc);
        KneelScene.at(down.what, CosyLook.woman(npc), down.at + (on ? 0.0 : now - down.up), weight, seed, build.easedWidth(0.0F), build.eased(0.0F), C, LEGS);
        INK.x = 0.0;
        INK.y = 0.0;
        INK.z = 0.0;
        INK.world = true;
        INK.axes = AXES;
        INK.matrix = pose.m_85850_().m_252922_();
        INK.normal = pose.m_85850_().m_252943_();
        INK.light = light;
        INK.overlay = LivingEntityRenderer.m_115338_(npc, 0.0F);
        try {
            DuoFx.partner(INK, npc, C, LEGS, seed, now % 100_000.0, source);
        } finally {
            INK.buffer = null;
            INK.axes = null;
        }
        if (npc instanceof SeaFighter fighter && fighter.swimwear() == 0) {
            arms(fighter, pose, source, light, yaw, weight);
        }
        return true;
    }

    /** How much of a gesture {@code npc} has now: all of it, but for the moment after they got up from the ground. */
    public static float free(LivingEntity npc, float partial) {
        Down down = ALL.get(npc.m_19879_());
        if (down == null || down.up < 0.0) {
            return 1.0F;
        }
        double t = npc.m_9236_().m_46467_() + (double) partial - down.up - KneelScene.OUT;
        return t < 0.0 || t > AFTER ? 1.0F : (float) CosyScene.smooth(t / AFTER);
    }

    /** A fighter's blade stays in its saya at the hip, the gun is laid on the ground at the right hand's side. */
    private static void arms(SeaFighter fighter, PoseStack pose, MultiBufferSource buffers, int light, double yaw, double weight) {
        if (fighter.katana() != null) {
            pose.m_85836_();
            pose.m_85837_(C[0] * AXES[0] + C[1] * AXES[3], C[2], C[0] * AXES[2] + C[1] * AXES[5]);
            pose.m_252781_(Axis.f_252436_.m_252977_((float) (180.0 - yaw)));
            pose.m_252781_(Axis.f_252529_.m_252977_((float) -C[CosyScene.PITCH]));
            pose.m_252781_(Axis.f_252403_.m_252977_((float) C[CosyScene.TILT]));
            float wide = (float) C[CosyScene.WIDE];
            pose.m_85841_(-wide, (float) -C[CosyScene.TALL], wide);
            pose.m_252880_(3.4F * PX, 14.0F * PX, -4.2F * PX);
            pose.m_252781_(Axis.f_252529_.m_252977_((float) (KneelScene.SAYA * weight)));
            pose.m_252781_(Axis.f_252403_.m_252977_(95.6825F));
            pose.m_252781_(Axis.f_252436_.m_252977_(22.4011F));
            pose.m_252781_(Axis.f_252529_.m_252977_(114.953F));
            KatanaRenderer.draw(pose, buffers, fighter.katana(), true, true, light, 0.0F);
            pose.m_85849_();
        }
        if (fighter.gun() != null) {
            pose.m_85836_();
            pose.m_252781_(Axis.f_252436_.m_252977_((float) (180.0 - yaw)));
            pose.m_252880_(0.52F, 0.045F, -0.10F);
            pose.m_252781_(Axis.f_252436_.m_252977_(14.0F));
            pose.m_252781_(Axis.f_252403_.m_252977_(90.0F));
            GunRenderer.draw(pose, buffers, fighter.gun(), light);
            pose.m_85849_();
        }
    }
}

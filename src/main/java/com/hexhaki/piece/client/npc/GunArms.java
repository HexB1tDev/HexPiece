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
package com.hexhaki.piece.client.npc;

import com.hexhaki.piece.aim.Holding;
import com.hexhaki.piece.aim.Lesson;
import com.hexhaki.piece.aim.Stances;
import com.hexhaki.piece.client.ClientMemory;
import com.hexhaki.piece.client.gun.AimFx;
import com.hexhaki.piece.client.gun.GunLayer;
import com.hexhaki.piece.client.gun.GunRenderer;
import com.hexhaki.piece.gun.Gun;
import com.hexhaki.piece.npc.Civilian;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.phys.Vec3;

/**
 * A townsperson with a gun of their own (npc/Civilian.gun, server/AimServer), as aim/Stances has them stand: put away at the hip or on the back,
 * in the hand, up and aimed, kicking as it fires. At a lesson the barrel goes where the sight on the player's screen is (client/gun/AimFx).
 */
final class GunArms {
    private static final class Shown {
        /** How much of the arms is the gun's (0 to 1), and how much of each fault there is. */
        float hand;
        final float[] wrong = new float[Lesson.Fault.values().length];
        double at = -1.0;
    }

    private static final Map<Integer, Shown> SHOWN = ClientMemory.of(new HashMap<>());
    static final float PX = 1.0F / 16.0F;
    /** The flash lasts so long (ticks). */
    static final float FLASH = 2.0F;

    private GunArms() {
    }

    /** Whether {@code body}'s gun is to be seen at all. */
    static boolean seen(Civilian body) {
        return body.gun() != null && body.swimwear() == 0 && !body.m_5803_() && !body.m_20145_();
    }

    /** Whether it has turned its face away with its eyes shut. */
    static boolean shut(Civilian body) {
        Shown shown = seen(body) && Holding.raised(body.held()) ? SHOWN.get(body.m_19879_()) : null;
        return shown != null && shown.wrong[Lesson.Fault.HEAD.ordinal()] > 0.4F;
    }

    private static Shown shown(Civilian body, float partial) {
        Shown shown = SHOWN.get(body.m_19879_());
        if (shown == null) {
            if (SHOWN.size() > 128) {
                SHOWN.clear(); // (of worlds long left)
            }
            SHOWN.put(body.m_19879_(), shown = new Shown());
        }
        double now = body.m_9236_().m_46467_() + (double) partial;
        float past = shown.at < 0.0 || now < shown.at || now - shown.at > 20.0 ? 20.0F : (float) (now - shown.at);
        shown.at = now;
        float to = body.held() == Holding.AWAY ? 0.0F : 1.0F;
        shown.hand += Math.max(-past / 6.0F, Math.min(past / 4.0F, to - shown.hand));
        int faults = body.stance();
        for (int i = 0; i < shown.wrong.length; i++) {
            shown.wrong[i] += Math.max(-past / 9.0F, Math.min(past / 9.0F, (faults >> i & 1) - shown.wrong[i]));
        }
        return shown;
    }

    private static float eased(float v) {
        return v * v * (3.0F - 2.0F * v);
    }

    private static float[] wrong(Shown shown) {
        float[] out = shown.wrong.clone();
        for (int i = 0; i < out.length; i++) {
            out[i] = eased(out[i]);
        }
        return out;
    }

    private static float kick(Civilian body, float partial) {
        int at = body.shotAt();
        if (at < 0) {
            return 0.0F;
        }
        int since = (int) (body.m_9236_().m_46467_() - at) & 0x3FFFFFFF;
        return since > 40 ? 0.0F : Stances.kick(since + partial);
    }

    /** Where it aims, off the way its body faces (degrees, right and down). */
    private static float[] aim(Civilian body, float partial) {
        float yaw = body.f_20884_ + (float) Math.IEEEremainder(body.f_20883_ - body.f_20884_, 360.0) * partial;
        Vec3 at = AimFx.aimed(body.m_19879_(), partial);
        float to;
        float down;
        if (at != null) {
            Vec3 way = at.m_82546_(body.m_20299_(partial));
            to = (float) Math.toDegrees(Math.atan2(-way.f_82479_, way.f_82481_));
            down = (float) -Math.toDegrees(Math.atan2(way.f_82480_, Math.sqrt(way.f_82479_ * way.f_82479_ + way.f_82481_ * way.f_82481_)));
        } else {
            to = body.f_20886_ + (float) Math.IEEEremainder(body.f_20885_ - body.f_20886_, 360.0) * partial;
            down = body.f_19860_ + (body.m_146909_() - body.f_19860_) * partial;
        }
        float off = (float) Math.IEEEremainder(to - yaw, 360.0);
        return new float[] {Math.max(-60.0F, Math.min(60.0F, off)), Math.max(-70.0F, Math.min(70.0F, down))};
    }

    /** How it stands with it now; null: as anybody does. */
    static float[][] pose(Civilian body, float partial) {
        if (body.gun() == null) {
            return null;
        }
        Shown shown = shown(body, partial);
        if (!seen(body) || shown.hand < 0.01F) {
            return null;
        }
        long now = body.m_9236_().m_46467_();
        float[] aim = aim(body, partial);
        float walks = Math.min(1.0F, body.f_267362_.m_267711_(partial) * 3.0F);
        float[][] p = Stances.pose(body.gun().twoHanded(), Holding.up(body.held(), now, partial), aim[0], aim[1], wrong(shown), kick(body, partial),
            AimFx.lungs(body.m_19879_(), now + (double) partial), 1.0F - walks);
        float hand = eased(shown.hand);
        for (float[] part : p) {
            part[7] *= hand;
        }
        return p;
    }

    /** The gun itself. */
    static final class Layer extends RenderLayer<Civilian, PlayerModel<Civilian>> {
        Layer(RenderLayerParent<Civilian, PlayerModel<Civilian>> parent) {
            super(parent);
        }

        @Override
        public void m_6494_(PoseStack pose, MultiBufferSource buffers, int light, Civilian body, float limbSwing, float limbSwingAmount, float partial, float age,
                            float netHeadYaw, float headPitch) {
            if (!seen(body) || body.gesture().together()) {
                return;
            }
            pose.m_85836_();
            try {
                Gun gun = body.gun();
                Shown shown = SHOWN.get(body.m_19879_());
                PlayerModel<Civilian> model = this.m_117386_();
                float[] trigger = gun.trigger();
                boolean two = gun.twoHanded();
                if (shown == null || body.held() == Holding.AWAY && shown.hand < 0.5F || body.gesture() != com.hexhaki.piece.npc.Gesture.NONE) {
                    model.f_102810_.m_104299_(pose);
                    float[] at = Stances.carried(two);
                    pose.m_252880_(at[0] * PX, at[1] * PX, at[2] * PX);
                    pose.m_252781_(Axis.f_252403_.m_252977_(at[4]));
                    pose.m_252781_(Axis.f_252529_.m_252977_(at[3]));
                    pose.m_252781_(Axis.f_252403_.m_252977_(at[5]));
                    pose.m_252880_(-trigger[0] * Gun.SCALE, -trigger[1] * Gun.SCALE, -trigger[2] * Gun.SCALE);
                    GunRenderer.draw(pose, buffers, gun, light);
                    return;
                }
                float kick = kick(body, partial);
                float[] aim = aim(body, partial);
                float[] way = Stances.barrel(two, Holding.up(body.held(), body.m_9236_().m_46467_(), partial), aim[0], aim[1], wrong(shown), kick);
                model.f_102811_.m_104299_(pose);
                pose.m_252880_(-0.5F * PX, 8.5F * PX, 0.0F);
                // back to the body's axes (the arm's turn undone: its Rz Ry Rx in reverse), then the barrel's way, the top up
                pose.m_252781_(Axis.f_252529_.m_252977_((float) Math.toDegrees(-model.f_102811_.f_104203_)));
                pose.m_252781_(Axis.f_252436_.m_252977_((float) Math.toDegrees(-model.f_102811_.f_104204_)));
                pose.m_252781_(Axis.f_252403_.m_252977_((float) Math.toDegrees(-model.f_102811_.f_104205_)));
                pose.m_252781_(Axis.f_252436_.m_252977_(way[0]));
                pose.m_252781_(Axis.f_252529_.m_252977_(way[1]));
                pose.m_252781_(Axis.f_252403_.m_252977_(180.0F));
                pose.m_252880_(-trigger[0] * Gun.SCALE, -trigger[1] * Gun.SCALE, -trigger[2] * Gun.SCALE);
                GunRenderer.draw(pose, buffers, gun, light);
                int fired = body.shotAt();
                float since = fired < 0 ? 99.0F : ((int) (body.m_9236_().m_46467_() - fired) & 0x3FFFFFFF) + partial;
                if (since < FLASH) {
                    GunLayer.flash(pose, buffers, since / FLASH, gun.muzzle(), two ? 1.4F : 1.0F);
                }
            } catch (RuntimeException failure) {
                com.hexhaki.piece.Guard.failed(failure, "GunArms.drawing");
                // a broken layer never stops the townsperson from being drawn
            } finally {
                pose.m_85849_();
            }
        }
    }
}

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

import com.hexhaki.piece.aim.Stances;
import com.hexhaki.piece.client.ClientMemory;
import com.hexhaki.piece.client.gun.GunLayer;
import com.hexhaki.piece.client.gun.GunRenderer;
import com.hexhaki.piece.gun.Gun;
import com.hexhaki.piece.npc.MarineGuns;
import com.hexhaki.piece.npc.SeaFighter;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;

/**
 * A Marine's gun in its hands (npc/SeaFighter.gun), held as aim/Stances has anybody hold one who was taught: a pistol low in the right hand, a
 * long gun across the chest in both; raised on the look ({@link SeaFighter#aimedAt}), kicking as it fires and held a moment after the shot
 * before it comes down again. Each way of holding it eases into the next.
 */
final class SeaGuns {
    static final class Hold {
        /** How far up the gun is, and how much of a long gun's carry is in both hands (0 to 1). */
        float up;
        float across;
        private float age = -1.0F;
        private int was = -1;
        /** When its shot was seen let go (its own age, ticks). */
        private float shot = NEVER;

        float raised() {
            return this.up * this.up * (3.0F - 2.0F * this.up);
        }

        float carried() {
            return this.across * this.across * (3.0F - 2.0F * this.across);
        }

        float since() {
            return this.age - this.shot;
        }

        float kick() {
            return this.since() > 40.0F ? 0.0F : Stances.kick(this.since());
        }
    }

    private static final float NEVER = -1000.0F;
    /** The gun stays up so long after the shot (ticks); it comes up, goes down and changes hands in so many. */
    private static final float AFTER = 7.0F;
    private static final float UP = 5.0F;
    private static final float DOWN = 7.0F;
    private static final float FLASH = 2.0F;
    private static final float PX = 1.0F / 16.0F;
    private static final float RAD = (float) (Math.PI / 180.0);
    /** One-handed, the arm hangs so far forward (degrees), and swings half as far as the walk would have it. */
    private static final float HANGS = 18.0F;
    private static final float[] UPRIGHT = Stances.upright();
    private static final Map<Integer, Hold> HOLDS = ClientMemory.of(new HashMap<>());

    private SeaGuns() {
    }

    static boolean seen(SeaFighter fighter) {
        return fighter.gun() != null && fighter.swimwear() == 0 && !fighter.m_5803_();
    }

    /** {@code fighter}'s gun at {@code age} (its own, ticks): {@code free} when nothing but its walk has its arms. */
    static Hold hold(SeaFighter fighter, float age, boolean free) {
        Hold hold = HOLDS.get(fighter.m_19879_());
        if (hold == null) {
            if (HOLDS.size() > 256) {
                HOLDS.clear(); // (of worlds long left)
            }
            HOLDS.put(fighter.m_19879_(), hold = new Hold());
        }
        if (age < hold.age) {
            hold.shot = NEVER;
        }
        float past = age < hold.age || age - hold.age > 20.0F || hold.age < 0.0F ? 20.0F : age - hold.age;
        hold.age = age;
        int at = fighter.aimedAt();
        if (at < 0 && hold.was >= 0 && (hold.was & MarineGuns.GUARD) == 0
            && (((int) (fighter.m_9236_().m_46467_() & 0x3FFFFFFF) - hold.was) & 0x3FFFFFFF) >= MarineGuns.AIM - 1) {
            hold.shot = age; // lowered after a full aim: the shot
        }
        hold.was = at;
        hold.up = to(hold.up, at >= 0 || hold.since() < AFTER ? 1.0F : 0.0F, past / UP, past / DOWN);
        hold.across = to(hold.across, fighter.gun().twoHanded() && free ? 1.0F : 0.0F, past / DOWN, past / DOWN);
        return hold;
    }

    private static float to(float now, float there, float up, float down) {
        return now + Math.max(-down, Math.min(up, there - now));
    }

    private static void part(ModelPart part, float[] there, float weight) {
        part.f_104203_ += (there[3] * RAD - part.f_104203_) * weight;
        part.f_104204_ += (there[4] * RAD - part.f_104204_) * weight;
        part.f_104205_ += (there[5] * RAD - part.f_104205_) * weight;
    }

    /** The arms and the head of {@code model} with the gun, over whatever they do. */
    static void arms(PlayerModel<SeaFighter> model, SeaFighter fighter, float netHeadYaw, float headPitch, float age, boolean free) {
        if (!seen(fighter)) {
            return;
        }
        Hold hold = hold(fighter, age, free);
        if (com.hexhaki.piece.client.fx.Tumbles.out(fighter.m_19879_(), 0.0F)) {
            return; // down: the gun lies as its hand does
        }
        boolean two = fighter.gun().twoHanded();
        float up = hold.raised();
        float[][] p = Stances.pose(two, up, netHeadYaw, headPitch, UPRIGHT, hold.kick(), 0.0F, 0.0F);
        model.f_102811_.f_104203_ = model.f_102811_.f_104203_ * 0.5F - HANGS * RAD;
        model.f_102811_.f_104204_ = 0.0F;
        part(model.f_102811_, p[2], two ? Math.max(hold.carried(), up) : Math.min(1.0F, 3.0F * up));
        part(model.f_102812_, p[3], two ? Math.max(hold.carried(), up) : up);
        // the cheek at the stock, the eyes along the barrel
        model.f_102808_.f_104203_ += p[1][3] * RAD * up;
        model.f_102808_.f_104205_ += p[1][5] * RAD * up;
        model.f_102809_.m_104315_(model.f_102808_);
        model.f_103375_.m_104315_(model.f_102811_);
        model.f_103374_.m_104315_(model.f_102812_);
    }

    /** The gun itself, and its flash. */
    static final class Layer extends RenderLayer<SeaFighter, PlayerModel<SeaFighter>> {
        Layer(RenderLayerParent<SeaFighter, PlayerModel<SeaFighter>> parent) {
            super(parent);
        }

        @Override
        public void m_6494_(PoseStack pose, MultiBufferSource buffers, int light, SeaFighter fighter, float limbSwing, float limbSwingAmount,
                            float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            Hold hold = HOLDS.get(fighter.m_19879_());
            if (hold == null || !seen(fighter) || fighter.m_20145_() || com.hexhaki.piece.client.haki.ClashPortrait.hiding()) {
                return;
            }
            pose.m_85836_();
            try {
                Gun gun = fighter.gun();
                boolean two = gun.twoHanded();
                ModelPart arm = this.m_117386_().f_102811_;
                float up = hold.raised();
                float[] way = Stances.barrel(two, up, netHeadYaw, headPitch, UPRIGHT, hold.kick());
                float one = 1.0F - (two ? Math.max(hold.carried(), up) : Math.min(1.0F, 3.0F * up));
                float low = Stances.LOW + HANGS + arm.f_104203_ / RAD; // in one hand the barrel goes with the arm
                arm.m_104299_(pose);
                pose.m_252880_(-0.5F * PX, 8.5F * PX, 0.0F); // (the slim arm's fist)
                // back to the body's axes (the arm's turn undone: its Rz Ry Rx in reverse), then the barrel's way, the top up
                pose.m_252781_(Axis.f_252529_.m_252977_(-arm.f_104203_ / RAD));
                pose.m_252781_(Axis.f_252436_.m_252977_(-arm.f_104204_ / RAD));
                pose.m_252781_(Axis.f_252403_.m_252977_(-arm.f_104205_ / RAD));
                pose.m_252781_(Axis.f_252436_.m_252977_(way[0] * (1.0F - one)));
                pose.m_252781_(Axis.f_252529_.m_252977_(way[1] + (low - way[1]) * one));
                pose.m_252781_(Axis.f_252403_.m_252977_(180.0F));
                float[] trigger = gun.trigger();
                pose.m_252880_(-trigger[0] * Gun.SCALE, -trigger[1] * Gun.SCALE, -trigger[2] * Gun.SCALE);
                GunRenderer.draw(pose, buffers, gun, light);
                float since = hold.since();
                if (since >= 0.0F && since < FLASH) {
                    GunLayer.flash(pose, buffers, since / FLASH, gun.muzzle(), two ? 1.4F : 1.0F);
                }
            } catch (RuntimeException failure) {
                com.hexhaki.piece.Guard.failed(failure, "SeaGuns.drawing");
                // a broken layer never stops the fighter from being drawn
            } finally {
                pose.m_85849_();
            }
        }
    }
}

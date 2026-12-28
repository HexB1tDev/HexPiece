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
package com.hexhaki.piece.client.gun;

import com.hexhaki.piece.client.sword.HolsterHand;
import com.hexhaki.piece.client.sword.SwordFx;
import com.hexhaki.piece.gun.Gun;
import com.hexhaki.piece.gun.GunAimView;
import com.hexhaki.piece.gun.GunAnims;
import com.hexhaki.piece.gun.GunItem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.InteractionHand;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * 4.2.1: the gun aimed in first person ({@link GunAim}), as gun/GunAimView places it (tools/aim_preview.py renders the same frames):
 * the owner's flintlock out at arm's length in the right hand, its barrel to just under the crosshair, rising into the aim and going
 * down again, kicking on the shot (the muzzle's flash and smoke), and the reload seen as the third person's: the barrel tipped up,
 * the left hand bringing the lead ball up to the muzzle and pressing it in. The arms are the game's own (HolsterHand.arm: the skin,
 * Armament's coat). The muzzle's place in the world is kept for the ball's first ticks ({@link GunBullets}): one's own shot leaves the
 * muzzle one sees.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class GunHand {
    /** The ball's size in the left fingertips (blocks a model px), as GunLayer's. */
    static final float BALL_IN_HAND = 0.7F / 16.0F;
    /** Where the first-person muzzle was drawn last (the world), and when (the game's tick); null: not drawn. */
    private static double[] muzzle;
    private static long muzzleAt;
    private static int failures;
    private static long restUntil;

    private GunHand() {
    }

    @SubscribeEvent
    public static void gunHand(RenderHandEvent event) {
        Minecraft minecraft = Minecraft.m_91087_();
        LocalPlayer player = minecraft.f_91074_;
        if (event.getHand() == InteractionHand.OFF_HAND) {
            // 4.9.4: a long gun aimed takes both hands: the off hand's item is not drawn over its left hand
            Gun held = player == null ? null : GunItem.of(player.m_21205_());
            if (held != null && held.twoHanded() && GunAim.aiming() && GunAim.amount(event.getPartialTick()) > 0.0F) {
                event.setCanceled(true);
            }
            return;
        }
        if (event.getHand() != InteractionHand.MAIN_HAND || failures >= 3 && System.nanoTime() < restUntil) {
            return;
        }
        Gun gun = GunItem.of(event.getItemStack());
        float partial = event.getPartialTick();
        float aim = GunAim.amount(partial);
        if (player == null || gun == null || aim <= 0.0F || !GunAim.aiming()) {
            return; // not aiming: the game's own hand (GunItemRenderer)
        }
        event.setCanceled(true);
        if (ScopeFx.through(partial)) {
            return; // the eye is at the glass: neither the rifle nor the hands are seen
        }
        try {
            int id = player.m_19879_();
            int anim = GunClient.anim(id);
            float ticks = GunClient.ticks(player, partial);
            boolean slim = "slim".equals(player.m_108564_());
            GunAimView.View view = GunAimView.view(gun, aim, anim, ticks, slim, event.getEquipProgress(), player.f_19797_ + partial);
            float[] muzzle3 = gun.muzzle();
            PoseStack pose = event.getPoseStack();
            MultiBufferSource buffers = event.getMultiBufferSource();
            int light = event.getPackedLight();
            // the gun, the ball going into its muzzle, the shot's flash and smoke
            pose.m_85836_();
            HolsterHand.apply(pose, view.gun());
            GunRenderer.draw(pose, buffers, gun, light);
            if (view.ballIn() >= 0.0F) {
                pose.m_85836_();
                pose.m_85841_(Gun.SCALE, Gun.SCALE, Gun.SCALE);
                pose.m_252880_(muzzle3[0], muzzle3[1], muzzle3[2] + 1.3F * view.ballIn());
                GunRenderer.ball(pose, buffers, light, 1.0F, false);
                pose.m_85849_();
            }
            Matrix4f frame = pose.m_85850_().m_252922_();
            double[] at = world(frame, muzzle3[0] * Gun.SCALE, muzzle3[1] * Gun.SCALE, muzzle3[2] * Gun.SCALE);
            muzzle = at;
            muzzleAt = player.m_9236_().m_46467_();
            int shot = gun.spec().aim();
            if (GunAnims.firing(anim) && ticks >= shot && ticks < shot + 2.0F) {
                GunLayer.flash(pose, buffers, (ticks - shot) / 2.0F, muzzle3, gun.twoHanded() ? 1.4F : 1.0F);
                if (GunLayer.firstSmoke(player, gun)) {
                    double[] ahead = world(frame, muzzle3[0] * Gun.SCALE, muzzle3[1] * Gun.SCALE, (muzzle3[2] - 8.0F) * Gun.SCALE);
                    GunBullets.muzzleSmoke(at, new double[] {ahead[0] - at[0], ahead[1] - at[1], ahead[2] - at[2]});
                }
            }
            pose.m_85849_();
            // the arms: the right on the grip; in the reload the left with the ball (when the off hand is free to show it)
            EntityRenderer<?> renderer = minecraft.m_91290_().m_114382_(player);
            if (renderer instanceof PlayerRenderer playerRenderer) {
                pose.m_85836_();
                HolsterHand.apply(pose, view.right());
                HolsterHand.arm(playerRenderer, pose, buffers, light, player, true);
                pose.m_85849_();
                if (view.left() != null && (gun.twoHanded() || player.m_21206_().m_41619_())) {
                    pose.m_85836_();
                    HolsterHand.apply(pose, view.left());
                    HolsterHand.arm(playerRenderer, pose, buffers, light, player, false);
                    pose.m_85849_();
                    if (view.ball() != null) {
                        pose.m_85836_();
                        HolsterHand.apply(pose, view.ball());
                        GunRenderer.ball(pose, buffers, light, BALL_IN_HAND, false);
                        pose.m_85849_();
                    }
                }
            }
            failures = 0;
        } catch (RuntimeException | LinkageError failure) {
            com.hexhaki.piece.Guard.failed(failure, "GunHand.gunHand");
            failures++;
            restUntil = System.nanoTime() + 10_000_000_000L; // a frame lost, never a strobe between this and the game's hand
        }
    }

    /**
     * A point of the hand's frame where the world shows it: the hand is drawn at its own field of view and the world at the aim's
     * narrower one, so the hand's view-space point (x, y, z) is the world's (x k, y k, z) in the camera's space (GunAimView.fovScale).
     */
    static double[] world(Matrix4f frame, float x, float y, float z) {
        Vector3f v = new Vector3f(x, y, z);
        frame.transformPosition(v);
        double k = GunAim.fovScale();
        return SwordFx.fromView(v.x * k, v.y * k, v.z);
    }

    /** The first-person muzzle's place in the world if it was drawn within the last tick or so, else null. */
    static double[] muzzle(long now) {
        return muzzle != null && now - muzzleAt <= 2 ? muzzle : null;
    }
}

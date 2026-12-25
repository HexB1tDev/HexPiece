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
package com.hexhaki.piece.client.sword;

import com.hexhaki.piece.sword.Katana;
import com.hexhaki.piece.sword.SwordAnims;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 3.8.5 (the owner: "Swords in first person are being weilded in a very strange way and unrealistic, I dont Like any of it, from now on,
 * when grabbing a blade as a swords man you'll go into third person, forcefully, the camera adjusts to better aid your swings and aim"):
 * while one's own blade is out of its saya the view is third person (first person is switched away from at once, and again if picked
 * while it is out), and goes back to first person when the blade is sheathed if that is where it was. The third-person camera glides
 * to {@link #SHOULDER} over the right shoulder, {@link #UP} higher and {@link #BACK} behind (the game's own is 4 straight back): the
 * blade's arc and what the crosshair is on both in view, never the back of the head over the target. Its place goes through the
 * original's camera hook (client/dragon/DragonCamera.position), stopped short of any block. 3.8.8: a gun in the hand too (the owner's
 * category Gun: aimed from over the shoulder, the crosshair where the ball goes: client/gun/GunInput). 4.2.1: but while a gun is
 * aimed (right click held: client/gun/GunAim) the view is first person. 4.8.9 (the owner: "its kinda hard to aim with swords and
 * maces, can we adapt the camera to the M2 moves?"): over the shoulder the crosshair sits a block to the right of the line an M2 runs
 * along (straight ahead of the body), so while one's M2 is held or under way ({@link SwordAnims#aims}: the iai, a charge, the release,
 * the dash) the camera glides to the middle, {@link #AIM_UP} over the eye and {@link #AIM_BACK} behind: the move's line runs straight
 * up the middle of the view to the crosshair, what it will reach seen over the head; it glides back to the shoulder after. Third
 * person for it even with the blade still in its saya (the iai's stance), back to first person after if that is where it was. 5.3.7
 * (the owner: "the camera should also adapt to make you aim better with it, because I can't see shit every time I charge that"): the
 * Soru fruit's Maser Cannon takes the same aim while it charges and fires (client/soru/MaserFx.aiming), its beam straight up the middle
 * of the view to the crosshair, the view locked on that line once it fires (client/dragon/AimLock).
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class SwordCamera {
    static final double SHOULDER = 0.85;
    static final double UP = 0.3;
    static final double BACK = 3.1;
    /** How fast the camera glides to the shoulder and back (of the way a tick). */
    static final float GLIDE = 0.2F;
    /** 4.8.9: the M2's aim: in the middle, this far over the eye and this far behind (blocks). */
    static final double AIM_UP = 1.4;
    static final double AIM_BACK = 3.8;
    static final float AIM_GLIDE = 0.25F;
    static boolean fromFirstPerson;
    static float out;
    static float lastOut;
    static float aimed;
    static float lastAimed;

    private SwordCamera() {
    }

    /** Is one's own blade out of its saya now (3.8.8: or a gun in the hand)? */
    static boolean drawn(LocalPlayer player) {
        int id = player.m_19879_();
        if (com.hexhaki.piece.client.gun.GunClient.gun(id) != null) {
            return true;
        }
        Katana katana = SwordClient.katana(id);
        return katana != null && SwordAnims.drawn(SwordClient.anim(id), SwordClient.ticks(player, 0.0F), katana);
    }

    /** 4.8.9: how far into the M2's aim the camera is ({@code partial} into the tick): 0 at the shoulder, 1 behind and over the head. */
    public static float sight(float partial) {
        return lastAimed + (aimed - lastAimed) * partial;
    }

    /** 4.8.9: is one's own M2 held or under way with a sword or a mace now ({@link SwordAnims#aims})? */
    static boolean aiming(LocalPlayer player) {
        int id = player.m_19879_();
        return SwordClient.katana(id) != null && SwordAnims.aims(SwordClient.anim(id));
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        LocalPlayer player = minecraft.f_91074_;
        lastOut = out;
        lastAimed = aimed;
        if (player == null) {
            out = 0.0F;
            aimed = 0.0F;
            fromFirstPerson = false;
            return;
        }
        boolean drawn;
        boolean aiming;
        try {
            aiming = aiming(player) || com.hexhaki.piece.client.soru.MaserFx.aiming(player.m_19879_());
            drawn = drawn(player) || aiming;
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "SwordCamera.tick");
            aiming = false;
            drawn = false;
        }
        // 4.2.1: right click held with a gun: the aim's first person (client/gun/GunAim), until the gun is down again
        boolean aim;
        try {
            aim = com.hexhaki.piece.client.gun.GunAim.tick(minecraft, player);
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "SwordCamera.tick");
            aim = false;
        }
        if (aim) {
            // the shoulder's glide is kept as it is: back in third person the camera is where it was
        } else if (drawn && minecraft.f_91066_.m_92176_() == CameraType.FIRST_PERSON) {
            minecraft.f_91066_.m_92157_(CameraType.THIRD_PERSON_BACK);
            fromFirstPerson = true;
        } else if (!drawn && fromFirstPerson) {
            if (minecraft.f_91066_.m_92176_() == CameraType.THIRD_PERSON_BACK) {
                minecraft.f_91066_.m_92157_(CameraType.FIRST_PERSON);
            }
            fromFirstPerson = false;
        }
        out = drawn ? Math.min(1.0F, out + GLIDE) : Math.max(0.0F, out - GLIDE);
        aimed = aiming ? Math.min(1.0F, aimed + AIM_GLIDE) : Math.max(0.0F, aimed - AIM_GLIDE);
    }

    /** The camera's place for {@code entity} (one's own player, third person from behind, the blade out), or null: the game's own. */
    public static Vec3 position(Entity entity, float partial) {
        Minecraft minecraft = Minecraft.m_91087_();
        if (entity != minecraft.f_91074_ || minecraft.f_91066_.m_92176_() != CameraType.THIRD_PERSON_BACK) {
            return null;
        }
        float o = lastOut + (out - lastOut) * partial;
        float a = lastAimed + (aimed - lastAimed) * partial;
        if (o <= 0.0F && a <= 0.0F) {
            return null;
        }
        double e = o * o * (3.0 - 2.0 * o);
        double f = a * a * (3.0 - 2.0 * a);
        Vec3 eye = entity.m_20299_(partial);
        Vec3 look = entity.m_20252_(partial);
        double rl = Math.hypot(look.f_82479_, look.f_82481_);
        Vec3 right = rl < 1.0E-6 ? new Vec3(1.0, 0.0, 0.0) : new Vec3(-look.f_82481_ / rl, 0.0, look.f_82479_ / rl);
        // 4.8.9: the M2's aim (f) takes the shoulder's place: to the middle, higher, further back
        double side = SHOULDER * e * (1.0 - f);
        double up = UP * e + (AIM_UP - UP * e) * f;
        Vec3 shoulder = com.hexhaki.piece.client.dragon.DragonCamera.clip(entity, eye,
            eye.m_82549_(right.m_82490_(side)).m_82520_(0.0, up, 0.0));
        double back = 4.0 + (BACK - 4.0) * e;
        back += (AIM_BACK - back) * f;
        return com.hexhaki.piece.client.dragon.DragonCamera.clip(entity, shoulder, shoulder.m_82546_(look.m_82490_(back)));
    }
}

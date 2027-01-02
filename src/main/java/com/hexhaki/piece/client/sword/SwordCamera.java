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
 * The third person's view from behind while one's own blade is out of its saya, a gun is in the hand, or the Soru fruit's homies work. Maser Cannon and
 * Napoleon's blade alone take the view there by themselves (the first person is switched away from at once, and again if picked meanwhile) and give it
 * back after if that is where the view was. The camera goes through the original's hook (client/dragon/DragonCamera.position), stopped short of any block, and glides between:
 * <ul>
 *   <li>a blade or a gun: {@link #SHOULDER} over the right shoulder, {@link #UP} higher and {@link #BACK} behind (the game's own is 4
 *       straight back), the blade's arc and the crosshair both in view; a gun aimed (client/gun/GunAim) is seen in the first person;</li>
 *   <li>an M2 held or under way ({@link SwordAnims#aims}): the middle, {@link #AIM_UP} over the eye and {@link #AIM_BACK} behind, so the
 *       move's line runs straight up the middle of the view to the crosshair;</li>
 *   <li>the homies: whatever frame their move asks for (style/SoulView, client/SoulCamera), the view turned to meet the player's own look
 *       ({@link #turn}).</li>
 * </ul>
 * Knocked down, the view is the ragdoll's first person (client/BodyLock).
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
    /** The Soru fruit's own view (client/SoulCamera): how far into it the camera is, and its frame (right, up, back), gliding to the move's. */
    static float soul;
    static float lastSoul;
    static final double[] FRAME = new double[3];
    static final double[] LAST = new double[3];
    /** How far the camera placed this frame turns onto the look's own line (degrees, right and down), until the view's angles are asked for. */
    private static double turnRight;
    private static double turnDown;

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

    /** Whether one's own view is the Soru fruit's now. */
    public static boolean soul() {
        return soul > 0.5F;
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
        lastSoul = soul;
        System.arraycopy(FRAME, 0, LAST, 0, 3);
        if (player == null) {
            soul = 0.0F;
            out = 0.0F;
            aimed = 0.0F;
            fromFirstPerson = false;
            return;
        }
        boolean drawn;
        boolean aiming;
        boolean mine; // the Soru fruit's own wish alone, no blade's
        boolean behind; // Maser Cannon and Napoleon's blade are always seen from behind: every other blade, every gun and every other move has a first person of its own
        com.hexhaki.piece.style.SoulView.Frame frame;
        try {
            boolean beam = com.hexhaki.piece.client.soru.MaserFx.aiming(player.m_19879_());
            aiming = aiming(player) || beam;
            frame = com.hexhaki.piece.client.SoulCamera.frame(player);
            drawn = drawn(player) || aiming;
            boolean soru = com.hexhaki.piece.client.SoulCamera.wanted(player);
            behind = beam || soru;
            mine = soru && (!drawn || com.hexhaki.piece.client.SoulCamera.blade(player));
            drawn |= mine;
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "SwordCamera.tick");
            aiming = false;
            drawn = false;
            mine = false;
            behind = false;
            frame = null;
        }
        if (minecraft.f_91066_.m_92176_() == CameraType.FIRST_PERSON) {
            soul = 0.0F; // out of one's own eyes the camera glides back from the game's own place
            lastSoul = 0.0F;
        }
        if (frame != null) {
            double glide = soul <= 0.0F ? 1.0 : com.hexhaki.piece.style.SoulView.GLIDE; // from the start of the view it is the move's frame the camera glides out to
            FRAME[0] += (frame.side() - FRAME[0]) * glide;
            FRAME[1] += (frame.up() - FRAME[1]) * glide;
            FRAME[2] += (frame.back() - FRAME[2]) * glide;
            if (glide >= 1.0) {
                System.arraycopy(FRAME, 0, LAST, 0, 3);
            }
        }
        soul = frame != null ? Math.min(1.0F, soul + GLIDE) : Math.max(0.0F, soul - GLIDE);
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
        } else if (com.hexhaki.piece.client.BodyLock.fallen() || mine && com.hexhaki.piece.client.BodyLock.elsewhere()) {
            // knocked down the view is the ragdoll's own first person, and a scene films itself: the view chosen before is theirs to give back
        } else if (behind && minecraft.f_91066_.m_92176_() == CameraType.FIRST_PERSON) {
            minecraft.f_91066_.m_92157_(CameraType.THIRD_PERSON_BACK);
            fromFirstPerson = true;
        } else if (!behind && fromFirstPerson) {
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
        float s = lastSoul + (soul - lastSoul) * partial;
        if (o <= 0.0F && a <= 0.0F && s <= 0.0F) {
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
        double back = 4.0 + (BACK - 4.0) * e;
        back += (AIM_BACK - back) * f;
        double w = s * s * (3.0 - 2.0 * s);
        if (w > 0.0) {
            // the homies out: their frame takes the place of the blade's and of its aim's
            double[] frame = new double[3];
            for (int k = 0; k < 3; k++) {
                frame[k] = LAST[k] + (FRAME[k] - LAST[k]) * partial;
            }
            side += (frame[0] - side) * w;
            up += (frame[1] - up) * w;
            back += (frame[2] - back) * w;
        }
        turnRight = 0.0;
        turnDown = 0.0;
        double[] over = {0.0, 1.0, 0.0};
        if (w > 0.0) {
            com.hexhaki.piece.style.SoulView.over(look.f_82479_, look.f_82480_, look.f_82481_, entity.m_146908_(), over);
        }
        Vec3 shoulder = com.hexhaki.piece.client.dragon.DragonCamera.clip(entity, eye, eye.m_82549_(right.m_82490_(side))
            .m_82520_(over[0] * up * w, up * (1.0 + (over[1] - 1.0) * w), over[2] * up * w));
        Vec3 at = com.hexhaki.piece.client.dragon.DragonCamera.clip(entity, shoulder, shoulder.m_82546_(look.m_82490_(back)));
        if (w > 0.0) {
            // turned from where it truly stands (a wall or a ceiling may keep it nearer) to meet the look
            Vec3 off = at.m_82546_(eye);
            com.hexhaki.piece.style.SoulView.turn(look.f_82479_, look.f_82480_, look.f_82481_, entity.m_146908_(), off.f_82479_, off.f_82480_,
                off.f_82481_, over);
            turnRight = over[0] * w;
            turnDown = over[1] * w;
        }
        return at;
    }

    /** The camera over and beside the look's own line turned to meet it {@code SoulView.FOCUS} blocks off (before any scene's own angles). */
    @SubscribeEvent(priority = net.minecraftforge.eventbus.api.EventPriority.HIGHEST)
    public static void turn(net.minecraftforge.client.event.ViewportEvent.ComputeCameraAngles event) {
        double right = turnRight;
        double down = turnDown;
        turnRight = 0.0;
        turnDown = 0.0;
        if (right != 0.0 || down != 0.0) {
            event.setYaw((float) (event.getYaw() + right));
            event.setPitch((float) Math.max(-89.9, Math.min(89.9, event.getPitch() + down)));
        }
    }
}

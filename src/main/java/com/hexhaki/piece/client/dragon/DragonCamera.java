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
package com.hexhaki.piece.client.dragon;

import com.hexhaki.client.cinematic.CinematicController;
import com.hexhaki.piece.dragon.DragonForm;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * 2.7.0: the third-person camera of a player in dragon form. The original's camera hook (its CameraMixin, at the end of Camera.setup)
 * asks {@code CinematicController.kingsGripCameraPosition} for a fixed place; PiecePatch sends that call here, which hands back the
 * original's own place when it has one (King's Grip) and otherwise, while the dragon is out and the view is third person, a place
 * {@link #BACK} blocks behind the look and {@link #UP} over the eye, so the whole dragon is seen ahead of the camera (the vanilla 4
 * blocks would be inside its coils). It glides out as the dragon forms and in as it goes, follows the view smoothly (the player's own
 * eye and look, interpolated), and stops short of any block between the eye and it. First person is the game's own.
 */
@net.minecraftforge.fml.common.Mod.EventBusSubscriber(modid = "hexhaki", value = net.minecraftforge.api.distmarker.Dist.CLIENT)
public final class DragonCamera {
    static final double BACK = 26.0;
    static final double UP = 11.0;
    /** While the dragon breathes fire or charges its blast: closer, lower and over its right shoulder, the head and the target in view. */
    static final double AIM_BACK = 15.0;
    static final double AIM_UP = 5.0;
    static final double AIM_SIDE = 6.0;
    /** How far along the dragon's look its aim is found (blocks), and the nearest it is taken to be. */
    static final double AIM_REACH = 96.0;
    static final double AIM_NEAREST = 14.0;
    /** Kept off a wall it would go into (blocks). */
    static final double MARGIN = 0.4;

    private DragonCamera() {
    }

    public static Vec3 position(Entity entity, float partial) {
        Vec3 original = CinematicController.kingsGripCameraPosition(entity, partial);
        if (original != null || entity == null) {
            return original;
        }
        try {
            Vec3 kiss = com.hexhaki.piece.client.npc.KissFx.camera(entity, partial);
            if (kiss != null) {
                return kiss;
            }
            // in bed with their spouse: their own eyes there (client/cosy/CosyFx)
            Vec3 bed = com.hexhaki.piece.client.cosy.CosyFx.camera(entity, partial);
            if (bed != null) {
                return bed;
            }
            // a slow dance (client/cosy/DanceFx)
            Vec3 dance = com.hexhaki.piece.client.cosy.DanceFx.camera(entity, partial);
            if (dance != null) {
                return dance;
            }
            // something for two at a ship's decoration (client/cosy/DuoFx)
            Vec3 duo = com.hexhaki.piece.client.cosy.DuoFx.camera(entity, partial);
            if (duo != null) {
                return duo;
            }
            // a staring contest: their own eyes in it (client/cosy/StareFx)
            Vec3 stare = com.hexhaki.piece.client.cosy.StareFx.camera(entity, partial);
            if (stare != null) {
                return stare;
            }
            // a death in the family (client/haki/RageFx)
            Vec3 grief = com.hexhaki.piece.client.haki.RageFx.camera(entity, partial);
            if (grief != null) {
                return grief;
            }
            // the Nika fruit's awakening: the fallen body's own eyes, then the view from outside (client/gear/NikaWakeFx)
            Vec3 waking = com.hexhaki.piece.client.gear.NikaWakeFx.camera(entity, partial);
            if (waking != null) {
                return waking;
            }
            // one's own full Conqueror's release, filmed (client/haki/ReleaseCamera)
            Vec3 release = com.hexhaki.piece.client.haki.ReleaseCamera.position(entity, partial);
            if (release != null) {
                return release;
            }
            if (!DragonClient.ENTRIES.isEmpty()) {
                Vec3 dragon = dragon(entity, partial);
                if (dragon != null) {
                    return dragon;
                }
            }
            // 3.6.9: the phoenix seen whole (client/phoenix/PhoenixFx)
            Vec3 phoenix = com.hexhaki.piece.client.phoenix.PhoenixFx.camera(entity, partial);
            if (phoenix != null) {
                return phoenix;
            }
            // 6.2.8: the leopard's forms seen whole (client/lucci/LucciFx)
            Vec3 leopard = com.hexhaki.piece.client.lucci.LucciFx.camera(entity, partial);
            if (leopard != null) {
                return leopard;
            }
            // 6.6.7: the allosaurus's forms seen whole, Extinction Event filmed (client/allo/AlloFx)
            Vec3 allosaurus = com.hexhaki.piece.client.allo.AlloFx.camera(entity, partial);
            if (allosaurus != null) {
                return allosaurus;
            }
            // 6.2.7: the giraffe hybrid seen whole (client/ushi/UshiFx)
            Vec3 giraffe = com.hexhaki.piece.client.ushi.UshiFx.camera(entity, partial);
            if (giraffe != null) {
                return giraffe;
            }
            // 3.6.7: Buzz Cut Mochi's camera rising with the lift (client/mochi/MochiFx)
            Vec3 mochi = com.hexhaki.piece.client.mochi.MochiFx.camera(entity, partial);
            if (mochi != null) {
                return mochi;
            }
            // the Bajrang Gun's cutscene (client/bajrang/BajrangFx)
            Vec3 bajrang = com.hexhaki.piece.client.bajrang.BajrangFx.camera(entity, partial);
            if (bajrang != null) {
                return bajrang;
            }
            // the storm's lightning in Gear 5's hands (client/gear/BoltFx)
            Vec3 bolt = com.hexhaki.piece.client.gear.BoltFx.camera(entity, partial);
            if (bolt != null) {
                return bolt;
            }
            // Galaxy Impact's cutscene (client/ironfist/GalaxyFx, through IronFx)
            Vec3 iron = com.hexhaki.piece.client.ironfist.IronFx.camera(entity, partial);
            if (iron != null) {
                return iron;
            }
            // 3.8.5: a swordsman's blade out: over the right shoulder (client/sword/SwordCamera)
            Vec3 sword = com.hexhaki.piece.client.sword.SwordCamera.position(entity, partial);
            if (sword != null) {
                return sword;
            }
            // 3.4.9: Gear 5's giant has a camera its size (client/gear/GiantCamera)
            return com.hexhaki.piece.client.gear.GiantCamera.position(entity, partial);
        } catch (RuntimeException e) {
            com.hexhaki.piece.Guard.failed(e, "DragonCamera.position");
            return null; // the game's own camera
        }
    }

    static Vec3 dragon(Entity entity, float partial) {
        Minecraft minecraft = Minecraft.m_91087_();
        CameraType type = minecraft.f_91066_.m_92176_();
        if (type == CameraType.FIRST_PERSON || DragonClient.entry(entity) == null) {
            return null;
        }
        float out = DragonForm.smooth(DragonClient.presence(entity.m_19879_(), partial));
        if (out <= 0.0F) {
            return null;
        }
        Vec3 eye = entity.m_20299_(partial);
        Vec3 look = entity.m_20252_(partial);
        if (type == CameraType.THIRD_PERSON_FRONT) {
            look = look.m_82490_(-1.0);
        }
        // always over its right shoulder, the place its breath and charge are aimed from (the shoulder camera of every Zoan form)
        double back = 4.0 + (AIM_BACK - 4.0) * out;
        double up = AIM_UP * out;
        double side = type == CameraType.THIRD_PERSON_FRONT ? 0.0 : AIM_SIDE * out;
        return over(entity, eye, look, back, up, side);
    }

    /** Every Zoan form's own camera over its right shoulder: this share of how far behind it is, to the side, and this share up. */
    public static final double SHOULDER = 0.36;
    public static final double SHOULDER_UP = 0.18;

    /**
     * A Zoan form's camera ({@code back} blocks behind {@code eye} along {@code look}) over its right shoulder ({@link #SHOULDER} of that
     * to the right, level, and {@link #SHOULDER_UP} of it up; straight back for the front view), kept off every wall.
     */
    public static Vec3 shoulder(Entity entity, Vec3 eye, Vec3 look, double back, boolean front) {
        return over(entity, eye, look, back, front ? 0.0 : back * SHOULDER_UP, front ? 0.0 : back * SHOULDER);
    }

    static Vec3 over(Entity entity, Vec3 eye, Vec3 look, double back, double up, double side) {
        double fx = look.f_82479_;
        double fz = look.f_82481_;
        double fl = Math.max(1.0E-6, Math.sqrt(fx * fx + fz * fz));
        Vec3 right = new Vec3(-fz / fl, 0.0, fx / fl);
        Vec3 raised = clip(entity, eye, eye.m_82520_(right.f_82479_ * side, up, right.f_82481_ * side));
        return clip(entity, raised, raised.m_82520_(-look.f_82479_ * back, -look.f_82480_ * back, -look.f_82481_ * back));
    }

    /**
     * Where the dragon aims: the first block along its own look from its eye (its breath and its blast go there), or {@link #AIM_REACH}
     * blocks out; never nearer than {@link #AIM_NEAREST}.
     */
    static Vec3 aim(Entity entity, float partial) {
        return aim(entity, partial, AIM_NEAREST);
    }

    /** Where a form aims: the first block along its own look from its eye, or {@link #AIM_REACH} blocks out; never nearer than {@code nearest}. */
    static Vec3 aim(Entity entity, float partial, double nearest) {
        Vec3 eye = entity.m_20299_(partial);
        Vec3 look = entity.m_20252_(partial);
        Vec3 far = eye.m_82549_(look.m_82490_(AIM_REACH));
        HitResult hit = entity.m_9236_().m_45547_(new ClipContext(eye, far, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, entity));
        double d = hit.m_6662_() == HitResult.Type.MISS ? AIM_REACH : hit.m_82450_().m_82554_(eye);
        return eye.m_82549_(look.m_82490_(Math.max(nearest, d)));
    }

    /** How near a smaller form's aim may come (blocks): close enough for a blow, far enough that the camera never swings round wildly. */
    static final double FORM_NEAREST = 5.0;

    /**
     * Every Zoan form's camera turned to look at where the form aims: over its right shoulder and behind, a camera along the look's own
     * line would leave the crosshair off what the form hits; turned to the aim, the crosshair is on it. Never while a cutscene films the
     * form (it frames its own shot).
     */
    @net.minecraftforge.eventbus.api.SubscribeEvent(priority = net.minecraftforge.eventbus.api.EventPriority.LOWEST)
    public static void aimView(net.minecraftforge.client.event.ViewportEvent.ComputeCameraAngles event) {
        Minecraft minecraft = Minecraft.m_91087_();
        Entity self = minecraft.f_91074_;
        if (self == null || minecraft.f_91066_.m_92176_() != CameraType.THIRD_PERSON_BACK) {
            return;
        }
        float partial = (float) event.getPartialTick();
        boolean form = com.hexhaki.piece.client.FormView.transformed();
        // Gear 5's giant: its shoulder camera turned onto where its blows go (client/gear/GiantCamera)
        boolean giant = !form && CinematicController.kingsGripCameraPosition(self, partial) == null
            && com.hexhaki.piece.client.gear.GiantCamera.active(self, partial);
        if (!form && !giant) {
            return;
        }
        if (com.hexhaki.piece.client.phoenix.PhoenixFx.filming(self, partial) || com.hexhaki.piece.client.lucci.AwakenedFx.filming(self)
            || com.hexhaki.piece.client.allo.AlloFx.filming(self) || com.hexhaki.piece.client.bajrang.BajrangFx.filming()
            || com.hexhaki.piece.client.haki.RageFx.holds() || com.hexhaki.piece.client.gear.NikaWakeFx.filming()
            || com.hexhaki.piece.client.gear.BoltFx.filming() || com.hexhaki.piece.client.haki.ReleaseCamera.filming()) {
            return;
        }
        boolean dragon = !DragonClient.ENTRIES.isEmpty() && DragonClient.entry(self) != null;
        Vec3 cam = event.getCamera().m_90583_();
        Vec3 to = (giant ? com.hexhaki.piece.client.gear.GiantCamera.aim(self, partial) : aim(self, partial, dragon ? AIM_NEAREST : FORM_NEAREST))
            .m_82546_(cam);
        double flat = Math.sqrt(to.f_82479_ * to.f_82479_ + to.f_82481_ * to.f_82481_);
        if (flat < 1.0E-4) {
            return;
        }
        event.setYaw((float) Math.toDegrees(Math.atan2(-to.f_82479_, to.f_82481_)));
        event.setPitch((float) Math.max(-89.0, Math.min(89.0, -Math.toDegrees(Math.atan2(to.f_82480_, flat)))));
    }

    /** {@code to}, or short of the first block between {@code from} and it. */
    /**
     * A cutscene's camera at {@code cam}, looking at {@code look}, kept out of the ground and every wall: the line back from what it looks
     * at is drawn from open air (a target driven into the ground or through a wall looks from the nearest air above it, never from inside
     * the rock, where no block would stop the camera), and a camera that would still stand in a block is lifted out of it.
     */
    public static Vec3 shot(Entity entity, Vec3 look, Vec3 cam) {
        return air(entity, clip(entity, air(entity, look), cam));
    }

    /** {@code p}, or the nearest open air above it (a quarter of a block at a time, up to ten blocks; past that, the entity's eyes). */
    static Vec3 air(Entity entity, Vec3 p) {
        net.minecraft.world.level.Level level = entity.m_9236_();
        for (int k = 0; k <= 40; k++) {
            Vec3 q = p.m_82520_(0.0, k * 0.25, 0.0);
            if (!solid(level, q) && !solid(level, q.m_82520_(0.0, 0.2, 0.0))) {
                return q;
            }
        }
        return entity.m_146892_();
    }

    static boolean solid(net.minecraft.world.level.Level level, Vec3 at) {
        net.minecraft.core.BlockPos pos = net.minecraft.core.BlockPos.m_274561_(at.f_82479_, at.f_82480_, at.f_82481_);
        net.minecraft.world.level.block.state.BlockState state = level.m_8055_(pos);
        return !state.m_60795_() && !state.m_60812_(level, pos).m_83281_();
    }

    public static Vec3 clip(Entity entity, Vec3 from, Vec3 to) {
        HitResult hit = entity.m_9236_().m_45547_(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, entity));
        if (hit.m_6662_() == HitResult.Type.MISS) {
            return to;
        }
        Vec3 at = hit.m_82450_();
        Vec3 way = to.m_82546_(from);
        double length = way.m_82553_();
        if (length < 1.0E-6) {
            return from;
        }
        double keep = Math.max(0.0, from.m_82554_(at) - MARGIN);
        return from.m_82549_(way.m_82490_(keep / length));
    }
}

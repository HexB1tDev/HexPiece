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

import com.hexhaki.piece.Faction;
import com.hexhaki.piece.client.ClientMemory;
import com.hexhaki.piece.npc.Build;
import com.hexhaki.piece.npc.Civilian;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.Kiss;
import com.hexhaki.piece.npc.SeaFighter;
import com.hexhaki.piece.npc.SeaTalk;
import com.hexhaki.piece.npc.Stance;
import com.hexhaki.piece.npc.Walk;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.LivingEntity;

/**
 * A grown-up drawn as who they are: their own size (npc/Build) and their own walk (npc/Walk), on the model a townsperson, a pirate and a
 * Marine share. The renderer's scale takes the size and the whole body's part of the walk ({@link #scale}), the model the limbs' ({@link
 * #limbs}); a body in a gesture, a move or a fight has its size and none of the walk.
 */
final class OwnBody {
    private OwnBody() {
    }

    record Own(UUID id, boolean woman, Build build, Walk walk) {
    }

    private static final Map<Integer, Own> KNOWN = ClientMemory.of(new HashMap<>());
    /** The render thread's one pose of a walk. */
    private static final float[] POSE = new float[Walk.CHANNELS];
    private static final float RAD = (float) (Math.PI / 180.0);
    /** A body comes to a scene for two at the size the scene is posed for over so many ticks, and goes back over as many. */
    private static final float EASE = 9.0F;

    static Own of(LivingEntity body) {
        boolean woman = body instanceof SeaFighter fighter ? fighter.female() : body instanceof Civilian civilian && civilian.female();
        Own own = KNOWN.get(body.m_19879_());
        if (own == null || own.woman != woman || !own.id.equals(body.m_20148_())) {
            SeaTalk.Speaker who = body instanceof SeaFighter fighter
                ? fighter.faction() == Faction.MARINE ? SeaTalk.Speaker.MARINE : SeaTalk.Speaker.PIRATE : SeaTalk.Speaker.CIVILIAN;
            int seed = body.m_20148_().hashCode();
            own = new Own(body.m_20148_(), woman, Build.of(body.m_20148_(), woman), Walk.of(SeaTalk.Temper.of(who, seed), seed, woman));
            if (KNOWN.size() > 512) {
                KNOWN.clear();
            }
            KNOWN.put(body.m_19879_(), own);
        }
        return own;
    }

    /** How they walk now: their own way, or in the ranks as everybody does there. */
    private static Walk gait(LivingEntity body, Own own) {
        return Ranks.marching(body) ? Walk.MARCH : own.walk;
    }

    /** How far (0..1) {@code gesture}, {@code age} ticks in, has a body in a scene for two. */
    static float two(Gesture gesture, float age) {
        if (gesture == Gesture.NONE || age > gesture.ticks + (gesture.stays() ? 40.0F : 0.0F)) {
            return 0.0F;
        }
        boolean scene = gesture == Gesture.PARTED;
        for (Kiss kiss : Kiss.values()) {
            scene |= kiss.gesture == gesture;
        }
        if (!scene) {
            return 0.0F;
        }
        float in = gesture == Gesture.PARTED || gesture.near() && gesture.follows() ? 1.0F : Math.min(1.0F, age / EASE);
        float t = gesture.stays() ? in : Math.min(in, Math.max(0.0F, Math.min(1.0F, (gesture.ticks - age) / EASE)));
        return t * t * (3.0F - 2.0F * t);
    }

    /** The body's size, and its walk's roll, lean and bob about its feet (y down here); {@code free}: nothing else has the body. */
    static void scale(LivingEntity body, PoseStack pose, float partial, Gesture gesture, int start, boolean free) {
        Own own = of(body);
        float two = two(gesture, ((int) (body.m_9236_().m_46467_() & 0x3FFFFFFF) - start & 0x3FFFFFFF) + partial);
        if (gesture != Gesture.HANDS && gesture != Gesture.LETGO && GestureFade.goesOn(body, gesture)) {
            two = 1.0F; // (hand in hand, from one scene to the next)
        }
        if (free && body.m_6084_()) {
            gait(body, own).pose(Ranks.swing(body, body.f_267362_.m_267590_(partial), body.f_19797_ + partial),
                Math.min(1.0F, body.f_267362_.m_267711_(partial)), POSE);
            if (POSE[Walk.WEIGHT] > 0.0F) {
                pose.m_252880_(0.0F, -POSE[Walk.BOB] / 16.0F, 0.0F);
                pose.m_252781_(Axis.f_252403_.m_252977_(POSE[Walk.ROLL]));
                pose.m_252781_(Axis.f_252529_.m_252977_(POSE[Walk.LEAN]));
            }
        }
        float wide = own.build.easedWidth(two);
        pose.m_85841_(wide, own.build.eased(two), wide);
    }

    /** The limbs as they walk, as they stand about and as they are built, after the game's own setup (and any gesture) is on {@code model}. */
    static void limbs(PlayerModel<?> model, LivingEntity body, float swing, float amount, float age, boolean free) {
        Own own = of(body);
        float sway = 0.0F;
        if (free) {
            gait(body, own).pose(swing, Math.min(1.0F, amount), POSE);
            if (POSE[Walk.WEIGHT] > 0.0F) {
                POSE[Walk.HAND] *= (own.id.hashCode() & 1) == 0 ? 1.0F : -1.0F; // whichever hand is theirs
                walk(model, POSE);
                sway = POSE[Walk.HIPS];
            }
            Stance.Now now = body instanceof Civilian && idle(model, body) ? Stance.at(own.id.hashCode(), own.woman, age) : null;
            float into = now == null ? 0.0F : now.weight() * (1.0F - Math.min(1.0F, amount / 0.12F));
            if (into > 0.001F) {
                sway += stand(model, now, into, age);
            }
        }
        place(model, own.build, sway);
    }

    /** Whether {@code body} has its hands and its feet to itself. */
    private static boolean idle(PlayerModel<?> model, LivingEntity body) {
        return body.m_6084_() && !body.m_5803_() && !body.m_20159_() && body.m_20096_() && !body.m_6047_() && model.f_102608_ <= 0.0F
            && body.m_21205_().m_41619_() && body.m_21206_().m_41619_();
    }

    /** The limbs and the head {@code into} (0 to 1) the stance {@code now}; how far it has the hips to a side. */
    static float stand(PlayerModel<?> model, Stance.Now now, float into, float age) {
        float side = now.mirrored() ? -1.0F : 1.0F;
        float hips = now.stance().hips * side * into;
        for (ModelPart arm : new ModelPart[] {model.f_102811_, model.f_102812_}) {
            float[] turn = now.stance().arm(arm == model.f_102811_, now.mirrored());
            if (turn != null) {
                float breath = (float) Math.sin(age * 0.07F) * 1.4F;
                arm.f_104203_ += ((turn[0] + breath) * RAD - arm.f_104203_) * into;
                arm.f_104204_ += (turn[1] * RAD - arm.f_104204_) * into;
                arm.f_104205_ += (turn[2] * RAD - arm.f_104205_) * into;
            }
        }
        // the leg without the weight, eased out before them
        boolean left = hips < 0.0F;
        ModelPart eased = left ? model.f_102814_ : model.f_102813_;
        float out = left ? -1.0F : 1.0F;
        eased.f_104203_ -= now.stance().ease * 2.4F * RAD * into;
        eased.f_104205_ += out * now.stance().ease * 1.1F * RAD * into;
        eased.f_104204_ += out * now.stance().ease * 3.0F * RAD * into;
        model.f_102813_.f_104205_ += now.stance().feet * RAD * into;
        model.f_102814_.f_104205_ -= now.stance().feet * RAD * into;
        model.f_102808_.f_104205_ += now.stance().tilt * side * RAD * into;
        model.f_102808_.f_104203_ += now.stance().down * RAD * into;
        return hips + (float) Math.sin(age * 0.045F) * 0.18F * into;
    }

    /**
     * The parts where this build has them, the outer layers with them; the hips {@code sway} pixels to a side: the torso leans there from the
     * shoulders and the legs go with its foot, their own feet staying where they are.
     */
    static void place(PlayerModel<?> model, Build build, float sway) {
        float brawn = build.brawn();
        float shoulders = build.shoulders() + brawn * 0.4F;
        float hips = build.hips();
        float lean = (float) Math.asin(sway / 12.0F);
        model.f_102810_.f_104205_ -= lean;
        model.f_102810_.f_233553_ = shoulders;
        model.f_102811_.f_104200_ *= shoulders;
        model.f_102812_.f_104200_ *= shoulders;
        if (!build.woman()) {
            // a man's own muscle: a deeper chest, thicker arms (hung a little further out for it, clear of his sides)
            model.f_102810_.f_233555_ = 1.0F + brawn * 0.6F;
            for (ModelPart arm : new ModelPart[] {model.f_102811_, model.f_102812_}) {
                arm.f_233553_ = 1.0F + brawn;
                arm.f_233555_ = 1.0F + brawn;
                arm.f_104200_ += (arm == model.f_102811_ ? -1.0F : 1.0F) * brawn * 0.8F;
            }
        }
        for (ModelPart leg : new ModelPart[] {model.f_102813_, model.f_102814_}) {
            leg.f_233553_ = hips;
            leg.f_104200_ = (leg == model.f_102813_ ? -1.0F : 1.0F) * (1.9F + 2.0F * (hips - 1.0F)) + sway;
            leg.f_104205_ += lean;
        }
        model.f_102809_.m_104315_(model.f_102808_);
        model.f_103378_.m_104315_(model.f_102810_);
        model.f_103375_.m_104315_(model.f_102811_);
        model.f_103374_.m_104315_(model.f_102812_);
        model.f_103377_.m_104315_(model.f_102813_);
        model.f_103376_.m_104315_(model.f_102814_);
    }

    /** {@code p} (npc/Walk) onto the parts; a hand with something of its own to do is the left one when {@link Walk#HAND} is less than 0. */
    private static void walk(PlayerModel<?> model, float[] p) {
        ModelPart torso = model.f_102810_;
        ModelPart right = model.f_102811_;
        ModelPart left = model.f_102812_;
        // the shoulders turn against the hips, the arms carried round with them as the game's own swing of the torso does
        float twist = p[Walk.TWIST] * RAD;
        torso.f_104204_ += twist;
        right.f_104202_ += (float) Math.sin(twist) * 5.0F;
        right.f_104200_ = -(float) Math.cos(torso.f_104204_) * 5.0F;
        left.f_104202_ -= (float) Math.sin(twist) * 5.0F;
        left.f_104200_ = (float) Math.cos(torso.f_104204_) * 5.0F;
        float set = p[Walk.ARM_SET];
        float gather = Math.min(1.0F, Math.abs(set) / 30.0F); // the hands brought together, before or behind
        for (ModelPart arm : new ModelPart[] {right, left}) {
            float side = arm == right ? 1.0F : -1.0F;
            arm.f_104203_ = arm.f_104203_ * p[Walk.ARMS] + set * RAD;
            arm.f_104205_ += side * p[Walk.ARM_OUT] * RAD;
            arm.f_104204_ += twist - side * (set < 0.0F ? 34.0F : 0.0F) * gather * RAD;
            arm.f_104205_ -= side * (set > 0.0F ? 24.0F : 0.0F) * gather * RAD;
            arm.f_104205_ -= side * p[Walk.ARM_IN] * Math.min(1.0F, Math.max(0.0F, -arm.f_104203_ / 0.42F)) * RAD; // ahead, and in across them
            float busy = Math.max(0.0F, side * p[Walk.HAND]);
            if (busy > 0.0F) {
                float[] turn = {p[Walk.HAND_TURN], side * p[Walk.HAND_TURN + 1], side * p[Walk.HAND_TURN + 2]};
                arm.f_104203_ += (turn[0] * RAD + arm.f_104203_ * 0.12F - arm.f_104203_) * busy;
                arm.f_104204_ += (turn[1] * RAD + twist - arm.f_104204_) * busy;
                arm.f_104205_ += (turn[2] * RAD - arm.f_104205_) * busy;
            }
        }
        model.f_102813_.f_104203_ *= p[Walk.LEGS];
        model.f_102814_.f_104203_ *= p[Walk.LEGS];
        model.f_102813_.f_104205_ += p[Walk.LEG_OUT] * RAD;
        model.f_102814_.f_104205_ -= p[Walk.LEG_OUT] * RAD;
        model.f_102808_.f_104203_ += p[Walk.HEAD_DOWN] * RAD;
        model.f_102808_.f_104205_ += p[Walk.HEAD_TILT] * RAD;
    }
}

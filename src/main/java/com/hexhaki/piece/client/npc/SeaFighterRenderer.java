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

import com.hexhaki.piece.PieceEntities;
import com.hexhaki.piece.client.render.CurvedBody;
import com.hexhaki.piece.client.render.FemaleFigure;
import com.hexhaki.piece.npc.SeaFighter;
import com.hexhaki.piece.client.sword.KatanaRenderer;
import com.hexhaki.piece.clash.ClashRules;
import com.hexhaki.piece.style.StyleMove;
import com.hexhaki.piece.sword.Katana;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.GesturePose;
import com.hexhaki.piece.sword.SwordAnims;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 2.1.1: a pirate or a marine, on a player's body with its side's skin ({@code textures/piece/npc/<side>_<look>.png}); a woman with the
 * female body. While it fights, its body plays the very keyframes a player's does ({@link StylePoser}): limbs on the model, the whole body's
 * turn, lean and step about its hips. (Without bendy-lib on an NPC, a straight limb points between where the bent one's halves would:
 * its pitch plus 45% of the elbow's or knee's bend.)
 */
public final class SeaFighterRenderer extends HumanoidMobRenderer<SeaFighter, PlayerModel<SeaFighter>> {
    static final ResourceLocation[][] SKINS = new ResourceLocation[2][com.hexhaki.piece.npc.SeaRules.LOOKS.length];
    /** 2.3.2: each skin's shut eyes (tools/npc_skins.py: the same face's, from HexGhoul), laid over it while it blinks. */
    static final ResourceLocation[][] CLOSED = new ResourceLocation[2][com.hexhaki.piece.npc.SeaRules.LOOKS.length];

    static {
        for (int i = 0; i < SKINS[0].length; i++) {
            SKINS[0][i] = ResourceLocation.m_214293_("hexhaki", "textures/piece/npc/pirate_" + i + ".png");
            SKINS[1][i] = ResourceLocation.m_214293_("hexhaki", "textures/piece/npc/marine_" + i + ".png");
            CLOSED[0][i] = ResourceLocation.m_214293_("hexhaki", "textures/piece/npc/pirate_" + i + "_closed.png");
            CLOSED[1][i] = ResourceLocation.m_214293_("hexhaki", "textures/piece/npc/marine_" + i + "_closed.png");
        }
    }

    public SeaFighterRenderer(EntityRendererProvider.Context context) {
        super(context, new Model(context.m_174023_(ModelLayers.f_171166_), true), 0.5F); // the slim-armed player model
        this.m_115326_(new Blink(this));
        this.m_115326_(new Bust(this));
        this.m_115326_(new SwimWear<>(this));
        this.m_115326_(new KatanaLayer(this));
        this.m_115326_(new BrushLayer<>(this));
        this.m_115326_(new GunInHand(this)); // 5.7.0: a Marine's gun in its hand
        // 2.3.1: what it wears (a Marine's uniform: the owner's armor, drawn by its own model through Forge's armor-model hook)
        this.m_115326_(new HumanoidArmorLayer<>(this, new HumanoidModel<>(context.m_174023_(ModelLayers.f_171164_)),
            new HumanoidModel<>(context.m_174023_(ModelLayers.f_171165_)), context.m_266367_()) {
            @Override
            public void m_6494_(PoseStack pose, MultiBufferSource buffers, int light, SeaFighter fighter, float limbSwing, float limbSwingAmount,
                                float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
                if (fighter.swimwear() == 0) {
                    super.m_6494_(pose, buffers, light, fighter, limbSwing, limbSwingAmount, partialTick, ageInTicks, netHeadYaw, headPitch);
                }
            }
        });
    }

    /** What the fighter plays now: a style move's or (2.1.4) its sword's animation, how long it is, and the moment (-1: nothing). */
    record Shown(String animation, int duration, float tick, int anim) {
    }

    /** 2.3.3: Shown.anim of an idle gesture (its own envelope: never faded by {@link #held}). */
    static final int GESTURE = -2;
    static Shown shown(SeaFighter fighter, float partial) {
        if (fighter.m_9236_() == null) {
            return null;
        }
        long now = fighter.m_9236_().m_46467_() & 0x3FFFFFFF;
        int anim = fighter.shownSword();
        if (anim != SwordAnims.NONE) {
            float ticks = ((now - fighter.shownSwordStart()) & 0x3FFFFFFF) + partial;
            String name = SwordAnims.name(anim);
            if (name != null) {
                return new Shown(name, SwordAnims.duration(anim), SwordAnims.frame(anim, ticks), anim);
            }
        }
        StyleMove move = fighter.shownMove();
        if (move == null && fighter.shownClash()) {
            // 2.3.6: knocked back by a clash, its recoil (a player's own keyframes)
            float tick = (float) ((now - fighter.shownStart()) & 0x3FFFFFFF) + partial;
            return tick > ClashRules.RECOIL + RETURN ? null : new Shown(ClashRules.recoil(fighter.style()), ClashRules.RECOIL, tick, -1);
        }
        if (move == null) {
            // 2.3.3: standing idle, a gesture (npc/GesturePose eases it in and out itself)
            Gesture gesture = fighter.gesture();
            if (gesture != Gesture.NONE) {
                float age = (float) ((now - fighter.gestureStart()) & 0x3FFFFFFF) + partial;
                float at = gesture.shown(Math.max(0.0F, age));
                return at < 0.0F ? null : new Shown("gesture", gesture.ticks, at, GESTURE);
            }
            return null;
        }
        float tick = (float) (now - fighter.shownStart()) + partial;
        return tick < 0 || tick > move.duration() + RETURN ? null : new Shown(move.animation(), move.duration(), tick, -1);
    }

    @Override
    public ResourceLocation m_5478_(SeaFighter fighter) {
        return skin(fighter);
    }

    /** What {@code fighter} goes in now: their side's clothes, or swimwear. */
    static ResourceLocation skin(SeaFighter fighter) {
        boolean marine = fighter.faction() == com.hexhaki.piece.Faction.MARINE;
        int look = Math.floorMod(fighter.look(), SKINS[0].length);
        return SwimWear.skin(fighter, SKINS[marine ? 1 : 0][look], marine ? "marine" : "pirate", look);
    }

    /** At their own size, in their own walk (npc/Build, npc/Walk) while there is no fight. */
    @Override
    protected void m_7546_(SeaFighter fighter, PoseStack pose, float partial) {
        OwnBody.scale(fighter, pose, partial, fighter.gesture(), fighter.gestureStart(), Model.free(fighter));
    }

    @Override
    protected void m_7649_(SeaFighter fighter, Component name, PoseStack pose, MultiBufferSource buffers, int light) {
        super.m_7649_(fighter, name, pose, buffers, light);
        WedTag.over(fighter, pose, line -> super.m_7649_(fighter, line, pose, buffers, light));
    }

    /** 2.1.3: ticks after a move's end over which the fighter returns to its own pose (as a player's animation returns by stopTick). */
    static final float RETURN = 5.0F;

    /** How much of a move still shows at {@code tick}: 1 until its end, then down to 0 over {@link #RETURN} ticks. */
    static float held(Shown shown) {
        if (shown.anim() == GESTURE || shown.anim() >= 0 && SwordAnims.loops(shown.anim())) {
            return 1.0F;
        }
        float tick = shown.tick();
        float over = tick - shown.duration();
        float t = over <= 0.0F ? 1.0F : Math.max(0.0F, 1.0F - over / RETURN);
        return t * t * (3.0F - 2.0F * t);
    }

    @Override
    public void m_7392_(SeaFighter fighter, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        SwimWear.towel(fighter, partial, pose, buffers, light);
        if (!com.hexhaki.piece.client.cosy.SoloFx.draws(fighter, partial, pose, buffers, light)) {
            this.drawn(fighter, yaw, partial, pose, buffers, light);
        } else if (this.m_6512_(fighter)) {
            this.m_7649_(fighter, fighter.m_5446_(), pose, buffers, light);
        }
        Bubbles.draw(fighter, partial, pose, buffers, light); // 4.7.2: what it says out loud
    }

    void drawn(SeaFighter fighter, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        Shown shown = shown(fighter, partial);
        if (shown == null || shown.tick() > shown.duration() + RETURN && !(shown.anim() >= 0 && SwordAnims.loops(shown.anim()))) {
            Model.pose = null;
            super.m_7392_(fighter, yaw, partial, pose, buffers, light);
            return;
        }
        float[][] p = shown.anim() == GESTURE ? GesturePose.pose(fighter.gesture(), shown.tick(), fighter.female()) : StylePoser.sample(shown.animation(), shown.tick());
        if (shown.anim() == GESTURE) {
            p = GestureFade.of(fighter, fighter.gesture(), fighter.gestureStart(), p, partial);
        }
        float out = held(shown);
        for (float[] part : p) {
            part[StylePoser.WEIGHT] *= out;
        }
        float[] body = p[0].clone();
        for (int channel = 0; channel < StylePoser.WEIGHT; channel++) {
            body[channel] *= p[0][StylePoser.WEIGHT];
        }
        float bodyYaw = fighter.f_20884_ + (fighter.f_20883_ - fighter.f_20884_) * partial;
        pose.m_85836_();
        // the whole body in the fighter's own facing: its step (blocks), then its turn, lean and roll about the hips (0.7 blocks up)
        pose.m_252781_(Axis.f_252436_.m_252977_(-bodyYaw));
        pose.m_252880_(-body[0], body[1], -body[2]);
        pose.m_252880_(0.0F, 0.7F, 0.0F);
        // In this frame +z is the fighter's forward and y is up: the animation's yaw + turns left (about +y), its pitch + leans back and its
        // bend + hunches forward (about x, + tipping forward), its roll + leans left (about z, - here).
        pose.m_252781_(Axis.f_252403_.m_252977_(-body[5]));
        pose.m_252781_(Axis.f_252436_.m_252977_(body[4]));
        pose.m_252781_(Axis.f_252529_.m_252977_(-body[3] + body[6] * 0.5F));
        pose.m_252880_(0.0F, -0.7F, 0.0F);
        pose.m_252781_(Axis.f_252436_.m_252977_(bodyYaw));
        Model.pose = p;
        try {
            super.m_7392_(fighter, yaw, partial, pose, buffers, light);
        } finally {
            Model.pose = null;
            pose.m_85849_();
        }
    }

    static final class Model extends PlayerModel<SeaFighter> {
        /** The pose of the fighter drawn now (the render thread's alone), or null. */
        static float[][] pose;

        /** 5.7.0: the slim-armed model (its fist half a pixel further in: the gun's grip, {@link GunInHand}). */
        final boolean slim;

        Model(ModelPart root, boolean slim) {
            super(root, slim);
            this.slim = slim;
        }

        /** The part posed by the animation, blended over the fighter's own pose by the part's weight (2.1.3). */
        static void apply(ModelPart part, float[] channels, float foldShare) {
            float rad = (float) (Math.PI / 180.0);
            float w = channels[StylePoser.WEIGHT];
            part.f_104203_ += ((channels[3] + channels[6] * foldShare) * rad - part.f_104203_) * w;
            part.f_104204_ += (channels[4] * rad - part.f_104204_) * w;
            part.f_104205_ += (channels[5] * rad - part.f_104205_) * w;
        }

        @Override
        public void m_6973_(SeaFighter fighter, float limbSwing, float limbSwingAmount, float ageInTicks, float gameYaw, float headPitch) {
            float netHeadYaw = GesturePose.turned(gameYaw);
            super.m_6973_(fighter, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            float[][] p = pose;
            if (p == null) {
                OwnBody.limbs(this, fighter, limbSwing, limbSwingAmount, ageInTicks, free(fighter));
                this.aim(fighter, netHeadYaw, headPitch);
                return;
            }
            float rad = (float) (Math.PI / 180.0);
            float headWeight = p[1][StylePoser.WEIGHT];
            this.f_102808_.f_104203_ += (p[1][3] * rad + headPitch * rad * 0.3F - this.f_102808_.f_104203_) * headWeight;
            this.f_102808_.f_104204_ += (p[1][4] * rad + GesturePose.look(netHeadYaw) * rad - this.f_102808_.f_104204_) * headWeight;
            this.f_102808_.f_104205_ += (p[1][5] * rad - this.f_102808_.f_104205_) * headWeight;
            apply(this.f_102811_, p[2], 0.45F);
            apply(this.f_102812_, p[3], 0.45F);
            apply(this.f_102813_, p[4], 0.45F);
            apply(this.f_102814_, p[5], 0.45F);
            this.f_102809_.m_104315_(this.f_102808_);
            this.f_103375_.m_104315_(this.f_102811_);
            this.f_103374_.m_104315_(this.f_102812_);
            this.f_103377_.m_104315_(this.f_102813_);
            this.f_103376_.m_104315_(this.f_102814_);
            OwnBody.limbs(this, fighter, limbSwing, limbSwingAmount, ageInTicks, false);
            this.aim(fighter, netHeadYaw, headPitch);
        }

        /** Nothing but its own walk has its body: no move or gesture, no blade drawn, no gun up. */
        static boolean free(SeaFighter fighter) {
            return pose == null && fighter.shownSword() == SwordAnims.NONE && fighter.shownMove() == null && fighter.aimedAt() < 0
                && (fighter.gun() == null || fighter.swimwear() != 0);
        }

        /**
         * 5.6.7: a Marine shouldering its gun (npc/SeaFighter.aimedAt): its right arm raised along its look, eased up over a few ticks.
         * 5.7.0 (the owner: the Marines "aren't holding the guns" while they fire): the gun is drawn in its hand now ({@link GunInHand});
         * lowered, the arm carries it a little forward as anyone holds what is in their hand (the game's own held-item arm), the muzzle
         * at the floor ahead. A long gun is held as the game's crossbow is (a straight arm cannot reach a rifle's fore-end): the right arm
         * turned in, the left arm across to just under the right fist ({@link #reach}, the preview's numbers: tools/marine_gun.py).
         */
        void aim(SeaFighter fighter, float netHeadYaw, float headPitch) {
            com.hexhaki.piece.gun.Gun gun = fighter.gun();
            if (gun == null || fighter.swimwear() != 0) {
                return;
            }
            int at = fighter.aimedAt();
            if (at < 0) {
                this.f_102811_.f_104203_ = this.f_102811_.f_104203_ * 0.5F - (float) (Math.PI / 10.0);
                this.f_102811_.f_104204_ = 0.0F;
                this.f_103375_.m_104315_(this.f_102811_);
                return;
            }
            float up = Math.min(1.0F, (((int) (fighter.m_9236_().m_46467_() & 0x3FFFFFFF) - at) & 0x3FFFFFFF) / 5.0F);
            float rad = (float) (Math.PI / 180.0);
            float hp = headPitch * rad;
            float hy = netHeadYaw * rad;
            boolean two = gun.twoHanded();
            float pitch = -(float) (Math.PI / 2.0) + hp + (two ? 0.1F : 0.0F);
            float yaw = hy + (two ? -0.3F : -0.1F);
            this.f_102811_.f_104203_ += (pitch - this.f_102811_.f_104203_) * up;
            this.f_102811_.f_104204_ += (yaw - this.f_102811_.f_104204_) * up;
            this.f_102811_.f_104205_ += (0.0F - this.f_102811_.f_104205_) * up;
            if (two) {
                float[] left = reach(this.slim, pitch, yaw, hp, hy);
                this.f_102812_.f_104203_ += (left[0] - this.f_102812_.f_104203_) * up;
                this.f_102812_.f_104204_ += (left[1] - this.f_102812_.f_104204_) * up;
                this.f_102812_.f_104205_ += (0.0F - this.f_102812_.f_104205_) * up;
                this.f_103374_.m_104315_(this.f_102812_);
            }
            this.f_103375_.m_104315_(this.f_102811_);
        }

        /**
         * 5.7.0: the left arm's pitch and yaw (radians) for a long gun: pointed from its shoulder at a point 1.2 px under the right fist
         * (the right arm at {@code pitch}, {@code yaw}), "under" by the look ({@code hp}, {@code hy}); model px, y down, the front -z.
         */
        static float[] reach(boolean slim, float pitch, float yaw, float hp, float hy) {
            double fx = slim ? -0.5 : -1.0;
            double fy = 8.5;
            // the right fist: the shoulder (-5, 2, 0) plus Ry(yaw) Rx(pitch) of the fist's place on the arm
            double ry = fy * Math.cos(pitch);
            double rz = fy * Math.sin(pitch);
            double x = -5.0 + fx * Math.cos(yaw) + rz * Math.sin(yaw);
            double y = 2.0 + ry;
            double z = -fx * Math.sin(yaw) + rz * Math.cos(yaw);
            // under the barrel: Ry(hy) Rx(hp) of model down (0, 1, 0)
            x += 1.2 * Math.sin(hp) * Math.sin(hy);
            y += 1.2 * Math.cos(hp);
            z += 1.2 * Math.sin(hp) * Math.cos(hy);
            double dx = x - 5.0;
            double dy = y - 2.0;
            double dz = z;
            double l = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (l < 1.0E-6) {
                return new float[] {pitch, yaw};
            }
            double a = -Math.acos(Math.max(-1.0, Math.min(1.0, dy / l)));
            double s = Math.sin(a);
            return new float[] {(float) a, (float) Math.atan2(dx / l / s, dz / l / s)};
        }
    }

    /**
     * 5.7.0 (the owner: "the Marines ... need to be holding the guns in their hands when they fire"): a Marine's gun in its right
     * hand (the gun item draws nothing in a hand; client/gun/GunLayer draws the players'). Shouldered ({@link SeaFighter#aimedAt}): at
     * the fist, the barrel on the look (the head's turn), its top up, whatever the arm does on its way up; lowered: in the grip the
     * players' clips use (the barrel along the fist, its top to the back of the hand) tipped {@link #LOWERED_TILT} forward, the muzzle
     * at the floor ahead. The shot's muzzle flash as a player's (GunLayer.flash), the two ticks after it was let go.
     */
    static final class GunInHand extends RenderLayer<SeaFighter, PlayerModel<SeaFighter>> {
        static final float PX = 1.0F / 16.0F;
        /** Degrees the lowered gun's barrel is tipped forward of along the arm (tools/marine_gun.py: muzzle down, a little ahead). */
        static final float LOWERED_TILT = -55.0F;
        /** Fighters seen shouldering a gun (entity id -> its aimedAt), and when their shot was seen let go (entity id -> game tick). */
        private static final java.util.Map<Integer, Integer> AIMING = new java.util.HashMap<>();
        private static final java.util.Map<Integer, Long> FIRED = new java.util.HashMap<>();

        GunInHand(RenderLayerParent<SeaFighter, PlayerModel<SeaFighter>> parent) {
            super(parent);
        }

        @Override
        public void m_6494_(PoseStack pose, MultiBufferSource buffers, int light, SeaFighter fighter, float limbSwing, float limbSwingAmount,
                            float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            try {
                com.hexhaki.piece.gun.Gun gun = fighter.gun();
                if (gun == null || fighter.m_20145_() || fighter.swimwear() != 0 || com.hexhaki.piece.client.haki.ClashPortrait.hiding()) {
                    return;
                }
                PlayerModel<SeaFighter> model = this.m_117386_();
                boolean slim = model instanceof Model m && m.slim;
                float[] trigger = gun.trigger();
                int at = fighter.aimedAt();
                long now = fighter.m_9236_().m_46467_();
                int id = fighter.m_19879_();
                Integer was = AIMING.get(id);
                if (at >= 0) {
                    AIMING.put(id, at);
                } else if (was != null) {
                    AIMING.remove(id);
                    if ((was & com.hexhaki.piece.npc.MarineGuns.GUARD) == 0
                        && (((int) (now & 0x3FFFFFFF) - was) & 0x3FFFFFFF) >= com.hexhaki.piece.npc.MarineGuns.AIM - 1) {
                        FIRED.put(id, now); // lowered after a full aim: the shot
                    }
                }
                pose.m_85836_();
                model.f_102811_.m_104299_(pose);
                pose.m_252880_((slim ? -0.5F : -1.0F) * PX, 8.5F * PX, 0.0F);
                if (at >= 0) {
                    // back to the body's axes (the arm's turn undone: its Rz Ry Rx in reverse), then the head's look, the top up
                    pose.m_252781_(Axis.f_252529_.m_252977_((float) Math.toDegrees(-model.f_102811_.f_104203_)));
                    pose.m_252781_(Axis.f_252436_.m_252977_((float) Math.toDegrees(-model.f_102811_.f_104204_)));
                    pose.m_252781_(Axis.f_252403_.m_252977_((float) Math.toDegrees(-model.f_102811_.f_104205_)));
                    pose.m_252781_(Axis.f_252436_.m_252977_(netHeadYaw));
                    pose.m_252781_(Axis.f_252529_.m_252977_(headPitch));
                    pose.m_252781_(Axis.f_252403_.m_252977_(180.0F));
                } else {
                    float[] finger = gun.finger(); // the finger on the trigger, the gun's pivot at the fist's centre (GunLayer's)
                    pose.m_252880_(finger[0] * PX, finger[1] * PX, finger[2] * PX);
                    pose.m_252781_(Axis.f_252529_.m_252977_(LOWERED_TILT));
                    // the grip: the barrel (model -z) along the fist (+y), the gun's top (+y) to the back of the hand (-z): Ry(180) Rx(90)
                    pose.m_252781_(Axis.f_252436_.m_252977_(180.0F));
                    pose.m_252781_(Axis.f_252529_.m_252977_(90.0F));
                }
                pose.m_252880_(-trigger[0] * com.hexhaki.piece.gun.Gun.SCALE, -trigger[1] * com.hexhaki.piece.gun.Gun.SCALE,
                    -trigger[2] * com.hexhaki.piece.gun.Gun.SCALE);
                com.hexhaki.piece.client.gun.GunRenderer.draw(pose, buffers, gun, light);
                Long shot = FIRED.get(id);
                if (shot != null) {
                    float age = (now - shot + partialTick) / 2.0F;
                    if (age >= 0.0F && age < 1.0F) {
                        com.hexhaki.piece.client.gun.GunLayer.flash(pose, buffers, age, gun.muzzle(), gun.twoHanded() ? 1.4F : 1.0F);
                    } else if (age >= 1.0F || age < 0.0F) {
                        FIRED.remove(id);
                    }
                }
                pose.m_85849_();
            } catch (RuntimeException failure) {
                // a broken layer never stops the fighter from being drawn
            }
        }
    }

    /**
     * 2.1.4: a pirate swordsman's katana, as a player's ({@code client/sword/SwordLayer}): the saya at the left hip (turned by the
     * animation's saya channel), the blade in it or, drawn, in the right hand turned by its wrist channel. An NPC has no bendy-lib: its
     * arm is drawn straight at its pitch plus 45% of the elbow's bend, so the blade is turned by the rest of the bend at the hand, to
     * point where a player's would.
     */
    static final class KatanaLayer extends RenderLayer<SeaFighter, PlayerModel<SeaFighter>> {
        static final float PX = 1.0F / 16.0F;

        KatanaLayer(RenderLayerParent<SeaFighter, PlayerModel<SeaFighter>> parent) {
            super(parent);
        }

        @Override
        public void m_6494_(PoseStack pose, MultiBufferSource buffers, int light, SeaFighter fighter, float limbSwing, float limbSwingAmount,
                            float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            try {
                Katana katana = fighter.katana();
                if (katana == null || fighter.m_20145_() || fighter.swimwear() != 0) {
                    return;
                }
                Shown shown = shown(fighter, partialTick);
                int anim = shown == null || shown.anim() < 0 ? SwordAnims.NONE : shown.anim();
                float ticks = shown == null ? 0.0F : shown.tick();
                boolean drawn = SwordAnims.drawn(anim, ticks);
                float[][] p = Model.pose;
                PlayerModel<SeaFighter> model = this.m_117386_();
                pose.m_85836_();
                model.f_102810_.m_104299_(pose);
                pose.m_252880_(3.4F * PX, 10.0F * PX, -4.2F * PX);
                if (p != null && anim != SwordAnims.NONE) {
                    float[] saya = p[7];
                    pose.m_252880_(saya[0] * PX, saya[1] * PX, saya[2] * PX);
                    pose.m_252781_(Axis.f_252403_.m_252977_(saya[5]));
                    pose.m_252781_(Axis.f_252436_.m_252977_(saya[4]));
                    pose.m_252781_(Axis.f_252529_.m_252977_(saya[3]));
                }
                pose.m_252781_(Axis.f_252403_.m_252977_(95.6825F));
                pose.m_252781_(Axis.f_252436_.m_252977_(22.4011F));
                pose.m_252781_(Axis.f_252529_.m_252977_(114.953F));
                KatanaRenderer.draw(pose, buffers, katana, !drawn, true, light, 0.0F);
                pose.m_85849_();
                if (drawn && p != null) {
                    pose.m_85836_();
                    model.f_102811_.m_104299_(pose);
                    pose.m_252880_(-1.0F * PX, 8.5F * PX, 0.0F);
                    pose.m_252781_(Axis.f_252529_.m_252977_(p[2][6] * 0.55F)); // the rest of the elbow's bend, at the hand
                    float[] wrist = p[6];
                    pose.m_252781_(Axis.f_252403_.m_252977_(wrist[5]));
                    pose.m_252781_(Axis.f_252436_.m_252977_(wrist[4]));
                    pose.m_252781_(Axis.f_252529_.m_252977_(wrist[3]));
                    pose.m_252781_(Axis.f_252403_.m_252977_(-90.0F));
                    pose.m_252781_(Axis.f_252529_.m_252977_(-90.0F));
                    pose.m_252880_(0.0F, -(KatanaRenderer.GRIP - wrist[1]) * KatanaRenderer.px(katana), 0.0F);
                    KatanaRenderer.draw(pose, buffers, katana, true, false, light, 1.0F);
                    pose.m_85849_();
                }
            } catch (RuntimeException failure) {
                // a broken layer never stops the fighter from being drawn
            }
        }
    }

    /**
     * 2.3.2: its eyes shut now and then, a short blink (now and then twice), as HexGhoul's Eto, Touka, Ken and villagers blink
     * ({@link com.hexhaki.piece.npc.Blinks}): the skin's shut-eyes overlay drawn over the model.
     */
    static final class Blink extends RenderLayer<SeaFighter, PlayerModel<SeaFighter>> {
        Blink(RenderLayerParent<SeaFighter, PlayerModel<SeaFighter>> parent) {
            super(parent);
        }

        @Override
        public void m_6494_(PoseStack pose, MultiBufferSource buffers, int light, SeaFighter fighter, float limbSwing, float limbSwingAmount,
                            float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (fighter.m_20145_() || !fighter.m_5803_() && !KissFx.shut(fighter.gesture(), ((fighter.m_9236_().m_46467_() - fighter.gestureStart()) & 0x3FFFFFFF) + partialTick)
                    && !com.hexhaki.piece.npc.Blinks.shut(fighter.m_19879_() * 31 + 7, ageInTicks)) {
                return;
            }
            try {
                ResourceLocation shut = CLOSED[fighter.faction() == com.hexhaki.piece.Faction.MARINE ? 1 : 0][Math.floorMod(fighter.look(), SKINS[0].length)];
                this.m_117386_().m_7695_(pose, buffers.m_6299_(CurvedBody.own(RenderType.m_110473_(shut))), light, OverlayTexture.f_118083_, 1.0F, 1.0F, 1.0F, 1.0F);
            } catch (RuntimeException failure) {
                // a broken layer never stops the fighter from being drawn
            }
        }
    }

    /** A woman's bust (the female body), painted with her skin; her legs and arms shaped as she is drawn. */
    static final class Bust extends RenderLayer<SeaFighter, PlayerModel<SeaFighter>> {
        Bust(RenderLayerParent<SeaFighter, PlayerModel<SeaFighter>> parent) {
            super(parent);
        }

        @Override
        public void m_6494_(PoseStack pose, MultiBufferSource buffers, int light, SeaFighter fighter, float limbSwing, float limbSwingAmount,
                            float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (!fighter.female() || fighter.m_20145_() || fighter.swimwear() == 0
                && fighter.m_6844_(net.minecraft.world.entity.EquipmentSlot.CHEST).m_41720_() instanceof com.hexhaki.piece.armor.GrandFleetItem) {
                return; // a Grand Fleet top is cut to her bust and belly (armor/ClothDrape): the skin's are not drawn through it
            }
            try {
                float size = OwnBody.of(fighter).build().chest();
                float[] sway = FemaleFigure.sway(fighter, size, partialTick);
                RenderType skin = RenderType.m_110473_(skin(fighter));
                FemaleFigure.bust(this.m_117386_().f_102810_, pose, buffers.m_6299_(skin), light, sway, size, false);
                FemaleFigure.bust(this.m_117386_().f_102810_, pose, buffers.m_6299_(skin), light, sway, size, true);
                // 4.2.0: carrying, her belly (HexGhoul's)
                float swell = com.hexhaki.piece.client.family.FamilyClient.swell(fighter.m_20148_());
                FemaleFigure.belly(this.m_117386_().f_102810_, pose, buffers.m_6299_(skin), light, swell, false);
                FemaleFigure.belly(this.m_117386_().f_102810_, pose, buffers.m_6299_(skin), light, swell, true);
            } catch (RuntimeException failure) {
                // a broken layer never stops the fighter from being drawn
            }
        }
    }

    @Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Registration {
        private Registration() {
        }

        @SubscribeEvent
        public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(PieceEntities.PIRATE.get(), SeaFighterRenderer::new);
            event.registerEntityRenderer(PieceEntities.MARINE.get(), SeaFighterRenderer::new);
        }
    }

    static Minecraft minecraft() {
        return Minecraft.m_91087_();
    }
}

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

import com.hexhaki.piece.client.render.Bulk;
import com.hexhaki.piece.client.soru.SoruFx;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.soru.HomieModel;
import com.hexhaki.piece.soru.NapoleonRules;
import com.hexhaki.piece.soru.SoruArt;
import com.hexhaki.piece.sword.NapoleonItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import com.hexhaki.piece.soru.IkokuRules;
import com.hexhaki.piece.soru.MaserRules;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

/**
 * 5.3.2: Napoleon drawn from the owner's two models (soru/homies.hom: the hat, and the longsword with the hat for its guard), in every
 * place he is seen: worn on a head ({@link #worn}), on the fist or in it through the X's transformation ({@link #transforming}), as a
 * Kanabo in the hand ({@link KatanaRenderer}'s frame: {@link #inKatanaFrame}), in the inventory and on the ground
 * ({@link NapoleonItemRenderer}). His colours lit in soru/SoruArt's cel bands, his dye on his pink only, his blade out of his crown as
 * far as it is and the Armament coat running up it.
 * <p>
 * What {@link KatanaRenderer} draws for Katana.NAPOLEON is set here by whoever draws him ({@link #use}: his stack's form, when it began
 * and his dye), and put back after ({@link #reset}).
 */
public final class NapoleonDraw {
    static int form = NapoleonRules.BLADE;
    static double age = 1000.0;
    static int dye = -1;
    private static final Writer SINK = new Writer();
    private static final SoruArt.Pose POSE = new SoruArt.Pose();
    private static final float[] BASE = new float[12];
    private static final float[] HEAD = new float[12];
    private static final float[] HAND = new float[12];
    private static final float[] NORMAL = new float[9];
    private static final double[] RA = new double[12];
    private static final double[] RB = new double[12];
    private static final double[] MIX = new double[8];

    private NapoleonDraw() {
    }

    /** {@code stack}'s Napoleon is the one drawn next. */
    static void use(ItemStack stack, float partial) {
        form = NapoleonItem.form(stack);
        age = age(stack, partial);
        dye = NapoleonItem.dye(stack);
    }

    static void reset() {
        form = NapoleonRules.BLADE;
        age = 1000.0;
        dye = -1;
    }

    /** Ticks since {@code stack}'s form began (the server's clock, as the client keeps it). */
    static double age(ItemStack stack, float partial) {
        Minecraft minecraft = Minecraft.m_91087_();
        if (minecraft.f_91073_ == null) {
            return 1000.0;
        }
        return Math.max(0.0, minecraft.f_91073_.m_46467_() - NapoleonItem.at(stack) + partial);
    }

    /** His own clock (his blinks): the world's. */
    static double clock() {
        Minecraft minecraft = Minecraft.m_91087_();
        return minecraft.f_91073_ == null ? 0.0 : minecraft.f_91073_.m_46467_() + (double) minecraft.m_91296_();
    }

    // ------------------------------------------------------------------------------------------------------ the frames

    /**
     * From the head part's frame (after its translateAndRotate) to the frame the game draws a worn item in (CustomHeadLayer's
     * translateToHead: the head's middle, +y up, the face toward -z, 0.625 blocks a unit), so a hat X lifts off is where the worn one was.
     */
    static void headItem(PoseStack pose) {
        pose.m_252880_(0.0F, -0.25F, 0.0F);
        pose.m_252781_(Axis.f_252436_.m_252977_(180.0F));
        pose.m_85841_(0.625F, -0.625F, -0.625F);
    }

    /**
     * From the worn item's frame (centred on the head) to the hat's own units: on the head, his skull to the front,
     * {@link NapoleonRules#WORN_SCALE} blocks a unit. He is deeper than the head (0.77 blocks front to back), so he is worn round it as
     * a hat is: his brims' foot ({@link NapoleonRules#HAT_FOOT}) {@link #WORN_SINK} pixels under the head's top, the head inside his crown.
     */
    static void worn(PoseStack pose) {
        float k = (float) (NapoleonRules.WORN_SCALE / 0.625);
        float foot = (float) (NapoleonRules.HAT_LIFT + NapoleonRules.HAT_FOOT) * k;
        // the head's top is 0.25 blocks over its middle (0.4 of a unit here)
        pose.m_252880_(0.0F, 0.4F - (float) (WORN_SINK / 16.0 / 0.625) - foot, 0.0F);
        pose.m_252781_(Axis.f_252436_.m_252977_(180.0F));
        pose.m_85841_(k, k, k);
        pose.m_252880_(0.0F, (float) NapoleonRules.HAT_LIFT, 0.0F);
    }

    /** How far (px) his brims come down past the top of the head when worn (5.3.3: NapoleonRules.WORN_SINK, round the head). */
    static final double WORN_SINK = NapoleonRules.WORN_SINK;

    /**
     * From the katanas' frame (model px: the guard at y 0, the blade up +y, the fist's middle at NapoleonRules.GRIP_PX) to the blade
     * form's own units, as he is held: by his handle (his guard on the katanas', his face outward), by his brim (a hat in the hand), or
     * between, the hand moving from one to the other (NapoleonRules.held).
     */
    static void held(PoseStack pose, double hold, double size) {
        NapoleonRules.held(hold, size, HELD);
        pose.m_252880_((float) HELD[0], (float) HELD[1], (float) HELD[2]);
        pose.m_252781_(new Quaternionf().rotateAxis((float) HELD[3], (float) HELD[4], (float) HELD[5], (float) HELD[6]));
        float k = (float) HELD[7];
        pose.m_85841_(k, k, k);
    }

    private static final double[] HELD = new double[8];

    /** From the blade form's units to the hat form's, at the guard's place (the hat on the fist before his blade is out). */
    static void hatAtGuard(PoseStack pose) {
        pose.m_252880_(0.0F, (float) NapoleonRules.hatLift(), 0.0F);
        float g = (float) NapoleonRules.GUARD;
        pose.m_85841_(g, g, g);
    }

    // ------------------------------------------------------------------------------------------------------ the drawing

    /** Napoleon in the katanas' frame as {@link #use} set him: the hat on the fist, or his blade form with his blade as far out as it is. */
    static void inKatanaFrame(PoseStack pose, MultiBufferSource buffers, int light, float coat) {
        HomieModel homies = SoruFx.model();
        if (homies == null) {
            return;
        }
        pose.m_85836_();
        held(pose, NapoleonRules.hold(form, age), NapoleonRules.size(form, age));
        if (!NapoleonRules.angry(form, age)) {
            hatAtGuard(pose);
            draw(pose, buffers, homies.form(HomieModel.NAPOLEON_HAT), light, 0.0, 0.0, 0.0);
        } else {
            if (form == NapoleonRules.DEPLOY && age < NapoleonRules.SNAP + 2) {
                // his face turning angry in the hand: a shudder of rage until his blade shoots out
                double shake = 0.05 * Math.min(1.0, (age - NapoleonRules.ANGRY) / 2.0);
                pose.m_252880_((float) (shake * (FireMesh.rand(7, (int) (age * 2.0)) - 0.5) * 2.0), 0.0F,
                    (float) (shake * (FireMesh.rand(11, (int) (age * 2.0)) - 0.5) * 2.0));
            }
            double pop = form == NapoleonRules.DEPLOY ? 1.0 - (age - NapoleonRules.ANGRY) / 6.0 : 0.0;
            draw(pose, buffers, homies.form(HomieModel.NAPOLEON_SWORD), light, NapoleonRules.blade(form, age), coat, Math.max(0.0, pop));
        }
        pose.m_85849_();
    }

    /** The hat as it is worn, from the worn item's frame (the game's head layer, or {@link #transforming}'s head anchor). */
    static void wornHat(PoseStack pose, MultiBufferSource buffers, int light) {
        HomieModel homies = SoruFx.model();
        if (homies == null) {
            return;
        }
        pose.m_85836_();
        worn(pose);
        draw(pose, buffers, homies.form(HomieModel.NAPOLEON_HAT), light, 0.0, 0.0, 0.0, 1.0);
        pose.m_85849_();
    }

    /**
     * The X's transformation in third person (client/sword/SwordLayer, the pose the player's model's): on the head until the hand
     * takes him, lifted off between the head and the hand (his frame slerped from one to the other about the brim the fist holds, so he
     * never jumps and never leaves the fist), then in the hand as the clip's wrist turns him; the X again the same way back. {@code layer} is the original's Haki layer, where the fruit's
     * clips play (their rightItem channel turns the wrist).
     */
    static void transforming(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, PlayerModel<AbstractClientPlayer> model,
                             float partial) {
        between(pose, buffers, light, player, model, partial, NapoleonRules.inHand(form, age), 0.0F, 1.0);
    }

    /**
     * Napoleon {@code u} of the way from the head (0: worn there) to the hand (1: held as {@link #form} and {@link #age} say, his steel
     * {@code coat} black, drawn {@code appear} times his size about the fist), lifted off or set on between (5.3.5: Ikoku Sovereignty's
     * as well as the X's).
     */
    static void between(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player,
                        PlayerModel<AbstractClientPlayer> model, float partial, double u, float coat, double appear) {
        HomieModel homies = SoruFx.model();
        if (homies == null) {
            return;
        }
        if (u >= 1.0) {
            if (appear <= 0.01) {
                return;
            }
            pose.m_85836_();
            SwordLayer.hand(pose, player, model, SwordLayer.whole(player), partial, com.hexhaki.piece.sword.Katana.NAPOLEON);
            pose.m_85841_(1.0F / 16.0F, 1.0F / 16.0F, 1.0F / 16.0F);
            if (appear < 1.0) {
                // out of the pack (and back): grown out of the fist (the katanas' frame's fist at GRIP_PX) and shrunk back into it
                float a = (float) appear;
                pose.m_252880_(0.0F, (float) NapoleonRules.GRIP_PX, 0.0F);
                pose.m_85841_(a, a, a);
                pose.m_252880_(0.0F, (float) -NapoleonRules.GRIP_PX, 0.0F);
            }
            inKatanaFrame(pose, buffers, light, coat);
            pose.m_85849_();
            return;
        }
        Bulk.read(pose.m_85850_(), BASE, NORMAL);
        pose.m_85836_();
        model.f_102808_.m_104299_(pose);
        headItem(pose);
        worn(pose);
        if (u <= 0.0) {
            draw(pose, buffers, homies.form(HomieModel.NAPOLEON_HAT), light, 0.0, 0.0, 0.0, 1.0);
            pose.m_85849_();
            return;
        }
        // both frames from the brim the hand holds, so he turns about it (it stays in the fist) as he is lifted off or set on
        brim(pose, 1.0);
        Bulk.read(pose.m_85850_(), HEAD, NORMAL);
        pose.m_85849_();
        pose.m_85836_();
        SwordLayer.hand(pose, player, model, SwordLayer.whole(player), partial, com.hexhaki.piece.sword.Katana.NAPOLEON);
        pose.m_85841_(1.0F / 16.0F, 1.0F / 16.0F, 1.0F / 16.0F);
        held(pose, NapoleonRules.hold(form, age), NapoleonRules.size(form, age));
        hatAtGuard(pose);
        brim(pose, 1.0);
        Bulk.read(pose.m_85850_(), HAND, NORMAL);
        pose.m_85849_();
        NapoleonRules.relative(BASE, HEAD, RA);
        NapoleonRules.relative(BASE, HAND, RB);
        NapoleonRules.between(RA, RB, u, MIX);
        pose.m_85836_();
        pose.m_252880_((float) MIX[0], (float) MIX[1], (float) MIX[2]);
        pose.m_252781_(new Quaternionf().rotateAxis((float) MIX[3], (float) MIX[4], (float) MIX[5], (float) MIX[6]));
        float s = (float) MIX[7];
        pose.m_85841_(s, s, s);
        brim(pose, -1.0);
        // 5.3.3: his crown's fit round the head easing off as he is lifted (and on as he is set there): no pop at the grab
        draw(pose, buffers, homies.form(HomieModel.NAPOLEON_HAT), light, 0.0, 0.0, 0.0, 1.0 - u);
        pose.m_85849_();
    }

    /**
     * 5.3.5, Ikoku Sovereignty (client/soru/IkokuFx; the item itself never moves): Napoleon {@code age} ticks into the move as every
     * client draws him, from where he was ({@code from}, soru/IkokuRules FROM_*): off the head into the hand, or grown out of the fist
     * (from the pack), his blade snapping out of his crown as the X's own steps do it sped up, the slash, then his blade back in and him
     * back on the head (or shrunk back into the fist); already the blade, the blade throughout. {@code dyed}: his dye. 5.3.6: {@code maser},
     * Maser Cannon's (soru/MaserRules: the same steps, his blade held out until the beam is over).
     */
    public static void ikoku(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player,
                             PlayerModel<AbstractClientPlayer> model, float partial, int from, double age, int dyed, float coat, boolean maser) {
        form = maser ? MaserRules.turn(from, age) : IkokuRules.turn(from, age);
        NapoleonDraw.age = maser ? MaserRules.turnAge(from, age) : IkokuRules.turnAge(from, age);
        dye = dyed;
        try {
            double u = from != IkokuRules.FROM_HEAD ? 1.0 : maser ? MaserRules.inHand(from, age) : IkokuRules.inHand(from, age);
            between(pose, buffers, light, player, model, partial, u, coat, maser ? MaserRules.appear(from, age) : IkokuRules.appear(from, age));
        } finally {
            reset();
        }
    }

    /** To (sign 1) or from (sign -1) the brim the hand holds him by, in the hat form's units (NapoleonRules.BRIM). */
    static void brim(PoseStack pose, double sign) {
        double[] b = NapoleonRules.BRIM;
        pose.m_252880_((float) (sign * b[0]), (float) (sign * b[1]), (float) (sign * b[2]));
    }

    /** One of his forms in its own units at the pose. */
    static void draw(PoseStack pose, MultiBufferSource buffers, HomieModel.Form shape, int light, double blade, double coat, double pop) {
        draw(pose, buffers, shape, light, blade, coat, pop, 0.0);
    }

    /**
     * ... {@code fit}: how far worn on the head (1 on it, 0 off it; 5.3.3: his crown fitted round the head and lined over it,
     * NapoleonRules.conform and liningY, the bare head never showing in it; easing off as he is lifted, on as he is set there).
     */
    static void draw(PoseStack pose, MultiBufferSource buffers, HomieModel.Form shape, int light, double blade, double coat, double pop,
                     double fit) {
        if (shape == null) {
            return;
        }
        SoruArt.Pose p = POSE;
        p.x = 0.0;
        p.y = 0.0;
        p.z = 0.0;
        p.yaw = 0.0;
        p.pitch = 0.0;
        p.roll = 0.0;
        p.scale = 1.0;
        p.age = clock();
        p.gazeX = 0.0;
        p.gazeY = 0.0;
        p.fury = 0.0;
        p.light = brightness(light);
        p.dye = dye;
        p.pop = pop;
        p.squash = 0.0;
        p.flare = 0.0;
        p.jiggle = 0.0;
        p.alpha = 1.0;
        p.blade = blade;
        p.coat = coat;
        p.seed = 5;
        p.lining = fit > 0.0 ? NapoleonRules.liningY() : Double.NaN;
        p.fit = fit;
        p.liningHalf = NapoleonRules.liningHalf();
        p.liningFoot = NapoleonRules.liningFoot();
        VertexConsumer buffer = buffers.m_6299_(RenderType.m_269166_());
        SINK.buffer = buffer;
        SINK.matrix = pose.m_85850_().m_252922_();
        SoruArt.homie(SINK, shape, p);
        SINK.buffer = null;
    }

    /** The world's light where he is (0 to 1), from the game's packed light: the brighter of the block's and the sky's. */
    static double brightness(int light) {
        int block = light >> 4 & 15;
        int sky = light >> 20 & 15;
        return Math.max(0.25, Math.max(block, sky) / 15.0);
    }

    /** SoruArt's quads into a buffer through the pose's matrix (soru/SoruFx's writer's way). */
    static final class Writer implements FireMesh.Sink {
        VertexConsumer buffer;
        Matrix4f matrix;

        @Override
        public void quad(double[] xyz, int[] argb) {
            if (com.hexhaki.piece.client.fx.Glow.take(this.matrix, xyz, argb)) {
                return; // kept for the one sorted effect pass
            }
            for (int k = 0; k < 4; k++) {
                int c = argb[k];
                this.buffer.m_252986_(this.matrix, (float) xyz[k * 3], (float) xyz[k * 3 + 1], (float) xyz[k * 3 + 2])
                    .m_85950_(((c >>> 16) & 255) / 255.0F, ((c >>> 8) & 255) / 255.0F, (c & 255) / 255.0F, ((c >>> 24) & 255) / 255.0F).m_5752_();
            }
        }
    }
}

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
import com.hexhaki.piece.client.soru.HomieDraw;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.soru.HomieRig;
import com.hexhaki.piece.soru.NapoleonRules;
import com.hexhaki.piece.soru.SoruArt;
import com.hexhaki.piece.sword.NapoleonItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import com.hexhaki.piece.soru.IkokuRules;
import com.hexhaki.piece.soru.MaserRules;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;

/**
 * Napoleon drawn from his two models (soru/homies.rig: the bicorne, and the longsword with the bicorne for its guard), in every place he is
 * seen: worn on a head ({@link #worn}), on the fist or in it through the X's transformation ({@link #transforming}), as a Kanabo in the
 * hand ({@link KatanaRenderer}'s frame: {@link #inKatanaFrame}), in the inventory and on the ground ({@link NapoleonItemRenderer}). His
 * dye is on his felt only, his blade out of his crown as far as it is and the Armament coat running up it.
 * <p>
 * What {@link KatanaRenderer} draws for Katana.NAPOLEON is set here by whoever draws him ({@link #use}: his stack's form, when it began
 * and his dye), and put back after ({@link #reset}).
 */
public final class NapoleonDraw {
    static int form = NapoleonRules.BLADE;
    static double age = 1000.0;
    static int dye = -1;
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

    /** Whether he is being drawn in the hand of whoever looks out of their own eyes (soru/NapoleonRules.held's own). */
    static boolean own;

    /** Whether he is drawn as the item's picture: turned as his owner sees him, with his handle. */
    static boolean icon;

    /** Whether a fist is closed on his handle as he is drawn: it covers it, his brim resting on the fist. */
    static boolean gripped;

    static void reset() {
        gripped = false;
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
     * {@link NapoleonRules#WORN_SCALE} blocks a unit, his brims' foot {@link NapoleonRules#WORN_SINK} pixels under the head's top: the
     * head is inside his crown.
     */
    static void worn(PoseStack pose) {
        // the head's top is 0.25 blocks over its middle (0.4 of a unit here)
        pose.m_252880_(0.0F, 0.4F - (float) (NapoleonRules.WORN_SINK / 16.0 / 0.625), 0.0F);
        pose.m_252781_(Axis.f_252436_.m_252977_(180.0F));
        float k = (float) (NapoleonRules.WORN_SCALE / 0.625);
        pose.m_85841_(k, k, k);
    }

    /**
     * From the katanas' frame (model px: the guard at y 0, the blade up +y, the fist's middle at NapoleonRules.GRIP_PX) to the blade
     * form's own units, as he is held: by his handle (his guard on the katanas', his face outward), by his brim (a hat in the hand), or
     * between, the hand moving from one to the other (NapoleonRules.held).
     */
    static void held(PoseStack pose, double hold, double size) {
        NapoleonRules.held(hold, size, own, HELD);
        pose.m_252880_((float) HELD[0], (float) HELD[1], (float) HELD[2]);
        pose.m_252781_(new Quaternionf().rotateAxis((float) HELD[3], (float) HELD[4], (float) HELD[5], (float) HELD[6]));
        float k = (float) HELD[7];
        pose.m_85841_(k, k, k);
    }

    private static final double[] HELD = new double[8];

    /** From the blade form's units to the hat form's, at the guard's place (the hat on the fist before his blade is called). */
    static void hatAtGuard(PoseStack pose) {
        pose.m_252880_((float) NapoleonRules.GUARD_X, (float) NapoleonRules.GUARD_Y, 0.0F);
        pose.m_252781_(Axis.f_252403_.m_252977_((float) NapoleonRules.GUARD_TURN));
        if (!own) {
            pose.m_252781_(Axis.f_252436_.m_252977_(180.0F));
        }
        float g = (float) NapoleonRules.GUARD;
        pose.m_85841_(g, g, g);
    }

    // ------------------------------------------------------------------------------------------------------ the drawing

    /** Napoleon in the katanas' frame as {@link #use} set him: the hat on the fist, or his blade form with his blade as far out as it is. */
    static void inKatanaFrame(PoseStack pose, MultiBufferSource buffers, int light, float coat) {
        pose.m_85836_();
        held(pose, NapoleonRules.hold(form, age, own), NapoleonRules.size(form, age));
        if (!NapoleonRules.angry(form, age)) {
            hatAtGuard(pose);
            draw(pose, buffers, HomieRig.NAPOLEON_HAT, light, 0.0, 0.0);
        } else {
            if (form == NapoleonRules.DEPLOY && age < NapoleonRules.SNAP + 2) {
                // his face turning angry in the hand: a shudder of rage until his blade shoots out
                double shake = 0.5 * Math.min(1.0, (age - NapoleonRules.ANGRY) / 2.0);
                pose.m_252880_((float) (shake * (FireMesh.rand(7, (int) (age * 2.0)) - 0.5) * 2.0), 0.0F,
                    (float) (shake * (FireMesh.rand(11, (int) (age * 2.0)) - 0.5) * 2.0));
            }
            double pop = form == NapoleonRules.DEPLOY ? 1.0 - (age - NapoleonRules.ANGRY) / 6.0 : 0.0;
            draw(pose, buffers, HomieRig.NAPOLEON_SWORD, light, coat, Math.max(0.0, pop));
            if (form == NapoleonRules.DEPLOY && age >= NapoleonRules.SNAP && age < NapoleonRules.SNAP + 14) {
                com.hexhaki.piece.client.soru.SoruFx.snap(pose, buffers, age - NapoleonRules.SNAP);
            }
            if (cannon >= 0) {
                aimed(pose);
            }
        }
        pose.m_85849_();
    }

    /** The hat as it is worn, from the worn item's frame (the game's head layer, or {@link #transforming}'s head anchor). */
    static void wornHat(PoseStack pose, MultiBufferSource buffers, int light) {
        pose.m_85836_();
        worn(pose);
        loose(pose, 1.0);
        draw(pose, buffers, HomieRig.NAPOLEON_HAT, light, 0.0, 0.0);
        pose.m_85849_();
    }

    /** Worn he is a little wider round the head than he is made ({@code worn} 1 on it, 0 off it): clear of the skin's own outer layer. */
    private static void loose(PoseStack pose, double worn) {
        float w = (float) (1.0 + (NapoleonRules.WORN_LOOSE - 1.0) * worn);
        pose.m_85841_(w, 1.0F, w);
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
            gripped = true;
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
            loose(pose, 1.0);
            draw(pose, buffers, HomieRig.NAPOLEON_HAT, light, 0.0, 0.0);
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
        held(pose, NapoleonRules.hold(form, age, own), NapoleonRules.size(form, age));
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
        loose(pose, 1.0 - u);
        draw(pose, buffers, HomieRig.NAPOLEON_HAT, light, 0.0, 0.0);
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
        ikoku(from, age, dyed);
        if (maser) {
            form = MaserRules.turn(from, age);
            NapoleonDraw.age = MaserRules.turnAge(from, age);
        }
        cannon = maser ? player.m_19879_() : -1;
        try {
            double u = from != IkokuRules.FROM_HEAD ? 1.0 : maser ? MaserRules.inHand(from, age) : IkokuRules.inHand(from, age);
            between(pose, buffers, light, player, model, partial, u, coat, maser ? MaserRules.appear(from, age) : IkokuRules.appear(from, age));
        } finally {
            cannon = -1;
            reset();
        }
    }

    /** Napoleon as he is {@code age} ticks into Ikoku Sovereignty, for what draws him next. */
    static void ikoku(int from, double age, int dyed) {
        form = IkokuRules.turn(from, age);
        NapoleonDraw.age = IkokuRules.turnAge(from, age);
        dye = dyed;
    }

    /** Whose Maser Cannon he is drawn in now (-1: nobody's), and where his mouth and his point were last drawn in the world, by whose he is. */
    private static int cannon = -1;
    private static final java.util.Map<Integer, double[]> CANNONS = new java.util.HashMap<>();
    private static final long FRESH = 250_000_000L;

    /** His blade as it is drawn in {@code entity}'s hands through Maser Cannon: {its foot, its point} in the world; null when he was not drawn of late. */
    public static double[][] cannon(int entity) {
        double[] at = CANNONS.get(entity);
        if (at == null || System.nanoTime() - (long) at[6] > FRESH) {
            return null;
        }
        return new double[][] {{at[0], at[1], at[2]}, {at[3], at[4], at[5]}};
    }

    /** Where his blade lies, the pose his blade form's own units: what the beam and the charge are drawn from. */
    private static void aimed(PoseStack pose) {
        org.joml.Matrix4f m = pose.m_85850_().m_252922_();
        double[] foot = SwordFx.world(m, (float) NapoleonRules.FOOT_AT[0], (float) NapoleonRules.FOOT_AT[1], 0.0F);
        double[] tip = SwordFx.world(m, (float) NapoleonRules.TIP_AT[0], (float) NapoleonRules.TIP_AT[1], 0.0F);
        if (CANNONS.size() > 64) {
            CANNONS.clear();
        }
        CANNONS.put(cannon, new double[] {foot[0], foot[1], foot[2], tip[0], tip[1], tip[2], System.nanoTime()});
    }

    /** To (sign 1) or from (sign -1) the brim the hand holds him by, in the hat form's units (NapoleonRules.BRIM). */
    static void brim(PoseStack pose, double sign) {
        double[] b = NapoleonRules.BRIM;
        pose.m_252880_((float) (sign * b[0]), (float) (sign * b[1]), (float) (sign * b[2]));
    }

    /** One of his forms in its own units at the pose, as {@link #form} and {@link #age} say he is. */
    static void draw(PoseStack pose, MultiBufferSource buffers, String shape, int light, double coat, double pop) {
        SoruArt.Pose p = new SoruArt.Pose();
        p.scale = 1.0;
        p.own = own || icon;
        p.age = clock();
        p.dye = dye;
        p.pop = pop;
        p.coat = coat;
        p.seed = 5;
        p.glare = NapoleonRules.grim(form, age);
        p.blade = NapoleonRules.blade(form, age);
        p.grip = NapoleonRules.grip(form, age, own) * (gripped ? NapoleonRules.hold(form, age) : 1.0);
        p.plume = NapoleonRules.plume(form, age);
        p.snapped = form == NapoleonRules.DEPLOY && age >= NapoleonRules.SNAP ? age - NapoleonRules.SNAP : 1000.0;
        HomieDraw.draw(pose, buffers, shape, p, light);
    }
}

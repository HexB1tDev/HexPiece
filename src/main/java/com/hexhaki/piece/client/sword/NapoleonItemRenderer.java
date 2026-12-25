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

import com.hexhaki.piece.client.soru.SoruFx;
import com.hexhaki.piece.soru.HomieModel;
import com.hexhaki.piece.soru.NapoleonRules;
import com.hexhaki.piece.sword.NapoleonItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

/**
 * 5.3.2: Napoleon as an item, the owner's 3D models wherever he is seen (sword/NapoleonItem; hexhaki:napoleon's model is the game's
 * builtin entity, so this draws him in every place):
 * <ul>
 *   <li>worn: the game's head layer hands every worn item that is no armour to its renderer in its head frame: the hat perched on the
 *       head, following it (players, and anything else that wears him);</li>
 *   <li>in the inventory and the hotbar: the hat, or his longsword across the slot, in his own dye;</li>
 *   <li>on the ground and in an item frame: the same, smaller;</li>
 *   <li>in a hand: the hat on the fist; his blade and the X's transformation are drawn by the player's sword layer (third person,
 *       {@link SwordLayer}) and by the first-person hand ({@link HolsterHand} for his blade, here for the X's), never twice.</li>
 * </ul>
 */
public final class NapoleonItemRenderer extends BlockEntityWithoutLevelRenderer {
    private static NapoleonItemRenderer instance;

    NapoleonItemRenderer() {
        super(Minecraft.m_91087_().m_167982_(), Minecraft.m_91087_().m_167973_());
    }

    static NapoleonItemRenderer get() {
        if (instance == null) {
            instance = new NapoleonItemRenderer();
        }
        return instance;
    }

    /** Called from {@code NapoleonItem.initializeClient}: his renderer, and the empty-handed arm pose (the clips move the arms). */
    public static void register(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return get();
            }

            @Override
            public HumanoidModel.ArmPose getArmPose(LivingEntity entity, InteractionHand hand, ItemStack stack) {
                return HumanoidModel.ArmPose.EMPTY;
            }
        });
    }

    @Override
    public void m_108829_(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (!NapoleonItem.is(stack)) {
            return;
        }
        float partial = Minecraft.m_91087_().m_91296_();
        // 5.3.3 (the owner: "when you activate [Haki], the fucking hat turns black, or like coated with [Haki]. That should not happen"):
        // the original blackens whatever an Armament user's item renderer draws by handing it black buffers (its ItemInHandRendererMixin,
        // which the game's head layer goes through for a worn item too); Napoleon is drawn into the game's own, in his own colours (his
        // steel alone takes the coat, in the sword layer: as every blade's, KatanaItemRenderer.held)
        if (blackened(buffers)) {
            buffers = Minecraft.m_91087_().m_91269_().m_110104_();
        }
        NapoleonDraw.use(stack, partial);
        try {
            int form = NapoleonDraw.form;
            pose.m_85836_();
            pose.m_252880_(0.5F, 0.5F, 0.5F);
            if (context == ItemDisplayContext.HEAD) {
                NapoleonDraw.wornHat(pose, buffers, light);
            } else if (context == ItemDisplayContext.GUI) {
                icon(pose, buffers, light, form, 1.0F);
            } else if (context == ItemDisplayContext.GROUND) {
                icon(pose, buffers, light, form, 0.55F);
            } else if (context == ItemDisplayContext.FIXED || context == ItemDisplayContext.NONE) {
                icon(pose, buffers, light, form, 0.9F);
            } else if (context == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND || context == ItemDisplayContext.FIRST_PERSON_LEFT_HAND) {
                firstPerson(pose, buffers, light, form, context == ItemDisplayContext.FIRST_PERSON_LEFT_HAND);
            } else if (form == NapoleonRules.HAT
                && (context == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND || context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND)) {
                carried(pose, buffers, light);
            }
            pose.m_85849_();
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "NapoleonItemRenderer.drawing");
            // Napoleon not drawn this frame never stops the frame
        } finally {
            NapoleonDraw.reset();
        }
    }

    /** Whether {@code buffers} are the original's Armament black ones (com.hexhaki.client.render.ArmamentItemBuffers.black). */
    public static boolean blackened(MultiBufferSource buffers) {
        return buffers != null && buffers.getClass().getName().equals("com.hexhaki.client.render.ArmamentItemBuffers$BlackBufferSource");
    }

    /** In the inventory (and smaller on the ground): the hat a little turned to show his skull, or his longsword across the slot. */
    static void icon(PoseStack pose, MultiBufferSource buffers, int light, int form, float size) {
        HomieModel homies = SoruFx.model();
        if (homies == null) {
            return;
        }
        if (form == NapoleonRules.BLADE) {
            // the longsword corner to corner, the point up to the right, his skull toward you
            pose.m_252781_(Axis.f_252403_.m_252977_(-45.0F));
            pose.m_252781_(Axis.f_252436_.m_252977_(18.0F));
            float k = 1.32F * size / 9.4F;
            pose.m_85841_(k, k, k);
            pose.m_252880_(0.0F, -3.68F, 0.0F);
            NapoleonDraw.draw(pose, buffers, homies.form(HomieModel.NAPOLEON_SWORD), light, 1.0, 0.0, 0.0);
            return;
        }
        pose.m_252781_(Axis.f_252529_.m_252977_(18.0F));
        pose.m_252781_(Axis.f_252436_.m_252977_(-24.0F));
        float k = 0.94F * size / 5.1F;
        pose.m_85841_(k, k, k);
        pose.m_252880_(0.0F, -0.45F, 0.0F);
        NapoleonDraw.draw(pose, buffers, homies.form(HomieModel.NAPOLEON_HAT), light, 0.0, 0.0, 0.0);
    }

    /** The hat held in a hand in third person: hanging from the fist by his crown, his skull to the front. */
    static void carried(PoseStack pose, MultiBufferSource buffers, int light) {
        HomieModel homies = SoruFx.model();
        if (homies == null) {
            return;
        }
        // the game's held-item frame: +y the way the fist faces, +z up the arm
        pose.m_252781_(Axis.f_252529_.m_252977_(90.0F));
        pose.m_252781_(Axis.f_252436_.m_252977_(180.0F));
        float k = (float) NapoleonRules.WORN_SCALE;
        pose.m_85841_(k, k, k);
        pose.m_252880_(0.0F, -0.3F, -0.4F);
        NapoleonDraw.draw(pose, buffers, homies.form(HomieModel.NAPOLEON_HAT), light, 0.0, 0.0, 0.0);
    }

    /**
     * The game's own first-person hand holding him (his blade is {@link HolsterHand}'s, with the Kanabo's poses): the hat on the fist, and
     * the X's transformation once he is off the head (on the head he is out of sight), moved with the hand by the move's first-person
     * hand track (style/HandMoves).
     */
    static void firstPerson(PoseStack pose, MultiBufferSource buffers, int light, int form, boolean left) {
        if (form == NapoleonRules.BLADE) {
            return; // HolsterHand's
        }
        if (NapoleonRules.inHand(form, NapoleonDraw.age) < 0.5 && form != NapoleonRules.HAT) {
            return; // still on the head (or set on it again)
        }
        // the game's first-person item frame faces the eye: he is held upright on the fist at the lower right, his face to you while
        // he is looked at (his look, 90 degrees about his blade, turned to face the eye), a little smaller than in the world as every
        // first-person item is
        pose.m_252880_(left ? 0.1F : -0.1F, -0.12F, 0.0F);
        pose.m_85841_(0.62F, 0.62F, 0.62F);
        pose.m_252781_(Axis.f_252436_.m_252977_(-90.0F));
        pose.m_85841_(1.0F / 16.0F, 1.0F / 16.0F, 1.0F / 16.0F);
        NapoleonDraw.inKatanaFrame(pose, buffers, light, 0.0F);
    }
}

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
package com.hexhaki.piece.client.haki;

import com.hexhaki.piece.haki.ClashFinale;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.kosmx.playerAnim.impl.IPlayerModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.LivingEntity;

/**
 * The winner's picture in the clash's cut-in (ui/ClashCutInView): a player drawn as a clean figure in their own skin alone, set in a
 * fixed stance, in full light with no tint, rim or filter. Nothing of how they look at that moment comes into it (no form, coating,
 * armour, held item or pose of the fight): the player model of their skin's build (wide or slim) is posed here and drawn with their
 * skin texture. Turned a touch away for the dark wills, a touch toward the viewer for the friendly. Shanks (an NPC) is drawn as he
 * stands, untinted.
 */
public final class ClashPortrait {
    private ClashPortrait() {
    }

    static void draw(GuiGraphics graphics, LivingEntity who, int x, int feet, int scale, int x0, int y0, int x1, int y1, int look, int color) {
        if (who == null) {
            return;
        }
        boolean dark = look == ClashFinale.DARK;
        graphics.m_280588_(x0, y0, x1, y1);
        try {
            if (who instanceof AbstractClientPlayer player && skin(graphics, player, x, feet, scale, dark)) {
                return;
            }
            if (who instanceof com.hexhaki.piece.npc.Shanks) {
                // drawn 1.7 times a figure's height (client/npc/SeaFighterRenderer): brought to a player's size in the band
                scale = Math.max(1, Math.round(scale / com.hexhaki.piece.client.npc.SeaFighterRenderer.SHANKS_HEIGHT));
            }
            body(graphics, who, x, feet, scale, dark);
        } catch (RuntimeException failure) {
            // a picture that cannot be drawn is left out
        } finally {
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            graphics.m_280618_();
        }
    }

    /** An NPC's own body as it stands, its hands' items set aside for the picture (the weapons' layers ask {@link #hiding()}). */
    static void body(GuiGraphics graphics, LivingEntity who, int x, int feet, int scale, boolean dark) {
        net.minecraft.world.item.ItemStack main = who.m_6844_(net.minecraft.world.entity.EquipmentSlot.MAINHAND);
        net.minecraft.world.item.ItemStack off = who.m_6844_(net.minecraft.world.entity.EquipmentSlot.OFFHAND);
        HIDING = true;
        who.m_8061_(net.minecraft.world.entity.EquipmentSlot.MAINHAND, net.minecraft.world.item.ItemStack.f_41583_);
        who.m_8061_(net.minecraft.world.entity.EquipmentSlot.OFFHAND, net.minecraft.world.item.ItemStack.f_41583_);
        try {
            InventoryScreen.m_274545_(graphics, x, feet, scale, dark ? 16.0F : -20.0F, 0.0F, who);
        } finally {
            who.m_8061_(net.minecraft.world.entity.EquipmentSlot.MAINHAND, main);
            who.m_8061_(net.minecraft.world.entity.EquipmentSlot.OFFHAND, off);
            HIDING = false;
        }
    }

    /** True while the cut-in's picture is drawn (the weapons' own layers draw nothing then). */
    private static boolean HIDING;

    public static boolean hiding() {
        return HIDING;
    }

    /**
     * The stance's joints (radians): head x, y; right arm x, z; left arm x, z; right leg x, z; left leg x, z. The body is turned three
     * quarters off square ({@link #TURN_DARK}, {@link #TURN_FRIENDLY}) and the head turned back to look out of the picture: the dark
     * wills chin down and arms held off the body, the friendly with a fist brought up before them.
     */
    static final float[] STANCE_DARK = {0.16F, -0.40F, 0.10F, 0.22F, 0.10F, -0.22F, -0.04F, 0.10F, 0.04F, -0.10F};
    static final float[] STANCE_FRIENDLY = {-0.08F, 0.38F, -0.95F, 0.12F, 0.12F, -0.26F, -0.12F, 0.08F, 0.10F, -0.08F};
    /** The body turned off square to the viewer (degrees): one way for the dark wills, the other for the friendly. */
    static final float TURN_DARK = 32.0F;
    static final float TURN_FRIENDLY = -30.0F;

    /** {@code player} drawn as a clean figure in their own skin: false when their renderer's model cannot be had. */
    static boolean skin(GuiGraphics graphics, AbstractClientPlayer player, int x, int feet, int scale, boolean dark) {
        if (!(Minecraft.m_91087_().m_91290_().m_114382_(player) instanceof PlayerRenderer renderer)
            || !(renderer.m_7200_() instanceof PlayerModel<AbstractClientPlayer> model)) {
            return false;
        }
        clear(model, player);
        boolean slim = "slim".equals(player.m_108564_());
        pose(model, slim, dark ? STANCE_DARK : STANCE_FRIENDLY);
        PoseStack pose = graphics.m_280168_();
        pose.m_85836_();
        try {
            // as the inventory draws a figure: its feet at (x, feet), a block {@code scale} pixels, upright and facing out of the screen
            pose.m_85837_(x, feet, 50.0);
            pose.m_85841_(scale, scale, -scale);
            pose.m_252781_(Axis.f_252403_.m_252977_(180.0F));
            pose.m_252781_(Axis.f_252436_.m_252977_(-(dark ? TURN_DARK : TURN_FRIENDLY)));
            // as a living body is drawn: the model's own frame (y down, its pivot a block and a half over the feet), a player's size
            pose.m_85841_(-1.0F, -1.0F, 1.0F);
            pose.m_85841_(0.9375F, 0.9375F, 0.9375F);
            pose.m_85837_(0.0, -1.501, 0.0);
            Lighting.m_166384_();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            MultiBufferSource.BufferSource buffers = graphics.m_280091_();
            model.m_7695_(pose, buffers.m_6299_(RenderType.m_110458_(player.m_108560_())), 0xF000F0, OverlayTexture.f_118083_,
                1.0F, 1.0F, 1.0F, 1.0F);
            graphics.m_280262_();
            Lighting.m_84931_();
        } finally {
            pose.m_85849_();
        }
        return true;
    }

    /**
     * The renderer's model is shared by every player of that build, and the last one drawn in the world leaves its state on it: the
     * animation library's bends and running clip as well as the pose. The library's own route for a pass that must not show the clip
     * (its first-person pass) clears them: flagged, the next setupAnim drops the clip and straightens every bend. The vanilla pose that
     * setupAnim sets is then replaced by {@link #pose}.
     */
    static void clear(PlayerModel<AbstractClientPlayer> model, AbstractClientPlayer player) {
        if (model instanceof IPlayerModel animated) {
            animated.playerAnimator_prepForFirstPersonRender();
        }
        model.f_102608_ = 0.0F;
        model.f_102817_ = false;
        model.m_6973_(player, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
    }

    /**
     * The model set in {@code stance} from its rest (every part shown, nothing crouched; the next frame's own setupAnim poses it again
     * for the world), the skin's outer layer following each part.
     */
    static void pose(PlayerModel<AbstractClientPlayer> model, boolean slim, float[] stance) {
        model.m_8009_(true);
        model.f_102817_ = false;
        float arm = slim ? 2.5F : 2.0F;
        set(model.f_102808_, 0.0F, 0.0F, 0.0F, stance[0], stance[1], 0.0F);
        set(model.f_102810_, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
        set(model.f_102811_, -5.0F, arm, 0.0F, stance[2], 0.0F, stance[3]);
        set(model.f_102812_, 5.0F, arm, 0.0F, stance[4], 0.0F, stance[5]);
        set(model.f_102813_, -1.9F, 12.0F, 0.0F, stance[6], 0.0F, stance[7]);
        set(model.f_102814_, 1.9F, 12.0F, 0.0F, stance[8], 0.0F, stance[9]);
        model.f_102809_.m_104315_(model.f_102808_);
        model.f_103378_.m_104315_(model.f_102810_);
        model.f_103375_.m_104315_(model.f_102811_);
        model.f_103374_.m_104315_(model.f_102812_);
        model.f_103377_.m_104315_(model.f_102813_);
        model.f_103376_.m_104315_(model.f_102814_);
    }

    static void set(ModelPart part, float x, float y, float z, float xRot, float yRot, float zRot) {
        part.f_104200_ = x;
        part.f_104201_ = y;
        part.f_104202_ = z;
        part.f_104203_ = xRot;
        part.f_104204_ = yRot;
        part.f_104205_ = zRot;
    }
}

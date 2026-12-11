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
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.entity.LivingEntity;

/**
 * 4.4.6: the winner's picture in the clash's cut-in (ui/ClashCutInView): their own model, in their own skin, posed by the clip they play
 * (their will: haki/ClashFinale.winClip), drawn as the inventory draws one's figure, cut to the band. Dark: shadowed, a rim of their
 * colour round it (the model drawn in their colour a little out each way behind it), turned a touch away. Friendly: in full light, a
 * warm glow round it, turned a touch toward the hand held out.
 */
public final class ClashPortrait {
    private ClashPortrait() {
    }

    /** The rim's copies: a pixel or two out each way. */
    static final int[][] AROUND = {{-2, 0}, {2, 0}, {0, -2}, {0, 2}, {-1, -1}, {1, -1}, {-1, 1}, {1, 1}};

    static void draw(GuiGraphics graphics, LivingEntity who, int x, int feet, int scale, int x0, int y0, int x1, int y1, int look, int color) {
        if (who == null) {
            return;
        }
        if (who instanceof com.hexhaki.piece.npc.Shanks) {
            // 4.6.5: drawn 1.7 times a figure's height (client/npc/SeaFighterRenderer): brought to a player's size in the band
            scale = Math.max(1, Math.round(scale / com.hexhaki.piece.client.npc.SeaFighterRenderer.SHANKS_HEIGHT));
        }
        // the owner (after 4.8.2: "the images on the screen ... make sure that the weapons don't appear"): the hands' items set aside for
        // the picture (and the drawn blades and guns skip it: SwordLayer, GunLayer ask hiding()), put back the same frame
        net.minecraft.world.item.ItemStack main = who.m_6844_(net.minecraft.world.entity.EquipmentSlot.MAINHAND);
        net.minecraft.world.item.ItemStack off = who.m_6844_(net.minecraft.world.entity.EquipmentSlot.OFFHAND);
        HIDING = true;
        who.m_8061_(net.minecraft.world.entity.EquipmentSlot.MAINHAND, net.minecraft.world.item.ItemStack.f_41583_);
        who.m_8061_(net.minecraft.world.entity.EquipmentSlot.OFFHAND, net.minecraft.world.item.ItemStack.f_41583_);
        try {
            figure(graphics, who, x, feet, scale, x0, y0, x1, y1, look, color);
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

    static void figure(GuiGraphics graphics, LivingEntity who, int x, int feet, int scale, int x0, int y0, int x1, int y1, int look, int color) {
        boolean dark = look == ClashFinale.DARK;
        float turn = dark ? 16.0F : -20.0F;
        float r = ((color >> 16) & 255) / 255.0F;
        float g = ((color >> 8) & 255) / 255.0F;
        float b = (color & 255) / 255.0F;
        graphics.m_280588_(x0, y0, x1, y1);
        try {
            // the rim, behind the figure
            graphics.m_280168_().m_85836_();
            graphics.m_280168_().m_85837_(0.0, 0.0, -80.0);
            if (dark) {
                RenderSystem.setShaderColor(Math.min(1.0F, r * 1.6F + 0.15F), Math.min(1.0F, g * 1.6F + 0.05F), Math.min(1.0F, b * 1.6F + 0.05F), 1.0F);
            } else {
                RenderSystem.setShaderColor(1.0F, 0.93F, 0.72F, 1.0F);
            }
            for (int[] o : AROUND) {
                InventoryScreen.m_274545_(graphics, x + o[0], feet + o[1], scale, turn, 0.0F, who);
            }
            graphics.m_280168_().m_85849_();
            // the figure: shadowed and tinged with their colour, or in full light
            if (dark) {
                RenderSystem.setShaderColor(0.22F + 0.2F * r, 0.18F + 0.12F * g, 0.22F + 0.12F * b, 1.0F);
            } else {
                RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            }
            InventoryScreen.m_274545_(graphics, x, feet, scale, turn, 0.0F, who);
        } catch (RuntimeException failure) {
            // a picture that cannot be drawn is left out
        } finally {
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            graphics.m_280618_();
        }
    }
}

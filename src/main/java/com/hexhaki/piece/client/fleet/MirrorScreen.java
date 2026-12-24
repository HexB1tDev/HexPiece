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
package com.hexhaki.piece.client.fleet;

import com.hexhaki.piece.client.ui.GuiCanvas;
import com.hexhaki.piece.ui.DecorView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;

/** The framed mirror aboard a ship looked into (fleet/Decor.MIRROR): the player as they are, from head to toe, looking where the mouse is. */
final class MirrorScreen extends Screen {
    MirrorScreen() {
        super(Component.m_237113_("Mirror"));
    }

    @Override
    public void m_88315_(GuiGraphics graphics, int mouseX, int mouseY, float partial) {
        Minecraft minecraft = Minecraft.m_91087_();
        GuiCanvas canvas = new GuiCanvas(graphics, minecraft.f_91062_, null);
        DecorView.mirror(canvas, this.f_96543_, this.f_96544_);
        if (minecraft.f_91074_ != null) {
            int cx = this.f_96543_ / 2;
            int feet = this.f_96544_ / 2 + DecorView.GLASS_HIGH / 2 - 14;
            int scale = 76;
            // (a mirror: they turn to the side the mouse is on)
            InventoryScreen.m_274545_(graphics, cx, feet, scale, cx - mouseX, feet - scale * 1.62F - mouseY, minecraft.f_91074_);
        }
        graphics.m_280168_().m_85836_();
        graphics.m_280168_().m_252880_(0.0F, 0.0F, 300.0F);
        DecorView.shine(canvas, this.f_96543_, this.f_96544_);
        graphics.m_280168_().m_85849_();
    }

    @Override
    public boolean m_7043_() {
        return false;
    }
}

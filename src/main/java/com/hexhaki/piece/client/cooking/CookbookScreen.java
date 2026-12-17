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
package com.hexhaki.piece.client.cooking;

import com.hexhaki.piece.client.ui.GuiCanvas;
import com.hexhaki.piece.ui.CookbookView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;

/**
 * 5.4.7: the cookbook, open (cooking/CookbookItem right-clicked; ui/CookbookView draws it). The wheel turns the chapter's pages; Escape
 * closes it. It opens where it was last left.
 */
public final class CookbookScreen extends Screen {
    /** Where the book was left (its chapter, page and dish), kept while the game runs. */
    private static final CookbookView.State LEFT = new CookbookView.State();
    private final long openedAt = System.currentTimeMillis();
    /** The dish it is to open at (applied at its first frame, when its size is known), or null. */
    private String at;

    CookbookScreen() {
        super(Component.m_237113_("Sea Living"));
    }

    /** Opens the book (at {@code id}'s page, if one is given). */
    public static void open(String id) {
        CookbookScreen screen = new CookbookScreen();
        screen.at = id;
        Minecraft.m_91087_().m_91152_(screen);
    }

    private CookbookView.Layout layout() {
        return CookbookView.Layout.of(this.f_96543_, this.f_96544_);
    }

    @Override
    public void m_88315_(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        Minecraft minecraft = Minecraft.m_91087_();
        LocalPlayer player = minecraft.f_91074_;
        GuiCanvas canvas = new GuiCanvas(graphics, minecraft.f_91062_, player == null ? null : player.m_108560_());
        CookbookView.Layout layout = this.layout();
        if (this.at != null) {
            LEFT.open(this.at, layout);
            this.at = null;
        }
        graphics.m_280509_(0, 0, this.f_96543_, this.f_96544_, 0x90000000);
        CookbookView.draw(canvas, layout, LEFT, CookbookView.at(layout, LEFT, mouseX, mouseY),
            (System.currentTimeMillis() - this.openedAt) / 1000.0);
    }

    @Override
    public boolean m_6375_(double mouseX, double mouseY, int button) {
        if (button != 0) {
            return false;
        }
        CookbookView.Layout layout = this.layout();
        String at = CookbookView.at(layout, LEFT, mouseX, mouseY);
        if ("close".equals(at)) {
            Minecraft.m_91087_().m_91152_(null);
            return true;
        }
        return CookbookView.click(layout, LEFT, at);
    }

    @Override
    public boolean m_6050_(double mouseX, double mouseY, double delta) {
        CookbookView.Layout layout = this.layout();
        return CookbookView.click(layout, LEFT, delta < 0 ? "next" : "prev");
    }

    @Override
    public boolean m_7043_() {
        return false;
    }
}

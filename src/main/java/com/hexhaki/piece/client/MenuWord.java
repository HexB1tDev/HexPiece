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
package com.hexhaki.piece.client;

import com.hexhaki.piece.client.cooking.GalleyScreen;
import com.hexhaki.piece.client.island.DeedScreen;
import com.hexhaki.piece.client.market.MarketScreen;
import com.hexhaki.piece.client.ui.GuiCanvas;
import com.hexhaki.piece.ui.YardWord;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;

/**
 * The server's last word on a press in the log, at a market, at a cook's or over an island's deed (network/S2CYardWord): the shipwright's plate
 * (ui/YardWord) over the foot of whichever of them is open, so that a press there that could not be done says why.
 */
public final class MenuWord {
    /** How far in front of the menu the plate lies: before the items on it. */
    private static final float BEFORE = 400.0F;

    private static final YardWord WORD = new YardWord();

    private MenuWord() {
    }

    /** {@code text} said in the menu that is open; false if none of them is. */
    public static boolean say(String text, boolean refused, double clock) {
        Screen open = Minecraft.m_91087_().f_91080_;
        if (!(open instanceof LogbookScreen) && !(open instanceof MarketScreen) && !(open instanceof GalleyScreen) && !(open instanceof DeedScreen)) {
            return false;
        }
        WORD.say(text, refused, clock);
        return true;
    }

    /** Drawn last by each of them, over the foot of its panel (x0 to x1, down to y1). */
    public static void draw(GuiGraphics graphics, GuiCanvas canvas, int x0, int x1, int y1) {
        double clock = System.currentTimeMillis() / 1000.0;
        if (WORD.shown(clock) <= 0.0) {
            return;
        }
        graphics.m_280168_().m_85836_();
        graphics.m_280168_().m_252880_(0.0F, 0.0F, BEFORE);
        WORD.draw(canvas, x0, x1, y1, clock);
        graphics.m_280168_().m_85849_();
    }
}

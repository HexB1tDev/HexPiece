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
import com.hexhaki.piece.cooking.Galley;
import com.hexhaki.piece.network.C2SGalley;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CGalley;
import com.hexhaki.piece.ui.GalleyView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;

/**
 * 5.4.7: a cook's menu (ui/GalleyView draws it; server/GalleyServer fills it, network/S2CGalley, and answers it, network/C2SGalley). A
 * dish clicked is picked; "Buy" and "Buy 5" send the word, and the server's answer (the Hexes left) refreshes the board. Escape
 * closes it, and the cook goes back to their kitchen.
 */
public final class GalleyScreen extends Screen {
    private final GalleyView.State state = new GalleyView.State();
    private S2CGalley data;
    private final long openedAt = System.currentTimeMillis();

    GalleyScreen(S2CGalley data) {
        super(Component.m_237113_("Cook"));
        this.data = data;
        this.state.fill(data.keeper(), data.menu(), data.hexes());
    }

    /** The server's word: the menu opened, or told again after a purchase. */
    public static void accept(S2CGalley message) {
        Minecraft mc = Minecraft.m_91087_();
        if (mc.f_91080_ instanceof GalleyScreen open && open.data.npc() == message.npc()) {
            open.data = message;
            open.state.fill(message.keeper(), message.menu(), message.hexes());
            return;
        }
        mc.m_91152_(new GalleyScreen(message));
    }

    private GalleyView.Layout layout() {
        return GalleyView.Layout.of(this.f_96543_, this.f_96544_);
    }

    @Override
    public void m_88315_(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        Minecraft minecraft = Minecraft.m_91087_();
        LocalPlayer player = minecraft.f_91074_;
        GuiCanvas canvas = new GuiCanvas(graphics, minecraft.f_91062_, player == null ? null : player.m_108560_());
        GalleyView.Layout layout = this.layout();
        graphics.m_280509_(0, 0, this.f_96543_, this.f_96544_, 0x90000000);
        GalleyView.draw(canvas, layout, this.state, GalleyView.at(layout, this.state, mouseX, mouseY),
            (System.currentTimeMillis() - this.openedAt) / 1000.0);
        com.hexhaki.piece.client.MenuWord.draw(graphics, canvas, layout.x0(), layout.x1(), layout.y1());
    }

    @Override
    public boolean m_6375_(double mouseX, double mouseY, int button) {
        if (button != 0) {
            return false;
        }
        String at = GalleyView.at(this.layout(), this.state, mouseX, mouseY);
        if (at == null) {
            return false;
        }
        if ("close".equals(at)) {
            Minecraft.m_91087_().m_91152_(null);
            return true;
        }
        if ("book".equals(at)) {
            CookbookScreen.open(GalleyView.picked(this.state)); // Sea Living, open at the dish picked
            return true;
        }
        if (at.startsWith("buy:")) {
            int times = Integer.parseInt(at.substring(4));
            if (GalleyView.blocked(this.state, times).isEmpty()) {
                PieceNetwork.toServer(new C2SGalley(this.data.npc(), Galley.BUY, this.state.picked, times));
            }
            return true;
        }
        return GalleyView.click(this.state, at);
    }

    @Override
    public void m_7861_() {
        PieceNetwork.toServer(new C2SGalley(this.data.npc(), Galley.LEAVE, 0, 0)); // closed: the cook back to their kitchen
    }

    @Override
    public boolean m_7043_() {
        return false;
    }
}

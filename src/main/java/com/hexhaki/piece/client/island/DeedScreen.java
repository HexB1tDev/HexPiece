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
package com.hexhaki.piece.client.island;

import com.hexhaki.piece.client.ui.GuiCanvas;
import com.hexhaki.piece.network.C2SDeed;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CDeed;
import com.hexhaki.piece.ui.DeedView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** An island's deed (ui/DeedView) on the screen: laid out and put away by the server (server/Realm). */
public final class DeedScreen extends Screen {
    private S2CDeed deed;
    private final long openedAt = System.currentTimeMillis();

    DeedScreen(S2CDeed deed) {
        super(Component.m_237113_("Deed"));
        this.deed = deed;
    }

    public static void accept(S2CDeed message) {
        Minecraft mc = Minecraft.m_91087_();
        if (message.mayor() < 0) {
            if (mc.f_91080_ instanceof DeedScreen) {
                mc.m_91152_(null);
            }
            return;
        }
        if (mc.f_91080_ instanceof DeedScreen open && open.deed.mayor() == message.mayor()) {
            open.deed = message;
            return;
        }
        mc.m_91152_(new DeedScreen(message));
    }

    private DeedView.Layout layout() {
        return DeedView.Layout.of(this.f_96543_, this.f_96544_);
    }

    @Override
    public void m_88315_(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.m_280509_(0, 0, this.f_96543_, this.f_96544_, 0x90000000);
        DeedView.Layout l = this.layout();
        GuiCanvas canvas = new GuiCanvas(graphics, Minecraft.m_91087_().f_91062_, null);
        DeedView.draw(canvas, l, this.deed, DeedView.at(l, this.deed, mouseX, mouseY), (System.currentTimeMillis() - this.openedAt) / 1000.0);
        com.hexhaki.piece.client.MenuWord.draw(graphics, canvas, l.x0(), l.x1(), l.y1());
    }

    @Override
    public boolean m_6375_(double mouseX, double mouseY, int button) {
        String at = button == 0 ? DeedView.at(this.layout(), this.deed, mouseX, mouseY) : null;
        if ("close".equals(at)) {
            Minecraft.m_91087_().m_91152_(null);
            return true;
        }
        if ("raise".equals(at) && DeedView.ready(this.deed)) {
            PieceNetwork.toServer(new C2SDeed(this.deed.mayor(), C2SDeed.RAISE));
            return true;
        }
        return at != null;
    }

    @Override
    public void m_7861_() {
        PieceNetwork.toServer(new C2SDeed(this.deed.mayor(), C2SDeed.LEAVE));
    }

    @Override
    public boolean m_7043_() {
        return false;
    }
}

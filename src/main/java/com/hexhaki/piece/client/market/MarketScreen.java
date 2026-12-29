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
package com.hexhaki.piece.client.market;

import com.hexhaki.piece.client.ui.GuiCanvas;
import com.hexhaki.piece.market.Market;
import com.hexhaki.piece.network.C2SMarket;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CMarket;
import com.hexhaki.piece.ui.MarketView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;

/** The market (ui/MarketView) on the screen: opened by the server, told again by it after every lot. */
public final class MarketScreen extends Screen {
    private final MarketView.State state;

    MarketScreen(S2CMarket data) {
        super(Component.m_237113_("Market"));
        this.state = new MarketView.State(data);
        this.state.have = id -> {
            LocalPlayer player = Minecraft.m_91087_().f_91074_;
            return player == null ? 0 : com.hexhaki.piece.market.Pack.count(player.m_150109_(), id);
        };
    }

    public static void accept(S2CMarket message) {
        Minecraft mc = Minecraft.m_91087_();
        if (mc.f_91080_ instanceof MarketScreen open && open.state.data.npc() == message.npc()) {
            open.state.fill(message);
            return;
        }
        mc.m_91152_(new MarketScreen(message));
    }

    private MarketView.Layout layout() {
        return MarketView.Layout.of(this.f_96543_, this.f_96544_);
    }

    @Override
    public void m_88315_(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        Minecraft mc = Minecraft.m_91087_();
        graphics.m_280509_(0, 0, this.f_96543_, this.f_96544_, 0x90000000);
        MarketView.Layout l = this.layout();
        GuiCanvas canvas = new GuiCanvas(graphics, mc.f_91062_, null);
        MarketView.draw(canvas, l, this.state, MarketView.at(l, this.state, mouseX, mouseY));
        com.hexhaki.piece.client.MenuWord.draw(graphics, canvas, l.x0(), l.x1(), l.y1());
    }

    @Override
    public boolean m_6375_(double mouseX, double mouseY, int button) {
        MarketView.Layout l = this.layout();
        String at = button == 0 ? MarketView.at(l, this.state, mouseX, mouseY) : null;
        if (at == null) {
            return false;
        }
        if ("close".equals(at)) {
            Minecraft.m_91087_().m_91152_(null);
            return true;
        }
        boolean buy = at.startsWith("buy:");
        if (buy || at.startsWith("sell:")) {
            int upTo = at.endsWith(":1") ? 1 : Market.MOST;
            int lots = MarketView.lots(this.state, buy, upTo);
            if (lots > 0 && MarketView.blocked(this.state, buy, upTo).isEmpty()) {
                PieceNetwork.toServer(new C2SMarket(this.state.data.npc(), buy ? C2SMarket.BUY : C2SMarket.SELL, this.state.picked, lots,
                    MarketView.price(this.state, buy, lots)));
            }
            return true;
        }
        return MarketView.click(l, this.state, at);
    }

    @Override
    public boolean m_6050_(double mouseX, double mouseY, double by) {
        MarketView.scroll(this.layout(), this.state, by > 0.0 ? -1 : 1);
        return true;
    }

    @Override
    public void m_7861_() {
        PieceNetwork.toServer(new C2SMarket(this.state.data.npc(), C2SMarket.LEAVE, "", 0, 0));
    }

    @Override
    public boolean m_7043_() {
        return false;
    }
}

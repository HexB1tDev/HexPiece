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

import com.hexhaki.piece.client.ui.GuiCanvas;
import com.hexhaki.piece.network.C2SWill;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.ui.CreationView;
import com.hexhaki.piece.ui.WillView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;

/**
 * 4.4.9: the Conqueror's will's questions ({@link WillView}), opened by the server (S2COpenWill) once the Conqueror's Haki has awakened.
 * Revealing the will sends the answers (C2SWill: the server works the will out itself); Accept closes it. Esc closes it before that
 * (the server asks again a minute later).
 */
public final class WillScreen extends Screen {
    private final long openedAt = System.currentTimeMillis();
    private final WillView.State state;

    public WillScreen(int seed) {
        super(Component.m_237113_("Conqueror's Haki"));
        this.state = new WillView.State(seed);
    }

    public int seed() {
        return this.state.seed;
    }

    private CreationView.Layout layout() {
        return CreationView.Layout.of(this.f_96543_, this.f_96544_);
    }

    void act(int action) {
        if (action == WillView.REVEAL) {
            PieceNetwork.toServer(new C2SWill(this.state.seed, this.state.shown.clone()));
        } else if (action == WillView.ACCEPT) {
            Minecraft.m_91087_().m_91152_(null);
        }
    }

    @Override
    public void m_88315_(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        Minecraft minecraft = Minecraft.m_91087_();
        LocalPlayer player = minecraft.f_91074_;
        GuiCanvas canvas = new GuiCanvas(graphics, minecraft.f_91062_, player == null ? null : player.m_108560_());
        CreationView.Layout layout = this.layout();
        WillView.draw(canvas, layout, this.state, WillView.at(layout, this.state, mouseX, mouseY),
            (System.currentTimeMillis() - this.openedAt) / 1000.0);
    }

    @Override
    public boolean m_6375_(double mouseX, double mouseY, int button) {
        if (button != 0) {
            return false;
        }
        String at = WillView.at(this.layout(), this.state, mouseX, mouseY);
        if (at == null) {
            return false;
        }
        this.act(WillView.click(this.state, at));
        return true;
    }

    @Override
    public boolean m_7933_(int keyCode, int scanCode, int modifiers) {
        switch (keyCode) {
            case 257, 335 -> {
                this.act(WillView.click(this.state, "next"));
                return true;
            }
            case 259 -> {
                WillView.click(this.state, "back");
                return true;
            }
            case 49, 50, 51 -> {
                // 1, 2, 3: the answers by their places
                if (this.state.question() >= 0) {
                    this.act(WillView.click(this.state, "pick:" + (keyCode - 49)));
                }
                return true;
            }
            default -> {
                return super.m_7933_(keyCode, scanCode, modifiers);
            }
        }
    }

    @Override
    public boolean m_7043_() {
        return false;
    }
}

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

import com.hexhaki.piece.client.PieceKeys;
import com.hexhaki.piece.client.ui.GuiCanvas;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.island.Chart;
import com.hexhaki.piece.network.C2SVoyage;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.ui.VoyageView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** The helmsman's list of their islands (ui/VoyageView) on the screen. */
public final class HelmScreen extends Screen {
    private final VoyageView.State state;

    HelmScreen(FleetShip ship) {
        super(Component.m_237113_("Set a course"));
        this.state = new VoyageView.State(Chart.isles(), ship.frame.x, ship.frame.z);
    }

    private VoyageView.Layout layout() {
        return VoyageView.Layout.of(this.f_96543_, this.f_96544_, this.state.isles.size());
    }

    @Override
    public void m_88315_(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        Minecraft mc = Minecraft.m_91087_();
        if (VoyageClient.helm(mc.f_91074_) == null) {
            mc.m_91152_(null); // let go of the wheel
            return;
        }
        graphics.m_280509_(0, 0, this.f_96543_, this.f_96544_, 0x90000000);
        VoyageView.Layout l = this.layout();
        VoyageView.draw(new GuiCanvas(graphics, mc.f_91062_, null), l, this.state, VoyageView.at(l, this.state, mouseX, mouseY));
    }

    @Override
    public boolean m_6375_(double mouseX, double mouseY, int button) {
        String at = button == 0 ? VoyageView.at(this.layout(), this.state, mouseX, mouseY) : null;
        if (at == null) {
            return false;
        }
        if (at.startsWith("isle:")) {
            this.state.picked = Integer.parseInt(at.substring(5));
            return true;
        }
        if (at.equals("sail")) {
            if (!this.state.ready()) {
                return true;
            }
            PieceNetwork.toServer(new C2SVoyage(this.state.isles.get(this.state.picked).id()));
        }
        Minecraft.m_91087_().m_91152_(null);
        return true;
    }

    @Override
    public boolean m_6050_(double mouseX, double mouseY, double by) {
        VoyageView.scroll(this.layout(), this.state, by > 0 ? -1 : 1);
        return true;
    }

    /** The key that opened it shuts it. */
    @Override
    public boolean m_7933_(int key, int scan, int modifiers) {
        if (PieceKeys.COURSE.m_90832_(key, scan)) {
            Minecraft.m_91087_().m_91152_(null);
            return true;
        }
        return super.m_7933_(key, scan, modifiers);
    }

    @Override
    public boolean m_7043_() {
        return false;
    }
}

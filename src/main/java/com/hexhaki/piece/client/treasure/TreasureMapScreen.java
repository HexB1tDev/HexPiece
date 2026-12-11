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
package com.hexhaki.piece.client.treasure;

import com.hexhaki.piece.client.ui.GuiCanvas;
import com.hexhaki.piece.ui.TreasureMapView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

/**
 * 5.4.4: a treasure map read (treasure/TreasureMapItem): ui/TreasureMapView on the screen, its reader where they stand and the way they
 * face, read again every frame (the world goes on behind it: it pauses nothing). Opened with the paper's one sound (a page turned).
 */
public final class TreasureMapScreen extends Screen {
    private final TreasureMapView.Data data;

    private TreasureMapScreen(TreasureMapView.Data data) {
        super(Component.m_237113_("Treasure Map"));
        this.data = data;
    }

    /** The map {@code data} opened. */
    public static void open(TreasureMapView.Data data) {
        Minecraft minecraft = Minecraft.m_91087_();
        if (minecraft.f_91074_ != null) {
            // Minecraft's own page turned, by its name, heard by its reader alone
            minecraft.f_91074_.m_5496_(SoundEvent.m_262824_(new ResourceLocation("minecraft", "item.book.page_turn")), 0.9F, 1.0F);
        }
        minecraft.m_91152_(new TreasureMapScreen(data));
    }

    @Override
    public void m_88315_(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        Minecraft minecraft = Minecraft.m_91087_();
        LocalPlayer player = minecraft.f_91074_;
        if (player == null) {
            return;
        }
        GuiCanvas canvas = new GuiCanvas(graphics, minecraft.f_91062_, player.m_108560_());
        TreasureMapView.Reader reader = new TreasureMapView.Reader(player.m_20185_(), player.m_20189_(), player.m_146908_());
        TreasureMapView.draw(canvas, TreasureMapView.Layout.of(this.f_96543_, this.f_96544_), this.data, reader);
    }

    @Override
    public boolean m_7043_() {
        return false;
    }
}
